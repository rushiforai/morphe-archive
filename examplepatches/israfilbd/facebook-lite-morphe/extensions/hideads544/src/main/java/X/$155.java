package X;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import app.fblite.extension.hideads544.SponsoredPosts;

/**
 * Replacement for Facebook Lite's props decoder X.155 (the build strips the "$" from class names in
 * package X, since Java cannot start a class name with a digit).
 *
 * Every method delegates to the original, loaded from the app's secondary dex. After A02 decodes a
 * container, sponsored posts in the feed are hidden. Names are for Facebook Lite 544.0.0.11.106.
 */
@SuppressWarnings("unused")
public abstract class $155 {
    private static Method a00, a01, a02;

    public static Object A00($0hb component, $0Ei input, int flags) {
        return invoke(0, component, input, flags);
    }

    public static void A01($183 target, $0Ei input, int flags, boolean update) {
        invoke(1, target, input, flags, update);
    }

    public static void A02($0hf container, $0Ei input, int flags, boolean update) {
        invoke(2, container, input, flags, update);
        SponsoredPosts.afterDecode(container);
    }

    /** Tests bit (i % 8) of b. Called very often, so it is not delegated. */
    public static boolean A03(byte b, int i) {
        return (b & (1 << (i % 8))) != 0;
    }

    private static Object invoke(int which, Object... args) {
        if (a02 == null) load();
        try {
            return (which == 0 ? a00 : which == 1 ? a01 : a02).invoke(null, args);
        } catch (InvocationTargetException e) {
            throw $155.<RuntimeException>rethrow(e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static synchronized void load() {
        if (a02 != null) return;
        try {
            Class<?> original = app.fblite.extension.hideads544.OriginalDecoder.load();
            ClassLoader app = $155.class.getClassLoader();
            Class<?> component = Class.forName("X.0hb", false, app);
            Class<?> input = Class.forName("X.0Ei", false, app);
            Class<?> target = Class.forName("X.183", false, app);
            Class<?> container = Class.forName("X.0hf", false, app);
            a00 = original.getMethod("A00", component, input, int.class);
            a01 = original.getMethod("A01", target, input, int.class, boolean.class);
            a02 = original.getMethod("A02", container, input, int.class, boolean.class);
        } catch (Throwable t) {
            // Without the original the feed cannot be decoded at all.
            throw new IllegalStateException("Could not load the original X.155", t);
        }
    }

    /** Rethrows the original exception unchanged, checked or not. */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> T rethrow(Throwable t) throws T {
        throw (T) t;
    }
}
