package com.example.chromapulse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ResetPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        EditText etNew = findViewById(R.id.etNewPassword);
        EditText etConfirm = findViewById(R.id.etConfirm);
        Button btnReset = findViewById(R.id.btnReset);
        String email = getIntent().getStringExtra("email");

        btnReset.setOnClickListener(v -> {
            String newPass = etNew.getText().toString().trim();
            String confirm = etConfirm.getText().toString().trim();

            if (newPass.length() < 6) {
                etNew.setError(getString(R.string.err_password_short));
                return;
            }
            if (!newPass.equals(confirm)) {
                etConfirm.setError(getString(R.string.err_password_mismatch));
                return;
            }

            if (email != null) {
                getSharedPreferences("users", MODE_PRIVATE)
                        .edit().putString("pw_" + email, newPass).apply();
            }

            Toast.makeText(this, R.string.msg_password_reset, Toast.LENGTH_LONG).show();

            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}