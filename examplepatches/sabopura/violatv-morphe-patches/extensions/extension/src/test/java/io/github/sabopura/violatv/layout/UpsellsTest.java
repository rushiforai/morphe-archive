package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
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

/** G2: no gifting and no subscribing unless subscribed, no Turbo offer at start or after signing up, no label on the Turbo row. */
public class UpsellsTest {
    /** A subscription status: [enabled] subscribing, [gifting], [subscribed]. */
    private static final class Status {
        final boolean enabled, gifting, subscribed;

        Status(boolean enabled, boolean gifting, boolean subscribed) {
            this.enabled = enabled;
            this.gifting = gifting;
            this.subscribed = subscribed;
        }
    }

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** What the buttons are told for [status]: subscribing, then gifting. */
    private static String told(Status status) {
        try (MockedStatic<Upsells> upsells = mockStatic(Upsells.class, CALLS_REAL_METHODS)) {
            upsells.when(() -> Upsells.subscribable(any())).thenAnswer(call -> ((Status) call.getArgument(0)).enabled);
            upsells.when(() -> Upsells.giftable(any())).thenAnswer(call -> ((Status) call.getArgument(0)).gifting);
            upsells.when(() -> Upsells.subscribed(any())).thenAnswer(call -> ((Status) call.getArgument(0)).subscribed);
            return Upsells.subscribe(status) + " " + Upsells.gift(status);
        }
    }

    @Test
    public void onOnlyYourSubscriptionShows() {
        assertEquals("false false", told(new Status(true, true, false)));
        assertEquals("true false", told(new Status(true, true, true)));
        assertEquals("false false", told(new Status(false, false, true)));
    }

    @Test
    public void offTheStatusDecides() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.INTERFACE_UPSELLS] = false;
        switches(values);
        assertEquals("true true", told(new Status(true, true, false)));
    }

    @Test
    public void aFailureLetsTheStatusDecide() throws ReflectiveOperationException {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.INTERFACE_UPSELLS));
        assertEquals("true true", told(new Status(true, true, false)));
        assertTrue(Guard.failed(Features.INTERFACE_UPSELLS));
    }

    private static final Object TURBO_OFFER = new Object();
    private static final Object CHANNEL = new Object();

    /** The routes the navigator opens when the landing screen hands it [routes]. */
    private static List<Object> opened(Object... routes) {
        List<Object> out = new ArrayList<>();
        try (MockedStatic<Upsells> upsells = mockStatic(Upsells.class, CALLS_REAL_METHODS)) {
            upsells.when(Upsells::turboStart).thenReturn(TURBO_OFFER);
            upsells.when(() -> Upsells.navigate(any(), any(), any())).thenAnswer(call -> out.add(call.getArgument(2)));
            for (Object route : routes) Upsells.open(new Object(), new Object(), route);
        }
        return out;
    }

    /** Whether Settings' Turbo row is drawn with its label, for each of [offers]. */
    private static List<Boolean> labels(boolean... offers) {
        List<Boolean> out = new ArrayList<>();
        try (MockedStatic<Upsells> upsells = mockStatic(Upsells.class, CALLS_REAL_METHODS)) {
            upsells.when(() -> Upsells.drawTurboRow(anyBoolean(), any(), any(), any(), any(), anyInt()))
                    .thenAnswer(call -> out.add(call.getArgument(0)));
            for (boolean offer : offers) Upsells.turboRow(offer, null, null, null, null, 0);
        }
        return out;
    }

    @Test
    public void onTheTurboOfferAndItsLabelAreLeftOut() {
        assertEquals(Arrays.asList(CHANNEL, null), opened(TURBO_OFFER, CHANNEL, null));
        assertEquals(Arrays.asList(false, false), labels(true, false));
    }

    @Test
    public void offOrAfterAFailureTheTurboOfferAndItsLabelShow() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.INTERFACE_UPSELLS] = false;
        switches(values);
        assertEquals(Arrays.asList(TURBO_OFFER, CHANNEL), opened(TURBO_OFFER, CHANNEL));
        assertEquals(Arrays.asList(true, false), labels(true, false));
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.INTERFACE_UPSELLS));
        assertEquals(Arrays.asList(TURBO_OFFER), opened(TURBO_OFFER));
        assertTrue(Guard.failed(Features.INTERFACE_UPSELLS));
        assertEquals(Arrays.asList(true), labels(true));
    }

    /** The offers the Turbo router is handed right after signing up, for each of [screens]. */
    private static List<Object> offered(Object... screens) {
        List<Object> out = new ArrayList<>();
        try (MockedStatic<Upsells> upsells = mockStatic(Upsells.class, CALLS_REAL_METHODS)) {
            upsells.when(() -> Upsells.offerTurbo(any(), any(), any(), any(), any(), any())).thenAnswer(call -> out.add(call.getArgument(2)));
            for (Object screen : screens) Upsells.signup(new Object(), new Object(), screen, null, null, null);
        }
        return out;
    }

    /** Q2b, 2026-12-01: right after signing up, Twitch offered Turbo with the switch on. */
    @Test
    public void theTurboOfferAfterSigningUpOpensOnlyWhileOff() throws ReflectiveOperationException {
        assertEquals(List.of(), offered("signup"));
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.INTERFACE_UPSELLS] = false;
        switches(values);
        assertEquals(List.of("signup"), offered("signup"));
        // The part fails alone, or the switches can't be read: the offer opens.
        switches(Features.DEFAULT_ON.clone());
        Guard.failed(Features.INTERFACE_UPSELLS_SIGNUP, new IllegalStateException("a newer Twitch"));
        assertEquals(List.of("signup"), offered("signup"));
        reset();
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.INTERFACE_UPSELLS));
        assertEquals(List.of("signup"), offered("signup"));
        assertTrue(Guard.failed(Features.INTERFACE_UPSELLS_SIGNUP));
    }

    @Test
    public void reactNativesTurboButtonIsToldNoOfferIsOpenToYouWhileOn() throws ReflectiveOperationException {
        byte[] turbo = ("{\"data\":{\"subscriptionProduct\":{\"offers\":[{\"eligibility\":{\"isEligible\":true}}]}},"
                + "\"extensions\":{\"operationName\":\"TurboUpsellButton\"}}").getBytes(StandardCharsets.UTF_8);
        assertTrue(new String(Upsells.response(turbo), StandardCharsets.UTF_8).contains("\"isEligible\":false"));
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.INTERFACE_UPSELLS] = false;
        switches(values);
        assertSame(turbo, Upsells.response(turbo));
        switches(Features.DEFAULT_ON.clone());
        byte[] broken = "{\"TurboUpsellButton\":".getBytes(StandardCharsets.UTF_8);
        assertSame(broken, Upsells.response(broken));
        assertTrue(Guard.failed(Features.INTERFACE_UPSELLS));
    }
}
