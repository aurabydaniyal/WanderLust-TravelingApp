package com.example.visionlensai;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "WanderLustPrefs";
    private static final String KEY_REMEMBER_EMAIL = "remember_email";
    private static final String KEY_REMEMBER_CHECKED = "remember_checked";

    private EditText etEmail;
    private EditText etPassword;
    private ImageView ivPasswordToggle;
    private CheckBox cbRememberMe;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI Elements
        ImageView ivLogo = findViewById(R.id.ivLogo);
        View llLoginCard = findViewById(R.id.llLoginCard);
        etEmail = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        ivPasswordToggle = findViewById(R.id.ivPasswordToggle);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvSignUpLink = findViewById(R.id.tvSignUpLink);

        // Restore Remembered Credentials if saved
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (prefs.getBoolean(KEY_REMEMBER_CHECKED, false)) {
            etEmail.setText(prefs.getString(KEY_REMEMBER_EMAIL, ""));
            cbRememberMe.setChecked(true);
        }

        // Sync down any users from Firebase in the background for multi-device login
        FirebaseSyncManager.pullUsersFromFirebase(this, null);

        // Entrance Animations
        if (ivLogo != null) {
            Animation scaleAnim = AnimationUtils.loadAnimation(this, R.anim.logo_scale_in);
            ivLogo.startAnimation(scaleAnim);

            ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(
                    ivLogo,
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.05f, 1f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.05f, 1f)
            );
            pulse.setDuration(2600);
            pulse.setRepeatCount(ObjectAnimator.INFINITE);
            pulse.start();
        }
        if (llLoginCard != null) {
            llLoginCard.setAlpha(0f);
            llLoginCard.setTranslationY(40f);
            llLoginCard.animate().alpha(1f).translationY(0f).setDuration(480).start();
        }

        // Toggle Password Visibility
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

        // Handle Login Action -> Hardcoded Admin Check OR SQLite User Check
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Email or Admin username is required");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Password is required");
                return;
            }

            // 1. Hardcoded Admin Credentials Check ("admin" or "admin@gmail.com" + pass "admin")
            if ((email.equalsIgnoreCase("admin") || email.equalsIgnoreCase("admin@gmail.com"))
                    && password.equals("admin")) {
                Toast.makeText(MainActivity.this, "Welcome, Admin! Opening Control Center...", Toast.LENGTH_SHORT).show();
                Intent adminIntent = new Intent(MainActivity.this, AdminActivity.class);
                startActivity(adminIntent);
                finish();
                return;
            }

            // 2. Regular User Check in SQLite
            boolean isValidUser;
            String userName = "User";
            try (DatabaseHelper dbHelper = new DatabaseHelper(MainActivity.this)) {
                isValidUser = dbHelper.checkUser(email, password);
                if (isValidUser) {
                    userName = dbHelper.getUserName(email);
                }
            }

            if (isValidUser) {
                SharedPreferences.Editor editor = prefs.edit();
                if (cbRememberMe.isChecked()) {
                    editor.putBoolean(KEY_REMEMBER_CHECKED, true);
                    editor.putString(KEY_REMEMBER_EMAIL, email);
                } else {
                    editor.remove(KEY_REMEMBER_CHECKED);
                    editor.remove(KEY_REMEMBER_EMAIL);
                }
                editor.apply();

                Toast.makeText(MainActivity.this, "Welcome back, " + userName + "!", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                intent.putExtra("USER_EMAIL", email);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(MainActivity.this, "Invalid Email or Password", Toast.LENGTH_SHORT).show();
            }
        });

        // Navigate to Registration Activity via Java Intent
        tvSignUpLink.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}
