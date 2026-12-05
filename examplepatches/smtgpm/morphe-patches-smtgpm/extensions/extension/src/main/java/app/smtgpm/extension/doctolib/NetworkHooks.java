/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.doctolib;

import android.net.Uri;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;

/**
 * Hooks on the app's two ways to the network: an interceptor added to the OkHttp client that
 * React Native's fetch uses (every request of the app's JavaScript code), and the
 * shouldInterceptRequest of the app's WebViews, which show pages of the doctolib.fr site (search
 * results, among others).
 */
@SuppressWarnings("unused")
public final class NetworkHooks {
    private static final String TAG = "DoctolibNetwork";
    /** Longest body logged; logcat cuts lines at about 4000 bytes, so bodies are split. */
    private static final int LOG_LIMIT = 64 * 1024;
    private static final int LOG_CHUNK = 3000;

    private NetworkHooks() {
    }

    /** Replaced by "Disable analytics and tracking" to return true. */
    private static boolean blockTracking() {
        return false;
    }

    /** Replaced by "Disable AI features" to return true. */
    private static boolean disableAi() {
        return false;
    }

    /** Replaced by "Log network requests" to return true. */
    private static boolean logRequests() {
        return false;
    }

    /** Called with the builder that OkHttpClientProvider.createClientBuilder() returns. */
    public static OkHttpClient.Builder onClientBuilder(OkHttpClient.Builder builder) {
        if (logRequests()) enableWebViewDebugging();
        try {
            if (blockTracking() || disableAi() || logRequests()) builder.addInterceptor(new Hook());
        } catch (Throwable e) {
            Log.w(TAG, "Cannot add interceptor", e);
        }
        return builder;
    }

    /** Lets Chrome DevTools (chrome://inspect) attach to the app's WebViews. */
    private static void enableWebViewDebugging() {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            try {
                android.webkit.WebView.setWebContentsDebuggingEnabled(true);
            } catch (Throwable e) {
                Log.w(TAG, "Cannot enable WebView debugging", e);
            }
        });
    }

    /** Called by the shouldInterceptRequest that the patch adds to RNCWebViewClient. */
    public static WebResourceResponse interceptWebRequest(WebResourceRequest request) {
        try {
            Uri url = request.getUrl();
            String host = url.getHost();
            boolean blocked = blockTracking() && host != null && isTrackingHost(host);
            if (logRequests()) log((blocked ? "WEB BLOCKED " : "WEB ") + request.getMethod() + " " + url);
            if (blocked) {
                return new WebResourceResponse("text/plain", "utf-8", 204, "Blocked", null,
                        new ByteArrayInputStream(new byte[0]));
            }
        } catch (Throwable e) {
            Log.w(TAG, "Cannot check web request", e);
        }
        return null;
    }

    /** Hosts of the in-house and third-party analytics the app and the site send to. */
    static boolean isTrackingHost(String host) {
        host = host.toLowerCase(Locale.ROOT);
        return host.startsWith("events-logs.doctolib.")
                || host.startsWith("events-logs-staging.doctolib.")
                || host.startsWith("metrics.doctolib.")
                || host.equals("adjust.com") || host.endsWith(".adjust.com")
                || host.endsWith(".adjust.io") || host.endsWith(".adjust.world")
                || host.equals("sentry.io") || host.endsWith(".sentry.io")
                || host.endsWith(".datadoghq.eu") || host.endsWith(".datadoghq.com")
                || isDomain(host, "datadoghq-browser-agent.com")
                || host.endsWith(".screeb.app")
                || isDomain(host, "google-analytics.com") || isDomain(host, "googletagmanager.com")
                || isDomain(host, "doubleclick.net") || isDomain(host, "googleadservices.com")
                || isDomain(host, "connect.facebook.net") || isDomain(host, "analytics.tiktok.com")
                || isDomain(host, "bat.bing.com") || isDomain(host, "clarity.ms")
                || isDomain(host, "hotjar.com") || isDomain(host, "contentsquare.net");
    }

    private static boolean isDomain(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    private static final class Hook implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            String host = request.url().host();

            if (blockTracking() && isTrackingHost(host)) {
                if (logRequests()) Log.i(TAG, "BLOCKED " + request.method() + " " + request.url());
                return new Response.Builder()
                        .request(request)
                        .protocol(Protocol.HTTP_1_1)
                        .code(204)
                        .message("Blocked")
                        .body(ResponseBody.create("", MediaType.parse("text/plain")))
                        .build();
            }

            long start = System.currentTimeMillis();
            if (logRequests()) log("--> " + request.method() + " " + request.url() + bodyOf(request));
            Response response = chain.proceed(request);

            if (disableAi() && response.isSuccessful() && isConfiguration(request)) {
                response = AiSwitches.rewrite(response);
            }

            if (logRequests()) {
                String body = "";
                try {
                    body = response.peekBody(LOG_LIMIT).string();
                } catch (Throwable ignored) {
                }
                log("<-- " + response.code() + " " + request.url() + " ("
                        + (System.currentTimeMillis() - start) + " ms) " + body);
            }
            return response;
        }
    }

    /** The app configuration, whose feature_switches turn the app's features on and off. */
    private static boolean isConfiguration(Request request) {
        String path = request.url().encodedPath();
        return path.startsWith("/patient_mobile_app/configuration_api/") && path.endsWith("/configuration");
    }

    private static void log(String text) {
        if (text.length() > LOG_LIMIT) text = text.substring(0, LOG_LIMIT) + "…";
        for (int i = 0; i < text.length(); i += LOG_CHUNK) {
            Log.i(TAG, (i == 0 ? "" : "  … ") + text.substring(i, Math.min(text.length(), i + LOG_CHUNK)));
        }
    }

    private static String bodyOf(Request request) {
        try {
            RequestBody body = request.body();
            if (body == null || body.contentLength() > 256 * 1024) return "";
            Buffer buffer = new Buffer();
            body.writeTo(buffer);
            return " " + buffer.readUtf8();
        } catch (Throwable e) {
            return "";
        }
    }
}
