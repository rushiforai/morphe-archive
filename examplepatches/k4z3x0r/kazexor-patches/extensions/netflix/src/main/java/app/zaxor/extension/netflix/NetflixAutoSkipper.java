/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixAutoSkipper.java
package app.zaxor.extension.netflix;

import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Auto-skip engine for Netflix's Compose player (9.9x).
 * Ported & upgraded from semicoloncolonel/mobile-morphe-patches (GPL-3.0) with live toggle support.
 */
@SuppressWarnings("unused")
public final class NetflixAutoSkipper {

    private static final long DEBOUNCE_MS = 1000L;

    private static volatile Handler mainHandler;
    private static volatile Object lastState;
    private static volatile long lastAtMs;
    private static volatile long lastNextEpAtMs;

    private static volatile String cachedIntroClass = "";
    private static volatile String cachedRecapClass = "";
    private static volatile String cachedStateField = "";

    private NetflixAutoSkipper() {
    }

    public static void configure(String introCls, String recapCls, String stateFld) {
        if (introCls != null) {
            cachedIntroClass = introCls;
        }
        if (recapCls != null) {
            cachedRecapClass = recapCls;
        }
        if (stateFld != null) {
            cachedStateField = stateFld;
        }
    }

    public static String introClass() {
        return cachedIntroClass;
    }

    public static String recapClass() {
        return cachedRecapClass;
    }

    public static String stateField() {
        return cachedStateField;
    }

    /**
     * Called from Netflix's Compose Skip button builder right after the onClick lambda is instantiated.
     */
    public static void onSkipCta(final Object onClick) {
        if (onClick == null || !NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP)) {
            return;
        }
        try {
            String fieldName = stateField();
            if (fieldName == null || fieldName.isEmpty()) {
                return;
            }
            Field f = onClick.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object state = f.get(onClick);
            if (state == null) {
                return;
            }
            String stateType = state.getClass().getName();
            boolean shouldSkip;
            if (stateType.equals(introClass())) {
                shouldSkip = NetflixSettings.isSkipIntros();
            } else if (stateType.equals(recapClass())) {
                shouldSkip = NetflixSettings.isSkipRecaps();
            } else {
                shouldSkip = NetflixSettings.isSkipCustom();
            }
            if (!shouldSkip) {
                return;
            }

            long now = System.currentTimeMillis();
            if (state == lastState && (now - lastAtMs) < DEBOUNCE_MS) {
                return;
            }
            lastState = state;
            lastAtMs = now;

            final Method invoke = findInvokeMethod(onClick.getClass());
            if (invoke == null) {
                return;
            }
            invoke.setAccessible(true);
            Handler h = mainHandler;
            if (h == null) {
                h = new Handler(Looper.getMainLooper());
                mainHandler = h;
            }
            NetflixLogger.info("AutoSkip firing for state=" + stateType);
            NetflixSettings.incrementAutoSkips();
            h.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        invoke.invoke(onClick);
                    } catch (Throwable t) {
                        NetflixLogger.error("AutoSkip invoke failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            NetflixLogger.error("AutoSkip onSkipCta error", t);
        }
    }

    /**
     * Called from Netflix's Compose Post-Play CTA bar when the Next Episode button is composed.
     * Respects DisableAutoplay (stop next ep) and DisablePostPlayShrink so features never conflict.
     */
    public static void onNextEpisodeCta(final Object onClick) {
        if (NetflixRuntime.consumeEndOfEpisodeSleepTimer()) {
            return;
        }
        if (onClick == null
                || !NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP)
                || !NetflixSettings.isAutoNextEpisode()) {
            return;
        }
        if (NetflixSettings.isActive(NetflixPatchFeature.DISABLE_AUTOPLAY) && NetflixSettings.isDisableNextEpisode()) {
            return;
        }
        if (NetflixSettings.isActive(NetflixPatchFeature.DISABLE_POST_PLAY_SHRINK)) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastNextEpAtMs < 2500L) {
            return;
        }
        lastNextEpAtMs = now;
        try {
            final Method invoke = findInvokeMethod(onClick.getClass());
            if (invoke == null) {
                return;
            }
            invoke.setAccessible(true);
            Handler h = mainHandler;
            if (h == null) {
                h = new Handler(Looper.getMainLooper());
                mainHandler = h;
            }
            NetflixLogger.info("AutoSkip firing Next Episode immediately");
            h.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        invoke.invoke(onClick);
                    } catch (Throwable t) {
                        NetflixLogger.error("AutoSkip Next Episode invoke failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            NetflixLogger.error("AutoSkip onNextEpisodeCta error", t);
        }
    }

    private static Method findInvokeMethod(Class<?> type) {
        for (Method m : type.getMethods()) {
            if (m.getParameterTypes().length == 0 && !m.getDeclaringClass().equals(Object.class)) {
                return m;
            }
        }
        for (Method m : type.getDeclaredMethods()) {
            if (m.getParameterTypes().length == 0) {
                return m;
            }
        }
        return null;
    }
}
