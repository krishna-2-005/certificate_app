package com.myfirstapp.certificateapp;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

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
import com.github.mikephil.charting.utils.ColorTemplate;
import com.myfirstapp.certificateapp.databinding.FragmentAdminDashboardBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminDashboardFragment extends Fragment {

    private enum AnalyticsMode {
        STATUS,
        CATEGORY
    }

    private static final String[] CHART_OPTIONS = new String[]{"Pie Chart", "Bar Chart"};

    private FragmentAdminDashboardBinding binding;
    private DatabaseHelper dbHelper;
    private AnalyticsMode analyticsMode = AnalyticsMode.STATUS;
    private String selectedChartType = CHART_OPTIONS[0];

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        dbHelper = DatabaseHelper.getInstance(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        populateStats();
        updateChart();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupAnalyticsControls();
    }

    private void populateStats() {
        if (binding == null) {
            return;
        }
        binding.tvTotalCertificates.setText(String.valueOf(dbHelper.getTotalCertificateCount()));
        binding.tvPendingCertificates.setText(String.valueOf(dbHelper.getTotalCertificateCountByStatus("Pending")));
        binding.tvVerifiedCertificates.setText(String.valueOf(dbHelper.getTotalCertificateCountByStatus("Verified")));
        binding.tvRejectedCertificates.setText(String.valueOf(dbHelper.getTotalCertificateCountByStatus("Rejected")));
        binding.tvStudentCount.setText(String.valueOf(dbHelper.getTotalStudentCount()));
        binding.tvInternshipCount.setText(String.valueOf(dbHelper.getTotalInternshipCount()));
        binding.tvCounsellorCount.setText(String.valueOf(dbHelper.getTotalCounsellorCount()));
    }

    private void setupAnalyticsControls() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                CHART_OPTIONS);
        binding.actChartType.setAdapter(adapter);
        binding.actChartType.setText(selectedChartType, false);
        binding.actChartType.setOnItemClickListener((AdapterView<?> parent, View view, int position, long id) -> {
            selectedChartType = CHART_OPTIONS[position];
            toggleChartVisibility();
            updateChart();
        });

        binding.chipGroupAnalyticsFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds == null || checkedIds.isEmpty()) {
                return;
            }
            Integer checkedId = checkedIds.get(0);
            if (checkedId == null) {
                return;
            }
            if (checkedId == binding.chipFilterByCategory.getId()) {
                analyticsMode = AnalyticsMode.CATEGORY;
            } else {
                analyticsMode = AnalyticsMode.STATUS;
            }
            updateChart();
        });

        configureCharts();
        toggleChartVisibility();
    }

    private void configureCharts() {
        PieChart pieChart = binding.pieChart;
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(false);
        pieChart.setDrawEntryLabels(false);
        pieChart.getLegend().setEnabled(false);
        pieChart.setNoDataText("No analytics available yet");

        BarChart barChart = binding.barChart;
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.setFitBars(true);
        barChart.setDrawGridBackground(false);
        barChart.setNoDataText("No analytics available yet");
    }

    private void toggleChartVisibility() {
        boolean pieSelected = CHART_OPTIONS[0].equals(selectedChartType);
        binding.pieChart.setVisibility(pieSelected ? View.VISIBLE : View.GONE);
        binding.barChart.setVisibility(pieSelected ? View.GONE : View.VISIBLE);
    }

    private void updateChart() {
        if (binding == null) {
            return;
        }
        Map<String, Integer> data = analyticsMode == AnalyticsMode.STATUS
                ? dbHelper.getCertificateCountsByStatus()
                : dbHelper.getCertificateCountsByCategory();

        if (CHART_OPTIONS[0].equals(selectedChartType)) {
            renderPieChart(data);
        } else {
            renderBarChart(data);
        }
    }

    private void renderPieChart(Map<String, Integer> dataMap) {
        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : dataMap.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                entries.add(new PieEntry(entry.getValue(), formatLabel(entry.getKey())));
            }
        }

        if (entries.isEmpty()) {
            binding.pieChart.clear();
            binding.pieChart.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(
            Color.rgb(46, 204, 113),  // Green
            Color.rgb(52, 152, 219),  // Blue
            Color.rgb(155, 89, 182),  // Purple
            Color.rgb(241, 196, 15),  // Yellow
            Color.rgb(230, 126, 34)   // Orange
        );
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(dataSet);
        pieData.setValueTextSize(12f);
        binding.pieChart.setData(pieData);
        binding.pieChart.invalidate();
    }

    private void renderBarChart(Map<String, Integer> dataMap) {
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;
        for (Map.Entry<String, Integer> entry : dataMap.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                entries.add(new BarEntry(index, entry.getValue()));
                labels.add(formatLabel(entry.getKey()));
                index++;
            }
        }

        if (entries.isEmpty()) {
            binding.barChart.clear();
            binding.barChart.invalidate();
            return;
        }

        BarDataSet dataSet = new BarDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS, requireContext());
        dataSet.setValueTextSize(12f);
        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        binding.barChart.setData(barData);
        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setDrawGridLines(false);

        binding.barChart.getAxisLeft().setGranularity(1f);
        binding.barChart.getAxisLeft().setGranularityEnabled(true);
        binding.barChart.invalidate();
    }

    private String formatLabel(String label) {
        if (label == null || label.trim().isEmpty()) {
            return "Unknown";
        }
        return label.substring(0, 1).toUpperCase(Locale.getDefault()) + label.substring(1).toLowerCase(Locale.getDefault());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
