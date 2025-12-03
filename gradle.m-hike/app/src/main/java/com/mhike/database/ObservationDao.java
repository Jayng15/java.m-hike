package com.mhike.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.mhike.models.Observation;

import java.util.ArrayList;
import java.util.List;

public class ObservationDao {
    private final DatabaseHelper dbHelper;

    public ObservationDao(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public long insert(Observation observation) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = mapToContentValues(observation);
        return db.insert(DatabaseHelper.TABLE_OBSERVATIONS, null, values);
    }

    public int update(Observation observation) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = mapToContentValues(observation);
        return db.update(
                DatabaseHelper.TABLE_OBSERVATIONS,
                values,
                DatabaseHelper.COL_ID + "=?",
                new String[]{String.valueOf(observation.getId())}
        );
    }

    public int delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
                DatabaseHelper.TABLE_OBSERVATIONS,
                DatabaseHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }

    public int deleteForHike(long hikeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
                DatabaseHelper.TABLE_OBSERVATIONS,
                DatabaseHelper.COL_HIKE_ID + "=?",
                new String[]{String.valueOf(hikeId)}
        );
    }

    public List<Observation> getForHike(long hikeId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Observation> observations = new ArrayList<>();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_OBSERVATIONS,
                null,
                DatabaseHelper.COL_HIKE_ID + "=?",
                new String[]{String.valueOf(hikeId)},
                null,
                null,
                DatabaseHelper.COL_TIMESTAMP + " DESC"
        )) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    observations.add(mapFromCursor(cursor));
                }
            }
        }
        return observations;
    }

    public Observation getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_OBSERVATIONS,
                null,
                DatabaseHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                return mapFromCursor(cursor);
            }
        }
        return null;
    }

    private ContentValues mapToContentValues(Observation observation) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_HIKE_ID, observation.getHikeId());
        values.put(DatabaseHelper.COL_OBSERVATION_TEXT, observation.getObservationText());
        values.put(DatabaseHelper.COL_TIMESTAMP, observation.getTimestamp());
        values.put(DatabaseHelper.COL_COMMENTS, observation.getComments());
        values.put(DatabaseHelper.COL_OBS_PHOTO_URI, observation.getPhotoUri());
        return values;
    }

    private Observation mapFromCursor(Cursor cursor) {
        Observation obs = new Observation();
        obs.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)));
        obs.setHikeId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_HIKE_ID)));
        obs.setObservationText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_OBSERVATION_TEXT)));
        obs.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TIMESTAMP)));
        obs.setComments(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COMMENTS)));
        int photoIdx = cursor.getColumnIndex(DatabaseHelper.COL_OBS_PHOTO_URI);
        if (photoIdx >= 0) {
            obs.setPhotoUri(cursor.getString(photoIdx));
        }
        return obs;
    }
}
