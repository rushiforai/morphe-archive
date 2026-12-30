/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import kotlin.jvm.functions.Function0;

public final class NavBarReplacementTest {
    @Before
    public void setUp() {
        NavBarReplacement.resetForTesting();
        NavBarConfig.shared().reset();
    }

    @After
    public void tearDown() {
        NavBarReplacement.resetForTesting();
        NavBarConfig.shared().reset();
    }

    @Test
    public void coldStartDispatchesRegisteredEventBeforeDrawerEverOpens() {
        Object landingComponent = new Object();
        Object bookmarksEvent = new Object();
        AtomicReference<Object> dispatchedComponent = new AtomicReference<>();
        AtomicReference<Object> dispatchedEvent = new AtomicReference<>();

        NavBarReplacement.captureLandingComponent(landingComponent);
        NavBarReplacement.registerDestinationEvent("BOOKMARKS", bookmarksEvent);
        NavBarReplacement.setTestLandingEventDispatcher((component, event) -> {
            dispatchedComponent.set(component);
            dispatchedEvent.set(event);
        });
        NavBarConfig.shared().setReplacement("GROK", "BOOKMARKS");

        assertTrue(NavBarReplacement.openReplacementFor("GROK"));
        assertSame(landingComponent, dispatchedComponent.get());
        assertSame(bookmarksEvent, dispatchedEvent.get());
    }

    @Test
    public void capturedDrawerClickTakesPrecedenceOverLandingFallback() {
        Object landingComponent = new Object();
        Object bookmarksEvent = new Object();
        AtomicInteger clickCalls = new AtomicInteger();
        AtomicInteger fallbackCalls = new AtomicInteger();

        NavBarReplacement.captureLandingComponent(landingComponent);
        NavBarReplacement.registerDestinationEvent("BOOKMARKS", bookmarksEvent);
        NavBarReplacement.setTestLandingEventDispatcher((component, event) -> fallbackCalls.incrementAndGet());
        NavBarReplacement.setDestinationClick("BOOKMARKS", new Function0<Object>() {
            @Override
            public Object invoke() {
                clickCalls.incrementAndGet();
                return null;
            }
        });

        assertTrue(NavBarReplacement.openDestination("BOOKMARKS"));
        assertEquals(1, clickCalls.get());
        assertEquals(0, fallbackCalls.get());
    }

    @Test
    public void clearedWeakLandingReferenceReturnsFalseSafely() {
        Object bookmarksEvent = new Object();
        AtomicInteger fallbackCalls = new AtomicInteger();

        NavBarReplacement.registerDestinationEvent("BOOKMARKS", bookmarksEvent);
        NavBarReplacement.setLandingComponentRefForTesting(new WeakReference<>(null));
        NavBarReplacement.setTestLandingEventDispatcher((component, event) -> fallbackCalls.incrementAndGet());

        assertFalse(NavBarReplacement.openDestination("BOOKMARKS"));
        assertEquals(0, fallbackCalls.get());
    }

    @Test
    public void handlesNullInputsUnregisteredDestinationsAndDispatcherErrorsSafely() {
        Object landingComponent = new Object();
        Object listsEvent = new Object();
        AtomicReference<Object> dispatched = new AtomicReference<>();

        NavBarReplacement.captureLandingComponent(landingComponent);
        NavBarReplacement.captureLandingComponent(null);
        NavBarReplacement.registerDestinationEvent(null, listsEvent);
        NavBarReplacement.registerDestinationEvent("LISTS", null);
        NavBarReplacement.registerDestinationEvent("LISTS", listsEvent);

        assertFalse(NavBarReplacement.openReplacementFor(null));
        assertFalse(NavBarReplacement.openDestination(null));
        assertFalse(NavBarReplacement.openDestination("DEVICE_FOLLOW_POSTS"));
        assertFalse(NavBarReplacement.openDestination("UNREGISTERED"));

        NavBarReplacement.setTestLandingEventDispatcher((component, event) -> {
            throw new IllegalStateException("simulated failure");
        });
        assertFalse(NavBarReplacement.openDestination("LISTS"));

        NavBarReplacement.setTestLandingEventDispatcher((component, event) -> dispatched.set(event));
        assertTrue(NavBarReplacement.openDestination("LISTS"));
        assertSame(listsEvent, dispatched.get());

        // Without replacement config for tab, openReplacementFor returns false without dispatching.
        dispatched.set(null);
        assertFalse(NavBarReplacement.openReplacementFor("HOME"));
        assertNull(dispatched.get());
    }
}
