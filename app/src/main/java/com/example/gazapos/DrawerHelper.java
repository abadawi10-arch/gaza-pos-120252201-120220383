package com.example.gazapos;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public final class DrawerHelper {

    private DrawerHelper() {}

    public static void show(Activity activity) {
        Dialog dialog = new Dialog(activity, R.style.DrawerDialog);
        dialog.setContentView(R.layout.drawer_menu);

        Window window = dialog.getWindow();
        if (window != null) {
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.78f);
            window.setLayout(width, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setGravity(Gravity.RIGHT);
            window.setDimAmount(0.45f);
            WindowCompat.setDecorFitsSystemWindows(window, false);
        }

        View root = dialog.findViewById(R.id.drawerRoot);
        View header = dialog.findViewById(R.id.drawerHeader);
        View footer = dialog.findViewById(R.id.drawerFooter);
        int headerTop = header.getPaddingTop();
        int footerBottom = footer.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            header.setPadding(header.getPaddingLeft(), headerTop + bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            footer.setPadding(footer.getPaddingLeft(), footer.getPaddingTop(),
                    footer.getPaddingRight(), footerBottom + bars.bottom);
            return insets;
        });

        String store = activity.getSharedPreferences("settings", Activity.MODE_PRIVATE)
                .getString("store_name", activity.getString(R.string.dash_store));
        ((TextView) dialog.findViewById(R.id.tvDrawerStore)).setText(store);

        dialog.findViewById(R.id.btnClose).setOnClickListener(v -> dialog.dismiss());
        bind(dialog, R.id.drawerHome, () -> open(activity, dashboardActivity.class));
        bind(dialog, R.id.drawerCategories, () -> soon(activity));
        bind(dialog, R.id.drawerInvoices, () -> soon(activity));
        bind(dialog, R.id.drawerReports, () -> open(activity, ReportsActivity.class));
        bind(dialog, R.id.drawerSettings, () -> open(activity, SettingsActivity.class));
        bind(dialog, R.id.drawerLock, () -> {
            Intent intent = new Intent(activity, PinEnterActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
        });

        dialog.show();
    }

    private static void bind(Dialog dialog, int id, Runnable action) {
        dialog.findViewById(id).setOnClickListener(v -> {
            dialog.dismiss();
            action.run();
        });
    }

    private static void open(Activity activity, Class<?> target) {
        if (activity.getClass() == target) return;
        Intent intent = new Intent(activity, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
    }

    private static void soon(Activity activity) {
        Toast.makeText(activity, R.string.coming_soon, Toast.LENGTH_SHORT).show();
    }
}