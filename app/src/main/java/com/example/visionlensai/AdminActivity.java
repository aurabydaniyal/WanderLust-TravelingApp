package com.example.visionlensai;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class AdminActivity extends AppCompatActivity {

    private LinearLayout navTabPlaces;
    private LinearLayout navTabUsers;
    private LinearLayout navTabBookings;

    private ImageView ivNavPlaces;
    private ImageView ivNavUsers;
    private ImageView ivNavBookings;

    private TextView tvNavPlaces;
    private TextView tvNavUsers;
    private TextView tvNavBookings;

    private int activeTabIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.adminRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView ivLogo = findViewById(R.id.ivAdminLogo);
        ImageView ivSync = findViewById(R.id.ivAdminSyncFirebase);
        ImageView ivLogout = findViewById(R.id.ivAdminLogout);

        navTabPlaces = findViewById(R.id.navTabPlaces);
        navTabUsers = findViewById(R.id.navTabUsers);
        navTabBookings = findViewById(R.id.navTabBookings);

        ivNavPlaces = findViewById(R.id.ivNavPlaces);
        ivNavUsers = findViewById(R.id.ivNavUsers);
        ivNavBookings = findViewById(R.id.ivNavBookings);

        tvNavPlaces = findViewById(R.id.tvNavPlaces);
        tvNavUsers = findViewById(R.id.tvNavUsers);
        tvNavBookings = findViewById(R.id.tvNavBookings);

        if (ivLogo != null) {
            Animation scaleAnim = AnimationUtils.loadAnimation(this, R.anim.logo_scale_in);
            ivLogo.startAnimation(scaleAnim);
        }

        if (ivSync != null) {
            ivSync.setOnClickListener(v -> triggerFirebaseSync(
                    ivSync, true, getSharedPreferences("WanderLustPrefs", MODE_PRIVATE)));
        }

        ivLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Admin logged out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(AdminActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        navTabPlaces.setOnClickListener(v -> selectTab(0));
        navTabUsers.setOnClickListener(v -> selectTab(1));
        navTabBookings.setOnClickListener(v -> selectTab(2));

        if (savedInstanceState == null) {
            selectTab(0);
            android.content.SharedPreferences prefs = getSharedPreferences("WanderLustPrefs", MODE_PRIVATE);
            boolean migrated = prefs.getBoolean("firebase_initial_migration_done", false);
            if (!migrated) {
                triggerFirebaseSync(ivSync, false, prefs);
            } else {
                FirebaseSyncManager.pullAllFromFirebaseToSqlite(this, new FirebaseSyncManager.SyncCallback() {
                    @Override
                    public void onSuccess(int placesCount, int usersCount, int bookingsCount) {
                        if (!isFinishing() && !isDestroyed()) {
                            refreshActiveFragment();
                        }
                    }

                    @Override
                    public void onError(String message) {
                    }
                });
            }
        }
    }

    private void triggerFirebaseSync(ImageView ivSync, boolean showFeedbackToast, android.content.SharedPreferences prefs) {
        if (ivSync != null) {
            ivSync.animate().rotationBy(360f).setDuration(600).start();
        }
        if (showFeedbackToast) {
            Toast.makeText(this, "Syncing SQLite data to Firebase...", Toast.LENGTH_SHORT).show();
        }
        FirebaseSyncManager.syncAllFromSqliteToFirebase(this, new FirebaseSyncManager.SyncCallback() {
            @Override
            public void onSuccess(int placesCount, int usersCount, int bookingsCount) {
                if (prefs != null) {
                    prefs.edit().putBoolean("firebase_initial_migration_done", true).apply();
                }
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                refreshActiveFragment();
                if (showFeedbackToast) {
                    Toast.makeText(
                            AdminActivity.this,
                            "Firebase Synced: " + placesCount + " Places, " + usersCount + " Users, " + bookingsCount + " Bookings",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (showFeedbackToast) {
                    Toast.makeText(AdminActivity.this, "Firebase sync failed: " + message, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void refreshActiveFragment() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.adminFragmentContainer);
        if (current instanceof AdminPlacesFragment) {
            ((AdminPlacesFragment) current).loadPlaces();
        } else if (current instanceof AdminUsersFragment) {
            ((AdminUsersFragment) current).loadUsers();
        } else if (current instanceof AdminBookingsFragment) {
            ((AdminBookingsFragment) current).loadBookings();
        }
    }

    private void selectTab(int index) {
        if (activeTabIndex == index) {
            return;
        }
        activeTabIndex = index;

        updateTabVisuals(navTabPlaces, ivNavPlaces, tvNavPlaces, index == 0);
        updateTabVisuals(navTabUsers, ivNavUsers, tvNavUsers, index == 1);
        updateTabVisuals(navTabBookings, ivNavBookings, tvNavBookings, index == 2);

        Fragment targetFragment;
        if (index == 0) {
            targetFragment = new AdminPlacesFragment();
        } else if (index == 1) {
            targetFragment = new AdminUsersFragment();
        } else {
            targetFragment = new AdminBookingsFragment();
        }

        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left)
                .replace(R.id.adminFragmentContainer, targetFragment)
                .commit();
    }

    private void updateTabVisuals(LinearLayout container, ImageView icon, TextView label, boolean isSelected) {
        int activeColor = ContextCompat.getColor(this, R.color.accent_blue_light);
        int activeTextColor = ContextCompat.getColor(this, R.color.white);
        int inactiveColor = ContextCompat.getColor(this, R.color.white_70);

        if (isSelected) {
            container.setBackgroundResource(R.drawable.bg_liquid_pill_active);
            icon.setColorFilter(activeColor);
            label.setTextColor(activeTextColor);
            container.animate().scaleX(1.03f).scaleY(1.03f).setDuration(180).start();
        } else {
            container.setBackground(null);
            icon.setColorFilter(inactiveColor);
            label.setTextColor(inactiveColor);
            container.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
        }
    }
}
