package com.example.catatanku;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;

public class CalendarActivity extends BaseActivity {
    private Calendar visibleMonth;
    private Calendar selectedDate;
    private LinearLayout calendarContainer;
    private LinearLayout taskContainer;
    private TextView monthTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            TaskStorage.ensureSampleTasks(this);
            Task nearest = TaskStorage.nearestTask(this);
            Calendar nearestDate = nearest == null ? null : TaskDateUtils.parseDate(nearest.getDeadline());
            selectedDate = nearestDate == null ? TaskDateUtils.today() : nearestDate;
            visibleMonth = (Calendar) selectedDate.clone();
            visibleMonth.set(Calendar.DAY_OF_MONTH, 1);
            buildScreen();
        } catch (Exception e) {
            showFatalError("Kalender bermasalah", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            renderCalendar();
            renderSelectedTasks();
        } catch (Exception e) {
            showFatalError("Kalender bermasalah", e);
        }
    }

    private void buildScreen() {
        LinearLayout root = screenWithNav("Kalender");
        LinearLayout content = getContent(root);
        content.addView(header("Kalender", "Lihat jadwal deadline tugas kuliahmu."));
        content.addView(smallSpace(18));

        LinearLayout calendarCard = card();
        LinearLayout monthRow = horizontal();
        monthTitle = text(TaskDateUtils.monthTitle(visibleMonth), 20, DARK, Typeface.BOLD);
        monthRow.addView(monthTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView prev = centerText("‹", 28, MUTED, Typeface.BOLD);
        prev.setOnClickListener(v -> changeMonth(-1));
        TextView next = centerText("›", 28, MUTED, Typeface.BOLD);
        next.setOnClickListener(v -> changeMonth(1));
        monthRow.addView(prev, new LinearLayout.LayoutParams(dp(42), dp(42)));
        monthRow.addView(next, new LinearLayout.LayoutParams(dp(42), dp(42)));
        calendarCard.addView(monthRow);
        calendarCard.addView(smallSpace(8));

        calendarContainer = vertical();
        calendarCard.addView(calendarContainer);
        content.addView(calendarCard);

        content.addView(text("Deadline Tanggal Dipilih", 18, DARK, Typeface.BOLD));
        taskContainer = vertical();
        content.addView(taskContainer);
        setContentView(root);
        renderCalendar();
        renderSelectedTasks();
    }

    private void changeMonth(int offset) {
        visibleMonth.add(Calendar.MONTH, offset);
        selectedDate = (Calendar) visibleMonth.clone();
        renderCalendar();
        renderSelectedTasks();
    }

    private void renderCalendar() {
        if (calendarContainer == null) return;
        calendarContainer.removeAllViews();
        monthTitle.setText(TaskDateUtils.monthTitle(visibleMonth));

        String[] names = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
        LinearLayout headerRow = horizontal();
        for (String name : names) {
            TextView tv = centerText(name, 12, MUTED, Typeface.BOLD);
            headerRow.addView(tv, new LinearLayout.LayoutParams(0, dp(30), 1));
        }
        calendarContainer.addView(headerRow);

        Calendar first = (Calendar) visibleMonth.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        int offset = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        Calendar cursor = (Calendar) first.clone();
        cursor.add(Calendar.DAY_OF_MONTH, -offset);

        for (int week = 0; week < 6; week++) {
            LinearLayout row = horizontal();
            for (int day = 0; day < 7; day++) {
                Calendar date = (Calendar) cursor.clone();
                TextView dayView = dayView(date);
                row.addView(dayView, new LinearLayout.LayoutParams(0, dp(44), 1));
                cursor.add(Calendar.DAY_OF_MONTH, 1);
            }
            calendarContainer.addView(row);
        }
    }

    private TextView dayView(Calendar date) {
        boolean inMonth = TaskDateUtils.sameMonth(date, visibleMonth);
        boolean selected = TaskDateUtils.sameDay(date, selectedDate);
        boolean hasTask = TaskStorage.hasTaskOnDate(this, date);
        String label = String.valueOf(date.get(Calendar.DAY_OF_MONTH));
        if (hasTask) label += "\n•";
        TextView tv = centerText(label, hasTask ? 12 : 13, inMonth ? DARK : ColorCompat.lightMuted(), Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, dp(2), 0, 0);
        if (selected) {
            tv.setTextColor(WHITE);
            tv.setBackground(rounded(BLUE, 12));
        } else if (hasTask) {
            tv.setTextColor(BLUE);
            tv.setBackground(rounded(BLUE_SOFT, 12));
        }
        tv.setOnClickListener(v -> {
            selectedDate = date;
            renderCalendar();
            renderSelectedTasks();
        });
        return tv;
    }

    private void renderSelectedTasks() {
        if (taskContainer == null) return;
        taskContainer.removeAllViews();
        TextView selected = text(TaskDateUtils.formatDate(selectedDate), 13, MUTED, Typeface.BOLD);
        taskContainer.addView(selected);
        ArrayList<Task> tasks = TaskStorage.getTasksForDate(this, selectedDate);
        if (tasks.isEmpty()) {
            LinearLayout empty = card();
            empty.addView(centerText("Tidak ada tugas pada tanggal ini.", 14, MUTED, Typeface.NORMAL));
            taskContainer.addView(empty);
            return;
        }
        for (Task task : tasks) {
            taskContainer.addView(new TaskCardView(this, task, true));
        }
    }

    static class ColorCompat {
        static int lightMuted() {
            return android.graphics.Color.rgb(180, 186, 196);
        }
    }
}
