package dev.mozkey.bridge;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Downloads and imports of the data files (mozc.data, zenz.gguf), one of each at a time. They
 * belong to the app and not to the screen that began them, which may be turned or closed
 * meanwhile: a screen watches, and asks how far they are when it is made.
 * All of it on the main thread, but for the copying.
 */
final class DataJobs {
    interface Watcher {
        /** A job began, went on or ended. */
        void onData(boolean zenz);

        /** The process ends now, to start anew with the files. */
        void onProcessEnds();
    }

    static final long RESTART_MS = 1200;
    /** Set at the end of a download begun in the tutorial, which then goes on after the restart. */
    private static final int TUTORIAL = 1;

    private static final class Job {
        boolean busy;
        boolean copying;  // busy, and not only until the restart
        String text = "";
        float part;
    }

    private interface Work {
        void run(File target, DataAssets.ProgressListener listener) throws Exception;
    }

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Job mozc = new Job(), model = new Job();
    private static final List<Watcher> watchers = new ArrayList<>();
    private static boolean ending;
    /** For the tests, whose process goes on. */
    static Runnable exit = () -> android.os.Process.killProcess(android.os.Process.myPid());

    private DataJobs() {}

    static void watch(Watcher w) {
        if (!watchers.contains(w)) watchers.add(w);
    }

    static void unwatch(Watcher w) {
        watchers.remove(w);
    }

    private static Job job(boolean zenz) {
        return zenz ? model : mozc;
    }

    static boolean busy(boolean zenz) {
        return job(zenz).busy;
    }

    /** What to show while it is busy. */
    static String text(boolean zenz) {
        return job(zenz).text;
    }

    /** How much of it is there, 0 to 1. */
    static float part(boolean zenz) {
        return job(zenz).part;
    }

    static void download(Context context, boolean zenz, boolean fromTutorial) {
        Context app = context.getApplicationContext();
        String url = zenz ? DataAssets.ZENZ_DOWNLOAD_URL : DataAssets.MOZC_DOWNLOAD_URL;
        String sha = zenz ? DataAssets.ZENZ_EXPECTED_SHA256 : DataAssets.MOZC_EXPECTED_SHA256;
        begin(app, zenz, "ダウンロード", fromTutorial ? TUTORIAL : 0,
            (target, listener) -> DataAssets.downloadFile(app, url, target, sha, zenz, listener));
    }

    static void importFrom(Context context, boolean zenz, Uri uri) {
        Context app = context.getApplicationContext();
        begin(app, zenz, "インポート", 0,
            (target, listener) -> DataAssets.importFromUri(app, uri, target, zenz, listener));
    }

    private static void begin(Context app, boolean zenz, String name, int from, Work work) {
        Job j = job(zenz);
        if (j.busy) return;
        if (ending) {
            toast(app, "再起動を待っています。もう一度お試しください");
            return;
        }
        j.busy = j.copying = true;
        j.part = 0;
        j.text = name + "準備中...";
        tell(zenz);
        // A model being read by the engine stays the one it reads until the process ends.
        boolean inUse = zenz && MozkeyBridge.isZenzReady();
        new Thread(() -> {
            String failed = null;
            try {
                File target = zenz ? DataAssets.zenzFile(app) : DataAssets.mozcFile(app);
                work.run(target, (done, total) -> main.post(() -> {
                    if (!j.copying) return;
                    j.part = total > 0 ? Math.min(1f, done / (float) total) : 0;
                    j.text = total > 0
                        ? String.format(java.util.Locale.US, "%s中... %d%% (%s / %s)", name, (int) (j.part * 100),
                            DataAssets.formatSize(done), DataAssets.formatSize(total))
                        : name + "中... " + DataAssets.formatSize(done);
                    tell(zenz);
                }));
                if (zenz && !inUse) MozkeyBridge.loadZenz(app);
            } catch (Throwable t) {
                failed = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
            }
            String why = failed;
            main.post(() -> {
                boolean anew = why == null && (!zenz || inUse);
                j.copying = false;
                j.busy = anew;
                if (anew) j.text = "再起動しています...";
                tell(zenz);
                if (why != null) {
                    toast(app, name + "失敗: " + why);
                    if (ending) endWhenIdle();
                } else if (!anew) {
                    toast(app, "Zenz モデルを導入しました");
                    if (ending) endWhenIdle();
                } else if (from == TUTORIAL) {
                    TutorialActivity.resumeLater(app);
                    restart(app, "辞書を入れました。キーボードを再起動します。画面が閉じたら、"
                        + "設定の「日本語入力」を開くと続きから始まります");
                } else {
                    restart(app, (zenz ? "Zenz モデルを入れ替えました。" : "Mozkey 辞書を導入しました。")
                        + "反映のためキーボードを再起動します...");
                }
            });
        }, (zenz ? "panta-zenz-" : "panta-mozc-") + "data").start();
    }

    /**
     * Ends the process, which the system starts again: Gboard may hold a session of its own engine
     * already, and a model in use cannot be closed. Not while the other file is on its way.
     */
    static void restart(Context context, String message) {
        toast(context.getApplicationContext(), message);
        ending = true;
        endWhenIdle();
    }

    private static void endWhenIdle() {
        if (mozc.copying || model.copying) return;
        main.postDelayed(() -> {
            ending = mozc.busy = model.busy = false;
            for (Watcher w : new ArrayList<>(watchers)) w.onProcessEnds();
            exit.run();
        }, RESTART_MS);
    }

    /** Opens the settings anew after the restart (which opens the tutorial again). */
    static Intent settingsAgain(Context ctx) {
        return new Intent(ctx, SettingsActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    }

    private static void tell(boolean zenz) {
        for (Watcher w : new ArrayList<>(watchers)) w.onData(zenz);
    }

    private static void toast(Context app, String s) {
        Toast.makeText(app, s, Toast.LENGTH_LONG).show();
    }
}
