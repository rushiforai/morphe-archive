package dev.syrup.tekelsilen.extension;

import android.net.Uri;
import android.webkit.WebView;

import app.reseam.runtime.Export;

import dev.syrup.tekelsilen.vodafone.settings.OtherSettings;

/**
 * Skips the welcome animation of Vodafone Happy, which is also shown before the gift wheel, and makes
 * the page load faster and dark. Also tells {@link WheelStatus} what the gift wheel's server answers.
 *
 * <p>The animation is part of the website. After signing in, the site waits 3550 ms (3500 ms by
 * default) for it to end, using an interval that stops after one run. Only intervals of exactly that
 * length are shortened. They end once the site has loaded its settings, but after 700 ms at the latest,
 * which is what the site itself uses when switching lines. If the website changes, the animation may
 * come back.
 */
@SuppressWarnings("unused")
public final class HappyPage {
    private static final int[] INJECTION_DELAYS_MS = {0, 50, 100, 150, 200, 300, 400, 600, 800, 1000, 1500};

    /** The server that the site signs in to, and the last request before it can continue. */
    private static final String SERVER = "https://ms.happy.vodafone.com.tr";
    private static final String LAST_REQUEST = "getMigrationBannerStatus";

    private static final String START = "(function () {"
            + "if (window.tekelSilen || !document.documentElement || location.protocol !== 'https:') return;"
            + "window.tekelSilen = true;"
            + "var style = document.createElement('style');"
            // In dark mode the labels of the gift wheel would become white on white.
            + "style.textContent = '.wheel-of-fortune--svg { color-scheme: only light }';";

    private static final String END = "document.documentElement.appendChild(style);"
            + "})()";

    /** The site needs two connections to sign in, which take half a second each. They can be made while it loads. */
    private static final String CONNECT_EARLY = "['anonymous', 'use-credentials'].forEach(function (mode) {"
            + "  var link = document.createElement('link');"
            + "  link.rel = 'preconnect';"
            + "  link.crossOrigin = mode;"
            + "  link.href = '" + SERVER + "';"
            + "  document.documentElement.appendChild(link);"
            + "});";

    /** The page is white at first, and red while it signs in. */
    private static final String DARK = "style.textContent += 'html { background: #1b1b1b } .splash-container {"
            + " color-scheme: only light; background: #1b1b1b !important }';";

    private static final String SKIP_ANIMATION = ""
            + "var interval = window.setInterval;"
            + "window.setInterval = function (callback, delay) {"
            + "  var args = Array.prototype.slice.call(arguments);"
            + "  if (delay !== 3550 && delay !== 3500) return interval.apply(window, args);"
            + "  var start = performance.now(), loaded = false;"
            + "  return interval(function () {"
            + "    if (!loaded && performance.now() - start < 700) {"
            // Continues on the next run, so that the site has handled the response.
            + "      loaded = performance.getEntriesByType('resource').some(function (entry) {"
            + "        return entry.responseEnd > start && entry.name.indexOf('" + LAST_REQUEST + "') >= 0;"
            + "      });"
            + "      return;"
            + "    }"
            + "    callback.apply(window, args.slice(2));"
            + "  }, 50);"
            + "};"
            // The jingle that goes with the animation.
            + "var NativeAudio = window.Audio;"
            + "window.Audio = function (source) {"
            + "  var audio = new NativeAudio(source);"
            + "  if (String(source).indexOf('login-sound-effect') >= 0) audio.muted = true;"
            + "  return audio;"
            + "};"
            + "window.Audio.prototype = NativeAudio.prototype;"
            // Signing in still takes a moment. A spinner is shown on the same background meanwhile.
            + "style.textContent += '.splash-container > * { visibility: hidden !important }"
            + " .splash-container::after { content: \"\"; position: fixed; left: 50%; top: 50%; width: 40px;"
            + " height: 40px; margin: -20px; box-sizing: border-box; border-radius: 50%;"
            + " border: 3px solid rgba(255,255,255,.3); border-top-color: #fff;"
            + " animation: tekel-silen 1s linear infinite }"
            + " @keyframes tekel-silen { to { transform: rotate(360deg) } }';";

    /** Called when any page of the app's web screens starts loading. */
    @Export
    public static void onPageStarted(WebView view, String url) {
        if (view == null || url == null) return;
        String host = Uri.parse(url).getHost();
        if (host == null || !host.endsWith(".happy.vodafone.com.tr")) return;
        boolean dark = DarkMode.isDark(view.getContext());
        // Shown until the page has its own background. It would be white.
        if (dark) view.setBackgroundColor(DarkMode.START_BACKGROUND);
        String script = START + CONNECT_EARLY + WheelStatus.WATCH
                + (dark ? DARK : "")
                + (OtherSettings.skipHappyAnimation.getValue() ? SKIP_ANIMATION : "") + END;
        // At this point the previous page can still be the active one, so once is not enough.
        // The script does nothing if it has already run on the page.
        for (int delay : INJECTION_DELAYS_MS) {
            view.postDelayed(() -> view.evaluateJavascript(script, null), delay);
        }
        WheelStatus.watch(view);
    }
}
