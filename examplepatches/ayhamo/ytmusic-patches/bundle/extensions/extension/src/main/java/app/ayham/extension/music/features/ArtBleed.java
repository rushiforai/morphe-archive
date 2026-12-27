package app.ayham.extension.music.features;

/** How far the full-screen art zooms the cover (adapted from Metrolist's FullscreenArtworkBleed.kt). */
final class ArtBleed {
    /** The cover reaches this share of the player's height, cropping its sides, within MAX_COVER_ZOOM. */
    static final float COVER_HEIGHT_FRACTION = 0.6f, MAX_COVER_ZOOM = 1.6f;

    private ArtBleed() {
    }

    /** The zoomed cover's width: its height (width x aspect) made 60% of the player's, 1 to 1.6 times the screen's width. */
    static int containerWidth(int viewportW, int viewportH, float aspect) {
        return Math.round(viewportW * coverZoom(viewportW, viewportH, aspect));
    }

    static float coverZoom(int viewportW, int viewportH, float aspect) {
        float coverHeight = viewportW * aspect;
        return Math.max(1f, Math.min(MAX_COVER_ZOOM, viewportH * COVER_HEIGHT_FRACTION / coverHeight));
    }
}
