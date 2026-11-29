package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class EmployeeProfileActivity extends AppCompatActivity {

    TextView tvEmployeeProfileBack;
    TextView tvProfileEmployeeName;
    TextView tvProfileEmployeeEmail;
    TextView tvProfileEmployeeMobile;
    TextView tvProfileEmployeeId;
    TextView tvProfileOrganization;
    TextView tvProfileDepartment;
    TextView tvProfileDesignation;
    TextView tvProfileAccountStatus;

    Button btnEmployeeLogout;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_profile);

        tvEmployeeProfileBack =
                findViewById(R.id.tvEmployeeProfileBack);

        tvProfileEmployeeName =
                findViewById(R.id.tvProfileEmployeeName);

        tvProfileEmployeeEmail =
                findViewById(R.id.tvProfileEmployeeEmail);

        tvProfileEmployeeMobile =
                findViewById(R.id.tvProfileEmployeeMobile);

        tvProfileEmployeeId =
                findViewById(R.id.tvProfileEmployeeId);

        tvProfileOrganization =
                findViewById(R.id.tvProfileOrganization);

        tvProfileDepartment =
                findViewById(R.id.tvProfileDepartment);

        tvProfileDesignation =
                findViewById(R.id.tvProfileDesignation);

        tvProfileAccountStatus =
                findViewById(R.id.tvProfileAccountStatus);

        btnEmployeeLogout =
                findViewById(R.id.btnEmployeeLogout);
        Button btnEditProfile = findViewById(R.id.btnEditEmployeeProfile);

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    EmployeeProfileActivity.this,
                    EditEmployeeProfileActivity.class
            );
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        userId = getIntent().getIntExtra("user_id", 0);

        tvEmployeeProfileBack.setOnClickListener(v -> finish());

        btnEmployeeLogout.setOnClickListener(v -> logoutEmployee());

        if (userId <= 0) {

        showMessage("Employee ID not received. Please login again.");
        finish();
        }
    }

    private void loadEmployeeProfile() {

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

                                if (employee == null) {
                                    showMessage("Employee details not available.");
                                    return;
                                }

                                tvProfileEmployeeName.setText(
                                        employee.optString(
                                                "employee_name", "Not available"
                                        )
                                );

                                tvProfileEmployeeEmail.setText(
                                        "Email: " + employee.optString(
                                                "email", "Not available"
                                        )
                                );

                                tvProfileEmployeeMobile.setText(
                                        "Mobile: " + employee.optString(
                                                "mobile", "Not available"
                                        )
                                );

                                tvProfileEmployeeId.setText(
                                        "Employee ID: " +
                                                employee.optString(
                                                        "employee_id", "Not available"
                                                )
                                );

                                tvProfileOrganization.setText(
                                        "Organization: " +
                                                employee.optString(
                                                        "organization_name", "Not available"
                                                )
                                );

                                tvProfileDepartment.setText(
                                        "Department: " +
                                                employee.optString(
                                                        "department", "Not available"
                                                )
                                );

                                tvProfileDesignation.setText(
                                        "Designation: " +
                                                employee.optString(
                                                        "designation", "Not available"
                                                )
                                );

                                String status =
                                        employee.optString(
                                                "employee_status", "Unknown"
                                        );

                                String accountStatus =
                                        employee.optString(
                                                "account_status", "Unknown"
                                        );

                                tvProfileAccountStatus.setText(
                                        "Employee Status: " + status +
                                                "\nAccount Status: " + accountStatus
                                );

                            } else {
                                showMessage(
                                        response.optString(
                                                "message",
                                                "Unable to load profile."
                                        )
                                );
                            }
                        }

                        @Override
                        public void onError(String error) {
                            showMessage("Connection error: " + error);
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Unable to load employee profile.");
        }
    }

    private void logoutEmployee() {

        Intent intent = new Intent(
                EmployeeProfileActivity.this,
                WelcomeActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
    @Override
    protected void onResume() {
        super.onResume();

        if (userId > 0) {
            loadEmployeeProfile();
        }
    }
}