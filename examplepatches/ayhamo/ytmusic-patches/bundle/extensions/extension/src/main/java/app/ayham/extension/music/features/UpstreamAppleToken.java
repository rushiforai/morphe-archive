package app.ayham.extension.music.features;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Apple Music's web player token from Morphe's own catalog lookup (AppleMusicCatalog, Morphe 2.4.0+),
 * asked first; AppleCanvas's own scrape and backup copy stay as the fallback. Reached by reflection on
 * its private static getToken() and clearToken(String), as MorpheApple reaches findMotionArtwork.
 */
final class UpstreamAppleToken {
    static final String CATALOG = "app.morphe.extension.music.patches.applemusicartwork.AppleMusicCatalog";

    private static volatile boolean looked;
    private static Class<?> catalog;

    private UpstreamAppleToken() {
    }

    private static Class<?> catalog() {
        if (!looked) {
            synchronized (UpstreamAppleToken.class) {
                if (!looked) {
                    try {
                        catalog = Class.forName(CATALOG);
                    } catch (Throwable t) {
                        catalog = null; // no Morphe Apple lookup in this build: ours only
                    }
                    looked = true;
                }
            }
        }
        return catalog;
    }

    /** Morphe's token, or null: no such class or method, it threw, or it has none. */
    static String get() {
        return tokenFrom(catalog());
    }

    /** After Apple refused [expired] (401): Morphe drops it too, when it holds that one. */
    static void clear(String expired) {
        clearIn(catalog(), expired);
    }

    static String tokenFrom(Class<?> c) {
        if (c == null) return null;
        try {
            Method m = c.getDeclaredMethod("getToken");
            if (!Modifier.isStatic(m.getModifiers()) || m.getReturnType() != String.class) return null;
            m.setAccessible(true);
            Object t = m.invoke(null);
            return t instanceof String && !((String) t).isEmpty() ? (String) t : null;
        } catch (Throwable t) {
            return null;
        }
    }

    static boolean clearIn(Class<?> c, String expired) {
        if (c == null || expired == null) return false;
        try {
            Method m = c.getDeclaredMethod("clearToken", String.class);
            if (!Modifier.isStatic(m.getModifiers())) return false;
            m.setAccessible(true);
            m.invoke(null, expired);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
