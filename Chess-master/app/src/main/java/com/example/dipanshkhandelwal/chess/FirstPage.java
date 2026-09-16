package com.example.dipanshkhandelwal.chess;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Build;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

public class FirstPage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(android.graphics.Color.BLACK);
            getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
        }
        setContentView(R.layout.activity_first_page);

        ImageView btnTwoPlayer = findViewById(R.id.btn_two_player);
        ImageView btnOnline    = findViewById(R.id.btn_online);
        ImageView btnVsAi      = findViewById(R.id.btn_vs_ai);
        ImageView btnProfile   = findViewById(R.id.btn_profile);
        ImageView btnSettings  = findViewById(R.id.btn_settings);

        // Same-phone 2 Player
        setupButtonAnimation(btnTwoPlayer, v -> {
            Intent intent = new Intent(FirstPage.this, MainActivity.class);
            intent.putExtra("isAiMode", false);
            intent.putExtra("isOnlineMode", false);
            startActivity(intent);
        });

        // Online Multiplayer
        setupButtonAnimation(btnOnline, v -> {
            startActivity(new Intent(FirstPage.this, OnlineLobby.class));
        });

        // VS AI
        setupButtonAnimation(btnVsAi, v -> {
            Intent intent = new Intent(FirstPage.this, MainActivity.class);
            intent.putExtra("isAiMode", true);
            intent.putExtra("isOnlineMode", false);
            startActivity(intent);
        });

        // Profile dialog / toast
        if (btnProfile != null) {
            setupButtonAnimation(btnProfile, v -> {
                Toast.makeText(FirstPage.this, "Player Profile: Guest", Toast.LENGTH_SHORT).show();
            });
        }

        // Settings dialog
        if (btnSettings != null) {
            setupButtonAnimation(btnSettings, v -> {
                showSettingsDialog();
            });
        }
    }

    private void setupButtonAnimation(View button, View.OnClickListener listener) {
        if (button == null) return;
        button.setOnClickListener(v -> {
            v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(80).withEndAction(() -> {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80).withEndAction(() -> {
                    listener.onClick(v);
                }).start();
            }).start();
        });
    }

    private void showSettingsDialog() {
        new AlertDialog.Builder(this)
            .setTitle("⚙️ Settings")
            .setMessage("Chess Master v2.0\n\n• Sound Effects: ON\n• Theme: Classic 3D Wood\n• Difficulty: Easy / Medium")
            .setPositiveButton("OK", null)
            .show();
    }
}