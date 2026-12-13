package e.e.a;

import android.os.Build;
import android.webkit.WebSettings;
import android.webkit.WebView;

public final class WebViewSecurityPolicyTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void verify(int api) {
        Build.VERSION.SDK_INT = api;
        WebSettings settings = new WebSettings();
        WebViewSecurityPolicy.apply(new WebView(settings));

        check(!settings.allowFileAccess, "file access API " + api);
        check(!settings.allowContentAccess, "content access API " + api);
        check(settings.fileAccessFromFileUrlsCalls == (api >= 16 ? 1 : 0),
              "file URL access API " + api);
        if (api >= 16) check(!settings.allowFileAccessFromFileUrls, "file URL access API " + api);
        check(settings.universalAccessFromFileUrlsCalls == (api >= 16 ? 1 : 0),
              "universal file URL call guard API " + api);
        if (api >= 16) check(!settings.allowUniversalAccessFromFileUrls, "universal file URL access API " + api);
        check(settings.mixedContentModeCalls == (api >= 21 ? 1 : 0), "mixed content call guard API " + api);
        if (api >= 21) check(settings.mixedContentMode == WebSettings.MIXED_CONTENT_NEVER_ALLOW,
                             "mixed content policy API " + api);
        check(settings.safeBrowsingCalls == (api >= 26 ? 1 : 0), "Safe Browsing call guard API " + api);
        if (api >= 26) check(settings.safeBrowsingEnabled, "Safe Browsing API " + api);
    }

    public static void main(String[] args) {
        for (int api : new int[] {14, 15, 16, 20, 21, 25, 26, 37}) verify(api);
        WebViewSecurityPolicy.apply(null);
        WebViewSecurityPolicy.apply(new WebView(null));
        System.out.println("PASS: shared WebView policy API guards 14–37");
    }
}
