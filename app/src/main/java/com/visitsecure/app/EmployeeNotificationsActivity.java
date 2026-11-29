package com.visitsecure.app;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class EmployeeNotificationsActivity extends AppCompatActivity {

    TextView tvNotificationTotal;
    LinearLayout llEmployeeNotifications;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_notifications);

        tvNotificationTotal =
                findViewById(R.id.tvNotificationTotal);

        llEmployeeNotifications =
                findViewById(R.id.llEmployeeNotifications);

        userId = getIntent().getIntExtra("user_id", 0);

        findViewById(R.id.tvNotificationsBack).setOnClickListener(v ->
                finish()
        );

        if (userId > 0) {
            loadNotifications();
        } else {
            Toast.makeText(
                    this,
                    "Employee information not received.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void loadNotifications() {

        try {

            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.EMPLOYEE_NOTIFICATIONS_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                JSONArray notifications =
                                        response.optJSONArray("notifications");

                                if (notifications == null) {
                                    notifications = new JSONArray();
                                }

                                tvNotificationTotal.setText(
                                        notifications.length() + " notifications"
                                );

                                displayNotifications(notifications);

                            } else {

                                Toast.makeText(
                                        EmployeeNotificationsActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to load notifications."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    EmployeeNotificationsActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to load notifications.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void displayNotifications(JSONArray notifications) {

        llEmployeeNotifications.removeAllViews();

        if (notifications.length() == 0) {

            TextView empty = new TextView(this);

            empty.setText("You're all caught up!\nNo notifications available.");
            empty.setTextColor(0xFF64748B);
            empty.setTextSize(15);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(20, 35, 20, 35);

            llEmployeeNotifications.addView(empty);

            return;
        }

        for (int i = 0; i < notifications.length(); i++) {

            JSONObject item = notifications.optJSONObject(i);

            if (item == null) continue;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(16, 15, 16, 15);
            card.setBackgroundColor(0xFFF3F6FB);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.bottomMargin = 14;
            card.setLayoutParams(cardParams);

            TextView title = new TextView(this);
            title.setText(item.optString("title", "Notification"));
            title.setTextColor(0xFF1E293B);
            title.setTextSize(16);
            title.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView message = new TextView(this);
            message.setText(item.optString("message", ""));
            message.setTextColor(0xFF475569);
            message.setTextSize(14);
            message.setPadding(0, 7, 0, 7);

            TextView date = new TextView(this);
            date.setText(item.optString("created_at", ""));
            date.setTextColor(0xFF64748B);
            date.setTextSize(12);

            card.addView(title);
            card.addView(message);
            card.addView(date);

            llEmployeeNotifications.addView(card);
        }
    }
}