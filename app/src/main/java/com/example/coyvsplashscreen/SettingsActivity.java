package com.example.coyvsplashscreen;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.settings);

        FrameLayout btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        findViewById(R.id.card_privacy).setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, PrivacySecurityActivity.class));
        });

        findViewById(R.id.card_help).setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, HelpSupportActivity.class));
        });

        findViewById(R.id.card_contact).setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, CovyContactActivity.class));
        });

        findViewById(R.id.card_about).setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, AboutUsActivity.class));
        });

        findViewById(R.id.card_admin).setOnClickListener(v -> {
            EditText input = new EditText(this);
            input.setHint("Enter Owner Password");
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

            new AlertDialog.Builder(this)
                    .setTitle("Owner / Admin Portal")
                    .setMessage("Please enter the owner/admin password:")
                    .setView(input)
                    .setPositiveButton("Login", (dialog, which) -> {
                        String pass = input.getText().toString().trim();

                        if (pass.equals("CovysLechon123")) {
                            getSharedPreferences("CovyPrefs", MODE_PRIVATE)
                                    .edit()
                                    .putBoolean("is_direct_admin_login", false)
                                    .apply();
                            Toast.makeText(this, "Admin Access Granted", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(SettingsActivity.this, AdminDashboardActivity.class));
                            return;
                        }

                        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                        if (currentUser != null && currentUser.getEmail() != null) {
                            FirebaseFirestore.getInstance().collection("admins").document(currentUser.getEmail()).get()
                                    .addOnSuccessListener(documentSnapshot -> {
                                        String storedPass = documentSnapshot.getString("adminPassword");
                                        if (documentSnapshot.exists() && storedPass != null && storedPass.equals(pass)) {
                                            getSharedPreferences("CovyPrefs", MODE_PRIVATE)
                                                    .edit()
                                                    .putBoolean("is_direct_admin_login", false)
                                                    .apply();
                                            Toast.makeText(this, "Admin Access Granted", Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(SettingsActivity.this, AdminDashboardActivity.class));
                                        } else {
                                            Toast.makeText(this, "Incorrect Admin Password", Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(this, "Admin verification failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        } else {
                            Toast.makeText(this, "Incorrect Admin Password", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_profile);
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(SettingsActivity.this, DashBoardActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_menu) {
                    startActivity(new Intent(SettingsActivity.this, MenuActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_track) {
                    startActivity(new Intent(SettingsActivity.this, TrackOrderActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    finish();
                    return true;
                }
                return true;
            });
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
