package com.example.coyvsplashscreen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class TrackOrderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.trackorder);

        EditText etOrderId = findViewById(R.id.et_order_id_input);
        Button btnTrackOrder = findViewById(R.id.btn_track_order);

        if (btnTrackOrder != null) {
            btnTrackOrder.setOnClickListener(v -> {
                String orderId = etOrderId != null ? etOrderId.getText().toString().trim() : "";
                if (orderId.isEmpty()) {
                    Toast.makeText(this, "Please enter an Order ID", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Tracking order " + orderId, Toast.LENGTH_SHORT).show();
                }
            });
        }

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    Intent intent = new Intent(TrackOrderActivity.this, DashBoardActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_menu) {
                    Intent intent = new Intent(TrackOrderActivity.this, MenuActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_track) {
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    Intent intent = new Intent(TrackOrderActivity.this, ProfileActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                }
                return true;
            });
            bottomNavigation.setSelectedItemId(R.id.nav_track);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
