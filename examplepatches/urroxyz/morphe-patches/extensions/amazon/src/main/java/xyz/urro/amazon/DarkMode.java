package xyz.urro.amazon;

import android.app.UiModeManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Build;
import android.webkit.WebView;
import android.widget.ImageView;

/**
 * Corrects what Android's own force-dark gets wrong in Amazon's pages and tab bar.
 * Adapted from rushiranpise/morphe-patches; the style rules come from hxreborn/amznkiller (both GPL-3.0).
 * The rules are fixed at build time: nothing is downloaded into a signed-in Amazon page.
 */
public final class DarkMode {
    private static final String RULES =
        "*{mix-blend-mode:normal!important}"
        + "html,body{background-color:#1a1a1a!important}"
        + "[class*=asin-container],[class*=asin-image-wrapper]{background-color:white!important}"
        + "[class*=badgeMessage]{background-color:transparent!important}"
        + "[data-csa-c-painter=single-creative-card]{color-scheme:only light!important}"
        + ".new-dot-t2{color-scheme:only light!important;background-color:#6f7373!important;border-color:#6f7373!important}"
        + ".new-dot-t2.dot-selected-t2{background-color:#fff!important;border-color:#fff!important}"
        + ".s-color-swatch-outer-circle-selected{color-scheme:only light!important;background-color:transparent!important;"
        + "box-shadow:0 0 0 2px #e8e8e8!important}"
        + "#wd-color-image-backdrop,#wd-backdrop-overscroll{filter:brightness(.3)!important}"
        + "#wd-backdrop-gradient{background-image:linear-gradient(to top,#1a1a1a 10%,rgba(26,26,26,.5) 24%,"
        + "rgba(26,26,26,.33) 75%,rgba(26,26,26,0) 98%)!important}"
        + ".a-button-primary,.a-button-oneclick{color-scheme:only light!important}";
    private static final String SCRIPT =
        "(function(){if(document.getElementById('urro-amazon-dark'))return;"
        + "var s=document.createElement('style');s.id='urro-amazon-dark';s.textContent='" + RULES + "';"
        + "(document.head||document.documentElement).appendChild(s);})();";
    private static final ColorFilter WHITE = new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
    private static boolean nightModeChecked;

    private DarkMode() {}

    private static boolean isNight(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void stylePage(WebView page) {
        if (page != null && isNight(page.getContext())) page.evaluateJavascript(SCRIPT, null);
    }

    public static void stylePageAlways(WebView page) {
        if (page != null) page.evaluateJavascript(SCRIPT, null);
    }

    public static void tintTabIcon(ImageView icon) {
        if (icon == null) return;
        matchNightMode(icon.getContext(), false);
        if (isNight(icon.getContext())) icon.setColorFilter(WHITE);
        else if (icon.getColorFilter() == WHITE) icon.clearColorFilter();
    }

    public static void tintTabIconAlways(ImageView icon) {
        if (icon == null) return;
        matchNightMode(icon.getContext(), true);
        icon.setColorFilter(WHITE);
    }

    /**
     * Force-dark only acts while the app is in night mode, so "Always on" has to ask for it. Android remembers
     * the request across updates, so "Follow system" withdraws one left behind by an earlier build.
     */
    private static void matchNightMode(Context context, boolean always) {
        if (nightModeChecked || Build.VERSION.SDK_INT < 31) return;
        nightModeChecked = true;
        UiModeManager modes = context.getSystemService(UiModeManager.class);
        if (modes == null) return;
        boolean night = isNight(context);
        if (always && !night) modes.setApplicationNightMode(UiModeManager.MODE_NIGHT_YES);
        else if (!always && night && modes.getNightMode() == UiModeManager.MODE_NIGHT_NO)
            modes.setApplicationNightMode(UiModeManager.MODE_NIGHT_AUTO);
    }
}
