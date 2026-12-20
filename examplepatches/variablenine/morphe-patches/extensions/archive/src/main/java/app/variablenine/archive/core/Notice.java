package app.variablenine.archive.core;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A short message at the bottom of the screen, for what a person cannot see from the
 * list itself: that the archive did not answer, so that what they are looking at is
 * Reddit's list and not the whole story, or that it has answered after all.
 *
 * <p>Android shows two lines of such a message and cuts off the rest, which in its own
 * layout leaves room for some seventy letters. So a message is said in as few words as
 * will do: whoever writes one has it measured, see {@code Messages} in the package
 * {@code net}. And a message is for somebody who is looking at the app: one that comes
 * when the app is not on the screen is not shown.</p>
 */
public final class Notice {

    /** The same message not more often than this. Scrolling asks for page after page. */
    private static final long QUIET_MS = 30_000;

    private static volatile Context context;

    /** When each of the last messages was shown. */
    private static final Map<String, Long> SHOWN = new LinkedHashMap<String, Long>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > 24;
        }
    };

    /** Told every message that is to be shown, whether or not it then is. Tests listen here. */
    interface Listener {
        void said(String message);
    }

    static volatile Listener listener;

    private Notice() {
    }

    public static void attach(Context app) {
        if (app == null) return;
        Context application = app.getApplicationContext();
        context = application != null ? application : app;
    }

    /** Shows a message, unless the same one was shown a moment ago. From any thread. */
    public static void show(final String message) {
        try {
            Listener listening = listener;
            if (listening != null) listening.said(message);
            if (!Switches.on(Switches.Switch.MESSAGES)) return;
            final Context app = context;
            if (app == null) return;
            // The answer of a search that a page could not wait for can come when the person
            // has gone on to something else. Android would show the message over that.
            if (!onScreen()) return;
            if (!due(message, System.nanoTime() / 1_000_000)) return;
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
                        Toast.makeText(app, message, Toast.LENGTH_LONG).show();
                    } catch (Throwable ignored) {
                        // A message that cannot be shown is not worth more than that.
                    }
                }
            });
        } catch (Throwable ignored) {
            // See above.
        }
    }

    /** Whether the app is what the person has in front of them. If that cannot be told, it is taken to be. */
    private static boolean onScreen() {
        try {
            ActivityManager.RunningAppProcessInfo state = new ActivityManager.RunningAppProcessInfo();
            ActivityManager.getMyMemoryState(state);
            return inFront(state.importance);
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * What Android's number for how much the app matters right now says about that. Its
     * reference calls 100 "the thing currently at the top of the screen that the user is
     * interacting with" and 200 "actively visible to the user, though not in the immediate
     * foreground". Between the two lies 125, an app that goes on with something such as
     * playing sound "while the user is not immediately in the app": so this is not a
     * range. A number that was never filled in counts as in front.
     */
    static boolean inFront(int importance) {
        return importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
                || importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE;
    }

    /**
     * Whether a message is to be shown now, and if so, takes note that it was. Another
     * message is not held back by this one: it says something else.
     */
    static boolean due(String message, long nowMs) {
        synchronized (SHOWN) {
            Long last = SHOWN.get(message);
            if (last != null && nowMs - last < QUIET_MS) return false;
            SHOWN.put(message, nowMs);
            return true;
        }
    }

    /** For tests: nothing was shown yet. */
    static void forget() {
        synchronized (SHOWN) {
            SHOWN.clear();
        }
    }

    /** For tests: there is no app to show anything in. */
    static void detach() {
        context = null;
    }
}
