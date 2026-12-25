package com.example.chromapulse;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class DashboardActivity extends AppCompatActivity {

    private DrawerLayout drawer;
    private NavigationView nav;
    private String name, email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        name = getIntent().getStringExtra("name");
        email = getIntent().getStringExtra("email");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // NAVIGATION DRAWER
        drawer = findViewById(R.id.drawerLayout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.drawer_open, R.string.drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        nav = findViewById(R.id.navView);
        nav.setNavigationItemSelectedListener(this::onDrawerItemSelected);
        View header = nav.getHeaderView(0);
        ((TextView) header.findViewById(R.id.tvNavName)).setText(name);
        ((TextView) header.findViewById(R.id.tvNavEmail)).setText(email);

        // Back button closes the drawer first
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }

        });

        ((TextView) findViewById(R.id.tvWelcome))
                .setText(getString(R.string.welcome_user, name));

        // Dashboard cards
        findViewById(R.id.cardPlay).setOnClickListener(v -> open(GameActivity.class));
        findViewById(R.id.cardScores).setOnClickListener(v -> open(ScoresActivity.class));
        findViewById(R.id.cardMode).setOnClickListener(v -> showModeDialog());
        findViewById(R.id.cardStats).setOnClickListener(v -> showStats());
        findViewById(R.id.cardHelp).setOnClickListener(v -> open(HowToPlayActivity.class));
        findViewById(R.id.cardProfile).setOnClickListener(v -> open(ProfileActivity.class));
        findViewById(R.id.cardWeb).setOnClickListener(v -> open(WebActivity.class));

        // Android 13+: ask permission to show notifications
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        nav.setCheckedItem(R.id.nav_dashboard);
    }

    private boolean onDrawerItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_play) {
            open(GameActivity.class);
        } else if (id == R.id.nav_scores) {
            open(ScoresActivity.class);
        } else if (id == R.id.nav_help) {
            open(HowToPlayActivity.class);
        } else if (id == R.id.nav_profile) {
            open(ProfileActivity.class);
        } else if (id == R.id.nav_web) {
            open(WebActivity.class);
        } else if (id == R.id.nav_logout) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    private void open(Class<?> target) {
        Intent intent = new Intent(DashboardActivity.this, target);
        intent.putExtra("name", name);
        intent.putExtra("email", email);
        startActivity(intent);
    }

    private void showModeDialog() {
        SharedPreferences sp = getSharedPreferences("settings", MODE_PRIVATE);
        String[] items = {getString(R.string.mode_word), getString(R.string.mode_ink)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.mode_title)
                .setSingleChoiceItems(items, sp.getInt("mode", 0), (dialog, which) -> {
                    sp.edit().putInt("mode", which).apply();
                    Toast.makeText(this, R.string.msg_mode_saved, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .show();
    }

    private void showStats() {
        ScoreDbHelper db = new ScoreDbHelper(this);
        String message = getString(R.string.stats_message, db.getCount(), db.getBest());
        db.close();
        new AlertDialog.Builder(this)
                .setTitle(R.string.stats_title)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}