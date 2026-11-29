package io.github.sabopura.violatv.rewards;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** F3: the Drops banner's countdown is never started while on; other banners' countdowns are. */
public class DropsBannerTest {
    /** A countdown as the bridges see it: its whole length and time left. */
    static final class Countdown {
        final long duration;
        final long left;

        Countdown(long duration, long left) {
            this.duration = duration;
            this.left = left;
        }
    }

    private final List<Object> started = new ArrayList<>();

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    private void show(Object countdown) {
        try (MockedStatic<DropsBanner> banner = mockStatic(DropsBanner.class, CALLS_REAL_METHODS)) {
            banner.when(() -> DropsBanner.countdown(any(), any())).thenAnswer(call -> started.add(call.getArgument(1)));
            banner.when(() -> DropsBanner.durationOf(any())).thenAnswer(call -> {
                if ("broken".equals(call.getArgument(0))) throw new IllegalStateException("a newer Twitch");
                return ((Countdown) call.getArgument(0)).duration;
            });
            banner.when(() -> DropsBanner.remainingOf(any())).thenAnswer(call -> {
                Object asked = call.getArgument(0);
                return asked instanceof Countdown ? ((Countdown) asked).left : 0L;
            });
            DropsBanner.start("view", countdown);
        }
    }

    @Test
    public void theDropsBannerKeepsWithoutACountdownWhileOn() {
        assertEquals(30_000, DropsBanner.remaining(30_000, 0));
        Switches.set(Features.REWARDS_DROPS_BANNER, true);
        long left = DropsBanner.remaining(30_000, 0);
        assertTrue(left > DropsBanner.MINUTE);
        show(new Countdown(DropsBanner.MINUTE, left));
        Countdown other = new Countdown(10_000, 4_000);
        show(other);
        show(null);
        assertEquals(java.util.Arrays.asList(null, other, null), started);
    }

    @Test
    public void aFailureStartsTwitchsCountdown() {
        Switches.set(Features.REWARDS_DROPS_BANNER, true);
        show("broken");
        assertEquals(java.util.Collections.singletonList("broken"), started);
        assertTrue(Guard.failed(Features.REWARDS_DROPS_BANNER));
        assertEquals(30_000, DropsBanner.remaining(30_000, 0));
        Switches.reset();
        try (MockedStatic<io.github.sabopura.violatv.core.Settings> settings = mockStatic(io.github.sabopura.violatv.core.Settings.class)) {
            settings.when(() -> io.github.sabopura.violatv.core.Settings.enabled(Features.REWARDS_DROPS_BANNER)).thenThrow(new IllegalStateException("not loaded"));
            settings.when(() -> io.github.sabopura.violatv.core.Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            assertEquals(5, DropsBanner.remaining(5, 0));
        }
        DropsBanner.countdown("view", null);
        assertEquals(0, DropsBanner.durationOf("c"));
        assertEquals(0, DropsBanner.remainingOf("c"));
    }
}
