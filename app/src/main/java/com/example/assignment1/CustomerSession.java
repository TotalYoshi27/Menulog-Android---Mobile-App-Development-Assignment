
package com.example.assignment1;

import android.content.Context;
import android.content.SharedPreferences;

/*
    This file remembers which customer is logged in (name and email) using SharedPreferences, and
    clears it on logout.
 */
public class CustomerSession {

    // SharedPreferences file name and the keys used to save the logged-in customer:
    private static final String PREF_NAME = "CustomerSession";
    private static final String KEY_EMAIL = "customer_email";
    private static final String KEY_NAME = "customer_name";

    // Save the currently logged-in customer's details.
    public static void login(Context context, String name, String email) {
        SharedPreferences preferences = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);

        preferences.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    // Check whether a customer is currently logged in.
    public static boolean isLoggedIn(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);

        return preferences.contains(KEY_EMAIL);
    }

    // Retrieve the logged-in customer's name.
    public static String getCustomerName(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);

        return preferences.getString(KEY_NAME, "");
    }

    // Retrieve the logged-in customer's email.
    public static String getCustomerEmail(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);

        return preferences.getString(KEY_EMAIL, "");
    }

    // Clear the customer session when logging out.
    public static void logout(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);

        preferences.edit().clear().apply();
    }
}
