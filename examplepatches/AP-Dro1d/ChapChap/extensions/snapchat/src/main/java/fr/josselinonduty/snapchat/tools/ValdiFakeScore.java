package fr.josselinonduty.snapchat.tools;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Valdi-layer overrides for Fake Snapscore and Fake Snapstreak (Snapchat 14.33.1.0).
 *
 * Own-profile pills are driven by Valdi models rather than plain TextViews:
 *  - SnapScorePillViewContext holds a BridgeObservable<Double> consumed by the profile pill.
 *  - wwd0 (pills snapshot) carries an optional Double snapScore.
 *  - sxk0 (MySnapScorePillDialog) carries the score dialog's number.
 *  - ProfileStreakData carries the streak count consumed by StreakPill / StreakPillV2.
 *
 * We wrap the BridgeObservable subscribe callback (kotlin Function1/Function4 loaded from the host
 * app; extensions compile without Kotlin stdlib) and replace the plain data-class numeric fields at
 * construction time. Because the values are substituted before Valdi marshals them to C++, the
 * rendered text uses Snapchat's own Valdi layout, formatting, font and theme colours.
 */
public final class ValdiFakeScore {
    private static final String TAG = "ChapChapValdiFake";
    private static final WeakHashMap<Object, Boolean> wrappedObservables = new WeakHashMap<>();
    private static volatile Object nextEventConstant;

    private ValdiFakeScore() {}

    public static Double fakeScoreValue() {
        if (!Prefs.getBool(Prefs.FAKE_SNAP_SCORE_ON, false)) return null;
        return parseDigits(Prefs.getString(Prefs.FAKE_SNAP_SCORE, ""), 9999999L);
    }

    /** Default fake streak used when the toggle is on but no custom value has been entered yet. */
    private static final double DEFAULT_FAKE_STREAK = 999d;

    public static Double fakeStreakValue() {
        if (!Prefs.getBool(Prefs.FAKE_SNAPSTREAK_ON, false)) return null;
        Double v = parseDigits(Prefs.getString(Prefs.FAKE_SNAPSTREAK, ""), 9999L);
        return v != null ? v : Double.valueOf(DEFAULT_FAKE_STREAK);
    }

    /** Configured (or default) fake streak digits for the injected own-profile row badge. */
    public static String displayStreak() {
        if (!Prefs.getBool(Prefs.FAKE_SNAPSTREAK_ON, false)) return null;
        Double v = parseDigits(Prefs.getString(Prefs.FAKE_SNAPSTREAK, ""), 9999L);
        return Long.toString(v != null ? v.longValue() : (long) DEFAULT_FAKE_STREAK);
    }

    private static Double parseDigits(String raw, long max) {
        if (raw == null) return null;
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '0' && c <= '9') digits.append(c);
        }
        if (digits.length() == 0) return null;
        long v;
        try {
            v = Long.parseLong(digits.toString());
        } catch (Throwable t) {
            v = max;
        }
        if (v < 0) v = 0;
        if (v > max) v = max;
        return (double) v;
    }

    private static Object getField(Object target, String name) {
        if (target == null || name == null) return null;
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void setField(Object target, String name, Object value) {
        if (target == null || name == null) return;
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Throwable ignored) {
        }
    }

    /** Called at the end of uwd0 (MyProfilePillsContext) / vwd0 (MyProfile3PillsContext) constructors. */
    public static void onOwnProfilePillsBuilt(Object pillsContext) {
        try {
            if (pillsContext == null) return;
            Object snapCtx = getField(pillsContext, "b");
            if (snapCtx == null) snapCtx = getField(pillsContext, "_snapScorePillViewContext");
            if (snapCtx != null) wrapSnapScoreContext(snapCtx);
        } catch (Throwable t) {
            Log.w(TAG, "own pills hook failed: " + t);
        }
    }

    /** Wraps SnapScorePillViewContext's BridgeObservable so emitted score doubles are replaced. */
    private static void wrapSnapScoreContext(Object snapCtx) {
        Object observable = null;
        try {
            Method a = snapCtx.getClass().getMethod("a");
            observable = a.invoke(snapCtx);
        } catch (Throwable ignored) {
        }
        if (observable == null) observable = getField(snapCtx, "_snapScoreObservable");
        if (observable == null) return;
        synchronized (wrappedObservables) {
            if (wrappedObservables.containsKey(observable)) return;
            wrappedObservables.put(observable, Boolean.TRUE);
        }
        try {
            Field subscribeField = observable.getClass().getDeclaredField("_subscribe");
            subscribeField.setAccessible(true);
            Object originalSubscribe = subscribeField.get(observable);
            if (originalSubscribe == null || isProxy(originalSubscribe)) return;
            Object wrappedSubscribe = makeSubscribeWrapper(originalSubscribe);
            if (wrappedSubscribe != null) {
                subscribeField.set(observable, wrappedSubscribe);
                Log.i(TAG, "wrapped Valdi SnapScore observable");
            }
        } catch (Throwable t) {
            Log.w(TAG, "snapscore observable wrap failed: " + t);
        }
    }

    private static boolean isProxy(Object o) {
        try {
            return Proxy.isProxyClass(o.getClass());
        } catch (Throwable t) {
            return false;
        }
    }

    private static Object makeSubscribeWrapper(final Object originalSubscribe) {
        try {
            Class<?> fn1 = Class.forName("kotlin.jvm.functions.Function1");
            return Proxy.newProxyInstance(fn1.getClassLoader(), new Class<?>[]{fn1}, new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args) {
                    String name = method.getName();
                    if ("invoke".equals(name) && args != null && args.length == 1) {
                        Object observer = args[0];
                        try {
                            Object wrappedObserver = makeObserverWrapper(observer);
                            if (wrappedObserver != null) return callInvoke(originalSubscribe, wrappedObserver);
                        } catch (Throwable t) {
                            Log.w(TAG, "subscribe observer wrap failed: " + t);
                        }
                        return callInvoke(originalSubscribe, observer);
                    }
                    return proxyObjectMethod(proxy, method, args);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "Function1 proxy failed: " + t);
            return null;
        }
    }

    private static Object makeObserverWrapper(final Object observer) {
        try {
            if (observer == null) return null;
            Class<?> fn4 = Class.forName("kotlin.jvm.functions.Function4");
            return Proxy.newProxyInstance(fn4.getClassLoader(), new Class<?>[]{fn4}, new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args) {
                    String name = method.getName();
                    if ("invoke".equals(name) && args != null && args.length == 4) {
                        Object event = args[0];
                        Object payload = args[1];
                        try {
                            if (isNextEvent(event) && payload instanceof Number) {
                                Double fake = fakeScoreValue();
                                if (fake != null) {
                                    args[1] = fake;
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                        try {
                            Method inv = observer.getClass().getMethod("invoke", Object.class, Object.class, Object.class, Object.class);
                            inv.setAccessible(true);
                            return inv.invoke(observer, args[0], args[1], args[2], args[3]);
                        } catch (Throwable t) {
                            try {
                                return callInvoke4(observer, args[0], args[1], args[2], args[3]);
                            } catch (Throwable t2) {
                                return null;
                            }
                        }
                    }
                    return proxyObjectMethod(proxy, method, args);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "Function4 proxy failed: " + t);
            return null;
        }
    }

    private static boolean isNextEvent(Object event) {
        if (event == null) return false;
        try {
            Object next = nextEventConstant;
            if (next == null) {
                Class<?> ev = Class.forName("com.snap.modules.bridge_observables.BridgeObserverEvent");
                next = ev.getField("NEXT").get(null);
                nextEventConstant = next;
            }
            return event == next;
        } catch (Throwable t) {
            return "NEXT".equals(String.valueOf(event));
        }
    }

    private static Object callInvoke(Object function, Object arg) {
        try {
            Method m = function.getClass().getMethod("invoke", Object.class);
            m.setAccessible(true);
            return m.invoke(function, arg);
        } catch (Throwable t) {
            try {
                return callInvoke4(function, arg, null, null, null);
            } catch (Throwable t2) {
                return null;
            }
        }
    }

    private static Object callInvoke4(Object function, Object a, Object b, Object c, Object d) throws Exception {
        Class<?> fn4 = Class.forName("kotlin.jvm.functions.Function4");
        Method m = fn4.getMethod("invoke", Object.class, Object.class, Object.class, Object.class);
        return m.invoke(function, a, b, c, d);
    }

    private static Object proxyObjectMethod(Object proxy, Method method, Object[] args) {
        String name = method != null ? method.getName() : "";
        if ("toString".equals(name)) return "ChapChapValdiFakeProxy";
        if ("hashCode".equals(name)) return System.identityHashCode(proxy);
        if ("equals".equals(name)) return proxy == (args != null && args.length > 0 ? args[0] : null);
        return null;
    }

    /** Called after Snapchat's wwd0 (pills snapshot) constructor. */
    public static void onProfileSnapshotBuilt(Object snapshot) {
        try {
            Double fake = fakeScoreValue();
            if (fake == null) return;
            Object cur = getField(snapshot, "_snapScore");
            if (cur instanceof Number || cur == null) setField(snapshot, "_snapScore", fake);
        } catch (Throwable t) {
            Log.w(TAG, "profile snapshot hook failed: " + t);
        }
    }

    /** Called after sxk0 (MySnapScore pill dialog model) constructor. */
    public static void onSnapScoreDialogModelBuilt(Object model) {
        try {
            Double fake = fakeScoreValue();
            if (fake == null) return;
            setField(model, "_snapScore", fake);
        } catch (Throwable t) {
            Log.w(TAG, "snapscore dialog hook failed: " + t);
        }
    }

    /** Called after ProfileStreakData(double, String, boolean) constructor. */
    public static void onProfileStreakDataBuilt(Object streakData) {
        try {
            Double fake = fakeStreakValue();
            if (fake == null) return;
            setField(streakData, "_count", fake);
        } catch (Throwable t) {
            Log.w(TAG, "profile streak hook failed: " + t);
        }
    }
}
