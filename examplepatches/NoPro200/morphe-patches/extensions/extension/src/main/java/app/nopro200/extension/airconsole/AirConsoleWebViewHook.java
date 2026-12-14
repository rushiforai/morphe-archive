package app.nopro200.extension.airconsole;

import android.net.Uri;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Serves the controller page of airconsole.com with the patches applied.
 * <p>
 * The app is a Cordova shell that loads the whole platform from the web into an iframe, so there
 * is no local code to change for premium or theming. The page is fetched here, patched and handed
 * back to the WebView. Everything the platform itself talks to keeps going through untouched.
 */
public final class AirConsoleWebViewHook {

    private static final String HOST = "airconsole.com";
    private static final String CONTROLLER_PATH = "/client";
    private static final String CONTROLLER_ID_PARAM = "clientId=";
    private static final String PURCHASE_PATH = "/purchase";

    private static final int MAX_REDIRECTS = 5;

    private static final String USER_AGENT_FALLBACK =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131 Mobile Safari/537.36";

    /**
     * Premium is a plain flag in the page's user data. Everything downstream reads it: the plan
     * overlays, the menu, and the game console presence the screen uses to decide if a game may
     * start, how many players may join and if ad breaks are shown.
     */
    private static final String PREMIUM_FALSE = "\"premium\":false";

    /** The same key can be serialized with a space after the colon. */
    private static final String PREMIUM_FALSE_SPACED = "\"premium\": false";

    /**
     * Reasserts the flag and keeps the menu in the premium state.
     * <p>
     * The page clears the flag on its own in a few places: when it shows the plan overlay after a
     * connect, and when a purchase attempt fails. It also has to be set again on every reconnect,
     * because each connect builds the presence fresh, and the screen drops back to the unlock
     * state without it. Running on an interval covers all of them without hooking the page's
     * internals.
     */
    private static final String PREMIUM_SCRIPT = """
            <script>
            (function () {
              var done = false;
              function apply() {
                var a = window.app;
                if (!a) return false;
                try {
                  if (window.userData) window.userData.premium = true;
                  if (a.setPremiumStatus) a.setPremiumStatus(true);
                  // The menu would open the Play Store while the flag is set, but the billing
                  // products are not registered for a sideloaded build, so unlock locally instead.
                  if (!done && a.menuBecomeHero) {
                    a.menuBecomeHero = function () { this.becomePremium(); };
                    done = true;
                  }
                } catch (e) {}
                return true;
              }
              var timer = setInterval(function () {
                if (apply() && window.app && window.app.gc && window.app.gc.data
                        && window.app.gc.data.premium) {
                  clearInterval(timer);
                }
              }, 500);
              apply();
            })();
            </script>
            """;

    /**
     * Pure black for every surface the controller shell uses. The brand accent (punch), the white
     * text and the red error banner keep their colours.
     */
    private static final String AMOLED_STYLE = """
            <style>
            html, body, .dark-bg, .black-light-bg { background-color: #000 !important; }
            .gradient { background: #000 !important; }
            .page, #frame-pages, #menu-container { background-color: #000 !important; }
            .dark-shade-bg { background-color: #050505 !important; }
            .shade-bg, .menu-button { background-color: #0a0a0a !important; }
            .dark-shade-border, .dark-border, .shade-border { border-color: #000 !important; }
            .menu-button-bottom-border { border-color: #0a0a0a !important; }
            .app-button.shade-bg { border-bottom-color: #000 !important; }
            .app-button.complementary-bg { background-color: #141414 !important; border-bottom-color: #000 !important; }
            .complementary-shade-bg { background-color: #101010 !important; }
            .button-close, #home-button { background-color: #141414 !important; }
            .box-shadow, #menu { box-shadow: none !important; }
            </style>
            """;

    private AirConsoleWebViewHook() {
    }

    /**
     * Injection point in {@code SystemWebViewClient.shouldInterceptRequest}.
     *
     * @return the response to use, or null to let Cordova handle the request as usual.
     */
    public static WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        try {
            // The app has no application class the extension could hook, and this runs before
            // anything else of the extension, so the context is taken from the WebView on first use.
            if (!Utils.isContextSet()) {
                Utils.setContext(view.getContext().getApplicationContext());
            }

            Uri url = request.getUrl();
            if (url == null || !isAirConsole(url)) {
                return null;
            }

            String path = url.getPath();
            if (path == null) {
                return null;
            }

            if (path.equals(PURCHASE_PATH)) {
                return purchaseResponse();
            }

            if (!isControllerPage(url, path)) {
                return null;
            }

            String html = fetch(request, url);
            if (html == null) {
                Logger.printInfo(() -> "AirConsole page fetch failed: " + url);
                return null;
            }

            html = html.replace(PREMIUM_FALSE_SPACED, "\"premium\": true")
                    .replace(PREMIUM_FALSE, "\"premium\":true");
            html = insertBeforeHeadEnd(html, AMOLED_STYLE + PREMIUM_SCRIPT);

            return new WebResourceResponse("text/html", "utf-8",
                    new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            Logger.printException(() -> "AirConsole request interception failed", ex);
            return null;
        }
    }

    private static boolean isAirConsole(Uri url) {
        String host = url.getHost();
        return host != null
                && (host.equals(HOST) || host.endsWith("." + HOST));
    }

    /**
     * `/client` answers with a redirect to the controller page; both the shell URL and the
     * redirect target count, so the page is patched no matter which one is requested.
     */
    private static boolean isControllerPage(Uri url, String path) {
        if (path.equals(CONTROLLER_PATH)) {
            return true;
        }

        String query = url.getQuery();
        return query != null && query.contains(CONTROLLER_ID_PARAM);
    }

    private static String insertBeforeHeadEnd(String html, String snippet) {
        if (snippet.isEmpty()) {
            return html;
        }

        int index = html.toLowerCase(Locale.ROOT).lastIndexOf("</head>");
        if (index < 0) {
            return snippet + html;
        }

        return html.substring(0, index) + snippet + html.substring(index);
    }

    /**
     * The page posts the Play receipt here and treats any truthy answer as a successful purchase.
     * A local answer makes the unlock independent of Play Billing, which is not set up for a
     * rescanned build.
     */
    private static WebResourceResponse purchaseResponse() {
        return new WebResourceResponse("application/json", "utf-8",
                new ByteArrayInputStream("true".getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * Loads the page with the cookies and headers of the WebView, following redirects itself and
     * copying new cookies back. The redirect of `/client` sets the session cookie the target page
     * needs, so it cannot be skipped.
     */
    private static String fetch(WebResourceRequest request, Uri url) throws Exception {
        String target = url.toString();
        String userAgent = null;
        for (Map.Entry<String, String> header : request.getRequestHeaders().entrySet()) {
            if (header.getKey().equalsIgnoreCase("User-Agent")) {
                userAgent = header.getValue();
            }
        }
        if (userAgent == null) {
            userAgent = USER_AGENT_FALLBACK;
        }

        for (int hop = 0; hop < MAX_REDIRECTS; hop++) {
            Uri current = Uri.parse(target);
            HttpURLConnection connection = (HttpURLConnection) new URL(target).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(15_000);
            connection.setRequestProperty("User-Agent", userAgent);
            // Asking for the plain body avoids having to handle the encoding here.
            connection.setRequestProperty("Accept-Encoding", "identity");

            String cookie = CookieManager.getInstance().getCookie(target);
            if (cookie != null) {
                connection.setRequestProperty("Cookie", cookie);
            }

            int status = connection.getResponseCode();
            storeCookies(connection.getHeaderFields(), current);

            if (status == HttpURLConnection.HTTP_MOVED_TEMP
                    || status == HttpURLConnection.HTTP_MOVED_PERM
                    || status == HttpURLConnection.HTTP_SEE_OTHER
                    || status == 307 || status == 308) {
                String location = connection.getHeaderField("Location");
                if (location == null) {
                    return null;
                }
                target = new URL(new URL(target), location).toString();
                connection.disconnect();
                continue;
            }

            if (status != HttpURLConnection.HTTP_OK) {
                Logger.printDebug(() -> "AirConsole page returned HTTP " + status);
                return null;
            }

            try (InputStream input = decodingStream(connection, current);
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                input.transferTo(output);
                return output.toString(StandardCharsets.UTF_8);
            } finally {
                connection.disconnect();
            }
        }

        return null;
    }

    private static InputStream decodingStream(HttpURLConnection connection, Uri url) throws Exception {
        InputStream input = connection.getInputStream();
        String encoding = connection.getContentEncoding();
        if (encoding != null && encoding.toLowerCase(Locale.ROOT).contains("gzip")) {
            return new GZIPInputStream(input);
        }
        return input;
    }

    private static void storeCookies(Map<String, List<String>> headers, Uri url) {
        try {
            CookieManager manager = CookieManager.getInstance();
            for (Map.Entry<String, List<String>> header : headers.entrySet()) {
                String name = header.getKey();
                if (name == null || !name.equalsIgnoreCase("Set-Cookie")) {
                    continue;
                }
                for (String value : header.getValue()) {
                    manager.setCookie(url.toString(), value);
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not store AirConsole cookies: " + ex);
        }
    }
}
