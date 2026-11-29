package com.example.visionlensai;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "WanderLust.db";
    private static final int DATABASE_VERSION = 3;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_COUNTRY = "country";
    private static final String COLUMN_ACCOUNT_TYPE = "account_type";
    private static final String COLUMN_PROFILE_IMAGE = "profile_image";
    private static final String COLUMN_NEWSLETTER = "newsletter";
    private static final String COLUMN_KEEP_LOGGED_IN = "keep_logged_in";

    // Places Table
    private static final String TABLE_PLACES = "places";
    private static final String COL_PLACE_ID = "id";
    private static final String COL_PLACE_TITLE = "title";
    private static final String COL_PLACE_COUNTRY = "country";
    private static final String COL_PLACE_CONTINENT = "continent";
    private static final String COL_PLACE_DURATION = "duration";
    private static final String COL_PLACE_PRICE = "price";
    private static final String COL_PLACE_DESC = "description";
    private static final String COL_PLACE_IMG_RES_NAME = "image_res_name";
    private static final String COL_PLACE_IMG_URI = "image_uri";
    private static final String COL_PLACE_MAP_URL = "map_url";
    private static final String COL_PLACE_TOTAL_SEATS = "total_seats";

    // Bookings Table
    private static final String TABLE_BOOKINGS = "bookings";
    private static final String COL_BOOKING_ID = "id";
    private static final String COL_BOOKING_NUMBER = "booking_number";
    private static final String COL_BOOKING_USER_EMAIL = "user_email";
    private static final String COL_BOOKING_USER_NAME = "user_name";
    private static final String COL_BOOKING_PLACE_ID = "place_id";
    private static final String COL_BOOKING_PLACE_TITLE = "place_title";
    private static final String COL_BOOKING_CITY_AREA = "city_area";
    private static final String COL_BOOKING_TRAVEL_DATE = "travel_date";
    private static final String COL_BOOKING_SEATS = "seats";
    private static final String COL_BOOKING_PRICE_PER_SEAT = "price_per_seat";
    private static final String COL_BOOKING_TOTAL_PRICE = "total_price";
    private static final String COL_BOOKING_STATUS = "status";
    private static final String COL_BOOKING_NOTES = "notes";
    private static final String COL_BOOKING_CREATED_AT = "created_at";

    public static final String STATUS_RESERVED = "Seat Reserved • Pay at Sight";
    public static final String STATUS_CONFIRMED = "Confirmed & Paid";
    public static final String STATUS_CANCELLED = "Cancelled";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createUsersTable(db);
        createPlacesTable(db);
        createBookingsTable(db);
        seedDefaultPlacesIfEmpty(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
            createUsersTable(db);
        }
        if (oldVersion < 3) {
            createUsersTable(db);
            createPlacesTable(db);
            createBookingsTable(db);
            seedDefaultPlacesIfEmpty(db);
        }
    }

    private void createUsersTable(SQLiteDatabase db) {
        String createTable = "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_EMAIL + " TEXT UNIQUE, " +
                COLUMN_PASSWORD + " TEXT, " +
                COLUMN_COUNTRY + " TEXT, " +
                COLUMN_ACCOUNT_TYPE + " TEXT, " +
                COLUMN_PROFILE_IMAGE + " TEXT, " +
                COLUMN_NEWSLETTER + " INTEGER, " +
                COLUMN_KEEP_LOGGED_IN + " INTEGER)";
        db.execSQL(createTable);
    }

    private void createPlacesTable(SQLiteDatabase db) {
        String createPlaces = "CREATE TABLE IF NOT EXISTS " + TABLE_PLACES + " (" +
                COL_PLACE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PLACE_TITLE + " TEXT NOT NULL, " +
                COL_PLACE_COUNTRY + " TEXT NOT NULL, " +
                COL_PLACE_CONTINENT + " TEXT NOT NULL, " +
                COL_PLACE_DURATION + " TEXT NOT NULL, " +
                COL_PLACE_PRICE + " TEXT NOT NULL, " +
                COL_PLACE_DESC + " TEXT, " +
                COL_PLACE_IMG_RES_NAME + " TEXT, " +
                COL_PLACE_IMG_URI + " TEXT, " +
                COL_PLACE_MAP_URL + " TEXT, " +
                COL_PLACE_TOTAL_SEATS + " INTEGER DEFAULT 50)";
        db.execSQL(createPlaces);
    }

    private void createBookingsTable(SQLiteDatabase db) {
        String createBookings = "CREATE TABLE IF NOT EXISTS " + TABLE_BOOKINGS + " (" +
                COL_BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_BOOKING_NUMBER + " TEXT UNIQUE NOT NULL, " +
                COL_BOOKING_USER_EMAIL + " TEXT NOT NULL, " +
                COL_BOOKING_USER_NAME + " TEXT NOT NULL, " +
                COL_BOOKING_PLACE_ID + " INTEGER, " +
                COL_BOOKING_PLACE_TITLE + " TEXT NOT NULL, " +
                COL_BOOKING_CITY_AREA + " TEXT NOT NULL, " +
                COL_BOOKING_TRAVEL_DATE + " TEXT NOT NULL, " +
                COL_BOOKING_SEATS + " INTEGER NOT NULL, " +
                COL_BOOKING_PRICE_PER_SEAT + " REAL NOT NULL, " +
                COL_BOOKING_TOTAL_PRICE + " REAL NOT NULL, " +
                COL_BOOKING_STATUS + " TEXT NOT NULL, " +
                COL_BOOKING_NOTES + " TEXT, " +
                COL_BOOKING_CREATED_AT + " TEXT NOT NULL)";
        db.execSQL(createBookings);
    }

    private void seedDefaultPlacesIfEmpty(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PLACES, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        if (count > 0) {
            return;
        }

        insertSeedPlace(db, "Lake Como Villa Resort", "Italy", "Europe",
                "7 Days / 6 Nights", "$1,499",
                "Experience luxury villa resorts, private boat cruises, alpine mountain vistas and authentic Italian cuisine along scenic Lake Como.",
                "tour_lake_como", "https://maps.google.com/?q=Lake+Como+Italy", 50);

        insertSeedPlace(db, "Amalfi Coastal Escape", "Italy", "Europe",
                "5 Days / 4 Nights", "$1,250",
                "Drive along breathtaking cliffside coastal highways, turquoise Mediterranean waters and historic seaside villages of Amalfi.",
                "tour_amalfi_coast", "https://maps.google.com/?q=Amalfi+Coast+Italy", 50);

        insertSeedPlace(db, "Kyoto Pagoda & Gardens", "Japan", "Asia",
                "8 Days / 7 Nights", "$1,890",
                "Explore golden temples, ancient bamboo groves, traditional tea ceremonies and cherry blossom sunsets in Kyoto.",
                "tour_kyoto", "https://maps.google.com/?q=Kyoto+Japan", 50);

        insertSeedPlace(db, "Santorini Cliffside Paradise", "Greece", "Europe",
                "6 Days / 5 Nights", "$1,650",
                "Stay in whitewashed Aegean sea suites, sample volcanic wines and witness world-famous sunsets in Santorini.",
                "tour_santorini", "https://maps.google.com/?q=Santorini+Greece", 50);

        insertSeedPlace(db, "Paris Romance & Culture", "France", "Europe",
                "5 Days / 4 Nights", "$1,399",
                "Marvel at Eiffel Tower panoramas, Seine river dinner cruises, Louvre art treasures and world-class French patisseries.",
                "tour_paris", "https://maps.google.com/?q=Paris+France", 50);

        insertSeedPlace(db, "Istanbul Bosphorus Cruise", "Turkey", "Asia",
                "6 Days / 5 Nights", "$1,199",
                "Discover where East meets West: Blue Mosque, Grand Bazaar shopping and sunset cruises across the Bosphorus strait.",
                "tour_istanbul", "https://maps.google.com/?q=Istanbul+Turkey", 50);

        insertSeedPlace(db, "New York Manhattan Skyline", "United States", "North America",
                "4 Days / 3 Nights", "$1,150",
                "Experience Broadway shows, Empire State Building panoramas, Central Park walks and vibrant Manhattan nightlife.",
                "tour_new_york", "https://maps.google.com/?q=New+York+City+USA", 50);

        insertSeedPlace(db, "London Royal Heritage", "United Kingdom", "Europe",
                "5 Days / 4 Nights", "$1,350",
                "Visit Big Ben, Buckingham Palace, West End theater shows, historic pubs and Thames river landmarks in London.",
                "tour_london", "https://maps.google.com/?q=London+UK", 50);
    }

    private void insertSeedPlace(SQLiteDatabase db, String title, String country, String continent,
                                 String duration, String price, String description,
                                 String imageResName, String mapUrl, int totalSeats) {
        ContentValues values = new ContentValues();
        values.put(COL_PLACE_TITLE, title);
        values.put(COL_PLACE_COUNTRY, country);
        values.put(COL_PLACE_CONTINENT, continent);
        values.put(COL_PLACE_DURATION, duration);
        values.put(COL_PLACE_PRICE, price);
        values.put(COL_PLACE_DESC, description);
        values.put(COL_PLACE_IMG_RES_NAME, imageResName);
        values.put(COL_PLACE_IMG_URI, "");
        values.put(COL_PLACE_MAP_URL, mapUrl);
        values.put(COL_PLACE_TOTAL_SEATS, totalSeats);
        db.insert(TABLE_PLACES, null, values);
    }

    // ==================== USER CRUD ====================

    public boolean addUser(User user, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, user.name);
        values.put(COLUMN_EMAIL, user.email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_COUNTRY, user.country);
        values.put(COLUMN_ACCOUNT_TYPE, user.accountType);
        values.put(COLUMN_PROFILE_IMAGE, user.profileImageUri != null ? user.profileImageUri : "");
        values.put(COLUMN_NEWSLETTER, user.newsletter ? 1 : 0);
        values.put(COLUMN_KEEP_LOGGED_IN, user.keepLoggedIn ? 1 : 0);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID};
        String selection = COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID};
        String selection = COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public User getUser(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        User user = new User();
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        db.close();
        return user;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, null, null, null, null, COLUMN_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToUser(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    private User cursorToUser(Cursor cursor) {
        return new User(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COUNTRY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ACCOUNT_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROFILE_IMAGE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NEWSLETTER)) == 1,
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_KEEP_LOGGED_IN)) == 1
        );
    }

    public String getUserName(String email) {
        User user = getUser(email);
        return user.name != null ? user.name : "User";
    }

    public boolean updatePassword(String email, String oldPassword, String newPassword) {
        if (checkUser(email, oldPassword)) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_PASSWORD, newPassword);

            String selection = COLUMN_EMAIL + " = ?";
            String[] selectionArgs = {email};

            int count = db.update(TABLE_USERS, values, selection, selectionArgs);
            db.close();
            return count > 0;
        }
        return false;
    }

    public boolean updateUserByAdmin(User user, String oldEmail, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, user.name);
        values.put(COLUMN_EMAIL, user.email);
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            values.put(COLUMN_PASSWORD, newPassword.trim());
        }
        values.put(COLUMN_COUNTRY, user.country);
        values.put(COLUMN_ACCOUNT_TYPE, user.accountType);
        values.put(COLUMN_PROFILE_IMAGE, user.profileImageUri != null ? user.profileImageUri : "");
        values.put(COLUMN_NEWSLETTER, user.newsletter ? 1 : 0);
        values.put(COLUMN_KEEP_LOGGED_IN, user.keepLoggedIn ? 1 : 0);

        int rows = db.update(TABLE_USERS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(user.id)});
        if (rows > 0 && oldEmail != null && !oldEmail.equalsIgnoreCase(user.email)) {
            ContentValues bookingValues = new ContentValues();
            bookingValues.put(COL_BOOKING_USER_EMAIL, user.email);
            bookingValues.put(COL_BOOKING_USER_NAME, user.name);
            db.update(TABLE_BOOKINGS, bookingValues, COL_BOOKING_USER_EMAIL + " = ?", new String[]{oldEmail});
        } else if (rows > 0) {
            ContentValues bookingValues = new ContentValues();
            bookingValues.put(COL_BOOKING_USER_NAME, user.name);
            db.update(TABLE_BOOKINGS, bookingValues, COL_BOOKING_USER_EMAIL + " = ?", new String[]{user.email});
        }
        db.close();
        return rows > 0;
    }

    public boolean deleteUser(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};

        int deletedRows = db.delete(TABLE_USERS, selection, selectionArgs);
        db.close();
        return deletedRows > 0;
    }

    public boolean deleteUserById(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deletedRows = db.delete(TABLE_USERS, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return deletedRows > 0;
    }

    // ==================== PLACES CRUD ====================

    public List<Product> getAllPlaces() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PLACES, null, null, null, null, null, COL_PLACE_ID + " ASC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToPlace(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public Product getPlaceById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PLACES, null, COL_PLACE_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        Product product = null;
        if (cursor.moveToFirst()) {
            product = cursorToPlace(cursor);
        }
        cursor.close();
        db.close();
        return product;
    }

    private Product cursorToPlace(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PLACE_ID));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE_TITLE));
        String country = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE_COUNTRY));
        String continent = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE_CONTINENT));
        String duration = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE_DURATION));
        String price = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE_PRICE));
        String desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE_DESC));
        String resName = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE_IMG_RES_NAME));
        String imgUri = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE_IMG_URI));
        String mapUrl = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE_MAP_URL));
        int totalSeats = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PLACE_TOTAL_SEATS));
        int resId = ImageUtils.resolveDrawableId(resName, R.drawable.app_logo);
        return new Product(id, title, country, continent, duration, price, desc, resId, resName, imgUri, mapUrl, totalSeats);
    }

    public long addPlace(Product place) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = placeToContentValues(place);
        long id = db.insert(TABLE_PLACES, null, values);
        db.close();
        return id;
    }

    public boolean updatePlace(Product place) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = placeToContentValues(place);
        int rows = db.update(TABLE_PLACES, values, COL_PLACE_ID + " = ?", new String[]{String.valueOf(place.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deletePlace(int placeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_PLACES, COL_PLACE_ID + " = ?", new String[]{String.valueOf(placeId)});
        db.close();
        return rows > 0;
    }

    private ContentValues placeToContentValues(Product place) {
        ContentValues values = new ContentValues();
        values.put(COL_PLACE_TITLE, place.getTitle());
        values.put(COL_PLACE_COUNTRY, place.getCountry());
        values.put(COL_PLACE_CONTINENT, place.getContinent());
        values.put(COL_PLACE_DURATION, place.getDuration());
        values.put(COL_PLACE_PRICE, PriceUtils.normalizePriceDisplay(place.getPrice()));
        values.put(COL_PLACE_DESC, place.getDescription());
        values.put(COL_PLACE_IMG_RES_NAME, place.getImageResName());
        values.put(COL_PLACE_IMG_URI, place.getImageUri());
        values.put(COL_PLACE_MAP_URL, place.getMapUrl());
        values.put(COL_PLACE_TOTAL_SEATS, place.getTotalSeats());
        return values;
    }

    // ==================== BOOKINGS CRUD & SCHEDULER ====================

    public int getReservedSeatsForPlace(int placeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + COL_BOOKING_SEATS + "), 0) FROM " + TABLE_BOOKINGS +
                        " WHERE " + COL_BOOKING_PLACE_ID + " = ? AND " + COL_BOOKING_STATUS + " != ?",
                new String[]{String.valueOf(placeId), STATUS_CANCELLED}
        );
        int reserved = 0;
        if (cursor.moveToFirst()) {
            reserved = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return reserved;
    }

    public java.util.Map<Integer, Integer> getAllReservedSeatsMap() {
        java.util.Map<Integer, Integer> map = new java.util.HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_BOOKING_PLACE_ID + ", COALESCE(SUM(" + COL_BOOKING_SEATS + "), 0) FROM " + TABLE_BOOKINGS +
                        " WHERE " + COL_BOOKING_STATUS + " != ? GROUP BY " + COL_BOOKING_PLACE_ID,
                new String[]{STATUS_CANCELLED}
        );
        if (cursor.moveToFirst()) {
            do {
                map.put(cursor.getInt(0), cursor.getInt(1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return map;
    }

    public java.util.Map<String, Integer> getAllUserBookingCountsMap() {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_BOOKING_USER_EMAIL + ", COUNT(*) FROM " + TABLE_BOOKINGS +
                        " WHERE " + COL_BOOKING_STATUS + " != ? GROUP BY " + COL_BOOKING_USER_EMAIL,
                new String[]{STATUS_CANCELLED}
        );
        if (cursor.moveToFirst()) {
            do {
                String email = cursor.getString(0);
                if (email != null) {
                    map.put(email.toLowerCase(Locale.US), cursor.getInt(1));
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return map;
    }

    public int getAvailableSeatsForPlace(int placeId, int totalSeats) {
        int reserved = getReservedSeatsForPlace(placeId);
        return Math.max(0, totalSeats - reserved);
    }

    public Booking createBooking(Booking booking) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (booking.bookingNumber == null || booking.bookingNumber.trim().isEmpty()) {
            booking.bookingNumber = generateUniqueBookingNumber(db);
        }
        if (booking.createdAt == null || booking.createdAt.trim().isEmpty()) {
            booking.createdAt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        }
        if (booking.status == null || booking.status.trim().isEmpty()) {
            booking.status = STATUS_RESERVED;
        }

        ContentValues values = new ContentValues();
        values.put(COL_BOOKING_NUMBER, booking.bookingNumber);
        values.put(COL_BOOKING_USER_EMAIL, booking.userEmail);
        values.put(COL_BOOKING_USER_NAME, booking.userName);
        values.put(COL_BOOKING_PLACE_ID, booking.placeId);
        values.put(COL_BOOKING_PLACE_TITLE, booking.placeTitle);
        values.put(COL_BOOKING_CITY_AREA, booking.cityArea);
        values.put(COL_BOOKING_TRAVEL_DATE, booking.travelDate);
        values.put(COL_BOOKING_SEATS, booking.seats);
        values.put(COL_BOOKING_PRICE_PER_SEAT, booking.pricePerSeat);
        values.put(COL_BOOKING_TOTAL_PRICE, booking.totalPrice);
        values.put(COL_BOOKING_STATUS, booking.status);
        values.put(COL_BOOKING_NOTES, booking.notes != null ? booking.notes : "");
        values.put(COL_BOOKING_CREATED_AT, booking.createdAt);

        long id = db.insert(TABLE_BOOKINGS, null, values);
        db.close();
        if (id == -1) {
            return null;
        }
        booking.id = (int) id;
        return booking;
    }

    private String generateUniqueBookingNumber(SQLiteDatabase db) {
        Random random = new Random();
        for (int attempt = 0; attempt < 20; attempt++) {
            int num = 100000 + random.nextInt(900000);
            String candidate = "WL-" + num;
            Cursor cursor = db.query(TABLE_BOOKINGS, new String[]{COL_BOOKING_ID},
                    COL_BOOKING_NUMBER + " = ?", new String[]{candidate}, null, null, null);
            boolean exists = cursor.getCount() > 0;
            cursor.close();
            if (!exists) {
                return candidate;
            }
        }
        return "WL-" + (System.currentTimeMillis() % 1000000);
    }

    public List<Booking> getBookingsByUser(String userEmail) {
        List<Booking> list = new ArrayList<>();
        if (userEmail == null || userEmail.trim().isEmpty()) {
            return list;
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BOOKINGS, null,
                COL_BOOKING_USER_EMAIL + " = ?", new String[]{userEmail},
                null, null, COL_BOOKING_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToBooking(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BOOKINGS, null, null, null, null, null, COL_BOOKING_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToBooking(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    private Booking cursorToBooking(Cursor cursor) {
        return new Booking(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_BOOKING_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_NUMBER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_USER_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_USER_NAME)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_BOOKING_PLACE_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_PLACE_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_CITY_AREA)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_TRAVEL_DATE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_BOOKING_SEATS)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_BOOKING_PRICE_PER_SEAT)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_BOOKING_TOTAL_PRICE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_NOTES)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_CREATED_AT))
        );
    }

    public boolean updateBookingStatus(int bookingId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BOOKING_STATUS, newStatus);
        int rows = db.update(TABLE_BOOKINGS, values, COL_BOOKING_ID + " = ?", new String[]{String.valueOf(bookingId)});
        db.close();
        return rows > 0;
    }

    public boolean deleteBooking(int bookingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BOOKINGS, COL_BOOKING_ID + " = ?", new String[]{String.valueOf(bookingId)});
        db.close();
        return rows > 0;
    }

    public int getBookingCountForUser(String userEmail) {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            return 0;
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_BOOKINGS + " WHERE " + COL_BOOKING_USER_EMAIL + " = ? AND " + COL_BOOKING_STATUS + " != ?",
                new String[]{userEmail, STATUS_CANCELLED}
        );
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    public double getTotalRevenue() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + COL_BOOKING_TOTAL_PRICE + "), 0) FROM " + TABLE_BOOKINGS + " WHERE " + COL_BOOKING_STATUS + " != ?",
                new String[]{STATUS_CANCELLED}
        );
        double total = 0.0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public int getTotalBookedSeats() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + COL_BOOKING_SEATS + "), 0) FROM " + TABLE_BOOKINGS + " WHERE " + COL_BOOKING_STATUS + " != ?",
                new String[]{STATUS_CANCELLED}
        );
        int seats = 0;
        if (cursor.moveToFirst()) {
            seats = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return seats;
    }

    // ==================== REMOTE FIREBASE SYNC UPSERTS ====================

    public void upsertPlaceFromRemote(Product place) {
        if (place == null || place.getTitle() == null || place.getTitle().trim().isEmpty()) {
            return;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = placeToContentValues(place);
        if (place.getId() > 0) {
            int rows = db.update(TABLE_PLACES, values, COL_PLACE_ID + " = ?", new String[]{String.valueOf(place.getId())});
            if (rows == 0) {
                values.put(COL_PLACE_ID, place.getId());
                db.insertWithOnConflict(TABLE_PLACES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
        } else {
            int rows = db.update(TABLE_PLACES, values, COL_PLACE_TITLE + " = ?", new String[]{place.getTitle()});
            if (rows == 0) {
                db.insert(TABLE_PLACES, null, values);
            }
        }
        db.close();
    }

    public void upsertUserFromRemote(User user) {
        if (user == null || user.email == null || user.email.trim().isEmpty()) {
            return;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, user.name != null ? user.name : "User");
        values.put(COLUMN_EMAIL, user.email.trim());
        if (user.password != null && !user.password.isEmpty()) {
            values.put(COLUMN_PASSWORD, user.password);
        }
        values.put(COLUMN_COUNTRY, user.country != null ? user.country : "");
        values.put(COLUMN_ACCOUNT_TYPE, user.accountType != null ? user.accountType : "Leisure Tour");
        values.put(COLUMN_PROFILE_IMAGE, user.profileImageUri != null ? user.profileImageUri : "");
        values.put(COLUMN_NEWSLETTER, user.newsletter ? 1 : 0);
        values.put(COLUMN_KEEP_LOGGED_IN, user.keepLoggedIn ? 1 : 0);

        int rows = db.update(TABLE_USERS, values, "LOWER(" + COLUMN_EMAIL + ") = LOWER(?)", new String[]{user.email.trim()});
        if (rows == 0) {
            if (user.password == null) {
                values.put(COLUMN_PASSWORD, "");
            }
            db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
        db.close();
    }

    public void upsertBookingFromRemote(Booking booking) {
        if (booking == null || booking.bookingNumber == null || booking.bookingNumber.trim().isEmpty()) {
            return;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BOOKING_NUMBER, booking.bookingNumber);
        values.put(COL_BOOKING_USER_EMAIL, booking.userEmail != null ? booking.userEmail : "");
        values.put(COL_BOOKING_USER_NAME, booking.userName != null ? booking.userName : "User");
        values.put(COL_BOOKING_PLACE_ID, booking.placeId);
        values.put(COL_BOOKING_PLACE_TITLE, booking.placeTitle != null ? booking.placeTitle : "Tour Package");
        values.put(COL_BOOKING_CITY_AREA, booking.cityArea != null ? booking.cityArea : "");
        values.put(COL_BOOKING_TRAVEL_DATE, booking.travelDate != null ? booking.travelDate : "");
        values.put(COL_BOOKING_SEATS, booking.seats);
        values.put(COL_BOOKING_PRICE_PER_SEAT, booking.pricePerSeat);
        values.put(COL_BOOKING_TOTAL_PRICE, booking.totalPrice);
        values.put(COL_BOOKING_STATUS, booking.status != null ? booking.status : STATUS_RESERVED);
        values.put(COL_BOOKING_NOTES, booking.notes != null ? booking.notes : "");
        values.put(COL_BOOKING_CREATED_AT, booking.createdAt != null ? booking.createdAt : "");

        int rows = db.update(TABLE_BOOKINGS, values, COL_BOOKING_NUMBER + " = ?", new String[]{booking.bookingNumber});
        if (rows == 0) {
            db.insertWithOnConflict(TABLE_BOOKINGS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
        db.close();
    }
}
