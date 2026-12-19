package app.template.extension.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import java.util.Locale;

/**
 * Price history for one product, through Price History (pricehistoryapp.com).
 *
 * <p>The site has no public deep link (it resolves a pasted link through a signed request that is
 * not ours to reproduce), but its Android app takes a product link as shared text. So: share the
 * link to that app; without the app, copy the link and open the site's page for the store, where
 * it is one paste away.
 */
final class PriceHistory {

    private PriceHistory() {}

    static final String PACKAGE = "in.pricehistory.app";
    private static final String SITE = "https://pricehistoryapp.com/";

    /** Stores Price History covers, among the four apps: the product links of these hosts. */
    static boolean supports(String url) {
        return storePage(url) != null;
    }

    /** The site's page for the store of a product link, or null when the link is not one it tracks. */
    static String storePage(String url) {
        String host = host(url);
        if (host == null) return null;
        if (host.equals("amazon.in") || host.endsWith(".amazon.in")) return SITE + "amazon-price-history";
        if (host.equals("flipkart.com") || host.endsWith(".flipkart.com")) return SITE + "flipkart-price-history";
        if (host.equals("myntra.com") || host.endsWith(".myntra.com")) return SITE + "myntra-price-history";
        if (host.equals("meesho.com") || host.endsWith(".meesho.com")) return SITE;
        return null;
    }

    private static String host(String url) {
        if (url == null) return null;
        String u = url.trim().toLowerCase(Locale.ROOT);
        if (!u.startsWith("https://") && !u.startsWith("http://")) return null;
        u = u.substring(u.indexOf("//") + 2);
        int end = u.length();
        for (char c : new char[] {'/', '?', '#'}) {
            int i = u.indexOf(c);
            if (i >= 0 && i < end) end = i;
        }
        String authority = u.substring(0, end);
        // Reject userinfo (@) tricks such as https://evil.com@www.amazon.in.
        if (authority.indexOf('@') >= 0) return null;
        int colon = authority.indexOf(':');
        String host = colon >= 0 ? authority.substring(0, colon) : authority;
        return host.isEmpty() ? null : host;
    }

    /** What the Price History app is sent: the bare product link, without a fragment. */
    static String shareText(String url) {
        if (url == null) return null;
        String u = url.trim();
        int hash = u.indexOf('#');
        return hash >= 0 ? u.substring(0, hash) : u;
    }

    /**
     * Opens the price history of a product. Returns true when something was launched (the app, or
     * the site with the link on the clipboard).
     */
    static boolean open(Context context, String url) {
        if (context == null) return false;
        String link = shareText(url);
        if (link == null || !supports(link)) {
            OverlayTheme.toast(context, "No price history for this product.");
            return false;
        }
        boolean nonActivity = !(context instanceof Activity);
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, link);
            send.setPackage(PACKAGE);
            if (nonActivity) send.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(send);
            return true;
        } catch (Throwable notInstalled) {
            // fall through to the site
        }
        try {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("Product link", link));
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(storePage(link)));
            if (nonActivity) view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(view);
            OverlayTheme.toast(context, "Link copied: paste it in the box on the page.");
            return true;
        } catch (Throwable t) {
            OverlayTheme.toast(context, "Couldn't open Price History.");
            return false;
        }
    }

    /**
     * For a WebView page (Amazon): {@code window.MorpheHistory.open(url)}. Only the links a store
     * page itself holds can reach {@link #open}, which re-checks them.
     */
    static final class Bridge {
        private final android.webkit.WebView webView;

        Bridge(android.webkit.WebView webView) {
            this.webView = webView;
        }

        @android.webkit.JavascriptInterface
        public void open(final String url) {
            webView.post(new Runnable() {
                @Override public void run() {
                    Context context = webView.getContext();
                    while (context instanceof android.content.ContextWrapper && !(context instanceof Activity)) {
                        context = ((android.content.ContextWrapper) context).getBaseContext();
                    }
                    if (context != null) PriceHistory.open(context, url);
                }
            });
        }
    }
}
