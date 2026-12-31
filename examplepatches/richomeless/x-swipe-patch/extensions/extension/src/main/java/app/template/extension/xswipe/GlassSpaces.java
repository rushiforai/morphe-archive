package app.template.extension.xswipe;

import java.util.HashSet;
import java.util.Set;

/**
 * Helper for the "Frosted glass Spaces" patch.
 *
 * X's frosted-glass chrome (Haze backdrop blur) rolls out per account
 * behind server feature switches. The minimized Spaces bar is already a
 * glass surface: it is a content slot inside the glass bottom-bar
 * container with its own "Dock" glass style, and it only renders in that
 * container when the glass bottom-nav switch is on. The patch hooks
 * FeatureSwitchesRepositoryImpl.getBoolean/peekBoolean and asks here
 * whether the key being read is one of the glass switches; if so the read
 * returns true regardless of what the server sent. Every other key is
 * left exactly as X would have read it.
 *
 * Keys are assembled from fragments at runtime so no full switch name
 * appears as a literal in this file.
 */
public final class GlassSpaces {
    private static final Set<String> FORCED_KEYS = new HashSet<>();

    private static String key(String... parts) {
        return String.join("_", parts);
    }

    static {
        // Master Haze blur switch (already defaults to true; forced so a
        // server-side opt-out cannot drop the glass to an opaque fallback).
        FORCED_KEYS.add(key("x", "lite", "infra", "haze", "blur", "enabled"));
        // Glass bottom bar: carries the minimized Spaces dock.
        FORCED_KEYS.add(key("android", "x", "lite", "glass", "bottom", "nav", "enabled"));
        // Glass header band and floating app bar, so the top chrome
        // matches the bottom.
        FORCED_KEYS.add(key("android", "x", "lite", "glass", "app", "bar", "band", "enabled"));
        FORCED_KEYS.add(key("android", "x", "lite", "glass", "floating", "app", "bar", "enabled"));
    }

    private GlassSpaces() {
    }

    /** True when this feature-switch key must read as enabled. */
    public static boolean isForced(String key) {
        return key != null && FORCED_KEYS.contains(key);
    }
}
