package com.example.coyvsplashscreen;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;

public class AdminDashboardActivity extends AppCompatActivity {

    private int adminQueueNum = 1;
    private TextView tvAdminNowServing, tvAdminTotalOrders;
    private TextView tvOrderTitle, tvOrderStatus, tvOrderDetails, tvOrderTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);

        FrameLayout btnExit = findViewById(R.id.btn_exit_admin);
        if (btnExit != null) {
            btnExit.setOnClickListener(v -> showExitConfirmationDialog());
        }

        findViewById(R.id.card_open_analytics).setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AdminAnalyticsActivity.class));
        });

        tvAdminNowServing = findViewById(R.id.tv_admin_now_serving);
        tvAdminTotalOrders = findViewById(R.id.tv_admin_total_orders);
        tvOrderTitle = findViewById(R.id.tv_admin_order_title);
        tvOrderStatus = findViewById(R.id.tv_admin_order_status);
        tvOrderDetails = findViewById(R.id.tv_admin_order_details);
        tvOrderTotal = findViewById(R.id.tv_admin_order_total);

        ImageButton btnMinusMax = findViewById(R.id.btn_minus_max);
        ImageButton btnPlusMax = findViewById(R.id.btn_plus_max);
        TextView tvMaxQueueDisplay = findViewById(R.id.tv_max_queue_display);

        Button btnAdvance = findViewById(R.id.btn_advance_queue);
        Button btnReady = findViewById(R.id.btn_status_ready);
        Button btnComplete = findViewById(R.id.btn_status_complete);

        SharedPreferences prefs = getSharedPreferences("CovyPrefs", MODE_PRIVATE);
        adminQueueNum = prefs.getInt("latest_queue_number", 1);
        int maxLimit = prefs.getInt("max_queue_limit", 30);

        if (tvMaxQueueDisplay != null) {
            tvMaxQueueDisplay.setText(String.valueOf(maxLimit));
        }

        if (btnMinusMax != null) {
            btnMinusMax.setOnClickListener(v -> {
                int limit = prefs.getInt("max_queue_limit", 30);
                if (limit > 1) {
                    limit--;
                    prefs.edit().putInt("max_queue_limit", limit).apply();
                    if (tvMaxQueueDisplay != null) {
                        tvMaxQueueDisplay.setText(String.valueOf(limit));
                    }
                    Toast.makeText(this, "Max queue limit decreased to " + limit, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Queue limit cannot be less than 1", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnPlusMax != null) {
            btnPlusMax.setOnClickListener(v -> {
                int limit = prefs.getInt("max_queue_limit", 30);
                if (limit < 40) {
                    limit++;
                    prefs.edit().putInt("max_queue_limit", limit).apply();
                    if (tvMaxQueueDisplay != null) {
                        tvMaxQueueDisplay.setText(String.valueOf(limit));
                    }
                    Toast.makeText(this, "Max queue limit increased to " + limit, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Maximum queue limit cannot exceed 40!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnAdvance != null) {
            btnAdvance.setOnClickListener(v -> {
                int limit = prefs.getInt("max_queue_limit", 30);
                adminQueueNum++;
                if (adminQueueNum > limit) adminQueueNum = 1;
                prefs.edit().putInt("latest_queue_number", adminQueueNum).apply();
                updateAdminDisplay();
                Toast.makeText(this, "Now Serving advanced to #" + String.format(Locale.US, "%02d", adminQueueNum), Toast.LENGTH_SHORT).show();
            });
        }

        if (btnReady != null) {
            btnReady.setOnClickListener(v -> {
                prefs.edit().putString("active_order_status", "Ready for Pickup").apply();
                updateAdminDisplay();
                Toast.makeText(this, "Order marked as Ready for Pickup", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnComplete != null) {
            btnComplete.setOnClickListener(v -> {
                prefs.edit()
                        .putBoolean("has_active_order", false)
                        .putString("active_order_status", "Completed")
                        .apply();
                updateAdminDisplay();
                Toast.makeText(this, "Order completed and removed from active list", Toast.LENGTH_SHORT).show();
            });
        }

        BottomNavigationView adminBottomNav = findViewById(R.id.admin_bottom_navigation);
        if (adminBottomNav != null) {
            adminBottomNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.admin_nav_analytics) {
                    startActivity(new Intent(AdminDashboardActivity.this, AdminAnalyticsActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.admin_nav_home) {
                    return true;
                }
                return true;
            });
            adminBottomNav.setSelectedItemId(R.id.admin_nav_home);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitConfirmationDialog();
            }
        });

        updateAdminDisplay();
    }

    private void showExitConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Exit Admin Dashboard")
                .setMessage("Are you sure you want to exit the admin dashboard?")
                .setPositiveButton("Exit", (dialog, which) -> finish())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateAdminDisplay() {
        SharedPreferences prefs = getSharedPreferences("CovyPrefs", MODE_PRIVATE);
        boolean hasOrder = prefs.getBoolean("has_active_order", false);

        if (tvAdminNowServing != null) {
            tvAdminNowServing.setText(String.format(Locale.US, "Now Serving: #%02d", adminQueueNum));
        }

        if (tvAdminTotalOrders != null) {
            tvAdminTotalOrders.setText(hasOrder ? "Active Orders: 1" : "Active Orders: 0");
        }

        if (hasOrder) {
            String customer = prefs.getString("active_order_customer", "Valued Customer");
            String item = prefs.getString("active_order_item", "Lechon Manok (Whole)");
            int qty = prefs.getInt("active_order_qty", 1);
            String total = prefs.getString("active_order_total", "₱ 250");
            String status = prefs.getString("active_order_status", "Preparing");
            int qNum = prefs.getInt("latest_queue_number", 1);

            if (tvOrderTitle != null) {
                tvOrderTitle.setText(String.format(Locale.US, "Queue #%02d - %s", qNum, customer));
            }
            if (tvOrderStatus != null) {
                tvOrderStatus.setText(status);
            }
            if (tvOrderDetails != null) {
                tvOrderDetails.setText(String.format(Locale.US, "Item: %s x %d", item, qty));
            }
            if (tvOrderTotal != null) {
                tvOrderTotal.setText("Total: " + total);
            }
        } else {
            if (tvOrderTitle != null) {
                tvOrderTitle.setText("No active customer orders");
            }
            if (tvOrderStatus != null) {
                tvOrderStatus.setText("None");
            }
            if (tvOrderDetails != null) {
                tvOrderDetails.setText("Item: None");
            }
            if (tvOrderTotal != null) {
                tvOrderTotal.setText("Total: ₱ 0");
            }
        }
    }
}
