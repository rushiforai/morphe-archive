/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.web;

import android.webkit.CookieManager;

import java.io.IOException;

import okhttp3.HttpUrl;
import okhttp3.Request;
import okhttp3.Response;

/** Reads the website's own pages, for details Reddit's API leaves out. */
public final class WebPages {
    private WebPages() {
    }

    /** The page as the selected account sees it, or null without a website session. */
    public static String get(Request origin, String path) throws IOException {
        if (!WebSessionHealth.ensureSignedIn()) return null;
        // The session lock can be held for seconds by website requests, which reading a page needn't wait for.
        String cookies = WebSessions.holds(WebCredentials.currentAccount())
                ? CookieManager.getInstance().getCookie(RedditWeb.WWW_BASE) : WebViewTransport.accountCookies();
        if (cookies == null) return null;
        Request request = WebSessionPreparation.cookieRequest(RedditWeb.WWW_BASE + path, cookies,
                origin.header("User-Agent")).header("Accept", "text/html").build();
        try (Response response = WebSessionPreparation.COOKIE_CLIENT.newCall(request).execute()) {
            return response.code() == 200 && response.body() != null ? response.body().string() : null;
        }
    }

    /** Another API path for the original request's account, or null when Reddit does not answer it. */
    public static String api(Request request, String path, String query) throws IOException {
        HttpUrl url = request.url().newBuilder().encodedPath(path).query(query).build();
        try (Response response = WebSessionPreparation.COOKIE_CLIENT.newCall(request.newBuilder().url(url)
                .removeHeader("If-None-Match").removeHeader("If-Modified-Since").build()).execute()) {
            return response.code() == 200 && response.body() != null ? response.body().string() : null;
        }
    }

    /** A public file from Reddit's static host, sent without cookies. */
    public static byte[] staticFile(String url) throws IOException {
        try (Response response = WebSessionPreparation.COOKIE_CLIENT.newCall(
                new Request.Builder().url(url).build()).execute()) {
            return response.isSuccessful() && response.body() != null ? response.body().bytes() : null;
        }
    }
}
