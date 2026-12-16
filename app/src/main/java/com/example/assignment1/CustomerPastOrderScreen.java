package com.example.assignment1;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.bumptech.glide.Glide;
import android.content.Intent;

/*
    This file is the customer past orders screen, it shows the logged in customer's saved orders
    with dish pictures and restaurant logos.
 */
public class CustomerPastOrderScreen extends AppCompatActivity {

    // UI variables (linked to the layout):
    private LinearLayout ordersContainer; // the container that holds the order cards

    /*
    Database managers (read the customer's orders, and each dish's price,
        image and restaurant logo):
     */
    private OrderDatabaseManager databaseManager;
    private FoodDishDatabaseManager foodDatabase;

    // Runs when the screen opens: links the views, sets up the Back button and shows the orders
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check that a customer is logged in before showing past orders.
        if (!CustomerSession.isLoggedIn(this)) {
            Intent intent = new Intent(CustomerPastOrderScreen.this, LoginScreen.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_customer_past_order_screen);

        ordersContainer = findViewById(R.id.ordersContainer);
        Button backButton = findViewById(R.id.backToCustomerMenu);
        backButton.setOnClickListener(v -> finish()); // return to previous screen

        // open database
        databaseManager = new OrderDatabaseManager(this);
        foodDatabase = new FoodDishDatabaseManager(this);
        displayOrders();
    }

    // Retrieve and display the logged in customer's previous orders
    private void displayOrders() {
        // get the saved orders for the 'customer' account, newest first
        // each customer sees their own order
        ArrayList<String> orders = databaseManager.retrieveCustomerOrders(
                CustomerSession.getCustomerEmail(this));

        // no orders yet
        if (orders.isEmpty()) {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("You haven't placed any orders yet.");
            emptyMessage.setTextSize(17);
            emptyMessage.setTextColor(Color.DKGRAY);
            emptyMessage.setPadding(dpToPx(16), dpToPx(24), dpToPx(16), dpToPx(24));
            ordersContainer.addView(emptyMessage);
            return;
        }

        // go through every saved order, and create a new card for successful order
        for (String order : orders) {
            addOrderCard(order);
        }
    }

    // Display each order in its own clearly separated card.
    private void addOrderCard(String order) {

        // split the saved order text into lines: order number, date, items and total
        String[] details = order.split("\\n", -1);

        // create the card container
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));

        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dpToPx(12));
        cardBackground.setStroke(dpToPx(1), Color.rgb(225, 225, 225));
        card.setBackground(cardBackground);
        card.setElevation(dpToPx(2));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dpToPx(14));
        card.setLayoutParams(cardParams);

        // show the order number as the card heading
        TextView orderNumber = new TextView(this);
        orderNumber.setText(details.length > 0 ? details[0] : "Order");
        orderNumber.setTextSize(19);
        orderNumber.setTextColor(Color.rgb(45, 35, 70));
        orderNumber.setTypeface(null, Typeface.BOLD);
        card.addView(orderNumber);

        if (details.length > 1) {
            // show the order date
            addDetail(card, details[1], 14, false);
        }

        // divider between heading and items
        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(230, 230, 230));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1));
        dividerParams.setMargins(0, dpToPx(10), 0, dpToPx(10));
        card.addView(divider, dividerParams);

        // breakdown each saved dish and show its image and associated restaurant logo.
        String itemsLine = details.length > 2 ? details[2] : "Items: ";
        String items = itemsLine.startsWith("Items: ") ? itemsLine.substring(7) : itemsLine;
        addOrderItems(card, items);

        // show the order total in bold at the bottom of the card
        if (details.length > 3) {
            TextView total = new TextView(this);
            total.setText(details[3]);
            total.setTextSize(17);
            total.setTextColor(Color.rgb(45, 35, 70));
            total.setTypeface(null, Typeface.BOLD);
            total.setPadding(0, dpToPx(12), 0, 0);
            card.addView(total);
        }
        ordersContainer.addView(card); // add the finished card to the screen
    }

    // Splits the saved items text (like 'Dish x1, Other x2') into separate dish rows.
    private void addOrderItems(LinearLayout card, String items) {
        if (items == null || items.trim().isEmpty()) {
            addDetail(card, "No item details available", 15, false);
            return;
        }

        // existing orders are saved as "Dish Name x1, Another Dish x2".
        String[] savedItems = items.split(",\\s*");

        // a per-item pattern also supports dish names containing spaces.
        Pattern itemPattern = Pattern.compile("(.+?)\\s+x(\\d+)", Pattern.CASE_INSENSITIVE);

        // test each item against the 'name xQuantity' pattern.
        for (String savedItem : savedItems) { // go through each saved Item

            // check the item (with spaces trimmed off) against the 'name xQuantity' pattern
            Matcher matcher = itemPattern.matcher(savedItem.trim());

            // Matched: pull out the dish name and quantity and show a full dish row
            if (matcher.matches()) {
                // group 1 is the dish name, e.g. "Krabby Patty"
                String dishName = matcher.group(1).trim();
                // group 2 is the quantity, e.g. "2"
                String quantity = matcher.group(2);
                // build the row with the dish image, name, quantity and price
                addDishRow(card, dishName, quantity);
            } else {
                // Did not match: just show the raw text
                addDetail(card, savedItem.trim(), 15, false);
            }
        }
    }

    // Builds one row: dish image, name, quantity x price and cost, and the restaurant logo
    private void addDishRow(LinearLayout card, String dishName, String quantity) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(0, dpToPx(6), 0, dpToPx(6));

        // Dish image displayed on the left
        ImageView dishImage = new ImageView(this);
        LinearLayout.LayoutParams dishImageParams = new LinearLayout.LayoutParams(dpToPx(76), dpToPx(76));
        dishImageParams.setMargins(0, 0, dpToPx(12), 0);
        dishImage.setLayoutParams(dishImageParams);
        dishImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        dishImage.setBackground(makeImageBackground());
        dishImage.setClipToOutline(true);
        loadDishImage(dishImage, dishName);
        row.addView(dishImage);

        // Middle column holding the dish name, the quantity and price, and the cost for that dish
        LinearLayout textColumn = new LinearLayout(this);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView name = new TextView(this);
        name.setText(dishName);
        name.setTextSize(16);
        name.setTextColor(Color.rgb(45, 45, 45));
        name.setTypeface(null, Typeface.BOLD);
        textColumn.addView(name);

        // look up the dish's price so the quantity can be shown as 'quantity x price'
        double unitPrice = foodDatabase.getDishPrice(dishName);

        TextView quantityText = new TextView(this);
        quantityText.setTextSize(14);
        quantityText.setTextColor(Color.DKGRAY);
        quantityText.setPadding(0, dpToPx(3), 0, 0);
        textColumn.addView(quantityText);

        if (unitPrice >= 0) {
            // show 'quantity x price' (e.g. 2 x $9.50) and the cost for that many dishes in bold
            int quantityNumber = Integer.parseInt(quantity);
            quantityText.setText(String.format(Locale.getDefault(),
                    "%d x $%.2f", quantityNumber, unitPrice));

            TextView dishCost = new TextView(this);
            dishCost.setText(String.format(Locale.getDefault(),
                    "$%.2f", quantityNumber * unitPrice));
            dishCost.setTextSize(15);
            dishCost.setTextColor(Color.rgb(45, 35, 70));
            dishCost.setTypeface(null, Typeface.BOLD);
            dishCost.setPadding(0, dpToPx(2), 0, 0);
            textColumn.addView(dishCost);
        } else {
            // price not available (dish was removed), so only show the quantity
            quantityText.setText("Quantity: " + quantity);
        }
        row.addView(textColumn);

        // Restaurant logo on the right
        ImageView restaurantLogo = new ImageView(this);
        LinearLayout.LayoutParams logoParams =
                new LinearLayout.LayoutParams(
                        dpToPx(64),
                        dpToPx(64)
                );
        logoParams.setMargins(dpToPx(8), 0, 0, 0);
        restaurantLogo.setLayoutParams(logoParams);
        restaurantLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        restaurantLogo.setBackground(makeImageBackground());
        restaurantLogo.setPadding(dpToPx(3), dpToPx(3), dpToPx(3), dpToPx(3));
        loadRestaurantLogo(restaurantLogo, dishName);
        row.addView(restaurantLogo);

        card.addView(row); // Add the finished row to the order card
    }

    // Finds the dish's saved image in the database and loads it, with a placeholder icon if it cannot be loaded
    private void loadDishImage(ImageView imageView, String dishName) {

        // look up the dish and its restaurant by dish name
        Cursor cursor = foodDatabase.getDishAndRestaurantImages(dishName);
        String imageUri = null;

        try {
            // read the dish image URI if a matching row was found
            if (cursor != null && cursor.moveToFirst()) {
                imageUri = cursor.getString(
                        cursor.getColumnIndexOrThrow("dish_image_uri")
                );
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        // Load the image from its saved URI or website URL.
        Glide.with(this)
                .load(imageUri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(imageView);
    }

    // Finds the dish's restaurant logo in the database and loads it, with a placeholder icon if it cannot be loaded
    private void loadRestaurantLogo(ImageView imageView, String dishName) {

        // look up the dish and its restaurant by dish name
        Cursor cursor = foodDatabase.getDishAndRestaurantImages(dishName);

        String imageUri = null;

        try {
            // read the logo URI if a row was found
            if (cursor != null && cursor.moveToFirst()) {
                imageUri = cursor.getString(cursor.getColumnIndexOrThrow("restaurant_image_uri"));
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        // Load the actual restaurant logo.
        Glide.with(this)
                .load(imageUri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .fitCenter()
                .into(imageView);
    }

    // Builds the light grey rounded background used behind images
    private GradientDrawable makeImageBackground() {
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(245, 245, 245));
        background.setCornerRadius(dpToPx(8));
        background.setStroke(dpToPx(1), Color.rgb(225, 225, 225));
        return background;
    }

    // Adds a line of text to a card, with a chosen size and optional bold
    private void addDetail(LinearLayout parent, String value, int textSize, boolean bold) {
        TextView detail = new TextView(this);
        detail.setText(value);
        detail.setTextSize(textSize);
        detail.setTextColor(Color.rgb(65, 65, 65));
        if (bold) {
            detail.setTypeface(null, Typeface.BOLD);
        }
        detail.setPadding(0, dpToPx(4), 0, dpToPx(4));
        parent.addView(detail);
    }

    // Converts dp units into pixels for this device's screen density
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    // Runs when the screen closes: release both database connections
    @Override
    protected void onDestroy() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        if (foodDatabase != null) {
            foodDatabase.close();
        }
        super.onDestroy();
    }
}