package app.voidhack.extension.applemusic.quality;

import android.content.Context;
import android.content.SharedPreferences;

public final class PlaybackQualitySwitch {
    static final int DEFAULT = 0;
    static final int BEST_QUALITY = 1;
    static final int ATMOS = 2;
    static final int BINAURAL = 3;

    private static final String MODE_KEY = "mode";
    private static SharedPreferences preferences;
    private static volatile int mode;

    private PlaybackQualitySwitch() {}

    public static void initialize(Context context) {
        preferences = context.getSharedPreferences("voidhack_playback_quality", Context.MODE_PRIVATE);
        mode = preferences.getInt(MODE_KEY, DEFAULT);
        SpatialRenditions.initialize(preferences);
    }

    public static int mode() {
        return mode;
    }

    static void select(int selection) {
        if (selection == mode) return;
        mode = selection;
        preferences.edit().putInt(MODE_KEY, selection).apply();
        AudioQualityController.requestQualityEntryRefresh();
        notifyAudioQualityChanged();
    }

    // The app stores the native variant index in the downloaded HLS metadata.
    public static boolean shouldStreamInstead(int downloadVariant) {
        return switch (mode) {
            case BEST_QUALITY -> downloadVariant != AudioQualityModels.VARIANT_HI_RES_LOSSLESS;
            case BINAURAL -> true; // Download metadata does not identify the headphone mix.
            case ATMOS -> downloadVariant != AudioQualityModels.VARIANT_DOLBY_ATMOS
                    && isDolbyAtmosAvailable();
            default -> false;
        };
    }

    // These methods are wired to Apple Music by PlaybackQualitySwitchPatch.
    static boolean isDolbyAtmosAvailable() {
        return false;
    }

    private static void notifyAudioQualityChanged() {
    }
}
