package com.example.accountingapp.ui.statistics;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.accountingapp.R;
import com.example.accountingapp.data.dao.MonthSummary;
import com.example.accountingapp.databinding.ActivityMonthTrendBinding;
import com.example.accountingapp.viewmodel.RecordViewModel;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * 月度收支趋势图表 Activity
 * 用折线图展示各月收入、支出和结余的变化趋势
 */
public class MonthTrendActivity extends AppCompatActivity {

    private ActivityMonthTrendBinding binding;
    private RecordViewModel viewModel;
    private final DecimalFormat df = new DecimalFormat("0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMonthTrendBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        viewModel = new ViewModelProvider(this).get(RecordViewModel.class);

        setupLineChart(binding.lineChart);
        setupBarChartBalance(binding.lineChartBalance);

        // 观察所有月度数据并更新图表
        viewModel.getAllMonthlyTrend().observe(this, this::updateCharts);
    }

    /**
     * 初始化折线图基础配置
     */
    private void setupLineChart(LineChart chart) {
        chart.setDrawGridBackground(false);
        chart.setDrawBorders(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setPinchZoom(true);

        Description desc = new Description();
        desc.setText("");
        chart.setDescription(desc);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(Color.parseColor("#757575"));
        xAxis.setTextSize(10f);

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setTextColor(Color.parseColor("#757575"));
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#E0E0E0"));
        leftAxis.setAxisMinimum(0f);

        chart.getAxisRight().setEnabled(false);

        Legend legend = chart.getLegend();
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setTextColor(Color.parseColor("#424242"));
        legend.setTextSize(12f);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
    }

    /**
     * 初始化结余折线图
     */
    private void setupBarChartBalance(LineChart chart) {
        setupLineChart(chart);
        // 结余图允许负数
        chart.getAxisLeft().setAxisMinimum(Float.MIN_VALUE);
        chart.getAxisLeft().resetAxisMinimum();
    }

    /**
     * 更新图表数据
     */
    private void updateCharts(List<MonthSummary> summaries) {
        if (summaries == null || summaries.isEmpty()) {
            binding.tvNoData.setVisibility(android.view.View.VISIBLE);
            binding.lineChart.setVisibility(android.view.View.GONE);
            binding.lineChartBalance.setVisibility(android.view.View.GONE);
            return;
        }

        binding.tvNoData.setVisibility(android.view.View.GONE);
        binding.lineChart.setVisibility(android.view.View.VISIBLE);
        binding.lineChartBalance.setVisibility(android.view.View.VISIBLE);

        List<String> months = new ArrayList<>();
        List<Entry> incomeEntries = new ArrayList<>();
        List<Entry> expenseEntries = new ArrayList<>();
        List<Entry> balanceEntries = new ArrayList<>();

        double totalIncome = 0, totalExpense = 0;

        for (int i = 0; i < summaries.size(); i++) {
            MonthSummary s = summaries.get(i);
            months.add(s.month.length() >= 7 ? s.month.substring(2) : s.month); // 简化显示 YY-MM
            incomeEntries.add(new Entry(i, (float) s.income));
            expenseEntries.add(new Entry(i, (float) s.expense));
            balanceEntries.add(new Entry(i, (float) s.getBalance()));
            totalIncome += s.income;
            totalExpense += s.expense;
        }

        // 更新汇总文本
        binding.tvSummaryIncome.setText("累计收入：¥" + df.format(totalIncome));
        binding.tvSummaryExpense.setText("累计支出：¥" + df.format(totalExpense));
        binding.tvSummaryBalance.setText("累计结余：¥" + df.format(totalIncome - totalExpense));

        // ===== 收支折线图 =====
        IndexAxisValueFormatter formatter = new IndexAxisValueFormatter(months);
        binding.lineChart.getXAxis().setValueFormatter(formatter);
        binding.lineChart.getXAxis().setLabelCount(Math.min(months.size(), 6));

        // 收入线
        LineDataSet incomeSet = createLineDataSet(incomeEntries, "收入",
                Color.parseColor("#388E3C"), Color.parseColor("#A5D6A7"));
        // 支出线
        LineDataSet expenseSet = createLineDataSet(expenseEntries, "支出",
                Color.parseColor("#D32F2F"), Color.parseColor("#FFCDD2"));

        binding.lineChart.setData(new LineData(incomeSet, expenseSet));
        binding.lineChart.animateX(800);
        binding.lineChart.invalidate();

        // ===== 结余折线图 =====
        binding.lineChartBalance.getXAxis().setValueFormatter(formatter);
        binding.lineChartBalance.getXAxis().setLabelCount(Math.min(months.size(), 6));

        LineDataSet balanceSet = createLineDataSet(balanceEntries, "结余",
                Color.parseColor("#1976D2"), Color.parseColor("#BBDEFB"));
        // 结余允许负值：用渐变色区分正负
        balanceSet.setFillColor(Color.parseColor("#BBDEFB"));
        balanceSet.setDrawFilled(true);

        binding.lineChartBalance.setData(new LineData(balanceSet));
        binding.lineChartBalance.animateX(800);
        binding.lineChartBalance.invalidate();
    }

    /**
     * 创建折线数据集
     */
    private LineDataSet createLineDataSet(List<Entry> entries, String label,
                                           int lineColor, int fillColor) {
        LineDataSet dataSet = new LineDataSet(entries, label);
        dataSet.setColor(lineColor);
        dataSet.setCircleColor(lineColor);
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(true);
        dataSet.setCircleHoleRadius(2f);
        dataSet.setDrawValues(true);
        dataSet.setValueTextSize(9f);
        dataSet.setValueTextColor(lineColor);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillAlpha(50);
        dataSet.setFillColor(fillColor);
        dataSet.setValueFormatter(new ValueFormatter() {
            private final DecimalFormat fmt = new DecimalFormat("0");
            @Override
            public String getFormattedValue(float value) {
                return value == 0 ? "" : fmt.format(value);
            }
        });
        return dataSet;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
