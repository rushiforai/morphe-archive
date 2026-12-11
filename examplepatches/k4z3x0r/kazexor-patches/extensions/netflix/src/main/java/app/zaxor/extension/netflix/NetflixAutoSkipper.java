/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixAutoSkipper.java
// Java / Android API 26+ / Clean-room KazeXor CTA segment classifier & cached-reflection auto-skipper

package app.zaxor.extension.netflix;

import app.zaxor.aurora.AuroraReflectCache;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room auto-skip coordinator for Netflix's Compose player CTAs.
 *
 * Uses per-class cached reflection descriptors, explicit {@link SegmentKind} classification,
 * independent per-segment cooldown windows, and injectable clock/dispatch hooks for deterministic
 * unit testing without reflection churn on every recomposition frame.
 */
@SuppressWarnings("unused")
public final class NetflixAutoSkipper {

    public enum SegmentKind {
        INTRO(1000L),
        RECAP(1000L),
        CUSTOM(1000L),
        NEXT_EPISODE(2500L);

        final long cooldownMs;

        SegmentKind(long cooldownMs) {
            this.cooldownMs = cooldownMs;
        }
    }

    interface Clock {
        long nowMs();
    }

    interface Dispatcher {
        void dispatch(Runnable action);
    }

    private static final class BindingConfig {
        final String introClassName;
        final String recapClassName;
        final String stateFieldName;

        BindingConfig(String introClassName, String recapClassName, String stateFieldName) {
            this.introClassName = introClassName != null ? introClassName : "";
            this.recapClassName = recapClassName != null ? recapClassName : "";
            this.stateFieldName = stateFieldName != null ? stateFieldName : "";
        }
    }

    private static final class CachedLambdaHandle {
        final Field stateField; // nullable when lambda does not carry a state field
        final Method invokeMethod;

        CachedLambdaHandle(Field stateField, Method invokeMethod) {
            this.stateField = stateField;
            this.invokeMethod = invokeMethod;
        }
    }

    private static final ConcurrentHashMap<Class<?>, CachedLambdaHandle> HANDLE_CACHE = new ConcurrentHashMap<>();
    private static final Object COOLDOWN_LOCK = new Object();
    private static final EnumMap<SegmentKind, Long> LAST_FIRED_MS = new EnumMap<>(SegmentKind.class);

    private static volatile Handler mainHandler;
    private static volatile BindingConfig config = new BindingConfig("", "", "");
    private static volatile Object lastSkippedToken;

    private static final Clock SYSTEM_CLOCK = System::currentTimeMillis;
    private static final Dispatcher MAIN_LOOPER_DISPATCHER = action -> {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        h.post(action);
    };

    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile Dispatcher dispatcher = MAIN_LOOPER_DISPATCHER;

    private NetflixAutoSkipper() {
    }

    public static void configure(String introCls, String recapCls, String stateFld) {
        BindingConfig prev = config;
        BindingConfig next = new BindingConfig(
                introCls != null ? introCls : prev.introClassName,
                recapCls != null ? recapCls : prev.recapClassName,
                stateFld != null ? stateFld : prev.stateFieldName
        );
        config = next;
        if (!prev.stateFieldName.equals(next.stateFieldName)) {
            HANDLE_CACHE.clear();
        }
    }

    public static String introClass() {
        return config.introClassName;
    }

    public static String recapClass() {
        return config.recapClassName;
    }

    public static String stateField() {
        return config.stateFieldName;
    }

    public static SegmentKind classifySkipState(Object stateToken) {
        if (stateToken == null) return null;
        String className = stateToken.getClass().getName();
        BindingConfig cfg = config;
        if (!cfg.introClassName.isEmpty() && cfg.introClassName.equals(className)) {
            return SegmentKind.INTRO;
        }
        if (!cfg.recapClassName.isEmpty() && cfg.recapClassName.equals(className)) {
            return SegmentKind.RECAP;
        }
        return SegmentKind.CUSTOM;
    }

    public static boolean isSegmentAllowed(SegmentKind kind) {
        if (kind == null || !NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP)) {
            return false;
        }
        switch (kind) {
            case INTRO:
                return NetflixSettings.isSkipIntros();
            case RECAP:
                return NetflixSettings.isSkipRecaps();
            case CUSTOM:
                return NetflixSettings.isSkipCustom();
            case NEXT_EPISODE:
                if (!NetflixSettings.isAutoNextEpisode()) return false;
                if (NetflixSettings.isActive(NetflixPatchFeature.DISABLE_AUTOPLAY)
                        && NetflixSettings.isDisableNextEpisode()) {
                    return false;
                }
                return !NetflixSettings.isActive(NetflixPatchFeature.DISABLE_POST_PLAY_SHRINK);
            default:
                return false;
        }
    }

    /**
     * Entrypoint called after Netflix's Compose Skip CTA callback object is constructed.
     */
    public static void onSkipCta(final Object onClick) {
        if (onClick == null || !NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP)) {
            return;
        }
        BindingConfig cfg = config;
        if (cfg.stateFieldName.isEmpty()) {
            return;
        }
        try {
            CachedLambdaHandle handle = resolveHandle(onClick.getClass(), cfg.stateFieldName);
            if (handle == null || handle.stateField == null || handle.invokeMethod == null) {
                return;
            }
            Object stateToken = handle.stateField.get(onClick);
            SegmentKind kind = classifySkipState(stateToken);
            if (!isSegmentAllowed(kind)) {
                return;
            }
            if (!tryAcquireCooldown(kind, stateToken)) {
                return;
            }
            NetflixLogger.info("AutoSkip triggering segment=" + kind.name());
            NetflixSettings.incrementAutoSkips();
            scheduleInvocation(handle.invokeMethod, onClick, kind.name());
        } catch (Throwable t) {
            NetflixLogger.error("AutoSkip onSkipCta failed", t);
        }
    }

    /**
     * Entrypoint called when Netflix's Compose Post-Play Next Episode CTA is composed.
     */
    public static void onNextEpisodeCta(final Object onClick) {
        if (NetflixRuntime.consumeEndOfEpisodeSleepTimer()) {
            return;
        }
        if (onClick == null || !isSegmentAllowed(SegmentKind.NEXT_EPISODE)) {
            return;
        }
        try {
            CachedLambdaHandle handle = resolveHandle(onClick.getClass(), null);
            if (handle == null || handle.invokeMethod == null) {
                return;
            }
            if (!tryAcquireCooldown(SegmentKind.NEXT_EPISODE, onClick)) {
                return;
            }
            NetflixLogger.info("AutoSkip triggering NEXT_EPISODE");
            scheduleInvocation(handle.invokeMethod, onClick, SegmentKind.NEXT_EPISODE.name());
        } catch (Throwable t) {
            NetflixLogger.error("AutoSkip onNextEpisodeCta failed", t);
        }
    }

    private static boolean tryAcquireCooldown(SegmentKind kind, Object token) {
        long now = clock.nowMs();
        synchronized (COOLDOWN_LOCK) {
            Long prev = LAST_FIRED_MS.get(kind);
            if (prev != null && (now - prev) < kind.cooldownMs) {
                if (kind == SegmentKind.NEXT_EPISODE || token == lastSkippedToken) {
                    return false;
                }
            }
            LAST_FIRED_MS.put(kind, now);
            if (kind != SegmentKind.NEXT_EPISODE) {
                lastSkippedToken = token;
            }
            return true;
        }
    }

    private static void scheduleInvocation(final Method method, final Object target, final String label) {
        dispatcher.dispatch(new Runnable() {
            @Override
            public void run() {
                try {
                    method.invoke(target);
                } catch (Throwable t) {
                    NetflixLogger.error("AutoSkip invoke failed (" + label + ")", t);
                }
            }
        });
    }

    private static CachedLambdaHandle resolveHandle(Class<?> lambdaClass, String stateFieldName) {
        CachedLambdaHandle cached = HANDLE_CACHE.get(lambdaClass);
        if (cached != null && (stateFieldName == null || cached.stateField != null)) {
            return cached;
        }
        Field field = null;
        if (stateFieldName != null && !stateFieldName.isEmpty()) {
            field = AuroraReflectCache.findField(lambdaClass, stateFieldName);
        }
        Method invoker = locateZeroArgInvoker(lambdaClass);
        if (invoker != null) {
            invoker.setAccessible(true);
        }
        CachedLambdaHandle built = new CachedLambdaHandle(field, invoker);
        HANDLE_CACHE.put(lambdaClass, built);
        return built;
    }

    private static Method locateZeroArgInvoker(Class<?> type) {
        // Prefer Kotlin Function0.invoke() when present, then any public/declared zero-arg non-Object method.
        try {
            return type.getMethod("invoke");
        } catch (NoSuchMethodException ignored) {
        }
        for (Method m : type.getMethods()) {
            if (m.getParameterTypes().length == 0
                    && !m.getDeclaringClass().equals(Object.class)
                    && !m.isSynthetic()) {
                return m;
            }
        }
        for (Method m : type.getDeclaredMethods()) {
            if (m.getParameterTypes().length == 0 && !m.isSynthetic()) {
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

    static void setTestHooks(Clock testClock, Dispatcher testDispatcher) {
        clock = testClock != null ? testClock : SYSTEM_CLOCK;
        dispatcher = testDispatcher != null ? testDispatcher : MAIN_LOOPER_DISPATCHER;
    }

    static void resetForTest() {
        config = new BindingConfig("", "", "");
        HANDLE_CACHE.clear();
        synchronized (COOLDOWN_LOCK) {
            LAST_FIRED_MS.clear();
            lastSkippedToken = null;
        }
        clock = SYSTEM_CLOCK;
        dispatcher = MAIN_LOOPER_DISPATCHER;
    }
}
