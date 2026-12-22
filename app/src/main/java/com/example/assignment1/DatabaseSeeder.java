package com.example.assignment1;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

/*
    This file is responsible for inserting the sample restaurants, food/dishes, hashed
    admin/customer logins and past orders for the sample customer into the database.
 */
public class DatabaseSeeder {

    // Tag used to label this file's messages in Logcat:
    private static final String TAG = "DatabaseSeeder";

    // Start of the link used to load images stored in the drawable folder:
    private static final String DRAWABLE_LINK = "android.resource://com.example.assignment1/drawable/";

    // Seeded admin login:
    private static final String ADMIN_EMAIL = "admin@gmail.com";
    private static final String ADMIN_SALT = "HxGEgDD1ZzP7Ma1vTltxtQ==";
    private static final String ADMIN_HASH = "fypGMtr0JxakL5NnbTQ5bnfh2bMkkKzxg7c+oNkL3iY=";

    // Seeded customer login:
    private static final String CUSTOMER_EMAIL = "customer@gmail.com";
    private static final String CUSTOMER_SALT = "GOTiHfv8nCp8Qy2vjE+M0g==";
    private static final String CUSTOMER_HASH = "Oiw3N1ekn4TJ/RHGZ/zyTRFDFgjwRV8Yxl0bNiWRvJs=";

    // Prevent the constructor from being used.
    private DatabaseSeeder() {
    }

    // Build the image link for a picture in the drawable folder.
    private static String drawableLink(String imageName) {
        return DRAWABLE_LINK + imageName;
    }

    // Insert sample records when the database is first created.
    public static void seedDatabase(SQLiteDatabase db) {

        Log.d(TAG, "Checking sample database records...");

        // Insert the sample admin and customer logins (hashed).
        seedUsers(db);

        // Insert sample restaurants.
        seedRestaurants(db);

        // Insert sample food and dish records.
        seedFoodDishes(db);

        // Insert sample past orders for the sample customer.
        seedOrders(db);

        Log.d(TAG, "Sample database records checked.");
    }

    // Populate the Users table with one admin and one customer (passwords are stored as salted hashes).
    private static void seedUsers(SQLiteDatabase db) {
        insertUser(db, "Admin", ADMIN_EMAIL, ADMIN_SALT, ADMIN_HASH, AppDatabaseHelper.ROLE_ADMIN);
        insertUser(db, "Sample Customer", CUSTOMER_EMAIL, CUSTOMER_SALT, CUSTOMER_HASH,
                AppDatabaseHelper.ROLE_CUSTOMER);
    }

    // Insert a user without overwriting an existing account with the same email.
    private static void insertUser(SQLiteDatabase db, String name, String email,
                                   String salt, String hash, String role) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password_salt", salt);
        values.put("password_hash", hash);
        values.put("role", role);

        long result = db.insertWithOnConflict(
                AppDatabaseHelper.TABLE_USERS, null, values,
                SQLiteDatabase.CONFLICT_IGNORE); // keep the existing account if the email is already used

        Log.d(TAG, "User: " + email + ", role: " + role + ", result: " + result);
    }

    // Populate the Restaurant table.
    private static void seedRestaurants(SQLiteDatabase db) {

        insertRestaurant(
                db,
                "1",
                "Krusty Krab",
                "Fast",
                "Bikini Bottom",
                10.00,
                true,
                drawableLink("krusty_krab_logo")
        );

        insertRestaurant(
                db,
                "2",
                "Woolworths",
                "Salad",
                "Narellan",
                12.00,
                true,
                drawableLink("woolies_logo")
        );

        insertRestaurant(
                db,
                "3",
                "Thai Paragon",
                "Thai",
                "Gregory Hills",
                14.00,
                true,
                drawableLink("thai_paragon_logo")
        );

        insertRestaurant(
                db,
                "4",
                "Coles",
                "Fast Food",
                "Sydney",
                10.00,
                false,
                drawableLink("coles_logo")
        );
    }

    // Populate the FoodDish table.
    private static void seedFoodDishes(SQLiteDatabase db) {

        insertFoodDish(
                db,
                "1",
                "Krabby Patty",
                "Krusty Krab",
                "Beef patty, lettuce, tomato, cheese and burger sauce",
                4.00,
                true,
                drawableLink("krabby_patty")
        );

        insertFoodDish(
                db,
                "2",
                "Cucumber and Tomato Salad",
                "Woolworths",
                "Cucumber, tomato and salad dressing",
                3.00,
                true,
                drawableLink("cucumber_tomato_salad")
        );

        insertFoodDish(
                db,
                "3",
                "Chilli Basil Fried Rice",
                "Thai Paragon",
                "Rice, chilli, basil, vegetables and egg",
                19.10,
                true,
                drawableLink("chilli_basil_fried_rice")
        );

        insertFoodDish(
                db,
                "4",
                "Chicken and Tomato Pasta",
                "Coles",
                "Chicken, pasta, tomato and herbs",
                3.50,
                false,
                drawableLink("chicken_tomato_pasta")
        );

        insertFoodDish(
                db,
                "5",
                "Pad Thai",
                "Thai Paragon",
                "Rice noodles, Pad Thai sauce, Egg, tofu, Bean sprouts, onions & peanuts",
                23.90,
                false,
                drawableLink("pad_thai")
        );
    }

    // Populate the CustomerOrders table with past orders for the sample customer.
    // (inserted oldest first, so the newest order gets the highest order number and is listed first)
    private static void seedOrders(SQLiteDatabase db) {

        // 3 Krabby Patty ($4.00 each) + 4 Cucumber and Tomato Salad ($3.00 each) = $24.00
        insertOrder(
                db,
                CUSTOMER_EMAIL,
                "12/11/2026 12:15",
                "Krabby Patty x3, Cucumber and Tomato Salad x4",
                24.00
        );

        // 2 Chilli Basil Fried Rice ($19.10 each) = $38.20
        insertOrder(
                db,
                CUSTOMER_EMAIL,
                "26/11/2026 18:40",
                "Chilli Basil Fried Rice x2",
                38.20
        );

        // 3 Krabby Patty ($4.00 each) + 1 Chilli Basil Fried Rice ($19.10) = $31.10
        insertOrder(
                db,
                CUSTOMER_EMAIL,
                "09/12/2026 13:05",
                "Krabby Patty x3, Chilli Basil Fried Rice x1",
                31.10
        );
    }

    // Insert a restaurant without overwriting an existing record.
    private static void insertRestaurant(
            SQLiteDatabase db,
            String id,
            String name,
            String foodStyle,
            String location,
            double minimumOrderCharge,
            boolean isActive,
            String imageLink) {

        ContentValues values = new ContentValues();

        values.put("Restaurant_ID", id);
        values.put("Name", name);
        values.put("Style_Of_Food", foodStyle);
        values.put("Location", location);
        values.put("Minimum_Order_Charge", minimumOrderCharge);
        values.put("image_uri", imageLink); // link to the restaurant's logo
        values.put("is_active", isActive ? 1 : 0); // 1 = active, 0 = inactive

        long result = db.insertWithOnConflict(
                "Restaurant",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE // keep the existing record if the ID is already used
        );

        Log.d(TAG, "Restaurant: " + name + ", active: " + isActive + ", result: " + result);
    }

    // Insert a past order for a customer (the order number is generated automatically).
    private static void insertOrder(
            SQLiteDatabase db,
            String customerEmail,
            String orderDate,
            String orderDetails,
            double total) {

        ContentValues values = new ContentValues();

        values.put("customer_email", customerEmail); // the customer who placed the order
        values.put("order_date", orderDate); // saved as text, e.g. 12/11/2026 12:15
        values.put("order_details", orderDetails); // dish names and quantities, e.g. Pad Thai x2
        values.put("total", total); // total price of the order

        long result = db.insert(AppDatabaseHelper.TABLE_ORDERS, null, values);

        Log.d(TAG, "Order for: " + customerEmail + ", date: " + orderDate + ", result: " + result);
    }

    // Insert a food/dish without overwriting an existing record.
    private static void insertFoodDish(
            SQLiteDatabase db,
            String id,
            String dishName,
            String restaurant,
            String ingredients,
            double price,
            boolean isActive,
            String imageLink) {

        ContentValues values = new ContentValues();

        values.put("food_dish_ID", id);
        values.put("dish_name", dishName);
        values.put("restaurant", restaurant);
        values.put("main_ingredients", ingredients);
        values.put("price", price);
        values.put("image_uri", imageLink); // link to the dish's picture
        values.put("is_active", isActive ? 1 : 0); // 1 = active, 0 = inactive

        long result = db.insertWithOnConflict(
                "FoodDish",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE // keep the existing record if the ID is already used
        );

        Log.d(TAG, "Food/Dish: " + dishName + ", active: " + isActive + ", result: " + result);
    }
}