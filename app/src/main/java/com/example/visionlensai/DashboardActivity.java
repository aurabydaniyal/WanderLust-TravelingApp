package com.example.visionlensai;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private RecyclerView rvProductCards;
    private ProductAdapter productAdapter;
    private List<Product> allProductsList;
    private List<Product> currentProductsList;
    private TextView btnFilterAll;
    private TextView btnFilterEurope;
    private TextView btnFilterNAmerica;
    private TextView btnFilterAsia;
    private TextView btnFilterSupport;
    private TextView tvCatalogHeader;
    private String userEmail;
    private String activeContinent = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboard), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        NestedScrollView scrollDashboard = findViewById(R.id.dashboard);
        if (scrollDashboard != null) {
            scrollDashboard.post(() -> scrollDashboard.scrollTo(0, 0));
        }

        String rawEmail = getIntent().getStringExtra("USER_EMAIL");
        userEmail = (rawEmail != null && !rawEmail.isEmpty()) ? rawEmail : "";

        String username;
        try (DatabaseHelper db = new DatabaseHelper(this)) {
            username = userEmail.isEmpty() ? "User" : db.getUserName(userEmail);
        }

        ImageView ivDashLogo = findViewById(R.id.ivDashLogo);
        TextView tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        ImageView ivLogoutArrow = findViewById(R.id.ivLogoutArrow);
        ImageView ivNavLoginIcon = findViewById(R.id.ivNavLoginIcon);
        rvProductCards = findViewById(R.id.rvProductCards);
        ImageView ivViewLinear = findViewById(R.id.ivViewLinear);
        ImageView ivViewGrid = findViewById(R.id.ivViewGrid);
        tvCatalogHeader = findViewById(R.id.tvCatalogHeader);

        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterEurope = findViewById(R.id.btnFilterEurope);
        btnFilterNAmerica = findViewById(R.id.btnFilterNAmerica);
        btnFilterAsia = findViewById(R.id.btnFilterAsia);
        btnFilterSupport = findViewById(R.id.btnFilterSupport);

        tvWelcomeUser.setText(getString(R.string.welcome_user, username));

        if (ivDashLogo != null) {
            Animation scaleAnim = AnimationUtils.loadAnimation(this, R.anim.logo_scale_in);
            ivDashLogo.startAnimation(scaleAnim);
        }

        allProductsList = new ArrayList<>();
        currentProductsList = new ArrayList<>();

        rvProductCards.setLayoutManager(new LinearLayoutManager(this));
        productAdapter = new ProductAdapter(currentProductsList, userEmail, false);
        rvProductCards.setAdapter(productAdapter);

        loadPlacesFromDatabase();

        FirebaseSyncManager.pullPlacesFromFirebase(this, changed -> {
            if (changed && !isFinishing() && !isDestroyed()) {
                loadPlacesFromDatabase();
            }
        });

        FirebaseSyncManager.pullBookingsFromFirebase(this, changed -> {
            if (changed && !isFinishing() && !isDestroyed()) {
                loadPlacesFromDatabase();
            }
        });

        // Layout Toggles
        ivViewLinear.setOnClickListener(v -> {
            ivViewLinear.setColorFilter(getResources().getColor(R.color.accent_blue_light, getTheme()));
            ivViewGrid.setColorFilter(getResources().getColor(R.color.white_50, getTheme()));
            rvProductCards.setLayoutManager(new LinearLayoutManager(this));
            productAdapter.setGrid(false);
        });

        ivViewGrid.setOnClickListener(v -> {
            ivViewGrid.setColorFilter(getResources().getColor(R.color.accent_blue_light, getTheme()));
            ivViewLinear.setColorFilter(getResources().getColor(R.color.white_50, getTheme()));
            rvProductCards.setLayoutManager(new GridLayoutManager(this, 2));
            productAdapter.setGrid(true);
        });

        // Filters
        btnFilterAll.setOnClickListener(v -> {
            updateActiveFilterPill(btnFilterAll);
            filterByContinent(null);
        });
        btnFilterEurope.setOnClickListener(v -> {
            updateActiveFilterPill(btnFilterEurope);
            filterByContinent("Europe");
        });
        btnFilterNAmerica.setOnClickListener(v -> {
            updateActiveFilterPill(btnFilterNAmerica);
            filterByContinent("North America");
        });
        btnFilterAsia.setOnClickListener(v -> {
            updateActiveFilterPill(btnFilterAsia);
            filterByContinent("Asia");
        });
        btnFilterSupport.setOnClickListener(v -> {
            updateActiveFilterPill(btnFilterSupport);
            ContactUsFragment contactFragment = ContactUsFragment.newInstance();
            contactFragment.show(getSupportFragmentManager(), "ContactUsDialog");
        });

        // Profile View
        ivNavLoginIcon.setOnClickListener(v -> {
            UserProfileFragment profileFragment = UserProfileFragment.newInstance(userEmail);
            profileFragment.show(getSupportFragmentManager(), "UserProfileDialog");
        });

        // Logout
        ivLogoutArrow.setOnClickListener(v -> {
            Toast.makeText(DashboardActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPlacesFromDatabase();
    }

    public void refreshPlaces() {
        loadPlacesFromDatabase();
    }

    private void loadPlacesFromDatabase() {
        allProductsList.clear();
        try (DatabaseHelper db = new DatabaseHelper(this)) {
            allProductsList.addAll(db.getAllPlaces());
            productAdapter.setReservedSeatsMap(db.getAllReservedSeatsMap());
        }
        filterByContinent(activeContinent);
    }

    private void filterByContinent(String targetContinent) {
        activeContinent = targetContinent;
        currentProductsList.clear();
        if (targetContinent == null) {
            currentProductsList.addAll(allProductsList);
        } else {
            for (Product product : allProductsList) {
                if (product.getContinent() != null && product.getContinent().equalsIgnoreCase(targetContinent)) {
                    currentProductsList.add(product);
                }
            }
        }
        if (tvCatalogHeader != null) {
            tvCatalogHeader.setText(getString(R.string.featured_products_header) + " (" + currentProductsList.size() + ")");
        }
        productAdapter.resetAnimations();
        productAdapter.notifyDataSetChanged();
    }

    private void updateActiveFilterPill(TextView activePill) {
        btnFilterAll.setBackgroundResource(R.drawable.bg_button_reset);
        btnFilterEurope.setBackgroundResource(R.drawable.bg_button_reset);
        btnFilterNAmerica.setBackgroundResource(R.drawable.bg_button_reset);
        btnFilterAsia.setBackgroundResource(R.drawable.bg_button_reset);
        if (btnFilterSupport != null) {
            btnFilterSupport.setBackgroundResource(R.drawable.bg_button_reset);
        }
        activePill.setBackgroundResource(R.drawable.bg_button_gradient);
    }
}
