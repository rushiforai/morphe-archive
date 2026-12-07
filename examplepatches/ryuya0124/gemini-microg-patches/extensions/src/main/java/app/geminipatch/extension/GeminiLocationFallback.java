package app.geminipatch.extension;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.SystemClock;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public final class GeminiLocationFallback {
    private static final int API_UNAVAILABLE = 17;
    private static final long MAX_AGE_NANOS = TimeUnit.MINUTES.toNanos(2);
    private static final String FUTURE_INTERFACE = "com.google.common.util.concurrent.ListenableFuture";

    private GeminiLocationFallback() {}

    public static Object wrap(Object original, Context context, Class<?> exceptionType,
                              String statusField, String codeField) {
        // Delegate listener scheduling, cancellation and timeouts to the original future.
        if (original == null) return null;
        try {
            Class<?> futureInterface = Class.forName(FUTURE_INTERFACE, false, original.getClass().getClassLoader());
            if (!futureInterface.isInstance(original)) return original;
            return Proxy.newProxyInstance(futureInterface.getClassLoader(), new Class<?>[] { futureInterface },
                    new InvocationHandler() {
                        @Override public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                            if (method.getDeclaringClass() == Object.class) {
                                if ("equals".equals(method.getName())) return proxy == args[0];
                                if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                            }
                            try {
                                return method.invoke(original, args);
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
