package com.example.coyvsplashscreen;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etFirstName, etLastName, etPhoneNumber, etHomeAddress;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);

        prefs = getSharedPreferences("CovyPrefs", MODE_PRIVATE);

        FrameLayout btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        etFirstName = findViewById(R.id.et_first_name);
        etLastName = findViewById(R.id.et_last_name);
        etPhoneNumber = findViewById(R.id.et_phone_number);
        etHomeAddress = findViewById(R.id.et_home_address);
        Button btnSaveProfile = findViewById(R.id.btn_save_profile);

        // Load existing values
        String savedFirstName = prefs.getString("first_name", "");
        String savedLastName = prefs.getString("last_name", "");
        String savedPhone = prefs.getString("user_phone", "");
        String savedAddress = prefs.getString("user_address", "");

        if (savedFirstName.isEmpty() && savedLastName.isEmpty()) {
            String fullName = prefs.getString("user_name", "");
            if (!fullName.isEmpty()) {
                String[] parts = fullName.split(" ", 2);
                savedFirstName = parts[0];
                if (parts.length > 1) {
                    savedLastName = parts[1];
                }
            }
        }

        etFirstName.setText(savedFirstName);
        etLastName.setText(savedLastName);
        etPhoneNumber.setText(savedPhone);
        etHomeAddress.setText(savedAddress);

        btnSaveProfile.setOnClickListener(v -> {
            String firstName = etFirstName.getText().toString().trim();
            String lastName = etLastName.getText().toString().trim();
            String phone = etPhoneNumber.getText().toString().trim();
            String address = etHomeAddress.getText().toString().trim();

            if (firstName.isEmpty() && lastName.isEmpty()) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }

            String fullName = (firstName + " " + lastName).trim();

            prefs.edit()
                    .putString("first_name", firstName)
                    .putString("last_name", lastName)
                    .putString("user_name", fullName)
                    .putString("user_phone", phone)
                    .putString("user_address", address)
                    .apply();

            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
