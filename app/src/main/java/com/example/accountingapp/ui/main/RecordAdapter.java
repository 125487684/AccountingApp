package com.example.accountingapp.ui.main;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.accountingapp.data.entity.Record;
import com.example.accountingapp.databinding.ItemRecordBinding;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 账单列表适配器
 */
public class RecordAdapter extends ListAdapter<Record, RecordAdapter.ViewHolder> {

    public interface OnItemLongClickListener {
        void onLongClick(Record record);
    }

    private final OnItemLongClickListener listener;
    private final DecimalFormat df = new DecimalFormat("0.00");
    private final SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());

    public RecordAdapter(OnItemLongClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Record> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Record>() {
                @Override
                public boolean areItemsTheSame(@NonNull Record a, @NonNull Record b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Record a, @NonNull Record b) {
                    return a.getAmount() == b.getAmount()
                            && a.getType() == b.getType()
                            && a.getRecordTime() == b.getRecordTime();
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecordBinding binding = ItemRecordBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Record record = getItem(position);
        holder.bind(record);
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(record);
            return true;
        });
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemRecordBinding binding;

        ViewHolder(ItemRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Record record) {
            binding.tvCategory.setText(record.getCategory());
            binding.tvNote.setText(record.getNote() != null && !record.getNote().isEmpty()
                    ? record.getNote() : "暂无备注");
            binding.tvTime.setText(sdf.format(new Date(record.getRecordTime())));

            if (record.getType() == 1) {
                // 收入
                binding.tvAmount.setText("+" + df.format(record.getAmount()));
                binding.tvAmount.setTextColor(
                        binding.getRoot().getContext().getColor(android.R.color.holo_green_dark));
            } else {
                // 支出
                binding.tvAmount.setText("-" + df.format(record.getAmount()));
                binding.tvAmount.setTextColor(
                        binding.getRoot().getContext().getColor(android.R.color.holo_red_dark));
            }
        }
    }
}
