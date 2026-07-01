package com.example.catatanku;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OnboardingActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = vertical();
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(40), dp(28), dp(32));
        root.setBackgroundColor(BG);

        TextView check = centerText("✓", 56, BLUE, Typeface.BOLD);
        check.setBackground(rounded(BLUE_SOFT, 80));
        root.addView(check, new LinearLayout.LayoutParams(dp(150), dp(120)));
        root.addView(smallSpace(26));

        root.addView(centerText("Kelola Catatan dan\nTugas Kuliahmu", 24, DARK, Typeface.BOLD));
        root.addView(smallSpace(120));
        root.addView(centerText("Catat tugas, simpan deadline, dan pantau\naktivitas kuliahmu dalam satu aplikasi.", 14, MUTED, Typeface.NORMAL));
        root.addView(smallSpace(28));

        Button mulai = primaryButton("Mulai");
        mulai.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        root.addView(mulai);
        setContentView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }
}
