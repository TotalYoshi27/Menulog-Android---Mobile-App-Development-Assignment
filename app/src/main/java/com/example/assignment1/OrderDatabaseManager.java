package com.example.assignment1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;

/*
    This file is responsible for saving and retrieving customer orders in the CustomerOrders table.
 */
public class OrderDatabaseManager {
    public static final String DB_TABLE = AppDatabaseHelper.TABLE_ORDERS;

    private final AppDatabaseHelper helper; // opens shared database

    public OrderDatabaseManager(Context context) {
        helper = new AppDatabaseHelper(context);
    }

    // To close the order database
    public void close() {
        helper.close();
    }

    // Save a confirmed customer order to the CustomerOrders table.
    public long saveCustomerOrder(String customerEmail, String orderDate, String orderDetails,
                                  double total) {
        // open the database for writing
        SQLiteDatabase writableDB = helper.getWritableDatabase();

        // store the order's details as column value
        ContentValues values = new ContentValues();
        values.put("customer_email", customerEmail);
        values.put("order_date", orderDate);
        values.put("order_details", orderDetails);
        values.put("total", total);

        // insert the row and return its new row ID (-1 if it failed)
        return writableDB.insert(DB_TABLE, null, values);
    }

    // Retrieve all saved orders for a customer, newest orders first.
    public ArrayList<String> retrieveCustomerOrders(String customerEmail) {
        ArrayList<String> orders = new ArrayList<>();
        SQLiteDatabase readableDB = helper.getReadableDatabase();

        // query (request for) every row, sorted by ID as a number in descending order (newest orders first)
        Cursor cursor = readableDB.query(
                DB_TABLE,
                new String[]{"order_id", "order_date", "order_details", "total"},
                "customer_email = ?",
                new String[]{customerEmail},
                null,
                null,
                "order_id DESC"
        );

        try { // try reading all the matching orders one by one.
            while (cursor.moveToNext()) { // move to next order until no orders left
                // grab order, date, items, and total from the current row
                String order = "Order #" + cursor.getInt(0)
                        + "\nDate: " + cursor.getString(1)
                        + "\nItems: " + cursor.getString(2)
                        + "\nTotal: $" + String.format(java.util.Locale.getDefault(), "%.2f", cursor.getDouble(3));
                orders.add(order); // convert row into multi-line text block and add it to the orders list.
            }
        } finally {
            cursor.close();
        }
        return orders;
    }
}