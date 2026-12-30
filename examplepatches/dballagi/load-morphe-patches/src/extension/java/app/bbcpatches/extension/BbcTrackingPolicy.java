package app.bbcpatches.extension;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

public final class BbcTrackingPolicy {
    private BbcTrackingPolicy() {}

    public static boolean isContentPage(String url) {
        URI uri = parse(url);
        if (!isBbcPage(uri)) return false;
        String path = uri.getPath();
        return path != null && (path.equals("/news") || path.startsWith("/news/")
                || path.equals("/sport") || path.startsWith("/sport/"));
    }

    public static boolean isPrivacyPolicyPage(String url) {
        URI uri = parse(url);
        return isBbcPage(uri) && ("/pages/privacy-policy".equals(uri.getPath())
                || "/pages/privacy-policy/".equals(uri.getPath()));
    }

    private static boolean isBbcPage(URI uri) {
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme())
                || (uri.getPort() != -1 && uri.getPort() != 443)) return false;
        String host = host(uri);
        return host.equals("bbc.com") || host.equals("www.bbc.com")
                || host.equals("bbc.co.uk") || host.equals("www.bbc.co.uk");
    }

    public static boolean shouldBlock(boolean contentPage, boolean mainFrame, String url) {
        if (!contentPage || mainFrame) return false;
        URI uri = parse(url);
        if (uri == null || (!"https".equalsIgnoreCase(uri.getScheme())
                && !"http".equalsIgnoreCase(uri.getScheme()))) return false;
        String host = host(uri);
        return host.equals("a1.api.bbc.com")
                || domain(host, "chartbeat.net")
                || domain(host, "chartbeat.com")
                || domain(host, "scorecardresearch.com")
                || domain(host, "google-analytics.com")
                || host.equals("analytics.google.com")
                || host.equals("stats.g.doubleclick.net")
                || host.equals("cm.g.doubleclick.net")
                || domain(host, "adtrafficquality.google")
                || host.equals("vtrk.dv.tech")
                || domain(host, "tps.dv.tech")
                || host.equals("s.update.adsrvr.org")
                || domain(host, "permutive.com")
                || host.equals("logx.optimizely.com");
    }

    private static boolean domain(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    private static String host(URI uri) {
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        return host.endsWith(".") ? host.substring(0, host.length() - 1) : host;
    }

    private static URI parse(String url) {
        if (url == null) return null;
        try {
            return new URI(url);
        } catch (URISyntaxException ignored) {
            // A malformed or non-network URL is outside the blocklist.
            return null;
        }
    }
}
