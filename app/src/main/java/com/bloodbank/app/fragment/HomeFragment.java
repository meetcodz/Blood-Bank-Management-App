package com.bloodbank.app.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bloodbank.app.AddRequestActivity;
import com.bloodbank.app.R;
import com.bloodbank.app.adapter.BloodAvailabilityAdapter;
import com.bloodbank.app.adapter.RequestAdapter;
import com.bloodbank.app.model.DonationRequest;
import com.bloodbank.app.utils.Constants;
import com.bloodbank.app.utils.SharedPrefManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {

    private TextView tvUserName, tvBloodTypeBadge, tvTotalDonors, tvBloodUnits, tvPendingRequests, tvViewAll;
    private RecyclerView rvRecentRequests;
    private RequestAdapter requestAdapter;
    private BloodAvailabilityAdapter availabilityAdapter;
    private final List<DonationRequest> requestList = new ArrayList<>();
    private final Map<String, Integer> bloodData = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        tvUserName = v.findViewById(R.id.tv_user_name);
        tvBloodTypeBadge = v.findViewById(R.id.tv_blood_type_badge);
        tvTotalDonors = v.findViewById(R.id.tv_total_donors);
        tvBloodUnits = v.findViewById(R.id.tv_blood_units);
        tvPendingRequests = v.findViewById(R.id.tv_pending_requests);
        tvViewAll = v.findViewById(R.id.tv_view_all);
        rvRecentRequests = v.findViewById(R.id.rv_recent_requests);

        SharedPrefManager prefs = SharedPrefManager.getInstance(requireContext());
        tvUserName.setText(prefs.getUserName());
        tvBloodTypeBadge.setText(prefs.getUserBloodType().isEmpty() ? "N/A" : prefs.getUserBloodType());

        requestAdapter = new RequestAdapter(requireContext(), requestList, false);
        rvRecentRequests.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRecentRequests.setAdapter(requestAdapter);
        rvRecentRequests.setNestedScrollingEnabled(false);

        // Blood availability grid
        RecyclerView rvAvailability = v.findViewById(R.id.rv_blood_availability);
        if (rvAvailability != null) {
            availabilityAdapter = new BloodAvailabilityAdapter(requireContext(), bloodData);
            rvAvailability.setLayoutManager(new LinearLayoutManager(requireContext()));
            rvAvailability.setAdapter(availabilityAdapter);
            rvAvailability.setNestedScrollingEnabled(false);
        }

        FloatingActionButton fab = v.findViewById(R.id.fab_add_request);
        fab.setOnClickListener(btn -> startActivity(new Intent(requireContext(), AddRequestActivity.class)));

        tvViewAll.setOnClickListener(btn -> {
            // Switch bottom nav to Requests tab
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new RequestsFragment()).commit();
            }
        });

        loadStats();
        loadRecentRequests();
        loadBloodAvailability();
        return v;
    }

    private void loadStats() {
        // Count donors
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        long count = 0;
                        for (DataSnapshot s : snapshot.getChildren()) {
                            String role = s.child("role").getValue(String.class);
                            if (Constants.ROLE_USER.equals(role)) count++;
                        }
                        tvTotalDonors.setText(String.valueOf(count));
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });

        // Count pending requests
        FirebaseDatabase.getInstance().getReference(Constants.DB_DONATION_REQUESTS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        long pending = 0, total = snapshot.getChildrenCount();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            String status = s.child("status").getValue(String.class);
                            if (Constants.STATUS_PENDING.equals(status)) pending++;
                        }
                        tvPendingRequests.setText(String.valueOf(pending));
                        tvBloodUnits.setText(String.valueOf(total));
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadRecentRequests() {
        FirebaseDatabase.getInstance().getReference(Constants.DB_DONATION_REQUESTS)
                .limitToLast(5)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        requestList.clear();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            DonationRequest req = s.getValue(DonationRequest.class);
                            if (req != null) requestList.add(0, req); // newest first
                        }
                        requestAdapter.notifyDataSetChanged();
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void loadBloodAvailability() {
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        bloodData.clear();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            if (!Constants.ROLE_USER.equals(s.child("role").getValue(String.class))) continue;
                            String bt = s.child("bloodType").getValue(String.class);
                            if (bt != null) bloodData.merge(bt, 1, Integer::sum);
                        }
                        if (availabilityAdapter != null) availabilityAdapter.updateData(bloodData);
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}
