package com.example.accountingapp.ui.main;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.accountingapp.R;
import com.example.accountingapp.data.dao.DayBalance;
import com.example.accountingapp.data.entity.Record;
import com.example.accountingapp.databinding.ActivityMainBinding;
import com.example.accountingapp.ui.add.AddRecordActivity;
import com.example.accountingapp.ui.statistics.StatisticsActivity;
import com.example.accountingapp.viewmodel.RecordViewModel;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 主页 Activity：日历视图展示每月账单
 * - 日历格子显示当日结余（正数绿色 / 负数红色）
 * - 点击格子显示当日账单列表
 * - 左右按钮切换月份
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private RecordViewModel viewModel;
    private RecordAdapter adapter;
    private final DecimalFormat df = new DecimalFormat("0.00");
    private final DecimalFormat dfShort = new DecimalFormat("0.#");

    /** 当前选中的具体日期，格式 yyyy-MM-dd；null = 未选 */
    private String selectedDay = null;

    /** 当月每日结余缓存 */
    private final Map<String, Double> dayBalanceMap = new HashMap<>();

    /** 当前正在观察的按日记录 LiveData（切换时先移除） */
    private LiveData<List<Record>> currentDayLiveData = null;
    private Observer<List<Record>> dayRecordsObserver = null;

    private static final SimpleDateFormat SDF_MONTH = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
    private static final SimpleDateFormat SDF_DAY   = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private static final SimpleDateFormat SDF_DISPLAY = new SimpleDateFormat("M月d日 EEEE", Locale.CHINESE);

    private static String TODAY;

    static {
        TODAY = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new java.util.Date());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(RecordViewModel.class);

        // 初始化账单列表适配器
        adapter = new RecordAdapter(record -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle(R.string.delete_confirm)
                    .setMessage(R.string.delete_message)
                    .setPositiveButton(R.string.confirm, (dialog, which) ->
                            viewModel.deleteById(record.getId()))
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        // 观察月度收入
        viewModel.monthlyIncomeBySelected.observe(this, income -> {
            double value = income != null ? income : 0;
            binding.tvMonthIncome.setText("+" + df.format(value));
            updateBalanceSummary();
        });

        // 观察月度支出
        viewModel.monthlyExpenseBySelected.observe(this, expense -> {
            double value = expense != null ? expense : 0;
            binding.tvMonthExpense.setText("-" + df.format(value));
            updateBalanceSummary();
        });

        // 观察当前选中月份 → 重建日历 + 刷新每日结余
        viewModel.getSelectedMonthLive().observe(this, month -> {
            String m = (month != null) ? month : viewModel.getCurrentMonth();
            binding.tvMonth.setText(m);
            // 重新订阅当月每日结余
            viewModel.getDayBalancesForMonth(m).observe(this, balances -> {
                dayBalanceMap.clear();
                if (balances != null) {
                    for (DayBalance db : balances) {
                        dayBalanceMap.put(db.day, db.getBalance());
                    }
                }
                rebuildCalendar(m);
            });
        });

        // 上一月 / 下一月
        binding.btnPrevMonth.setOnClickListener(v -> shiftMonth(-1));
        binding.btnNextMonth.setOnClickListener(v -> shiftMonth(1));

        // FAB → 添加记录
        binding.fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddRecordActivity.class)));
    }

    // ===================== 月份切换 =====================

    private void shiftMonth(int delta) {
        String current = viewModel.getSelectedMonth();
        if (current == null) current = viewModel.getCurrentMonth();
        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(SDF_MONTH.parse(current));
            cal.add(Calendar.MONTH, delta);
            viewModel.setSelectedMonth(SDF_MONTH.format(cal.getTime()));
            // 切月时清除选中日和日记录列表
            selectedDay = null;
            clearDayRecords();
        } catch (Exception e) {
            viewModel.setSelectedMonth(viewModel.getCurrentMonth());
        }
    }

    // ===================== 日历构建 =====================

    /**
     * 动态构建日历网格，每行7列（日～六）
     */
    private void rebuildCalendar(String yearMonth) {
        LinearLayout grid = binding.llCalendarGrid;
        grid.removeAllViews();

        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(SDF_MONTH.parse(yearMonth));
            cal.set(Calendar.DAY_OF_MONTH, 1);

            int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            // 周日=1，转 0-based（0=周日）
            int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1;

            int totalCells = firstDayOfWeek + daysInMonth;
            int rows = (int) Math.ceil(totalCells / 7.0);

            int day = 1;
            for (int row = 0; row < rows; row++) {
                LinearLayout rowLayout = new LinearLayout(this);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                rowLayout.setLayoutParams(rowLp);
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);

                for (int col = 0; col < 7; col++) {
                    int cellIndex = row * 7 + col;

                    if (cellIndex < firstDayOfWeek || day > daysInMonth) {
                        // 占位空格
                        View empty = new View(this);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                        lp.height = dpToPx(52);
                        empty.setLayoutParams(lp);
                        rowLayout.addView(empty);
                    } else {
                        final int d = day;
                        final String dateStr = yearMonth + "-" + String.format(Locale.getDefault(), "%02d", d);

                        View cell = getLayoutInflater().inflate(R.layout.item_calendar_day, rowLayout, false);
                        TextView tvDay = cell.findViewById(R.id.tvDay);
                        TextView tvBalance = cell.findViewById(R.id.tvBalance);

                        tvDay.setText(String.valueOf(d));

                        // 星期日/六特殊颜色
                        if (col == 0) {
                            tvDay.setTextColor(Color.parseColor("#E53935")); // 红
                        } else if (col == 6) {
                            tvDay.setTextColor(Color.parseColor("#1976D2")); // 蓝
                        } else {
                            tvDay.setTextColor(Color.parseColor("#212121"));
                        }

                        // 今天：蓝圆背景
                        if (dateStr.equals(TODAY)) {
                            GradientDrawable circle = new GradientDrawable();
                            circle.setShape(GradientDrawable.OVAL);
                            circle.setColor(Color.parseColor("#1976D2"));
                            tvDay.setBackground(circle);
                            tvDay.setTextColor(Color.WHITE);
                        }

                        // 选中日：浅蓝圆描边
                        if (dateStr.equals(selectedDay) && !dateStr.equals(TODAY)) {
                            GradientDrawable circle = new GradientDrawable();
                            circle.setShape(GradientDrawable.OVAL);
                            circle.setColor(Color.parseColor("#E3F2FD"));
                            circle.setStroke(dpToPx(1), Color.parseColor("#1976D2"));
                            tvDay.setBackground(circle);
                        }

                        // 当日结余数字
                        Double balance = dayBalanceMap.get(dateStr);
                        if (balance != null && Math.abs(balance) > 0.001) {
                            tvBalance.setVisibility(View.VISIBLE);
                            String balText = (balance > 0 ? "+" : "") + dfShort.format(balance);
                            tvBalance.setText(balText);
                            tvBalance.setTextColor(balance > 0
                                    ? Color.parseColor("#388E3C")   // 正数绿
                                    : Color.parseColor("#D32F2F")); // 负数红
                        } else {
                            tvBalance.setVisibility(View.INVISIBLE);
                        }

                        // 点击格子
                        cell.setOnClickListener(v -> onDayClick(dateStr, yearMonth));

                        rowLayout.addView(cell);
                        day++;
                    }
                }

                grid.addView(rowLayout);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** 点击日历格子：展示当日账单 */
    @SuppressLint("SetTextI18n")
    private void onDayClick(String dateStr, String yearMonth) {
        selectedDay = dateStr;
        rebuildCalendar(yearMonth); // 刷新高亮

        // 更新标题
        try {
            java.util.Date date = SDF_DAY.parse(dateStr);
            binding.tvSelectedDay.setText(SDF_DISPLAY.format(date));
        } catch (Exception e) {
            binding.tvSelectedDay.setText(dateStr);
        }
        binding.llDayRecordsHeader.setVisibility(View.VISIBLE);

        // 移除上一次的 observer
        if (currentDayLiveData != null && dayRecordsObserver != null) {
            currentDayLiveData.removeObserver(dayRecordsObserver);
        }

        // 注册新 observer
        dayRecordsObserver = records -> {
            adapter.submitList(records);
            boolean empty = records == null || records.isEmpty();
            binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (empty) binding.tvEmpty.setText("当日暂无记录");
        };
        currentDayLiveData = viewModel.getRecordsByDay(dateStr);
        currentDayLiveData.observe(this, dayRecordsObserver);
    }

    /** 清空当日记录列表显示 */
    private void clearDayRecords() {
        if (currentDayLiveData != null && dayRecordsObserver != null) {
            currentDayLiveData.removeObserver(dayRecordsObserver);
            currentDayLiveData = null;
            dayRecordsObserver = null;
        }
        adapter.submitList(null);
        binding.llDayRecordsHeader.setVisibility(View.GONE);
        binding.tvEmpty.setVisibility(View.GONE);
    }

    /** 更新结余汇总文本和颜色 */
    private void updateBalanceSummary() {
        try {
            String incStr = binding.tvMonthIncome.getText().toString().replace("+", "");
            String expStr = binding.tvMonthExpense.getText().toString().replace("-", "");
            double inc = Double.parseDouble(incStr);
            double exp = Double.parseDouble(expStr);
            double bal = inc - exp;
            binding.tvMonthBalance.setText((bal >= 0 ? "+" : "") + df.format(bal));
            binding.tvMonthBalance.setTextColor(bal >= 0
                    ? Color.parseColor("#A5D6A7")
                    : Color.parseColor("#EF9A9A"));
        } catch (Exception ignored) {}
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_statistics) {
            startActivity(new Intent(this, StatisticsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
