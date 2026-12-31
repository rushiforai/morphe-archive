/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.os.SystemClock;
import android.webkit.WebSettings;
import android.webkit.WebView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.Setting;

/**
 * What only the first opening of the editor since YouTube started has to wait for, done ahead while YouTube rests:
 * Android's web engine starts, and the questions Morphe asks before some settings change are looked up (each by name at
 * its first use, on the main thread, while Morphe's own settings search held the same lock). Together they froze the
 * screen for about 0.4 s on the emulator. Only while the new design is on: the engine takes about 36 MB.
 */
final class EngineWarmup {
    /** YouTube's first screen has this long to load; then it counts as resting once it has drawn nothing for REST_MS. */
    private static final long FIRST_LOOK_MS = 3000, REST_MS = 600, LOOK_AGAIN_MS = 500;
    /** What runs beside the main thread waits no longer than this: a feed with a playing preview never stands still. */
    private static final long LONGEST_WAIT_MS = 4000;

    private static boolean begun;
    /** The editor has opened: nothing is left to do ahead. Both on the main thread. */
    static boolean opened;
    /** The web engine has been started, or could not be. */
    private static boolean started;

    private EngineWarmup() {
    }

    static void soon(Activity activity) {
        if (begun) return;
        begun = true;
        WeakReference<Activity> on = new WeakReference<>(activity);
        long latest = SystemClock.uptimeMillis() + FIRST_LOOK_MS + LONGEST_WAIT_MS;
        Utils.runOnMainThreadDelayed(() -> whenResting(on, latest, () -> {
            if (!wanted()) return;
            Context app = Utils.getContext();
            Utils.runOnBackgroundThread(() -> {
                try {
                    PreferenceTree.get();
                    for (Setting<?> s : new ArrayList<>(Setting.allLoadedSettings())) {
                        if (s.userDialogMessage != null) s.userDialogMessage.toString(); // (keeps its text)
                    }
                    WebSettings.getDefaultUserAgent(app); // loads the engine; the only part that need not run on the main thread
                } catch (Throwable ex) {
                    Logger.printDebug(() -> "Visual editor: nothing made ready ahead");
                }
                Utils.runOnMainThread(() -> whenResting(on, Long.MAX_VALUE, () -> { // starts it
                    started = true;
                    if (WebEditorDialog.available()) new WebView(app).destroy();
                    EarlyPage.look();
                }));
            });
        }), FIRST_LOOK_MS);
    }

    /** Whether anything is made ready ahead on this phone. */
    static boolean wanted() {
        ActivityManager am = (ActivityManager) Utils.getContext().getSystemService(Context.ACTIVITY_SERVICE);
        return VisualEditorSettings.ENABLED.get() && !(am != null && am.isLowRamDevice());
    }

    static boolean done() {
        return started || opened;
    }

    /** Runs work once YouTube's screen has stood still, never in the middle of a scroll, or at the latest then. */
    private static void whenResting(WeakReference<Activity> on, long latest, Runnable work) {
        if (opened) return;
        try {
            Activity a = on.get();
            if (a != null && SystemClock.uptimeMillis() < latest && SystemClock.uptimeMillis() - a.getWindow().getDecorView().getDrawingTime() < REST_MS) {
                Utils.runOnMainThreadDelayed(() -> whenResting(on, latest, work), LOOK_AGAIN_MS);
                return;
            }
            work.run();
        } catch (Throwable ex) {
            Logger.printDebug(() -> "Visual editor: nothing made ready ahead");
        }
    }
}
