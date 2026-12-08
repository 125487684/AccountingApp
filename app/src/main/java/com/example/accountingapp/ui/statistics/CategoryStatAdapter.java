package com.example.accountingapp.ui.statistics;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.accountingapp.data.dao.CategorySum;
import com.example.accountingapp.databinding.ItemCategoryStatBinding;

import java.text.DecimalFormat;
import java.util.List;

/**
 * 分类统计列表适配器（含百分比进度条）
 */
public class CategoryStatAdapter extends ListAdapter<CategorySum, CategoryStatAdapter.ViewHolder> {

    private final DecimalFormat df = new DecimalFormat("0.00");
    private double totalAmount = 0;

    public CategoryStatAdapter() {
        super(DIFF_CALLBACK);
    }

    @Override
    public void submitList(List<CategorySum> list) {
        // 计算总额用于百分比
        totalAmount = 0;
        if (list != null) {
            for (CategorySum item : list) {
                totalAmount += item.total;
            }
        }
        super.submitList(list);
    }

    private static final DiffUtil.ItemCallback<CategorySum> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<CategorySum>() {
                @Override
                public boolean areItemsTheSame(@NonNull CategorySum a, @NonNull CategorySum b) {
                    return a.category.equals(b.category);
                }
                @Override
                public boolean areContentsTheSame(@NonNull CategorySum a, @NonNull CategorySum b) {
                    return a.total == b.total;
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryStatBinding binding = ItemCategoryStatBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), totalAmount);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryStatBinding binding;

        ViewHolder(ItemCategoryStatBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CategorySum item, double total) {
            binding.tvCategory.setText(item.category);
            binding.tvAmount.setText("¥" + df.format(item.total));

            int percent = total > 0 ? (int) Math.round(item.total / total * 100) : 0;
            binding.tvPercent.setText(percent + "%");
            binding.progressBar.setProgress(percent);
        }
    }
}
