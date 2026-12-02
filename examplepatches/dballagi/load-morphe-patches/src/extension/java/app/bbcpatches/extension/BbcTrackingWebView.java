package app.bbcpatches.extension;

import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import java.io.ByteArrayInputStream;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public final class BbcTrackingWebView {
    private static final Map<WebView, Boolean> CONTENT_PAGES =
            Collections.synchronizedMap(new WeakHashMap<WebView, Boolean>());

    private BbcTrackingWebView() {}

    public static void onPageStarted(WebView view, String url) {
        CONTENT_PAGES.put(view, BbcTrackingPolicy.isContentPage(url));
    }

    public static WebResourceResponse intercept(WebView view, WebResourceRequest request) {
        if (request.isForMainFrame()) {
            onPageStarted(view, request.getUrl().toString());
            return null;
        }
        // Interception runs off the UI thread: do not read WebView.getUrl() here.
        if (!BbcTrackingPolicy.shouldBlock(Boolean.TRUE.equals(CONTENT_PAGES.get(view)),
                request.isForMainFrame(), request.getUrl().toString())) return null;
        Log.d("BbcPatches", "Blocked a BBC WebView tracking request.");
        return new WebResourceResponse("text/plain", "UTF-8", 204, "No Content",
                Collections.singletonMap("Cache-Control", "no-store"),
                new ByteArrayInputStream(new byte[0]));
    }
}
