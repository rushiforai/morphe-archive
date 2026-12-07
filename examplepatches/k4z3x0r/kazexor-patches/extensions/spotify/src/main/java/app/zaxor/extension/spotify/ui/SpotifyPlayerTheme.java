// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyPlayerTheme.java
// Java / Android API 26+ / Live Dark & AMOLED Now Playing player palettes & Home non-ad shelf filters

package app.zaxor.extension.spotify.ui;

import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifyPlayerTheme {

    public static final String[] PALETTE_NAMES_EN = {
            "AMOLED Pitch Black (#000000)",
            "Catppuccin Mocha (#1E1E2E)",
            "Nord Polar Night (#2E3440)",
            "Dracula Night (#282A36)",
            "Tokyo Night (#1A1B26)",
            "Midnight Ocean (#0B1520)",
            "AURA Olive (#181F1A)"
    };

    public static final String[] PALETTE_NAMES_VI = {
            "Đen tuyền AMOLED (#000000)",
            "Catppuccin Mocha (#1E1E2E)",
            "Nord Đêm Bắc Cực (#2E3440)",
            "Dracula Đêm Tím (#282A36)",
            "Tokyo Night (#1A1B26)",
            "Đại dương Đêm (#0B1520)",
            "AURA Ô-liu (#181F1A)"
    };

    // Primary full-screen player backgrounds
    public static final int[] PLAYER_BG = {
            0xFF000000,
            0xFF1E1E2E,
            0xFF2E3440,
            0xFF282A36,
            0xFF1A1B26,
            0xFF0B1520,
            0xFF181F1A
    };

    // Secondary mini-player & card surfaces
    public static final int[] MINI_PLAYER_BG = {
            0xFF121212,
            0xFF313244,
            0xFF3B4252,
            0xFF343746,
            0xFF24283B,
            0xFF132233,
            0xFF222B24
    };

    private SpotifyPlayerTheme() {
    }

    /** Hooked at entry of OverlayHidingGradientBackgroundView.setColor(I)V. */
    public static int transformPlayerColor(int originalColor) {
        if (!SpotifySettings.isActive("dark_amoled_player")) {
            return originalColor;
        }
        int idx = SpotifySettings.getPlayerPaletteIndex();
        return PLAYER_BG[Math.max(0, Math.min(PLAYER_BG.length - 1, idx))];
    }

    /** Hooked at entry of MiniPlayer MotionLayout background tint setter. */
    public static int transformMiniPlayerColor(int originalColor) {
        if (!SpotifySettings.isActive("dark_amoled_player")) {
            return originalColor;
        }
        int idx = SpotifySettings.getPlayerPaletteIndex();
        return MINI_PLAYER_BG[Math.max(0, Math.min(MINI_PLAYER_BG.length - 1, idx))];
    }

    /**
     * Live filter for Home shelves when user opts into Hide Podcasts or Hide Video Shelves.
     * Strictly filters ONLY user media-format preferences (podcasts, audiobooks, watch/video carousels)
     * and never suppresses ad placements.
     */
    public static boolean shouldHideHomeSection(Object section) {
        if (section == null) return false;
        boolean hidePod = SpotifySettings.isActive("hide_podcasts_filter");
        boolean hideVid = SpotifySettings.isActive("hide_video_shelves");
        if (!hidePod && !hideVid) return false;
        try {
            String desc = section.toString();
            if (desc == null || desc.isEmpty()) return false;
            String lower = desc.toLowerCase(java.util.Locale.ROOT);
            if (lower.contains("brand_ad") || lower.contains("display_ad") || lower.contains("sponsorship")) {
                return false;
            }
            if (hidePod && (lower.contains("podcast") || lower.contains("audiobook") || lower.contains("spotify:show:") || lower.contains("spotify:episode:"))) {
                return true;
            }
            if (hideVid && (lower.contains("watch_feed") || lower.contains("video_carousel") || lower.contains("music_video"))) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, java.lang.reflect.Method> MUTABLE_COPY_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.lang.reflect.Method NO_COPY_METHOD;
    static {
        java.lang.reflect.Method sentinel = null;
        try {
            sentinel = Object.class.getMethod("toString");
        } catch (NoSuchMethodException ignored) {
        }
        NO_COPY_METHOD = sentinel;
    }

    private static java.lang.reflect.Method findMutableCopyMethod(Class<?> cls) {
        java.lang.reflect.Method cached = MUTABLE_COPY_CACHE.get(cls);
        if (cached != null) return cached == NO_COPY_METHOD ? null : cached;
        java.lang.reflect.Method found = null;
        for (java.lang.reflect.Method m : cls.getMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 1 && p[0] == int.class && java.util.List.class.isAssignableFrom(m.getReturnType())) {
                found = m;
                break;
            }
        }
        if (NO_COPY_METHOD != null) {
            MUTABLE_COPY_CACHE.put(cls, found != null ? found : NO_COPY_METHOD);
        }
        return found;
    }

    /** Hooked on HomeStructure sections getter; preserves concrete ProtobufList subtype via mutableCopyWithCapacity. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static java.util.List<?> filterHomeSections(java.util.List<?> sections) {
        if (sections == null || sections.isEmpty()) return sections;
        if (!SpotifySettings.isActive("hide_podcasts_filter") && !SpotifySettings.isActive("hide_video_shelves")) {
            return sections;
        }
        java.util.ArrayList<Object> kept = new java.util.ArrayList<>(sections.size());
        boolean changed = false;
        for (Object item : sections) {
            if (shouldHideHomeSection(item)) {
                changed = true;
            } else {
                kept.add(item);
            }
        }
        if (!changed) return sections;
        try {
            // Preserve Protobuf Internal$ProtobufList concrete subtype so check-cast on obfuscated interface passes 100%.
            // ProtobufArrayList.mutableCopyWithCapacity(int) requires capacity >= current size, so pass max(size, kept).
            int capacity = Math.max(sections.size(), kept.size());
            java.lang.reflect.Method m = findMutableCopyMethod(sections.getClass());
            if (m != null) {
                Object copy = m.invoke(sections, capacity);
                if (copy instanceof java.util.List && copy != sections && sections.getClass().isInstance(copy)) {
                    java.util.List listCopy = (java.util.List) copy;
                    listCopy.clear();
                    listCopy.addAll(kept);
                    return listCopy;
                }
            }
        } catch (Throwable ignored) {
            return sections;
        }
        return sections.getClass() == java.util.ArrayList.class ? kept : sections;
    }
}
