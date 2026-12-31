package com.example.gazapos;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.widget.EditText;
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
import com.example.gazapos.db.Customer;
import com.example.gazapos.db.CustomerDao;

public class CustomerFormActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "customer_id";

    private EditText etName, etPhone, etNotes;
    private Customer editing;

    // منتقي جهات الاتصال الخاص بالنظام (ما بيحتاج صلاحية READ_CONTACTS)
    private final ActivityResultLauncher<Intent> contactPicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null
                        || result.getData().getData() == null) return;
                String[] cols = {
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER};
                try (Cursor c = getContentResolver().query(
                        result.getData().getData(), cols, null, null, null)) {
                    if (c != null && c.moveToFirst()) {
                        etName.setText(c.getString(0));
                        etPhone.setText(c.getString(1));
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_customer_form);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.formRoot), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etNotes = findViewById(R.id.etNotes);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnImportContact).setOnClickListener(v -> contactPicker.launch(
                new Intent(Intent.ACTION_PICK,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI)));
        findViewById(R.id.btnSave).setOnClickListener(v -> save());

        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        if (id >= 0) loadForEdit(id);
    }

    private void loadForEdit(int id) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Customer c = AppDatabase.getInstance(this).customerDao().getById(id);
            if (c == null) return;
            runOnUiThread(() -> {
                editing = c;
                etName.setText(c.name);
                etPhone.setText(c.phone);
                etNotes.setText(c.notes);
            });
        });
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError(getString(R.string.form_required));
            return;
        }
        if (phone.isEmpty()) {
            etPhone.setError(getString(R.string.form_required));
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            CustomerDao dao = AppDatabase.getInstance(this).customerDao();
            String savedNotes = notes.isEmpty() ? null : notes;
            if (editing != null) {
                editing.name = name;
                editing.phone = phone;
                editing.notes = savedNotes;
                dao.update(editing);
            } else {
                dao.insert(new Customer(name, phone, savedNotes, 0, null));
            }
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.form_saved, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}