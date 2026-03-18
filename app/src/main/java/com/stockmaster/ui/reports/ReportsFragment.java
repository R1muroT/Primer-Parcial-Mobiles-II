package com.stockmaster.ui.reports;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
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
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.stockmaster.R;
import com.stockmaster.data.model.InventoryItem;
import com.stockmaster.data.repository.InventoryRepository;
import com.stockmaster.databinding.FragmentReportsBinding;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportsFragment extends Fragment {
    private FragmentReportsBinding binding;
    private InventoryRepository repository;
    private static final Locale COLOMBIA_LOCALE = new Locale("es", "CO");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = InventoryRepository.getInstance(requireContext());

        observeData();
    }

    private void observeData() {
        repository.getAllItems().observe(getViewLifecycleOwner(), items -> {
            if (items == null) return;
            updateMetrics(items);
            updateTop5(items);
            updateMargins(items);
            updateInventoryStatus(items);
            updateUnitsByCategory(items);
            updateValueByCategory(items);
        });
    }

    private void updateMetrics(List<InventoryItem> items) {
        int totalProducts = items.size();
        int totalUnits = 0;
        double totalStockValue = 0;
        double totalCostValue = 0;
        int alerts = 0;

        for (InventoryItem item : items) {
            totalUnits += item.getQuantity();
            totalStockValue += item.getTotalValue();
            totalCostValue += (item.getCost() * item.getQuantity());
            if (item.getQuantity() <= item.getMinStock()) {
                alerts++;
            }
        }

        double profit = totalStockValue - totalCostValue;
        double margin = totalStockValue > 0 ? (profit / totalStockValue) * 100 : 0;

        binding.tvTotalProductsCount.setText(String.valueOf(totalProducts));
        binding.tvTotalUnitsLabel.setText(String.format(Locale.getDefault(), "Productos\n%d unidades", totalUnits));
        binding.tvTotalStockValue.setText(String.format(COLOMBIA_LOCALE, "$%,.1fk", totalStockValue / 1000));
        binding.tvPotentialProfit.setText(String.format(COLOMBIA_LOCALE, "$%,.1fk", profit / 1000));
        binding.tvProfitMargin.setText(String.format(Locale.getDefault(), "Ganancia pot.\n%.0f%% margen", margin));
        binding.tvAlertsCount.setText(String.valueOf(alerts));
    }

    private void updateTop5(List<InventoryItem> items) {
        binding.top5Container.removeAllViews();
        List<InventoryItem> sortedItems = new ArrayList<>(items);
        Collections.sort(sortedItems, (a, b) -> Double.compare(b.getTotalValue(), a.getTotalValue()));

        int count = Math.min(5, sortedItems.size());
        for (int i = 0; i < count; i++) {
            InventoryItem item = sortedItems.get(i);
            addTop5Row(i + 1, item);
        }
    }

    private void addTop5Row(int rank, InventoryItem item) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 12, 0, 12);

        // Rank Circle
        TextView rankTv = new TextView(requireContext());
        rankTv.setText(String.valueOf(rank));
        rankTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.purple_primary));
        rankTv.setTextSize(14);
        rankTv.setTypeface(null, Typeface.BOLD);
        rankTv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rankParams = new LinearLayout.LayoutParams(dpToPx(32), dpToPx(32));
        rankParams.setMargins(0, 0, dpToPx(16), 0);
        rankTv.setLayoutParams(rankParams);
        GradientDrawable rankBg = new GradientDrawable();
        rankBg.setShape(GradientDrawable.OVAL);
        rankBg.setColor(Color.parseColor("#F3E5F5"));
        rankTv.setBackground(rankBg);

        // Name and details
        LinearLayout infoLayout = new LinearLayout(requireContext());
        infoLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoLayout.setLayoutParams(infoParams);

        TextView nameTv = new TextView(requireContext());
        nameTv.setText(item.getName());
        nameTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_900));
        nameTv.setTextSize(15);
        nameTv.setTypeface(null, Typeface.BOLD);

        TextView detailTv = new TextView(requireContext());
        detailTv.setText(String.format(COLOMBIA_LOCALE, "%d uds. × $%,.0f", item.getQuantity(), item.getPrice()));
        detailTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_600));
        detailTv.setTextSize(12);

        infoLayout.addView(nameTv);
        infoLayout.addView(detailTv);

        // Total Value
        TextView valueTv = new TextView(requireContext());
        valueTv.setText(String.format(COLOMBIA_LOCALE, "$%,.0f", item.getTotalValue()));
        valueTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_900));
        valueTv.setTextSize(16);
        valueTv.setTypeface(null, Typeface.BOLD);

        row.addView(rankTv);
        row.addView(infoLayout);
        row.addView(valueTv);
        binding.top5Container.addView(row);
    }

    private void updateMargins(List<InventoryItem> items) {
        binding.marginsContainer.removeAllViews();
        List<InventoryItem> sortedItems = new ArrayList<>(items);
        Collections.sort(sortedItems, (a, b) -> Double.compare(b.getMargin(), a.getMargin()));

        int count = Math.min(3, sortedItems.size());
        for (int i = 0; i < count; i++) {
            addMarginRow(sortedItems.get(i));
        }
    }

    private void addMarginRow(InventoryItem item) {
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, 8, 0, 8);

        LinearLayout textRow = new LinearLayout(requireContext());
        textRow.setOrientation(LinearLayout.HORIZONTAL);
        
        TextView nameTv = new TextView(requireContext());
        nameTv.setText(item.getName());
        nameTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_600));
        nameTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView percentTv = new TextView(requireContext());
        percentTv.setText(String.format(Locale.getDefault(), "%.0f%%", item.getMargin()));
        percentTv.setTextColor(Color.parseColor("#2E7D32"));
        percentTv.setTypeface(null, Typeface.BOLD);

        textRow.addView(nameTv);
        textRow.addView(percentTv);

        View bar = new View(requireContext());
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.3 * (item.getMargin() / 100.0)),
                dpToPx(6));
        barParams.setMargins(0, 8, 0, 0);
        bar.setLayoutParams(barParams);
        GradientDrawable barBg = new GradientDrawable();
        barBg.setCornerRadius(dpToPx(3));
        barBg.setColor(ContextCompat.getColor(requireContext(), R.color.purple_primary));
        bar.setBackground(barBg);

        container.addView(textRow);
        container.addView(bar);
        binding.marginsContainer.addView(container);
    }

    private void updateInventoryStatus(List<InventoryItem> items) {
        int inStock = 0, lowStock = 0, outOfStock = 0;
        for (InventoryItem item : items) {
            switch (item.getStatus()) {
                case IN_STOCK: inStock++; break;
                case LOW_STOCK: lowStock++; break;
                case OUT_OF_STOCK: outOfStock++; break;
            }
        }

        setupStatusPieChart(inStock, lowStock, outOfStock);
        updateStatusLegend(inStock, lowStock, outOfStock);
    }

    private void setupStatusPieChart(int in, int low, int out) {
        PieChart chart = binding.pieChartStatus;
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(70f);
        chart.setTransparentCircleRadius(0f);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setDrawEntryLabels(false);

        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(in));
        entries.add(new PieEntry(low));
        entries.add(new PieEntry(out));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(new int[]{
                Color.parseColor("#4CAF50"), // Green
                Color.parseColor("#FFA000"), // Orange
                Color.parseColor("#E53935")  // Red
        });
        dataSet.setDrawValues(false);

        chart.setData(new PieData(dataSet));
        chart.invalidate();
    }

    private void updateStatusLegend(int in, int low, int out) {
        binding.statusLegendContainer.removeAllViews();
        int total = in + low + out;
        addStatusLegendRow("En stock", in, Color.parseColor("#4CAF50"), total);
        addStatusLegendRow("Stock bajo", low, Color.parseColor("#FFA000"), total);
        addStatusLegendRow("Agotado", out, Color.parseColor("#E53935"), total);
    }

    private void addStatusLegendRow(String label, int count, int color, int total) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 4, 0, 4);

        LinearLayout topRow = new LinearLayout(requireContext());
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(requireContext());
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dpToPx(10), dpToPx(10));
        dotParams.setMargins(0, 0, dpToPx(8), 0);
        dot.setLayoutParams(dotParams);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(color);
        dot.setBackground(dotBg);

        TextView labelTv = new TextView(requireContext());
        labelTv.setText(label);
        labelTv.setTextSize(13);
        labelTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView countTv = new TextView(requireContext());
        countTv.setText(String.valueOf(count));
        countTv.setTypeface(null, Typeface.BOLD);

        topRow.addView(dot);
        topRow.addView(labelTv);
        topRow.addView(countTv);

        View progressBg = new View(requireContext());
        progressBg.setBackgroundColor(Color.parseColor("#F5F5F5"));
        LinearLayout.LayoutParams bgParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(4));
        bgParams.setMargins(0, 4, 0, 8);
        progressBg.setLayoutParams(bgParams);

        View progressFill = new View(requireContext());
        progressFill.setBackgroundColor(color);
        float ratio = total > 0 ? (float) count / total : 0;
        LinearLayout.LayoutParams fillParams = new LinearLayout.LayoutParams(0, dpToPx(4));
        fillParams.weight = ratio;
        // This is a simplified way to show a bar, better use a FrameLayout if precise
        
        row.addView(topRow);
        // Simplified bar
        LinearLayout barLayout = new LinearLayout(requireContext());
        barLayout.setOrientation(LinearLayout.HORIZONTAL);
        barLayout.setBackgroundColor(Color.parseColor("#EEEEEE"));
        View fill = new View(requireContext());
        fill.setBackgroundColor(color);
        LinearLayout.LayoutParams fillP = new LinearLayout.LayoutParams(0, dpToPx(4), ratio);
        View empty = new View(requireContext());
        LinearLayout.LayoutParams emptyP = new LinearLayout.LayoutParams(0, dpToPx(4), 1 - ratio);
        barLayout.addView(fill, fillP);
        barLayout.addView(empty, emptyP);
        row.addView(barLayout);

        binding.statusLegendContainer.addView(row);
    }

    private void updateUnitsByCategory(List<InventoryItem> items) {
        Map<String, Integer> categoryUnits = new HashMap<>();
        for (InventoryItem item : items) {
            String cat = item.getCategory() == null ? "Otros" : item.getCategory();
            categoryUnits.put(cat, categoryUnits.getOrDefault(cat, 0) + item.getQuantity());
        }

        BarChart chart = binding.barChartUnits;
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setDrawBarShadow(false);

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>(categoryUnits.keySet());
        for (int i = 0; i < labels.size(); i++) {
            entries.add(new BarEntry(i, categoryUnits.get(labels.get(i))));
        }

        BarDataSet dataSet = new BarDataSet(entries, "");
        int[] colors = {Color.parseColor("#7C4DFF"), Color.parseColor("#9575CD"), Color.parseColor("#D1C4E9"), Color.parseColor("#E1D5FF")};
        List<Integer> barColors = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) barColors.add(colors[i % colors.length]);
        dataSet.setColors(barColors);
        dataSet.setDrawValues(false);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.4f);
        chart.setData(data);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.parseColor("#9E9E9E"));
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                return (index >= 0 && index < labels.size()) ? labels.get(index) : "";
            }
        });

        chart.getAxisLeft().setEnabled(false);
        chart.getAxisRight().setEnabled(false);
        chart.animateY(1000);
        chart.invalidate();
    }

    private void updateValueByCategory(List<InventoryItem> items) {
        binding.categoryValueContainer.removeAllViews();
        Map<String, Double> categoryValues = new HashMap<>();
        double totalValue = 0;
        for (InventoryItem item : items) {
            String cat = item.getCategory() == null ? "Otros" : item.getCategory();
            double val = item.getTotalValue();
            categoryValues.put(cat, categoryValues.getOrDefault(cat, 0.0) + val);
            totalValue += val;
        }

        for (Map.Entry<String, Double> entry : categoryValues.entrySet()) {
            addCategoryValueRow(entry.getKey(), entry.getValue(), totalValue);
        }
    }

    private void addCategoryValueRow(String category, double value, double total) {
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, 8, 0, 16);

        LinearLayout textRow = new LinearLayout(requireContext());
        TextView catTv = new TextView(requireContext());
        catTv.setText(category);
        catTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_600));
        catTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valTv = new TextView(requireContext());
        valTv.setText(String.format(COLOMBIA_LOCALE, "$%,.0f", value));
        valTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_900));
        valTv.setTypeface(null, Typeface.BOLD);

        textRow.addView(catTv);
        textRow.addView(valTv);

        LinearLayout barLayout = new LinearLayout(requireContext());
        barLayout.setOrientation(LinearLayout.HORIZONTAL);
        barLayout.setBackgroundColor(Color.parseColor("#F5F5F5"));
        float ratio = total > 0 ? (float) (value / total) : 0;
        View fill = new View(requireContext());
        GradientDrawable fillBg = new GradientDrawable();
        fillBg.setCornerRadius(dpToPx(4));
        fillBg.setColor(ContextCompat.getColor(requireContext(), R.color.purple_primary));
        fill.setBackground(fillBg);
        
        barLayout.addView(fill, new LinearLayout.LayoutParams(0, dpToPx(8), ratio));
        barLayout.addView(new View(requireContext()), new LinearLayout.LayoutParams(0, dpToPx(8), 1 - ratio));

        container.addView(textRow);
        container.addView(barLayout);
        binding.categoryValueContainer.addView(container);
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
