package com.bloodbank.app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bloodbank.app.model.DonationRequest;
import com.bloodbank.app.utils.Constants;
import com.bloodbank.app.utils.SharedPrefManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.FirebaseDatabase;

public class AddRequestActivity extends AppCompatActivity {

    private TextInputEditText etPatientName, etRequesterName, etUnits, etHospital, etNotes;
    private AutoCompleteTextView spinnerBloodType, spinnerUrgency;
    private MaterialButton btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_request);

        etPatientName = findViewById(R.id.et_patient_name);
        etRequesterName = findViewById(R.id.et_requester_name);
        etUnits = findViewById(R.id.et_units);
        etHospital = findViewById(R.id.et_hospital);
        etNotes = findViewById(R.id.et_notes);
        spinnerBloodType = findViewById(R.id.spinner_blood_type);
        spinnerUrgency = findViewById(R.id.spinner_urgency);
        btnSubmit = findViewById(R.id.btn_submit_request);

        spinnerBloodType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Constants.BLOOD_TYPES));
        spinnerUrgency.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line,
                new String[]{Constants.URGENCY_LOW, Constants.URGENCY_MEDIUM,
                        Constants.URGENCY_HIGH, Constants.URGENCY_CRITICAL}));

        btnSubmit.setOnClickListener(v -> submitRequest());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void submitRequest() {
        String patientName = getText(etPatientName);
        String requesterName = getText(etRequesterName);
        String unitsStr = getText(etUnits);
        String hospital = getText(etHospital);
        String notes = getText(etNotes);
        String bloodType = spinnerBloodType.getText().toString().trim();
        String urgency = spinnerUrgency.getText().toString().trim();

        if (patientName.isEmpty() || requesterName.isEmpty() || hospital.isEmpty()
                || bloodType.isEmpty() || urgency.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        int units = 1;
        try { units = Integer.parseInt(unitsStr); } catch (NumberFormatException ignored) {}

        SharedPrefManager prefs = SharedPrefManager.getInstance(this);
        String uid = prefs.getUserId();

        DonationRequest request = new DonationRequest(
                uid, requesterName, patientName, bloodType, units, hospital, urgency, notes);

        btnSubmit.setEnabled(false);
        btnSubmit.setText(getString(R.string.loading));

        String key = FirebaseDatabase.getInstance()
                .getReference(Constants.DB_DONATION_REQUESTS).push().getKey();

        if (key != null) {
            request.setRequestId(key);
            FirebaseDatabase.getInstance()
                    .getReference(Constants.DB_DONATION_REQUESTS).child(key)
                    .setValue(request)
                    .addOnSuccessListener(v -> {
                        Toast.makeText(this, "Request submitted successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText(getString(R.string.submit_request));
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
