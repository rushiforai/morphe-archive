package app.southstar21.extension.youtube;

/** What a color looks like. */
public final class Colors {
    private Colors() {
    }

    /** Whether a color is on the light side. */
    public static boolean light(int color) {
        return (color >> 16 & 0xFF) * 299 + (color >> 8 & 0xFF) * 587 + (color & 0xFF) * 114 > 127_500;
    }
}
