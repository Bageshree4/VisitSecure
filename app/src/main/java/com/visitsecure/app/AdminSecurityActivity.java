package com.visitsecure.app;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminSecurityActivity extends AppCompatActivity {

    TextView tvSecurityBack;
    TextView tvSecurityTotal;
    TextView tvEmptySecurity;

    Button btnAddSecurity;
    LinearLayout llSecurityList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_security);

        tvSecurityBack = findViewById(R.id.tvSecurityBack);
        tvSecurityTotal = findViewById(R.id.tvSecurityTotal);
        tvEmptySecurity = findViewById(R.id.tvEmptySecurity);
        btnAddSecurity = findViewById(R.id.btnAddSecurity);
        llSecurityList = findViewById(R.id.llSecurityList);

        tvSecurityBack.setOnClickListener(v -> finish());

        btnAddSecurity.setOnClickListener(v ->
                showAddSecurityDialog()
        );

        loadSecurityStaff();
    }

    // LOAD SECURITY STAFF
    private void loadSecurityStaff() {

        tvEmptySecurity.setVisibility(View.VISIBLE);
        tvEmptySecurity.setText("Loading security staff...");

        ApiClient.getJson(
                ApiConfig.ADMIN_SECURITY_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (!response.optBoolean("success", false)) {
                            tvEmptySecurity.setText(
                                    response.optString(
                                            "message",
                                            "Unable to load security staff."
                                    )
                            );
                            return;
                        }

                        JSONArray securityStaff =
                                response.optJSONArray("security_staff");

                        if (securityStaff == null) {
                            tvEmptySecurity.setText("Invalid server response.");
                            return;
                        }

                        tvSecurityTotal.setText(
                                String.valueOf(response.optInt(
                                        "total",
                                        securityStaff.length()
                                ))
                        );

                        llSecurityList.removeAllViews();

                        if (securityStaff.length() == 0) {
                            tvEmptySecurity.setVisibility(View.VISIBLE);
                            tvEmptySecurity.setText("No security staff found.");
                            return;
                        }

                        tvEmptySecurity.setVisibility(View.GONE);

                        for (int i = 0; i < securityStaff.length(); i++) {
                            JSONObject staff = securityStaff.optJSONObject(i);

                            if (staff != null) {
                                addSecurityCard(staff);
                            }
                        }
                    }

                    @Override
                    public void onError(String error) {

                        tvSecurityTotal.setText("--");
                        tvEmptySecurity.setVisibility(View.VISIBLE);
                        tvEmptySecurity.setText(
                                "Connection failed. Please try again."
                        );

                        Toast.makeText(
                                AdminSecurityActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // CREATE SECURITY STAFF CARD
    private void addSecurityCard(JSONObject staff) {

        int userId = staff.optInt("user_id");

        String name = staff.optString(
                "full_name", "Unnamed Security Staff"
        );

        String mobile = staff.optString("mobile", "Not available");
        String email = staff.optString("email", "Not available");
        String status = staff.optString("account_status", "unknown");

        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextColor(Color.rgb(23, 59, 112));
        tvName.setTextSize(17);
        tvName.setTypeface(null, Typeface.BOLD);

        TextView tvMobile = new TextView(this);
        tvMobile.setText("Mobile: " + mobile);
        tvMobile.setTextColor(Color.rgb(113, 128, 150));
        tvMobile.setTextSize(13);

        TextView tvEmail = new TextView(this);
        tvEmail.setText("Email: " + email);
        tvEmail.setTextColor(Color.rgb(113, 128, 150));
        tvEmail.setTextSize(13);

        TextView tvStatus = new TextView(this);
        tvStatus.setText("Account Status: " + status.toUpperCase());
        tvStatus.setTextSize(12);
        tvStatus.setTypeface(null, Typeface.BOLD);

        boolean isActive = status.equalsIgnoreCase("active");

        if (isActive) {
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
        addTextWithMargin(card, tvMobile, 8);
        addTextWithMargin(card, tvEmail, 5);
        addTextWithMargin(card, tvStatus, 10);

        // ACTIVATE / DEACTIVATE BUTTON
        Button btnStatus = new Button(this);

        if (isActive) {
            btnStatus.setText("Deactivate Security Staff");
        } else {
            btnStatus.setText("Activate Security Staff");
        }

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(45)
                );

        buttonParams.topMargin = dp(12);
        card.addView(btnStatus, buttonParams);

        btnStatus.setOnClickListener(v -> {

            String newStatus = isActive ? "inactive" : "active";

            String action = isActive ? "deactivate" : "activate";

            new AlertDialog.Builder(this)
                    .setTitle("Confirm Action")
                    .setMessage(
                            "Are you sure you want to " +
                                    action + " " + name + "?"
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Confirm", (dialog, which) -> {

                        updateSecurityStatus(userId, newStatus);
                    })
                    .show();
        });

        // CLICK CARD TO EDIT DETAILS
        card.setClickable(true);
        card.setFocusable(true);

        card.setOnClickListener(v ->
                showEditSecurityDialog(
                        userId,
                        name,
                        mobile,
                        email
                )
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);

        llSecurityList.addView(card, cardParams);
    }

    // ADD SECURITY DIALOG
    private void showAddSecurityDialog() {

        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);
        formLayout.setPadding(dp(20), dp(8), dp(20), dp(8));

        EditText etName = new EditText(this);
        etName.setHint("Enter full name");
        etName.setSingleLine(true);
        etName.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_WORDS
        );

        EditText etMobile = new EditText(this);
        etMobile.setHint("Enter 10-digit mobile number");
        etMobile.setSingleLine(true);
        etMobile.setInputType(InputType.TYPE_CLASS_PHONE);

        EditText etEmail = new EditText(this);
        etEmail.setHint("Enter email address");
        etEmail.setSingleLine(true);
        etEmail.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        EditText etPassword = new EditText(this);
        etPassword.setHint("Create password (minimum 6 characters)");
        etPassword.setSingleLine(true);
        etPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        formLayout.addView(etName);
        addTextWithMargin(formLayout, etMobile, 8);
        addTextWithMargin(formLayout, etEmail, 8);
        addTextWithMargin(formLayout, etPassword, 8);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add Security Staff")
                .setView(formLayout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Create Account", null)
                .create();

        dialog.setOnShowListener(v -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(button -> {

                        String name = etName.getText().toString().trim();
                        String mobile = etMobile.getText().toString().trim();
                        String email = etEmail.getText().toString().trim();
                        String password = etPassword.getText().toString();

                        if (name.isEmpty()) {
                            etName.setError("Enter full name");
                            return;
                        }

                        if (!mobile.matches("[0-9]{10}")) {
                            etMobile.setError(
                                    "Enter a valid 10-digit mobile number"
                            );
                            return;
                        }

                        if (!android.util.Patterns.EMAIL_ADDRESS
                                .matcher(email).matches()) {
                            etEmail.setError("Enter a valid email address");
                            return;
                        }

                        if (password.length() < 6) {
                            etPassword.setError(
                                    "Password must contain at least 6 characters"
                            );
                            return;
                        }

                        createSecurityAccount(
                                name, mobile, email, password
                        );

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    // CREATE SECURITY ACCOUNT API
    private void createSecurityAccount(
            String name,
            String mobile,
            String email,
            String password
    ) {

        try {

            JSONObject requestData = new JSONObject();

            requestData.put("full_name", name);
            requestData.put("mobile", mobile);
            requestData.put("email", email);
            requestData.put("password", password);

            ApiClient.postJson(
                    ApiConfig.ADMIN_ADD_SECURITY_URL,
                    requestData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success", false)) {

                                Toast.makeText(
                                        AdminSecurityActivity.this,
                                        "Security account created successfully!",
                                        Toast.LENGTH_LONG
                                ).show();

                                loadSecurityStaff();

                            } else {

                                Toast.makeText(
                                        AdminSecurityActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to create account."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    AdminSecurityActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to prepare security details.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // EDIT SECURITY STAFF DIALOG
    private void showEditSecurityDialog(
            int userId,
            String currentName,
            String currentMobile,
            String currentEmail
    ) {

        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);
        formLayout.setPadding(dp(20), dp(8), dp(20), dp(8));

        EditText etName = new EditText(this);
        etName.setSingleLine(true);
        etName.setHint("Full name");
        etName.setText(currentName);
        etName.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_WORDS
        );

        EditText etMobile = new EditText(this);
        etMobile.setSingleLine(true);
        etMobile.setHint("10-digit mobile number");
        etMobile.setText(currentMobile);
        etMobile.setInputType(InputType.TYPE_CLASS_PHONE);

        EditText etEmail = new EditText(this);
        etEmail.setSingleLine(true);
        etEmail.setHint("Email address");
        etEmail.setText(currentEmail);
        etEmail.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        formLayout.addView(etName);
        addTextWithMargin(formLayout, etMobile, 8);
        addTextWithMargin(formLayout, etEmail, 8);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Security Staff")
                .setView(formLayout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Changes", null)
                .create();

        dialog.setOnShowListener(v -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(button -> {

                        String name = etName.getText().toString().trim();
                        String mobile = etMobile.getText().toString().trim();
                        String email = etEmail.getText().toString().trim();

                        if (name.isEmpty()) {
                            etName.setError("Enter full name");
                            return;
                        }

                        if (!mobile.matches("[0-9]{10}")) {
                            etMobile.setError(
                                    "Enter a valid 10-digit mobile number"
                            );
                            return;
                        }

                        if (!android.util.Patterns.EMAIL_ADDRESS
                                .matcher(email).matches()) {
                            etEmail.setError("Enter a valid email address");
                            return;
                        }

                        updateSecurityStaff(
                                userId, name, mobile, email
                        );

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    // UPDATE SECURITY STAFF DETAILS API
    private void updateSecurityStaff(
            int userId,
            String name,
            String mobile,
            String email
    ) {

        try {

            JSONObject requestData = new JSONObject();

            requestData.put("user_id", userId);
            requestData.put("full_name", name);
            requestData.put("mobile", mobile);
            requestData.put("email", email);

            ApiClient.postJson(
                    ApiConfig.ADMIN_UPDATE_SECURITY_URL,
                    requestData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success", false)) {

                                Toast.makeText(
                                        AdminSecurityActivity.this,
                                        "Security staff updated successfully!",
                                        Toast.LENGTH_LONG
                                ).show();

                                loadSecurityStaff();

                            } else {

                                Toast.makeText(
                                        AdminSecurityActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to update security staff."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    AdminSecurityActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to prepare update request.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // ACTIVATE / DEACTIVATE SECURITY ACCOUNT API
    private void updateSecurityStatus(
            int userId,
            String newStatus
    ) {

        try {

            JSONObject requestData = new JSONObject();

            requestData.put("user_id", userId);
            requestData.put("account_status", newStatus);

            ApiClient.postJson(
                    ApiConfig.ADMIN_UPDATE_SECURITY_STATUS_URL,
                    requestData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success", false)) {

                                String message = newStatus.equals("active")
                                        ? "Security account activated successfully!"
                                        : "Security account deactivated successfully!";

                                Toast.makeText(
                                        AdminSecurityActivity.this,
                                        message,
                                        Toast.LENGTH_LONG
                                ).show();

                                loadSecurityStaff();

                            } else {

                                Toast.makeText(
                                        AdminSecurityActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to update account status."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    AdminSecurityActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to prepare status update.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // ADD TEXT WITH TOP MARGIN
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

    // DP CONVERSION
    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}