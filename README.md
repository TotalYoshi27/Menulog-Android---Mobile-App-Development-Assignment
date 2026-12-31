# Assignment 1 - MenuLog Android Application

[![Android](https://img.shields.io/badge/Android-Application-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Java](https://img.shields.io/badge/Java-8-orange?logo=openjdk)](https://www.java.com/)
[![SQLite](https://img.shields.io/badge/SQLite-Database-003B57?logo=sqlite)](https://www.sqlite.org/)
[![Glide](https://img.shields.io/badge/Glide-4.16-blue)](https://github.com/bumptech/glide)
[![Gradle](https://img.shields.io/badge/Gradle-8.2-02303A?logo=gradle)](https://gradle.org/)
[![Android Studio](https://img.shields.io/badge/Android%20Studio-Development-3DDC84?logo=androidstudio)](https://developer.android.com/studio)

The goal of this assignment is to design and develop a fully functional **Android food ordering application called MenuLog** that allows customers to register, log in, browse restaurants, view available food dishes, create orders and access their previous orders, while administrators manage restaurant and food dish records.

This project builds upon a Mobile App Development assignment that I built from scratch as part of my studies at Western Sydney University in 2024. In 2026, I returned to that original work and improved it into this current version, turning an administrator-focused app with hardcoded logins and manually entered orders into a complete food ordering app. Customers can now register, browse, order and review their own past orders, passwords are hashed, the database is restructured, images are supported, and the admin screens were extended and polished. See [Updates from the Original Project](#updates-from-the-original-project) for the full list.

The application uses a single SQLite database to store users, restaurant information, food dishes and customer orders. It provides separate interfaces for administrators and customers, with login authentication determining which features are available.

## Table of Contents

1. [Application Overview](#application-overview)
2. [Updates from the Original Project](#updates-from-the-original-project)
3. [Demo Video](#demo-video)
4. [Screenshots](#screenshots)
5. [Test Credentials](#test-credentials)
6. [Success Criteria](#success-criteria)
7. [Requirements](#requirements)
    1. [Home Screen](#home-screen)
    2. [Login Screen](#login-screen)
    3. [Register Screen](#register-screen)
    4. [Customer Application](#customer-application)
        1. [Customer Home Screen](#customer-home-screen)
        2. [Restaurant and Food Ordering](#restaurant-and-food-ordering)
        3. [Order Summary and Checkout](#order-summary-and-checkout)
        4. [Past Orders](#past-orders)
    5. [Admin Application](#admin-application)
        1. [Admin Home Screen](#admin-home-screen)
        2. [Restaurant Management](#restaurant-management)
        3. [Food Dish Management](#food-dish-management)
8. [Authentication](#authentication)
9. [Database Integration](#database-integration)
10. [Prerequisites](#prerequisites)
11. [Installing the Project](#installing-the-project)
12. [Running the Project](#running-the-project)
13. [Database Setup](#database-setup)
14. [Project Structure](#project-structure)
    1. [Application Source Code](#application-source-code)
    2. [Resources](#resources)
    3. [Database Classes](#database-classes)
15. [Database Schema](#database-schema)
16. [Application Notes](#application-notes)
17. [Final Notes](#final-notes)

---

## Application Overview

MenuLog is an Android food ordering application that provides two different user experiences:

- **Customer:** Register an account, browse available restaurants and food dishes, select quantities, place orders and view previous purchases.
- **Administrator:** Manage restaurant and food dish records, including creating, viewing, updating, deleting and controlling their availability.

The application uses Java for its application logic, XML for its user interface layouts and SQLite for persistent local data storage.

### Application Features

| Feature | Description |
|---|---|
| Login | Separate administrator and customer authentication using hashed passwords |
| Customer Registration | New customers can create an account from the login screen |
| Restaurant Management | Create, view, update and delete restaurant records |
| Food Dish Management | Create, view, update and delete food dish records |
| Availability Management | Activate or deactivate restaurants and food dishes |
| Restaurant Browsing | Display available restaurants and their information |
| Food Ordering | Browse food dishes and select quantities |
| Order Summary | Review selected dishes, quantities and total cost |
| Order Confirmation | Save confirmed orders into the database |
| Past Orders | Retrieve and display previously placed customer orders with quantity, price and total |
| Image Support | Display restaurant logos and food dish images |

---

## Updates from the Original Project

The original 2024 project was mainly an administrator app. It could add, view, edit and delete restaurants, and add, view and clear food dishes. Customers could only type what they wanted into a form rather than choosing from a menu, and the admin and customer logins were hardcoded. The table below summarises what was added or changed in this current version.

| Area | Original 2024 project                                                               | This Current Version (2026)                                                                                                                 |
|---|-------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| Login | Hardcoded `admin` / `customer` username and password checks in `LoginScreen.java`   | Email and password login against a `Users` table, with email and password validation and an `ADMIN` / `CUSTOMER` role                       |
| Password security | Plain-text passwords written in the code                                            | Salted PBKDF2-HMAC-SHA256 hashes, compared in constant time (`PasswordHasher.java`)                                                         |
| Customer accounts | None                                                                                | Customer registration screen, plus `CustomerSession` to remember who is logged in                                                           |
| Customer app | Order screen made of text boxes to type an order into, with no menu, cart or saving | Customer home screen, ordering screen with cart and order summary, order confirmation, and a past orders screen                             |
| Orders | Not saved                                                                           | Saved to a `CustomerOrders` table; past orders show quantity, price and line total                                                          |
| Database structure | Two separate database helpers (restaurants and food dishes), version 1              | One shared `AppDatabaseHelper` (version 12) with four tables, and a manager class for each table (users, restaurants, food dishes, orders)  |
| Sample data | None, records entered by hand                                                       | `DatabaseSeeder.java` inserts sample users, restaurants, dishes and past orders when the database is created                                |
| Availability | Not supported                                                                       | Restaurants and dishes can be set active or inactive, and inactive ones are hidden from customers                                           |
| Images | None                                                                                | Restaurant logos and dish images (loaded with Glide), selected from the device by the admin                                                 |
| Admin food dishes | Add, view and clear all only (no way to edit or delete a single dish)               | Add, view, edit and delete a single dish (`AdminEditFoodDish`), plus clear all, with a dropdown of IDs and names to choose the dish to edit |
| Food dish restaurant | Restaurant name typed into a text box                                               | Restaurant chosen from a dropdown of the existing restaurants (`No restaurant selected` must be changed before a dish can be added)         |
| Admin tables | Basic list                                                                          | Centred tables with `($)` units, balanced column widths and full-width layout                                                               |
| Code layout | Screens named `AddRestaurant`, `ViewFoodDish`, `OrderScreen` and so on              | Renamed with `Admin` and `Customer` prefixes, with a description comment at the top of every file and commented variable declarations       |

---

## Demo Video

A captioned screen recording of MenuLog running on the emulator. It shows a customer registering, logging in and placing an order, then an administrator adding, editing and deleting restaurants and food/dishes, with each change appearing on the customer menu.

[![MenuLog demo video](https://img.youtube.com/vi/tp-U1SB8UjU/hqdefault.jpg)](https://youtu.be/tp-U1SB8UjU)

Watch on YouTube: [https://youtu.be/tp-U1SB8UjU](https://youtu.be/tp-U1SB8UjU)

---

## Screenshots

Screenshots of the app running on a Pixel 6 Pro emulator (API 36), using the seeded sample data. They are shown in the order a user moves through the app.

### Getting Started

The app opens on the **Home Screen**. **Get Started** opens the **Login Screen**, which has a **Create an Account** button for the **Register Screen**.

| Home Screen | Login Screen | Register Screen |
|:---:|:---:|:---:|
| <img src="app_screenshots/home-screen.png" alt="Home Screen" width="200"> | <img src="app_screenshots/login-screen.png" alt="Login Screen" width="200"> | <img src="app_screenshots/customer-register-screen.png" alt="Register Screen" width="200"> |

### Customer

After logging in as a customer, the **Customer Home** screen offers **Create an Order** and **View Past Orders**. The ordering menu opens the **Order Summary** when **Review Order** is pressed, and placing the order saves it to the customer's past orders.

| Customer Home | Ordering Menu | Order Summary | Past Orders |
|:---:|:---:|:---:|:---:|
| <img src="app_screenshots/customer-home-screen.png" alt="Customer Home" width="200"> | <img src="app_screenshots/customer-order-screen.png" alt="Ordering Menu" width="200"> | <img src="app_screenshots/customer-order-screen-2.png" alt="Order Summary" width="200"> | <img src="app_screenshots/customer-view-past-order-screen.png" alt="Past Orders" width="200"> |

### Administrator

After logging in as an administrator, **Admin Home** offers **Restaurant Management** and **Food & Dish Management**.

**Restaurant management**

**Restaurant Management** opens the restaurant records first. The toolbar menu then offers **Add Restaurant Record** and **Edit Restaurant Record**.

| Admin Home | View Restaurants | Add Restaurant | Add Restaurant (continued) |
|:---:|:---:|:---:|:---:|
| <img src="app_screenshots/admin-home-screen.png" alt="Admin Home" width="200"> | <img src="app_screenshots/admin-view-restaurant-screen.png" alt="View Restaurants" width="200"> | <img src="app_screenshots/admin-add-restaurant-screen-1.png" alt="Add Restaurant" width="200"> | <img src="app_screenshots/admin-add-restaurant-screen-2.png" alt="Add Restaurant (continued)" width="200"> |

**Edit Restaurant Record** opens the select screen. Each option shows the restaurant's ID and name. Choosing a restaurant and pressing **Edit Restaurant** opens its edit screen.

| Select Restaurant to Edit | Edit Restaurant | Edit Restaurant (continued) |
|:---:|:---:|:---:|
| <img src="app_screenshots/admin-select-edit-restaurant-screen.png" alt="Select Restaurant to Edit" width="200"> | <img src="app_screenshots/admin-edit-restaurant-screen-1.png" alt="Edit Restaurant" width="200"> | <img src="app_screenshots/admin-edit-restaurant-screen-2.png" alt="Edit Restaurant (continued)" width="200"> |

**Food/Dish management**

**Food & Dish Management** opens the food/dish records first. The toolbar menu then offers **Add Food/Dish Record** and **Edit Food/Dish Record**.

| View Food/Dish | Add Food/Dish | Add Food/Dish (continued) |
|:---:|:---:|:---:|
| <img src="app_screenshots/admin-view-fooddish-screen.png" alt="View Food/Dish" width="200"> | <img src="app_screenshots/admin-add-fooddish-screen-1.png" alt="Add Food/Dish" width="200"> | <img src="app_screenshots/admin-add-fooddish-screen-2.png" alt="Add Food/Dish (continued)" width="200"> |

**Edit Food/Dish Record** opens the select screen. Each option shows the food/dish's ID and name. Choosing a food/dish and pressing **Edit Food/Dish** opens its edit screen.

| Select Food/Dish to Edit | Edit Food/Dish | Edit Food/Dish (continued) |
|:---:|:---:|:---:|
| <img src="app_screenshots/admin-select-edit-fooddish-screen.png" alt="Select Food/Dish to Edit" width="200"> | <img src="app_screenshots/admin-edit-fooddish-screen-1.png" alt="Edit Food/Dish" width="200"> | <img src="app_screenshots/admin-edit-fooddish-screen-2.png" alt="Edit Food/Dish (continued)" width="200"> |

The Add and Edit screens are longer than the display, so each is shown twice: at the top and after scrolling down.

---

## Test Credentials

These accounts are created by the database seeder (passwords are stored as salted hashes, never as plain text):

- **Customer:** `customer@gmail.com` / `customer123`
- **Admin:** `admin@gmail.com` / `admin123`

The sample customer account also comes with three sample past orders, so **View Past Orders** has records to show straight away.

New customer accounts can also be created from the **Register** option on the login screen.

---

## Success Criteria

- [ ] Application launches successfully on an Android emulator or compatible device.
- [ ] All application screens are accessible through their navigation buttons.
- [ ] Customers and administrators can log in using their respective credentials.
- [ ] New customers can register an account and log in with it.
- [ ] Customers can browse active restaurants and food dishes.
- [ ] Customers can add multiple food dishes to an order.
- [ ] Order quantities and total prices update correctly.
- [ ] Customers can confirm orders and save them to the database.
- [ ] Customers can view their previous orders.
- [ ] Administrators can create, view, update and delete restaurants.
- [ ] Administrators can create, view, update and delete food dishes.
- [ ] Administrators can activate and deactivate restaurants and food dishes.
- [ ] Database records persist between application sessions.
- [ ] All existing functionality continues to work correctly.

---

## Requirements

## HOME SCREEN

- [ ] Display the MenuLog application home screen.
- [ ] Provide navigation to the login screen.
- [ ] Display the application branding and logo.

## LOGIN SCREEN

- [ ] Provide email and password input fields.
- [ ] Validate email addresses before authentication.
- [ ] Validate password length and permitted characters.
- [ ] Authenticate administrator credentials.
- [ ] Authenticate customer credentials.
- [ ] Redirect administrators to the Admin Home Screen.
- [ ] Redirect customers to the Customer Home Screen.
- [ ] Display an error message when login credentials are incorrect.
- [ ] Provide navigation to the register screen.

## REGISTER SCREEN

- [ ] Provide name, email, password and confirm password input fields.
- [ ] Validate that a name has been entered.
- [ ] Validate the email address format.
- [ ] Validate the password length and permitted characters.
- [ ] Check that both passwords match.
- [ ] Prevent registering an email address that already exists.
- [ ] Save the new customer with a salted password hash.
- [ ] Display a success or error message after submission.

---

## CUSTOMER APPLICATION

### CUSTOMER HOME SCREEN

- [ ] Display the customer home screen after successful authentication.
- [ ] Greet the customer by name and display the MenuLog logo.
- [ ] Provide navigation to the food ordering screen.
- [ ] Provide navigation to past orders.
- [ ] Allow customers to log out.
- [ ] Return customers to the login screen after logging out.

### RESTAURANT AND FOOD ORDERING

- [ ] Retrieve restaurant records from the SQLite database.
- [ ] Display available restaurants and their information.
- [ ] Display restaurant names, food styles and locations.
- [ ] Display restaurant logos.
- [ ] Display minimum order charges.
- [ ] Retrieve available food dishes from the database.
- [ ] Display food dish names and images.
- [ ] Display food dish ingredients and prices.
- [ ] Display food dishes associated with their restaurants.
- [ ] Hide inactive restaurants from customers.
- [ ] Hide inactive food dishes from customers.
- [ ] Hide food dishes belonging to inactive restaurants.
- [ ] Allow customers to select food dish quantities.
- [ ] Allow customers to increase and decrease dish quantities.
- [ ] Update the order total when quantities change.

### ORDER SUMMARY AND CHECKOUT

- [ ] Allow customers to review their selected food dishes.
- [ ] Display an order summary before confirmation.
- [ ] Display selected dish names and quantities.
- [ ] Display individual food dish prices.
- [ ] Calculate the total order price.
- [ ] Allow customers to increase and decrease quantities from the order summary.
- [ ] Synchronise quantity changes between the menu and order summary.
- [ ] Allow customers to remove dishes by reducing their quantities.
- [ ] Prevent customers from confirming an empty order.
- [ ] Display the final order total on the confirmation button.
- [ ] Save confirmed orders to the SQLite database.
- [ ] Generate an order date when an order is placed.
- [ ] Display a confirmation message after a successful order.
- [ ] Reset the current order after successful confirmation.

### PAST ORDERS

- [ ] Allow customers to navigate to their past orders.
- [ ] Retrieve previously saved customer orders from SQLite.
- [ ] Display orders with the newest orders first.
- [ ] Display an appropriate message when no previous orders exist.
- [ ] Display the order number.
- [ ] Display the order date.
- [ ] Display the food dishes included in each order.
- [ ] Display each dish's quantity and price (for example `2 x $12.50`) with the line total.
- [ ] Display the total order price.
- [ ] Display relevant food dish images and restaurant logos.

---

## ADMIN APPLICATION

### ADMIN HOME SCREEN

- [ ] Display the administrator home screen after successful authentication.
- [ ] Provide navigation to restaurant management.
- [ ] Provide navigation to food dish management.
- [ ] Allow administrators to log out.
- [ ] Return administrators to the login screen after logging out.

### RESTAURANT MANAGEMENT

**View Restaurants**

- [ ] Retrieve restaurant records from the SQLite database.
- [ ] Display all restaurant records in a scrollable, centred table.
- [ ] Display restaurant IDs.
- [ ] Display restaurant names.
- [ ] Display food styles.
- [ ] Display restaurant locations.
- [ ] Display minimum order charges (in $).
- [ ] Display restaurant active/inactive status.
- [ ] Allow administrators to view existing restaurant records.

**Add Restaurants**

- [ ] Allow administrators to create new restaurant records.
- [ ] Automatically generate the next available restaurant ID.
- [ ] Allow administrators to enter restaurant names.
- [ ] Allow administrators to enter food styles.
- [ ] Allow administrators to enter restaurant locations.
- [ ] Allow administrators to enter minimum order charges.
- [ ] Allow administrators to select a restaurant logo image from the device.
- [ ] Validate minimum order charges.
- [ ] Prevent negative minimum order charges.
- [ ] Save new restaurant records to SQLite.
- [ ] Display a success or error message after submission.

**Edit Restaurants**

- [ ] Allow administrators to select an existing restaurant from a dropdown showing its ID and name.
- [ ] Retrieve the selected restaurant's information.
- [ ] Prepopulate the editing form with existing information.
- [ ] Allow administrators to update restaurant details.
- [ ] Allow administrators to switch a restaurant between active and inactive.
- [ ] Save updated restaurant information to SQLite.
- [ ] Display a success or error message.

**Delete Restaurants**

- [ ] Allow administrators to delete individual restaurant records.
- [ ] Allow administrators to view restaurant records before deletion.
- [ ] Provide a confirmation prompt before deleting all restaurant records.
- [ ] Remove selected records from SQLite.

**Restaurant Availability**

- [ ] Allow administrators to activate restaurants.
- [ ] Allow administrators to deactivate restaurants.
- [ ] Store restaurant availability in the database.
- [ ] Hide inactive restaurants from customers.

### FOOD DISH MANAGEMENT

**View Food Dishes**

- [ ] Retrieve food dish records from the SQLite database.
- [ ] Display all food dish records in a scrollable, centred table.
- [ ] Display food dish IDs.
- [ ] Display food dish names.
- [ ] Display associated restaurants.
- [ ] Display main ingredients.
- [ ] Display food dish prices (in $).
- [ ] Display active/inactive status.

**Add Food Dishes**

- [ ] Allow administrators to create new food dish records.
- [ ] Automatically generate the next available food dish ID.
- [ ] Allow administrators to enter food dish names.
- [ ] Allow administrators to select associated restaurants.
- [ ] Display "No restaurant selected" until a restaurant has been chosen.
- [ ] Prevent adding a food dish until a restaurant has been selected.
- [ ] Allow administrators to enter main ingredients.
- [ ] Allow administrators to enter food dish prices.
- [ ] Allow administrators to select a food dish image from the device.
- [ ] Save new food dish records to SQLite.
- [ ] Display a success or error message after submission.

**Edit Food Dishes**

- [ ] Allow administrators to select an existing food dish from a dropdown showing its ID and name.
- [ ] Retrieve the selected food dish information.
- [ ] Prepopulate the editing form with existing information.
- [ ] Allow administrators to update food dish details.
- [ ] Allow administrators to change the associated restaurant from a list of existing restaurants.
- [ ] Allow administrators to switch a food dish between active and inactive.
- [ ] Save updated food dish information to SQLite.
- [ ] Display a success or error message.

**Delete Food Dishes**

- [ ] Allow administrators to delete individual food dish records.
- [ ] Allow administrators to view food dish records before deletion.
- [ ] Provide a confirmation prompt before deleting all food dish records.
- [ ] Remove selected records from SQLite.

**Food Dish Availability**

- [ ] Allow administrators to activate food dishes.
- [ ] Allow administrators to deactivate food dishes.
- [ ] Store food dish availability in the database.
- [ ] Hide inactive food dishes from customers.

---

## Authentication

The application provides separate login authentication for administrators and customers.

Accounts are stored in the `Users` table of the SQLite database, with a `role` column (`ADMIN` or `CUSTOMER`) that decides which side of the app a user can open. Authentication is handled by `UserDatabaseManager.java` and `PasswordHasher.java`, and the login form is implemented in `LoginScreen.java`.

### Login Functionality

- Email addresses are validated before authentication.
- Passwords must contain between 8 and 32 characters.
- Passwords support letters, numbers and permitted special characters (`! @ # $ % ^ & * ( ) _ + = . , ? -`) with no spaces.
- Email addresses are compared without case sensitivity.
- Passwords remain case-sensitive.
- Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes (120000 iterations, 16-byte random salt) rather than plain-text values.
- Hashes are compared in constant time.
- Successful administrator authentication opens `AdminMainScreen`.
- Successful customer authentication opens `CustomerMainScreen`.
- Incorrect credentials display an error message.
- The logged-in customer's name and email are remembered with `CustomerSession` (SharedPreferences) until they log out.

### Authentication Navigation

| User Type | Successful Login Destination |
|---|---|
| Administrator | `AdminMainScreen.java` |
| Customer | `CustomerMainScreen.java` |

Both user types have a logout option that returns them to the login screen and clears the previous application screens from the navigation stack.

**Note:** The admin and sample customer accounts are seeded as salted hashes by `DatabaseSeeder.java`. Customers can create their own accounts through `CustomerRegisterScreen.java`, but admin accounts can only be seeded. The application does not use a remote authentication service.

---

## Database Integration

The application uses **SQLite** for local database storage.

Database functionality is implemented using Android's `SQLiteOpenHelper` class in one shared helper, `AppDatabaseHelper.java`.

The database is named:

`Assignment1Database`

The application uses four database manager classes, which all share that one database file:

- `UserDatabaseManager.java`
- `RestaurantDatabaseManager.java`
- `FoodDishDatabaseManager.java`
- `OrderDatabaseManager.java`

Each manager is responsible for one table and supports reading, inserting, updating and deleting its records.

### Database Tables

| Table | Purpose |
|---|---|
| `Users` | Stores admin and customer accounts with hashed passwords |
| `Restaurant` | Stores restaurant information |
| `FoodDish` | Stores food dish information |
| `CustomerOrders` | Stores confirmed customer orders |

### Database Seeding

The `DatabaseSeeder.java` class automatically inserts sample users, restaurants, food dishes and past orders when the database is first created.

Sample users include:

- Admin (`admin@gmail.com`)
- Sample Customer (`customer@gmail.com`)

Sample restaurant records include:

- Krusty Krab
- Woolworths
- Thai Paragon
- Coles

Sample food dishes include:

- Krabby Patty
- Cucumber and Tomato Salad
- Chilli Basil Fried Rice
- Chicken and Tomato Pasta
- Pad Thai

Sample past orders (for `customer@gmail.com`) include:

- Krabby Patty x3, Cucumber and Tomato Salad x4
- Chilli Basil Fried Rice x2
- Krabby Patty x3, Chilli Basil Fried Rice x1

The seeder uses conflict-ignore behaviour to prevent existing records from being overwritten when sample data is inserted.

Restaurant and food dish availability is also stored in the database, allowing administrators to control which records are visible to customers.

---

## Prerequisites

Before running the project, ensure the following software is installed:

1. **Android Studio** – Required to open, build and run the Android application.
2. **Android SDK** – Android SDK Platform 34.
3. **Java Development Kit** – Java 8 compatibility is configured in the application.
4. **Android Emulator or Physical Device** – Required to run and test the application.

### Development Configuration

| Component | Version / Configuration |
|---|---|
| Application | MenuLog |
| Language | Java |
| User Interface | Android XML Layouts |
| Compile SDK | 34 |
| Minimum SDK | 34 |
| Target SDK | 34 |
| Android Gradle Plugin | 8.2.2 |
| Gradle | 8.2 |
| Database | SQLite |
| Image Loading | Glide 4.16.0 |
| Java Compatibility | Java 8 |

---

## Installing the Project

### 1. Clone the Repository

Clone the project from GitHub:

```bash
git clone https://github.com/TotalYoshi27/Mobile-App-Development---Assignment-1.git
```

### 2. Open the Project

1. Open Android Studio.
2. Select **Open** from the welcome screen.
3. Navigate to the downloaded `Assignment1` project folder.
4. Select the project and open it.
5. Allow Android Studio to synchronise the Gradle files.

### 3. Gradle Synchronisation

Android Studio should automatically download the required Gradle dependencies.

If synchronisation does not start automatically:

1. Open the Gradle panel.
2. Select the refresh/synchronise option.
3. Wait for the dependencies to finish downloading.

### 4. Install Dependencies

The application dependencies are configured in:

`app/build.gradle.kts`

The main dependencies include:

```kotlin
implementation("androidx.appcompat:appcompat:1.7.0")
implementation("com.google.android.material:material:1.12.0")
implementation("androidx.constraintlayout:constraintlayout:2.1.4")
implementation("com.github.bumptech.glide:glide:4.16.0")
```

---

## Running the Project

### Running Through Android Studio

1. Open the `Assignment1` project in Android Studio.
2. Wait for Gradle synchronisation to complete.
3. Open Device Manager.
4. Create or select an Android emulator.
5. Ensure the emulator supports Android SDK 34 or higher.
6. Select the `app` run configuration.
7. Press the green **Run** button.
8. Log in with one of the [test credentials](#test-credentials), or register a new customer.

The application will build and install on the selected emulator or connected Android device.

### Running Through the Terminal

You can also build the application using the Gradle wrapper from the project root directory.

Build the debug application:

```bash
./gradlew assembleDebug
```

Install the debug application on a connected Android device or running emulator:

```bash
./gradlew installDebug
```

Build output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Database Setup

The SQLite database is created automatically when the application first accesses the database helper.

There is no separate database server or manual database installation required.

### Database Initialisation

When the database is created, `AppDatabaseHelper.onCreate()`:

1. Creates the `Restaurant` table.
2. Creates the `FoodDish` table.
3. Creates the `Users` table.
4. Creates the `CustomerOrders` table.
5. Calls `DatabaseSeeder.seedDatabase()`, which inserts the sample users, restaurants, food dishes and past orders.

### Database Version

The current database version is:

`DB_VERSION = 12`

When the version number is raised, `onUpgrade()` drops all four tables and calls `onCreate()` again, so the tables are rebuilt and the sample data is re-seeded.

**Note:** Raising the version removes any existing users, orders and admin changes.

### Database Reset

To reset the local application database and restore the original sample data from `DatabaseSeeder.java`:

1. On the emulator or device, open **Settings**.
2. Go to **Apps** and find the **MenuLog** app.
3. Select **Storage & cache**.
4. Tap **Clear storage**. (Uninstalling the application from the emulator or device also works.)
5. Run the app again in Android Studio by pressing the green **Run** button.
6. The SQLite database will be created again.
7. The database seeder will insert the original sample accounts (admin and customer), restaurants and food dishes, plus the sample customer's three past orders.

**Note:** Resetting the application data will also remove registered customers, previously saved customer orders and administrator changes.

---

## Project Structure

This project is a native Android application developed using Java and XML layouts.

It follows a standard Android Studio project structure, with application logic, database management classes and user interface resources.

```text
Assignment1/
│
├── app/
│   ├── libs/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/
│   │   │   │       └── example/
│   │   │   │           └── assignment1/
│   │   │   │               │
│   │   │   │               ├── HomeScreen.java
│   │   │   │               ├── LoginScreen.java
│   │   │   │               ├── CustomerRegisterScreen.java
│   │   │   │               ├── CustomerSession.java
│   │   │   │               │
│   │   │   │               ├── CustomerMainScreen.java
│   │   │   │               ├── CustomerOrderScreen.java
│   │   │   │               ├── CustomerPastOrderScreen.java
│   │   │   │               │
│   │   │   │               ├── AdminMainScreen.java
│   │   │   │               ├── AdminRestaurantScreen.java
│   │   │   │               ├── AdminFoodDishScreen.java
│   │   │   │               │
│   │   │   │               ├── AdminAddRestaurant.java
│   │   │   │               ├── AdminEditRestaurant.java
│   │   │   │               ├── AdminSelectEditRestaurant.java
│   │   │   │               ├── AdminViewRestaurant.java
│   │   │   │               │
│   │   │   │               ├── AdminAddFoodDish.java
│   │   │   │               ├── AdminEditFoodDish.java
│   │   │   │               ├── AdminSelectEditFoodDish.java
│   │   │   │               ├── AdminViewFoodDish.java
│   │   │   │               │
│   │   │   │               ├── AppDatabaseHelper.java
│   │   │   │               ├── UserDatabaseManager.java
│   │   │   │               ├── RestaurantDatabaseManager.java
│   │   │   │               ├── FoodDishDatabaseManager.java
│   │   │   │               ├── OrderDatabaseManager.java
│   │   │   │               ├── DatabaseSeeder.java
│   │   │   │               ├── PasswordHasher.java
│   │   │   │               └── CustomAdapter.java
│   │   │   │
│   │   │   ├── res/
│   │   │   │   ├── drawable/
│   │   │   │   │   ├── home_food_card.xml
│   │   │   │   │   ├── ic_launcher_background.xml
│   │   │   │   │   └── ic_launcher_foreground.xml
│   │   │   │   │
│   │   │   │   ├── drawable-nodpi/
│   │   │   │   │   ├── cucumber_tomato_salad.jpg
│   │   │   │   │   ├── chilli_basil_fried_rice.jpeg
│   │   │   │   │   ├── chicken_tomato_pasta.jpeg
│   │   │   │   │   ├── pad_thai.jpeg
│   │   │   │   │   ├── krabby_patty.jpg
│   │   │   │   │   ├── krusty_krab_logo.jpg
│   │   │   │   │   ├── thai_paragon_logo.jpeg
│   │   │   │   │   ├── woolies_logo.jpeg
│   │   │   │   │   ├── coles_logo.jpeg
│   │   │   │   │   ├── menulog_logo.jpeg
│   │   │   │   │   └── macca_logo.jpg
│   │   │   │   │
│   │   │   │   ├── layout/
│   │   │   │   │   ├── activity_home_screen.xml
│   │   │   │   │   ├── activity_login_screen.xml
│   │   │   │   │   ├── activity_customer_register_screen.xml
│   │   │   │   │   ├── activity_admin_main_screen.xml
│   │   │   │   │   ├── activity_admin_restaurant_screen.xml
│   │   │   │   │   ├── activity_admin_food_dish_screen.xml
│   │   │   │   │   ├── activity_customer_main_screen.xml
│   │   │   │   │   ├── activity_customer_order_screen.xml
│   │   │   │   │   ├── activity_customer_past_order_screen.xml
│   │   │   │   │   ├── fragment_admin_add_restaurant.xml
│   │   │   │   │   ├── fragment_admin_edit_restaurant.xml
│   │   │   │   │   ├── fragment_admin_select_edit_restaurant.xml
│   │   │   │   │   ├── fragment_admin_view_restaurant.xml
│   │   │   │   │   ├── fragment_admin_add_food_dish.xml
│   │   │   │   │   ├── fragment_admin_edit_food_dish.xml
│   │   │   │   │   ├── fragment_admin_select_edit_food_dish.xml
│   │   │   │   │   ├── fragment_admin_view_food_dish.xml
│   │   │   │   │   └── rowlayout.xml
│   │   │   │   │
│   │   │   │   ├── menu/
│   │   │   │   │   ├── order.xml
│   │   │   │   │   ├── restaurant.xml
│   │   │   │   │   └── fooddish.xml
│   │   │   │   │
│   │   │   │   ├── mipmap-*/
│   │   │   │   │   └── Application launcher icons
│   │   │   │   │
│   │   │   │   ├── values/
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   └── themes.xml
│   │   │   │   │
│   │   │   │   ├── values-night/
│   │   │   │   │   └── themes.xml
│   │   │   │   │
│   │   │   │   └── xml/
│   │   │   │       ├── backup_rules.xml
│   │   │   │       └── data_extraction_rules.xml
│   │   │   │
│   │   │   └── AndroidManifest.xml
│   │   │
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── .gitignore
│
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
│
├── app_screenshots/
│   └── App screenshots used in this README
├── gradlew
├── gradlew.bat
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
└── README.md
```

### Application Source Code

The `app/src/main/java/com/example/assignment1/` directory contains the Java classes responsible for application functionality.

**Main Navigation and Authentication**

- `HomeScreen.java` → Application landing screen.
- `LoginScreen.java` → Validates the email and password, then sends admins and customers to their own screens.
- `CustomerRegisterScreen.java` → Lets a new customer create an account.
- `CustomerSession.java` → Remembers which customer is logged in (SharedPreferences) and clears it on logout.

**Customer Application**

- `CustomerMainScreen.java` → Customer dashboard and navigation.
- `CustomerOrderScreen.java` → Restaurant browsing, food selection, cart and order confirmation.
- `CustomerPastOrderScreen.java` → Displays previously saved orders with dish quantity, price and total.

**Administrator Application**

- `AdminMainScreen.java` → Administrator dashboard.
- `AdminRestaurantScreen.java` → Restaurant management navigation.
- `AdminFoodDishScreen.java` → Food dish management navigation.
- `AdminAddRestaurant.java` → Adds restaurant records.
- `AdminEditRestaurant.java` → Updates or deletes restaurant records.
- `AdminSelectEditRestaurant.java` → Selects a restaurant for editing from a dropdown of IDs and names.
- `AdminViewRestaurant.java` → Displays restaurant records.
- `AdminAddFoodDish.java` → Adds food dish records.
- `AdminEditFoodDish.java` → Updates or deletes food dish records.
- `AdminSelectEditFoodDish.java` → Selects a food dish for editing from a dropdown of IDs and names.
- `AdminViewFoodDish.java` → Displays food dish records.

**Supporting Classes**

- `CustomAdapter.java` → RecyclerView adapter for displaying the admin record tables.
- `DatabaseSeeder.java` → Inserts initial sample users, restaurants, food dishes and past orders.
- `PasswordHasher.java` → Hashes passwords with a random salt (PBKDF2) and checks typed passwords against them.
- `AppDatabaseHelper.java` → Creates, upgrades and seeds the single shared database.
- `UserDatabaseManager.java` → Registers customers and checks logins in the `Users` table.
- `RestaurantDatabaseManager.java` → Handles restaurant database operations, including the restaurant names used by the food dish dropdowns.
- `FoodDishDatabaseManager.java` → Handles food dish database operations, dish prices and dish/restaurant images.
- `OrderDatabaseManager.java` → Saves and retrieves customer orders.

### Resources

The `app/src/main/res/` directory contains the application's XML layouts, images, menus, themes and other Android resources.

- `drawable/` → Custom drawable resources and UI backgrounds.
- `drawable-nodpi/` → Restaurant logos and food dish images.
- `layout/` → XML layouts for activities and administrator fragments.
- `menu/` → Toolbar menu definitions.
- `mipmap/` → Application launcher icons.
- `values/` → Colours, strings and application themes.
- `values-night/` → Night-mode application theme.
- `xml/` → Android backup and data extraction rules.

### Database Classes

The database functionality is separated into dedicated manager classes, one per table.

| Class | Responsibility |
|---|---|
| `AppDatabaseHelper.java` | Creates, upgrades and seeds the shared database |
| `UserDatabaseManager.java` | Customer registration and admin/customer login checks |
| `RestaurantDatabaseManager.java` | Restaurant CRUD operations, availability and the list of restaurant names used by the food dish dropdowns |
| `FoodDishDatabaseManager.java` | Food dish CRUD operations, availability, prices and images |
| `OrderDatabaseManager.java` | Customer order storage and retrieval |
| `DatabaseSeeder.java` | Initial sample users, restaurants, food dishes and past orders |
| `PasswordHasher.java` | Password hashing and checking |

---

## Database Schema

The application uses SQLite with four main tables.

### Users Table

Stores admin and customer accounts.

| Column | Data Type | Description |
|---|---|---|
| `user_id` | INTEGER | Primary key with auto-increment |
| `name` | TEXT | User's name |
| `email` | TEXT | User's email, used to log in (unique) |
| `password_salt` | TEXT | Random salt used when hashing the password (Base64) |
| `password_hash` | TEXT | Salted PBKDF2 password hash (Base64) |
| `role` | TEXT | `ADMIN` or `CUSTOMER` |

### Restaurant Table

Stores restaurant information.

| Column | Data Type | Description |
|---|---|---|
| `Restaurant_ID` | String | Primary key identifying each restaurant |
| `Name` | TEXT | Restaurant name |
| `Style_Of_Food` | TEXT | Restaurant food style |
| `Location` | TEXT | Restaurant location |
| `Minimum_Order_Charge` | DOUBLE | Minimum order charge |
| `image_uri` | TEXT | Restaurant image reference |
| `is_active` | INTEGER | Restaurant availability (1 = active, 0 = inactive) |

### FoodDish Table

Stores food dish information.

| Column | Data Type | Description |
|---|---|---|
| `food_dish_ID` | String | Primary key identifying each food dish |
| `dish_name` | TEXT | Food dish name |
| `restaurant` | TEXT | Associated restaurant |
| `main_ingredients` | TEXT | Main ingredients |
| `price` | DOUBLE | Food dish price |
| `image_uri` | TEXT | Food dish image reference |
| `is_active` | INTEGER | Food dish availability (1 = active, 0 = inactive) |

### CustomerOrders Table

Stores confirmed customer orders.

| Column | Data Type | Description |
|---|---|---|
| `order_id` | INTEGER | Primary key with auto-increment |
| `customer_email` | TEXT | Email of the customer who placed the order |
| `order_date` | TEXT | Date the order was placed |
| `order_details` | TEXT | Food dishes and quantities (for example `Pad Thai x2, Krabby Patty x1`) |
| `total` | DOUBLE | Total order price |

### Database Relationships

The application associates food dishes with restaurants through the restaurant name stored in the `FoodDish` table.

When a food dish is added or edited, the administrator chooses its restaurant from a dropdown of the existing restaurants, but the restaurant's name is what gets stored. Renaming a restaurant therefore does not update the restaurant name saved on its existing food dishes.

Customer orders are linked to customers through the customer's email, and store the selected food dish names and quantities as order details, together with the order date and total price.

The past orders screen looks up each dish's current price from the `FoodDish` table, so the price shown is the dish's current price rather than the price at the time of the order.

The application uses SQLite queries to retrieve active restaurants and food dishes for the customer ordering interface.

---

## Application Notes

- The application is a native Android project developed using Java.
- Android XML layouts are used to construct the user interface.
- SQLite provides persistent local data storage.
- A single `SQLiteOpenHelper` (`AppDatabaseHelper`) manages database creation and upgrades for every table.
- Users, restaurants, food dishes and orders are managed through separate database manager classes.
- Initial sample records, including past orders for the sample customer, are inserted through `DatabaseSeeder.java`.
- A food dish's restaurant is chosen from a dropdown of the existing restaurants, so a restaurant must exist before a food dish can be added.
- Restaurant and food dish IDs are generated using the next available numeric ID.
- Restaurant and food dish availability is controlled through an active/inactive status.
- Customers only see active restaurants and available food dishes.
- Customer orders are saved locally in the `CustomerOrders` table.
- Order totals are calculated using the selected dish prices and quantities.
- Glide is used to load restaurant logos and food dish images.
- Seeded images are stored in the Android drawable resources; images added by admins are selected from the device.
- The application includes separate administrator and customer navigation flows.
- Passwords are stored as salted PBKDF2 hashes in the `Users` table, never as plain text.
- Admin record lists are shown as centred tables with `($)` units on the minimum charge and price columns.

---

## Final Notes

- MenuLog provides separate customer and administrator interfaces.
- Administrators can manage restaurant and food dish records.
- Customers can register, browse available food, place orders and view their order history.
- SQLite is used to maintain user, restaurant, food dish and customer order information.
- The application is designed as a locally managed Android food ordering system.
- The project can be opened, built and executed through Android Studio using the supplied Gradle configuration.