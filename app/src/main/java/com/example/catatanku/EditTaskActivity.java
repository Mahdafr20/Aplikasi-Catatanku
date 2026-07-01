package com.example.catatanku;

import android.app.DatePickerDialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import java.util.Calendar;

public class EditTaskActivity extends BaseActivity {
    private Task task;
    private EditText subjectInput, titleInput, deadlineInput, descInput;
    private String selectedPriority;
    private Calendar selectedDate;
    private Button lowBtn, medBtn, highBtn, belumBtn, jalanBtn, selesaiBtn;
    private String selectedStatus;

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
            selectedPriority = task.getPriority();
            selectedStatus = task.getStatus();
            selectedDate = TaskDateUtils.parseDate(task.getDeadline());
            if (selectedDate == null) selectedDate = TaskDateUtils.today();
            buildScreen();
        } catch (Exception e) {
            showFatalError("Edit tugas bermasalah", e);
        }
    }

    private void buildScreen() {
        LinearLayout root = screenNoNav();
        root.addView(backHeader("Edit Tugas"));
        root.addView(text("Ubah data tugas kuliahmu.", 13, MUTED, Typeface.NORMAL));
        root.addView(smallSpace(18));

        subjectInput = input("Nama mata kuliah");
        titleInput = input("Judul tugas");
        deadlineInput = input("Deadline");
        descInput = multilineInput("Deskripsi");
        subjectInput.setText(task.getSubject());
        titleInput.setText(task.getTitle());
        deadlineInput.setText(TaskDateUtils.formatDate(selectedDate));
        deadlineInput.setFocusable(false);
        deadlineInput.setOnClickListener(v -> showDatePicker());
        descInput.setText(task.getDescription());

        labelAndInput(root, "Nama Mata Kuliah", subjectInput);
        labelAndInput(root, "Judul Tugas", titleInput);
        labelAndInput(root, "Deadline", deadlineInput);
        root.addView(text("Prioritas", 13, DARK, Typeface.BOLD));
        root.addView(priorityRow());
        root.addView(smallSpace(14));
        root.addView(text("Status", 13, DARK, Typeface.BOLD));
        root.addView(statusRow());
        root.addView(smallSpace(14));
        labelAndInput(root, "Deskripsi", descInput);

        Button save = primaryButton("Simpan Perubahan");
        save.setOnClickListener(v -> save());
        root.addView(save);
        root.addView(smallSpace(12));
        Button cancel = outlineButton("Batal");
        cancel.setOnClickListener(v -> finish());
        root.addView(cancel);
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
        lowBtn = chipButton("Rendah");
        medBtn = chipButton("Sedang");
        highBtn = chipButton("Tinggi");
        lowBtn.setOnClickListener(v -> { selectedPriority = "Rendah"; refreshPriorityButtons(); });
        medBtn.setOnClickListener(v -> { selectedPriority = "Sedang"; refreshPriorityButtons(); });
        highBtn.setOnClickListener(v -> { selectedPriority = "Tinggi"; refreshPriorityButtons(); });
        row.addView(lowBtn);
        row.addView(medBtn);
        row.addView(highBtn);
        refreshPriorityButtons();
        return row;
    }

    private LinearLayout statusRow() {
        LinearLayout row = horizontal();
        row.setPadding(0, dp(8), 0, 0);
        belumBtn = chipButton(Task.STATUS_BELUM_SELESAI);
        jalanBtn = chipButton(Task.STATUS_BERJALAN);
        selesaiBtn = chipButton(Task.STATUS_SELESAI);
        belumBtn.setOnClickListener(v -> { selectedStatus = Task.STATUS_BELUM_SELESAI; refreshStatusButtons(); });
        jalanBtn.setOnClickListener(v -> { selectedStatus = Task.STATUS_BERJALAN; refreshStatusButtons(); });
        selesaiBtn.setOnClickListener(v -> { selectedStatus = Task.STATUS_SELESAI; refreshStatusButtons(); });
        row.addView(belumBtn);
        row.addView(jalanBtn);
        row.addView(selesaiBtn);
        refreshStatusButtons();
        return row;
    }

    private Button chipButton(String label) {
        Button btn = outlineButton(label);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
        p.setMargins(dp(3), 0, dp(3), 0);
        btn.setTextSize(11);
        btn.setLayoutParams(p);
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

    private void refreshStatusButtons() {
        if (belumBtn == null) return;
        Button[] buttons = {belumBtn, jalanBtn, selesaiBtn};
        for (Button b : buttons) {
            boolean selected = b.getText().toString().equals(selectedStatus);
            b.setTextColor(selected ? WHITE : MUTED);
            b.setBackground(selected ? rounded(BLUE, 20) : roundedStroke(WHITE, BORDER, 20));
        }
    }

    private void save() {
        if (subjectInput.getText().toString().trim().isEmpty() || titleInput.getText().toString().trim().isEmpty()) {
            toast("Mata kuliah dan judul wajib diisi");
            return;
        }
        task.setSubject(subjectInput.getText().toString().trim());
        task.setTitle(titleInput.getText().toString().trim());
        task.setDeadline(deadlineInput.getText().toString().trim());
        task.setDescription(descInput.getText().toString().trim());
        task.setPriority(selectedPriority);
        task.setStatus(selectedStatus);
        TaskStorage.updateTask(this, task);
        toast("Perubahan berhasil disimpan");
        finish();
    }
}
