/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.extension.tiktok.theme;

import android.content.res.Configuration;
import android.view.View;

import app.czyeru.extension.shared.Logger;

/**
 * The "Add comment..." bar under a post opened from search, a profile or a link, for AMOLED dark
 * theme (#171).
 *
 * <p>TikTok leaves that bar see-through. A video there stops above it, so the bar shows the
 * page's black, but a photo post runs on underneath and its photo shows through. The patch calls
 * {@link #paint} once TikTok has built the bar, with the color picked for AMOLED dark theme, and
 * the bar takes it whenever the page is dark. Light mode keeps TikTok's own look.
 */
public final class AmoledInputBar {
    private AmoledInputBar() {}

    /** Called with the bar's row and the AMOLED color, right after TikTok sets the bar up. */
    public static void paint(View bar, int argb) {
        if (bar == null) return;
        try {
            // The bar's own context carries the night mode TikTok applied, which the system's doesn't.
            int night = bar.getContext().getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            if (night == Configuration.UI_MODE_NIGHT_YES) bar.setBackgroundColor(argb);
        } catch (Throwable failure) {
            Logger.printException(() -> "Could not paint the comment bar", failure);
        }
    }
}
