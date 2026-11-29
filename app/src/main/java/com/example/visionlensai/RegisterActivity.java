package com.example.visionlensai;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword;
    private ImageView ivPasswordToggle, ivProfilePreview;
    private CheckBox cbTerms, cbNewsletter, cbKeepLoggedIn;
    private RadioGroup rgAccountType;
    private RecyclerView rvCountries;
    private CountryAdapter countryAdapter;
    private boolean isPasswordVisible = false;
    private String savedProfileImagePath = "";
    private DatabaseHelper dbHelper;
    private String selectedCountry = null;

    // Gallery Picker Result Launcher with internal storage copy for permanent reliability
    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri pickedUri = result.getData().getData();
                    if (pickedUri != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(pickedUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (SecurityException ignored) { }
                        savedProfileImagePath = ImageUtils.savePickedImageToInternalStorage(this, pickedUri, "profile");
                        ivProfilePreview.setImageTintList(null);
                        ImageUtils.loadProfileImage(this, ivProfilePreview, savedProfileImagePath);
                        Toast.makeText(this, "Profile Photo Attached!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.register), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        // Initialize UI Elements
        ImageView ivLogo = findViewById(R.id.ivRegLogo);
        LinearLayout btnUploadPhoto = findViewById(R.id.btnUploadPhoto);
        ivProfilePreview = findViewById(R.id.ivProfilePreview);

        etUsername = findViewById(R.id.etRegUsername);
        etEmail = findViewById(R.id.etRegEmail);
        etPassword = findViewById(R.id.etRegPassword);
        ivPasswordToggle = findViewById(R.id.ivRegPasswordToggle);

        rvCountries = findViewById(R.id.rvCountries);
        cbTerms = findViewById(R.id.cbTerms);
        cbNewsletter = findViewById(R.id.cbNewsletter);
        cbKeepLoggedIn = findViewById(R.id.cbKeepLoggedIn);
        TextView tvSecurityPolicy = findViewById(R.id.tvSecurityPolicy);
        rgAccountType = findViewById(R.id.rgAccountType);

        Button btnSubmit = findViewById(R.id.btnSubmit);
        Button btnReset = findViewById(R.id.btnReset);
        TextView tvLoginLink = findViewById(R.id.tvLoginLink);

        // Entrance Animation
        if (ivLogo != null) {
            Animation scaleAnim = AnimationUtils.loadAnimation(this, R.anim.logo_scale_in);
            ivLogo.startAnimation(scaleAnim);
        }

        // Implicit Intent: Open Gallery for Profile Photo
        btnUploadPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            galleryLauncher.launch(Intent.createChooser(intent, "Select Passport/Profile Photo"));
        });

        // Setup Country RecyclerView (Horizontal)
        List<String> countries = new ArrayList<>();
        countries.add("United States");
        countries.add("United Kingdom");
        countries.add("France");
        countries.add("Italy");
        countries.add("Japan");
        countries.add("Australia");
        countries.add("Canada");
        countries.add("Germany");
        countries.add("Pakistan");
        countries.add("Turkey");

        countryAdapter = new CountryAdapter(countries, countryName -> selectedCountry = countryName);
        rvCountries.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCountries.setAdapter(countryAdapter);

        // Password Visibility Toggle
        ivPasswordToggle.setOnClickListener(v -> {
            if (isPasswordVisible) {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ivPasswordToggle.setImageResource(R.drawable.ic_visibility);
                isPasswordVisible = false;
            } else {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                ivPasswordToggle.setImageResource(R.drawable.ic_visibility_off);
                isPasswordVisible = true;
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        // Implicit Intent: Open Security Policy
        tvSecurityPolicy.setOnClickListener(v -> {
            try {
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://policies.google.com/privacy"));
                startActivity(webIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Opening Travel Privacy Policy...", Toast.LENGTH_SHORT).show();
            }
        });

        // Handle Registration
        btnSubmit.setOnClickListener(v -> {
            String name = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                etUsername.setError("Name is required");
                return;
            }
            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Email is required");
                return;
            }
            if (email.equalsIgnoreCase("admin") || email.equalsIgnoreCase("admin@gmail.com")) {
                etEmail.setError("Reserved admin email cannot be registered");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Password is required");
                return;
            }
            if (selectedCountry == null) {
                Toast.makeText(this, "Please select an Origin Country", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!cbTerms.isChecked()) {
                Toast.makeText(this, "Please agree to Travel Terms & Conditions", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.checkEmailExists(email)) {
                Toast.makeText(this, "Email already registered! Please login.", Toast.LENGTH_LONG).show();
                return;
            }

            String accountType = rgAccountType.getCheckedRadioButtonId() == R.id.rbPersonal ? "Leisure Tour" : "Business Travel";

            User newUser = new User(
                    name,
                    email,
                    selectedCountry,
                    accountType,
                    savedProfileImagePath,
                    cbNewsletter.isChecked(),
                    cbKeepLoggedIn.isChecked()
            );

            boolean isInserted = dbHelper.addUser(newUser, password);

            if (isInserted) {
                User savedUser = dbHelper.getUser(email);
                FirebaseSyncManager.syncUser(savedUser);

                String successMsg = "Registration Successful!\nUser: " + name + "\nCountry: " + selectedCountry + "\nAccount: " + accountType;
                Toast.makeText(this, successMsg, Toast.LENGTH_LONG).show();

                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Registration Failed! Try again.", Toast.LENGTH_SHORT).show();
            }
        });

        // Reset Form
        btnReset.setOnClickListener(v -> {
            etUsername.setText("");
            etEmail.setText("");
            etPassword.setText("");
            cbTerms.setChecked(false);
            cbNewsletter.setChecked(false);
            cbKeepLoggedIn.setChecked(false);
            selectedCountry = null;
            countryAdapter = new CountryAdapter(countries, countryName -> selectedCountry = countryName);
            rvCountries.setAdapter(countryAdapter);
            ivProfilePreview.setImageResource(R.drawable.ic_upload);
            ivProfilePreview.setImageTintList(androidx.core.content.ContextCompat.getColorStateList(this, R.color.accent_blue_light));
            savedProfileImagePath = "";
            rgAccountType.check(R.id.rbPersonal);
            Toast.makeText(this, "Form reset", Toast.LENGTH_SHORT).show();
        });

        // Back to Login
        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
