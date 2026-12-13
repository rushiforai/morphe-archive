package e.e.a;

import android.os.Build;
import android.webkit.WebSettings;
import android.webkit.WebView;

/** Applies a shared least-privilege policy to app-owned WebViews. */
public final class WebViewSecurityPolicy {
    private WebViewSecurityPolicy() { }

    public static void apply(WebView web) {
        if (web == null) return;
        WebSettings settings = web.getSettings();
        if (settings == null) return;

        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        if (Build.VERSION.SDK_INT >= 16) {
            settings.setAllowFileAccessFromFileURLs(false);
            settings.setAllowUniversalAccessFromFileURLs(false);
        }
        if (Build.VERSION.SDK_INT >= 21) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        }
        if (Build.VERSION.SDK_INT >= 26) {
            settings.setSafeBrowsingEnabled(true);
        }
    }
}
