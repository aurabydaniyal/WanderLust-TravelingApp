package com.example.visionlensai;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class FirebaseSyncManager {

    private static final String TAG = "FirebaseSyncManager";

    public static final String COLLECTION_PLACES = "places";
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_BOOKINGS = "bookings";

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    public interface SyncCallback {
        void onSuccess(int placesCount, int usersCount, int bookingsCount);
        void onError(String message);
    }

    public interface SimpleCallback {
        void onComplete(boolean changed);
    }

    private FirebaseSyncManager() {
    }

    private static FirebaseFirestore getDb() {
        return FirebaseFirestore.getInstance();
    }

    public static String docIdForEmail(String email) {
        if (email == null) {
            return "unknown";
        }
        return email.trim().toLowerCase(Locale.US).replace("/", "_");
    }

    // ==================== SINGLE ENTITY SYNC ====================

    public static void syncPlace(Product place) {
        if (place == null || place.getId() <= 0) {
            return;
        }
        IO_EXECUTOR.execute(() -> {
            try {
                Map<String, Object> data = placeToMap(place);
                getDb().collection(COLLECTION_PLACES)
                        .document(String.valueOf(place.getId()))
                        .set(data, SetOptions.merge())
                        .addOnFailureListener(e -> Log.w(TAG, "Failed to sync place " + place.getId(), e));
            } catch (Exception e) {
                Log.w(TAG, "Error preparing place sync", e);
            }
        });
    }

    public static void deletePlace(int placeId) {
        if (placeId <= 0) {
            return;
        }
        getDb().collection(COLLECTION_PLACES)
                .document(String.valueOf(placeId))
                .delete()
                .addOnFailureListener(e -> Log.w(TAG, "Failed to delete place " + placeId, e));
    }

    public static void syncUser(User user) {
        if (user == null || user.email == null || user.email.trim().isEmpty()) {
            return;
        }
        IO_EXECUTOR.execute(() -> {
            try {
                Map<String, Object> data = userToMap(user);
                getDb().collection(COLLECTION_USERS)
                        .document(docIdForEmail(user.email))
                        .set(data, SetOptions.merge())
                        .addOnFailureListener(e -> Log.w(TAG, "Failed to sync user " + user.email, e));
            } catch (Exception e) {
                Log.w(TAG, "Error preparing user sync", e);
            }
        });
    }

    public static void updateUserEmailChange(User updatedUser, String oldEmail) {
        if (updatedUser == null || updatedUser.email == null) {
            return;
        }
        if (oldEmail != null && !oldEmail.trim().isEmpty()
                && !docIdForEmail(oldEmail).equals(docIdForEmail(updatedUser.email))) {
            deleteUser(oldEmail);
        }
        syncUser(updatedUser);
    }

    public static void deleteUser(String email) {
        if (email == null || email.trim().isEmpty()) {
            return;
        }
        getDb().collection(COLLECTION_USERS)
                .document(docIdForEmail(email))
                .delete()
                .addOnFailureListener(e -> Log.w(TAG, "Failed to delete user " + email, e));
    }

    public static void syncBooking(Booking booking) {
        if (booking == null || booking.bookingNumber == null || booking.bookingNumber.trim().isEmpty()) {
            return;
        }
        IO_EXECUTOR.execute(() -> {
            try {
                Map<String, Object> data = bookingToMap(booking);
                getDb().collection(COLLECTION_BOOKINGS)
                        .document(booking.bookingNumber.trim())
                        .set(data, SetOptions.merge())
                        .addOnFailureListener(e -> Log.w(TAG, "Failed to sync booking " + booking.bookingNumber, e));
            } catch (Exception e) {
                Log.w(TAG, "Error preparing booking sync", e);
            }
        });
    }

    public static void updateBookingStatus(String bookingNumber, String newStatus) {
        if (bookingNumber == null || bookingNumber.trim().isEmpty()) {
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", newStatus);
        updates.put("updatedAt", FieldValue.serverTimestamp());
        getDb().collection(COLLECTION_BOOKINGS)
                .document(bookingNumber.trim())
                .set(updates, SetOptions.merge())
                .addOnFailureListener(e -> Log.w(TAG, "Failed to update booking status " + bookingNumber, e));
    }

    public static void deleteBooking(String bookingNumber) {
        if (bookingNumber == null || bookingNumber.trim().isEmpty()) {
            return;
        }
        getDb().collection(COLLECTION_BOOKINGS)
                .document(bookingNumber.trim())
                .delete()
                .addOnFailureListener(e -> Log.w(TAG, "Failed to delete booking " + bookingNumber, e));
    }

    // ==================== FULL SQLITE -> FIREBASE SYNC ====================

    public static void syncAllFromSqliteToFirebase(Context context, @Nullable SyncCallback callback) {
        Context appContext = context.getApplicationContext();
        IO_EXECUTOR.execute(() -> {
            try {
                List<Product> places;
                List<User> users;
                List<Booking> bookings;
                try (DatabaseHelper dbHelper = new DatabaseHelper(appContext)) {
                    places = dbHelper.getAllPlaces();
                    users = dbHelper.getAllUsers();
                    bookings = dbHelper.getAllBookings();
                }

                FirebaseFirestore fs = getDb();
                List<Task<?>> tasks = new ArrayList<>();
                WriteBatch batch = fs.batch();
                int opCount = 0;

                for (Product place : places) {
                    if (place.getId() > 0) {
                        batch.set(
                                fs.collection(COLLECTION_PLACES).document(String.valueOf(place.getId())),
                                placeToMap(place),
                                SetOptions.merge()
                        );
                        opCount++;
                        if (opCount >= 400) {
                            tasks.add(batch.commit());
                            batch = fs.batch();
                            opCount = 0;
                        }
                    }
                }

                for (User user : users) {
                    if (user.email != null && !user.email.trim().isEmpty()) {
                        batch.set(
                                fs.collection(COLLECTION_USERS).document(docIdForEmail(user.email)),
                                userToMap(user),
                                SetOptions.merge()
                        );
                        opCount++;
                        if (opCount >= 400) {
                            tasks.add(batch.commit());
                            batch = fs.batch();
                            opCount = 0;
                        }
                    }
                }

                for (Booking booking : bookings) {
                    if (booking.bookingNumber != null && !booking.bookingNumber.trim().isEmpty()) {
                        batch.set(
                                fs.collection(COLLECTION_BOOKINGS).document(booking.bookingNumber.trim()),
                                bookingToMap(booking),
                                SetOptions.merge()
                        );
                        opCount++;
                        if (opCount >= 400) {
                            tasks.add(batch.commit());
                            batch = fs.batch();
                            opCount = 0;
                        }
                    }
                }

                if (opCount > 0) {
                    tasks.add(batch.commit());
                }

                // Remove placeholder init=true documents only for collections that now have real data
                if (!places.isEmpty()) {
                    tasks.add(cleanupInitPlaceholders(fs, COLLECTION_PLACES));
                }
                if (!users.isEmpty()) {
                    tasks.add(cleanupInitPlaceholders(fs, COLLECTION_USERS));
                }
                if (!bookings.isEmpty()) {
                    tasks.add(cleanupInitPlaceholders(fs, COLLECTION_BOOKINGS));
                }

                if (tasks.isEmpty()) {
                    postSuccess(callback, 0, 0, 0);
                    return;
                }

                Tasks.whenAllComplete(tasks).addOnCompleteListener(allTask -> {
                    boolean anyFailed = false;
                    String errorMsg = "Sync failed";
                    if (allTask.getResult() != null) {
                        for (Task<?> t : allTask.getResult()) {
                            if (!t.isSuccessful()) {
                                anyFailed = true;
                                if (t.getException() != null && t.getException().getMessage() != null) {
                                    errorMsg = t.getException().getMessage();
                                }
                                break;
                            }
                        }
                    }
                    if (anyFailed) {
                        postError(callback, errorMsg);
                    } else {
                        postSuccess(callback, places.size(), users.size(), bookings.size());
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Full SQLite -> Firebase sync error", e);
                postError(callback, e.getMessage() != null ? e.getMessage() : "Unexpected sync error");
            }
        });
    }

    private static Task<Void> cleanupInitPlaceholders(FirebaseFirestore fs, String collection) {
        return fs.collection(collection)
                .whereEqualTo("init", true)
                .get()
                .continueWithTask(task -> {
                    if (!task.isSuccessful() || task.getResult() == null || task.getResult().isEmpty()) {
                        return Tasks.forResult(null);
                    }
                    WriteBatch deleteBatch = fs.batch();
                    for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                        deleteBatch.delete(doc.getReference());
                    }
                    return deleteBatch.commit();
                });
    }

    // ==================== FIREBASE -> SQLITE PULL ====================

    public static void pullPlacesFromFirebase(Context context, @Nullable SimpleCallback callback) {
        Context appContext = context.getApplicationContext();
        getDb().collection(COLLECTION_PLACES)
                .get()
                .addOnSuccessListener(snapshot -> IO_EXECUTOR.execute(() -> {
                    boolean anyRealRemote = false;
                    boolean changed = false;
                    try (DatabaseHelper dbHelper = new DatabaseHelper(appContext)) {
                        for (QueryDocumentSnapshot doc : snapshot) {
                            if (Boolean.TRUE.equals(doc.getBoolean("init")) && !doc.contains("title")) {
                                continue;
                            }
                            Product place = mapToPlace(appContext, doc);
                            if (place != null) {
                                anyRealRemote = true;
                                dbHelper.upsertPlaceFromRemote(place);
                                changed = true;
                            }
                        }
                    }
                    if (!anyRealRemote) {
                        // First-time bootstrap: seed Firestore places from local SQLite
                        syncPlacesOnly(appContext);
                    }
                    boolean finalChanged = changed;
                    if (callback != null) {
                        MAIN_HANDLER.post(() -> callback.onComplete(finalChanged));
                    }
                }))
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Pull places failed (offline or permissions)", e);
                    if (callback != null) {
                        MAIN_HANDLER.post(() -> callback.onComplete(false));
                    }
                });
    }

    public static void pullUsersFromFirebase(Context context, @Nullable SimpleCallback callback) {
        Context appContext = context.getApplicationContext();
        getDb().collection(COLLECTION_USERS)
                .get()
                .addOnSuccessListener(snapshot -> IO_EXECUTOR.execute(() -> {
                    boolean changed = false;
                    try (DatabaseHelper dbHelper = new DatabaseHelper(appContext)) {
                        for (QueryDocumentSnapshot doc : snapshot) {
                            if (Boolean.TRUE.equals(doc.getBoolean("init")) && !doc.contains("email")) {
                                continue;
                            }
                            User user = mapToUser(appContext, doc);
                            if (user != null) {
                                dbHelper.upsertUserFromRemote(user);
                                changed = true;
                            }
                        }
                    }
                    boolean finalChanged = changed;
                    if (callback != null) {
                        MAIN_HANDLER.post(() -> callback.onComplete(finalChanged));
                    }
                }))
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Pull users failed", e);
                    if (callback != null) {
                        MAIN_HANDLER.post(() -> callback.onComplete(false));
                    }
                });
    }

    public static void pullBookingsFromFirebase(Context context, @Nullable SimpleCallback callback) {
        Context appContext = context.getApplicationContext();
        getDb().collection(COLLECTION_BOOKINGS)
                .get()
                .addOnSuccessListener(snapshot -> IO_EXECUTOR.execute(() -> {
                    boolean changed = false;
                    try (DatabaseHelper dbHelper = new DatabaseHelper(appContext)) {
                        for (QueryDocumentSnapshot doc : snapshot) {
                            if (Boolean.TRUE.equals(doc.getBoolean("init")) && !doc.contains("bookingNumber")) {
                                continue;
                            }
                            Booking booking = mapToBooking(doc);
                            if (booking != null) {
                                dbHelper.upsertBookingFromRemote(booking);
                                changed = true;
                            }
                        }
                    }
                    boolean finalChanged = changed;
                    if (callback != null) {
                        MAIN_HANDLER.post(() -> callback.onComplete(finalChanged));
                    }
                }))
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Pull bookings failed", e);
                    if (callback != null) {
                        MAIN_HANDLER.post(() -> callback.onComplete(false));
                    }
                });
    }

    public static void pullAllFromFirebaseToSqlite(Context context, @Nullable SyncCallback callback) {
        Context appContext = context.getApplicationContext();
        FirebaseFirestore fs = getDb();
        Task<QuerySnapshot> tPlaces = fs.collection(COLLECTION_PLACES).get();
        Task<QuerySnapshot> tUsers = fs.collection(COLLECTION_USERS).get();
        Task<QuerySnapshot> tBookings = fs.collection(COLLECTION_BOOKINGS).get();

        Tasks.whenAllSuccess(tPlaces, tUsers, tBookings)
                .addOnSuccessListener(results -> IO_EXECUTOR.execute(() -> {
                    int pCount = 0;
                    int uCount = 0;
                    int bCount = 0;
                    try (DatabaseHelper dbHelper = new DatabaseHelper(appContext)) {
                        QuerySnapshot pSnap = (QuerySnapshot) results.get(0);
                        for (QueryDocumentSnapshot doc : pSnap) {
                            if (Boolean.TRUE.equals(doc.getBoolean("init")) && !doc.contains("title")) {
                                continue;
                            }
                            Product place = mapToPlace(appContext, doc);
                            if (place != null) {
                                dbHelper.upsertPlaceFromRemote(place);
                                pCount++;
                            }
                        }

                        QuerySnapshot uSnap = (QuerySnapshot) results.get(1);
                        for (QueryDocumentSnapshot doc : uSnap) {
                            if (Boolean.TRUE.equals(doc.getBoolean("init")) && !doc.contains("email")) {
                                continue;
                            }
                            User user = mapToUser(appContext, doc);
                            if (user != null) {
                                dbHelper.upsertUserFromRemote(user);
                                uCount++;
                            }
                        }

                        QuerySnapshot bSnap = (QuerySnapshot) results.get(2);
                        for (QueryDocumentSnapshot doc : bSnap) {
                            if (Boolean.TRUE.equals(doc.getBoolean("init")) && !doc.contains("bookingNumber")) {
                                continue;
                            }
                            Booking booking = mapToBooking(doc);
                            if (booking != null) {
                                dbHelper.upsertBookingFromRemote(booking);
                                bCount++;
                            }
                        }
                    }
                    postSuccess(callback, pCount, uCount, bCount);
                }))
                .addOnFailureListener(e -> postError(callback, e.getMessage() != null ? e.getMessage() : "Pull failed"));
    }

    private static void syncPlacesOnly(Context appContext) {
        List<Product> places;
        try (DatabaseHelper dbHelper = new DatabaseHelper(appContext)) {
            places = dbHelper.getAllPlaces();
        }
        if (places.isEmpty()) {
            return;
        }
        FirebaseFirestore fs = getDb();
        WriteBatch batch = fs.batch();
        for (Product place : places) {
            if (place.getId() > 0) {
                batch.set(fs.collection(COLLECTION_PLACES).document(String.valueOf(place.getId())),
                        placeToMap(place), SetOptions.merge());
            }
        }
        batch.commit().addOnSuccessListener(v -> cleanupInitPlaceholders(fs, COLLECTION_PLACES));
    }

    // ==================== MAPPERS ====================

    private static Map<String, Object> placeToMap(Product place) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", place.getId());
        map.put("title", place.getTitle() != null ? place.getTitle() : "");
        map.put("country", place.getCountry() != null ? place.getCountry() : "");
        map.put("continent", place.getContinent() != null ? place.getContinent() : "Europe");
        map.put("duration", place.getDuration() != null ? place.getDuration() : "");
        map.put("price", PriceUtils.normalizePriceDisplay(place.getPrice()));
        map.put("description", place.getDescription() != null ? place.getDescription() : "");
        map.put("imageResName", place.getImageResName() != null ? place.getImageResName() : "");
        map.put("imageUri", place.getImageUri() != null ? place.getImageUri() : "");
        String base64 = ImageUtils.encodeLocalImageToBase64(place.getImageUri());
        if (!base64.isEmpty()) {
            map.put("imageBase64", base64);
        }
        map.put("mapUrl", place.getMapUrl() != null ? place.getMapUrl() : "");
        map.put("totalSeats", place.getTotalSeats());
        map.put("updatedAt", FieldValue.serverTimestamp());
        return map;
    }

    private static Map<String, Object> userToMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.id);
        map.put("name", user.name != null ? user.name : "");
        map.put("email", user.email != null ? user.email : "");
        map.put("password", user.password != null ? user.password : "");
        map.put("country", user.country != null ? user.country : "");
        map.put("accountType", user.accountType != null ? user.accountType : "Leisure Tour");
        map.put("profileImageUri", user.profileImageUri != null ? user.profileImageUri : "");
        String base64 = ImageUtils.encodeLocalImageToBase64(user.profileImageUri);
        if (!base64.isEmpty()) {
            map.put("profileImageBase64", base64);
        }
        map.put("newsletter", user.newsletter);
        map.put("keepLoggedIn", user.keepLoggedIn);
        map.put("updatedAt", FieldValue.serverTimestamp());
        return map;
    }

    private static Map<String, Object> bookingToMap(Booking booking) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", booking.id);
        map.put("bookingNumber", booking.bookingNumber != null ? booking.bookingNumber : "");
        map.put("userEmail", booking.userEmail != null ? booking.userEmail : "");
        map.put("userName", booking.userName != null ? booking.userName : "");
        map.put("placeId", booking.placeId);
        map.put("placeTitle", booking.placeTitle != null ? booking.placeTitle : "");
        map.put("cityArea", booking.cityArea != null ? booking.cityArea : "");
        map.put("travelDate", booking.travelDate != null ? booking.travelDate : "");
        map.put("seats", booking.seats);
        map.put("pricePerSeat", booking.pricePerSeat);
        map.put("totalPrice", booking.totalPrice);
        map.put("status", booking.status != null ? booking.status : DatabaseHelper.STATUS_RESERVED);
        map.put("notes", booking.notes != null ? booking.notes : "");
        map.put("createdAt", booking.createdAt != null ? booking.createdAt : "");
        map.put("updatedAt", FieldValue.serverTimestamp());
        return map;
    }

    @Nullable
    private static Product mapToPlace(Context context, QueryDocumentSnapshot doc) {
        String title = doc.getString("title");
        if (title == null || title.trim().isEmpty()) {
            return null;
        }
        Long idLong = doc.getLong("id");
        int id = idLong != null ? idLong.intValue() : 0;
        String country = safeString(doc.getString("country"));
        String continent = safeString(doc.getString("continent"), "Europe");
        String duration = safeString(doc.getString("duration"), "5 Days / 4 Nights");
        String price = safeString(doc.getString("price"), "$0");
        String desc = safeString(doc.getString("description"));
        String resName = safeString(doc.getString("imageResName"));
        String imageUri = safeString(doc.getString("imageUri"));
        String imageBase64 = doc.getString("imageBase64");
        if ((imageUri.isEmpty() || !new java.io.File(imageUri).exists()) && imageBase64 != null && !imageBase64.isEmpty()) {
            String restored = ImageUtils.saveBase64ImageToInternalStorage(context, imageBase64, "place", doc.getId());
            if (!restored.isEmpty()) {
                imageUri = restored;
            }
        }
        String mapUrl = safeString(doc.getString("mapUrl"), "https://maps.google.com");
        Long seatsLong = doc.getLong("totalSeats");
        int totalSeats = seatsLong != null && seatsLong > 0 ? seatsLong.intValue() : 50;
        int resId = ImageUtils.resolveDrawableId(resName, R.drawable.app_logo);
        return new Product(id, title, country, continent, duration, price, desc, resId, resName, imageUri, mapUrl, totalSeats);
    }

    @Nullable
    private static User mapToUser(Context context, QueryDocumentSnapshot doc) {
        String email = doc.getString("email");
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        Long idLong = doc.getLong("id");
        int id = idLong != null ? idLong.intValue() : 0;
        String name = safeString(doc.getString("name"), "User");
        String password = safeString(doc.getString("password"));
        String country = safeString(doc.getString("country"));
        String accountType = safeString(doc.getString("accountType"), "Leisure Tour");
        String profileUri = safeString(doc.getString("profileImageUri"));
        String profileBase64 = doc.getString("profileImageBase64");
        if ((profileUri.isEmpty() || !new java.io.File(profileUri).exists()) && profileBase64 != null && !profileBase64.isEmpty()) {
            String restored = ImageUtils.saveBase64ImageToInternalStorage(context, profileBase64, "profile", doc.getId());
            if (!restored.isEmpty()) {
                profileUri = restored;
            }
        }
        boolean newsletter = Boolean.TRUE.equals(doc.getBoolean("newsletter"));
        boolean keepLoggedIn = Boolean.TRUE.equals(doc.getBoolean("keepLoggedIn"));
        return new User(id, name, email, password, country, accountType, profileUri, newsletter, keepLoggedIn);
    }

    @Nullable
    private static Booking mapToBooking(QueryDocumentSnapshot doc) {
        String bookingNumber = doc.getString("bookingNumber");
        if (bookingNumber == null || bookingNumber.trim().isEmpty()) {
            return null;
        }
        Long idLong = doc.getLong("id");
        int id = idLong != null ? idLong.intValue() : 0;
        String userEmail = safeString(doc.getString("userEmail"));
        String userName = safeString(doc.getString("userName"), "User");
        Long placeIdLong = doc.getLong("placeId");
        int placeId = placeIdLong != null ? placeIdLong.intValue() : 0;
        String placeTitle = safeString(doc.getString("placeTitle"), "Tour Package");
        String cityArea = safeString(doc.getString("cityArea"));
        String travelDate = safeString(doc.getString("travelDate"));
        Long seatsLong = doc.getLong("seats");
        int seats = seatsLong != null ? seatsLong.intValue() : 1;
        Double pricePerSeat = doc.getDouble("pricePerSeat");
        Double totalPrice = doc.getDouble("totalPrice");
        String status = safeString(doc.getString("status"), DatabaseHelper.STATUS_RESERVED);
        String notes = safeString(doc.getString("notes"));
        String createdAt = safeString(doc.getString("createdAt"));

        return new Booking(
                id,
                bookingNumber,
                userEmail,
                userName,
                placeId,
                placeTitle,
                cityArea,
                travelDate,
                seats,
                pricePerSeat != null ? pricePerSeat : 0.0,
                totalPrice != null ? totalPrice : 0.0,
                status,
                notes,
                createdAt
        );
    }

    private static String safeString(@Nullable String val) {
        return val != null ? val : "";
    }

    private static String safeString(@Nullable String val, String fallback) {
        return val != null && !val.isEmpty() ? val : fallback;
    }

    private static void postSuccess(@Nullable SyncCallback callback, int places, int users, int bookings) {
        if (callback != null) {
            MAIN_HANDLER.post(() -> callback.onSuccess(places, users, bookings));
        }
    }

    private static void postError(@Nullable SyncCallback callback, String msg) {
        if (callback != null) {
            MAIN_HANDLER.post(() -> callback.onError(msg));
        }
    }
}
