package app.template.extension.zalo.video;

import app.template.extension.zalo.buglog.Hits;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Stops Zalo Video from requesting ads. Each hooked trigger asks {@link #hide()} (or passes its
 * ad context / ad payload through a filter) and, when hiding, takes Zalo's own "no ad" path.
 */
public final class VideoAds {
    private VideoAds() { }

    /** True when Zalo Video ads are hidden (Nezumi Settings toggle, default on). */
    public static boolean hide() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.HIDE_ZALO_VIDEO_ADS), NezumiPrefs.HIDE_ZALO_VIDEO_ADS, true);
    }

    /** Ad request context string; empty when hiding, so Zalo skips the request as it does for a missing context. */
    public static String filterContext(String context) {
        return hide() ? "" : context;
    }

    /** Parsed ad payload; null when hiding, so Zalo treats it as no ad. */
    public static Object filterAdPayload(Object payload) {
        return hide() ? null : payload;
    }

    /**
     * Zinstant (Zalo Video template) network request url; true when it is an ad request and ads are
     * hidden, then the hook answers it with an empty ad list instead of sending it. Runs for every
     * Zinstant request of the feature, so the url is checked before the setting is read, and the
     * hook breadcrumb is logged here, only when a request is actually blocked.
     */
    public static boolean blockZinstantRequest(String url) {
        if (url == null || !url.contains("/vsocial/ads/") || !hide()) return false;
        Hits.hideZaloVideoAds();
        NezumiLog.i(Patch.HIDE_ZALO_VIDEO_ADS, "VideoAds", "blocked Zinstant ad request");
        return true;
    }
}
