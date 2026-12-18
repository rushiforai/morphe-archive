package io.github.xxlc.extension.grok;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * Holds the latest Imagine usage state and its event callback so the library header can draw
 * Grok's usage chip without owning that state.
 */
public final class QuotaChip {
    private static volatile Object state;
    private static volatile Object events;
    private static Object noOpEvents;

    private QuotaChip() {
    }

    /** Called with every usage state Grok builds (feed and media viewer), whichever mode is shown. */
    public static void captureState(Object usageState) {
        if (usageState != null) {
            state = usageState;
        }
    }

    /** Called where Grok draws the chip, with the callback that handles taps on it. */
    public static void capture(Object usageState, Object eventCallback) {
        captureState(usageState);
        if (eventCallback != null) {
            events = eventCallback;
        }
    }

    /** Usage state, or null before any usage state was built. */
    public static Object state() {
        return state;
    }

    /** The captured event callback, or a no-op one when no chip was drawn yet. */
    public static synchronized Object events() {
        Object captured = events;
        if (captured != null) {
            return captured;
        }
        if (noOpEvents == null) {
            try {
                Class<?> function = Class.forName("kotlin.jvm.functions.Function1");
                Object unit = unit();
                // Compose compares callbacks with equals/hashCode, so these must not return null.
                InvocationHandler handler = (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "equals":
                            return proxy == args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "toString":
                            return "QuotaChip.NoOpEvents";
                        default:
                            return unit;
                    }
                };
                noOpEvents = Proxy.newProxyInstance(function.getClassLoader(), new Class<?>[] {function}, handler);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return noOpEvents;
    }

    // kotlin.Unit is obfuscated in the app, so find its singleton by type.
    private static Object unit() {
        try {
            Class<?> unit = Class.forName("kotlin.Unit");
            for (Field field : unit.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == unit) {
                    field.setAccessible(true);
                    return field.get(null);
                }
            }
        } catch (Throwable ignored) {
            // Fall back to null; callers of the chip callback ignore the result.
        }
        return null;
    }
}
