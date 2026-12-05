/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.doctolib;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Lets a companion app (the slot alert app) run Doctolib's own search and availability requests
 * through the Doctolib app ("Availability service" patch).
 *
 * The companion binds to this service with a {@link Messenger} and sends
 * {@link #MSG_REQUEST} messages: {@code id}, {@code method}, {@code path} and, for POST,
 * {@code body}. The service opens www.doctolib.fr in a hidden WebView, with the app's cookies,
 * and runs each request with fetch() from that page, exactly as the app's search screen does.
 * The answer is a {@link #MSG_RESPONSE} message with {@code id}, {@code status} and {@code body}
 * (or {@code error}).
 *
 * Only callers signed with an allowed certificate are served, and only the read-only search
 * and availability paths below can be requested.
 */
@SuppressWarnings("unused")
public final class AvailabilityService extends Service {
    private static final String TAG = "DoctolibAvailability";

    public static final int MSG_REQUEST = 1;
    public static final int MSG_RESPONSE = 2;

    private static final String ORIGIN = "https://www.doctolib.fr";
    private static final long PAGE_TIMEOUT_MS = 30_000;
    private static final long REQUEST_TIMEOUT_MS = 30_000;

    /** GET or POST paths the companion may ask for (all read-only). */
    private static final String[] ALLOWED_PATHS = {
            "/search/availabilities.json",
            "/patient-health-search/api/v1/hcp/search",
            "/patient-health-search/api/v1/filters",
            "/online_booking/api/slot_selection_funnel/v1/info.json",
            // Suggestions of the search screen: specialties and profiles, then places.
            "/patient-health-search/api/v1/autocomplete",
            "/patient_app/place_autocomplete.json",
            // Resolves a suggested place to the search path, which holds its coordinates.
            "/patient_app/search_doctors.json",
            // Search page: holds the coordinates of a city, postal code or street without number.
            "/search",
    };

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ArrayDeque<Pending> queue = new ArrayDeque<>();
    private final Map<Integer, Pending> running = new HashMap<>();
    private final Map<Integer, Boolean> allowedUids = new HashMap<>();
    private WebView webView;
    private boolean pageReady;
    private int nextCallId;

    private final Messenger messenger = new Messenger(new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
            if (message.what != MSG_REQUEST) return;
            Bundle data = message.getData();
            Pending pending = new Pending(message.replyTo, data.getInt("id"),
                    String.valueOf(data.getString("method", "GET")).toUpperCase(Locale.ROOT),
                    data.getString("path", ""), data.getString("body"));
            if (!isAllowedCaller(message.sendingUid)) {
                pending.fail(403, "Caller not allowed");
                return;
            }
            if (!isAllowedPath(pending.path) || !(pending.method.equals("GET") || pending.method.equals("POST"))) {
                pending.fail(403, "Request not allowed: " + pending.method + " " + pending.path);
                return;
            }
            queue.add(pending);
            ensurePage();
            drain();
        }
    });

    /** Replaced by the patch with the SHA-256 digests (lowercase hex, comma separated) of the allowed callers. */
    private static String allowedCertificates() {
        return "";
    }

    @Override
    public IBinder onBind(Intent intent) {
        return messenger.getBinder();
    }

    @Override
    public boolean onUnbind(Intent intent) {
        main.post(this::destroyWebView);
        return false;
    }

    @Override
    public void onDestroy() {
        destroyWebView();
        super.onDestroy();
    }

    // region Caller and path checks

    private boolean isAllowedCaller(int uid) {
        Boolean cached = allowedUids.get(uid);
        if (cached != null) return cached;
        boolean allowed = false;
        try {
            String allowedList = allowedCertificates().toLowerCase(Locale.ROOT);
            String[] packages = getPackageManager().getPackagesForUid(uid);
            if (packages != null) {
                for (String packageName : packages) {
                    for (String digest : certificateDigests(packageName)) {
                        if (!digest.isEmpty() && allowedList.contains(digest)) allowed = true;
                    }
                }
            }
            if (!allowed) Log.w(TAG, "Refused caller uid " + uid);
        } catch (Throwable e) {
            Log.w(TAG, "Cannot check caller", e);
        }
        allowedUids.put(uid, allowed);
        return allowed;
    }

    @SuppressWarnings("deprecation")
    private String[] certificateDigests(String packageName) throws Exception {
        PackageManager pm = getPackageManager();
        Signature[] signatures;
        if (Build.VERSION.SDK_INT >= 28) {
            PackageInfo info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES);
            signatures = info.signingInfo == null ? new Signature[0]
                    : info.signingInfo.getApkContentsSigners();
        } else {
            signatures = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES).signatures;
        }
        String[] digests = new String[signatures.length];
        for (int i = 0; i < signatures.length; i++) {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(signatures[i].toByteArray());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            digests[i] = hex.toString();
        }
        return digests;
    }

    static boolean isAllowedPath(String path) {
        if (path == null || !path.startsWith("/") || path.startsWith("//") || path.contains("..")) return false;
        String bare = path.split("\\?", 2)[0];
        for (String allowed : ALLOWED_PATHS) {
            if (bare.equals(allowed)) return true;
        }
        return false;
    }

    // endregion

    // region Hidden WebView

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    private void ensurePage() {
        if (webView != null) return;
        pageReady = false;
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(false);
        settings.setBlockNetworkImage(true);
        webView.addJavascriptInterface(new Bridge(), "MorpheAvailability");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (view != webView || pageReady) return;
                pageReady = true;
                Log.i(TAG, "Page ready: " + url);
                drain();
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String host = request.getUrl().getHost();
                String path = request.getUrl().getPath();
                if (host == null) return null;
                boolean media = host.startsWith("media.") || (path != null
                        && path.matches(".*\\.(png|jpe?g|gif|webp|svg|ico|woff2?|ttf|mp4)$"));
                if (NetworkHooks.isTrackingHost(host) || media) {
                    return new WebResourceResponse("text/plain", "utf-8", 204, "Blocked", null,
                            new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }
        });
        // Any page of the site works as the origin of the requests; the app's cookies are shared
        // with its own WebViews. robots.txt is 2 kB, where the site's HTML pages weigh 2 MB.
        webView.loadUrl(ORIGIN + "/robots.txt");
        main.postDelayed(() -> {
            if (webView != null && !pageReady) {
                Log.w(TAG, "Page did not finish loading, trying anyway");
                pageReady = true;
                drain();
            }
        }, PAGE_TIMEOUT_MS);
    }

    private void destroyWebView() {
        if (webView == null) return;
        webView.stopLoading();
        webView.destroy();
        webView = null;
        pageReady = false;
        for (Pending pending : running.values()) pending.fail(0, "Service stopped");
        running.clear();
        for (Pending pending : queue) pending.fail(0, "Service stopped");
        queue.clear();
    }

    private void drain() {
        if (webView == null || !pageReady) return;
        while (!queue.isEmpty()) {
            Pending pending = queue.poll();
            int callId = ++nextCallId;
            running.put(callId, pending);
            String script = "(function(){var t=document.querySelector('meta[name=csrf-token]');"
                    + "var o={method:" + JSONObject.quote(pending.method) + ",credentials:'include',"
                    + "headers:{'accept':'application/json','content-type':'application/json',"
                    + "'x-csrf-token':t?t.content:''}};"
                    + (pending.body != null ? "o.body=" + JSONObject.quote(pending.body) + ";" : "")
                    + "fetch(" + JSONObject.quote(ORIGIN + pending.path) + ",o)"
                    + ".then(function(r){return r.text().then(function(b){MorpheAvailability.done("
                    + callId + ",r.status,b,null);});})"
                    + ".catch(function(e){MorpheAvailability.done(" + callId + ",0,null,String(e));});"
                    + "})();";
            webView.evaluateJavascript(script, null);
            main.postDelayed(() -> {
                Pending late = running.remove(callId);
                if (late != null) late.fail(0, "Timeout");
            }, REQUEST_TIMEOUT_MS);
        }
    }

    private final class Bridge {
        @JavascriptInterface
        public void done(int callId, int status, String body, String error) {
            main.post(() -> {
                Pending pending = running.remove(callId);
                if (pending == null) return;
                if (error != null) pending.fail(status, error);
                else pending.reply(status, body);
            });
        }
    }

    // endregion

    private static final class Pending {
        final Messenger replyTo;
        final int id;
        final String method;
        final String path;
        final String body;

        Pending(Messenger replyTo, int id, String method, String path, String body) {
            this.replyTo = replyTo;
            this.id = id;
            this.method = method;
            this.path = path;
            this.body = body;
        }

        void reply(int status, String body) {
            send(status, body, null);
        }

        void fail(int status, String error) {
            Log.w(TAG, "Request " + method + " " + path + " failed: " + error);
            send(status, null, error);
        }

        private void send(int status, String body, String error) {
            if (replyTo == null) return;
            Message message = Message.obtain(null, MSG_RESPONSE);
            Bundle data = new Bundle();
            data.putInt("id", id);
            data.putInt("status", status);
            if (body != null) data.putString("body", body);
            if (error != null) data.putString("error", error);
            message.setData(data);
            try {
                replyTo.send(message);
            } catch (RemoteException e) {
                Log.w(TAG, "Caller is gone", e);
            }
        }
    }
}
