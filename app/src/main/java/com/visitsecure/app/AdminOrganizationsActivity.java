package com.visitsecure.app;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminOrganizationsActivity extends AppCompatActivity {

    TextView tvOrgBack;
    TextView tvOrgTotal;
    TextView tvEmptyOrganizations;

    Button btnAddOrganization;

    LinearLayout llOrganizationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_organizations);

        tvOrgBack = findViewById(R.id.tvOrgBack);
        tvOrgTotal = findViewById(R.id.tvOrgTotal);
        tvEmptyOrganizations = findViewById(R.id.tvEmptyOrganizations);
        btnAddOrganization = findViewById(R.id.btnAddOrganization);
        llOrganizationList = findViewById(R.id.llOrganizationList);

        tvOrgBack.setOnClickListener(v -> finish());

        btnAddOrganization.setOnClickListener(v ->
                showOrganizationDialog(null)
        );

        loadOrganizations();
    }

    // LOAD ORGANIZATIONS

    private void loadOrganizations() {

        tvEmptyOrganizations.setVisibility(View.VISIBLE);
        tvEmptyOrganizations.setText("Loading organizations...");

        ApiClient.getJson(
                ApiConfig.ADMIN_ORGANIZATIONS_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (!response.optBoolean("success", false)) {
                            tvOrgTotal.setText("--");
                            tvEmptyOrganizations.setText(
                                    response.optString(
                                            "message",
                                            "Unable to load organizations."
                                    )
                            );
                            return;
                        }

                        JSONArray organizations =
                                response.optJSONArray("organizations");

                        if (organizations == null) {
                            tvEmptyOrganizations.setText(
                                    "Invalid server response."
                            );
                            return;
                        }

                        tvOrgTotal.setText(
                                String.valueOf(
                                        response.optInt(
                                                "total",
                                                organizations.length()
                                        )
                                )
                        );

                        llOrganizationList.removeAllViews();

                        if (organizations.length() == 0) {
                            tvEmptyOrganizations.setVisibility(View.VISIBLE);
                            tvEmptyOrganizations.setText(
                                    "No organizations found."
                            );
                            return;
                        }

                        tvEmptyOrganizations.setVisibility(View.GONE);

                        for (int i = 0; i < organizations.length(); i++) {

                            JSONObject organization =
                                    organizations.optJSONObject(i);

                            if (organization != null) {
                                addOrganizationCard(organization);
                            }
                        }
                    }

                    @Override
                    public void onError(String error) {

                        tvOrgTotal.setText("--");
                        tvEmptyOrganizations.setVisibility(View.VISIBLE);
                        tvEmptyOrganizations.setText(
                                "Connection failed. Please try again."
                        );

                        Toast.makeText(
                                AdminOrganizationsActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // ORGANIZATION CARD

    private void addOrganizationCard(JSONObject organization) {

        int organizationId =
                organization.optInt("organization_id", 0);

        String name = organization.optString(
                "organization_name",
                "Unnamed Organization"
        );

        String address = organization.optString(
                "address",
                "Address not available"
        );

        String status = organization.optString(
                "status",
                "unknown"
        );

        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextColor(Color.rgb(23, 59, 112));
        tvName.setTextSize(17);
        tvName.setTypeface(null, Typeface.BOLD);

        TextView tvAddress = new TextView(this);
        tvAddress.setText("Address: " + address);
        tvAddress.setTextColor(Color.rgb(113, 128, 150));
        tvAddress.setTextSize(13);

        TextView tvStatus = new TextView(this);
        tvStatus.setText("Status: " + status.toUpperCase());
        tvStatus.setTextSize(12);
        tvStatus.setTypeface(null, Typeface.BOLD);

        if (status.equalsIgnoreCase("active")) {
            tvStatus.setTextColor(Color.rgb(22, 163, 74));
        } else {
            tvStatus.setTextColor(Color.rgb(220, 38, 38));
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(14));

        card.setBackground(background);
        card.setElevation(dp(2));

        card.addView(tvName);

        LinearLayout.LayoutParams addressParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        addressParams.topMargin = dp(8);
        card.addView(tvAddress, addressParams);

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        statusParams.topMargin = dp(10);
        card.addView(tvStatus, statusParams);

        // ACTION BUTTONS

        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(Gravity.CENTER_VERTICAL);

        Button btnEdit = new Button(this);
        btnEdit.setText("Edit");
        btnEdit.setAllCaps(false);
        btnEdit.setTextColor(Color.WHITE);
        btnEdit.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(37, 99, 235)
                )
        );

        Button btnStatus = new Button(this);
        btnStatus.setText(
                status.equalsIgnoreCase("active")
                        ? "Deactivate"
                        : "Activate"
        );
        btnStatus.setAllCaps(false);
        btnStatus.setTextColor(Color.WHITE);

        int statusButtonColor =
                status.equalsIgnoreCase("active")
                        ? Color.rgb(220, 38, 38)
                        : Color.rgb(22, 163, 74);

        btnStatus.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        statusButtonColor
                )
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        0,
                        dp(48),
                        1
                );

        buttonParams.topMargin = dp(14);
        buttonParams.rightMargin = dp(6);

        buttonLayout.addView(btnEdit, buttonParams);

        LinearLayout.LayoutParams statusButtonParams =
                new LinearLayout.LayoutParams(
                        0,
                        dp(48),
                        1
                );

        statusButtonParams.topMargin = dp(14);
        statusButtonParams.leftMargin = dp(6);

        buttonLayout.addView(btnStatus, statusButtonParams);

        card.addView(buttonLayout);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);

        llOrganizationList.addView(card, cardParams);

        // EDIT BUTTON

        btnEdit.setOnClickListener(v ->
                showOrganizationDialog(organization)
        );

        // ACTIVATE / DEACTIVATE BUTTON

        btnStatus.setOnClickListener(v -> {

            if (organizationId <= 0) {
                Toast.makeText(
                        this,
                        "Invalid organization ID.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            boolean currentlyActive =
                    status.equalsIgnoreCase("active");

            String newStatus =
                    currentlyActive ? "inactive" : "active";

            String action =
                    currentlyActive ? "deactivate" : "activate";

            new AlertDialog.Builder(this)
                    .setTitle(
                            currentlyActive
                                    ? "Deactivate Organization"
                                    : "Activate Organization"
                    )
                    .setMessage(
                            "Are you sure you want to " + action +
                                    " " + name + "?"
                    )
                    .setPositiveButton("Confirm", (dialog, which) ->
                            updateOrganizationStatus(
                                    organizationId,
                                    newStatus
                            )
                    )
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    // ADD / EDIT DIALOG

    private void showOrganizationDialog(JSONObject organization) {

        boolean isEdit = organization != null;

        int organizationId = isEdit
                ? organization.optInt("organization_id", 0)
                : 0;

        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);
        formLayout.setPadding(dp(20), dp(8), dp(20), dp(8));

        EditText etName = new EditText(this);
        etName.setHint("Organization Name");
        etName.setSingleLine(true);
        etName.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_WORDS
        );

        EditText etAddress = new EditText(this);
        etAddress.setHint("Organization Address");
        etAddress.setMinLines(2);
        etAddress.setGravity(Gravity.TOP);
        etAddress.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_SENTENCES |
                        InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        if (isEdit) {
            etName.setText(
                    organization.optString("organization_name", "")
            );

            etAddress.setText(
                    organization.optString("address", "")
            );
        }

        formLayout.addView(etName);
        formLayout.addView(etAddress);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(
                        isEdit
                                ? "Update Organization"
                                : "Add Organization"
                )
                .setView(formLayout)
                .setPositiveButton(
                        isEdit ? "Update" : "Add",
                        null
                )
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            Button positiveButton =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            positiveButton.setOnClickListener(v -> {

                String name = etName.getText()
                        .toString().trim();

                String address = etAddress.getText()
                        .toString().trim();

                if (name.isEmpty()) {
                    etName.setError("Organization name is required.");
                    etName.requestFocus();
                    return;
                }

                if (address.isEmpty()) {
                    etAddress.setError("Organization address is required.");
                    etAddress.requestFocus();
                    return;
                }

                if (isEdit) {
                    updateOrganization(
                            organizationId,
                            name,
                            address
                    );
                } else {
                    addOrganization(name, address);
                }

                dialog.dismiss();
            });
        });

        dialog.show();
    }

    // ADD ORGANIZATION

    private void addOrganization(String name, String address) {

        JSONObject requestData = new JSONObject();

        try {
            requestData.put("organization_name", name);
            requestData.put("address", address);

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Unable to prepare organization details.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        ApiClient.postJson(
                ApiConfig.ADMIN_ADD_ORGANIZATION_URL,
                requestData,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (response.optBoolean("success", false)) {

                            Toast.makeText(
                                    AdminOrganizationsActivity.this,
                                    "Organization added successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadOrganizations();

                        } else {
                            showApiMessage(response);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        showError(error);
                    }
                }
        );
    }

    // UPDATE ORGANIZATION DETAILS

    private void updateOrganization(
            int organizationId,
            String name,
            String address
    ) {

        JSONObject requestData = new JSONObject();

        try {
            requestData.put("organization_id", organizationId);
            requestData.put("organization_name", name);
            requestData.put("address", address);

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Unable to prepare update details.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        ApiClient.postJson(
                ApiConfig.ADMIN_UPDATE_ORGANIZATION_URL,
                requestData,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (response.optBoolean("success", false)) {

                            Toast.makeText(
                                    AdminOrganizationsActivity.this,
                                    "Organization updated successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadOrganizations();

                        } else {
                            showApiMessage(response);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        showError(error);
                    }
                }
        );
    }

    // ACTIVATE / DEACTIVATE ORGANIZATION

    private void updateOrganizationStatus(
            int organizationId,
            String newStatus
    ) {

        JSONObject requestData = new JSONObject();

        try {
            requestData.put("organization_id", organizationId);
            requestData.put("status", newStatus);

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Unable to prepare status update.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        ApiClient.postJson(
                ApiConfig.ADMIN_UPDATE_ORGANIZATION_STATUS_URL,
                requestData,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (response.optBoolean("success", false)) {

                            Toast.makeText(
                                    AdminOrganizationsActivity.this,
                                    newStatus.equals("active")
                                            ? "Organization activated successfully!"
                                            : "Organization deactivated successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadOrganizations();

                        } else {
                            showApiMessage(response);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        showError(error);
                    }
                }
        );
    }

    // ERROR MESSAGES

    private void showApiMessage(JSONObject response) {

        Toast.makeText(
                this,
                response.optString(
                        "message",
                        "Operation failed."
                ),
                Toast.LENGTH_LONG
        ).show();
    }

    private void showError(String error) {

        Toast.makeText(
                this,
                error,
                Toast.LENGTH_LONG
        ).show();
    }

    private int dp(int value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}