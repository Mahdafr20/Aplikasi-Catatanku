package com.example.catatanku;

import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TaskDateUtils {
    private static final String[] MONTHS = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    public static Calendar parseDate(String raw) {
        if (raw == null) return null;
        String value = raw.trim();
        if (value.isEmpty()) return null;

        Pattern indonesia = Pattern.compile("(\\d{1,2})\\s+([A-Za-z]+)\\s+(\\d{4})");
        Matcher m = indonesia.matcher(value);
        if (m.find()) {
            int day = safeInt(m.group(1), 1);
            int month = monthIndex(m.group(2));
            int year = safeInt(m.group(3), Calendar.getInstance().get(Calendar.YEAR));
            if (month >= 0) return makeDate(year, month, day);
        }

        Pattern slash = Pattern.compile("(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4})");
        m = slash.matcher(value);
        if (m.find()) {
            int day = safeInt(m.group(1), 1);
            int month = safeInt(m.group(2), 1) - 1;
            int year = safeInt(m.group(3), Calendar.getInstance().get(Calendar.YEAR));
            return makeDate(year, month, day);
        }

        Pattern iso = Pattern.compile("(\\d{4})-(\\d{1,2})-(\\d{1,2})");
        m = iso.matcher(value);
        if (m.find()) {
            int year = safeInt(m.group(1), Calendar.getInstance().get(Calendar.YEAR));
            int month = safeInt(m.group(2), 1) - 1;
            int day = safeInt(m.group(3), 1);
            return makeDate(year, month, day);
        }
        return null;
    }

    public static Calendar makeDate(int year, int monthZeroBased, int day) {
        Calendar c = Calendar.getInstance(new Locale("id", "ID"));
        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, monthZeroBased);
        c.set(Calendar.DAY_OF_MONTH, Math.max(1, day));
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    public static Calendar today() {
        Calendar c = Calendar.getInstance(new Locale("id", "ID"));
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    public static String formatDate(Calendar c) {
        if (c == null) return "";
        return c.get(Calendar.DAY_OF_MONTH) + " " + MONTHS[c.get(Calendar.MONTH)] + " " + c.get(Calendar.YEAR);
    }

    public static String monthTitle(Calendar c) {
        return MONTHS[c.get(Calendar.MONTH)] + " " + c.get(Calendar.YEAR);
    }

    public static boolean sameDay(Calendar a, Calendar b) {
        if (a == null || b == null) return false;
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.MONTH) == b.get(Calendar.MONTH)
                && a.get(Calendar.DAY_OF_MONTH) == b.get(Calendar.DAY_OF_MONTH);
    }

    public static boolean sameMonth(Calendar a, Calendar b) {
        if (a == null || b == null) return false;
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.MONTH) == b.get(Calendar.MONTH);
    }

    public static long daysBetween(Calendar from, Calendar to) {
        if (from == null || to == null) return 9999;
        long diff = to.getTimeInMillis() - from.getTimeInMillis();
        return diff / (24L * 60L * 60L * 1000L);
    }

    public static String deadlineStatus(String deadline, boolean done) {
        Calendar due = parseDate(deadline);
        if (due == null) return "Tanggal belum terbaca";
        if (done) return "Sudah selesai";
        long diff = daysBetween(today(), due);
        if (diff < 0) return "Lewat " + Math.abs(diff) + " hari";
        if (diff == 0) return "Deadline hari ini";
        if (diff == 1) return "Besok deadline";
        return diff + " hari lagi";
    }

    public static int priorityWeight(String priority) {
        if ("Tinggi".equals(priority)) return 3;
        if ("Sedang".equals(priority)) return 2;
        return 1;
    }

    private static int monthIndex(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        for (int i = 0; i < MONTHS.length; i++) {
            if (MONTHS[i].toLowerCase(Locale.ROOT).startsWith(n) || n.startsWith(MONTHS[i].toLowerCase(Locale.ROOT))) {
                return i;
            }
        }
        return -1;
    }

    private static int safeInt(String s, int fallback) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return fallback;
        }
    }
}
