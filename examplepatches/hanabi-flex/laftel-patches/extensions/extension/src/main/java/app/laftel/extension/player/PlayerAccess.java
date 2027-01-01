package app.laftel.extension.player;

/**
 * Implemented on {@code net.laftel.player.LaftelPlayerView} by the player overlay patch
 * (addPatchInterface). The extension casts the player view to this interface instead of using
 * reflection on obfuscated Media3 classes.
 */
public interface PlayerAccess {

    /** Current playback position in ms, as the app reports it to JS (Media3 current position). */
    long patch_getPositionMs();

    /** Duration in ms, or a negative value (Media3 TIME_UNSET) when unknown. */
    long patch_getDurationMs();

    /** The app's own seek, the same one JS calls ({@code seekTo(ms)}). Main thread only. */
    void patch_seekToMs(double positionMs);

    /** The playback rate that JS last set ({@code PlaybackConfig.playbackRate}). */
    double patch_getPlaybackRate();

    /**
     * Whether the OS media controls are on ({@code PlaybackConfig.osMediaControls}). JS turns them off
     * only for the premiere (같이보기) and live TV players, which do not offer seeking; VOD episodes
     * keep the default, true.
     */
    boolean patch_hasOsMediaControls();

    /**
     * Whether JS allows picture-in-picture ({@code PlaybackConfig.pipEnabled}). Among the players
     * without OS media controls it is on for live TV and off for the premiere (literals in both bundles).
     */
    boolean patch_isPipEnabled();

    /** The quality that JS last set ({@code PlaybackConfig.quality}): "auto", a height label, or null. */
    String patch_getQuality();
}
