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

public class HelpSupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.helpandsupport);

        FrameLayout btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        findViewById(R.id.card_faqs).setOnClickListener(v ->
            Toast.makeText(this, "FAQs clicked", Toast.LENGTH_SHORT).show());

        findViewById(R.id.card_contact_support).setOnClickListener(v ->
            Toast.makeText(this, "Contact Support clicked", Toast.LENGTH_SHORT).show());

        findViewById(R.id.card_live_chat).setOnClickListener(v ->
            Toast.makeText(this, "Live Chat clicked", Toast.LENGTH_SHORT).show());

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(HelpSupportActivity.this, DashBoardActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_menu) {
                    startActivity(new Intent(HelpSupportActivity.this, MenuActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_track) {
                    startActivity(new Intent(HelpSupportActivity.this, TrackOrderActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(HelpSupportActivity.this, ProfileActivity.class));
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
