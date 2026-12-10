package com.example.coyvsplashscreen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class TrackOrderActivity extends AppCompatActivity {

    private EditText etOrderId;
    private CardView cvOrderStatusResult;
    private TextView tvResultOrderId, tvResultPickup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.trackorder);

        etOrderId = findViewById(R.id.et_order_id_input);
        Button btnTrackOrder = findViewById(R.id.btn_track_order);
        cvOrderStatusResult = findViewById(R.id.cv_order_status_result);
        tvResultOrderId = findViewById(R.id.tv_result_order_id);
        tvResultPickup = findViewById(R.id.tv_result_pickup);

        if (cvOrderStatusResult != null) {
            cvOrderStatusResult.setVisibility(View.GONE);
        }

        if (btnTrackOrder != null) {
            btnTrackOrder.setOnClickListener(v -> {
                String orderId = etOrderId != null ? etOrderId.getText().toString().trim() : "";
                if (orderId.isEmpty()) {
                    Toast.makeText(this, "Please enter an Order ID or Queue Number", Toast.LENGTH_SHORT).show();
                } else {
                    fetchOrderFromFirestore(orderId);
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

    private void fetchOrderFromFirestore(String queryId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("orders").document(queryId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        displayOrderDetails(documentSnapshot);
                    } else {
                        try {
                            int qNum = Integer.parseInt(queryId.replace("#", "").trim());
                            db.collection("orders").whereEqualTo("queueNumber", qNum).get()
                                    .addOnSuccessListener(querySnapshot -> {
                                        if (!querySnapshot.isEmpty()) {
                                            displayOrderDetails(querySnapshot.getDocuments().get(0));
                                        } else {
                                            Toast.makeText(this, "Order not found with ID: " + queryId, Toast.LENGTH_LONG).show();
                                            if (cvOrderStatusResult != null) cvOrderStatusResult.setVisibility(View.GONE);
                                        }
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(this, "Error querying order: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Order not found with ID: " + queryId, Toast.LENGTH_LONG).show();
                            if (cvOrderStatusResult != null) cvOrderStatusResult.setVisibility(View.GONE);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    try {
                        int qNum = Integer.parseInt(queryId.replace("#", "").trim());
                        db.collection("orders").whereEqualTo("queueNumber", qNum).get()
                                .addOnSuccessListener(querySnapshot -> {
                                    if (!querySnapshot.isEmpty()) {
                                        displayOrderDetails(querySnapshot.getDocuments().get(0));
                                    } else {
                                        Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } catch (NumberFormatException ex) {
                        Toast.makeText(this, "Order not found: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void displayOrderDetails(DocumentSnapshot doc) {
        if (cvOrderStatusResult != null) {
            cvOrderStatusResult.setVisibility(View.VISIBLE);
        }

        Long queueNum = doc.getLong("queueNumber");
        String itemName = doc.getString("itemName");
        Long quantity = doc.getLong("quantity");
        String totalPrice = doc.getString("totalPrice");
        String status = doc.getString("status");
        String customerName = doc.getString("customerName");

        if (queueNum == null) queueNum = 1L;
        if (itemName == null) itemName = "Lechon Manok";
        if (quantity == null) quantity = 1L;
        if (totalPrice == null) totalPrice = "₱ 250";
        if (status == null) status = "Preparing";

        if (tvResultOrderId != null) {
            tvResultOrderId.setText(String.format(Locale.US, "Order #%02d - %s (Qty: %d)", queueNum, itemName, quantity));
        }
        if (tvResultPickup != null) {
            tvResultPickup.setText(String.format(Locale.US, "Customer: %s | Total: %s | Status: %s", customerName != null ? customerName : "Valued Customer", totalPrice, status));
        }

        Toast.makeText(this, "Order retrieved successfully from Firestore!", Toast.LENGTH_SHORT).show();
    }
}
