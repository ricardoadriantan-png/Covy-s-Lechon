package com.example.coyvsplashscreen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private TextView tvCustomerName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.profile);

        mAuth = FirebaseAuth.getInstance();
        tvCustomerName = findViewById(R.id.tv_customer_name);

        // Display user's full name (FirstName + LastName) from SharedPreferences, Firebase Auth displayName, or email fallback
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String firstName = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("first_name", "");
        String lastName = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("last_name", "");
        String fullName = "";

        if (!firstName.isEmpty() || !lastName.isEmpty()) {
            fullName = (firstName + " " + lastName).trim();
        }

        if (fullName.isEmpty()) {
            fullName = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("user_name", "");
        }

        if (fullName.isEmpty() && currentUser != null && currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) {
            fullName = currentUser.getDisplayName();
        }

        if (fullName.isEmpty() && currentUser != null && currentUser.getEmail() != null) {
            String email = currentUser.getEmail();
            int atIndex = email.indexOf('@');
            if (atIndex > 0) {
                fullName = email.substring(0, atIndex);
            }
        }

        if (fullName.isEmpty()) {
            fullName = "Walk-in Customer";
        }

        if (tvCustomerName != null) {
            tvCustomerName.setText(fullName);
        }

        Button btnLogout = findViewById(R.id.btn_logout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                mAuth.signOut();
                Toast.makeText(ProfileActivity.this, "Logged Out Successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ProfileActivity.this, SignInActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_profile);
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
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}