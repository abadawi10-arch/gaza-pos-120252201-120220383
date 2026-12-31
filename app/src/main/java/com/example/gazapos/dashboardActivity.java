package com.example.gazapos;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.gazapos.db.AppDatabase;
import com.example.gazapos.db.Customer;
import com.example.gazapos.db.CustomerDao;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class dashboardActivity extends AppCompatActivity {

    private static final String[][] INVOICES = {
            {"INV-1005", "debt", "أحمد السالم • 20:40", "60.00"},
            {"INV-1004", "cash", "زبون نقدي • 18:15", "41.00"},
            {"INV-1003", "bank", "خالد النجار • 15:05", "75.00"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(
                this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        );

        setContentView(R.layout.activity_dashboard);

        View root = findViewById(R.id.dashRoot);
        View navWrap = findViewById(R.id.navWrap);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    bars.left,
                    bars.top,
                    bars.right,
                    0
            );

            navWrap.setPadding(0, 0, 0, bars.bottom);

            return insets;
        });

        TextView invoiceCount = findViewById(R.id.tvInvoiceCount);
        invoiceCount.setText(
                getString(
                        R.string.dash_invoices_count,
                        INVOICES.length
                )
        );

        TextView salesToday = findViewById(R.id.tvSalesToday);
        salesToday.setText("₪ 201.00");

        TextView lowStock = findViewById(R.id.tvLowStock);
        lowStock.setText(
                getString(R.string.dash_products_count, 4)
        );

        fillInvoices();

        NavHelper.setup(this, R.id.navHome);

        // زر القائمة الجانبية
        View menu = findViewById(R.id.btnMenu);
        if (menu != null) {
            menu.setOnClickListener(v -> DrawerHelper.show(this));
        }

        int[] soon = {
                R.id.btnNewSale,
                R.id.btnAddProduct,
                R.id.btnPayDebt,
                R.id.btnBell
        };

        for (int id : soon) {
            View button = findViewById(id);

            if (button != null) {
                button.setOnClickListener(v ->
                        Toast.makeText(
                                dashboardActivity.this,
                                R.string.coming_soon,
                                Toast.LENGTH_SHORT
                        ).show()
                );
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        String day = new SimpleDateFormat(
                "EEEE",
                Locale.forLanguageTag("ar")
        ).format(new Date());

        TextView salesTitle = findViewById(R.id.tvSalesTitle);

        salesTitle.setText(
                getString(R.string.dash_sales_today, day)
        );

        AppDatabase.databaseWriteExecutor.execute(() -> {

            CustomerDao dao = AppDatabase.getInstance(
                    getApplicationContext()
            ).customerDao();

            CustomersActivity.seed(dao);

            double total = 0.0;

            for (Customer customer : dao.getDebtors()) {
                total += customer.debtBalance;
            }

            String debtText = String.format(
                    Locale.US,
                    "₪ %.2f",
                    total
            );

            runOnUiThread(() -> {
                TextView debts = findViewById(R.id.tvDebts);

                if (debts != null) {
                    debts.setText(debtText);
                }
            });
        });
    }

    private void fillInvoices() {

        LinearLayout list = findViewById(R.id.invoiceList);
        list.removeAllViews();

        for (String[] invoice : INVOICES) {

            View item = getLayoutInflater().inflate(
                    R.layout.item_dash_invoice,
                    list,
                    false
            );

            TextView invoiceId =
                    item.findViewById(R.id.tvInvId);

            TextView invoiceInfo =
                    item.findViewById(R.id.tvInvInfo);

            TextView invoiceAmount =
                    item.findViewById(R.id.tvInvAmount);

            TextView invoiceType =
                    item.findViewById(R.id.tvInvType);

            invoiceId.setText(invoice[0]);
            invoiceInfo.setText(invoice[2]);
            invoiceAmount.setText("₪ " + invoice[3]);

            int textResource;
            int backgroundResource;
            int colorResource;

            if (invoice[1].equals("debt")) {

                textResource = R.string.dash_type_debt;
                backgroundResource =
                        R.drawable.bg_dash_chip_debt;
                colorResource = R.color.dash_amber;

            } else if (invoice[1].equals("cash")) {

                textResource = R.string.dash_type_cash;
                backgroundResource =
                        R.drawable.bg_dash_chip_cash;
                colorResource = R.color.chip_cash_text;

            } else {

                textResource = R.string.dash_type_bank;
                backgroundResource =
                        R.drawable.bg_dash_chip_bank;
                colorResource = R.color.chip_bank_text;
            }

            invoiceType.setText(textResource);

            invoiceType.setBackgroundResource(
                    backgroundResource
            );

            invoiceType.setTextColor(
                    ContextCompat.getColor(
                            this,
                            colorResource
                    )
            );

            list.addView(item);
        }
    }
}