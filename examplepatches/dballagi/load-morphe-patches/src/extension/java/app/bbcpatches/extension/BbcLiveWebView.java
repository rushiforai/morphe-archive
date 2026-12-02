package app.bbcpatches.extension;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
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
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class BbcLiveWebView {
    private static final String TAG = "BbcPatches";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<WebView> VIEWS =
            Collections.newSetFromMap(new WeakHashMap<WebView, Boolean>());
    private static final Map<WebView, Integer> BACKGROUNDS = new WeakHashMap<>();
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

    public static boolean promptsEnabled() {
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

    public static void onPageStarted(WebView view, String url) {
        if (!isLivePage(url)) {
            VIEWS.remove(view);
            Integer background = BACKGROUNDS.remove(view);
            if (background != null) view.setBackgroundColor(background);
            return;
        }
        VIEWS.add(view);
        applyBackground(view);
        apply(view);
    }

    public static void onProgressChanged(WebView view, int progress) {
        if (!themeEnabled() || !isLivePage(view.getUrl())) return;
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
                uri.getPath() != null &&
                (uri.getPath().startsWith("/news/live/") ||
                 uri.getPath().matches("^/sport/(?:[a-z0-9-]+/)*live/.+"));
    }

    private static void applyBackground(WebView view) {
        if (!themeEnabled() || darkTheme == null) return;
        if (!BACKGROUNDS.containsKey(view)) {
            Drawable background = view.getBackground();
            BACKGROUNDS.put(view, background instanceof ColorDrawable ?
                    ((ColorDrawable) background).getColor() : Color.WHITE);
        }
        view.setBackgroundColor(darkTheme ? 0xff121212 : Color.WHITE);
    }

    private static void apply(WebView view) {
        if (!isLivePage(view.getUrl())) return;
        applyBackground(view);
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
                "(function(ads,dark,prompts){\n" + script + "\n})(" + adsEnabled() + "," + dark + "," + promptsEnabled() + ");",
                result -> {
                    if (!"\"bbc-patches:ok\"".equals(result) &&
                            !"\"bbc-patches:pending\"".equals(result) &&
                            !"\"bbc-patches:skip\"".equals(result)) {
                        Log.e(TAG, "BBC live-page script failed: " + result);
                    }
                });
    }
}
