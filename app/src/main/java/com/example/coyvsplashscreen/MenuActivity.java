package com.example.coyvsplashscreen;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.menu);

        Button btnAddWhole = findViewById(R.id.btn_add_whole);
        Button btnAddHalf = findViewById(R.id.btn_add_half);
        Button btnAddPaa = findViewById(R.id.btn_add_paa);
        Button btnAddWings = findViewById(R.id.btn_add_wings);
        Button btnAddInasal = findViewById(R.id.btn_add_inasal);
        android.widget.ImageButton btnCart = findViewById(R.id.btn_cart);

        if (btnCart != null) {
            btnCart.setOnClickListener(v -> {
                Intent intent = new Intent(MenuActivity.this, YourOrderActivity.class);
                startActivity(intent);
            });
        }

        if (btnAddWhole != null) {
            btnAddWhole.setOnClickListener(v -> showAddedToOrderDialog("Lechon Manok (Whole)", "₱ 250"));
        }
        if (btnAddHalf != null) {
            btnAddHalf.setOnClickListener(v -> showAddedToOrderDialog("Lechon Manok (Half)", "₱ 130"));
        }
        if (btnAddPaa != null) {
            btnAddPaa.setOnClickListener(v -> showAddedToOrderDialog("Lechon Manok (Paa)", "₱ 40"));
        }
        if (btnAddWings != null) {
            btnAddWings.setOnClickListener(v -> showAddedToOrderDialog("Wings", "₱ 60"));
        }
        if (btnAddInasal != null) {
            btnAddInasal.setOnClickListener(v -> showAddedToOrderDialog("Chicken Inasal", "₱ 60"));
        }

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    Intent intent = new Intent(MenuActivity.this, DashBoardActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    Intent intent = new Intent(MenuActivity.this, ProfileActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_track) {
                    Intent intent = new Intent(MenuActivity.this, TrackOrderActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_menu) {
                    return true;
                }
                return true;
            });
            bottomNavigation.setSelectedItemId(R.id.nav_menu);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void showAddedToOrderDialog(String itemName, String itemPrice) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.add, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvName = dialogView.findViewById(R.id.tv_dialog_item_name);
        TextView tvPrice = dialogView.findViewById(R.id.tv_dialog_item_price);
        Button btnViewCart = dialogView.findViewById(R.id.btn_view_cart);
        Button btnContinue = dialogView.findViewById(R.id.btn_continue_shopping);

        if (tvName != null) {
            tvName.setText(itemName);
        }
        if (tvPrice != null) {
            tvPrice.setText(itemPrice + " x 1");
        }

        int priceVal = 250;
        try {
            String digits = itemPrice.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                priceVal = Integer.parseInt(digits);
            }
        } catch (Exception e) {
            // fallback
        }
        CartManager.addItem(itemName, priceVal, 1);

        if (btnViewCart != null) {
            btnViewCart.setOnClickListener(v -> {
                dialog.dismiss();
                Intent intent = new Intent(MenuActivity.this, YourOrderActivity.class);
                startActivity(intent);
            });
        }

        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }
}
