package app.tabby.extension.myspar;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Pair;
import android.util.Log;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class AutoActivate {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ArrayDeque<Candidate> pending = new ArrayDeque<>();
    private static final Set<String> attempted = new HashSet<>();
    private static WeakReference<Object> user = new WeakReference<>(null);
    private static boolean running;
    private static long retryUntil;
    private static int activated;
    private static final String TAG = "TabbyMySpar";

    private static final class Candidate {
        final Object coupon;
        final WeakReference<Object> presenter;

        Candidate(Object coupon, Object presenter) {
            this.coupon = coupon;
            this.presenter = new WeakReference<>(presenter);
        }
    }

    private AutoActivate() {}

    // Match the presenter's full parameter range so the DEX hook does not need scratch registers.
    public static void onCouponsLoaded(Object presenter, Object adapter, String title, List<?> coupons, Object margin) {
        if (coupons == null || coupons.isEmpty()) return;
        List<?> snapshot = new ArrayList<>(coupons);
        MAIN.post(() -> {
            try {
                Object signedIn = signedInUser();
                if (signedIn == null) return;
                if (user.get() != signedIn) {
                    pending.clear();
                    attempted.clear();
                    activated = 0;
                    user = new WeakReference<>(signedIn);
                }
                for (Object coupon : snapshot) {
                    if (coupon != null) pending.add(new Candidate(coupon, presenter));
                }
                if (!running && retryUntil == 0) {
                    retryUntil = SystemClock.uptimeMillis() + 10000;
                    MAIN.postDelayed(WAKE, 250);
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                logError("Could not queue coupons", error);
                pending.clear();
                retryUntil = 0;
            }
        });
    }

    private static Object dataManager() throws ReflectiveOperationException {
        Class<?> data = Class.forName("plus.spar.si.api.DataManager");
        return data.getMethod("getInstance").invoke(null);
    }

    private static Object signedInUser() throws ReflectiveOperationException {
        return get(dataManager(), "getSignedInUser");
    }

    private static void logError(String message, Throwable error) {
        if (error instanceof NoSuchMethodException || error instanceof NoSuchFieldException) {
            Log.w(TAG, message + " (" + error.getClass().getSimpleName() + ": " + error.getMessage() + ")");
        } else {
            Throwable cause = error.getCause();
            Log.w(TAG, message + " (" + (cause == null ? error : cause).getClass().getSimpleName() + ")");
        }
    }

    private static Object get(Object instance, String method) throws ReflectiveOperationException {
        return instance.getClass().getMethod(method).invoke(instance);
    }

    private static boolean is(Object enumValue, String name) {
        return enumValue instanceof Enum<?> && ((Enum<?>) enumValue).name().equals(name);
    }

    private static void drain() {
        if (running) return;
        if (pending.isEmpty()) {
            finishBatch();
            return;
        }
        try {
            if (user.get() == null || signedInUser() != user.get()) {
                pending.clear();
                retryUntil = 0;
                activated = 0;
                return;
            }
            Class<?> managerType = Class.forName("plus.spar.si.api.myspar.activatable.ActivatableCouponsManager");
            Object manager = managerType.getField("INSTANCE").get(null);
            Field task = managerType.getDeclaredField("currentTaskRunner");
            task.setAccessible(true);
            if (task.get(null) != null) {
                if (SystemClock.uptimeMillis() < retryUntil) {
                    MAIN.postDelayed(WAKE, 700);
                } else {
                    pending.clear();
                    finishBatch();
                }
                return;
            }
            Class<?> catalog = Class.forName("plus.spar.si.api.catalog.CatalogItem");
            boolean hasCard = Boolean.TRUE.equals(get(dataManager(), "isUserWithSuperShopCard"));
            while (!pending.isEmpty()) {
                Candidate candidate = pending.remove();
                if (candidate.presenter.get() == null) continue;
                Object coupon = get(candidate.coupon, "getFullItem");
                if (coupon == null || (Boolean) get(coupon, "isPreview") || (Boolean) get(coupon, "isUsed")
                        || (!hasCard && (Boolean) get(coupon, "isSuperShopItem"))) continue;
                Pair<?, ?> state = (Pair<?, ?>) managerType.getMethod("getUpdatedItemPair", catalog)
                        .invoke(manager, coupon);
                coupon = state.first;
                Object subtype = get(coupon, "getCouponSubtype");
                if (!is(subtype, "ActivatableCoupon") || Boolean.TRUE.equals(state.second)
                        || !is(get(coupon, "getStateType"), "NotActivated")) continue;
                String code = (String) get(coupon, "getPromoNumber");
                if (code == null || code.trim().isEmpty() || attempted.contains(code)) continue;
                Class<?> format = Class.forName("plus.spar.si.ui.utils.FormatUtils");
                Object validity = format.getMethod("O", java.util.Date.class, boolean.class)
                        .invoke(null, get(coupon, "getPromoValidFrom"), get(coupon, "isExpired"));
                if (!is(validity, "VALID")) continue;
                attempted.add(code);
                activate(manager, subtype, code, validity, candidate);
                return;
            }
            finishBatch();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            logError("Could not run coupon activation", error);
            running = false;
            pending.clear();
            finishBatch();
        }
    }

    private static final Runnable WAKE = AutoActivate::drain;

    private static void finishBatch() {
        retryUntil = 0;
        int count = activated;
        activated = 0;
        if (count == 0) return;
        try {
            Class<?> app = Class.forName("plus.spar.si.SparApplication");
            Context context = (Context) app.getMethod("d").invoke(null);
            if (context == null) return;
            String message = count == 1 ? "1 coupon activated" : count + " coupons activated";
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            logError("Could not show coupon confirmation", error);
        }
    }

    private static void activate(Object manager, Object subtype, String code, Object validity, Candidate candidate)
            throws ReflectiveOperationException {
        Class<?> listenerType = Class.forName("plus.spar.si.api.myspar.activatable.ActivatableCouponsInterface");
        Object activationUser = user.get();
        Object listener = Proxy.newProxyInstance(listenerType.getClassLoader(), new Class<?>[]{listenerType},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                        if ("equals".equals(method.getName())) return proxy == args[0];
                        return "MySPAR automatic coupon activation";
                    }
                    if ("activatableCouponUpdated".equals(method.getName()) && args != null && args.length == 2) {
                        Object status = args[1];
                        if (!is(status, "SUCCESS") && !is(status, "ERROR")) return null;
                        MAIN.post(() -> {
                            running = false;
                            retryUntil = SystemClock.uptimeMillis() + 10000;
                            MAIN.post(WAKE);
                            if (activationUser != user.get()) return;
                            if (is(status, "SUCCESS")) activated++;
                            else Log.w(TAG, "MySPAR declined a coupon activation");
                            Object presenter = candidate.presenter.get();
                            if (presenter != null) {
                                try {
                                    method.invoke(presenter, args);
                                } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                                    // The coupon screen may have closed while the request was in flight.
                                }
                            }
                        });
                    }
                    return null;
                });
        Method activate = manager.getClass().getMethod("activateCoupon", subtype.getClass(), String.class,
                boolean.class, validity.getClass(), listenerType);
        running = true;
        activate.invoke(manager, subtype, code, false, validity, listener);
    }
}
