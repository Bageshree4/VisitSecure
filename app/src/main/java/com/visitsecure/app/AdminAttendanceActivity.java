package com.visitsecure.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminAttendanceActivity extends AppCompatActivity {

    TextView tvAttendanceBack;
    TextView tvAttendanceTotalEmployees;
    TextView tvAttendancePresent;
    TextView tvAttendanceAbsent;
    TextView tvAttendanceCheckedIn;
    TextView tvAttendanceEmpty;

    LinearLayout llAttendanceList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_attendance);

        tvAttendanceBack = findViewById(R.id.tvAttendanceBack);

        tvAttendanceTotalEmployees =
                findViewById(R.id.tvAttendanceTotalEmployees);

        tvAttendancePresent =
                findViewById(R.id.tvAttendancePresent);

        tvAttendanceAbsent =
                findViewById(R.id.tvAttendanceAbsent);

        tvAttendanceCheckedIn =
                findViewById(R.id.tvAttendanceCheckedIn);

        tvAttendanceEmpty =
                findViewById(R.id.tvAttendanceEmpty);

        llAttendanceList =
                findViewById(R.id.llAttendanceList);

        tvAttendanceBack.setOnClickListener(v -> finish());

        loadAttendance();
    }

    private void loadAttendance() {

        ApiClient.getJson(
                ApiConfig.ADMIN_ATTENDANCE_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        try {

                            if (!response.getBoolean("success")) {
                                Toast.makeText(
                                        AdminAttendanceActivity.this,
                                        "Unable to load attendance",
                                        Toast.LENGTH_SHORT
                                ).show();
                                return;
                            }

                            tvAttendanceTotalEmployees.setText(
                                    response.optString("total_employees", "0")
                            );

                            tvAttendancePresent.setText(
                                    response.optString("present", "0")
                            );

                            tvAttendanceAbsent.setText(
                                    response.optString("absent", "0")
                            );

                            tvAttendanceCheckedIn.setText(
                                    response.optString("checked_in", "0")
                            );

                            JSONArray records =
                                    response.getJSONArray("records");

                            llAttendanceList.removeAllViews();

                            if (records.length() == 0) {
                                tvAttendanceEmpty.setVisibility(TextView.VISIBLE);
                                tvAttendanceEmpty.setText(
                                        "No active employees found."
                                );
                                return;
                            }

                            boolean hasAttendance = false;

                            for (int i = 0; i < records.length(); i++) {

                                JSONObject employee =
                                        records.getJSONObject(i);

                                String name =
                                        employee.optString("employee_name", "Employee");

                                String department =
                                        employee.optString("department", "N/A");

                                String organization =
                                        employee.optString("organization_name", "N/A");

                                String checkIn =
                                        employee.optString("check_in", "");

                                String checkOut =
                                        employee.optString("check_out", "");

                                String status =
                                        employee.optString("attendance_status", "");

                                boolean attendanceExists =
                                        !employee.isNull("attendance_id");

                                if (attendanceExists) {
                                    hasAttendance = true;
                                }

                                if (!attendanceExists) {
                                    status = "Not Marked";
                                }

                                addAttendanceCard(
                                        name,
                                        department,
                                        organization,
                                        checkIn,
                                        checkOut,
                                        status
                                );
                            }

                            tvAttendanceEmpty.setVisibility(TextView.GONE);

                            if (!hasAttendance) {
                                Toast.makeText(
                                        AdminAttendanceActivity.this,
                                        "No attendance has been marked today.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        } catch (Exception e) {

                            Toast.makeText(
                                    AdminAttendanceActivity.this,
                                    "Error reading attendance data",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onError(String error) {

                        Toast.makeText(
                                AdminAttendanceActivity.this,
                                "Attendance connection failed: " + error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void addAttendanceCard(
            String name,
            String department,
            String organization,
            String checkIn,
            String checkOut,
            String status
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(35, 28, 35, 28);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 24);
        card.setLayoutParams(cardParams);

        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextSize(17);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setTextColor(Color.rgb(30, 55, 90));

        TextView tvDetails = new TextView(this);
        tvDetails.setText(
                "Department: " + department +
                        "\nOrganization: " + organization
        );
        tvDetails.setTextSize(13);
        tvDetails.setTextColor(Color.DKGRAY);
        tvDetails.setPadding(0, 10, 0, 10);

        TextView tvTiming = new TextView(this);
        tvTiming.setText(
                "Check In: " + (checkIn.isEmpty() ? "--" : checkIn) +
                        "\nCheck Out: " + (checkOut.isEmpty() ? "--" : checkOut)
        );
        tvTiming.setTextSize(13);
        tvTiming.setTextColor(Color.DKGRAY);

        TextView tvStatus = new TextView(this);
        tvStatus.setText("Status: " + status);
        tvStatus.setTextSize(14);
        tvStatus.setTypeface(null, Typeface.BOLD);
        tvStatus.setTextColor(Color.rgb(30, 100, 170));
        tvStatus.setGravity(Gravity.END);
        tvStatus.setPadding(0, 12, 0, 0);

        card.addView(tvName);
        card.addView(tvDetails);
        card.addView(tvTiming);
        card.addView(tvStatus);

        llAttendanceList.addView(card);
    }
}