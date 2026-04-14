package com.bloodbank.app.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bloodbank.app.R;

import java.util.LinkedHashMap;
import java.util.Map;

public class BloodAvailabilityAdapter extends RecyclerView.Adapter<BloodAvailabilityAdapter.VH> {

    private final Context context;
    private Map<String, Integer> bloodData;

    // Blood type display names
    private static final LinkedHashMap<String, String> BLOOD_LABELS = new LinkedHashMap<>();
    static {
        BLOOD_LABELS.put("A+", "A Positive");
        BLOOD_LABELS.put("A-", "A Negative");
        BLOOD_LABELS.put("B+", "B Positive");
        BLOOD_LABELS.put("B-", "B Negative");
        BLOOD_LABELS.put("AB+", "AB Positive");
        BLOOD_LABELS.put("AB-", "AB Negative");
        BLOOD_LABELS.put("O+", "O Positive");
        BLOOD_LABELS.put("O-", "O Negative");
    }

    // Blood type badge colors
    private static final int[] BT_COLORS = {
        Color.parseColor("#EF5350"), Color.parseColor("#E53935"),
        Color.parseColor("#FF7043"), Color.parseColor("#F4511E"),
        Color.parseColor("#AB47BC"), Color.parseColor("#8E24AA"),
        Color.parseColor("#42A5F5"), Color.parseColor("#1E88E5")
    };

    private final String[] keys;

    public BloodAvailabilityAdapter(Context context, Map<String, Integer> bloodData) {
        this.context = context;
        this.bloodData = bloodData;
        this.keys = BLOOD_LABELS.keySet().toArray(new String[0]);
    }

    public void updateData(Map<String, Integer> newData) {
        this.bloodData = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_blood_availability, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        String bloodType = keys[position];
        int count = bloodData.getOrDefault(bloodType, 0);
        int color = BT_COLORS[position % BT_COLORS.length];

        h.tvBloodType.setText(bloodType);
        h.tvBloodType.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(color));
        h.tvLabel.setText(BLOOD_LABELS.get(bloodType));
        h.tvUnits.setText(count + " donors");

        // Availability indicator
        int indicatorColor = count > 5 ? Color.parseColor("#43A047")
                : count > 0 ? Color.parseColor("#FB8C00")
                : Color.parseColor("#E53935");
        h.vIndicator.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(indicatorColor));
    }

    @Override
    public int getItemCount() {
        return keys.length;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvBloodType, tvLabel, tvUnits;
        View vIndicator;

        VH(@NonNull View itemView) {
            super(itemView);
            tvBloodType = itemView.findViewById(R.id.tv_avail_blood_type);
            tvLabel = itemView.findViewById(R.id.tv_avail_type_label);
            tvUnits = itemView.findViewById(R.id.tv_avail_units);
            vIndicator = itemView.findViewById(R.id.v_avail_indicator);
        }
    }
}
