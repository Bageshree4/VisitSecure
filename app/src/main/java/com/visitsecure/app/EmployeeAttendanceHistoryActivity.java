package com.visitsecure.app;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EmployeeAttendanceHistoryActivity extends AppCompatActivity {

    TextView tvHistoryTotal;
    LinearLayout llAttendanceHistoryRecords;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_attendance_history);

        tvHistoryTotal = findViewById(R.id.tvHistoryTotal);
        llAttendanceHistoryRecords =
                findViewById(R.id.llAttendanceHistoryRecords);

        userId = getIntent().getIntExtra("user_id", 0);

        findViewById(R.id.tvHistoryBack)
                .setOnClickListener(v -> finish());

        if (userId > 0) {
            loadAttendanceHistory();
        } else {
            showMessage("Employee login information missing.");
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

                                llAttendanceHistoryRecords.removeAllViews();

                                int total = records == null
                                        ? 0 : records.length();

                                tvHistoryTotal.setText(
                                        String.valueOf(total)
                                );

                                if (total == 0) {
                                    showMessage(
                                            "No attendance records found."
                                    );
                                    return;
                                }

                                for (int i = 0; i < total; i++) {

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
                                                    checkIn, checkOut
                                            );

                                    addAttendanceCard(
                                            date,
                                            checkIn,
                                            checkOut,
                                            status,
                                            workingHours
                                    );
                                }

                            } else {
                                showMessage(
                                        response.optString(
                                                "message",
                                                "Unable to load attendance history."
                                        )
                                );
                            }
                        }

                        @Override
                        public void onError(String error) {
                            showMessage(
                                    "Connection error: " + error
                            );
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Unable to load attendance history.");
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
                    new SimpleDateFormat(
                            "HH:mm:ss",
                            Locale.getDefault()
                    );

            Date start = format.parse(normalizeTime(checkIn));
            Date end = format.parse(normalizeTime(checkOut));

            if (start == null || end == null) {
                return "Not Available";
            }

            long difference = end.getTime() - start.getTime();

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

        if (time.length() == 5) {
            return time + ":00";
        }

        return time;
    }

    private String displayTime(String time) {

        if (time == null || time.isEmpty()
                || time.equals("null")) {
            return "--:--";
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

        llAttendanceHistoryRecords.addView(card);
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
            text.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
            );
        }

        text.setPadding(0, 6, 0, 6);
        parent.addView(text);
    }

    private void showMessage(String message) {

        llAttendanceHistoryRecords.removeAllViews();

        TextView text = new TextView(this);
        text.setText(message);
        text.setTextColor(0xFF334155);
        text.setTextSize(15);
        text.setPadding(16, 20, 16, 20);
        text.setBackgroundColor(0xFFFFFFFF);

        llAttendanceHistoryRecords.addView(text);
    }
}