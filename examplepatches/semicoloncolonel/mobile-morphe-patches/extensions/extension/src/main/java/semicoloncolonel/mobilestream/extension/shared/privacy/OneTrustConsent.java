package semicoloncolonel.mobilestream.extension.shared.privacy;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Answers the OneTrust consent banner with "Reject all" in any app that bundles
 * OneTrust's Android SDK, before the banner is shown.
 *
 * The patch hooks three public methods of OTPublishersHeadlessSDK, whose names
 * every app keeps because the SDK is a library:
 *
 * - startSDK: the app's download callback is wrapped, so the consent is
 *   answered as soon as the SDK has its settings, before the app's own
 *   callback decides whether to show anything.
 * - shouldShowBanner: when the banner is due, "Reject all" is saved and the
 *   app is told that no banner is needed.
 * - showBannerUI: when the banner is due, it is answered instead of shown.
 *
 * The first time the SDK finishes a download in a patched install, "Reject
 * all" is also saved when no banner is due, because some apps (NBC News, for
 * one) never show the banner and leave every category at its default. A
 * choice made later in the app's privacy settings is kept.
 *
 * The SDK is called by reflection, so no OneTrust classes are needed to build
 * this.
 */
@SuppressWarnings("unused")
public final class OneTrustConsent {
    private static final String TAG = "MSP-OneTrust";
    private static final String REJECT_ALL = "Banner - Reject All";
    private static final String CALLBACK = "com.onetrust.otpublishers.headless.Public.OTCallback";
    private static final String PREFS = "msp_onetrust";
    private static final String KEY_FIRST_DONE = "first_reject_done";

    // shouldShowBanner is asked again from inside answerBanner, and the SDK
    // may call its own public methods, so a call made from here runs the
    // original code.
    private static final ThreadLocal<Boolean> BUSY = new ThreadLocal<>();

    private OneTrustConsent() {
    }

    /**
     * Called at the top of shouldShowBanner(). True when the banner was due and
     * "Reject all" was saved here, and the hook then returns false.
     */
    public static boolean answerBanner(Object sdk) {
        if (sdk == null || Boolean.TRUE.equals(BUSY.get())) return false;
        BUSY.set(Boolean.TRUE);
        try {
            Class<?> type = sdk.getClass();
            if (!(Boolean) type.getMethod("shouldShowBanner").invoke(sdk)) return false;
            type.getMethod("saveConsent", String.class).invoke(sdk, REJECT_ALL);
            Log.i(TAG, "consent banner answered: rejected all");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "could not answer the consent banner: " + t);
            return false;
        } finally {
            BUSY.set(Boolean.FALSE);
        }
    }

    /**
     * Called at the top of showBannerUI(activity, ...). Returns the activity
     * when the banner should still be shown, and null when it was answered
     * here, so the hook returns without showing it.
     */
    public static Object activityUnlessAnswered(Object sdk, Object activity) {
        return answerBanner(sdk) ? null : activity;
    }

    /**
     * Called at the top of startSDK(..., callback). Returns a callback that
     * answers the banner when the download succeeds and then calls the app's
     * own callback, which may be null.
     */
    public static Object wrapCallback(Object sdk, Object callback) {
        if (sdk == null) return callback;
        // One public startSDK may call the other, so a callback is wrapped once.
        if (callback != null && Proxy.isProxyClass(callback.getClass())
                && Proxy.getInvocationHandler(callback) instanceof Answering) {
            return callback;
        }
        try {
            ClassLoader loader = sdk.getClass().getClassLoader();
            Class<?> type = Class.forName(CALLBACK, false, loader);
            return Proxy.newProxyInstance(loader, new Class<?>[]{type}, new Answering(sdk, callback));
        } catch (Throwable t) {
            Log.w(TAG, "could not wrap the OneTrust callback: " + t);
            return callback;
        }
    }

    private static final class Answering implements InvocationHandler {
        private final Object sdk;
        private final Object callback;

        Answering(Object sdk, Object callback) {
            this.sdk = sdk;
            this.callback = callback;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if (method.getDeclaringClass() == Object.class) {
                if ("equals".equals(name)) return proxy == args[0];
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                return "MSP OneTrust callback for " + callback;
            }
            if ("onSuccess".equals(name)) onDownloaded(sdk);
            if (callback == null) return null;
            try {
                return method.invoke(callback, args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    private static void onDownloaded(Object sdk) {
        if (answerBanner(sdk)) {
            markFirstDone();
            return;
        }
        SharedPreferences prefs = prefs();
        if (prefs == null || prefs.getBoolean(KEY_FIRST_DONE, false)) return;
        try {
            sdk.getClass().getMethod("saveConsent", String.class).invoke(sdk, REJECT_ALL);
            Log.i(TAG, "no banner was due; rejected all once for this install");
        } catch (Throwable t) {
            Log.w(TAG, "could not save the first consent: " + t);
            return;
        }
        prefs.edit().putBoolean(KEY_FIRST_DONE, true).apply();
    }

    private static void markFirstDone() {
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putBoolean(KEY_FIRST_DONE, true).apply();
    }

    private static SharedPreferences prefs() {
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            return app == null ? null : app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        } catch (Throwable t) {
            return null;
        }
    }
}
