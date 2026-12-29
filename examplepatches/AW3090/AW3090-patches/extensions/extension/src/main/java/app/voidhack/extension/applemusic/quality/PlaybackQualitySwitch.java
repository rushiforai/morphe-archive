package app.voidhack.extension.applemusic.quality;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;

public final class PlaybackQualitySwitch {
    static final int DEFAULT = 0;
    static final int BEST_QUALITY = 1;
    static final int ATMOS = 2;
    static final int BINAURAL = 3;

    private static final String MODE_KEY = "mode";
    private static SharedPreferences preferences;
    private static volatile int mode;
    private static Context app;

    private PlaybackQualitySwitch() {}

    public static void initialize(Context context) {
        app = context.getApplicationContext();
        preferences = context.getSharedPreferences("voidhack_playback_quality", Context.MODE_PRIVATE);
        mode = preferences.getInt(MODE_KEY, DEFAULT);
        SpatialRenditions.initialize(preferences);
    }

    public static int mode() {
        return mode;
    }

    /** Trên dữ liệu di động thì để app tự theo cài đặt chất lượng của người dùng. */
    public static int qualityMode() {
        return mode == DEFAULT || onCellular() ? DEFAULT : mode;
    }

    private static boolean onCellular() {
        if (app == null) return false;
        ConnectivityManager manager = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkCapabilities network = manager.getNetworkCapabilities(manager.getActiveNetwork());
        return network != null && network.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
    }

    static boolean downsampling() {
        return preferences != null && preferences.getBoolean("downsample", false);
    }

    static void setDownsampling(boolean on) {
        preferences.edit().putBoolean("downsample", on).apply();
        AudioQualityController.requestQualityEntryRefresh();
    }

    /**
     * Cho phép giảm mẫu: loại các luồng ALAC có tần số mẫu cao hơn mức thiết bị đầu ra xử lý được,
     * để app chọn luồng cao nhất còn lại. Không bao giờ loại dưới 48 kHz (mức Lossless cơ bản).
     */
    public static boolean exceedsOutput(int sampleRateHz) {
        if (app == null || sampleRateHz <= 48000 || !downsampling()) return false;
        int max = AudioQualityMonitor.outputMaxRateHz(app);
        return max > 0 && sampleRateHz > Math.max(max, 48000);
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
        return switch (qualityMode()) {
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
