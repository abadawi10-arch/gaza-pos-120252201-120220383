package com.example.gazapos;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gazapos.db.AppDatabase;
import com.example.gazapos.db.Customer;
import com.example.gazapos.db.CustomerDao;

import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;

public class CustomersActivity extends AppCompatActivity {

    private final CustomerAdapter adapter = new CustomerAdapter();
    private final List<Customer> all = new ArrayList<>();
    private final List<Customer> debtors = new ArrayList<>();
    private boolean debtorsOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_customers);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.custRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            findViewById(R.id.navWrap).setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        RecyclerView rv = findViewById(R.id.rvCustomers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        findViewById(R.id.tabAll).setOnClickListener(v -> { debtorsOnly = false; show(); });
        findViewById(R.id.tabDebtors).setOnClickListener(v -> { debtorsOnly = true; show(); });

        // القائمة الجانبية + إضافة زبون
        findViewById(R.id.btnMenu).setOnClickListener(v -> DrawerHelper.show(this));
        findViewById(R.id.btnAddCustomer).setOnClickListener(v ->
                startActivity(new Intent(this, CustomerFormActivity.class)));

        NavHelper.setup(this, R.id.navCustomers);
        show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            CustomerDao dao = AppDatabase.getInstance(this).customerDao();
            seed(dao);
            List<Customer> result = dao.getAll();
            result.sort((a, b) -> Double.compare(b.debtBalance, a.debtBalance));

            runOnUiThread(() -> {
                all.clear();
                all.addAll(result);
                debtors.clear();
                for (Customer c : result) if (c.debtBalance > 0) debtors.add(c);
                show();
            });
        });
    }

    private void show() {
        adapter.setItems(debtorsOnly ? debtors : all);
        TextView tabAll = findViewById(R.id.tabAll);
        TextView tabDebtors = findViewById(R.id.tabDebtors);
        tabAll.setText(getString(R.string.cust_all, all.size()));
        tabDebtors.setText(getString(R.string.cust_debtors, debtors.size()));
        styleTab(tabAll, !debtorsOnly);
        styleTab(tabDebtors, debtorsOnly);
    }

    private void styleTab(TextView tab, boolean selected) {
        tab.setBackgroundResource(
                selected ? R.drawable.bg_seg_selected : 0);
        tab.setTextColor(ContextCompat.getColor(this,
                selected ? R.color.splash_primary : R.color.dash_muted));
    }

    // بيانات تجريبية أول مرة فقط
    static synchronized void seed(CustomerDao dao) {
        if (!dao.getAll().isEmpty()) return;
        dao.insert(new Customer("أحمد محمود السالم", "0599-441122", null, 285,
                new GregorianCalendar(2026, 11, 28).getTimeInMillis()));
        dao.insert(new Customer("خالد إبراهيم النجار", "0598-773344", null, 140.5,
                new GregorianCalendar(2026, 11, 30).getTimeInMillis()));
        dao.insert(new Customer("أم محمد الشريف", "0597-552211", null, 92, null));
        dao.insert(new Customer("سامي يوسف الحداد", "0592-889900", null, 0, null));
    }
}