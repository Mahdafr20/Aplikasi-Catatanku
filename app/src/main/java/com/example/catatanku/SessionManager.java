package com.example.catatanku;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF = "catatanku_session";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_NOTIF = "notification";
    private static final String KEY_DARK = "dark_mode";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_NAME)) {
            prefs.edit()
                    .putString(KEY_NAME, "Mahda")
                    .putString(KEY_EMAIL, "mahdacatatanku@gmail.com")
                    .putString(KEY_PASSWORD, "123456")
                    .putBoolean(KEY_NOTIF, true)
                    .putBoolean(KEY_DARK, false)
                    .apply();
        }
    }

    public void register(String name, String email, String password) {
        prefs.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PASSWORD, password)
                .putBoolean(KEY_LOGGED_IN, true)
                .apply();
    }

    public boolean login(String email, String password) {
        String savedEmail = prefs.getString(KEY_EMAIL, "mahdacatatanku@gmail.com");
        String savedPassword = prefs.getString(KEY_PASSWORD, "123456");
        boolean ok = savedEmail.equalsIgnoreCase(email.trim()) && savedPassword.equals(password);
        if (ok) prefs.edit().putBoolean(KEY_LOGGED_IN, true).apply();
        return ok;
    }

    public void updateProfile(String name, String email) {
        prefs.edit().putString(KEY_NAME, name).putString(KEY_EMAIL, email).apply();
    }

    public void logout() {
        prefs.edit().putBoolean(KEY_LOGGED_IN, false).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "Mahda");
    }

    public String getFirstName() {
        String name = getName().trim();
        if (name.isEmpty()) return "Mahda";
        String[] parts = name.split("\\s+");
        return parts.length == 0 ? name : parts[0];
    }

    public String getInitial() {
        String name = getName().trim();
        if (name.isEmpty()) return "M";
        return name.substring(0, 1).toUpperCase();
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "mahdacatatanku@gmail.com");
    }

    public boolean isNotificationEnabled() {
        return prefs.getBoolean(KEY_NOTIF, true);
    }

    public void toggleNotification() {
        prefs.edit().putBoolean(KEY_NOTIF, !isNotificationEnabled()).apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK, false);
    }

    public void toggleDarkMode() {
        prefs.edit().putBoolean(KEY_DARK, !isDarkMode()).apply();
    }
}
