package com.mhike.activities;

import android.content.Intent;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mhike.R;
import com.mhike.adapters.HikeListAdapter;
import com.mhike.database.HikeDao;
import com.mhike.models.Hike;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HikeListActivity extends BaseActivity {

    public static final String EXTRA_HIKE_ID = "extra_hike_id";

    private HikeDao hikeDao;
    private HikeListAdapter adapter;
    private final List<Hike> hikes = new ArrayList<>();
    private android.widget.TextView emptyView;

    // Selection mode variables
    private boolean isSelectionMode = false;
    private final Set<Integer> selectedPositions = new HashSet<>();
    private LinearLayout normalModeButtons;
    private LinearLayout selectionModeBar;
    private CheckBox checkSelectAll;
    private FloatingActionButton fabAddHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_list);

        hikeDao = new HikeDao(this);

        // Initialize views
        normalModeButtons = findViewById(R.id.normalModeButtons);
        selectionModeBar = findViewById(R.id.selectionModeBar);
        checkSelectAll = findViewById(R.id.checkSelectAll);
        fabAddHike = findViewById(R.id.fabAddHike);

        adapter = new HikeListAdapter(this, hikes);
        ListView listView = findViewById(R.id.hikeListView);
        emptyView = findViewById(R.id.emptyHikes);
        listView.setEmptyView(emptyView);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (isSelectionMode) {
                // Toggle selection
                toggleSelection(position);
                updateSelectAllCheckbox();
            } else {
                // Normal mode - open details
                Hike selected = hikes.get(position);
                Intent intent = new Intent(this, HikeDetailsActivity.class);
                intent.putExtra(EXTRA_HIKE_ID, selected.getId());
                startActivity(intent);
            }
        });

        // Floating Action Button
        fabAddHike.setOnClickListener(v -> startActivity(new Intent(this, AddHikeActivity.class)));

        // Normal mode buttons
        MaterialButton btnSearch = findViewById(R.id.btnSearch);
        btnSearch.setOnClickListener(v -> startActivity(new Intent(this, SearchActivity.class)));

        MaterialButton btnSelect = findViewById(R.id.btnSelect);
        btnSelect.setOnClickListener(v -> enterSelectionMode());

        // Selection mode buttons
        checkSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectAll();
            } else {
                clearSelection();
            }
        });

        MaterialButton btnCancelSelection = findViewById(R.id.btnCancelSelection);
        btnCancelSelection.setOnClickListener(v -> exitSelectionMode());

        MaterialButton btnDeleteSelected = findViewById(R.id.btnDeleteSelected);
        btnDeleteSelected.setOnClickListener(v -> confirmDeleteSelected());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikes();
    }

    private void loadHikes() {
        hikes.clear();
        hikes.addAll(hikeDao.getAll());
        adapter.notifyDataSetChanged();
        // EmptyView handles the messaging.
    }

    private void enterSelectionMode() {
        try {
            isSelectionMode = true;
            selectedPositions.clear();

            if (normalModeButtons != null) {
                normalModeButtons.setVisibility(View.GONE);
            }
            if (selectionModeBar != null) {
                selectionModeBar.setVisibility(View.VISIBLE);
            }
            if (fabAddHike != null) {
                fabAddHike.hide(); // Hide FAB in selection mode
            }

            if (adapter != null) {
                adapter.setSelectionMode(true);
                adapter.setSelectedPositions(selectedPositions);
                adapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error entering selection mode: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void exitSelectionMode() {
        try {
            isSelectionMode = false;
            selectedPositions.clear();

            if (checkSelectAll != null) {
                checkSelectAll.setChecked(false);
            }
            if (normalModeButtons != null) {
                normalModeButtons.setVisibility(View.VISIBLE);
            }
            if (selectionModeBar != null) {
                selectionModeBar.setVisibility(View.GONE);
            }
            if (fabAddHike != null) {
                fabAddHike.show(); // Show FAB when exiting selection mode
            }

            if (adapter != null) {
                adapter.setSelectionMode(false);
                adapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error exiting selection mode: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void toggleSelection(int position) {
        if (selectedPositions.contains(position)) {
            selectedPositions.remove(position);
        } else {
            selectedPositions.add(position);
        }
        adapter.notifyDataSetChanged();
    }

    private void selectAll() {
        selectedPositions.clear();
        for (int i = 0; i < hikes.size(); i++) {
            selectedPositions.add(i);
        }
        adapter.notifyDataSetChanged();
    }

    private void clearSelection() {
        selectedPositions.clear();
        adapter.notifyDataSetChanged();
    }

    private void updateSelectAllCheckbox() {
        checkSelectAll.setOnCheckedChangeListener(null); // Temporarily remove listener
        checkSelectAll.setChecked(selectedPositions.size() == hikes.size() && !hikes.isEmpty());
        checkSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectAll();
            } else {
                clearSelection();
            }
        });
    }

    private void confirmDeleteSelected() {
        if (selectedPositions.isEmpty()) {
            Toast.makeText(this, "No hikes selected", Toast.LENGTH_SHORT).show();
            return;
        }

        int count = selectedPositions.size();
        String message = count == 1 ?
            "Delete 1 selected hike?" :
            "Delete " + count + " selected hikes?";

        new AlertDialog.Builder(this)
                .setTitle("Confirm Delete")
                .setMessage(message)
                .setPositiveButton(R.string.dialog_delete_confirm, (DialogInterface dialog, int which) -> {
                    deleteSelected();
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private void deleteSelected() {
        List<Hike> toDelete = new ArrayList<>();
        for (int position : selectedPositions) {
            toDelete.add(hikes.get(position));
        }

        for (Hike hike : toDelete) {
            hikeDao.delete(hike.getId());
        }

        Toast.makeText(this, toDelete.size() + " hike(s) deleted", Toast.LENGTH_SHORT).show();
        exitSelectionMode();
        loadHikes();
    }
}
