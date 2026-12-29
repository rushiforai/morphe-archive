package dev.materialtidal.extension.tidal.smartdj;

import dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Pure-Java configuration holder for the Smart DJ transitions (AutoMix) patch.
 *
 * <p>Patch-time options override {@code default*()} getters via {@code returnEarly(...)} in
 * {@code SmartDjCrossfadePatch}. Runtime getters consult {@link PatchSettingsPrefs} so settings
 * can be tweaked live inside Settings → MaterialTidal → Smart DJ without re-patching.
 */
@SuppressWarnings("unused")
public final class SmartDjConfig {

    public static final int STYLE_AUTO = 0;
    public static final int STYLE_BASS_SWAP = 1;
    public static final int STYLE_FILTER_SWEEP = 2;
    public static final int STYLE_ECHO_OUT = 3;

    public static final int STEM_MODE_OFF = 0;
    public static final int STEM_MODE_DSP_VOCAL = 1;
    public static final int STEM_MODE_LOCAL_AI = 2;

    public static final int MIN_DURATION_SECONDS = 3;
    public static final int MAX_DURATION_SECONDS = 12;

    private SmartDjConfig() {
    }

    // ---- Patch-time default getters (replaced via returnEarly in SmartDjCrossfadePatch) ----

    public static boolean defaultSmartDjEnabled() {
        return true;
    }

    public static int defaultMixStyle() {
        return STYLE_AUTO;
    }

    public static int defaultBaseDurationSeconds() {
        return 8;
    }

    public static boolean defaultBassSwapDspEnabled() {
        return true;
    }

    public static boolean defaultSilenceTrimEnabled() {
        return true;
    }

    public static boolean defaultPreserveGaplessAlbums() {
        return true;
    }

    public static boolean defaultBeatKeyEngineEnabled() {
        return false;
    }

    public static boolean defaultTempoSyncEnabled() {
        return false;
    }

    public static int defaultStemIsolationMode() {
        return STEM_MODE_OFF;
    }

    public static String defaultLocalStemServerUrl() {
        return "";
    }

    // ---- Runtime getters (pure-JVM safe) ----

    public static boolean isSmartDjEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SMART_DJ_ENABLED,
                defaultSmartDjEnabled()
        );
    }

    public static boolean isSmartDjActive() {
        return MaterialYouConfig.isSmartDjPatchInstalled() && isSmartDjEnabled();
    }

    public static int getMixStyle() {
        return clampStyle(PatchSettingsPrefs.getInt(
                PatchSettingsPrefs.OPT_SMART_DJ_STYLE,
                defaultMixStyle()
        ));
    }

    public static int getBaseDurationSeconds() {
        return clampDurationSeconds(PatchSettingsPrefs.getInt(
                PatchSettingsPrefs.OPT_SMART_DJ_DURATION,
                defaultBaseDurationSeconds()
        ));
    }

    public static boolean isBassSwapDspEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SMART_DJ_BASS_SWAP,
                defaultBassSwapDspEnabled()
        );
    }

    public static boolean isSilenceTrimEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SMART_DJ_SILENCE_TRIM,
                defaultSilenceTrimEnabled()
        );
    }

    public static boolean isPreserveGaplessAlbums() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SMART_DJ_GAPLESS_ALBUMS,
                defaultPreserveGaplessAlbums()
        );
    }

    public static boolean isBeatKeyEngineEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SMART_DJ_BEAT_KEY,
                defaultBeatKeyEngineEnabled()
        );
    }

    public static boolean isTempoSyncEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SMART_DJ_TEMPO_SYNC,
                defaultTempoSyncEnabled()
        );
    }

    public static int getStemIsolationMode() {
        return clampStemMode(PatchSettingsPrefs.getInt(
                PatchSettingsPrefs.OPT_SMART_DJ_STEM_MODE,
                defaultStemIsolationMode()
        ));
    }

    public static String getLocalStemServerUrl() {
        String raw = PatchSettingsPrefs.getString(
                PatchSettingsPrefs.OPT_SMART_DJ_STEM_URL,
                defaultLocalStemServerUrl()
        );
        return raw != null ? raw.trim() : "";
    }

    public static int clampStyle(int style) {
        if (style < STYLE_AUTO) {
            return STYLE_AUTO;
        }
        if (style > STYLE_ECHO_OUT) {
            return STYLE_ECHO_OUT;
        }
        return style;
    }

    public static int clampDurationSeconds(int seconds) {
        if (seconds < MIN_DURATION_SECONDS) {
            return MIN_DURATION_SECONDS;
        }
        if (seconds > MAX_DURATION_SECONDS) {
            return MAX_DURATION_SECONDS;
        }
        return seconds;
    }

    public static int clampStemMode(int mode) {
        if (mode < STEM_MODE_OFF) {
            return STEM_MODE_OFF;
        }
        if (mode > STEM_MODE_LOCAL_AI) {
            return STEM_MODE_LOCAL_AI;
        }
        return mode;
    }

    public static String getStyleLabel(int style, boolean de) {
        switch (clampStyle(style)) {
            case STYLE_BASS_SWAP:
                return "Bass-Swap";
            case STYLE_FILTER_SWEEP:
                return de ? "Filter-Sweep" : "Filter Sweep";
            case STYLE_ECHO_OUT:
                return "Echo-Out";
            case STYLE_AUTO:
            default:
                return "Auto";
        }
    }
}
