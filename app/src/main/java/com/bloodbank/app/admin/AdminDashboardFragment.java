package com.bloodbank.app.admin;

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

import com.bloodbank.app.AddEditDonorActivity;
import com.bloodbank.app.R;
import com.bloodbank.app.adapter.RequestAdapter;
import com.bloodbank.app.model.DonationRequest;
import com.bloodbank.app.utils.Constants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardFragment extends Fragment {

    private TextView tvKpiDonors, tvKpiPending, tvKpiUnits;
    private RecyclerView rvRecentActivity;
    private RequestAdapter requestAdapter;
    private final List<DonationRequest> recentRequests = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle s) {
        View v = inf.inflate(R.layout.fragment_admin_dashboard, c, false);

        tvKpiDonors = v.findViewById(R.id.tv_kpi_donors);
        tvKpiPending = v.findViewById(R.id.tv_kpi_pending);
        tvKpiUnits = v.findViewById(R.id.tv_kpi_units);
        rvRecentActivity = v.findViewById(R.id.rv_recent_activity);

        requestAdapter = new RequestAdapter(requireContext(), recentRequests, true);
        rvRecentActivity.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRecentActivity.setAdapter(requestAdapter);
        rvRecentActivity.setNestedScrollingEnabled(false);

        v.findViewById(R.id.btn_add_donor_quick).setOnClickListener(btn ->
                startActivity(new Intent(requireContext(), AddEditDonorActivity.class)));

        v.findViewById(R.id.btn_view_requests_quick).setOnClickListener(btn -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.admin_fragment_container, new AdminRequestsFragment()).commit();
            }
        });

        loadKPIs();
        return v;
    }

    private void loadKPIs() {
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        long donors = 0;
                        for (DataSnapshot s : snapshot.getChildren()) {
                            if (Constants.ROLE_USER.equals(s.child("role").getValue(String.class))) donors++;
                        }
                        tvKpiDonors.setText(String.valueOf(donors));
                    }
                    @Override public void onCancelled(@NonNull DatabaseError e) {}
                });

        FirebaseDatabase.getInstance().getReference(Constants.DB_DONATION_REQUESTS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        long pending = 0, total = snapshot.getChildrenCount();
                        recentRequests.clear();
                        int count = 0;
                        for (DataSnapshot s : snapshot.getChildren()) {
                            DonationRequest req = s.getValue(DonationRequest.class);
                            if (req == null) continue;
                            if (Constants.STATUS_PENDING.equals(req.getStatus())) pending++;
                            if (count++ < 5) recentRequests.add(0, req);
                        }
                        tvKpiPending.setText(String.valueOf(pending));
                        tvKpiUnits.setText(String.valueOf(total));
                        requestAdapter.notifyDataSetChanged();
                    }
                    @Override public void onCancelled(@NonNull DatabaseError e) {}
                });
    }
}
