package com.example.assignment1;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/*
    This file is responsible for creating, upgrading and seeding the databases in one file.
 */
public class AppDatabaseHelper extends SQLiteOpenHelper {

    // Database name and version (raise the version to rebuild the tables):
    public static final String DB_NAME = "Assignment1Database";
    public static final int DB_VERSION = 12;

    // Database Table names:
    public static final String TABLE_RESTAURANT = "Restaurant";
    public static final String TABLE_FOOD_DISH = "FoodDish";
    public static final String TABLE_USERS = "Users";
    public static final String TABLE_ORDERS = "CustomerOrders";

    // Roles stored in the Users table:
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CUSTOMER = "CUSTOMER";

    // SQL for Database Tables:
    private static final String CREATE_RESTAURANT = "CREATE TABLE IF NOT EXISTS " + TABLE_RESTAURANT +
            " (Restaurant_ID String PRIMARY KEY, Name TEXT, Style_Of_Food TEXT, Location TEXT, " +
            "Minimum_Order_Charge DOUBLE, image_uri TEXT, is_active INTEGER DEFAULT 1);";

    private static final String CREATE_FOOD_DISH = "CREATE TABLE IF NOT EXISTS " + TABLE_FOOD_DISH +
            " (food_dish_ID String PRIMARY KEY, dish_name TEXT, restaurant TEXT, " +
            "main_ingredients TEXT, price DOUBLE, image_uri TEXT, " +
            "is_active INTEGER DEFAULT 1);";

    private static final String CREATE_USERS = "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
            "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "email TEXT NOT NULL UNIQUE, " +
            "password_salt TEXT NOT NULL, " +
            "password_hash TEXT NOT NULL, " +
            "role TEXT NOT NULL CHECK (role IN ('" + ROLE_ADMIN + "', '" + ROLE_CUSTOMER + "')));";

    private static final String CREATE_ORDERS = "CREATE TABLE IF NOT EXISTS " + TABLE_ORDERS + " (" +
            "order_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "customer_email TEXT NOT NULL, " +
            "order_date TEXT NOT NULL, " +
            "order_details TEXT NOT NULL, " +
            "total DOUBLE NOT NULL);";

    public AppDatabaseHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    // Called the first time the database is created.
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_RESTAURANT);
        db.execSQL(CREATE_FOOD_DISH);
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_ORDERS);

        DatabaseSeeder.seedDatabase(db);
    }

    // Called when DB_VERSION increases: rebuilds the tables (sample data is re-seeded).
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESTAURANT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOOD_DISH);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        onCreate(db);
    }
}