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
import android.webkit.WebResourceError;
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
 * through the Doctolib app ("Allow Doctolib assistant" patch).
 *
 * The companion binds to this service with a {@link Messenger} and sends
 * {@link #MSG_REQUEST} messages: {@code id}, {@code method}, {@code path}, for POST {@code body},
 * and optionally {@code site} ("fr", the default, or "de"). The service opens that country's
 * Doctolib site (www.doctolib.fr or www.doctolib.de, whose practitioners are not shared) in a
 * hidden WebView, with the app's cookies, and runs each request with fetch() from that page,
 * exactly as the app's search screen does.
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

    /** Country code the companion may ask for, and the site that serves it. The first is the default. */
    private static final String[][] SITES = {
            {"fr", "https://www.doctolib.fr"},
            {"de", "https://www.doctolib.de"},
    };
    private static final long PAGE_TIMEOUT_MS = 30_000;
    /**
     * Pauses before loading the page again when it failed (the network is often not back yet
     * when the phone wakes up from deep sleep). They fit in the companion's 45 s request timeout.
     */
    private static final long[] RELOAD_DELAYS_MS = {2_000, 4_000, 8_000, 15_000};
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
    /** One hidden page per site in use, by origin. */
    private final Map<String, Site> sites = new HashMap<>();
    private final Map<Integer, Pending> running = new HashMap<>();
    private final Map<Integer, Boolean> allowedUids = new HashMap<>();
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
            String origin = origin(data.getString("site"));
            if (origin == null) {
                pending.fail(403, "Site not allowed: " + data.getString("site"));
                return;
            }
            Site site = sites.get(origin);
            if (site == null) {
                site = new Site(origin);
                sites.put(origin, site);
            }
            site.queue.add(pending);
            site.ensurePage();
            site.drain();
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
        main.post(this::destroyPages);
        return false;
    }

    @Override
    public void onDestroy() {
        destroyPages();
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

    /** The site of a country code; null means the default. */
    static String origin(String country) {
        if (country == null || country.isEmpty()) return SITES[0][1];
        for (String[] site : SITES) {
            if (site[0].equals(country)) return site[1];
        }
        return null;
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

    private void destroyPages() {
        for (Site site : sites.values()) site.destroy();
        sites.clear();
        for (Pending pending : running.values()) pending.fail(0, "Service stopped");
        running.clear();
    }

    /** The hidden page of one site, and the requests waiting for it. */
    private final class Site {
        final String origin;
        final ArrayDeque<Pending> queue = new ArrayDeque<>();
        WebView webView;
        boolean pageReady;
        /** The last load of the page failed (no network): requests from it would all fail. */
        boolean loadFailed;
        /** Loads of the page so far, the first included. */
        int loads;

        Site(String origin) {
            this.origin = origin;
        }

        @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
        void ensurePage() {
            if (webView != null) return;
            pageReady = false;
            loads = 0;
            webView = new WebView(AvailabilityService.this);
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
                    // An error page finishes too, but it is not on the site: fetch() fails from it.
                    if (loadFailed) {
                        reload();
                        return;
                    }
                    pageReady = true;
                    Log.i(TAG, "Page ready: " + url);
                    drain();
                }

                @Override
                public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                    if (view != webView || !request.isForMainFrame()) return;
                    Log.w(TAG, "Page failed to load: " + error.getDescription());
                    loadFailed = true;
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
            load();
        }

        private void load() {
            loads++;
            loadFailed = false;
            // Any page of the site works as the origin of the requests; the app's cookies are shared
            // with its own WebViews. robots.txt is 2 kB, where the site's HTML pages weigh 2 MB.
            webView.loadUrl(origin + "/robots.txt");
            WebView loading = webView;
            int load = loads;
            main.postDelayed(() -> {
                if (webView == loading && !pageReady && loads == load && !loadFailed) {
                    Log.w(TAG, "Page did not finish loading, trying anyway");
                    pageReady = true;
                    drain();
                }
            }, PAGE_TIMEOUT_MS);
        }

        /** Loads the page again after a pause, or gives up and fails the waiting requests. */
        private void reload() {
            if (loads > RELOAD_DELAYS_MS.length) {
                Log.w(TAG, "Page did not load after " + loads + " tries, giving up");
                for (Pending pending : queue) pending.fail(0, "Doctolib did not answer: no network");
                queue.clear();
                // The next request starts over with a new page. Not destroyed from its own callback.
                WebView failed = webView;
                webView = null;
                pageReady = false;
                main.post(failed::destroy);
                return;
            }
            long delay = RELOAD_DELAYS_MS[loads - 1];
            Log.i(TAG, "Loading the page again in " + delay + " ms");
            WebView failed = webView;
            main.postDelayed(() -> {
                if (webView == failed && !pageReady) load();
            }, delay);
        }

        void destroy() {
            for (Pending pending : queue) pending.fail(0, "Service stopped");
            queue.clear();
            if (webView == null) return;
            webView.stopLoading();
            webView.destroy();
            webView = null;
            pageReady = false;
        }

        void drain() {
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
                        + "fetch(" + JSONObject.quote(origin + pending.path) + ",o)"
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
