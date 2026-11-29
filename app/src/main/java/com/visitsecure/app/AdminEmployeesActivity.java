package com.visitsecure.app;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.text.InputFilter;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class AdminEmployeesActivity extends AppCompatActivity {

    Button btnAddEmployee;
    TextView tvEmployeeBack;
    TextView tvEmployeeTotal;
    TextView tvEmptyEmployees;
    LinearLayout llEmployeeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_employees);

        tvEmployeeBack = findViewById(R.id.tvEmployeeBack);
        tvEmployeeTotal = findViewById(R.id.tvEmployeeTotal);
        tvEmptyEmployees = findViewById(R.id.tvEmptyEmployees);
        llEmployeeList = findViewById(R.id.llEmployeeList);
        btnAddEmployee = findViewById(R.id.btnAddEmployee);

        btnAddEmployee.setOnClickListener(v ->
                showAddEmployeeDialog()
        );

        tvEmployeeBack.setOnClickListener(v -> finish());

        loadEmployees();
    }

    // Load all employees from the database
    private void loadEmployees() {

        tvEmptyEmployees.setVisibility(View.VISIBLE);
        tvEmptyEmployees.setText("Loading employees...");

        ApiClient.getJson(
                ApiConfig.ADMIN_EMPLOYEES_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (!response.optBoolean("success", false)) {
                            tvEmptyEmployees.setText(
                                    response.optString(
                                            "message",
                                            "Unable to load employees."
                                    )
                            );
                            return;
                        }

                        JSONArray employees =
                                response.optJSONArray("employees");

                        if (employees == null) {
                            tvEmptyEmployees.setText(
                                    "Invalid server response."
                            );
                            return;
                        }

                        tvEmployeeTotal.setText(
                                String.valueOf(
                                        response.optInt(
                                                "total",
                                                employees.length()
                                        )
                                )
                        );

                        llEmployeeList.removeAllViews();

                        if (employees.length() == 0) {
                            tvEmptyEmployees.setVisibility(View.VISIBLE);
                            tvEmptyEmployees.setText(
                                    "No employees found."
                            );
                            return;
                        }

                        tvEmptyEmployees.setVisibility(View.GONE);

                        for (int i = 0; i < employees.length(); i++) {

                            JSONObject employee =
                                    employees.optJSONObject(i);

                            if (employee != null) {
                                addEmployeeCard(employee);
                            }
                        }
                    }

                    @Override
                    public void onError(String error) {

                        tvEmployeeTotal.setText("--");
                        tvEmptyEmployees.setVisibility(View.VISIBLE);
                        tvEmptyEmployees.setText(
                                "Connection failed. Please try again."
                        );

                        Toast.makeText(
                                AdminEmployeesActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // Create an employee card. Tap the card to edit that employee.

    private void addEmployeeCard(JSONObject employee) {

        String name = employee.optString(
                "employee_name", "Unnamed Employee");

        String organization = employee.optString(
                "organization_name", "Organization not available");

        String department = employee.optString("department", "");
        String designation = employee.optString("designation", "");
        String email = employee.optString("email", "");
        String mobile = employee.optString("mobile", "");
        String status = employee.optString("status", "unknown");

        boolean isActive = status.equalsIgnoreCase("active");

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(14));

        card.setBackground(background);
        card.setElevation(dp(2));
        card.setClickable(true);
        card.setFocusable(true);

        TextView tvName = createText(
                name, 17, Color.rgb(23, 59, 112), true);

        TextView tvOrganization = createText(
                organization, 13, Color.rgb(36, 107, 206), true);

        TextView tvDetails = createText(
                "Department: " + displayValue(department)
                        + "\nDesignation: " + displayValue(designation)
                        + "\nEmail: " + displayValue(email)
                        + "\nMobile: " + displayValue(mobile),
                13, Color.rgb(113, 128, 150), false);

        TextView tvStatus = createText(
                "Status: " + status.toUpperCase(),
                12,
                isActive
                        ? Color.rgb(22, 163, 74)
                        : Color.rgb(220, 38, 38),
                true);

        TextView tvEdit = createText(
                "Tap to edit employee",
                12,
                Color.rgb(36, 107, 206),
                true);

        Button btnStatus = new Button(this);

        btnStatus.setText(
                isActive ? "Deactivate Employee" : "Activate Employee"
        );

        btnStatus.setTextColor(Color.WHITE);
        btnStatus.setTextSize(12);

        btnStatus.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        isActive
                                ? Color.rgb(220, 38, 38)
                                : Color.rgb(22, 163, 74)
                )
        );

        card.addView(tvName);
        addWithTopMargin(card, tvOrganization, 8);
        addWithTopMargin(card, tvDetails, 12);
        addWithTopMargin(card, tvStatus, 10);
        addWithTopMargin(card, tvEdit, 10);
        addWithTopMargin(card, btnStatus, 8);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);

        llEmployeeList.addView(card, cardParams);

        // Open Edit Employee form
        card.setOnClickListener(v ->
                showEditEmployeeDialog(employee)
        );

        // Activate or Deactivate without opening Edit form
        btnStatus.setOnClickListener(v -> {

            String newStatus = isActive ? "inactive" : "active";

            new AlertDialog.Builder(this)
                    .setTitle(
                            isActive
                                    ? "Deactivate Employee?"
                                    : "Activate Employee?"
                    )
                    .setMessage(
                            isActive
                                    ? "This employee will no longer appear in the visitor host selection."
                                    : "This employee will become available in the visitor host selection."
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Confirm", (dialog, which) -> {

                        updateEmployeeStatus(
                                employee.optInt("employee_id"),
                                newStatus
                        );

                    })
                    .show();
        });
    }
    private TextView createText(
            String value,
            int size,
            int color,
            boolean bold) {

        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        return textView;
    }

    private void addWithTopMargin(
            LinearLayout parent,
            TextView child,
            int margin) {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dp(margin);
        parent.addView(child, params);
    }

    private String displayValue(String value) {

        if (value == null || value.trim().isEmpty()
                || value.equalsIgnoreCase("null")) {
            return "Not provided";
        }

        return value;
    }

    private int dp(int value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    // ADD EMPLOYEE
    private void showAddEmployeeDialog() {
        loadOrganizationsForForm(null);
    }

    // EDIT EMPLOYEE
    private void showEditEmployeeDialog(JSONObject employee) {
        loadOrganizationsForForm(employee);
    }

    // Load organizations for either Add or Edit form
    private void loadOrganizationsForForm(JSONObject employee) {

        tvEmptyEmployees.setText("Loading organizations...");

        ApiClient.getJson(
                ApiConfig.ADMIN_ORGANIZATIONS_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        if (!response.optBoolean("success", false)) {
                            Toast.makeText(
                                    AdminEmployeesActivity.this,
                                    "Unable to load organizations.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        JSONArray organizations =
                                response.optJSONArray("organizations");

                        if (organizations == null ||
                                organizations.length() == 0) {

                            Toast.makeText(
                                    AdminEmployeesActivity.this,
                                    "Please add an organization first.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        createEmployeeForm(organizations, employee);
                    }

                    @Override
                    public void onError(String error) {

                        Toast.makeText(
                                AdminEmployeesActivity.this,
                                "Connection error: " + error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // Shared form for adding and editing employees
    private void createEmployeeForm(
            JSONArray organizations,
            JSONObject employee) {

        boolean isEditing = employee != null;

        ArrayList<JSONObject> organizationList =
                new ArrayList<>();

        ArrayList<String> organizationNames =
                new ArrayList<>();

        for (int i = 0; i < organizations.length(); i++) {

            JSONObject organization =
                    organizations.optJSONObject(i);

            if (organization != null) {
                organizationList.add(organization);

                organizationNames.add(
                        organization.optString("organization_name")
                );
            }
        }

        if (organizationList.isEmpty()) {
            Toast.makeText(
                    this,
                    "No organizations available.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), dp(8));

        Spinner spOrganization = new Spinner(this);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        organizationNames
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spOrganization.setAdapter(adapter);

        EditText etName = new EditText(this);
        etName.setHint("Employee full name");
        etName.setSingleLine(true);
        etName.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_WORDS
        );

        EditText etEmail = new EditText(this);
        etEmail.setHint("Email address");
        etEmail.setSingleLine(true);
        etEmail.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        EditText etMobile = new EditText(this);
        etMobile.setHint("10-digit mobile number");
        etMobile.setSingleLine(true);
        etMobile.setInputType(InputType.TYPE_CLASS_PHONE);
        etMobile.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(10)
        });

        EditText etDepartment = new EditText(this);
        etDepartment.setHint("Department");

        EditText etDesignation = new EditText(this);
        etDesignation.setHint("Designation");

        EditText etPassword = new EditText(this);
        etPassword.setHint("Initial login password");
        etPassword.setSingleLine(true);
        etPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        CheckBox cbApproval = new CheckBox(this);
        cbApproval.setText(
                "Allow this employee to approve visitor requests"
        );
        cbApproval.setTextColor(Color.rgb(23, 59, 112));

        // Fill existing employee details when editing
        if (isEditing) {

            etName.setText(employee.optString("employee_name", ""));
            etEmail.setText(employee.optString("email", ""));
            etMobile.setText(employee.optString("mobile", ""));
            etDepartment.setText(employee.optString("department", ""));
            etDesignation.setText(employee.optString("designation", ""));

            cbApproval.setChecked(
                    employee.optInt("can_approve_visits", 0) == 1
            );

            int existingOrganizationId =
                    employee.optInt("organization_id", 0);

            for (int i = 0; i < organizationList.size(); i++) {

                if (organizationList.get(i).optInt("organization_id")
                        == existingOrganizationId) {

                    spOrganization.setSelection(i);
                    break;
                }
            }
        }


        form.addView(spOrganization);
        form.addView(etName);
        form.addView(etEmail);
        form.addView(etMobile);
        form.addView(etDepartment);
        form.addView(etDesignation);

// Password is required only when creating a new employee.
        if (!isEditing) {
            form.addView(etPassword);
        }

        form.addView(cbApproval);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle(
                                isEditing
                                        ? "Edit Employee"
                                        : "Add New Employee"
                        )
                        .setView(form)
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton(
                                isEditing ? "Update Employee" : "Save",
                                null
                        )
                        .create();

        dialog.setOnShowListener(v -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(button -> {

                        String name = etName.getText()
                                .toString().trim();

                        String email = etEmail.getText()
                                .toString().trim();

                        String mobile = etMobile.getText()
                                .toString().trim();

                        String department = etDepartment.getText()
                                .toString().trim();

                        String designation = etDesignation.getText()
                                .toString().trim();

                        if (name.isEmpty()) {
                            etName.setError(
                                    "Employee name is required"
                            );
                            return;
                        }

                        if (!email.isEmpty() &&
                                !android.util.Patterns.EMAIL_ADDRESS
                                        .matcher(email).matches()) {

                            etEmail.setError("Enter a valid email");
                            return;
                        }

                        if (!mobile.isEmpty() &&
                                !mobile.matches("[0-9]{10}")) {

                            etMobile.setError(
                                    "Enter a valid 10-digit mobile number"
                            );
                            return;
                        }

                        if (!isEditing) {

                            if (email.isEmpty() && mobile.isEmpty()) {
                                etEmail.setError("Email or mobile number is required");
                                return;
                            }

                            String password = etPassword.getText()
                                    .toString().trim();

                            if (password.length() < 8) {
                                etPassword.setError(
                                        "Password must contain at least 8 characters"
                                );
                                return;
                            }
                        }
                        int selectedPosition =
                                spOrganization.getSelectedItemPosition();

                        if (selectedPosition < 0 ||
                                selectedPosition >= organizationList.size()) {
                            Toast.makeText(
                                    AdminEmployeesActivity.this,
                                    "Please select an organization.",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        JSONObject selectedOrganization =
                                organizationList.get(selectedPosition);

                        int organizationId =
                                selectedOrganization.optInt(
                                        "organization_id"
                                );

                        if (isEditing) {

                            updateEmployee(
                                    employee.optInt("employee_id"),
                                    organizationId,
                                    name,
                                    email,
                                    mobile,
                                    department,
                                    designation,
                                    cbApproval.isChecked()
                            );

                        } else {


                            saveEmployee(
                                    organizationId,
                                    name,
                                    email,
                                    mobile,
                                    department,
                                    designation,
                                    cbApproval.isChecked(),
                                    etPassword.getText().toString().trim()
                            );
                        }

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    // ADD: send new employee details to the add API


    // ADD: send new employee details to the add API
    private void saveEmployee(
            int organizationId,
            String name,
            String email,
            String mobile,
            String department,
            String designation,
            boolean canApprove,
            String password) {

        sendEmployeeRequest(
                ApiConfig.ADMIN_ADD_EMPLOYEE_URL,
                0,
                organizationId,
                name,
                email,
                mobile,
                department,
                designation,
                canApprove,
                password,
                false
        );
    }
    private void updateEmployeeStatus(int employeeId, String newStatus) {

        try {

            JSONObject request = new JSONObject();

            request.put("employee_id", employeeId);
            request.put("status", newStatus);

            ApiClient.postJson(
                    ApiConfig.ADMIN_UPDATE_EMPLOYEE_STATUS_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success", false)) {

                                Toast.makeText(
                                        AdminEmployeesActivity.this,
                                        response.optString(
                                                "message",
                                                "Employee status updated."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();

                                loadEmployees();

                            } else {

                                Toast.makeText(
                                        AdminEmployeesActivity.this,
                                        response.optString(
                                                "message",
                                                "Unable to update status."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    AdminEmployeesActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    AdminEmployeesActivity.this,
                    "Unable to prepare status update.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
    // EDIT: update the existing employee using employee_id
    private void updateEmployee(
            int employeeId,
            int organizationId,
            String name,
            String email,
            String mobile,
            String department,
            String designation,
            boolean canApprove) {

        if (employeeId <= 0) {
            Toast.makeText(
                    this,
                    "Invalid employee ID.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        sendEmployeeRequest(
                ApiConfig.ADMIN_UPDATE_EMPLOYEE_URL,
                employeeId,
                organizationId,
                name,
                email,
                mobile,
                department,
                designation,
                canApprove,
                null,
                true
                );
    }

    // Common request handler for Add and Update
    private void sendEmployeeRequest(
            String url,
            int employeeId,
            int organizationId,
            String name,
            String email,
            String mobile,
            String department,
            String designation,
            boolean canApprove,
            String password,
            boolean isEditing) {

        try {

            JSONObject request = new JSONObject();

            if (isEditing) {
                request.put("employee_id", employeeId);
            }

            request.put("organization_id", organizationId);
            request.put("employee_name", name);
            request.put("email", email);
            request.put("mobile", mobile);
            request.put("department", department);
            request.put("designation", designation);
            request.put(
                    "can_approve_visits",
                    canApprove ? 1 : 0
            );
            if (!isEditing) {
                request.put("password", password);
            }

            ApiClient.postJson(
                    url,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success", false)) {

                                Toast.makeText(
                                        AdminEmployeesActivity.this,
                                        isEditing
                                                ? "Employee updated successfully!"
                                                : "Employee added successfully!",
                                        Toast.LENGTH_LONG
                                ).show();

                                loadEmployees();

                            } else {

                                Toast.makeText(
                                        AdminEmployeesActivity.this,
                                        response.optString(
                                                "message",
                                                isEditing
                                                        ? "Unable to update employee."
                                                        : "Unable to add employee."
                                        ),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }

                        @Override
                        public void onError(String error) {

                            Toast.makeText(
                                    AdminEmployeesActivity.this,
                                    "Connection error: " + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

        } catch (Exception e) {

            Toast.makeText(
                    AdminEmployeesActivity.this,
                    "Unable to prepare employee details.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}