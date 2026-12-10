package com.example.coyvsplashscreen;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

public class DashBoardActivity extends AppCompatActivity {

    private TextView tvQueueNumber;
    private TextView tvNowServing;
    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        // Request POST_NOTIFICATIONS runtime permission on Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }

        tvQueueNumber = findViewById(R.id.tv_queue_number);
        tvNowServing = findViewById(R.id.tv_now_serving);
        tvWelcome = findViewById(R.id.tv_welcome);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String savedFirstName = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("first_name", "");

        if (savedFirstName.isEmpty()) {
            String userName = getSharedPreferences("CovyPrefs", MODE_PRIVATE).getString("user_name", "");
            if (userName.isEmpty() && currentUser != null && currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) {
                userName = currentUser.getDisplayName();
            }
            if (!userName.isEmpty()) {
                int spaceIndex = userName.indexOf(' ');
                if (spaceIndex > 0) {
                    savedFirstName = userName.substring(0, spaceIndex);
                } else {
                    savedFirstName = userName;
                }
            }
        }

        if (savedFirstName.isEmpty() && currentUser != null && currentUser.getEmail() != null) {
            String email = currentUser.getEmail();
            int atIndex = email.indexOf('@');
            if (atIndex > 0) {
                savedFirstName = email.substring(0, atIndex);
            }
        }

        if (savedFirstName.isEmpty()) {
            savedFirstName = "CUSTOMER";
        }

        if (tvWelcome != null) {
            tvWelcome.setText("WELCOME, " + savedFirstName.toUpperCase() + "!");
        }

        ImageButton btnSettings = findViewById(R.id.btn_settings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> {
                Intent intent = new Intent(DashBoardActivity.this, SettingsActivity.class);
                startActivity(intent);
            });
        }

        Button btnPlaceOrder = findViewById(R.id.btn_place_order);
        if (btnPlaceOrder != null) {
            btnPlaceOrder.setOnClickListener(v -> showPlaceOrderDialog());
        }

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(DashBoardActivity.this, ProfileActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_menu) {
                    startActivity(new Intent(DashBoardActivity.this, MenuActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_track) {
                    startActivity(new Intent(DashBoardActivity.this, TrackOrderActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.nav_home) {
                    return true;
                }
                return true;
            });
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        updateQueueDisplay();
    }

    private void showPlaceOrderDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Place New Order")
                .setMessage("Would you like to place a new order and generate a queue number?")
                .setPositiveButton("Confirm Order", (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences("CovyPrefs", MODE_PRIVATE);
                    int qNum = prefs.getInt("latest_queue_number", 0);
                    if (qNum == 0) {
                        qNum = prefs.getInt("queue_counter", 1);
                        if (qNum > 30) qNum = 1;
                        prefs.edit()
                                .putInt("queue_counter", qNum + 1)
                                .putInt("latest_queue_number", qNum)
                                .putBoolean("has_active_order", true)
                                .apply();
                    }
                    updateQueueDisplay();
                    Toast.makeText(DashBoardActivity.this,
                            "Order Placed! Your Queue Number is #" + String.format(Locale.US, "%02d", qNum),
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateQueueDisplay() {
        SharedPreferences prefs = getSharedPreferences("CovyPrefs", MODE_PRIVATE);
        boolean hasOrder = prefs.getBoolean("has_active_order", false);
        CardView cvQueue = findViewById(R.id.cv_queue);
        Button btnPlaceOrder = findViewById(R.id.btn_place_order);

        if (hasOrder) {
            int currentQueue = prefs.getInt("latest_queue_number", 1);
            String queueStr = String.format(Locale.US, "#%02d", currentQueue);

            if (tvQueueNumber != null) {
                tvQueueNumber.setText(queueStr);
            }
            if (tvNowServing != null) {
                int prevQueue = Math.max(1, currentQueue - 3);
                int ahead = Math.max(0, currentQueue - prevQueue);
                tvNowServing.setText(String.format(Locale.US, "Now Serving: #%02d (%d ahead of you)", prevQueue, ahead));
            }
            if (cvQueue != null) {
                cvQueue.setClickable(true);
                cvQueue.setOnClickListener(v -> {
                    Intent intent = new Intent(DashBoardActivity.this, OrderSuccessActivity.class);
                    intent.putExtra("item_name", "Lechon Manok (Whole)");
                    intent.putExtra("quantity", 1);
                    intent.putExtra("total_price", "₱ 250");
                    startActivity(intent);
                });
            }
            if (btnPlaceOrder != null) {
                btnPlaceOrder.setVisibility(android.view.View.VISIBLE);
                btnPlaceOrder.setOnClickListener(v -> showPlaceOrderDialog());
            }
        } else {
            if (tvQueueNumber != null) {
                tvQueueNumber.setText("");
            }
            if (tvNowServing != null) {
                tvNowServing.setText("No active orders");
            }
            if (cvQueue != null) {
                cvQueue.setOnClickListener(null);
                cvQueue.setClickable(false);
            }
            if (btnPlaceOrder != null) {
                btnPlaceOrder.setVisibility(android.view.View.GONE);
                btnPlaceOrder.setOnClickListener(null);
            }
        }
    }
}
