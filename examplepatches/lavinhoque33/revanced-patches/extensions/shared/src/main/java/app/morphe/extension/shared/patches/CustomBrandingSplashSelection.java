/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-29.
 */
package app.morphe.extension.shared.patches;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Decides which splash artwork Custom branding shows, independently of the launcher icon.
 *
 * <p>The launcher icon is a pack key (or {@link #STOCK}), and so is the splash artwork. The splash
 * setting either follows the launcher icon ({@link #SAME_AS_APP_ICON}), keeps the app's own splash
 * ({@link #STOCK}) or names one of the packs that the patch kept. Everything here is a pure
 * function of those values so it can be tested without an Android runtime.</p>
 */
public final class CustomBrandingSplashSelection {
    /** Splash setting value that follows the selected launcher icon. */
    public static final String SAME_AS_APP_ICON = "same";

    /** Launcher key and splash key of the app's own, unmodified artwork. */
    public static final String STOCK = "original";

    private CustomBrandingSplashSelection() {
    }

    /** Returns whether the key means the app's own launcher icon or splash. */
    public static boolean isStock(@Nullable String key) {
        return STOCK.equals(key);
    }

    /**
     * Resolves the splash artwork to show.
     *
     * @param selection        value of the splash setting.
     * @param launcherKey      selected launcher icon pack, {@link #STOCK} for the app's own icon.
     * @param selectableValues values the patch generated for the splash picker: {@link #SAME_AS_APP_ICON},
     *                         {@link #STOCK}, then every kept pack that has splash artwork. A value
     *                         that is missing here (for example a pack removed by repatching) is ignored.
     * @return {@link #STOCK} for the app's own splash, otherwise the pack key whose artwork is shown.
     */
    @NonNull
    public static String resolveSplashKey(
            @Nullable String selection, @NonNull String launcherKey, @NonNull String[] selectableValues) {
        if (selection == null || selection.isEmpty() || SAME_AS_APP_ICON.equals(selection)) {
            return launcherKey;
        }

        for (String value : selectableValues) {
            if (value.equals(selection)) return selection;
        }
        return launcherKey;
    }

    /**
     * Returns whether the launcher alias must start the main activity itself.
     *
     * <p>The stock launcher always does. A pack's normal alias goes through a transparent forwarding
     * activity that clears Android's starting window so a custom overlay can take over, which would
     * hide the app's own splash. Packs therefore use the second alias, which starts the main
     * activity directly, when the system splash shows the artwork, and when the app's own splash is
     * wanted. An app without the forwarding activity needs no distinction.</p>
     */
    public static boolean launchesMainActivityDirectly(
            @NonNull String launcherKey, @NonNull String splashKey,
            boolean systemSplash, boolean hasSplashlessLauncher) {
        if (isStock(launcherKey)) return false;

        return systemSplash || (hasSplashlessLauncher && isStock(splashKey));
    }

    /**
     * Returns whether Android 12's starting window has to hide the app's own icon.
     *
     * <p>A pack launcher already goes through the forwarding activity. The stock launcher starts the
     * main activity directly, so a custom overlay splash on top of it needs a starting window
     * without the stock icon.</p>
     */
    public static boolean hidesStockStartingWindowIcon(
            @NonNull String launcherKey, @NonNull String splashKey, boolean overlayShown) {
        return overlayShown && isStock(launcherKey) && !isStock(splashKey);
    }
}
