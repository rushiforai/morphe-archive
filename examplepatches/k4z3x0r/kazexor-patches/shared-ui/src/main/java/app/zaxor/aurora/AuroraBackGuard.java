/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraBackGuard.java
// Java / Android API 26+ / Shared cached-reflection AndroidX back-stack probe & API 33+ Predictive Back bridge

package app.zaxor.aurora;

import android.app.Activity;
import android.os.Build;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Shared cross-app back-navigation helper backed by {@link AuroraReflectCache}.
 *
 * <p>Eliminates duplicated AndroidX {@code FragmentManager}/{@code OnBackPressedDispatcher} probes
 * and Android 13+ (API 33+) {@code OnBackInvokedCallback} reflective proxy registration across
 * Photos, Netflix, Locket, and Zalo extensions.
 */
public final class AuroraBackGuard {

    /** Matches {@code android.window.OnBackInvokedDispatcher.PRIORITY_OVERLAY}. */
    public static final int PRIORITY_OVERLAY = 1_000_000;

    private static final String ON_BACK_INVOKED_CALLBACK_CLASS = "android.window.OnBackInvokedCallback";

    private AuroraBackGuard() {
    }

    /**
     * Returns {@code true} if {@code activity} has any pending platform FragmentManager back-stack
     * entry, AndroidX SupportFragmentManager back-stack entry, or enabled OnBackPressedDispatcher
     * callback. Uses {@link AuroraReflectCache} to avoid per-keystroke reflection churn.
     */
    @SuppressWarnings("deprecation")
    public static boolean hasActiveBackHandlers(Activity activity) {
        if (activity == null) {
            return false;
        }
        try {
            if (activity.getFragmentManager() != null
                    && activity.getFragmentManager().getBackStackEntryCount() > 0) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        Object sfm = AuroraReflectCache.invoke(activity, "getSupportFragmentManager");
        if (sfm != null) {
            Object count = AuroraReflectCache.invoke(sfm, "getBackStackEntryCount");
            if (count instanceof Integer && ((Integer) count) > 0) {
                return true;
            }
        }
        Object dispatcher = AuroraReflectCache.invoke(activity, "getOnBackPressedDispatcher");
        if (dispatcher != null) {
            Object enabled = AuroraReflectCache.invoke(dispatcher, "hasEnabledCallbacks");
            if (Boolean.TRUE.equals(enabled)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Registers an Android 13+ (API 33+) {@code OnBackInvokedCallback} proxy via cached reflection.
     *
     * @return the opaque registered callback proxy token, or {@code null} if API &lt; 33 or unavailable.
     */
    public static Object registerPredictiveBack(
            Activity activity,
            int priority,
            final String proxyLabel,
            final Runnable onBackInvoked
    ) {
        if (Build.VERSION.SDK_INT < 33 || activity == null || onBackInvoked == null) {
            return null;
        }
        try {
            Class<?> cbClass = AuroraReflectCache.findClass(ON_BACK_INVOKED_CALLBACK_CLASS);
            if (cbClass == null) {
                return null;
            }
            Method getDispatcher = AuroraReflectCache.findPublicMethod(Activity.class, "getOnBackInvokedDispatcher");
            if (getDispatcher == null) {
                return null;
            }
            Object dispatcher = getDispatcher.invoke(activity);
            if (dispatcher == null) {
                return null;
            }
            final String label = proxyLabel != null ? proxyLabel : "AuroraPredictiveBackProxy";
            Object proxy = Proxy.newProxyInstance(
                    cbClass.getClassLoader(),
                    new Class<?>[] { cbClass },
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object p, Method m, Object[] args) {
                            String n = m.getName();
                            if ("hashCode".equals(n)) {
                                return System.identityHashCode(p);
                            }
                            if ("equals".equals(n)) {
                                return args != null && args.length == 1 && p == args[0];
                            }
                            if ("toString".equals(n)) {
                                return label;
                            }
                            if ("onBackInvoked".equals(n)) {
                                onBackInvoked.run();
                            }
                            return null;
                        }
                    });
            Method reg = AuroraReflectCache.findPublicMethod(
                    dispatcher.getClass(), "registerOnBackInvokedCallback", int.class, cbClass);
            if (reg == null) {
                return null;
            }
            reg.invoke(dispatcher, priority, proxy);
            return proxy;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Unregisters a previously registered Android 13+ {@code OnBackInvokedCallback} proxy token. */
    public static void unregisterPredictiveBack(Activity activity, Object proxyToken) {
        if (Build.VERSION.SDK_INT < 33 || activity == null || proxyToken == null) {
            return;
        }
        try {
            Class<?> cbClass = AuroraReflectCache.findClass(ON_BACK_INVOKED_CALLBACK_CLASS);
            if (cbClass == null) {
                return;
            }
            Method getDispatcher = AuroraReflectCache.findPublicMethod(Activity.class, "getOnBackInvokedDispatcher");
            if (getDispatcher == null) {
                return;
            }
            Object dispatcher = getDispatcher.invoke(activity);
            if (dispatcher == null) {
                return;
            }
            Method unreg = AuroraReflectCache.findPublicMethod(
                    dispatcher.getClass(), "unregisterOnBackInvokedCallback", cbClass);
            if (unreg != null) {
                unreg.invoke(dispatcher, proxyToken);
            }
        } catch (Throwable ignored) {
        }
    }
}
