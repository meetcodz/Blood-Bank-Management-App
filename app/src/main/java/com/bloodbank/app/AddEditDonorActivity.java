package com.bloodbank.app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bloodbank.app.model.User;
import com.bloodbank.app.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AddEditDonorActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPhone, etAge, etAddress, etLastDonation;
    private AutoCompleteTextView spinnerBloodType;
    private MaterialButton btnSave;
    private String editDonorId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_donor);

        etName = findViewById(R.id.et_donor_name);
        etEmail = findViewById(R.id.et_donor_email);
        etPhone = findViewById(R.id.et_donor_phone);
        etAge = findViewById(R.id.et_donor_age);
        spinnerBloodType = findViewById(R.id.spinner_donor_blood_type);
        etAddress = findViewById(R.id.et_donor_address);
        etLastDonation = findViewById(R.id.et_last_donation);
        btnSave = findViewById(R.id.btn_save_donor);

        spinnerBloodType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Constants.BLOOD_TYPES));

        editDonorId = getIntent().getStringExtra(Constants.EXTRA_DONOR_ID);
        if (editDonorId != null) {
            // Edit mode: load existing data
            ((android.widget.TextView) findViewById(R.id.tv_form_title)).setText(getString(R.string.edit_donor));
            loadDonorData(editDonorId);
        }

        btnSave.setOnClickListener(v -> saveDonor());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void loadDonorData(String uid) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot s) {
                        etName.setText(s.child("name").getValue(String.class));
                        etEmail.setText(s.child("email").getValue(String.class));
                        etPhone.setText(s.child("phone").getValue(String.class));
                        Integer age = s.child("age").getValue(Integer.class);
                        if (age != null) etAge.setText(String.valueOf(age));
                        spinnerBloodType.setText(s.child("bloodType").getValue(String.class), false);
                        etAddress.setText(s.child("address").getValue(String.class));
                        etLastDonation.setText(s.child("lastDonationDate").getValue(String.class));
                    }
                    @Override public void onCancelled(DatabaseError e) {}
                });
    }

    private void saveDonor() {
        String name = getT(etName), email = getT(etEmail), phone = getT(etPhone);
        String ageStr = getT(etAge), bloodType = spinnerBloodType.getText().toString().trim();
        String address = getT(etAddress), lastDonation = getT(etLastDonation);

        if (name.isEmpty() || phone.isEmpty() || bloodType.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        int age = 0;
        try { age = Integer.parseInt(ageStr); } catch (NumberFormatException ignored) {}

        btnSave.setEnabled(false);
        btnSave.setText(getString(R.string.loading));

        if (editDonorId != null) {
            // Update existing
            FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(editDonorId)
                    .child("name").setValue(name);
            FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(editDonorId)
                    .child("phone").setValue(phone);
            FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(editDonorId)
                    .child("age").setValue(age);
            FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(editDonorId)
                    .child("bloodType").setValue(bloodType);
            FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(editDonorId)
                    .child("address").setValue(address);
            FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(editDonorId)
                    .child("lastDonationDate").setValue(lastDonation)
                    .addOnSuccessListener(v -> { Toast.makeText(this, "Donor updated!", Toast.LENGTH_SHORT).show(); finish(); })
                    .addOnFailureListener(e -> { btnSave.setEnabled(true); btnSave.setText(getString(R.string.save)); });
        } else {
            // New donor
            String key = FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).push().getKey();
            if (key == null) { btnSave.setEnabled(true); return; }
            User user = new User(key, name, email, phone, bloodType, age, address, Constants.ROLE_USER);
            user.setLastDonationDate(lastDonation);
            FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(key).setValue(user)
                    .addOnSuccessListener(v -> { Toast.makeText(this, "Donor added!", Toast.LENGTH_SHORT).show(); finish(); })
                    .addOnFailureListener(e -> { btnSave.setEnabled(true); btnSave.setText(getString(R.string.save));
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show(); });
        }
    }

    private String getT(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
