package app.southstar21.extension.instagram.look;

import android.content.res.Resources;
import android.graphics.Typeface;

/**
 * The font resource cache AndroidX keeps inside Instagram (ResourcesCompat.getFont answers from
 * it, and Compose loads its resource fonts that way). Its names are shortened in Instagram, so the
 * patch finds them in ResourcesCompat and replaces each method here with the call it stands for.
 * Unpatched, the cache is null and nothing is seeded.
 */
public final class FontCompose {
    private FontCompose() {
    }

    /** The cache, or null. */
    public static Object cache() {
        return null;
    }

    /** The cache's key for font resource [id] at [path] in text style [style], made the way AndroidX makes it. */
    public static String key(Resources res, String path, int id, int cookie, int style) {
        return res.getResourcePackageName(id) + '-' + path + '-' + cookie + '-' + id + '-' + style;
    }

    public static Object get(Object cache, Object key) {
        return null;
    }

    public static void put(Object cache, Object key, Typeface value) {
    }

    public static void resize(Object cache, int size) {
    }
}
