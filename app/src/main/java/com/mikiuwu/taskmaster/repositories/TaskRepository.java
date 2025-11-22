package com.mikiuwu.taskmaster.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.mikiuwu.taskmaster.TaskDbHelper;
import com.mikiuwu.taskmaster.models.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskRepository {

    private final TaskDbHelper dbHelper;

    public TaskRepository(Context context) {
        dbHelper = new TaskDbHelper(context);
    }

    public long insertTask(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("due_date", task.getDueDate());
        values.put("is_completed", task.isCompleted() ? 1 : 0);
        return db.insert("tasks", null, values);
    }

    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("tasks", null, null, null, null, null, "due_date ASC");

        while (cursor.moveToNext()) {
            Task task = new Task();
            task.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
            task.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            task.setDueDate(cursor.getString(cursor.getColumnIndexOrThrow("due_date")));
            task.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")) == 1);
            tasks.add(task);
        }
        cursor.close();
        return tasks;
    }

    public int updateTask(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", task.getTitle());
        values.put("description", task.getDescription());
        values.put("due_date", task.getDueDate());
        values.put("is_completed", task.isCompleted() ? 1 : 0);
        return db.update("tasks", values, "id = ?", new String[]{String.valueOf(task.getId())});
    }

    public int deleteTask(int taskId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("tasks", "id = ?", new String[]{String.valueOf(taskId)});
    }
}