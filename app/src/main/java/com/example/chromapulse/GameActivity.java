package com.example.chromapulse;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private static final String[] NAMES = {"RED", "BLUE", "GREEN", "YELLOW"};
    private static final long START_TIME = 3000;  // ms per round at the start
    private static final long MIN_TIME = 1000;    // fastest round
    private static final long STEP = 100;         // faster by 0.1 s per correct answer

    private int[] colors;
    private final Random random = new Random();

    private TextView tvScore, tvLives, tvInstruction, tvWord;
    private ProgressBar progress;
    private CountDownTimer timer;
    private ScoreDbHelper db;

    private String userName;
    private int mode;            // 0 = Word mode, 1 = Ink mode
    private int score, lives, correctIdx;
    private long roundTime;
    private boolean gameOver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        userName = getIntent().getStringExtra("name");
        if (userName == null) userName = "Player";

        mode = getSharedPreferences("settings", MODE_PRIVATE).getInt("mode", 0);

        colors = new int[]{
                ContextCompat.getColor(this, R.color.game_red),
                ContextCompat.getColor(this, R.color.game_blue),
                ContextCompat.getColor(this, R.color.game_green),
                ContextCompat.getColor(this, R.color.game_yellow)
        };

        db = new ScoreDbHelper(this);
        tvScore = findViewById(R.id.tvScore);
        tvLives = findViewById(R.id.tvLives);
        tvInstruction = findViewById(R.id.tvInstruction);
        tvWord = findViewById(R.id.tvWord);
        progress = findViewById(R.id.progressTimer);

        tvInstruction.setText(mode == 0 ? R.string.instr_word : R.string.instr_ink);

        // Button order must match NAMES / colors: Red, Blue, Green, Yellow
        int[] buttonIds = {R.id.btnRed, R.id.btnBlue, R.id.btnGreen, R.id.btnYellow};
        for (int i = 0; i < buttonIds.length; i++) {
            final int index = i;
            Button b = findViewById(buttonIds[i]);
            b.setOnClickListener(v -> onAnswer(index));
        }

        resetGame(); // the timer starts in onResume()
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!gameOver) startTimer();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (timer != null) timer.cancel(); // stop the clock when the screen is hidden
    }

    // ---------- Game logic ----------
    private void resetGame() {
        score = 0;
        lives = 3;
        roundTime = START_TIME;
        gameOver = false;
        updateHud();
        nextRound();
    }

    private void nextRound() {
        int wordIdx = random.nextInt(4);
        int inkIdx;
        do {
            inkIdx = random.nextInt(4);
        } while (inkIdx == wordIdx);          // ink never matches the word

        tvWord.setText(NAMES[wordIdx]);
        tvWord.setTextColor(colors[inkIdx]);
        correctIdx = (mode == 0) ? wordIdx : inkIdx;
    }

    private void startTimer() {
        if (timer != null) timer.cancel();
        progress.setMax((int) roundTime);
        progress.setProgress((int) roundTime);
        timer = new CountDownTimer(roundTime, 50) {
            @Override
            public void onTick(long millisUntilFinished) {
                progress.setProgress((int) millisUntilFinished);
            }

            @Override
            public void onFinish() {
                progress.setProgress(0);
                wrongAnswer(); // time ran out
            }
        }.start();
    }

    private void onAnswer(int index) {
        if (gameOver) return;
        if (timer != null) timer.cancel();

        if (index == correctIdx) {
            score++;
            roundTime = Math.max(MIN_TIME, roundTime - STEP);
            updateHud();
            pulse();
            nextRound();
            startTimer();
        } else {
            wrongAnswer();
        }
    }

    private void wrongAnswer() {
        if (gameOver) return;
        if (timer != null) timer.cancel();
        lives--;
        updateHud();
        shake();
        if (lives <= 0) {
            endGame();
        } else {
            nextRound();
            startTimer();
        }
    }

    private void endGame() {
        gameOver = true;
        int previousBest = db.getBest();                           // best BEFORE this game
        db.addScore(userName, score, mode == 0 ? "Word" : "Ink"); // saved to SQLite
        int best = db.getBest();

        final Context app = getApplicationContext();

        // Alert 1: new high score
        if (score > previousBest) {
            NotificationHelper.show(app, "New high score!", "You scored " + score);
        }

        // Upload waiting scores to the cloud, then Alert 2: synced
        SyncManager.syncPending(app, (ok, bad) -> {
            if (ok > 0) {
                NotificationHelper.show(app, "Scores synced",
                        ok + " score(s) uploaded to the cloud");
            }
        });

        new AlertDialog.Builder(this)
                .setTitle(R.string.game_over)
                .setMessage(getString(R.string.final_score, score, best))
                .setCancelable(false)
                .setPositiveButton(R.string.play_again, (d, w) -> {
                    resetGame();
                    startTimer();
                })
                .setNegativeButton(R.string.close, (d, w) -> finish())
                .show();
    }

    private void updateHud() {
        tvScore.setText(getString(R.string.game_score, score));
        tvLives.setText(getString(R.string.game_lives, Math.max(lives, 0)));
    }

    // ---------- Animations ----------
    private void pulse() {
        tvWord.animate().scaleX(1.15f).scaleY(1.15f).setDuration(80)
                .withEndAction(() ->
                        tvWord.animate().scaleX(1f).scaleY(1f).setDuration(80).start())
                .start();
    }

    private void shake() {
        ObjectAnimator.ofFloat(tvWord, "translationX", 0, 25, -25, 15, -15, 0)
                .setDuration(300).start();
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        db.close();
        super.onDestroy();
    }
}