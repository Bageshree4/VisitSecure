package com.visitsecure.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class NewVisitActivity extends AppCompatActivity {

    private EditText etVisitDate, etVisitTime, etVisitPurpose;
    private Spinner spOrganization, spHost;
    private Button btnSubmitVisit;

    private int visitorId;

    private final ArrayList<Integer> organizationIds = new ArrayList<>();
    private final ArrayList<Integer> employeeIds = new ArrayList<>();

    private final ArrayList<String> organizationNames = new ArrayList<>();
    private final ArrayList<String> employeeNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_visit);

        etVisitDate = findViewById(R.id.etVisitDate);
        etVisitTime = findViewById(R.id.etVisitTime);
        etVisitPurpose = findViewById(R.id.etVisitPurpose);

        spOrganization = findViewById(R.id.spOrganization);
        spHost = findViewById(R.id.spHost);

        btnSubmitVisit = findViewById(R.id.btnSubmitVisit);

        // Set white popup backgrounds for both dropdowns
        spOrganization.setPopupBackgroundDrawable(
                new ColorDrawable(Color.WHITE));

        spHost.setPopupBackgroundDrawable(
                new ColorDrawable(Color.WHITE));

        visitorId = getIntent().getIntExtra("user_id", 0);

        etVisitDate.setFocusable(false);
        etVisitTime.setFocusable(false);

        etVisitDate.setOnClickListener(v -> showDatePicker());
        etVisitTime.setOnClickListener(v -> showTimePicker());

        // Load organizations from server
        loadOrganizations();

        // Load hosts according to selected organization
        spOrganization.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        if (position > 0 &&
                                position < organizationIds.size()) {

                            int organizationId =
                                    organizationIds.get(position);

                            loadEmployees(organizationId);

                        } else {

                            employeeIds.clear();
                            employeeNames.clear();

                            employeeIds.add(0);
                            employeeNames.add("Select Host / HR");

                            setHostAdapter();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        btnSubmitVisit.setOnClickListener(
                v -> validateVisitForm());
    }

    // Date picker
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, day);

                    SimpleDateFormat format =
                            new SimpleDateFormat(
                                    "d/M/yyyy",
                                    Locale.getDefault());

                    etVisitDate.setText(
                            format.format(selected.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000);

        dialog.show();
    }

    // Time picker
    private void showTimePicker() {

        Calendar calendar = Calendar.getInstance();

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hour, minute) -> {

                    etVisitTime.setText(
                            String.format(
                                    Locale.getDefault(),
                                    "%02d:%02d",
                                    hour,
                                    minute));
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
        );

        dialog.show();
    }

    // Load organizations
    private void loadOrganizations() {

        ApiClient.getJson(
                ApiConfig.ORGANIZATION_URL,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        try {

                            JSONArray data =
                                    response.getJSONArray("organizations");

                            organizationIds.clear();
                            organizationNames.clear();

                            organizationIds.add(0);
                            organizationNames.add("Select Organization");

                            for (int i = 0; i < data.length(); i++) {

                                JSONObject item = data.getJSONObject(i);

                                organizationIds.add(
                                        item.getInt("organization_id"));

                                organizationNames.add(
                                        item.getString("organization_name"));
                            }

                            runOnUiThread(() -> {

                                ArrayAdapter<String> adapter =
                                        createProfessionalAdapter(
                                                organizationNames);

                                adapter.setDropDownViewResource(
                                        android.R.layout.simple_spinner_dropdown_item);

                                spOrganization.setAdapter(adapter);
                            });

                        } catch (Exception e) {

                            runOnUiThread(() ->
                                    showMessage(
                                            "Unable to read organizations."));
                        }
                    }

                    @Override
                    public void onError(String error) {

                        runOnUiThread(() ->
                                showMessage(
                                        "Organization loading failed: " + error));
                    }
                }
        );
    }

    // Load employees according to organization
    private void loadEmployees(int organizationId) {

        String url = ApiConfig.EMPLOYEES_URL +
                "?organization_id=" + organizationId;

        ApiClient.getJson(
                url,
                new ApiClient.ApiCallback() {

                    @Override
                    public void onSuccess(JSONObject response) {

                        try {

                            JSONArray data =
                                    response.getJSONArray("employees");

                            employeeIds.clear();
                            employeeNames.clear();

                            employeeIds.add(0);
                            employeeNames.add("Select Host / HR");

                            for (int i = 0; i < data.length(); i++) {

                                JSONObject item = data.getJSONObject(i);

                                employeeIds.add(
                                        item.getInt("employee_id"));

                                employeeNames.add(
                                        item.getString("employee_name"));
                            }

                            runOnUiThread(() -> setHostAdapter());

                        } catch (Exception e) {

                            runOnUiThread(() ->
                                    showMessage(
                                            "Unable to read employee details."));
                        }
                    }

                    @Override
                    public void onError(String error) {

                        runOnUiThread(() ->
                                showMessage(
                                        "Host loading failed: " + error));
                    }
                }
        );
    }

    // Common professional dropdown adapter
    private ArrayAdapter<String> createProfessionalAdapter(
            ArrayList<String> names) {

        return new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                names
        ) {

            @Override
            public View getView(
                    int position,
                    View convertView,
                    android.view.ViewGroup parent) {

                TextView text = (TextView) super.getView(
                        position,
                        convertView,
                        parent);

                text.setTextColor(Color.rgb(38, 50, 56));
                text.setBackgroundColor(Color.WHITE);
                text.setTextSize(15);

                return text;
            }

            @Override
            public View getDropDownView(
                    int position,
                    View convertView,
                    android.view.ViewGroup parent) {

                TextView text = (TextView) super.getDropDownView(
                        position,
                        convertView,
                        parent);

                text.setTextColor(Color.rgb(38, 50, 56));
                text.setBackgroundColor(Color.WHITE);
                text.setTextSize(15);
                text.setPadding(24, 20, 24, 20);

                return text;
            }
        };
    }

    // Set Host / HR dropdown
    private void setHostAdapter() {

        ArrayAdapter<String> adapter =
                createProfessionalAdapter(employeeNames);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spHost.setAdapter(adapter);
    }

    // Validate visit form
    private void validateVisitForm() {

        if (visitorId <= 0) {
            showMessage("Please login again.");
            return;
        }

        int organizationPosition =
                spOrganization.getSelectedItemPosition();

        int hostPosition =
                spHost.getSelectedItemPosition();

        if (organizationPosition <= 0 ||
                organizationPosition >= organizationIds.size()) {

            showMessage("Please select an organization.");
            return;
        }

        if (hostPosition <= 0 ||
                hostPosition >= employeeIds.size()) {

            showMessage("Please select a host / HR.");
            return;
        }

        String purpose =
                etVisitPurpose.getText().toString().trim();

        if (purpose.isEmpty()) {

            etVisitPurpose.setError("Enter visit purpose");
            etVisitPurpose.requestFocus();
            return;
        }

        if (purpose.length() > 500) {

            etVisitPurpose.setError(
                    "Maximum 500 characters allowed");
            return;
        }

        String date =
                etVisitDate.getText().toString().trim();

        String time =
                etVisitTime.getText().toString().trim();

        if (date.isEmpty()) {
            showMessage("Please select visit date.");
            return;
        }

        if (time.isEmpty()) {
            showMessage("Please select visit time.");
            return;
        }

        submitVisitRequest(
                organizationIds.get(organizationPosition),
                employeeIds.get(hostPosition),
                purpose,
                date,
                time
        );
    }

    // Submit visit request to PHP API
    private void submitVisitRequest(
            int organizationId,
            int employeeId,
            String purpose,
            String date,
            String time) {

        btnSubmitVisit.setEnabled(false);

        try {

            JSONObject requestData = new JSONObject();

            requestData.put("visitor_id", visitorId);
            requestData.put("organization_id", organizationId);
            requestData.put("employee_id", employeeId);
            requestData.put("visit_purpose", purpose);
            requestData.put("visit_date", date);
            requestData.put("visit_time", time);

            ApiClient.postJson(
                    ApiConfig.SUBMIT_VISIT_URL,
                    requestData,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            runOnUiThread(() -> {

                                btnSubmitVisit.setEnabled(true);

                                if (response.optBoolean(
                                        "success", false)) {

                                    int visitId =
                                            response.optInt("visit_id", 0);

                                    showMessage(
                                            "Visit request submitted successfully. " +
                                                    "Status: Pending. ID: " + visitId
                                    );

                                    finish();

                                } else {

                                    showMessage(
                                            response.optString(
                                                    "message",
                                                    "Unable to submit visit."));
                                }
                            });
                        }

                        @Override
                        public void onError(String error) {

                            runOnUiThread(() -> {

                                btnSubmitVisit.setEnabled(true);

                                showMessage(
                                        "Visit submission failed: " + error);
                            });
                        }
                    }
            );

        } catch (Exception e) {

            btnSubmitVisit.setEnabled(true);

            showMessage(
                    "Unable to prepare visit details: " + e.getMessage());
        }
    }

    // Display message
    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}