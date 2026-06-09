package com.community.uaspbm.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.community.uaspbm.R;
import com.community.uaspbm.database.DatabaseHelper;
import com.community.uaspbm.database.SessionManager;
import com.community.uaspbm.model.User;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    private EditText edtEmail;
    private EditText edtPassword;
    private boolean passwordVisible = false;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        TextView txtBack = findViewById(R.id.txtBack);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        ImageButton btnTogglePassword = findViewById(R.id.btnTogglePassword);
        TextView txtForgotPassword = findViewById(R.id.txtForgotPassword);
        TextView txtRegister = findViewById(R.id.txtRegister);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);

        txtBack.setOnClickListener(v -> finish());
        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());
        txtForgotPassword.setOnClickListener(v -> Toast.makeText(this, "Fitur lupa password belum tersedia", Toast.LENGTH_SHORT).show());
        txtRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = normalizeEmail(edtEmail.getText().toString());
        String password = edtPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        // Login membaca akun dari tabel users SQLite, sesuai fitur Figma.
        User user = databaseHelper.login(email, password);
        if (user == null) {
            Toast.makeText(this, "Email atau password salah", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.saveSession(user);
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        int inputType = passwordVisible
                ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        edtPassword.setInputType(inputType);
        edtPassword.setSelection(edtPassword.length());
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
