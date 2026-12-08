package com.example.chromapulse;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScoreDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "chromapulse.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "scores";

    public ScoreDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "player TEXT NOT NULL, "
                + "score INTEGER NOT NULL, "
                + "mode TEXT, "
                + "date TEXT)");
        // Sample rows so the list is not empty the first time
        insert(db, "Demo Player", 12, "Word", "01 Dec 2026, 10:00");
        insert(db, "Demo Player", 7, "Ink", "01 Dec 2026, 10:10");
        insert(db, "Demo Player", 18, "Word", "02 Dec 2026, 18:30");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private void insert(SQLiteDatabase db, String player, int score, String mode, String date) {
        ContentValues v = new ContentValues();
        v.put("player", player);
        v.put("score", score);
        v.put("mode", mode);
        v.put("date", date);
        db.insert(TABLE, null, v);
    }

    // ---------- CREATE ----------
    public void addScore(String player, int score, String mode) {
        String date = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                .format(new Date());
        insert(getWritableDatabase(), player, score, mode, date);
    }

    // ---------- UPDATE ----------
    public void updatePlayer(int id, String player) {
        ContentValues v = new ContentValues();
        v.put("player", player);
        getWritableDatabase().update(TABLE, v, "id=?", new String[]{String.valueOf(id)});
    }

    // ---------- DELETE ----------
    public void deleteScore(int id) {
        getWritableDatabase().delete(TABLE, "id=?", new String[]{String.valueOf(id)});
    }

    public void clearAll() {
        getWritableDatabase().delete(TABLE, null, null);
    }

    // ---------- READ ----------
    public int getBest() {
        Cursor c = getReadableDatabase().rawQuery("SELECT MAX(score) FROM " + TABLE, null);
        int best = 0;
        if (c.moveToFirst()) best = c.getInt(0);
        c.close();
        return best;
    }

    public int getCount() {
        return (int) DatabaseUtils.queryNumEntries(getReadableDatabase(), TABLE);
    }

    /** topOnly = true: best 5 scores. false: all scores, newest first. */
    public List<Score> getScores(boolean topOnly) {
        List<Score> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE, null, null, null, null, null,
                topOnly ? "score DESC" : "id DESC", topOnly ? "5" : null);
        while (c.moveToNext()) {
            list.add(new Score(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("player")),
                    c.getInt(c.getColumnIndexOrThrow("score")),
                    c.getString(c.getColumnIndexOrThrow("mode")),
                    c.getString(c.getColumnIndexOrThrow("date"))));
        }
        c.close();
        return list;
    }
}