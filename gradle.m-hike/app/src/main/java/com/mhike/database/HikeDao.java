package com.mhike.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.mhike.models.Hike;

import java.util.ArrayList;
import java.util.List;

public class HikeDao {
    private final DatabaseHelper dbHelper;

    public HikeDao(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public long insert(Hike hike) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = mapToContentValues(hike);
        return db.insert(DatabaseHelper.TABLE_HIKES, null, values);
    }

    public int update(Hike hike) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = mapToContentValues(hike);
        return db.update(DatabaseHelper.TABLE_HIKES, values, DatabaseHelper.COL_ID + "=?", new String[]{String.valueOf(hike.getId())});
    }

    public int delete(long hikeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_HIKES, DatabaseHelper.COL_ID + "=?", new String[]{String.valueOf(hikeId)});
    }

    public int deleteAll() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_HIKES, null, null);
    }

    public Hike getById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_HIKES,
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

    public List<Hike> getAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Hike> hikes = new ArrayList<>();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_HIKES,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COL_DATE + " DESC"
        )) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    hikes.add(mapFromCursor(cursor));
                }
            }
        }
        return hikes;
    }

    public List<Hike> searchByName(String query) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Hike> hikes = new ArrayList<>();
        String selection = DatabaseHelper.COL_NAME + " LIKE ?";
        String[] args = new String[]{"%" + query + "%"};
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_HIKES,
                null,
                selection,
                args,
                null,
                null,
                DatabaseHelper.COL_NAME + " COLLATE NOCASE ASC"
        )) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    hikes.add(mapFromCursor(cursor));
                }
            }
        }
        return hikes;
    }

    public List<Hike> advancedSearch(String name, String location, String date, String length) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<String> selectionParts = new ArrayList<>();
        List<String> args = new ArrayList<>();

        if (name != null && !name.isEmpty()) {
            selectionParts.add(DatabaseHelper.COL_NAME + " LIKE ?");
            args.add("%" + name + "%");
        }
        if (location != null && !location.isEmpty()) {
            selectionParts.add(DatabaseHelper.COL_LOCATION + " LIKE ?");
            args.add("%" + location + "%");
        }
        if (date != null && !date.isEmpty()) {
            selectionParts.add(DatabaseHelper.COL_DATE + " = ?");
            args.add(date);
        }
        if (length != null && !length.isEmpty()) {
            selectionParts.add(DatabaseHelper.COL_LENGTH + " = ?");
            args.add(length);
        }

        String selection = selectionParts.isEmpty() ? null : String.join(" AND ", selectionParts);
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        List<Hike> hikes = new ArrayList<>();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_HIKES,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseHelper.COL_NAME + " COLLATE NOCASE ASC"
        )) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    hikes.add(mapFromCursor(cursor));
                }
            }
        }
        return hikes;
    }

    private ContentValues mapToContentValues(Hike hike) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_NAME, hike.getName());
        values.put(DatabaseHelper.COL_LOCATION, hike.getLocation());
        values.put(DatabaseHelper.COL_DATE, hike.getDate());
        values.put(DatabaseHelper.COL_PARKING, hike.getParkingAvailable());
        values.put(DatabaseHelper.COL_LENGTH, hike.getLength());
        values.put(DatabaseHelper.COL_DIFFICULTY, hike.getDifficulty());
        values.put(DatabaseHelper.COL_DESCRIPTION, hike.getDescription());
        values.put(DatabaseHelper.COL_CUSTOM1, hike.getCustomField1());
        values.put(DatabaseHelper.COL_CUSTOM2, hike.getCustomField2());
        values.put(DatabaseHelper.COL_PHOTO_URI, hike.getPhotoUri());
        if (hike.getLatitude() != null) {
            values.put(DatabaseHelper.COL_LATITUDE, hike.getLatitude());
        } else {
            values.putNull(DatabaseHelper.COL_LATITUDE);
        }
        if (hike.getLongitude() != null) {
            values.put(DatabaseHelper.COL_LONGITUDE, hike.getLongitude());
        } else {
            values.putNull(DatabaseHelper.COL_LONGITUDE);
        }
        return values;
    }

    private Hike mapFromCursor(Cursor cursor) {
        Hike hike = new Hike();
        hike.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)));
        hike.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME)));
        hike.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LOCATION)));
        hike.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE)));
        hike.setParkingAvailable(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PARKING)));
        hike.setLength(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LENGTH)));
        hike.setDifficulty(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DIFFICULTY)));
        hike.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESCRIPTION)));
        hike.setCustomField1(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CUSTOM1)));
        hike.setCustomField2(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CUSTOM2)));
        int photoIdx = cursor.getColumnIndex(DatabaseHelper.COL_PHOTO_URI);
        if (photoIdx >= 0) {
            hike.setPhotoUri(cursor.getString(photoIdx));
        }
        int latIdx = cursor.getColumnIndex(DatabaseHelper.COL_LATITUDE);
        if (latIdx >= 0 && !cursor.isNull(latIdx)) {
            hike.setLatitude(cursor.getDouble(latIdx));
        }
        int lngIdx = cursor.getColumnIndex(DatabaseHelper.COL_LONGITUDE);
        if (lngIdx >= 0 && !cursor.isNull(lngIdx)) {
            hike.setLongitude(cursor.getDouble(lngIdx));
        }
        return hike;
    }
}
