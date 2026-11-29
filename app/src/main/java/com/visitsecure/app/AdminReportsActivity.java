package com.visitsecure.app;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminReportsActivity extends AppCompatActivity {

    private TextView tvReportVisitors;
    private TextView tvReportVisits;
    private TextView tvReportPending;
    private TextView tvReportApproved;
    private TextView tvReportRejected;
    private TextView tvReportsBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports);

        initializeViews();

        tvReportsBack.setOnClickListener(v -> finish());

        loadVisitorReports();
        loadVisitReports();
    }

    // INITIALIZE REPORT VIEWS
    private void initializeViews() {

        tvReportsBack = findViewById(R.id.tvReportsBack);

        tvReportVisitors = findViewById(R.id.tvReportVisitors);
        tvReportVisits = findViewById(R.id.tvReportVisits);
        tvReportPending = findViewById(R.id.tvReportPending);
        tvReportApproved = findViewById(R.id.tvReportApproved);
        tvReportRejected = findViewById(R.id.tvReportRejected);
    }

    // LOAD REGISTERED VISITORS
    private void loadVisitorReports() {

        tvReportVisitors.setText("...");

        ApiClient.getJson(
                ApiConfig.ADMIN_VISITORS_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (response.optBoolean("success", false)) {

                            int total = response.optInt("total", 0);

                            tvReportVisitors.setText(
                                    String.valueOf(total)
                            );

                        } else {
                            tvReportVisitors.setText("--");
                        }
                    }

                    @Override
                    public void onError(String error) {
                        tvReportVisitors.setText("--");
                    }
                }
        );
    }

    // LOAD VISIT REQUEST REPORTS
    private void loadVisitReports() {

        tvReportVisits.setText("...");
        tvReportPending.setText("...");
        tvReportApproved.setText("...");
        tvReportRejected.setText("...");

        ApiClient.getJson(
                ApiConfig.ADMIN_VISITS_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (!response.optBoolean("success", false)) {
                            showVisitError();
                            return;
                        }

                        int total = response.optInt("total", 0);

                        int pending = 0;
                        int approved = 0;
                        int rejected = 0;

                        JSONArray visits =
                                response.optJSONArray("visits");

                        if (visits != null) {

                            for (int i = 0; i < visits.length(); i++) {

                                JSONObject visit =
                                        visits.optJSONObject(i);

                                if (visit == null) {
                                    continue;
                                }

                                String status = visit.optString(
                                        "status",
                                        ""
                                ).trim().toLowerCase();

                                switch (status) {

                                    case "pending":
                                        pending++;
                                        break;

                                    case "approved":
                                        approved++;
                                        break;

                                    case "rejected":
                                        rejected++;
                                        break;
                                }
                            }
                        }

                        tvReportVisits.setText(String.valueOf(total));
                        tvReportPending.setText(String.valueOf(pending));
                        tvReportApproved.setText(String.valueOf(approved));
                        tvReportRejected.setText(String.valueOf(rejected));
                    }

                    @Override
                    public void onError(String error) {
                        showVisitError();
                    }
                }
        );
    }

    // SHOW ERROR IF VISIT REPORTS CANNOT LOAD
    private void showVisitError() {

        tvReportVisits.setText("--");
        tvReportPending.setText("--");
        tvReportApproved.setText("--");
        tvReportRejected.setText("--");
    }
}