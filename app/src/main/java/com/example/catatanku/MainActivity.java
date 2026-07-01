package com.example.catatanku;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TaskStorage.ensureSampleTasks(this);

        LinearLayout root = vertical();
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackgroundColor(BLUE);

        TextView logo = centerText("C", 30, BLUE, Typeface.BOLD);
        logo.setBackground(rounded(WHITE, 18));
        root.addView(logo, new LinearLayout.LayoutParams(dp(78), dp(58)));

        root.addView(smallSpace(14));
        root.addView(centerText("Catatanku", 28, WHITE, Typeface.BOLD));
        root.addView(centerText("Catat semua tugasmu dengan mudah", 14, WHITE, Typeface.NORMAL));
        setContentView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(MainActivity.this);
            Intent intent = new Intent(MainActivity.this, session.isLoggedIn() ? HomeActivity.class : OnboardingActivity.class);
            startActivity(intent);
            finish();
        }, 1200);
    }
}
