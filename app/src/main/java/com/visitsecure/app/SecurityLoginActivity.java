package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class SecurityLoginActivity extends AppCompatActivity {

    EditText etSecurityIdentity;
    EditText etSecurityPassword;
    Button btnSecurityLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_login);

        etSecurityIdentity = findViewById(R.id.etSecurityIdentity);
        etSecurityPassword = findViewById(R.id.etSecurityPassword);
        btnSecurityLogin = findViewById(R.id.btnSecurityLogin);

        btnSecurityLogin.setOnClickListener(v -> loginSecurity());
    }

    private void loginSecurity() {

        String identity = etSecurityIdentity.getText().toString().trim();
        String password = etSecurityPassword.getText().toString().trim();

        if (identity.isEmpty()) {
            etSecurityIdentity.setError("Enter email or mobile number");
            etSecurityIdentity.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etSecurityPassword.setError("Enter password");
            etSecurityPassword.requestFocus();
            return;
        }

        btnSecurityLogin.setEnabled(false);

        try {
            JSONObject request = new JSONObject();

            request.put("identity", identity);
            request.put("password", password);
            request.put("role", "security");

            ApiClient.postJson(
                    ApiConfig.LOGIN_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            btnSecurityLogin.setEnabled(true);

                            if (response.optBoolean("success")) {

                                JSONObject user =
                                        response.optJSONObject("user");

                                if (user == null) {
                                    Toast.makeText(
                                            SecurityLoginActivity.this,
                                            "Invalid login response.",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                    return;
                                }

                                int userId = user.optInt("user_id", 0);

                                if (userId <= 0) {
                                    Toast.makeText(
                                            SecurityLoginActivity.this,
                                            "Invalid security account.",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                    return;
                                }

                                Intent intent = new Intent(
                                        SecurityLoginActivity.this,
                                        SecurityDashboardActivity.class
                                );

                                intent.putExtra("user_id", userId);
                                intent.putExtra(
                                        "full_name",
                                        user.optString("full_name", "Security Staff")
                                );

                                startActivity(intent);
                                finish();

                            } else {
                                Toast.makeText(
                                        SecurityLoginActivity.this,
                                        response.optString(
                                                "message",
                                                "Login failed."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            btnSecurityLogin.setEnabled(true);

                            Toast.makeText(
                                    SecurityLoginActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            btnSecurityLogin.setEnabled(true);

            Toast.makeText(
                    this,
                    "Unable to process login.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}