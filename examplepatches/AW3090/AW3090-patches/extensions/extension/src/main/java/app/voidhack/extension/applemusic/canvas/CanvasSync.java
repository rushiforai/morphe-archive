package app.voidhack.extension.applemusic.canvas;

import android.app.Activity;
import android.widget.Toast;
import app.voidhack.extension.applemusic.library.CanvasDownloads;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Tải sẵn Canvas cho các bài đã tải về máy. */
final class CanvasSync {
    private static final AtomicBoolean running = new AtomicBoolean();

    static void start(Activity activity, String token, boolean manual) {
        if (!running.compareAndSet(false, true)) return;
        android.content.Context app = activity.getApplicationContext();
        new Thread(() -> {
            String message;
            try {
                List<String[]> songs = CanvasDownloads.downloaded();
                int done = 0;
                for (String[] song : songs) {
                    if (!CanvasSettings.preferences(app).getBoolean("offline", true) && !manual) break;
                    if (!manual && !CanvasSettings.preferences(app).getBoolean("auto_sync", true)) break;
                    if (!manual && CanvasSettings.pausedBySaver(app)) break;
                    if (!AppleArt.has(app, null, song[0], song[1], Long.parseLong(song[2])))
                        CanvasCache.fetch(app, token, song[0], song[1], Long.parseLong(song[2]));
                    done++;
                }
                message = CanvasText.get(activity, "synced") + " " + done + "/" + songs.size();
            } catch (Exception e) {
                android.util.Log.w("Canvas", "offline sync failed", e);
                message = CanvasText.get(activity, "error") + e.getMessage();
            } finally {
                running.set(false);
            }
            String text = message;
            if (manual) activity.runOnUiThread(() -> Toast.makeText(app, text, Toast.LENGTH_LONG).show());
        }, "canvas-sync").start();
    }
}
