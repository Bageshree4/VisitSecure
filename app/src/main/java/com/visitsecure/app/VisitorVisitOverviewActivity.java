package com.visitsecure.app;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class VisitorVisitOverviewActivity extends AppCompatActivity {

    TextView tvBack, tvPending, tvApproved, tvCompleted;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visitor_visit_overview);

        tvBack = findViewById(R.id.tvVisitOverviewBack);
        tvPending = findViewById(R.id.tvOverviewPending);
        tvApproved = findViewById(R.id.tvOverviewApproved);
        tvCompleted = findViewById(R.id.tvOverviewCompleted);

        userId = getIntent().getIntExtra("user_id", 0);

        tvBack.setOnClickListener(v -> finish());

        if (userId <= 0) {
            showMessage("Visitor account not found. Please login again.");
            finish();
            return;
        }

        loadVisitOverview();
    }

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

                                if (overview == null) {
                                    showMessage("Overview data not received.");
                                    return;
                                }

                                tvPending.setText(
                                        String.valueOf(
                                                overview.optInt("pending", 0)
                                        )
                                );

                                tvApproved.setText(
                                        String.valueOf(
                                                overview.optInt("approved", 0)
                                        )
                                );

                                tvCompleted.setText(
                                        String.valueOf(
                                                overview.optInt("completed", 0)
                                        )
                                );

                            } else {
                                showMessage(response.optString(
                                        "message",
                                        "Unable to load visit overview."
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
            showMessage("Unable to load visit overview.");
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