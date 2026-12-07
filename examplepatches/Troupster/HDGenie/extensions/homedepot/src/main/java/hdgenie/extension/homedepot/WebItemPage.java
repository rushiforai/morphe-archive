package hdgenie.extension.homedepot;

import android.util.Log;
import android.webkit.WebView;

/**
 * Shows the item numbers and a barcode at the top of the item page when the app shows that page
 * as a web page, which it does unless The Home Depot has switched the native item page on for
 * the account.
 *
 * The web page prints the Internet #, Model #, UPC and Store SKU # in a line far down the page,
 * or on some pages only the Internet # and Model # in a line beside the breadcrumb. A script
 * (src/main/js/item-numbers.js) reads those lines, and when none of them has the store SKU, the
 * item data the page was built from. It draws a card above the first thing on the page: the
 * store SKU in large type, the other numbers under it, and a Code 128 barcode of the store SKU,
 * or of the special order SKU when the item has no store SKU. The SKU is shown and encoded as
 * digits only, without dashes or leading zeros.
 *
 * The page's own line beside the breadcrumb is hidden, since the card repeats it; nothing else
 * of the page is moved or changed, because the page redraws its elements itself. The card is
 * kept up to date when the page changes, such as after choosing another size or colour, and
 * removed when the page has no item numbers. The lines are found by their labels, not by the
 * page's class names.
 */
@SuppressWarnings("unused")
public final class WebItemPage {
    private static final String TAG = "HDGenie";

    /** The page may still be the previous one when a load starts, so the script is retried. */
    private static final long[] RETRY_MS = {400, 1200, 2500};

    /** Run as soon as a load starts: hides an item page until the card is ready, or 4 seconds have passed. */
    private static final String HIDE = "(function(){try{var r=document.documentElement;"
            + "if(r&&!document.getElementById('hdgenie-early-style')){var e=document.createElement('style');"
            + "e.id='hdgenie-early-style';e.textContent='[data-component^=\"sponsored-content\"]{display:none !important}';r.appendChild(e);}"
            + "if(!/\\/p\\//.test(location.pathname)||window.__hdgenieReady)return;"
            + "var d=document.documentElement;if(!d)return;d.classList.add('hdgenie-hide');"
            + "if(!document.getElementById('hdgenie-hide-style')){var s=document.createElement('style');"
            + "s.id='hdgenie-hide-style';s.textContent='html.hdgenie-hide{visibility:hidden !important}';d.appendChild(s);}"
            + "if(!window.__hdgenieHideT)window.__hdgenieHideT=setTimeout(function(){"
            + "d.classList.remove('hdgenie-hide');window.__hdgenieReady=1;},4000);}catch(e){}})();";

    private static final long[] HIDE_MS = {0, 60, 200, 400, 700, 1000};

    private static boolean logged;

    private WebItemPage() {
    }

    /** Injection point: start of onPageFinished of the app's two WebViewClients. */
    public static void pageFinished(WebView view) {
        run(view);
    }

    /** Injection point: start of onPageStarted of the app's two WebViewClients. */
    public static void pageStarted(WebView view) {
        try {
            if (view == null) return;
            for (long delay : HIDE_MS) {
                view.postDelayed(() -> hide(view), delay);
            }
            for (long delay : RETRY_MS) {
                view.postDelayed(() -> run(view), delay);
            }
        } catch (Throwable t) {
            log(t);
        }
    }

    private static void hide(WebView view) {
        try {
            if (view != null) view.evaluateJavascript(HIDE, null);
        } catch (Throwable t) {
            log(t);
        }
    }

    private static void run(WebView view) {
        try {
            if (view != null) view.evaluateJavascript(LiveScripts.latest(view.getContext(), "item-numbers.js", WebItemPageScript.SCRIPT), null);
        } catch (Throwable t) {
            log(t);
        }
    }

    private static void log(Throwable t) {
        if (!logged) {
            logged = true;
            Log.w(TAG, "Item numbers not added to the web item page", t);
        }
    }
}
