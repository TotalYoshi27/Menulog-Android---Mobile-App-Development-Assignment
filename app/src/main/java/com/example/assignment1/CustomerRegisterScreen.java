package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.Locale;

/*
    This file is the screen where a new customer creates an account.
 */
public class CustomerRegisterScreen extends AppCompatActivity {
    // UI variables (linked to the layout):
    private EditText nameEdit, emailEdit, passwordEdit, confirmPasswordEdit;

    // Database manager:
    private UserDatabaseManager databaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_customer_screen);

        nameEdit = findViewById(R.id.customerNameTxt);
        emailEdit = findViewById(R.id.customerEmailTxt);
        passwordEdit = findViewById(R.id.customerPasswordTxt);
        confirmPasswordEdit = findViewById(R.id.confirmPasswordTxt);

        Button registerButton = findViewById(R.id.registerCustomerBtn);
        Button backButton = findViewById(R.id.backToLoginBtn);

        databaseManager = new UserDatabaseManager(this);

        // Register the customer account.
        registerButton.setOnClickListener(v -> registerCustomer());

        // Return to the login screen.
        backButton.setOnClickListener(v -> finish());
    }

    // Validate the entered information and register a new customer.
    private void registerCustomer() {

        String name = nameEdit.getText().toString().trim();
        String email = emailEdit.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = passwordEdit.getText().toString();
        String confirmPassword = confirmPasswordEdit.getText().toString();

        nameEdit.setError(null);
        emailEdit.setError(null);
        passwordEdit.setError(null);
        confirmPasswordEdit.setError(null);

        if (name.isEmpty()) {
            nameEdit.setError("Name is required");
            nameEdit.requestFocus();
            return;
        }

        if (email.isEmpty() || !LoginScreen.isValidEmail(email)) {
            emailEdit.setError("Enter a valid email address");
            emailEdit.requestFocus();
            return;
        }

        if (!LoginScreen.isValidPassword(password)) {
            passwordEdit.setError("Password must be 8 to 32 characters, using letters, numbers or symbols (no spaces)");
            passwordEdit.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordEdit.setError("Passwords do not match");
            confirmPasswordEdit.requestFocus();
            return;
        }

        // Save the new customer account.
        boolean registered = databaseManager.registerCustomer(name, email, password);

        if (registered) {
            Toast.makeText(this,
                    "Account created successfully. Please sign in.",
                    Toast.LENGTH_LONG).show();

            Intent intent = new Intent(
                    CustomerRegisterScreen.this, LoginScreen.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this,
                    "An account with this email may already exist.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        super.onDestroy();
    }
}