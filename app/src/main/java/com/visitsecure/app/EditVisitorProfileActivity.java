package com.visitsecure.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class EditVisitorProfileActivity extends AppCompatActivity {

    EditText etName, etEmail, etMobile;
    Button btnSave;
    TextView tvBack;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_visitor_profile);

        tvBack = findViewById(R.id.tvEditVisitorBack);
        etName = findViewById(R.id.etEditVisitorName);
        etEmail = findViewById(R.id.etEditVisitorEmail);
        etMobile = findViewById(R.id.etEditVisitorMobile);
        btnSave = findViewById(R.id.btnSaveVisitorProfile);

        userId = getIntent().getIntExtra("user_id", 0);

        tvBack.setOnClickListener(v -> finish());

        if (userId <= 0) {
            showMessage("Visitor account not found. Please login again.");
            finish();
            return;
        }

        loadVisitorDetails();

        btnSave.setOnClickListener(v -> updateVisitorProfile());
    }

    private void loadVisitorDetails() {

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

                                if (visitor != null) {
                                    etName.setText(
                                            visitor.optString("full_name", "")
                                    );
                                    etEmail.setText(
                                            visitor.optString("email", "")
                                    );
                                    etMobile.setText(
                                            visitor.optString("mobile", "")
                                    );
                                }

                            } else {
                                showMessage(response.optString(
                                        "message", "Unable to load profile."
                                ));
                            }
                        }

                        @Override
                        public void onError(String error) {
                            showMessage(error);
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Unable to load visitor details.");
        }
    }

    private void updateVisitorProfile() {

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Enter your full name");
            etName.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (!mobile.matches("[0-9]{10}")) {
            etMobile.setError("Enter a valid 10-digit mobile number");
            etMobile.requestFocus();
            return;
        }

        btnSave.setEnabled(false);

        try {
            JSONObject request = new JSONObject();

            request.put("user_id", userId);
            request.put("full_name", name);
            request.put("email", email);
            request.put("mobile", mobile);

            ApiClient.postJson(
                    ApiConfig.UPDATE_VISITOR_PROFILE_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            btnSave.setEnabled(true);

                            if (response.optBoolean("success")) {
                                Toast.makeText(
                                        EditVisitorProfileActivity.this,
                                        response.optString("message"),
                                        Toast.LENGTH_LONG
                                ).show();

                                finish();

                            } else {
                                showMessage(response.optString(
                                        "message", "Profile update failed."
                                ));
                            }
                        }

                        @Override
                        public void onError(String error) {
                            btnSave.setEnabled(true);
                            showMessage(error);
                        }
                    }
            );

        } catch (Exception e) {
            btnSave.setEnabled(true);
            showMessage("Unable to update profile.");
        }
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}