package com.example.catatanku;

import android.content.Context;

import java.util.ArrayList;

public class AiEngine {
    public static String oneLineInsight(Context context) {
        Task recommended = TaskStorage.nearestTask(context);
        if (recommended == null) return "Semua tugas sudah selesai. Pertahankan ritmemu.";
        String status = TaskDateUtils.deadlineStatus(recommended.getDeadline(), recommended.isDone());
        return "Prioritaskan \"" + recommended.getTitle() + "\" karena " + status.toLowerCase() + ".";
    }

    public static String fullSummary(Context context) {
        int active = TaskStorage.countActive(context);
        int done = TaskStorage.countDone(context);
        int dueToday = TaskStorage.countDueToday(context);
        int overdue = TaskStorage.countOverdue(context);
        StringBuilder sb = new StringBuilder();
        sb.append("Analisis tugasmu:\n");
        sb.append("• Tugas aktif: ").append(active).append("\n");
        sb.append("• Deadline hari ini: ").append(dueToday).append("\n");
        sb.append("• Lewat deadline: ").append(overdue).append("\n");
        sb.append("• Selesai: ").append(done).append("\n\n");
        sb.append(oneLineInsight(context));
        return sb.toString();
    }

    public static String recommendationText(Context context) {
        ArrayList<Task> tasks = TaskStorage.getRecommendedTasks(context, 3);
        if (tasks.isEmpty()) return "Belum ada tugas aktif. Kamu bisa menambah tugas baru dari menu Tambah.";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            sb.append(i + 1).append(". ").append(task.getTitle())
                    .append(" — ").append(task.getPriority())
                    .append(", ").append(TaskDateUtils.deadlineStatus(task.getDeadline(), task.isDone()).toLowerCase());
            if (i < tasks.size() - 1) sb.append("\n");
        }
        return sb.toString();
    }

    public static String makeStudyPlan(Context context) {
        ArrayList<Task> tasks = TaskStorage.getRecommendedTasks(context, 3);
        if (tasks.isEmpty()) return "Tidak ada tugas aktif. Gunakan waktu ini untuk review materi kuliah atau merapikan catatan.";
        StringBuilder sb = new StringBuilder();
        sb.append("Rencana belajar yang disarankan:\n");
        int minute = 1;
        for (Task task : tasks) {
            sb.append("• Sesi ").append(minute).append(": kerjakan ").append(task.getTitle()).append(" selama 45 menit.\n");
            sb.append("  Fokus: ").append(task.getSubject()).append(", prioritas ").append(task.getPriority()).append(".\n");
            minute++;
        }
        sb.append("• Istirahat 10 menit tiap selesai satu sesi agar tidak cepat lelah.");
        return sb.toString();
    }

    public static String answer(Context context, String question) {
        String q = question == null ? "" : question.toLowerCase();
        if (q.trim().isEmpty()) return fullSummary(context);

        if (q.contains("mana") || q.contains("dulu") || q.contains("prioritas") || q.contains("urgent")) {
            return "Urutan tugas yang sebaiknya dikerjakan dulu:\n" + recommendationText(context);
        }
        if (q.contains("jadwal") || q.contains("belajar") || q.contains("rencana") || q.contains("atur")) {
            return makeStudyPlan(context);
        }
        if (q.contains("deadline") || q.contains("kalender") || q.contains("tanggal")) {
            return deadlineAnswer(context);
        }
        if (q.contains("tips") || q.contains("malas") || q.contains("selesai") || q.contains("produktif")) {
            return "Tips dari Catatanku AI:\n• Pecah tugas jadi bagian kecil.\n• Kerjakan bagian paling mudah dulu selama 15 menit.\n• Simpan progres kecil di deskripsi tugas.\n• Tandai selesai setelah tugas benar-benar dikumpulkan.";
        }
        return "Aku memahami pertanyaanmu. Berdasarkan data tugasmu saat ini:\n\n" + fullSummary(context) + "\n\nKamu juga bisa tanya: tugas mana dulu, buat jadwal belajar, atau cek deadline.";
    }

    private static String deadlineAnswer(Context context) {
        ArrayList<Task> tasks = TaskStorage.getTasks(context);
        if (tasks.isEmpty()) return "Belum ada deadline tersimpan.";
        StringBuilder sb = new StringBuilder();
        sb.append("Daftar deadline tugas:\n");
        int shown = 0;
        for (Task task : tasks) {
            if (shown >= 5) break;
            sb.append("• ").append(task.getTitle()).append(" — ").append(task.getDeadline()).append(" (")
                    .append(TaskDateUtils.deadlineStatus(task.getDeadline(), task.isDone())).append(")\n");
            shown++;
        }
        return sb.toString().trim();
    }
}
