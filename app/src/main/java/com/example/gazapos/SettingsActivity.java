package com.example.gazapos;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.gazapos.db.AppDatabase;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private TextView tvLastBackup;

    private final ActivityResultLauncher<String> exportLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/octet-stream"), uri -> {
                if (uri != null) doExport(uri);
            });

    private final ActivityResultLauncher<String[]> importLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) confirmRestore(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.setRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int ime = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            v.setPadding(bars.left, bars.top, bars.right, ime);
            findViewById(R.id.navWrap).setPadding(0, 0, 0, ime > 0 ? 0 : bars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        tvLastBackup = findViewById(R.id.tvLastBackup);

        bindPref(R.id.etStoreName, "store_name", getString(R.string.dash_store));
        bindPref(R.id.etStorePhone, "store_phone", getString(R.string.set_store_phone_default));
        bindPref(R.id.etStoreAddress, "store_address", getString(R.string.set_store_address_default));

        MaterialSwitch sw = findViewById(R.id.swLowStock);
        sw.setChecked(prefs.getBoolean("low_stock_alerts", true));
        sw.setOnCheckedChangeListener((b, checked) ->
                prefs.edit().putBoolean("low_stock_alerts", checked).apply());

        findViewById(R.id.btnMenu).setOnClickListener(v -> DrawerHelper.show(this));
        findViewById(R.id.btnExport).setOnClickListener(v -> exportLauncher.launch(
                "gazapos-backup-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US)
                        .format(new Date()) + ".db"));
        findViewById(R.id.btnRestore).setOnClickListener(v ->
                importLauncher.launch(new String[]{"*/*"}));
        findViewById(R.id.btnChangePin).setOnClickListener(v ->
                startActivity(new Intent(this, PinCreateActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setMessage(R.string.set_about_message)
                        .setPositiveButton(R.string.set_ok, null)
                        .show());

        NavHelper.setup(this, 0);
        updateLastBackup();
    }

    /** يعبّي الحقل من SharedPreferences ويحفظ كل تغيير مباشرة. */
    private void bindPref(int viewId, String key, String fallback) {
        EditText et = findViewById(viewId);
        et.setText(prefs.getString(key, fallback));
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                prefs.edit().putString(key, s.toString().trim()).apply();
            }
        });
    }

    private void updateLastBackup() {
        long t = prefs.getLong("last_backup", 0);
        String text = t == 0
                ? getString(R.string.set_never)
                : new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(new Date(t))
                .replace("AM", "ص").replace("PM", "م");
        tvLastBackup.setText(getString(R.string.set_last_backup, text));
    }

    // ---------- تصدير ----------

    private void doExport(android.net.Uri uri) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(this);
                // ندمج ملف WAL داخل الملف الرئيسي قبل النسخ
                db.getOpenHelper().getWritableDatabase().query("PRAGMA wal_checkpoint(FULL)").close();

                File file = getDatabasePath(AppDatabase.DB_NAME);
                try (InputStream in = new FileInputStream(file);
                     OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out == null) throw new IOException("no stream");
                    copy(in, out);
                }
                prefs.edit().putLong("last_backup", System.currentTimeMillis()).apply();
                runOnUiThread(() -> {
                    updateLastBackup();
                    Toast.makeText(this, R.string.set_export_ok, Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, R.string.set_export_fail, Toast.LENGTH_LONG).show());
            }
        });
    }

    // ---------- استعادة ----------

    private void confirmRestore(android.net.Uri uri) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.set_restore_title)
                .setMessage(R.string.set_restore_msg)
                .setPositiveButton(R.string.set_restore, (d, w) -> doRestore(uri))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void doRestore(android.net.Uri uri) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            File tmp = new File(getCacheDir(), "restore.tmp");
            try {
                try (InputStream in = getContentResolver().openInputStream(uri);
                     OutputStream out = new FileOutputStream(tmp)) {
                    if (in == null) throw new IOException("no stream");
                    copy(in, out);
                }

                // نتأكد إنه ملف SQLite فعلاً قبل ما نستبدل قاعدة البيانات
                byte[] head = new byte[16];
                try (InputStream in = new FileInputStream(tmp)) {
                    if (in.read(head) != 16 || !new String(head, StandardCharsets.US_ASCII)
                            .startsWith("SQLite format 3")) {
                        tmp.delete();
                        runOnUiThread(() -> Toast.makeText(this,
                                R.string.set_restore_invalid, Toast.LENGTH_LONG).show());
                        return;
                    }
                }

                AppDatabase.closeInstance();
                File db = getDatabasePath(AppDatabase.DB_NAME);
                new File(db.getPath() + "-wal").delete();
                new File(db.getPath() + "-shm").delete();
                try (InputStream in = new FileInputStream(tmp);
                     OutputStream out = new FileOutputStream(db)) {
                    copy(in, out);
                }
                tmp.delete();

                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.set_restore_ok, Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(this, SplashActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                });
            } catch (Exception e) {
                tmp.delete();
                runOnUiThread(() ->
                        Toast.makeText(this, R.string.set_restore_fail, Toast.LENGTH_LONG).show());
            }
        });
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        out.flush();
    }
}