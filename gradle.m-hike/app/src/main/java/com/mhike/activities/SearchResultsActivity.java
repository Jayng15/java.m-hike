package com.mhike.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mhike.R;
import com.mhike.adapters.HikeListAdapter;
import com.mhike.database.HikeDao;
import com.mhike.models.Hike;

import java.util.ArrayList;
import java.util.List;

public class SearchResultsActivity extends BaseActivity {

    private HikeDao hikeDao;
    private HikeListAdapter adapter;
    private final List<Hike> results = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_results);

        hikeDao = new HikeDao(this);
        adapter = new HikeListAdapter(this, results);
        ListView listView = findViewById(R.id.searchResultsList);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Hike selected = results.get(position);
            Intent intent = new Intent(this, HikeDetailsActivity.class);
            intent.putExtra(HikeListActivity.EXTRA_HIKE_ID, selected.getId());
            startActivity(intent);
        });

        runSearch();
    }

    private void runSearch() {
        Intent intent = getIntent();
        String name = intent.getStringExtra(SearchActivity.EXTRA_NAME);
        String location = intent.getStringExtra(SearchActivity.EXTRA_LOCATION);
        String date = intent.getStringExtra(SearchActivity.EXTRA_DATE);
        String length = intent.getStringExtra(SearchActivity.EXTRA_LENGTH);

        results.clear();
        if (name != null && !name.isEmpty() && (location == null || location.isEmpty()) && (date == null || date.isEmpty()) && (length == null || length.isEmpty())) {
            results.addAll(hikeDao.searchByName(name));
        } else {
            results.addAll(hikeDao.advancedSearch(name, location, date, length));
        }
        adapter.notifyDataSetChanged();

        if (results.isEmpty()) {
            Toast.makeText(this, R.string.msg_no_results, Toast.LENGTH_SHORT).show();
        }
    }
}
