package com.stockmaster.ui.dashboard;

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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.stockmaster.R;
import com.stockmaster.data.model.InventoryItem;
import com.stockmaster.data.model.Movement;
import com.stockmaster.data.repository.InventoryRepository;
import com.stockmaster.data.repository.UserRepository;
import com.stockmaster.databinding.FragmentDashboardBinding;
import com.stockmaster.ui.inventory.InventoryAdapter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private InventoryRepository repository;
    private UserRepository userRepository;
    private InventoryAdapter adapter;
    private static final Locale COLOMBIA_LOCALE = new Locale("es", "CO");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = InventoryRepository.getInstance(requireContext());
        userRepository = UserRepository.getInstance(requireContext());
        
        setupNavigation();
        setupRecyclerView();
        observeData();
        setupPieChart();
        setupLineChart();
        observeUser();
    }

    private void observeUser() {
        userRepository.getName().observe(getViewLifecycleOwner(), name -> {
            if (name != null && !name.isEmpty()) {
                String firstName = name.split(" ")[0];
                binding.tvUserName.setText(firstName + " 👋");
            }
        });
    }

    private void setupNavigation() {
        binding.tvSeeAll.setOnClickListener(v -> 
            Navigation.findNavController(v).navigate(R.id.inventoryFragment)
        );
    }

    private void setupRecyclerView() {
        adapter = new InventoryAdapter(item -> navigateToEdit(item));
        binding.rvRecentActivity.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentActivity.setAdapter(adapter);
    }

    private void navigateToEdit(InventoryItem item) {
        Bundle bundle = new Bundle();
        bundle.putString("itemId", item.getId());
        Navigation.findNavController(requireView()).navigate(R.id.itemFormFragment, bundle);
    }

    private void observeData() {
        repository.getAllItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                updateMetrics(items);
                updateAlerts(items);
                adapter.submitList(items.size() > 5 ? items.subList(0, 5) : items);
                updatePieChart(items);
            }
        });

        repository.getMovements().observe(getViewLifecycleOwner(), movements -> {
            if (movements != null) {
                updateLineChart(movements);
            }
        });
    }

    private void updateMetrics(List<InventoryItem> items) {
        int totalProducts = items.size();
        int totalUnits = 0;
        double totalValue = 0;
        int lowStock = 0;
        int outOfStock = 0;

        for (InventoryItem item : items) {
            totalUnits += item.getQuantity();
            totalValue += item.getTotalValue();
            if (item.getQuantity() == 0) outOfStock++;
            else if (item.getQuantity() <= item.getMinStock()) lowStock++;
        }

        binding.tvTotalProducts.setText(String.valueOf(totalProducts));
        binding.tvTotalUnits.setText(totalUnits + " unidades");
        binding.tvTotalValue.setText(String.format(COLOMBIA_LOCALE, "$%,.1fk", totalValue / 1000));
        binding.tvLowStock.setText(String.valueOf(lowStock));
        binding.tvOutOfStock.setText(String.valueOf(outOfStock));
    }

    private void updateAlerts(List<InventoryItem> items) {
        binding.alertsContainer.removeAllViews();
        int count = 0;
        for (InventoryItem item : items) {
            if (item.getQuantity() <= item.getMinStock() && count < 4) {
                addAlertRow(item);
                count++;
            }
        }
    }

    private void addAlertRow(InventoryItem item) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setPadding(0, 16, 0, 16);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> navigateToEdit(item));

        TextView nameTv = new TextView(requireContext());
        nameTv.setText(item.getName());
        nameTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_900));
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nameTv.setLayoutParams(nameParams);

        TextView badgeTv = new TextView(requireContext());
        boolean isOutOfStock = item.getQuantity() == 0;
        badgeTv.setText(isOutOfStock ? "Sin stock" : "Stock bajo (" + item.getQuantity() + ")");
        badgeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        badgeTv.setPadding(dpToPx(12), dpToPx(6), dpToPx(12), dpToPx(6));
        badgeTv.setTypeface(null, Typeface.BOLD);
        
        if (isOutOfStock) {
            badgeTv.setTextColor(Color.parseColor("#E53935"));
            badgeTv.setBackgroundResource(R.drawable.bg_badge_red);
        } else {
            badgeTv.setTextColor(Color.parseColor("#F57F17"));
            badgeTv.setBackgroundResource(R.drawable.bg_badge_yellow);
        }

        row.addView(nameTv);
        row.addView(badgeTv);
        binding.alertsContainer.addView(row);
    }

    private void setupPieChart() {
        PieChart chart = binding.pieChart;
        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(Color.WHITE);
        chart.setTransparentCircleRadius(0f);
        chart.setHoleRadius(65f);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setDrawEntryLabels(false);
        chart.setRotationEnabled(false);
        chart.setTouchEnabled(false);
    }

    private void updatePieChart(List<InventoryItem> items) {
        Map<String, Integer> categoryCount = new HashMap<>();
        for (InventoryItem item : items) {
            String cat = item.getCategory() == null || item.getCategory().isEmpty() ? "Otros" : item.getCategory();
            categoryCount.put(cat, categoryCount.getOrDefault(cat, 0) + 1);
        }

        List<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();
        int[] colorArray = {
            Color.parseColor("#7C4DFF"),
            Color.parseColor("#9575CD"),
            Color.parseColor("#D1C4E9"),
            Color.parseColor("#E1D5FF")
        };

        binding.legendContainer.removeAllViews();
        int colorIndex = 0;
        for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
            int color = colorArray[colorIndex % colorArray.length];
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            colors.add(color);
            addLegendRow(entry.getKey(), entry.getValue(), color);
            colorIndex++;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setDrawValues(false);

        PieData data = new PieData(dataSet);
        binding.pieChart.setData(data);
        binding.pieChart.invalidate();
    }

    private void addLegendRow(String category, int count, int color) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 8, 0, 8);

        View dot = new View(requireContext());
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dpToPx(10), dpToPx(10));
        dotParams.setMargins(0, 0, dpToPx(12), 0);
        dot.setLayoutParams(dotParams);
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        dot.setBackground(shape);

        TextView labelTv = new TextView(requireContext());
        labelTv.setText(category);
        labelTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_600));
        labelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelTv.setLayoutParams(labelParams);

        TextView countTv = new TextView(requireContext());
        countTv.setText(String.valueOf(count));
        countTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_900));
        countTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        countTv.setTypeface(null, Typeface.BOLD);

        row.addView(dot);
        row.addView(labelTv);
        row.addView(countTv);
        binding.legendContainer.addView(row);
    }

    private void setupLineChart() {
        LineChart chart = binding.lineChart;
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setTouchEnabled(false);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.parseColor("#9E9E9E"));
        xAxis.setTextSize(10f);

        chart.getAxisRight().setEnabled(false);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisLeft().setGridColor(Color.parseColor("#F5F5F5"));
        chart.getAxisLeft().setTextColor(Color.parseColor("#9E9E9E"));
        chart.getAxisLeft().setTextSize(10f);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisLeft().setDrawAxisLine(false);
    }

    private void updateLineChart(List<Movement> movements) {
        if (movements == null || movements.isEmpty()) {
            binding.lineChart.clear();
            return;
        }

        // Agrupar movimientos por día
        TreeMap<String, Integer> dailyActivity = new TreeMap<>();
        
        // Obtener los últimos 7 días como base para asegurar que aparezcan aunque no haya datos
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 7; i++) {
            dailyActivity.put(dateFormat.format(cal.getTime()), 0);
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }

        for (Movement m : movements) {
            String date = dateFormat.format(m.getTimestamp());
            if (dailyActivity.containsKey(date)) {
                // Sumamos el valor absoluto del cambio para mostrar "volumen de actividad"
                dailyActivity.put(date, dailyActivity.get(date) + Math.abs(m.getQuantityChange()));
            }
        }

        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;
        // Invertimos para mostrar de pasado a presente (izquierda a derecha)
        for (Map.Entry<String, Integer> entry : dailyActivity.entrySet()) {
            entries.add(new Entry(index, entry.getValue()));
            labels.add(entry.getKey());
            index++;
        }

        binding.lineChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int i = (int) value;
                return (i >= 0 && i < labels.size()) ? labels.get(i) : "";
            }
        });

        LineDataSet dataSet = new LineDataSet(entries, "Volumen de Stock");
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.purple_primary);
        
        dataSet.setColor(primaryColor);
        dataSet.setLineWidth(3f);
        dataSet.setDrawCircles(true);
        dataSet.setCircleColor(primaryColor);
        dataSet.setCircleRadius(5f);
        dataSet.setDrawCircleHole(true);
        dataSet.setCircleHoleRadius(2.5f);
        dataSet.setCircleHoleColor(Color.WHITE);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawValues(false);

        LineData data = new LineData(dataSet);
        binding.lineChart.setData(data);
        binding.lineChart.invalidate();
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
