package app.morphe.extension.syncforreddit.settings;

import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Settings a style decides while it is chosen: a style is a whole look, and a few of its parts
 * belong to other patches (the font, the floating bar's shape), so it holds those at its own
 * value rather than leaving the look to whatever they were last set to.
 *
 * <p>A lock never writes anything. While it holds, a read of the key answers the style's value
 * and the key's own row is drawn faded and saying so; choose another style, or turn the style's
 * own <em>Use the style's choices</em> off, and the reader's own value is read again as it was.
 * So a backup carries the reader's choices, never the style's.
 *
 * <p>A style declares its locks as it starts watching the screens, so a style that is not in the
 * build locks nothing.
 */
public final class StyleLocks {
    private StyleLocks() {}

    /** Which style is chosen, Glass's key, which every style shares. */
    public static final String STYLE = "sync_up_style";

    /** Each style's locks, by key, and its name for the rows that say so. */
    private static final Map<String, Map<String, Object>> LOCKS = new HashMap<>();
    private static final Map<String, String> NAMES = new HashMap<>();

    /** Nothing is asked until a style has declared a lock. */
    private static volatile boolean any;

    /** Holds a key at a value while this style is chosen and its locks are on. */
    public static synchronized void declare(String style, String name, String key, Object value) {
        Map<String, Object> locks = LOCKS.get(style);
        if (locks == null) {
            locks = new HashMap<>();
            LOCKS.put(style, locks);
        }
        locks.put(key, value);
        NAMES.put(style, name);
        KEYS.add(key);
        any = true;
    }

    /** Every key any style holds, so that a read of any other costs nothing. */
    private static final java.util.Set<String> KEYS =
            java.util.Collections.newSetFromMap(
                    new java.util.concurrent.ConcurrentHashMap<>());

    /** The switch on a style's own page that lifts all of its locks: on unless turned off. */
    public static String switchFor(String style) {
        return "sync_up_" + style + "_locks";
    }

    /** @return The value a style holds this key at, or null where the reader's own is read. */
    @Nullable
    static Object locked(@Nullable SharedPreferences settings, String key) {
        if (!any || settings == null || key == null || !KEYS.contains(key)) return null;
        String style;
        try {
            style = settings.getString(STYLE, null);
        } catch (Exception notText) {
            return null;
        }
        if (style == null) return null;
        Map<String, Object> locks;
        synchronized (StyleLocks.class) {
            locks = LOCKS.get(style);
        }
        if (locks == null || !locks.containsKey(key)) return null;
        // The switch itself is never locked: it starts with "sync_up_<style>", not a lock's key.
        try {
            if (!settings.getBoolean(switchFor(style), true)) return null;
        } catch (Exception notASwitch) {
            return null;
        }
        return locks.get(key);
    }

    /** @return The value a style holds this key at, in the settings in use, or null. */
    @Nullable
    public static Object locked(String key) {
        return any ? locked(SyncUpSettings.store(), key) : null;
    }

    /** @return The name of the style holding this key, or null where none does. */
    @Nullable
    public static String holder(@Nullable String key) {
        if (key == null || locked(key) == null) return null;
        SharedPreferences settings = SyncUpSettings.store();
        try {
            return NAMES.get(settings.getString(STYLE, null));
        } catch (Exception ex) {
            return null;
        }
    }
}
