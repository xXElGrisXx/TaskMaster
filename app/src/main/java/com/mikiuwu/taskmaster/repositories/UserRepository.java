package com.mikiuwu.taskmaster.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.mikiuwu.taskmaster.TaskDbHelper;
import com.mikiuwu.taskmaster.models.User;

public class UserRepository {

    private final TaskDbHelper dbHelper;

    public UserRepository(Context context) {
        dbHelper = new TaskDbHelper(context);
    }

    public long registerUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", user.getUsername());
        values.put("password", user.getPassword());

        try {
            return db.insertOrThrow("users", null, values);
        } catch (SQLiteConstraintException e) {
            Log.e("UserRepository", "Usuario duplicado", e);
            return -1;
        } catch (Exception e) {
            Log.e("UserRepository", "Error al registrar usuario", e);
            return -1;
        }
    }

    public boolean validateCredentials(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("users", null, "username=? AND password=?",
                    new String[]{username, password}, null, null, null);
            return cursor.moveToFirst();
        } catch (Exception e) {
            Log.e("UserRepository", "Error al validar credenciales", e);
            return false;
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public boolean userExists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("users", null, "username=?",
                    new String[]{username}, null, null, null);
            return cursor.moveToFirst();
        } catch (Exception e) {
            Log.e("UserRepository", "Error al verificar existencia de usuario", e);
            return false;
        } finally {
            if (cursor != null) cursor.close();
        }
    }
}