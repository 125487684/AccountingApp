package com.example.accountingapp.ui.add;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.accountingapp.R;
import com.example.accountingapp.data.entity.Record;
import com.example.accountingapp.databinding.ActivityAddRecordBinding;
import com.example.accountingapp.viewmodel.RecordViewModel;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 添加/编辑账单记录的 Activity
 */
public class AddRecordActivity extends AppCompatActivity {

    private ActivityAddRecordBinding binding;
    private RecordViewModel viewModel;

    // 支出分类
    private final List<String> expenseCategories = Arrays.asList(
            "餐饮", "交通", "购物", "娱乐", "住房", "医疗", "教育", "其他支出"
    );

    // 收入分类
    private final List<String> incomeCategories = Arrays.asList(
            "工资", "奖金", "副业", "理财", "礼金", "其他收入"
    );

    private int selectedType = 0; // 0=支出 1=收入
    private String selectedCategory = "餐饮";
    private long selectedTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddRecordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // toolbar 在 NestedScrollView 内部，直接设置导航点击
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(RecordViewModel.class);

        selectedTime = System.currentTimeMillis();
        updateTimeDisplay();

        // 类型切换
        binding.toggleType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnExpense) {
                selectedType = 0;
                selectedCategory = expenseCategories.get(0);
                updateCategoryChips(expenseCategories);
            } else if (checkedId == R.id.btnIncome) {
                selectedType = 1;
                selectedCategory = incomeCategories.get(0);
                updateCategoryChips(incomeCategories);
            }
        });

        // 默认选中支出
        binding.btnExpense.setChecked(true);
        updateCategoryChips(expenseCategories);

        // 时间选择
        binding.btnSelectTime.setOnClickListener(v -> showDateTimePicker());

        // 保存
        binding.btnSave.setOnClickListener(v -> saveRecord());
    }

    private void updateTimeDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        binding.tvSelectedTime.setText(sdf.format(new Date(selectedTime)));
    }

    private void updateCategoryChips(List<String> categories) {
        binding.chipGroupCategory.removeAllViews();
        for (String cat : categories) {
            com.google.android.material.chip.Chip chip =
                    new com.google.android.material.chip.Chip(this);
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChecked(cat.equals(selectedCategory));
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) selectedCategory = cat;
            });
            binding.chipGroupCategory.addView(chip);
        }
        // 确保第一个选中
        if (binding.chipGroupCategory.getChildCount() > 0) {
            ((com.google.android.material.chip.Chip)
                    binding.chipGroupCategory.getChildAt(0)).setChecked(true);
        }
    }

    private void showDateTimePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(selectedTime);

        android.app.DatePickerDialog datePicker = new android.app.DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    android.app.TimePickerDialog timePicker = new android.app.TimePickerDialog(
                            this,
                            (v, hourOfDay, minute) -> {
                                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                calendar.set(Calendar.MINUTE, minute);
                                selectedTime = calendar.getTimeInMillis();
                                updateTimeDisplay();
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                    );
                    timePicker.show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.show();
    }

    private void saveRecord() {
        String amountStr = binding.etAmount.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            binding.tilAmount.setError(getString(R.string.error_amount_empty));
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                binding.tilAmount.setError(getString(R.string.error_amount_invalid));
                return;
            }
        } catch (NumberFormatException e) {
            binding.tilAmount.setError(getString(R.string.error_amount_invalid));
            return;
        }
        binding.tilAmount.setError(null);

        String note = binding.etNote.getText().toString().trim();
        Record record = new Record(amount, selectedType, selectedCategory, note, selectedTime);
        viewModel.insert(record);

        Toast.makeText(this, R.string.save_success, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
