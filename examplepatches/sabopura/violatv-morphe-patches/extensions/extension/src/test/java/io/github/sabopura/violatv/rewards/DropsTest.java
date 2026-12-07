package io.github.sabopura.violatv.rewards;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** A claimable Drop is claimed once, as a tap on its Claim button; every state still reaches the notice. */
public class DropsTest {
    /** The notice's claimable state, holding a Drop of [id]. */
    private static final class Claimable {
        final String id;

        Claimable(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "claimable " + id;
        }
    }

    private final List<String> log = new ArrayList<>();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
        io.github.sabopura.violatv.core.RetryTest.forget(Drops.CLAIMED);
        io.github.sabopura.violatv.core.Retry.clock = () -> now[0];
    }

    private static final long[] now = {1_000};

    @Test
    public void aDropStillClaimableAfterAWaitIsClaimedAgain() {
        states(new Claimable("d1"));
        now[0] += io.github.sabopura.violatv.core.Retry.FIRST_MILLIS;
        states(new Claimable("d1"));
        assertEquals(Arrays.asList("state claimable d1", "handler0 tap d1", "state claimable d1", "handler0 tap d1"), log);
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** Hands the notice [states], with the bridges recording what reaches the presenter. */
    private void states(Object... states) {
        try (MockedStatic<Drops> drops = mockStatic(Drops.class, CALLS_REAL_METHODS)) {
            drops.when(() -> Drops.push(any(), any())).thenAnswer(call -> log.add("state " + call.getArgument(1)));
            drops.when(() -> Drops.claimOf(any())).thenAnswer(call -> {
                Object state = call.getArgument(0);
                if (!(state instanceof Claimable)) throw new ClassCastException("not claimable");
                return ((Claimable) state).id == null ? null : state;
            });
            drops.when(() -> Drops.instanceId(any())).thenAnswer(call -> ((Claimable) call.getArgument(0)).id);
            drops.when(Drops::tapCase).thenReturn(0);
            drops.when(() -> Drops.handler(any(), anyInt())).thenAnswer(call -> "handler" + call.getArgument(1));
            drops.when(() -> Drops.tap(any())).thenAnswer(call -> "tap " + ((Claimable) call.getArgument(0)).id);
            drops.when(() -> Drops.handle(any(), any())).thenAnswer(call -> log.add(call.getArgument(0) + " " + call.getArgument(1)));
            for (Object state : states) Drops.state("presenter", state);
        }
    }

    @Test
    public void aClaimableDropIsClaimedOnceAsATap() {
        states("info", new Claimable("d1"), new Claimable("d1"), new Claimable(null), new Claimable("d2"));
        assertEquals(Arrays.asList("state info", "state claimable d1", "handler0 tap d1", "state claimable d1",
                "state claimable null", "state claimable d2", "handler0 tap d2"), log);
    }

    @Test
    public void offOrAfterAFailureNothingIsClaimedAndEveryStateGoesThrough() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.REWARDS_DROPS] = false;
        switches(values);
        states(new Claimable("off1"));
        assertEquals(1, log.size());
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.REWARDS_DROPS));
        states(new Claimable("off2"));
        assertEquals(2, log.size());
        assertTrue(Guard.failed(Features.REWARDS_DROPS));
    }

    @Test
    public void aStateThatFailsToReachTheNoticeIsHandedOverOnceAndItsErrorGoesOnToTwitch() {
        List<String> tries = new ArrayList<>();
        IllegalStateException busy = new IllegalStateException("busy");
        try (MockedStatic<Drops> drops = mockStatic(Drops.class, CALLS_REAL_METHODS)) {
            drops.when(() -> Drops.push(any(), any())).thenAnswer(call -> {
                tries.add("push");
                throw busy;
            });
            Drops.state("presenter", "info");
            org.junit.Assert.fail("Twitch's own error is Twitch's");
        } catch (IllegalStateException thrown) {
            org.junit.Assert.assertSame(busy, thrown);
        }
        assertEquals(Arrays.asList("push"), tries);
        org.junit.Assert.assertFalse(Guard.failed(Features.REWARDS_DROPS));
    }
}
