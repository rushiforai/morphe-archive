package app.template.extension.zalo.navigation;

import android.view.View;

import app.template.extension.zalo.appearance.AccentColor;
import app.template.extension.zalo.modernui.ModernHeader;

/**
 * Main-screen hook sites that several patches share. The patch that comes first inserts the call
 * once; each feature below is a no-op unless its own patch set it up, so the dispatch is safe
 * whichever of those patches are applied.
 */
public final class MainScreen {
    private MainScreen() { }

    /** MainTabFrameLayout.onMeasure, before the pager's height spec is made. */
    public static int pagerHeight(View frame, int height) {
        return ModernHeader.pagerHeight(frame, LiquidGlassNav.pagerHeight(frame, height));
    }

    /** ZaloLauncherActivity: the light-status-bar default when a screen requests none. */
    public static boolean defaultLightStatusBar(boolean original) {
        return ModernHeader.defaultLightStatusBar(AccentColor.defaultLightStatusBar(original));
    }
}
