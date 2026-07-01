package com.example.catatanku;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

public class DetailTaskActivity extends BaseActivity {
    private Task task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            String id = getIntent().getStringExtra("task_id");
            task = TaskStorage.findById(this, id);
            if (task == null) {
                toast("Tugas tidak ditemukan");
                finish();
                return;
            }
            buildScreen();
        } catch (Exception e) {
            showFatalError("Detail tugas bermasalah", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            if (task != null) {
                task = TaskStorage.findById(this, task.getId());
                if (task != null) buildScreen();
            }
        } catch (Exception e) {
            showFatalError("Detail tugas bermasalah", e);
        }
    }

    private void buildScreen() {
        LinearLayout root = screenNoNav();
        root.addView(backHeader("Detail Tugas"));
        root.addView(smallSpace(12));

        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(centerText(task.getTitle(), 20, DARK, Typeface.BOLD));
        card.addView(centerText("Mata Kuliah", 12, MUTED, Typeface.NORMAL));
        card.addView(centerText(task.getSubject(), 14, DARK, Typeface.BOLD));
        card.addView(smallSpace(14));
        card.addView(text("Deadline", 13, DARK, Typeface.BOLD));
        card.addView(text(task.getDeadline(), 13, DARK, Typeface.BOLD));
        card.addView(text(TaskDateUtils.deadlineStatus(task.getDeadline(), task.isDone()), 12, MUTED, Typeface.BOLD));
        card.addView(smallSpace(14));
        card.addView(text("Prioritas", 13, DARK, Typeface.BOLD));
        LinearLayout priorityRow = horizontal();
        priorityRow.addView(priorityPill(task.getPriority()));
        card.addView(priorityRow);
        card.addView(smallSpace(14));
        card.addView(text("Status", 13, DARK, Typeface.BOLD));
        LinearLayout statusRow = horizontal();
        statusRow.addView(statusPill(task.getStatus()));
        card.addView(statusRow);
        root.addView(card);

        root.addView(text("Deskripsi", 18, DARK, Typeface.BOLD));
        LinearLayout descCard = card();
        descCard.addView(centerText(task.getDescription().isEmpty() ? "Tidak ada deskripsi." : task.getDescription(), 14, MUTED, Typeface.NORMAL));
        root.addView(descCard);

        Button done = primaryButton(task.isDone() ? "Kembalikan ke Berjalan" : "Tandai Selesai");
        done.setBackground(rounded(task.isDone() ? ORANGE : GREEN, 12));
        done.setOnClickListener(v -> {
            boolean wasDone = task.isDone();
            task.setStatus(wasDone ? Task.STATUS_BERJALAN : Task.STATUS_SELESAI);
            TaskStorage.updateTask(this, task);
            toast(wasDone ? "Status dikembalikan" : "Tugas ditandai selesai");
            buildScreen();
        });
        root.addView(done);
        root.addView(smallSpace(12));

        Button askAi = softButton("Tanya AI tentang tugas ini");
        askAi.setOnClickListener(v -> {
            Intent intent = new Intent(this, AiActivity.class);
            intent.putExtra("task_title", task.getTitle());
            startActivity(intent);
        });
        root.addView(askAi);
        root.addView(smallSpace(12));

        Button edit = outlineButton("Edit Tugas");
        edit.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditTaskActivity.class);
            intent.putExtra("task_id", task.getId());
            startActivity(intent);
        });
        root.addView(edit);
        root.addView(smallSpace(12));

        Button delete = outlineButton("Hapus Tugas");
        delete.setTextColor(RED);
        delete.setBackground(roundedStroke(WHITE, RED, 12));
        delete.setOnClickListener(v -> {
            TaskStorage.deleteTask(this, task.getId());
            toast("Tugas dihapus");
            finish();
        });
        root.addView(delete);
        setContentView(root);
    }
}
