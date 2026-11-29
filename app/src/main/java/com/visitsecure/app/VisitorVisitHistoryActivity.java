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

public class VisitorVisitHistoryActivity extends AppCompatActivity {

    TextView tvBack, tvTotal;
    LinearLayout llRecords;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_visit_history);

        tvBack = findViewById(R.id.tvVisitorHistoryBack);
        tvTotal = findViewById(R.id.tvVisitorHistoryTotal);
        llRecords = findViewById(R.id.llVisitorHistoryRecords);

        userId = getIntent().getIntExtra("user_id", 0);

        tvBack.setOnClickListener(v -> finish());

        if (userId <= 0) {
            showMessage("Visitor account not found. Please login again.");
            finish();
            return;
        }

        loadVisitHistory();
    }

    private void loadVisitHistory() {
        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.VISITOR_VISIT_HISTORY_URL,
                    request,
                    new ApiClient.ApiCallback() {
                        @Override
                        public void onSuccess(JSONObject response) {
                            if (response.optBoolean("success")) {
                                tvTotal.setText(
                                        String.valueOf(response.optInt("total", 0))
                                );

                                JSONArray visits =
                                        response.optJSONArray("visits");

                                llRecords.removeAllViews();

                                if (visits == null || visits.length() == 0) {
                                    showEmptyMessage();
                                    return;
                                }

                                for (int i = 0; i < visits.length(); i++) {
                                    JSONObject visit = visits.optJSONObject(i);

                                    if (visit != null) {
                                        addVisitCard(visit);
                                    }
                                }

                            } else {
                                showMessage(response.optString(
                                        "message",
                                        "Unable to load visit history."
                                ));
                            }
                        }

                        @Override
                        public void onError(String error) {
                            showMessage("Loading failed: " + error);
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Unable to load visit history.");
        }
    }

    private void addVisitCard(JSONObject visit) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);
        card.setBackgroundColor(0xFFFFFFFF);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = 16;
        card.setLayoutParams(params);

        addText(card, "Visit ID: #" +
                visit.optInt("visit_id"), 17, 0xFF1E293B, true);

        addText(card, "Organization: " +
                visit.optString("organization_name"), 14, 0xFF475569, false);

        addText(card, "Host: " +
                visit.optString("host_name"), 14, 0xFF475569, false);

        addText(card, "Purpose: " +
                visit.optString("visit_purpose"), 14, 0xFF475569, false);

        addText(card, "Date: " +
                visit.optString("visit_date"), 14, 0xFF475569, false);

        addText(card, "Time: " +
                visit.optString("visit_time"), 14, 0xFF475569, false);

        String status = visit.optString("status", "pending");

        addText(card, "Status: " + status.toUpperCase(),
                14, getStatusColor(status), true);

        if (!visit.isNull("check_in_at")) {
            addText(card, "Entry: " + visit.optString("check_in_at"),
                    13, 0xFF64748B, false);
        }

        if (!visit.isNull("check_out_at")) {
            addText(card, "Exit: " + visit.optString("check_out_at"),
                    13, 0xFF64748B, false);
        }

        llRecords.addView(card);
    }

    private void addText(
            LinearLayout parent,
            String value,
            int size,
            int color,
            boolean bold
    ) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        if (bold) {
            text.setTypeface(null, android.graphics.Typeface.BOLD);
        }

        text.setPadding(0, 5, 0, 5);
        parent.addView(text);
    }

    private int getStatusColor(String status) {
        switch (status.toLowerCase()) {
            case "approved":
                return 0xFF15803D;
            case "rejected":
                return 0xFFDC2626;
            case "completed":
                return 0xFF2563EB;
            default:
                return 0xFFD97706;
        }
    }

    private void showEmptyMessage() {
        TextView empty = new TextView(this);
        empty.setText("No visit records found.");
        empty.setTextSize(15);
        empty.setTextColor(0xFF64748B);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(15, 35, 15, 35);

        llRecords.addView(empty);
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}