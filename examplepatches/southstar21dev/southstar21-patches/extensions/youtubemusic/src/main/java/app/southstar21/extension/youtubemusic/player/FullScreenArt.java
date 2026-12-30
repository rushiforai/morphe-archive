package app.southstar21.extension.youtubemusic.player;

import android.view.View;

/**
 * How far the full player shows the album art across the whole top of the screen, a look YouTube
 * Music gives some accounts: 1 for that, 0 for the framed cover, and in between while a tap on the
 * art turns one into the other or the player slides. YouTube Music shades the art through two views
 * it only shows with that look, and fades them by exactly this.
 */
public final class FullScreenArt {
    private FullScreenArt() {
    }

    /** From {@code player_page_scrim_top}, the shade over the art's top; 0 without it. */
    public static float amount(View scrimTop) {
        if (scrimTop == null || scrimTop.getVisibility() != View.VISIBLE || scrimTop.getHeight() == 0) return 0f;
        return Math.max(0f, Math.min(1f, scrimTop.getAlpha()));
    }
}
