package com.visitsecure.app;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class EmployeeVisitRequestsActivity extends AppCompatActivity {

    TextView tvPendingRequestsCount;
    LinearLayout llEmployeeVisitRequests;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_visit_requests);

        tvPendingRequestsCount =
                findViewById(R.id.tvPendingRequestsCount);

        llEmployeeVisitRequests =
                findViewById(R.id.llEmployeeVisitRequests);

        userId = getIntent().getIntExtra("user_id", 0);

        findViewById(R.id.tvVisitRequestsBack).setOnClickListener(v ->
                finish()
        );

        if (userId > 0) {
            loadVisitRequests();
        } else {
            Toast.makeText(
                    this,
                    "Employee information not received. Please login again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void loadVisitRequests() {

        try {

            JSONObject request = new JSONObject();
            request.put("user_id", userId);

            ApiClient.postJson(
                    ApiConfig.EMPLOYEE_VISIT_REQUESTS_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                JSONArray requests =
                                        response.optJSONArray("requests");

                                if (requests == null) {
                                    requests = new JSONArray();
                                }

                                tvPendingRequestsCount.setText(
                                        "Pending Requests: " +
                                                requests.length()
                                );

                                displayRequests(requests);

                            } else {

                                Toast.makeText(
                                        EmployeeVisitRequestsActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to load requests."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    EmployeeVisitRequestsActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to load visitor requests.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void displayRequests(JSONArray requests) {

        llEmployeeVisitRequests.removeAllViews();

        if (requests.length() == 0) {

            TextView empty = new TextView(this);

            empty.setText(
                    "No pending visitor requests.\nYou're all caught up!"
            );

            empty.setTextColor(0xFF64748B);
            empty.setTextSize(15);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(20, 35, 20, 35);

            llEmployeeVisitRequests.addView(empty);

            return;
        }

        for (int i = 0; i < requests.length(); i++) {

            JSONObject item = requests.optJSONObject(i);

            if (item == null) continue;

            final int visitId = item.optInt("visit_id");

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(16, 16, 16, 16);
            card.setBackgroundColor(0xFFF3F6FB);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.bottomMargin = 16;
            card.setLayoutParams(cardParams);

            TextView visitorName = createText(
                    "Visitor: " +
                            item.optString("visitor_name", "Unknown"),
                    17,
                    0xFF1E293B,
                    true
            );

            TextView mobile = createText(
                    "Mobile: " +
                            item.optString("visitor_mobile", "Not available"),
                    14,
                    0xFF475569,
                    false
            );

            TextView organization = createText(
                    "Organization: " +
                            item.optString("organization_name", ""),
                    14,
                    0xFF475569,
                    false
            );

            TextView purpose = createText(
                    "Purpose: " +
                            item.optString("visit_purpose", ""),
                    14,
                    0xFF475569,
                    false
            );

            TextView date = createText(
                    "Visit Date: " +
                            item.optString("visit_date", ""),
                    14,
                    0xFF475569,
                    false
            );

            TextView time = createText(
                    "Visit Time: " +
                            item.optString("visit_time", ""),
                    14,
                    0xFF475569,
                    false
            );

            TextView status = createText(
                    "Status: Pending",
                    13,
                    0xFFD97706,
                    true
            );

            LinearLayout buttons = new LinearLayout(this);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setGravity(Gravity.CENTER_VERTICAL);
            buttons.setPadding(0, 12, 0, 0);

            Button approveButton = new Button(this);
            approveButton.setText("Approve");
            approveButton.setTextColor(0xFFFFFFFF);
            approveButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            0xFF16A34A
                    )
            );

            Button rejectButton = new Button(this);
            rejectButton.setText("Reject");
            rejectButton.setTextColor(0xFFFFFFFF);
            rejectButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            0xFFDC2626
                    )
            );

            LinearLayout.LayoutParams buttonParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    );

            buttonParams.setMargins(4, 0, 4, 0);

            buttons.addView(approveButton, buttonParams);
            buttons.addView(rejectButton, buttonParams);

            approveButton.setOnClickListener(v ->
                    updateVisitStatus(
                            visitId,
                            "approve",
                            approveButton,
                            rejectButton
                    )
            );

            rejectButton.setOnClickListener(v ->
                    updateVisitStatus(
                            visitId,
                            "reject",
                            approveButton,
                            rejectButton
                    )
            );

            card.addView(visitorName);
            card.addView(mobile);
            card.addView(organization);
            card.addView(purpose);
            card.addView(date);
            card.addView(time);
            card.addView(status);
            card.addView(buttons);

            llEmployeeVisitRequests.addView(card);
        }
    }

    private TextView createText(
            String value,
            int size,
            int color,
            boolean bold
    ) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);
        textView.setPadding(0, 4, 0, 4);

        if (bold) {
            textView.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
            );
        }

        return textView;
    }

    private void updateVisitStatus(
            int visitId,
            String action,
            Button approveButton,
            Button rejectButton
    ) {

        approveButton.setEnabled(false);
        rejectButton.setEnabled(false);

        try {

            JSONObject request = new JSONObject();

            request.put("user_id", userId);
            request.put("visit_id", visitId);
            request.put("action", action);

            ApiClient.postJson(
                    ApiConfig.EMPLOYEE_UPDATE_VISIT_STATUS_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                Toast.makeText(
                                        EmployeeVisitRequestsActivity.this,
                                        response.optString("message"),
                                        Toast.LENGTH_LONG
                                ).show();

                                loadVisitRequests();

                            } else {

                                Toast.makeText(
                                        EmployeeVisitRequestsActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to update request."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();

                                approveButton.setEnabled(true);
                                rejectButton.setEnabled(true);
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    EmployeeVisitRequestsActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();

                            approveButton.setEnabled(true);
                            rejectButton.setEnabled(true);
                        }
                    }
            );

        } catch (Exception e) {

            approveButton.setEnabled(true);
            rejectButton.setEnabled(true);

            Toast.makeText(
                    this,
                    "Unable to process visitor request.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}