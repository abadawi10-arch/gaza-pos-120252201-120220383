package com.example.gazapos;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PinEnterActivity extends AppCompatActivity {

    private String pin = "";
    private SharedPreferences prefs;
    private TextView tvHint;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_pin_enter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.pinRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("security", MODE_PRIVATE);
        tvHint = findViewById(R.id.tvHint);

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
        findViewById(R.id.keyNew).setOnClickListener(v -> {
            pin = "";
            updateDots();
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        if (isLocked()) startLockTimer();
        else showAttempts();
    }

    private void addDigit(String digit) {
        if (isLocked() || pin.length() >= 4) return;
        pin += digit;
        updateDots();
        if (pin.length() == 4) checkPin();
    }

    private void checkPin() {
        if (pin.equals(prefs.getString("pin", ""))) {
            prefs.edit().remove("attempts").remove("lockUntil").apply();
            Intent intent = new Intent(this, dashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return;
        }

        int attempts = prefs.getInt("attempts", 0) + 1;
        Toast.makeText(this, R.string.pin_wrong, Toast.LENGTH_SHORT).show();
        pin = "";
        updateDots();

        if (attempts >= 5) {
            prefs.edit().putInt("attempts", 0)
                    .putLong("lockUntil", System.currentTimeMillis() + 30_000).apply();
            startLockTimer();
        } else {
            prefs.edit().putInt("attempts", attempts).apply();
            showAttempts();
        }
    }

    private boolean isLocked() {
        return prefs.getLong("lockUntil", 0) > System.currentTimeMillis();
    }

    private void showAttempts() {
        tvHint.setText(getString(R.string.pin_attempts, prefs.getInt("attempts", 0)));
    }

    private void startLockTimer() {
        long left = prefs.getLong("lockUntil", 0) - System.currentTimeMillis();
        timer = new CountDownTimer(left, 1000) {
            @Override
            public void onTick(long ms) {
                tvHint.setText(getString(R.string.pin_locked, (int) (ms / 1000) + 1));
            }

            @Override
            public void onFinish() {
                showAttempts();
            }
        }.start();
    }

    private void updateDots() {
        int[] dots = {R.id.dot1, R.id.dot2, R.id.dot3, R.id.dot4};
        for (int i = 0; i < dots.length; i++) {
            findViewById(dots[i]).setBackgroundResource(
                    i < pin.length() ? R.drawable.bg_pin_dot_on : R.drawable.bg_pin_dot_off);
        }
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }
}