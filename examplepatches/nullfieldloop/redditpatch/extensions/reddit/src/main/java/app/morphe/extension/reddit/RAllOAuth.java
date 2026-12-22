/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 *
 * The OAuth defaults and the WebView login approach are adapted from rifpatch
 * (https://github.com/nullfieldloop/rifpatch), itself based on wchill/patcheddit.
 */

package app.morphe.extension.reddit;

import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Pure-Java OAuth helpers for the r/all screen, kept free of Android types so they can be unit tested.
 *
 * <p>Like rifpatch, r/all signs in with a known-working installed-app client (RedReader 1.27 by default)
 * so no manual client registration is needed. Every value can be overridden at patch time through the
 * "Add/restore r/all feed" patch options, or at runtime from the r/all setup panel.
 */
public final class RAllOAuth {
    /** Legacy redirect URI used by redditpatch before the rifpatch login port. */
    public static final String LEGACY_REDIRECT_URI = "redditpatch://oauth";
    public static final String AUTHORIZE_URL = "https://www.reddit.com/api/v1/authorize.compact";
    public static final String ACCESS_TOKEN_URL = "https://www.reddit.com/api/v1/access_token";
    /** read: listings; identity: verify which account signed in (per-account tokens); vote: up/down votes. */
    public static final String SCOPE = "read identity vote submit history";
    public static final String INSTALLED_CLIENT_GRANT = "https://oauth.reddit.com/grants/installed_client";

    /** Browser user agent used for the login WebView only (same as rifpatch's ModifyWebViewPatch). */
    public static final String WEBVIEW_USER_AGENT =
        "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) "
            + "Chrome/147.0.0.0 Mobile Safari/537.36";

    /** Dismisses the data-protection consent dialog that otherwise blocks the login form. */
    public static final String DISMISS_CONSENT_JS =
        "(function(){"
            + "function c(){var b=document.querySelector("
            + "'#data-protection-consent-dialog > rpl-modal-card > button.button-secondary');"
            + "if(b){b.click();}}"
            + "if(document.readyState==='loading'){document.addEventListener('DOMContentLoaded',c);}else{c();}"
            + "})();";

    /** Makes the authorize form submit "Allow" regardless of which button value the page renders. */
    public static final String FORCE_ALLOW_JS =
        "(function(){"
            + "document.addEventListener('submit',function(e){"
            + "if(e.submitter&&e.submitter.name==='authorize'){e.submitter.value='Allow';}"
            + "},true);"
            + "})();";

    private static final String DEFAULT_CLIENT_ID_B64 = "eUgwYVRuSkV0NnFVZ0duODM1QjR2Zw==";

    private RAllOAuth() {}

    // Replaced at patch time with the "Add/restore r/all feed" patch option values.
    public static String getDefaultClientId() {
        return new String(java.util.Base64.getDecoder().decode(DEFAULT_CLIENT_ID_B64), StandardCharsets.UTF_8);
    }

    public static String getDefaultRedirectUri() {
        return "redreader://rr_oauth_redir";
    }

    public static String getDefaultUserAgent() {
        return "org.quantumbadger.redreader/1.27";
    }

    /** Returns the override when non-blank, otherwise the fallback. */
    public static String orDefault(String override, String fallback) {
        return override == null || override.trim().isEmpty() ? fallback : override.trim();
    }

    public static boolean isValidClientId(String value) {
        return value != null && value.trim().matches("[A-Za-z0-9_-]{14,30}");
    }

    public static String buildAuthorizeUrl(String clientId, String redirectUri, String state) {
        return AUTHORIZE_URL
            + "?client_id=" + encode(clientId)
            + "&response_type=code"
            + "&state=" + encode(state)
            + "&redirect_uri=" + encode(redirectUri)
            + "&duration=permanent"
            + "&scope=" + encode(SCOPE).replace("+", "%20");
    }

    public static String buildCodeExchangeBody(String code, String redirectUri) {
        return "grant_type=authorization_code&code=" + encode(code) + "&redirect_uri=" + encode(redirectUri);
    }

    /** Application-only (userless) token request used for Incognito / logged-out r/all. */
    public static String buildInstalledClientBody(String deviceId) {
        return "grant_type=" + encode(INSTALLED_CLIENT_GRANT) + "&device_id=" + encode(deviceId);
    }

    public static String buildRefreshBody(String refreshToken) {
        return "grant_type=refresh_token&refresh_token=" + encode(refreshToken);
    }

    /** True if the WebView is navigating to the configured redirect URI (scheme, host and path must match). */
    public static boolean isRedirect(String url, String redirectUri) {
        if (url == null || redirectUri == null) return false;
        try {
            URI target = new URI(url);
            URI expected = new URI(redirectUri);
            return eq(target.getScheme(), expected.getScheme())
                && eq(target.getRawAuthority(), expected.getRawAuthority())
                && eq(normalizePath(target.getRawPath()), normalizePath(expected.getRawPath()));
        } catch (Exception e) {
            return false;
        }
    }

    /** Parses query (and, as a fallback, fragment) parameters of a redirect URL. */
    public static Map<String, String> parseRedirectParams(String url) {
        Map<String, String> out = new HashMap<>();
        try {
            URI uri = new URI(url);
            parseInto(uri.getRawFragment(), out);
            parseInto(uri.getRawQuery(), out);
        } catch (Exception ignored) {
        }
        return out;
    }

    private static void parseInto(String raw, Map<String, String> out) {
        if (raw == null || raw.isEmpty()) return;
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = decode(eq < 0 ? pair : pair.substring(0, eq));
            String value = eq < 0 ? "" : decode(pair.substring(eq + 1));
            out.put(key, value);
        }
    }

    private static String normalizePath(String path) {
        if (path == null || path.isEmpty() || "/".equals(path)) return "";
        return path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
    }

    private static boolean eq(String a, String b) {
        return a == null ? b == null || b.isEmpty() : a.equalsIgnoreCase(b == null ? "" : b);
    }

    public static String encode(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    private static String decode(String s) {
        try {
            return URLDecoder.decode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }
}
