package com.example.accountingapp.data.dao;

/**
 * 月度汇总统计结果类
 * month: 格式 yyyy-MM
 * income: 当月收入总和
 * expense: 当月支出总和
 */
public class MonthSummary {
    public String month;
    public double income;
    public double expense;

    /** 计算当月结余 */
    public double getBalance() {
        return income - expense;
    }
}
