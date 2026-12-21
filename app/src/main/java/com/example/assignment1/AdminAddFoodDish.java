package com.example.assignment1;

import android.net.Uri;
import android.graphics.Color;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

/*
    This file is the admin screen (fragment), responsible for adding a new food/dish record,
    including its food/dish ID, name of food/dish, restaurant (chosen from the existing restaurants),
    ingredients used in food/dish, price of food/dish and image of the food/dish.
 */
public class AdminAddFoodDish extends Fragment {

    // UI variables (linked to the layout):
    private TextView response;

    // fooddish ID, FoodDish Name, Ingredients, Price
    private EditText id, name, ingred, price;
    private Spinner resSpinner; // dropdown of the existing restaurant names
    private Button addButton, backButton;
    private Button selectImageButton;
    private ImageView foodDishImage;

    // Database managers:
    private FoodDishDatabaseManager mydManager1;
    private RestaurantDatabaseManager resManager;

    // To store the selected food/dish image:
    private Uri selectedImageUri;

    // To select an image from the device:
    private ActivityResultLauncher<String[]> imagePicker;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // To open the device image picker
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    // continue only if the user actually picked an image (not cancelled)
                    if (uri != null) {
                        // remember the chosen image so it can be saved with the record
                        selectedImageUri = uri;

                        try {
                            // ask Android to keep read access to this image so it can still be shown later
                            requireContext().getContentResolver()
                                    .takePersistableUriPermission(
                                            uri,
                                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        // show a preview of the chosen image
                        foodDishImage.setImageURI(selectedImageUri);

                        Toast.makeText(
                                getContext(),
                                "Food/Dish image selected",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    // Builds the form and connects all of its buttons
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // load the add-food/dish form layout
        View addViewFoodDish = inflater.inflate(
                R.layout.fragment_admin_add_food_dish,
                container,
                false
        );

        // declare database and form variables
        mydManager1 = new FoodDishDatabaseManager(getActivity());

        // link variables with UI controls
        response = addViewFoodDish.findViewById(R.id.response);

        id = addViewFoodDish.findViewById(R.id.food_dish_ID_txt);
        // automatically generate the next available Food/Dish ID
        id.setText(mydManager1.getNextFoodDishID());
        // prevent the administrator from manually changing the ID
        id.setFocusable(false);
        id.setFocusableInTouchMode(false);
        id.setCursorVisible(false);
        id.setClickable(false);

        // link the dish name, ingredients and price fields
        name = addViewFoodDish.findViewById(R.id.food_dish_name_txt);
        ingred = addViewFoodDish.findViewById(R.id.ingredients_txt);
        price = addViewFoodDish.findViewById(R.id.price_txt);

        // link the Add and Select Image buttons and the image preview
        addButton = addViewFoodDish.findViewById(R.id.add_dish_button);
        selectImageButton = addViewFoodDish.findViewById(R.id.select_food_dish_image_button);
        foodDishImage = addViewFoodDish.findViewById(R.id.food_dish_image);

        // hide the response message area
        response.setVisibility(View.GONE);

        // fill the restaurant dropdown with the names of the existing restaurants
        resSpinner = addViewFoodDish.findViewById(R.id.food_dish_restaurant_spinner);
        resManager = new RestaurantDatabaseManager(requireContext());
        ArrayList<String> restaurantNames = resManager.getRestaurantNames();

        // the first item is a placeholder, so the administrator has to choose a restaurant themselves
        ArrayList<String> restaurantOptions = new ArrayList<>();
        restaurantOptions.add("No restaurant selected");
        restaurantOptions.addAll(restaurantNames);

        // colours for the grey placeholder and the normal restaurant names
        final int placeholderColour = Color.parseColor("#888896");
        final int textColour = Color.parseColor("#202033");

        ArrayAdapter<String> restaurantAdapter = new ArrayAdapter<String>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                restaurantOptions
        ) {
            // the placeholder cannot be picked from the open list
            @Override
            public boolean isEnabled(int position) {
                return position != 0;
            }

            // show the placeholder in grey (like hint text) when it is the selected item
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView item = (TextView) super.getView(position, convertView, parent);
                item.setTextColor(position == 0 ? placeholderColour : textColour);
                return item;
            }

            // show the placeholder in grey in the open list as well
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView item = (TextView) super.getDropDownView(position, convertView, parent);
                item.setTextColor(position == 0 ? placeholderColour : textColour);
                return item;
            }
        };

        restaurantAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        resSpinner.setAdapter(restaurantAdapter);

        // a food/dish must belong to a restaurant, so stop adding if none exist yet
        if (restaurantNames.isEmpty()) {
            addButton.setEnabled(false);
            Toast.makeText(
                    getContext(),
                    "No restaurants available. Please add a restaurant first",
                    Toast.LENGTH_SHORT
            ).show();
        }

        // to select a food/dish image
        selectImageButton.setOnClickListener(v -> {
            imagePicker.launch(new String[]{"image/*"});
        });

        addButton.setOnClickListener(v -> { // validate the form, then save the food/dish

            // Check that the required fields have been entered
            if (id.getText().toString().trim().isEmpty()
                    || name.getText().toString().trim().isEmpty()
                    || ingred.getText().toString().trim().isEmpty()
                    || price.getText().toString().trim().isEmpty()) {

                Toast.makeText(
                        getContext(),
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT
                ).show();

                return; // returns toast statement - empty fields
            }

            // a restaurant must be chosen (the first item is the "No restaurant selected" placeholder)
            if (resSpinner.getSelectedItemPosition() == 0) {

                Toast.makeText(
                        getContext(),
                        "Please select a restaurant",
                        Toast.LENGTH_SHORT
                ).show();

                return; // returns toast statement - no restaurant selected
            }

            // Check that a food/dish image has been selected
            if (selectedImageUri == null) {
                Toast.makeText(
                        getContext(),
                        "Please select a food/dish image",
                        Toast.LENGTH_SHORT
                ).show();

                return; // returns toast statement - no image selected
            }

            // the restaurant chosen in the dropdown
            String selectedRestaurant = resSpinner.getSelectedItem().toString();

            try {
                // convert the typed price into a number
                double dishPrice = Double.parseDouble(
                        price.getText().toString().trim()
                );

                // reject negative prices
                if (dishPrice < 0) {
                    Toast.makeText(
                            getContext(),
                            "Price cannot be negative",
                            Toast.LENGTH_SHORT
                    ).show();

                    return; // returns toast statement - negative charge
                }

                // Insert input taken from the form into the database
                boolean recInserted = mydManager1.addRowFoodDish(
                        id.getText().toString().trim(),
                        name.getText().toString().trim(),
                        selectedRestaurant,
                        ingred.getText().toString().trim(),
                        dishPrice,

                        // the image is required (checked above), so an image is always selected here
                        selectedImageUri.toString()
                );

                // Insert succeeded: confirm to the user and reset the form
                if (recInserted) {

                    Toast.makeText(
                            getContext(),
                            "Food/Dish added successfully!",
                            Toast.LENGTH_SHORT
                    ).show();

                    // clear the form and generate the next available ID
                    id.setText(mydManager1.getNextFoodDishID());
                    name.setText("");
                    resSpinner.setSelection(0); // back to the "No restaurant selected" placeholder
                    ingred.setText("");
                    price.setText("");

                    // clear the selected image
                    selectedImageUri = null;
                    foodDishImage.setImageResource(
                            android.R.drawable.ic_menu_gallery
                    );
                } else {

                    // Insert failed (for example a duplicate ID): tell the user
                    Toast.makeText(
                            getContext(),
                            "Food/Dish could not be added",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            } catch (NumberFormatException e) {
                // The price was not a valid number: tell the user
                Toast.makeText(
                        getContext(),
                        "Please enter a valid price",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // link the Back button to the UI
        backButton = addViewFoodDish.findViewById(R.id.back_to_food_dish_button);

        // return to the Restaurant Screen when the Back button is clicked
        backButton.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        // return the finished form back to Android to display
        return addViewFoodDish;
    }
}