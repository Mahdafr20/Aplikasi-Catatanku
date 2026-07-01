package com.example.catatanku;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

public class HomeActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            TaskStorage.ensureSampleTasks(this);
            buildScreen();
        } catch (Exception e) {
            showFatalError("Home bermasalah", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            buildScreen();
        } catch (Exception e) {
            showFatalError("Home bermasalah", e);
        }
    }

    private void buildScreen() {
        LinearLayout root = screenWithNav("Home");
        LinearLayout content = getContent(root);
        SessionManager session = new SessionManager(this);

        content.addView(text("Halo, " + session.getFirstName(), 24, DARK, Typeface.BOLD));
        content.addView(text("Apa tugasmu hari ini?", 13, MUTED, Typeface.NORMAL));
        content.addView(smallSpace(16));

        LinearLayout summary = vertical();
        summary.setPadding(dp(18), dp(16), dp(18), dp(16));
        summary.setBackground(rounded(BLUE, 16));
        summary.addView(text("Ringkasan Tugas", 14, WHITE, Typeface.BOLD));
        LinearLayout row = horizontal();
        row.setGravity(Gravity.CENTER);
        row.addView(summaryItem(String.valueOf(TaskStorage.countActive(this)), "Tugas Aktif"));
        row.addView(summaryItem(String.valueOf(TaskStorage.countDueToday(this)), "Deadline Hari Ini"));
        row.addView(summaryItem(String.valueOf(TaskStorage.countDone(this)), "Selesai"));
        summary.addView(row);
        content.addView(summary, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(smallSpace(14));

        content.addView(aiHomeCard());
        content.addView(smallSpace(10));

        LinearLayout titleRow = horizontal();
        titleRow.addView(text("Tugas Terdekat", 18, DARK, Typeface.BOLD), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button addMini = primaryButton("+");
        addMini.setTextSize(22);
        addMini.setOnClickListener(v -> startActivity(new Intent(this, AddTaskActivity.class)));
        titleRow.addView(addMini, new LinearLayout.LayoutParams(dp(56), dp(50)));
        content.addView(titleRow);

        ArrayList<Task> tasks = TaskStorage.getTasks(this);
        int shown = 0;
        for (Task task : tasks) {
            if (shown >= 3) break;
            content.addView(new TaskCardView(this, task, false));
            shown++;
        }
        if (shown == 0) {
            content.addView(centerText("Belum ada tugas. Tekan tombol + untuk menambah.", 14, MUTED, Typeface.NORMAL));
        }
        setContentView(root);
    }

    private LinearLayout aiHomeCard() {
        LinearLayout card = card();
        card.setBackground(roundedStroke(WHITE, BLUE_SOFT, 16));
        LinearLayout top = horizontal();
        TextView badge = centerText("AI", 13, BLUE, Typeface.BOLD);
        badge.setBackground(rounded(BLUE_SOFT, 18));
        top.addView(badge, new LinearLayout.LayoutParams(dp(48), dp(34)));
        TextView title = text("  Catatanku AI", 16, DARK, Typeface.BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(top);
        card.addView(smallSpace(8));
        card.addView(text(AiEngine.oneLineInsight(this), 13, MUTED, Typeface.NORMAL));
        card.addView(smallSpace(10));
        Button open = softButton("Buka Asisten AI");
        open.setOnClickListener(v -> startActivity(new Intent(this, AiActivity.class)));
        card.addView(open);
        return card;
    }

    private LinearLayout summaryItem(String main, String bottom) {
        LinearLayout item = vertical();
        item.setGravity(Gravity.CENTER);
        TextView top = centerText(main, 22, WHITE, Typeface.BOLD);
        TextView bot = centerText(bottom, 11, WHITE, Typeface.NORMAL);
        item.addView(top);
        item.addView(bot);
        item.setPadding(dp(6), dp(8), dp(6), 0);
        item.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return item;
    }
}
