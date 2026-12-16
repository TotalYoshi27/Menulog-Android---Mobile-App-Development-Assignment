package com.example.assignment1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

/*
    This file is responsible for handling every user account (admins and customers) in the Users
    table: registering new customers and checking a login (email and hashed password) to return
    the user and their role.
 */
public class UserDatabaseManager {

    // Tag used to label this file's messages in Logcat:
    private static final String TAG = "UserDatabase";

    public static class User {
        public final String name;
        public final String email;
        public final String role; // admin or customer

        // Store the user's details when a User object is created.
        User(String name, String email, String role) {
            this.name = name;
            this.email = email;
            this.role = role;
        }

        public boolean isAdmin() { // if user is admin, give them admin access
            return AppDatabaseHelper.ROLE_ADMIN.equals(role);
        }
    }

    private final AppDatabaseHelper helper; // opens shared database

    public UserDatabaseManager(Context context) {
        helper = new AppDatabaseHelper(context);
    }

    public void close() {
        helper.close();
    }

    // Register a new customer account; returns true if it was saved, false if anything failed
    public boolean registerCustomer(String name, String email, String password) {

        // try the registration steps; if any of them throws an error, jump to a catch block below
        try {
            // create a new random salt for this customer's password
            String salt = PasswordHasher.newSalt();

            // bundle account details into object
            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("email", email);
            values.put("password_salt", salt);
            values.put("password_hash", PasswordHasher.hash(password, salt));
            values.put("role", AppDatabaseHelper.ROLE_CUSTOMER); // newly registered accounts are for customers only

            // prevents duplicate email address - unique user
            helper.getWritableDatabase().insertOrThrow(AppDatabaseHelper.TABLE_USERS, null, values);
            return true;

        } catch (android.database.SQLException e) {
            Log.e(TAG, "Registration failed - Email already registered", e);
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Password hashing failed", e);
            return false;
        }
    }

    // Check an email and password. Returns the user (with their role) or null if the details are wrong.
    public User authenticate(String email, String password) {
        SQLiteDatabase readable = helper.getReadableDatabase();

        // find the row in user database with this email and read its name, salt, hash and role
        Cursor cursor = readable.query(
                AppDatabaseHelper.TABLE_USERS,
                new String[]{"name", "password_salt", "password_hash", "role"},
                "email = ?",
                new String[]{email},
                null,
                null,
                null);

        try {
            // only continue if an account with this email exists.
            if (cursor.moveToFirst()) {
                if (PasswordHasher.matches(password, cursor.getString(1), cursor.getString(2))) {
                    // login succeeded: return the user's name, email and role.
                    return new User(cursor.getString(0), email, cursor.getString(3));
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Login failed", e);
        } finally {
            cursor.close();
        }
        return null; // no matching account, or the password was wrong.
    }
}