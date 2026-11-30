package com.example.coyvsplashscreen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class PrivacySecurityActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.privandsec);

        FrameLayout btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        findViewById(R.id.card_change_password).setOnClickListener(v ->
            Toast.makeText(this, "Change Password clicked", Toast.LENGTH_SHORT).show());

        findViewById(R.id.card_data_privacy).setOnClickListener(v ->
            Toast.makeText(this, "Manage Data Privacy clicked", Toast.LENGTH_SHORT).show());

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(PrivacySecurityActivity.this, DashBoardActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_menu) {
                    startActivity(new Intent(PrivacySecurityActivity.this, MenuActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_track) {
                    startActivity(new Intent(PrivacySecurityActivity.this, TrackOrderActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(PrivacySecurityActivity.this, ProfileActivity.class));
                    finish();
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
}
