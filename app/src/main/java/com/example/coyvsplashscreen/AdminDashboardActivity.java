package com.example.coyvsplashscreen;

import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class AdminDashboardActivity extends AppCompatActivity {

    private int adminQueueNum = 1;
    private TextView tvAdminNowServing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);

        FrameLayout btnExit = findViewById(R.id.btn_exit_admin);
        if (btnExit != null) {
            btnExit.setOnClickListener(v -> finish());
        }

        tvAdminNowServing = findViewById(R.id.tv_admin_now_serving);
        Button btnAdvance = findViewById(R.id.btn_advance_queue);
        Button btnReady = findViewById(R.id.btn_status_ready);
        Button btnComplete = findViewById(R.id.btn_status_complete);

        if (btnAdvance != null) {
            btnAdvance.setOnClickListener(v -> {
                adminQueueNum++;
                if (adminQueueNum > 30) adminQueueNum = 1;
                updateAdminQueueDisplay();
                Toast.makeText(this, "Queue advanced to #" + String.format(Locale.US, "%02d", adminQueueNum), Toast.LENGTH_SHORT).show();
            });
        }

        if (btnReady != null) {
            btnReady.setOnClickListener(v -> Toast.makeText(this, "Order marked as Ready", Toast.LENGTH_SHORT).show());
        }

        if (btnComplete != null) {
            btnComplete.setOnClickListener(v -> Toast.makeText(this, "Order completed", Toast.LENGTH_SHORT).show());
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        updateAdminQueueDisplay();
    }

    private void updateAdminQueueDisplay() {
        if (tvAdminNowServing != null) {
            tvAdminNowServing.setText(String.format(Locale.US, "Now Serving: #%02d", adminQueueNum));
        }
    }
}
