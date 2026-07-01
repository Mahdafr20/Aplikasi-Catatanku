package com.example.catatanku;

import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class BaseActivity extends Activity {
    protected final int BLUE = Color.rgb(47, 108, 229);
    protected final int BLUE_SOFT = Color.rgb(219, 234, 254);
    protected final int DARK = Color.rgb(17, 24, 39);
    protected final int MUTED = Color.rgb(107, 114, 128);
    protected final int BG = Color.rgb(247, 249, 252);
    protected final int WHITE = Color.WHITE;
    protected final int GREEN = Color.rgb(16, 185, 129);
    protected final int ORANGE = Color.rgb(245, 158, 11);
    protected final int RED = Color.rgb(239, 68, 68);
    protected final int BORDER = Color.rgb(229, 231, 235);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    protected int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    protected TextView text(String value, int sp, int color, int style) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.DEFAULT, style);
        tv.setIncludeFontPadding(true);
        return tv;
    }

    protected TextView centerText(String value, int sp, int color, int style) {
        TextView tv = text(value, sp, color, style);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    protected GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    protected GradientDrawable roundedStroke(int color, int strokeColor, int radiusDp) {
        GradientDrawable shape = rounded(color, radiusDp);
        shape.setStroke(dp(1), strokeColor);
        return shape;
    }

    protected EditText input(String hint) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setTextSize(14);
        editText.setSingleLine(true);
        editText.setPadding(dp(16), 0, dp(16), 0);
        editText.setTextColor(DARK);
        editText.setHintTextColor(Color.rgb(156, 163, 175));
        editText.setBackground(roundedStroke(WHITE, Color.rgb(226, 232, 240), 12));
        editText.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        return editText;
    }

    protected EditText multilineInput(String hint) {
        EditText editText = input(hint);
        editText.setSingleLine(false);
        editText.setMinLines(3);
        editText.setGravity(Gravity.TOP | Gravity.START);
        editText.setPadding(dp(16), dp(14), dp(16), dp(14));
        editText.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(110)));
        return editText;
    }

    protected Button primaryButton(String label) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setTextColor(WHITE);
        btn.setTextSize(14);
        btn.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        btn.setAllCaps(false);
        btn.setBackground(rounded(BLUE, 12));
        btn.setPadding(dp(8), 0, dp(8), 0);
        btn.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        return btn;
    }

    protected Button outlineButton(String label) {
        Button btn = primaryButton(label);
        btn.setTextColor(BLUE);
        btn.setBackground(roundedStroke(WHITE, BLUE, 12));
        return btn;
    }

    protected Button softButton(String label) {
        Button btn = primaryButton(label);
        btn.setTextColor(BLUE);
        btn.setBackground(rounded(BLUE_SOFT, 12));
        return btn;
    }

    protected LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    protected LinearLayout horizontal() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    protected LinearLayout screenWithNav(String active) {
        LinearLayout root = vertical();
        root.setBackgroundColor(BG);
        root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(false);
        LinearLayout content = vertical();
        content.setPadding(dp(24), dp(34), dp(24), dp(24));
        scrollView.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scrollView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(bottomNav(active));
        return root;
    }

    protected LinearLayout screenNoNav() {
        LinearLayout root = vertical();
        root.setBackgroundColor(BG);
        root.setPadding(dp(24), dp(38), dp(24), dp(24));
        root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return root;
    }

    protected LinearLayout getContent(LinearLayout root) {
        ScrollView scrollView = (ScrollView) root.getChildAt(0);
        return (LinearLayout) scrollView.getChildAt(0);
    }

    protected LinearLayout bottomNav(String active) {
        LinearLayout nav = horizontal();
        nav.setBackgroundColor(WHITE);
        nav.setPadding(dp(2), dp(6), dp(2), dp(6));
        nav.setGravity(Gravity.CENTER);
        nav.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(70)));

        nav.addView(navItem("⌂", "Home", "Home".equals(active), HomeActivity.class));
        nav.addView(navItem("▣", "Kalender", "Kalender".equals(active), CalendarActivity.class));
        nav.addView(navItem("+", "Tambah", "Tambah".equals(active), AddTaskActivity.class));
        nav.addView(navItem("☑", "Aktivitas", "Aktivitas".equals(active), ActivityListActivity.class));
        nav.addView(navItem("●", "Profil", "Profil".equals(active), ProfileActivity.class));
        return nav;
    }

    private LinearLayout navItem(String icon, String label, boolean selected, final Class<?> target) {
        LinearLayout box = vertical();
        box.setGravity(Gravity.CENTER);
        box.setClickable(true);
        box.setPadding(0, dp(2), 0, dp(2));
        int color = selected ? BLUE : Color.rgb(75, 85, 99);
        TextView iconView = centerText(icon, label.equals("Tambah") ? 22 : 19, color, Typeface.BOLD);
        TextView labelView = centerText(label, 10, color, Typeface.BOLD);
        box.addView(iconView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        box.addView(labelView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        box.setOnClickListener(v -> goTo(target));
        box.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return box;
    }

    protected void goTo(Class<?> target) {
        if (getClass().equals(target)) return;
        try {
            Intent intent = new Intent(this, target);
            startActivity(intent);
            overridePendingTransition(0, 0);
        } catch (ActivityNotFoundException e) {
            toast("Halaman belum terdaftar di AndroidManifest");
        } catch (Exception e) {
            e.printStackTrace();
            toast("Gagal membuka halaman: " + e.getClass().getSimpleName());
        }
    }

    protected LinearLayout header(String title, String subtitle) {
        LinearLayout box = vertical();
        box.addView(text(title, 24, DARK, Typeface.BOLD));
        if (subtitle != null && !subtitle.isEmpty()) {
            box.addView(text(subtitle, 13, MUTED, Typeface.NORMAL));
        }
        return box;
    }

    protected LinearLayout backHeader(String title) {
        LinearLayout row = horizontal();
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = centerText("←", 28, DARK, Typeface.BOLD);
        back.setOnClickListener(v -> finish());
        row.addView(back, new LinearLayout.LayoutParams(dp(46), dp(46)));
        row.addView(text(title, 24, DARK, Typeface.BOLD), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return row;
    }

    protected LinearLayout card() {
        LinearLayout card = vertical();
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(roundedStroke(WHITE, BORDER, 16));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(8), 0, dp(14));
        card.setLayoutParams(params);
        return card;
    }

    protected TextView pill(String label, int color) {
        TextView pill = centerText(label, 12, WHITE, Typeface.BOLD);
        pill.setPadding(dp(14), dp(6), dp(14), dp(6));
        pill.setBackground(rounded(color, 20));
        return pill;
    }

    protected TextView priorityPill(String priority) {
        int color = BLUE;
        if ("Sedang".equals(priority)) color = ORANGE;
        if ("Rendah".equals(priority)) color = GREEN;
        return pill(priority, color);
    }

    protected TextView statusPill(String status) {
        int color = ORANGE;
        if (Task.STATUS_SELESAI.equals(status)) color = GREEN;
        if (Task.STATUS_BERJALAN.equals(status)) color = BLUE;
        return pill(status, color);
    }

    protected void labelAndInput(LinearLayout parent, String label, EditText input) {
        TextView tv = text(label, 13, DARK, Typeface.BOLD);
        parent.addView(tv);
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) input.getLayoutParams();
        p.setMargins(0, dp(6), 0, dp(16));
        input.setLayoutParams(p);
        parent.addView(input);
    }

    protected void openTaskDetail(Task task) {
        if (task == null) {
            toast("Data tugas tidak valid");
            return;
        }
        try {
            Intent intent = new Intent(this, DetailTaskActivity.class);
            intent.putExtra("task_id", task.getId());
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            toast("Gagal membuka detail tugas");
        }
    }

    protected void showFatalError(String title, Exception e) {
        e.printStackTrace();
        LinearLayout root = screenNoNav();
        root.addView(text(title, 22, DARK, Typeface.BOLD));
        root.addView(smallSpace(10));
        root.addView(text("Aplikasi menahan error agar tidak keluar sendiri. Detail: " + e.getClass().getSimpleName(), 13, RED, Typeface.BOLD));
        root.addView(smallSpace(10));
        root.addView(text("Coba tekan kembali, lalu buka menu lagi. Jika masih terjadi, buka Logcat Android Studio dan kirim pesan error berwarna merah.", 13, MUTED, Typeface.NORMAL));
        setContentView(root);
    }

    protected void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    protected TextView smallSpace(int dpHeight) {
        TextView space = new TextView(this);
        space.setHeight(dp(dpHeight));
        return space;
    }
}
