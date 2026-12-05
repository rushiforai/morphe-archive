package app.proxma.uptcl;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class AutoClaim {
    private static final String TAG = "ProxmaUPTCL";
    private static final String PREFS_NAME = "proxma_uptcl";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Context appContext;
    private static volatile WeakReference<Object> dailyVmRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> spinVmRef = new WeakReference<>(null);

    private static final AtomicBoolean DAILY_IN_FLIGHT = new AtomicBoolean(false);
    private static final AtomicBoolean SPIN_IN_FLIGHT = new AtomicBoolean(false);

    private AutoClaim() {
    }

    static void init(Context ctx) {
        if (ctx != null) {
            appContext = ctx.getApplicationContext();
        }
    }

    private static String todayKey(String prefix) {
        String day = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        return prefix + "_" + day;
    }

    private static SharedPreferences prefs() {
        Context ctx = appContext != null ? appContext : EntryPoint.getAppContext();
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static boolean isClaimedToday(String prefix) {
        SharedPreferences sp = prefs();
        return sp != null && sp.getBoolean(todayKey(prefix), false);
    }

    private static void markClaimedToday(String prefix) {
        SharedPreferences sp = prefs();
        if (sp != null) {
            sp.edit().putBoolean(todayKey(prefix), true).apply();
            Log.i(TAG, "Marked claimed today: " + prefix);
        }
    }

    public static void triggerPendingIfNeeded() {
        try {
            if (!isClaimedToday("daily")) {
                Object dailyVm = dailyVmRef.get();
                if (dailyVm != null) {
                    invokeNoArgVoidMethodByCoroutineHint(dailyVm, "callGetRewardsListAPI");
                }
            }
            if (!isClaimedToday("spin")) {
                Object spinVm = spinVmRef.get();
                if (spinVm != null) {
                    triggerSpinLoad(spinVm);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "triggerPendingIfNeeded error", t);
        }
    }

    public static void onDailyViewModelCreated(Object vm) {
        if (vm == null) return;
        try {
            dailyVmRef = new WeakReference<>(vm);
            if (!isClaimedToday("daily")) {
                MAIN.postDelayed(AutoClaim::triggerPendingIfNeeded, 1500L);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onDailyViewModelCreated error", t);
        }
    }

    public static void onDailyListUpdated(Object vm) {
        if (vm == null || isClaimedToday("daily")) return;
        try {
            dailyVmRef = new WeakReference<>(vm);
            String claimedStatus = readStringState(vm, "ComponentDialog");
            String todayLimit = readStringState(vm, "ComponentDialogExternalSyntheticApiModelOutline0");

            if ("1".equals(claimedStatus)) {
                markClaimedToday("daily");
                DAILY_IN_FLIGHT.set(false);
                return;
            }
            if ("1".equals(todayLimit)) {
                DAILY_IN_FLIGHT.set(false);
                return;
            }

            Object currentDay = readStateValue(vm, "_CREATION");
            if (currentDay != null && DAILY_IN_FLIGHT.compareAndSet(false, true)) {
                Log.i(TAG, "Triggering Daily Reward claim");
                invokeNoArgVoidMethodByCoroutineHint(vm, "callClaimRewardsAPI");
            }
        } catch (Throwable t) {
            DAILY_IN_FLIGHT.set(false);
            Log.w(TAG, "onDailyListUpdated error", t);
        }
    }

    public static void onDailyClaimFinished(Object vm) {
        DAILY_IN_FLIGHT.set(false);
        if (vm == null) return;
        try {
            String claimedStatus = readStringState(vm, "ComponentDialog");
            if ("1".equals(claimedStatus)) {
                markClaimedToday("daily");
            }
        } catch (Throwable t) {
            Log.w(TAG, "onDailyClaimFinished error", t);
        }
    }

    public static void onSpinViewModelCreated(Object vm) {
        if (vm == null) return;
        try {
            spinVmRef = new WeakReference<>(vm);
            if (!isClaimedToday("spin")) {
                MAIN.postDelayed(AutoClaim::triggerPendingIfNeeded, 1500L);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onSpinViewModelCreated error", t);
        }
    }

    public static void onSpinWheelLoaded(Object vm) {
        if (vm == null || isClaimedToday("spin")) return;
        try {
            spinVmRef = new WeakReference<>(vm);
            Object wheelData = readStateValue(vm, "getLambda62436847app_release");
            if (wheelData == null) return;

            String claimedStatus = readPropertyString(wheelData, "getTodayClaimedStatus");
            if ("1".equals(claimedStatus)) {
                markClaimedToday("spin");
                SPIN_IN_FLIGHT.set(false);
                return;
            }

            Object prize = findFirstWinningSlice(wheelData);
            if (prize != null && SPIN_IN_FLIGHT.compareAndSet(false, true)) {
                Log.i(TAG, "Triggering Spin Wheel claim");
                invokeSpinClaim(vm, prize);
            }
        } catch (Throwable t) {
            SPIN_IN_FLIGHT.set(false);
            Log.w(TAG, "onSpinWheelLoaded error", t);
        }
    }

    public static void onSpinResponseHandled(Object vm) {
        SPIN_IN_FLIGHT.set(false);
        if (vm == null) return;
        try {
            for (Field f : vm.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                Object val = f.get(vm);
                if (val == null) continue;
                String s = val.toString();
                if (s.contains("Reward Claimed") || s.contains("201")) {
                    markClaimedToday("spin");
                    return;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onSpinResponseHandled error", t);
        }
    }

    private static void invokeNoArgVoidMethodByCoroutineHint(Object vm, String hint) {
        // Fallback: invoke no-arg public void methods if name matches directly.
        try {
            for (Method m : vm.getClass().getDeclaredMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType() == void.class) {
                    if (m.getName().contains(hint)) {
                        m.setAccessible(true);
                        m.invoke(vm);
                        return;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "invokeNoArgVoidMethod error: " + hint, t);
        }
    }

    private static void triggerSpinLoad(Object spinVm) {
        try {
            Class<?> globalScopeClass = Class.forName("kotlinx.coroutines.GlobalScope");
            Object globalScope = globalScopeClass.getField("INSTANCE").get(null);
            Class<?> scopeInterface = Class.forName("kotlinx.coroutines.CoroutineScope");
            Method m = spinVm.getClass().getMethod("isSelectableDate", scopeInterface);
            m.invoke(spinVm, globalScope);
        } catch (Throwable t) {
            Log.w(TAG, "triggerSpinLoad error", t);
        }
    }

    private static void invokeSpinClaim(Object spinVm, Object slice) {
        try {
            for (Method m : spinVm.getClass().getDeclaredMethods()) {
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 2 && params[0].isInstance(slice)) {
                    m.setAccessible(true);
                    m.invoke(spinVm, slice, null);
                    return;
                }
            }
        } catch (Throwable t) {
            SPIN_IN_FLIGHT.set(false);
            Log.w(TAG, "invokeSpinClaim error", t);
        }
    }

    private static Object findFirstWinningSlice(Object wheelData) {
        try {
            for (Method m : wheelData.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0 && List.class.isAssignableFrom(m.getReturnType())) {
                    Object res = m.invoke(wheelData);
                    if (!(res instanceof List<?>)) continue;
                    for (Object item : (List<?>) res) {
                        if (item == null) continue;
                        if (!item.getClass().getName().endsWith("SpinWheelChildResponse")) continue;
                        String val = readPropertyString(item, "getValue");
                        String type = readPropertyString(item, "getRewardType");
                        boolean isTryAgain = (val != null && val.toLowerCase(Locale.US).contains("try again"))
                                || (type != null && type.toLowerCase(Locale.US).contains("try"));
                        if (!isTryAgain) {
                            return item;
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "findFirstWinningSlice error", t);
        }
        return null;
    }

    private static Object readStateValue(Object target, String getterName) {
        try {
            Method m = target.getClass().getMethod(getterName);
            Object state = m.invoke(target);
            if (state == null) return null;
            Method getValue = state.getClass().getMethod("getValue");
            return getValue.invoke(state);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readStringState(Object target, String getterName) {
        Object val = readStateValue(target, getterName);
        return val == null ? null : String.valueOf(val);
    }

    private static String readPropertyString(Object target, String getterName) {
        try {
            Method m = target.getClass().getMethod(getterName);
            Object val = m.invoke(target);
            return val == null ? null : String.valueOf(val);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
