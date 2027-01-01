package app.voidhack.extension.applemusic.glass;

/** Geometry and opacity for one frame of the native sheet slide. */
final class GlassPlayerMorph {
    private static final float GLASS_FADE_END = 0.28f;

    private boolean closing;
    private float previous;
    private float approach;
    private long approachTime;
    float returnStrength;

    // Include the drag before release. The compact scroller can cover the last
    // fifth quickly even when the finger was moving slowly.
    boolean trackReturn(float progress, long now, boolean enabled) {
        if (!enabled || progress >= 1f) {
            closing = enabled && progress >= 1f;
            returnStrength = 0f;
        } else if (progress > previous) {
            // A second tap can reopen the sheet while the cover is still
            // settling. Blend the remaining dip into the upward travel.
            closing = false;
            returnStrength = Math.min(returnStrength, 1f - smoothStep(progress / 0.12f));
        }
        previous = progress;
        if (!closing) return false;
        if (progress >= 0.32f) {
            approach = progress;
            approachTime = now;
        }
        if (progress > 0.04f) return false;
        closing = false;
        long elapsed = now - approachTime;
        if (progress <= 0f || approach >= 1f || elapsed <= 0) return false;
        float velocity = (approach - progress) * 1000f / elapsed;
        returnStrength = smoothStep((velocity - 1.1f) / 1.1f);
        return returnStrength > 0f;
    }

    // Zero slope at both ends keeps the native velocity at entry. The artwork
    // peaks at 1/3 of the return and the pill at 1/2, as in the 96 px reference.
    static float pillDip(float t) {
        float shape = 4f * t * (1f - t);
        return (9f / 96f) * shape * shape;
    }

    static float artworkDip(float t) {
        float shape = 6.75f * t * (1f - t) * (1f - t);
        return (20f / 96f) * shape * shape;
    }

    static float grabberAlpha(float slide) {
        return smoothStep((slide - 0.5f) * 2f);
    }

    int left;
    int top;
    int right;
    int bottom;
    float radius;
    int miniAlpha;
    int glassAlpha;
    int sheetFill;
    int metadataAlpha;

    static float progressAt(int top, int expandedTop, int collapsedTop) {
        if (expandedTop >= collapsedTop) return 0f;
        return Math.max(0f, Math.min(1f, (float) (collapsedTop - top) / (collapsedTop - expandedTop)));
    }

    static boolean isIntermediate(float progress) {
        return progress > 0f && progress < 1f;
    }

    boolean update(float progress, boolean animate, int miniLeft, int miniTop, int miniRight,
                   int miniBottom, int width, int height) {
        boolean moving = animate && isIntermediate(progress) && miniLeft < miniRight
                && miniTop < miniBottom && width > 0 && height > 0;
        miniAlpha = moving || progress >= 1f ? 0 : 255;
        glassAlpha = moving ? Math.round(255f * (1f - smoothStep(progress / GLASS_FADE_END))) : 0;
        sheetFill = moving ? Math.round(255f * (1f - smoothStep((progress - 0.55f) / 0.45f))) : 0;
        metadataAlpha = Math.round(255f * smoothStep(progress));
        if (moving) {
            left = Math.round(mix(miniLeft, 0f, progress));
            top = Math.round(mix(miniTop, 0f, progress));
            right = Math.round(mix(miniRight, width, progress));
            bottom = Math.round(mix(miniBottom, height, progress));
            radius = Math.min(miniRight - miniLeft, miniBottom - miniTop) * 0.5f * (1f - progress);
        }
        return moving;
    }

    void useNativeBlur(int miniBottom, int miniHeight) {
        // The native blur is behind the sheet. Fade the fill in over it, unlike
        // the refractive surface which draws above an already opaque fill.
        sheetFill = 255 - glassAlpha;
        // Lift the pill before stretching it. Rejoin the regular sheet travel
        // with the same velocity after one pill height.
        int growth = bottom - miniBottom;
        if (growth > 0 && growth < miniHeight) {
            float remaining = 1f - (float) growth / miniHeight;
            bottom -= Math.round(growth * remaining * remaining);
        }
    }

    static float smoothStep(float progress) {
        float t = Math.max(0f, Math.min(1f, progress));
        return t * t * (3f - 2f * t);
    }

    private static float mix(float start, float end, float progress) {
        return start + (end - start) * progress;
    }
}
