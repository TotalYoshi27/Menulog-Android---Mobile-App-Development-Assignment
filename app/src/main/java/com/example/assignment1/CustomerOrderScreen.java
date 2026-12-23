package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import android.widget.ImageView;
import android.widget.ScrollView;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/*
    This file is the customer ordering screen, it shows the available dishes, manages the cart, and
    reviews and saves the order.
 */
public class CustomerOrderScreen extends AppCompatActivity {
    // UI variables (linked to the layout):
    private LinearLayout menuContainer; // the container that holds the dish cards
    private TextView cartSummary; // the container that holds text that shows the cart summary

    // Database managers used to read restaurants and food/dishes and to save the order:
    private FoodDishDatabaseManager foodDatabase;
    private RestaurantDatabaseManager restaurantDatabase;
    private OrderDatabaseManager orderDatabase;

    // Restaurants keyed by lowercase ID and name (LinkedHashMap keeps insertion order - First In First Out):
    private final Map<String, RestaurantInfo> restaurants =
            new LinkedHashMap<>();

    // The customer's cart, keyed by dish ID:
    private final Map<String, CartItem> cart =
            new LinkedHashMap<>();

    // Quantity labels on the menu cards, keyed by dish ID, so the order summary can keep them up to date:
    private final Map<String, TextView> quantityLabels =
            new HashMap<>();

    private double orderTotal = 0.0; // price items
    private int totalItems = 0; // total items

    // Runs when the screen opens: sets up the toolbar, loads the data and builds the menu.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Check that a customer is logged in before allowing access to the menu.
        if (!CustomerSession.isLoggedIn(this)) {
            Intent loginIntent = new Intent(CustomerOrderScreen.this, LoginScreen.class);
            loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(loginIntent);
            finish();
            return;
        }
        setContentView(R.layout.activity_customer_order_screen);

        // use the toolbar as the action bar so the menu appears.
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // link the dish container and the cart summary text from the layout
        menuContainer = findViewById(R.id.menuContainer);
        cartSummary = findViewById(R.id.cartSummary);

        // initialise the database managers.
        restaurantDatabase = new RestaurantDatabaseManager(this);
        foodDatabase = new FoodDishDatabaseManager(this);
        orderDatabase = new OrderDatabaseManager(this);

        // load the restaurant and food records.
        loadRestaurants();
        loadFoodDishes();

        // tapping Confirm Order shows the order review dialog.
        Button confirmButton = findViewById(R.id.confirmOrderBtn);
        confirmButton.setOnClickListener(v -> reviewOrder());
    }

    // Builds the toolbar menu from menu/order.xml
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.order, menu);
        return true;
    }

    // Load restaurant records from the Restaurant table.
    private void loadRestaurants() {

        // Get every restaurant row
        Cursor cursor = restaurantDatabase.getActiveResRecords();

        try {
            // For each row, read its columns by name
            while (cursor.moveToNext()) {
                String id = cursor.getString(cursor.getColumnIndexOrThrow("Restaurant_ID"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("Name"));
                String style = cursor.getString(cursor.getColumnIndexOrThrow("Style_Of_Food"));
                String location = cursor.getString(cursor.getColumnIndexOrThrow("Location"));
                double minimumCharge = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("Minimum_Order_Charge"));
                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow("image_uri"));

                // store the row in a RestaurantInfo object
                RestaurantInfo restaurant = new RestaurantInfo(
                        id, name, style, location, minimumCharge, imageUri
                );

                // Allow matching by either Restaurant ID or Name.
                restaurants.put(id.trim().toLowerCase(Locale.ROOT),
                        restaurant);
                restaurants.put(name.trim().toLowerCase(Locale.ROOT),
                        restaurant);
            }
        } finally {
            cursor.close();
        }
    }

    // Handle customer menu navigation.
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId(); // find out which menu item was tapped

        if (id == R.id.CustomerHome) { // Home: go back to the customer main screen
            Intent nextIntent = new Intent(CustomerOrderScreen.this, CustomerMainScreen.class);
            nextIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(nextIntent);
            finish();
            return true;
        } else if (id == R.id.customerLogout) { // Logout: go to the login screen and clear all earlier screens
            CustomerSession.logout(this);
            Intent nextIntent = new Intent(CustomerOrderScreen.this, LoginScreen.class);
            nextIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(nextIntent);
            finish();
            return true;
        } else if (id == R.id.viewOrder) { // View Orders: open the past orders screen
            Intent nextIntent = new Intent(CustomerOrderScreen.this, CustomerPastOrderScreen.class);
            startActivity(nextIntent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Convert dp measurements into pixels.
    private int dpToPx(int dp) {
        return (int) (
                dp * getResources().getDisplayMetrics().density
        );
    }

    // Load Food/Dish records from the FoodDish table.
    private void loadFoodDishes() {

        // Get every food/dish row
        Cursor cursor = foodDatabase.getActiveFoodDishRecords();

        try {
            // for each food/dish read columns by name
            while (cursor.moveToNext()) {
                String dishID = cursor.getString(cursor.getColumnIndexOrThrow("food_dish_ID"));
                String dishName = cursor.getString(cursor.getColumnIndexOrThrow("dish_name"));
                String restaurantReference = cursor.getString(cursor.getColumnIndexOrThrow("restaurant"));
                String ingredients = cursor.getString(cursor.getColumnIndexOrThrow("main_ingredients"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                String dishImageUri = cursor.getString(cursor.getColumnIndexOrThrow("image_uri"));

                // find the corresponding restaurant
                RestaurantInfo restaurant = null;

                if (restaurantReference != null) {
                    // look up the restaurant using the name or ID stored on the dish
                    restaurant = restaurants.get(
                            restaurantReference.trim()
                                    .toLowerCase(Locale.ROOT)
                    );
                }
                // display the dish and its restaurant information
                addDishCard(
                        dishID,
                        dishName,
                        ingredients,
                        price,
                        restaurantReference,
                        restaurant,
                        dishImageUri
                );
            }
        } finally {
            cursor.close();
        }

        // if no dish cards were added, show a 'nothing available' message
        if (menuContainer.getChildCount() == 0) {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText(
                    "No food or dishes are currently available."
            );
            emptyMessage.setTextSize(16);
            emptyMessage.setPadding(12, 20, 12, 20);

            menuContainer.addView(emptyMessage);
        }
    }

    // Create a menu card for each available dish.
    private void addDishCard(
            String dishID,
            String dishName,
            String ingredients,
            double price,
            String restaurantReference,
            RestaurantInfo restaurant,
            String dishImageUri) {

        // Main card design
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
                dpToPx(12),
                dpToPx(12),
                dpToPx(12),
                dpToPx(12)
        );

        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dpToPx(14));
        cardBackground.setStroke(dpToPx(1), Color.rgb(225, 225, 225));

        card.setBackground(cardBackground);
        card.setElevation(dpToPx(2));

        // Main card layout dimensions
        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                dpToPx(8),
                dpToPx(6),
                dpToPx(8),
                dpToPx(10)
        );

        card.setLayoutParams(cardParams);

        // Horizontal row containing the dish image and information
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.HORIZONTAL);
        mainLayout.setGravity(Gravity.CENTER_VERTICAL);

        // Dish image
        ImageView dishImage = new ImageView(this);
        LinearLayout.LayoutParams dishImageParams =
                new LinearLayout.LayoutParams(
                        dpToPx(115),
                        dpToPx(115)
                );

        dishImageParams.setMargins(0, 0, dpToPx(12), 0);

        dishImage.setLayoutParams(dishImageParams);
        dishImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        dishImage.setPadding(
                dpToPx(4),
                dpToPx(4),
                dpToPx(4),
                dpToPx(4)
        );

        // Light grey rounded background behind the dish image
        GradientDrawable imageBackground = new GradientDrawable();
        imageBackground.setColor(Color.rgb(247, 247, 247));
        imageBackground.setCornerRadius(dpToPx(10));
        dishImage.setBackground(imageBackground);
        dishImage.setClipToOutline(true);

        // Load the food/dish image saved in the database using Glide (placeholder icon if it cannot be loaded)
        Glide.with(this)
                .load(dishImageUri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .fallback(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(dishImage);

        mainLayout.addView(dishImage);

        // Dish information container
        LinearLayout informationLayout = new LinearLayout(this);
        informationLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams informationParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        informationLayout.setLayoutParams(informationParams);

        // Dish name
        TextView nameText = new TextView(this);
        nameText.setText(dishName);
        nameText.setTextSize(17);
        nameText.setTextColor(Color.rgb(45, 45, 45));
        nameText.setTypeface(null, Typeface.BOLD);
        nameText.setMaxLines(2);

        informationLayout.addView(nameText);

        // Main ingredients
        TextView ingredientsText = new TextView(this);
        ingredientsText.setText("Main ingredients: " + ingredients);
        ingredientsText.setTextSize(12);
        ingredientsText.setTextColor(Color.rgb(115, 115, 115));
        ingredientsText.setPadding(0, dpToPx(3), 0, dpToPx(3));
        ingredientsText.setMaxLines(2);

        informationLayout.addView(ingredientsText);

        // Price
        TextView priceText = new TextView(this);
        priceText.setText(
                String.format(
                        Locale.getDefault(),
                        "$%.2f",
                        price
                )
        );

        priceText.setTextSize(16);
        priceText.setTextColor(Color.rgb(45, 45, 45));
        priceText.setTypeface(null, Typeface.BOLD);
        priceText.setPadding(0, dpToPx(2), 0, dpToPx(5));

        informationLayout.addView(priceText);

        // Restaurant logo and name
        LinearLayout restaurantRow = new LinearLayout(this);
        restaurantRow.setOrientation(LinearLayout.HORIZONTAL);
        restaurantRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView restaurantLogo = new ImageView(this);

        LinearLayout.LayoutParams logoParams =
                new LinearLayout.LayoutParams(
                        dpToPx(52),
                        dpToPx(52)
                );

        logoParams.setMargins(0, 0, dpToPx(8), 0);

        restaurantLogo.setLayoutParams(logoParams);
        restaurantLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        GradientDrawable logoBackground = new GradientDrawable();
        logoBackground.setColor(Color.rgb(247, 247, 247));
        logoBackground.setCornerRadius(dpToPx(8));
        restaurantLogo.setBackground(logoBackground);

        // Retrieve the restaurant image URI saved in the database.
        String restaurantImageUri = null;

        if (restaurant != null) {
            restaurantImageUri = restaurant.imageUri;
        }

        // Load the restaurant logo using Glide (placeholder icon if it cannot be loaded).
        Glide.with(this)
                .load(restaurantImageUri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .fallback(android.R.drawable.ic_menu_gallery)
                .fitCenter()
                .into(restaurantLogo);

        restaurantRow.addView(restaurantLogo);

        TextView restaurantNameText = new TextView(this);

        // show the restaurant name, or 'Unknown restaurant' / the raw reference if it was not found
        if (restaurant != null) {
            restaurantNameText.setText(restaurant.name);
        } else if (restaurantReference == null) {
            restaurantNameText.setText("Unknown restaurant");
        } else {
            restaurantNameText.setText(restaurantReference);
        }

        restaurantNameText.setTextSize(13);
        restaurantNameText.setTextColor(Color.rgb(65, 65, 65));
        restaurantNameText.setTypeface(null, Typeface.BOLD);
        restaurantNameText.setMaxLines(2);

        restaurantRow.addView(restaurantNameText);

        informationLayout.addView(restaurantRow);

        // Additional restaurant information
        if (restaurant != null) {

            TextView restaurantDetails = new TextView(this);

            // Show the food style, location and minimum order amount
            restaurantDetails.setText(
                    restaurant.style + " • " +
                            restaurant.location + "\n" +
                            String.format(
                                    Locale.getDefault(),
                                    "Minimum order: $%.2f",
                                    restaurant.minimumCharge
                            )
            );

            restaurantDetails.setTextSize(10);
            restaurantDetails.setTextColor(Color.rgb(130, 130, 130));
            restaurantDetails.setPadding(0, dpToPx(3), 0, 0);
            restaurantDetails.setMaxLines(2);

            informationLayout.addView(restaurantDetails);
        }

        mainLayout.addView(informationLayout);

        card.addView(mainLayout);

        // Divider between dish information and quantity controls
        View divider = new View(this);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(1)
                );

        dividerParams.setMargins(
                0,
                dpToPx(12),
                0,
                dpToPx(10)
        );

        divider.setLayoutParams(dividerParams);
        divider.setBackgroundColor(Color.rgb(235, 235, 235));

        card.addView(divider);

        // Quantity controls
        LinearLayout quantityLayout = new LinearLayout(this);
        quantityLayout.setOrientation(LinearLayout.HORIZONTAL);
        quantityLayout.setGravity(Gravity.CENTER_VERTICAL);

        TextView quantityText = new TextView(this);
        quantityText.setText("Quantity: 0");
        quantityLabels.put(dishID, quantityText); // so the order summary can update it
        quantityText.setTextSize(13);
        quantityText.setTextColor(Color.rgb(75, 75, 75));

        // Add quantity button
        Button addButton = new Button(this);
        addButton.setText("ADD");
        addButton.setTextSize(12);
        addButton.setAllCaps(false);
        addButton.setTextColor(Color.WHITE);
        addButton.setMinHeight(dpToPx(42));
        addButton.setMinimumHeight(dpToPx(42));
        addButton.setPadding(
                dpToPx(12), 0, dpToPx(12), 0
        );

        addButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(111, 78, 170)
                )
        );

        LinearLayout.LayoutParams addParams =
                new LinearLayout.LayoutParams(
                        dpToPx(90),
                        dpToPx(44)
                );

        addParams.setMargins(0, 0, dpToPx(6), 0);
        addButton.setLayoutParams(addParams);

        // Remove button
        Button removeButton = new Button(this);
        removeButton.setText("-");
        removeButton.setTextSize(16);
        removeButton.setAllCaps(false);
        removeButton.setMinHeight(dpToPx(42));
        removeButton.setMinimumHeight(dpToPx(42));

        LinearLayout.LayoutParams removeParams =
                new LinearLayout.LayoutParams(
                        dpToPx(55),
                        dpToPx(44)
                );

        removeParams.setMargins(0, 0, dpToPx(10), 0);
        removeButton.setLayoutParams(removeParams);

        // Add dish to cart
        addButton.setOnClickListener(v -> {

            // find this dish in the cart if it is already there
            CartItem item = cart.get(dishID);

            // use the restaurant's name if it was found, otherwise the text saved on the dish
            String restaurantName;
            if (restaurant == null) {
                restaurantName = restaurantReference;
            } else {
                restaurantName = restaurant.name;
            }

            // first time this dish is added: create a new cart entry and store it under the dish ID
            if (item == null) {
                item = new CartItem(dishID, dishName, restaurantName, price, dishImageUri);
                cart.put(dishID, item);
            }

            item.quantity++; // increase quantity by 1

            quantityText.setText(
                    "Quantity: " + item.quantity
            );
            // recalculate the cart total shown at the bottom
            updateCartSummary();
        });

        // Remove dish from cart
        removeButton.setOnClickListener(v -> {

            // find this dish in the cart if it is already there
            CartItem item = cart.get(dishID);

            // only reduce the quantity if the dish is in the cart
            if (item != null && item.quantity > 0) {

                item.quantity--; // decrease quantity by 1

                if (item.quantity == 0) { // remove the dish from the cart completely at 0
                    cart.remove(dishID);
                }

                quantityText.setText(
                        "Quantity: " + item.quantity
                );

                updateCartSummary();
            }
        });

        // position add and '-' buttons, and quantity label next to each other
        quantityLayout.addView(addButton);
        quantityLayout.addView(removeButton);

        LinearLayout.LayoutParams quantityTextParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        quantityText.setLayoutParams(quantityTextParams);

        quantityLayout.addView(quantityText);

        card.addView(quantityLayout);

        // Add completed card to the menu
        menuContainer.addView(card);
    }


    // Calculate the current cart total
    private void updateCartSummary() {

        // reset the totals before recalculating
        orderTotal = 0.0;
        totalItems = 0;

        // add up price x quantity and the item count for every cart entry
        // go through every item in the cart
        for (CartItem item : cart.values()) {

            // add this dish's price x quantity to the order total
            orderTotal += item.price * item.quantity;
            // add this dish's quantity to the total number of items
            totalItems += item.quantity;
        }

        // show the item count and total at the bottom of the screen
        cartSummary.setText(
                String.format(
                        Locale.getDefault(),
                        "Your order: %d items | Total: $%.2f",
                        totalItems,
                        orderTotal
                )
        );
    }

    // Display the order summary as a bottom sheet before confirmation
    private void reviewOrder() {

        // warn the user and stop if the cart is empty
        if (cart.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please add at least one dish to your order.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // make sure the totals are up to date before they are shown
        updateCartSummary();

        // the sheet that slides up from the bottom of the screen
        BottomSheetDialog sheet = new BottomSheetDialog(this);

        // main layout of the sheet, with rounded top corners
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dpToPx(20), dpToPx(12), dpToPx(20), dpToPx(20));

        GradientDrawable sheetBackground = new GradientDrawable();
        sheetBackground.setColor(Color.WHITE);
        float topCorner = dpToPx(24);
        sheetBackground.setCornerRadii(new float[]{
                topCorner, topCorner, topCorner, topCorner, 0, 0, 0, 0
        });
        root.setBackground(sheetBackground);

        // small grey handle at the top so it looks like a draggable sheet
        View handle = new View(this);
        LinearLayout.LayoutParams handleParams =
                new LinearLayout.LayoutParams(dpToPx(40), dpToPx(4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.setMargins(0, 0, 0, dpToPx(16));
        handle.setLayoutParams(handleParams);
        handle.setBackground(makeRoundedFill(Color.rgb(210, 210, 215), 2));

        root.addView(handle);

        // title
        TextView titleText = new TextView(this);
        titleText.setText("Order summary");
        titleText.setTextSize(22);
        titleText.setTextColor(Color.rgb(32, 36, 58));
        titleText.setTypeface(null, Typeface.BOLD);

        root.addView(titleText);

        // number of items in the order
        TextView itemCountText = new TextView(this);
        itemCountText.setTextSize(13);
        itemCountText.setTextColor(Color.rgb(130, 130, 130));
        itemCountText.setPadding(0, dpToPx(2), 0, dpToPx(8));

        root.addView(itemCountText);

        // list of dishes, inside a scroll view that stops growing at about half the screen height
        LinearLayout itemsLayout = new LinearLayout(this);
        itemsLayout.setOrientation(LinearLayout.VERTICAL);

        ScrollView scrollView = new ScrollView(this) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int maxHeight = (int) (getResources().getDisplayMetrics().heightPixels * 0.5);
                super.onMeasure(
                        widthMeasureSpec,
                        MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST)
                );
            }
        };
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.addView(itemsLayout);

        root.addView(scrollView);

        // price labels and the order button, refreshed whenever a quantity changes
        TextView subtotalValue = new TextView(this);
        TextView totalValue = new TextView(this);
        Button placeOrderButton = new Button(this);

        Runnable refreshTotals = () -> {
            String totalAsText = String.format(Locale.getDefault(), "$%.2f", orderTotal);

            // show "1 item" or "2 items" depending on how many are in the order
            itemCountText.setText(totalItems + (totalItems == 1 ? " item" : " items"));
            subtotalValue.setText(totalAsText);
            totalValue.setText(totalAsText);
            placeOrderButton.setText("Place order \u2022 " + totalAsText);
        };

        // build one row (picture, details, quantity controls) for each cart item
        for (CartItem item : cart.values()) {
            addSummaryRow(itemsLayout, item, refreshTotals, sheet);
        }

        // thin line between the dishes and the price summary
        View summaryDivider = new View(this);
        LinearLayout.LayoutParams summaryDividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(1)
                );
        summaryDividerParams.setMargins(0, dpToPx(4), 0, dpToPx(8));
        summaryDivider.setLayoutParams(summaryDividerParams);
        summaryDivider.setBackgroundColor(Color.rgb(230, 230, 235));

        root.addView(summaryDivider);

        // price summary
        root.addView(makePriceRow("Subtotal", subtotalValue, false));
        root.addView(makePriceRow("Total", totalValue, true));

        // place order button
        placeOrderButton.setAllCaps(false);
        placeOrderButton.setTextSize(16);
        placeOrderButton.setTypeface(null, Typeface.BOLD);
        placeOrderButton.setTextColor(Color.WHITE);
        placeOrderButton.setStateListAnimator(null);
        placeOrderButton.setBackground(
                new RippleDrawable(
                        ColorStateList.valueOf(Color.argb(70, 255, 255, 255)),
                        makeRoundedFill(Color.rgb(111, 78, 170), 14),
                        makeRoundedFill(Color.WHITE, 14)
                )
        );

        LinearLayout.LayoutParams placeOrderParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(54)
                );
        placeOrderParams.setMargins(0, dpToPx(16), 0, dpToPx(4));
        placeOrderButton.setLayoutParams(placeOrderParams);

        // place the order when tapped: close the sheet, then save the order
        placeOrderButton.setOnClickListener(v -> {
            sheet.dismiss();
            placeOrder();
        });

        root.addView(placeOrderButton);

        // go back to the menu without ordering
        TextView backToMenu = new TextView(this);
        backToMenu.setText("Back to menu");
        backToMenu.setTextSize(15);
        backToMenu.setTypeface(null, Typeface.BOLD);
        backToMenu.setTextColor(Color.rgb(111, 78, 170));
        backToMenu.setGravity(Gravity.CENTER);
        backToMenu.setMinHeight(dpToPx(44));
        backToMenu.setOnClickListener(v -> sheet.dismiss());

        root.addView(backToMenu);

        // show the item count and prices for the first time
        refreshTotals.run();

        sheet.setContentView(root);

        sheet.setOnShowListener(dialogInterface -> {
            // make the sheet's own background see-through so the rounded corners show
            View sheetContainer = sheet.findViewById(
                    com.google.android.material.R.id.design_bottom_sheet
            );
            if (sheetContainer != null) {
                sheetContainer.setBackgroundColor(Color.TRANSPARENT);
            }

            // open fully instead of stopping half way up
            sheet.getBehavior().setSkipCollapsed(true);
            sheet.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        });

        sheet.show();
    }

    // Build one dish row for the order summary: picture, details and quantity controls
    private void addSummaryRow(
            LinearLayout itemsLayout,
            CartItem item,
            Runnable refreshTotals,
            BottomSheetDialog sheet) {

        // holds the row and the thin line under it, so both are removed together
        LinearLayout rowContainer = new LinearLayout(this);
        rowContainer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dpToPx(10), 0, dpToPx(10));

        // dish picture on the left
        ImageView dishImage = new ImageView(this);
        dishImage.setLayoutParams(
                new LinearLayout.LayoutParams(dpToPx(68), dpToPx(68))
        );
        dishImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        dishImage.setBackground(makeRoundedFill(Color.rgb(247, 247, 247), 12));
        dishImage.setClipToOutline(true);

        // load the dish image saved in the database (placeholder icon if it cannot be loaded)
        Glide.with(this)
                .load(item.dishImageUri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .fallback(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(dishImage);

        row.addView(dishImage);

        // middle column: dish name, restaurant and price for one
        LinearLayout detailsLayout = new LinearLayout(this);
        detailsLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );
        detailsParams.setMargins(dpToPx(12), 0, dpToPx(8), 0);
        detailsLayout.setLayoutParams(detailsParams);

        TextView nameText = new TextView(this);
        nameText.setText(item.dishName);
        nameText.setTextSize(15);
        nameText.setTextColor(Color.rgb(32, 36, 58));
        nameText.setTypeface(null, Typeface.BOLD);
        nameText.setMaxLines(2);

        detailsLayout.addView(nameText);

        TextView restaurantText = new TextView(this);
        restaurantText.setText(item.restaurantName == null ? "" : item.restaurantName);
        restaurantText.setTextSize(12);
        restaurantText.setTextColor(Color.rgb(130, 130, 130));
        restaurantText.setMaxLines(1);

        detailsLayout.addView(restaurantText);

        TextView unitPriceText = new TextView(this);
        unitPriceText.setText(
                String.format(Locale.getDefault(), "$%.2f each", item.price)
        );
        unitPriceText.setTextSize(12);
        unitPriceText.setTextColor(Color.rgb(130, 130, 130));

        detailsLayout.addView(unitPriceText);

        row.addView(detailsLayout);

        // right column: price for this dish and the quantity stepper
        LinearLayout rightColumn = new LinearLayout(this);
        rightColumn.setOrientation(LinearLayout.VERTICAL);
        rightColumn.setGravity(Gravity.END);

        TextView lineTotalText = new TextView(this);
        lineTotalText.setTextSize(15);
        lineTotalText.setTextColor(Color.rgb(32, 36, 58));
        lineTotalText.setTypeface(null, Typeface.BOLD);
        lineTotalText.setPadding(0, 0, 0, dpToPx(6));

        rightColumn.addView(lineTotalText);

        // quantity stepper: minus, quantity, plus
        LinearLayout stepper = new LinearLayout(this);
        stepper.setOrientation(LinearLayout.HORIZONTAL);
        stepper.setGravity(Gravity.CENTER_VERTICAL);

        GradientDrawable stepperBackground = makeRoundedFill(Color.WHITE, 18);
        stepperBackground.setStroke(dpToPx(1), Color.rgb(220, 220, 225));
        stepper.setBackground(stepperBackground);

        TextView minusButton = makeStepperButton("\u2212");
        TextView plusButton = makeStepperButton("+");

        TextView quantityValue = new TextView(this);
        quantityValue.setMinWidth(dpToPx(24));
        quantityValue.setGravity(Gravity.CENTER);
        quantityValue.setTextSize(14);
        quantityValue.setTextColor(Color.rgb(32, 36, 58));
        quantityValue.setTypeface(null, Typeface.BOLD);

        stepper.addView(minusButton);
        stepper.addView(quantityValue);
        stepper.addView(plusButton);

        rightColumn.addView(stepper);

        row.addView(rightColumn);

        // shows this dish's quantity and the price for all of them
        Runnable refreshRow = () -> {
            quantityValue.setText(String.valueOf(item.quantity));
            lineTotalText.setText(
                    String.format(Locale.getDefault(), "$%.2f", item.price * item.quantity)
            );
        };

        // plus: one more of this dish
        plusButton.setOnClickListener(v -> {
            item.quantity++;
            refreshRow.run();
            syncMenuQuantity(item);
            updateCartSummary();
            refreshTotals.run();
        });

        // minus: one less, and remove the dish when the last one is taken away
        minusButton.setOnClickListener(v -> {
            if (item.quantity > 1) {
                item.quantity--;
                refreshRow.run();
            } else {
                item.quantity = 0;
                cart.remove(item.dishID);
                itemsLayout.removeView(rowContainer);
            }

            syncMenuQuantity(item);
            updateCartSummary();

            // nothing left to order, so close the sheet
            if (cart.isEmpty()) {
                sheet.dismiss();
                return;
            }

            refreshTotals.run();
        });

        refreshRow.run();

        rowContainer.addView(row);

        // thin line under the row
        View rowDivider = new View(this);
        rowDivider.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(1)
                )
        );
        rowDivider.setBackgroundColor(Color.rgb(238, 238, 242));

        rowContainer.addView(rowDivider);

        itemsLayout.addView(rowContainer);
    }

    // Keep the quantity label on the menu card in step with the order summary
    private void syncMenuQuantity(CartItem item) {
        TextView label = quantityLabels.get(item.dishID);

        if (label != null) {
            label.setText("Quantity: " + item.quantity);
        }
    }

    // Build a minus or plus button for the quantity stepper
    private TextView makeStepperButton(String symbol) {
        TextView button = new TextView(this);
        button.setText(symbol);
        button.setTextSize(18);
        button.setTypeface(null, Typeface.BOLD);
        button.setTextColor(Color.rgb(111, 78, 170));
        button.setGravity(Gravity.CENTER);
        button.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(36), dpToPx(36)));

        // ripple effect when tapped
        TypedValue ripple = new TypedValue();
        getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless,
                ripple,
                true
        );
        button.setBackgroundResource(ripple.resourceId);

        return button;
    }

    // Build a row with a label on the left and a price on the right
    private LinearLayout makePriceRow(String label, TextView valueText, boolean isTotal) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dpToPx(4), 0, dpToPx(4));

        int textColor = isTotal ? Color.rgb(32, 36, 58) : Color.rgb(110, 110, 120);
        int textSize = isTotal ? 18 : 14;

        TextView labelText = new TextView(this);
        labelText.setText(label);
        labelText.setTextSize(textSize);
        labelText.setTextColor(textColor);
        labelText.setLayoutParams(
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        valueText.setTextSize(textSize);
        valueText.setTextColor(textColor);

        if (isTotal) {
            labelText.setTypeface(null, Typeface.BOLD);
            valueText.setTypeface(null, Typeface.BOLD);
        }

        row.addView(labelText);
        row.addView(valueText);

        return row;
    }

    // Build a rounded rectangle background in the given colour
    private GradientDrawable makeRoundedFill(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dpToPx(radiusDp));
        return shape;
    }

    // Save the confirmed order to the database and reset the cart
    private void placeOrder() {

        // build text like 'Dish x2, Other Dish x1' to store with the order
        StringBuilder orderDetails = new StringBuilder();

        // go through every item in the cart
        for (CartItem item : cart.values()) {
            // add a comma and space before this item, unless it is the first one
            if (orderDetails.length() > 0) {
                orderDetails.append(", ");
            }

            // add the dish name and quantity, e.g. "Krabby Patty x2"
            orderDetails.append(item.dishName)
                    .append(" x")
                    .append(item.quantity);
        }

        // record the current date and time as text
        String orderDate = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date());

        // save the order for the 'customer' account; -1 means saving failed
        long savedOrder = orderDatabase.saveCustomerOrder(
                CustomerSession.getCustomerEmail(this),
                orderDate,
                orderDetails.toString(),
                orderTotal
        );

        // Saved: tell the user, empty the cart and refresh the screen
        if (savedOrder != -1) {
            Toast.makeText(
                    this,
                    "Order confirmed and saved.",
                    Toast.LENGTH_LONG
            ).show();

            cart.clear();
            updateCartSummary();
            recreate();
        } else {
            // Saving failed: show an error message
            Toast.makeText(
                    this,
                    "There was a problem saving your order.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Restaurant information model.
    private static class RestaurantInfo {

        String id;
        String name;
        String style;
        String location;
        double minimumCharge;
        String imageUri;

        // Constructor: stores all of the restaurant details
        RestaurantInfo(
                String id,
                String name,
                String style,
                String location,
                double minimumCharge,
                String imageUri) {

            this.id = id;
            this.name = name;
            this.style = style;
            this.location = location;
            this.minimumCharge = minimumCharge;
            this.imageUri = imageUri;
        }
    }

    // Selected dish information model
    private static class CartItem {

        String dishID;
        String dishName;
        String restaurantName;
        String dishImageUri;
        double price;
        int quantity;

        // Constructor: stores the dish details; the quantity starts at 0
        CartItem(
                String dishID,
                String dishName,
                String restaurantName,
                double price,
                String dishImageUri) {

            this.dishID = dishID;
            this.dishName = dishName;
            this.restaurantName = restaurantName;
            this.price = price;
            this.dishImageUri = dishImageUri;
            this.quantity = 0;
        }
    }

    // Runs when the screen closes: release all database connections.
    @Override
    protected void onDestroy() {
        if (foodDatabase != null) {
            foodDatabase.close();
        }
        if (restaurantDatabase != null) {
            restaurantDatabase.close();
        }
        if (orderDatabase != null) {
            orderDatabase.close();
        }
        super.onDestroy();
    }
}