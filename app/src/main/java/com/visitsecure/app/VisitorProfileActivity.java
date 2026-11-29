package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class VisitorProfileActivity extends AppCompatActivity {

    TextView tvName, tvEmail, tvMobile, tvStatus, tvBack;
    Button btnEditProfile;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_profile);

        tvBack = findViewById(R.id.tvVisitorProfileBack);
        tvName = findViewById(R.id.tvVisitorProfileName);
        tvEmail = findViewById(R.id.tvVisitorProfileEmail);
        tvMobile = findViewById(R.id.tvVisitorProfileMobile);
        tvStatus = findViewById(R.id.tvVisitorProfileStatus);
        btnEditProfile = findViewById(R.id.btnEditVisitorProfile);

        userId = getIntent().getIntExtra("user_id", 0);

        tvBack.setOnClickListener(v -> finish());

        btnEditProfile.setOnClickListener(v -> {

            Intent intent = new Intent(
                    VisitorProfileActivity.this,
                    EditVisitorProfileActivity.class
            );

            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        if (userId <= 0) {
            showError("Visitor account not found. Please login again.");
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (userId > 0) {
            loadVisitorProfile();
        }
    }

    private void loadVisitorProfile() {

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.VISITOR_PROFILE_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                JSONObject visitor =
                                        response.optJSONObject("visitor");

                                if (visitor == null) {
                                    showError("Visitor details not received.");
                                    return;
                                }

                                tvName.setText(
                                        visitor.optString("full_name", "Not available")
                                );

                                tvEmail.setText(
                                        visitor.optString("email", "Not available")
                                );

                                tvMobile.setText(
                                        visitor.optString("mobile", "Not available")
                                );

                                String status = visitor.optString(
                                        "account_status", "Unknown"
                                );

                                if (!status.isEmpty()) {
                                    status = status.substring(0, 1).toUpperCase()
                                            + status.substring(1);
                                }

                                tvStatus.setText(status);

                            } else {
                                showError(response.optString(
                                        "message",
                                        "Unable to load profile."
                                ));
                            }
                        }

                        @Override
                        public void onError(String error) {
                            showError("Profile loading failed: " + error);
                        }
                    }
            );

        } catch (Exception e) {
            showError("Unable to load visitor profile.");
        }
    }

    private void showError(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}