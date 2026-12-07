package hdgenie.extension.homedepot;

import android.content.Intent;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

/**
 * Shows an item page of our own instead of the site's.
 *
 * When one of the app's web views starts loading an item page (/p/.../123456789), the load is
 * stopped and a small page is shown in its place. That page asks the site's data service for the
 * item (numbers, price, stock, bay, details) and draws it, so none of the site's own page is
 * fetched. The address stays the item's, which keeps the requests on the site's own origin.
 *
 * An address with "hdgfull=1" is left alone: it is how our page opens the site's own page.
 */
@SuppressWarnings("unused")
public final class FastItemPage {
    private static final String TAG = "HDGenie";

    /** Our own load starts a page too; that one is recognised by its address and time. */
    private static final long OWN_LOAD_MS = 3000;

    private static final String HEAD = "<!DOCTYPE html><html class=\"hdgenie-fast\"><head><meta charset=\"utf-8\">"
            + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1,viewport-fit=cover\">"
            + "<style>"
            // The other patch hides item pages while it changes them; this page is never hidden.
            + "html.hdgenie-fast,html.hdgenie-fast.hdgenie-hide{visibility:visible !important}"
            + "html,body{margin:0;padding:0;background:#fff;color:#222;"
            + "font-family:-apple-system,Roboto,'Helvetica Neue',Arial,sans-serif;-webkit-text-size-adjust:100%}"
            + "</style>"
            // Marks the page as done for the other patch's script, so it leaves this page alone.
            + "<script>window.__hdgenieSku=1;window.__hdgenieReady=1;window.HDG=";

    /** After the site's own page of an item was asked for, that item is left alone this long (redirects). */
    private static final long FULL_PAGE_MS = 15000;

    private static String lastUrl;
    private static long lastTime;
    private static String fullItem;
    private static long fullTime;

    private FastItemPage() {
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
            final String item = itemOf(url);
            if (item == null) return;
            final String address = strip(url);
            synchronized (FastItemPage.class) {
                long now = SystemClock.elapsedRealtime();
                // The site's own page was asked for: it loads as it is, also when it is redirected.
                if (url.contains("hdgfull=")) {
                    fullItem = item;
                    fullTime = now;
                    return;
                }
                if (item.equals(fullItem) && now - fullTime < FULL_PAGE_MS) return;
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
            final String config = "{item:" + FastItemPage.quote(item) + ",url:" + FastItemPage.quote(address)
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
            LiveScripts.load(view, "fast-item.js", FastItemPageScript.SCRIPT, new LiveScripts.Ready() {
                @Override
                public void script(String text, boolean live) {
                    try {
                        String html = HEAD + config + ",live:" + live + "};</script></head><body><script>"
                                + text + "</script></body></html>";
                        synchronized (FastItemPage.class) {
                            lastUrl = address;
                            lastTime = SystemClock.elapsedRealtime();
                        }
                        view.stopLoading();
                        view.addJavascriptInterface(new Bridge(view, address, item), "HDGenieApp");
                        view.loadDataWithBaseURL(address, html, "text/html", "utf-8", address);
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not show the fast page", t);
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "Fast item page failed", t);
        }
    }

    /**
     * What our page can ask of the app. A link pressed in the page goes through the app's own
     * routing, which sends item addresses elsewhere; the site's own page is loaded directly instead.
     * It takes no address from the page: it only opens the item it was made for.
     */
    private static final class Bridge {
        private final WebView view;
        private final String address;
        private final String item;

        Bridge(WebView view, String address, String item) {
            this.view = view;
            this.address = address;
            this.item = item;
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
                        synchronized (FastItemPage.class) {
                            fullItem = item;
                            fullTime = SystemClock.elapsedRealtime();
                        }
                        view.loadUrl(address + (address.indexOf('?') < 0 ? "?" : "&") + "hdgfull=1");
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not open the site's own page", t);
                    }
                }
            });
        }
    }

    /**
     * Opens one of the site's documents (an installation guide or data sheet) outside the app, in
     * the phone's browser or PDF viewer. Only documents on the site's own file host are opened.
     */
    static void viewDocument(final WebView view, final String url) {
        if (view == null || url == null || !url.startsWith("https://images.thdstatic.com/")) return;
        view.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    view.getContext().startActivity(intent);
                } catch (Throwable t) {
                    Log.w(TAG, "Could not open the document", t);
                }
            }
        });
    }

    /** The address without its fragment. */
    private static String strip(String url) {
        int hash = url.indexOf('#');
        return hash < 0 ? url : url.substring(0, hash);
    }

    /**
     * The Internet # of an item page of the site, or null for any other address.
     */
    static String itemOf(String url) {
        if (!url.startsWith("https://www.homedepot.com/p/")) return null;
        int end = url.length();
        int mark = url.indexOf('?');
        int hash = url.indexOf('#');
        if (hash >= 0 && hash < end) end = hash;
        if (mark >= 0 && mark < end) {
            end = mark;
        }
        String path = url.substring("https://www.homedepot.com".length(), end);
        while (path.endsWith("/")) path = path.substring(0, path.length() - 1);
        int from = path.length();
        while (from > 0 && Character.isDigit(path.charAt(from - 1))) from--;
        String digits = path.substring(from);
        if (digits.length() < 6 || digits.length() > 12 || from == 0 || path.charAt(from - 1) != '/') return null;
        return digits;
    }

    /** A JavaScript string literal that is safe inside a script tag. */
    static String quote(String text) {
        if (text == null) return "\"\"";
        StringBuilder out = new StringBuilder(text.length() + 16).append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c < 0x20 || c == '<' || c == '>' || c == '&' || c == 0x2028 || c == 0x2029) {
                out.append(String.format("\\u%04x", (int) c));
            } else out.append(c);
        }
        return out.append('"').toString();
    }
}
