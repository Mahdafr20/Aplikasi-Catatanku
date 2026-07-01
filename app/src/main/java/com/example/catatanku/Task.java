package com.example.catatanku;

import org.json.JSONException;
import org.json.JSONObject;

public class Task {
    public static final String STATUS_BELUM_SELESAI = "Belum Selesai";
    public static final String STATUS_BERJALAN = "Berjalan";
    public static final String STATUS_SELESAI = "Selesai";

    private String id;
    private String subject;
    private String title;
    private String deadline;
    private String priority;
    private String description;
    private String status;
    private long createdAt;

    public Task(String id, String subject, String title, String deadline, String priority, String description, String status) {
        this(id, subject, title, deadline, priority, description, status, System.currentTimeMillis());
    }

    public Task(String id, String subject, String title, String deadline, String priority, String description, String status, long createdAt) {
        this.id = id;
        this.subject = subject;
        this.title = title;
        this.deadline = deadline;
        this.priority = priority;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getSubject() { return subject; }
    public String getTitle() { return title; }
    public String getDeadline() { return deadline; }
    public String getPriority() { return priority; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public long getCreatedAt() { return createdAt; }

    public void setSubject(String subject) { this.subject = subject; }
    public void setTitle(String title) { this.title = title; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setDescription(String description) { this.description = description; }
    public void setStatus(String status) { this.status = status; }

    public boolean isDone() {
        return STATUS_SELESAI.equals(status);
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("subject", subject);
        obj.put("title", title);
        obj.put("deadline", deadline);
        obj.put("priority", priority);
        obj.put("description", description);
        obj.put("status", status);
        obj.put("createdAt", createdAt);
        return obj;
    }

    public static Task fromJson(JSONObject obj) throws JSONException {
        return new Task(
                obj.getString("id"),
                obj.getString("subject"),
                obj.getString("title"),
                obj.getString("deadline"),
                obj.optString("priority", "Sedang"),
                obj.optString("description", ""),
                obj.optString("status", STATUS_BELUM_SELESAI),
                obj.optLong("createdAt", System.currentTimeMillis())
        );
    }
}
