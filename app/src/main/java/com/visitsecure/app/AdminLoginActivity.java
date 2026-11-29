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

public class AdminLoginActivity extends AppCompatActivity {

    EditText etAdminIdentity, etAdminPassword;
    Button btnAdminLogin;
    TextView tvAdminForgotPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        etAdminIdentity = findViewById(R.id.etAdminIdentity);
        etAdminPassword = findViewById(R.id.etAdminPassword);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);



        btnAdminLogin.setOnClickListener(v -> validateLogin());



    }

    private void validateLogin() {

        String identity =
                etAdminIdentity.getText().toString().trim();

        String password =
                etAdminPassword.getText().toString();

        if (identity.isEmpty()) {
            etAdminIdentity.setError(
                    "Enter email or mobile number"
            );
            etAdminIdentity.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etAdminPassword.setError("Enter password");
            etAdminPassword.requestFocus();
            return;
        }

        loginAdmin(identity, password);
    }

    private void loginAdmin(String identity, String password) {

        btnAdminLogin.setEnabled(false);
        btnAdminLogin.setText("Logging in...");

        try {

            JSONObject requestData = new JSONObject();

            requestData.put("identity", identity);
            requestData.put("password", password);
            requestData.put("role", "admin");

            ApiClient.postJson(
                    ApiConfig.LOGIN_URL,
                    requestData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            btnAdminLogin.setEnabled(true);
                            btnAdminLogin.setText("LOGIN");

                            boolean success =
                                    response.optBoolean("success", false);

                            String message =
                                    response.optString(
                                            "message",
                                            "Login failed."
                                    );

                            if (!success) {
                                Toast.makeText(
                                        AdminLoginActivity.this,
                                        message,
                                        Toast.LENGTH_LONG
                                ).show();
                                return;
                            }

                            JSONObject user =
                                    response.optJSONObject("user");

                            if (user == null) {
                                Toast.makeText(
                                        AdminLoginActivity.this,
                                        "Invalid server response.",
                                        Toast.LENGTH_LONG
                                ).show();
                                return;
                            }

                            int userId =
                                    user.optInt("user_id", 0);


                            String fullName =
                                    user.optString("full_name", "");

                            String email =
                                    user.optString("email", "");

                            String mobile =
                                    user.optString("mobile", "");

                            String role =
                                    user.optString("role", "");

                            if (userId <= 0
                                    || fullName.isEmpty()
                                    || !role.equals("admin")) {

                                Toast.makeText(
                                        AdminLoginActivity.this,
                                        "Administrator account details are invalid.",
                                        Toast.LENGTH_LONG
                                ).show();
                                return;
                            }


                            Intent intent = new Intent(
                                    AdminLoginActivity.this,
                                    AdminDashboardActivity.class
                            );


                            intent.putExtra("user_id", userId);
                            intent.putExtra("full_name", fullName);
                            intent.putExtra("email", email);
                            intent.putExtra("mobile", mobile);
                            intent.putExtra("role", role);

                            startActivity(intent);
                            finish();

                            // Admin Dashboard will be connected next.
                        }

                        @Override
                        public void onError(String error) {

                            btnAdminLogin.setEnabled(true);
                            btnAdminLogin.setText("LOGIN");

                            Toast.makeText(
                                    AdminLoginActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (JSONException e) {

            btnAdminLogin.setEnabled(true);
            btnAdminLogin.setText("LOGIN");

            Toast.makeText(
                    AdminLoginActivity.this,
                    "Unable to prepare login request.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}