package com.example.scoreboard;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class PlayerDBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Scoreboard.db";
    private static final int DATABASE_VERSION = 1;

    // Table and columns
    private static final String TABLE_PLAYERS = "players";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_SCORE = "score";

    public PlayerDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_PLAYERS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_SCORE + " INTEGER NOT NULL" +
                ")";
        db.execSQL(query);
        Log.d("Scoreboard", "Table created: " + TABLE_PLAYERS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLAYERS);
        onCreate(db);
        Log.d("Scoreboard", "Upgraded DB from version " + oldVersion + " to " + newVersion);
    }

    // CRUD: Add player
    public long addPlayer(Player player) {
        Log.d("Scoreboard", "Adding player: " + player.getName() + " with score: " + player.getScore());
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NAME, player.getName());
        cv.put(COLUMN_SCORE, player.getScore());
        long rowId = db.insert(TABLE_PLAYERS, null, cv);
        Log.d("Scoreboard", "Inserted row id: " + rowId);
        return rowId;
    }

    // CRUD: Update player
    public boolean updatePlayer(Player player) {
        Log.d("Scoreboard", "Updating player id=" + player.getId() + ", name=" + player.getName() + ", score=" + player.getScore());
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NAME, player.getName());
        cv.put(COLUMN_SCORE, player.getScore());
        String where = COLUMN_ID + " = ?";
        String[] args = {String.valueOf(player.getId())};
        int rows = db.update(TABLE_PLAYERS, cv, where, args);
        Log.d("Scoreboard", "Update rows: " + rows);
        return rows > 0;
    }

    // CRUD: Delete player
    public boolean deletePlayer(int id) {
        Log.d("Scoreboard", "Deleting player id=" + id);
        SQLiteDatabase db = getWritableDatabase();
        String where = COLUMN_ID + " = ?";
        String[] args = {String.valueOf(id)};
        int rows = db.delete(TABLE_PLAYERS, where, args);
        Log.d("Scoreboard", "Delete rows: " + rows);
        return rows > 0;
    }

    // Read all players (for scoreboard, sorted by score descending)
    public List<Player> getAllPlayersSortedByScore() {
        List<Player> players = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PLAYERS +
                " ORDER BY " + COLUMN_SCORE + " DESC";
        Log.d("Scoreboard", "Executing query: " + query);
        Cursor cursor = db.rawQuery(query, null);

        Log.d("Scoreboard", "Query result count: " + cursor.getCount());

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                int score = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SCORE));
                Log.d("Scoreboard", "Loaded player: id=" + id + ", name=" + name + ", score=" + score);
                players.add(new Player(id, name, score));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return players;
    }
}