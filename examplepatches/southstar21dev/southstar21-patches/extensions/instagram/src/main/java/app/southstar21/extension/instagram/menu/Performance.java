package app.southstar21.extension.instagram.menu;

import app.southstar21.extension.instagram.settings.BooleanSetting;

/**
 * The menu's Performance section: switches for older phones, to turn off what costs the most
 * to draw. More will join it.
 */
public final class Performance {
    /** The page headers stay still, and the live bars in them are drawn once instead of every frame. */
    public static final BooleanSetting LIGHTER_MENU = new BooleanSetting("lighter_menu",
            "Lighter settings menu", "For older phones: the page headers stay still, and the bars in them are drawn once "
            + "instead of all the time.", false, false);

    /** What the page is for, under its name on Home and under its title. */
    static final String LINE = "Optimization for lower-end devices if something feels laggy";

    private Performance() {
    }
}
