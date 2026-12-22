// Runtime hooks for the streak / location / time spoof patches.
package me.toidicakhia.extension.locket.spoof;

import android.location.Location;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.LinkedHashSet;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketSpoofs {

    private static final String TAG = "LocketSpoofs";

    private LocketSpoofs() {}

    /**
     * PastMomentStreak.count deserialization hook (m1b.c).
     */
    public static double spoofStreakCount(double original) {
        if (!LocketSettings.STREAK_SPOOF_ENABLED.isActive()) {
            return original;
        }
        int days = LocketSettings.STREAK_SPOOF_DAYS.get();
        return days > 0 ? days : original;
    }

    /**
     * Display-layer streak hook for widget, profile/journal and streak-ring
     * counts, including cached/offline state where the deserializer hook never runs.
     */
    public static long spoofStreakCount(long original) {
        if (!LocketSettings.STREAK_SPOOF_ENABLED.isActive()) {
            return original;
        }
        int days = LocketSettings.STREAK_SPOOF_DAYS.get();
        return days > 0 ? days : original;
    }

    /**
     * Clock-reference hook: every System.currentTimeMillis callable ref.
     */
    public static long nowMillis() {
        if (LocketSettings.TIME_SPOOF_ENABLED.isActive()) {
            long spoofed = LocketSettings.TIME_SPOOF_MILLIS.get();
            if (spoofed > 0L) {
                return spoofed;
            }
        }
        return System.currentTimeMillis();
    }

    private static Class<?>[] collectInterfaces(Class<?> type) {
        LinkedHashSet<Class<?>> collected = new LinkedHashSet<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Class<?> iface : current.getInterfaces()) {
                collected.add(iface);
            }
        }
        return collected.toArray(new Class<?>[0]);
    }

    /**
     * Wraps the LocationManagerCompat consumer so delivered locations
     * carry the spoofed coordinates when the toggle is on.
     */
    public static Object wrapLocationConsumer(Object consumer) {
        if (consumer == null || !LocketSettings.LOCATION_SPOOF_ENABLED.isActive()) {
            return consumer;
        }
        try {
            Class<?>[] interfaces = collectInterfaces(consumer.getClass());
            if (interfaces.length == 0) {
                return consumer;
            }
            InvocationHandler handler = (proxy, method, args) -> {
                String name = method.getName();
                if ("equals".equals(name)) {
                    return proxy == (args == null || args.length == 0 ? null : args[0]);
                }
                if ("hashCode".equals(name)) {
                    return System.identityHashCode(proxy);
                }
                if ("toString".equals(name)) {
                    return "SpoofConsumer(" + consumer + ")";
                }
                if (args != null
                        && args.length == 1
                        && args[0] instanceof Location
                        && LocketSettings.LOCATION_SPOOF_ENABLED.isActive()
                        && LocketSettings.hasSpoofCoordinates()) {
                    Location location = (Location) args[0];
                    try {
                        location.setLatitude(LocketSettings.getSpoofLatitude());
                        location.setLongitude(LocketSettings.getSpoofLongitude());
                    } catch (Throwable ignored) {
                    }
                }
                try {
                    return method.invoke(consumer, args);
                } catch (java.lang.reflect.InvocationTargetException error) {
                    throw error.getCause();
                }
            };
            return Proxy.newProxyInstance(consumer.getClass().getClassLoader(), interfaces, handler);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Location consumer wrap failed", error);
            return consumer;
        }
    }
}
