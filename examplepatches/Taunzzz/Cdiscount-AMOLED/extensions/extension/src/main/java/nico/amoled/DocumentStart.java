package nico.amoled;

import android.graphics.Color;
import android.app.Activity;
import android.net.Uri;
import android.os.SystemClock;
import android.webkit.WebBackForwardList;
import android.webkit.WebHistoryItem;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.webkit.WebResourceResponse;
import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.WeakHashMap;
import android.os.Build;
import android.window.OnBackInvokedDispatcher;
import android.webkit.WebView;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import java.util.Arrays;
import java.util.HashSet;

/** Registers only a local, visual script. No JavaScript bridge or network interception. */
public final class DocumentStart {
    private DocumentStart() {}

    /** Handle gesture and button Back on API 33+, where legacy key events
     * are no longer sufficient. The Activity owns the callback's lifetime. */
    public static void installBackNavigation(Activity activity, WebView view) {
        if (activity == null || view == null || Build.VERSION.SDK_INT < 33) return;
        trace(view).activity = new WeakReference<>(activity);
        Api33.install(activity, view);
    }

    @android.annotation.TargetApi(33)
    private static final class Api33 {
        static void install(Activity activity, WebView view) {
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, () -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (view.canGoBack()) {
                        traceBack(view);
                        view.goBack();
                    } else {
                        activity.finishAfterTransition();
                    }
                });
        }
    }

    private static final WeakHashMap<WebView, NavTrace> traces = new WeakHashMap<>();

    private static final class NavTrace {
        WeakReference<Activity> activity = new WeakReference<>(null);
        BackAttempt back;
    }

    // A one-shot recovery is armed only by an explicit Android Back.
    private static final class BackAttempt {
        final int origin, size;
        final long began = SystemClock.elapsedRealtime();
        boolean started, failed, finished;
        BackAttempt(int origin, int size) { this.origin = origin; this.size = size; }
    }

    private static String itemUrl(WebBackForwardList list, int index) {
        if (index < 0 || index >= list.getSize()) return null;
        WebHistoryItem item = list.getItemAtIndex(index);
        return item == null ? null : item.getUrl();
    }

    private static boolean safeHistoryDestination(String address) {
        if (address == null || sensitive(address)) return false;
        Uri uri = Uri.parse(address);
        if (!"https".equalsIgnoreCase(uri.getScheme())) return false;
        String kind = category(address);
        return "CD-web".equals(kind) || "CD-compte".equals(kind) ||
            "CD-commande".equals(kind);
    }

    private static void armBack(WebView view, NavTrace t) {
        t.back = null;
        WebBackForwardList list = view.copyBackForwardList();
        int index = list.getCurrentIndex();
        String source = category(view.getUrl());
        if (index < 2 || !("CD-web".equals(source) || "CD-compte".equals(source)) ||
            !safeHistoryDestination(view.getUrl()) ||
            !"CD-commande".equals(category(itemUrl(list, index - 1)))) return;
        if (!safeHistoryDestination(itemUrl(list, index - 2))) {
            return;
        }
        t.back = new BackAttempt(index, list.getSize());
    }

    private static void recoverBack(WebView view, NavTrace t, BackAttempt a) {
        try {
            if (t.back != a) return;
            Activity activity = t.activity.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed() ||
                !view.isAttachedToWindow() || !activity.hasWindowFocus() || SystemClock.elapsedRealtime() - a.began > 3000) {
                t.back = null; return;
            }
            WebBackForwardList list = view.copyBackForwardList();
            int index = list.getCurrentIndex();
            if (list.getSize() != a.size || (index != a.origin && index != a.origin - 1)) {
                t.back = null; return;
            }
            if (!a.finished || index != a.origin - 1) {
                view.postDelayed(() -> recoverBack(view, t, a), 120);
                return;
            }
            // Only step past the confirmed failed history entry. Do not retry
            // it, reload it, submit a form, or bypass security/HTTP errors.
            String current = view.getUrl();
            String failedEntry = itemUrl(list, index);
            if (!a.failed || !"CD-commande".equals(category(failedEntry)) ||
                !(failedEntry.equals(current) || "erreur-WebView".equals(category(current))) ||
                !safeHistoryDestination(itemUrl(list, index - 1)) || !view.canGoBack()) {
                t.back = null; return;
            }
            t.back = null;
            view.goBack();
        } catch (RuntimeException ignored) { t.back = null; }
    }

    private static NavTrace trace(WebView view) {
        NavTrace result = traces.get(view);
        if (result == null) { result = new NavTrace(); traces.put(view, result); }
        return result;
    }

    private static String category(String address) {
        if (address == null || address.isEmpty()) return "vide";
        try {
            Uri uri = Uri.parse(address);
            String scheme = uri.getScheme();
            if (scheme == null) return "sans-schema";
            scheme = scheme.toLowerCase(Locale.ROOT);
            if ("http".equals(scheme) || "https".equals(scheme)) {
                String host = uri.getHost();
                if (host == null) return "web-inconnu";
                host = host.toLowerCase(Locale.ROOT);
                if ("clients.cdiscount.com".equals(host)) return "CD-compte";
                if ("order.cdiscount.com".equals(host)) return "CD-commande";
                if ("www.cdiscount.com".equals(host) || "cdiscount.com".equals(host)) return "CD-web";
                if (host.endsWith(".cdiscount.com")) return "CD-autre";
                return "web-externe";
            }
            if ("chrome-error".equals(scheme)) return "erreur-WebView";
            if ("about".equals(scheme)) return "about";
            if ("data".equals(scheme)) return "data";
            if ("file".equals(scheme) || "content".equals(scheme)) return "local";
            return "schema-autre";
        } catch (RuntimeException ignored) { return "inconnu"; }
    }

    // Conservative classification for safe recovery destinations.
    private static boolean sensitive(String address) {
        if (address == null) return false;
        try {
            Uri uri = Uri.parse(address);
            String host = uri.getHost();
            if (host == null) return false;
            host = host.toLowerCase(Locale.ROOT);
            if (!host.equals("cdiscount.com") && !host.endsWith(".cdiscount.com")) {
                // A third-party web page might host a payment or login.
                String scheme = uri.getScheme();
                return "https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme);
            }
            String path = uri.getPath();
            String route = ((path == null ? "" : path) + "#" +
                (uri.getFragment() == null ? "" : uri.getFragment())).toLowerCase(Locale.ROOT);
            if (host.matches(".*(?:^|\\.)(auth|authentication|login|secure|checkout|payment|paiement)(?:\\.|$).*")) return true;
            if (route.matches(".*(login|connexion|auth|oauth|password|checkout|payment|paiement|card|carte-bancaire|3ds|3d-secure|billing|register|inscription).*")) return true;
            if ("order.cdiscount.com".equals(host) && !route.matches("^/(account|customer|basket|cart|panier)(/|\\.|#|$).*")) return true;
            for (String key : new String[]{"tab","step","stage","page","view","action"}) {
                String value = uri.getQueryParameter(key);
                if (value != null && value.toLowerCase(Locale.ROOT).matches("cards?|payment.*|paiement|checkout|billing|login|connexion|password|auth|3ds")) return true;
            }
            return false;
        } catch (RuntimeException ignored) { return true; }
    }

    private static void traceBack(WebView view) {
        try {
            NavTrace t = trace(view);
            armBack(view, t);
        } catch (RuntimeException ignored) { /* recovery never blocks Back */ }
    }

    public static void tracePage(WebView view, String address, boolean finished) {
        if (view == null) return;
        try {
            NavTrace t = trace(view);
            BackAttempt a = t.back;
            if (a != null) {
                if (SystemClock.elapsedRealtime() - a.began > 3000) t.back = null;
                else if (!finished) {
                    if (a.started || !"CD-commande".equals(category(address))) t.back = null;
                    else a.started = true;
                } else if (a.started) {
                    if (a.failed && "CD-commande".equals(category(address))) a.finished = true;
                    // A normal successful navigation is never skipped.
                    else t.back = null;
                }
            }
        } catch (RuntimeException ignored) {}
    }

    public static void traceError(WebView view, WebResourceRequest request, WebResourceError error) {
        if (view == null || request == null || error == null || !request.isForMainFrame()) return;
        try {
            NavTrace t = trace(view);
            BackAttempt a = t.back;
            if (a != null) {
                WebBackForwardList list = view.copyBackForwardList();
                String target = itemUrl(list, a.origin - 1);
                String failed = request.getUrl().toString();
                if (a.started && !a.failed && error.getErrorCode() == -1 &&
                    SystemClock.elapsedRealtime() - a.began <= 3000 &&
                    list.getSize() == a.size && target != null && target.equals(failed) &&
                    "CD-commande".equals(category(failed))) {
                    a.failed = true;
                    view.postDelayed(() -> recoverBack(view, t, a), 120);
                } else {
                    t.back = null;
                }
            }
        } catch (RuntimeException ignored) {}
    }

    public static void traceHttpError(WebView view, WebResourceRequest request, WebResourceResponse error) {
        if (view == null || request == null || error == null || !request.isForMainFrame()) return;
        try {
            NavTrace t = trace(view);
            t.back = null;
        } catch (RuntimeException ignored) {}
    }

    public static boolean amoledEnabled() { return false; }
    public static boolean scrollTopEnabled() { return false; }

    private static String selectedScript(String script) {
        int split = script.indexOf("\n/* NICO_SCROLL_TOP */\n");
        if (split < 0) return "";
        String theme = amoledEnabled() ? script.substring(0, split) : "";
        String top = scrollTopEnabled() ? script.substring(split) : "";
        return theme + top;
    }

    public static void backgroundIfAmoled(WebView view) {
        if (view != null && amoledEnabled()) view.setBackgroundColor(Color.BLACK);
    }

    public static void finish(WebView view, String script) {
        if (view != null) view.evaluateJavascript(selectedScript(script), null);
    }

    public static void install(WebView view, String script) {
        if (view == null) return;
        backgroundIfAmoled(view);
        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                WebViewCompat.addDocumentStartJavaScript(view, selectedScript(script),
                    new HashSet<>(Arrays.asList("https://cdiscount.com", "https://*.cdiscount.com")));
            }
        } catch (RuntimeException | LinkageError unavailable) {
            // The original page-finished callback remains as a fallback.
            android.util.Log.w("NicoAMOLED", "Document-start script unavailable", unavailable);
        }
    }
}
