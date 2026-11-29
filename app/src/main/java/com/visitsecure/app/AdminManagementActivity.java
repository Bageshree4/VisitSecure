package com.visitsecure.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AdminManagementActivity extends AppCompatActivity {

    LinearLayout cardOrganizations;
    LinearLayout cardEmployees;
    LinearLayout cardSecurity;
    LinearLayout cardVisitors;
    LinearLayout cardAttendance;

    TextView tvBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_management);

        tvBack = findViewById(R.id.tvManagementBack);

        cardOrganizations = findViewById(R.id.cardManagementOrganizations);
        cardEmployees = findViewById(R.id.cardManagementEmployees);
        cardSecurity = findViewById(R.id.cardManagementSecurity);
        cardVisitors = findViewById(R.id.cardManagementVisitors);
        cardAttendance = findViewById(R.id.cardManagementAttendance);

        tvBack.setOnClickListener(v -> finish());

        cardOrganizations.setOnClickListener(v ->
                startActivity(new Intent(this, AdminOrganizationsActivity.class)));

        cardEmployees.setOnClickListener(v ->
                startActivity(new Intent(this, AdminEmployeesActivity.class)));

        cardSecurity.setOnClickListener(v ->
                startActivity(new Intent(this, AdminSecurityActivity.class)));

        cardVisitors.setOnClickListener(v ->
                startActivity(new Intent(this, AdminVisitorsActivity.class)));

        cardAttendance.setOnClickListener(v ->
                startActivity(new Intent(this, AdminAttendanceActivity.class)));
    }
}