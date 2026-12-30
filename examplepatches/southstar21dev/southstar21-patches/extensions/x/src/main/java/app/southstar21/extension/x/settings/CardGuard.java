package app.southstar21.extension.x.settings;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;

import app.southstar21.extension.x.Safe;
import app.southstar21.extension.x.XHooks;
import app.southstar21.extension.x.navbar.LastRun;

/**
 * Whether our card may stand in X's settings, and our row in its sidebar. What Compose or Android throws while it puts one there
 * is not ours to catch and takes the app with it. So the first time in a run that X gets a card is noted on
 * disk until it's on the screen, and a start after one that ended in between goes without: X's settings have
 * a plain row then, and the sidebar has nothing. After a second time in a row it stays that way until the app
 * is installed anew.
 */
public enum CardGuard {
    SETTINGS("settings"),
    SIDEBAR("sidebar");

    private static final String FILE = "southstar21_cards";

    private final String process, crashes;
    private Context context;
    private volatile boolean allowed;
    private boolean noted, onScreen, proven;

    CardGuard(String name) {
        process = name + "_process";
        crashes = name + "_crashes";
    }

    /**
     * With every main activity, before the bar.
     *
     * @return the process that ended while a card was being put there, or 0
     */
    public static int start(Activity activity) {
        if (SETTINGS.context != null) return 0;
        int blamed = 0;
        for (CardGuard card : values()) {
            try {
                int ended = card.look(activity.getApplicationContext());
                if (ended != 0) blamed = ended;
            } catch (Throwable t) {
                Log.e(XHooks.TAG, "Looking at how the last run with our cards ended failed", t); // i18n: skip
            }
        }
        return blamed;
    }

    @SuppressWarnings("ApplySharedPref") // A crash leaves no time for later.
    private int look(Context app) {
        context = app;
        SharedPreferences file = file();
        LastRun.startOver(app, file);
        int ended = file.getInt(process, 0);
        // The note stands for a moment only: where Android doesn't say how the run ended, it was a crash.
        boolean crashed = ended != 0 && ended != Process.myPid() && LastRun.crashed(app, ended, true);
        int count = file.getInt(crashes, 0) + (crashed ? 1 : 0);
        if (ended != 0) file.edit().remove(process).putInt(crashes, count).commit();
        allowed = LastRun.allows(count, crashed);
        if (!allowed) Log.w(XHooks.TAG, "X closed unexpectedly with our card in its " + this + ", so it's left out"); // i18n: skip
        return crashed ? ended : 0;
    }

    /** Whether the card may stand there now. */
    boolean allows() {
        return allowed;
    }

    /** The card failed where we could catch it: nothing more of it in this run. */
    void failed(Throwable t) {
        allowed = false;
        Log.e(XHooks.TAG, "Our card in X's " + this + " failed", t); // i18n: skip
    }

    /**
     * X gets the card now, or draws it for the first time. What fails over it does so before Android is through
     * with this frame, so a moment later the note goes again.
     */
    @SuppressWarnings("ApplySharedPref")
    void watch(boolean drawn) {
        if (proven) return;
        // Usually still in the frame it was composed in, with the note standing.
        onScreen |= drawn;
        if (noted) return;
        noted = true;
        file().edit().putInt(process, Process.myPid()).commit();
        MAIN.postDelayed(() -> Safe.hook("Noting that our card is there", () -> { // i18n: skip
            noted = false;
            SharedPreferences.Editor edit = file().edit().remove(process);
            if (onScreen) {
                proven = true;
                edit.putInt(crashes, 0);
            }
            edit.apply();
        }), A_FEW_FRAMES_MS);
    }

    private static final long A_FEW_FRAMES_MS = 100;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private SharedPreferences file() {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
