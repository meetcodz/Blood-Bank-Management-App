package com.bloodbank.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bloodbank.app.model.User;
import com.bloodbank.app.utils.Constants;
import com.bloodbank.app.utils.SharedPrefManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPhone, etAge, etAddress, etPassword, etConfirmPassword;
    private AutoCompleteTextView spinnerBloodType;
    private MaterialButton btnRegister;
    private com.google.android.material.checkbox.MaterialCheckBox cbAdmin;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etAge = findViewById(R.id.et_age);
        spinnerBloodType = findViewById(R.id.spinner_blood_type);
        etAddress = findViewById(R.id.et_address);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        cbAdmin = findViewById(R.id.cb_admin);
        btnRegister = findViewById(R.id.btn_register);

        // Blood type dropdown
        ArrayAdapter<String> btAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Constants.BLOOD_TYPES);
        spinnerBloodType.setAdapter(btAdapter);

        btnRegister.setOnClickListener(v -> registerUser());
        findViewById(R.id.tv_sign_in).setOnClickListener(v -> finish());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name = getText(etName);
        String email = getText(etEmail);
        String phone = getText(etPhone);
        String ageStr = getText(etAge);
        String bloodType = spinnerBloodType.getText().toString().trim();
        String address = getText(etAddress);
        String password = getText(etPassword);
        String confirmPassword = getText(etConfirmPassword);

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || ageStr.isEmpty()
                || bloodType.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, getString(R.string.error_password_mismatch), Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, getString(R.string.error_password_short), Toast.LENGTH_SHORT).show();
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText(getString(R.string.loading));

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    int age = 0;
                    try { age = Integer.parseInt(ageStr); } catch (NumberFormatException ignored) {}

                    String role = cbAdmin.isChecked() ? Constants.ROLE_ADMIN : Constants.ROLE_USER;
                    User user = new User(uid, name, email, phone, bloodType, age, address, role);

                    FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(uid)
                            .setValue(user)
                            .addOnSuccessListener(v -> {
                                SharedPrefManager.getInstance(this).saveUserSession(
                                        uid, role, name, bloodType, email);
                                startActivity(new Intent(this, MainActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                btnRegister.setEnabled(true);
                                btnRegister.setText(getString(R.string.register));
                                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);
                    btnRegister.setText(getString(R.string.register));
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
