// Runtime hooks for the streak / location / time spoof patches.
package me.toidicakhia.extension.locket.spoof;

import android.location.Location;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketSpoofs {

    private static final String TAG = "LocketSpoofs";

    private LocketSpoofs() {
    }

    /** PastMomentStreak.count deserialization hook (m1b.c). */
    public static double spoofStreakCount(double original) {
        int days = LocketSettings.getStreakSpoofDays();
        if (!LocketSettings.isStreakSpoofActive() || days <= 0) {
            return original;
        }
        return days;
    }

    /** Clock-reference hook: every System.currentTimeMillis callable ref. */
    public static long nowMillis() {
        if (LocketSettings.isTimeSpoofActive()) {
            return LocketSettings.getTimeSpoofMillis();
        }
        return System.currentTimeMillis();
    }

    /**
     * Wraps the LocationManagerCompat consumer so delivered locations
     * carry the spoofed coordinates when the toggle is on.
     */
    public static Object wrapLocationConsumer(Object consumer) {
        if (consumer == null || !LocketSettings.isLocationSpoofActive()) {
            return consumer;
        }
        try {
            Class<?>[] interfaces = consumer.getClass().getInterfaces();
            if (interfaces.length == 0) {
                return consumer;
            }
            InvocationHandler handler = (proxy, method, args) -> {
                if ("accept".equals(method.getName()) && args != null && args.length == 1
                        && args[0] instanceof Location
                        && LocketSettings.isLocationSpoofActive()
                        && LocketSettings.hasSpoofCoordinates()) {
                    Location location = (Location) args[0];
                    try {
                        location.setLatitude(LocketSettings.getSpoofLatitude());
                        location.setLongitude(LocketSettings.getSpoofLongitude());
                    } catch (Throwable ignored) {
                    }
                }
                if ("equals".equals(method.getName())) {
                    return proxy == (args == null || args.length == 0 ? null : args[0]);
                }
                if ("hashCode".equals(method.getName())) {
                    return System.identityHashCode(proxy);
                }
                if ("toString".equals(method.getName())) {
                    return "SpoofConsumer(" + consumer + ")";
                }
                try {
                    return method.invoke(consumer, args);
                } catch (java.lang.reflect.InvocationTargetException error) {
                    throw error.getCause();
                }
            };
            return Proxy.newProxyInstance(
                    consumer.getClass().getClassLoader(), interfaces, handler);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Location consumer wrap failed", error);
            return consumer;
        }
    }
}
