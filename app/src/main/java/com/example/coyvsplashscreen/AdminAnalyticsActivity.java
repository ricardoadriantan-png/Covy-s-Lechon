package com.example.coyvsplashscreen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class AdminAnalyticsActivity extends AppCompatActivity {

    private TextView tvPeriodTitle, tvTotalOrders, tvTotalRevenue;
    private TextView tvMostPopular, tvLeastPopular;
    private TextView tvWhole, tvHalf, tvPaa, tvWings, tvInasal;
    private Button btnDay, btnWeek, btn1m, btn3m, btn6m, btn1y;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_analytics);

        FrameLayout btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        tvPeriodTitle = findViewById(R.id.tv_analytics_period_title);
        tvTotalOrders = findViewById(R.id.tv_total_orders_count);
        tvTotalRevenue = findViewById(R.id.tv_total_revenue);
        tvMostPopular = findViewById(R.id.tv_most_popular);
        tvLeastPopular = findViewById(R.id.tv_least_popular);

        tvWhole = findViewById(R.id.tv_breakdown_whole);
        tvHalf = findViewById(R.id.tv_breakdown_half);
        tvPaa = findViewById(R.id.tv_breakdown_paa);
        tvWings = findViewById(R.id.tv_breakdown_wings);
        tvInasal = findViewById(R.id.tv_breakdown_inasal);

        btnDay = findViewById(R.id.btn_filter_day);
        btnWeek = findViewById(R.id.btn_filter_week);
        btn1m = findViewById(R.id.btn_filter_1m);
        btn3m = findViewById(R.id.btn_filter_3m);
        btn6m = findViewById(R.id.btn_filter_6m);
        btn1y = findViewById(R.id.btn_filter_1y);

        setupFilterButtons();
        fetchAnalyticsForPeriod("TODAY", 24 * 60 * 60 * 1000L, btnDay);

        BottomNavigationView adminBottomNav = findViewById(R.id.admin_bottom_navigation);
        if (adminBottomNav != null) {
            adminBottomNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.admin_nav_home) {
                    startActivity(new Intent(AdminAnalyticsActivity.this, AdminDashboardActivity.class));
                    finish();
                    return true;
                } else if (itemId == R.id.admin_nav_analytics) {
                    return true;
                }
                return true;
            });
            adminBottomNav.setSelectedItemId(R.id.admin_nav_analytics);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupFilterButtons() {
        if (btnDay != null) btnDay.setOnClickListener(v -> {
            highlightButton(btnDay);
            fetchAnalyticsForPeriod("TODAY", 24 * 60 * 60 * 1000L, btnDay);
        });
        if (btnWeek != null) btnWeek.setOnClickListener(v -> {
            highlightButton(btnWeek);
            fetchAnalyticsForPeriod("THIS WEEK", 7 * 24 * 60 * 60 * 1000L, btnWeek);
        });
        if (btn1m != null) btn1m.setOnClickListener(v -> {
            highlightButton(btn1m);
            fetchAnalyticsForPeriod("PAST 1 MONTH", 30L * 24 * 60 * 60 * 1000L, btn1m);
        });
        if (btn3m != null) btn3m.setOnClickListener(v -> {
            highlightButton(btn3m);
            fetchAnalyticsForPeriod("PAST 3 MONTHS", 90L * 24 * 60 * 60 * 1000L, btn3m);
        });
        if (btn6m != null) btn6m.setOnClickListener(v -> {
            highlightButton(btn6m);
            fetchAnalyticsForPeriod("PAST 6 MONTHS", 180L * 24 * 60 * 60 * 1000L, btn6m);
        });
        if (btn1y != null) btn1y.setOnClickListener(v -> {
            highlightButton(btn1y);
            fetchAnalyticsForPeriod("PAST 1 YEAR", 365L * 24 * 60 * 60 * 1000L, btn1y);
        });
    }

    private void fetchAnalyticsForPeriod(String periodName, long durationMillis, Button selectedButton) {
        highlightButton(selectedButton);
        long thresholdTime = System.currentTimeMillis() - durationMillis;

        FirebaseFirestore.getInstance().collection("orders")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalCount = 0;
                    int wCount = 0, hCount = 0, pCount = 0, wiCount = 0, iCount = 0;
                    int totalRev = 0;

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Timestamp ts = doc.getTimestamp("timestamp");
                        if (ts != null) {
                            if (ts.toDate().getTime() < thresholdTime) {
                                continue;
                            }
                        }

                        totalCount++;
                        String item = doc.getString("itemName");
                        Long qtyL = doc.getLong("quantity");
                        int q = qtyL != null ? qtyL.intValue() : 1;

                        if (item != null) {
                            String lower = item.toLowerCase();
                            if (lower.contains("whole")) {
                                wCount += q;
                                totalRev += q * 250;
                            } else if (lower.contains("half")) {
                                hCount += q;
                                totalRev += q * 130;
                            } else if (lower.contains("paa")) {
                                pCount += q;
                                totalRev += q * 40;
                            } else if (lower.contains("wings")) {
                                wiCount += q;
                                totalRev += q * 60;
                            } else if (lower.contains("inasal")) {
                                iCount += q;
                                totalRev += q * 60;
                            } else {
                                totalRev += q * 250;
                            }
                        }
                    }

                    loadAnalyticsData(periodName, totalCount, totalRev, wCount, hCount, pCount, wiCount, iCount);
                })
                .addOnFailureListener(e -> loadAnalyticsData(periodName, 0, 0, 0, 0, 0, 0, 0));
    }

    private void highlightButton(Button selected) {
        Button[] buttons = {btnDay, btnWeek, btn1m, btn3m, btn6m, btn1y};
        for (Button b : buttons) {
            if (b != null) {
                b.setBackgroundTintList(getColorStateList(R.color.orange_dark));
                b.setTextColor(getResources().getColor(R.color.orange_dark));
            }
        }
        if (selected != null) {
            selected.setBackgroundTintList(getColorStateList(R.color.orange_primary));
            selected.setTextColor(getResources().getColor(android.R.color.white));
        }
    }

    private void loadAnalyticsData(String period, int orders, int revenue, int whole, int half, int paa, int wings, int inasal) {
        if (tvPeriodTitle != null) {
            tvPeriodTitle.setText("PERFORMANCE SUMMARY (" + period + ")");
        }
        if (tvTotalOrders != null) {
            tvTotalOrders.setText(String.format(Locale.US, "%,d", orders));
        }
        if (tvTotalRevenue != null) {
            tvTotalRevenue.setText("₱ " + String.format(Locale.US, "%,d", revenue));
        }

        if (tvWhole != null) tvWhole.setText(String.format(Locale.US, "%d sold (₱ %,d)", whole, whole * 250));
        if (tvHalf != null) tvHalf.setText(String.format(Locale.US, "%d sold (₱ %,d)", half, half * 130));
        if (tvPaa != null) tvPaa.setText(String.format(Locale.US, "%d sold (₱ %,d)", paa, paa * 40));
        if (tvWings != null) tvWings.setText(String.format(Locale.US, "%d sold (₱ %,d)", wings, wings * 60));
        if (tvInasal != null) tvInasal.setText(String.format(Locale.US, "%d sold (₱ %,d)", inasal, inasal * 60));

        String[] names = {"Lechon Manok (Whole)", "Lechon Manok (Half)", "Lechon Manok (Paa)", "Wings", "Chicken Inasal"};
        int[] counts = {whole, half, paa, wings, inasal};

        int maxIdx = 0, minIdx = 0;
        for (int i = 1; i < counts.length; i++) {
            if (counts[i] > counts[maxIdx]) maxIdx = i;
            if (counts[i] < counts[minIdx]) minIdx = i;
        }

        if (tvMostPopular != null) {
            tvMostPopular.setText(names[maxIdx] + " — " + counts[maxIdx] + " sold");
        }
        if (tvLeastPopular != null) {
            tvLeastPopular.setText(names[minIdx] + " — " + counts[minIdx] + " sold");
        }
    }
}
