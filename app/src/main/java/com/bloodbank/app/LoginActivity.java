package com.bloodbank.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bloodbank.app.utils.Constants;
import com.bloodbank.app.utils.SharedPrefManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TabLayout tabLayout;
    private LinearLayout layoutRegisterLink;
    private FirebaseAuth mAuth;
    private boolean isAdminTab = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tabLayout = findViewById(R.id.tab_layout);
        layoutRegisterLink = findViewById(R.id.layout_register_link);

        // Add tabs
        tabLayout.addTab(tabLayout.newTab().setText("User Login"));
        tabLayout.addTab(tabLayout.newTab().setText("Admin Login"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isAdminTab = tab.getPosition() == 1;
                layoutRegisterLink.setVisibility(isAdminTab ? View.GONE : View.VISIBLE);
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        btnLogin.setOnClickListener(v -> loginUser());

        layoutRegisterLink.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        findViewById(R.id.tv_forgot_password).setOnClickListener(v -> sendPasswordReset());
    }

    private void loginUser() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText(getString(R.string.loading));

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    fetchUserRole(uid);
                })
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    btnLogin.setText(getString(R.string.login));
                    Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void fetchUserRole(String uid) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        String role = snapshot.child("role").getValue(String.class);
                        String name = snapshot.child("name").getValue(String.class);
                        String bloodType = snapshot.child("bloodType").getValue(String.class);
                        String email = snapshot.child("email").getValue(String.class);

                        if (role == null) role = Constants.ROLE_USER;

                        SharedPrefManager.getInstance(LoginActivity.this)
                                .saveUserSession(uid, role, name != null ? name : "",
                                        bloodType != null ? bloodType : "", email != null ? email : "");

                        // Validate tab matches role
                        if (isAdminTab && !Constants.ROLE_ADMIN.equals(role)) {
                            mAuth.signOut();
                            btnLogin.setEnabled(true);
                            btnLogin.setText(getString(R.string.login));
                            Toast.makeText(LoginActivity.this, "Not an admin account.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (!isAdminTab && Constants.ROLE_ADMIN.equals(role)) {
                            mAuth.signOut();
                            btnLogin.setEnabled(true);
                            btnLogin.setText(getString(R.string.login));
                            Toast.makeText(LoginActivity.this, "Please use Admin Login tab.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        navigateToMain(role);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        btnLogin.setEnabled(true);
                        btnLogin.setText(getString(R.string.login));
                        Toast.makeText(LoginActivity.this, getString(R.string.error_generic), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void navigateToMain(String role) {
        Intent intent;
        if (Constants.ROLE_ADMIN.equals(role)) {
            intent = new Intent(this, AdminActivity.class);
        } else {
            intent = new Intent(this, MainActivity.class);
        }
        startActivity(intent);
        finish();
    }

    private void sendPasswordReset() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        if (email.isEmpty()) {
            Toast.makeText(this, "Enter your email first", Toast.LENGTH_SHORT).show();
            return;
        }
        mAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> Toast.makeText(this, "Reset email sent!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
