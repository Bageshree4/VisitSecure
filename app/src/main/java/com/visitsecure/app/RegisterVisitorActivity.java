package com.visitsecure.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.util.Patterns;

import org.json.JSONObject;

public class RegisterVisitorActivity extends AppCompatActivity {

    EditText etVisitorName, etVisitorMobile;
    EditText etVisitorEmail, etVisitorPassword;
    EditText etConfirmPassword;

    Button btnCreateAccount;
    TextView tvGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register_visitor);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Connect Java variables with XML fields

        etVisitorName = findViewById(R.id.etVisitorName);
        etVisitorMobile = findViewById(R.id.etVisitorMobile);
        etVisitorEmail = findViewById(R.id.etVisitorEmail);
        etVisitorPassword = findViewById(R.id.etVisitorPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        // Create Account button

        btnCreateAccount.setOnClickListener(v -> {
            validateRegistration();
        });

        // Navigate to Login screen

        tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    RegisterVisitorActivity.this,
                    LoginVisitorActivity.class
            );

            startActivity(intent);
        });
    }

    private void validateRegistration() {

        String name = etVisitorName.getText().toString().trim();
        String mobile = etVisitorMobile.getText().toString().trim();
        String email = etVisitorEmail.getText().toString().trim();

        String password =
                etVisitorPassword.getText().toString();

        String confirmPassword =
                etConfirmPassword.getText().toString();

        // Check empty fields

        if (name.isEmpty() || mobile.isEmpty()
                || email.isEmpty() || password.isEmpty()
                || confirmPassword.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all fields.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate mobile number

        if (!mobile.matches("[6-9][0-9]{9}")) {

            etVisitorMobile.setError(
                    "Enter a valid 10-digit mobile number"
            );
            etVisitorMobile.requestFocus();
            return;
        }

        // Validate email

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            etVisitorEmail.setError(
                    "Enter a valid email address"
            );
            etVisitorEmail.requestFocus();
            return;
        }

        // Validate password length

        if (password.length() < 8) {

            etVisitorPassword.setError(
                    "Password must contain at least 8 characters"
            );
            etVisitorPassword.requestFocus();
            return;
        }

        // Confirm password

        if (!password.equals(confirmPassword)) {

            etConfirmPassword.setError(
                    "Passwords do not match"
            );
            etConfirmPassword.requestFocus();
            return;
        }

        // Send registration details to PHP API

        registerVisitor(name, mobile, email, password);
    }

    private void registerVisitor(
            String name,
            String mobile,
            String email,
            String password) {

        btnCreateAccount.setEnabled(false);
        btnCreateAccount.setText("Creating Account...");

        try {

            JSONObject requestData = new JSONObject();

            requestData.put("full_name", name);
            requestData.put("mobile", mobile);
            requestData.put("email", email);
            requestData.put("password", password);

            ApiClient.postJson(
                    ApiConfig.REGISTER_URL,
                    requestData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            btnCreateAccount.setEnabled(true);
                            btnCreateAccount.setText("Create Account");

                            boolean success =
                                    response.optBoolean("success", false);

                            String message =
                                    response.optString(
                                            "message",
                                            "Unknown server response."
                                    );

                            Toast.makeText(
                                    RegisterVisitorActivity.this,
                                    message,
                                    Toast.LENGTH_LONG
                            ).show();

                            if (success) {

                                // Account is saved.
                                // Visitor must log in manually.

                                etVisitorPassword.setText("");
                                etConfirmPassword.setText("");
                            }
                        }

                        @Override
                        public void onError(String error) {

                            btnCreateAccount.setEnabled(true);
                            btnCreateAccount.setText("Create Account");

                            Toast.makeText(
                                    RegisterVisitorActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            btnCreateAccount.setEnabled(true);
            btnCreateAccount.setText("Create Account");

            Toast.makeText(
                    this,
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}