package com.example.gazapos;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gazapos.databinding.ItemPosProductBinding;
import com.example.gazapos.db.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PosProductAdapter extends RecyclerView.Adapter<PosProductAdapter.PosProductViewHolder> {

    public interface OnPosProductClickListener {
        void onProductClick(Product product);
    }

    private List<Product> products;
    private final OnPosProductClickListener listener;

    public PosProductAdapter(List<Product> products, OnPosProductClickListener listener) {
        this.products = products != null ? products : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<Product> newList) {
        this.products = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PosProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPosProductBinding binding = ItemPosProductBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new PosProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PosProductViewHolder holder, int position) {
        Product product = products.get(position);

        holder.binding.tvProductName.setText(product.name);
        holder.binding.tvProductPrice.setText(String.format(Locale.US, "%.2f ₪", product.sellPrice));

        String qtyText = (product.quantity % 1 == 0)
                ? String.format(Locale.US, "%.0f %s", product.quantity, product.unit)
                : String.format(Locale.US, "%.2f %s", product.quantity, product.unit);
        holder.binding.tvProductQty.setText(qtyText);

        boolean isLowStock = product.quantity <= product.minStock;
        if (isLowStock) {
            holder.binding.cardPosProduct.setCardBackgroundColor(Color.parseColor("#FFF5F6"));
            holder.binding.cardPosProduct.setStrokeColor(Color.parseColor("#FECDD3"));
            holder.binding.tvLowStockBadge.setVisibility(View.VISIBLE);
            holder.binding.tvProductQty.setTextColor(Color.parseColor("#C62828"));
        } else {
            holder.binding.cardPosProduct.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
            holder.binding.cardPosProduct.setStrokeColor(Color.parseColor("#E2E8EA"));
            holder.binding.tvLowStockBadge.setVisibility(View.GONE);
            holder.binding.tvProductQty.setTextColor(Color.parseColor("#7A8A8E"));
        }

        holder.binding.getRoot().setOnClickListener(v -> {
            if (listener != null) listener.onProductClick(product);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class PosProductViewHolder extends RecyclerView.ViewHolder {
        final ItemPosProductBinding binding;

        public PosProductViewHolder(@NonNull ItemPosProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}