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
import android.widget.Toast;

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
import com.mhike.database.HikeDao;
import com.mhike.models.Hike;
import com.mhike.utils.ValidationUtils;

import java.util.Calendar;

public class EditHikeActivity extends BaseActivity {

    private HikeDao hikeDao;
    private Hike hike;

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
                            Toast.makeText(this, "Failed to save photo", Toast.LENGTH_SHORT).show();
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
                    Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_hike);

        hikeDao = new HikeDao(this);
        long hikeId = getIntent().getLongExtra(HikeListActivity.EXTRA_HIKE_ID, -1);
        if (hikeId == -1) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        hike = hikeDao.getById(hikeId);
        if (hike == null) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        locationClient = LocationServices.getFusedLocationProviderClient(this);

        bindViews();
        setupDifficultySpinner();
        setupDatePicker();
        populateFields();

        Button btnUpdate = findViewById(R.id.btnUpdate);
        btnUpdate.setOnClickListener(v -> {
            if (updateHikeFromInputs()) {
                int rows = hikeDao.update(hike);
                if (rows > 0) {
                    Toast.makeText(this, R.string.msg_hike_updated, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, R.string.msg_hike_update_failed, Toast.LENGTH_SHORT).show();
                }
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

        // Date field itself triggers the picker
        inputDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int y = calendar.get(Calendar.YEAR);
            int m = calendar.get(Calendar.MONTH);
            int d = calendar.get(Calendar.DAY_OF_MONTH);
            new DatePickerDialog(this, listener, y, m, d).show();
        });

        // Also setup the hidden button for compatibility
        Button btnPickDate = findViewById(R.id.btnPickDate);
        if (btnPickDate != null) {
            btnPickDate.setOnClickListener(v -> {
                Calendar calendar = Calendar.getInstance();
                int y = calendar.get(Calendar.YEAR);
                int m = calendar.get(Calendar.MONTH);
                int d = calendar.get(Calendar.DAY_OF_MONTH);
                new DatePickerDialog(this, listener, y, m, d).show();
            });
        }
    }

    private void populateFields() {
        try {
            inputName.setText(hike.getName());
            inputLocation.setText(hike.getLocation());
            inputDate.setText(hike.getDate());
            switchParking.setChecked(hike.getParkingAvailable() == 1);
            inputLength.setText(hike.getLength());
            inputDescription.setText(hike.getDescription());
            inputCustom1.setText(hike.getCustomField1());
            inputCustom2.setText(hike.getCustomField2());
            selectedPhotoUri = hike.getPhotoUri();
            selectedLat = hike.getLatitude();
            selectedLng = hike.getLongitude();

            if (selectedPhotoUri != null && !selectedPhotoUri.isEmpty()) {
                try {
                    Uri photoUri = Uri.parse(selectedPhotoUri);
                    photoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    photoPreview.setImageURI(photoUri);
                    if (photoPreview.getDrawable() != null) {
                        photoPreview.setVisibility(android.view.View.VISIBLE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    selectedPhotoUri = null; // Clear invalid URI
                }
            }

            if (selectedLat != null && selectedLng != null) {
                locationPreview.setText(getString(R.string.label_lat_lng, String.format("%.5f", selectedLat), String.format("%.5f", selectedLng)));
            }

            if (hike.getDifficulty() != null) {
                String[] options = getResources().getStringArray(R.array.difficulty_options);
                for (int i = 0; i < options.length; i++) {
                    if (options[i].equalsIgnoreCase(hike.getDifficulty())) {
                        spinnerDifficulty.setSelection(i);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading hike data: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private boolean updateHikeFromInputs() {
        if (!ValidationUtils.requireNotEmpty(inputName, "Name is required")) return false;
        if (!ValidationUtils.requireNotEmpty(inputLocation, "Location is required")) return false;
        if (!ValidationUtils.requireNotEmpty(inputDate, "Date is required")) return false;
        if (!ValidationUtils.requireNotEmpty(inputLength, "Length is required")) return false;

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
        return true;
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
                        Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show());
    }

    private void setPhotoPreview(Uri uri) {
        try {
            // Try to take persistable permission if not already taken
            try {
                getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException e) {
                // Permission might already be taken or not available
            }

            photoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
            photoPreview.setImageURI(uri);

            // Show photo preview container
            android.view.View photoPreviewContainer = findViewById(R.id.photoPreviewContainer);
            if (photoPreviewContainer != null) {
                photoPreviewContainer.setVisibility(android.view.View.VISIBLE);
            } else {
                photoPreview.setVisibility(android.view.View.VISIBLE);
            }

            // Setup remove button
            Button btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
            if (btnRemovePhoto != null) {
                btnRemovePhoto.setOnClickListener(v -> {
                    selectedPhotoUri = null;
                    photoPreview.setImageURI(null);
                    if (photoPreviewContainer != null) {
                        photoPreviewContainer.setVisibility(android.view.View.GONE);
                    } else {
                        photoPreview.setVisibility(android.view.View.GONE);
                    }
                });
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not load image preview", Toast.LENGTH_SHORT).show();
            android.view.View photoPreviewContainer = findViewById(R.id.photoPreviewContainer);
            if (photoPreviewContainer != null) {
                photoPreviewContainer.setVisibility(android.view.View.GONE);
            } else {
                photoPreview.setVisibility(android.view.View.GONE);
            }
        }
    }

    /**
     * Copy image from cloud storage (like Google Drive) to local app storage.
     * Returns the file:// URI of the copied image, or null if failed.
     */
    private String copyImageToLocalStorage(Uri sourceUri) {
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
            return Uri.fromFile(destFile).toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
