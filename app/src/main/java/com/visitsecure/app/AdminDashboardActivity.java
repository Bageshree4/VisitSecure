package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminDashboardActivity extends AppCompatActivity {

    TextView tvAdminWelcome;

    LinearLayout cardAdminOrganizations;
    LinearLayout cardAdminEmployees;
    LinearLayout cardAdminSecurity;
    LinearLayout cardAdminVisitors;

    TextView tvAdminOrgCount;
    TextView tvAdminEmployeeCount;
    TextView tvAdminPendingCount;

    TextView tvAdminRecentActivity;

    TextView navAdminHome;
    TextView navAdminManagement;
    TextView navAdminReports;
    TextView navAdminProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        tvAdminWelcome = findViewById(R.id.tvAdminWelcome);

        cardAdminOrganizations =
                findViewById(R.id.cardAdminOrganizations);

        cardAdminEmployees =
                findViewById(R.id.cardAdminEmployees);

        cardAdminSecurity =
                findViewById(R.id.cardAdminSecurity);

        cardAdminVisitors =
                findViewById(R.id.cardAdminVisitors);

        tvAdminOrgCount = findViewById(R.id.tvAdminOrgCount);
        tvAdminEmployeeCount = findViewById(R.id.tvAdminEmployeeCount);
        tvAdminPendingCount = findViewById(R.id.tvAdminPendingCount);

        tvAdminRecentActivity =
                findViewById(R.id.tvAdminRecentActivity);

        navAdminHome = findViewById(R.id.navAdminHome);
        navAdminManagement = findViewById(R.id.navAdminManagement);
        navAdminReports = findViewById(R.id.navAdminReports);
        navAdminProfile = findViewById(R.id.navAdminProfile);

        String fullName =
                getIntent().getStringExtra("full_name");

        if (fullName == null || fullName.trim().isEmpty()) {
            fullName = "Administrator";
        }

        tvAdminWelcome.setText("Welcome back, " + fullName + "!");

        loadDashboardOverview();
        loadRecentActivity();

        cardAdminOrganizations.setOnClickListener(v -> {
            startActivity(new Intent(
                    this,
                    AdminOrganizationsActivity.class
            ));
        });

        cardAdminEmployees.setOnClickListener(v -> {
            startActivity(new Intent(
                    this,
                    AdminEmployeesActivity.class
            ));
        });

        cardAdminSecurity.setOnClickListener(v -> {
            startActivity(new Intent(
                    this,
                    AdminSecurityActivity.class
            ));
        });

        cardAdminVisitors.setOnClickListener(v -> {
            startActivity(new Intent(
                    this,
                    AdminVisitorsActivity.class
            ));
        });

        navAdminHome.setOnClickListener(v ->
                showMessage("You are already on Home.")
        );

        navAdminManagement.setOnClickListener(v -> {
            startActivity(new Intent(
                    this,
                    AdminManagementActivity.class
            ));
        });

        navAdminReports.setOnClickListener(v -> {
            startActivity(new Intent(
                    this,
                    AdminReportsActivity.class
            ));
        });

        navAdminProfile.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    AdminProfileActivity.class
            );

            intent.putExtra("user_id",
                    getIntent().getIntExtra("user_id", 0));

            intent.putExtra("full_name",
                    getIntent().getStringExtra("full_name"));

            intent.putExtra("email",
                    getIntent().getStringExtra("email"));

            intent.putExtra("mobile",
                    getIntent().getStringExtra("mobile"));

            intent.putExtra("role",
                    getIntent().getStringExtra("role"));

            startActivity(intent);
        });
    }

    private void loadDashboardOverview() {

        tvAdminOrgCount.setText("...");
        tvAdminEmployeeCount.setText("...");
        tvAdminPendingCount.setText("...");

        ApiClient.getJson(
                ApiConfig.ADMIN_ORGANIZATIONS_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {
                        if (response.optBoolean("success", false)) {
                            tvAdminOrgCount.setText(
                                    String.valueOf(
                                            response.optInt("total", 0)
                                    )
                            );
                        } else {
                            tvAdminOrgCount.setText("--");
                        }
                    }

                    @Override
                    public void onError(String error) {
                        tvAdminOrgCount.setText("--");
                    }
                }
        );

        ApiClient.getJson(
                ApiConfig.ADMIN_EMPLOYEES_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {
                        if (response.optBoolean("success", false)) {
                            tvAdminEmployeeCount.setText(
                                    String.valueOf(
                                            response.optInt("total", 0)
                                    )
                            );
                        } else {
                            tvAdminEmployeeCount.setText("--");
                        }
                    }

                    @Override
                    public void onError(String error) {
                        tvAdminEmployeeCount.setText("--");
                    }
                }
        );

        ApiClient.getJson(
                ApiConfig.ADMIN_VISITS_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {
                        if (response.optBoolean("success", false)) {
                            tvAdminPendingCount.setText(
                                    String.valueOf(
                                            response.optInt("pending", 0)
                                    )
                            );
                        } else {
                            tvAdminPendingCount.setText("--");
                        }
                    }

                    @Override
                    public void onError(String error) {
                        tvAdminPendingCount.setText("--");
                    }
                }
        );
    }

    private void loadRecentActivity() {

        tvAdminRecentActivity.setText(
                "Loading recent activity..."
        );

        ApiClient.getJson(
                ApiConfig.ADMIN_RECENT_ACTIVITY_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (!response.optBoolean("success", false)) {
                            tvAdminRecentActivity.setText(
                                    "Unable to load recent activity."
                            );
                            return;
                        }

                        JSONArray activities =
                                response.optJSONArray("activities");

                        if (activities == null ||
                                activities.length() == 0) {

                            tvAdminRecentActivity.setText(
                                    "No recent activity available."
                            );
                            return;
                        }

                        StringBuilder activityText =
                                new StringBuilder();

                        for (int i = 0; i < activities.length(); i++) {

                            JSONObject activity =
                                    activities.optJSONObject(i);

                            if (activity == null) {
                                continue;
                            }

                            String title =
                                    activity.optString(
                                            "activity_title",
                                            "Activity"
                                    );

                            String description =
                                    activity.optString(
                                            "activity_description",
                                            ""
                                    );

                            String date =
                                    activity.optString(
                                            "activity_date",
                                            ""
                                    );

                            activityText.append("• ")
                                    .append(title)
                                    .append("\n");

                            if (!description.isEmpty()) {
                                activityText.append(description)
                                        .append("\n");
                            }

                            if (!date.isEmpty()) {
                                activityText.append(date);
                            }

                            if (i < activities.length() - 1) {
                                activityText.append("\n\n");
                            }
                        }

                        if (activityText.length() > 0) {
                            tvAdminRecentActivity.setText(
                                    activityText.toString()
                            );
                        } else {
                            tvAdminRecentActivity.setText(
                                    "No recent activity available."
                            );
                        }
                    }

                    @Override
                    public void onError(String error) {
                        tvAdminRecentActivity.setText(
                                "Recent activity connection failed."
                        );
                    }
                }
        );
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}