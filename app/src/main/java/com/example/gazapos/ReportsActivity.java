package com.example.gazapos;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.gazapos.db.AppDatabase;
import com.example.gazapos.db.MethodTotal;
import com.example.gazapos.db.TopProduct;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportsActivity extends AppCompatActivity {

    // لحد ما تنربط شاشة البيع: إذا ما في فواتير بنعرض أرقام التصميم التجريبية
    private static final boolean DEMO_WHEN_EMPTY = true;

    private int period = 0; // 0 اليوم، 1 الأسبوع، 2 الشهر
    private TextView[] tabs;

    private static class Report {
        double sales, profit;
        final Map<String, Double> methods = new LinkedHashMap<>();
        final List<TopProduct> top = new ArrayList<>();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_reports);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.repRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            findViewById(R.id.navWrap).setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        tabs = new TextView[]{findViewById(R.id.tabToday), findViewById(R.id.tabWeek),
                findViewById(R.id.tabMonth)};
        for (int i = 0; i < tabs.length; i++) {
            final int p = i;
            tabs[i].setOnClickListener(v -> {
                period = p;
                styleTabs();
                load();
            });
        }

        findViewById(R.id.btnMenu).setOnClickListener(v -> DrawerHelper.show(this));
        NavHelper.setup(this, 0); // ولا تبويب محدد
        styleTabs();
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void styleTabs() {
        for (int i = 0; i < tabs.length; i++) {
            boolean selected = i == period;
            tabs[i].setBackgroundResource(selected ? R.drawable.bg_seg_selected : 0);
            tabs[i].setTextColor(ContextCompat.getColor(this,
                    selected ? R.color.splash_primary : R.color.dash_muted));
        }
    }

    private void load() {
        Calendar start = Calendar.getInstance();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        if (period == 1) start.add(Calendar.DAY_OF_YEAR, -6);
        else if (period == 2) start.set(Calendar.DAY_OF_MONTH, 1);

        Calendar end = Calendar.getInstance();
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);

        final long from = start.getTimeInMillis();
        final long to = end.getTimeInMillis();
        final int p = period;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            Report r = new Report();

            if (DEMO_WHEN_EMPTY && db.invoiceDao().count() == 0) {
                fillDemo(r, p);
            } else {
                r.sales = db.invoiceDao().sumTotal(from, to);
                r.profit = db.invoiceItemDao().sumMargin(from, to) - db.invoiceDao().sumDiscount(from, to);
                for (MethodTotal m : db.invoiceDao().methodTotals(from, to)) {
                    r.methods.put(m.method, m.amount);
                }
                r.top.addAll(db.invoiceItemDao().topProducts(from, to));
            }
            runOnUiThread(() -> {
                if (!isFinishing()) render(r);
            });
        });
    }

    private void fillDemo(Report r, int p) {
        double k = p == 0 ? 1 : p == 1 ? 4 : 15;
        r.sales = 251.00 * k;
        r.profit = 64.50 * k;
        r.methods.put("bank", 30.0);
        r.methods.put("debt", 28.0);
        r.methods.put("cash", 25.0);
        r.methods.put("wallet", 17.0);
        TopProduct a = new TopProduct();
        a.name = "أرز بسمتي";
        a.unit = "كجم";
        a.qty = 8 * k;
        TopProduct b = new TopProduct();
        b.name = "عصير برتقال";
        b.unit = "قطع";
        b.qty = 6 * k;
        r.top.add(a);
        r.top.add(b);
    }

    private void render(Report r) {
        ((TextView) findViewById(R.id.tvSales)).setText(money(r.sales));
        ((TextView) findViewById(R.id.tvProfit)).setText(money(r.profit));

        // توزيع طرق الدفع
        LinearLayout methods = findViewById(R.id.methodsList);
        methods.removeAllViews();
        double total = 0;
        for (double v : r.methods.values()) total += v;

        List<Map.Entry<String, Double>> entries = new ArrayList<>(r.methods.entrySet());
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        if (total > 0) {
            for (Map.Entry<String, Double> e : entries) {
                float pct = (float) (e.getValue() / total * 100);
                int[] meta = methodMeta(e.getKey());

                View row = getLayoutInflater().inflate(R.layout.item_report_method, methods, false);
                ((TextView) row.findViewById(R.id.tvMethodName)).setText(meta[0]);
                ((TextView) row.findViewById(R.id.tvMethodPct))
                        .setText(String.format(Locale.US, "%d%%", Math.round(pct)));

                View fill = row.findViewById(R.id.barFill);
                View rest = row.findViewById(R.id.barRest);
                fill.setBackgroundResource(meta[1]);
                ((LinearLayout.LayoutParams) fill.getLayoutParams()).weight = pct;
                ((LinearLayout.LayoutParams) rest.getLayoutParams()).weight = 100 - pct;
                methods.addView(row);
            }
        }

        // أعلى المنتجات
        LinearLayout top = findViewById(R.id.topList);
        top.removeAllViews();
        if (r.top.isEmpty()) {
            View row = getLayoutInflater().inflate(R.layout.item_report_top, top, false);
            TextView name = row.findViewById(R.id.tvTopName);
            name.setText(R.string.rep_empty);
            name.setTextColor(ContextCompat.getColor(this, R.color.dash_muted));
            top.addView(row);
        } else {
            int rank = 1;
            for (TopProduct t : r.top) {
                View row = getLayoutInflater().inflate(R.layout.item_report_top, top, false);
                ((TextView) row.findViewById(R.id.tvTopName)).setText(rank + ". " + t.name);
                String qty = t.qty == Math.floor(t.qty)
                        ? String.valueOf((long) t.qty)
                        : String.format(Locale.US, "%.1f", t.qty);
                ((TextView) row.findViewById(R.id.tvTopQty)).setText(qty + " " + t.unit);
                top.addView(row);
                rank++;
            }
        }
    }

    private static String money(double v) {
        return String.format(Locale.US, "₪ %.2f", v);
    }

    /** [اسم الطريقة، خلفية الشريط] */
    private static int[] methodMeta(String method) {
        switch (method == null ? "" : method) {
            case "bank":
                return new int[]{R.string.method_bank, R.drawable.bg_bar_bank};
            case "debt":
                return new int[]{R.string.method_debt, R.drawable.bg_bar_debt};
            case "wallet":
                return new int[]{R.string.method_wallet, R.drawable.bg_bar_wallet};
            default:
                return new int[]{R.string.method_cash, R.drawable.bg_bar_cash};
        }
    }
}