package com.example.coyvsplashscreen;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;
import java.util.Locale;

public class YourOrderActivity extends AppCompatActivity {

    private LinearLayout cartItemsContainer;
    private TextView tvTotalPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.yourorder);

        ImageView btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        cartItemsContainer = findViewById(R.id.layout_cart_items_container);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        Button btnGoToCheckout = findViewById(R.id.btn_go_to_checkout);

        String singleItemName = getIntent().getStringExtra("item_name");
        String singleItemPriceStr = getIntent().getStringExtra("item_price");
        if (singleItemName != null && !singleItemName.isEmpty() && CartManager.getItems().isEmpty()) {
            int p = 250;
            try {
                if (singleItemPriceStr != null) {
                    p = Integer.parseInt(singleItemPriceStr.replaceAll("[^0-9]", ""));
                }
            } catch (Exception e) {}
            CartManager.addItem(singleItemName, p, 1);
        }

        refreshCartUI();

        if (btnGoToCheckout != null) {
            btnGoToCheckout.setOnClickListener(v -> {
                if (CartManager.getItems().isEmpty()) {
                    Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                showCheckoutConfirmationDialog();
            });
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void refreshCartUI() {
        if (cartItemsContainer == null) return;
        cartItemsContainer.removeAllViews();

        List<CartItem> items = CartManager.getItems();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < items.size(); i++) {
            final int index = i;
            CartItem item = items.get(i);

            View rowView = inflater.inflate(R.layout.item_cart_row, cartItemsContainer, false);
            TextView tvName = rowView.findViewById(R.id.tv_item_name);
            TextView tvPrice = rowView.findViewById(R.id.tv_item_price);
            TextView tvQty = rowView.findViewById(R.id.tv_quantity);
            ImageView btnMinus = rowView.findViewById(R.id.btn_minus);
            ImageView btnPlus = rowView.findViewById(R.id.btn_plus);
            ImageView btnDelete = rowView.findViewById(R.id.btn_delete);

            if (tvName != null) tvName.setText(item.getName());
            if (tvPrice != null) tvPrice.setText(String.format(Locale.US, "₱ %d", item.getPrice()));
            if (tvQty != null) tvQty.setText(String.valueOf(item.getQuantity()));

            if (btnMinus != null) {
                btnMinus.setOnClickListener(v -> {
                    if (item.getQuantity() > 1) {
                        item.setQuantity(item.getQuantity() - 1);
                        refreshCartUI();
                    }
                });
            }

            if (btnPlus != null) {
                btnPlus.setOnClickListener(v -> {
                    item.setQuantity(item.getQuantity() + 1);
                    refreshCartUI();
                });
            }

            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> {
                    CartManager.removeItem(index);
                    refreshCartUI();
                    Toast.makeText(this, "Item removed from cart", Toast.LENGTH_SHORT).show();
                });
            }

            cartItemsContainer.addView(rowView);
        }

        int total = CartManager.getTotalPrice();
        if (tvTotalPrice != null) {
            tvTotalPrice.setText(String.format(Locale.US, "₱ %d", total));
        }
    }

    private void showCheckoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Order Checkout")
                .setMessage("Are you sure you want to place your order with all items in your cart?")
                .setPositiveButton("Place Order", (dialog, which) -> {
                    List<CartItem> items = CartManager.getItems();
                    if (items.isEmpty()) return;

                    StringBuilder summaryName = new StringBuilder();
                    int totalQty = 0;
                    for (CartItem item : items) {
                        if (summaryName.length() > 0) summaryName.append(", ");
                        summaryName.append(item.getName()).append(" (x").append(item.getQuantity()).append(")");
                        totalQty += item.getQuantity();
                    }

                    int totalAmount = CartManager.getTotalPrice();
                    String totalPriceStr = String.format(Locale.US, "₱ %d", totalAmount);

                    CartManager.clear();

                    Intent intent = new Intent(YourOrderActivity.this, OrderSuccessActivity.class);
                    intent.putExtra("item_name", summaryName.toString());
                    intent.putExtra("quantity", totalQty);
                    intent.putExtra("total_price", totalPriceStr);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
