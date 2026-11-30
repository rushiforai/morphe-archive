package app.bbcpatches.extension;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.WebView;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class BbcLiveWebView {
    private static final String TAG = "BbcPatches";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<WebView> VIEWS =
            Collections.newSetFromMap(new WeakHashMap<WebView, Boolean>());
    private static volatile Boolean darkTheme;
    private static String script;

    private BbcLiveWebView() {}

    // Morphe rewrites only the selected feature's stub, independently of the other.
    public static boolean adsEnabled() {
        return false;
    }

    public static boolean themeEnabled() {
        return false;
    }

    public static void onThemeVariable(String name, String value) {
        if (!themeEnabled() || !"darkMode".equals(name)) return;
        if (!"true".equals(value) && !"false".equals(value)) {
            Log.e(TAG, "Unrecognized BBC darkMode value; live-page theme unchanged.");
            return;
        }
        darkTheme = "true".equals(value);
        MAIN.post(() -> {
            for (WebView view : VIEWS) apply(view);
        });
    }

    public static void onPageFinished(WebView view, String url) {
        if (!isLivePage(url)) return;
        VIEWS.add(view);
        apply(view);
    }

    private static boolean isLivePage(String url) {
        if (url == null) return false;
        Uri uri = Uri.parse(url);
        String host = uri.getHost();
        return "https".equals(uri.getScheme()) &&
                ("bbc.com".equals(host) || "www.bbc.com".equals(host) ||
                 "bbc.co.uk".equals(host) || "www.bbc.co.uk".equals(host)) &&
                uri.getPath() != null && uri.getPath().startsWith("/news/live/");
    }

    private static void apply(WebView view) {
        if (!isLivePage(view.getUrl())) return;
        if (themeEnabled() && darkTheme == null) {
            Log.w(TAG, "BBC has not reported its app theme yet; live-page theme unchanged.");
        }
        if (script == null) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    view.getContext().getAssets().open("bbc-patches/live-webview.js"),
                    StandardCharsets.UTF_8))) {
                StringBuilder source = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) source.append(line).append('\n');
                script = source.toString();
            } catch (IOException exception) {
                Log.e(TAG, "Cannot load the BBC live-page patch script.", exception);
                return;
            }
        }
        String dark = themeEnabled() && darkTheme != null ? darkTheme.toString() : "null";
        view.evaluateJavascript(
                "(function(ads,dark){\n" + script + "\n})(" + adsEnabled() + "," + dark + ");",
                result -> {
                    if (!"\"bbc-patches:ok\"".equals(result) &&
                            !"\"bbc-patches:skip\"".equals(result)) {
                        Log.e(TAG, "BBC live-page script failed: " + result);
                    }
                });
    }
}
