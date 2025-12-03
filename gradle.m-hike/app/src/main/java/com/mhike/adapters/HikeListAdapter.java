package com.mhike.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;
import com.mhike.R;
import com.mhike.models.Hike;

import java.util.List;
import java.util.Set;

public class HikeListAdapter extends ArrayAdapter<Hike> {

    private boolean isSelectionMode = false;
    private Set<Integer> selectedPositions;

    public HikeListAdapter(Context context, List<Hike> hikes) {
        super(context, 0, hikes);
    }

    public void setSelectionMode(boolean selectionMode) {
        this.isSelectionMode = selectionMode;
    }

    public void setSelectedPositions(Set<Integer> positions) {
        this.selectedPositions = positions;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_hike, parent, false);
        }

        Hike hike = getItem(position);
        TextView nameView = convertView.findViewById(R.id.hikeName);
        TextView locationView = convertView.findViewById(R.id.hikeLocation);
        TextView detailView = convertView.findViewById(R.id.hikeDetail);
        CheckBox checkbox = convertView.findViewById(R.id.hikeCheckbox);

        // Photo thumbnail views
        MaterialCardView photoCard = convertView.findViewById(R.id.photoCard);
        MaterialCardView placeholderCard = convertView.findViewById(R.id.placeholderCard);
        ImageView thumbnail = convertView.findViewById(R.id.hikeThumbnail);

        if (hike != null) {
            nameView.setText(hike.getName());
            locationView.setText(hike.getLocation());
            String detail = hike.getDate() + " • " + hike.getDifficulty();
            detailView.setText(detail);

            // Load photo thumbnail if available
            try {
                if (hike.getPhotoUri() != null && !hike.getPhotoUri().isEmpty()) {
                    Uri photoUri = Uri.parse(hike.getPhotoUri());
                    thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);

                    boolean imageLoaded = false;

                    // For content:// URIs (including Google Drive), try to load using ContentResolver
                    if (photoUri.getScheme() != null && photoUri.getScheme().equals("content")) {
                        try {
                            // Try to get a Bitmap from the ContentResolver
                            android.graphics.Bitmap bitmap = android.provider.MediaStore.Images.Media.getBitmap(
                                getContext().getContentResolver(), photoUri);

                            if (bitmap != null) {
                                thumbnail.setImageBitmap(bitmap);
                                imageLoaded = true;
                            }
                        } catch (Exception e) {
                            // Fall through to try setImageURI
                            e.printStackTrace();
                        }
                    }

                    // For file:// URIs or as fallback, try setImageURI
                    if (!imageLoaded) {
                        thumbnail.setImageURI(photoUri);
                        imageLoaded = thumbnail.getDrawable() != null;
                    }

                    // Show appropriate container
                    if (imageLoaded) {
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
                e.printStackTrace(); // Log the error for debugging
            }
        }

        // Handle selection mode
        if (isSelectionMode) {
            checkbox.setVisibility(View.VISIBLE);
            checkbox.setChecked(selectedPositions != null && selectedPositions.contains(position));
        } else {
            checkbox.setVisibility(View.GONE);
        }

        return convertView;
    }
}
