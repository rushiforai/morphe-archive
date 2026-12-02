package app.windowshopper.extension.amazon;

import android.util.Log;
import android.webkit.WebView;
import java.net.URI;
import java.util.Map;
import java.util.WeakHashMap;

public final class Shopping {
    private static final Map<WebView, Boolean> originalGesture = new WeakHashMap<>();

    private Shopping() {}

    public static boolean hideRufusTab() { return false; }
    public static boolean hidePayTab() { return false; }

    public static boolean hideTab(String type) {
        return hideTab(type, Settings.enabled(Settings.Feature.RUFUS_TAB), Settings.enabled(Settings.Feature.PAY_TAB));
    }

    static boolean hideTab(String type, boolean rufus, boolean pay) {
        return rufus && ("rufus".equalsIgnoreCase(type) || "rufus_ingress".equalsIgnoreCase(type)
                || "com.amazon.mShop.chrome.bottomtabs.SavXTabController".equals(type))
            || pay && ("apay_wallet".equalsIgnoreCase(type)
                || "com.amazon.mShop.chrome.bottomtabs.APayWalletTabController".equals(type));
    }

    public static boolean showController(Object controller) {
        return !hideTab(controller.getClass().getName());
    }

    static boolean retailPage(String url) {
        return shoppingPage(url, false);
    }

    static boolean contentPage(String url) {
        return shoppingPage(url, true);
    }

    static boolean cartPage(String url) {
        if (url == null) return false;
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getRawUserInfo() == null
                && ("amazon.in".equalsIgnoreCase(host) || "www.amazon.in".equalsIgnoreCase(host)
                    || "m.amazon.in".equalsIgnoreCase(host))
                && "/gp/cart/view.html".equals(uri.getPath());
        } catch (IllegalArgumentException error) {
            Log.w("WindowShopper", "Ignoring malformed cart page URL");
            return false;
        }
    }

    private static boolean shoppingPage(String url, boolean includeHome) {
        if (url == null) return false;
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getRawUserInfo() != null
                    || !("amazon.in".equalsIgnoreCase(host) || "www.amazon.in".equalsIgnoreCase(host)
                        || "m.amazon.in".equalsIgnoreCase(host))) return false;
            String path = uri.getPath();
            return path != null && (path.matches("/(?:s(?:/.*)?|dp/[^/]+(?:/.*)?|gp/(?:aw/d|product)/[^/]+(?:/.*)?)")
                || includeHome && (path.equals("/tez/browse/search")
                    || path.matches("/(?:gp/aw/?|gp/gw/ajax/mshop\\.html(?:/ref=[^/]*)?)?")));
        } catch (IllegalArgumentException error) {
            Log.w("WindowShopper", "Ignoring malformed shopping page URL");
            return false;
        }
    }

    public static void onPageStarted(WebView view, String url) {
        onPageStarted(view, url, Settings.enabled(Settings.Feature.TAP_TO_PLAY));
    }

    static void onPageStarted(WebView view, String url, boolean tapToPlay) {
        Boolean original = originalGesture.get(view);
        if (retailPage(url) && tapToPlay) {
            if (original == null) originalGesture.put(view, view.getSettings().getMediaPlaybackRequiresUserGesture());
            view.getSettings().setMediaPlaybackRequiresUserGesture(true);
        } else if (original != null) {
            view.getSettings().setMediaPlaybackRequiresUserGesture(original);
            originalGesture.remove(view);
        }
    }
}
