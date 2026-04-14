package com.bloodbank.app.admin;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bloodbank.app.R;
import com.bloodbank.app.model.User;
import com.bloodbank.app.utils.Constants;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminAnalyticsFragment extends Fragment {

    private PieChart adminPieChart;
    private BarChart adminBarChart;
    private LineChart adminLineChart;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle s) {
        View v = inf.inflate(R.layout.fragment_admin_analytics, c, false);
        adminPieChart = v.findViewById(R.id.admin_pie_chart);
        adminBarChart = v.findViewById(R.id.admin_bar_chart);
        adminLineChart = v.findViewById(R.id.admin_line_chart);
        setupCharts(); loadAnalytics();
        return v;
    }

    private void setupCharts() {
        adminPieChart.getDescription().setEnabled(false);
        adminPieChart.setDrawHoleEnabled(true);
        adminPieChart.setHoleRadius(38f);
        adminPieChart.setEntryLabelTextSize(11f);
        adminPieChart.animateY(800);

        adminBarChart.getDescription().setEnabled(false);
        adminBarChart.setDrawGridBackground(false);
        adminBarChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        adminBarChart.getAxisRight().setEnabled(false);
        adminBarChart.animateY(800);

        adminLineChart.getDescription().setEnabled(false);
        adminLineChart.setDrawGridBackground(false);
        adminLineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        adminLineChart.getAxisRight().setEnabled(false);
        adminLineChart.animateY(800);
    }

    private void loadAnalytics() {
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Map<String, Integer> bloodCount = new HashMap<>();
                        int[] ageBuckets = new int[4];
                        for (DataSnapshot s : snapshot.getChildren()) {
                            User user = s.getValue(User.class);
                            if (user == null || !Constants.ROLE_USER.equals(user.getRole())) continue;
                            String bt = user.getBloodType();
                            if (bt != null) bloodCount.merge(bt, 1, Integer::sum);
                            int age = user.getAge();
                            if (age >= 18 && age <= 25) ageBuckets[0]++;
                            else if (age <= 35) ageBuckets[1]++;
                            else if (age <= 45) ageBuckets[2]++;
                            else if (age > 45) ageBuckets[3]++;
                        }
                        updatePie(bloodCount);
                        updateBar(ageBuckets);
                        setupDemoLineChart();
                    }
                    @Override public void onCancelled(@NonNull DatabaseError e) {}
                });
    }

    private void updatePie(Map<String, Integer> bloodCount) {
        List<PieEntry> entries = new ArrayList<>();
        int[] colors = {0xFFEF5350, 0xFFE53935, 0xFFFF7043, 0xFFF4511E,
                0xFFAB47BC, 0xFF8E24AA, 0xFF42A5F5, 0xFF1E88E5};
        List<Integer> usedColors = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Integer> entry : bloodCount.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            usedColors.add(colors[i++ % colors.length]);
        }
        if (entries.isEmpty()) return;
        PieDataSet ds = new PieDataSet(entries, "Blood Types");
        ds.setColors(usedColors);
        ds.setValueTextColor(Color.WHITE);
        ds.setValueTextSize(11f);
        adminPieChart.setData(new PieData(ds));
        adminPieChart.invalidate();
    }

    private void updateBar(int[] ageBuckets) {
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < ageBuckets.length; i++) entries.add(new BarEntry(i, ageBuckets[i]));
        BarDataSet ds = new BarDataSet(entries, "Donors");
        ds.setColor(Color.parseColor("#C62828"));
        ds.setValueTextSize(11f);
        adminBarChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(
                new String[]{"18-25", "26-35", "36-45", "46+"}));
        adminBarChart.setData(new BarData(ds));
        adminBarChart.invalidate();
    }

    private void setupDemoLineChart() {
        float[] monthly = {3, 7, 5, 12, 9, 15, 11, 18, 14, 20, 16, 22};
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        List<Entry> lineEntries = new ArrayList<>();
        for (int i = 0; i < monthly.length; i++) {
            lineEntries.add(new Entry(i, monthly[i]));
        }

        LineDataSet lineDs = new LineDataSet(lineEntries, "Monthly Donations");
        lineDs.setColor(Color.parseColor("#C62828"));
        lineDs.setCircleColor(Color.parseColor("#C62828"));
        lineDs.setCircleHoleColor(Color.WHITE);
        lineDs.setLineWidth(2.5f);
        lineDs.setCircleRadius(5f);
        lineDs.setCircleHoleRadius(2.5f);
        lineDs.setDrawFilled(true);
        lineDs.setFillAlpha(60);
        lineDs.setFillColor(Color.parseColor("#C62828"));
        lineDs.setDrawValues(true);
        lineDs.setValueTextSize(9f);
        lineDs.setValueTextColor(Color.parseColor("#555555"));
        lineDs.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        lineDs.setCubicIntensity(0.2f);

        XAxis xAxis = adminLineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(6, true);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(months));
        xAxis.setDrawGridLines(false);
        xAxis.setTextSize(10f);

        adminLineChart.getAxisLeft().setDrawGridLines(true);
        adminLineChart.getAxisLeft().setGridColor(Color.parseColor("#EEEEEE"));
        adminLineChart.getAxisLeft().setAxisMinimum(0f);
        adminLineChart.getAxisLeft().setTextSize(10f);
        adminLineChart.getAxisRight().setEnabled(false);
        adminLineChart.getLegend().setEnabled(false);
        adminLineChart.getDescription().setEnabled(false);
        adminLineChart.setExtraBottomOffset(8f);
        adminLineChart.setData(new LineData(lineDs));
        adminLineChart.invalidate();
        adminLineChart.animateX(1000);
    }
}

