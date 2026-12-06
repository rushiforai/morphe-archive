/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import okhttp3.Interceptor;
import okhttp3.Request;

public final class WebSessionIdentity {
    static final String URL = RedditWeb.OAUTH_BASE + "/api/me.json";
    private static byte[] verifiedKey;
    private static String verifiedAccount;

    private WebSessionIdentity() {}

    /** A cookie snapshot bound to the intercepted bearer, not merely the account currently selected. */
    public static String verifiedCookies(Interceptor.Chain chain, Request request) throws IOException {
        return verifiedCookies((WebSessionFallbackInterceptor.Caller) chain::proceed, request);
    }

    public static String verifiedCookies(WebSessionFallbackInterceptor.Caller caller, Request request) throws IOException {
        WebViewTransport.SESSION_LOCK.lock();
        try {
            String account = WebCredentials.currentAccount();
            String bearer = request.header("Authorization");
            if (account == null || bearer == null) return null;
            String cookies = WebViewTransport.accountCookies();
            byte[] key = cookies == null ? null : digest(bearer, cookies);
            if (cookies == null || !account.equalsIgnoreCase(verifiedAccount)
                    || !Arrays.equals(key, verifiedKey)) {
                verifiedKey = null;
                verifiedAccount = null;
                if (!WebSessionFallbackInterceptor.sameAccount(caller, request)) return null;
                if (!account.equalsIgnoreCase(WebCredentials.currentAccount())) return null;
                cookies = WebViewTransport.accountCookies();
                if (cookies == null) return null;
                verifiedKey = digest(bearer, cookies);
                verifiedAccount = account;
            }
            return account.equalsIgnoreCase(WebCredentials.currentAccount())
                    && cookies.equals(WebViewTransport.accountCookies()) ? cookies : null;
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    public static void forget() {
        WebViewTransport.SESSION_LOCK.lock();
        try {
            verifiedKey = null;
            verifiedAccount = null;
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
        }
    }

    private static byte[] digest(String bearer, String cookies) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(bearer.getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
            return digest.digest(cookies.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }

    static String name(String body) {
        if (body == null) return null;
        try {
            JSONObject data = new JSONObject(body).optJSONObject("data");
            if (data == null) return null;
            String name = data.optString("name", "");
            return name.isEmpty() ? null : name;
        } catch (JSONException error) {
            return null;
        }
    }
}
