package com.visitsecure.app;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class VisitorNotificationsActivity extends AppCompatActivity {

    TextView tvVisitorNotificationsBack;
    TextView tvVisitorNotificationTotal;
    LinearLayout llVisitorNotifications;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_notifications);

        tvVisitorNotificationsBack =
                findViewById(R.id.tvVisitorNotificationsBack);

        tvVisitorNotificationTotal =
                findViewById(R.id.tvVisitorNotificationTotal);

        llVisitorNotifications =
                findViewById(R.id.llVisitorNotifications);

        userId = getIntent().getIntExtra("user_id", 0);

        tvVisitorNotificationsBack.setOnClickListener(v -> finish());

        if (userId > 0) {
            loadNotifications();
        } else {
            showMessage("Visitor ID not received. Please login again.");
        }
    }

    private void loadNotifications() {

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.VISITOR_NOTIFICATIONS_URL,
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

                                tvVisitorNotificationTotal.setText(
                                        notifications.length() + " Notifications"
                                );

                                displayNotifications(notifications);

                            } else {
                                showMessage(
                                        response.optString(
                                                "message",
                                                "Unable to load notifications."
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
            showMessage("Unable to load notifications.");
        }
    }

    private void displayNotifications(JSONArray notifications) {

        llVisitorNotifications.removeAllViews();

        if (notifications.length() == 0) {
            TextView empty = new TextView(this);

            empty.setText("No notifications yet.");
            empty.setTextColor(0xFF64748B);
            empty.setTextSize(16);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(20, 50, 20, 50);

            llVisitorNotifications.addView(empty);
            return;
        }

        for (int i = 0; i < notifications.length(); i++) {

            JSONObject item = notifications.optJSONObject(i);

            if (item == null) continue;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(18, 18, 18, 18);
            card.setBackgroundColor(0xFFFFFFFF);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 0, 0, 14);
            card.setLayoutParams(cardParams);

            TextView title = new TextView(this);
            title.setText(item.optString("title", "Notification"));
            title.setTextColor(0xFF1E293B);
            title.setTextSize(17);
            title.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView message = new TextView(this);
            message.setText(item.optString("message", ""));
            message.setTextColor(0xFF475569);
            message.setTextSize(14);
            message.setPadding(0, 10, 0, 10);

            TextView date = new TextView(this);
            date.setText(item.optString("created_at", ""));
            date.setTextColor(0xFF94A3B8);
            date.setTextSize(12);

            card.addView(title);
            card.addView(message);
            card.addView(date);

            llVisitorNotifications.addView(card);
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