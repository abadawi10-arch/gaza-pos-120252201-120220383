package com.example.gazapos;

import android.app.Activity;
import android.content.Intent;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

public final class NavHelper {

    public static void setup(Activity activity, int selectedId) {
        int[] ids = {R.id.navHome, R.id.navSale, R.id.navProducts, R.id.navCustomers};
        for (int id : ids) {
            ViewGroup item = activity.findViewById(id);
            boolean selected = id == selectedId;

            item.getChildAt(0).setBackgroundResource(selected ? R.drawable.bg_dash_nav_pill : 0);
            ((TextView) item.getChildAt(1)).setTextColor(ContextCompat.getColor(activity,
                    selected ? R.color.splash_primary : R.color.dash_nav_off));

            item.setOnClickListener(v -> {
                if (selected) return;
                if (id == R.id.navHome) open(activity, dashboardActivity.class);
                else if (id == R.id.navCustomers) open(activity, CustomersActivity.class);
                else Toast.makeText(activity, R.string.coming_soon, Toast.LENGTH_SHORT).show();
            });
        }
    }

    private static void open(Activity activity, Class<?> target) {
        Intent intent = new Intent(activity, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
    }
}