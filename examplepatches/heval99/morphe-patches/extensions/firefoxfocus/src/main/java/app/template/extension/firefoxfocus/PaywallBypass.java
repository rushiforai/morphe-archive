/*
 * Bypass Paywalls Clean built-in extension launcher for Firefox Focus.
 * The extension code itself is not part of this class; see NOTICE for its MIT license.
 */
package app.template.extension.firefoxfocus;

import android.util.Log;

import java.lang.reflect.Method;

/**
 * Ensures the Bypass Paywalls Clean WebExtension packaged at
 * {@code assets/extensions/bypasspaywalls/} is installed as a GeckoView built-in extension.
 * Called from GeckoRuntime.create(Context, GeckoRuntimeSettings) right before it returns the new
 * runtime. Every call is guarded: a reflection or GeckoView failure is logged and never breaks
 * Focus startup.
 */
public final class PaywallBypass {
    private static final String TAG = "MorphePaywall";
    private static final String LOCATION = "resource://android/assets/extensions/bypasspaywalls/";
    private static final String EXTENSION_ID = "magnolia@12.34";
    private static volatile boolean installed;

    private PaywallBypass() {
    }

    public static void install(Object runtime) {
        if (runtime == null || installed) return;
        try {
            Method getController = runtime.getClass().getMethod("getWebExtensionController");
            Object controller = getController.invoke(runtime);
            if (controller == null) {
                Log.w(TAG, "GeckoRuntime has no WebExtensionController");
                return;
            }
            Method ensureBuiltIn = controller.getClass().getMethod("ensureBuiltIn", String.class, String.class);
            ensureBuiltIn.invoke(controller, LOCATION, EXTENSION_ID);
            installed = true;
            Log.i(TAG, "ensuring built-in extension " + EXTENSION_ID);
        } catch (Throwable error) {
            Log.e(TAG, "could not install built-in extension", error);
        }
    }
}
