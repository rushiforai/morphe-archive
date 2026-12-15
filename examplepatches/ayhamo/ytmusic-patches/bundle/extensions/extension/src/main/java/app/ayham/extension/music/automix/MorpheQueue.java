package app.ayham.extension.music.automix;

import java.lang.ref.WeakReference;

/**
 * YT's queue access (Morphe's YouTubeMusicBridge.QueueAccess), as Morphe's Jam bridge is handed it.
 * Morphe 2.6.0 keeps it in YouTubeMusicBridge.queue only while its Jam setting is on; the "Player
 * features" patch calls capture() first, so automix, Best Mix and the native check have it either way.
 * Before 2.6.0, and when the hook is missing, Morphe's own field is read.
 */
public final class MorpheQueue {
    static final String JAM = "app.morphe.extension.music.patches.jam.YouTubeMusicBridge";

    private static volatile WeakReference<Object> ours = new WeakReference<>(null);

    private MorpheQueue() {
    }

    /** Called from Morphe's YouTubeMusicBridge.capture(QueueAccess), before its Jam check. */
    public static void capture(Object access) {
        if (access != null) ours = new WeakReference<>(access);
    }

    /** The queue access, or null while YT has none yet. */
    public static Object access() throws ReflectiveOperationException {
        Object a = ours.get();
        if (a != null) return a;
        java.lang.reflect.Field f = Class.forName(JAM).getDeclaredField("queue");
        f.setAccessible(true);
        Object ref = f.get(null);
        return ref instanceof WeakReference ? ((WeakReference<?>) ref).get() : null;
    }
}
