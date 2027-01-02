package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Shared preferences, curated preset catalog (22 presets covering KliKey + One4Keys + Rambler Bangla),
 * normalization, Surprise Me randomizer, and cached runtime snapshot for Live Themes & Effects.
 */
public final class RamblerLiveThemesSettings {
    public static final String PREF_FILE = "rambler_enhancements_prefs";

    public static final String PREF_KEY_ENABLED = "pref_rambler_live_themes_enabled";
    public static final String PREF_KEY_PRESET = "pref_rambler_live_theme_preset";
    public static final String PREF_KEY_SCENE = "pref_rambler_live_theme_scene";
    public static final String PREF_KEY_SURFACE = "pref_rambler_live_theme_surface";
    public static final String PREF_KEY_KEY_OPACITY = "pref_rambler_live_theme_key_opacity";
    public static final String PREF_KEY_TAP_EFFECT = "pref_rambler_live_theme_tap_effect";
    public static final String PREF_KEY_SWIPE_TRAIL = "pref_rambler_live_theme_swipe_trail";
    public static final String PREF_KEY_BUDDY = "pref_rambler_live_theme_buddy";
    public static final String PREF_KEY_ACCENT = "pref_rambler_live_theme_accent";
    public static final String PREF_KEY_SOUND_PACK = "pref_rambler_live_theme_sound_pack";
    public static final String PREF_KEY_SOUND_VOLUME = "pref_rambler_live_theme_sound_volume";
    public static final String PREF_KEY_HAPTIC_PROFILE = "pref_rambler_live_theme_haptic_profile";
    public static final String PREF_KEY_HAPTIC_STRENGTH = "pref_rambler_live_theme_haptic_strength";
    public static final String PREF_KEY_PERF_MODE = "pref_rambler_live_theme_perf_mode";

    public static final String PRESET_CUSTOM = "custom";
    public static final String DEFAULT_PRESET = "koi_glass";
    public static final String DEFAULT_SCENE = "koi";
    public static final String DEFAULT_SURFACE = "glass_dark";
    public static final int DEFAULT_KEY_OPACITY = 50;
    public static final String DEFAULT_TAP_EFFECT = "water_ripple";
    public static final boolean DEFAULT_SWIPE_TRAIL = true;
    public static final String DEFAULT_BUDDY = "none";
    public static final String DEFAULT_ACCENT = "teal";
    public static final String DEFAULT_SOUND_PACK = "pebble";
    public static final int DEFAULT_SOUND_VOLUME = 65;
    public static final String DEFAULT_HAPTIC_PROFILE = "plip";
    public static final int DEFAULT_HAPTIC_STRENGTH = 70;
    public static final String DEFAULT_PERF_MODE = "auto_60";

    public static final String[] SCENES = {
        "none", "koi", "sakura", "fireflies", "monsoon", "lanterns", "saturn", "skyline",
        "liquid_glass", "spectrum", "neon_drive", "lumen", "bitpop", "hifi", "lofi",
        "kalimba", "vector_hud", "jelly",
        "aurora", "matrix", "cyber_rain", "jellyfish", "nothing_dot", "magma",
        "snowfall", "dune", "walnut", "titanium", "circuit",
        "porcelain", "sakura_day", "matcha_paper", "win98",
        "sage_pastel", "blush_pastel", "catppuccin_mocha", "catppuccin_latte",
        "tokyo_night", "dracula_glow", "nord_frost", "gruvbox_warm",
        "rose_pine", "amoled_chroma", "quantum_void", "cozy_cafe"
    };
    public static final String[] SURFACES = {
        "stock", "borderless", "glass_dark", "glass_light", "liquid_lens",
        "matte_3d_dark", "matte_3d_light", "brushed_metal", "retro_bevel",
        "pastel_pill", "amoled_rim"
    };
    public static final String[] TAP_EFFECTS = {
        "none", "water_ripple", "paw_print", "paw_fall", "sakura_burst", "pixel_sparks",
        "neon_wave", "lumen_glow", "hud_lock", "sound_rings", "jelly_wobble",
        "ember_sparks", "frost_crystal", "matrix_glyph", "prism_ring",
        "paw_stamp", "neon_lightning", "supernova", "heart_pop", "bubble_wrap"
    };
    public static final String[] BUDDIES = {
        "none", "neko_cat", "stretch_cat", "bengal_cub", "tok_spacebar", "shiba_pup", "android_bot",
        "calico_cat", "bongo_cat", "mochi_bunny", "capybara"
    };
    public static final String[] ACCENTS = {
        "auto", "theme", "vermilion", "rose", "teal", "sakura", "amber", "cyan", "violet", "emerald",
        "sage", "mauve", "crimson", "gold"
    };
    private static final String[] FIXED_ACCENTS = {
        "vermilion", "rose", "teal", "sakura", "amber", "cyan", "violet", "emerald",
        "sage", "mauve", "crimson", "gold"
    };
    public static final String[] SOUND_PACKS = {
        "stock", "pebble", "bubble_pop", "thock", "click", "lofi_chords", "kalimba",
        "bitpop", "raindrop", "woodblock", "porcelain", "typewriter", "marimba",
        "creamy_linear", "bubble_wrap", "ice_clink", "cat_meow", "silent"
    };
    public static final String[] HAPTIC_PROFILES = {
        "stock", "plip", "thock", "crisp", "bouncy", "soft", "off"
    };
    public static final String[] PERF_MODES = {
        "auto_60", "battery_30", "reduced_static"
    };

    public static final class Preset {
        public final String id;
        public final String label;
        public final String badge;
        public final String scene;
        public final String surface;
        public final int keyOpacity;
        public final String tapEffect;
        public final boolean swipeTrail;
        public final String buddy;
        public final String accent;
        public final String soundPack;
        public final String hapticProfile;

        public Preset(String id, String label, String badge, String scene, String surface, int keyOpacity,
                String tapEffect, boolean swipeTrail, String buddy, String accent,
                String soundPack, String hapticProfile) {
            this.id = id;
            this.label = label;
            this.badge = badge;
            this.scene = scene;
            this.surface = surface;
            this.keyOpacity = clamp(keyOpacity, 15, 100);
            this.tapEffect = tapEffect;
            this.swipeTrail = swipeTrail;
            this.buddy = buddy;
            this.accent = accent;
            this.soundPack = soundPack;
            this.hapticProfile = hapticProfile;
        }
    }

    public static final List<Preset> PRESETS = Collections.unmodifiableList(Arrays.asList(
        new Preset("koi_glass", "Koi Under Glass", "Koi", "koi", "glass_dark", 50, "water_ripple", true, "none", "teal", "pebble", "plip"),
        new Preset("sage_cat", "Sage Cat (Video Neko)", "Sage Cat", "sage_pastel", "pastel_pill", 98, "paw_stamp", false, "stretch_cat", "sage", "bubble_pop", "plip"),
        new Preset("liquid_glass", "Liquid Glass Lens", "Glass", "liquid_glass", "liquid_lens", 46, "prism_ring", true, "none", "cyan", "pebble", "plip"),
        new Preset("neko_tactile", "Neko Tactile (Cat Buddy)", "Neko", "none", "matte_3d_dark", 94, "paw_print", false, "neko_cat", "vermilion", "thock", "crisp"),
        new Preset("stretch_cat", "Stretch Cat (Long-Arm Neko)", "Stretch Cat", "none", "matte_3d_light", 96, "paw_fall", false, "stretch_cat", "rose", "bubble_pop", "plip"),
        new Preset("blush_cat", "Blush Pink Cat (Pastel Neko)", "Blush Cat", "blush_pastel", "pastel_pill", 98, "paw_stamp", false, "stretch_cat", "rose", "bubble_pop", "plip"),
        new Preset("calico_cafe", "Calico Cat Café", "Calico", "cozy_cafe", "pastel_pill", 98, "paw_stamp", false, "calico_cat", "amber", "cat_meow", "plip"),
        new Preset("bongo_cat_desk", "Bongo Cat (Classic Desk)", "Bongo", "sage_pastel", "pastel_pill", 98, "paw_stamp", false, "bongo_cat", "vermilion", "creamy_linear", "bouncy"),
        new Preset("bongo_cat_rgb", "Bongo Cat (AMOLED RGB)", "Bongo RGB", "amoled_chroma", "amoled_rim", 95, "neon_wave", true, "bongo_cat", "cyan", "creamy_linear", "crisp"),
        new Preset("mochi_bunny", "Mochi Bunny Pastel", "Bunny", "blush_pastel", "pastel_pill", 98, "heart_pop", false, "mochi_bunny", "sakura", "bubble_wrap", "bouncy"),
        new Preset("capybara_chill", "Capybara Chill (Yuzu)", "Capybara", "cozy_cafe", "pastel_pill", 96, "paw_stamp", false, "capybara", "gold", "woodblock", "soft"),
        new Preset("bengal_cub", "Bengal Cub (Tiger Buddy)", "Bengal", "fireflies", "glass_dark", 48, "paw_print", true, "bengal_cub", "amber", "kalimba", "plip"),
        new Preset("tok_spacebar", "Tok Companion (Spacebar)", "Tok", "lofi", "glass_dark", 48, "sound_rings", true, "tok_spacebar", "cyan", "kalimba", "bouncy"),
        new Preset("tok_night", "Tok Night (Starlight)", "Tok Night", "saturn", "glass_dark", 48, "neon_wave", true, "tok_spacebar", "violet", "lofi_chords", "bouncy"),
        new Preset("shiba_tactile", "Shiba Tactile (Pup Buddy)", "Shiba", "walnut", "matte_3d_dark", 92, "paw_print", false, "shiba_pup", "amber", "thock", "bouncy"),
        new Preset("android_glass", "Android Bot (Glass Buddy)", "Droid", "aurora", "liquid_lens", 48, "prism_ring", true, "android_bot", "emerald", "click", "crisp"),
        new Preset("aurora_borealis", "Aurora Borealis", "Aurora", "aurora", "liquid_lens", 46, "prism_ring", true, "none", "emerald", "kalimba", "soft"),
        new Preset("matrix_rain", "Matrix Rain", "Matrix", "matrix", "glass_dark", 52, "matrix_glyph", true, "none", "emerald", "click", "crisp"),
        new Preset("cyber_tokyo", "Tokyo Cyber Rain", "Cyber", "cyber_rain", "liquid_lens", 48, "neon_wave", true, "none", "sakura", "bitpop", "crisp"),
        new Preset("deep_jellyfish", "Bioluminescent Jellyfish", "Jellyfish", "jellyfish", "liquid_lens", 46, "water_ripple", true, "none", "cyan", "pebble", "plip"),
        new Preset("nothing_matrix", "Nothing Dot Matrix", "Dot", "nothing_dot", "matte_3d_dark", 92, "pixel_sparks", false, "none", "vermilion", "click", "crisp"),
        new Preset("porcelain_chime", "Porcelain Ceramic", "Porcelain", "porcelain", "retro_bevel", 94, "water_ripple", false, "none", "teal", "porcelain", "soft"),
        new Preset("titanium_machined", "Titanium Machined", "Titanium", "titanium", "brushed_metal", 92, "hud_lock", false, "none", "cyan", "click", "crisp"),
        new Preset("vintage_typewriter", "Vintage Typewriter", "Typewriter", "walnut", "brushed_metal", 94, "sound_rings", false, "none", "amber", "typewriter", "crisp"),
        new Preset("cyborg_industrial", "Cyborg Industrial", "Cyborg", "circuit", "brushed_metal", 92, "hud_lock", true, "none", "vermilion", "thock", "thock"),
        new Preset("obsidian_magma", "Obsidian Magma", "Magma", "magma", "matte_3d_dark", 90, "ember_sparks", true, "none", "vermilion", "thock", "thock"),
        new Preset("winter_snowfall", "Winter Snowfall", "Snow", "snowfall", "liquid_lens", 48, "frost_crystal", true, "none", "cyan", "porcelain", "soft"),
        new Preset("solar_dune", "Solar Dune Sunset", "Dune", "dune", "glass_dark", 48, "ember_sparks", true, "none", "amber", "marimba", "soft"),
        new Preset("retro_win98", "Retro Desktop 98", "Win98", "win98", "retro_bevel", 96, "pixel_sparks", false, "none", "cyan", "click", "crisp"),
        new Preset("matcha_cream", "Matcha Cream", "Matcha", "matcha_paper", "matte_3d_light", 94, "sakura_burst", false, "none", "emerald", "marimba", "soft"),
        new Preset("sakura_daylight", "Sakura Daylight", "Sakura Lt", "sakura_day", "glass_light", 70, "sakura_burst", true, "none", "sakura", "porcelain", "soft"),
        new Preset("sakura_glass", "Sakura Breeze", "Sakura", "sakura", "glass_dark", 48, "sakura_burst", true, "none", "sakura", "kalimba", "soft"),
        new Preset("spectrum_dance", "Spectrum Bars", "Spectrum", "spectrum", "glass_dark", 48, "neon_wave", true, "none", "violet", "lofi_chords", "crisp"),
        new Preset("firefly_dusk", "Firefly Dusk", "Fireflies", "fireflies", "glass_dark", 48, "sound_rings", true, "none", "emerald", "lofi_chords", "soft"),
        new Preset("monsoon_storm", "Monsoon Storm", "Monsoon", "monsoon", "glass_dark", 48, "water_ripple", true, "none", "cyan", "raindrop", "plip"),
        new Preset("sky_lanterns", "Sky Lanterns", "Lanterns", "lanterns", "glass_dark", 48, "ember_sparks", true, "none", "amber", "kalimba", "soft"),
        new Preset("saturn_cosmos", "Saturn Cosmos", "Saturn", "saturn", "glass_dark", 48, "neon_wave", true, "none", "violet", "lofi_chords", "plip"),
        new Preset("night_skyline", "Night Skyline", "Skyline", "skyline", "glass_dark", 50, "lumen_glow", true, "none", "amber", "lofi_chords", "soft"),
        new Preset("neon_drive", "Neon Drive (Synthwave)", "Neon", "neon_drive", "glass_dark", 48, "neon_wave", true, "none", "sakura", "bitpop", "crisp"),
        new Preset("lumen_rgb", "Lumen RGB", "Lumen", "lumen", "glass_dark", 50, "lumen_glow", true, "none", "auto", "click", "crisp"),
        new Preset("bitpop_arcade", "Bitpop Arcade", "Bitpop", "bitpop", "glass_dark", 54, "pixel_sparks", true, "none", "cyan", "bitpop", "bouncy"),
        new Preset("hifi_amp", "Hi-Fi Vintage Amp", "Hi-Fi", "hifi", "matte_3d_dark", 90, "sound_rings", false, "none", "amber", "thock", "thock"),
        new Preset("lofi_room", "Lo-Fi Room", "Lo-Fi", "lofi", "glass_dark", 50, "sound_rings", true, "none", "amber", "lofi_chords", "soft"),
        new Preset("kalimba_wood", "Kalimba Acoustic", "Kalimba", "kalimba", "glass_dark", 52, "sound_rings", true, "none", "amber", "kalimba", "plip"),
        new Preset("vector_hud", "Vector HUD", "HUD", "vector_hud", "glass_dark", 48, "hud_lock", true, "none", "emerald", "click", "crisp"),
        new Preset("gelato_jelly", "Gelato & Jelly", "Jelly", "jelly", "glass_light", 70, "jelly_wobble", true, "none", "sakura", "woodblock", "bouncy"),
        new Preset("amoled_chroma", "AMOLED Edge Chroma (RGB Studio)", "Chroma", "amoled_chroma", "amoled_rim", 96, "neon_lightning", true, "none", "cyan", "creamy_linear", "crisp"),
        new Preset("pitch_black_oled", "Pitch Black OLED (Minimal)", "OLED", "amoled_chroma", "amoled_rim", 98, "lumen_glow", false, "none", "crimson", "thock", "thock"),
        new Preset("quantum_void", "Quantum Black Hole", "Quantum", "quantum_void", "liquid_lens", 46, "supernova", true, "none", "mauve", "ice_clink", "plip"),
        new Preset("catppuccin_mocha", "Catppuccin Mocha", "Mocha", "catppuccin_mocha", "matte_3d_dark", 92, "prism_ring", true, "none", "mauve", "creamy_linear", "thock"),
        new Preset("catppuccin_latte", "Catppuccin Latte", "Latte", "catppuccin_latte", "pastel_pill", 96, "heart_pop", false, "none", "mauve", "porcelain", "soft"),
        new Preset("tokyo_night", "Tokyo Night", "Tokyo", "tokyo_night", "glass_dark", 48, "neon_lightning", true, "none", "cyan", "creamy_linear", "crisp"),
        new Preset("dracula_velvet", "Dracula Velvet", "Dracula", "dracula_glow", "matte_3d_dark", 92, "supernova", true, "none", "mauve", "thock", "crisp"),
        new Preset("nord_frost", "Nordic Frost", "Nord", "nord_frost", "glass_dark", 50, "frost_crystal", true, "none", "cyan", "ice_clink", "soft"),
        new Preset("gruvbox_retro", "Gruvbox Retro", "Gruvbox", "gruvbox_warm", "matte_3d_dark", 94, "ember_sparks", false, "none", "gold", "typewriter", "thock"),
        new Preset("rose_pine_moon", "Rosé Pine Moon", "Rosé Pine", "rose_pine", "glass_dark", 48, "sakura_burst", true, "none", "rose", "kalimba", "soft"),
        new Preset("bubble_wrap_pop", "Bubble Wrap Fidget (ASMR)", "Bubbles", "jelly", "pastel_pill", 96, "bubble_wrap", false, "none", "sakura", "bubble_wrap", "bouncy"),
        new Preset("ice_glass_asmr", "Chilled Ice Glass (ASMR)", "Ice", "snowfall", "liquid_lens", 44, "frost_crystal", true, "none", "cyan", "ice_clink", "plip"),
        new Preset("matte_3d_dark", "Matte 3D Mechanical (Dark)", "Matte", "none", "matte_3d_dark", 96, "none", false, "none", "vermilion", "thock", "thock"),
        new Preset("matte_3d_light", "Matte 3D Mechanical (Light)", "Matte Lt", "none", "matte_3d_light", 96, "none", false, "none", "vermilion", "click", "crisp")
    ));

    private static final Map<String, Preset> PRESET_MAP;
    static {
        Map<String, Preset> map = new LinkedHashMap<>();
        for (Preset p : PRESETS) map.put(p.id, p);
        PRESET_MAP = Collections.unmodifiableMap(map);
    }

    public static final class Config {
        public final boolean enabled;
        public final String presetId;
        public final String scene;
        public final String surface;
        public final int keyOpacity;
        public final String tapEffect;
        public final boolean swipeTrail;
        public final String buddy;
        public final String accent;
        public final String soundPack;
        public final int soundVolume;
        public final String hapticProfile;
        public final int hapticStrength;
        public final String perfMode;

        public Config(boolean enabled, String presetId, String scene, String surface, int keyOpacity,
                String tapEffect, boolean swipeTrail, String buddy, String accent,
                String soundPack, int soundVolume, String hapticProfile, int hapticStrength, String perfMode) {
            this.enabled = enabled;
            this.presetId = presetId;
            this.scene = scene;
            this.surface = surface;
            this.keyOpacity = clamp(keyOpacity, 15, 100);
            this.tapEffect = tapEffect;
            this.swipeTrail = swipeTrail;
            this.buddy = buddy;
            this.accent = accent;
            this.soundPack = soundPack;
            this.soundVolume = clamp(soundVolume, 10, 100);
            this.hapticProfile = hapticProfile;
            this.hapticStrength = clamp(hapticStrength, 10, 100);
            this.perfMode = perfMode;
        }

        public boolean hasVisualLayer() {
            return enabled && (!"none".equals(scene) || !"stock".equals(surface)
                    || !"none".equals(tapEffect) || swipeTrail || !"none".equals(buddy));
        }

        public boolean isLightSurface() {
            return "glass_light".equals(surface) || "matte_3d_light".equals(surface)
                    || "retro_bevel".equals(surface) || isPastelPillSurface();
        }

        public boolean isLightSceneOrDeck() {
            return isLightScene(scene) || ("none".equals(scene) && isLightSurface());
        }

        public boolean isBorderlessSurface() {
            return "borderless".equals(surface);
        }

        public boolean isMatte3dSurface() {
            return "matte_3d_dark".equals(surface) || "matte_3d_light".equals(surface);
        }

        public boolean isGlassSurface() {
            return "glass_dark".equals(surface) || "glass_light".equals(surface);
        }

        public boolean isLiquidLensSurface() {
            return "liquid_lens".equals(surface);
        }

        public boolean isBrushedMetalSurface() {
            return "brushed_metal".equals(surface);
        }

        public boolean isRetroBevelSurface() {
            return "retro_bevel".equals(surface);
        }

        public boolean isPastelPillSurface() {
            return "pastel_pill".equals(surface);
        }

        public boolean isAmoledRimSurface() {
            return "amoled_rim".equals(surface);
        }

        public boolean drawsCustomDeck() {
            return !"none".equals(scene) || isMatte3dSurface() || isBrushedMetalSurface()
                    || isRetroBevelSurface() || isPastelPillSurface() || isAmoledRimSurface();
        }

        public boolean hasAnimatedScene() {
            return !"none".equals(scene);
        }

        public boolean usesKeyboardThemeColor() {
            return "theme".equals(accent) || ("auto".equals(accent) && "none".equals(scene));
        }

        public int resolvedAccentArgb() {
            return resolveAccentArgb(accent, scene);
        }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Config c)) return false;
            return enabled == c.enabled && keyOpacity == c.keyOpacity && swipeTrail == c.swipeTrail
                    && soundVolume == c.soundVolume && hapticStrength == c.hapticStrength
                    && presetId.equals(c.presetId) && scene.equals(c.scene) && surface.equals(c.surface)
                    && tapEffect.equals(c.tapEffect) && buddy.equals(c.buddy) && accent.equals(c.accent)
                    && soundPack.equals(c.soundPack) && hapticProfile.equals(c.hapticProfile)
                    && perfMode.equals(c.perfMode);
        }

        @Override public int hashCode() {
            int h = enabled ? 1 : 0;
            h = 31 * h + presetId.hashCode();
            h = 31 * h + scene.hashCode();
            h = 31 * h + surface.hashCode();
            h = 31 * h + keyOpacity;
            h = 31 * h + tapEffect.hashCode();
            h = 31 * h + (swipeTrail ? 1 : 0);
            h = 31 * h + buddy.hashCode();
            h = 31 * h + accent.hashCode();
            h = 31 * h + soundPack.hashCode();
            h = 31 * h + soundVolume;
            h = 31 * h + hapticProfile.hashCode();
            h = 31 * h + hapticStrength;
            h = 31 * h + perfMode.hashCode();
            return h;
        }
    }

    private static volatile Config cachedConfig;
    private static volatile long cacheTimestampMs;
    private static final long CACHE_TTL_MS = 2000L;

    private RamblerLiveThemesSettings() {}

    public static Preset findPreset(String id) {
        if (id == null) return null;
        return PRESET_MAP.get(id.trim().toLowerCase(Locale.ROOT));
    }

    public static String normalizePresetId(String raw) {
        if (raw == null) return DEFAULT_PRESET;
        String t = raw.trim().toLowerCase(Locale.ROOT);
        if (PRESET_CUSTOM.equals(t)) return PRESET_CUSTOM;
        return PRESET_MAP.containsKey(t) ? t : DEFAULT_PRESET;
    }

    public static String normalize(String raw, String[] allowed, String fallback) {
        if (raw == null) return fallback;
        String t = raw.trim().toLowerCase(Locale.ROOT);
        for (String a : allowed) {
            if (a.equals(t)) return a;
        }
        return fallback;
    }

    public static int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    public static boolean isLightScene(String scene) {
        return "jelly".equals(scene) || "porcelain".equals(scene)
                || "sakura_day".equals(scene) || "matcha_paper".equals(scene)
                || "sage_pastel".equals(scene) || "blush_pastel".equals(scene)
                || "catppuccin_latte".equals(scene) || "cozy_cafe".equals(scene);
    }

    public static int resolveAccentArgb(String accent, String scene) {
        String key = normalize(accent, ACCENTS, DEFAULT_ACCENT);
        if ("auto".equals(key)) {
            key = switch (normalize(scene, SCENES, "none")) {
                case "koi", "monsoon", "liquid_glass", "porcelain" -> "teal";
                case "sakura", "sakura_day", "neon_drive", "jelly", "cyber_rain" -> "sakura";
                case "fireflies", "vector_hud", "aurora", "matrix", "matcha_paper" -> "emerald";
                case "lanterns", "skyline", "hifi", "lofi", "kalimba", "dune", "walnut" -> "amber";
                case "saturn", "spectrum" -> "violet";
                case "bitpop", "jellyfish", "snowfall", "titanium", "win98", "tokyo_night", "nord_frost", "amoled_chroma" -> "cyan";
                case "sage_pastel" -> "sage";
                case "blush_pastel", "rose_pine" -> "rose";
                case "catppuccin_mocha", "catppuccin_latte", "dracula_glow", "quantum_void" -> "mauve";
                case "gruvbox_warm", "cozy_cafe" -> "gold";
                case "magma", "nothing_dot", "circuit" -> "vermilion";
                default -> "vermilion";
            };
        }
        return switch (key) {
            case "theme" -> Color.rgb(0x38, 0xBD, 0xF8);
            case "vermilion" -> Color.rgb(0xE2, 0x4A, 0x2B);
            case "rose" -> Color.rgb(0xDF, 0x4D, 0x74);
            case "teal" -> Color.rgb(0x28, 0xC4, 0xB8);
            case "sakura" -> Color.rgb(0xF2, 0x8B, 0xAE);
            case "amber" -> Color.rgb(0xF2, 0xA9, 0x3B);
            case "cyan" -> Color.rgb(0x38, 0xBD, 0xF8);
            case "violet" -> Color.rgb(0xA7, 0x8B, 0xFA);
            case "emerald" -> Color.rgb(0x34, 0xD3, 0x99);
            case "sage" -> Color.rgb(0x4E, 0x7D, 0x5B);
            case "mauve" -> Color.rgb(0x93, 0x65, 0xD6);
            case "crimson" -> Color.rgb(0xE1, 0x1D, 0x48);
            case "gold" -> Color.rgb(0xC9, 0x8A, 0x1A);
            default -> Color.rgb(0x28, 0xC4, 0xB8);
        };
    }

    public static Config readConfig(Context context) {
        long now = System.currentTimeMillis();
        Config c = cachedConfig;
        if (c != null && (now - cacheTimestampMs) < CACHE_TTL_MS) return c;
        SharedPreferences p = openPrefs(context);
        Config fresh = readFromPrefs(p);
        cachedConfig = fresh;
        cacheTimestampMs = now;
        return fresh;
    }

    public static Config readFromPrefs(SharedPreferences p) {
        if (p == null) {
            return new Config(false, DEFAULT_PRESET, DEFAULT_SCENE, DEFAULT_SURFACE, DEFAULT_KEY_OPACITY,
                    DEFAULT_TAP_EFFECT, DEFAULT_SWIPE_TRAIL, DEFAULT_BUDDY, DEFAULT_ACCENT,
                    DEFAULT_SOUND_PACK, DEFAULT_SOUND_VOLUME, DEFAULT_HAPTIC_PROFILE, DEFAULT_HAPTIC_STRENGTH,
                    DEFAULT_PERF_MODE);
        }
        boolean enabled = safeBool(p, PREF_KEY_ENABLED, false);
        String presetId = normalizePresetId(safeString(p, PREF_KEY_PRESET, DEFAULT_PRESET));
        String scene = normalize(safeString(p, PREF_KEY_SCENE, DEFAULT_SCENE), SCENES, DEFAULT_SCENE);
        String surface = normalize(safeString(p, PREF_KEY_SURFACE, DEFAULT_SURFACE), SURFACES, DEFAULT_SURFACE);
        int keyOpacity = clamp(safeInt(p, PREF_KEY_KEY_OPACITY, DEFAULT_KEY_OPACITY), 15, 100);
        String tapEffect = normalize(safeString(p, PREF_KEY_TAP_EFFECT, DEFAULT_TAP_EFFECT), TAP_EFFECTS, DEFAULT_TAP_EFFECT);
        boolean swipeTrail = safeBool(p, PREF_KEY_SWIPE_TRAIL, DEFAULT_SWIPE_TRAIL);
        String buddy = normalize(safeString(p, PREF_KEY_BUDDY, DEFAULT_BUDDY), BUDDIES, DEFAULT_BUDDY);
        String accent = normalize(safeString(p, PREF_KEY_ACCENT, DEFAULT_ACCENT), ACCENTS, DEFAULT_ACCENT);
        String soundPack = normalize(safeString(p, PREF_KEY_SOUND_PACK, DEFAULT_SOUND_PACK), SOUND_PACKS, DEFAULT_SOUND_PACK);
        int soundVolume = clamp(safeInt(p, PREF_KEY_SOUND_VOLUME, DEFAULT_SOUND_VOLUME), 10, 100);
        String hapticProfile = normalize(safeString(p, PREF_KEY_HAPTIC_PROFILE, DEFAULT_HAPTIC_PROFILE), HAPTIC_PROFILES, DEFAULT_HAPTIC_PROFILE);
        int hapticStrength = clamp(safeInt(p, PREF_KEY_HAPTIC_STRENGTH, DEFAULT_HAPTIC_STRENGTH), 10, 100);
        String perfMode = normalize(safeString(p, PREF_KEY_PERF_MODE, DEFAULT_PERF_MODE), PERF_MODES, DEFAULT_PERF_MODE);
        return new Config(enabled, presetId, scene, surface, keyOpacity, tapEffect, swipeTrail, buddy,
                accent, soundPack, soundVolume, hapticProfile, hapticStrength, perfMode);
    }

    public static boolean applyPreset(Context context, String presetId, boolean alsoEnable) {
        Preset preset = findPreset(presetId);
        if (preset == null) return false;
        SharedPreferences p = openPrefs(context);
        if (p == null) return false;
        SharedPreferences.Editor e = p.edit()
                .putString(PREF_KEY_PRESET, preset.id)
                .putString(PREF_KEY_SCENE, preset.scene)
                .putString(PREF_KEY_SURFACE, preset.surface)
                .putInt(PREF_KEY_KEY_OPACITY, preset.keyOpacity)
                .putString(PREF_KEY_TAP_EFFECT, preset.tapEffect)
                .putBoolean(PREF_KEY_SWIPE_TRAIL, preset.swipeTrail)
                .putString(PREF_KEY_BUDDY, preset.buddy)
                .putString(PREF_KEY_ACCENT, preset.accent)
                .putString(PREF_KEY_SOUND_PACK, preset.soundPack)
                .putString(PREF_KEY_HAPTIC_PROFILE, preset.hapticProfile);
        if (alsoEnable) e.putBoolean(PREF_KEY_ENABLED, true);
        boolean ok = e.commit();
        invalidateCache();
        return ok;
    }

    public static Config applySurpriseMe(Context context, long seed) {
        Random rng = new Random(seed);
        String scene = SCENES[1 + rng.nextInt(SCENES.length - 1)]; // avoid "none"
        String surface;
        int keyOpacity;
        String accent;
        String soundPack;
        if ("win98".equals(scene)) {
            surface = "retro_bevel";
            keyOpacity = 96;
            accent = "cyan";
            soundPack = "click";
        } else if (isLightScene(scene)) {
            String[] lightSurfaces = {"glass_light", "matte_3d_light", "retro_bevel", "pastel_pill"};
            String[] lightAccents = {"sakura", "rose", "sage", "mauve", "teal", "emerald", "amber", "gold"};
            String[] lightSounds = {"porcelain", "bubble_pop", "creamy_linear", "bubble_wrap", "cat_meow", "kalimba", "marimba", "woodblock", "pebble", "click"};
            surface = lightSurfaces[rng.nextInt(lightSurfaces.length)];
            keyOpacity = "glass_light".equals(surface) ? (66 + rng.nextInt(11)) : (92 + rng.nextInt(5));
            accent = lightAccents[rng.nextInt(lightAccents.length)];
            soundPack = lightSounds[rng.nextInt(lightSounds.length)];
        } else {
            String[] darkSurfaces = {"glass_dark", "liquid_lens", "matte_3d_dark", "brushed_metal", "amoled_rim"};
            String[] darkSounds = {"pebble", "bubble_pop", "creamy_linear", "bubble_wrap", "ice_clink", "cat_meow", "thock", "click", "lofi_chords", "kalimba", "bitpop", "raindrop", "woodblock", "typewriter", "marimba"};
            surface = darkSurfaces[rng.nextInt(darkSurfaces.length)];
            keyOpacity = ("glass_dark".equals(surface) || "liquid_lens".equals(surface))
                    ? (46 + rng.nextInt(11)) : (88 + rng.nextInt(8));
            accent = rng.nextInt(2) == 0 ? "auto" : FIXED_ACCENTS[rng.nextInt(FIXED_ACCENTS.length)];
            soundPack = darkSounds[rng.nextInt(darkSounds.length)];
        }
        String tapEffect = TAP_EFFECTS[1 + rng.nextInt(TAP_EFFECTS.length - 1)];
        boolean swipeTrail = rng.nextInt(4) != 0;
        String buddy = rng.nextInt(2) == 0 ? "none" : BUDDIES[1 + rng.nextInt(BUDDIES.length - 1)];
        String hapticProfile = HAPTIC_PROFILES[1 + rng.nextInt(HAPTIC_PROFILES.length - 2)]; // skip stock/off
        SharedPreferences p = openPrefs(context);
        if (p != null) {
            p.edit()
                    .putBoolean(PREF_KEY_ENABLED, true)
                    .putString(PREF_KEY_PRESET, PRESET_CUSTOM)
                    .putString(PREF_KEY_SCENE, scene)
                    .putString(PREF_KEY_SURFACE, surface)
                    .putInt(PREF_KEY_KEY_OPACITY, keyOpacity)
                    .putString(PREF_KEY_TAP_EFFECT, tapEffect)
                    .putBoolean(PREF_KEY_SWIPE_TRAIL, swipeTrail)
                    .putString(PREF_KEY_BUDDY, buddy)
                    .putString(PREF_KEY_ACCENT, accent)
                    .putString(PREF_KEY_SOUND_PACK, soundPack)
                    .putString(PREF_KEY_HAPTIC_PROFILE, hapticProfile)
                    .commit();
        }
        invalidateCache();
        return readConfig(context);
    }

    public static boolean resetDefaults(Context context) {
        SharedPreferences p = openPrefs(context);
        if (p == null) return false;
        Preset def = PRESETS.get(0);
        boolean ok = p.edit()
                .putBoolean(PREF_KEY_ENABLED, false)
                .putString(PREF_KEY_PRESET, def.id)
                .putString(PREF_KEY_SCENE, def.scene)
                .putString(PREF_KEY_SURFACE, def.surface)
                .putInt(PREF_KEY_KEY_OPACITY, DEFAULT_KEY_OPACITY)
                .putString(PREF_KEY_TAP_EFFECT, def.tapEffect)
                .putBoolean(PREF_KEY_SWIPE_TRAIL, def.swipeTrail)
                .putString(PREF_KEY_BUDDY, def.buddy)
                .putString(PREF_KEY_ACCENT, def.accent)
                .putString(PREF_KEY_SOUND_PACK, def.soundPack)
                .putInt(PREF_KEY_SOUND_VOLUME, DEFAULT_SOUND_VOLUME)
                .putString(PREF_KEY_HAPTIC_PROFILE, def.hapticProfile)
                .putInt(PREF_KEY_HAPTIC_STRENGTH, DEFAULT_HAPTIC_STRENGTH)
                .putString(PREF_KEY_PERF_MODE, DEFAULT_PERF_MODE)
                .commit();
        invalidateCache();
        return ok;
    }

    public static String badgeLabel(Context context) {
        Config c = readConfig(context);
        if (!c.enabled) return null;
        Preset p = findPreset(c.presetId);
        return p != null ? p.badge : "Custom";
    }

    public static void invalidateCache() {
        cachedConfig = null;
        cacheTimestampMs = 0L;
    }

    public static void resetForTesting() {
        invalidateCache();
    }

    public static SharedPreferences openPrefs(Context context) {
        if (context == null) return null;
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        try {
            return base.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try {
                return base.createDeviceProtectedStorageContext().getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean safeBool(SharedPreferences p, String key, boolean fb) {
        try { return p.contains(key) ? p.getBoolean(key, fb) : fb; } catch (Throwable ignored) { return fb; }
    }

    private static int safeInt(SharedPreferences p, String key, int fb) {
        try { return p.contains(key) ? p.getInt(key, fb) : fb; } catch (Throwable ignored) { return fb; }
    }

    private static String safeString(SharedPreferences p, String key, String fb) {
        try { String v = p.getString(key, fb); return v == null ? fb : v; } catch (Throwable ignored) { return fb; }
    }
}
