package app.laftel.extension.player;

/**
 * Implemented on {@code net.laftel.player.PlaybackSource} by the Playback bookmarks patch
 * (addPatchInterface), so the extension reads the ids without reflection.
 */
public interface PlaybackSourceAccess {

    /** The id of the item JS loads into the player (not null). */
    String patch_getItemId();

    /** The content id JS passes along, or null. */
    String patch_getContentId();
}
