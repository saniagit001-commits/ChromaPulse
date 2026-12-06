package com.example.chromapulse;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private static final String DEMO_EMAIL = "user@test.com";
    private static final String DEMO_PASS = "123456";

    private EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgot = findViewById(R.id.tvForgot);
        TextView tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvForgot.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.err_email_invalid));
            return;
        }
        if (pass.length() < 6) {
            etPassword.setError(getString(R.string.err_password_short));
            return;
        }

        // Registered users live in SharedPreferences; the demo user is hardcoded
        SharedPreferences sp = getSharedPreferences("users", MODE_PRIVATE);
        String stored = sp.getString("pw_" + email,
                email.equals(DEMO_EMAIL) ? DEMO_PASS : null);

        if (stored != null && stored.equals(pass)) {
            String name = sp.getString("name_" + email, "Test User");
            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
            intent.putExtra("name", name);
            intent.putExtra("email", email);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, R.string.err_invalid_login, Toast.LENGTH_SHORT).show();
        }
    }
}