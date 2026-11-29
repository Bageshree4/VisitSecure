package com.visitsecure.app;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EmployeeAttendanceActivity extends AppCompatActivity {

    TextView tvStatus, tvCheckIn, tvCheckOut;
    LinearLayout llHistory;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_attendance);

        tvStatus = findViewById(R.id.tvMyAttendanceStatus);
        tvCheckIn = findViewById(R.id.tvMyAttendanceCheckIn);
        tvCheckOut = findViewById(R.id.tvMyAttendanceCheckOut);
        llHistory = findViewById(R.id.llMyAttendanceHistory);

        userId = getIntent().getIntExtra("user_id", 0);

        findViewById(R.id.tvAttendanceBack)
                .setOnClickListener(v -> finish());

        if (userId > 0) {
            loadTodayAttendance();
            loadAttendanceHistory();
        } else {
            Toast.makeText(this,
                    "Employee login information missing",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadTodayAttendance() {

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

                                JSONObject attendance =
                                        response.optJSONObject("attendance");

                                if (attendance != null) {

                                    String status = attendance.optString(
                                            "attendance_status", "Present");

                                    String checkIn = attendance.optString(
                                            "check_in", "");

                                    String checkOut = attendance.optString(
                                            "check_out", "");

                                    tvStatus.setText("Status: " + status);

                                    tvCheckIn.setText(
                                            "Check In: " + displayTime(checkIn));

                                    tvCheckOut.setText(
                                            "Check Out: " + displayTime(checkOut));

                                } else {
                                    tvStatus.setText("Attendance not marked");
                                    tvCheckIn.setText("Check In: --:--");
                                    tvCheckOut.setText("Check Out: --:--");
                                }

                            } else {
                                Toast.makeText(
                                        EmployeeAttendanceActivity.this,
                                        response.optString("message"),
                                        Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(
                                    EmployeeAttendanceActivity.this,
                                    error,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
            );

        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to load today's attendance",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadAttendanceHistory() {

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.EMPLOYEE_ATTENDANCE_HISTORY_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                JSONArray records =
                                        response.optJSONArray("records");

                                llHistory.removeAllViews();

                                if (records == null || records.length() == 0) {
                                    addHistoryMessage(
                                            "No attendance records found."
                                    );
                                    return;
                                }

                                for (int i = 0; i < records.length(); i++) {

                                    JSONObject record =
                                            records.optJSONObject(i);

                                    if (record == null) continue;

                                    String date = record.optString(
                                            "attendance_date", "--");

                                    String checkIn = record.optString(
                                            "check_in", "");

                                    String checkOut = record.optString(
                                            "check_out", "");

                                    String status = record.optString(
                                            "attendance_status", "Present");

                                    String workingHours =
                                            calculateWorkingHours(
                                                    checkIn, checkOut);

                                    addAttendanceCard(
                                            date,
                                            checkIn,
                                            checkOut,
                                            status,
                                            workingHours
                                    );
                                }

                            } else {
                                addHistoryMessage(
                                        response.optString(
                                                "message",
                                                "Unable to load history."
                                        )
                                );
                            }
                        }

                        @Override
                        public void onError(String error) {
                            addHistoryMessage(
                                    "History connection error: " + error
                            );
                        }
                    }
            );

        } catch (Exception e) {
            addHistoryMessage("Unable to load attendance history.");
        }
    }

    private String calculateWorkingHours(
            String checkIn, String checkOut) {

        if (checkIn == null || checkOut == null
                || checkIn.isEmpty() || checkOut.isEmpty()
                || checkIn.equals("null") || checkOut.equals("null")) {
            return "In Progress";
        }

        try {
            SimpleDateFormat format =
                    new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

            Date start = format.parse(normalizeTime(checkIn));
            Date end = format.parse(normalizeTime(checkOut));

            if (start == null || end == null) {
                return "Not Available";
            }

            long difference = end.getTime() - start.getTime();

            // Handle an overnight shift.
            if (difference < 0) {
                difference += 24 * 60 * 60 * 1000;
            }

            long totalMinutes = difference / (60 * 1000);
            long hours = totalMinutes / 60;
            long minutes = totalMinutes % 60;

            return hours + " hours " + minutes + " minutes";

        } catch (Exception e) {
            return "Not Available";
        }
    }

    private String normalizeTime(String time) {
        // MySQL TIME may arrive as HH:mm or HH:mm:ss.
        if (time.length() == 5) {
            return time + ":00";
        }
        return time;
    }

    private void addAttendanceCard(
            String date,
            String checkIn,
            String checkOut,
            String status,
            String workingHours) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 18, 20, 18);
        card.setBackgroundColor(0xFFFFFFFF);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = 16;
        card.setLayoutParams(params);

        addText(card, "Date: " + date,
                17, 0xFF183B66, true);

        addText(card, "Check In: " + displayTime(checkIn),
                14, 0xFF334155, false);

        addText(card, "Check Out: " + displayTime(checkOut),
                14, 0xFF334155, false);

        addText(card, "Working Hours: " + workingHours,
                15, 0xFF166534, true);

        addText(card, "Status: " + status,
                14, 0xFF244A82, true);

        llHistory.addView(card);
    }

    private String displayTime(String time) {
        if (time == null || time.isEmpty() || time.equals("null")) {
            return "--:--";
        }
        return time;
    }

    private void addText(
            LinearLayout parent,
            String value,
            int size,
            int color,
            boolean bold) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        if (bold) {
            text.setTypeface(null, android.graphics.Typeface.BOLD);
        }

        text.setPadding(0, 6, 0, 6);
        parent.addView(text);
    }

    private void addHistoryMessage(String message) {

        TextView item = new TextView(this);
        item.setText(message);
        item.setTextColor(0xFF334155);
        item.setTextSize(15);
        item.setPadding(16, 20, 16, 20);
        item.setBackgroundColor(0xFFFFFFFF);

        llHistory.removeAllViews();
        llHistory.addView(item);
    }
}