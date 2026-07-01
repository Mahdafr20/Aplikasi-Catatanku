package com.example.catatanku;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.Calendar;

public class TaskStorage {
    private static final String PREF = "catatanku_tasks";
    private static final String KEY_TASKS = "tasks";

    public static void ensureSampleTasks(Context context) {
        if (getTasks(context).isEmpty()) {
            ArrayList<Task> samples = new ArrayList<>();
            samples.add(new Task(UUID.randomUUID().toString(),
                    "Pemrograman Aplikasi Bergerak",
                    "Prototype UI/UX Aplikasi Mobile",
                    "4 Mei 2026",
                    "Tinggi",
                    "Membuat prototype UI/UX aplikasi mobile menggunakan Figma, lengkap dengan alur navigasi interaktif.",
                    Task.STATUS_BELUM_SELESAI));
            samples.add(new Task(UUID.randomUUID().toString(),
                    "Basis Data",
                    "Membuat ERD Sistem Akademik",
                    "15 Mei 2026",
                    "Sedang",
                    "Membuat rancangan ERD untuk sistem akademik sesuai kebutuhan tugas kuliah.",
                    Task.STATUS_SELESAI));
            samples.add(new Task(UUID.randomUUID().toString(),
                    "Interaksi Manusia dan Komputer",
                    "Resume Jurnal UI/UX",
                    "20 Mei 2026",
                    "Rendah",
                    "Membuat resume jurnal tentang prinsip dasar UI/UX pada aplikasi mobile.",
                    Task.STATUS_BERJALAN));
            saveTasks(context, samples);
        }
    }

    public static ArrayList<Task> getTasks(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_TASKS, "[]");
        ArrayList<Task> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                result.add(Task.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        sortBySmartPriority(result);
        return result;
    }

    public static void saveTasks(Context context, List<Task> tasks) {
        JSONArray array = new JSONArray();
        for (Task task : tasks) {
            try {
                array.put(task.toJson());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TASKS, array.toString())
                .apply();
    }

    public static void addTask(Context context, Task task) {
        ArrayList<Task> tasks = getTasks(context);
        tasks.add(task);
        saveTasks(context, tasks);
    }
    public static void resetToSampleTasks(Context context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_TASKS)
                .apply();
        ensureSampleTasks(context);
    }


    public static Task findById(Context context, String id) {
        if (id == null) return null;
        ArrayList<Task> tasks = getTasks(context);
        for (Task task : tasks) {
            if (task.getId().equals(id)) return task;
        }
        return null;
    }

    public static void updateTask(Context context, Task updated) {
        ArrayList<Task> tasks = getTasks(context);
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(updated.getId())) {
                tasks.set(i, updated);
                break;
            }
        }
        saveTasks(context, tasks);
    }

    public static void deleteTask(Context context, String id) {
        ArrayList<Task> tasks = getTasks(context);
        for (int i = tasks.size() - 1; i >= 0; i--) {
            if (tasks.get(i).getId().equals(id)) tasks.remove(i);
        }
        saveTasks(context, tasks);
    }

    public static ArrayList<Task> getByStatus(Context context, String status) {
        ArrayList<Task> all = getTasks(context);
        ArrayList<Task> filtered = new ArrayList<>();
        for (Task task : all) {
            if ("Semua".equals(status)) {
                filtered.add(task);
            } else if (Task.STATUS_BERJALAN.equals(status)) {
                if (!task.isDone()) filtered.add(task);
            } else if (task.getStatus().equals(status)) {
                filtered.add(task);
            }
        }
        return filtered;
    }

    public static ArrayList<Task> getActiveTasks(Context context) {
        ArrayList<Task> active = new ArrayList<>();
        for (Task task : getTasks(context)) {
            if (!task.isDone()) active.add(task);
        }
        return active;
    }

    public static ArrayList<Task> getRecommendedTasks(Context context, int limit) {
        ArrayList<Task> active = getActiveTasks(context);
        sortBySmartPriority(active);
        if (active.size() > limit) return new ArrayList<>(active.subList(0, limit));
        return active;
    }

    public static ArrayList<Task> getTasksForDate(Context context, Calendar date) {
        ArrayList<Task> result = new ArrayList<>();
        for (Task task : getTasks(context)) {
            Calendar due = TaskDateUtils.parseDate(task.getDeadline());
            if (TaskDateUtils.sameDay(due, date)) result.add(task);
        }
        return result;
    }

    public static boolean hasTaskOnDate(Context context, Calendar date) {
        for (Task task : getTasks(context)) {
            Calendar due = TaskDateUtils.parseDate(task.getDeadline());
            if (TaskDateUtils.sameDay(due, date)) return true;
        }
        return false;
    }

    public static Task nearestTask(Context context) {
        ArrayList<Task> active = getActiveTasks(context);
        sortBySmartPriority(active);
        return active.isEmpty() ? null : active.get(0);
    }

    public static int countActive(Context context) {
        int total = 0;
        for (Task task : getTasks(context)) {
            if (!task.isDone()) total++;
        }
        return total;
    }

    public static int countDone(Context context) {
        int total = 0;
        for (Task task : getTasks(context)) {
            if (task.isDone()) total++;
        }
        return total;
    }

    public static int countDueToday(Context context) {
        int total = 0;
        Calendar today = TaskDateUtils.today();
        for (Task task : getTasks(context)) {
            Calendar due = TaskDateUtils.parseDate(task.getDeadline());
            if (!task.isDone() && TaskDateUtils.sameDay(today, due)) total++;
        }
        return total;
    }

    public static int countOverdue(Context context) {
        int total = 0;
        Calendar today = TaskDateUtils.today();
        for (Task task : getTasks(context)) {
            Calendar due = TaskDateUtils.parseDate(task.getDeadline());
            if (!task.isDone() && due != null && TaskDateUtils.daysBetween(today, due) < 0) total++;
        }
        return total;
    }

    public static void sortBySmartPriority(ArrayList<Task> tasks) {
        Collections.sort(tasks, new Comparator<Task>() {
            @Override
            public int compare(Task a, Task b) {
                if (a.isDone() != b.isDone()) return a.isDone() ? 1 : -1;
                Calendar da = TaskDateUtils.parseDate(a.getDeadline());
                Calendar db = TaskDateUtils.parseDate(b.getDeadline());
                long ta = da == null ? Long.MAX_VALUE : da.getTimeInMillis();
                long tb = db == null ? Long.MAX_VALUE : db.getTimeInMillis();
                if (ta != tb) return ta < tb ? -1 : 1;
                int pa = TaskDateUtils.priorityWeight(a.getPriority());
                int pb = TaskDateUtils.priorityWeight(b.getPriority());
                return pb - pa;
            }
        });
    }
}
