package com.example.gazapos;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gazapos.db.Product;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private final Context context;
    private List<Product> products;
    private final OnProductClickListener listener;

    public ProductAdapter(Context context, List<Product> products, OnProductClickListener listener) {
        this.context = context;
        this.products = products != null ? products : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<Product> newList) {
        this.products = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);

        holder.tvProductName.setText(product.name);
        String codeText = (product.code != null && !product.code.isEmpty()) ? product.code : "بدون كود";
        holder.tvProductMeta.setText("تصنيف #" + product.categoryId + " • " + codeText);
        holder.tvProductPrice.setText(String.format(Locale.US, "%.2f ₪", product.sellPrice));

        String qtyText = (product.quantity % 1 == 0)
                ? String.format(Locale.US, "%.0f %s", product.quantity, product.unit)
                : String.format(Locale.US, "%.2f %s", product.quantity, product.unit);
        holder.tvProductQty.setText(qtyText);

        boolean isLowStock = product.quantity <= product.minStock;
        if (isLowStock) {
            holder.cardProduct.setCardBackgroundColor(Color.parseColor("#FFF5F6"));
            holder.cardProduct.setStrokeColor(Color.parseColor("#FECDD3"));
            holder.tvLowStockBadge.setVisibility(View.VISIBLE);
            holder.tvProductQty.setTextColor(Color.parseColor("#C62828"));
        } else {
            holder.cardProduct.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
            holder.cardProduct.setStrokeColor(Color.parseColor("#E2E8EA"));
            holder.tvLowStockBadge.setVisibility(View.GONE);
            holder.tvProductQty.setTextColor(Color.parseColor("#7A8A8E"));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProductClick(product);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardProduct;
        TextView tvProductName, tvLowStockBadge, tvProductMeta, tvProductPrice, tvProductQty;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            cardProduct = itemView.findViewById(R.id.cardProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvLowStockBadge = itemView.findViewById(R.id.tvLowStockBadge);
            tvProductMeta = itemView.findViewById(R.id.tvProductMeta);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvProductQty = itemView.findViewById(R.id.tvProductQty);
        }
    }

}