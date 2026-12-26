package app.patchlab.obsidian;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Main entrypoints invoked from Morphe bytecode hooks in md.obsidian.MainActivity
 * and com.getcapacitor.BridgeActivity.
 */
public final class PatchLabRuntime {
    private static final String TAG = "PatchLabObsidian";
    private static final Pattern APP_JS_TAG = Pattern.compile("<script\\b[^>]*\\bsrc=[\"']app\\.js[\"'][^>]*>\\s*</script>", Pattern.CASE_INSENSITIVE);
    private static volatile long bootTimestampMs = System.currentTimeMillis();
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile WebView currentWebView;
    private static volatile Context appContext;

    private PatchLabRuntime() {}

    public static long getBootTimestampMs() {
        return bootTimestampMs;
    }

    public static void onMainActivityCreate(Activity activity, WebView webView) {
        if (activity == null) return;
        bootTimestampMs = System.currentTimeMillis();
        appContext = activity.getApplicationContext();
        currentActivity = new WeakReference<>(activity);
        currentWebView = webView;
        try {
            PatchLabPrefs.init(activity);
            PatchLabKeystore.init(activity);
            PatchLabAndroidIntegration.ensureNotificationChannel(activity);
            PatchLabSecurity.applyPrivateVaultMode(activity);
            PatchLabAndroidIntegration.applyAmoledSystemBars(activity);

            if (webView != null) {
                webView.addJavascriptInterface(new PatchLabBridge(activity, webView), "PatchLabNative");
                Log.i(TAG, "PatchLabNative JavascriptInterface attached to CapacitorWebView");
            }
            PatchLabAndroidIntegration.handleIncomingIntent(activity, webView, activity.getIntent());
            Log.i(TAG, "PatchLab Obsidian Advanced initialized (compiled features: " + PatchLabPrefs.getCompiledFeatures().length() + ")");
        } catch (Throwable t) {
            Log.e(TAG, "Error during PatchLab init", t);
        }
    }

    public static void onActivityResume(Activity activity) {
        try {
            PatchLabPrefs.init(activity);
            PatchLabSecurity.onResume(activity);
            PatchLabAndroidIntegration.applyAmoledSystemBars(activity);
        } catch (Throwable t) {
            Log.e(TAG, "onActivityResume error", t);
        }
    }

    public static void onActivityPause(Activity activity) {
        try {
            PatchLabSecurity.onPause();
        } catch (Throwable ignored) {}
    }

    public static void onNewIntent(Activity activity, Intent intent) {
        try {
            PatchLabAndroidIntegration.handleIncomingIntent(activity, currentWebView, intent);
        } catch (Throwable ignored) {}
    }

    public static void onActivityResult(Activity activity, int requestCode, int resultCode, Intent data) {
        try {
            if (requestCode == PatchLabSecurity.REQ_DEVICE_CREDENTIAL) {
                PatchLabSecurity.onDeviceCredentialResult(activity, resultCode);
            } else if (requestCode == PatchLabAndroidIntegration.REQ_SAF_TREE) {
                PatchLabAndroidIntegration.onSafFolderResult(activity, currentWebView, resultCode, data);
            }
        } catch (Throwable ignored) {}
    }

    public static void onActivityDestroy(Activity activity) {
        try {
            PatchLabSecurity.onActivityDestroy(activity);
            Activity active = currentActivity.get();
            if (activity == null || (activity == active && activity.isFinishing())) {
                PatchLabLocalServer.stop();
                currentWebView = null;
            }
        } catch (Throwable ignored) {}
    }

    private static final ThreadLocal<WebResourceRequest> LAST_REQUEST = new ThreadLocal<>();

    public static WebResourceResponse onPreIntercept(WebView webView, WebResourceRequest request) {
        try {
            LAST_REQUEST.set(request);
            if (request == null || request.getUrl() == null) return null;
            String path = request.getUrl().getPath();
            if (path == null || !path.startsWith("/patchlab/")) return null;
            Context ctx = appContext != null ? appContext : (webView != null ? webView.getContext() : null);
            if (ctx == null) return null;
            String rel = path.substring(1);
            if (rel.contains("..")) return null;
            InputStream assetStream = ctx.getAssets().open("public/" + rel);
            Map<String, String> headers = new HashMap<>();
            headers.put("Cache-Control", "no-store");
            LAST_REQUEST.remove();
            return new WebResourceResponse(mimeFor(rel), "UTF-8", 200, "OK", headers, assetStream);
        } catch (Throwable t) {
            Log.e(TAG, "onPreIntercept error", t);
            return null;
        }
    }

    public static WebResourceResponse onPostIntercept(WebResourceResponse originalResponse) {
        WebResourceRequest request = LAST_REQUEST.get();
        LAST_REQUEST.remove();
        try {
            if (request == null || request.getUrl() == null || originalResponse == null || originalResponse.getData() == null) {
                return originalResponse;
            }
            String path = request.getUrl().getPath();
            if ("/".equals(path) || "/index.html".equals(path)) {
                byte[] htmlBytes = readStream(originalResponse.getData());
                String html = new String(htmlBytes, StandardCharsets.UTF_8);
                if (!html.contains("patchlab-runtime.js")) {
                    if (html.contains("</head>")) {
                        html = html.replace(
                                "</head>",
                                "\t<link href=\"patchlab/patchlab.css\" type=\"text/css\" rel=\"stylesheet\"/>\n</head>"
                        );
                    }
                    Matcher m = APP_JS_TAG.matcher(html);
                    if (m.find()) {
                        String orig = m.group();
                        html = html.replace(
                                orig,
                                "<script type=\"text/javascript\" src=\"patchlab/patchlab-preboot.js\"></script>\n"
                                        + orig + "\n"
                                        + "<script type=\"text/javascript\" defer src=\"patchlab/patchlab-runtime.js\"></script>"
                        );
                    } else if (html.contains("</body>")) {
                        html = html.replace(
                                "</body>",
                                "<script type=\"text/javascript\" src=\"patchlab/patchlab-preboot.js\"></script>\n"
                                        + "<script type=\"text/javascript\" defer src=\"patchlab/patchlab-runtime.js\"></script>\n</body>"
                        );
                    }
                }
                Map<String, String> headers = new HashMap<>();
                if (originalResponse.getResponseHeaders() != null) {
                    for (Map.Entry<String, String> entry : originalResponse.getResponseHeaders().entrySet()) {
                        if (entry.getKey() != null && !"content-length".equalsIgnoreCase(entry.getKey())) {
                            headers.put(entry.getKey(), entry.getValue());
                        }
                    }
                }
                return new WebResourceResponse(
                        "text/html", "UTF-8",
                        originalResponse.getStatusCode() > 0 ? originalResponse.getStatusCode() : 200,
                        "OK",
                        headers,
                        new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8))
                );
            }
        } catch (Throwable t) {
            Log.e(TAG, "onPostIntercept error", t);
        }
        return originalResponse;
    }

    private static String mimeFor(String path) {
        if (path.endsWith(".js") || path.endsWith(".mjs")) return "application/javascript";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".json")) return "application/json";
        if (path.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private static byte[] readStream(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (InputStream is = in) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }
}
