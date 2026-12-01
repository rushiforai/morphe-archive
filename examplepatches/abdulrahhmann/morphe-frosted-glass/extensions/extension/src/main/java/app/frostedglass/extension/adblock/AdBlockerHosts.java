package app.frostedglass.extension.adblock;

import android.net.Uri;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Curated blocklist of major mobile ad networks and tracking domains
 * used by the WebView request interceptor.
 */
final class AdBlockerHosts {

    private static final Set<String> BLOCKED_DOMAINS = new HashSet<>(Arrays.asList(
            // Google Ads / DoubleClick / AdMob
            "doubleclick.net",
            "googlesyndication.com",
            "googleadservices.com",
            "adservice.google.com",
            "pagead2.googlesyndication.com",
            "tpc.googlesyndication.com",
            "ade.googlesyndication.com",
            "googleads.g.doubleclick.net",
            "pubads.g.doubleclick.net",
            "securepubads.g.doubleclick.net",
            "adclick.g.doubleclick.net",
            "imasdk.googleapis.com",
            "app-measurement.com",

            // Meta / Facebook Audience Network
            "an.facebook.com",
            "ads.facebook.com",
            "pixel.facebook.com",

            // AppLovin / MAX
            "applovin.com",
            "applvn.com",

            // Unity Ads
            "unityads.unity3d.com",
            "ads.unity3d.com",
            "auction.unityads.unity3d.com",

            // IronSource / Supersonic
            "ironsrc.com",
            "ironsource.mobi",
            "supersonicads.com",
            "ssacdn.com",

            // Vungle / Liftoff
            "vungle.com",
            "liftoff.io",

            // Pangle / ByteDance Ads
            "pangle.io",
            "pangleglobal.com",
            "ads.tiktok.com",
            "analytics.tiktok.com",

            // InMobi / Chartboost / StartApp / Tapjoy / AdColony / MoPub
            "inmobi.com",
            "inmobicdn.net",
            "chartboost.com",
            "startappservice.com",
            "startappexchange.com",
            "tapjoy.com",
            "tapjoyads.com",
            "adcolony.com",
            "mopub.com",
            "fyber.com",
            "inner-active.mobi",
            "mintegral.com",
            "rayjump.com",

            // Web / Native Ad Exchanges & Networks
            "amazon-adsystem.com",
            "criteo.com",
            "criteo.net",
            "taboola.com",
            "outbrain.com",
            "pubmatic.com",
            "rubiconproject.com",
            "openx.net",
            "casalemedia.com",
            "adnxs.com",
            "adsrvr.org",
            "smartadserver.com",
            "yieldmo.com",
            "sharethrough.com",
            "indexww.com",
            "3lift.com",
            "adform.net",
            "ads.yahoo.com",
            "advertising.com",
            "flurry.com",
            "moatads.com",
            "scorecardresearch.com",
            "quantserve.com",
            "ads.yandex.ru",
            "an.yandex.ru",
            "adfox.ru",

            // Mobile Attribution / Trackers
            "adjust.com",
            "appsflyer.com",
            "branch.io",
            "kochava.com",
            "singular.net"
    ));

    private AdBlockerHosts() {
    }

    static boolean isAdUrl(Uri uri) {
        if (uri == null) {
            return false;
        }
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            return false;
        }
        return isBlockedHost(host);
    }

    static boolean isAdUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        try {
            return isAdUrl(Uri.parse(url));
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isBlockedHost(String host) {
        String lower = host.toLowerCase(Locale.US);
        if (BLOCKED_DOMAINS.contains(lower)) {
            return true;
        }
        int dot = lower.indexOf('.');
        while (dot != -1 && dot + 1 < lower.length()) {
            String suffix = lower.substring(dot + 1);
            if (BLOCKED_DOMAINS.contains(suffix)) {
                return true;
            }
            dot = lower.indexOf('.', dot + 1);
        }
        return false;
    }
}
