package com.example.accountingapp.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * 账单记录实体类
 */
@Entity(tableName = "records")
public class Record {

    @PrimaryKey(autoGenerate = true)
    private long id;

    /** 金额（正数=收入，负数=支出） */
    @ColumnInfo(name = "amount")
    private double amount;

    /** 类型：0=支出，1=收入 */
    @ColumnInfo(name = "type")
    private int type;

    /** 分类（如：餐饮、交通、工资等） */
    @ColumnInfo(name = "category")
    private String category;

    /** 备注 */
    @ColumnInfo(name = "note")
    private String note;

    /** 记录时间（毫秒时间戳） */
    @ColumnInfo(name = "record_time")
    private long recordTime;

    /** 创建时间 */
    @ColumnInfo(name = "create_time")
    private long createTime;

    public Record() {
        this.createTime = System.currentTimeMillis();
        this.recordTime = System.currentTimeMillis();
    }

    @Ignore
    public Record(double amount, int type, String category, String note, long recordTime) {
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.note = note;
        this.recordTime = recordTime;
        this.createTime = System.currentTimeMillis();
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getRecordTime() { return recordTime; }
    public void setRecordTime(long recordTime) { this.recordTime = recordTime; }

    public long getCreateTime() { return createTime; }
    public void setCreateTime(long createTime) { this.createTime = createTime; }
}
