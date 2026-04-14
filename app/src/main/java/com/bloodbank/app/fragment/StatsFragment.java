package com.bloodbank.app.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bloodbank.app.R;
import com.bloodbank.app.model.User;
import com.bloodbank.app.utils.Constants;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatsFragment extends Fragment {

    private PieChart pieChart;
    private BarChart barChart;
    private TextView tvMostNeeded, tvTotalDonations, tvActiveDonors;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup container, @Nullable Bundle state) {
        View v = inf.inflate(R.layout.fragment_stats, container, false);
        pieChart = v.findViewById(R.id.pie_chart_blood_type);
        barChart = v.findViewById(R.id.bar_chart_age);
        tvMostNeeded = v.findViewById(R.id.tv_most_needed);
        tvTotalDonations = v.findViewById(R.id.tv_total_donations);
        tvActiveDonors = v.findViewById(R.id.tv_active_donors);
        setupPieChart(); setupBarChart(); loadData();
        return v;
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setDrawEntryLabels(true);
        pieChart.setEntryLabelTextSize(12f);
        pieChart.setEntryLabelColor(Color.WHITE);
        pieChart.getLegend().setEnabled(true);
        pieChart.animateY(1000);
    }

    private void setupBarChart() {
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getXAxis().setGranularity(1f);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisRight().setEnabled(false);
        barChart.animateY(1000);
    }

    private void loadData() {
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Map<String, Integer> bloodCount = new HashMap<>();
                        int[] ageBuckets = new int[4]; // 18-25, 26-35, 36-45, 46+
                        int totalDonors = 0;

                        for (DataSnapshot s : snapshot.getChildren()) {
                            User user = s.getValue(User.class);
                            if (user == null || !Constants.ROLE_USER.equals(user.getRole())) continue;
                            totalDonors++;
                            String bt = user.getBloodType();
                            if (bt != null) bloodCount.merge(bt, 1, Integer::sum);
                            int age = user.getAge();
                            if (age >= 18 && age <= 25) ageBuckets[0]++;
                            else if (age <= 35) ageBuckets[1]++;
                            else if (age <= 45) ageBuckets[2]++;
                            else if (age > 45) ageBuckets[3]++;
                        }

                        tvActiveDonors.setText(String.valueOf(totalDonors));
                        tvTotalDonations.setText(String.valueOf(snapshot.getChildrenCount()));

                        updatePieChart(bloodCount);
                        updateBarChart(ageBuckets);

                        // Most needed = blood type with most requests (use donors distribution for demo)
                        String mostNeeded = bloodCount.entrySet().stream()
                                .max(Map.Entry.comparingByValue())
                                .map(Map.Entry::getKey).orElse("O-");
                        tvMostNeeded.setText(mostNeeded);
                    }
                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void updatePieChart(Map<String, Integer> bloodCount) {
        List<PieEntry> entries = new ArrayList<>();
        int[] colors = {Color.parseColor("#EF5350"), Color.parseColor("#E53935"),
                Color.parseColor("#FF7043"), Color.parseColor("#F4511E"),
                Color.parseColor("#AB47BC"), Color.parseColor("#8E24AA"),
                Color.parseColor("#42A5F5"), Color.parseColor("#1E88E5")};

        int colorIdx = 0;
        List<Integer> usedColors = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : bloodCount.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            usedColors.add(colors[colorIdx % colors.length]);
            colorIdx++;
        }

        if (entries.isEmpty()) return;
        PieDataSet dataSet = new PieDataSet(entries, "Blood Types");
        dataSet.setColors(usedColors);
        dataSet.setValueTextSize(11f);
        dataSet.setValueTextColor(Color.WHITE);
        pieChart.setData(new PieData(dataSet));
        pieChart.invalidate();
    }

    private void updateBarChart(int[] ageBuckets) {
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < ageBuckets.length; i++) entries.add(new BarEntry(i, ageBuckets[i]));

        BarDataSet dataSet = new BarDataSet(entries, "Age Ranges");
        dataSet.setColor(Color.parseColor("#C62828"));
        dataSet.setValueTextSize(11f);

        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(
                new String[]{"18-25", "26-35", "36-45", "46+"}));

        barChart.setData(new BarData(dataSet));
        barChart.invalidate();
    }
}
