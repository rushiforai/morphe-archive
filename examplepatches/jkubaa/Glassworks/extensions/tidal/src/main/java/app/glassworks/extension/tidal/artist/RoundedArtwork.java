package app.glassworks.extension.tidal.artist;

import app.glassworks.extension.tidal.settings.GlassworksSettings;

/**
 * Rounder corners for track, album and playlist artwork in TIDAL's Compose screens, as in the
 * concept. TIDAL clips artwork to {@code RoundedCornerShape(4.dp)} (its smallest corner radius
 * token). The "Rounded artwork" patch passes the size and the radius of each artwork composable
 * through here, and the radius grows with the artwork: about 6dp for list thumbnails, up to 16dp
 * for large covers.
 */
@SuppressWarnings("unused")
public final class RoundedArtwork {

    /** Radius as a fraction of the artwork's size. */
    private static final float RADIUS_FRACTION = 0.09f;
    private static final float MIN_RADIUS_DP = 6f;
    private static final float MAX_RADIUS_DP = 16f;
    /** Radius when the artwork's size is not known (it fills its cell), in dp. */
    private static final float DEFAULT_RADIUS_DP = 10f;
    /** Only TIDAL's small radii are replaced; 0 (square) and larger ones are left as they are. */
    private static final float SMALL_MIN_DP = 2f;
    private static final float SMALL_MAX_DP = 6f;

    /** The size of the artwork being composed, in dp, or 0 if unknown. Main thread only. */
    private static float lastSizeDp;

    private RoundedArtwork() {
    }

    /** Called with the size of an artwork composable's {@code Modifier.size(...)}; returns it unchanged. */
    public static float size(float sizeDp) {
        lastSizeDp = sizeDp;
        return sizeDp;
    }

    /** Replaces the corner radius of an artwork composable's {@code RoundedCornerShape(...)}. */
    public static float radius(float radiusDp) {
        float size = lastSizeDp;
        lastSizeDp = 0f;
        if (!GlassworksSettings.isRoundedArtwork() || radiusDp < SMALL_MIN_DP || radiusDp > SMALL_MAX_DP) {
            return radiusDp;
        }
        if (size <= 0f || Float.isNaN(size) || Float.isInfinite(size)) {
            return DEFAULT_RADIUS_DP;
        }
        return Math.max(MIN_RADIUS_DP, Math.min(MAX_RADIUS_DP, size * RADIUS_FRACTION));
    }
}
