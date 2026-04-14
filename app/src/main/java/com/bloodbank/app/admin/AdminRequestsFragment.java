package com.bloodbank.app.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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

public class AdminRequestsFragment extends Fragment {

    private RecyclerView rvRequests;
    private SwipeRefreshLayout swipeRefresh;
    private RequestAdapter adapter;
    private final List<DonationRequest> allRequests = new ArrayList<>();
    private final List<DonationRequest> filtered = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle s) {
        View v = inf.inflate(R.layout.fragment_admin_requests, c, false);
        rvRequests = v.findViewById(R.id.rv_admin_requests);
        swipeRefresh = v.findViewById(R.id.admin_requests_swipe_refresh);

        adapter = new RequestAdapter(requireContext(), filtered, true);
        adapter.setListener(new RequestAdapter.OnRequestActionListener() {
            @Override
            public void onApprove(DonationRequest request) { updateStatus(request, Constants.STATUS_APPROVED); }
            @Override
            public void onReject(DonationRequest request) { updateStatus(request, Constants.STATUS_REJECTED); }
        });

        rvRequests.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRequests.setAdapter(adapter);
        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadRequests);

        v.findViewById(R.id.chip_admin_all).setOnClickListener(btn -> applyFilter("all"));
        v.findViewById(R.id.chip_admin_pending).setOnClickListener(btn -> applyFilter(Constants.STATUS_PENDING));
        v.findViewById(R.id.chip_admin_approved).setOnClickListener(btn -> applyFilter(Constants.STATUS_APPROVED));
        v.findViewById(R.id.chip_admin_rejected).setOnClickListener(btn -> applyFilter(Constants.STATUS_REJECTED));

        loadRequests();
        return v;
    }

    private void loadRequests() {
        swipeRefresh.setRefreshing(true);
        FirebaseDatabase.getInstance().getReference(Constants.DB_DONATION_REQUESTS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        allRequests.clear();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            DonationRequest req = s.getValue(DonationRequest.class);
                            if (req != null) allRequests.add(0, req);
                        }
                        applyFilter("all");
                        swipeRefresh.setRefreshing(false);
                    }
                    @Override public void onCancelled(@NonNull DatabaseError e) { swipeRefresh.setRefreshing(false); }
                });
    }

    private void applyFilter(String filter) {
        filtered.clear();
        for (DonationRequest r : allRequests) {
            if ("all".equals(filter) || filter.equals(r.getStatus())) filtered.add(r);
        }
        adapter.updateList(filtered);
    }

    private void updateStatus(DonationRequest request, String newStatus) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_DONATION_REQUESTS)
                .child(request.getRequestId()).child("status").setValue(newStatus)
                .addOnSuccessListener(v -> Toast.makeText(requireContext(),
                        "Request " + newStatus, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(requireContext(),
                        e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
