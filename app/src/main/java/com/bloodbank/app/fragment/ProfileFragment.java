package com.bloodbank.app.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bloodbank.app.LoginActivity;
import com.bloodbank.app.R;
import com.bloodbank.app.utils.Constants;
import com.bloodbank.app.utils.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle state) {
        View v = inf.inflate(R.layout.fragment_profile, container, false);

        TextView tvName = v.findViewById(R.id.tv_profile_name);
        TextView tvBloodType = v.findViewById(R.id.tv_profile_blood_type);
        TextView tvEmail = v.findViewById(R.id.tv_profile_email);
        TextView tvPhone = v.findViewById(R.id.tv_profile_phone);
        TextView tvAge = v.findViewById(R.id.tv_profile_age);
        TextView tvTimesDonated = v.findViewById(R.id.tv_times_donated);
        TextView tvLastDonation = v.findViewById(R.id.tv_last_donation);

        SharedPrefManager prefs = SharedPrefManager.getInstance(requireContext());
        String uid = prefs.getUserId();

        // Load from Firebase
        if (uid != null) {
            FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(uid)
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot s) {
                            tvName.setText(s.child("name").getValue(String.class));
                            tvBloodType.setText(s.child("bloodType").getValue(String.class));
                            tvEmail.setText(s.child("email").getValue(String.class));
                            tvPhone.setText(s.child("phone").getValue(String.class));
                            Integer age = s.child("age").getValue(Integer.class);
                            tvAge.setText(age != null ? age + " years" : "N/A");
                            Integer times = s.child("timesDonated").getValue(Integer.class);
                            tvTimesDonated.setText(times != null ? String.valueOf(times) : "0");
                            String last = s.child("lastDonationDate").getValue(String.class);
                            tvLastDonation.setText(last != null && !last.isEmpty() ? last : "Never");
                        }
                        @Override public void onCancelled(@NonNull DatabaseError e) {}
                    });
        }

        v.findViewById(R.id.btn_logout).setOnClickListener(btn -> {
            FirebaseAuth.getInstance().signOut();
            SharedPrefManager.getInstance(requireContext()).clearSession();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        v.findViewById(R.id.btn_add_donation).setOnClickListener(btn -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Record Donation")
                    .setMessage("Did you donate blood today? This will update your profile stats.")
                    .setPositiveButton("Yes, Record it!", (dialog, which) -> recordDonation(uid))
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        v.findViewById(R.id.btn_edit_profile).setOnClickListener(btn ->
                Toast.makeText(requireContext(), "Edit profile coming soon!", Toast.LENGTH_SHORT).show());

        return v;
    }

    private void recordDonation(String uid) {
        if (uid == null) return;
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot s) {
                        Integer currentTimes = s.child("timesDonated").getValue(Integer.class);
                        if (currentTimes == null) currentTimes = 0;
                        int newTimes = currentTimes + 1;
                        String newDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

                        s.getRef().child("timesDonated").setValue(newTimes);
                        s.getRef().child("lastDonationDate").setValue(newDate)
                                .addOnSuccessListener(v -> {
                                    if (getContext() != null) {
                                        Toast.makeText(getContext(), "Donation recorded successfully!", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                    @Override public void onCancelled(@NonNull DatabaseError e) {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Failed to record donation", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}
