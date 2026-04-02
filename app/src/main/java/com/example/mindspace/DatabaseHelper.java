package com.example.mindspace;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, "MindSpaceLocal.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create a simple table for local notes or high scores
        db.execSQL("CREATE TABLE local_data (id INTEGER PRIMARY KEY, note TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS local_data");
        onCreate(db);
    }

    public void addNote(String note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("note", note);
        db.insert("local_data", null, values);
        db.close();
    }
}