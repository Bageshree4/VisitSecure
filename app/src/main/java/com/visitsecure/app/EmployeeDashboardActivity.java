package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class EmployeeDashboardActivity extends AppCompatActivity {

    TextView tvEmployeeWelcome;
    TextView tvEmployeeOrganization;
    TextView tvEmployeeId;
    TextView tvEmployeeDepartment;
    TextView tvEmployeeDesignation;
    TextView tvTodayAttendanceStatus;
    TextView tvEmployeeCheckInTime;
    TextView tvEmployeeCheckOutTime;

    Button btnEmployeeAttendanceAction;

    LinearLayout cardEmployeeVisitorRequests;

    int userId;
    boolean hasCheckedIn = false;
    boolean hasCheckedOut = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_dashboard);

        tvEmployeeWelcome = findViewById(R.id.tvEmployeeWelcome);
        tvEmployeeOrganization = findViewById(R.id.tvEmployeeOrganization);
        tvEmployeeId = findViewById(R.id.tvEmployeeId);
        tvEmployeeDepartment = findViewById(R.id.tvEmployeeDepartment);
        tvEmployeeDesignation = findViewById(R.id.tvEmployeeDesignation);

        tvTodayAttendanceStatus =
                findViewById(R.id.tvTodayAttendanceStatus);

        tvEmployeeCheckInTime =
                findViewById(R.id.tvEmployeeCheckInTime);

        tvEmployeeCheckOutTime =
                findViewById(R.id.tvEmployeeCheckOutTime);

        btnEmployeeAttendanceAction =
                findViewById(R.id.btnEmployeeAttendanceAction);

        cardEmployeeVisitorRequests =
                findViewById(R.id.cardEmployeeVisitorRequests);

        userId = getIntent().getIntExtra("user_id", 0);

        // Visitor Requests
        cardEmployeeVisitorRequests.setOnClickListener(v -> {

            Intent intent = new Intent(
                    EmployeeDashboardActivity.this,
                    EmployeeVisitRequestsActivity.class
            );

            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        // My Attendance
        findViewById(R.id.cardEmployeeMyAttendance)
                .setOnClickListener(v -> openAttendanceScreen());

        // Attendance History
        findViewById(R.id.cardEmployeeAttendanceHistory)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            EmployeeDashboardActivity.this,
                            EmployeeAttendanceHistoryActivity.class
                    );

                    intent.putExtra("user_id", userId);
                    startActivity(intent);
                });

        // My Profile
        findViewById(R.id.cardEmployeeProfile)
                .setOnClickListener(v -> openEmployeeProfile());

        // Bottom Navigation - Attendance
        findViewById(R.id.navEmployeeAttendance)
                .setOnClickListener(v -> openAttendanceScreen());

        // Bottom Navigation - Profile
        findViewById(R.id.navEmployeeProfile)
                .setOnClickListener(v -> openEmployeeProfile());

        // Check In / Check Out
        btnEmployeeAttendanceAction.setOnClickListener(v -> {

            if (!hasCheckedIn) {
                markAttendance("check_in");
            } else if (!hasCheckedOut) {
                markAttendance("check_out");
            }
        });

        if (userId > 0) {
            loadEmployeeDashboard();
        } else {
            Toast.makeText(
                    this,
                    "Employee ID not received. Please login again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void openEmployeeProfile() {

        Intent intent = new Intent(
                EmployeeDashboardActivity.this,
                EmployeeProfileActivity.class
        );

        intent.putExtra("user_id", userId);
        startActivity(intent);
    }

    private void openAttendanceScreen() {

        Intent intent = new Intent(
                EmployeeDashboardActivity.this,
                EmployeeAttendanceActivity.class
        );

        intent.putExtra("user_id", userId);
        startActivity(intent);
    }

    private void loadEmployeeDashboard() {

        try {

            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.EMPLOYEE_DASHBOARD_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            try {

                                if (response.getBoolean("success")) {

                                    JSONObject employee =
                                            response.getJSONObject("employee");

                                    String employeeName =
                                            employee.optString(
                                                    "employee_name",
                                                    "Employee"
                                            );

                                    tvEmployeeWelcome.setText(
                                            "Welcome back, " + employeeName + "!"
                                    );

                                    tvEmployeeOrganization.setText(
                                            employee.optString(
                                                    "organization_name",
                                                    "Not available"
                                            )
                                    );

                                    tvEmployeeId.setText(
                                            String.valueOf(
                                                    employee.optInt("employee_id")
                                            )
                                    );

                                    tvEmployeeDepartment.setText(
                                            employee.optString(
                                                    "department",
                                                    "Not available"
                                            )
                                    );

                                    tvEmployeeDesignation.setText(
                                            employee.optString(
                                                    "designation",
                                                    "Not available"
                                            )
                                    );

                                    int canApprove =
                                            employee.optInt(
                                                    "can_approve_visits",
                                                    0
                                            );

                                    cardEmployeeVisitorRequests.setVisibility(
                                            canApprove == 1
                                                    ? View.VISIBLE
                                                    : View.GONE
                                    );

                                    JSONObject attendance =
                                            response.optJSONObject("attendance");

                                    hasCheckedIn = false;
                                    hasCheckedOut = false;

                                    if (attendance != null) {

                                        String checkIn =
                                                attendance.optString(
                                                        "check_in", "");

                                        String checkOut =
                                                attendance.optString(
                                                        "check_out", "");

                                        String status =
                                                attendance.optString(
                                                        "attendance_status",
                                                        "Present"
                                                );

                                        hasCheckedIn =
                                                !checkIn.isEmpty()
                                                        && !checkIn.equals("null");

                                        hasCheckedOut =
                                                !checkOut.isEmpty()
                                                        && !checkOut.equals("null");

                                        tvTodayAttendanceStatus.setText(status);

                                        tvEmployeeCheckInTime.setText(
                                                hasCheckedIn ? checkIn : "--:--"
                                        );

                                        tvEmployeeCheckOutTime.setText(
                                                hasCheckedOut ? checkOut : "--:--"
                                        );

                                    } else {

                                        tvTodayAttendanceStatus.setText(
                                                "Attendance not marked"
                                        );

                                        tvEmployeeCheckInTime.setText("--:--");
                                        tvEmployeeCheckOutTime.setText("--:--");
                                    }

                                    updateAttendanceButton();

                                } else {

                                    Toast.makeText(
                                            EmployeeDashboardActivity.this,
                                            response.optString(
                                                    "message",
                                                    "Unable to load employee details"
                                            ),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }

                            } catch (Exception e) {

                                Toast.makeText(
                                        EmployeeDashboardActivity.this,
                                        "Unable to read dashboard details",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    EmployeeDashboardActivity.this,
                                    error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to load employee dashboard",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void updateAttendanceButton() {

        if (!hasCheckedIn) {

            btnEmployeeAttendanceAction.setText("Check In");
            btnEmployeeAttendanceAction.setEnabled(true);

        } else if (!hasCheckedOut) {

            btnEmployeeAttendanceAction.setText("Check Out");
            btnEmployeeAttendanceAction.setEnabled(true);

        } else {

            btnEmployeeAttendanceAction.setText("Attendance Completed");
            btnEmployeeAttendanceAction.setEnabled(false);
        }
    }

    private void markAttendance(String action) {

        btnEmployeeAttendanceAction.setEnabled(false);

        try {

            JSONObject request = new JSONObject();

            request.put("user_id", userId);
            request.put("action", action);

            ApiClient.postJson(
                    ApiConfig.EMPLOYEE_ATTENDANCE_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                Toast.makeText(
                                        EmployeeDashboardActivity.this,
                                        response.optString("message"),
                                        Toast.LENGTH_LONG
                                ).show();

                                loadEmployeeDashboard();

                            } else {

                                Toast.makeText(
                                        EmployeeDashboardActivity.this,
                                        response.optString(
                                                "message",
                                                "Attendance action failed"
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();

                                btnEmployeeAttendanceAction.setEnabled(true);
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    EmployeeDashboardActivity.this,
                                    "Attendance connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();

                            btnEmployeeAttendanceAction.setEnabled(true);
                        }
                    }
            );

        } catch (Exception e) {

            btnEmployeeAttendanceAction.setEnabled(true);

            Toast.makeText(
                    this,
                    "Unable to process attendance",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}