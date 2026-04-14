package com.bloodbank.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bloodbank.app.R;
import com.bloodbank.app.model.User;

import java.util.List;

public class DonorAdapter extends RecyclerView.Adapter<DonorAdapter.DonorViewHolder> {

    public interface OnDonorActionListener {
        void onEdit(User user);
        void onDelete(User user);
    }

    private final Context context;
    private List<User> donors;
    private final boolean isAdmin;
    private OnDonorActionListener listener;

    public DonorAdapter(Context context, List<User> donors, boolean isAdmin) {
        this.context = context;
        this.donors = donors;
        this.isAdmin = isAdmin;
    }

    public void setListener(OnDonorActionListener listener) {
        this.listener = listener;
    }

    public void updateList(List<User> newList) {
        this.donors = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DonorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_donor, parent, false);
        return new DonorViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DonorViewHolder h, int position) {
        User user = donors.get(position);
        h.tvBloodType.setText(user.getBloodType());
        h.tvName.setText(user.getName());
        h.tvPhone.setText(user.getPhone() != null ? user.getPhone() : "N/A");
        h.tvAge.setText("Age: " + user.getAge());
        String lastDonation = user.getLastDonationDate();
        h.tvLastDonated.setText("Last: " + (lastDonation != null && !lastDonation.isEmpty() ? lastDonation : "Never"));

        if (isAdmin) {
            h.layoutAdminActions.setVisibility(View.VISIBLE);
            h.btnEdit.setOnClickListener(v -> { if (listener != null) listener.onEdit(user); });
            h.btnDelete.setOnClickListener(v -> { if (listener != null) listener.onDelete(user); });
        } else {
            h.layoutAdminActions.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return donors != null ? donors.size() : 0;
    }

    static class DonorViewHolder extends RecyclerView.ViewHolder {
        TextView tvBloodType, tvName, tvPhone, tvAge, tvLastDonated;
        View layoutAdminActions;
        ImageButton btnEdit, btnDelete;

        DonorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBloodType = itemView.findViewById(R.id.tv_blood_type);
            tvName = itemView.findViewById(R.id.tv_donor_name);
            tvPhone = itemView.findViewById(R.id.tv_donor_phone);
            tvAge = itemView.findViewById(R.id.tv_donor_age);
            tvLastDonated = itemView.findViewById(R.id.tv_donor_last_donated);
            layoutAdminActions = itemView.findViewById(R.id.layout_admin_actions);
            btnEdit = itemView.findViewById(R.id.btn_edit_donor);
            btnDelete = itemView.findViewById(R.id.btn_delete_donor);
        }
    }
}
