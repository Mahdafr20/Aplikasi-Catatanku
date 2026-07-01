package com.example.catatanku;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

public class AiActivity extends BaseActivity {
    private EditText questionInput;
    private TextView answerText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            TaskStorage.ensureSampleTasks(this);
            buildScreen();
        } catch (Exception e) {
            showFatalError("Catatanku AI bermasalah", e);
        }
    }

    private void buildScreen() {
        LinearLayout root = screenWithNav("AI");
        LinearLayout content = getContent(root);
        content.addView(header("Catatanku AI", "Asisten pintar untuk mengatur tugas kuliahmu."));
        content.addView(smallSpace(16));

        LinearLayout summaryCard = card();
        summaryCard.setBackground(roundedStroke(WHITE, BLUE_SOFT, 16));
        summaryCard.addView(text("Analisis Otomatis", 16, DARK, Typeface.BOLD));
        summaryCard.addView(smallSpace(8));
        summaryCard.addView(text(AiEngine.fullSummary(this), 13, MUTED, Typeface.NORMAL));
        content.addView(summaryCard);

        LinearLayout recCard = card();
        recCard.addView(text("Rekomendasi Pengerjaan", 16, DARK, Typeface.BOLD));
        recCard.addView(smallSpace(8));
        recCard.addView(text(AiEngine.recommendationText(this), 13, MUTED, Typeface.NORMAL));
        content.addView(recCard);

        ArrayList<Task> recommended = TaskStorage.getRecommendedTasks(this, 3);
        if (!recommended.isEmpty()) {
            content.addView(text("Tugas Pilihan AI", 18, DARK, Typeface.BOLD));
            for (Task task : recommended) {
                content.addView(new TaskCardView(this, task, true));
            }
        }

        content.addView(text("Tanya AI", 18, DARK, Typeface.BOLD));
        questionInput = multilineInput("Contoh: tugas mana yang harus saya kerjakan dulu?");
        String title = getIntent().getStringExtra("task_title");
        if (title != null && !title.trim().isEmpty()) {
            questionInput.setText("Bantu saya mengatur pengerjaan tugas " + title);
        }
        content.addView(questionInput);
        content.addView(smallSpace(12));

        LinearLayout quickRow1 = horizontal();
        quickRow1.addView(quickButton("Prioritas dulu"), new LinearLayout.LayoutParams(0, dp(44), 1));
        quickRow1.addView(quickButton("Buat jadwal"), new LinearLayout.LayoutParams(0, dp(44), 1));
        content.addView(quickRow1);
        LinearLayout quickRow2 = horizontal();
        quickRow2.addView(quickButton("Cek deadline"), new LinearLayout.LayoutParams(0, dp(44), 1));
        quickRow2.addView(quickButton("Tips selesai"), new LinearLayout.LayoutParams(0, dp(44), 1));
        content.addView(quickRow2);
        content.addView(smallSpace(12));

        Button ask = primaryButton("Tanya AI");
        ask.setOnClickListener(v -> askAi());
        content.addView(ask);
        content.addView(smallSpace(12));

        LinearLayout answerCard = card();
        answerCard.addView(text("Jawaban AI", 16, DARK, Typeface.BOLD));
        answerCard.addView(smallSpace(8));
        answerText = text("Tulis pertanyaan atau pilih tombol cepat di atas.", 13, MUTED, Typeface.NORMAL);
        answerCard.addView(answerText);
        content.addView(answerCard);
        setContentView(root);

        if (title != null && !title.trim().isEmpty()) askAi();
    }

    private Button quickButton(String label) {
        Button btn = softButton(label);
        btn.setTextSize(12);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        btn.setLayoutParams(p);
        btn.setOnClickListener(v -> {
            if ("Prioritas dulu".equals(label)) questionInput.setText("Tugas mana yang harus saya kerjakan dulu?");
            else if ("Buat jadwal".equals(label)) questionInput.setText("Buatkan jadwal belajar untuk tugas saya");
            else if ("Cek deadline".equals(label)) questionInput.setText("Cek semua deadline tugas saya");
            else questionInput.setText("Beri tips agar tugas cepat selesai");
            askAi();
        });
        return btn;
    }

    private void askAi() {
        String q = questionInput.getText().toString();
        answerText.setText(AiEngine.answer(this, q));
    }
}
