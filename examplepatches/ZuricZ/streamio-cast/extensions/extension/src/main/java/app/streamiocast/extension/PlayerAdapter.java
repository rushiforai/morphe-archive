package app.streamiocast.extension;

/**
 * Controls the player inside Stremio that is playing the stream, so the cast button can hand the
 * position over and pause it, and take the position back when casting ends.
 */
interface PlayerAdapter {
    /** @return The playback position in ms, or -1 if unknown. */
    long positionMs();

    void pause();

    void play();

    void seekTo(long positionMs);

    /** @return Whether the player was released, so its stream is no longer on screen. */
    boolean isReleased();

    /** @return Whether this adapter controls {@code player}, the object a library hook reports. */
    boolean owns(Object player);

    /** @return The subtitle on screen with a link the Chromecast can load, or null. */
    default StremioPlayer.Subtitle subtitle() {
        return null;
    }
}
