package com.mhike.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.mhike.R;
import com.mhike.database.ObservationDao;
import com.mhike.models.Observation;
import com.mhike.utils.ValidationUtils;

import java.io.InputStream;

public class EditObservationActivity extends BaseActivity {

    public static final String EXTRA_OBSERVATION_ID = "extra_observation_id";

    private long observationId;
    private Observation observation;
    private ObservationDao observationDao;

    private EditText inputText;
    private EditText inputTimestamp;
    private EditText inputComments;
    private ImageView photoPreview;
    private FrameLayout photoPreviewContainer;
    private Button btnRemovePhoto;
    private String selectedPhotoUri;

    private final ActivityResultLauncher<String> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    try {
                        // Try to take persistable permission (works for local files)
                        getContentResolver().takePersistableUriPermission(uri,
                                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_observation);

        observationId = getIntent().getLongExtra(EXTRA_OBSERVATION_ID, -1);
        if (observationId == -1) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        observationDao = new ObservationDao(this);
        observation = observationDao.getById(observationId);
        if (observation == null) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        inputText = findViewById(R.id.inputObservationText);
        inputTimestamp = findViewById(R.id.inputTimestamp);
        inputComments = findViewById(R.id.inputComments);
        photoPreview = findViewById(R.id.photoPreview);
        photoPreviewContainer = findViewById(R.id.photoPreviewContainer);
        btnRemovePhoto = findViewById(R.id.btnRemovePhoto);

        Button btnAttachPhoto = findViewById(R.id.btnAttachPhoto);
        btnAttachPhoto.setOnClickListener(v -> photoPickerLauncher.launch("image/*"));

        btnRemovePhoto.setOnClickListener(v -> removePhoto());

        populateFields();

        Button btnUpdate = findViewById(R.id.btnUpdateObservation);
        Button btnDelete = findViewById(R.id.btnDeleteObservation);

        btnUpdate.setOnClickListener(v -> updateObservation());
        btnDelete.setOnClickListener(v -> deleteObservation());
    }

    private void populateFields() {
        try {
            inputText.setText(observation.getObservationText());
            inputTimestamp.setText(observation.getTimestamp());
            inputComments.setText(observation.getComments());
            selectedPhotoUri = observation.getPhotoUri();

            if (selectedPhotoUri != null && !selectedPhotoUri.isEmpty()) {
                try {
                    setPhotoPreview(Uri.parse(selectedPhotoUri));
                } catch (Exception e) {
                    e.printStackTrace();
                    selectedPhotoUri = null;
                    photoPreviewContainer.setVisibility(View.GONE);
                }
            } else {
                photoPreviewContainer.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading observation data: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void updateObservation() {
        if (!ValidationUtils.requireNotEmpty(inputText, "Observation is required")) return;

        observation.setObservationText(inputText.getText().toString().trim());
        observation.setTimestamp(inputTimestamp.getText().toString().trim());
        observation.setComments(inputComments.getText().toString().trim());
        observation.setPhotoUri(selectedPhotoUri);

        int rows = observationDao.update(observation);
        if (rows > 0) {
            Toast.makeText(this, R.string.msg_observation_updated, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.msg_observation_update_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteObservation() {
        int rows = observationDao.delete(observationId);
        if (rows > 0) {
            Toast.makeText(this, R.string.msg_observation_deleted, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.msg_observation_delete_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void setPhotoPreview(Uri uri) {
        try {
            // Ensure CENTER_CROP scale type first
            photoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);

            // Use InputStream approach which works for all URI types
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                inputStream.close();

                if (bitmap != null) {
                    photoPreview.setImageBitmap(bitmap);
                    photoPreviewContainer.setVisibility(View.VISIBLE);
                } else {
                    Toast.makeText(this, "Failed to decode photo", Toast.LENGTH_SHORT).show();
                    photoPreviewContainer.setVisibility(View.GONE);
                }
            } else {
                Toast.makeText(this, "Failed to open photo", Toast.LENGTH_SHORT).show();
                photoPreviewContainer.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load photo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            photoPreviewContainer.setVisibility(View.GONE);
        }
    }

    private void removePhoto() {
        selectedPhotoUri = null;
        photoPreview.setImageDrawable(null);
        photoPreviewContainer.setVisibility(View.GONE);
    }

    /**
     * Copy image from cloud storage (like Google Drive) to local app storage.
     * Returns the file:// URI of the copied image, or null if failed.
     */
    private String copyImageToLocalStorage(Uri sourceUri) {
        try {
            // Create a unique filename
            String filename = "observation_photo_" + System.currentTimeMillis() + ".jpg";
            java.io.File destFile = new java.io.File(getFilesDir(), filename);

            // Open input stream from source URI
            InputStream inputStream = getContentResolver().openInputStream(sourceUri);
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
