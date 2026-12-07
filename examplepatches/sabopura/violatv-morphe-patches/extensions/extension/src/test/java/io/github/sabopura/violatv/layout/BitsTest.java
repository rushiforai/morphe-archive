package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/**
 * G5 and its part above the chat: while Hide Bits is on, the chat header's buttons are told Bits are off, so Get Bits
 * leaves the header (Q2, 2026-11-30: Get Bits showed above the chat with the switch on).
 */
public class BitsTest {
    /** The header buttons' eligibility, as the bridges see it. */
    static final class Eligibility {
        final Object follow;
        final Object subscription;
        final Object promotion;
        final boolean bits;
        final boolean upgrade;

        Eligibility(Object follow, Object subscription, Object promotion, boolean bits, boolean upgrade) {
            this.follow = follow;
            this.subscription = subscription;
            this.promotion = promotion;
            this.bits = bits;
            this.upgrade = upgrade;
        }
    }

    private final AtomicInteger casts = new AtomicInteger();

    @Before
    public void on() {
        Switches.reset();
        Switches.set(Features.INTERFACE_HIDE_BITS, true);
    }

    @After
    public void reset() {
        Switches.reset();
    }

    private <T> T bridged(Callable<T> work) throws Exception {
        try (MockedStatic<Bits> bits = mockStatic(Bits.class, CALLS_REAL_METHODS)) {
            bits.when(() -> Bits.bitsOf(any())).thenAnswer(call -> {
                casts.incrementAndGet();
                Object made = call.getArgument(0);
                if (!(made instanceof Eligibility)) throw new ClassCastException("not the eligibility");
                return ((Eligibility) made).bits;
            });
            bits.when(() -> Bits.followOf(any())).thenAnswer(call -> ((Eligibility) call.getArgument(0)).follow);
            bits.when(() -> Bits.subscriptionOf(any())).thenAnswer(call -> ((Eligibility) call.getArgument(0)).subscription);
            bits.when(() -> Bits.promotionOf(any())).thenAnswer(call -> ((Eligibility) call.getArgument(0)).promotion);
            bits.when(() -> Bits.upgradeOf(any())).thenAnswer(call -> ((Eligibility) call.getArgument(0)).upgrade);
            bits.when(() -> Bits.eligibility(any(), any(), any(), anyBoolean(), anyBoolean())).thenAnswer(call -> {
                if ("broken".equals(call.getArgument(0))) throw new IllegalStateException("a newer Twitch");
                return new Eligibility(call.getArgument(0), call.getArgument(1), call.getArgument(2), call.getArgument(3), call.getArgument(4));
            });
            return work.call();
        }
    }

    @Test
    public void getBitsLeavesTheHeaderWhileOn() throws Exception {
        Eligibility twitchs = new Eligibility("follow", "subscription", "promotion", true, true);
        Eligibility ours = (Eligibility) bridged(() -> Bits.header(twitchs));
        assertNotSame(twitchs, ours);
        assertFalse(ours.bits);
        assertEquals("follow", ours.follow);
        assertEquals("subscription", ours.subscription);
        assertEquals("promotion", ours.promotion);
        assertTrue(ours.upgrade);
        // Already without Bits: left as it is.
        Eligibility without = new Eligibility("follow", "subscription", null, false, false);
        assertSame(without, bridged(() -> Bits.header(without)));
        // Other things the lambda makes pass, and their class is cast once.
        assertSame("other", bridged(() -> Bits.header("other")));
        assertSame("another", bridged(() -> Bits.header("another")));
        assertEquals(3, casts.get());
        assertNull(bridged(() -> Bits.header(null)));
        // Off: Twitch's own.
        Switches.set(Features.INTERFACE_HIDE_BITS, false);
        assertSame(twitchs, bridged(() -> Bits.header(twitchs)));
    }

    @Test
    public void aFailureAboveTheChatStopsOnlyThatPart() throws Exception {
        Eligibility broken = new Eligibility("broken", "subscription", "promotion", true, false);
        assertSame(broken, bridged(() -> Bits.header(broken)));
        assertTrue(Guard.failed(Features.INTERFACE_HIDE_BITS_HEADER));
        assertFalse(Guard.failed(Features.INTERFACE_HIDE_BITS));
        assertTrue(Bits.on());
        Eligibility twitchs = new Eligibility("follow", "subscription", "promotion", true, false);
        assertSame(twitchs, bridged(() -> Bits.header(twitchs)));
        // Hide Bits failing stops it too.
        Switches.reset();
        Switches.set(Features.INTERFACE_HIDE_BITS, true);
        Guard.failed(Features.INTERFACE_HIDE_BITS, new IllegalStateException("a newer Twitch"));
        assertSame(twitchs, bridged(() -> Bits.header(twitchs)));
        // The bridges' own bodies, which the patch fills.
        assertFalse(Bits.bitsOf(1));
        assertFalse(Bits.upgradeOf(1));
        assertNull(Bits.followOf(1));
        assertNull(Bits.subscriptionOf(1));
        assertNull(Bits.promotionOf(1));
        assertNull(Bits.eligibility(1, 1, 1, true, true));
    }
}
