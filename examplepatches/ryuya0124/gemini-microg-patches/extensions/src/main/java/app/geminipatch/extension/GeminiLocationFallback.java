package app.geminipatch.extension;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class GeminiLocationFallback {
    private static final int API_UNAVAILABLE = 17;
    private static final long MAX_AGE_NANOS = TimeUnit.MINUTES.toNanos(2);
    private static final String FUTURE_INTERFACE = "com.google.common.util.concurrent.ListenableFuture";

    private static final String MICROG = MicrogConfig.PACKAGE;
    /** Gemini sets no limit of its own, and microG keeps waiting while it finds no location. */
    static final long WAIT_MS = TimeUnit.SECONDS.toMillis(10);

    private GeminiLocationFallback() {}

    private static Context application() throws ReflectiveOperationException {
        return (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
    }

    /** A successful microG response can still contain the previous fix. No active tracking. */
    public static Location newer(Location original) {
        if (original == null) return null;
        try {
            Context context = application();
            if (context == null || context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) return original;
            LocationManager manager = context.getSystemService(LocationManager.class);
            if (manager == null) return original;
            Location best = original;
            // Query only existing fixes. Keep the app's own permission and coarse-mode processing.
            for (String provider : new String[] { LocationManager.NETWORK_PROVIDER, "fused", LocationManager.GPS_PROVIDER }) {
                try {
                    if (!manager.isProviderEnabled(provider)) continue;
                    Location candidate = manager.getLastKnownLocation(provider);
                    if (candidate == null || !candidate.hasAccuracy()) continue;
                    if (!fresher(best.getElapsedRealtimeNanos(), candidate.getElapsedRealtimeNanos(),
                            SystemClock.elapsedRealtimeNanos())) continue;
                    // A slightly newer but less accurate estimate in the same area is not an improvement.
                    if (best.hasAccuracy() && candidate.getAccuracy() > best.getAccuracy()
                            && candidate.distanceTo(best) <= candidate.getAccuracy()) continue;
                    best = candidate;
                } catch (IllegalArgumentException | SecurityException unavailable) {
                    // A ROM can omit a provider or disallow access to it.
                }
            }
            return best;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return original;
        }
    }

    static boolean fresher(long previous, long candidate, long now) {
        return candidate > 0 && candidate > previous && candidate <= now && now - candidate <= MAX_AGE_NANOS;
    }

    /**
     * microG RE offers its location service only under its own name. Ask for that one if microG may
     * use the location. Otherwise keep [action], which fails at once and leads to the fallback.
     */
    public static String serviceAction(String action) {
        try {
            Context context = application();
            if (context == null) return action;
            PackageManager packages = context.getPackageManager();
            if (packages.checkPermission(Manifest.permission.ACCESS_COARSE_LOCATION, MICROG)
                    != PackageManager.PERMISSION_GRANTED) return action;
            String renamed = MicrogConfig.VENDOR + action.substring(action.indexOf(".android."));
            return packages.resolveService(new Intent(renamed).setPackage(MICROG), 0) != null ? renamed : action;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return action;
        }
    }

    public static Object wrap(Object original, Context context, Class<?> exceptionType,
                              String statusField, String codeField) {
        // Delegate listener scheduling, cancellation and timeouts to the original future.
        if (original == null) return null;
        try {
            Class<?> futureInterface = Class.forName(FUTURE_INTERFACE, false, original.getClass().getClassLoader());
            if (!futureInterface.isInstance(original)) return original;
            return Proxy.newProxyInstance(futureInterface.getClassLoader(), new Class<?>[] { futureInterface },
                    new InvocationHandler() {
                        private volatile boolean expired;

                        @Override public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                            if (method.getDeclaringClass() == Object.class) {
                                if ("equals".equals(method.getName())) return proxy == args[0];
                                if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                            }
                            if ("addListener".equals(method.getName())) {
                                Runnable listener = once((Runnable) args[0]);
                                method.invoke(original, listener, args[1]);
                                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                                    @Override public void run() {
                                        Future<?> pending = (Future<?>) original;
                                        if (pending.isDone()) return;
                                        expired = true;
                                        pending.cancel(true);
                                        ((Executor) args[1]).execute(listener);
                                    }
                                }, WAIT_MS);
                                return null;
                            }
                            if (expired) switch (method.getName()) {
                                case "isDone": return true;
                                case "isCancelled": case "cancel": return false;
                                case "get": return lastNetworkLocation(context);
                            }
                            try {
                                Object value = method.invoke(original, args);
                                return "get".equals(method.getName()) && value instanceof Location ? newer((Location) value) : value;
                            } catch (InvocationTargetException callFailure) {
                                Throwable failure = callFailure.getCause();
                                if ("get".equals(method.getName()) && failure instanceof ExecutionException
                                        && apiUnavailable(failure.getCause(), exceptionType, statusField, codeField)) {
                                    return lastNetworkLocation(context);
                                }
                                throw failure;
                            }
                        }
                    });
        } catch (ClassNotFoundException | IllegalArgumentException | SecurityException unavailable) {
            return original;
        }
    }

    private static Runnable once(Runnable listener) {
        AtomicBoolean started = new AtomicBoolean();
        return new Runnable() {
            @Override public void run() {
                if (started.compareAndSet(false, true)) listener.run();
            }
        };
    }

    private static boolean apiUnavailable(Throwable failure, Class<?> exceptionType,
                                          String statusField, String codeField) {
        if (!exceptionType.isInstance(failure)) return false;
        try {
            Object status = exceptionType.getField(statusField).get(failure);
            return status != null && status.getClass().getField(codeField).getInt(status) == API_UNAVAILABLE;
        } catch (ReflectiveOperationException | SecurityException changedApi) {
            return false;
        }
    }

    private static Location lastNetworkLocation(Context context) {
        if (context == null || context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return null;
        try {
            LocationManager manager = context.getSystemService(LocationManager.class);
            if (manager == null || !manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) return null;
            Location location = manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (location == null) return null;
            long age = SystemClock.elapsedRealtimeNanos() - location.getElapsedRealtimeNanos();
            return age >= 0 && age <= MAX_AGE_NANOS ? location : null;
        } catch (IllegalArgumentException | SecurityException unavailable) {
            return null;
        }
    }
}
