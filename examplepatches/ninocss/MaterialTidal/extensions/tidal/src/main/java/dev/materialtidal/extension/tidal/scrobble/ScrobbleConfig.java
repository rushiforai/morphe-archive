package dev.materialtidal.extension.tidal.scrobble;

import dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs;

/**
 * Runtime configuration for the built-in Last.fm &amp; ListenBrainz scrobbling patch.
 *
 * <p>Patch-time option values are written into {@code isPatchInstalled()} and {@code default*()}
 * via {@code returnEarly(...)}. Public getters consult {@link PatchSettingsPrefs} so users can
 * adjust scrobbling live in Settings &rarr; MaterialTidal &rarr; Scrobbling.
 */
@SuppressWarnings("unused")
public final class ScrobbleConfig {

    public static final String DEFAULT_LISTENBRAINZ_URL = "https://api.listenbrainz.org";

    private ScrobbleConfig() {
    }

    public static boolean isPatchInstalled() {
        return false;
    }

    public static boolean defaultScrobbleEnabled() {
        return true;
    }

    public static boolean defaultNowPlayingEnabled() {
        return true;
    }

    public static int defaultThresholdPercent() {
        return 50;
    }

    public static boolean defaultLastFmEnabled() {
        return false;
    }

    public static boolean defaultListenBrainzEnabled() {
        return false;
    }

    public static String defaultListenBrainzUrl() {
        return DEFAULT_LISTENBRAINZ_URL;
    }

    public static boolean isScrobbleEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SCROBBLE_ENABLED,
                defaultScrobbleEnabled()
        );
    }

    public static boolean isNowPlayingEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SCROBBLE_NOW_PLAYING,
                defaultNowPlayingEnabled()
        );
    }

    public static int getThresholdPercent() {
        int raw = PatchSettingsPrefs.getInt(
                PatchSettingsPrefs.OPT_SCROBBLE_THRESHOLD_PERCENT,
                defaultThresholdPercent()
        );
        if (raw < 25) return 25;
        if (raw > 95) return 95;
        return raw;
    }

    public static boolean isLastFmEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SCROBBLE_LASTFM_ENABLED,
                defaultLastFmEnabled()
        );
    }

    public static boolean isListenBrainzEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_SCROBBLE_LISTENBRAINZ_ENABLED,
                defaultListenBrainzEnabled()
        );
    }

    public static String getListenBrainzUrl() {
        String url = PatchSettingsPrefs.getString(
                PatchSettingsPrefs.OPT_SCROBBLE_LISTENBRAINZ_URL,
                defaultListenBrainzUrl()
        );
        if (url == null || url.trim().isEmpty()) {
            return DEFAULT_LISTENBRAINZ_URL;
        }
        String clean = url.trim();
        while (clean.endsWith("/")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        return clean.isEmpty() ? DEFAULT_LISTENBRAINZ_URL : clean;
    }
}
