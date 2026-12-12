package semicoloncolonel.mobilestream.extension.cbsnews;

import android.util.Log;
import android.webkit.WebView;

/**
 * Collapses the ad slot inside a CBS News article. The article body is a
 * WebView, and its Google Ad Manager slot keeps a tall reserved height when no
 * ad loads, leaving a blank band in the middle of the story. On page finish,
 * and again after the ads would have loaded, the slot and any ad wrapper around
 * it are hidden by script. Article text, images, and links are left untouched.
 */
@SuppressWarnings("unused")
public final class ArticleAdHider {
    private static final String TAG = "MSP-CBSNews";

    // Google Ad Manager slots, the rendered ad iframes, and the ad wrappers CBS
    // builds around them. Each pattern targets an ad container, not article
    // content.
    private static final String SCRIPT =
            "(function(){try{" +
            "var sel='[id^=\"div-gpt-ad\"],[id*=\"google_ads_iframe\"],ins.adsbygoogle," +
            "[class*=\"dfp\"],[id*=\"dfp\"],[data-ad-unit],[class*=\"ad-wrapper\"]," +
            "[class*=\"ad-container\"],[class*=\"ad-slot\"],[class*=\"advertisement\"]," +
            "[class*=\"inline-ad\"],[class*=\"mobile-ad\"],[class*=\"content-ad\"]';" +
            "var hidden=0;" +
            "document.querySelectorAll(sel).forEach(function(e){" +
            "e.style.setProperty('display','none','important');hidden++;});" +
            "document.querySelectorAll('iframe').forEach(function(f){var s=f.src||'';" +
            "if(/doubleclick|securepubads|googlesyndication/.test(s)){var p=f;" +
            "for(var i=0;i<3&&p;i++){p.style.setProperty('display','none','important');p=p.parentElement;}hidden++;}});" +
            "return hidden;" +
            "}catch(e){return -1}})()";

    private ArticleAdHider() {
    }

    /** Injection point: the article WebViewClient's onPageFinished, with its WebView. */
    public static void hide(final WebView webView) {
        if (webView == null) return;
        run(webView);
        // Ads load after the page settles, so hide again once they would be in.
        webView.postDelayed(() -> run(webView), 500);
        webView.postDelayed(() -> run(webView), 1500);
    }

    private static void run(WebView webView) {
        try {
            webView.evaluateJavascript(SCRIPT, null);
        } catch (Throwable t) {
            Log.w(TAG, "could not hide article ads: " + t);
        }
    }
}
