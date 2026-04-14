package com.bloodbank.app.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bloodbank.app.AddRequestActivity;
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

public class RequestsFragment extends Fragment {

    private RecyclerView rvRequests;
    private SwipeRefreshLayout swipeRefresh;
    private RequestAdapter adapter;
    private final List<DonationRequest> allRequests = new ArrayList<>();
    private final List<DonationRequest> filtered = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_requests, container, false);

        rvRequests = v.findViewById(R.id.rv_requests);
        swipeRefresh = v.findViewById(R.id.swipe_refresh);

        adapter = new RequestAdapter(requireContext(), filtered, false);
        rvRequests.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRequests.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadRequests);

        v.findViewById(R.id.fab_add_request).setOnClickListener(btn ->
                startActivity(new Intent(requireContext(), AddRequestActivity.class)));

        // Chip filters
        v.findViewById(R.id.chip_all).setOnClickListener(btn -> applyFilter("all"));
        v.findViewById(R.id.chip_critical).setOnClickListener(btn -> applyFilter("critical"));
        v.findViewById(R.id.chip_high).setOnClickListener(btn -> applyFilter("high"));
        v.findViewById(R.id.chip_pending).setOnClickListener(btn -> applyFilter("pending"));
        v.findViewById(R.id.chip_approved).setOnClickListener(btn -> applyFilter("approved"));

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
                    @Override public void onCancelled(@NonNull DatabaseError error) {
                        swipeRefresh.setRefreshing(false);
                    }
                });
    }

    private void applyFilter(String filter) {
        filtered.clear();
        for (DonationRequest req : allRequests) {
            if ("all".equals(filter)) {
                filtered.add(req);
            } else if ("pending".equals(filter) && Constants.STATUS_PENDING.equals(req.getStatus())) {
                filtered.add(req);
            } else if ("approved".equals(filter) && Constants.STATUS_APPROVED.equals(req.getStatus())) {
                filtered.add(req);
            } else if (filter.equalsIgnoreCase(req.getUrgency())) {
                filtered.add(req);
            }
        }
        adapter.updateList(filtered);
    }
}
