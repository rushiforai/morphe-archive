package app.morphe.extension.vkvideo.layout;

public final class BlurHelper {

    private static final float MIN_DOWNSCALE_FACTOR = 2.0f;

    private BlurHelper() {}

    /**
     * Returns true when blur should be suppressed for the given DesignBlurSurface
     * (BACKDROP or MODAL), leaving top/bottom BAR surfaces intact.
     */
    public static boolean shouldBlockSurface(Object surface) {
        if (surface == null) {
            return false;
        }
        String name = (surface instanceof Enum) ? ((Enum<?>) surface).name() : surface.toString();
        return "BACKDROP".equals(name) || "MODAL".equals(name);
    }

    /**
     * Raises VK's blur downscale divisor (higher value means smaller GPU buffer and faster rendering).
     */
    public static float adjustScaleFactor(float original) {
        return Math.max(original, MIN_DOWNSCALE_FACTOR);
    }
}
