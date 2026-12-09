/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08.
 */

package app.morphe.extension.youtube.swipecontrols.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import kotlin.jvm.functions.Function1;

public class SwipeZoneGeometryTest {
    /** The density of the 1080x2400 phone the Shorts swipe zones were measured on. */
    private static final Function1<Float, Integer> PIXEL_PHONE = dip -> (int) (dip * 2.625f);
    private static final Function1<Float, Integer> ONE_TO_ONE = dip -> (int) (float) dip;

    private static ShortsZones zonesOf(Rectangle player, int percent, Function1<Float, Integer> dipToPixels) {
        ShortsZones zones = SwipeZoneGeometry.shortsZones(player, percent, dipToPixels);
        assertNotNull(zones);
        return zones;
    }

    @Test
    public void aShortOnThePixelPhoneHasTheZonesTheDeviceReportMeasured() {
        ShortsZones zones = zonesOf(new Rectangle(0, 0, 1080, 2400), 20, PIXEL_PHONE);

        assertEquals(new Rectangle(52, 42, 976, 2295), zones.getSwipeBounds());
        // y 42..501 and 1878..2337, x 157..923
        assertEquals(new Rectangle(157, 42, 766, 459), zones.getTop());
        assertEquals(new Rectangle(157, 1878, 766, 459), zones.getBottom());
    }

    @Test
    public void theZonesFollowThePlayerWhereverItIsOnTheScreen() {
        ShortsZones atOrigin = zonesOf(new Rectangle(0, 0, 400, 900), 20, ONE_TO_ONE);
        ShortsZones moved = zonesOf(new Rectangle(10, 20, 400, 900), 20, ONE_TO_ONE);

        assertEquals(new Rectangle(60, 16, 280, 172), atOrigin.getTop());
        assertEquals(new Rectangle(70, 36, 280, 172), moved.getTop());
        assertEquals(new Rectangle(70, 724, 280, 172), moved.getBottom());
    }

    @Test
    public void aZoneTakesThePercentageOfTheSwipeHeightAndNeverOverlapsTheOtherOne() {
        ShortsZones none = zonesOf(new Rectangle(0, 0, 400, 900), 0, ONE_TO_ONE);
        ShortsZones half = zonesOf(new Rectangle(0, 0, 400, 900), 50, ONE_TO_ONE);

        assertEquals(0, none.getTop().getHeight());
        assertEquals(0, none.getBottom().getHeight());
        assertEquals(430, half.getTop().getHeight());
        assertEquals(430, half.getBottom().getHeight());
        assertEquals(half.getSwipeBounds().getBottom(), half.getBottom().getBottom());
        assertEquals(half.getTop().getBottom(), half.getBottom().getTop());
    }

    @Test
    public void aPlayerWithNothingLeftInsideItsInsetsHasNoZones() {
        assertNull(SwipeZoneGeometry.shortsZones(new Rectangle(0, 0, 40, 400), 20, ONE_TO_ONE));
        assertNull(SwipeZoneGeometry.shortsZones(new Rectangle(0, 0, 400, 40), 20, ONE_TO_ONE));
        assertNotNull(SwipeZoneGeometry.shortsZones(new Rectangle(0, 0, 41, 41), 20, ONE_TO_ONE));
    }

    @Test
    public void aNarrowSwipeAreaKeepsAZoneWithoutNegativeWidth() {
        Rectangle swipeBounds = new Rectangle(0, 0, 60, 500);

        Rectangle zone = SwipeZoneGeometry.horizontalZone(swipeBounds, 20, 40, true);

        assertEquals(0, zone.getWidth());
        assertEquals(100, zone.getHeight());
    }
}
