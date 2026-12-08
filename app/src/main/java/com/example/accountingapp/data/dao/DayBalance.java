package com.example.accountingapp.data.dao;

/**
 * 单天的收支结余汇总（用于日历视图）
 * day 格式：yyyy-MM-dd
 */
public class DayBalance {
    public String day;
    public double income;
    public double expense;

    /** 当天结余（收入 - 支出），正数为盈余，负数为超支 */
    public double getBalance() {
        return income - expense;
    }
}
