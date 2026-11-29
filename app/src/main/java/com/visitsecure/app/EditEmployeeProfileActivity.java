package com.visitsecure.app;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class EditEmployeeProfileActivity extends AppCompatActivity {

    private EditText etEmployeeName;
    private EditText etEmployeeEmail;
    private EditText etEmployeeMobile;
    private Button btnSaveProfile;
    private TextView tvBack;

    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_employee_profile);

        etEmployeeName = findViewById(R.id.etEditEmployeeName);
        etEmployeeEmail = findViewById(R.id.etEditEmployeeEmail);
        etEmployeeMobile = findViewById(R.id.etEditEmployeeMobile);
        btnSaveProfile = findViewById(R.id.btnSaveEmployeeProfile);
        tvBack = findViewById(R.id.tvEditProfileBack);

        userId = getIntent().getIntExtra("user_id", -1);

        if (userId <= 0) {
            Toast.makeText(this,
                    "Employee information not found.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvBack.setOnClickListener(v -> finish());

        btnSaveProfile.setOnClickListener(v -> saveProfile());

        loadEmployeeDetails();
    }

    private void loadEmployeeDetails() {

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.EMPLOYEE_DASHBOARD_URL,
                    request,
                    new ApiClient.ApiCallback() {
                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                JSONObject employee =
                                        response.optJSONObject("employee");

                                if (employee != null) {
                                    etEmployeeName.setText(
                                            employee.optString("employee_name", "")
                                    );

                                    etEmployeeEmail.setText(
                                            employee.optString("email", "")
                                    );

                                    etEmployeeMobile.setText(
                                            employee.optString("mobile", "")
                                    );
                                }

                            } else {
                                Toast.makeText(
                                        EditEmployeeProfileActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to load profile."
                                        ),
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(
                                    EditEmployeeProfileActivity.this,
                                    error,
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to load employee details.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void saveProfile() {

        String name = etEmployeeName.getText().toString().trim();
        String email = etEmployeeEmail.getText().toString().trim();
        String mobile = etEmployeeMobile.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etEmployeeName.setError("Enter your name");
            etEmployeeName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email) ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmployeeEmail.setError("Enter a valid email address");
            etEmployeeEmail.requestFocus();
            return;
        }

        if (!mobile.matches("^[0-9]{10}$")) {
            etEmployeeMobile.setError("Enter a valid 10-digit mobile number");
            etEmployeeMobile.requestFocus();
            return;
        }

        btnSaveProfile.setEnabled(false);

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);
            request.put("employee_name", name);
            request.put("email", email);
            request.put("mobile", mobile);

            ApiClient.postJson(
                    ApiConfig.UPDATE_EMPLOYEE_PROFILE_URL,
                    request,
                    new ApiClient.ApiCallback() {
                        @Override
                        public void onSuccess(JSONObject response) {

                            btnSaveProfile.setEnabled(true);

                            if (response.optBoolean("success")) {

                                Toast.makeText(
                                        EditEmployeeProfileActivity.this,
                                        response.optString(
                                                "message",
                                                "Profile updated successfully."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();

                                finish();

                            } else {
                                Toast.makeText(
                                        EditEmployeeProfileActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to update profile."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            btnSaveProfile.setEnabled(true);

                            Toast.makeText(
                                    EditEmployeeProfileActivity.this,
                                    error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            btnSaveProfile.setEnabled(true);

            Toast.makeText(this,
                    "Something went wrong.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}