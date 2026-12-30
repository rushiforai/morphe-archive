package app.southstar21.extension.instagram.menu;

import app.southstar21.extension.instagram.settings.BooleanSetting;

/** Minimal boundary stub for southstar21 preview Hero. */
public final class Performance {
    public static final BooleanSetting LIGHTER_MENU = new BooleanSetting(
            "lighter_menu", "Lighter menu", "Keep settings previews still.", false, false);

    private Performance() {
    }
}
