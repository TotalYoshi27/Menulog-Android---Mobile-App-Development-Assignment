package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.security.MessageDigest;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.SecretKeyFactory;

public class LoginScreen extends AppCompatActivity {

    // UI controls: the email box, password box, login button, create account button
    private EditText emailEdit, passwordEdit;
    private Button login;

    private Button createAccount;
    private RestaurantDatabaseManager databaseManager;

    // Emails and passwords are stored as salted PBKDF2 hashes, not plain text.
    // PBKDF2 settings: how many hashing rounds to run and how long the resulting hash is (in bits).
    private static final int HASH_ITERATIONS = 120000;
    private static final int HASH_LENGTH_BITS = 256;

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

    // Admin email hash
    private static final String ADMIN_EMAIL_SALT = "nxrvJTxJ+VhArrsrE+fbUw==";
    private static final String ADMIN_EMAIL_HASH = "n3tJNhk1L6K28TnjOZoSGLKN9q5b9RqbmUvHlidFA64=";

    // Admin password hash
    private static final String ADMIN_PASSWORD_SALT = "e69aYcuZmII4VGjv1eAMlg==";
    private static final String ADMIN_PASSWORD_HASH = "sp9BWwYTiUjRtz0YG2qt8Og5MUjQhkFPrclDol/rezs=";

    // Customer email hash
    private static final String CUSTOMER_EMAIL_SALT = "RRbs5RStqPl5JlY8iE+JLQ==";
    private static final String CUSTOMER_EMAIL_HASH = "y75704gK8JOyIAIbL85P0Yylh71DG7c/aMqJwdZhNP8=";

    // Customer password hash
    private static final String CUSTOMER_PASSWORD_SALT = "EgWKM1PWr/3UmE3tNHj33g==";
    private static final String CUSTOMER_PASSWORD_HASH = "54Ekrg1dm/fzpa2VTOa5aPv0INyX9ybEBV+uT0G3PRY=";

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

        databaseManager = new RestaurantDatabaseManager(this);

        // Open the customer registration screen.
        createAccount.setOnClickListener(v -> {
            Intent intent = new Intent(LoginScreen.this, RegisterCustomerScreen.class);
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

            try {
                /*
                    If entered admin credentials match against salted hashes.
                    Direct to admin main screen
                 */
                if (matchesHash(email, ADMIN_EMAIL_SALT, ADMIN_EMAIL_HASH)
                        && matchesHash(password, ADMIN_PASSWORD_SALT, ADMIN_PASSWORD_HASH)) {
                    Intent nextIntent = new Intent(LoginScreen.this, AdminMainScreen.class);
                    nextIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(nextIntent);
                }
                /*
                    Check whether the entered details belong to a registered customer.
                    Direct to customer main screen if successful.
                 */
                else {
                    String customerName = databaseManager.authenticateCustomer(email, password);

                    if (customerName != null) {
                        // Save the customer's details for the current session.
                        CustomerSession.login(LoginScreen.this, customerName, email);

                        Intent nextIntent = new Intent(
                                LoginScreen.this, CustomerMainScreen.class);
                        nextIntent.addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(nextIntent);
                    } else {
                        // Toast appears to inform the user that the email or password is incorrect.
                        Toast.makeText(LoginScreen.this,
                                "Email or password is incorrect, try again",
                                Toast.LENGTH_SHORT).show();
                        passwordEdit.setText("");
                    }
                }
            } catch (Exception e) {
                // Hashing failed unexpectedly: tell the user to try again.
                Toast.makeText(LoginScreen.this,
                        "Unable to verify login details. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Checks the email is a valid email address (for example name@example.com)
    static boolean isValidEmail(String email) {
        return email != null
                && email.length() <= MAX_EMAIL_LENGTH
                && EMAIL_PATTERN.matcher(email).matches();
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

    // Uses PBKDF2-HMAC-SHA256 with a unique salt for each stored value.
    private static boolean matchesHash(String enteredValue, String saltBase64, String expectedHashBase64)
            throws Exception {
        // Convert the stored salt and expected hash from Base64 text back into raw bytes.
        byte[] salt = Base64.decode(saltBase64, Base64.DEFAULT);
        byte[] expectedHash = Base64.decode(expectedHashBase64, Base64.DEFAULT);

        // Describe the hashing job: the typed value, the salt, the iteration count and the output length.
        PBEKeySpec spec = new PBEKeySpec(
                enteredValue.toCharArray(), salt, HASH_ITERATIONS, HASH_LENGTH_BITS);
        try {
            // hash the typed value using PBKDF2 with HMAC-SHA256.
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] actualHash = factory.generateSecret(spec).getEncoded();
            // compare the hashes in constant time and return true only if they match.
            return MessageDigest.isEqual(expectedHash, actualHash);
        } finally {
            // wipe the typed value from memory whether or not hashing succeeded.
            spec.clearPassword();
        }
    }
}