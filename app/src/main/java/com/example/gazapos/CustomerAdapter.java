package com.example.gazapos;

import android.content.Intent;
import android.text.BidiFormatter;
import android.text.TextDirectionHeuristics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gazapos.db.Customer;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.Holder> {

    private final List<Customer> items = new ArrayList<>();

    public void setItems(List<Customer> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView avatar, name, info, amount;

        Holder(View v) {
            super(v);
            avatar = v.findViewById(R.id.tvAvatar);
            name = v.findViewById(R.id.tvName);
            info = v.findViewById(R.id.tvInfo);
            amount = v.findViewById(R.id.tvAmount);
        }
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Customer c = items.get(position);
        boolean debt = c.debtBalance > 0;
        android.content.Context ctx = h.itemView.getContext();

        h.name.setText(c.name);
        h.avatar.setText(c.name.isEmpty() ? "" : c.name.substring(0, 1));
        h.avatar.setBackgroundResource(debt ? R.drawable.bg_avatar_debt : R.drawable.bg_avatar_paid);
        h.avatar.setTextColor(ContextCompat.getColor(ctx,
                debt ? R.color.dash_amber : R.color.splash_primary));

        String phone = BidiFormatter.getInstance().unicodeWrap(
                c.phone == null ? "" : c.phone, TextDirectionHeuristics.LTR);
        if (c.reminderDate == null) {
            h.info.setText(phone);
        } else {
            String date = new SimpleDateFormat("dd/MM", Locale.US).format(new Date(c.reminderDate));
            h.info.setText(ctx.getString(R.string.cust_reminder, phone, date));
        }

        h.amount.setText(String.format(Locale.US, "₪ %.2f", c.debtBalance));
        h.amount.setTextColor(ContextCompat.getColor(ctx,
                debt ? R.color.dash_amber : R.color.cust_paid));

        // فتح شاشة حساب الزبون
        final int customerId = c.id;
        h.itemView.setOnClickListener(v -> ctx.startActivity(
                new Intent(ctx, CustomerDetailsActivity.class)
                        .putExtra(CustomerDetailsActivity.EXTRA_CUSTOMER_ID, customerId)));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}