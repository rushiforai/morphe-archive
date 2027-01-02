package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Settings screen for Rambler Live Themes & Effects:
 * - Interactive live preview mini-keyboard (via RamblerLiveThemePreviewView reflection)
 * - 22 curated presets (KliKey Koi/Tok/Sakura/Fireflies/Monsoon/Lanterns/Saturn/Skyline/Liquid Glass/
 *   Spectrum/Neon Drive/Lumen/Bitpop/Hi-Fi/Lo-Fi/Kalimba/Vector HUD/Jelly + One4Keys Neko Tactile &
 *   Matte 3D Dark/Light + Bengal Cub) + Surprise Me
 * - Modular Build Your Own (Scene, Surface, Key Opacity, Tap Effect, Swipe Trail, Buddy, Accent)
 * - Sound & Haptics (Sound Pack, Volume, Haptics Profile, Strength, Battery Mode, Reset).
 */
public final class GboardLiveThemesSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String PREVIEW_VIEW_CLASS = "dev.abotmaker.ramblerenhancements.RamblerLiveThemePreviewView";

    static final class PresetEntry {
        final String id, label, badge, scene, surface, tapEffect, buddy, accent, soundPack, hapticProfile;
        final int opacity;
        final boolean trail;

        PresetEntry(String id, String label, String badge, String scene, String surface, int opacity,
                String tapEffect, boolean trail, String buddy, String accent, String soundPack, String hapticProfile) {
            this.id = id; this.label = label; this.badge = badge; this.scene = scene; this.surface = surface;
            this.opacity = opacity; this.tapEffect = tapEffect; this.trail = trail; this.buddy = buddy;
            this.accent = accent; this.soundPack = soundPack; this.hapticProfile = hapticProfile;
        }
    }

    static final PresetEntry[] PRESETS = {
        new PresetEntry("koi_glass", "Koi Under Glass", "Koi", "koi", "glass_dark", 50, "water_ripple", true, "none", "teal", "pebble", "plip"),
        new PresetEntry("sage_cat", "Sage Cat (Video Neko)", "Sage Cat", "sage_pastel", "pastel_pill", 98, "paw_stamp", false, "stretch_cat", "sage", "bubble_pop", "plip"),
        new PresetEntry("liquid_glass", "Liquid Glass Lens", "Glass", "liquid_glass", "liquid_lens", 46, "prism_ring", true, "none", "cyan", "pebble", "plip"),
        new PresetEntry("neko_tactile", "Neko Tactile (Cat Buddy)", "Neko", "none", "matte_3d_dark", 94, "paw_print", false, "neko_cat", "vermilion", "thock", "crisp"),
        new PresetEntry("stretch_cat", "Stretch Cat (Long-Arm Neko)", "Stretch Cat", "none", "matte_3d_light", 96, "paw_fall", false, "stretch_cat", "rose", "bubble_pop", "plip"),
        new PresetEntry("blush_cat", "Blush Pink Cat (Pastel Neko)", "Blush Cat", "blush_pastel", "pastel_pill", 98, "paw_stamp", false, "stretch_cat", "rose", "bubble_pop", "plip"),
        new PresetEntry("calico_cafe", "Calico Cat Café", "Calico", "cozy_cafe", "pastel_pill", 98, "paw_stamp", false, "calico_cat", "amber", "cat_meow", "plip"),
        new PresetEntry("bongo_cat_desk", "Bongo Cat (Classic Desk)", "Bongo", "sage_pastel", "pastel_pill", 98, "paw_stamp", false, "bongo_cat", "vermilion", "creamy_linear", "bouncy"),
        new PresetEntry("bongo_cat_rgb", "Bongo Cat (AMOLED RGB)", "Bongo RGB", "amoled_chroma", "amoled_rim", 95, "neon_wave", true, "bongo_cat", "cyan", "creamy_linear", "crisp"),
        new PresetEntry("mochi_bunny", "Mochi Bunny Pastel", "Bunny", "blush_pastel", "pastel_pill", 98, "heart_pop", false, "mochi_bunny", "sakura", "bubble_wrap", "bouncy"),
        new PresetEntry("capybara_chill", "Capybara Chill (Yuzu)", "Capybara", "cozy_cafe", "pastel_pill", 96, "paw_stamp", false, "capybara", "gold", "woodblock", "soft"),
        new PresetEntry("bengal_cub", "Bengal Cub (Tiger Buddy)", "Bengal", "fireflies", "glass_dark", 48, "paw_print", true, "bengal_cub", "amber", "kalimba", "plip"),
        new PresetEntry("tok_spacebar", "Tok Companion (Spacebar)", "Tok", "lofi", "glass_dark", 48, "sound_rings", true, "tok_spacebar", "cyan", "kalimba", "bouncy"),
        new PresetEntry("tok_night", "Tok Night (Starlight)", "Tok Night", "saturn", "glass_dark", 48, "neon_wave", true, "tok_spacebar", "violet", "lofi_chords", "bouncy"),
        new PresetEntry("shiba_tactile", "Shiba Tactile (Pup Buddy)", "Shiba", "walnut", "matte_3d_dark", 92, "paw_print", false, "shiba_pup", "amber", "thock", "bouncy"),
        new PresetEntry("android_glass", "Android Bot (Glass Buddy)", "Droid", "aurora", "liquid_lens", 48, "prism_ring", true, "android_bot", "emerald", "click", "crisp"),
        new PresetEntry("aurora_borealis", "Aurora Borealis", "Aurora", "aurora", "liquid_lens", 46, "prism_ring", true, "none", "emerald", "kalimba", "soft"),
        new PresetEntry("matrix_rain", "Matrix Rain", "Matrix", "matrix", "glass_dark", 52, "matrix_glyph", true, "none", "emerald", "click", "crisp"),
        new PresetEntry("cyber_tokyo", "Tokyo Cyber Rain", "Cyber", "cyber_rain", "liquid_lens", 48, "neon_wave", true, "none", "sakura", "bitpop", "crisp"),
        new PresetEntry("deep_jellyfish", "Bioluminescent Jellyfish", "Jellyfish", "jellyfish", "liquid_lens", 46, "water_ripple", true, "none", "cyan", "pebble", "plip"),
        new PresetEntry("nothing_matrix", "Nothing Dot Matrix", "Dot", "nothing_dot", "matte_3d_dark", 92, "pixel_sparks", false, "none", "vermilion", "click", "crisp"),
        new PresetEntry("porcelain_chime", "Porcelain Ceramic", "Porcelain", "porcelain", "retro_bevel", 94, "water_ripple", false, "none", "teal", "porcelain", "soft"),
        new PresetEntry("titanium_machined", "Titanium Machined", "Titanium", "titanium", "brushed_metal", 92, "hud_lock", false, "none", "cyan", "click", "crisp"),
        new PresetEntry("vintage_typewriter", "Vintage Typewriter", "Typewriter", "walnut", "brushed_metal", 94, "sound_rings", false, "none", "amber", "typewriter", "crisp"),
        new PresetEntry("cyborg_industrial", "Cyborg Industrial", "Cyborg", "circuit", "brushed_metal", 92, "hud_lock", true, "none", "vermilion", "thock", "thock"),
        new PresetEntry("obsidian_magma", "Obsidian Magma", "Magma", "magma", "matte_3d_dark", 90, "ember_sparks", true, "none", "vermilion", "thock", "thock"),
        new PresetEntry("winter_snowfall", "Winter Snowfall", "Snow", "snowfall", "liquid_lens", 48, "frost_crystal", true, "none", "cyan", "porcelain", "soft"),
        new PresetEntry("solar_dune", "Solar Dune Sunset", "Dune", "dune", "glass_dark", 48, "ember_sparks", true, "none", "amber", "marimba", "soft"),
        new PresetEntry("retro_win98", "Retro Desktop 98", "Win98", "win98", "retro_bevel", 96, "pixel_sparks", false, "none", "cyan", "click", "crisp"),
        new PresetEntry("matcha_cream", "Matcha Cream", "Matcha", "matcha_paper", "matte_3d_light", 94, "sakura_burst", false, "none", "emerald", "marimba", "soft"),
        new PresetEntry("sakura_daylight", "Sakura Daylight", "Sakura Lt", "sakura_day", "glass_light", 70, "sakura_burst", true, "none", "sakura", "porcelain", "soft"),
        new PresetEntry("sakura_glass", "Sakura Breeze", "Sakura", "sakura", "glass_dark", 48, "sakura_burst", true, "none", "sakura", "kalimba", "soft"),
        new PresetEntry("spectrum_dance", "Spectrum Bars", "Spectrum", "spectrum", "glass_dark", 48, "neon_wave", true, "none", "violet", "lofi_chords", "crisp"),
        new PresetEntry("firefly_dusk", "Firefly Dusk", "Fireflies", "fireflies", "glass_dark", 48, "sound_rings", true, "none", "emerald", "lofi_chords", "soft"),
        new PresetEntry("monsoon_storm", "Monsoon Storm", "Monsoon", "monsoon", "glass_dark", 48, "water_ripple", true, "none", "cyan", "raindrop", "plip"),
        new PresetEntry("sky_lanterns", "Sky Lanterns", "Lanterns", "lanterns", "glass_dark", 48, "ember_sparks", true, "none", "amber", "kalimba", "soft"),
        new PresetEntry("saturn_cosmos", "Saturn Cosmos", "Saturn", "saturn", "glass_dark", 48, "neon_wave", true, "none", "violet", "lofi_chords", "plip"),
        new PresetEntry("night_skyline", "Night Skyline", "Skyline", "skyline", "glass_dark", 50, "lumen_glow", true, "none", "amber", "lofi_chords", "soft"),
        new PresetEntry("neon_drive", "Neon Drive (Synthwave)", "Neon", "neon_drive", "glass_dark", 48, "neon_wave", true, "none", "sakura", "bitpop", "crisp"),
        new PresetEntry("lumen_rgb", "Lumen RGB", "Lumen", "lumen", "glass_dark", 50, "lumen_glow", true, "none", "auto", "click", "crisp"),
        new PresetEntry("bitpop_arcade", "Bitpop Arcade", "Bitpop", "bitpop", "glass_dark", 54, "pixel_sparks", true, "none", "cyan", "bitpop", "bouncy"),
        new PresetEntry("hifi_amp", "Hi-Fi Vintage Amp", "Hi-Fi", "hifi", "matte_3d_dark", 90, "sound_rings", false, "none", "amber", "thock", "thock"),
        new PresetEntry("lofi_room", "Lo-Fi Room", "Lo-Fi", "lofi", "glass_dark", 50, "sound_rings", true, "none", "amber", "lofi_chords", "soft"),
        new PresetEntry("kalimba_wood", "Kalimba Acoustic", "Kalimba", "kalimba", "glass_dark", 52, "sound_rings", true, "none", "amber", "kalimba", "plip"),
        new PresetEntry("vector_hud", "Vector HUD", "HUD", "vector_hud", "glass_dark", 48, "hud_lock", true, "none", "emerald", "click", "crisp"),
        new PresetEntry("gelato_jelly", "Gelato & Jelly", "Jelly", "jelly", "glass_light", 70, "jelly_wobble", true, "none", "sakura", "woodblock", "bouncy"),
        new PresetEntry("amoled_chroma", "AMOLED Edge Chroma (RGB Studio)", "Chroma", "amoled_chroma", "amoled_rim", 96, "neon_lightning", true, "none", "cyan", "creamy_linear", "crisp"),
        new PresetEntry("pitch_black_oled", "Pitch Black OLED (Minimal)", "OLED", "amoled_chroma", "amoled_rim", 98, "lumen_glow", false, "none", "crimson", "thock", "thock"),
        new PresetEntry("quantum_void", "Quantum Black Hole", "Quantum", "quantum_void", "liquid_lens", 46, "supernova", true, "none", "mauve", "ice_clink", "plip"),
        new PresetEntry("catppuccin_mocha", "Catppuccin Mocha", "Mocha", "catppuccin_mocha", "matte_3d_dark", 92, "prism_ring", true, "none", "mauve", "creamy_linear", "thock"),
        new PresetEntry("catppuccin_latte", "Catppuccin Latte", "Latte", "catppuccin_latte", "pastel_pill", 96, "heart_pop", false, "none", "mauve", "porcelain", "soft"),
        new PresetEntry("tokyo_night", "Tokyo Night", "Tokyo", "tokyo_night", "glass_dark", 48, "neon_lightning", true, "none", "cyan", "creamy_linear", "crisp"),
        new PresetEntry("dracula_velvet", "Dracula Velvet", "Dracula", "dracula_glow", "matte_3d_dark", 92, "supernova", true, "none", "mauve", "thock", "crisp"),
        new PresetEntry("nord_frost", "Nordic Frost", "Nord", "nord_frost", "glass_dark", 50, "frost_crystal", true, "none", "cyan", "ice_clink", "soft"),
        new PresetEntry("gruvbox_retro", "Gruvbox Retro", "Gruvbox", "gruvbox_warm", "matte_3d_dark", 94, "ember_sparks", false, "none", "gold", "typewriter", "thock"),
        new PresetEntry("rose_pine_moon", "Rosé Pine Moon", "Rosé Pine", "rose_pine", "glass_dark", 48, "sakura_burst", true, "none", "rose", "kalimba", "soft"),
        new PresetEntry("bubble_wrap_pop", "Bubble Wrap Fidget (ASMR)", "Bubbles", "jelly", "pastel_pill", 96, "bubble_wrap", false, "none", "sakura", "bubble_wrap", "bouncy"),
        new PresetEntry("ice_glass_asmr", "Chilled Ice Glass (ASMR)", "Ice", "snowfall", "liquid_lens", 44, "frost_crystal", true, "none", "cyan", "ice_clink", "plip"),
        new PresetEntry("matte_3d_dark", "Matte 3D Mechanical (Dark)", "Matte", "none", "matte_3d_dark", 96, "none", false, "none", "vermilion", "thock", "thock"),
        new PresetEntry("matte_3d_light", "Matte 3D Mechanical (Light)", "Matte Lt", "none", "matte_3d_light", 96, "none", false, "none", "vermilion", "click", "crisp"),
    };

    private static final String[] SCENE_VALUES = {
        "none", "koi", "sakura", "fireflies", "monsoon", "lanterns", "saturn", "skyline",
        "liquid_glass", "spectrum", "neon_drive", "lumen", "bitpop", "hifi", "lofi", "kalimba", "vector_hud", "jelly",
        "aurora", "matrix", "cyber_rain", "jellyfish", "nothing_dot", "magma", "snowfall", "dune", "walnut",
        "titanium", "circuit", "porcelain", "sakura_day", "matcha_paper", "win98",
        "sage_pastel", "blush_pastel", "catppuccin_mocha", "catppuccin_latte",
        "tokyo_night", "dracula_glow", "nord_frost", "gruvbox_warm",
        "rose_pine", "amoled_chroma", "quantum_void", "cozy_cafe"
    };
    private static final String[] SCENE_LABELS = {
        "None (Clean)", "Koi Pond", "Sakura Night", "Fireflies", "Monsoon Storm", "Sky Lanterns", "Saturn Cosmos", "Night Skyline",
        "Liquid Glass", "Spectrum Bars", "Neon Drive", "Lumen RGB", "Bitpop Arcade", "Hi-Fi Vintage Amp", "Lo-Fi Room", "Kalimba Wood", "Vector HUD", "Gelato & Jelly",
        "Aurora Borealis", "Matrix Rain", "Tokyo Cyber Rain", "Bioluminescent Jellyfish", "Nothing Dot Matrix", "Obsidian Magma", "Winter Snowfall", "Solar Dune", "Walnut Wood",
        "Titanium Machined", "Circuit Board", "Porcelain Ceramic", "Sakura Daylight", "Matcha Paper", "Retro Desktop 98",
        "Sage Pastel", "Blush Milk", "Catppuccin Mocha", "Catppuccin Latte",
        "Tokyo Night", "Dracula Velvet", "Nordic Frost", "Gruvbox Retro",
        "Rosé Pine", "AMOLED Edge RGB", "Quantum Black Hole", "Cozy Cat Café"
    };
    private static final String[] SURFACE_VALUES = {"stock", "borderless", "glass_dark", "glass_light", "liquid_lens", "matte_3d_dark", "matte_3d_light", "brushed_metal", "retro_bevel", "pastel_pill", "amoled_rim"};
    private static final String[] SURFACE_LABELS = {"Follow Gboard", "Borderless (No Keycaps)", "Smoked Glass (Dark)", "Frosted Glass (Light)", "Liquid Glass Lens", "Matte 3D Mechanical (Dark)", "Matte 3D Mechanical (Light)", "Brushed Titanium Metal", "Retro 3D Bevel", "Soft White Pill", "AMOLED Neon Rim"};
    private static final String[] TAP_VALUES = {"none", "water_ripple", "paw_print", "paw_fall", "sakura_burst", "pixel_sparks", "neon_wave", "lumen_glow", "hud_lock", "sound_rings", "jelly_wobble", "ember_sparks", "frost_crystal", "matrix_glyph", "prism_ring", "paw_stamp", "neon_lightning", "supernova", "heart_pop", "bubble_wrap"};
    private static final String[] TAP_LABELS = {"None", "Water Ripples", "Paw Prints", "Falling Cat Paws", "Sakura Burst", "Pixel Sparks", "Neon Wave", "Lumen Rainbow Glow", "HUD Lock Reticle", "Sound Rings", "Jelly Wobble", "Ember Sparks", "Frost Crystal", "Matrix Glyph", "Prism Ring", "Ink Paw Stamps (Video)", "Cyber Lightning", "Cosmic Supernova", "Heart Pop", "Bubble Wrap Pop"};
    private static final String[] BUDDY_VALUES = {"none", "neko_cat", "stretch_cat", "bengal_cub", "tok_spacebar", "shiba_pup", "android_bot", "calico_cat", "bongo_cat", "mochi_bunny", "capybara"};
    private static final String[] BUDDY_LABELS = {"None", "Neko Cat (Top-Right)", "Stretch Cat (Long-Arm Neko)", "Bengal Tiger Cub (Top-Right)", "Tok Companion (Spacebar)", "Shiba Pup (Top-Right)", "Android Bot (Top-Right)", "Calico Stretch Cat (Top-Right)", "Bongo Cat (Top-Right)", "Mochi Bunny (Top-Right)", "Capybara Chill (Top-Right)"};
    private static final String[] ACCENT_VALUES = {"auto", "theme", "vermilion", "rose", "teal", "sakura", "amber", "cyan", "violet", "emerald", "sage", "mauve", "crimson", "gold"};
    private static final String[] ACCENT_LABELS = {"Auto (Scene / Keyboard Theme)", "Match Keyboard Theme", "Vermilion Orange", "Berry Rose", "Pond Teal", "Sakura Pink", "Warm Amber", "Neon Cyan", "Cosmos Violet", "Firefly Emerald", "Sage Moss", "Catppuccin Mauve", "AMOLED Crimson", "Gruvbox Gold"};
    private static final String[] FIXED_ACCENT_VALUES = {"vermilion", "rose", "teal", "sakura", "amber", "cyan", "violet", "emerald", "sage", "mauve", "crimson", "gold"};
    private static final String[] SOUND_VALUES = {"stock", "pebble", "bubble_pop", "thock", "click", "lofi_chords", "kalimba", "bitpop", "raindrop", "woodblock", "porcelain", "typewriter", "marimba", "creamy_linear", "bubble_wrap", "ice_clink", "cat_meow", "silent"};
    private static final String[] SOUND_LABELS = {"Follow Gboard", "Pebble (Water Drop)", "Bubble Pop (Cat Tap)", "Mechanical Thock", "Crisp Click", "Lo-Fi Chords", "Kalimba", "Bitpop 8-Bit", "Raindrop", "Woodblock", "Porcelain Chime", "Vintage Typewriter", "Marimba Chords", "Creamy Linear (ASMR)", "Bubble Wrap Pop", "Ice Glass Clink", "Soft Cat Purr / Meow", "Silent"};
    private static final String[] HAPTIC_VALUES = {"stock", "plip", "thock", "crisp", "bouncy", "soft", "off"};
    private static final String[] HAPTIC_LABELS = {"Follow Gboard", "Plip (Water)", "Deep Thock", "Crisp Mechanical", "Bouncy", "Soft Whisper", "Off"};
    private static final String[] PERF_VALUES = {"auto_60", "battery_30", "reduced_static"};
    private static final String[] PERF_LABELS = {"Auto 60 fps", "Battery Saver (30 fps)", "Static (Reduced Motion)"};

    private final Context textContext;

    public GboardLiveThemesSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_live_themes_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_live_themes_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.SPARKLE; }
    @Override public String getEntryTone() { return "cyan"; }
    @Override public boolean showRootEntryToggle() { return true; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isLiveThemesFeatureAvailable(); }

    @Override public Boolean isEntryActive(Context context) {
        return context == null ? null : GboardRamblerKeyboardPrefs.readLiveThemesEnabled(context);
    }

    @Override public String getEntryBadge(Context context) {
        if (context == null || !GboardRamblerKeyboardPrefs.readLiveThemesEnabled(context)) return null;
        String presetId = GboardRamblerKeyboardPrefs.readLiveThemePreset(context);
        PresetEntry p = findPreset(presetId);
        return p != null ? p.badge : "Custom";
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        boolean enabled = GboardRamblerKeyboardPrefs.readLiveThemesEnabled(ctx);
        String presetId = GboardRamblerKeyboardPrefs.readLiveThemePreset(ctx);
        String scene = GboardRamblerKeyboardPrefs.readLiveThemeScene(ctx);
        String surface = GboardRamblerKeyboardPrefs.readLiveThemeSurface(ctx);
        int keyOpacity = GboardRamblerKeyboardPrefs.readLiveThemeKeyOpacity(ctx);
        String tapEffect = GboardRamblerKeyboardPrefs.readLiveThemeTapEffect(ctx);
        boolean swipeTrail = GboardRamblerKeyboardPrefs.readLiveThemeSwipeTrail(ctx);
        String buddy = GboardRamblerKeyboardPrefs.readLiveThemeBuddy(ctx);
        String accent = GboardRamblerKeyboardPrefs.readLiveThemeAccent(ctx);
        String soundPack = GboardRamblerKeyboardPrefs.readLiveThemeSoundPack(ctx);
        int soundVol = GboardRamblerKeyboardPrefs.readLiveThemeSoundVolume(ctx);
        String hapticProfile = GboardRamblerKeyboardPrefs.readLiveThemeHapticProfile(ctx);
        int hapticStrength = GboardRamblerKeyboardPrefs.readLiveThemeHapticStrength(ctx);
        String perfMode = GboardRamblerKeyboardPrefs.readLiveThemePerfMode(ctx);

        String[] presetLabels = new String[PRESETS.length];
        String[] presetValues = new String[PRESETS.length];
        for (int i = 0; i < PRESETS.length; i++) {
            presetLabels[i] = PRESETS[i].label;
            presetValues[i] = PRESETS[i].id;
        }
        PresetEntry curPreset = findPreset(presetId);
        String curPresetLabel = curPreset != null ? curPreset.label : "Custom";

        GboardPatchesSettingsContract.Section previewSection = new GboardPatchesSettingsContract.Section(
                t(R.string.gboard_patches_live_themes_section_preview),
                Collections.singletonList(new GboardPatchesSettingsContract.CustomViewRow(this::buildPreviewView)));

        GboardPatchesSettingsContract.Section presetSection = new GboardPatchesSettingsContract.Section(
                t(R.string.gboard_patches_live_themes_section_presets),
                Arrays.asList(
                        GboardKeyboardFeatureSupport.toggle(textContext, host,
                                R.string.gboard_patches_live_themes_enabled_title,
                                R.string.gboard_patches_live_themes_enabled_summary,
                                true, enabled, value -> {
                                    GboardRamblerKeyboardPrefs.writeLiveThemesEnabled(ctx, value);
                                    GboardPatchesSettingsContract.showMessage(host, t(value
                                            ? R.string.gboard_patches_live_themes_toast_on
                                            : R.string.gboard_patches_live_themes_toast_off));
                                }).setMasterToggle(true),
                        new GboardPatchesSettingsContract.SelectorRow(
                                t(R.string.gboard_patches_live_themes_preset_title),
                                t(R.string.gboard_patches_live_themes_preset_summary),
                                curPresetLabel, true,
                                () -> GboardKeyboardFeatureSupport.showChoice(host,
                                        t(R.string.gboard_patches_live_themes_preset_title),
                                        presetLabels, presetValues, presetId, selected -> {
                                            PresetEntry chosen = findPreset(selected);
                                            if (chosen != null) {
                                                GboardRamblerKeyboardPrefs.applyLiveThemePresetValues(ctx,
                                                        chosen.id, chosen.scene, chosen.surface, chosen.opacity,
                                                        chosen.tapEffect, chosen.trail, chosen.buddy,
                                                        chosen.accent, chosen.soundPack, chosen.hapticProfile, true);
                                            }
                                        })),
                        new GboardPatchesSettingsContract.ActionRow(
                                t(R.string.gboard_patches_live_themes_surprise_title),
                                t(R.string.gboard_patches_live_themes_surprise_summary),
                                true, () -> {
                                    applySurprise(ctx);
                                    GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_live_themes_toast_surprise));
                                    GboardPatchesSettingsContract.refresh(host);
                                })));

        GboardPatchesSettingsContract.Section customizeSection = new GboardPatchesSettingsContract.Section(
                t(R.string.gboard_patches_live_themes_section_customize),
                Arrays.asList(
                        selector(host, R.string.gboard_patches_live_themes_scene_title,
                                R.string.gboard_patches_live_themes_scene_summary,
                                SCENE_LABELS, SCENE_VALUES, scene, enabled,
                                v -> GboardRamblerKeyboardPrefs.writeLiveThemeScene(ctx, v)),
                        selector(host, R.string.gboard_patches_live_themes_surface_title,
                                R.string.gboard_patches_live_themes_surface_summary,
                                SURFACE_LABELS, SURFACE_VALUES, surface, enabled,
                                v -> GboardRamblerKeyboardPrefs.writeLiveThemeSurface(ctx, v)),
                        new GboardPatchesSettingsContract.SliderRow(
                                t(R.string.gboard_patches_live_themes_opacity_title),
                                t(R.string.gboard_patches_live_themes_opacity_summary),
                                15, 100, 5, keyOpacity, enabled, v -> v + "%",
                                v -> { GboardRamblerKeyboardPrefs.writeLiveThemeKeyOpacity(ctx, v); GboardPatchesSettingsContract.refresh(host); }),
                        selector(host, R.string.gboard_patches_live_themes_tap_effect_title,
                                R.string.gboard_patches_live_themes_tap_effect_summary,
                                TAP_LABELS, TAP_VALUES, tapEffect, enabled,
                                v -> GboardRamblerKeyboardPrefs.writeLiveThemeTapEffect(ctx, v)),
                        GboardKeyboardFeatureSupport.toggle(textContext, host,
                                R.string.gboard_patches_live_themes_swipe_trail_title,
                                R.string.gboard_patches_live_themes_swipe_trail_summary,
                                enabled, swipeTrail,
                                v -> GboardRamblerKeyboardPrefs.writeLiveThemeSwipeTrail(ctx, v)),
                        selector(host, R.string.gboard_patches_live_themes_buddy_title,
                                R.string.gboard_patches_live_themes_buddy_summary,
                                BUDDY_LABELS, BUDDY_VALUES, buddy, enabled,
                                v -> GboardRamblerKeyboardPrefs.writeLiveThemeBuddy(ctx, v)),
                        selector(host, R.string.gboard_patches_live_themes_accent_title,
                                R.string.gboard_patches_live_themes_accent_summary,
                                ACCENT_LABELS, ACCENT_VALUES, accent, enabled,
                                v -> GboardRamblerKeyboardPrefs.writeLiveThemeAccent(ctx, v))));

        GboardPatchesSettingsContract.Section feedbackSection = new GboardPatchesSettingsContract.Section(
                t(R.string.gboard_patches_live_themes_section_feedback),
                Arrays.asList(
                        selector(host, R.string.gboard_patches_live_themes_sound_pack_title,
                                R.string.gboard_patches_live_themes_sound_pack_summary,
                                SOUND_LABELS, SOUND_VALUES, soundPack, enabled,
                                v -> GboardRamblerKeyboardPrefs.writeLiveThemeSoundPack(ctx, v)),
                        new GboardPatchesSettingsContract.SliderRow(
                                t(R.string.gboard_patches_live_themes_sound_volume_title),
                                t(R.string.gboard_patches_live_themes_sound_volume_summary),
                                10, 100, 10, soundVol, enabled, v -> v + "%",
                                v -> { GboardRamblerKeyboardPrefs.writeLiveThemeSoundVolume(ctx, v); GboardPatchesSettingsContract.refresh(host); }),
                        selector(host, R.string.gboard_patches_live_themes_haptics_title,
                                R.string.gboard_patches_live_themes_haptics_summary,
                                HAPTIC_LABELS, HAPTIC_VALUES, hapticProfile, enabled,
                                v -> GboardRamblerKeyboardPrefs.writeLiveThemeHapticProfile(ctx, v)),
                        new GboardPatchesSettingsContract.SliderRow(
                                t(R.string.gboard_patches_live_themes_haptics_strength_title),
                                t(R.string.gboard_patches_live_themes_haptics_strength_summary),
                                10, 100, 10, hapticStrength, enabled, v -> v + "%",
                                v -> { GboardRamblerKeyboardPrefs.writeLiveThemeHapticStrength(ctx, v); GboardPatchesSettingsContract.refresh(host); }),
                        selector(host, R.string.gboard_patches_live_themes_perf_title,
                                R.string.gboard_patches_live_themes_perf_summary,
                                PERF_LABELS, PERF_VALUES, perfMode, enabled,
                                v -> GboardRamblerKeyboardPrefs.writeLiveThemePerfMode(ctx, v)),
                        new GboardPatchesSettingsContract.ActionRow(
                                t(R.string.gboard_patches_live_themes_reset_title),
                                t(R.string.gboard_patches_live_themes_reset_summary),
                                true, () -> {
                                    GboardRamblerKeyboardPrefs.resetLiveThemes(ctx);
                                    GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_live_themes_toast_reset));
                                    GboardPatchesSettingsContract.refresh(host);
                                })));

        return GboardKeyboardFeatureSupport.screen(textContext,
                R.string.gboard_patches_live_themes_title,
                R.string.gboard_patches_live_themes_summary,
                Collections.emptyList(),
                Arrays.asList(previewSection, presetSection, customizeSection, feedbackSection));
    }

    private View buildPreviewView(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        Class<?> cls = GboardReflect.classOrNull(PREVIEW_VIEW_CLASS);
        if (cls != null) {
            try {
                View preview = (View) cls.getConstructor(Context.class).newInstance(ctx);
                int pad = Math.round(12f * ctx.getResources().getDisplayMetrics().density);
                LinearLayout wrap = new LinearLayout(ctx);
                wrap.setOrientation(LinearLayout.VERTICAL);
                wrap.setPadding(pad, pad / 2, pad, pad / 2);
                wrap.addView(preview, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        Math.round(214f * ctx.getResources().getDisplayMetrics().density)));
                return wrap;
            } catch (Throwable ignored) {}
        }
        TextView fallback = new TextView(ctx);
        fallback.setText(t(R.string.gboard_patches_live_themes_preview_fallback));
        fallback.setGravity(Gravity.CENTER);
        fallback.setTextColor(Color.WHITE);
        int pad = Math.round(18f * ctx.getResources().getDisplayMetrics().density);
        fallback.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(16f * ctx.getResources().getDisplayMetrics().density);
        bg.setColor(Color.rgb(0x0E, 0x2F, 0x36));
        fallback.setBackground(bg);
        return fallback;
    }

    private GboardPatchesSettingsContract.SelectorRow selector(GboardPatchesSettingsContract.FeatureHost host,
            int titleRes, int summaryRes, String[] labels, String[] values, String current, boolean enabled,
            java.util.function.Consumer<String> onSelected) {
        String title = t(titleRes);
        return new GboardPatchesSettingsContract.SelectorRow(title, t(summaryRes),
                labelFor(values, labels, current), enabled,
                () -> GboardKeyboardFeatureSupport.showChoice(host, title, labels, values, current, onSelected));
    }

    static boolean isLightScene(String scene) {
        return "jelly".equals(scene) || "porcelain".equals(scene)
                || "sakura_day".equals(scene) || "matcha_paper".equals(scene)
                || "sage_pastel".equals(scene) || "blush_pastel".equals(scene)
                || "catppuccin_latte".equals(scene) || "cozy_cafe".equals(scene);
    }

    private static void applySurprise(Context ctx) {
        Random rng = new Random(System.nanoTime());
        String scene = SCENE_VALUES[1 + rng.nextInt(SCENE_VALUES.length - 1)];
        String surface;
        int opacity;
        String accent;
        String sound;
        if ("win98".equals(scene)) {
            surface = "retro_bevel"; opacity = 96; accent = "cyan"; sound = "click";
        } else if (isLightScene(scene)) {
            String[] lightSurfaces = {"glass_light", "matte_3d_light", "retro_bevel", "pastel_pill"};
            String[] lightAccents = {"sakura", "rose", "sage", "mauve", "teal", "emerald", "amber", "gold"};
            String[] lightSounds = {"porcelain", "bubble_pop", "creamy_linear", "bubble_wrap", "cat_meow", "kalimba", "marimba", "woodblock", "pebble", "click"};
            surface = lightSurfaces[rng.nextInt(lightSurfaces.length)];
            opacity = "glass_light".equals(surface) ? (66 + rng.nextInt(11)) : (92 + rng.nextInt(5));
            accent = lightAccents[rng.nextInt(lightAccents.length)];
            sound = lightSounds[rng.nextInt(lightSounds.length)];
        } else {
            String[] darkSurfaces = {"glass_dark", "liquid_lens", "matte_3d_dark", "brushed_metal", "amoled_rim"};
            String[] darkSounds = {"pebble", "bubble_pop", "creamy_linear", "bubble_wrap", "ice_clink", "cat_meow", "thock", "click", "lofi_chords", "kalimba", "bitpop", "raindrop", "woodblock", "typewriter", "marimba"};
            surface = darkSurfaces[rng.nextInt(darkSurfaces.length)];
            opacity = ("glass_dark".equals(surface) || "liquid_lens".equals(surface))
                    ? (46 + rng.nextInt(11)) : (88 + rng.nextInt(8));
            accent = rng.nextInt(2) == 0 ? "auto" : FIXED_ACCENT_VALUES[rng.nextInt(FIXED_ACCENT_VALUES.length)];
            sound = darkSounds[rng.nextInt(darkSounds.length)];
        }
        String tap = TAP_VALUES[1 + rng.nextInt(TAP_VALUES.length - 1)];
        boolean trail = rng.nextInt(4) != 0;
        String buddy = rng.nextInt(2) == 0 ? "none" : BUDDY_VALUES[1 + rng.nextInt(BUDDY_VALUES.length - 1)];
        String haptic = HAPTIC_VALUES[1 + rng.nextInt(HAPTIC_VALUES.length - 2)];
        GboardRamblerKeyboardPrefs.applyLiveThemePresetValues(
                ctx, "custom", scene, surface, opacity, tap, trail, buddy, accent, sound, haptic, true);
    }

    private static PresetEntry findPreset(String id) {
        if (id == null) return null;
        for (PresetEntry p : PRESETS) {
            if (p.id.equals(id)) return p;
        }
        return null;
    }

    private static String labelFor(String[] values, String[] labels, String current) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(current)) return labels[i];
        }
        return labels.length > 0 ? labels[0] : "";
    }

    private String t(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
