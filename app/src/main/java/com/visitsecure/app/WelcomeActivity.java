package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    LinearLayout btnVisitor, btnAdmin, btnEmployee, btnSecurity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        // Connect welcome screen cards
        btnVisitor = findViewById(R.id.btnVisitor);
        btnAdmin = findViewById(R.id.btnAdmin);
        btnEmployee = findViewById(R.id.btnEmployee);
        btnSecurity = findViewById(R.id.btnSecurity);

        // Open existing visitor login and registration screen
        btnVisitor.setOnClickListener(v -> {
            Intent intent = new Intent(
                    WelcomeActivity.this,
                    MainActivity.class
            );
            startActivity(intent);
        });

        // Other role screens will be connected next

        btnAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    WelcomeActivity.this,
                    AdminLoginActivity.class
            );
            startActivity(intent);
        });



        btnEmployee.setOnClickListener(v -> {
            Intent intent = new Intent(
                    WelcomeActivity.this,
                    EmployeeLoginActivity.class
            );
            startActivity(intent);
        });


        btnSecurity.setOnClickListener(v -> {
            Intent intent = new Intent(
                    WelcomeActivity.this,
                    SecurityLoginActivity.class
            );
            startActivity(intent);
        });
    }
}