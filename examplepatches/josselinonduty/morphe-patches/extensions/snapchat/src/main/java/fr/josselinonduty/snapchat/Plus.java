package fr.josselinonduty.snapchat;

import android.util.Log;

import java.lang.reflect.Method;
import java.util.regex.Pattern;

/**
 * Local-only Snapchat+: the subscription state is forced to an active plan and the gRPC calls
 * about subscriptions are answered locally. Reflection only: the extension is compiled without
 * Snapchat's classes.
 */
public final class Plus {
    private Plus() {}

    private static final String TAG = "SnapPlus";
    private static final String GRPC = "com.snapchat.client.grpc.";

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Enum force(Enum current, String name) {
        boolean on = Features.isOn(Features.PLUS);
        Log.i(TAG, "state " + current + " -> " + name + " (switch " + (on ? "on" : "off") + ")");
        if (current == null || !on) return current;
        try {
            return Enum.valueOf(current.getDeclaringClass(), name);
        } catch (IllegalArgumentException error) {
            Log.w(TAG, "No " + name + " in " + current.getDeclaringClass());
            return current;
        }
    }

    /** The plan of the subscription state. */
    public static Enum tier(Enum current) {
        return force(current, "SNAPCHAT_PLUS");
    }

    /** The billing status of the subscription state. */
    public static Enum status(Enum current) {
        return force(current, "ACTIVE");
    }

    /** Paths about the subscription, its perks or its purchases, whatever the service. */
    private static final java.util.regex.Pattern DENIED = Pattern.compile(
            "subscri|plus|buddypass|gift|premium|streakrestore|snappass|referral", Pattern.CASE_INSENSITIVE);

    /** True, after failing the handler, when the call must not leave the phone. */
    public static boolean denied(String path, Object handler) {
        if (path == null || !Features.isOn(Features.PLUS) || !DENIED.matcher(path).find()) return false;
        Log.i(TAG, "Blocked " + path);
        try {
            if (handler != null) fail(handler);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "No answer for " + path, error);
        }
        return true;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void fail(Object handler) throws ReflectiveOperationException {
        Class<?> codeClass = Class.forName(GRPC + "StatusCode");
        Class<?> statusClass = Class.forName(GRPC + "Status");
        Object status = statusClass.getConstructor(codeClass, String.class)
                .newInstance(Enum.valueOf((Class<Enum>) codeClass, "UNAVAILABLE"), "Blocked locally");
        for (Method method : handler.getClass().getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (method.getName().equals("onEvent") && types.length == 2 && types[1] == statusClass) {
                method.setAccessible(true);
                method.invoke(handler, null, status);
                return;
            }
        }
        Log.w(TAG, "No onEvent on " + handler.getClass());
    }
}
