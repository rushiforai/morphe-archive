package app.aqua.extension.zalo.ui;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/** Controls visibility of optional Zalo navigation tabs (Discovery, Zalo Video, Timeline). */
@SuppressWarnings("unused")
public final class NavTabs {
    private NavTabs() { }

    public static boolean filterDiscoveryTab(boolean original) {
        if (!original) return false;
        return !AquaPrefs.bool(
            ZaloEnv.appContext(),
            AquaPrefs.HIDE_DISCOVERY_TAB,
            AquaPrefs.DEFAULT_HIDE_DISCOVERY_TAB
        );
    }

    public static boolean filterTimelineTab(boolean original) {
        if (!original) return false;
        return !AquaPrefs.bool(
            ZaloEnv.appContext(),
            AquaPrefs.HIDE_TIMELINE_TAB,
            AquaPrefs.DEFAULT_HIDE_TIMELINE_TAB
        );
    }

    public static boolean isVideoTabHidden() {
        return AquaPrefs.bool(
            ZaloEnv.appContext(),
            AquaPrefs.HIDE_VIDEO_TAB,
            AquaPrefs.DEFAULT_HIDE_VIDEO_TAB
        );
    }
}
