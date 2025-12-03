package com.mhike.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.mhike.R;

/**
 * Base Activity class for M-Hike app.
 * All activities should extend this class to inherit common functionality.
 * Currently provides:
 * - Logo in ActionBar (replaces text title)
 * - Consistent branding across all screens
 */
public class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Note: Don't call setContentView here - let child activities do it
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        // Configure ActionBar with logo after content view is set
        setupActionBarLogo();
    }

    /**
     * Sets up the ActionBar to display the M-Hike logo centered.
     * This provides consistent branding across all screens.
     * Also enables back button for all screens except MainActivity and HikeListActivity.
     */
    private void setupActionBarLogo() {
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            // Disable default title and home icon
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setDisplayShowHomeEnabled(false);

            // Enable back button for all activities except main screens
            String activityName = getClass().getSimpleName();
            boolean isMainScreen = activityName.equals("MainActivity") ||
                                   activityName.equals("HikeListActivity");

            if (!isMainScreen) {
                actionBar.setDisplayHomeAsUpEnabled(true);
            }

            // Set custom centered logo view
            actionBar.setDisplayShowCustomEnabled(true);
            LayoutInflater inflater = LayoutInflater.from(this);
            View customView = inflater.inflate(R.layout.actionbar_logo, null);

            ActionBar.LayoutParams layoutParams = new ActionBar.LayoutParams(
                ActionBar.LayoutParams.MATCH_PARENT,
                ActionBar.LayoutParams.MATCH_PARENT
            );
            actionBar.setCustomView(customView, layoutParams);
        }
    }

    /**
     * Handle back button click in ActionBar
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Just finish this activity to go back
        return true;
    }

    /**
     * Optional: Call this method in child activities if you want to show text title
     * instead of logo on specific screens.
     */
    protected void showTitleInsteadOfLogo(String title) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayUseLogoEnabled(false);
            getSupportActionBar().setTitle(title);
        }
    }
}
