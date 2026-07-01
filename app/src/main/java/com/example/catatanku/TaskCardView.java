package com.example.catatanku;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class TaskCardView extends LinearLayout {
    public TaskCardView(BaseActivity activity, Task task, boolean showPriority) {
        super(activity);
        setOrientation(VERTICAL);
        setPadding(activity.dp(18), activity.dp(14), activity.dp(18), activity.dp(14));
        setBackground(activity.roundedStroke(activity.WHITE, activity.BORDER, 14));
        setClickable(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, activity.dp(8), 0, activity.dp(12));
        setLayoutParams(params);

        TextView title = activity.text(task.getTitle(), 14, activity.DARK, Typeface.BOLD);
        addView(title);
        TextView subject = activity.text(task.getSubject(), 12, activity.MUTED, Typeface.NORMAL);
        addView(subject);

        LinearLayout row = activity.horizontal();
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView deadline = activity.text("Deadline: " + task.getDeadline(), 12, activity.MUTED, Typeface.NORMAL);
        row.addView(deadline, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.addView(showPriority ? activity.priorityPill(task.getPriority()) : activity.statusPill(task.getStatus()));
        addView(row);

        TextView status = activity.text(TaskDateUtils.deadlineStatus(task.getDeadline(), task.isDone()), 11,
                task.isDone() ? activity.GREEN : activity.MUTED, Typeface.BOLD);
        addView(status);

        setOnClickListener(v -> activity.openTaskDetail(task));
    }
}
