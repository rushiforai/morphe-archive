package io.github.jibrilfr.truequeue.extension.settings;

import android.content.Context;

import java.util.List;
import java.util.concurrent.TimeUnit;

import io.github.jibrilfr.truequeue.extension.app.Preferences;

/** How long the queue of the user is kept without music, before other music replaces it too. */
public final class QueueLifetime {

    /** Never change it, or the users lose their choice. */
    private static final String KEY = "queue_lifetime_minutes";

    static final int NEVER = 0;
    /** In minutes. */
    static final List<Integer> CHOICES = List.of(30, 60, 120, 720, NEVER);
    private static final int DEFAULT = 120;

    private QueueLifetime() {
    }

    public static long milliseconds(Context context) {
        final int minutes = minutes(context);
        return minutes == NEVER ? Long.MAX_VALUE : TimeUnit.MINUTES.toMillis(minutes);
    }

    static int minutes(Context context) {
        return Preferences.of(context).getInt(KEY, DEFAULT);
    }

    static void set(Context context, int minutes) {
        Preferences.of(context).edit().putInt(KEY, minutes).apply();
    }
}
