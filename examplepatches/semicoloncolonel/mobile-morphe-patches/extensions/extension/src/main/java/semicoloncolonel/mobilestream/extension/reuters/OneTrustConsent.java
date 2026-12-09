package semicoloncolonel.mobilestream.extension.reuters;

import android.util.Log;

/**
 * Answers Reuters' OneTrust cookie banner with "Reject all" before it is shown.
 * The SDK is called by reflection, so no OneTrust classes are needed to build
 * this.
 */
@SuppressWarnings("unused")
public final class OneTrustConsent {
    private static final String TAG = "MSP-Reuters";

    private OneTrustConsent() {
    }

    /**
     * Replaces OneTrust.shouldShowBanner(promise), the React Native method,
     * which has no spare registers for a check of its own. The promise gets
     * false when the consent was saved here, and the SDK's answer otherwise.
     */
    public static void shouldShowBanner(Object module, Object promise) {
        Object answer = Boolean.FALSE;
        try {
            java.lang.reflect.Field field = module.getClass().getDeclaredField("ot");
            field.setAccessible(true);
            Object sdk = field.get(module);
            if (!answerBanner(sdk) && sdk != null) {
                answer = sdk.getClass().getMethod("shouldShowBanner").invoke(sdk);
            }
        } catch (Throwable t) {
            Log.w(TAG, "shouldShowBanner failed: " + t);
        }
        try {
            promise.getClass().getMethod("resolve", Object.class).invoke(promise, answer);
        } catch (Throwable t) {
            Log.w(TAG, "could not resolve shouldShowBanner: " + t);
        }
    }

    /**
     * Saves "Reject all" if the banner is due. True when it did, so the app is
     * told not to show the banner. False leaves the app's own check to run.
     */
    public static boolean answerBanner(Object sdk) {
        if (sdk == null) return false;
        try {
            Class<?> type = sdk.getClass();
            if (!(Boolean) type.getMethod("shouldShowBanner").invoke(sdk)) return false;
            type.getMethod("saveConsent", String.class).invoke(sdk, "Banner - Reject All");
            Log.i(TAG, "cookie banner answered: rejected all");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "could not answer the cookie banner: " + t);
            return false;
        }
    }
}
