package com.example.chromapulse;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Uploads every unsynced local score. Safe to call anytime; offline = nothing lost. */
public class SyncManager {

    public interface Callback {
        void onDone(int synced, int failed);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static void syncPending(Context context, Callback callback) {
        final Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            ScoreDbHelper db = new ScoreDbHelper(app);
            int ok = 0, bad = 0;
            String error = null;
            for (ScoreDbHelper.Pending p : db.getUnsynced()) {
                try {
                    ApiClient.postScore(p.player, p.score, p.mode, p.date);
                    db.markSynced(p.id);
                    ok++;
                } catch (Exception e) {
                    bad++;
                    error = e.getClass().getSimpleName() + ": " + e.getMessage();
                    break; // probably offline, stop and retry later
                }
            }
            db.close();
            final int fo = ok, fb = bad;
            final String fe = error;
            MAIN.post(() -> {
                if (fe != null) {
                    // DEBUG: shows why the upload failed (remove later if you like)
                    Toast.makeText(app, "Sync failed - " + fe, Toast.LENGTH_LONG).show();
                }
                if (callback != null) callback.onDone(fo, fb);
            });
        });
    }
}