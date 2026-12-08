package com.example.accountingapp.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.accountingapp.data.entity.Record;

import java.util.List;

/**
 * 账单记录 DAO 接口
 */
@Dao
public interface RecordDao {

    @Insert
    long insert(Record record);

    @Update
    void update(Record record);

    @Delete
    void delete(Record record);

    @Query("DELETE FROM records WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM records ORDER BY record_time DESC")
    LiveData<List<Record>> getAllRecords();

    @Query("SELECT * FROM records ORDER BY record_time DESC LIMIT :limit")
    LiveData<List<Record>> getRecentRecords(int limit);

    /** 按月份查询（month 格式：yyyy-MM） */
    @Query("SELECT * FROM records WHERE strftime('%Y-%m', datetime(record_time/1000, 'unixepoch', 'localtime')) = :month ORDER BY record_time DESC")
    LiveData<List<Record>> getRecordsByMonth(String month);

    /** 查询总收入 */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM records WHERE type = 1")
    LiveData<Double> getTotalIncome();

    /** 查询总支出 */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM records WHERE type = 0")
    LiveData<Double> getTotalExpense();

    /** 查询当月收入 */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM records WHERE type = 1 AND strftime('%Y-%m', datetime(record_time/1000, 'unixepoch', 'localtime')) = :month")
    LiveData<Double> getMonthlyIncome(String month);

    /** 查询当月支出 */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM records WHERE type = 0 AND strftime('%Y-%m', datetime(record_time/1000, 'unixepoch', 'localtime')) = :month")
    LiveData<Double> getMonthlyExpense(String month);

    /** 按分类统计全部支出 */
    @Query("SELECT category, SUM(amount) as total FROM records WHERE type = 0 GROUP BY category ORDER BY total DESC")
    LiveData<List<CategorySum>> getExpenseByCategory();

    /** 按分类统计全部收入 */
    @Query("SELECT category, SUM(amount) as total FROM records WHERE type = 1 GROUP BY category ORDER BY total DESC")
    LiveData<List<CategorySum>> getIncomeByCategory();

    /** 按分类统计指定月支出 */
    @Query("SELECT category, SUM(amount) as total FROM records WHERE type = 0 AND strftime('%Y-%m', datetime(record_time/1000, 'unixepoch', 'localtime')) = :month GROUP BY category ORDER BY total DESC")
    LiveData<List<CategorySum>> getExpenseByCategoryForMonth(String month);

    /** 按分类统计指定月收入 */
    @Query("SELECT category, SUM(amount) as total FROM records WHERE type = 1 AND strftime('%Y-%m', datetime(record_time/1000, 'unixepoch', 'localtime')) = :month GROUP BY category ORDER BY total DESC")
    LiveData<List<CategorySum>> getIncomeByCategoryForMonth(String month);

    /**
     * 查询最近 N 个月的月度汇总（含收入和支出），按月份升序排列
     * 通过两个子查询 UNION 实现同时统计收入和支出，再分组汇总
     */
    @Query("SELECT month, " +
            "SUM(CASE WHEN type = 1 THEN amount ELSE 0 END) as income, " +
            "SUM(CASE WHEN type = 0 THEN amount ELSE 0 END) as expense " +
            "FROM (" +
            "  SELECT strftime('%Y-%m', datetime(record_time/1000, 'unixepoch', 'localtime')) as month, " +
            "         type, amount FROM records" +
            ") GROUP BY month ORDER BY month ASC LIMIT :months")
    LiveData<List<MonthSummary>> getMonthlyTrend(int months);

    /**
     * 查询所有月份的汇总（不限数量），用于完整趋势图
     */
    @Query("SELECT month, " +
            "SUM(CASE WHEN type = 1 THEN amount ELSE 0 END) as income, " +
            "SUM(CASE WHEN type = 0 THEN amount ELSE 0 END) as expense " +
            "FROM (" +
            "  SELECT strftime('%Y-%m', datetime(record_time/1000, 'unixepoch', 'localtime')) as month, " +
            "         type, amount FROM records" +
            ") GROUP BY month ORDER BY month ASC")
    LiveData<List<MonthSummary>> getAllMonthlyTrend();

    /** 查询所有有记录的月份列表 */
    @Query("SELECT DISTINCT strftime('%Y-%m', datetime(record_time/1000, 'unixepoch', 'localtime')) as month FROM records ORDER BY month DESC")
    LiveData<List<String>> getAllMonths();

    /**
     * 查询指定月内每天的收支汇总，用于日历结余显示
     * month 格式：yyyy-MM
     */
    @Query("SELECT day, " +
            "SUM(CASE WHEN type = 1 THEN amount ELSE 0 END) as income, " +
            "SUM(CASE WHEN type = 0 THEN amount ELSE 0 END) as expense " +
            "FROM (" +
            "  SELECT strftime('%Y-%m-%d', datetime(record_time/1000, 'unixepoch', 'localtime')) as day, " +
            "         type, amount FROM records " +
            "  WHERE strftime('%Y-%m', datetime(record_time/1000, 'unixepoch', 'localtime')) = :month" +
            ") GROUP BY day ORDER BY day ASC")
    LiveData<List<DayBalance>> getDayBalancesForMonth(String month);

    /** 查询指定天的所有记录（day 格式：yyyy-MM-dd） */
    @Query("SELECT * FROM records WHERE strftime('%Y-%m-%d', datetime(record_time/1000, 'unixepoch', 'localtime')) = :day ORDER BY record_time DESC")
    LiveData<List<Record>> getRecordsByDay(String day);
}
