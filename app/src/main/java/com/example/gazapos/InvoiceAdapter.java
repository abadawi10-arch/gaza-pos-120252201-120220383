package com.example.gazapos;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gazapos.databinding.ItemInvoiceBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.InvoiceViewHolder> {

    public static class InvoiceItem {
        public final String number;
        public final String dateTime;
        public final String paymentType;
        public final double amount;

        public InvoiceItem(String number, String dateTime, String paymentType, double amount) {
            this.number = number;
            this.dateTime = dateTime;
            this.paymentType = paymentType;
            this.amount = amount;
        }
    }

    public interface OnInvoiceClickListener {
        void onInvoiceClick(InvoiceItem item);
    }

    private List<InvoiceItem> items;
    private final OnInvoiceClickListener listener;

    public InvoiceAdapter(List<InvoiceItem> items, OnInvoiceClickListener listener) {
        this.items = items != null ? items : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<InvoiceItem> newList) {
        this.items = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInvoiceBinding binding = ItemInvoiceBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new InvoiceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceViewHolder holder, int position) {
        InvoiceItem item = items.get(position);
        holder.binding.tvInvoiceNumber.setText(item.number);
        holder.binding.tvInvoiceDateTime.setText(item.dateTime);
        holder.binding.tvPaymentBadge.setText(item.paymentType);
        holder.binding.tvInvoiceAmount.setText(String.format(Locale.US, "%.2f ₪", item.amount));

        int bgColor;
        int textColor;
        switch (item.paymentType) {
            case "دين":
                bgColor = Color.parseColor("#FEF3C7");
                textColor = Color.parseColor("#B45309");
                break;
            case "كاش":
                bgColor = Color.parseColor("#DCFCE7");
                textColor = Color.parseColor("#15803D");
                break;
            case "بنكي":
                bgColor = Color.parseColor("#E0F2FE");
                textColor = Color.parseColor("#0284C7");
                break;
            case "محفظة":
                bgColor = Color.parseColor("#F3E8FF");
                textColor = Color.parseColor("#7E22CE");
                break;
            default:
                bgColor = Color.parseColor("#CCFBF1");
                textColor = Color.parseColor("#0F766E");
                break;
        }

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(bgColor);
        badgeBg.setCornerRadius(16f);
        holder.binding.tvPaymentBadge.setBackground(badgeBg);
        holder.binding.tvPaymentBadge.setTextColor(textColor);

        holder.binding.getRoot().setOnClickListener(v -> {
            if (listener != null) listener.onInvoiceClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        final ItemInvoiceBinding binding;

        public InvoiceViewHolder(@NonNull ItemInvoiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}