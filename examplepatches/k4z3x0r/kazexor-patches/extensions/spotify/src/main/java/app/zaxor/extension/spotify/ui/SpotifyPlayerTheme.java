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
        if (SpotifySettings.isActive("dark_amoled_player")) {
            int idx = SpotifySettings.getPlayerPaletteIndex();
            return PLAYER_BG[Math.max(0, Math.min(PLAYER_BG.length - 1, idx))];
        }
        if (SpotifySettings.isActive("high_contrast_now_playing")) {
            return SpotifyWaveVHelpers.ensureWcagAaBackdropColor(originalColor);
        }
        return originalColor;
    }

    /** Hooked at entry of MiniPlayer MotionLayout background tint setter. */
    public static int transformMiniPlayerColor(int originalColor) {
        if (SpotifySettings.isActive("dark_amoled_player")) {
            int idx = SpotifySettings.getPlayerPaletteIndex();
            return MINI_PLAYER_BG[Math.max(0, Math.min(MINI_PLAYER_BG.length - 1, idx))];
        }
        if (SpotifySettings.isActive("high_contrast_now_playing")) {
            return SpotifyWaveVHelpers.ensureWcagAaBackdropColor(originalColor);
        }
        return originalColor;
    }

    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, java.lang.reflect.Field> FEATURE_TYPE_FIELD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, java.lang.reflect.Field> SECTION_INFO_FIELD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, java.lang.reflect.Field[]> DECLARED_FIELDS_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.lang.reflect.Field NO_FIELD;
    static {
        java.lang.reflect.Field f = null;
        try {
            f = SpotifyPlayerTheme.class.getDeclaredField("PLAYER_BG");
        } catch (NoSuchFieldException ignored) {
        }
        NO_FIELD = f;
    }

    private static java.lang.reflect.Field findCachedField(
            Class<?> cls, String name, java.util.concurrent.ConcurrentHashMap<Class<?>, java.lang.reflect.Field> cache) {
        java.lang.reflect.Field cached = cache.get(cls);
        if (cached != null) return cached == NO_FIELD ? null : cached;
        java.lang.reflect.Field found = null;
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                found = cur.getDeclaredField(name);
                found.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) {
            }
        }
        if (NO_FIELD != null) {
            cache.put(cls, found != null ? found : NO_FIELD);
        }
        return found;
    }

    private static java.lang.reflect.Field[] getCachedFields(Class<?> cls) {
        java.lang.reflect.Field[] cached = DECLARED_FIELDS_CACHE.get(cls);
        if (cached != null) return cached;
        java.util.ArrayList<java.lang.reflect.Field> list = new java.util.ArrayList<>();
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            String cn = cur.getName();
            if (cn.startsWith("java.") || cn.startsWith("android.") || cn.startsWith("com.google.protobuf.")) break;
            for (java.lang.reflect.Field f : cur.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true);
                    list.add(f);
                } catch (Throwable ignored) {
                }
            }
        }
        java.lang.reflect.Field[] arr = list.toArray(new java.lang.reflect.Field[0]);
        DECLARED_FIELDS_CACHE.put(cls, arr);
        return arr;
    }

    private static final class ScanResult {
        boolean hasAd;
        boolean hasPodcastUriOrId;
        boolean hasMusicUri;
        int visited;
    }

    private static final int MAX_SCAN_DEPTH = 5;
    private static final int MAX_SCAN_VISITED = 120;

    private static void scanSectionStrings(
            Object obj, int depth, java.util.IdentityHashMap<Object, Boolean> seen, ScanResult out) {
        if (obj == null || out.hasAd) return;
        if (obj instanceof String) {
            String lower = ((String) obj).toLowerCase(java.util.Locale.ROOT);
            if (lower.isEmpty()) return;
            if (lower.contains("brand_ad") || lower.contains("display_ad")
                    || lower.contains("sponsorship") || lower.contains("sponsored")
                    || lower.contains("spotify:ad:")) {
                out.hasAd = true;
                return;
            }
            if (lower.contains("spotify:show:") || lower.contains("spotify:episode:")
                    || lower.contains("spotify:audiobook:") || lower.contains("podcast") || lower.contains("audiobook")) {
                out.hasPodcastUriOrId = true;
            }
            if (lower.contains("spotify:track:") || lower.contains("spotify:album:")
                    || lower.contains("spotify:playlist:") || lower.contains("spotify:artist:")) {
                out.hasMusicUri = true;
            }
            return;
        }
        if (depth > MAX_SCAN_DEPTH || out.visited >= MAX_SCAN_VISITED) return;
        if (obj instanceof CharSequence || obj instanceof Number || obj instanceof Boolean || obj instanceof Enum<?>) {
            return;
        }
        if (seen.put(obj, Boolean.TRUE) != null) return;
        out.visited++;
        if (obj instanceof Iterable<?>) {
            int count = 0;
            for (Object elem : (Iterable<?>) obj) {
                if (++count > 24 || out.visited >= MAX_SCAN_VISITED || out.hasAd) break;
                scanSectionStrings(elem, depth, seen, out);
            }
            return;
        }
        if (obj instanceof java.util.Map<?, ?>) {
            int count = 0;
            for (java.util.Map.Entry<?, ?> e : ((java.util.Map<?, ?>) obj).entrySet()) {
                if (++count > 24 || out.visited >= MAX_SCAN_VISITED || out.hasAd) break;
                scanSectionStrings(e.getValue(), depth, seen, out);
            }
            return;
        }
        for (java.lang.reflect.Field f : getCachedFields(obj.getClass())) {
            if (out.visited >= MAX_SCAN_VISITED || out.hasAd) break;
            try {
                scanSectionStrings(f.get(obj), depth + 1, seen, out);
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean hasEmbeddedAdMarker(Object section, Object feature) {
        try {
            ScanResult scan = new ScanResult();
            java.util.IdentityHashMap<Object, Boolean> seen = new java.util.IdentityHashMap<>();
            java.lang.reflect.Field siField = findCachedField(section.getClass(), "sectionInfo_", SECTION_INFO_FIELD_CACHE);
            if (siField != null) {
                scanSectionStrings(siField.get(section), 0, seen, scan);
            }
            if (!scan.hasAd) {
                scanSectionStrings(feature, 0, seen, scan);
            }
            return scan.hasAd;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Live R8-immune filter for Home shelves when user opts into Hide Podcasts, Hide Video Shelves,
     * or Hide Concerts & Live Events cards. Inspects unobfuscated protobuf {@code featureType_} class
     * names plus runtime UTF-8 strings (because R8 renames protobuf {@code get*()} methods, breaking
     * {@code GeneratedMessageLite.toString()}). Strictly never suppresses ad placements.
     */
    public static boolean shouldHideHomeSection(Object section) {
        if (section == null) return false;
        boolean hidePod = SpotifySettings.isActive("hide_podcasts_filter");
        boolean hideVid = SpotifySettings.isActive("hide_video_shelves");
        boolean hideConcerts = SpotifySettings.isActive("hide_concerts_promos");
        boolean hideClipsMerch = SpotifySettings.isActive("hide_clips_merch_minichat");
        if (!hidePod && !hideVid && !hideConcerts && !hideClipsMerch) return false;
        try {
            java.lang.reflect.Field ftField = findCachedField(section.getClass(), "featureType_", FEATURE_TYPE_FIELD_CACHE);
            if (ftField != null) {
                Object feature = ftField.get(section);
                if (feature != null) {
                    String fName = feature.getClass().getSimpleName();
                    // Strict ad/monetization guard: NEVER hide ImageBrandAd / VideoBrandAd / Sponsorship / Sponsored* / *Ad.
                    if (fName.contains("BrandAd") || fName.contains("DisplayAd")
                            || fName.contains("Sponsorship") || fName.contains("Sponsored")
                            || fName.endsWith("Ad")) {
                        return false;
                    }
                    if (hidePod && "PodcastHeroCarousel".equals(fName)) {
                        return !hasEmbeddedAdMarker(section, feature);
                    }
                    if (hideVid && ("WatchFeed".equals(fName)
                            || "VideoCarousel".equals(fName)
                            || "VideoPromo".equals(fName))) {
                        return !hasEmbeddedAdMarker(section, feature);
                    }
                    if (hideConcerts && ("ConcertCampaign".equals(fName) || "LiveEvent".equals(fName))) {
                        return !hasEmbeddedAdMarker(section, feature);
                    }
                    if (hideClipsMerch && ("MerchCarousel".equals(fName)
                            || "ArtistMerch".equals(fName)
                            || "ClipsCarousel".equals(fName)
                            || "MusicClips".equals(fName)
                            || "ShortFormVideo".equals(fName))) {
                        return !hasEmbeddedAdMarker(section, feature);
                    }
                }
                if (hidePod) {
                    ScanResult scan = new ScanResult();
                    java.util.IdentityHashMap<Object, Boolean> seen = new java.util.IdentityHashMap<>();
                    java.lang.reflect.Field siField = findCachedField(section.getClass(), "sectionInfo_", SECTION_INFO_FIELD_CACHE);
                    if (siField != null) {
                        scanSectionStrings(siField.get(section), 0, seen, scan);
                    }
                    scanSectionStrings(feature, 0, seen, scan);
                    if (scan.hasAd) return false;
                    if (scan.hasPodcastUriOrId && !scan.hasMusicUri) {
                        return true;
                    }
                }
                return false;
            }
            // Legacy/non-protobuf fallback (e.g., pre-Casita builds or unit test plain objects)
            String desc = section.toString();
            if (desc == null || desc.isEmpty()) return false;
            String lower = desc.toLowerCase(java.util.Locale.ROOT);
            if (lower.contains("brand_ad") || lower.contains("display_ad")
                    || lower.contains("sponsorship") || lower.contains("sponsored")
                    || lower.contains("spotify:ad:")) {
                return false;
            }
            if (hidePod && (lower.contains("podcast") || lower.contains("audiobook") || lower.contains("spotify:show:") || lower.contains("spotify:episode:"))) {
                return true;
            }
            if (hideVid && (lower.contains("watch_feed") || lower.contains("video_carousel") || lower.contains("music_video"))) {
                return true;
            }
            if (hideConcerts && (lower.contains("concert_campaign") || lower.contains("live_event"))) {
                return true;
            }
            if (hideClipsMerch && (lower.contains("merch_carousel") || lower.contains("clips_carousel") || lower.contains("short_form_video"))) {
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
        boolean wantFilter = SpotifySettings.isActive("hide_podcasts_filter")
                || SpotifySettings.isActive("hide_video_shelves")
                || SpotifySettings.isActive("hide_concerts_promos")
                || SpotifySettings.isActive("hide_clips_merch_minichat");
        java.util.List<?> result = sections;
        if (wantFilter) {
            java.util.ArrayList<Object> kept = new java.util.ArrayList<>(sections.size());
            boolean changed = false;
            for (Object item : sections) {
                if (shouldHideHomeSection(item)) {
                    changed = true;
                } else {
                    kept.add(item);
                }
            }
            if (changed) {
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
                            result = listCopy;
                        }
                    } else if (sections.getClass() == java.util.ArrayList.class) {
                        result = kept;
                    }
                } catch (Throwable ignored) {
                    result = sections;
                }
            }
        }
        return SpotifyHomeListBridge.applyPinnedShortcuts(result);
    }
}
