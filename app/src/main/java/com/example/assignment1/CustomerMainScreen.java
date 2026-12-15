package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/*
    This file is the customer home screen, this screen greets the customer and provides links to
    ordering, past orders and logout screens.
 */
public class CustomerMainScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check that a customer is logged in before showing the customer screen.
        if (!CustomerSession.isLoggedIn(this)) {
            Intent loginIntent = new Intent(CustomerMainScreen.this, LoginScreen.class);
            loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(loginIntent);
            finish();
            return;
        }

        // attach the customer main screen layout.
        setContentView(R.layout.activity_customer_main_screen);

        // display the logged in customer's name.
        TextView welcomeText = findViewById(R.id.customerWelcomeText);
        welcomeText.setText("Hi " + CustomerSession.getCustomerName(this));

        // connect the View Past Orders and Logout buttons to their handler methods.
        findViewById(R.id.viewPastOrders).setOnClickListener(v -> viewPastOrders());
        findViewById(R.id.customerLogout).setOnClickListener(v -> logout());
    }

    // Open Customer Order Screen
    public void toOrderScreen(View v) {
        if (!CustomerSession.isLoggedIn(this)) {
            Intent loginIntent = new Intent(CustomerMainScreen.this, LoginScreen.class);
            startActivity(loginIntent);
            finish();
            return;
        }
        Intent nextIntent = new Intent(CustomerMainScreen.this, CustomerOrderScreen.class);
        startActivity(nextIntent);
    }

    // Open Customer Past Orders screen
    private void viewPastOrders() {
        Intent intent = new Intent(CustomerMainScreen.this, CustomerPastOrderScreen.class);
        startActivity(intent);
    }

    // Return to the login screen and clear the customer screens from the back stack.
    private void logout() {
        CustomerSession.logout(this);
        Intent loginIntent = new Intent(CustomerMainScreen.this, LoginScreen.class);
        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(loginIntent);
        finish(); // close this screen so it is removed from the back stack.
    }

}
