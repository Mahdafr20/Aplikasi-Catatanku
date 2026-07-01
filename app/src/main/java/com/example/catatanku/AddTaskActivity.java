package com.example.catatanku;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import java.util.Calendar;
import java.util.UUID;

public class AddTaskActivity extends BaseActivity {
    private EditText subjectInput, titleInput, deadlineInput, descInput;
    private String selectedPriority = "Tinggi";
    private Calendar selectedDate;
    private Button lowBtn, medBtn, highBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            selectedDate = TaskDateUtils.today();
            selectedDate.add(Calendar.DAY_OF_MONTH, 7);
            buildScreen();
        } catch (Exception e) {
            showFatalError("Tambah tugas bermasalah", e);
        }
    }

    private void buildScreen() {
        LinearLayout root = screenWithNav("Tambah");
        LinearLayout content = getContent(root);

        content.addView(header("Tambah Tugas", "Isi detail tugas kuliahmu dengan lengkap."));
        content.addView(smallSpace(18));

        subjectInput = input("Contoh: Pemrograman Aplikasi Bergerak");
        titleInput = input("Contoh: Prototype UI/UX Aplikasi Mobile");
        deadlineInput = input("Pilih deadline");
        deadlineInput.setFocusable(false);
        deadlineInput.setText(TaskDateUtils.formatDate(selectedDate));
        deadlineInput.setOnClickListener(v -> showDatePicker());
        descInput = multilineInput("Tulis detail tugas di sini...");

        labelAndInput(content, "Nama Mata Kuliah", subjectInput);
        labelAndInput(content, "Judul Tugas", titleInput);
        labelAndInput(content, "Deadline", deadlineInput);
        content.addView(text("Prioritas", 13, DARK, Typeface.BOLD));
        content.addView(priorityRow());
        content.addView(smallSpace(18));
        content.addView(descInput);
        content.addView(smallSpace(18));

        Button save = primaryButton("Simpan Tugas");
        save.setOnClickListener(v -> saveTask());
        content.addView(save);
        setContentView(root);
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDate = TaskDateUtils.makeDate(year, month, dayOfMonth);
            deadlineInput.setText(TaskDateUtils.formatDate(selectedDate));
        }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH), selectedDate.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private LinearLayout priorityRow() {
        LinearLayout row = horizontal();
        row.setPadding(0, dp(8), 0, 0);
        lowBtn = priorityButton("Rendah");
        medBtn = priorityButton("Sedang");
        highBtn = priorityButton("Tinggi");
        row.addView(lowBtn, new LinearLayout.LayoutParams(0, dp(44), 1));
        row.addView(medBtn, new LinearLayout.LayoutParams(0, dp(44), 1));
        row.addView(highBtn, new LinearLayout.LayoutParams(0, dp(44), 1));
        refreshPriorityButtons();
        return row;
    }

    private Button priorityButton(String label) {
        Button btn = outlineButton(label);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
        p.setMargins(dp(4), 0, dp(4), 0);
        btn.setLayoutParams(p);
        btn.setOnClickListener(v -> {
            selectedPriority = label;
            refreshPriorityButtons();
        });
        return btn;
    }

    private void refreshPriorityButtons() {
        if (lowBtn == null) return;
        Button[] buttons = {lowBtn, medBtn, highBtn};
        for (Button b : buttons) {
            boolean selected = b.getText().toString().equals(selectedPriority);
            b.setTextColor(selected ? WHITE : MUTED);
            b.setBackground(selected ? rounded(BLUE, 20) : roundedStroke(WHITE, BORDER, 20));
        }
    }

    private void saveTask() {
        String subject = subjectInput.getText().toString().trim();
        String title = titleInput.getText().toString().trim();
        String deadline = deadlineInput.getText().toString().trim();
        String desc = descInput.getText().toString().trim();
        if (subject.isEmpty() || title.isEmpty() || deadline.isEmpty()) {
            toast("Mata kuliah, judul, dan deadline wajib diisi");
            return;
        }
        Task task = new Task(UUID.randomUUID().toString(), subject, title, deadline, selectedPriority, desc, Task.STATUS_BELUM_SELESAI);
        TaskStorage.addTask(this, task);
        toast("Tugas berhasil disimpan");
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
