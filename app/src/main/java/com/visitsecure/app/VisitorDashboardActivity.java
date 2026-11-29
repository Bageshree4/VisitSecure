package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class VisitorDashboardActivity extends AppCompatActivity {

    TextView btnNotifications, btnNewVisit, btnMyQrPass;
    TextView btnUpcomingVisits, btnVisitHistory;
    TextView btnProfile, btnLogout;
    TextView tvWelcomeName;

    TextView tvPendingCount, tvApprovedCount, tvCompletedCount;

    LinearLayout llVisitorRecentActivityRecords;
    TextView tvVisitorRecentActivityEmpty;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_dashboard);

        tvWelcomeName = findViewById(R.id.tvWelcomeName);

        userId = getIntent().getIntExtra("user_id", 0);

        String fullName = getIntent().getStringExtra("full_name");

        if (fullName != null && !fullName.isEmpty()) {
            tvWelcomeName.setText("Welcome back, " + fullName + "!");
        }

        btnNotifications = findViewById(R.id.btnNotifications);
        btnNewVisit = findViewById(R.id.btnNewVisit);
        btnMyQrPass = findViewById(R.id.btnMyQrPass);
        btnUpcomingVisits = findViewById(R.id.btnUpcomingVisits);
        btnVisitHistory = findViewById(R.id.btnVisitHistory);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);

        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvApprovedCount = findViewById(R.id.tvApprovedCount);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);

        llVisitorRecentActivityRecords =
                findViewById(R.id.llVisitorRecentActivityRecords);

        tvVisitorRecentActivityEmpty =
                findViewById(R.id.tvVisitorRecentActivityEmpty);

        btnNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(
                    this,
                    VisitorNotificationsActivity.class
            );
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        btnNewVisit.setOnClickListener(v -> {
            if (userId <= 0) {
                showMessage("Please login again.");
                return;
            }

            Intent intent = new Intent(this, NewVisitActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        btnMyQrPass.setOnClickListener(v ->
                showMessage("My QR Pass module is coming next.")
        );

        btnUpcomingVisits.setOnClickListener(v -> {
            Intent intent = new Intent(
                    this,
                    VisitorUpcomingVisitsActivity.class
            );
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        btnVisitHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    this,
                    VisitorVisitHistoryActivity.class
            );
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    this,
                    VisitorProfileActivity.class
            );
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> finish());

        if (userId > 0) {
            loadVisitOverview();
            loadRecentActivity();
        } else {
            showMessage("Visitor account not found. Please login again.");
        }
        btnMyQrPass.setOnClickListener(v -> {
            Intent intent = new Intent(
                    VisitorDashboardActivity.this,
                    VisitorQRPassesActivity.class
            );

            intent.putExtra("user_id", userId);
            startActivity(intent);
        });
    }


    @Override
    protected void onResume() {
        super.onResume();

        if (userId > 0 && tvPendingCount != null) {
            loadVisitOverview();
            loadRecentActivity();
        }
    }

    // Load Visitor Visit Overview
    private void loadVisitOverview() {

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.VISITOR_VISIT_OVERVIEW_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                JSONObject overview =
                                        response.optJSONObject("overview");

                                if (overview != null) {

                                    tvPendingCount.setText(
                                            String.valueOf(
                                                    overview.optInt("pending", 0)
                                            )
                                    );

                                    tvApprovedCount.setText(
                                            String.valueOf(
                                                    overview.optInt("approved", 0)
                                            )
                                    );

                                    tvCompletedCount.setText(
                                            String.valueOf(
                                                    overview.optInt("completed", 0)
                                            )
                                    );
                                }

                            } else {
                                showMessage(
                                        response.optString(
                                                "message",
                                                "Unable to load visit overview."
                                        )
                                );
                            }
                        }

                        @Override
                        public void onError(String error) {
                            showMessage(
                                    "Overview loading failed: " + error
                            );
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Unable to load visit overview.");
        }
    }

    // Load Visitor Recent Activity
    private void loadRecentActivity() {

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.VISITOR_RECENT_ACTIVITY_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (!response.optBoolean("success")) {
                                tvVisitorRecentActivityEmpty.setText(
                                        response.optString(
                                                "message",
                                                "Unable to load recent activity."
                                        )
                                );
                                return;
                            }

                            JSONArray activities =
                                    response.optJSONArray("activities");

                            llVisitorRecentActivityRecords.removeAllViews();

                            if (activities == null || activities.length() == 0) {
                                tvVisitorRecentActivityEmpty.setText(
                                        "No recent activity found."
                                );

                                llVisitorRecentActivityRecords.addView(
                                        tvVisitorRecentActivityEmpty
                                );
                                return;
                            }

                            for (int i = 0; i < activities.length(); i++) {

                                JSONObject activity =
                                        activities.optJSONObject(i);

                                if (activity == null) continue;

                                String title =
                                        activity.optString("title", "Activity");

                                String message =
                                        activity.optString("message", "");

                                String date =
                                        activity.optString("activity_date", "");

                                TextView activityCard = new TextView(
                                        VisitorDashboardActivity.this
                                );

                                activityCard.setText(
                                        title + "\n" +
                                                message + "\n" +
                                                date
                                );

                                activityCard.setTextColor(
                                        Color.parseColor("#12346A")
                                );

                                activityCard.setTextSize(14);
                                activityCard.setPadding(20, 18, 20, 18);

                                activityCard.setBackgroundColor(
                                        Color.parseColor("#E5EEFF")
                                );

                                LinearLayout.LayoutParams params =
                                        new LinearLayout.LayoutParams(
                                                LinearLayout.LayoutParams.MATCH_PARENT,
                                                LinearLayout.LayoutParams.WRAP_CONTENT
                                        );

                                params.setMargins(0, 0, 0, 12);

                                activityCard.setLayoutParams(params);

                                llVisitorRecentActivityRecords.addView(
                                        activityCard
                                );
                            }
                        }

                        @Override
                        public void onError(String error) {
                            tvVisitorRecentActivityEmpty.setText(
                                    "Unable to load recent activity."
                            );
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Unable to load recent activity.");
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