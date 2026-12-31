package com.example.gazapos;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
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
import com.example.gazapos.db.Invoice;
import com.example.gazapos.db.Payment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

public class CustomerDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";

    private int customerId;
    private Customer customer;
    private final List<Invoice> purchases = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private boolean showPayments = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_customer_details);

        customerId = getIntent().getIntExtra(EXTRA_CUSTOMER_ID, -1);
        if (customerId < 0) {
            finish();
            return;
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.tabPurchases).setOnClickListener(v -> { showPayments = false; render(); });
        findViewById(R.id.tabPayments).setOnClickListener(v -> { showPayments = true; render(); });
        findViewById(R.id.btnCall).setOnClickListener(v -> call());
        findViewById(R.id.btnWhatsapp).setOnClickListener(v -> whatsapp());
        findViewById(R.id.btnRemind).setOnClickListener(v -> pickReminder());
        findViewById(R.id.btnPay).setOnClickListener(v -> askPayment());
        // الضغط على الاسم يفتح شاشة التعديل
        findViewById(R.id.tvName).setOnClickListener(v ->
                startActivity(new Intent(this, CustomerFormActivity.class)
                        .putExtra(CustomerFormActivity.EXTRA_ID, customerId)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        if (customerId < 0) return;
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            Customer c = db.customerDao().getById(customerId);
            if (c == null) {
                runOnUiThread(this::finish);
                return;
            }
            List<Invoice> inv = db.invoiceDao().getByCustomer(customerId);
            List<Payment> pay = db.paymentDao().getByCustomer(customerId);
            runOnUiThread(() -> {
                customer = c;
                purchases.clear();
                purchases.addAll(inv);
                payments.clear();
                payments.addAll(pay);
                render();
            });
        });
    }

    private void render() {
        if (customer == null) return;
        boolean debt = customer.debtBalance > 0;

        ((TextView) findViewById(R.id.tvName)).setText(customer.name);
        ((TextView) findViewById(R.id.tvPhone)).setText(customer.phone == null ? "" : customer.phone);

        TextView tvDebt = findViewById(R.id.tvDebt);
        tvDebt.setText(String.format(Locale.US, "₪ %.2f", customer.debtBalance));
        tvDebt.setTextColor(ContextCompat.getColor(this, debt ? R.color.dash_amber : R.color.cust_paid));

        TextView tabP = findViewById(R.id.tabPurchases);
        TextView tabY = findViewById(R.id.tabPayments);
        tabP.setText(getString(R.string.det_tab_purchases, purchases.size()));
        tabY.setText(getString(R.string.det_tab_payments, payments.size()));
        styleTab(tabP, !showPayments);
        styleTab(tabY, showPayments);

        LinearLayout list = findViewById(R.id.ledgerList);
        list.removeAllViews();
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        if (!showPayments) {
            for (Invoice inv : purchases) {
                addRow(list, inv.number, df.format(new Date(inv.dateTime)),
                        String.format(Locale.US, "₪ %.2f", inv.total),
                        R.color.dash_text, R.color.dash_text);
            }
        } else {
            for (Payment p : payments) {
                addRow(list, getString(R.string.det_payment_label, methodLabel(p.method)),
                        df.format(new Date(p.dateTime)),
                        String.format(Locale.US, "- ₪ %.2f", p.amount),
                        R.color.cust_paid, R.color.cust_paid);
            }
        }

        TextView empty = findViewById(R.id.tvEmpty);
        boolean isEmpty = list.getChildCount() == 0;
        empty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        empty.setText(showPayments ? R.string.det_no_payments : R.string.det_no_purchases);
    }

    private void addRow(LinearLayout list, String title, String date, String amount,
                        int titleColor, int amountColor) {
        View row = getLayoutInflater().inflate(R.layout.item_ledger, list, false);
        TextView t = row.findViewById(R.id.tvLedTitle);
        t.setText(title);
        t.setTextColor(ContextCompat.getColor(this, titleColor));
        ((TextView) row.findViewById(R.id.tvLedDate)).setText(date);
        TextView a = row.findViewById(R.id.tvLedAmount);
        a.setText(amount);
        a.setTextColor(ContextCompat.getColor(this, amountColor));
        list.addView(row);
    }

    private void styleTab(TextView tab, boolean selected) {
        tab.setBackgroundResource(selected ? R.drawable.bg_seg_selected : 0);
        tab.setTextColor(ContextCompat.getColor(this,
                selected ? R.color.splash_primary : R.color.dash_muted));
    }

    private String methodLabel(String method) {
        if ("bank".equals(method)) return getString(R.string.method_bank);
        if ("wallet".equals(method)) return getString(R.string.method_wallet);
        return getString(R.string.method_cash);
    }

    // ---------- الإجراءات ----------

    private String phoneOrToast() {
        String phone = customer == null || customer.phone == null ? "" : customer.phone.trim();
        if (phone.isEmpty()) {
            Toast.makeText(this, R.string.det_no_phone, Toast.LENGTH_SHORT).show();
        }
        return phone;
    }

    private void call() {
        String phone = phoneOrToast();
        if (phone.isEmpty()) return;
        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone))));
    }

    private void whatsapp() {
        String phone = phoneOrToast();
        if (phone.isEmpty()) return;

        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.startsWith("00")) digits = digits.substring(2);
        else if (digits.startsWith("0")) digits = "970" + digits.substring(1);

        String msg = getString(R.string.det_wa_message, customer.name,
                String.format(Locale.US, "%.2f", customer.debtBalance));
        Uri uri = Uri.parse("https://wa.me/" + digits + "?text=" + Uri.encode(msg));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.det_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void pickReminder() {
        if (customer == null) return;
        Calendar cal = Calendar.getInstance();
        if (customer.reminderDate != null) cal.setTimeInMillis(customer.reminderDate);

        new DatePickerDialog(this, (view, y, m, d) -> {
            long millis = new GregorianCalendar(y, m, d).getTimeInMillis();
            AppDatabase.databaseWriteExecutor.execute(() -> {
                customer.reminderDate = millis;
                AppDatabase.getInstance(this).customerDao().update(customer);
                String shown = new SimpleDateFormat("dd/MM", Locale.US).format(new Date(millis));
                runOnUiThread(() -> Toast.makeText(this,
                        getString(R.string.det_remind_set, shown), Toast.LENGTH_SHORT).show());
            });
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void askPayment() {
        if (customer == null) return;
        if (customer.debtBalance <= 0) {
            Toast.makeText(this, R.string.det_no_debt, Toast.LENGTH_SHORT).show();
            return;
        }

        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint(R.string.det_pay_amount);
        input.setTextDirection(View.TEXT_DIRECTION_LTR);

        FrameLayout box = new FrameLayout(this);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);

        new AlertDialog.Builder(this)
                .setTitle(R.string.det_pay_title)
                .setView(box)
                .setPositiveButton(R.string.det_pay_save, (d, w) -> savePayment(input.getText().toString()))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void savePayment(String raw) {
        double amount;
        try {
            amount = Double.parseDouble(raw.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            amount = 0;
        }
        if (amount <= 0) {
            Toast.makeText(this, R.string.det_pay_invalid, Toast.LENGTH_SHORT).show();
            return;
        }

        final double paid = Math.min(amount, customer.debtBalance); // ما بنسمح بدفع أكثر من الدين
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            customer.debtBalance = Math.max(0, Math.round((customer.debtBalance - paid) * 100) / 100.0);
            db.customerDao().update(customer);
            db.paymentDao().insert(new Payment(null, customerId, paid, "cash", null, null,
                    System.currentTimeMillis(), "debt_payment"));
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.det_paid, Toast.LENGTH_SHORT).show();
                load();
            });
        });
    }
}