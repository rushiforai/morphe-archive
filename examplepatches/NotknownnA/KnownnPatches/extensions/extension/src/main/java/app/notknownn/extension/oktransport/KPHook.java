package app.notknownn.extension.oktransport;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.lang.ref.WeakReference;
import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Entry point called from the patched {@code oktransit/MainActivity}.
 *
 * <p>The extension is compiled without the app on its classpath, so the injected smali passes the
 * activity as the framework supertype {@link Activity} and the live WebView as {@link WebView}.</p>
 *
 * <p>Two calls are part of the bytecode ABI:</p>
 * <ul>
 *   <li>{@link #install(Activity, WebView)} – right after
 *       {@code addJavascriptInterface(..., "otmAndroidBridge")} in {@code onCreate};</li>
 *   <li>{@link #handleResult(Activity, int, int, Intent)} – at the top of
 *       {@code onActivityResult(IILandroid/content/Intent;)V}.</li>
 * </ul>
 */
public final class KPHook {

    private static final String TAG = KPConstants.TAG;

    /** File I/O never runs on the UI or JavaBridge thread. */
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private static WeakReference<Activity> sActivity = new WeakReference<Activity>(null);
    private static WeakReference<WebView> sWebView = new WeakReference<WebView>(null);

    /** Per-session token injected into the main frame and required by every bridge call. */
    private static volatile String sToken = "";

    /** Last top-level URL reported by the WebViewClient; read by the bridge thread. */
    private static volatile String sUrl = "";

    /** Export payloads keyed by the token that handed them over. */
    private static final Map<String, String> sPendingExports = new ConcurrentHashMap<String, String>();
    private static volatile String sPendingExportToken;
    private static volatile String sPendingImportToken;

    private KPHook() {}

    /**
     * Called from {@code MainActivity.onCreate} immediately after the app registers its
     * {@code otmAndroidBridge} and before either {@code loadUrl} call.
     */
    public static void install(Activity activity, WebView webView) {
        if (activity == null || webView == null) {
            return;
        }

        sActivity = new WeakReference<Activity>(activity);
        sWebView = new WeakReference<WebView>(webView);
        sToken = newToken();
        // getUrl() can be null on the restoreState path; the app is the only host that gets the
        // token, so seed the app origin instead of leaving the bridge disabled.
        try {
            String initialUrl = webView.getUrl();
            sUrl = (initialUrl == null || initialUrl.isEmpty())
                ? "https://" + KPConstants.HOST
                : initialUrl;
        } catch (Throwable ignored) {
            sUrl = "https://" + KPConstants.HOST;
        }

        // The app's bridge stays untouched; this one is exposed under a separate, unlikely name.
        try {
            webView.addJavascriptInterface(new KPBridge(sToken), KPConstants.BRIDGE_NAME);
        } catch (Throwable t) {
            Log.e(TAG, "Could not register the KnownnPatches bridge", t);
        }

        // Keep the app's WebViewClient as a delegate. getWebViewClient() is API 26+; 1.53
        // installs a real client (LP4/v) whose shouldOverrideUrlLoading handles external links,
        // and KPWebClient delegates both overloads to it. On API 24/25 getWebViewClient() is
        // unavailable, so original stays null (documented limitation: the app's URL override is
        // replaced there). The 1.51 client was a no-op, so 1.51 behavior is unchanged.
        WebViewClient original = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                original = webView.getWebViewClient();
            } catch (Throwable ignored) {
                original = null;
            }
        }
        if (original instanceof KPWebClient) {
            // install() can run again on activity recreation; do not build a delegate chain.
            original = ((KPWebClient) original).delegate();
        }
        try {
            webView.setWebViewClient(new KPWebClient(original));
        } catch (Throwable t) {
            Log.e(TAG, "Could not install the KnownnPatches WebViewClient", t);
        }

        // The restoreState path skips loadUrl, so re-seed the token/bootstrap once attached.
        webView.post(new Runnable() {
            @Override
            public void run() {
                try {
                    String current = webView.getUrl();
                    if (current == null || current.isEmpty()) {
                        current = "https://" + KPConstants.HOST;
                    }
                    setCurrentUrl(current);
                    injectToken(webView);
                    webView.evaluateJavascript(KPJs.BOOTSTRAP_JS, null);
                } catch (Throwable t) {
                    Log.e(TAG, "Could not bootstrap the restored page", t);
                }
            }
        });
    }

    /**
     * Called at the top of {@code MainActivity.onActivityResult(IILandroid/content/Intent;)V}
     * (the method has {@code .locals 0}, so only the four parameter registers are used).
     */
    public static void handleResult(Activity activity, int requestCode, int resultCode, Intent data) {
        if (activity == null) {
            return;
        }

        if (requestCode == KPConstants.REQ_EXPORT) {
            final String token = sPendingExportToken;
            sPendingExportToken = null;
            if (token == null) {
                return;
            }
            // Remove even when the picker was cancelled so a cancelled export cannot keep a
            // multi-MB payload alive for the rest of the process.
            final String json = sPendingExports.remove(token);
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null
                || json == null) {
                return;
            }
            final Uri uri = data.getData();
            IO.execute(new Runnable() {
                @Override
                public void run() {
                    KPBackup.write(activity.getContentResolver(), uri, json);
                }
            });
        } else if (requestCode == KPConstants.REQ_IMPORT) {
            final String token = sPendingImportToken;
            sPendingImportToken = null;
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null
                || token == null) {
                return;
            }
            final Uri uri = data.getData();
            IO.execute(new Runnable() {
                @Override
                public void run() {
                    String json = KPBackup.read(activity.getContentResolver(), uri);
                    if (!KPBackup.isValid(json)) {
                        Log.w(TAG, "Rejected an invalid KnownnPatches backup file");
                        notifyImportError();
                        return;
                    }
                    final WebView webView = sWebView.get();
                    if (webView == null) {
                        return;
                    }
                    // JSONObject.quote() is a JSON string literal, which is valid JavaScript.
                    final String call = "window.__kpImport && window.__kpImport("
                        + KPBackup.quoteForJs(json) + ")";
                    webView.post(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                webView.evaluateJavascript(call, null);
                            } catch (Throwable t) {
                                Log.e(TAG, "Could not deliver the import to the page", t);
                            }
                        }
                    });
                }
            });
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Package-private helpers
    // ---------------------------------------------------------------------------------------------

    static String token() {
        return sToken;
    }

    static Activity activityOrNull() {
        return sActivity.get();
    }

    static void setCurrentUrl(String url) {
        sUrl = url == null ? "" : url;
    }

    /**
     * The bridge is exposed to every frame, so it only accepts calls while the top-level page is
     * the Madrid transport web app. This is a string-only check so it is safe on the bridge thread.
     */
    static boolean sameOrigin() {
        String url = sUrl;
        if (url == null) {
            return false;
        }
        return startsWithHost(url, "https://" + KPConstants.HOST)
            || startsWithHost(url, "https://www." + KPConstants.HOST);
    }

    private static boolean startsWithHost(String url, String hostPrefix) {
        return url.equals(hostPrefix)
            || url.startsWith(hostPrefix + "/")
            || url.startsWith(hostPrefix + ":");
    }

    static void setPendingExport(String token, String json) {
        if (token == null || json == null) {
            return;
        }
        sPendingExports.put(token, json);
        sPendingExportToken = token;
    }

    static void setPendingImport(String token) {
        sPendingImportToken = token;
    }

    /** Tells the page that the selected file was unreadable or failed validation. */
    private static void notifyImportError() {
        final WebView webView = sWebView.get();
        if (webView == null) {
            return;
        }
        webView.post(new Runnable() {
            @Override
            public void run() {
                try {
                    webView.evaluateJavascript(
                        "window.__kpImportError && window.__kpImportError()", null);
                } catch (Throwable ignored) {
                    // Best effort: the page may already be gone.
                }
            }
        });
    }

    static void injectToken(WebView webView) {
        try {
            webView.evaluateJavascript(
                "window.__kpToken=" + KPBackup.quoteForJs(sToken) + ";", null);
        } catch (Throwable t) {
            Log.e(TAG, "Could not inject the KnownnPatches token", t);
        }
    }

    static void runOnUi(Activity activity, Runnable action) {
        activity.runOnUiThread(action);
    }

    private static String newToken() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        StringBuilder sb = new StringBuilder(32);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
