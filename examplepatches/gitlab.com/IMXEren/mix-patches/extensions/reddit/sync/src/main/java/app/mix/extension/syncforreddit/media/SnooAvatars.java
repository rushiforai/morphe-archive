/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media;

import java.util.Locale;

public final class SnooAvatars {
    private static final String DEFAULT = "https://www.redditstatic.com/avatars/defaults/v2/avatar_default_";
    private static final int COUNT = 8;

    private SnooAvatars() {
    }

    public static String defaultFor(String name) {
        return defaultAt(index(name));
    }

    public static int index(String name) {
        String plain = name == null ? "" : name;
        if (plain.regionMatches(true, 0, "u/", 0, 2)) plain = plain.substring(2);
        return (plain.toLowerCase(Locale.ROOT).hashCode() % COUNT + COUNT) % COUNT;
    }

    public static String defaultAt(int index) {
        return DEFAULT + index + ".png";
    }
}
