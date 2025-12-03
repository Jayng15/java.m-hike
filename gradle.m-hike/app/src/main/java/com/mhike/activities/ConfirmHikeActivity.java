package com.mhike.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.mhike.R;
import com.mhike.database.HikeDao;
import com.mhike.models.Hike;

import java.io.InputStream;

public class ConfirmHikeActivity extends BaseActivity {

    private Hike hike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_hike);

        hike = AddHikeActivity.getHikeFromIntent(getIntent());
        if (hike == null) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindData();
        setupActions();
    }

    private void bindData() {
        ((TextView) findViewById(R.id.confirmName)).setText(hike.getName());
        ((TextView) findViewById(R.id.confirmLocation)).setText(getString(R.string.label_location, hike.getLocation()));
        ((TextView) findViewById(R.id.confirmDate)).setText(getString(R.string.label_date, hike.getDate()));
        ((TextView) findViewById(R.id.confirmParking)).setText(getString(R.string.label_parking, (hike.getParkingAvailable() == 1 ? "Yes" : "No")));
        ((TextView) findViewById(R.id.confirmLength)).setText(getString(R.string.label_length, hike.getLength()));
        ((TextView) findViewById(R.id.confirmDifficulty)).setText(getString(R.string.label_difficulty, hike.getDifficulty()));
        ((TextView) findViewById(R.id.confirmDescription)).setText(getString(R.string.label_description, emptySafe(hike.getDescription())));
        ((TextView) findViewById(R.id.confirmCustom1)).setText(getString(R.string.label_custom1, emptySafe(hike.getCustomField1())));
        ((TextView) findViewById(R.id.confirmCustom2)).setText(getString(R.string.label_custom2, emptySafe(hike.getCustomField2())));

        if (hike.getLatitude() != null && hike.getLongitude() != null) {
            ((TextView) findViewById(R.id.confirmLatLng)).setText(getString(R.string.label_lat_lng,
                    String.format("%.5f", hike.getLatitude()), String.format("%.5f", hike.getLongitude())));
        }

        // Load photo with robust InputStream approach
        if (hike.getPhotoUri() != null && !hike.getPhotoUri().isEmpty()) {
            loadPhoto(hike.getPhotoUri());
        }
    }

    private void loadPhoto(String photoUriString) {
        try {
            Uri photoUri = Uri.parse(photoUriString);
            InputStream inputStream = getContentResolver().openInputStream(photoUri);

            if (inputStream != null) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                inputStream.close();

                if (bitmap != null) {
                    ImageView photoView = findViewById(R.id.confirmPhoto);
                    FrameLayout photoContainer = findViewById(R.id.photoContainer);

                    photoView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    photoView.setImageBitmap(bitmap);
                    photoContainer.setVisibility(View.VISIBLE);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Silently fail - photo container remains hidden
        }
    }

    private String emptySafe(String value) {
        return value == null || value.isEmpty() ? "-" : value;
    }

    private void setupActions() {
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnConfirm = findViewById(R.id.btnConfirm);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddHikeActivity.class);
            AddHikeActivity.putHikeIntoIntent(hike, intent);
            startActivity(intent);
            finish();
        });

        btnConfirm.setOnClickListener(v -> {
            HikeDao hikeDao = new HikeDao(this);
            long id = hikeDao.insert(hike);
            if (id > 0) {
                Toast.makeText(this, R.string.msg_hike_saved, Toast.LENGTH_SHORT).show();
                Intent toList = new Intent(this, HikeListActivity.class);
                toList.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(toList);
                finish();
            } else {
                Toast.makeText(this, R.string.msg_hike_save_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
