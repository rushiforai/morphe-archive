package app.template.extension.shared.settings;

/**
 * Per-app visual identity for the native Morphe settings surface.
 *
 * <p>Every patched app overrides {@code MorpheSettingsActivity#theme()} with the
 * palette it actually uses, so the screen reads as part of that app instead of
 * a generic Morphe page. The values are taken from the app's own design tokens
 * (JS theme modules for React Native apps, resources for native apps).</p>
 */
public final class MorpheTheme {
    /** Page background behind the cards. */
    public final int background;
    /** Card / row surface. */
    public final int surface;
    /** Accent used by switches, links and primary buttons. */
    public final int accent;
    /** Text/icon colour drawn on top of the accent colour. */
    public final int onAccent;
    /** Primary text colour. */
    public final int textPrimary;
    /** Secondary text colour (summaries, section labels). */
    public final int textSecondary;

    public MorpheTheme(int background, int surface, int accent, int onAccent,
                       int textPrimary, int textSecondary) {
        this.background = background;
        this.surface = surface;
        this.accent = accent;
        this.onAccent = onAccent;
        this.textPrimary = textPrimary;
        this.textSecondary = textSecondary;
    }

    /**
     * Neutral fallback for apps that have not declared a palette yet. Apps that
     * care about their own identity override {@code theme()}.
     */
    public static MorpheTheme neutral() {
        return new MorpheTheme(
                0xFF15171C, // background
                0xFF23272F, // surface
                0xFF6E8BFF, // accent
                0xFF10131A, // on accent
                0xFFF2F4F8, // primary text
                0xFF9AA3AF); // secondary text
    }
}
