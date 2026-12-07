package app.danielthemaniel.patches.googlemaps.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The current Pokémon GO auto-catcher (Go Plus / Go Plus + / companion) session: catches, spins and
 * runaways, and whether the auto-catcher is connected. {@link GoPlusListener} feeds it from the game's
 * notification; {@link GoPlusOverlay} draws it. Kept in preferences so a Maps restart keeps the counts.
 */
@SuppressWarnings("unused")
public final class GoPlusStats {
    private GoPlusStats() {}

    /** A reconnect within this long continues the session instead of starting a new one. */
    private static final long CONTINUE_MS = 5 * 60_000L;
    /** A disconnected session's box hides after this long. */
    static final long LINGER_MS = 15 * 60_000L;

    private static final String PREFS = "dtm_goplus";
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final CopyOnWriteArrayList<Runnable> watchers = new CopyOnWriteArrayList<>();

    private static boolean loaded;
    static boolean connected;
    static long caught, spins, fled;
    /** When the session started (0 = never) and when it last disconnected (0 = still connected). */
    static long startedAt, endedAt;
    /** The user hid the box for this session (tap while disconnected). */
    static boolean dismissed;

    private static SharedPreferences prefs() {
        Context c = CustomNavatar.context();
        return c == null ? null : c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static synchronized void load() {
        if (loaded) return;
        SharedPreferences p = prefs();
        if (p == null) return;
        loaded = true;
        connected = p.getBoolean("connected", false);
        caught = p.getLong("caught", 0);
        spins = p.getLong("spins", 0);
        fled = p.getLong("fled", 0);
        startedAt = p.getLong("startedAt", 0);
        endedAt = p.getLong("endedAt", 0);
        dismissed = p.getBoolean("dismissed", false);
    }

    private static void save() {
        SharedPreferences p = prefs();
        if (p != null) p.edit()
            .putBoolean("connected", connected).putLong("caught", caught).putLong("spins", spins)
            .putLong("fled", fled).putLong("startedAt", startedAt).putLong("endedAt", endedAt)
            .putBoolean("dismissed", dismissed).apply();
        for (Runnable w : watchers) main.post(w);
    }

    static void watch(Runnable watcher) {
        if (!watchers.contains(watcher)) watchers.add(watcher);
    }

    static void unwatch(Runnable watcher) {
        watchers.remove(watcher);
    }

    /** Whether there is a session worth showing right now. */
    static synchronized boolean visible() {
        load();
        if (startedAt == 0 || dismissed) return false;
        return connected || System.currentTimeMillis() - endedAt < LINGER_MS;
    }

    static synchronized void connect() {
        load();
        if (connected) return;
        long now = System.currentTimeMillis();
        if (startedAt == 0 || endedAt == 0 || now - endedAt > CONTINUE_MS) {
            caught = spins = fled = 0;
            startedAt = now;
        }
        connected = true;
        endedAt = 0;
        dismissed = false;
        save();
    }

    static synchronized void disconnect() {
        load();
        if (!connected) return;
        connected = false;
        endedAt = System.currentTimeMillis();
        save();
    }

    static synchronized void dismiss() {
        load();
        dismissed = true;
        save();
    }

    /** Rows of the box: catches, spins, runaways. */
    static final int CATCHES = 0, SPINS = 1, RUNAWAYS = 2;
    /** How long a row blinks after a problem message. */
    static final long WARN_MS = 4000;
    /** Per row: when its current warning started (0 = none). Not saved: only live warnings blink. */
    static final long[] warnedAt = new long[3];

    /** A problem that stops a row's counting (bag full, out of balls, …): that row blinks. */
    static void warn(int row) {
        warnedAt[row] = android.os.SystemClock.uptimeMillis();
        for (Runnable w : watchers) main.post(w);
    }

    /** Whether row is still blinking. */
    static boolean warning(int row) {
        long at = warnedAt[row];
        return at != 0 && android.os.SystemClock.uptimeMillis() - at < WARN_MS;
    }

    static synchronized void caught() { load(); caught++; warnedAt[CATCHES] = 0; save(); }
    static synchronized void fled() { load(); fled++; save(); }
    static synchronized void spun() { load(); spins++; warnedAt[SPINS] = 0; save(); }
}
