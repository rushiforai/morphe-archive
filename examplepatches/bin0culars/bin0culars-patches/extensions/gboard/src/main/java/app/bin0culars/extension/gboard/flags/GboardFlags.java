package app.bin0culars.extension.gboard.flags;

import android.util.Log;
import app.bin0culars.extension.gboard.settings.GboardMods;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public final class GboardFlags {

    private static final String TAG = "bin0culars";
    private static final String HERMETRIC_OVERRIDE_NAME = "HERMETRIC_OVERRIDE";

    private static final Object PENDING_LOCK = new Object();
    private static final Map<String, Object> pendingFlags = new HashMap<>();
    private static volatile boolean hasPending;

    private static final OverrideInvoker FAILED_INVOKER = new OverrideInvoker(null, null);
    private static final Map<Class<?>, OverrideInvoker> invokerCache = new ConcurrentHashMap<>();
    private static final AtomicBoolean warned = new AtomicBoolean(false);

    private static final class OverrideInvoker {
        final Method method;
        final Object enumConstant;

        OverrideInvoker(Method method, Object enumConstant) {
            this.method = method;
            this.enumConstant = enumConstant;
        }
    }

    private GboardFlags() {
    }

    public static void applyOverride(Object flag, String name) {
        try {
            boolean managed = flag != null && name != null && GboardMods.isManagedFlag(name);
            if (!managed && !hasPending) {
                return;
            }
            if (!GboardMods.isStorageReady()) {
                if (managed) {
                    synchronized (PENDING_LOCK) {
                        pendingFlags.put(name, flag);
                        hasPending = true;
                    }
                }
                return;
            }
            if (hasPending) {
                flushPending();
            }
            if (managed) {
                applySingle(flag, name);
            }
        } catch (Throwable t) {
            warnOnce("Failed to apply flag override", t);
        }
    }

    private static void flushPending() {
        Map<String, Object> snapshot;
        synchronized (PENDING_LOCK) {
            if (pendingFlags.isEmpty()) {
                hasPending = false;
                return;
            }
            snapshot = new HashMap<>(pendingFlags);
            pendingFlags.clear();
            hasPending = false;
        }
        for (Map.Entry<String, Object> entry : snapshot.entrySet()) {
            applySingle(entry.getValue(), entry.getKey());
        }
    }

    private static void applySingle(Object flag, String name) {
        Object value = GboardMods.resolveFlagOverride(name);
        if (value == null) {
            return;
        }
        OverrideInvoker invoker = getInvoker(flag.getClass());
        if (invoker == FAILED_INVOKER) {
            return;
        }
        try {
            invoker.method.invoke(flag, invoker.enumConstant, value);
        } catch (Throwable t) {
            warnOnce("Failed to invoke flag override on " + flag.getClass().getName(), t);
        }
    }

    private static OverrideInvoker getInvoker(Class<?> flagClass) {
        OverrideInvoker cached = invokerCache.get(flagClass);
        if (cached != null) {
            return cached;
        }
        OverrideInvoker resolved = findInvoker(flagClass);
        OverrideInvoker existing = invokerCache.putIfAbsent(flagClass, resolved);
        return existing != null ? existing : resolved;
    }

    private static OverrideInvoker findInvoker(Class<?> flagClass) {
        try {
            for (Method method : flagClass.getMethods()) {
                if (Modifier.isStatic(method.getModifiers())
                        || method.getReturnType() != boolean.class) {
                    continue;
                }
                Class<?>[] params = method.getParameterTypes();
                if (params.length != 2 || !params[0].isEnum() || params[1] != Object.class) {
                    continue;
                }
                Object enumConstant = findHermetricConstant(params[0]);
                if (enumConstant != null) {
                    method.setAccessible(true);
                    return new OverrideInvoker(method, enumConstant);
                }
            }
            warnOnce("No flag override method found on " + flagClass.getName(), null);
        } catch (Throwable t) {
            warnOnce("Failed to inspect flag class " + flagClass.getName(), t);
        }
        return FAILED_INVOKER;
    }

    private static Object findHermetricConstant(Class<?> enumClass) {
        Object[] constants = enumClass.getEnumConstants();
        if (constants == null) {
            return null;
        }
        for (Object constant : constants) {
            if (constant instanceof Enum<?> && HERMETRIC_OVERRIDE_NAME.equals(((Enum<?>) constant).name())) {
                return constant;
            }
        }
        return null;
    }

    private static void warnOnce(String message, Throwable t) {
        if (warned.compareAndSet(false, true)) {
            Log.w(TAG, message, t);
        }
    }
}
