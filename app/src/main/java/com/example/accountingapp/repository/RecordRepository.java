package com.example.accountingapp.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.accountingapp.data.dao.CategorySum;
import com.example.accountingapp.data.dao.DayBalance;
import com.example.accountingapp.data.dao.MonthSummary;
import com.example.accountingapp.data.dao.RecordDao;
import com.example.accountingapp.data.database.AppDatabase;
import com.example.accountingapp.data.entity.Record;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 数据仓库，封装数据操作，统一管理数据来源
 */
public class RecordRepository {

    private final RecordDao recordDao;
    private final ExecutorService executor;

    public RecordRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        recordDao = db.recordDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void insert(Record record) {
        executor.execute(() -> recordDao.insert(record));
    }

    public void update(Record record) {
        executor.execute(() -> recordDao.update(record));
    }

    public void delete(Record record) {
        executor.execute(() -> recordDao.delete(record));
    }

    public void deleteById(long id) {
        executor.execute(() -> recordDao.deleteById(id));
    }

    public LiveData<List<Record>> getAllRecords() {
        return recordDao.getAllRecords();
    }

    public LiveData<List<Record>> getRecentRecords(int limit) {
        return recordDao.getRecentRecords(limit);
    }

    public LiveData<List<Record>> getRecordsByMonth(String month) {
        return recordDao.getRecordsByMonth(month);
    }

    public LiveData<Double> getTotalIncome() {
        return recordDao.getTotalIncome();
    }

    public LiveData<Double> getTotalExpense() {
        return recordDao.getTotalExpense();
    }

    public LiveData<Double> getMonthlyIncome(String month) {
        return recordDao.getMonthlyIncome(month);
    }

    public LiveData<Double> getMonthlyExpense(String month) {
        return recordDao.getMonthlyExpense(month);
    }

    public LiveData<List<CategorySum>> getExpenseByCategory() {
        return recordDao.getExpenseByCategory();
    }

    public LiveData<List<CategorySum>> getIncomeByCategory() {
        return recordDao.getIncomeByCategory();
    }

    public LiveData<List<CategorySum>> getExpenseByCategoryForMonth(String month) {
        return recordDao.getExpenseByCategoryForMonth(month);
    }

    public LiveData<List<CategorySum>> getIncomeByCategoryForMonth(String month) {
        return recordDao.getIncomeByCategoryForMonth(month);
    }

    public LiveData<List<MonthSummary>> getMonthlyTrend(int months) {
        return recordDao.getMonthlyTrend(months);
    }

    public LiveData<List<MonthSummary>> getAllMonthlyTrend() {
        return recordDao.getAllMonthlyTrend();
    }

    public LiveData<List<String>> getAllMonths() {
        return recordDao.getAllMonths();
    }

    /** 查询某月每天的结余，用于日历视图 */
    public LiveData<List<DayBalance>> getDayBalancesForMonth(String month) {
        return recordDao.getDayBalancesForMonth(month);
    }

    /** 查询某天的所有记录 */
    public LiveData<List<Record>> getRecordsByDay(String day) {
        return recordDao.getRecordsByDay(day);
    }
}
