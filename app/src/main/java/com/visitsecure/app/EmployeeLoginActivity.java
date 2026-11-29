package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class EmployeeLoginActivity extends AppCompatActivity {

    EditText etIdentity, etPassword;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_login);

        etIdentity = findViewById(R.id.etEmployeeIdentity);
        etPassword = findViewById(R.id.etEmployeePassword);
        btnLogin = findViewById(R.id.btnEmployeeLogin);

        btnLogin.setOnClickListener(v -> loginEmployee());
    }

    private void loginEmployee() {

        String identity = etIdentity.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (identity.isEmpty()) {
            etIdentity.setError("Enter email or mobile number");
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter password");
            return;
        }

        try {
            JSONObject request = new JSONObject();

            request.put("identity", identity);
            request.put("password", password);
            request.put("role", "employee");

            ApiClient.postJson(
                    ApiConfig.LOGIN_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            try {
                                if (response.getBoolean("success")) {

                                    JSONObject user =
                                            response.getJSONObject("user");

                                    Intent intent = new Intent(
                                            EmployeeLoginActivity.this,
                                            EmployeeDashboardActivity.class
                                    );

                                    intent.putExtra(
                                            "user_id",
                                            user.getInt("user_id")
                                    );

                                    intent.putExtra(
                                            "full_name",
                                            user.getString("full_name")
                                    );

                                    intent.putExtra(
                                            "email",
                                            user.optString("email")
                                    );

                                    intent.putExtra(
                                            "mobile",
                                            user.optString("mobile")
                                    );

                                    intent.putExtra(
                                            "role",
                                            user.getString("role")
                                    );

                                    startActivity(intent);
                                    finish();

                                } else {

                                    Toast.makeText(
                                            EmployeeLoginActivity.this,
                                            response.optString(
                                                    "message",
                                                    "Employee login failed"
                                            ),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }

                            } catch (Exception e) {

                                Toast.makeText(
                                        EmployeeLoginActivity.this,
                                        "Invalid server response",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    EmployeeLoginActivity.this,
                                    error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to process login",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}