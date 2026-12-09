package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/**
 * B9: while ticked, the queueing calls drop watch streaks' callouts and on-screen celebrations; every other event
 * (other callouts, what else the merged lambdas queue) is queued, and so is everything while off or failed.
 */
public class AlertsTest {
    /** A private callout's kind, as Twitch's enum names them. */
    enum Kind { WATCH_STREAK_REACHED, RESUB_ANNIVERSARY }

    /** A received private callout, as the bridges see it. */
    static final class Callout {
        final Kind kind;

        Callout(Kind kind) {
            this.kind = kind;
        }
    }

    /** A received celebration, as the bridge sees it. */
    static final class Celebration {
    }

    /** Another event queued by the same call. */
    static final class Other {
    }

    private static final Object QUEUE = "queue";
    private final List<Object> queued = new ArrayList<>();
    private final AtomicInteger casts = new AtomicInteger();

    @Before
    public void on() {
        Switches.reset();
        Switches.set(Features.CHAT_HIDE_ALERTS, true);
    }

    @After
    public void reset() {
        Switches.reset();
    }

    /** Hands [event] to both queueing hooks with the bridges filled, and says what each queued. */
    private List<Object> queue(Object event) {
        queued.clear();
        try (MockedStatic<Alerts> alerts = mockStatic(Alerts.class, CALLS_REAL_METHODS)) {
            alerts.when(() -> Alerts.calloutOf(any())).thenAnswer(call -> {
                casts.incrementAndGet();
                Object taken = call.getArgument(0);
                if (taken instanceof Callout) return taken;
                if (taken instanceof String) throw new IllegalStateException("a newer Twitch");
                throw new ClassCastException("not a callout");
            });
            alerts.when(() -> Alerts.calloutKindOf(any())).thenAnswer(call -> ((Callout) call.getArgument(0)).kind);
            alerts.when(() -> Alerts.celebrationOf(any())).thenAnswer(call -> {
                casts.incrementAndGet();
                Object taken = call.getArgument(0);
                if (taken instanceof Celebration) return "waiting";
                if (taken instanceof String) throw new IllegalStateException("a newer Twitch");
                throw new ClassCastException("not a celebration");
            });
            alerts.when(() -> Alerts.queueCallout(any(), any())).thenAnswer(call -> queued.add("callout " + call.getArgument(1).getClass().getSimpleName()));
            alerts.when(() -> Alerts.queueCelebration(any(), any())).thenAnswer(call -> queued.add("celebration " + call.getArgument(1).getClass().getSimpleName()));
            Alerts.callout(QUEUE, event);
            Alerts.celebration(QUEUE, event);
        }
        return new ArrayList<>(queued);
    }

    @Test
    public void watchStreaksAndCelebrationsAreDroppedOthersQueue() {
        assertEquals(List.of("celebration Callout"), queue(new Callout(Kind.WATCH_STREAK_REACHED)));
        assertEquals(List.of("callout Callout", "celebration Callout"), queue(new Callout(Kind.RESUB_ANNIVERSARY)));
        assertEquals(List.of("callout Celebration"), queue(new Celebration()));
        // Other events go on, and their class is cast once by each.
        casts.set(0);
        assertEquals(List.of("callout Other", "celebration Other"), queue(new Other()));
        assertEquals(List.of("callout Other", "celebration Other"), queue(new Other()));
        assertEquals(2, casts.get());
    }

    @Test
    public void eachGoesOnlyWhileTicked() {
        Switches.tick(Features.CHECK_CHAT_HIDE_ALERTS_WATCH_STREAKS, false);
        assertEquals(List.of("callout Callout", "celebration Callout"), queue(new Callout(Kind.WATCH_STREAK_REACHED)));
        assertEquals(List.of("callout Celebration"), queue(new Celebration()));
        Switches.tick(Features.CHECK_CHAT_HIDE_ALERTS_WATCH_STREAKS, true);
        Switches.tick(Features.CHECK_CHAT_HIDE_ALERTS_CELEBRATIONS, false);
        assertEquals(List.of("callout Celebration", "celebration Celebration"), queue(new Celebration()));
        assertEquals(List.of("celebration Callout"), queue(new Callout(Kind.WATCH_STREAK_REACHED)));
    }

    @Test
    public void offQueuesEverything() {
        Switches.set(Features.CHAT_HIDE_ALERTS, false);
        assertEquals(List.of("callout Callout", "celebration Callout"), queue(new Callout(Kind.WATCH_STREAK_REACHED)));
        assertEquals(List.of("callout Celebration", "celebration Celebration"), queue(new Celebration()));
    }

    @Test
    public void aNullEventIsQueued() {
        queued.clear();
        try (MockedStatic<Alerts> alerts = mockStatic(Alerts.class, CALLS_REAL_METHODS)) {
            alerts.when(() -> Alerts.queueCallout(any(), any())).thenAnswer(call -> queued.add("callout"));
            alerts.when(() -> Alerts.queueCelebration(any(), any())).thenAnswer(call -> queued.add("celebration"));
            Alerts.callout(QUEUE, null);
            Alerts.celebration(QUEUE, null);
        }
        assertEquals(List.of("callout", "celebration"), queued);
    }

    @Test
    public void aFailureQueuesEverythingAndLeavesTheHighlightsWorking() {
        assertEquals(List.of("callout String", "celebration String"), queue("broken"));
        assertTrue(Guard.failed(Features.CHAT_HIDE_ALERTS));
        assertFalse(Guard.failed(Features.CHAT_HIDE_HIGHLIGHTS));
        assertEquals(List.of("callout Callout", "celebration Callout"), queue(new Callout(Kind.WATCH_STREAK_REACHED)));
        assertEquals(List.of("callout Celebration", "celebration Celebration"), queue(new Celebration()));
        // A celebration's failure stops the feature as well.
        Switches.reset();
        Switches.set(Features.CHAT_HIDE_ALERTS, true);
        Switches.tick(Features.CHECK_CHAT_HIDE_ALERTS_WATCH_STREAKS, false);
        assertEquals(List.of("callout String", "celebration String"), queue("broken"));
        assertTrue(Guard.failed(Features.CHAT_HIDE_ALERTS));
        assertNull(Alerts.calloutOf(1));
        assertNull(Alerts.calloutKindOf(1));
        assertNull(Alerts.celebrationOf(1));
        Alerts.queueCallout(1, 1);
        Alerts.queueCelebration(1, 1);
    }
}
