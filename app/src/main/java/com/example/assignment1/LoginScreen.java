package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.Locale;
import java.util.regex.Pattern;

/*
    This file is the login screen, it validates the email and password, then sends admins and
    customers to their own screens.
 */
public class LoginScreen extends AppCompatActivity {

    // UI variables (linked to the layout):
    private EditText emailEdit, passwordEdit;
    private Button login;
    private Button createAccount;

    // Database manager:
    private UserDatabaseManager userManager;

    // Email rules: the email must be a valid email address, such as name@example.com
    private static final int MAX_EMAIL_LENGTH = 254;
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^(?!.*\\.\\.)[A-Za-z0-9](?:[A-Za-z0-9._%+-]*[A-Za-z0-9])?@"
                    + "(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$");

    // Characters that can be typed into the email box (letters, numbers and . _ % + - @)
    private static final Pattern EMAIL_CHARACTER = Pattern.compile("[A-Za-z0-9._%+@-]");

    // Password rules: 8 to 32 characters, using letters, numbers and common symbols, with no spaces
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 32;
    private static final String PASSWORD_CHARACTERS = "[A-Za-z0-9!@#$%^&*()_+=.,?-]";
    private static final Pattern PASSWORD_CHARACTER = Pattern.compile(PASSWORD_CHARACTERS);
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^" + PASSWORD_CHARACTERS + "{" + MIN_PASSWORD_LENGTH + "," + MAX_PASSWORD_LENGTH + "}$");

    // Setup layout and login button of screen
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_screen);

        // Link variable names with the UI controls above
        emailEdit = findViewById(R.id.emailTxt);
        passwordEdit = findViewById(R.id.passwordTxt);
        createAccount = findViewById(R.id.CreateAccountBtn);
        login = findViewById(R.id.LoginBtn);

        // only let valid email characters be typed into the email box, up to the maximum length
        emailEdit.setFilters(new InputFilter[]{
                allowOnly(EMAIL_CHARACTER),
                new InputFilter.LengthFilter(MAX_EMAIL_LENGTH)
        });

        // only let letters, numbers and common symbols be typed into the password box (no spaces)
        passwordEdit.setFilters(new InputFilter[]{
                allowOnly(PASSWORD_CHARACTER),
                new InputFilter.LengthFilter(MAX_PASSWORD_LENGTH)
        });

        userManager = new UserDatabaseManager(this);

        // Open the customer registration screen.
        createAccount.setOnClickListener(v -> {
            Intent intent = new Intent(LoginScreen.this, CustomerRegisterScreen.class);
            startActivity(intent);
        });


        // when Login is tapped, check the inputs and decide where to send the user.
        login.setOnClickListener(view -> {
            // read the typed email (trimmed and lowercase, so capital letters do not matter)
            // and the password (exactly as typed, because passwords are case sensitive).
            String email = emailEdit.getText().toString().trim().toLowerCase(Locale.ROOT);
            String password = passwordEdit.getText().toString();

            // clear any error messages left from the last attempt
            emailEdit.setError(null);
            passwordEdit.setError(null);

            // check the email is entered and in a valid format
            if (email.isEmpty()) {
                emailEdit.setError("Email address is required");
                emailEdit.requestFocus();
                return;
            }

            if (!isValidEmail(email)) {
                emailEdit.setError("Enter a valid email address, for example name@example.com");
                emailEdit.requestFocus();
                return;
            }

            // check the password is entered and uses only allowed characters and length
            if (password.isEmpty()) {
                passwordEdit.setError("Password is required");
                passwordEdit.requestFocus();
                return;
            }

            if (!isValidPassword(password)) {
                passwordEdit.setError("Password must be " + MIN_PASSWORD_LENGTH + " to "
                        + MAX_PASSWORD_LENGTH + " characters, using letters, numbers or symbols (no spaces)");
                passwordEdit.requestFocus();
                return;
            }

            // Look the user up in the Users table. Passwords are checked against salted hashes.
            UserDatabaseManager.User user = userManager.authenticate(email, password);

            if (user == null) {
                // Toast appears to inform the user that the email or password is incorrect.
                Toast.makeText(LoginScreen.this,
                        "Email or password is incorrect, try again",
                        Toast.LENGTH_SHORT).show();
                passwordEdit.setText("");
                return;
            }

            Intent nextIntent;
            if (user.isAdmin()) {
                // Admin accounts go to the admin main screen.
                nextIntent = new Intent(LoginScreen.this, AdminMainScreen.class);
            } else {
                // Save the customer's details for the current session, then open the customer screen.
                CustomerSession.login(LoginScreen.this, user.name, user.email);
                nextIntent = new Intent(LoginScreen.this, CustomerMainScreen.class);
            }
            nextIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(nextIntent);
        });
    }

    @Override
    protected void onDestroy() {
        if (userManager != null) {
            userManager.close();
        }
        super.onDestroy();
    }

    // Checks the email is a valid email address (for example name@example.com)
    static boolean isValidEmail(String email) {

        // an email that was never entered (null) is not valid
        if (email == null) {
            return false;
        }

        // an email longer than the maximum allowed length (254 characters) is not valid
        if (email.length() > MAX_EMAIL_LENGTH) {
            return false;
        }

        // the whole email must match the allowed email pattern, e.g. name@example.com
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return false;
        }

        // it passed all three checks, so the email is valid
        return true;
    }

    // Checks the password is the right length and only uses letters, numbers and allowed symbols
    static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    // Filter that only keeps typed characters that match the allowed pattern for email and password
    private static InputFilter allowOnly(Pattern allowedCharacter) {
        return (source, start, end, dest, dstart, dend) -> {

            /*
            source - what is being entered
            start - where does the new text start
            end - where does the new text stop
            dest - the text already inside the EditText field
            dstart - the position in dest where the new text will be inserted
            dend - what existing text will be replaced in dest
             */

            StringBuilder allowed = new StringBuilder();

            // go through each typed (or pasted) character and keep only the allowed ones
            for (int i = start; i < end; i++) {
                char typed = source.charAt(i);

                if (allowedCharacter.matcher(String.valueOf(typed)).matches()) {
                    allowed.append(typed);
                }
            }

            // if all characters are allowed, accept the text as entered.
            if (allowed.length() == end - start) {
                return null;
            }

            // otherwise, return only the allowed characters.
            return allowed.toString();
        };
    }
}