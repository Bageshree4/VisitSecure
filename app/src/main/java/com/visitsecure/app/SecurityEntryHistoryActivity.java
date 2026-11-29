package com.visitsecure.app;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class SecurityEntryHistoryActivity extends AppCompatActivity {

    TextView tvSecurityHistoryTotal;
    LinearLayout llSecurityHistoryRecords;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_entry_history);

        userId = getIntent().getIntExtra("user_id", 0);

        tvSecurityHistoryTotal =
                findViewById(R.id.tvSecurityHistoryTotal);

        llSecurityHistoryRecords =
                findViewById(R.id.llSecurityHistoryRecords);

        findViewById(R.id.tvSecurityHistoryBack)
                .setOnClickListener(v -> finish());

        if (userId <= 0) {
            Toast.makeText(this,
                    "Security account not found.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadEntryHistory();
    }

    private void loadEntryHistory() {

        tvSecurityHistoryTotal.setText("Loading records...");
        llSecurityHistoryRecords.removeAllViews();

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.SECURITY_ENTRY_HISTORY_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (!response.optBoolean("success")) {
                                showMessage(response.optString(
                                        "message",
                                        "Unable to load history."));
                                tvSecurityHistoryTotal.setText(
                                        "Unable to load records");
                                return;
                            }

                            JSONArray records =
                                    response.optJSONArray("records");

                            if (records == null) {
                                records = new JSONArray();
                            }

                            int total = response.optInt(
                                    "total", records.length());

                            tvSecurityHistoryTotal.setText(
                                    "Total Records: " + total);

                            if (records.length() == 0) {
                                addEmptyMessage();
                                return;
                            }

                            for (int i = 0; i < records.length(); i++) {
                                JSONObject record =
                                        records.optJSONObject(i);

                                if (record != null) {
                                    addHistoryCard(record);
                                }
                            }
                        }

                        @Override
                        public void onError(String error) {
                            tvSecurityHistoryTotal.setText(
                                    "Unable to load records");
                            showMessage("History error: " + error);
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Unable to request entry history.");
        }
    }

    private void addHistoryCard(JSONObject record) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 16, 18, 16);
        card.setBackgroundColor(0xFFFFFFFF);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        cardParams.setMargins(0, 0, 0, 14);
        card.setLayoutParams(cardParams);

        String visitorName =
                record.optString("visitor_name", "Unknown Visitor");

        String organization =
                record.optString("organization_name", "Not available");

        String host =
                record.optString("host_name", "Not available");

        String purpose =
                record.optString("visit_purpose", "Not specified");

        String visitDate =
                record.optString("visit_date", "Not available");

        String checkIn =
                record.optString("check_in_at", "");

        String checkOut =
                record.optString("check_out_at", "");

        String status =
                record.optString("entry_status", "Unknown");

        addText(card, visitorName, 18, 0xFF173B70, true);

        addText(card, "Visit ID: " +
                        record.optString("visit_id", "-"),
                13, 0xFF64748B, false);

        addText(card, "Organization: " + organization,
                14, 0xFF334155, false);

        addText(card, "Host: " + host,
                14, 0xFF334155, false);

        addText(card, "Purpose: " + purpose,
                14, 0xFF334155, false);

        addText(card, "Visit Date: " + visitDate,
                14, 0xFF334155, false);

        addText(card, "Entry Time: " + displayValue(checkIn),
                14, 0xFF15966A, true);

        addText(card, "Exit Time: " + displayValue(checkOut),
                14, 0xFF2457A6, true);

        addText(card, "Status: " + status,
                14, 0xFF1E293B, true);

        llSecurityHistoryRecords.addView(card);
    }

    private void addText(LinearLayout parent,
                         String value,
                         int size,
                         int color,
                         boolean bold) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);

        if (bold) {
            textView.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD);
        }

        textView.setPadding(0, 5, 0, 5);

        parent.addView(textView);
    }

    private String displayValue(String value) {

        if (value == null || value.trim().isEmpty()
                || value.equals("null")) {
            return "Not recorded";
        }

        return value;
    }

    private void addEmptyMessage() {

        TextView empty = new TextView(this);

        empty.setText("No visitor entry records available.");
        empty.setTextSize(15);
        empty.setTextColor(0xFF64748B);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(20, 45, 20, 45);

        llSecurityHistoryRecords.addView(empty);
    }

    private void showMessage(String message) {
        Toast.makeText(this,
                message,
                Toast.LENGTH_LONG).show();
    }
}