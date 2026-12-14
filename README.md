# Assignment 1 - MenuLog Android Application

[![Android](https://img.shields.io/badge/Android-Application-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Java](https://img.shields.io/badge/Java-8-orange?logo=openjdk)](https://www.java.com/)
[![SQLite](https://img.shields.io/badge/SQLite-Database-003B57?logo=sqlite)](https://www.sqlite.org/)
[![Gradle](https://img.shields.io/badge/Gradle-8.2-02303A?logo=gradle)](https://gradle.org/)
[![Android Studio](https://img.shields.io/badge/Android%20Studio-Development-3DDC84?logo=androidstudio)](https://developer.android.com/studio)

The goal of this assignment is to design and develop a fully functional **Android food ordering application called MenuLog** that allows customers to browse restaurants, view available food dishes, create orders and access their previous orders, while administrators manage restaurant and food dish records.

The application uses an SQLite database to store restaurant information, food dishes and customer orders. It provides separate interfaces for administrators and customers, with login authentication determining which features are available.

## Table of Contents

1. [Application Overview](#application-overview)
2. [Success Criteria](#success-criteria)
3. [Requirements](#requirements)
   1. [Home Screen](#home-screen)
   2. [Login Screen](#login-screen)
   3. [Customer Application](#customer-application)
      1. [Customer Home Screen](#customer-home-screen)
      2. [Restaurant and Food Ordering](#restaurant-and-food-ordering)
      3. [Order Summary and Checkout](#order-summary-and-checkout)
      4. [Past Orders](#past-orders)
   4. [Admin Application](#admin-application)
      1. [Admin Home Screen](#admin-home-screen)
      2. [Restaurant Management](#restaurant-management)
      3. [Food Dish Management](#food-dish-management)
4. [Authentication](#authentication)
5. [Database Integration](#database-integration)
6. [Prerequisites](#prerequisites)
7. [Installing the Project](#installing-the-project)
8. [Running the Project](#running-the-project)
9. [Database Setup](#database-setup)
10. [Running Tests](#running-tests)
11. [Project Structure](#project-structure)
    1. [Application Source Code](#application-source-code)
    2. [Resources](#resources)
    3. [Database Classes](#database-classes)
    4. [Tests](#tests)
12. [Database Schema](#database-schema)
13. [Application Notes](#application-notes)
14. [Final Notes](#final-notes)

---

## Application Overview

MenuLog is an Android food ordering application that provides two different user experiences:

- **Customer:** Browse available restaurants and food dishes, select quantities, place orders and view previous purchases.
- **Administrator:** Manage restaurant and food dish records, including creating, viewing, updating, deleting and controlling their availability.

The application uses Java for its application logic, XML for its user interface layouts and SQLite for persistent local data storage.

### Application Features

| Feature | Description |
|---|---|
| Login | Separate administrator and customer authentication |
| Restaurant Management | Create, view, update and delete restaurant records |
| Food Dish Management | Create, view, update and delete food dish records |
| Availability Management | Activate or deactivate restaurants and food dishes |
| Restaurant Browsing | Display available restaurants and their information |
| Food Ordering | Browse food dishes and select quantities |
| Order Summary | Review selected dishes, quantities and total cost |
| Order Confirmation | Save confirmed orders into the database |
| Past Orders | Retrieve and display previously placed customer orders |
| Image Support | Display restaurant logos and food dish images |

---

## Success Criteria

- [ ] Application launches successfully on an Android emulator or compatible device.
- [ ] All application screens are accessible through their navigation buttons.
- [ ] Customers and administrators can log in using their respective credentials.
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
- [ ] Clear the password field after an unsuccessful login.

---

## CUSTOMER APPLICATION

### CUSTOMER HOME SCREEN

- [ ] Display the customer home screen after successful authentication.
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
- [ ] Display individual dish quantities.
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
- [ ] Display all restaurant records.
- [ ] Display restaurant IDs.
- [ ] Display restaurant names.
- [ ] Display food styles.
- [ ] Display restaurant locations.
- [ ] Display minimum order charges.
- [ ] Display restaurant active/inactive status.
- [ ] Display restaurant logos.
- [ ] Allow administrators to view existing restaurant records.

**Add Restaurants**

- [ ] Allow administrators to create new restaurant records.
- [ ] Automatically generate the next available restaurant ID.
- [ ] Allow administrators to enter restaurant names.
- [ ] Allow administrators to select food styles.
- [ ] Allow administrators to enter restaurant locations.
- [ ] Allow administrators to enter minimum order charges.
- [ ] Allow administrators to provide restaurant image information.
- [ ] Validate minimum order charges.
- [ ] Prevent negative minimum order charges.
- [ ] Save new restaurant records to SQLite.
- [ ] Display a success or error message after submission.

**Edit Restaurants**

- [ ] Allow administrators to select an existing restaurant using its ID.
- [ ] Retrieve the selected restaurant's information.
- [ ] Prepopulate the editing form with existing information.
- [ ] Allow administrators to update restaurant details.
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
- [ ] Display all food dish records.
- [ ] Display food dish IDs.
- [ ] Display food dish names.
- [ ] Display associated restaurants.
- [ ] Display main ingredients.
- [ ] Display food dish prices.
- [ ] Display active/inactive status.
- [ ] Display food dish images.

**Add Food Dishes**

- [ ] Allow administrators to create new food dish records.
- [ ] Automatically generate the next available food dish ID.
- [ ] Allow administrators to enter food dish names.
- [ ] Allow administrators to select or enter associated restaurants.
- [ ] Allow administrators to enter main ingredients.
- [ ] Allow administrators to enter food dish prices.
- [ ] Allow administrators to provide food dish image information.
- [ ] Save new food dish records to SQLite.
- [ ] Display a success or error message after submission.

**Edit Food Dishes**

- [ ] Allow administrators to select an existing food dish using its ID.
- [ ] Retrieve the selected food dish information.
- [ ] Prepopulate the editing form with existing information.
- [ ] Allow administrators to update food dish details.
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

Authentication is implemented locally within `LoginScreen.java`.

### Login Functionality

- Email addresses are validated before authentication.
- Passwords must contain between 8 and 32 characters.
- Passwords support letters, numbers and permitted special characters.
- Email addresses are compared without case sensitivity.
- Passwords remain case-sensitive.
- Credentials are stored as salted PBKDF2 hashes rather than plain-text values.
- Successful administrator authentication opens `AdminMainScreen`.
- Successful customer authentication opens `CustomerMainScreen`.
- Incorrect credentials display an error message.

### Authentication Navigation

| User Type | Successful Login Destination |
|---|---|
| Administrator | `AdminMainScreen.java` |
| Customer | `CustomerMainScreen.java` |

Both user types have a logout option that returns them to the login screen and clears the previous application screens from the navigation stack.

**Note:** Authentication currently uses predefined credentials stored as salted hashes in the application source code. It does not use a remote authentication service or a user registration system.

---

## Database Integration

The application uses **SQLite** for local database storage.

Database functionality is implemented using Android's `SQLiteOpenHelper` class.

The database is named:

`Assignment1Database`

The application uses two database manager classes:

- `RestaurantDatabaseManager.java`
- `FoodDishDatabaseManager.java`

Both managers access the application's SQLite database and support database creation, reading, inserting, updating and deleting records.

### Database Tables

| Table | Purpose |
|---|---|
| `Restaurant` | Stores restaurant information |
| `FoodDish` | Stores food dish information |
| `CustomerOrders` | Stores confirmed customer orders |

### Database Seeding

The `DatabaseSeeder.java` class automatically inserts sample restaurants and food dishes when the database is first created.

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

Testing dependencies:

```kotlin
testImplementation("junit:junit:4.13.2")

androidTestImplementation("androidx.test.ext:junit:1.2.1")
androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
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

The application will build and install on the selected emulator or connected Android device.

### Running Through the Terminal

You can also build the application using the Gradle wrapper from the project root directory.

Build the debug application:

```bash
./gradlew assembleDebug
```

Run unit tests:

```bash
./gradlew test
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

When the database is created:

1. `RestaurantDatabaseManager` initialises the SQLite database.
2. The `Restaurant` table is created.
3. The `FoodDish` table is created.
4. The `CustomerOrders` table is created.
5. `DatabaseSeeder.seedDatabase()` inserts the sample restaurant records.
6. Sample food dish records are inserted.

### Database Version

The current database version is:

`DB_VERSION = 9`

Database upgrades are handled through the `onUpgrade()` method in the SQLite database helper classes.

The upgrade process adds required columns and creates missing tables while preserving existing database records where possible.

### Database Reset

To reset the local application database and restore the original sample data:

1. Uninstall the application from the emulator or device, or clear the application's storage through Android settings.
2. Run the application again.
3. The SQLite database will be created again.
4. The database seeder will insert the original sample records.

**Note:** Resetting the application data will also remove previously saved customer orders and administrator changes.

---

## Running Tests

The project includes the default Android Studio JUnit and Android instrumentation testing structure.

### Unit Tests

Unit tests are located in:

`app/src/test/java/com/example/assignment1/`

Run the unit tests from the project root:

```bash
./gradlew test
```

The existing unit test file is:

- `ExampleUnitTest.java`

### Instrumentation Tests

Android instrumentation tests are located in:

`app/src/androidTest/java/com/example/assignment1/`

Run instrumentation tests on a connected Android emulator or physical device:

```bash
./gradlew connectedAndroidTest
```

The existing instrumentation test file is:

- `ExampleInstrumentedTest.java`

### Android Studio Testing Interface

Tests can also be executed directly through Android Studio:

1. Open the `app/src/test` or `app/src/androidTest` directory.
2. Right-click the relevant test class.
3. Select **Run**.
4. Review the test results in the Run window.

**Note:** The current test files are the default Android Studio example tests. They do not represent a comprehensive automated test suite for all MenuLog functionality.

---

## Project Structure

This project is a native Android application developed using Java and XML layouts.

It follows a standard Android Studio project structure, with application logic, database management classes, user interface resources and testing files.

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
│   │   │   │               ├── RestaurantDatabaseManager.java
│   │   │   │               ├── FoodDishDatabaseManager.java
│   │   │   │               ├── DatabaseSeeder.java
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
│   │   │   │   │   ├── activity_admin_main_screen.xml
│   │   │   │   │   ├── activity_admin_restaurant_screen.xml
│   │   │   │   │   ├── activity_admin_food_dish_screen.xml
│   │   │   │   │   ├── activity_customer_main_screen.xml
│   │   │   │   │   ├── activity_customer_order_screen.xml
│   │   │   │   ├── activity_customer_past_order_screen.xml
│   │   │   │   ├── fragment_admin_add_restaurant.xml
│   │   │   │   ├── fragment_admin_edit_restaurant.xml
│   │   │   │   ├── fragment_admin_select_edit_restaurant.xml
│   │   │   │   ├── fragment_admin_view_restaurant.xml
│   │   │   │   ├── fragment_admin_add_food_dish.xml
│   │   │   │   ├── fragment_admin_edit_food_dish.xml
│   │   │   │   ├── fragment_admin_select_edit_food_dish.xml
│   │   │   │   ├── fragment_admin_view_food_dish.xml
│   │   │   │   └── rowlayout.xml
│   │   │   │
│   │   │   ├── menu/
│   │   │   │   ├── order.xml
│   │   │   │   ├── restaurant.xml
│   │   │   │   └── fooddish.xml
│   │   │   │
│   │   │   ├── mipmap-*/
│   │   │   │   └── Application launcher icons
│   │   │   │
│   │   │   ├── values/
│   │   │   │   ├── colors.xml
│   │   │   │   ├── strings.xml
│   │   │   │   └── themes.xml
│   │   │   │
│   │   │   ├── values-night/
│   │   │   │   └── themes.xml
│   │   │   │
│   │   │   ├── xml/
│   │   │   │   ├── backup_rules.xml
│   │   │   │   └── data_extraction_rules.xml
│   │   │   │
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── test/
│   │   │   └── java/
│   │   │       └── com/example/assignment1/
│   │   │           └── ExampleUnitTest.java
│   │   │
│   │   └── androidTest/
│   │       └── java/
│   │           └── com/example/assignment1/
│   │               └── ExampleInstrumentedTest.java
│   │
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── .gitignore
│
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
│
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
- `LoginScreen.java` → Handles login validation and authentication.

**Customer Application**

- `CustomerMainScreen.java` → Customer dashboard and navigation.
- `CustomerOrderScreen.java` → Restaurant browsing, food selection, cart and order confirmation.
- `CustomerPastOrderScreen.java` → Displays previously saved orders.

**Administrator Application**

- `AdminMainScreen.java` → Administrator dashboard.
- `AdminRestaurantScreen.java` → Restaurant management navigation.
- `AdminFoodDishScreen.java` → Food dish management navigation.
- `AdminAddRestaurant.java` → Adds restaurant records.
- `AdminEditRestaurant.java` → Updates restaurant records.
- `AdminSelectEditRestaurant.java` → Selects a restaurant for editing.
- `AdminViewRestaurant.java` → Displays restaurant records.
- `AdminAddFoodDish.java` → Adds food dish records.
- `AdminEditFoodDish.java` → Updates food dish records.
- `AdminSelectEditFoodDish.java` → Selects a food dish for editing.
- `AdminViewFoodDish.java` → Displays food dish records.

**Supporting Classes**

- `CustomAdapter.java` → RecyclerView adapter for displaying database records.
- `DatabaseSeeder.java` → Inserts initial sample restaurants and food dishes.
- `RestaurantDatabaseManager.java` → Handles restaurant and customer order database operations.
- `FoodDishDatabaseManager.java` → Handles food dish database operations.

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

The database functionality is separated into dedicated manager classes.

| Class | Responsibility |
|---|---|
| `RestaurantDatabaseManager.java` | Restaurant CRUD operations and customer order storage/retrieval |
| `FoodDishDatabaseManager.java` | Food dish CRUD operations and availability |
| `DatabaseSeeder.java` | Initial sample database records |

### Tests

The project contains two Android testing directories:

- `app/src/test/` → Local JUnit unit tests.
- `app/src/androidTest/` → Android instrumentation tests.

---

## Database Schema

The application uses SQLite with three main tables.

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
| `customer_email` | TEXT | Customer identifier |
| `order_date` | TEXT | Date the order was placed |
| `order_details` | TEXT | Food dishes and quantities |
| `total` | DOUBLE | Total order price |

### Database Relationships

The application associates food dishes with restaurants through the restaurant name stored in the `FoodDish` table.

Customer orders store the selected food dish names and quantities as order details, together with the order date and total price.

The application uses SQLite queries to retrieve active restaurants and food dishes for the customer ordering interface.

---

## Application Notes

- The application is a native Android project developed using Java.
- Android XML layouts are used to construct the user interface.
- SQLite provides persistent local data storage.
- `SQLiteOpenHelper` manages database creation and upgrades.
- Restaurant and food dish records are managed through separate database manager classes.
- Initial sample records are inserted through `DatabaseSeeder.java`.
- Restaurant and food dish IDs are generated using the next available numeric ID.
- Restaurant and food dish availability is controlled through an active/inactive status.
- Customers only see active restaurants and available food dishes.
- Customer orders are saved locally in the `CustomerOrders` table.
- Order totals are calculated using the selected dish prices and quantities.
- Glide is included as an image-loading dependency.
- Restaurant logos and food dish images are stored in the Android drawable resources.
- The application includes separate administrator and customer navigation flows.
- Login authentication uses locally stored salted PBKDF2 password and email hashes.

---

## Final Notes

- MenuLog provides separate customer and administrator interfaces.
- Administrators can manage restaurant and food dish records.
- Customers can browse available food, place orders and view their order history.
- SQLite is used to maintain restaurant, food dish and customer order information.
- The application is designed as a locally managed Android food ordering system.
- The project can be opened, built and executed through Android Studio using the supplied Gradle configuration.
