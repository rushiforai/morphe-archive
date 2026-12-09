package io.github.sabopura.violatv.chat;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature B9. Twitch interrupts the stream with a pop-up when you reach a watch streak (a private callout) and with
 * on-screen celebrations (a Power-up's or an alert's). Each arrives at a lambda that wraps it in an event and hands
 * that to a queue. While the switch is on, the queueing call drops each ticked one, so it never shows; every other
 * event the call is given (R8 merged those lambdas with others) is queued as before.
 */
public final class Alerts {
    private static final int FEATURE = Features.CHAT_HIDE_ALERTS;
    /** The kind of private callout that tells a watch streak was reached, by its enum name. */
    static final String WATCH_STREAK = "WATCH_STREAK_REACHED";

    /** Classes of the events queued there that are not a received callout, or not a received celebration. */
    private static final Set<Class<?>> NOT_CALLOUTS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<Class<?>> NOT_CELEBRATIONS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private Alerts() {
    }

    /** Hook (ReplaceCalls of the call that queues a received private callout): a watch streak's is dropped while ticked. */
    public static void callout(Object queue, Object event) {
        boolean drop = false;
        try {
            drop = on() && Settings.checked(Features.CHECK_CHAT_HIDE_ALERTS_WATCH_STREAKS) && watchStreak(event);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!drop) queueCallout(queue, event);
    }

    /** Hook (ReplaceCalls of the call that queues a received celebration): a celebration is dropped while ticked. */
    public static void celebration(Object queue, Object event) {
        boolean drop = false;
        try {
            drop = on() && Settings.checked(Features.CHECK_CHAT_HIDE_ALERTS_CELEBRATIONS) && received(event);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!drop) queueCelebration(queue, event);
    }

    /** Whether [event] is a received callout of a watch streak; another event's class is cast once. */
    static boolean watchStreak(Object event) {
        if (event == null || NOT_CALLOUTS.contains(event.getClass())) return false;
        Object callout;
        try {
            callout = calloutOf(event);
        } catch (ClassCastException notACallout) {
            NOT_CALLOUTS.add(event.getClass());
            return false;
        }
        Object kind = callout == null ? null : calloutKindOf(callout);
        return kind instanceof Enum && WATCH_STREAK.equals(((Enum<?>) kind).name());
    }

    /** Whether [event] is a received celebration; another event's class is cast once. */
    static boolean received(Object event) {
        if (event == null || NOT_CELEBRATIONS.contains(event.getClass())) return false;
        try {
            return celebrationOf(event) != null;
        } catch (ClassCastException notACelebration) {
            NOT_CELEBRATIONS.add(event.getClass());
            return false;
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of a received callout's callout (a cast that fails for other events). */
    static Object calloutOf(Object event) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a private callout's kind. */
    static Object calloutKindOf(Object callout) {
        return null;
    }

    /** A bridge: the patch fills this with the call that queues a received callout. */
    static void queueCallout(Object queue, Object event) {
    }

    /** A bridge: the patch fills this with a read of a received celebration's celebration (a cast that fails for other events). */
    static Object celebrationOf(Object event) {
        return null;
    }

    /** A bridge: the patch fills this with the call that queues a received celebration. */
    static void queueCelebration(Object queue, Object event) {
    }
}
