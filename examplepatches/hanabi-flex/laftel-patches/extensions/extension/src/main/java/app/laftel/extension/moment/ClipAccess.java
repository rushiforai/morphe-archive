package app.laftel.extension.moment;

/**
 * Implemented on {@code net.laftel.player.LaftelClipView} by the Moment trim buttons patch
 * (addPatchInterface), so the extension seeks the moment editor's preview without reflection.
 */
public interface ClipAccess {

    /** The clip view's own seek, the one JS {@code ref.seekTo(ms)} reaches (ms of the source). */
    void patch_seekToMs(double ms);

    /** The {@code paused} prop as JS last set it. */
    boolean patch_isPaused();

    /** A seek whose {@code onSeekSettled} event is not sent yet ({@code pendingSeekSettleMs != null}). */
    boolean patch_hasPendingSeek();
}
