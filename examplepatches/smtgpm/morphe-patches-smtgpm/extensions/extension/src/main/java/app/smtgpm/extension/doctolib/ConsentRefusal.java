package app.smtgpm.extension.doctolib;

import android.util.Log;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Refuses all Didomi purposes and vendors as soon as the SDK is ready, when consent has to be
 * collected. Reflection keeps the extension independent of the SDK's classes.
 */
@SuppressWarnings("unused")
public final class ConsentRefusal {
    private static final String TAG = "DoctolibConsent";

    private ConsentRefusal() {
    }

    /** Called right after {@code Didomi.initialize}. */
    public static void refuseWhenReady() {
        try {
            Class<?> didomiClass = Class.forName("io.didomi.sdk.Didomi");
            Object didomi = didomiClass.getMethod("getInstance").invoke(null);
            Class<?> callable = Class.forName("io.didomi.sdk.functionalinterfaces.DidomiCallable");
            Object callback = Proxy.newProxyInstance(callable.getClassLoader(), new Class<?>[]{callable},
                    (proxy, method, args) -> {
                        if (method.getName().equals("call")) refuse(didomiClass, didomi);
                        else if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                        else if (method.getName().equals("equals")) return proxy == args[0];
                        else if (method.getName().equals("toString")) return "ConsentRefusal";
                        return null;
                    });
            didomiClass.getMethod("onReady", callable).invoke(didomi, callback);
        } catch (Throwable t) {
            Log.w(TAG, "Could not register the consent refusal", t);
        }
    }

    private static void refuse(Class<?> didomiClass, Object didomi) {
        try {
            Method shouldCollect = didomiClass.getMethod("shouldConsentBeCollected");
            if (!(Boolean) shouldCollect.invoke(didomi)) {
                Log.i(TAG, "Consent already given or not required");
                return;
            }
            Object changed = didomiClass.getMethod("setUserDisagreeToAll").invoke(didomi);
            Log.i(TAG, "Refused all purposes and vendors (changed: " + changed + ")");
        } catch (Throwable t) {
            Log.w(TAG, "Could not refuse consent", t);
        }
    }
}
