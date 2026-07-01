package com.example.catatanku;

import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

public class EditProfileActivity extends BaseActivity {
    private EditText nameInput, emailInput;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        LinearLayout root = screenNoNav();
        root.addView(backHeader("Edit Profil"));
        root.addView(text("Perbarui identitas akun Catatanku.", 13, MUTED, Typeface.NORMAL));
        root.addView(smallSpace(20));

        nameInput = input("Nama lengkap");
        emailInput = input("Email");
        nameInput.setText(session.getName());
        emailInput.setText(session.getEmail());
        labelAndInput(root, "Nama Lengkap", nameInput);
        labelAndInput(root, "Email", emailInput);

        Button save = primaryButton("Simpan Profil");
        save.setOnClickListener(v -> saveProfile());
        root.addView(save);
        root.addView(smallSpace(12));
        Button cancel = outlineButton("Batal");
        cancel.setOnClickListener(v -> finish());
        root.addView(cancel);
        setContentView(root);
    }

    private void saveProfile() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        if (name.isEmpty() || email.isEmpty()) {
            toast("Nama dan email wajib diisi");
            return;
        }
        if (!email.contains("@")) {
            toast("Format email belum benar");
            return;
        }
        session.updateProfile(name, email);
        toast("Profil berhasil diperbarui");
        finish();
    }
}
