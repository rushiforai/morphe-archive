package dev.rikunode.adblock;

import android.content.Context;
import android.webkit.WebSettings;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Article WebView only, evaluated at setup, before any navigation. */
public final class ArticleMobileView {
    private static final Pattern CHROME = Pattern.compile("Chrome/([0-9]+)\\.[0-9.]+");
    private ArticleMobileView() {}

    public static void apply(Context context, WebSettings settings) {
        if (context == null || settings == null) return;
        try {
            int width = context.getResources().getConfiguration().screenWidthDp;
            if (width <= 0 || width >= 600 ||
                !context.getSharedPreferences("hoshiori_settings", Context.MODE_PRIVATE)
                    .getBoolean("forceMobileArticleView", true)) return;
            String original = settings.getUserAgentString();
            if (original == null) return;
            Matcher chrome = CHROME.matcher(original);
            if (!chrome.find()) return;
            String mobile = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/"
                    + chrome.group(1) + ".0.0.0 Mobile Safari/537.36";
            boolean wide = settings.getUseWideViewPort();
            boolean overview = settings.getLoadWithOverviewMode();
            try {
                settings.setUseWideViewPort(false);
                settings.setLoadWithOverviewMode(false);
                settings.setUserAgentString(mobile);
            } catch (Throwable ignored) {
                // Restore independently even if one setter fails.
                try { settings.setUserAgentString(original); } catch (Throwable unused) {}
                try { settings.setUseWideViewPort(wide); } catch (Throwable unused) {}
                try { settings.setLoadWithOverviewMode(overview); } catch (Throwable unused) {}
            }
        } catch (Throwable ignored) {
            // Unknown configuration or preference failure: keep the stock behavior.
        }
    }
}
