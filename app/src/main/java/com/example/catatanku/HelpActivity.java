package com.example.catatanku;

import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.LinearLayout;

public class HelpActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = screenNoNav();
        root.addView(backHeader("Bantuan"));
        root.addView(text("Panduan singkat penggunaan aplikasi.", 13, MUTED, Typeface.NORMAL));
        root.addView(smallSpace(18));
        root.addView(helpCard("1. Menambah tugas", "Buka menu Tambah, isi mata kuliah, judul, deadline, prioritas, lalu tekan Simpan Tugas."));
        root.addView(helpCard("2. Melihat kalender", "Buka menu Kalender. Tanggal yang memiliki tugas akan diberi tanda khusus dan bisa ditekan."));
        root.addView(helpCard("3. Menggunakan AI", "Buka Catatanku AI dari Home, Aktivitas, Detail Tugas, atau Profil. AI akan memberi rekomendasi berbasis tugas yang tersimpan."));
        root.addView(helpCard("4. Mengubah status", "Buka detail tugas, lalu tekan Tandai Selesai atau edit status dari halaman Edit Tugas."));
        setContentView(root);
    }

    private LinearLayout helpCard(String title, String desc) {
        LinearLayout card = card();
        card.addView(text(title, 16, DARK, Typeface.BOLD));
        card.addView(text(desc, 13, MUTED, Typeface.NORMAL));
        return card;
    }
}
