package com.example.databasetodolist; // Thay bằng tên package của bạn

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "tasks_organizer.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "tasks";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_DEADLINE = "deadline";
    private static final String COL_DURATION = "duration";
    private static final String COL_DESCRIPTIONS = "descriptions";
    private static final String COL_COMPLETED = "completed";

    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableQuery = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_DEADLINE + " TEXT NOT NULL, " +
                COL_DURATION + " INTEGER, " +
                COL_DESCRIPTIONS + " TEXT, " +
                COL_COMPLETED + " INTEGER DEFAULT 0)";
        db.execSQL(createTableQuery);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long insertTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, task.getName());
        values.put(COL_DEADLINE, dateFormat.format(task.getDeadline()));
        values.put(COL_DURATION, task.getDuration());
        values.put(COL_DESCRIPTIONS, task.getDescriptions());
        values.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);
        long id = db.insert(TABLE_NAME, null, values);
        db.close();
        return id;
    }

    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, task.getName());
        values.put(COL_DEADLINE, dateFormat.format(task.getDeadline()));
        values.put(COL_DURATION, task.getDuration());
        values.put(COL_DESCRIPTIONS, task.getDescriptions());
        values.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);
        int rowsAffected = db.update(TABLE_NAME, values, COL_ID + " = ?", new String[]{String.valueOf(task.getId())});
        db.close();
        return rowsAffected;
    }

    public void deleteTask(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_NAME, null, null, null, null, null, COL_DEADLINE + " ASC");
        if (c.moveToFirst()) {
            do {
                try {
                    long id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
                    String name = c.getString(c.getColumnIndexOrThrow(COL_NAME));
                    String deadlineStr = c.getString(c.getColumnIndexOrThrow(COL_DEADLINE));
                    int duration = c.getInt(c.getColumnIndexOrThrow(COL_DURATION));
                    String desc = c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTIONS));
                    boolean completed = c.getInt(c.getColumnIndexOrThrow(COL_COMPLETED)) == 1;
                    Date deadline = dateFormat.parse(deadlineStr);
                    tasks.add(new Task(id, name, deadline, duration, desc, completed));
                } catch (ParseException e) {
                    Log.e("DatabaseHelper", "Error parsing date for task", e);
                }
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return tasks;
    }
}