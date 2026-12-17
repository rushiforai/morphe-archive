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

    public static final String PREF_KEY_LISTENING_STYLE = "listening_style";
    public static final String PREF_KEY_PROCESSING_STYLE = "processing_style";
    public static final String PREF_KEY_LISTENING_COLOR = "listening_color";
    public static final String PREF_KEY_LISTENING_COLOR_SELECTION = "listening_color_selection";
    public static final String PREF_KEY_LISTENING_CUSTOM_COLOR = "listening_custom_color";
    public static final String PREF_KEY_PROCESSING_COLOR = "processing_color";
    public static final String PREF_KEY_PROCESSING_COLOR_SELECTION = "processing_color_selection";
    public static final String PREF_KEY_PROCESSING_CUSTOM_COLOR = "processing_custom_color";
    public static final String PREF_KEY_GLOW_LOOK = "glow_look";
    public static final String PREF_KEY_DOT_SPACING_DP = "dot_spacing_dp";
    public static final String PREF_KEY_GLOW_INTENSITY = "glow_intensity";
    public static final String PREF_KEY_VOICE_RESPONSE = "voice_response";
    public static final String PREF_KEY_FULL_BAR_GLOW = "full_bar_glow";

    public static final String PREF_KEY_ORB_FOLLOWS_WAVEFORM = "orb_border_follows_waveform";
    public static final String PREF_KEY_ORB_LISTENING_STYLE = "orb_listening_style";
    public static final String PREF_KEY_ORB_PROCESSING_STYLE = "orb_processing_style";
    public static final String PREF_KEY_ORB_LISTENING_COLOR = "orb_listening_color";
    public static final String PREF_KEY_ORB_LISTENING_COLOR_SELECTION = "orb_listening_color_selection";
    public static final String PREF_KEY_ORB_LISTENING_CUSTOM_COLOR = "orb_listening_custom_color";
    public static final String PREF_KEY_ORB_PROCESSING_COLOR = "orb_processing_color";
    public static final String PREF_KEY_ORB_PROCESSING_COLOR_SELECTION = "orb_processing_color_selection";
    public static final String PREF_KEY_ORB_PROCESSING_CUSTOM_COLOR = "orb_processing_custom_color";

    public static final String LISTENING_HEX_DOT_SCOPE = "hex_dot_scope";
    public static final String LISTENING_HEX_ANDROID_WAVE = "hex_android_wave";
    public static final String LISTENING_LIQUID_RIBBON = "liquid_ribbon";
    public static final String LISTENING_SPECTRUM_BARS = "spectrum_bars";
    public static final String LISTENING_AURORA_WAVE = "aurora_wave";
    public static final String LISTENING_VOICE_FILAMENT = "voice_filament";
    public static final String LISTENING_PARTICLE_STREAM = "particle_stream";
    public static final String LISTENING_PERPLEXITY_SONAR = "perplexity_sonar";
    public static final String LISTENING_CLAUDE_SPARK = "claude_spark";
    public static final String LISTENING_GEMINI_STARLIGHT = "gemini_starlight";
    public static final String LISTENING_SIRI_AURA = "siri_aura";
    public static final String LISTENING_LIQUID_GLASS = "liquid_glass";
    public static final String LISTENING_MATRIX_WAVE = "matrix_wave";
    public static final String LISTENING_MATRIX_CORNER = "matrix_corner";
    public static final String LISTENING_MATRIX_FRAME = "matrix_frame";
    public static final String LISTENING_MATRIX_DIAMOND = "matrix_diamond";
    public static final String LISTENING_MATRIX_SPARKLE = "matrix_sparkle";
    public static final String LISTENING_PLASMA_FILAMENT = "plasma_filament";
    public static final String LISTENING_PLASMA_RIPPLES = "plasma_ripples";
    public static final String LISTENING_PLASMA_HALO = "plasma_halo";
    public static final String LISTENING_PLASMA_VORTEX = "plasma_vortex";
    public static final String LISTENING_PLASMA_FLARE = "plasma_flare";
    public static final String LISTENING_SPHERE_FIBONACCI = "sphere_fibonacci";
    public static final String LISTENING_SPHERE_MORPH = "sphere_morph";
    public static final String LISTENING_SPHERE_MERIDIAN = "sphere_meridian";
    public static final String LISTENING_SPHERE_SWARM = "sphere_swarm";
    public static final String LISTENING_SPHERE_GYRO = "sphere_gyro";
    public static final String LISTENING_STOCK = "stock";
    public static final String LISTENING_STOCK_GRADIENT = "stock_gradient";
    public static final String DEFAULT_LISTENING_STYLE = LISTENING_HEX_DOT_SCOPE;

    public static final String PROCESSING_FLOW = "flow";
    public static final String PROCESSING_PULSE = "pulse";
    public static final String PROCESSING_SWEEP = "sweep";
    public static final String PROCESSING_COMET_ORBIT = "comet_orbit";
    public static final String PROCESSING_THINKING_WAVE = "thinking_wave";
    public static final String PROCESSING_HARMONIC_RIPPLE = "harmonic_ripple";
    public static final String PROCESSING_PRISM_SHIMMER = "prism_shimmer";
    public static final String PROCESSING_PERPLEXITY_SONAR = "perplexity_sonar";
    public static final String PROCESSING_CLAUDE_SPARK = "claude_spark";
    public static final String PROCESSING_GEMINI_STARLIGHT = "gemini_starlight";
    public static final String PROCESSING_SIRI_AURA = "siri_aura";
    public static final String PROCESSING_LIQUID_GLASS = "liquid_glass";
    public static final String PROCESSING_MATRIX_WAVE = "matrix_wave";
    public static final String PROCESSING_MATRIX_CORNER = "matrix_corner";
    public static final String PROCESSING_MATRIX_FRAME = "matrix_frame";
    public static final String PROCESSING_MATRIX_DIAMOND = "matrix_diamond";
    public static final String PROCESSING_MATRIX_SPARKLE = "matrix_sparkle";
    public static final String PROCESSING_PLASMA_FILAMENT = "plasma_filament";
    public static final String PROCESSING_PLASMA_RIPPLES = "plasma_ripples";
    public static final String PROCESSING_PLASMA_HALO = "plasma_halo";
    public static final String PROCESSING_PLASMA_VORTEX = "plasma_vortex";
    public static final String PROCESSING_PLASMA_FLARE = "plasma_flare";
    public static final String PROCESSING_SPHERE_FIBONACCI = "sphere_fibonacci";
    public static final String PROCESSING_SPHERE_MORPH = "sphere_morph";
    public static final String PROCESSING_SPHERE_MERIDIAN = "sphere_meridian";
    public static final String PROCESSING_SPHERE_SWARM = "sphere_swarm";
    public static final String PROCESSING_SPHERE_GYRO = "sphere_gyro";
    public static final String DEFAULT_PROCESSING_STYLE = PROCESSING_FLOW;

    /** Ordered 3x5 gallery of Full-Area Studio styles (Row 1 Matrix, Row 2 Plasma, Row 3 Spheres). */
    public static final String[] FULL_AREA_STUDIO_STYLES = {
            LISTENING_MATRIX_WAVE, LISTENING_MATRIX_CORNER, LISTENING_MATRIX_FRAME,
            LISTENING_MATRIX_DIAMOND, LISTENING_MATRIX_SPARKLE,
            LISTENING_PLASMA_FILAMENT, LISTENING_PLASMA_RIPPLES, LISTENING_PLASMA_HALO,
            LISTENING_PLASMA_VORTEX, LISTENING_PLASMA_FLARE,
            LISTENING_SPHERE_FIBONACCI, LISTENING_SPHERE_MORPH, LISTENING_SPHERE_MERIDIAN,
            LISTENING_SPHERE_SWARM, LISTENING_SPHERE_GYRO,
    };

    public static final boolean DEFAULT_ORB_FOLLOWS_WAVEFORM = true;
    public static final String DEFAULT_ORB_LISTENING_STYLE = LISTENING_HEX_DOT_SCOPE;
    public static final String DEFAULT_ORB_PROCESSING_STYLE = PROCESSING_COMET_ORBIT;

    public static final String GLOW_LOOK_STRIP = "strip";
    public static final String GLOW_LOOK_IOS_HALO = "ios_halo";
    public static final String DEFAULT_GLOW_LOOK = GLOW_LOOK_STRIP;

    public static final float MIN_DOT_SPACING_DP = 2.2f, MAX_DOT_SPACING_DP = 4.5f, DEFAULT_DOT_SPACING_DP = 3.5f;
    public static final float MIN_GLOW_INTENSITY = 0.0f, MAX_GLOW_INTENSITY = 2.5f, DEFAULT_GLOW_INTENSITY = 1.0f;
    public static final float MIN_VOICE_RESPONSE = 0.5f, MAX_VOICE_RESPONSE = 2.0f, DEFAULT_VOICE_RESPONSE = 1.0f;
    public static final boolean DEFAULT_FULL_BAR_GLOW = true;

    public static final String COLOR_HEX_DEFAULT = "HEX_DEFAULT";
    public static final String COLOR_THEME_AUTO = "AUTO";
    public static final String COLOR_BRAND_GEMINI = "BRAND_GEMINI";
    public static final String COLOR_BRAND_CLAUDE = "BRAND_CLAUDE";
    public static final String COLOR_BRAND_PERPLEXITY = "BRAND_PERPLEXITY";
    public static final String COLOR_BRAND_SIRI = "BRAND_SIRI";
    public static final String COLOR_SELECTION_CUSTOM = "CUSTOM";

    public static final String THEME_PACK_GEMINI = "gemini";
    public static final String THEME_PACK_CLAUDE = "claude";
    public static final String THEME_PACK_PERPLEXITY = "perplexity";
    public static final String THEME_PACK_SIRI = "siri";
    public static final String THEME_PACK_LIQUID_GLASS = "liquid_glass";
    public static final String THEME_PACK_HEX = "hex";

    public static final String PRESET_PEARL = "#DBD4C4";
    public static final String PRESET_AGENT_BLUE = "#7FA6E8";
    public static final String PRESET_CORAL = "#FF614F";
    public static final String PRESET_EMERALD = "#34D399";
    public static final String PRESET_VIOLET = "#A78BFA";
    public static final String PRESET_AMBER = "#FBBF24";
    public static final String PRESET_CYAN = "#22D3EE";
    public static final String PRESET_WHITE = "#FFFFFF";
    public static final String DEFAULT_CUSTOM_LISTENING_HEX = PRESET_PEARL;
    public static final String DEFAULT_CUSTOM_PROCESSING_HEX = PRESET_AGENT_BLUE;

    private static final Set<String> VALID_LISTENING_STYLES = new HashSet<>(Arrays.asList(
            LISTENING_HEX_DOT_SCOPE, LISTENING_HEX_ANDROID_WAVE, LISTENING_LIQUID_RIBBON,
            LISTENING_SPECTRUM_BARS, LISTENING_AURORA_WAVE, LISTENING_VOICE_FILAMENT,
            LISTENING_PARTICLE_STREAM, LISTENING_PERPLEXITY_SONAR, LISTENING_CLAUDE_SPARK,
            LISTENING_GEMINI_STARLIGHT, LISTENING_SIRI_AURA, LISTENING_LIQUID_GLASS,
            LISTENING_MATRIX_WAVE, LISTENING_MATRIX_CORNER, LISTENING_MATRIX_FRAME,
            LISTENING_MATRIX_DIAMOND, LISTENING_MATRIX_SPARKLE,
            LISTENING_PLASMA_FILAMENT, LISTENING_PLASMA_RIPPLES, LISTENING_PLASMA_HALO,
            LISTENING_PLASMA_VORTEX, LISTENING_PLASMA_FLARE,
            LISTENING_SPHERE_FIBONACCI, LISTENING_SPHERE_MORPH, LISTENING_SPHERE_MERIDIAN,
            LISTENING_SPHERE_SWARM, LISTENING_SPHERE_GYRO,
            LISTENING_STOCK, LISTENING_STOCK_GRADIENT));
    private static final Set<String> VALID_PROCESSING_STYLES = new HashSet<>(Arrays.asList(
            PROCESSING_FLOW, PROCESSING_PULSE, PROCESSING_SWEEP, PROCESSING_COMET_ORBIT,
            PROCESSING_THINKING_WAVE, PROCESSING_HARMONIC_RIPPLE, PROCESSING_PRISM_SHIMMER,
            PROCESSING_PERPLEXITY_SONAR, PROCESSING_CLAUDE_SPARK, PROCESSING_GEMINI_STARLIGHT,
            PROCESSING_SIRI_AURA, PROCESSING_LIQUID_GLASS,
            PROCESSING_MATRIX_WAVE, PROCESSING_MATRIX_CORNER, PROCESSING_MATRIX_FRAME,
            PROCESSING_MATRIX_DIAMOND, PROCESSING_MATRIX_SPARKLE,
            PROCESSING_PLASMA_FILAMENT, PROCESSING_PLASMA_RIPPLES, PROCESSING_PLASMA_HALO,
            PROCESSING_PLASMA_VORTEX, PROCESSING_PLASMA_FLARE,
            PROCESSING_SPHERE_FIBONACCI, PROCESSING_SPHERE_MORPH, PROCESSING_SPHERE_MERIDIAN,
            PROCESSING_SPHERE_SWARM, PROCESSING_SPHERE_GYRO));
    private static final Set<String> PRESET_COLORS = new HashSet<>(Arrays.asList(
            PRESET_PEARL, PRESET_AGENT_BLUE, PRESET_CORAL, PRESET_EMERALD,
            PRESET_VIOLET, PRESET_AMBER, PRESET_CYAN, PRESET_WHITE));

    private static final String[][] BRAND_TABLE = {
            {THEME_PACK_GEMINI, LISTENING_GEMINI_STARLIGHT, COLOR_BRAND_GEMINI},
            {THEME_PACK_CLAUDE, LISTENING_CLAUDE_SPARK, COLOR_BRAND_CLAUDE},
            {THEME_PACK_PERPLEXITY, LISTENING_PERPLEXITY_SONAR, COLOR_BRAND_PERPLEXITY},
            {THEME_PACK_SIRI, LISTENING_SIRI_AURA, COLOR_BRAND_SIRI},
    };

    private static final SettingsSnapshot DEFAULT_SNAPSHOT = new SettingsSnapshot(
            DEFAULT_LISTENING_STYLE, DEFAULT_PROCESSING_STYLE, COLOR_HEX_DEFAULT, COLOR_HEX_DEFAULT);
    private static final SettingsSnapshot DEFAULT_ORB_CUSTOM_SNAPSHOT = new SettingsSnapshot(
            DEFAULT_ORB_LISTENING_STYLE, DEFAULT_ORB_PROCESSING_STYLE, COLOR_HEX_DEFAULT, COLOR_HEX_DEFAULT);

    private static final Object SNAPSHOT_CACHE_LOCK = new Object();
    private static volatile SharedPreferences cachedSnapshotPrefs;
    private static volatile SettingsSnapshot cachedSnapshot;
    private static volatile SettingsSnapshot cachedOrbCustomSnapshot;
    private static volatile Boolean cachedOrbFollowsWaveform;
    private static volatile SharedPreferences registeredListenerPrefs;
    private static final SharedPreferences.OnSharedPreferenceChangeListener CACHE_INVALIDATION_LISTENER =
            (prefs, key) -> invalidateCache();

    private interface EditorMutator {
        void apply(SharedPreferences.Editor editor);
    }

    private RamblerWaveformSettings() {
    }

    private static void invalidateCache() {
        cachedSnapshotPrefs = null;
        cachedSnapshot = null;
        cachedOrbCustomSnapshot = null;
        cachedOrbFollowsWaveform = null;
    }

    public static final class SettingsSnapshot {
        private final String listeningStyle, processingStyle, listeningColorValue, processingColorValue, glowLook;
        private final float dotSpacingDp, glowIntensity, voiceResponse;
        private final boolean fullBarGlow;

        public SettingsSnapshot(String listeningStyle, String processingStyle,
                String listeningColorValue, String processingColorValue) {
            this(listeningStyle, processingStyle, listeningColorValue, processingColorValue,
                    DEFAULT_GLOW_LOOK, DEFAULT_DOT_SPACING_DP, DEFAULT_GLOW_INTENSITY,
                    DEFAULT_VOICE_RESPONSE, DEFAULT_FULL_BAR_GLOW);
        }

        public SettingsSnapshot(String listeningStyle, String processingStyle,
                String listeningColorValue, String processingColorValue,
                String glowLook, float dotSpacingDp, float glowIntensity, float voiceResponse) {
            this(listeningStyle, processingStyle, listeningColorValue, processingColorValue,
                    glowLook, dotSpacingDp, glowIntensity, voiceResponse, DEFAULT_FULL_BAR_GLOW);
        }

        public SettingsSnapshot(String listeningStyle, String processingStyle,
                String listeningColorValue, String processingColorValue,
                String glowLook, float dotSpacingDp, float glowIntensity, float voiceResponse,
                boolean fullBarGlow) {
            this.listeningStyle = normalizeListeningStyle(listeningStyle);
            this.processingStyle = normalizeProcessingStyle(processingStyle);
            this.listeningColorValue = normalizeColorValue(listeningColorValue);
            this.processingColorValue = normalizeColorValue(processingColorValue);
            this.glowLook = normalizeGlowLook(glowLook);
            this.dotSpacingDp = clampDotSpacingDp(dotSpacingDp);
            this.glowIntensity = clampGlowIntensity(glowIntensity);
            this.voiceResponse = clampVoiceResponse(voiceResponse);
            this.fullBarGlow = fullBarGlow;
        }

        public String getListeningStyle() { return listeningStyle; }
        public String getProcessingStyle() { return processingStyle; }
        public boolean isStock() { return LISTENING_STOCK.equals(listeningStyle); }
        public boolean isStockGradient() { return LISTENING_STOCK_GRADIENT.equals(listeningStyle); }
        public boolean isGboardDefault() { return isStock() || isStockGradient(); }
        public boolean isHexDotScopeProcessing() {
            return PROCESSING_FLOW.equals(processingStyle)
                    || PROCESSING_PULSE.equals(processingStyle)
                    || PROCESSING_SWEEP.equals(processingStyle);
        }
        public boolean isAndroidWaveListening() { return LISTENING_HEX_ANDROID_WAVE.equals(listeningStyle); }
        public HexDotScopeSimulation.ProcessingMode getProcessingMode() {
            if (PROCESSING_PULSE.equals(processingStyle)) return HexDotScopeSimulation.ProcessingMode.PULSE;
            if (PROCESSING_SWEEP.equals(processingStyle)) return HexDotScopeSimulation.ProcessingMode.SWEEP;
            return HexDotScopeSimulation.ProcessingMode.FLOW;
        }
        public String getListeningColorValue() { return listeningColorValue; }
        public String getProcessingColorValue() { return processingColorValue; }
        public String getGlowLook() { return glowLook; }
        public boolean isIosHaloGlow() { return GLOW_LOOK_IOS_HALO.equals(glowLook); }
        public float getDotSpacingDp() { return dotSpacingDp; }
        public float getGlowIntensity() { return glowIntensity; }
        public float getVoiceResponse() { return voiceResponse; }
        public boolean isFullBarGlowEnabled() { return fullBarGlow; }
        public boolean isDefaultTuning() {
            return DEFAULT_GLOW_LOOK.equals(glowLook)
                    && Math.abs(dotSpacingDp - DEFAULT_DOT_SPACING_DP) < 0.02f
                    && Math.abs(glowIntensity - DEFAULT_GLOW_INTENSITY) < 0.02f
                    && Math.abs(voiceResponse - DEFAULT_VOICE_RESPONSE) < 0.02f;
        }

        public SettingsSnapshot withListeningStyle(String next) {
            return new SettingsSnapshot(next, processingStyle, listeningColorValue, processingColorValue,
                    glowLook, dotSpacingDp, glowIntensity, voiceResponse, fullBarGlow);
        }
        public SettingsSnapshot withProcessingStyle(String next) {
            return new SettingsSnapshot(listeningStyle, next, listeningColorValue, processingColorValue,
                    glowLook, dotSpacingDp, glowIntensity, voiceResponse, fullBarGlow);
        }
        public SettingsSnapshot withColor(String colorValue, boolean isProcessingSlot) {
            return new SettingsSnapshot(listeningStyle, processingStyle,
                    isProcessingSlot ? listeningColorValue : colorValue,
                    isProcessingSlot ? colorValue : processingColorValue,
                    glowLook, dotSpacingDp, glowIntensity, voiceResponse, fullBarGlow);
        }
        public SettingsSnapshot withTuning(String nextGlowLook, float nextSpacing, float nextGlow, float nextResp) {
            return new SettingsSnapshot(listeningStyle, processingStyle, listeningColorValue, processingColorValue,
                    nextGlowLook, nextSpacing, nextGlow, nextResp, fullBarGlow);
        }
        public SettingsSnapshot withFullBarGlow(boolean enabled) {
            return new SettingsSnapshot(listeningStyle, processingStyle, listeningColorValue, processingColorValue,
                    glowLook, dotSpacingDp, glowIntensity, voiceResponse, enabled);
        }
    }

    public static SettingsSnapshot defaultSnapshot() { return DEFAULT_SNAPSHOT; }

    public static SharedPreferences preferencesOrNull(Context context) {
        if (context == null) {
            return null;
        }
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
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to open Rambler waveform preferences", throwable);
            return null;
        }
    }

    public static SettingsSnapshot snapshot(Context context) {
        try {
            return snapshotFromPreferences(preferencesOrNull(context));
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read Rambler waveform settings", throwable);
            return DEFAULT_SNAPSHOT;
        }
    }

    static SettingsSnapshot snapshotFromPreferences(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_SNAPSHOT;
        }
        SettingsSnapshot cached = cachedSnapshot;
        if (cached != null && preferences == cachedSnapshotPrefs) {
            return cached;
        }
        try {
            SettingsSnapshot built = new SettingsSnapshot(
                    readStringPref(preferences, PREF_KEY_LISTENING_STYLE),
                    readStringPref(preferences, PREF_KEY_PROCESSING_STYLE),
                    readStringPref(preferences, PREF_KEY_LISTENING_COLOR),
                    readStringPref(preferences, PREF_KEY_PROCESSING_COLOR),
                    readStringPref(preferences, PREF_KEY_GLOW_LOOK),
                    readFloatPref(preferences, PREF_KEY_DOT_SPACING_DP, DEFAULT_DOT_SPACING_DP),
                    readFloatPref(preferences, PREF_KEY_GLOW_INTENSITY, DEFAULT_GLOW_INTENSITY),
                    readFloatPref(preferences, PREF_KEY_VOICE_RESPONSE, DEFAULT_VOICE_RESPONSE),
                    readBooleanPref(preferences, PREF_KEY_FULL_BAR_GLOW, DEFAULT_FULL_BAR_GLOW));
            synchronized (SNAPSHOT_CACHE_LOCK) {
                if (registeredListenerPrefs != preferences) {
                    if (registeredListenerPrefs != null) {
                        try { registeredListenerPrefs.unregisterOnSharedPreferenceChangeListener(CACHE_INVALIDATION_LISTENER); } catch (Throwable ignored) {}
                    }
                    try { preferences.registerOnSharedPreferenceChangeListener(CACHE_INVALIDATION_LISTENER); } catch (Throwable ignored) {}
                    registeredListenerPrefs = preferences;
                }
                cachedSnapshotPrefs = preferences;
                cachedSnapshot = built;
            }
            return built;
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read Rambler waveform preferences", throwable);
            return DEFAULT_SNAPSHOT;
        }
    }

    private static String readStringPref(SharedPreferences prefs, String key) {
        if (prefs == null || !prefs.contains(key)) return null;
        try {
            return prefs.getString(key, null);
        } catch (ClassCastException wrongType) {
            Object raw = prefs.getAll().get(key);
            return raw instanceof String text ? text : null;
        }
    }

    private static float readFloatPref(SharedPreferences prefs, String key, float fallback) {
        if (prefs == null || !prefs.contains(key)) return fallback;
        try {
            return prefs.getFloat(key, fallback);
        } catch (ClassCastException wrongType) {
            Object raw = prefs.getAll().get(key);
            if (raw instanceof Number n) return n.floatValue();
            if (raw instanceof String text) {
                try { return Float.parseFloat(text.trim()); } catch (NumberFormatException ignored) {}
            }
            return fallback;
        }
    }

    private static boolean readBooleanPref(SharedPreferences prefs, String key, boolean fallback) {
        if (prefs == null || !prefs.contains(key)) return fallback;
        try {
            return prefs.getBoolean(key, fallback);
        } catch (ClassCastException wrongType) {
            Object raw = prefs.getAll().get(key);
            if (raw instanceof Boolean b) return b.booleanValue();
            if (raw instanceof String text) {
                String trimmed = text.trim();
                if ("true".equalsIgnoreCase(trimmed)) return true;
                if ("false".equalsIgnoreCase(trimmed)) return false;
            }
            return fallback;
        }
    }

    private static boolean commitPrefs(Context context, String errorMessage, EditorMutator mutator) {
        try {
            RamblerWaveformRuntime.seedApplicationContext(context);
            SharedPreferences prefs = preferencesOrNull(context);
            if (prefs == null) return false;
            SharedPreferences.Editor editor = prefs.edit();
            mutator.apply(editor);
            boolean ok = editor.commit();
            invalidateCache();
            return ok;
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, errorMessage, throwable);
            return false;
        }
    }

    public static boolean readOrbBorderFollowsWaveform(Context context) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            if (prefs == null) return DEFAULT_ORB_FOLLOWS_WAVEFORM;
            Boolean cached = cachedOrbFollowsWaveform;
            if (cached != null && prefs == cachedSnapshotPrefs) return cached.booleanValue();
            snapshotFromPreferences(prefs);
            boolean value = readBooleanPref(prefs, PREF_KEY_ORB_FOLLOWS_WAVEFORM, DEFAULT_ORB_FOLLOWS_WAVEFORM);
            synchronized (SNAPSHOT_CACHE_LOCK) {
                if (prefs == cachedSnapshotPrefs) cachedOrbFollowsWaveform = Boolean.valueOf(value);
            }
            return value;
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read orb border waveform follow preference", throwable);
            return DEFAULT_ORB_FOLLOWS_WAVEFORM;
        }
    }

    public static boolean writeOrbBorderFollowsWaveform(Context context, boolean follows) {
        return commitPrefs(context, "Failed to write orb border waveform follow preference",
                e -> e.putBoolean(PREF_KEY_ORB_FOLLOWS_WAVEFORM, follows));
    }

    public static SettingsSnapshot orbBorderSnapshot(Context context) {
        return readOrbBorderFollowsWaveform(context) ? snapshot(context) : orbCustomSnapshot(context);
    }

    public static SettingsSnapshot orbCustomSnapshot(Context context) {
        try {
            return orbCustomSnapshotFromPreferences(preferencesOrNull(context));
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read orb custom waveform settings", throwable);
            return DEFAULT_ORB_CUSTOM_SNAPSHOT;
        }
    }

    static SettingsSnapshot orbCustomSnapshotFromPreferences(SharedPreferences preferences) {
        if (preferences == null) return DEFAULT_ORB_CUSTOM_SNAPSHOT;
        SettingsSnapshot cached = cachedOrbCustomSnapshot;
        if (cached != null && preferences == cachedSnapshotPrefs) return cached;
        try {
            SettingsSnapshot base = snapshotFromPreferences(preferences);
            SettingsSnapshot built = new SettingsSnapshot(
                    normalizeOrbListeningStyle(readStringPref(preferences, PREF_KEY_ORB_LISTENING_STYLE)),
                    normalizeOrbProcessingStyle(readStringPref(preferences, PREF_KEY_ORB_PROCESSING_STYLE)),
                    normalizeColorValue(readStringPref(preferences, PREF_KEY_ORB_LISTENING_COLOR)),
                    normalizeColorValue(readStringPref(preferences, PREF_KEY_ORB_PROCESSING_COLOR)),
                    base.getGlowLook(), base.getDotSpacingDp(), base.getGlowIntensity(),
                    base.getVoiceResponse(), base.isFullBarGlowEnabled());
            synchronized (SNAPSHOT_CACHE_LOCK) {
                if (preferences == cachedSnapshotPrefs) cachedOrbCustomSnapshot = built;
            }
            return built;
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to read orb custom waveform preferences", throwable);
            return DEFAULT_ORB_CUSTOM_SNAPSHOT;
        }
    }

    private static String readColorSelection(SharedPreferences prefs, String selKey, boolean orb, boolean processing) {
        if (prefs == null) return COLOR_HEX_DEFAULT;
        String stored = normalizeColorSelection(readStringPref(prefs, selKey));
        if (stored != null) return stored;
        SettingsSnapshot snap = orb ? orbCustomSnapshotFromPreferences(prefs) : snapshotFromPreferences(prefs);
        return selectionForColorValue(processing ? snap.getProcessingColorValue() : snap.getListeningColorValue());
    }

    private static String readCustomColor(SharedPreferences prefs, String key) {
        return prefs == null ? null : tryNormalizeColorHex(readStringPref(prefs, key));
    }

    public static String readOrbListeningColorSelection(SharedPreferences p) { return readColorSelection(p, PREF_KEY_ORB_LISTENING_COLOR_SELECTION, true, false); }
    public static String readOrbListeningCustomColor(SharedPreferences p) { return readCustomColor(p, PREF_KEY_ORB_LISTENING_CUSTOM_COLOR); }
    public static String readOrbProcessingColorSelection(SharedPreferences p) { return readColorSelection(p, PREF_KEY_ORB_PROCESSING_COLOR_SELECTION, true, true); }
    public static String readOrbProcessingCustomColor(SharedPreferences p) { return readCustomColor(p, PREF_KEY_ORB_PROCESSING_CUSTOM_COLOR); }
    public static String readListeningColorSelection(SharedPreferences p) { return readColorSelection(p, PREF_KEY_LISTENING_COLOR_SELECTION, false, false); }
    public static String readListeningCustomColor(SharedPreferences p) { return readCustomColor(p, PREF_KEY_LISTENING_CUSTOM_COLOR); }
    public static String readProcessingColorSelection(SharedPreferences p) { return readColorSelection(p, PREF_KEY_PROCESSING_COLOR_SELECTION, false, true); }
    public static String readProcessingCustomColor(SharedPreferences p) { return readCustomColor(p, PREF_KEY_PROCESSING_CUSTOM_COLOR); }

    public static boolean writeOrbListeningStyle(Context ctx, String style) {
        return commitPrefs(ctx, "Failed to write orb listening animation",
                e -> e.putString(PREF_KEY_ORB_LISTENING_STYLE, normalizeOrbListeningStyle(style)));
    }
    public static boolean writeOrbProcessingStyle(Context ctx, String style) {
        return commitPrefs(ctx, "Failed to write orb processing animation",
                e -> e.putString(PREF_KEY_ORB_PROCESSING_STYLE, normalizeOrbProcessingStyle(style)));
    }
    public static boolean writeListeningStyle(Context ctx, String style) {
        return commitPrefs(ctx, "Failed to write listening animation",
                e -> e.putString(PREF_KEY_LISTENING_STYLE, normalizeListeningStyle(style)));
    }
    public static boolean writeProcessingStyle(Context ctx, String style) {
        return commitPrefs(ctx, "Failed to write processing animation",
                e -> e.putString(PREF_KEY_PROCESSING_STYLE, normalizeProcessingStyle(style)));
    }
    public static boolean writeFullBarGlowEnabled(Context ctx, boolean enabled) {
        return commitPrefs(ctx, "Failed to write full-bar glow preference",
                e -> e.putBoolean(PREF_KEY_FULL_BAR_GLOW, enabled));
    }
    public static boolean writeTuning(Context ctx, String glowLook, float dotSpacingDp, float glowIntensity, float voiceResponse) {
        return commitPrefs(ctx, "Failed to write Hex tuning", e -> e
                .putString(PREF_KEY_GLOW_LOOK, normalizeGlowLook(glowLook))
                .putFloat(PREF_KEY_DOT_SPACING_DP, clampDotSpacingDp(dotSpacingDp))
                .putFloat(PREF_KEY_GLOW_INTENSITY, clampGlowIntensity(glowIntensity))
                .putFloat(PREF_KEY_VOICE_RESPONSE, clampVoiceResponse(voiceResponse)));
    }

    public static boolean writeOrbListeningColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_ORB_LISTENING_COLOR, PREF_KEY_ORB_LISTENING_COLOR_SELECTION, PREF_KEY_ORB_LISTENING_CUSTOM_COLOR, v, false); }
    public static boolean writeOrbListeningCustomColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_ORB_LISTENING_COLOR, PREF_KEY_ORB_LISTENING_COLOR_SELECTION, PREF_KEY_ORB_LISTENING_CUSTOM_COLOR, v, true); }
    public static boolean writeOrbProcessingColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_ORB_PROCESSING_COLOR, PREF_KEY_ORB_PROCESSING_COLOR_SELECTION, PREF_KEY_ORB_PROCESSING_CUSTOM_COLOR, v, false); }
    public static boolean writeOrbProcessingCustomColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_ORB_PROCESSING_COLOR, PREF_KEY_ORB_PROCESSING_COLOR_SELECTION, PREF_KEY_ORB_PROCESSING_CUSTOM_COLOR, v, true); }
    public static boolean writeListeningColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_LISTENING_COLOR, PREF_KEY_LISTENING_COLOR_SELECTION, PREF_KEY_LISTENING_CUSTOM_COLOR, v, false); }
    public static boolean writeListeningCustomColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_LISTENING_COLOR, PREF_KEY_LISTENING_COLOR_SELECTION, PREF_KEY_LISTENING_CUSTOM_COLOR, v, true); }
    public static boolean writeProcessingColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_PROCESSING_COLOR, PREF_KEY_PROCESSING_COLOR_SELECTION, PREF_KEY_PROCESSING_CUSTOM_COLOR, v, false); }
    public static boolean writeProcessingCustomColor(Context ctx, String v) { return writeColorSlot(ctx, PREF_KEY_PROCESSING_COLOR, PREF_KEY_PROCESSING_COLOR_SELECTION, PREF_KEY_PROCESSING_CUSTOM_COLOR, v, true); }

    private static boolean writeColorSlot(
            Context context, String valueKey, String selectionKey, String customKey, String rawValue, boolean forceCustom) {
        if (forceCustom) {
            String normalizedHex = tryNormalizeColorHex(rawValue);
            if (normalizedHex == null) return false;
            return commitPrefs(context, "Failed to write waveform color", e -> e
                    .putString(valueKey, normalizedHex)
                    .putString(selectionKey, COLOR_SELECTION_CUSTOM)
                    .putString(customKey, normalizedHex));
        }
        String normalized = normalizeColorValue(rawValue);
        String selection = selectionForColorValue(normalized);
        return commitPrefs(context, "Failed to write waveform color", e -> {
            e.putString(valueKey, normalized).putString(selectionKey, selection);
            if (COLOR_SELECTION_CUSTOM.equals(selection)) {
                e.putString(customKey, normalized);
            }
        });
    }

    public static String normalizeListeningStyle(String value) {
        String trimmed = value == null ? null : value.trim().toLowerCase(Locale.ROOT);
        return VALID_LISTENING_STYLES.contains(trimmed) ? trimmed : DEFAULT_LISTENING_STYLE;
    }

    public static String normalizeProcessingStyle(String value) {
        String trimmed = value == null ? null : value.trim().toLowerCase(Locale.ROOT);
        return VALID_PROCESSING_STYLES.contains(trimmed) ? trimmed : DEFAULT_PROCESSING_STYLE;
    }

    public static String normalizeOrbListeningStyle(String value) {
        return value == null ? DEFAULT_ORB_LISTENING_STYLE : normalizeListeningStyle(value);
    }

    public static String normalizeOrbProcessingStyle(String value) {
        String trimmed = value == null ? null : value.trim().toLowerCase(Locale.ROOT);
        return VALID_PROCESSING_STYLES.contains(trimmed) ? trimmed : DEFAULT_ORB_PROCESSING_STYLE;
    }

    public static String normalizeGlowLook(String value) {
        return value != null && GLOW_LOOK_IOS_HALO.equals(value.trim().toLowerCase(Locale.ROOT))
                ? GLOW_LOOK_IOS_HALO : GLOW_LOOK_STRIP;
    }

    private static float clampTenth(float value, float min, float max, float fallback) {
        return Float.isFinite(value)
                ? Math.round(RamblerWaveformPrimitives.clamp(value, min, max) * 10.0f) / 10.0f : fallback;
    }

    public static float clampDotSpacingDp(float v) { return clampTenth(v, MIN_DOT_SPACING_DP, MAX_DOT_SPACING_DP, DEFAULT_DOT_SPACING_DP); }
    public static float clampGlowIntensity(float v) { return clampTenth(v, MIN_GLOW_INTENSITY, MAX_GLOW_INTENSITY, DEFAULT_GLOW_INTENSITY); }
    public static float clampVoiceResponse(float v) { return clampTenth(v, MIN_VOICE_RESPONSE, MAX_VOICE_RESPONSE, DEFAULT_VOICE_RESPONSE); }

    public static boolean isHexDefault(String value) { return COLOR_HEX_DEFAULT.equals(normalizeColorValue(value)); }
    public static boolean isThemeAuto(String value) { return COLOR_THEME_AUTO.equals(normalizeColorValue(value)); }
    public static boolean isBrandColor(String value) { return brandIdForColor(value) != null; }

    public static boolean isBrandStyle(String style) {
        return LISTENING_LIQUID_GLASS.equals(style) || brandIdForStyle(style) != null;
    }

    public static boolean isMatrixStyle(String style) {
        return LISTENING_MATRIX_WAVE.equals(style)
                || LISTENING_MATRIX_CORNER.equals(style)
                || LISTENING_MATRIX_FRAME.equals(style)
                || LISTENING_MATRIX_DIAMOND.equals(style)
                || LISTENING_MATRIX_SPARKLE.equals(style);
    }

    public static boolean isPlasmaStyle(String style) {
        return LISTENING_PLASMA_FILAMENT.equals(style)
                || LISTENING_PLASMA_RIPPLES.equals(style)
                || LISTENING_PLASMA_HALO.equals(style)
                || LISTENING_PLASMA_VORTEX.equals(style)
                || LISTENING_PLASMA_FLARE.equals(style);
    }

    public static boolean isParticleSphereStyle(String style) {
        return LISTENING_SPHERE_FIBONACCI.equals(style)
                || LISTENING_SPHERE_MORPH.equals(style)
                || LISTENING_SPHERE_MERIDIAN.equals(style)
                || LISTENING_SPHERE_SWARM.equals(style)
                || LISTENING_SPHERE_GYRO.equals(style);
    }

    public static boolean isFullAreaStyle(String style) {
        return isMatrixStyle(style) || isPlasmaStyle(style) || isParticleSphereStyle(style);
    }

    public static int fullAreaFamilyOf(String style) {
        if (isMatrixStyle(style)) return 1;
        if (isPlasmaStyle(style)) return 2;
        if (isParticleSphereStyle(style)) return 3;
        return 0;
    }

    public static boolean applyFullAreaStyle(Context context, String style, boolean orbOnly) {
        if (context == null || !isFullAreaStyle(style)) {
            return false;
        }
        SettingsSnapshot current = orbOnly ? orbCustomSnapshot(context) : snapshot(context);
        boolean resetListenColor = isBrandColor(current.getListeningColorValue());
        boolean resetProcColor = isBrandColor(current.getProcessingColorValue());
        return commitPrefs(context, "Failed to apply full-area studio style", e -> {
            e.putBoolean(PREF_KEY_FULL_BAR_GLOW, true);
            if (orbOnly) {
                e.putString(PREF_KEY_ORB_LISTENING_STYLE, style)
                        .putString(PREF_KEY_ORB_PROCESSING_STYLE, style);
                if (resetListenColor) {
                    e.putString(PREF_KEY_ORB_LISTENING_COLOR, COLOR_HEX_DEFAULT)
                            .putString(PREF_KEY_ORB_LISTENING_COLOR_SELECTION, COLOR_HEX_DEFAULT);
                }
                if (resetProcColor) {
                    e.putString(PREF_KEY_ORB_PROCESSING_COLOR, COLOR_HEX_DEFAULT)
                            .putString(PREF_KEY_ORB_PROCESSING_COLOR_SELECTION, COLOR_HEX_DEFAULT);
                }
            } else {
                e.putString(PREF_KEY_LISTENING_STYLE, style)
                        .putString(PREF_KEY_PROCESSING_STYLE, style);
                if (resetListenColor) {
                    e.putString(PREF_KEY_LISTENING_COLOR, COLOR_HEX_DEFAULT)
                            .putString(PREF_KEY_LISTENING_COLOR_SELECTION, COLOR_HEX_DEFAULT);
                }
                if (resetProcColor) {
                    e.putString(PREF_KEY_PROCESSING_COLOR, COLOR_HEX_DEFAULT)
                            .putString(PREF_KEY_PROCESSING_COLOR_SELECTION, COLOR_HEX_DEFAULT);
                }
            }
        });
    }

    public static String brandColorForStyle(String style) {
        for (String[] row : BRAND_TABLE) {
            if (row[1].equals(style)) return row[2];
        }
        return null;
    }

    public static String brandIdForStyle(String style) {
        for (String[] row : BRAND_TABLE) {
            if (row[1].equals(style)) return row[0];
        }
        return null;
    }

    public static String brandIdForColor(String colorValue) {
        String normalized = normalizeColorValue(colorValue);
        for (String[] row : BRAND_TABLE) {
            if (row[2].equals(normalized)) return row[0];
        }
        return null;
    }

    public static String resolveEffectiveBrand(String style, String colorValue) {
        String fromColor = brandIdForColor(colorValue);
        if (fromColor != null) return fromColor;
        return isHexDefault(colorValue) ? brandIdForStyle(style) : null;
    }

    public static String detectActiveThemePack(SettingsSnapshot snap) {
        if (snap == null) return null;
        String lStyle = snap.getListeningStyle(), pStyle = snap.getProcessingStyle();
        String lBrand = resolveEffectiveBrand(lStyle, snap.getListeningColorValue());
        String pBrand = resolveEffectiveBrand(pStyle, snap.getProcessingColorValue());
        for (String[] row : BRAND_TABLE) {
            if (row[1].equals(lStyle) && row[1].equals(pStyle) && row[0].equals(lBrand) && row[0].equals(pBrand)) {
                return row[0];
            }
        }
        if (LISTENING_LIQUID_GLASS.equals(lStyle) && PROCESSING_LIQUID_GLASS.equals(pStyle)) {
            return THEME_PACK_LIQUID_GLASS;
        }
        if (LISTENING_HEX_DOT_SCOPE.equals(lStyle)
                && (PROCESSING_FLOW.equals(pStyle) || PROCESSING_COMET_ORBIT.equals(pStyle))
                && isHexDefault(snap.getListeningColorValue()) && isHexDefault(snap.getProcessingColorValue())) {
            return THEME_PACK_HEX;
        }
        return null;
    }

    public static boolean applyThemePack(Context context, String packId, boolean orbOnly) {
        String listening = null, processing = null, color = null, glowLook = GLOW_LOOK_IOS_HALO;
        for (String[] row : BRAND_TABLE) {
            if (row[0].equals(packId)) {
                listening = processing = row[1];
                color = row[2];
                break;
            }
        }
        if (listening == null) {
            if (THEME_PACK_LIQUID_GLASS.equals(packId)) {
                listening = LISTENING_LIQUID_GLASS;
                processing = PROCESSING_LIQUID_GLASS;
                color = COLOR_THEME_AUTO;
            } else if (THEME_PACK_HEX.equals(packId)) {
                listening = LISTENING_HEX_DOT_SCOPE;
                processing = orbOnly ? DEFAULT_ORB_PROCESSING_STYLE : DEFAULT_PROCESSING_STYLE;
                color = COLOR_HEX_DEFAULT;
                glowLook = DEFAULT_GLOW_LOOK;
            } else {
                return false;
            }
        }
        final String fListen = listening, fProc = processing, fColor = color, fGlow = glowLook;
        return commitPrefs(context, "Failed to apply AI brand theme pack", e -> {
            if (orbOnly) {
                e.putString(PREF_KEY_ORB_LISTENING_STYLE, fListen)
                        .putString(PREF_KEY_ORB_PROCESSING_STYLE, fProc)
                        .putString(PREF_KEY_ORB_LISTENING_COLOR, fColor)
                        .putString(PREF_KEY_ORB_LISTENING_COLOR_SELECTION, fColor)
                        .putString(PREF_KEY_ORB_PROCESSING_COLOR, fColor)
                        .putString(PREF_KEY_ORB_PROCESSING_COLOR_SELECTION, fColor);
            } else {
                e.putString(PREF_KEY_LISTENING_STYLE, fListen)
                        .putString(PREF_KEY_PROCESSING_STYLE, fProc)
                        .putString(PREF_KEY_LISTENING_COLOR, fColor)
                        .putString(PREF_KEY_LISTENING_COLOR_SELECTION, fColor)
                        .putString(PREF_KEY_PROCESSING_COLOR, fColor)
                        .putString(PREF_KEY_PROCESSING_COLOR_SELECTION, fColor)
                        .putString(PREF_KEY_GLOW_LOOK, fGlow);
            }
        });
    }

    private static String matchNamedColorToken(String trimmed) {
        if (COLOR_HEX_DEFAULT.equalsIgnoreCase(trimmed)) return COLOR_HEX_DEFAULT;
        if (COLOR_THEME_AUTO.equalsIgnoreCase(trimmed)) return COLOR_THEME_AUTO;
        for (String[] row : BRAND_TABLE) {
            if (row[2].equalsIgnoreCase(trimmed)) return row[2];
        }
        return null;
    }

    public static String normalizeColorValue(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) return COLOR_HEX_DEFAULT;
        String token = matchNamedColorToken(trimmed);
        if (token != null) return token;
        String hex = tryNormalizeColorHex(trimmed);
        return hex != null ? hex : COLOR_HEX_DEFAULT;
    }

    public static String tryNormalizeColorHex(String value) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.startsWith("#")) normalized = normalized.substring(1);
        if ((normalized.length() != 6 && normalized.length() != 8) || !normalized.matches("[0-9a-fA-F]+")) {
            return null;
        }
        return "#" + normalized.toUpperCase(Locale.ROOT);
    }

    public static Integer tryParseArgb(String value) {
        String hex = tryNormalizeColorHex(value);
        if (hex == null) return null;
        try {
            return Integer.valueOf(Color.parseColor(hex));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String normalizeColorSelection(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        if (COLOR_SELECTION_CUSTOM.equalsIgnoreCase(trimmed)) return COLOR_SELECTION_CUSTOM;
        String token = matchNamedColorToken(trimmed);
        if (token != null) return token;
        String hex = tryNormalizeColorHex(trimmed);
        return PRESET_COLORS.contains(hex) ? hex : null;
    }

    private static String selectionForColorValue(String value) {
        if (isHexDefault(value)) return COLOR_HEX_DEFAULT;
        if (isThemeAuto(value)) return COLOR_THEME_AUTO;
        if (isBrandColor(value)) return normalizeColorValue(value);
        return PRESET_COLORS.contains(value) ? value : COLOR_SELECTION_CUSTOM;
    }
}
