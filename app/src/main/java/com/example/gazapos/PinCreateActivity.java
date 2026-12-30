package com.example.gazapos;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PinCreateActivity extends AppCompatActivity {

    private String pin = "";
    private String firstPin = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_pin_create);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.pinRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        int[] keys = {R.id.key0, R.id.key1, R.id.key2, R.id.key3, R.id.key4,
                R.id.key5, R.id.key6, R.id.key7, R.id.key8, R.id.key9};
        for (int i = 0; i < keys.length; i++) {
            String digit = String.valueOf(i);
            findViewById(keys[i]).setOnClickListener(v -> addDigit(digit));
        }

        findViewById(R.id.keyDelete).setOnClickListener(v -> {
            if (!pin.isEmpty()) pin = pin.substring(0, pin.length() - 1);
            updateDots();
        });
        findViewById(R.id.keyNew).setOnClickListener(v -> reset());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void addDigit(String digit) {
        if (pin.length() >= 4) return;
        pin += digit;
        updateDots();
        if (pin.length() < 4) return;

        if (firstPin == null) {
            firstPin = pin;
            pin = "";
            ((TextView) findViewById(R.id.tvTitle)).setText(R.string.pin_confirm);
            updateDots();
        } else if (firstPin.equals(pin)) {
            getSharedPreferences("security", MODE_PRIVATE)
                    .edit().putString("pin", pin).apply();
            Toast.makeText(this, R.string.pin_saved, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, dashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, R.string.pin_mismatch, Toast.LENGTH_SHORT).show();
            reset();
        }
    }

    private void reset() {
        pin = "";
        firstPin = null;
        ((TextView) findViewById(R.id.tvTitle)).setText(R.string.pin_title);
        updateDots();
    }

    private void updateDots() {
        int[] dots = {R.id.dot1, R.id.dot2, R.id.dot3, R.id.dot4};
        for (int i = 0; i < dots.length; i++) {
            findViewById(dots[i]).setBackgroundResource(
                    i < pin.length() ? R.drawable.bg_pin_dot_on : R.drawable.bg_pin_dot_off);
        }
    }
}