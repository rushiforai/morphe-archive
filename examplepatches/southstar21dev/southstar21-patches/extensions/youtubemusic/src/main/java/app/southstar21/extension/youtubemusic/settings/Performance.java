package app.southstar21.extension.youtubemusic.settings;

import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;

/**
 * The menu's Performance page: switches for older phones, to turn off what costs the most to
 * draw. More will join it.
 */
final class Performance {
    /** What the page is for, under its name on Home and under its title. */
    static final String LINE = "Optimization for lower-end devices if something feels laggy";

    /** The page headers stay still: drawn once instead of moving. */
    static final BooleanSetting LIGHTER_MENU = new BooleanSetting(Settings.LIGHTER_MENU, "Lighter settings menu",
            "For older phones: the pictures at the top of the pages stay still instead of moving.");

    /** Liquid Glass's lightweight style, as a switch: the same setting as Glass style on its page. */
    static final BooleanSetting LIGHTWEIGHT_GLASS = new BooleanSetting(Settings.LIGHTWEIGHT_GLASS.key,
            "Lightweight glass", "The glass that runs smoothly on any phone. The same as Glass style on the "
            + "Liquid Glass page.", Settings.LIGHTWEIGHT_GLASS.defaultValue, Settings::lightweightGlass,
            Settings::setLightweightGlass);
    static {
        // Redrawn right away, as from the Glass style row.
        LIGHTWEIGHT_GLASS.then(LiquidGlassNavBarPatch::onGlassModeChanged);
    }

    private Performance() {
    }

    static boolean glassIncluded() {
        return LiquidGlassNavBarPatch.isIncluded();
    }
}
