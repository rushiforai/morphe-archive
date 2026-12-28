/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.netflix;

import android.os.Handler;
import android.os.Looper;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.EnumMap;

/** Presses Netflix's skip and next-episode buttons when the player composes them. */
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

    private static final Clock SYSTEM_CLOCK = System::currentTimeMillis;
    private static final Dispatcher MAIN_LOOPER = action -> new Handler(Looper.getMainLooper()).post(action);
    private static final EnumMap<SegmentKind, Long> PRESSED_AT = new EnumMap<>(SegmentKind.class);

    private static volatile String introState = "";
    private static volatile String recapState = "";
    private static volatile Clock clock = SYSTEM_CLOCK;
    private static volatile Dispatcher dispatcher = MAIN_LOOPER;

    private NetflixAutoSkipper() {
    }

    /** Class names of the intro and recap states, resolved at patch time. */
    public static void configure(String intro, String recap) {
        introState = intro;
        recapState = recap;
    }

    public static SegmentKind classifySkipState(Object state) {
        if (state == null) return null;
        String name = state.getClass().getName();
        if (name.equals(introState)) return SegmentKind.INTRO;
        if (name.equals(recapState)) return SegmentKind.RECAP;
        return SegmentKind.CUSTOM;
    }

    public static boolean isSegmentAllowed(SegmentKind kind) {
        if (kind == null || !NetflixSettings.isActive(NetflixPatchFeature.AUTO_SKIP)) return false;
        switch (kind) {
            case INTRO:
                return NetflixSettings.isSkipIntros();
            case RECAP:
                return NetflixSettings.isSkipRecaps();
            case CUSTOM:
                return NetflixSettings.isSkipCustom();
            default:
                return NetflixSettings.isAutoNextEpisode()
                        && !(NetflixSettings.isActive(NetflixPatchFeature.DISABLE_AUTOPLAY)
                                && NetflixSettings.isDisableNextEpisode())
                        && !NetflixSettings.isActive(NetflixPatchFeature.DISABLE_POST_PLAY_SHRINK);
        }
    }

    public static void onSkipCta(Object onClick, Object state) {
        SegmentKind kind = classifySkipState(state);
        if (press(onClick, kind)) NetflixSettings.incrementAutoSkips();
    }

    public static void onNextEpisodeCta(Object onClick) {
        if (NetflixRuntime.consumeEndOfEpisodeSleepTimer()) return;
        press(onClick, SegmentKind.NEXT_EPISODE);
    }

    /** The button recomposes many times while visible, hence the cooldown. */
    private static boolean press(Object onClick, SegmentKind kind) {
        if (onClick == null || !isSegmentAllowed(kind)) return false;
        try {
            Method invoke = clickMethod(onClick.getClass());
            invoke.setAccessible(true);
            synchronized (PRESSED_AT) {
                long now = clock.nowMs();
                Long last = PRESSED_AT.get(kind);
                if (last != null && now - last < kind.cooldownMs) return false;
                PRESSED_AT.put(kind, now);
            }
            NetflixLogger.info("AutoSkip pressing " + kind.name());
            dispatcher.dispatch(() -> {
                try {
                    invoke.invoke(onClick);
                } catch (Throwable t) {
                    NetflixLogger.error("AutoSkip press failed (" + kind.name() + ")", t);
                }
            });
            return true;
        } catch (Throwable t) {
            NetflixLogger.error("AutoSkip " + kind.name() + " failed", t);
            return false;
        }
    }

    /**
     * The click is a Kotlin Function0 whose method name R8 changes per build, so find it by
     * shape: the only no-argument, Object-returning method its interfaces declare.
     */
    private static Method clickMethod(Class<?> type) throws NoSuchMethodException {
        for (Class<?> owner = type; owner != null; owner = owner.getSuperclass()) {
            for (Class<?> contract : owner.getInterfaces()) {
                for (Method method : contract.getMethods()) {
                    if (method.getParameterTypes().length == 0
                            && method.getReturnType() == Object.class
                            && Modifier.isAbstract(method.getModifiers())) {
                        return method;
                    }
                }
            }
        }
        throw new NoSuchMethodException("no click method on " + type.getName());
    }

    static void setTestHooks(Clock testClock, Dispatcher testDispatcher) {
        clock = testClock != null ? testClock : SYSTEM_CLOCK;
        dispatcher = testDispatcher != null ? testDispatcher : MAIN_LOOPER;
    }

    static void resetForTest() {
        introState = "";
        recapState = "";
        synchronized (PRESSED_AT) {
            PRESSED_AT.clear();
        }
        setTestHooks(null, null);
    }
}
