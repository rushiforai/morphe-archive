package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** G8: "Default" becomes the chosen tab while on; any other destination stays. */
public class StartTabTest {
    /** Twitch's destinations, as its enum names them. */
    enum Destination { Default, Browse, Following, NotificationCenter }

    /** A destination enum without the chosen tab, as a changed Twitch might have. */
    enum Changed { Default }

    @Before
    @After
    public void reset() {
        Switches.reset();
        io.github.sabopura.violatv.Fields.write(StartTab.class, "signedOut", false);
    }

    @Test
    public void signedOutHomeOpensAsTwitchOpensIt() {
        // Q8-2: signed out, Home has no Following, and Twitch answered the chosen tab with its sign-up sheet.
        Switches.set(Features.INTERFACE_START_TAB, true);
        Object router = new Object();
        Object manager = new Object();
        boolean[] in = {false};
        try (MockedStatic<StartTab> bridges = mockStatic(StartTab.class, CALLS_REAL_METHODS)) {
            bridges.when(() -> StartTab.managerOf(router)).thenReturn(manager);
            bridges.when(() -> StartTab.signedIn(manager)).thenAnswer(call -> in[0]);
            bridges.when(() -> StartTab.recordAt(router, Destination.Default)).thenAnswer(call -> null);
            StartTab.record(router, Destination.Default);
            assertEquals(0, StartTab.ordinal(Destination.Default));
            in[0] = true;
            StartTab.record(router, Destination.Default);
            assertEquals(2, StartTab.ordinal(Destination.Default));
            bridges.verify(() -> StartTab.recordAt(router, Destination.Default), times(2));
            // Twitch's record is made once, its error goes to Twitch, and ViolaTV's failure doesn't skip it.
            IllegalStateException twitchs = new IllegalStateException("Twitch's");
            bridges.when(() -> StartTab.recordAt(router, Destination.Browse)).thenThrow(twitchs);
            try {
                StartTab.record(router, Destination.Browse);
                fail();
            } catch (IllegalStateException thrown) {
                assertSame(twitchs, thrown);
            }
            assertFalse(Guard.failed(Features.INTERFACE_START_TAB));
            bridges.when(() -> StartTab.managerOf(router)).thenThrow(new ClassCastException("changed"));
            StartTab.record(router, Destination.Default);
            bridges.verify(() -> StartTab.recordAt(router, Destination.Default), times(3));
        }
        assertTrue(Guard.failed(Features.INTERFACE_START_TAB));
    }

    @Test
    public void theAppOpensOnTheChosenTab() {
        assertEquals(0, StartTab.ordinal(Destination.Default));
        Switches.set(Features.INTERFACE_START_TAB, true);
        assertEquals(2, StartTab.ordinal(Destination.Default));
        assertEquals(3, StartTab.ordinal(Destination.NotificationCenter));
        assertEquals("Browse", StartTab.tabName("browse"));
        assertEquals(null, StartTab.tabName("home"));
    }

    @Test
    public void aFailureKeepsTwitchsDestination() {
        Switches.set(Features.INTERFACE_START_TAB, true);
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.INTERFACE_START_TAB)).thenReturn(true);
            settings.when(() -> Settings.choice(Features.CHOICE_INTERFACE_START_TAB_TAB)).thenReturn("browse");
            settings.when(() -> Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            // An enum without the chosen tab: Enum.valueOf throws.
            assertEquals(0, StartTab.ordinal(Changed.Default));
        }
        assertTrue(Guard.failed(Features.INTERFACE_START_TAB));
    }
}
