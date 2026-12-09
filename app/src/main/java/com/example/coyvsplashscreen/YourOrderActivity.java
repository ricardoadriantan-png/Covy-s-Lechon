package com.example.coyvsplashscreen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class YourOrderActivity extends AppCompatActivity {

    private int quantity = 1;
    private int unitPrice = 250;
    private TextView tvQuantity, tvTotalPrice, tvItemName, tvItemPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.yourorder);

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        tvItemName = findViewById(R.id.tv_item_name);
        tvItemPrice = findViewById(R.id.tv_item_price);
        tvQuantity = findViewById(R.id.tv_quantity);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        ImageButton btnMinus = findViewById(R.id.btn_minus);
        ImageButton btnPlus = findViewById(R.id.btn_plus);
        ImageView btnDelete = findViewById(R.id.btn_delete);
        Button btnGoToCheckout = findViewById(R.id.btn_go_to_checkout);

        // Retrieve passed item details from Intent if available
        String itemName = getIntent().getStringExtra("item_name");
        String itemPriceStr = getIntent().getStringExtra("item_price"); // e.g. "₱ 250"

        if (itemName != null && !itemName.isEmpty() && tvItemName != null) {
            tvItemName.setText(itemName);
        }

        if (itemPriceStr != null && !itemPriceStr.isEmpty()) {
            if (tvItemPrice != null) {
                tvItemPrice.setText(itemPriceStr);
            }
            try {
                String digits = itemPriceStr.replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) {
                    unitPrice = Integer.parseInt(digits);
                }
            } catch (Exception e) {
                unitPrice = 250;
            }
        }

        updateQuantityAndTotal();

        if (btnMinus != null) {
            btnMinus.setOnClickListener(v -> {
                if (quantity > 1) {
                    quantity--;
                    updateQuantityAndTotal();
                }
            });
        }

        if (btnPlus != null) {
            btnPlus.setOnClickListener(v -> {
                quantity++;
                updateQuantityAndTotal();
            });
        }

        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> {
                Toast.makeText(this, "Item removed from order", Toast.LENGTH_SHORT).show();
                finish();
            });
        }

        if (btnGoToCheckout != null) {
            btnGoToCheckout.setOnClickListener(v -> showCheckoutConfirmationDialog());
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void updateQuantityAndTotal() {
        if (tvQuantity != null) {
            tvQuantity.setText(String.valueOf(quantity));
        }
        if (tvTotalPrice != null) {
            int total = quantity * unitPrice;
            tvTotalPrice.setText("₱ " + total);
        }
    }

    private void showCheckoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Order Checkout")
                .setMessage("Are you ready to place your order and proceed with checkout?")
                .setPositiveButton("Place Order", (dialog, which) -> {
                    String itemName = tvItemName != null ? tvItemName.getText().toString() : "Lechon Manok (Whole)";
                    String totalPrice = tvTotalPrice != null ? tvTotalPrice.getText().toString() : ("₱ " + (quantity * unitPrice));

                    Intent intent = new Intent(YourOrderActivity.this, OrderSuccessActivity.class);
                    intent.putExtra("item_name", itemName);
                    intent.putExtra("quantity", quantity);
                    intent.putExtra("total_price", totalPrice);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
