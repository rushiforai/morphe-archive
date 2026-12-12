package app.ayham.extension.music.automix;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Our addon players decode with MediaCodec in synchronous mode. YT's bundled ExoPlayer (9.30.53)
 * always makes an asynchronous adapter from Android 12 on: its DefaultMediaCodecAdapterFactory
 * (dhs) has no switch left. Released at a hand-over, the outgoing song's player aborted the app in
 * the FLAC decoder (emulator, 2026-12-12: MediaCodec CHECK(!info->mOwnedByClient), 4 ms after the
 * release), a race between the codec's callback thread and the release. The synchronous adapter has
 * no callback thread.
 * <p>
 * Each renderer's codec factory (a field of the factory interface dhx, MediaCodecRenderer's) is
 * set to the synchronous one (div) after the player is built, before any codec exists. div has no
 * constructor left (R8), so it is allocated as Gson does on Android (Unsafe.allocateInstance).
 */
final class SyncCodecs {
    private static final String TAG = "AyhamDirect";
    private static Object sync;
    private static boolean logged;

    private SyncCodecs() {
    }

    /** Sets [player]'s renderers to synchronous codecs; how many were set (0: left as they were). */
    static int apply(ClassLoader cl, Object player) {
        int n = 0;
        try {
            Class<?> factory = cl.loadClass("dhx");
            Object s = sync(cl, factory);
            for (Object r : renderers(player)) {
                for (Class<?> c = r.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Field f : c.getDeclaredFields()) {
                        if (f.getType() != factory || Modifier.isStatic(f.getModifiers())) continue;
                        f.setAccessible(true);
                        f.set(r, s);
                        n++;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "synchronous codecs not set: " + t);
            return 0;
        }
        if (!logged) {
            logged = true;
            Log.i(TAG, n > 0 ? "addon players decode with synchronous codecs (" + n + " renderers)" : "synchronous codecs: no renderer found");
        }
        return n;
    }

    private static synchronized Object sync(ClassLoader cl, Class<?> factory) throws Exception {
        if (sync == null) {
            Class<?> div = cl.loadClass("div");
            if (!factory.isAssignableFrom(div)) throw new IllegalStateException("div is not the codec factory");
            Class<?> u = Class.forName("sun.misc.Unsafe");
            Field f = u.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            sync = u.getMethod("allocateInstance", Class.class).invoke(f.get(null), div);
        }
        return sync;
    }

    /** The player's renderers: the elements of its arrays that hold a codec factory field, found by type. */
    private static java.util.List<Object> renderers(Object player) throws Exception {
        java.util.List<Object> out = new java.util.ArrayList<>();
        for (Class<?> c = player.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!f.getType().isArray() || f.getType().getComponentType().isPrimitive() || Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object[] a = (Object[]) f.get(player);
                if (a == null) continue;
                for (Object o : a) if (o != null && !out.contains(o)) out.add(o);
            }
        }
        return out;
    }
}
