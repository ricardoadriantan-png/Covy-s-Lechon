package com.example.coyvsplashscreen;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.OutputStream;
import java.util.Locale;

public class OrderSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.ordersuccess);

        TextView tvQueueNumber = findViewById(R.id.tv_queue_number_success);
        TextView tvItemName = findViewById(R.id.tv_success_item_name);
        TextView tvQuantity = findViewById(R.id.tv_success_quantity);
        TextView tvTotal = findViewById(R.id.tv_success_total);
        Button btnTrack = findViewById(R.id.btn_success_track);
        Button btnDownload = findViewById(R.id.btn_success_download);
        Button btnHome = findViewById(R.id.btn_success_home);

        // Generate queue number between #01 and max limit (incrementing and wrapping)
        SharedPreferences prefs = getSharedPreferences("CovyPrefs", MODE_PRIVATE);
        int maxLimit = prefs.getInt("max_queue_limit", 30);
        int queueNum = prefs.getInt("queue_counter", 1);
        if (queueNum > maxLimit) {
            queueNum = 1;
        }
        // Retrieve order info from Intent
        String itemName = getIntent().getStringExtra("item_name");
        int qty = getIntent().getIntExtra("quantity", 1);
        String totalPrice = getIntent().getStringExtra("total_price");

        if (itemName == null || itemName.isEmpty()) itemName = "Lechon Manok (Whole)";
        if (totalPrice == null || totalPrice.isEmpty()) totalPrice = "₱ 250";

        String customerName = prefs.getString("user_name", "Valued Customer");
        if (customerName.isEmpty()) customerName = "Valued Customer";

        prefs.edit()
                .putInt("queue_counter", queueNum + 1)
                .putInt("latest_queue_number", queueNum)
                .putBoolean("has_active_order", true)
                .putString("active_order_customer", customerName)
                .putString("active_order_item", itemName)
                .putInt("active_order_qty", qty)
                .putString("active_order_total", totalPrice)
                .putString("active_order_status", "Preparing")
                .apply();

        // Save order to Cloud Firestore
        try {
            java.util.Map<String, Object> orderData = new java.util.HashMap<>();
            orderData.put("queueNumber", queueNum);
            orderData.put("customerName", customerName);
            orderData.put("itemName", itemName);
            orderData.put("quantity", qty);
            orderData.put("totalPrice", totalPrice);
            orderData.put("status", "Preparing");
            orderData.put("timestamp", com.google.firebase.Timestamp.now());

            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("orders")
                    .add(orderData);
        } catch (Exception e) {
            // Ignored
        }

        if (tvQueueNumber != null) {
            tvQueueNumber.setText(String.format(Locale.US, "#%02d", queueNum));
        }

        if (itemName != null && !itemName.isEmpty() && tvItemName != null) {
            tvItemName.setText(itemName);
        }
        if (tvQuantity != null) {
            tvQuantity.setText(String.valueOf(qty));
        }
        if (totalPrice != null && !totalPrice.isEmpty() && tvTotal != null) {
            tvTotal.setText(totalPrice);
        }

        if (btnTrack != null) {
            btnTrack.setOnClickListener(v -> {
                Intent intent = new Intent(OrderSuccessActivity.this, TrackOrderActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (btnDownload != null) {
            btnDownload.setOnClickListener(v -> downloadOrderReceipt());
        }

        if (btnHome != null) {
            btnHome.setOnClickListener(v -> {
                Intent intent = new Intent(OrderSuccessActivity.this, DashBoardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void downloadOrderReceipt() {
        CardView cardSuccess = findViewById(R.id.card_success);
        if (cardSuccess == null) return;

        if (cardSuccess.getWidth() <= 0 || cardSuccess.getHeight() <= 0) {
            Toast.makeText(this, "Please wait for the layout to load", Toast.LENGTH_SHORT).show();
            return;
        }

        Bitmap bitmap = Bitmap.createBitmap(cardSuccess.getWidth(), cardSuccess.getHeight(), Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);
        cardSuccess.draw(canvas);

        new Thread(() -> {
            try {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, "CovyLechon_Order_" + System.currentTimeMillis() + ".png");
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/CovyLechon");
                    values.put(MediaStore.Images.Media.IS_PENDING, 1);
                }

                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    OutputStream out = getContentResolver().openOutputStream(uri);
                    if (out != null) {
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                        out.close();
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        values.clear();
                        values.put(MediaStore.Images.Media.IS_PENDING, 0);
                        getContentResolver().update(uri, values, null, null);
                    }
                    runOnUiThread(() -> Toast.makeText(OrderSuccessActivity.this, "Order receipt saved to Downloads/CovyLechon!", Toast.LENGTH_LONG).show());
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(OrderSuccessActivity.this, "Failed to download receipt: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
