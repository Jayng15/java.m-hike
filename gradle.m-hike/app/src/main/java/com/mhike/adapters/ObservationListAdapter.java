package com.mhike.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;
import com.mhike.R;
import com.mhike.models.Observation;

import java.io.InputStream;
import java.util.List;

public class ObservationListAdapter extends ArrayAdapter<Observation> {

    public ObservationListAdapter(Context context, List<Observation> observations) {
        super(context, 0, observations);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_observation, parent, false);
        }

        Observation obs = getItem(position);
        TextView textView = convertView.findViewById(R.id.observationText);
        TextView timestampView = convertView.findViewById(R.id.observationTimestamp);
        TextView commentsView = convertView.findViewById(R.id.observationComments);

        // Photo thumbnail views
        MaterialCardView photoCard = convertView.findViewById(R.id.photoCard);
        MaterialCardView placeholderCard = convertView.findViewById(R.id.placeholderCard);
        ImageView thumbnail = convertView.findViewById(R.id.observationThumbnail);

        if (obs != null) {
            textView.setText(obs.getObservationText());
            timestampView.setText(obs.getTimestamp());

            // Show comments if available
            if (obs.getComments() != null && !obs.getComments().isEmpty()) {
                commentsView.setText(obs.getComments());
                commentsView.setVisibility(View.VISIBLE);
            } else {
                commentsView.setVisibility(View.GONE);
            }

            // Load photo thumbnail if available
            try {
                if (obs.getPhotoUri() != null && !obs.getPhotoUri().isEmpty()) {
                    Uri photoUri = Uri.parse(obs.getPhotoUri());
                    boolean photoLoaded = false;

                    // Use InputStream approach which works for all URI types (Google Drive, local files, etc.)
                    try {
                        InputStream inputStream = getContext().getContentResolver().openInputStream(photoUri);
                        if (inputStream != null) {
                            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                            inputStream.close();

                            if (bitmap != null) {
                                thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
                                thumbnail.setImageBitmap(bitmap);
                                photoLoaded = true;
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    if (photoLoaded) {
                        photoCard.setVisibility(View.VISIBLE);
                        placeholderCard.setVisibility(View.GONE);
                    } else {
                        photoCard.setVisibility(View.GONE);
                        placeholderCard.setVisibility(View.VISIBLE);
                    }
                } else {
                    // No photo, show placeholder
                    photoCard.setVisibility(View.GONE);
                    placeholderCard.setVisibility(View.VISIBLE);
                }
            } catch (Exception e) {
                // Any error, show placeholder
                photoCard.setVisibility(View.GONE);
                placeholderCard.setVisibility(View.VISIBLE);
                e.printStackTrace();
            }
        }
        return convertView;
    }
}
