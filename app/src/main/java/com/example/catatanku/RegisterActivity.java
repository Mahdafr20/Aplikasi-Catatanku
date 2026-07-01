package com.example.catatanku;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class RegisterActivity extends BaseActivity {
    private EditText nameInput, emailInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = vertical();
        root.setBackgroundColor(BG);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));

        LinearLayout form = vertical();
        form.setPadding(dp(18), dp(26), dp(18), dp(26));
        form.addView(centerText("Buat Akun Baru", 24, DARK, Typeface.BOLD));
        form.addView(centerText("Daftar untuk mulai mencatat tugas\nkuliahmu.", 13, MUTED, Typeface.NORMAL));
        form.addView(smallSpace(26));

        nameInput = input("Masukkan nama lengkap");
        emailInput = input("Masukkan email");
        passwordInput = input("Masukkan password");
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        labelAndInput(form, "Nama Lengkap", nameInput);
        labelAndInput(form, "Email", emailInput);
        labelAndInput(form, "Password", passwordInput);

        Button daftar = primaryButton("Daftar");
        daftar.setOnClickListener(v -> doRegister());
        form.addView(daftar);
        form.addView(smallSpace(12));

        TextView login = centerText("Sudah punya akun? Login", 13, MUTED, Typeface.BOLD);
        login.setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class)));
        form.addView(login);

        root.addView(form, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
    }

    private void doRegister() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String pass = passwordInput.getText().toString();
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            toast("Lengkapi semua data terlebih dahulu");
            return;
        }
        if (!email.contains("@")) {
            toast("Format email belum benar");
            return;
        }
        new SessionManager(this).register(name, email, pass);
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
