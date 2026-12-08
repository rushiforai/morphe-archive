package e.e.a;

import android.app.Activity;
import android.os.Build;
import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** Shares the platform Back boundary between the screens that own their Back action. */
public final class PlatformBackRegistration {
    private static final String TAG = "nicoid-back";

    private PlatformBackRegistration() {}

    public static Object[] register(Activity activity, InvocationHandler handler, Object[] active) {
        if (active != null || Build.VERSION.SDK_INT < 33) return active;
        try {
            Class<?> callback = Class.forName("android.window.OnBackInvokedCallback");
            Class<?> dispatcherType = Class.forName("android.window.OnBackInvokedDispatcher");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher == null) return null;
            Object adapter = Proxy.newProxyInstance(activity.getClassLoader(), new Class<?>[]{callback}, handler);
            Method register = dispatcherType.getMethod("registerOnBackInvokedCallback", int.class, callback);
            Method unregister = dispatcherType.getMethod("unregisterOnBackInvokedCallback", callback);
            register.invoke(dispatcher, 0, adapter);
            return new Object[]{dispatcher, adapter, unregister};
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Could not register Back callback", error);
            return null;
        }
    }

    public static void unregister(Object[] registration) {
        if (registration == null) return;
        try {
            Method unregister = (Method) registration[2];
            unregister.invoke(registration[0], registration[1]);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Could not unregister Back callback", error);
        }
    }
}
