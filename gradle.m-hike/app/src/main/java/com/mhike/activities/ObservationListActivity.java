package com.mhike.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mhike.R;
import com.mhike.adapters.ObservationListAdapter;
import com.mhike.database.ObservationDao;
import com.mhike.models.Observation;

import java.util.ArrayList;
import java.util.List;

public class ObservationListActivity extends BaseActivity {

    public static final String EXTRA_HIKE_ID = "extra_hike_id";

    private ObservationDao observationDao;
    private ObservationListAdapter adapter;
    private final List<Observation> observations = new ArrayList<>();
    private long hikeId;
    private android.widget.TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observation_list);

        hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1);
        if (hikeId == -1) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        observationDao = new ObservationDao(this);

        adapter = new ObservationListAdapter(this, observations);
        ListView listView = findViewById(R.id.observationListView);
        emptyView = findViewById(R.id.emptyObservations);
        listView.setEmptyView(emptyView);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Observation selected = observations.get(position);
            Intent intent = new Intent(this, EditObservationActivity.class);
            intent.putExtra(EditObservationActivity.EXTRA_OBSERVATION_ID, selected.getId());
            startActivity(intent);
        });

        Button btnAdd = findViewById(R.id.btnAddObservation);
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddObservationActivity.class);
            intent.putExtra(AddObservationActivity.EXTRA_HIKE_ID, hikeId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadObservations();
    }

    private void loadObservations() {
        observations.clear();
        observations.addAll(observationDao.getForHike(hikeId));
        adapter.notifyDataSetChanged();
        // EmptyView handles the messaging.
    }
}
