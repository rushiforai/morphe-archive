package app.zaxor.extension.chess.gamereview;

import android.net.Uri;
import android.webkit.WebSettings;

import java.net.URI;
import java.util.Locale;

/**
 * Hardening utilities for Lichess in-app WebViews (strict HTTPS origin pinning, default port
 * enforcement, userinfo/backslash/whitespace rejection, and file/content/mixed-content lockdowns).
 */
public final class LichessSecurity {
    private LichessSecurity() {}

    /** Hardens a WebView used for Lichess pages against local file/content/window and mixed-content exposure. */
    @SuppressWarnings("deprecation")
    static void hardenSettings(WebSettings settings) {
        if (settings == null) return;
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setGeolocationEnabled(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
    }

    /**
     * Parses scheme + authority strictly without failing on legitimate RFC 3986/WHATWG query/fragment
     * characters such as brackets (`players[0]=...`). Rejects whitespace, control chars, backslashes,
     * and userinfo (`user@host`).
     */
    private static URI parseStrictOrigin(String url) {
        if (url == null || url.isEmpty()) return null;
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c <= 0x20 || c == 0x7F || c == '\\') return null;
        }
        int cut = url.length();
        int q = url.indexOf('?');
        if (q >= 0 && q < cut) cut = q;
        int h = url.indexOf('#');
        if (h >= 0 && h < cut) cut = h;
        String base = url.substring(0, cut);
        try {
            URI uri = URI.create(base);
            if (uri.getRawUserInfo() != null) return null;
            return uri;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    /** True only for strict https://lichess.org or https://*.lichess.org on default HTTPS port (443). */
    public static boolean isTrustedLichessUrl(String url) {
        URI uri = parseStrictOrigin(url);
        if (uri == null) return false;
        String scheme = uri.getScheme();
        if (scheme == null || !"https".equalsIgnoreCase(scheme)) return false;
        int port = uri.getPort();
        if (port != -1 && port != 443) return false;
        String host = uri.getHost();
        if (host == null || host.isEmpty()) return false;
        String lower = host.toLowerCase(Locale.ROOT);
        return "lichess.org".equals(lower) || lower.endsWith(".lichess.org");
    }

    /** True ONLY for exact https://lichess.org (no wildcard subdomains, default port 443) for JS-bridge isolation. */
    public static boolean isExactLichessOrigin(String url) {
        URI uri = parseStrictOrigin(url);
        if (uri == null) return false;
        String scheme = uri.getScheme();
        if (scheme == null || !"https".equalsIgnoreCase(scheme)) return false;
        int port = uri.getPort();
        if (port != -1 && port != 443) return false;
        String host = uri.getHost();
        return host != null && "lichess.org".equalsIgnoreCase(host);
    }

    static boolean isTrustedLichessUri(Uri uri) {
        return uri != null && isTrustedLichessUrl(uri.toString());
    }

    static boolean isExactLichessOriginUri(Uri uri) {
        return uri != null && isExactLichessOrigin(uri.toString());
    }

    /** True only for http(s) URLs with explicit host and no userinfo/whitespace/backslash spoofing. */
    public static boolean isSafeExternalBrowserUrl(String url) {
        URI uri = parseStrictOrigin(url);
        if (uri == null) return false;
        String scheme = uri.getScheme();
        if (scheme == null) return false;
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return false;
        String host = uri.getHost();
        return host != null && !host.isEmpty();
    }

    static boolean isSafeExternalBrowserUri(Uri uri) {
        return uri != null && isSafeExternalBrowserUrl(uri.toString());
    }
}
