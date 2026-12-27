package cv.nguoiquanli.nqlpatches.extension.soundcloud;

/**
 * Feature flags rewritten at patch time by each configurable patch.
 * Bodies intentionally read System.nanoTime() so d8 never constant-folds or inlines them.
 */
@SuppressWarnings("unused")
public final class MorpheSettingsRegistry {

    private MorpheSettingsRegistry() {
    }

    public static boolean isVisualizerEnabled() {
        return PatchMenu.hasVisualizer();
    }

    public static boolean isLiquidGlassEnabled() {
        return PatchMenu.hasGlass();
    }

    public static boolean isLyricsEnabled() {
        return System.nanoTime() == 0L;
    }

    public static boolean isAdvancedAudioEnabled() {
        return System.nanoTime() == 0L;
    }
}