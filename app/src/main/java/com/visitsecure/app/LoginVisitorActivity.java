package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginVisitorActivity extends AppCompatActivity {

    EditText etLoginIdentity, etLoginPassword;
    Button btnVisitorLogin;
    TextView tvCreateAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_visitor);

        etLoginIdentity = findViewById(R.id.etLoginIdentity);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnVisitorLogin = findViewById(R.id.btnVisitorLogin);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);

        btnVisitorLogin.setOnClickListener(v -> validateLogin());

        tvCreateAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginVisitorActivity.this,
                    RegisterVisitorActivity.class
            );
            startActivity(intent);
        });
    }

    private void validateLogin() {

        String identity =
                etLoginIdentity.getText().toString().trim();

        String password =
                etLoginPassword.getText().toString();

        if (identity.isEmpty()) {
            etLoginIdentity.setError(
                    "Enter mobile number or email"
            );
            etLoginIdentity.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etLoginPassword.setError("Enter password");
            etLoginPassword.requestFocus();
            return;
        }

        loginVisitor(identity, password);
    }

    private void loginVisitor(String identity, String password) {

        btnVisitorLogin.setEnabled(false);
        btnVisitorLogin.setText("Logging in...");

        try {

            JSONObject requestData = new JSONObject();

            requestData.put("identity", identity);
            requestData.put("password", password);
            requestData.put("role", "visitor");

            ApiClient.postJson(
                    ApiConfig.LOGIN_URL,
                    requestData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            btnVisitorLogin.setEnabled(true);
                            btnVisitorLogin.setText("Login");

                            boolean success =
                                    response.optBoolean("success", false);

                            String message =
                                    response.optString(
                                            "message",
                                            "Login failed."
                                    );

                            if (success) {

                                JSONObject user =
                                        response.optJSONObject("user");

                                if (user == null) {
                                    Toast.makeText(
                                            LoginVisitorActivity.this,
                                            "Invalid server response.",
                                            Toast.LENGTH_LONG
                                    ).show();
                                    return;
                                }

                                int userId =
                                        user.optInt("user_id", 0);

                                String fullName =
                                        user.optString("full_name", "");

                                String role =
                                        user.optString("role", "");

                                if (userId <= 0
                                        || fullName.isEmpty()
                                        || !role.equals("visitor")) {

                                    Toast.makeText(
                                            LoginVisitorActivity.this,
                                            "Visitor account details are invalid.",
                                            Toast.LENGTH_LONG
                                    ).show();
                                    return;
                                }

                                Toast.makeText(
                                        LoginVisitorActivity.this,
                                        "Login successful!",
                                        Toast.LENGTH_SHORT
                                ).show();

                                Intent intent = new Intent(
                                        LoginVisitorActivity.this,
                                        VisitorDashboardActivity.class
                                );

                                intent.putExtra("user_id", userId);
                                intent.putExtra("full_name", fullName);

                                startActivity(intent);
                                finish();

                            } else {

                                Toast.makeText(
                                        LoginVisitorActivity.this,
                                        message,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            btnVisitorLogin.setEnabled(true);
                            btnVisitorLogin.setText("Login");

                            Toast.makeText(
                                    LoginVisitorActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (JSONException e) {

            btnVisitorLogin.setEnabled(true);
            btnVisitorLogin.setText("Login");

            Toast.makeText(
                    LoginVisitorActivity.this,
                    "Unable to prepare login request.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}