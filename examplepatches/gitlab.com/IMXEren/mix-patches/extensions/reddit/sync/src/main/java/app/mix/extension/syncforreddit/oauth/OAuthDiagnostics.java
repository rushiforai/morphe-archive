/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.oauth;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.VolleyError;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import app.mix.extension.reddit.Diagnostics;

public final class OAuthDiagnostics {
    private static final String LOG_TAG = "MixOAuth";
    private static final String REDDIT_API = "https://oauth.reddit.com/";
    private static final String TOKEN_PATH = "api/v1/access_token";
    private static final int MAX_BODY_BYTES = 16 * 1024;

    private OAuthDiagnostics() {
    }

    public static void cache(Request<?> request) {
        if (Diagnostics.tracing() && tokenRequest(request.getUrl())) {
            Diagnostics.trace(LOG_TAG, "exchange grant=" + grant(request) + " source=cache");
        }
    }

    public static void error(Request<?> request, VolleyError error) {
        network(request, error.networkResponse);
    }

    public static void network(Request<?> request, NetworkResponse response) {
        if (!Diagnostics.tracing()) return;
        int status = response == null ? 0 : response.statusCode;
        String url = request.getUrl();
        if (tokenRequest(url)) {
            JSONObject payload = json(response);
            String classification = payload == null ? "none" : errorCode(payload.optString("error"));
            boolean bearer = payload != null && !payload.optString("access_token").isEmpty();
            long expiresIn = payload == null ? -1 : payload.optLong("expires_in", -1);
            Diagnostics.trace(LOG_TAG, "exchange grant=" + grant(request) + " source=network status=" + status
                    + " error=" + classification + " bearer=" + bearer + " expiresIn=" + expiresIn);
        } else if (status == 401 && url != null && url.startsWith(REDDIT_API)) {
            String challenge = response.headers == null ? null : response.headers.get("WWW-Authenticate");
            String classification = challenge == null ? "none" : "other";
            if (challenge != null) {
                String value = challenge.toLowerCase(Locale.ROOT);
                if (value.contains("invalid_token")) classification = "invalid_token";
                else if (value.contains("insufficient_scope")) classification = "insufficient_scope";
            }
            Diagnostics.trace(LOG_TAG, "reddit-api status=401 challenge=" + classification);
        }
    }

    private static boolean tokenRequest(String url) {
        return (REDDIT_API + TOKEN_PATH).equals(url) || ("https://ssl.reddit.com/" + TOKEN_PATH).equals(url)
                || ("https://www.reddit.com/" + TOKEN_PATH).equals(url);
    }

    private static JSONObject json(NetworkResponse response) {
        if (response == null || response.data == null || response.data.length > MAX_BODY_BYTES) return null;
        try {
            return new JSONObject(new String(response.data, StandardCharsets.UTF_8));
        } catch (JSONException ignored) {
            return null;
        }
    }

    private static String errorCode(String code) {
        switch (code) {
            case "": return "none";
            case "invalid_grant": return "invalid_grant";
            case "invalid_client": return "invalid_client";
            case "invalid_request": return "invalid_request";
            case "unauthorized_client": return "unauthorized_client";
            case "unsupported_grant_type": return "unsupported_grant_type";
            default: return "other";
        }
    }

    private static String grant(Request<?> request) {
        try {
            byte[] body = request.getBody();
            if (startsWith(body, "grant_type=refresh_token&")) return "refresh";
            if (startsWith(body, "grant_type=authorization_code&")) return "login";
            if (startsWith(body, "grant_type=https://oauth.reddit.com/grants/installed_client&")) return "anonymous";
        } catch (AuthFailureError | RuntimeException ignored) {
            // Never include request construction errors in an OAuth report.
        }
        return "unknown";
    }

    private static boolean startsWith(byte[] body, String prefix) {
        if (body == null || body.length < prefix.length()) return false;
        for (int i = 0; i < prefix.length(); i++) {
            if (body[i] != prefix.charAt(i)) return false;
        }
        return true;
    }
}
