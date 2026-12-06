/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import app.mix.extension.reddit.Diagnostics;
import android.util.Log;

import androidx.annotation.NonNull;

import java.io.IOException;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

@SuppressWarnings("unused")
public final class WebSessionFallbackInterceptor implements Interceptor {
    private static final String TAG = "MixWebSession";
    private static final String HOST = RedditWeb.OAUTH_HOST;
    private static final String MORE_CHILDREN_PATH = "/api/morechildren";
    private static final long TIMEOUT_MS = 20_000L;

    public static OkHttpClient.Builder install(OkHttpClient.Builder builder) {
        WebSessionRefreshJob.schedule();
        return builder.addInterceptor(new WebSessionFallbackInterceptor());
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String form = "POST".equals(request.method())
                ? RequestForms.peek(request.url().toString()) : null;
        if (HOST.equals(request.url().host())
                && MORE_CHILDREN_PATH.equals(request.url().encodedPath())) {
            long started = android.os.SystemClock.elapsedRealtime();
            Response handled = WebMoreChildren.handle(chain, request, form);
            if (Diagnostics.tracing()) Diagnostics.trace("MixSyncLoadMore", (handled != null ? "answered" : "passed")
                    + " total ms=" + (android.os.SystemClock.elapsedRealtime() - started));
            if (handled != null) return handled;
            // A cookie replay returns a shape Sync can't parse, so Sync reports its own load error.
            return chain.proceed(request);
        }
        Response response = chain.proceed(request);
        if (isThread(request, response)) WebMoreChildren.prepare(request);
        return fallback(chain, request, form, response);
    }

    /**
     * [request] again through the web session when a [WebFallbackRule] covers [response]. [response]
     * when none does, or the session isn't the same account or can't answer either.
     */
    public static Response fallback(Chain chain, Request request, String form, Response response)
            throws IOException {
        WebFallbackRule rule = WebFallbackRule.of(request, response);
        if (rule == null) return response;
        // The account check makes another call on this chain, which needs this reply finished.
        response = buffered(response);
        Response replayed;
        WebViewTransport.SESSION_LOCK.lock();
        try {
            if (!sameAccount(chain, request)) return response;
            replayed = replayThroughWebSession(request, form);
        } catch (IOException error) {
            Log.w(TAG, "web account check failed", error);
            return response;
        } finally {
            WebViewTransport.SESSION_LOCK.unlock();
            WebSessionSettingsUi.refresh();
        }
        Log.i(TAG, "fallback " + rule + " status=" + response.code() + " web=" + (replayed == null ? -1 : replayed.code()));
        if (replayed != null && replayed.isSuccessful()) {
            response.close();
            return replayed;
        }
        if (replayed != null) replayed.close();
        return response;
    }

    private static Response buffered(Response response) throws IOException {
        okhttp3.ResponseBody body = response.body();
        okhttp3.MediaType type = body == null ? null : body.contentType();
        byte[] bytes = body == null ? new byte[0] : body.bytes();
        response.close();
        return response.newBuilder().body(okhttp3.ResponseBody.create(bytes, type)).build();
    }

    /** Sends the app's identity request, through the intercepted chain or a client of its own. */
    public interface Caller {
        Response call(Request request) throws IOException;
    }

    static boolean sameAccount(Chain chain, Request request) throws IOException {
        return sameAccount((Caller) chain::proceed, request);
    }

    static boolean sameAccount(Caller caller, Request request) throws IOException {
        if (request.header("Authorization") == null) return false;
        Request me = request.newBuilder().url(WebViewTransport.OAUTH_DOC).get()
                .removeHeader("If-None-Match").removeHeader("If-Modified-Since").build();
        String appName;
        try (Response response = caller.call(me)) {
            appName = name(response.code(), response.body() == null ? null : response.body().string());
        }
        if (appName == null || !appName.equalsIgnoreCase(WebCredentials.currentAccount())
                || !WebSessions.activate(appName)) return false;
        boolean hasCookie = WebViewTransport.hasSession();
        WebViewTransport.Result web = hasCookie ? WebViewTransport.fetch(WebSessionIdentity.URL,
                "GET", null, null, null, TIMEOUT_MS) : null;
        String webName = web != null && web.status == 200
                ? WebSessionIdentity.name(web.body) : null;
        if (!appName.equalsIgnoreCase(WebCredentials.currentAccount())) return false;
        if (appName.equalsIgnoreCase(webName)) {
            WebSessionSettingsUi.verified(webName);
            return true;
        }
        if (webName != null && !webName.equalsIgnoreCase(appName)) {
            if (WebSessions.mismatch(appName, webName)) {
                boolean restored = WebViewTransport.hasSession();
                WebViewTransport.Result check = restored ? WebViewTransport.fetch(
                        WebSessionIdentity.URL, "GET", null, null, null, TIMEOUT_MS) : null;
                String restoredName = check != null && check.status == 200
                        ? WebSessionIdentity.name(check.body) : null;
                if (appName.equalsIgnoreCase(restoredName)) {
                    WebSessionSettingsUi.verified(restoredName);
                    return true;
                }
                if (!restored || check != null && (check.status == 200
                        || check.status == 401 || check.status == 403)) WebLogin.refreshLater(appName);
            }
        } else if (webName == null && (!hasCookie || web != null && (web.status == 200
                || web.status == 401 || web.status == 403))) {
            WebLogin.refreshLater(appName);
        }
        Log.w(TAG, "web session missing, expired, or belongs to another account");
        return false;
    }

    private static String name(int status, String body) {
        if (status != 200 || body == null) return null;
        try {
            JSONObject json = new JSONObject(body);
            JSONObject data = json.optJSONObject("data");
            String name = (data == null ? json : data).optString("name", "");
            return name.isEmpty() ? null : name;
        } catch (JSONException error) {
            return null;
        }
    }

    /** Any successful thread load, whatever form of thread path Sync used. */
    private static boolean isThread(Request request, Response response) {
        return "GET".equals(request.method()) && response.isSuccessful()
                && HOST.equals(request.url().host())
                && request.url().pathSegments().contains("comments");
    }

    /** Replays the same request, authenticated by the web session instead of the app bearer. */
    private static Response replayThroughWebSession(Request request, String form) {
        String method = request.method();
        String payload = "POST".equals(method) ? form : null;
        if ("POST".equals(method) && payload == null) {
            Log.w(TAG, "cannot replay POST without its form: " + request.url().encodedPath());
            return null;
        }
        String contentType = request.body() == null || request.body().contentType() == null
                ? null : request.body().contentType().toString();
        WebViewTransport.Result result = WebViewTransport.fetch(request.url().toString(), method,
                payload, contentType, null, TIMEOUT_MS);
        if (result == null || result.status == 0) return null;
        Log.i(TAG, "web session served " + request.url().encodedPath() + " (" + result.status + ")");
        String type = result.contentType == null || result.contentType.isEmpty()
                ? "application/json" : result.contentType;
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(result.status).message("WebSession").header("Content-Type", type)
                .body(ResponseBody.create(result.body == null ? "" : result.body,
                        MediaType.get("application/json"))).build();
    }
}
