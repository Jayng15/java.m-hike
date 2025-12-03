package com.mhike.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import com.mhike.R;
import com.mhike.database.HikeDao;
import com.mhike.models.Hike;

public class HikeDetailsActivity extends BaseActivity {

    private HikeDao hikeDao;
    private Hike hike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_details);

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

        bindData();
        setupActions();
    }

    private void bindData() {
        ((TextView) findViewById(R.id.detailName)).setText(hike.getName());
        ((TextView) findViewById(R.id.detailLocation)).setText(getString(R.string.label_location, hike.getLocation()));
        ((TextView) findViewById(R.id.detailDate)).setText(getString(R.string.label_date, hike.getDate()));
        ((TextView) findViewById(R.id.detailParking)).setText(getString(R.string.label_parking, (hike.getParkingAvailable() == 1 ? "Yes" : "No")));
        ((TextView) findViewById(R.id.detailLength)).setText(getString(R.string.label_length, hike.getLength()));
        ((TextView) findViewById(R.id.detailDifficulty)).setText(getString(R.string.label_difficulty, hike.getDifficulty()));
        ((TextView) findViewById(R.id.detailDescription)).setText(getString(R.string.label_description, emptySafe(hike.getDescription())));
        ((TextView) findViewById(R.id.detailCustom1)).setText(getString(R.string.label_custom1, emptySafe(hike.getCustomField1())));
        ((TextView) findViewById(R.id.detailCustom2)).setText(getString(R.string.label_custom2, emptySafe(hike.getCustomField2())));
        if (hike.getLatitude() != null && hike.getLongitude() != null) {
            ((TextView) findViewById(R.id.detailLatLng)).setText(getString(R.string.label_lat_lng,
                    String.format("%.5f", hike.getLatitude()), String.format("%.5f", hike.getLongitude())));
        }
        // Handle photo display
        android.view.View photoContainer = findViewById(R.id.photoContainer);
        android.view.View photoPlaceholder = findViewById(R.id.photoPlaceholder);
        ImageView photo = findViewById(R.id.detailPhoto);

        if (hike.getPhotoUri() != null && !hike.getPhotoUri().isEmpty()) {
            try {
                Uri photoUri = Uri.parse(hike.getPhotoUri());

                // For content:// URIs (including Google Drive), try to load using ContentResolver
                if (photoUri.getScheme() != null && photoUri.getScheme().equals("content")) {
                    try {
                        // Try to get a Bitmap from the ContentResolver
                        android.graphics.Bitmap bitmap = android.provider.MediaStore.Images.Media.getBitmap(
                            getContentResolver(), photoUri);

                        if (bitmap != null) {
                            photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            photo.setImageBitmap(bitmap);
                            photoContainer.setVisibility(android.view.View.VISIBLE);
                            photoPlaceholder.setVisibility(android.view.View.GONE);
                            return;
                        }
                    } catch (Exception e) {
                        // Fall through to try setImageURI
                        e.printStackTrace();
                    }
                }

                // For file:// URIs or as fallback, try setImageURI
                try {
                    getContentResolver().takePersistableUriPermission(photoUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException e) {
                    // Permission might already be taken or not available
                }

                // Set scale type and load image
                photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
                photo.setImageURI(photoUri);

                // Check if image actually loaded
                if (photo.getDrawable() != null) {
                    // Show photo, hide placeholder
                    photoContainer.setVisibility(android.view.View.VISIBLE);
                    photoPlaceholder.setVisibility(android.view.View.GONE);
                } else {
                    // Image didn't load, show placeholder
                    photoContainer.setVisibility(android.view.View.GONE);
                    photoPlaceholder.setVisibility(android.view.View.VISIBLE);
                }
            } catch (Exception e) {
                // If image loading fails, show placeholder
                e.printStackTrace();
                photoContainer.setVisibility(android.view.View.GONE);
                photoPlaceholder.setVisibility(android.view.View.VISIBLE);
            }
        } else {
            // No photo URI, show placeholder
            photoContainer.setVisibility(android.view.View.GONE);
            photoPlaceholder.setVisibility(android.view.View.VISIBLE);
        }
    }

    private String emptySafe(String value) {
        return value == null || value.isEmpty() ? "-" : value;
    }

    private void setupActions() {
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnObservations = findViewById(R.id.btnObservations);
        Button btnMap = findViewById(R.id.btnMap);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(HikeDetailsActivity.this, EditHikeActivity.class);
            intent.putExtra(HikeListActivity.EXTRA_HIKE_ID, hike.getId());
            Toast.makeText(this, "Opening edit for hike ID: " + hike.getId(), Toast.LENGTH_SHORT).show();
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> confirmDelete());

        btnObservations.setOnClickListener(v -> {
            Intent intent = new Intent(this, ObservationListActivity.class);
            intent.putExtra(ObservationListActivity.EXTRA_HIKE_ID, hike.getId());
            startActivity(intent);
        });

        btnMap.setOnClickListener(v -> openInMap());
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete hike")
                .setMessage(R.string.dialog_delete_hike_message)
                .setPositiveButton(R.string.dialog_delete_confirm, (DialogInterface dialog, int which) -> {
                    hikeDao.delete(hike.getId());
                    Toast.makeText(this, R.string.msg_hike_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private void openInMap() {
        Intent mapIntent;
        if (hike.getLatitude() != null && hike.getLongitude() != null) {
            // Use coordinates with location name as label
            String uri = "geo:" + hike.getLatitude() + "," + hike.getLongitude() + "?q=" + hike.getLatitude() + "," + hike.getLongitude() + "(" + Uri.encode(hike.getLocation()) + ")";
            mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        } else {
            // Search by location name only
            mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(hike.getLocation())));
        }
        startActivity(mapIntent);
    }
}
