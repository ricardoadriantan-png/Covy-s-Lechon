package com.example.coyvsplashscreen;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    private static final int STORAGE_PERMISSION_CODE = 100;
    private FirebaseAuth mAuth;
    private TextView tvCustomerName, tvPhoneNumber, tvEmailAddress, tvHomeAddress;
    private Button btnEditProfile;
    private ImageView ivAvatar;

    private final ActivityResultLauncher<String> mGetContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception e) {
                        // Ignored if not required
                    }
                    getSharedPreferences("CovyPrefs", MODE_PRIVATE)
                            .edit()
                            .putString("profile_image_uri", uri.toString())
                            .apply();

                    if (ivAvatar != null) {
                        ivAvatar.setImageTintList(null);
                        ivAvatar.setImageURI(uri);
                    }
                    Toast.makeText(this, "Profile picture updated successfully!", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.profile);

        mAuth = FirebaseAuth.getInstance();
        tvCustomerName = findViewById(R.id.tv_customer_name);
        tvPhoneNumber = findViewById(R.id.tv_phone_number);
        tvEmailAddress = findViewById(R.id.tv_email_address);
        tvHomeAddress = findViewById(R.id.tv_home_address);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        ivAvatar = findViewById(R.id.iv_avatar);
        View btnCameraAvatar = findViewById(R.id.btn_camera_avatar);

        String savedImageUriStr = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("profile_image_uri", "");
        if (!savedImageUriStr.isEmpty() && ivAvatar != null) {
            try {
                Uri uri = Uri.parse(savedImageUriStr);
                ivAvatar.setImageTintList(null);
                ivAvatar.setImageURI(uri);
            } catch (Exception e) {
                // fallback
            }
        }

        View.OnClickListener pickImageListener = v -> checkAndOpenImagePicker();
        if (ivAvatar != null) {
            ivAvatar.setOnClickListener(pickImageListener);
        }
        if (btnCameraAvatar != null) {
            btnCameraAvatar.setOnClickListener(pickImageListener);
        }

        ImageButton btnSettings = findViewById(R.id.btn_settings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> {
                Toast.makeText(ProfileActivity.this, "Opening Settings...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ProfileActivity.this, SettingsActivity.class);
                startActivity(intent);
            });
        } else {
            Toast.makeText(this, "Settings button not found!", Toast.LENGTH_SHORT).show();
        }

        if (btnEditProfile != null) {
            btnEditProfile.setEnabled(true);
            btnEditProfile.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
                startActivity(intent);
            });
        }

        loadProfileData();

        Button btnLogout = findViewById(R.id.btn_logout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                mAuth.signOut();
                // Clear customer preferences and cart upon logout
                getSharedPreferences("CovyPrefs", MODE_PRIVATE).edit().clear().apply();
                CartManager.clear();
                Toast.makeText(ProfileActivity.this, "Logged Out Successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ProfileActivity.this, SignInActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    Intent intent = new Intent(ProfileActivity.this, DashBoardActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_menu) {
                    Intent intent = new Intent(ProfileActivity.this, MenuActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_track) {
                    Intent intent = new Intent(ProfileActivity.this, TrackOrderActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    return true;
                }
                return true;
            });
            bottomNavigation.setSelectedItemId(R.id.nav_profile);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottom_navigation);

        if (bottomNavigation != null) {
            bottomNavigation.getMenu()
                    .findItem(R.id.nav_profile)
                    .setChecked(true);
        }

        loadProfileData();
    }

    private void loadProfileData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String firstName = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("first_name", "");
        String lastName = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("last_name", "");
        String displayFullName = "";

        if (!firstName.isEmpty() || !lastName.isEmpty()) {
            displayFullName = (firstName + " " + lastName).trim();
        }

        if (displayFullName.isEmpty()) {
            displayFullName = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("user_name", "");
        }

        if (displayFullName.isEmpty() && currentUser != null && currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) {
            displayFullName = currentUser.getDisplayName();
        }

        if (displayFullName.isEmpty() && currentUser != null && currentUser.getEmail() != null) {
            String emailStr = currentUser.getEmail();
            int atIndex = emailStr.indexOf('@');
            if (atIndex > 0) {
                displayFullName = emailStr.substring(0, atIndex);
            }
        }

        if (displayFullName.isEmpty()) {
            displayFullName = "Valued Customer";
        }

        if (tvCustomerName != null) {
            tvCustomerName.setText(displayFullName);
        }

        String phone = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("user_phone", "");
        if (phone.isEmpty()) {
            phone = "Not provided";
        }
        if (tvPhoneNumber != null) {
            tvPhoneNumber.setText(phone);
        }

        String email = currentUser != null && currentUser.getEmail() != null ? currentUser.getEmail() : "Not logged in";
        if (tvEmailAddress != null) {
            tvEmailAddress.setText(email);
        }

        String address = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("user_address", "");
        if (address.isEmpty()) {
            address = "Not provided";
        }
        if (tvHomeAddress != null) {
            tvHomeAddress.setText(address);
        }
    }

    private void checkAndOpenImagePicker() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        STORAGE_PERMISSION_CODE
                );
                return;
            }
        }
        mGetContent.launch("image/*");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                mGetContent.launch("image/*");
            } else {
                Toast.makeText(this, "Permission denied to access device photos", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
