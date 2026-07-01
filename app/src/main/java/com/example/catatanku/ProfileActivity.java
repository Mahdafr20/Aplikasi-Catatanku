package com.example.catatanku;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ProfileActivity extends BaseActivity {
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            buildScreen();
        } catch (Exception e) {
            showFatalError("Profil bermasalah", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            buildScreen();
        } catch (Exception e) {
            showFatalError("Profil bermasalah", e);
        }
    }

    private void buildScreen() {
        session = new SessionManager(this);
        LinearLayout root = screenWithNav("Profil");
        LinearLayout content = getContent(root);

        content.addView(text("Profil", 24, DARK, Typeface.BOLD));
        content.addView(smallSpace(18));

        LinearLayout card = horizontal();
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(roundedStroke(WHITE, BORDER, 16));
        TextView avatar = centerText(session.getInitial(), 26, BLUE, Typeface.BOLD);
        avatar.setBackground(rounded(BLUE_SOFT, 50));
        card.addView(avatar, new LinearLayout.LayoutParams(dp(72), dp(72)));

        LinearLayout data = vertical();
        data.setPadding(dp(18), 0, 0, 0);
        data.addView(text(session.getName(), 22, DARK, Typeface.BOLD));
        data.addView(text("Mahasiswa", 14, MUTED, Typeface.BOLD));
        data.addView(text(session.getEmail(), 13, MUTED, Typeface.BOLD));
        card.addView(data, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        content.addView(card);
        content.addView(smallSpace(24));

        content.addView(text("Pengaturan", 18, DARK, Typeface.BOLD));
        content.addView(settingItem("Edit Profil", "Ubah nama dan email", v -> startActivity(new Intent(this, EditProfileActivity.class))));
        content.addView(settingItem("Catatanku AI", "Analisis tugas dan rekomendasi otomatis", v -> startActivity(new Intent(this, AiActivity.class))));
        content.addView(settingItem("Notifikasi", session.isNotificationEnabled() ? "Aktif" : "Nonaktif", v -> {
            session.toggleNotification();
            toast(session.isNotificationEnabled() ? "Notifikasi diaktifkan" : "Notifikasi dinonaktifkan");
            buildScreen();
        }));
        content.addView(settingItem("Mode gelap", session.isDarkMode() ? "Aktif" : "Nonaktif", v -> {
            session.toggleDarkMode();
            toast(session.isDarkMode() ? "Mode gelap disimpan" : "Mode terang disimpan");
            buildScreen();
        }));
        content.addView(settingItem("Bantuan", "Panduan singkat penggunaan aplikasi", v -> startActivity(new Intent(this, HelpActivity.class))));
        content.addView(settingItem("Reset Data Tugas", "Kembalikan contoh tugas bawaan", v -> {
            TaskStorage.resetToSampleTasks(this);
            toast("Data tugas berhasil direset");
            buildScreen();
        }));
        content.addView(settingItem("Keluar", "Logout dari akun", v -> {
            session.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }));
        setContentView(root);
    }

    private LinearLayout settingItem(String label, String subtitle, View.OnClickListener listener) {
        LinearLayout item = horizontal();
        item.setPadding(dp(18), dp(10), dp(18), dp(10));
        item.setBackground(roundedStroke(WHITE, BORDER, 12));
        item.setClickable(true);
        item.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(70));
        params.setMargins(0, dp(8), 0, dp(8));
        item.setLayoutParams(params);

        LinearLayout texts = vertical();
        texts.addView(text(label, 14, DARK, Typeface.BOLD));
        texts.addView(text(subtitle, 12, MUTED, Typeface.NORMAL));
        item.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        item.addView(text("›", 22, MUTED, Typeface.BOLD));
        return item;
    }
}
