package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Standalone Direct-Boot-safe settings store for Rambler's waveform animations, colors, and tuning. */
public final class RamblerWaveformSettings {
    private static final String TAG = "RamblerWaveform";
    public static final String PREF_FILE = "rambler_waveform_prefs";
    public static final String PREF_KEY_LISTENING_STYLE = "listening_style", PREF_KEY_PROCESSING_STYLE = "processing_style",
            PREF_KEY_LISTENING_COLOR = "listening_color", PREF_KEY_LISTENING_COLOR_SELECTION = "listening_color_selection", PREF_KEY_LISTENING_CUSTOM_COLOR = "listening_custom_color",
            PREF_KEY_PROCESSING_COLOR = "processing_color", PREF_KEY_PROCESSING_COLOR_SELECTION = "processing_color_selection", PREF_KEY_PROCESSING_CUSTOM_COLOR = "processing_custom_color",
            PREF_KEY_GLOW_LOOK = "glow_look", PREF_KEY_DOT_SPACING_DP = "dot_spacing_dp", PREF_KEY_GLOW_INTENSITY = "glow_intensity", PREF_KEY_VOICE_RESPONSE = "voice_response", PREF_KEY_FULL_BAR_GLOW = "full_bar_glow",
            PREF_KEY_ORB_FOLLOWS_WAVEFORM = "orb_border_follows_waveform", PREF_KEY_ORB_LISTENING_STYLE = "orb_listening_style", PREF_KEY_ORB_PROCESSING_STYLE = "orb_processing_style",
            PREF_KEY_ORB_LISTENING_COLOR = "orb_listening_color", PREF_KEY_ORB_LISTENING_COLOR_SELECTION = "orb_listening_color_selection", PREF_KEY_ORB_LISTENING_CUSTOM_COLOR = "orb_listening_custom_color",
            PREF_KEY_ORB_PROCESSING_COLOR = "orb_processing_color", PREF_KEY_ORB_PROCESSING_COLOR_SELECTION = "orb_processing_color_selection", PREF_KEY_ORB_PROCESSING_CUSTOM_COLOR = "orb_processing_custom_color";

    public static final String LISTENING_HEX_DOT_SCOPE = "hex_dot_scope", LISTENING_HEX_ANDROID_WAVE = "hex_android_wave",
            LISTENING_LIQUID_RIBBON = "liquid_ribbon", LISTENING_SPECTRUM_BARS = "spectrum_bars", LISTENING_AURORA_WAVE = "aurora_wave",
            LISTENING_VOICE_FILAMENT = "voice_filament", LISTENING_PARTICLE_STREAM = "particle_stream",
            LISTENING_PERPLEXITY_SONAR = "perplexity_sonar", LISTENING_CLAUDE_SPARK = "claude_spark",
            LISTENING_GEMINI_STARLIGHT = "gemini_starlight", LISTENING_SIRI_AURA = "siri_aura", LISTENING_LIQUID_GLASS = "liquid_glass",
            LISTENING_MATRIX_WAVE = "matrix_wave", LISTENING_MATRIX_CORNER = "matrix_corner", LISTENING_MATRIX_FRAME = "matrix_frame",
            LISTENING_MATRIX_DIAMOND = "matrix_diamond", LISTENING_MATRIX_SPARKLE = "matrix_sparkle",
            LISTENING_PLASMA_FILAMENT = "plasma_filament", LISTENING_PLASMA_RIPPLES = "plasma_ripples", LISTENING_PLASMA_HALO = "plasma_halo",
            LISTENING_PLASMA_VORTEX = "plasma_vortex", LISTENING_PLASMA_FLARE = "plasma_flare",
            LISTENING_SPHERE_FIBONACCI = "sphere_fibonacci", LISTENING_SPHERE_MORPH = "sphere_morph", LISTENING_SPHERE_MERIDIAN = "sphere_meridian",
            LISTENING_SPHERE_SWARM = "sphere_swarm", LISTENING_SPHERE_GYRO = "sphere_gyro",
            LISTENING_STOCK = "stock", LISTENING_STOCK_GRADIENT = "stock_gradient", DEFAULT_LISTENING_STYLE = LISTENING_HEX_DOT_SCOPE;

    public static final String PROCESSING_FLOW = "flow", PROCESSING_PULSE = "pulse", PROCESSING_SWEEP = "sweep",
            PROCESSING_COMET_ORBIT = "comet_orbit", PROCESSING_THINKING_WAVE = "thinking_wave", PROCESSING_HARMONIC_RIPPLE = "harmonic_ripple",
            PROCESSING_PRISM_SHIMMER = "prism_shimmer", DEFAULT_PROCESSING_STYLE = PROCESSING_FLOW,
            PROCESSING_PERPLEXITY_SONAR = LISTENING_PERPLEXITY_SONAR, PROCESSING_CLAUDE_SPARK = LISTENING_CLAUDE_SPARK,
            PROCESSING_GEMINI_STARLIGHT = LISTENING_GEMINI_STARLIGHT, PROCESSING_SIRI_AURA = LISTENING_SIRI_AURA, PROCESSING_LIQUID_GLASS = LISTENING_LIQUID_GLASS,
            PROCESSING_MATRIX_WAVE = LISTENING_MATRIX_WAVE, PROCESSING_MATRIX_CORNER = LISTENING_MATRIX_CORNER, PROCESSING_MATRIX_FRAME = LISTENING_MATRIX_FRAME,
            PROCESSING_MATRIX_DIAMOND = LISTENING_MATRIX_DIAMOND, PROCESSING_MATRIX_SPARKLE = LISTENING_MATRIX_SPARKLE,
            PROCESSING_PLASMA_FILAMENT = LISTENING_PLASMA_FILAMENT, PROCESSING_PLASMA_RIPPLES = LISTENING_PLASMA_RIPPLES, PROCESSING_PLASMA_HALO = LISTENING_PLASMA_HALO,
            PROCESSING_PLASMA_VORTEX = LISTENING_PLASMA_VORTEX, PROCESSING_PLASMA_FLARE = LISTENING_PLASMA_FLARE,
            PROCESSING_SPHERE_FIBONACCI = LISTENING_SPHERE_FIBONACCI, PROCESSING_SPHERE_MORPH = LISTENING_SPHERE_MORPH, PROCESSING_SPHERE_MERIDIAN = LISTENING_SPHERE_MERIDIAN,
            PROCESSING_SPHERE_SWARM = LISTENING_SPHERE_SWARM, PROCESSING_SPHERE_GYRO = LISTENING_SPHERE_GYRO;

    /** Ordered 3x5 gallery of Full-Area Studio styles (Row 1 Matrix, Row 2 Plasma, Row 3 Spheres). */
    public static final String[] FULL_AREA_STUDIO_STYLES = {
            LISTENING_MATRIX_WAVE, LISTENING_MATRIX_CORNER, LISTENING_MATRIX_FRAME, LISTENING_MATRIX_DIAMOND, LISTENING_MATRIX_SPARKLE,
            LISTENING_PLASMA_FILAMENT, LISTENING_PLASMA_RIPPLES, LISTENING_PLASMA_HALO, LISTENING_PLASMA_VORTEX, LISTENING_PLASMA_FLARE,
            LISTENING_SPHERE_FIBONACCI, LISTENING_SPHERE_MORPH, LISTENING_SPHERE_MERIDIAN, LISTENING_SPHERE_SWARM, LISTENING_SPHERE_GYRO,
    };
    public static final boolean DEFAULT_ORB_FOLLOWS_WAVEFORM = true, DEFAULT_FULL_BAR_GLOW = true;
    public static final String DEFAULT_ORB_LISTENING_STYLE = LISTENING_HEX_DOT_SCOPE, DEFAULT_ORB_PROCESSING_STYLE = PROCESSING_COMET_ORBIT,
            GLOW_LOOK_STRIP = "strip", GLOW_LOOK_IOS_HALO = "ios_halo", DEFAULT_GLOW_LOOK = GLOW_LOOK_STRIP;
    public static final float MIN_DOT_SPACING_DP = 2.2f, MAX_DOT_SPACING_DP = 4.5f, DEFAULT_DOT_SPACING_DP = 3.5f,
            MIN_GLOW_INTENSITY = 0.0f, MAX_GLOW_INTENSITY = 2.5f, DEFAULT_GLOW_INTENSITY = 1.0f,
            MIN_VOICE_RESPONSE = 0.5f, MAX_VOICE_RESPONSE = 2.0f, DEFAULT_VOICE_RESPONSE = 1.0f;
    public static final String COLOR_HEX_DEFAULT = "HEX_DEFAULT", COLOR_THEME_AUTO = "AUTO", COLOR_BRAND_GEMINI = "BRAND_GEMINI",
            COLOR_BRAND_CLAUDE = "BRAND_CLAUDE", COLOR_BRAND_PERPLEXITY = "BRAND_PERPLEXITY", COLOR_BRAND_SIRI = "BRAND_SIRI", COLOR_SELECTION_CUSTOM = "CUSTOM",
            THEME_PACK_GEMINI = "gemini", THEME_PACK_CLAUDE = "claude", THEME_PACK_PERPLEXITY = "perplexity", THEME_PACK_SIRI = "siri", THEME_PACK_LIQUID_GLASS = "liquid_glass", THEME_PACK_HEX = "hex",
            PRESET_PEARL = "#DBD4C4", PRESET_AGENT_BLUE = "#7FA6E8", PRESET_CORAL = "#FF614F", PRESET_EMERALD = "#34D399",
            PRESET_VIOLET = "#A78BFA", PRESET_AMBER = "#FBBF24", PRESET_CYAN = "#22D3EE", PRESET_WHITE = "#FFFFFF",
            DEFAULT_CUSTOM_LISTENING_HEX = PRESET_PEARL, DEFAULT_CUSTOM_PROCESSING_HEX = PRESET_AGENT_BLUE;

    private static final String[][] BRAND_TABLE = {
            {THEME_PACK_GEMINI, LISTENING_GEMINI_STARLIGHT, COLOR_BRAND_GEMINI}, {THEME_PACK_CLAUDE, LISTENING_CLAUDE_SPARK, COLOR_BRAND_CLAUDE},
            {THEME_PACK_PERPLEXITY, LISTENING_PERPLEXITY_SONAR, COLOR_BRAND_PERPLEXITY}, {THEME_PACK_SIRI, LISTENING_SIRI_AURA, COLOR_BRAND_SIRI},
    };
    private static final Set<String> VALID_LISTENING_STYLES = new HashSet<>(Arrays.asList(FULL_AREA_STUDIO_STYLES));
    private static final Set<String> VALID_PROCESSING_STYLES = new HashSet<>(Arrays.asList(FULL_AREA_STUDIO_STYLES));
    static {
        for (String[] row : BRAND_TABLE) { VALID_LISTENING_STYLES.add(row[1]); VALID_PROCESSING_STYLES.add(row[1]); }
        VALID_LISTENING_STYLES.addAll(Arrays.asList(LISTENING_HEX_DOT_SCOPE, LISTENING_HEX_ANDROID_WAVE, LISTENING_LIQUID_RIBBON, LISTENING_SPECTRUM_BARS, LISTENING_AURORA_WAVE, LISTENING_VOICE_FILAMENT, LISTENING_PARTICLE_STREAM, LISTENING_LIQUID_GLASS, LISTENING_STOCK, LISTENING_STOCK_GRADIENT));
        VALID_PROCESSING_STYLES.addAll(Arrays.asList(PROCESSING_FLOW, PROCESSING_PULSE, PROCESSING_SWEEP, PROCESSING_COMET_ORBIT, PROCESSING_THINKING_WAVE, PROCESSING_HARMONIC_RIPPLE, PROCESSING_PRISM_SHIMMER, PROCESSING_LIQUID_GLASS));
    }
    private static final Set<String> PRESET_COLORS = new HashSet<>(Arrays.asList(PRESET_PEARL, PRESET_AGENT_BLUE, PRESET_CORAL, PRESET_EMERALD, PRESET_VIOLET, PRESET_AMBER, PRESET_CYAN, PRESET_WHITE));
    private static final SettingsSnapshot DEFAULT_SNAPSHOT = new SettingsSnapshot(DEFAULT_LISTENING_STYLE, DEFAULT_PROCESSING_STYLE, COLOR_HEX_DEFAULT, COLOR_HEX_DEFAULT),
            DEFAULT_ORB_CUSTOM_SNAPSHOT = new SettingsSnapshot(DEFAULT_ORB_LISTENING_STYLE, DEFAULT_ORB_PROCESSING_STYLE, COLOR_HEX_DEFAULT, COLOR_HEX_DEFAULT);
    private static final Object SNAPSHOT_CACHE_LOCK = new Object();
    private static volatile SharedPreferences cachedSnapshotPrefs, registeredListenerPrefs;
    private static volatile SettingsSnapshot cachedSnapshot, cachedOrbCustomSnapshot;
    private static volatile Boolean cachedOrbFollowsWaveform;
    private static final SharedPreferences.OnSharedPreferenceChangeListener CACHE_INVALIDATION_LISTENER = (p, k) -> invalidateCache();

    private interface EditorMutator { void apply(SharedPreferences.Editor editor); }
    private RamblerWaveformSettings() {}
    private static void invalidateCache() { cachedSnapshotPrefs = registeredListenerPrefs; cachedSnapshot = cachedOrbCustomSnapshot = null; cachedOrbFollowsWaveform = null; }

    public static final class SettingsSnapshot {
        private final String listeningStyle, processingStyle, listeningColorValue, processingColorValue, glowLook;
        private final float dotSpacingDp, glowIntensity, voiceResponse;
        private final boolean fullBarGlow;

        public SettingsSnapshot(String lStyle, String pStyle, String lCol, String pCol) { this(lStyle, pStyle, lCol, pCol, DEFAULT_GLOW_LOOK, DEFAULT_DOT_SPACING_DP, DEFAULT_GLOW_INTENSITY, DEFAULT_VOICE_RESPONSE, DEFAULT_FULL_BAR_GLOW); }
        public SettingsSnapshot(String lStyle, String pStyle, String lCol, String pCol, String glow, float sp, float gi, float vr) { this(lStyle, pStyle, lCol, pCol, glow, sp, gi, vr, DEFAULT_FULL_BAR_GLOW); }
        public SettingsSnapshot(String lStyle, String pStyle, String lCol, String pCol, String glow, float sp, float gi, float vr, boolean fullBarGlow) {
            this.listeningStyle = normalizeListeningStyle(lStyle); this.processingStyle = normalizeProcessingStyle(pStyle);
            this.listeningColorValue = normalizeColorValue(lCol); this.processingColorValue = normalizeColorValue(pCol);
            this.glowLook = normalizeGlowLook(glow); this.dotSpacingDp = clampDotSpacingDp(sp); this.glowIntensity = clampGlowIntensity(gi);
            this.voiceResponse = clampVoiceResponse(vr); this.fullBarGlow = fullBarGlow;
        }
        public String getListeningStyle() { return listeningStyle; }
        public String getProcessingStyle() { return processingStyle; }
        public boolean isStock() { return LISTENING_STOCK.equals(listeningStyle); }
        public boolean isStockGradient() { return LISTENING_STOCK_GRADIENT.equals(listeningStyle); }
        public boolean isGboardDefault() { return isStock() || isStockGradient(); }
        public boolean isHexDotScopeProcessing() { return PROCESSING_FLOW.equals(processingStyle) || PROCESSING_PULSE.equals(processingStyle) || PROCESSING_SWEEP.equals(processingStyle); }
        public boolean isAndroidWaveListening() { return LISTENING_HEX_ANDROID_WAVE.equals(listeningStyle); }
        public HexDotScopeSimulation.ProcessingMode getProcessingMode() {
            return PROCESSING_PULSE.equals(processingStyle) ? HexDotScopeSimulation.ProcessingMode.PULSE : (PROCESSING_SWEEP.equals(processingStyle) ? HexDotScopeSimulation.ProcessingMode.SWEEP : HexDotScopeSimulation.ProcessingMode.FLOW);
        }
        public String getListeningColorValue() { return listeningColorValue; }
        public String getProcessingColorValue() { return processingColorValue; }
        public String getGlowLook() { return glowLook; }
        public boolean isIosHaloGlow() { return GLOW_LOOK_IOS_HALO.equals(glowLook); }
        public float getDotSpacingDp() { return dotSpacingDp; }
        public float getGlowIntensity() { return glowIntensity; }
        public float getVoiceResponse() { return voiceResponse; }
        public boolean isFullBarGlowEnabled() { return fullBarGlow; }
        public boolean isDefaultTuning() { return DEFAULT_GLOW_LOOK.equals(glowLook) && Math.abs(dotSpacingDp - DEFAULT_DOT_SPACING_DP) < 0.02f && Math.abs(glowIntensity - DEFAULT_GLOW_INTENSITY) < 0.02f && Math.abs(voiceResponse - DEFAULT_VOICE_RESPONSE) < 0.02f; }
        public SettingsSnapshot withListeningStyle(String n) { return new SettingsSnapshot(n, processingStyle, listeningColorValue, processingColorValue, glowLook, dotSpacingDp, glowIntensity, voiceResponse, fullBarGlow); }
        public SettingsSnapshot withProcessingStyle(String n) { return new SettingsSnapshot(listeningStyle, n, listeningColorValue, processingColorValue, glowLook, dotSpacingDp, glowIntensity, voiceResponse, fullBarGlow); }
        public SettingsSnapshot withColor(String cv, boolean proc) { return new SettingsSnapshot(listeningStyle, processingStyle, proc ? listeningColorValue : cv, proc ? cv : processingColorValue, glowLook, dotSpacingDp, glowIntensity, voiceResponse, fullBarGlow); }
        public SettingsSnapshot withTuning(String g, float s, float gi, float vr) { return new SettingsSnapshot(listeningStyle, processingStyle, listeningColorValue, processingColorValue, g, s, gi, vr, fullBarGlow); }
        public SettingsSnapshot withFullBarGlow(boolean en) { return new SettingsSnapshot(listeningStyle, processingStyle, listeningColorValue, processingColorValue, glowLook, dotSpacingDp, glowIntensity, voiceResponse, en); }
    }

    public static SettingsSnapshot defaultSnapshot() { return DEFAULT_SNAPSHOT; }
    public static SharedPreferences preferencesOrNull(Context ctx) {
        if (ctx == null) return null; Context app = ctx.getApplicationContext(), base = app != null ? app : ctx;
        try { return base.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE); }
        catch (IllegalStateException directBoot) { try { return base.createDeviceProtectedStorageContext().getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE); } catch (Throwable ignored) { return null; } }
        catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to open Rambler waveform preferences", t); return null; }
    }
    public static SettingsSnapshot snapshot(Context ctx) { try { return snapshotFromPreferences(preferencesOrNull(ctx)); } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read Rambler waveform settings", t); return DEFAULT_SNAPSHOT; } }

    static SettingsSnapshot snapshotFromPreferences(SharedPreferences prefs) {
        if (prefs == null) return DEFAULT_SNAPSHOT; SettingsSnapshot cached = cachedSnapshot; if (cached != null && prefs == cachedSnapshotPrefs) return cached;
        try {
            SettingsSnapshot built = new SettingsSnapshot(readStringPref(prefs, PREF_KEY_LISTENING_STYLE), readStringPref(prefs, PREF_KEY_PROCESSING_STYLE),
                    readStringPref(prefs, PREF_KEY_LISTENING_COLOR), readStringPref(prefs, PREF_KEY_PROCESSING_COLOR), readStringPref(prefs, PREF_KEY_GLOW_LOOK),
                    readFloatPref(prefs, PREF_KEY_DOT_SPACING_DP, DEFAULT_DOT_SPACING_DP), readFloatPref(prefs, PREF_KEY_GLOW_INTENSITY, DEFAULT_GLOW_INTENSITY),
                    readFloatPref(prefs, PREF_KEY_VOICE_RESPONSE, DEFAULT_VOICE_RESPONSE), readBooleanPref(prefs, PREF_KEY_FULL_BAR_GLOW, DEFAULT_FULL_BAR_GLOW));
            synchronized (SNAPSHOT_CACHE_LOCK) {
                if (registeredListenerPrefs != prefs) {
                    if (registeredListenerPrefs != null) try { registeredListenerPrefs.unregisterOnSharedPreferenceChangeListener(CACHE_INVALIDATION_LISTENER); } catch (Throwable ignored) {}
                    try { prefs.registerOnSharedPreferenceChangeListener(CACHE_INVALIDATION_LISTENER); } catch (Throwable ignored) {}
                    registeredListenerPrefs = prefs;
                }
                cachedSnapshotPrefs = prefs; cachedSnapshot = built;
            }
            return built;
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read Rambler waveform preferences", t); return DEFAULT_SNAPSHOT; }
    }

    private static Object rawPrefOrNull(SharedPreferences p, String k) { try { return p.getAll().get(k); } catch (Throwable ignored) { return null; } }
    private static String readStringPref(SharedPreferences p, String k) {
        if (p == null || !p.contains(k)) return null;
        try { return p.getString(k, null); } catch (ClassCastException e) { return rawPrefOrNull(p, k) instanceof String s ? s : null; }
    }
    private static float readFloatPref(SharedPreferences p, String k, float fb) {
        if (p == null || !p.contains(k)) return fb;
        try { return p.getFloat(k, fb); } catch (ClassCastException e) {
            Object raw = rawPrefOrNull(p, k); if (raw instanceof Number n) return n.floatValue();
            if (raw instanceof String t) try { return Float.parseFloat(t.trim()); } catch (NumberFormatException ignored) {}
            return fb;
        }
    }
    private static boolean readBooleanPref(SharedPreferences p, String k, boolean fb) {
        if (p == null || !p.contains(k)) return fb;
        try { return p.getBoolean(k, fb); } catch (ClassCastException e) {
            Object raw = rawPrefOrNull(p, k); if (raw instanceof Boolean b) return b;
            if (raw instanceof String t) { String s = t.trim(); if ("true".equalsIgnoreCase(s)) return true; if ("false".equalsIgnoreCase(s)) return false; }
            return fb;
        }
    }

    private static boolean commitPrefs(Context ctx, String err, EditorMutator mut) {
        try {
            RamblerWaveformRuntime.seedApplicationContext(ctx); SharedPreferences prefs = preferencesOrNull(ctx); if (prefs == null) return false;
            SharedPreferences.Editor ed = prefs.edit(); mut.apply(ed); boolean ok = ed.commit(); cachedSnapshotPrefs = null; invalidateCache(); return ok;
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, err, t); return false; }
    }

    public static boolean readOrbBorderFollowsWaveform(Context ctx) {
        try {
            SharedPreferences prefs = preferencesOrNull(ctx); if (prefs == null) return DEFAULT_ORB_FOLLOWS_WAVEFORM;
            Boolean cached = cachedOrbFollowsWaveform; if (cached != null && prefs == cachedSnapshotPrefs) return cached;
            snapshotFromPreferences(prefs); boolean val = readBooleanPref(prefs, PREF_KEY_ORB_FOLLOWS_WAVEFORM, DEFAULT_ORB_FOLLOWS_WAVEFORM);
            synchronized (SNAPSHOT_CACHE_LOCK) { if (prefs == cachedSnapshotPrefs) cachedOrbFollowsWaveform = val; }
            return val;
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read orb border follow pref", t); return DEFAULT_ORB_FOLLOWS_WAVEFORM; }
    }
    public static boolean writeOrbBorderFollowsWaveform(Context ctx, boolean f) { return commitPrefs(ctx, "Failed to write orb follow pref", e -> e.putBoolean(PREF_KEY_ORB_FOLLOWS_WAVEFORM, f)); }
    public static SettingsSnapshot orbBorderSnapshot(Context ctx) { return readOrbBorderFollowsWaveform(ctx) ? snapshot(ctx) : orbCustomSnapshot(ctx); }
    public static SettingsSnapshot orbCustomSnapshot(Context ctx) { try { return orbCustomSnapshotFromPreferences(preferencesOrNull(ctx)); } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read orb settings", t); return DEFAULT_ORB_CUSTOM_SNAPSHOT; } }

    static SettingsSnapshot orbCustomSnapshotFromPreferences(SharedPreferences prefs) {
        if (prefs == null) return DEFAULT_ORB_CUSTOM_SNAPSHOT; SettingsSnapshot cached = cachedOrbCustomSnapshot; if (cached != null && prefs == cachedSnapshotPrefs) return cached;
        try {
            SettingsSnapshot base = snapshotFromPreferences(prefs);
            SettingsSnapshot built = new SettingsSnapshot(normalizeOrbListeningStyle(readStringPref(prefs, PREF_KEY_ORB_LISTENING_STYLE)), normalizeOrbProcessingStyle(readStringPref(prefs, PREF_KEY_ORB_PROCESSING_STYLE)),
                    normalizeColorValue(readStringPref(prefs, PREF_KEY_ORB_LISTENING_COLOR)), normalizeColorValue(readStringPref(prefs, PREF_KEY_ORB_PROCESSING_COLOR)),
                    base.glowLook, base.dotSpacingDp, base.glowIntensity, base.voiceResponse, base.fullBarGlow);
            synchronized (SNAPSHOT_CACHE_LOCK) { if (prefs == cachedSnapshotPrefs) cachedOrbCustomSnapshot = built; }
            return built;
        } catch (Throwable t) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read orb custom prefs", t); return DEFAULT_ORB_CUSTOM_SNAPSHOT; }
    }

    private static String readColorSelection(SharedPreferences prefs, String selKey, boolean orb, boolean proc) {
        if (prefs == null) return COLOR_HEX_DEFAULT; String stored = normalizeColorSelection(readStringPref(prefs, selKey)); if (stored != null) return stored;
        SettingsSnapshot snap = orb ? orbCustomSnapshotFromPreferences(prefs) : snapshotFromPreferences(prefs); return selectionForColorValue(proc ? snap.processingColorValue : snap.listeningColorValue);
    }
    public static String readOrbListeningColorSelection(SharedPreferences p) { return readColorSelection(p, PREF_KEY_ORB_LISTENING_COLOR_SELECTION, true, false); }
    public static String readOrbListeningCustomColor(SharedPreferences p) { return p == null ? null : tryNormalizeColorHex(readStringPref(p, PREF_KEY_ORB_LISTENING_CUSTOM_COLOR)); }
    public static String readOrbProcessingColorSelection(SharedPreferences p) { return readColorSelection(p, PREF_KEY_ORB_PROCESSING_COLOR_SELECTION, true, true); }
    public static String readOrbProcessingCustomColor(SharedPreferences p) { return p == null ? null : tryNormalizeColorHex(readStringPref(p, PREF_KEY_ORB_PROCESSING_CUSTOM_COLOR)); }
    public static String readListeningColorSelection(SharedPreferences p) { return readColorSelection(p, PREF_KEY_LISTENING_COLOR_SELECTION, false, false); }
    public static String readListeningCustomColor(SharedPreferences p) { return p == null ? null : tryNormalizeColorHex(readStringPref(p, PREF_KEY_LISTENING_CUSTOM_COLOR)); }
    public static String readProcessingColorSelection(SharedPreferences p) { return readColorSelection(p, PREF_KEY_PROCESSING_COLOR_SELECTION, false, true); }
    public static String readProcessingCustomColor(SharedPreferences p) { return p == null ? null : tryNormalizeColorHex(readStringPref(p, PREF_KEY_PROCESSING_CUSTOM_COLOR)); }

    public static boolean writeOrbListeningStyle(Context ctx, String s) { return commitPrefs(ctx, "Failed to write orb listening style", e -> e.putString(PREF_KEY_ORB_LISTENING_STYLE, normalizeOrbListeningStyle(s))); }
    public static boolean writeOrbProcessingStyle(Context ctx, String s) { return commitPrefs(ctx, "Failed to write orb processing style", e -> e.putString(PREF_KEY_ORB_PROCESSING_STYLE, normalizeOrbProcessingStyle(s))); }
    public static boolean writeListeningStyle(Context ctx, String s) { return commitPrefs(ctx, "Failed to write listening style", e -> e.putString(PREF_KEY_LISTENING_STYLE, normalizeListeningStyle(s))); }
    public static boolean writeProcessingStyle(Context ctx, String s) { return commitPrefs(ctx, "Failed to write processing style", e -> e.putString(PREF_KEY_PROCESSING_STYLE, normalizeProcessingStyle(s))); }
    public static boolean writeFullBarGlowEnabled(Context ctx, boolean en) { return commitPrefs(ctx, "Failed to write full-bar glow", e -> e.putBoolean(PREF_KEY_FULL_BAR_GLOW, en)); }
    public static boolean writeTuning(Context ctx, String glow, float sp, float gi, float vr) {
        return commitPrefs(ctx, "Failed to write Hex tuning", e -> e.putString(PREF_KEY_GLOW_LOOK, normalizeGlowLook(glow))
                .putFloat(PREF_KEY_DOT_SPACING_DP, clampDotSpacingDp(sp)).putFloat(PREF_KEY_GLOW_INTENSITY, clampGlowIntensity(gi)).putFloat(PREF_KEY_VOICE_RESPONSE, clampVoiceResponse(vr)));
    }
    public static boolean writeOrbListeningColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_ORB_LISTENING_COLOR, PREF_KEY_ORB_LISTENING_COLOR_SELECTION, PREF_KEY_ORB_LISTENING_CUSTOM_COLOR, v, false); }
    public static boolean writeOrbListeningCustomColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_ORB_LISTENING_COLOR, PREF_KEY_ORB_LISTENING_COLOR_SELECTION, PREF_KEY_ORB_LISTENING_CUSTOM_COLOR, v, true); }
    public static boolean writeOrbProcessingColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_ORB_PROCESSING_COLOR, PREF_KEY_ORB_PROCESSING_COLOR_SELECTION, PREF_KEY_ORB_PROCESSING_CUSTOM_COLOR, v, false); }
    public static boolean writeOrbProcessingCustomColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_ORB_PROCESSING_COLOR, PREF_KEY_ORB_PROCESSING_COLOR_SELECTION, PREF_KEY_ORB_PROCESSING_CUSTOM_COLOR, v, true); }
    public static boolean writeListeningColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_LISTENING_COLOR, PREF_KEY_LISTENING_COLOR_SELECTION, PREF_KEY_LISTENING_CUSTOM_COLOR, v, false); }
    public static boolean writeListeningCustomColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_LISTENING_COLOR, PREF_KEY_LISTENING_COLOR_SELECTION, PREF_KEY_LISTENING_CUSTOM_COLOR, v, true); }
    public static boolean writeProcessingColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_PROCESSING_COLOR, PREF_KEY_PROCESSING_COLOR_SELECTION, PREF_KEY_PROCESSING_CUSTOM_COLOR, v, false); }
    public static boolean writeProcessingCustomColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_PROCESSING_COLOR, PREF_KEY_PROCESSING_COLOR_SELECTION, PREF_KEY_PROCESSING_CUSTOM_COLOR, v, true); }

    private static boolean writeColorSlot(Context ctx, String valK, String selK, String custK, String raw, boolean forceCustom) {
        String hex = forceCustom ? tryNormalizeColorHex(raw) : normalizeColorValue(raw), sel = forceCustom ? COLOR_SELECTION_CUSTOM : selectionForColorValue(hex);
        return hex != null && commitPrefs(ctx, "Failed to write waveform color", e -> { e.putString(valK, hex).putString(selK, sel); if (COLOR_SELECTION_CUSTOM.equals(sel)) e.putString(custK, hex); });
    }

    private static String normalizeIn(String v, Set<String> valid, String fb) { String t = v == null ? null : v.trim().toLowerCase(Locale.ROOT); return valid.contains(t) ? t : fb; }
    public static String normalizeListeningStyle(String v) { return normalizeIn(v, VALID_LISTENING_STYLES, DEFAULT_LISTENING_STYLE); }
    public static String normalizeProcessingStyle(String v) { return normalizeIn(v, VALID_PROCESSING_STYLES, DEFAULT_PROCESSING_STYLE); }
    public static String normalizeOrbListeningStyle(String v) { return v == null ? DEFAULT_ORB_LISTENING_STYLE : normalizeListeningStyle(v); }
    public static String normalizeOrbProcessingStyle(String v) { return normalizeIn(v, VALID_PROCESSING_STYLES, DEFAULT_ORB_PROCESSING_STYLE); }
    public static String normalizeGlowLook(String v) { return v != null && GLOW_LOOK_IOS_HALO.equals(v.trim().toLowerCase(Locale.ROOT)) ? GLOW_LOOK_IOS_HALO : GLOW_LOOK_STRIP; }

    private static float clampTenth(float v, float min, float max, float fb) { return Float.isFinite(v) ? Math.round(RamblerWaveformPrimitives.clamp(v, min, max) * 10.0f) / 10.0f : fb; }
    public static float clampDotSpacingDp(float v) { return clampTenth(v, MIN_DOT_SPACING_DP, MAX_DOT_SPACING_DP, DEFAULT_DOT_SPACING_DP); }
    public static float clampGlowIntensity(float v) { return clampTenth(v, MIN_GLOW_INTENSITY, MAX_GLOW_INTENSITY, DEFAULT_GLOW_INTENSITY); }
    public static float clampVoiceResponse(float v) { return clampTenth(v, MIN_VOICE_RESPONSE, MAX_VOICE_RESPONSE, DEFAULT_VOICE_RESPONSE); }

    public static boolean isHexDefault(String v) { return COLOR_HEX_DEFAULT.equals(normalizeColorValue(v)); }
    public static boolean isThemeAuto(String v) { return COLOR_THEME_AUTO.equals(normalizeColorValue(v)); }
    public static boolean isBrandColor(String v) { return brandIdForColor(v) != null; }
    public static boolean isBrandStyle(String s) { return LISTENING_LIQUID_GLASS.equals(s) || brandIdForStyle(s) != null; }
    public static boolean isMatrixStyle(String s) { return fullAreaFamilyOf(s) == 1; }
    public static boolean isPlasmaStyle(String s) { return fullAreaFamilyOf(s) == 2; }
    public static boolean isParticleSphereStyle(String s) { return fullAreaFamilyOf(s) == 3; }
    public static boolean isFullAreaStyle(String s) { return fullAreaFamilyOf(s) != 0; }
    public static int fullAreaFamilyOf(String style) { for (int i = 0; i < FULL_AREA_STUDIO_STYLES.length; i++) if (FULL_AREA_STUDIO_STYLES[i].equals(style)) return (i / 5) + 1; return 0; }

    private static void putStylePair(SharedPreferences.Editor e, boolean orb, String listen, String proc, String colL, String colP) {
        e.putString(orb ? PREF_KEY_ORB_LISTENING_STYLE : PREF_KEY_LISTENING_STYLE, listen).putString(orb ? PREF_KEY_ORB_PROCESSING_STYLE : PREF_KEY_PROCESSING_STYLE, proc);
        if (colL != null) e.putString(orb ? PREF_KEY_ORB_LISTENING_COLOR : PREF_KEY_LISTENING_COLOR, colL).putString(orb ? PREF_KEY_ORB_LISTENING_COLOR_SELECTION : PREF_KEY_LISTENING_COLOR_SELECTION, colL);
        if (colP != null) e.putString(orb ? PREF_KEY_ORB_PROCESSING_COLOR : PREF_KEY_PROCESSING_COLOR, colP).putString(orb ? PREF_KEY_ORB_PROCESSING_COLOR_SELECTION : PREF_KEY_PROCESSING_COLOR_SELECTION, colP);
    }

    public static boolean applyFullAreaStyle(Context ctx, String style, boolean orbOnly) {
        if (ctx == null || !isFullAreaStyle(style)) return false;
        SettingsSnapshot cur = orbOnly ? orbCustomSnapshot(ctx) : snapshot(ctx);
        return commitPrefs(ctx, "Failed to apply full-area studio style", e -> {
            e.putBoolean(PREF_KEY_FULL_BAR_GLOW, true);
            putStylePair(e, orbOnly, style, style, isBrandColor(cur.listeningColorValue) ? COLOR_HEX_DEFAULT : null, isBrandColor(cur.processingColorValue) ? COLOR_HEX_DEFAULT : null);
        });
    }

    public static String brandColorForStyle(String s) { for (String[] r : BRAND_TABLE) if (r[1].equals(s)) return r[2]; return null; }
    public static String brandIdForStyle(String s) { for (String[] r : BRAND_TABLE) if (r[1].equals(s)) return r[0]; return null; }
    public static String brandIdForColor(String v) { String n = normalizeColorValue(v); for (String[] r : BRAND_TABLE) if (r[2].equals(n)) return r[0]; return null; }
    public static String resolveEffectiveBrand(String style, String color) { String b = brandIdForColor(color); return b != null ? b : (isHexDefault(color) ? brandIdForStyle(style) : null); }

    public static String detectActiveThemePack(SettingsSnapshot snap) {
        if (snap == null) return null; String ls = snap.listeningStyle, ps = snap.processingStyle, lb = resolveEffectiveBrand(ls, snap.listeningColorValue), pb = resolveEffectiveBrand(ps, snap.processingColorValue);
        for (String[] r : BRAND_TABLE) if (r[1].equals(ls) && r[1].equals(ps) && r[0].equals(lb) && r[0].equals(pb)) return r[0];
        if (LISTENING_LIQUID_GLASS.equals(ls) && PROCESSING_LIQUID_GLASS.equals(ps)) return THEME_PACK_LIQUID_GLASS;
        return (LISTENING_HEX_DOT_SCOPE.equals(ls) && (PROCESSING_FLOW.equals(ps) || PROCESSING_COMET_ORBIT.equals(ps)) && isHexDefault(snap.listeningColorValue) && isHexDefault(snap.processingColorValue)) ? THEME_PACK_HEX : null;
    }

    public static boolean applyThemePack(Context ctx, String packId, boolean orbOnly) {
        String listen = null, proc = null, color = null, glow = GLOW_LOOK_IOS_HALO;
        for (String[] r : BRAND_TABLE) if (r[0].equals(packId)) { listen = proc = r[1]; color = r[2]; break; }
        if (listen == null) {
            if (THEME_PACK_LIQUID_GLASS.equals(packId)) { listen = proc = LISTENING_LIQUID_GLASS; color = COLOR_THEME_AUTO; }
            else if (THEME_PACK_HEX.equals(packId)) { listen = LISTENING_HEX_DOT_SCOPE; proc = orbOnly ? DEFAULT_ORB_PROCESSING_STYLE : DEFAULT_PROCESSING_STYLE; color = COLOR_HEX_DEFAULT; glow = DEFAULT_GLOW_LOOK; }
            else return false;
        }
        final String fl = listen, fp = proc, fc = color, fg = glow;
        return commitPrefs(ctx, "Failed to apply AI brand theme pack", e -> { putStylePair(e, orbOnly, fl, fp, fc, fc); if (!orbOnly) e.putString(PREF_KEY_GLOW_LOOK, fg); });
    }

    private static String matchNamedColorToken(String t) {
        if (COLOR_HEX_DEFAULT.equalsIgnoreCase(t)) return COLOR_HEX_DEFAULT;
        if (COLOR_THEME_AUTO.equalsIgnoreCase(t)) return COLOR_THEME_AUTO;
        for (String[] r : BRAND_TABLE) if (r[2].equalsIgnoreCase(t)) return r[2];
        return null;
    }
    public static String normalizeColorValue(String v) { String t = v == null ? "" : v.trim(); if (t.isEmpty()) return COLOR_HEX_DEFAULT; String tok = matchNamedColorToken(t); if (tok != null) return tok; String h = tryNormalizeColorHex(t); return h != null ? h : COLOR_HEX_DEFAULT; }
    public static String tryNormalizeColorHex(String v) { String s = v == null ? "" : v.trim(); if (s.startsWith("#")) s = s.substring(1); return (s.length() == 6 || s.length() == 8) && s.matches("[0-9a-fA-F]+") ? "#" + s.toUpperCase(Locale.ROOT) : null; }
    public static Integer tryParseArgb(String v) { String h = tryNormalizeColorHex(v); if (h == null) return null; try { return Integer.valueOf(Color.parseColor(h)); } catch (Throwable ignored) { return null; } }
    private static String normalizeColorSelection(String v) { if (v == null) return null; String t = v.trim(); if (COLOR_SELECTION_CUSTOM.equalsIgnoreCase(t)) return COLOR_SELECTION_CUSTOM; String tok = matchNamedColorToken(t); if (tok != null) return tok; String h = tryNormalizeColorHex(t); return PRESET_COLORS.contains(h) ? h : null; }
    private static String selectionForColorValue(String v) { String n = normalizeColorValue(v), tok = matchNamedColorToken(n); return tok != null || PRESET_COLORS.contains(n) ? n : COLOR_SELECTION_CUSTOM; }
}
