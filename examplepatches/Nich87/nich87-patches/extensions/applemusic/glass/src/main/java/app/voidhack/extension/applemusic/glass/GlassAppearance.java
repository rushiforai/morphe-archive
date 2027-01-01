package app.voidhack.extension.applemusic.glass;

/** The midpoints reproduce the original optics, independent of surface size and theme. */
final class GlassAppearance {
    static final int DEFAULT = 50;

    final int blur;
    final int opacity;
    final float blurScale;
    final float tint;

    GlassAppearance(int blur, int opacity) {
        this.blur = Math.max(0, Math.min(100, blur));
        this.opacity = Math.max(0, Math.min(100, opacity));
        float strength = this.blur / (float) DEFAULT;
        blurScale = strength * strength;
        tint = (this.opacity - DEFAULT) / (float) DEFAULT;
    }

    // Match the fill, ambient bleed and drop shadow in GlassShaders. The face
    // sampling radius is always smaller than the blur fill.
    float maxRadius(float sizeDp, float texelScale) {
        float fill = Math.max(12f, Math.min(28f, 0.45f * sizeDp));
        float bleed = sizeDp > 48f ? Math.min(0.7f * sizeDp, 160f) * 0.25f : 0f;
        float shadow = sizeDp > 48f ? 8f : 0f;
        return Math.max(Math.max(fill, bleed) * blurScale, shadow) * texelScale;
    }
}
