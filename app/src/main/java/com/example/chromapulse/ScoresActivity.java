package com.example.chromapulse;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.tabs.TabLayout;

public class ScoresActivity extends AppCompatActivity {

    private TabLayout tabs;
    private ScoreAdapter adapter;     // custom adapter
    private ScoreDbHelper db;         // SQLite data source
    private String userName, userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scores);

        userName = getIntent().getStringExtra("name");
        userEmail = getIntent().getStringExtra("email");

        // Toolbar hosts the OPTIONS MENU
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // back arrow
        }

        // Data source + custom adapter + ListView
        db = new ScoreDbHelper(this);
        adapter = new ScoreAdapter(this, this::showPopupMenu);
        ListView listView = findViewById(R.id.listScores);
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.tvEmpty));

        registerForContextMenu(listView);   // CONTEXT MENU on long press
        listView.setOnItemClickListener((parent, view, position, id) ->
                showDetails(adapter.getItem(position)));

        // TAB navigation
        tabs = findViewById(R.id.tabLayout);
        tabs.addTab(tabs.newTab().setText(R.string.tab_all));
        tabs.addTab(tabs.newTab().setText(R.string.tab_top));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) { loadScores(); }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadScores(); // also refreshes after coming back from the game
    }

    private void loadScores() {
        boolean topOnly = tabs.getSelectedTabPosition() == 1;
        adapter.setData(db.getScores(topOnly));
    }

    // ---------- OPTIONS MENU ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_play) {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("name", userName);
            intent.putExtra("email", userEmail);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_sync) {
            syncNow();
            return true;
        } else if (id == R.id.action_clear) {
            db.clearAll();
            loadScores();
            Toast.makeText(this, R.string.msg_scores_cleared, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("name", userName);
            intent.putExtra("email", userEmail);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_logout) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ---------- CLOUD SYNC (the "Sync now" menu item) ----------
    private void syncNow() {
        final Context app = getApplicationContext();
        SyncManager.syncPending(app, (ok, bad) -> {
            if (bad > 0) {
                Toast.makeText(app, R.string.msg_sync_offline, Toast.LENGTH_SHORT).show();
            } else if (ok == 0) {
                Toast.makeText(app, R.string.msg_sync_none, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(app, app.getString(R.string.msg_sync_done, ok),
                        Toast.LENGTH_SHORT).show();
                NotificationHelper.show(app, "Scores synced",
                        ok + " score(s) uploaded to the cloud");
            }
        });
    }

    // ---------- CONTEXT MENU (long press a row) ----------
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.listScores) {
            AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
            menu.setHeaderTitle(adapter.getItem(info.position).player);
            getMenuInflater().inflate(R.menu.menu_context, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Score score = adapter.getItem(info.position);
        int id = item.getItemId();

        if (id == R.id.ctx_edit) {
            showEditDialog(score);
            return true;
        } else if (id == R.id.ctx_delete) {
            db.deleteScore(score.id);
            loadScores();
            Toast.makeText(this, R.string.msg_score_deleted, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // ---------- POPUP MENU (the three-dot button on a row) ----------
    private void showPopupMenu(View anchor, Score score) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_details) {
                showDetails(score);
                return true;
            } else if (id == R.id.popup_share) {
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_TEXT,
                        getString(R.string.share_text, score.score, score.mode));
                startActivity(Intent.createChooser(send, getString(R.string.share_score)));
                return true;
            }
            return false;
        });
        popup.show();
    }

    // ---------- Dialogs ----------
    private void showDetails(Score s) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.view_details)
                .setMessage(getString(R.string.details_text, s.player, s.score, s.mode, s.date))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void showEditDialog(Score s) {
        LinearLayout layout = new LinearLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad / 2, pad, 0);

        EditText et = new EditText(this);
        et.setHint(R.string.hint_player);
        et.setText(s.player);
        et.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        layout.addView(et);

        new AlertDialog.Builder(this)
                .setTitle(R.string.edit_player)
                .setView(layout)
                .setPositiveButton(R.string.save, (d, w) -> {
                    String name = et.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, R.string.err_player_required,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    db.updatePlayer(s.id, name);
                    loadScores();
                    Toast.makeText(this, R.string.msg_player_updated, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}