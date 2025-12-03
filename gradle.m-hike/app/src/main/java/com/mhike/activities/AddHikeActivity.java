package com.mhike.activities;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.mhike.R;
import com.mhike.models.Hike;
import com.mhike.utils.ValidationUtils;

import java.util.Calendar;

public class AddHikeActivity extends BaseActivity {

    public static final String EXTRA_HIKE_NAME = "extra_hike_name";
    public static final String EXTRA_HIKE_LOCATION = "extra_hike_location";
    public static final String EXTRA_HIKE_DATE = "extra_hike_date";
    public static final String EXTRA_HIKE_PARKING = "extra_hike_parking";
    public static final String EXTRA_HIKE_LENGTH = "extra_hike_length";
    public static final String EXTRA_HIKE_DIFFICULTY = "extra_hike_difficulty";
    public static final String EXTRA_HIKE_DESCRIPTION = "extra_hike_description";
    public static final String EXTRA_HIKE_CUSTOM1 = "extra_hike_custom1";
    public static final String EXTRA_HIKE_CUSTOM2 = "extra_hike_custom2";
    public static final String EXTRA_HIKE_PHOTO = "extra_hike_photo";
    public static final String EXTRA_HIKE_LAT = "extra_hike_lat";
    public static final String EXTRA_HIKE_LNG = "extra_hike_lng";

    private TextInputEditText inputName;
    private TextInputEditText inputLocation;
    private TextInputEditText inputDate;
    private SwitchMaterial switchParking;
    private TextInputEditText inputLength;
    private Spinner spinnerDifficulty;
    private TextInputEditText inputDescription;
    private TextInputEditText inputCustom1;
    private TextInputEditText inputCustom2;
    private TextView locationPreview;
    private ImageView photoPreview;

    private String selectedPhotoUri;
    private Double selectedLat;
    private Double selectedLng;

    private FusedLocationProviderClient locationClient;

    private final ActivityResultLauncher<String> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    try {
                        // Try to take persistable permission (works for local files)
                        getContentResolver().takePersistableUriPermission(uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        selectedPhotoUri = uri.toString();
                    } catch (SecurityException e) {
                        // Permission not available (e.g., cloud storage like Google Drive)
                        // Copy the image to local storage instead
                        selectedPhotoUri = copyImageToLocalStorage(uri);
                        if (selectedPhotoUri == null) {
                            android.widget.Toast.makeText(this, "Failed to save photo", android.widget.Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    setPhotoPreview(Uri.parse(selectedPhotoUri));
                }
            });

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarse = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    requestSingleLocation();
                } else {
                    android.widget.Toast.makeText(this, "Location permission denied", android.widget.Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

        locationClient = LocationServices.getFusedLocationProviderClient(this);

        bindViews();
        setupDifficultySpinner();
        setupDatePicker();
        populateIfEditing();

        Button btnReview = findViewById(R.id.btnReview);
        btnReview.setOnClickListener(v -> {
            Hike hike = collectHikeFromInputs();
            if (hike != null) {
                Intent intent = new Intent(this, ConfirmHikeActivity.class);
                putHikeIntoIntent(hike, intent);
                startActivity(intent);
            }
        });
    }

    private void bindViews() {
        inputName = findViewById(R.id.inputName);
        inputLocation = findViewById(R.id.inputLocation);
        inputDate = findViewById(R.id.inputDate);
        switchParking = findViewById(R.id.switchParking);
        inputLength = findViewById(R.id.inputLength);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        inputDescription = findViewById(R.id.inputDescription);
        inputCustom1 = findViewById(R.id.inputCustom1);
        inputCustom2 = findViewById(R.id.inputCustom2);
        locationPreview = findViewById(R.id.locationPreview);
        photoPreview = findViewById(R.id.photoPreview);

        Button btnAttachPhoto = findViewById(R.id.btnAttachPhoto);
        btnAttachPhoto.setOnClickListener(v -> photoPickerLauncher.launch("image/*"));

        Button btnUseLocation = findViewById(R.id.btnUseLocation);
        btnUseLocation.setOnClickListener(v -> ensureLocationPermissionAndFetch());
    }

    private void setupDifficultySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.difficulty_options,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);
    }

    private void setupDatePicker() {
        DatePickerDialog.OnDateSetListener listener = (DatePicker view, int year, int month, int dayOfMonth) -> {
            String formatted = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
            inputDate.setText(formatted);
        };

        inputDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int y = calendar.get(Calendar.YEAR);
            int m = calendar.get(Calendar.MONTH);
            int d = calendar.get(Calendar.DAY_OF_MONTH);
            new DatePickerDialog(this, listener, y, m, d).show();
        });

        Button btnPickDate = findViewById(R.id.btnPickDate);
        if (btnPickDate != null) {
            btnPickDate.setOnClickListener(v -> inputDate.performClick());
        }
    }

    private void populateIfEditing() {
        Hike passed = getHikeFromIntent(getIntent());
        if (passed == null) return;

        inputName.setText(passed.getName());
        inputLocation.setText(passed.getLocation());
        inputDate.setText(passed.getDate());
        switchParking.setChecked(passed.getParkingAvailable() == 1);
        inputLength.setText(passed.getLength());
        inputDescription.setText(passed.getDescription());
        inputCustom1.setText(passed.getCustomField1());
        inputCustom2.setText(passed.getCustomField2());
        selectedPhotoUri = passed.getPhotoUri();
        selectedLat = passed.getLatitude();
        selectedLng = passed.getLongitude();

        if (selectedPhotoUri != null) {
            setPhotoPreview(Uri.parse(selectedPhotoUri));
        }
        if (selectedLat != null && selectedLng != null) {
            locationPreview.setText(getString(R.string.label_lat_lng, String.format("%.5f", selectedLat), String.format("%.5f", selectedLng)));
        }

        if (passed.getDifficulty() != null) {
            String[] options = getResources().getStringArray(R.array.difficulty_options);
            for (int i = 0; i < options.length; i++) {
                if (options[i].equalsIgnoreCase(passed.getDifficulty())) {
                    spinnerDifficulty.setSelection(i);
                    break;
                }
            }
        }
    }

    private Hike collectHikeFromInputs() {
        if (!ValidationUtils.requireNotEmpty(inputName, "Name is required")) return null;
        if (!ValidationUtils.requireNotEmpty(inputLocation, "Location is required")) return null;
        if (!ValidationUtils.requireNotEmpty(inputDate, "Date is required")) return null;
        if (!ValidationUtils.requireNotEmpty(inputLength, "Length is required")) return null;

        Hike hike = new Hike();
        hike.setName(inputName.getText().toString().trim());
        hike.setLocation(inputLocation.getText().toString().trim());
        hike.setDate(inputDate.getText().toString().trim());
        hike.setParkingAvailable(switchParking.isChecked() ? 1 : 0);
        hike.setLength(inputLength.getText().toString().trim());
        hike.setDifficulty(spinnerDifficulty.getSelectedItem().toString());
        hike.setDescription(inputDescription.getText().toString().trim());
        hike.setCustomField1(inputCustom1.getText().toString().trim());
        hike.setCustomField2(inputCustom2.getText().toString().trim());
        hike.setPhotoUri(selectedPhotoUri);
        hike.setLatitude(selectedLat);
        hike.setLongitude(selectedLng);
        return hike;
    }

    public static void putHikeIntoIntent(Hike hike, Intent intent) {
        intent.putExtra(EXTRA_HIKE_NAME, hike.getName());
        intent.putExtra(EXTRA_HIKE_LOCATION, hike.getLocation());
        intent.putExtra(EXTRA_HIKE_DATE, hike.getDate());
        intent.putExtra(EXTRA_HIKE_PARKING, hike.getParkingAvailable());
        intent.putExtra(EXTRA_HIKE_LENGTH, hike.getLength());
        intent.putExtra(EXTRA_HIKE_DIFFICULTY, hike.getDifficulty());
        intent.putExtra(EXTRA_HIKE_DESCRIPTION, hike.getDescription());
        intent.putExtra(EXTRA_HIKE_CUSTOM1, hike.getCustomField1());
        intent.putExtra(EXTRA_HIKE_CUSTOM2, hike.getCustomField2());
        intent.putExtra(EXTRA_HIKE_PHOTO, hike.getPhotoUri());
        if (hike.getLatitude() != null) {
            intent.putExtra(EXTRA_HIKE_LAT, hike.getLatitude());
        }
        if (hike.getLongitude() != null) {
            intent.putExtra(EXTRA_HIKE_LNG, hike.getLongitude());
        }
    }

    public static Hike getHikeFromIntent(Intent intent) {
        if (intent == null) {
            return null;
        }
        Hike hike = new Hike();
        hike.setName(intent.getStringExtra(EXTRA_HIKE_NAME));
        hike.setLocation(intent.getStringExtra(EXTRA_HIKE_LOCATION));
        hike.setDate(intent.getStringExtra(EXTRA_HIKE_DATE));
        hike.setParkingAvailable(intent.getIntExtra(EXTRA_HIKE_PARKING, 0));
        hike.setLength(intent.getStringExtra(EXTRA_HIKE_LENGTH));
        hike.setDifficulty(intent.getStringExtra(EXTRA_HIKE_DIFFICULTY));
        hike.setDescription(intent.getStringExtra(EXTRA_HIKE_DESCRIPTION));
        hike.setCustomField1(intent.getStringExtra(EXTRA_HIKE_CUSTOM1));
        hike.setCustomField2(intent.getStringExtra(EXTRA_HIKE_CUSTOM2));
        hike.setPhotoUri(intent.getStringExtra(EXTRA_HIKE_PHOTO));
        if (intent.hasExtra(EXTRA_HIKE_LAT)) {
            hike.setLatitude(intent.getDoubleExtra(EXTRA_HIKE_LAT, 0));
        }
        if (intent.hasExtra(EXTRA_HIKE_LNG)) {
            hike.setLongitude(intent.getDoubleExtra(EXTRA_HIKE_LNG, 0));
        }
        if (hike.getName() == null && hike.getLocation() == null && hike.getDate() == null) {
            return null;
        }
        return hike;
    }

    private void ensureLocationPermissionAndFetch() {
        boolean fine = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED;
        boolean coarse = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED;
        if (fine || coarse) {
            requestSingleLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    private void requestSingleLocation() {
        locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        selectedLat = location.getLatitude();
                        selectedLng = location.getLongitude();
                        locationPreview.setText(getString(R.string.label_lat_lng, String.format("%.5f", selectedLat), String.format("%.5f", selectedLng)));
                        if (inputLocation.getText().toString().isEmpty()) {
                            inputLocation.setText(String.format("%.5f, %.5f", selectedLat, selectedLng));
                        }
                    } else {
                        android.widget.Toast.makeText(this, "Unable to get location", android.widget.Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> android.widget.Toast.makeText(this, "Unable to get location", android.widget.Toast.LENGTH_SHORT).show());
    }

    private void setPhotoPreview(Uri uri) {
        try {
            photoPreview.setImageURI(uri);
            photoPreview.setVisibility(android.view.View.VISIBLE);
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "Could not load image preview", android.widget.Toast.LENGTH_SHORT).show();
            photoPreview.setVisibility(android.view.View.GONE);
        }
    }

    /**
     * Copy image from cloud storage (like Google Drive) to local app storage.
     * Returns the file:// URI of the copied image, or null if failed.
     */
    private String copyImageToLocalStorage(android.net.Uri sourceUri) {
        try {
            // Create a unique filename
            String filename = "hike_photo_" + System.currentTimeMillis() + ".jpg";
            java.io.File destFile = new java.io.File(getFilesDir(), filename);

            // Open input stream from source URI
            java.io.InputStream inputStream = getContentResolver().openInputStream(sourceUri);
            if (inputStream == null) return null;

            // Open output stream to destination file
            java.io.FileOutputStream outputStream = new java.io.FileOutputStream(destFile);

            // Copy bytes
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            // Close streams
            inputStream.close();
            outputStream.close();

            // Return file:// URI
            return android.net.Uri.fromFile(destFile).toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
