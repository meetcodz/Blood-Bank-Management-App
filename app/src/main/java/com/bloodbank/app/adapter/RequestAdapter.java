package com.bloodbank.app.adapter;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bloodbank.app.R;
import com.bloodbank.app.model.DonationRequest;
import com.bloodbank.app.utils.Constants;

import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    public interface OnRequestActionListener {
        void onApprove(DonationRequest request);
        void onReject(DonationRequest request);
    }

    private final Context context;
    private List<DonationRequest> requests;
    private final boolean isAdmin;
    private OnRequestActionListener listener;

    public RequestAdapter(Context context, List<DonationRequest> requests, boolean isAdmin) {
        this.context = context;
        this.requests = requests;
        this.isAdmin = isAdmin;
    }

    public void setListener(OnRequestActionListener listener) { this.listener = listener; }

    public void updateList(List<DonationRequest> newList) {
        this.requests = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder h, int position) {
        DonationRequest req = requests.get(position);

        h.tvRequesterName.setText(req.getRequesterName() != null ? req.getRequesterName() : "Unknown");
        h.tvBloodType.setText(req.getBloodType());
        h.tvPatientName.setText("Patient: " + req.getPatientName());
        h.tvHospital.setText("🏥 " + req.getHospital());
        h.tvUnits.setText(req.getUnits() + "u");

        // Relative timestamp
        CharSequence relTime = DateUtils.getRelativeTimeSpanString(
                req.getTimestamp(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
        h.tvTime.setText(relTime);

        // Status badge
        setStatusBadge(h, req.getStatus());
        // Urgency badge
        setUrgencyBadge(h, req.getUrgency());

        // Admin actions
        if (isAdmin && Constants.STATUS_PENDING.equals(req.getStatus())) {
            h.layoutAdminActions.setVisibility(View.VISIBLE);
            h.btnApprove.setOnClickListener(v -> { if (listener != null) listener.onApprove(req); });
            h.btnReject.setOnClickListener(v -> { if (listener != null) listener.onReject(req); });
        } else {
            h.layoutAdminActions.setVisibility(View.GONE);
        }
    }

    private void setStatusBadge(RequestViewHolder h, String status) {
        if (status == null) return;
        switch (status) {
            case Constants.STATUS_APPROVED:
                h.tvStatusBadge.setText("APPROVED");
                h.tvStatusBadge.setTextColor(context.getResources().getColor(R.color.status_approved));
                h.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_approved);
                break;
            case Constants.STATUS_REJECTED:
                h.tvStatusBadge.setText("REJECTED");
                h.tvStatusBadge.setTextColor(context.getResources().getColor(R.color.status_rejected));
                h.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_rejected);
                break;
            default: // pending
                h.tvStatusBadge.setText("PENDING");
                h.tvStatusBadge.setTextColor(context.getResources().getColor(R.color.status_pending));
                h.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_pending);
        }
    }

    private void setUrgencyBadge(RequestViewHolder h, String urgency) {
        if (urgency == null) return;
        h.tvUrgencyBadge.setText(urgency.toUpperCase());
        int color;
        switch (urgency) {
            case Constants.URGENCY_CRITICAL:
                color = context.getResources().getColor(R.color.urgency_critical);
                break;
            case Constants.URGENCY_HIGH:
                color = context.getResources().getColor(R.color.urgency_high);
                break;
            case Constants.URGENCY_MEDIUM:
                color = context.getResources().getColor(R.color.urgency_medium);
                break;
            default:
                color = context.getResources().getColor(R.color.urgency_low);
        }
        h.tvUrgencyBadge.setTextColor(color);
    }

    @Override
    public int getItemCount() {
        return requests != null ? requests.size() : 0;
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvRequesterName, tvTime, tvBloodType, tvPatientName, tvHospital,
                tvUnits, tvStatusBadge, tvUrgencyBadge;
        View layoutAdminActions, btnApprove, btnReject;

        RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequesterName = itemView.findViewById(R.id.tv_requester_name);
            tvTime = itemView.findViewById(R.id.tv_request_time);
            tvBloodType = itemView.findViewById(R.id.tv_req_blood_type);
            tvPatientName = itemView.findViewById(R.id.tv_patient_name);
            tvHospital = itemView.findViewById(R.id.tv_hospital);
            tvUnits = itemView.findViewById(R.id.tv_units);
            tvStatusBadge = itemView.findViewById(R.id.tv_status_badge);
            tvUrgencyBadge = itemView.findViewById(R.id.tv_urgency_badge);
            layoutAdminActions = itemView.findViewById(R.id.layout_req_admin_actions);
            btnApprove = itemView.findViewById(R.id.btn_approve);
            btnReject = itemView.findViewById(R.id.btn_reject);
        }
    }
}
