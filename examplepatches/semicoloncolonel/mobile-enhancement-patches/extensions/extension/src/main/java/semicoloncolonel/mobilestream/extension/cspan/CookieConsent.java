package semicoloncolonel.mobilestream.extension.cspan;

import android.util.Log;

/**
 * Answers C-SPAN Now's OneTrust cookie banner before it is shown.
 *
 * The app drives OneTrust's headless SDK: it asks shouldShowBanner() and, when
 * the banner is due on the first launch (or after the app's data is cleared),
 * shows it with setupUI/showBannerUI. Both are routed here instead. When the
 * banner is due, the consent is saved as "Reject all" and the banner is never
 * shown. The SDK is called by reflection, so no OneTrust classes are needed to
 * build this.
 */
@SuppressWarnings("unused")
public final class CookieConsent {
    private static final String TAG = "MSP-CSPAN";

    private CookieConsent() {
    }

    /**
     * Saves "Reject all" when the banner is due. Replaces the app's calls to
     * OneTrust setupUI/showBannerUI, so the banner is answered instead of shown.
     */
    public static void rejectAll(Object sdk) {
        reject(sdk);
    }

    /**
     * Replaces the app's shouldShowBanner() check: answers the banner with
     * "Reject all" when it is due, then always reports that no banner is needed.
     */
    public static boolean rejectAndSuppress(Object sdk) {
        reject(sdk);
        return false;
    }

    private static void reject(Object sdk) {
        if (sdk == null) return;
        try {
            Class<?> type = sdk.getClass();
            if (!(Boolean) type.getMethod("shouldShowBanner").invoke(sdk)) return;
            type.getMethod("saveConsent", String.class).invoke(sdk, "Banner - Reject All");
            Log.i(TAG, "cookie banner answered: rejected all");
        } catch (Throwable t) {
            Log.w(TAG, "could not answer the cookie banner: " + t);
        }
    }
}
