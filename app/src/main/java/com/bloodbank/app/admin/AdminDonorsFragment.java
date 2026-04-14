package com.bloodbank.app.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bloodbank.app.AddEditDonorActivity;
import com.bloodbank.app.R;
import com.bloodbank.app.adapter.DonorAdapter;
import com.bloodbank.app.model.User;
import com.bloodbank.app.utils.Constants;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminDonorsFragment extends Fragment {

    private RecyclerView rvDonors;
    private SwipeRefreshLayout swipeRefresh;
    private DonorAdapter adapter;
    private final List<User> allDonors = new ArrayList<>();
    private final List<User> filtered = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle s) {
        View v = inf.inflate(R.layout.fragment_admin_donors, c, false);
        rvDonors = v.findViewById(R.id.rv_admin_donors);
        swipeRefresh = v.findViewById(R.id.admin_donors_swipe_refresh);

        adapter = new DonorAdapter(requireContext(), filtered, true);
        adapter.setListener(new DonorAdapter.OnDonorActionListener() {
            @Override
            public void onEdit(User user) {
                Intent intent = new Intent(requireContext(), AddEditDonorActivity.class);
                intent.putExtra(Constants.EXTRA_DONOR_ID, user.getUid());
                startActivity(intent);
            }
            @Override
            public void onDelete(User user) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Delete Donor")
                        .setMessage("Are you sure you want to delete " + user.getName() + "?")
                        .setPositiveButton("Delete", (dialog, which) -> deleteDonor(user))
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        rvDonors.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvDonors.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::loadDonors);

        TextInputEditText etSearch = v.findViewById(R.id.et_search_donors);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterDonors(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        v.findViewById(R.id.fab_add_donor).setOnClickListener(btn ->
                startActivity(new Intent(requireContext(), AddEditDonorActivity.class)));

        loadDonors();
        return v;
    }

    private void loadDonors() {
        swipeRefresh.setRefreshing(true);
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        allDonors.clear();
                        for (DataSnapshot s : snapshot.getChildren()) {
                            User user = s.getValue(User.class);
                            if (user != null && Constants.ROLE_USER.equals(user.getRole()))
                                allDonors.add(user);
                        }
                        filterDonors("");
                        swipeRefresh.setRefreshing(false);
                    }
                    @Override public void onCancelled(@NonNull DatabaseError e) { swipeRefresh.setRefreshing(false); }
                });
    }

    private void filterDonors(String query) {
        filtered.clear();
        for (User u : allDonors) {
            if (query.isEmpty() || (u.getName() != null && u.getName().toLowerCase().contains(query.toLowerCase())))
                filtered.add(u);
        }
        adapter.updateList(filtered);
    }

    private void deleteDonor(User user) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS).child(user.getUid())
                .removeValue()
                .addOnSuccessListener(v -> Toast.makeText(requireContext(), "Donor deleted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
