package app.southstar21.extension.shared.menu;

import android.app.Activity;
import android.view.View;

import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.Setting;

/** All the menu asks of the bar kit's garages, in one place. A style's garage goes by the style. */
final class Garages {
    /** Their icons in rows, by style. */
    private static final String[] ICONS = {"pill", "glass", "sparkle"};

    private Garages() {
    }

    /** "Solid bar", "Glass garage" or "Expressive garage", in English. */
    static String name(int style) {
        return BarMenu.garage(style).title();
    }

    /** What its look is called now, translated. */
    static String look(int style) {
        return BarMenu.lookName(BarMenu.garage(style));
    }

    static String icon(int style) {
        return ICONS[style];
    }

    /** The big card that opens it, with the bar as it is on it. */
    static View card(Activity activity, int style, Runnable onClose) {
        return BarMenu.garageCard(activity, BarMenu.garage(style), onClose);
    }

    /** @param from what it grows out of, or null */
    static void open(Activity activity, View from, int style, Runnable onClose) {
        BarMenu.openGarage(activity, from, BarMenu.garage(style), onClose);
    }

    static void openAt(Activity activity, Setting setting, Runnable onClose) {
        BarMenu.openGarageAt(activity, setting, onClose);
    }

    /** Whether a garage in {@code app} has {@code setting}. */
    static boolean offers(MenuApp app, Setting setting) {
        return app.shows(setting) && !(app.bar.padsBelow() && setting.key.equals("liquid_glass_bottom_gap"));
    }

    /** The style whose garage {@link #openAt} opens for {@code setting}: the solid bar's shares many with the glass one's. */
    static int of(Setting setting) {
        // The Expressive bars' settings are named after them.
        if (setting.key.startsWith("expressive_")) return BarMenu.EXPRESSIVE;
        return BarMenu.style() == BarMenu.SOLID && BarSettings.solidLook().contains(setting) ? BarMenu.SOLID : BarMenu.GLASS;
    }
}
