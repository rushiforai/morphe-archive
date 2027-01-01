package app.voidhack.extension.applemusic.quality;

import android.content.Context;
import android.content.SharedPreferences;

public final class PlaybackQualitySwitch {
    static final int DEFAULT = PlaybackQualityPolicy.DEFAULT;
    static final int BEST_QUALITY = PlaybackQualityPolicy.BEST_QUALITY;
    static final int ATMOS = PlaybackQualityPolicy.ATMOS;
    static final int BINAURAL = PlaybackQualityPolicy.BINAURAL;

    private static final String MODE_KEY = "mode";
    private static final String APP_CAP = "respect_app_cap";
    private static final String OUTPUT_RATE = "match_output_sample_rate";
    private static final PlaybackQualityPolicy.Selection selection = new PlaybackQualityPolicy.Selection();
    private static final PlaybackQualityPolicy.PeriodSources periods = new PlaybackQualityPolicy.PeriodSources();
    private static SharedPreferences preferences;
    private static Context app;
    private static volatile PlaybackQualityPolicy policy = new PlaybackQualityPolicy(DEFAULT, false, false);

    private PlaybackQualitySwitch() {}

    public static void initialize(Context context) {
        app = context.getApplicationContext();
        preferences = context.getSharedPreferences("voidhack_playback_quality", Context.MODE_PRIVATE);
        policy = new PlaybackQualityPolicy(preferences.getInt(MODE_KEY, DEFAULT),
                preferences.getBoolean(APP_CAP, false), preferences.getBoolean(OUTPUT_RATE, false));
        if (policy.matchOutputSampleRate) AudioQualityMonitor.setOutputRateMonitoring(app, true);
        SpatialRenditions.initialize(preferences);
    }

    public static int mode() {
        return policy.mode;
    }

    public static int configuration() {
        return selection.configuration(policy);
    }

    public static void onPlaybackState(int state) {
        // Keep the applied cap across buffering and sink replacement. Forget it on idle or end.
        if (state == 1 || state == 4) selection.reset();
    }

    static void onOutputRouteChanged() {
        PlaybackQualityPolicy current = policy;
        if (current.matchOutputSampleRate && selection.appliedCap() >= 0
                && selection.routeChanged(current, AudioQualityMonitor.outputMaxRateHz(app))) {
            notifyAudioQualityChanged();
        }
    }

    public static boolean overrideAppQuality() {
        return policy.overrideAppQuality();
    }

    public static int selectedDownloadType(int metadataType, boolean downloaded) {
        return policy.selectedDownloadType(metadataType, downloaded);
    }

    static PlaybackQualityPolicy currentPolicy() {
        return policy;
    }

    public static boolean respectAppCap() {
        return policy.respectAppCap;
    }

    static boolean matchOutputSampleRate() {
        return policy.matchOutputSampleRate;
    }

    static void setRespectAppCap(boolean enabled) {
        update(new PlaybackQualityPolicy(mode(), enabled, matchOutputSampleRate()));
    }

    static void setMatchOutputSampleRate(boolean enabled) {
        update(new PlaybackQualityPolicy(mode(), respectAppCap(), enabled));
    }

    static void select(int selection) {
        update(new PlaybackQualityPolicy(selection, respectAppCap(), matchOutputSampleRate()));
    }

    private static void update(PlaybackQualityPolicy next) {
        if (next.configuration() == policy.configuration()) return;
        boolean monitoringChanged = next.matchOutputSampleRate != policy.matchOutputSampleRate;
        selection.reset();
        policy = next;
        if (monitoringChanged) AudioQualityMonitor.setOutputRateMonitoring(app, next.matchOutputSampleRate);
        preferences.edit().putInt(MODE_KEY, next.mode).putBoolean(APP_CAP, next.respectAppCap)
                .putBoolean(OUTPUT_RATE, next.matchOutputSampleRate).apply();
        AudioQualityController.requestQualityEntryRefresh();
        notifyAudioQualityChanged();
    }

    static int outputLimit(PlaybackQualityPolicy current) {
        if (!current.matchOutputSampleRate || app == null) return 0;
        int cap = selection.appliedCap();
        return cap >= 0 ? cap : AudioQualityMonitor.outputMaxRateHz(app);
    }

    public static PlaybackQualityPolicy.TrackFilter trackFilter(Object playerContext, boolean downloaded,
                                                                int[][] support) {
        PlaybackQualityPolicy current = policy;
        if (downloaded || support.length == 0) return null;
        int output = outputLimit(current);
        selection.selected(current, output);
        return current.trackFilter(downloaded, support, current.respectAppCap ? stereoVariant(playerContext) : 0, output);
    }

    public static void recordPeriodSource(Object periodId, boolean downloaded) {
        periods.record(periodId, downloaded);
    }

    public static boolean isDownloadedPeriod(Object periodId) {
        return periods.isDownloaded(periodId);
    }

    // The app stores the native variant index in the downloaded HLS metadata.
    public static boolean shouldStreamInstead(int downloadVariant, Object playerContext) {
        PlaybackQualityPolicy current = policy;
        int appVariant = current.respectAppCap && current.mode == BEST_QUALITY ? stereoVariant(playerContext) : 0;
        int output = 0;
        if (current.usesOutputForDownload(downloadVariant, appVariant)) {
            output = outputLimit(current);
            selection.selected(current, output);
        }
        return current.shouldStreamInstead(downloadVariant, appVariant, output,
                current.mode == ATMOS && isDolbyAtmosAvailable());
    }

    // These methods are wired to Apple Music by PlaybackQualitySwitchPatch.
    static int stereoVariant(Object playerContext) {
        return AudioQualityModels.VARIANT_UNKNOWN;
    }

    static boolean isDolbyAtmosAvailable() {
        return false;
    }

    private static void notifyAudioQualityChanged() {
    }
}
