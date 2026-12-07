package hdgenie.extension.homedepot;

import android.os.SystemClock;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

/**
 * Shows search results of our own instead of the site's results page.
 *
 * When one of the app's web views starts loading a results page (/s/words), the load is stopped
 * and a small page is shown in its place. That page asks the site's data service for the results
 * (numbers, price, stock, bay) and lists them, so none of the site's own page is fetched.
 *
 * An address with "hdgfull=1" is left alone: it is how our page opens the site's own results.
 */
@SuppressWarnings("unused")
public final class FastSearchPage {
    private static final String TAG = "HDGenie";
    private static final String PREFIX = "https://www.homedepot.com/s/";
    private static final String CATEGORY = "https://www.homedepot.com/b/";

    /** Our own load starts a page too; that one is recognised by its address and time. */
    private static final long OWN_LOAD_MS = 3000;

    /** After the site's own results were asked for, those words are left alone this long (redirects). */
    private static final long FULL_PAGE_MS = 15000;

    private static final String HEAD = "<!DOCTYPE html><html><head><meta charset=\"utf-8\">"
            + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1,viewport-fit=cover\">"
            + "<style>html,body{margin:0;padding:0;background:#fff;color:#222;"
            + "font-family:-apple-system,Roboto,'Helvetica Neue',Arial,sans-serif;-webkit-text-size-adjust:100%}"
            + "</style>"
            // Marks the page as done for the item page patch's script, so it leaves this page alone.
            + "<script>window.__hdgenieSku=1;window.__hdgenieReady=1;window.HDG=";

    private static String lastUrl;
    private static long lastTime;
    private static String fullWords;
    private static long fullTime;

    private FastSearchPage() {
    }

    /**
     * Injection point: start of onPageStarted of the app's web view clients.
     *
     * @param view the web view that starts a page
     * @param url  the address it loads
     */
    public static void pageStarted(final WebView view, String url) {
        try {
            if (view == null || url == null) return;
            final String words = wordsOf(url);
            if (words == null) return;
            int hash = url.indexOf('#');
            final String address = hash < 0 ? url : url.substring(0, hash);
            synchronized (FastSearchPage.class) {
                long now = SystemClock.elapsedRealtime();
                // The site's own results were asked for: they load as they are, also when redirected.
                if (url.contains("hdgfull=")) {
                    fullWords = words;
                    fullTime = now;
                    return;
                }
                if (words.equals(fullWords) && now - fullTime < FULL_PAGE_MS) return;
                // The page we just put there ourselves.
                if (address.equals(lastUrl) && now - lastTime < OWN_LOAD_MS) return;
                lastUrl = address;
                lastTime = now;
            }
            String cookies = null;
            try {
                cookies = CookieManager.getInstance().getCookie(address);
            } catch (Throwable t) {
                Log.w(TAG, "Cookies could not be read", t);
            }
            final String config = "{keyword:" + FastItemPage.quote(words) + ",url:" + FastItemPage.quote(address)
                    + ",cookies:" + FastItemPage.quote(cookies);
            // The site's page stops loading now; ours follows once its script is at hand.
            view.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        view.stopLoading();
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not stop the page", t);
                    }
                }
            });
            LiveScripts.load(view, "fast-search.js", FastSearchPageScript.SCRIPT, new LiveScripts.Ready() {
                @Override
                public void script(String text, boolean live) {
                    try {
                        String html = HEAD + config + ",live:" + live + "};</script></head><body><script>"
                                + text + "</script></body></html>";
                        synchronized (FastSearchPage.class) {
                            lastUrl = address;
                            lastTime = SystemClock.elapsedRealtime();
                        }
                        view.stopLoading();
                        view.addJavascriptInterface(new Bridge(view, address, words), "HDGenieApp");
                        view.loadDataWithBaseURL(address, html, "text/html", "utf-8", address);
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not show the fast page", t);
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "Fast search page failed", t);
        }
    }

    /**
     * What a results page of the site lists, or null for any other address: the words of /s/words,
     * still encoded, or "N-code" for a category page that a search was sent to
     * (/b/Name/N-code?...searchRedirect=words). Category pages reached by browsing are left alone.
     */
    static String wordsOf(String url) {
        if (url.startsWith(PREFIX)) {
            int end = PREFIX.length();
            while (end < url.length() && "/?#".indexOf(url.charAt(end)) < 0) end++;
            String words = url.substring(PREFIX.length(), end);
            return words.isEmpty() ? null : words;
        }
        if (url.startsWith(CATEGORY) && url.contains("searchRedirect=")) {
            int mark = url.indexOf('?');
            int at = url.indexOf("/N-");
            if (mark < 0 || at < 0 || at > mark) return null;
            int end = at + 3;
            while (end < mark && Character.isLetterOrDigit(url.charAt(end))) end++;
            return end > at + 3 ? url.substring(at + 1, end) : null;
        }
        return null;
    }

    /** What our page can ask of the app: the site's own results for the words it was made for. */
    private static final class Bridge {
        private final WebView view;
        private final String address;
        private final String words;

        Bridge(WebView view, String address, String words) {
            this.view = view;
            this.address = address;
            this.words = words;
        }

        /** A document link was pressed: it opens outside the app, since the app misroutes links. */
        @JavascriptInterface
        public void openDocument(String url) {
            FastItemPage.viewDocument(view, url);
        }

        /** Our page has started: the load it replaced is dropped, so Back leaves in one press. */
        @JavascriptInterface
        public void ready() {
            view.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        view.clearHistory();
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not clear the history", t);
                    }
                }
            });
        }

        @JavascriptInterface
        public void full() {
            view.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        synchronized (FastSearchPage.class) {
                            fullWords = words;
                            fullTime = SystemClock.elapsedRealtime();
                        }
                        view.loadUrl(address + (address.indexOf('?') < 0 ? "?" : "&") + "hdgfull=1");
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not open the site's own results", t);
                    }
                }
            });
        }
    }
}
