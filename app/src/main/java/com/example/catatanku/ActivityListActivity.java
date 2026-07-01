package com.example.catatanku;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import java.util.ArrayList;

public class ActivityListActivity extends BaseActivity {
    private LinearLayout listContainer;
    private String selectedFilter = "Semua";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            TaskStorage.ensureSampleTasks(this);
            buildScreen();
        } catch (Exception e) {
            showFatalError("Aktivitas bermasalah", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            renderList();
        } catch (Exception e) {
            showFatalError("Aktivitas bermasalah", e);
        }
    }

    private void buildScreen() {
        LinearLayout root = screenWithNav("Aktivitas");
        LinearLayout content = getContent(root);
        content.addView(header("Aktivitas", "Pantau perkembangan tugas kuliahmu."));
        content.addView(smallSpace(18));
        content.addView(filterRow());
        content.addView(smallSpace(12));

        Button askAi = softButton("Minta Ringkasan AI");
        askAi.setOnClickListener(v -> startActivity(new Intent(this, AiActivity.class)));
        content.addView(askAi);
        content.addView(smallSpace(12));

        listContainer = vertical();
        content.addView(listContainer);
        setContentView(root);
        renderList();
    }

    private LinearLayout filterRow() {
        LinearLayout row = horizontal();
        addFilterButton(row, "Semua");
        addFilterButton(row, Task.STATUS_BERJALAN);
        addFilterButton(row, Task.STATUS_SELESAI);
        return row;
    }

    private void addFilterButton(LinearLayout row, String label) {
        Button btn = outlineButton(label);
        btn.setTextSize(12);
        btn.setOnClickListener(v -> {
            selectedFilter = label;
            buildScreen();
        });
        boolean selected = selectedFilter.equals(label);
        btn.setTextColor(selected ? WHITE : MUTED);
        btn.setBackground(selected ? rounded(BLUE, 20) : roundedStroke(WHITE, BORDER, 20));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
        p.setMargins(dp(4), 0, dp(4), 0);
        row.addView(btn, p);
    }

    private void renderList() {
        if (listContainer == null) return;
        listContainer.removeAllViews();
        ArrayList<Task> tasks = TaskStorage.getByStatus(this, selectedFilter);
        for (Task task : tasks) {
            listContainer.addView(new TaskCardView(this, task, false));
        }
        if (tasks.isEmpty()) {
            listContainer.addView(centerText("Belum ada tugas pada filter ini.", 14, MUTED, Typeface.NORMAL));
        }
    }
}
