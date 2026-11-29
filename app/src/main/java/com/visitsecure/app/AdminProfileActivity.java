package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AdminProfileActivity extends AppCompatActivity {

    TextView tvProfileBack;
    TextView tvProfileName;
    TextView tvProfileRole;
    TextView tvProfileFullName;
    TextView tvProfileEmail;
    TextView tvProfileMobile;

    Button btnAdminLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        // CONNECT XML
        tvProfileBack = findViewById(R.id.tvProfileBack);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileRole = findViewById(R.id.tvProfileRole);
        tvProfileFullName = findViewById(R.id.tvProfileFullName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileMobile = findViewById(R.id.tvProfileMobile);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);

        // GET ADMIN DETAILS
        Intent intent = getIntent();

        String fullName =
                intent.getStringExtra("full_name");

        String email =
                intent.getStringExtra("email");

        String mobile =
                intent.getStringExtra("mobile");

        String role =
                intent.getStringExtra("role");

        if (fullName == null || fullName.trim().isEmpty()) {
            fullName = "Administrator";
        }

        if (email == null || email.trim().isEmpty()) {
            email = "Not available";
        }

        if (mobile == null || mobile.trim().isEmpty()) {
            mobile = "Not available";
        }

        if (role == null || role.trim().isEmpty()) {
            role = "admin";
        }

        // DISPLAY ADMIN DETAILS
        tvProfileName.setText(fullName);
        tvProfileFullName.setText(fullName);
        tvProfileEmail.setText(email);
        tvProfileMobile.setText(mobile);
        tvProfileRole.setText(role.equalsIgnoreCase("admin")
                ? "Administrator"
                : role);

        // BACK BUTTON
        tvProfileBack.setOnClickListener(v -> finish());

        // LOGOUT
        btnAdminLogout.setOnClickListener(v -> {

            Intent logoutIntent = new Intent(
                    AdminProfileActivity.this,
                    WelcomeActivity.class
            );

            logoutIntent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(logoutIntent);
            finish();
        });
    }
}