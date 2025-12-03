package com.mhike.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "mhike.db";
    public static final int DATABASE_VERSION = 2;

    public static final String TABLE_HIKES = "Hikes";
    public static final String TABLE_OBSERVATIONS = "Observations";

    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_LOCATION = "location";
    public static final String COL_DATE = "date";
    public static final String COL_PARKING = "parkingAvailable";
    public static final String COL_LENGTH = "length";
    public static final String COL_DIFFICULTY = "difficulty";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_CUSTOM1 = "customField1";
    public static final String COL_CUSTOM2 = "customField2";
    public static final String COL_PHOTO_URI = "photoUri";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";

    public static final String COL_HIKE_ID = "hikeId";
    public static final String COL_OBSERVATION_TEXT = "observationText";
    public static final String COL_TIMESTAMP = "timestamp";
    public static final String COL_COMMENTS = "comments";
    public static final String COL_OBS_PHOTO_URI = "photoUri";

    private static final String CREATE_HIKES =
            "CREATE TABLE IF NOT EXISTS " + TABLE_HIKES + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COL_NAME + " TEXT NOT NULL," +
                    COL_LOCATION + " TEXT NOT NULL," +
                    COL_DATE + " TEXT NOT NULL," +
                    COL_PARKING + " INTEGER NOT NULL," +
                    COL_LENGTH + " TEXT NOT NULL," +
                    COL_DIFFICULTY + " TEXT NOT NULL," +
                    COL_DESCRIPTION + " TEXT," +
                    COL_CUSTOM1 + " TEXT," +
                    COL_CUSTOM2 + " TEXT," +
                    COL_PHOTO_URI + " TEXT," +
                    COL_LATITUDE + " REAL," +
                    COL_LONGITUDE + " REAL" +
                    ");";

    private static final String CREATE_OBSERVATIONS =
            "CREATE TABLE IF NOT EXISTS " + TABLE_OBSERVATIONS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COL_HIKE_ID + " INTEGER NOT NULL," +
                    COL_OBSERVATION_TEXT + " TEXT NOT NULL," +
                    COL_TIMESTAMP + " TEXT NOT NULL," +
                    COL_COMMENTS + " TEXT," +
                    COL_OBS_PHOTO_URI + " TEXT," +
                    "FOREIGN KEY (" + COL_HIKE_ID + ") REFERENCES " + TABLE_HIKES + "(" + COL_ID + ") ON DELETE CASCADE" +
                    ");";

    private static final String INDEX_HIKE_NAME =
            "CREATE INDEX IF NOT EXISTS idx_hike_name ON " + TABLE_HIKES + " (" + COL_NAME + ");";
    private static final String INDEX_HIKE_LOCATION =
            "CREATE INDEX IF NOT EXISTS idx_hike_location ON " + TABLE_HIKES + " (" + COL_LOCATION + ");";
    private static final String INDEX_OBSERVATION_HIKE =
            "CREATE INDEX IF NOT EXISTS idx_observation_hikeId ON " + TABLE_OBSERVATIONS + " (" + COL_HIKE_ID + ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_HIKES);
        db.execSQL(CREATE_OBSERVATIONS);
        db.execSQL(INDEX_HIKE_NAME);
        db.execSQL(INDEX_HIKE_LOCATION);
        db.execSQL(INDEX_OBSERVATION_HIKE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_HIKES + " ADD COLUMN " + COL_PHOTO_URI + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_HIKES + " ADD COLUMN " + COL_LATITUDE + " REAL");
            db.execSQL("ALTER TABLE " + TABLE_HIKES + " ADD COLUMN " + COL_LONGITUDE + " REAL");
            db.execSQL("ALTER TABLE " + TABLE_OBSERVATIONS + " ADD COLUMN " + COL_OBS_PHOTO_URI + " TEXT");
        } else {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
            onCreate(db);
        }
    }
}
