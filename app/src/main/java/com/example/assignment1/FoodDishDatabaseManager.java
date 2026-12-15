package com.example.assignment1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;

/*
    This file is responsible for reading, adding, updating and deleting records in the FoodDish
    table, including creating the next food/dish ID and marking a dish active or inactive. It also
    finds a dish's price, and its image together with its restaurant's logo, by dish name.
 */
public class FoodDishDatabaseManager {
    public static final String DB_TABLE1 = AppDatabaseHelper.TABLE_FOOD_DISH;

    // Declare Variables
    private AppDatabaseHelper helper;
    private SQLiteDatabase db;
    private Context context;

    public FoodDishDatabaseManager(Context c) {
        this.context = c;
        helper = new AppDatabaseHelper(c);
        this.db = helper.getWritableDatabase();
    }

    // To open FoodDish database
    public FoodDishDatabaseManager openReadable() throws android.database.SQLException {
        helper = new AppDatabaseHelper(context);
        db = helper.getReadableDatabase();
        return this;
    }

    // To close FoodDish Database
    public void close() {
        helper.close();
    }

    // Mark a food/dish as active (1) or inactive (0)
    public int setFoodDishActive(String id, boolean active) {
        ContentValues values = new ContentValues();
        values.put("is_active", active ? 1 : 0);
        return db.update(DB_TABLE1, values, "food_dish_ID = ?", new String[]{id});
    }

    // Active dishes only, and also hide dishes whose restaurant is inactive
    public Cursor getActiveFoodDishRecords() {
        SQLiteDatabase readable = helper.getReadableDatabase();
        return readable.rawQuery(
                "SELECT d.* FROM FoodDish d WHERE COALESCE(CAST(d.is_active AS INTEGER), 1) = 1 AND NOT EXISTS (" +
                        "SELECT 1 FROM Restaurant r WHERE COALESCE(CAST(r.is_active AS INTEGER), 1) = 0 AND " +
                        "(LOWER(r.Name) = LOWER(d.restaurant) OR LOWER(r.Restaurant_ID) = LOWER(d.restaurant))) " +
                        "ORDER BY CAST(d.food_dish_ID AS INTEGER) ASC", null);
    }

    // To add rows for the FoodDish table
    public boolean addRowFoodDish(String id, String dn, String res, String ingredients, Double price, String imageUri) {
        // lock the database object so only one thread writes at a time
        synchronized(this.db) {

            // bundle the column values into a ContentValues object for the insert.
            ContentValues newFoodDishInfo = new ContentValues();
            newFoodDishInfo.put("food_dish_ID", id);
            newFoodDishInfo.put("dish_name", dn);
            newFoodDishInfo.put("restaurant", res);
            newFoodDishInfo.put("main_ingredients", ingredients);
            newFoodDishInfo.put("price", price);
            newFoodDishInfo.put("image_uri", imageUri);

            try {
                // insert the row; this throws an exception if it fails (e.g duplicate ID).
                db.insertOrThrow(DB_TABLE1, null, newFoodDishInfo);
            } catch (Exception e) {
                // log the error and tell the caller the insert failed.
                Log.e("Error in inserting rows", e.toString());
                e.printStackTrace();
                return false;
            }
            //db.close();
            return true;
        }
    }

    // Generate the next available Food/Dish ID.
    public String getNextFoodDishID() {

        SQLiteDatabase readableDB = helper.getReadableDatabase();

        int nextID = 1; // start checking IDs from 1 upwards.

        // keep looping until an unused ID is found.
        while (true) {
            // look for an existing fooddish that already uses this ID.
            Cursor cursor = readableDB.rawQuery(
                    "SELECT food_dish_ID FROM " + DB_TABLE1 +
                            " WHERE food_dish_ID = ?",
                    new String[]{String.valueOf(nextID)}
            );
            // true if a matching row was found.
            boolean idExists = cursor.moveToFirst();

            cursor.close();

            // if id is free, use it
            if (!idExists) {
                return String.valueOf(nextID);
            }

            nextID++; // if id is taken, try next number
        }
    }

    // To retrieve foodDish data from array
    public ArrayList<String> retrieveRowsFoodDish() {

        ArrayList<String> foodDishInfoRows = new ArrayList<>();
        // the columns to read from the FoodDish table.
        String[] columns = new String[]{
                "food_dish_ID",
                "dish_name",
                "restaurant",
                "main_ingredients",
                "price",
                "is_active"
        };

        // query (request for) every row, sorted by ID ascending as a number.
        Cursor cursor = db.query(
                DB_TABLE1,
                columns,
                null,
                null,
                null,
                null,
                "CAST(food_dish_ID AS INTEGER) ASC"
        );

        try {
            // turn each row into a 'id|name|restaurant|ingredients|price|status' string.
            while (cursor.moveToNext()) {
                // a NULL value counts as active
                boolean isActive = cursor.isNull(5) || cursor.getInt(5) == 1;

                String dishRecord =
                        cursor.getString(0) + "|" +
                                cursor.getString(1) + "|" +
                                cursor.getString(2) + "|" +
                                cursor.getString(3) + "|" +
                                cursor.getDouble(4) + "|" +
                                (isActive ? "Active" : "Inactive");

                foodDishInfoRows.add(dishRecord);
            }
        } finally {
            cursor.close(); // close cursor to free resources
        }
        // return a list of fooddish records, with each fooddish formatted as a single string.
        return foodDishInfoRows;
    }

    // To clear records of FoodDish
    public void clearRecords() {
        db = helper.getWritableDatabase();
        db.delete(DB_TABLE1, null, null);
    }

    // To Update database to show foodDish rows
    public int updateFoodDishRows(String id, String dn, String res, String ingred, Double price, String imageUri){
        ContentValues values = new ContentValues();

        values.put("dish_name", dn);
        values.put("restaurant", res);
        values.put("main_ingredients", ingred);
        values.put("price", price);
        values.put("image_uri", imageUri);

        int rowsUpdated = db.update(
                DB_TABLE1, // name of table being updated
                values, // name, restaurant, main ingredients, price, image
                "food_dish_ID = ?", // decided which rows get updated, ? is placeholder
                new String[]{id} // supplies actual id to replace placeholder
        );

        // log an error if no rows changed
        if (rowsUpdated == 0) {
            Log.e("FoodDishDatabase", "No Food/Dish found with ID: " + id);
        }
        return rowsUpdated;
    }

    // To gather all records of foodDish Database
    public Cursor getAllFoodDishRecords() {
        SQLiteDatabase db = this.helper.getReadableDatabase();
        // select every dish row, sorted by ID as a number.
        return db.rawQuery("SELECT * FROM " + DB_TABLE1  +
                " ORDER BY CAST(food_dish_ID AS INTEGER) ASC", null);
    }

    // To retrieve a Food/Dish record based on its ID
    public Cursor getFoodDishByID(String foodDishID) {
        SQLiteDatabase db = this.helper.getReadableDatabase();

        return db.query(
                DB_TABLE1,
                null,
                "food_dish_ID = ?",
                new String[]{foodDishID},
                null,
                null,
                null
        );
    }

    // Retrieve a dish's image and its restaurant's logo by dish name.
    public Cursor getDishAndRestaurantImages(String dishName) {
        SQLiteDatabase readableDB = helper.getReadableDatabase();
        // Join FoodDish to Restaurant (names matched ignoring case) to get the dish image, restaurant name and logo.
        String query = "SELECT FoodDish.image_uri AS dish_image_uri, " +
                "FoodDish.restaurant AS restaurant_name, " +
                "Restaurant.image_uri AS restaurant_image_uri " +
                "FROM FoodDish LEFT JOIN Restaurant " +
                "ON LOWER(Restaurant.Name) = LOWER(FoodDish.restaurant) " +
                "WHERE LOWER(FoodDish.dish_name) = LOWER(?) LIMIT 1";
        // Run the query for the given dish name and return the result cursor.
        return readableDB.rawQuery(query, new String[]{dishName});
    }

    // Retrieve a dish's current price by dish name (-1 if the dish no longer exists).
    public double getDishPrice(String dishName) {
        SQLiteDatabase readableDB = helper.getReadableDatabase();
        Cursor cursor = readableDB.rawQuery(
                "SELECT price FROM " + DB_TABLE1 +
                        " WHERE LOWER(dish_name) = LOWER(?) LIMIT 1",
                new String[]{dishName});

        try {
            // return the price if a matching dish was found
            if (cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
        } finally {
            cursor.close();
        }
        return -1; // dish was not found, e.g. an admin deleted it after the order
    }

    // To delete Food/Dish records based on Food/Dish ID
    public int deleteFoodDish(String foodDishID) {
        SQLiteDatabase db = this.helper.getWritableDatabase();

        // Delete the row with this ID and return how many rows were removed.
        return db.delete(
                DB_TABLE1,
                "food_dish_ID = ?",
                new String[]{foodDishID}
        );
    }
}