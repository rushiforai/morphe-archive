package app.morphe.extension.shared.patches.flags;

import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import app.morphe.extension.shared.Logger;

/**
 * Registry for Morphe Google Photos Flags.
 * Pre-populated with verified flags, tool-centric categories, and subsystem trigger explanations.
 * Contains only the flags that override Google's defaults or provide custom features.
 */
public final class PhotoFlagsRegistry {

    private PhotoFlagsRegistry() {}

    public enum FlagType {
        BOOLEAN,
        LONG,
        STRING,
        FLOAT
    }

    public static class CuratedFlag {
        public final String key;
        public final String title;
        public final String description;
        public final String category;
        public final String triggerTarget;
        public final FlagType type;
        public final Object defaultValue;
        public final int sinceVersion;

        public CuratedFlag(String key, String title, String description, String category, String triggerTarget, FlagType type, Object defaultValue) {
            this(key, title, description, category, triggerTarget, type, defaultValue, 1);
        }

        public CuratedFlag(String key, String title, String description, String category, String triggerTarget, FlagType type, Object defaultValue, int sinceVersion) {
            this.key = key;
            this.title = title;
            this.description = description;
            this.category = category;
            this.triggerTarget = triggerTarget;
            this.type = type;
            this.defaultValue = defaultValue;
            this.sinceVersion = sinceVersion;
        }

        public boolean isBoolean() {
            return type == FlagType.BOOLEAN;
        }

        public boolean isLong() {
            return type == FlagType.LONG;
        }

        public boolean isFloat() {
            return type == FlagType.FLOAT;
        }
    }

    public static final int CURATED_VERSION = 2;
    public static final List<CuratedFlag> CURATED_FLAGS = new ArrayList<>();
    public static final Map<String, CuratedFlag> FLAG_MAP = new LinkedHashMap<>();
    public static final Map<String, String> CATEGORY_TRIGGERS = new LinkedHashMap<>();

    static {
        CATEGORY_TRIGGERS.put("🤖 Gemini & Ask Photos Search", "⚡ Triggers: Natural language photo search, conversational query engine & Gemini sparkle");
        CATEGORY_TRIGGERS.put("🪄 AI Photo & Video Editor Tools", "⚡ Triggers: Magic Editor lasso selection, AI Enhance V2 & Bluejay AI backend");
        CATEGORY_TRIGGERS.put("🎞️ Create Tab: Motion & Animation", "⚡ Triggers: Animation tool card, burst loop generator & motion photo stabilizer pill");
        CATEGORY_TRIGGERS.put("🧭 Modern Navigation & Filters", "⚡ Triggers: \"On this device\" media filter pill & local photo isolation");
        CATEGORY_TRIGGERS.put("🎬 Create Tab & Reels Remix Hub", "⚡ Triggers: Modern AuraTab storefront, video remix recipes & Reels-style preview cards");
        CATEGORY_TRIGGERS.put("✨ Memories: Explore & Games", "⚡ Triggers: Stacked Memories Explore (Video Lane) feed & Photo Puzzle mini-game card");
        CATEGORY_TRIGGERS.put("⭕ OneGoogle: Subscriber Avatar Rings", "⚡ Triggers: Blue or classic four-color Google One avatar ring");
        initFlags();
    }

    private static void initFlags() {
        // 🤖 Gemini & Ask Photos Search (2 Flags)
        register("3013", "Gemini Search UI & Sparkle Indicator", "Enables modern Gemini AI search interface and interactive sparkle highlights (1 = Modern fluid expand).", "🤖 Gemini & Ask Photos Search", "Gemini UI & Sparkle Physics", FlagType.LONG, 1L);
        register("45724258", "Ask Photos AI Natural Language Search", "Ask natural conversational questions to find specific photos and memories.", "🤖 Gemini & Ask Photos Search", "Ask Photos AI Search", FlagType.BOOLEAN, Boolean.TRUE);

        // 🪄 AI Photo & Video Editor Tools (3 Flags)
        register("45683689", "AI Enhance V2", "Multi-stage neural network image enhancement for exposure, HDR, and detail.", "🪄 AI Photo & Video Editor Tools", "AI Neural Photo Enhance", FlagType.BOOLEAN, Boolean.TRUE);
        register("45705305", "Magic Editor Gesture Lasso Selection", "Circle-to-select and tap-to-select object recognition inside Magic Editor.", "🪄 AI Photo & Video Editor Tools", "Magic Editor Object Lasso", FlagType.BOOLEAN, Boolean.TRUE);
        register("45753336", "Bluejay AI Model V3", "Forces Bluejay AI model version 3 backend with caching for video generation.", "🪄 AI Photo & Video Editor Tools", "Bluejay V3 Backend", FlagType.BOOLEAN, Boolean.TRUE);

        // 🎞️ Create Tab: Motion & Animation (2 Flags)
        register("4311", "Motion Photo Stabilizer & Floating Pill", "Controls floating playback pill and motion video stabilization in viewer.", "🎞️ Create Tab: Motion & Animation", "Motion Photo Playback Pill", FlagType.BOOLEAN, Boolean.TRUE);
        register("45694311", "Motion Photo Frame Extractor", "Extracts stabilized frames from motion photos for animated GIF loops.", "🎞️ Create Tab: Motion & Animation", "Tool 7: Animation Card", FlagType.BOOLEAN, Boolean.TRUE);

        // 🧭 Modern Navigation & Filters (1 Flag)
        register("45753590", "On This Device Filter Pill", "Adds top-bar filter button to isolate and display only photos physically stored on the device.", "🧭 Modern Navigation & Filters", "Local Media Filter", FlagType.BOOLEAN, Boolean.TRUE);

        // 🎬 Create Tab & Reels Remix Hub (15 Flags)
        register("45754248", "Create Tab Master Switch", "Enables the modern AuraTab Create tab on the bottom navigation bar.", "🎬 Create Tab & Reels Remix Hub", "AuraTab Bottom Bar", FlagType.BOOLEAN, Boolean.TRUE);
        register("45754250", "Storefront Hero Banner", "Displays dynamic top hero banner and interactive creation cards.", "🎬 Create Tab & Reels Remix Hub", "Hero Banner", FlagType.BOOLEAN, Boolean.TRUE);
        register("45774010", "Storefront Suggestion Chips", "Top quick-action suggestion pills for fast creation shortcuts.", "🎬 Create Tab & Reels Remix Hub", "Suggestion Chips", FlagType.BOOLEAN, Boolean.TRUE);
        register("45778870", "Category Filter Chips", "Filter creation templates by category (Video remix, Moods, etc.).", "🎬 Create Tab & Reels Remix Hub", "Category Chips", FlagType.BOOLEAN, Boolean.TRUE);
        register("45812600", "Create Tab Tools Grid Layout", "Modern grid layout for creation tools module.", "🎬 Create Tab & Reels Remix Hub", "Tools Grid Layout", FlagType.BOOLEAN, Boolean.TRUE);
        register("45815512", "AuraTab Storefront Master Hub", "Main storefront orchestrator for creative modules and tools.", "🎬 Create Tab & Reels Remix Hub", "Storefront Hub", FlagType.BOOLEAN, Boolean.TRUE);
        register("45815129", "Made For You Carousel & Suggestions", "Displays the Made For You carousel and smart suggestions.", "🎬 Create Tab & Reels Remix Hub", "Made For You Shelf", FlagType.BOOLEAN, Boolean.TRUE);
        register("45815130", "Remix Creations & Generation Controls", "Master toggle for video and photo remix generative controls.", "🎬 Create Tab & Reels Remix Hub", "Remix Generator", FlagType.BOOLEAN, Boolean.TRUE);
        register("45815131", "Tools Module & Saved Creations Shelf", "Enables tools module and saved creations shelf.", "🎬 Create Tab & Reels Remix Hub", "Saved Creations Shelf", FlagType.BOOLEAN, Boolean.TRUE);
        register("45852461", "Remix Your Videos Section", "Enables the 'Remix your videos' shelf with short-form templates.", "🎬 Create Tab & Reels Remix Hub", "Video Remix Shelf", FlagType.BOOLEAN, Boolean.TRUE);
        register("45852493", "Remix Your Photos Section", "Enables the 'Remix your photos' shelf with image restyling.", "🎬 Create Tab & Reels Remix Hub", "Photo Remix Shelf", FlagType.BOOLEAN, Boolean.TRUE);
        register("45856154", "Reels-Style Vertical Card Layout", "Vertical 9:16 short-form Reels-style cards for video remix previews.", "🎬 Create Tab & Reels Remix Hub", "Reels Cards Layout", FlagType.BOOLEAN, Boolean.TRUE);
        register("45856155", "Video Preview Auto-Loop Player", "Auto-playing looped video previews inside creation cards.", "🎬 Create Tab & Reels Remix Hub", "Video Loop Player", FlagType.BOOLEAN, Boolean.TRUE);
        register("45850306", "Video Remix Preset: Background Swap", "Neural video background replacement templates (Villa, Sunset).", "🎬 Create Tab & Reels Remix Hub", "Background Swap", FlagType.BOOLEAN, Boolean.TRUE);
        register("45850307", "Video Remix Preset: Outfit & Style", "Outfit try-on and generative style transfer templates.", "🎬 Create Tab & Reels Remix Hub", "Outfit Transfer", FlagType.BOOLEAN, Boolean.TRUE);

        // ✨ Memories: Explore & Games (2 Flags)
        register("45763041", "Memories Explore (Video Lane)", "Adds the stacked 'Explore' card in the Memories carousel for a personalized Reels-style swipeable feed of your videos (requires 50+ backed-up videos after sync).", "✨ Memories: Explore & Games", "Video Lane Explore Tile", FlagType.BOOLEAN, Boolean.TRUE, 2);
        register("45762615", "Memories Photo Puzzle (Kuma)", "Adds the interactive 'Photo Puzzle — Let's play' mini-game card to the Memories carousel.", "✨ Memories: Explore & Games", "Photo Puzzle Game Card", FlagType.BOOLEAN, Boolean.TRUE, 2);

        // ⭕ OneGoogle: Subscriber Avatar Rings (2 Flags)
        register("45781251", "Show Google One Ring", "Shows the subscriber ring around your avatar. Restart Photos after changing either ring setting.", "⭕ OneGoogle: Subscriber Avatar Rings", "Google One Ring", FlagType.BOOLEAN, Boolean.TRUE);
        register("morphe_classic_avatar_ring", "Use Classic Four-Color Ring", "With Show Google One Ring enabled, use Google's four colors instead of the blue gradient.", "⭕ OneGoogle: Subscriber Avatar Rings", "Classic Ring", FlagType.BOOLEAN, Boolean.FALSE);
    }

    private static void register(String key, String title, String description, String category, String triggerTarget, FlagType type, Object defaultValue) {
        register(key, title, description, category, triggerTarget, type, defaultValue, 1);
    }

    private static void register(String key, String title, String description, String category, String triggerTarget, FlagType type, Object defaultValue, int sinceVersion) {
        CuratedFlag flag = new CuratedFlag(key, title, description, category, triggerTarget, type, defaultValue, sinceVersion);
        CURATED_FLAGS.add(flag);
        FLAG_MAP.put(key, flag);
    }

    public static String getCategoryTriggerDescription(String category) {
        String trig = CATEGORY_TRIGGERS.get(category);
        return trig != null ? trig : "Controls features and parameters in this subsystem";
    }

    public static List<String> getCategories() {
        List<String> categories = new ArrayList<>();
        for (CuratedFlag f : CURATED_FLAGS) {
            if (!categories.contains(f.category)) {
                categories.add(f.category);
            }
        }
        return categories;
    }

    public static List<CuratedFlag> getFlagsForCategory(String category) {
        List<CuratedFlag> list = new ArrayList<>();
        for (CuratedFlag f : CURATED_FLAGS) {
            if (f.category.equals(category)) {
                list.add(f);
            }
        }
        return list;
    }

    public static void applyCuratedDefaults(SharedPreferences prefs) {
        SharedPreferences.Editor edit = prefs.edit();
        for (CuratedFlag f : CURATED_FLAGS) {
            putFlagDefault(edit, f);
        }
        edit.putBoolean("_presets_loaded", true);
        edit.commit();
    }

    /**
     * Applies defaults only for curated flags not already present in [prefs],
     * preserving user-modified curated flag values during asset upgrades.
     */
    public static int applyMissingCuratedDefaults(SharedPreferences prefs) {
        int applied = 0;
        SharedPreferences.Editor edit = prefs.edit();
        for (CuratedFlag f : CURATED_FLAGS) {
            if (!prefs.contains(f.key)) {
                putFlagDefault(edit, f);
                applied++;
            }
        }
        edit.putBoolean("_presets_loaded", true);
        edit.commit();
        return applied;
    }

    public static int applyCuratedDefaultsSince(SharedPreferences prefs, int lastSeededVersion) {
        int applied = 0;
        SharedPreferences.Editor edit = prefs.edit();
        for (CuratedFlag f : CURATED_FLAGS) {
            if (f.sinceVersion > lastSeededVersion) {
                putFlagDefault(edit, f);
                applied++;
            }
        }
        if (applied > 0) {
            edit.commit();
        }
        return applied;
    }

    private static void putFlagDefault(SharedPreferences.Editor edit, CuratedFlag f) {
        if (f.defaultValue instanceof Boolean) {
            edit.putBoolean(f.key, (Boolean) f.defaultValue);
        } else if (f.defaultValue instanceof Long) {
            edit.putLong(f.key, (Long) f.defaultValue);
        } else if (f.defaultValue instanceof Integer) {
            edit.putInt(f.key, (Integer) f.defaultValue);
        } else if (f.defaultValue instanceof Float) {
            edit.putFloat(f.key, (Float) f.defaultValue);
        } else if (f.defaultValue instanceof String) {
            edit.putString(f.key, (String) f.defaultValue);
        }
    }

    public static void applyAll26Defaults(SharedPreferences prefs) {
        applyCuratedDefaults(prefs);
    }
}
