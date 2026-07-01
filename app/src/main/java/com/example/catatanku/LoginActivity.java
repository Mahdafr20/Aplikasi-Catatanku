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

public class LoginActivity extends BaseActivity {
    private EditText emailInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = vertical();
        root.setBackgroundColor(BG);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));

        LinearLayout form = vertical();
        form.addView(centerText("Login", 24, DARK, Typeface.BOLD));
        form.addView(centerText("Masuk untuk melihat tugas kuliahmu.", 13, MUTED, Typeface.NORMAL));
        form.addView(smallSpace(26));

        emailInput = input("Masukkan email");
        passwordInput = input("Masukkan password");
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        labelAndInput(form, "Email", emailInput);
        labelAndInput(form, "Password", passwordInput);

        Button login = primaryButton("Login");
        login.setOnClickListener(v -> doLogin());
        form.addView(login);
        form.addView(smallSpace(12));
        TextView register = centerText("Belum punya akun? Daftar", 13, MUTED, Typeface.BOLD);
        register.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        form.addView(register);

        root.addView(form, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
    }

    private void doLogin() {
        SessionManager session = new SessionManager(this);
        boolean ok = session.login(emailInput.getText().toString(), passwordInput.getText().toString());
        if (ok) {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            toast("Email atau password salah. Default: mahdacatatanku@gmail.com / 123456");
        }
    }
}
