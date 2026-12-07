/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.morphe.extension.youtube.patches.MarkAsWatchedMenuTracker.Click;

public class MarkAsWatchedMenuTrackerTest {
    private static final String VIDEO_A = "dQw4w9WgXcQ";
    private static final String VIDEO_B = "jNQXAC9IVRw";

    private final MarkAsWatchedMenuTracker tracker = new MarkAsWatchedMenuTracker();

    /** What the app calls for a feed button: its payload starts, is the buffer of an element, then is complete. */
    private void feedButtonClick(Object sender, String videoId, long nowMs) {
        tracker.onPayloadStart();
        tracker.onPayloadBuffer();
        tracker.onClick(sender, videoId, nowMs);
    }

    @Test
    public void menuIsBoundToTheClickThatOpenedItAndToNoOtherMenu() {
        Object menuButton = new Object();
        Object menu = new Object();
        feedButtonClick(menuButton, VIDEO_A, 1000);

        Click click = tracker.consumeClick(1200);
        assertNotNull(click);
        assertSame(menuButton, click.sender());
        assertEquals(VIDEO_A, click.videoId());
        assertTrue(click.feedPayload());
        assertEquals(200, click.ageMs());

        tracker.bind(menu, click.videoId());
        assertTrue(tracker.isBound(menu, VIDEO_A));
        assertFalse(tracker.isBound(new Object(), VIDEO_A));
    }

    @Test
    public void clickIsUsedByTheFirstMenuOnly() {
        feedButtonClick(new Object(), VIDEO_A, 1000);

        assertNotNull(tracker.consumeClick(1100));
        // Another menu of the app, or the second creation hook of the same menu.
        assertNull(tracker.consumeClick(1150));
    }

    @Test
    public void buttonThatOpenedNoMenuIsSeenByTheNextMenuWithItsOwnView() {
        Object commentButton = new Object();
        feedButtonClick(commentButton, VIDEO_A, 1000);

        // The next menu is of something else. The click it gets shows which view the video came from,
        // so the view check can reject it.
        Click click = tracker.consumeClick(1800);
        assertNotNull(click);
        assertSame(commentButton, click.sender());
    }

    @Test
    public void laterClickReplacesTheEarlierOne() {
        Object firstButton = new Object();
        Object secondButton = new Object();
        feedButtonClick(firstButton, VIDEO_A, 1000);
        feedButtonClick(secondButton, VIDEO_B, 1500);

        Click click = tracker.consumeClick(1600);
        assertNotNull(click);
        assertSame(secondButton, click.sender());
        assertEquals(VIDEO_B, click.videoId());
        assertEquals(100, click.ageMs());
        assertNull(tracker.consumeClick(1700));
    }

    @Test
    public void payloadOfAnotherPathDisarmsTheEarlierClick() {
        feedButtonClick(new Object(), VIDEO_A, 1000);

        // The full watch history starts a payload, but never completes a feed click.
        tracker.onPayloadStart();

        assertNull(tracker.consumeClick(1100));
    }

    @Test
    public void typedPayloadIsNeverAFeedPayload() {
        tracker.onPayloadStart();
        tracker.onClick(new Object(), VIDEO_A, 1000);

        Click click = tracker.consumeClick(1100);
        assertNotNull(click);
        assertFalse(click.feedPayload());
    }

    @Test
    public void bufferOfAnEarlierPayloadIsNotCarriedToTheNextOne() {
        feedButtonClick(new Object(), VIDEO_A, 1000);
        tracker.consumeClick(1100);

        tracker.onPayloadStart();
        tracker.onClick(new Object(), VIDEO_B, 2000);

        Click click = tracker.consumeClick(2100);
        assertNotNull(click);
        assertFalse(click.feedPayload());
    }

    @Test
    public void menuWithoutAClickUnbindsTheMenuBeforeIt() {
        Object firstMenu = new Object();
        feedButtonClick(new Object(), VIDEO_A, 1000);
        tracker.consumeClick(1100);
        tracker.bind(firstMenu, VIDEO_A);

        // A second menu is created while the first one has not been given its items yet.
        assertNull(tracker.consumeClick(1200));

        assertFalse(tracker.isBound(firstMenu, VIDEO_A));
    }

    @Test
    public void bindingEndsWhenTheMenuIsGone() {
        Object menu = new Object();
        tracker.bind(menu, VIDEO_A);

        tracker.clearBinding();

        assertFalse(tracker.isBound(menu, VIDEO_A));
    }

    @Test
    public void bindingOnlyHoldsWhileThePayloadIsStillOfTheClick() {
        Object menu = new Object();
        tracker.bind(menu, VIDEO_A);

        assertTrue(tracker.isBound(menu, VIDEO_A));
        assertFalse(tracker.isBound(menu, VIDEO_B));
        assertFalse(tracker.isBound(menu, ""));
    }

    @Test
    public void menuWithoutAVideoIsNeverBound() {
        Object menu = new Object();
        tracker.bind(menu, "");

        assertFalse(tracker.isBound(menu, ""));
    }
}
