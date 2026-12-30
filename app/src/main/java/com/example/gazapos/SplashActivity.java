package com.example.gazapos;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_splash);

        View root = findViewById(R.id.splashRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // هل في رمز PIN محفوظ من قبل؟
        boolean hasPin = getSharedPreferences("security", MODE_PRIVATE).contains("pin");

        // زر الدخول: إذا ما في رمز بوديك على شاشة الإنشاء
        findViewById(R.id.btnLogin).setOnClickListener(v ->
                startActivity(new Intent(this,
                        hasPin ? PinEnterActivity.class : PinCreateActivity.class)));

        // زر الإنشاء: بيختفي إذا في رمز محفوظ
        View btnCreate = findViewById(R.id.btnCreatePin);
        btnCreate.setVisibility(hasPin ? View.GONE : View.VISIBLE);
        btnCreate.setOnClickListener(v ->
                startActivity(new Intent(this, PinCreateActivity.class)));
    }
}