package app.x70ny0.extension.tvi;

import android.net.Uri;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Patches TVI Player's web app as the WebView loads it. The app shows TVI's own page
 * (https://tviplayer.iol.pt/apptv/index.html), which pulls the web app bundle (index.js) from the
 * same folder. Three requests are answered here:
 *
 * - The page is downloaded and gets one more script tag, so the preload script runs before the
 *   web app.
 * - The preload script that tag asks for.
 * - The web app bundle is downloaded, edited by {@link WebAppPatches} and handed to the WebView.
 *
 * Nothing of TVI's is stored in the APK, so the app keeps following upstream updates.
 */
@SuppressWarnings("unused")
public final class WebPatcher {
    private static final String TAG = "x70ny0";
    private static final String HOST = "tviplayer.iol.pt";
    private static final String APP_PATH = "/apptv/";
    private static final String PAGE_FILE = "index.html";
    private static final String BUNDLE_FILE = "index.js";
    private static final String PRELOAD_FILE = "x70ny0-preload.js";
    private static final String BASE_URL = "https://" + HOST + APP_PATH;
    private static final String PRELOAD_TAG = "<script src=\"./" + PRELOAD_FILE + "\"></script>";

    // Used when the page cannot be downloaded: The same page with nothing but the web app in it.
    private static final String FALLBACK_PAGE =
        "<!DOCTYPE html><html lang=\"pt\"><head><meta charset=\"UTF-8\" />"
            + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />"
            + "<title>TVI PLAYER</title>" + PRELOAD_TAG
            + "<script type=\"module\" crossorigin src=\"./" + BUNDLE_FILE + "\"></script>"
            + "<link rel=\"stylesheet\" href=\"./index.css\"></head>"
            + "<body><div id=\"root\"></div></body></html>";

    private static final Object LOCK = new Object();
    private static String cachedBundle;
    private static boolean missesReported;

    private WebPatcher() {}

    /**
     * The preload script (guest profile, consent bypass, local lists, request filters). The patch
     * replaces this body with the real script when it is applied.
     */
    private static String preloadScript() {
        return "";
    }

    /** A replacement response for the request, or null to let the WebView load it as usual. */
    public static WebResourceResponse intercept(WebView view, WebResourceRequest request) {
        try {
            Uri uri = request.getUrl();
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null) return null;

            if (!HOST.equals(host) || !path.startsWith(APP_PATH)) return null;

            String file = path.substring(APP_PATH.length());
            if (file.isEmpty() || PAGE_FILE.equals(file)) return page(request);
            if (PRELOAD_FILE.equals(file)) return script(preloadScript());
            if (BUNDLE_FILE.equals(file)) {
                String bundle = bundle(view, request);
                return bundle == null ? null : script(bundle);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Web patch failed, loading the original", t);
        }
        return null;
    }

    private static WebResourceResponse page(WebResourceRequest request) {
        String html = download(BASE_URL + PAGE_FILE, request);
        int head = html == null ? -1 : html.indexOf("<head>");
        if (head < 0) {
            Log.w(TAG, "Using the built-in page");
            return response("text/html", FALLBACK_PAGE);
        }
        // A classic script at the top of the head runs before the web app's module script.
        return response("text/html", html.substring(0, head + 6) + PRELOAD_TAG + html.substring(head + 6));
    }

    private static String bundle(final WebView view, WebResourceRequest request) {
        synchronized (LOCK) {
            if (cachedBundle != null) return cachedBundle;
            String original = download(BASE_URL + BUNDLE_FILE, request);
            if (original == null) return null;
            final WebAppPatches.Result result = WebAppPatches.apply(original);
            if (!result.missed.isEmpty()) {
                Log.w(TAG, "Web patches that no longer match: " + result.missed);
                if (!missesReported) {
                    missesReported = true;
                    view.post(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(
                                view.getContext(),
                                "TVI Player patches out of date: " + result.missed,
                                Toast.LENGTH_LONG
                            ).show();
                        }
                    });
                }
            }
            cachedBundle = result.script;
            return cachedBundle;
        }
    }

    private static String download(String url, WebResourceRequest request) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(20000);
            Map<String, String> headers = request.getRequestHeaders();
            String userAgent = headers == null ? null : headers.get("User-Agent");
            if (userAgent != null) connection.setRequestProperty("User-Agent", userAgent);
            if (connection.getResponseCode() != 200) {
                Log.w(TAG, url + " answered HTTP " + connection.getResponseCode());
                return null;
            }
            try (InputStream in = connection.getInputStream()) {
                return new String(readAll(in), StandardCharsets.UTF_8);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Download failed: " + url, t);
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static WebResourceResponse script(String body) {
        return response("application/javascript", body);
    }

    private static WebResourceResponse response(String mimeType, String body) {
        Map<String, String> headers = new HashMap<>();
        // The page loads the bundle as a "crossorigin" module script.
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Cache-Control", "no-store");
        return new WebResourceResponse(
            mimeType,
            "utf-8",
            200,
            "OK",
            headers,
            new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8))
        );
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16384];
        int read;
        while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
        return out.toByteArray();
    }
}
