package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class SecurityDashboardActivity extends AppCompatActivity {

    TextView tvSecurityWelcome;
    TextView tvSecurityTotalVisitors;
    TextView tvSecurityInsideVisitors;

    LinearLayout cardSecurityScanQR;
    LinearLayout cardSecurityEntryHistory;
    Button btnSecurityLogout;

    int userId;
    String fullName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_dashboard);

        userId = getIntent().getIntExtra("user_id", 0);
        fullName = getIntent().getStringExtra("full_name");

        tvSecurityWelcome = findViewById(R.id.tvSecurityWelcome);
        tvSecurityTotalVisitors = findViewById(R.id.tvSecurityTotalVisitors);
        tvSecurityInsideVisitors = findViewById(R.id.tvSecurityInsideVisitors);

        cardSecurityScanQR = findViewById(R.id.cardSecurityScanQR);
        cardSecurityEntryHistory = findViewById(R.id.cardSecurityEntryHistory);
        btnSecurityLogout = findViewById(R.id.btnSecurityLogout);

        if (userId <= 0) {
            Toast.makeText(this,
                    "Security account not found. Please login again.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        tvSecurityWelcome.setText("Welcome, " +
                (fullName == null ? "Security Staff" : fullName));

        loadSecurityDashboard();

        cardSecurityScanQR.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SecurityDashboardActivity.this,
                    SecurityQRScannerActivity.class
            );
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });


        cardSecurityEntryHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SecurityDashboardActivity.this,
                    SecurityEntryHistoryActivity.class
            );

            intent.putExtra("user_id", userId);

            startActivity(intent);
        });

        btnSecurityLogout.setOnClickListener(v -> logoutSecurity());
    }

    private void loadSecurityDashboard() {

        tvSecurityTotalVisitors.setText("...");
        tvSecurityInsideVisitors.setText("...");

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.SECURITY_DASHBOARD_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                int totalVisitors =
                                        response.optInt("total_visitors", 0);

                                int insideVisitors =
                                        response.optInt("inside_visitors", 0);

                                tvSecurityTotalVisitors.setText(
                                        String.valueOf(totalVisitors));

                                tvSecurityInsideVisitors.setText(
                                        String.valueOf(insideVisitors));

                            } else {
                                Toast.makeText(
                                        SecurityDashboardActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to load dashboard."),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(
                                    SecurityDashboardActivity.this,
                                    "Dashboard error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to load dashboard.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (userId > 0
                && tvSecurityTotalVisitors != null
                && tvSecurityInsideVisitors != null) {
            loadSecurityDashboard();
        }
    }

    private void logoutSecurity() {

        Intent intent = new Intent(
                SecurityDashboardActivity.this,
                WelcomeActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}