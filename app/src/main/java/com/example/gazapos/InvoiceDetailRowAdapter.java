package com.example.gazapos;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gazapos.databinding.ItemInvoiceDetailRowBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InvoiceDetailRowAdapter extends RecyclerView.Adapter<InvoiceDetailRowAdapter.RowViewHolder> {

    public static class InvoiceRow {
        public final String name;
        public final double quantity;
        public final double subtotal;

        public InvoiceRow(String name, double quantity, double subtotal) {
            this.name = name;
            this.quantity = quantity;
            this.subtotal = subtotal;
        }
    }

    private List<InvoiceRow> items;

    public InvoiceDetailRowAdapter(List<InvoiceRow> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public void updateList(List<InvoiceRow> newList) {
        this.items = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInvoiceDetailRowBinding binding = ItemInvoiceDetailRowBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new RowViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RowViewHolder holder, int position) {
        InvoiceRow row = items.get(position);
        String qtyStr = (row.quantity % 1 == 0)
                ? String.format(Locale.US, "%.0f", row.quantity)
                : String.format(Locale.US, "%.2f", row.quantity);
        holder.binding.tvItemNameQty.setText(row.name + " × " + qtyStr);
        holder.binding.tvItemSubtotal.setText(String.format(Locale.US, "%.2f ₪", row.subtotal));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RowViewHolder extends RecyclerView.ViewHolder {
        final ItemInvoiceDetailRowBinding binding;

        public RowViewHolder(@NonNull ItemInvoiceDetailRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}