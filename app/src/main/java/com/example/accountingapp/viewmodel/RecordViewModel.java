package com.example.accountingapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.accountingapp.data.dao.CategorySum;
import com.example.accountingapp.data.dao.DayBalance;
import com.example.accountingapp.data.dao.MonthSummary;
import com.example.accountingapp.data.entity.Record;
import com.example.accountingapp.repository.RecordRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 账单记录 ViewModel，供 UI 层使用
 */
public class RecordViewModel extends AndroidViewModel {

    private final RecordRepository repository;

    /** 当前选中月份（格式 yyyy-MM），可切换 */
    private final MutableLiveData<String> selectedMonth = new MutableLiveData<>();

    /** 基于 selectedMonth 动态切换的月度账单列表 */
    public final LiveData<List<Record>> recordsBySelectedMonth;

    /** 基于 selectedMonth 动态切换的月度收入 */
    public final LiveData<Double> monthlyIncomeBySelected;

    /** 基于 selectedMonth 动态切换的月度支出 */
    public final LiveData<Double> monthlyExpenseBySelected;

    /** 基于 selectedMonth 动态切换的支出分类统计 */
    public final LiveData<List<CategorySum>> expenseByCategorySelected;

    /** 基于 selectedMonth 动态切换的收入分类统计 */
    public final LiveData<List<CategorySum>> incomeByCategorySelected;

    public RecordViewModel(@NonNull Application application) {
        super(application);
        repository = new RecordRepository(application);

        // 初始化为当前月份
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault())
                .format(new Date());
        selectedMonth.setValue(currentMonth);

        // 使用 Transformations.switchMap 实现按月份动态切换数据
        // month == null 时显示全部
        recordsBySelectedMonth = Transformations.switchMap(selectedMonth,
                month -> month != null ? repository.getRecordsByMonth(month)
                                       : repository.getAllRecords());

        monthlyIncomeBySelected = Transformations.switchMap(selectedMonth,
                month -> month != null ? repository.getMonthlyIncome(month)
                                       : repository.getTotalIncome());

        monthlyExpenseBySelected = Transformations.switchMap(selectedMonth,
                month -> month != null ? repository.getMonthlyExpense(month)
                                       : repository.getTotalExpense());

        expenseByCategorySelected = Transformations.switchMap(selectedMonth,
                month -> month != null ? repository.getExpenseByCategoryForMonth(month)
                                       : repository.getExpenseByCategory());

        incomeByCategorySelected = Transformations.switchMap(selectedMonth,
                month -> month != null ? repository.getIncomeByCategoryForMonth(month)
                                       : repository.getIncomeByCategory());
    }

    // ==================== 基础 CRUD ====================

    public void insert(Record record) { repository.insert(record); }
    public void update(Record record) { repository.update(record); }
    public void delete(Record record) { repository.delete(record); }
    public void deleteById(long id)   { repository.deleteById(id); }

    // ==================== 月份切换 ====================

    public String getSelectedMonth() {
        return selectedMonth.getValue();
    }

    public LiveData<String> getSelectedMonthLive() {
        return selectedMonth;
    }

    public void setSelectedMonth(String month) {
        selectedMonth.setValue(month);
    }

    public String getCurrentMonth() {
        return new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
    }

    // ==================== 全部数据查询 ====================

    public LiveData<List<Record>> getAllRecords() { return repository.getAllRecords(); }

    public LiveData<List<Record>> getRecordsByMonth(String month) {
        return repository.getRecordsByMonth(month);
    }

    public LiveData<Double> getTotalIncome()  { return repository.getTotalIncome(); }
    public LiveData<Double> getTotalExpense() { return repository.getTotalExpense(); }

    public LiveData<Double> getMonthlyIncome(String month)  { return repository.getMonthlyIncome(month); }
    public LiveData<Double> getMonthlyExpense(String month) { return repository.getMonthlyExpense(month); }

    public LiveData<List<CategorySum>> getExpenseByCategory() { return repository.getExpenseByCategory(); }
    public LiveData<List<CategorySum>> getIncomeByCategory()  { return repository.getIncomeByCategory(); }

    public LiveData<List<CategorySum>> getExpenseByCategoryForMonth(String month) {
        return repository.getExpenseByCategoryForMonth(month);
    }
    public LiveData<List<CategorySum>> getIncomeByCategoryForMonth(String month) {
        return repository.getIncomeByCategoryForMonth(month);
    }

    // ==================== 月度趋势图表数据 ====================

    public LiveData<List<MonthSummary>> getMonthlyTrend(int months) {
        return repository.getMonthlyTrend(months);
    }

    public LiveData<List<MonthSummary>> getAllMonthlyTrend() {
        return repository.getAllMonthlyTrend();
    }

    public LiveData<List<String>> getAllMonths() {
        return repository.getAllMonths();
    }

    /** 查询某月每天的结余，供日历视图使用 */
    public LiveData<List<DayBalance>> getDayBalancesForMonth(String month) {
        return repository.getDayBalancesForMonth(month);
    }

    /** 查询某天的所有记录，供日历点击后显示 */
    public LiveData<List<Record>> getRecordsByDay(String day) {
        return repository.getRecordsByDay(day);
    }
}
