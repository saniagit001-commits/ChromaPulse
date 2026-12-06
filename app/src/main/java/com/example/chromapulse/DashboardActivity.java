package com.example.chromapulse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        String name = getIntent().getStringExtra("name");
        String email = getIntent().getStringExtra("email");

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText(getString(R.string.welcome_user, name));

        findViewById(R.id.cardProfile).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
            intent.putExtra("name", name);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        comingSoon(R.id.cardPlay, R.string.module_play);
        comingSoon(R.id.cardScores, R.string.module_scores);
        comingSoon(R.id.cardMode, R.string.module_mode);
        comingSoon(R.id.cardStats, R.string.module_stats);
        comingSoon(R.id.cardHelp, R.string.module_help);
    }

    private void comingSoon(int cardId, int nameRes) {
        findViewById(cardId).setOnClickListener(v ->
                Toast.makeText(this,
                        getString(R.string.msg_coming_soon, getString(nameRes)),
                        Toast.LENGTH_SHORT).show());
    }
}