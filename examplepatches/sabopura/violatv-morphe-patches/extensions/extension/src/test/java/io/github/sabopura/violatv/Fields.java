package io.github.sabopura.violatv;

import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

/**
 * For tests: reads and sets the extension's private static state, so the extension carries no method only tests
 * call (gate G5 finds those), and puts each feature's state back to how the app starts.
 */
public final class Fields {
    private static final String PLAYBACK = "io.github.sabopura.violatv.playback.";

    private Fields() {
    }

    public static Object read(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(null);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    public static void write(Class<?> owner, String name, Object value) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, value);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    static Class<?> type(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException missing) {
            throw new AssertionError(missing);
        }
    }

    /** No player on screen, no tick. */
    public static void noPlayer() {
        Class<?> onScreen = type(PLAYBACK + "OnScreen");
        write(onScreen, "presenter", new WeakReference<>(null));
        write(onScreen, "view", new WeakReference<>(null));
        write(onScreen, "ticking", false);
    }

    /** [player] is on screen in [shown]. */
    public static void playerOnScreen(Object player, View shown) {
        Class<?> onScreen = type(PLAYBACK + "OnScreen");
        write(onScreen, "presenter", new WeakReference<>(player));
        write(onScreen, "view", new WeakReference<>(shown));
    }

    /** The ledger is read again. */
    public static void forgetLedger() {
        write(type(PLAYBACK + "PlayerEvents"), "patched", null);
    }

    /** D16 set no speed. */
    public static void keepLatencyIdle() {
        Class<?> keep = type(PLAYBACK + "KeepLatency");
        write(keep, "set", 1f);
        write(keep, "media", new WeakReference<>(null));
    }

    /** D10: no drag in progress. */
    public static void noDrag() {
        Class<?> gestures = type(PLAYBACK + "Gestures");
        write(gestures, "side", 0);
        write(gestures, "claimed", false);
        write(gestures, "note", new WeakReference<>(null));
        write(gestures, "brightened", new WeakReference<>(null));
        write(gestures, "brightenedOn", new WeakReference<>(null));
    }

    /** B8: nothing waits. */
    public static void noPendingShrink() {
        Class<?> pipLinks = type("io.github.sabopura.violatv.fix.PipLinks");
        write(pipLinks, "pending", new WeakReference<>(null));
        write(pipLinks, "source", null);
    }

    /** A6: the proxy not checked yet. */
    public static void proxyUnchecked() {
        Class<?> proxy = type("io.github.sabopura.violatv.ads.PlaylistProxy");
        ((java.util.Map<?, ?>) read(proxy, "DOWN_AT")).clear();
        ((java.util.Map<?, ?>) read(proxy, "UP_AT")).clear();
        ((java.util.Map<?, ?>) read(proxy, "FAILS")).clear();
        ((java.util.Map<?, ?>) read(proxy, "ORIGINS")).clear();
        ((java.util.Map<?, ?>) read(proxy, "HEALTH")).clear();
        write(proxy, "healthLoaded", false);
        write(proxy, "lastCheckedAt", 0L);
        write(proxy, "probeJoinMillis", 4_500L);
        ((java.util.concurrent.atomic.AtomicBoolean) read(proxy, "CHECKING")).set(false);
        ((java.util.List<?>) read(proxy, "LISTENERS")).clear();
    }

    /** D8: when the sleep timer runs out (0 while off). */
    public static long sleepDeadline() {
        return (long) read(type(PLAYBACK + "Sleep"), "deadline");
    }
}
