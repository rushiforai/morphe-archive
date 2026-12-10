/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.video;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Stops Zalo Video from requesting ads. Each hooked trigger asks {@link #hide()} (or passes its
 * ad context / ad payload through a filter) and, when hiding, takes Zalo's own "no ad" path.
 */
public final class VideoAds {
    private VideoAds() { }

    /** True when Zalo Video ads are hidden (Zaxor Settings toggle, default on). */
    public static boolean hide() {
        return ZaxorPrefs.bool(ZaloEnv.appContext(Patch.HIDE_ZALO_VIDEO_ADS), ZaxorPrefs.HIDE_ZALO_VIDEO_ADS, true);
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
        ZaxorLog.i(Patch.HIDE_ZALO_VIDEO_ADS, "VideoAds", "blocked Zinstant ad request");
        return true;
    }
}
