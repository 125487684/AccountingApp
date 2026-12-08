package com.example.accountingapp.ui.statistics;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.accountingapp.R;
import com.example.accountingapp.data.dao.CategorySum;
import com.example.accountingapp.databinding.ActivityStatisticsBinding;
import com.example.accountingapp.viewmodel.RecordViewModel;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 统计 Activity，显示分类汇总、饼图、月份切换，并入口到趋势图
 */
public class StatisticsActivity extends AppCompatActivity {

    private ActivityStatisticsBinding binding;
    private RecordViewModel viewModel;
    private CategoryStatAdapter expenseAdapter;
    private CategoryStatAdapter incomeAdapter;
    private final DecimalFormat df = new DecimalFormat("0.00");

    // 饼图颜色方案
    private static final int[] PIE_COLORS = {
            Color.parseColor("#EF5350"), Color.parseColor("#AB47BC"),
            Color.parseColor("#42A5F5"), Color.parseColor("#26C6DA"),
            Color.parseColor("#66BB6A"), Color.parseColor("#FFCA28"),
            Color.parseColor("#FFA726"), Color.parseColor("#8D6E63"),
            Color.parseColor("#78909C"), Color.parseColor("#EC407A")
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStatisticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        viewModel = new ViewModelProvider(this).get(RecordViewModel.class);

        setupRecyclerViews();
        setupPieCharts();
        setupMonthSpinner();
        observeData();

        // 按钮：跳转到月度趋势图
        binding.btnTrend.setOnClickListener(v ->
                startActivity(new Intent(this, MonthTrendActivity.class)));
    }

    private void setupRecyclerViews() {
        expenseAdapter = new CategoryStatAdapter();
        binding.rvExpense.setLayoutManager(new LinearLayoutManager(this));
        binding.rvExpense.setAdapter(expenseAdapter);

        incomeAdapter = new CategoryStatAdapter();
        binding.rvIncome.setLayoutManager(new LinearLayoutManager(this));
        binding.rvIncome.setAdapter(incomeAdapter);
    }

    private void setupPieCharts() {
        configurePieChart(binding.pieChartExpense);
        configurePieChart(binding.pieChartIncome);
    }

    private void configurePieChart(PieChart chart) {
        Description desc = new Description();
        desc.setText("");
        chart.setDescription(desc);
        chart.setUsePercentValues(true);
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(40f);
        chart.setTransparentCircleRadius(45f);
        chart.setHoleColor(Color.WHITE);
        chart.setDrawCenterText(true);
        chart.setRotationEnabled(true);
        chart.setHighlightPerTapEnabled(true);
        chart.setEntryLabelTextSize(11f);
        chart.setEntryLabelColor(Color.WHITE);

        Legend legend = chart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setTextSize(11f);
        legend.setWordWrapEnabled(true);
    }

    private void setupMonthSpinner() {
        // 观察所有月份列表，填充 Spinner
        viewModel.getAllMonths().observe(this, months -> {
            if (months == null || months.isEmpty()) return;

            List<String> items = new ArrayList<>();
            items.add("全部");
            items.addAll(months);

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_spinner_item, items);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerMonth.setAdapter(adapter);

            // 默认选当前月份
            String currentMonth = viewModel.getCurrentMonth();
            int defaultIndex = months.indexOf(currentMonth);
            if (defaultIndex >= 0) {
                binding.spinnerMonth.setSelection(defaultIndex + 1);
            }
        });

        binding.spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = (String) parent.getItemAtPosition(position);
                if ("全部".equals(selected)) {
                    viewModel.setSelectedMonth(null);
                } else {
                    viewModel.setSelectedMonth(selected);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void observeData() {
        // 观察月度收入/支出汇总（随 selectedMonth 切换，null=全部）
        viewModel.monthlyIncomeBySelected.observe(this, income -> {
            double val = income != null ? income : 0;
            String month = viewModel.getSelectedMonth();
            String label = (month != null) ? month + " 收入" : "全部收入";
            binding.tvMonthIncome.setText(label + "：¥" + df.format(val));
        });
        viewModel.monthlyExpenseBySelected.observe(this, expense -> {
            double val = expense != null ? expense : 0;
            String month = viewModel.getSelectedMonth();
            String label = (month != null) ? month + " 支出" : "全部支出";
            binding.tvMonthExpense.setText(label + "：¥" + df.format(val));
        });

        // 总计（不随月份变化）
        viewModel.getTotalIncome().observe(this, income -> {
            double val = income != null ? income : 0;
            binding.tvTotalIncome.setText("总收入：¥" + df.format(val));
        });
        viewModel.getTotalExpense().observe(this, expense -> {
            double val = expense != null ? expense : 0;
            binding.tvTotalExpense.setText("总支出：¥" + df.format(val));
        });

        // 支出分类（按月）
        viewModel.expenseByCategorySelected.observe(this, list -> {
            expenseAdapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            binding.tvExpenseEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.pieChartExpense.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (!empty) {
                updatePieChart(binding.pieChartExpense, list, "支出");
            }
        });

        // 收入分类（按月）
        viewModel.incomeByCategorySelected.observe(this, list -> {
            incomeAdapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            binding.tvIncomeEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.pieChartIncome.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (!empty) {
                updatePieChart(binding.pieChartIncome, list, "收入");
            }
        });
    }

    /**
     * 更新饼图数据
     */
    private void updatePieChart(PieChart chart, List<CategorySum> list, String centerLabel) {
        List<PieEntry> entries = new ArrayList<>();
        for (CategorySum item : list) {
            if (item.total > 0) {
                entries.add(new PieEntry((float) item.total, item.category));
            }
        }
        if (entries.isEmpty()) {
            chart.setVisibility(View.GONE);
            return;
        }

        List<Integer> colors = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            colors.add(PIE_COLORS[i % PIE_COLORS.length]);
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(5f);

        PieData pieData = new PieData(dataSet);
        pieData.setValueFormatter(new PercentFormatter(chart));
        pieData.setValueTextSize(10f);
        pieData.setValueTextColor(Color.WHITE);

        chart.setCenterText(centerLabel);
        chart.setCenterTextSize(14f);
        chart.setCenterTextColor(Color.parseColor("#424242"));
        chart.setData(pieData);
        chart.animateY(800);
        chart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
