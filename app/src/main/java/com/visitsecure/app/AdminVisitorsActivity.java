package com.visitsecure.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminVisitorsActivity extends AppCompatActivity {

    TextView tvVisitorsBack;
    TextView tvVisitorsTotal;
    TextView tvEmptyVisitors;
    LinearLayout llVisitorsList;

    TextView tvTotalVisitRequests;
    TextView tvPendingVisitRequests;
    TextView tvEmptyVisitRequests;
    LinearLayout llVisitRequestsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_visitors);

        // VISITORS VIEWS
        tvVisitorsBack = findViewById(R.id.tvVisitorsBack);
        tvVisitorsTotal = findViewById(R.id.tvVisitorsTotal);
        tvEmptyVisitors = findViewById(R.id.tvEmptyVisitors);
        llVisitorsList = findViewById(R.id.llVisitorsList);

        // VISIT REQUEST VIEWS
        tvTotalVisitRequests =
                findViewById(R.id.tvTotalVisitRequests);

        tvPendingVisitRequests =
                findViewById(R.id.tvPendingVisitRequests);

        tvEmptyVisitRequests =
                findViewById(R.id.tvEmptyVisitRequests);

        llVisitRequestsList =
                findViewById(R.id.llVisitRequestsList);

        tvVisitorsBack.setOnClickListener(v -> finish());

        // LOAD BOTH SECTIONS
        loadVisitors();
        loadVisitRequests();
    }

    // ==========================================
    // LOAD REGISTERED VISITORS
    // ==========================================

    private void loadVisitors() {

        tvEmptyVisitors.setVisibility(View.VISIBLE);
        tvEmptyVisitors.setText("Loading visitors...");

        ApiClient.getJson(
                ApiConfig.ADMIN_VISITORS_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (!response.optBoolean("success", false)) {
                            tvEmptyVisitors.setText(
                                    response.optString(
                                            "message",
                                            "Unable to load visitors."
                                    )
                            );
                            return;
                        }

                        JSONArray visitors =
                                response.optJSONArray("visitors");

                        if (visitors == null) {
                            tvEmptyVisitors.setText(
                                    "Invalid visitor response."
                            );
                            return;
                        }

                        tvVisitorsTotal.setText(
                                String.valueOf(
                                        response.optInt(
                                                "total",
                                                visitors.length()
                                        )
                                )
                        );

                        llVisitorsList.removeAllViews();

                        if (visitors.length() == 0) {
                            tvEmptyVisitors.setVisibility(View.VISIBLE);
                            tvEmptyVisitors.setText(
                                    "No registered visitors found."
                            );
                            return;
                        }

                        tvEmptyVisitors.setVisibility(View.GONE);

                        for (int i = 0; i < visitors.length(); i++) {

                            JSONObject visitor =
                                    visitors.optJSONObject(i);

                            if (visitor != null) {
                                addVisitorCard(visitor);
                            }
                        }
                    }

                    @Override
                    public void onError(String error) {

                        tvVisitorsTotal.setText("--");

                        tvEmptyVisitors.setVisibility(View.VISIBLE);
                        tvEmptyVisitors.setText(
                                "Connection failed. Please try again."
                        );

                        Toast.makeText(
                                AdminVisitorsActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // ==========================================
    // CREATE REGISTERED VISITOR CARD
    // ==========================================

    private void addVisitorCard(JSONObject visitor) {

        String name = visitor.optString(
                "full_name",
                "Unknown Visitor"
        );

        String mobile = visitor.optString(
                "mobile",
                "Not available"
        );

        String email = visitor.optString(
                "email",
                "Not available"
        );

        String status = visitor.optString(
                "account_status",
                "unknown"
        );

        TextView tvName = createText(
                name, 17, Color.rgb(23, 59, 112), true
        );

        TextView tvMobile = createText(
                "Mobile: " + mobile,
                13,
                Color.rgb(113, 128, 150),
                false
        );

        TextView tvEmail = createText(
                "Email: " + email,
                13,
                Color.rgb(113, 128, 150),
                false
        );

        TextView tvStatus = createText(
                "Account Status: " + status.toUpperCase(),
                12,
                status.equalsIgnoreCase("active")
                        ? Color.rgb(22, 163, 74)
                        : Color.rgb(220, 38, 38),
                true
        );

        LinearLayout card = createCard();

        card.addView(tvName);
        addTextWithMargin(card, tvMobile, 8);
        addTextWithMargin(card, tvEmail, 5);
        addTextWithMargin(card, tvStatus, 10);

        addCardToList(llVisitorsList, card);
    }

    // ==========================================
    // LOAD VISIT REQUESTS FROM DATABASE
    // ==========================================

    private void loadVisitRequests() {

        tvEmptyVisitRequests.setVisibility(View.VISIBLE);
        tvEmptyVisitRequests.setText(
                "Loading visit requests..."
        );

        ApiClient.getJson(
                ApiConfig.ADMIN_VISITS_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (!response.optBoolean("success", false)) {

                            tvEmptyVisitRequests.setText(
                                    response.optString(
                                            "message",
                                            "Unable to load visit requests."
                                    )
                            );

                            return;
                        }

                        JSONArray visits =
                                response.optJSONArray("visits");

                        if (visits == null) {

                            tvEmptyVisitRequests.setText(
                                    "Invalid visit request response."
                            );

                            return;
                        }

                        tvTotalVisitRequests.setText(
                                String.valueOf(
                                        response.optInt(
                                                "total",
                                                visits.length()
                                        )
                                )
                        );

                        tvPendingVisitRequests.setText(
                                String.valueOf(
                                        response.optInt("pending", 0)
                                )
                        );

                        llVisitRequestsList.removeAllViews();

                        if (visits.length() == 0) {

                            tvEmptyVisitRequests.setVisibility(
                                    View.VISIBLE
                            );

                            tvEmptyVisitRequests.setText(
                                    "No visit requests found."
                            );

                            return;
                        }

                        tvEmptyVisitRequests.setVisibility(
                                View.GONE
                        );

                        for (int i = 0; i < visits.length(); i++) {

                            JSONObject visit =
                                    visits.optJSONObject(i);

                            if (visit != null) {
                                addVisitRequestCard(visit);
                            }
                        }
                    }

                    @Override
                    public void onError(String error) {

                        tvTotalVisitRequests.setText("--");
                        tvPendingVisitRequests.setText("--");

                        tvEmptyVisitRequests.setVisibility(
                                View.VISIBLE
                        );

                        tvEmptyVisitRequests.setText(
                                "Connection failed. Please try again."
                        );

                        Toast.makeText(
                                AdminVisitorsActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // ==========================================
    // CREATE VISIT REQUEST CARD
    // ==========================================

    private void addVisitRequestCard(JSONObject visit) {

        String visitorName = visit.optString(
                "visitor_name",
                "Unknown Visitor"
        );

        String mobile = visit.optString(
                "visitor_mobile",
                "Not available"
        );

        String organization = visit.optString(
                "organization_name",
                "Not available"
        );

        String host = visit.optString(
                "host_name",
                "Not available"
        );

        String department = visit.optString(
                "host_department",
                ""
        );

        String purpose = visit.optString(
                "visit_purpose",
                "Not specified"
        );

        String date = visit.optString(
                "visit_date",
                "Not available"
        );

        String time = visit.optString(
                "visit_time",
                "Not available"
        );

        String status = visit.optString(
                "status",
                "pending"
        );

        LinearLayout card = createCard();

        TextView tvVisitor = createText(
                visitorName,
                17,
                Color.rgb(23, 59, 112),
                true
        );

        TextView tvOrganization = createText(
                "Organization: " + organization,
                13,
                Color.rgb(75, 85, 99),
                false
        );

        TextView tvMobile = createText(
                "Mobile: " + mobile,
                13,
                Color.rgb(113, 128, 150),
                false
        );

        String hostDetails = "Host: " + host;

        if (!department.isEmpty()) {
            hostDetails += " (" + department + ")";
        }

        TextView tvHost = createText(
                hostDetails,
                13,
                Color.rgb(75, 85, 99),
                false
        );

        TextView tvPurpose = createText(
                "Purpose: " + purpose,
                13,
                Color.rgb(75, 85, 99),
                false
        );

        TextView tvDate = createText(
                "Visit Date: " + date,
                13,
                Color.rgb(113, 128, 150),
                false
        );

        TextView tvTime = createText(
                "Visit Time: " + time,
                13,
                Color.rgb(113, 128, 150),
                false
        );

        int statusColor;

        if (status.equalsIgnoreCase("approved")) {
            statusColor = Color.rgb(22, 163, 74);
        } else if (status.equalsIgnoreCase("rejected")) {
            statusColor = Color.rgb(220, 38, 38);
        } else if (status.equalsIgnoreCase("completed")) {
            statusColor = Color.rgb(37, 99, 235);
        } else {
            statusColor = Color.rgb(217, 119, 6);
        }

        TextView tvStatus = createText(
                "Request Status: " + status.toUpperCase(),
                12,
                statusColor,
                true
        );

        card.addView(tvVisitor);
        addTextWithMargin(card, tvOrganization, 10);
        addTextWithMargin(card, tvMobile, 6);
        addTextWithMargin(card, tvHost, 6);
        addTextWithMargin(card, tvPurpose, 10);
        addTextWithMargin(card, tvDate, 8);
        addTextWithMargin(card, tvTime, 5);
        addTextWithMargin(card, tvStatus, 12);

        addCardToList(llVisitRequestsList, card);
    }

    // ==========================================
    // COMMON TEXT VIEW
    // ==========================================

    private TextView createText(
            String value,
            int size,
            int color,
            boolean bold
    ) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextColor(color);
        textView.setTextSize(size);

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        return textView;
    }

    // ==========================================
    // COMMON CARD DESIGN
    // ==========================================

    private LinearLayout createCard() {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(16),
                dp(16),
                dp(16),
                dp(16)
        );

        GradientDrawable background = new GradientDrawable();

        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(14));

        card.setBackground(background);
        card.setElevation(dp(2));

        return card;
    }

    // ==========================================
    // ADD TEXT WITH MARGIN
    // ==========================================

    private void addTextWithMargin(
            LinearLayout parent,
            TextView textView,
            int topMargin
    ) {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dp(topMargin);

        parent.addView(textView, params);
    }

    // ==========================================
    // ADD CARD TO LIST
    // ==========================================

    private void addCardToList(
            LinearLayout parent,
            LinearLayout card
    ) {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(12);

        parent.addView(card, params);
    }

    // ==========================================
    // DP CONVERSION
    // ==========================================

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}