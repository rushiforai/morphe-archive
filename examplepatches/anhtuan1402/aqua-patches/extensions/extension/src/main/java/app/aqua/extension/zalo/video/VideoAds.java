package app.aqua.extension.zalo.video;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/**
 * Stops Zalo Video from requesting ads. Each hooked trigger asks {@link #hide()} (or passes its
 * ad context / ad payload through a filter) and, when hiding, takes Zalo's own "no ad" path.
 */
@SuppressWarnings("unused")
public final class VideoAds {
    private VideoAds() { }

    public static boolean hide() {
        return AquaPrefs.bool(ZaloEnv.appContext(), AquaPrefs.HIDE_ZALO_VIDEO_ADS, AquaPrefs.DEFAULT_HIDE_ZALO_VIDEO_ADS);
    }

    public static String filterContext(String context) {
        return hide() ? "" : context;
    }

    public static Object filterAdPayload(Object payload) {
        return hide() ? null : payload;
    }

    public static boolean blockZinstantRequest(String url) {
        return url != null && url.contains("/vsocial/ads/") && hide();
    }
}
