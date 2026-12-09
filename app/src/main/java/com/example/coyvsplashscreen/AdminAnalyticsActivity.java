package com.example.coyvsplashscreen;

import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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
        loadAnalyticsData("TODAY", 24, 6000, 142, 85, 64, 18, 92);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupFilterButtons() {
        if (btnDay != null) btnDay.setOnClickListener(v -> {
            highlightButton(btnDay);
            loadAnalyticsData("TODAY", 24, 6000, 142, 85, 64, 18, 92);
        });
        if (btnWeek != null) btnWeek.setOnClickListener(v -> {
            highlightButton(btnWeek);
            loadAnalyticsData("THIS WEEK", 168, 42000, 980, 595, 448, 126, 644);
        });
        if (btn1m != null) btn1m.setOnClickListener(v -> {
            highlightButton(btn1m);
            loadAnalyticsData("PAST 1 MONTH", 720, 180000, 4200, 2550, 1920, 540, 2760);
        });
        if (btn3m != null) btn3m.setOnClickListener(v -> {
            highlightButton(btn3m);
            loadAnalyticsData("PAST 3 MONTHS", 2160, 540000, 12600, 7650, 5760, 1620, 8280);
        });
        if (btn6m != null) btn6m.setOnClickListener(v -> {
            highlightButton(btn6m);
            loadAnalyticsData("PAST 6 MONTHS", 4320, 1080000, 25200, 15300, 11520, 3240, 16560);
        });
        if (btn1y != null) btn1y.setOnClickListener(v -> {
            highlightButton(btn1y);
            loadAnalyticsData("PAST 1 YEAR", 8640, 2160000, 50400, 30600, 23040, 6480, 33120);
        });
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

        if (tvMostPopular != null) {
            tvMostPopular.setText("Lechon Manok (Whole) — " + whole + " sold");
        }
        if (tvLeastPopular != null) {
            tvLeastPopular.setText("Wings — " + wings + " sold");
        }
    }
}
