/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.theme;

import android.view.View;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.pinedrama.settings.preference.SettingsUi;

/**
 * The "Add comment..." bar under a post opened from search, a profile or a link, for AMOLED dark
 * theme.
 *
 * <p>PineDrama leaves that bar see-through. A video there stops above it, so the bar shows the
 * page's black, but a photo post runs on underneath and its photo shows through. The patch calls
 * {@link #paint} once PineDrama has built the bar, with the color picked for AMOLED dark theme, and
 * the bar takes it whenever the page is dark. Light mode keeps PineDrama's own look.
 */
public final class AmoledInputBar {
    private AmoledInputBar() {}

    /** Called with the bar's row and the AMOLED color, right after PineDrama sets the bar up. */
    public static void paint(View bar, int argb) {
        if (bar == null) return;
        try {
            // Off in HushPine settings, the bar keeps PineDrama's look like the rest.
            if (!AmoledTheme.on()) return;
            // The bar's own context carries the night mode PineDrama applied, which the system's doesn't.
            if (SettingsUi.isDarkContext(bar.getContext())) bar.setBackgroundColor(argb);
        } catch (Throwable failure) {
            Logger.printException(() -> "Could not paint the comment bar", failure);
        }
    }
}
