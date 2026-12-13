/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-06.
 * Modified by lavinhoque33, 2026-11-10.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.general;

import org.junit.Test;

import app.morphe.extension.shared.ui.glass.GlassCapsuleGeometry;

import static org.junit.Assert.*;

public class NavigationBarRoomTest {
    @Test public void onlyVisibleNonOpaqueGlassIsEnabled() {
        for (boolean glass : new boolean[]{false, true}) {
            for (boolean opaque : new boolean[]{false, true}) {
                for (boolean hidden : new boolean[]{false, true}) {
                    assertEquals(glass && !opaque && !hidden,
                            NavigationBarRoom.isEnabled(glass, opaque, hidden));
                }
            }
        }
    }

    @Test public void disabledGlassPreservesInsetsIncludingKeyboard() {
        assertEquals(900, NavigationBarRoom.keyboardRoom(false, true, 900, 48));
        assertEquals(900, NavigationBarRoom.keyboardRoom(false, false, 900, 48));
    }

    @Test public void keyboardCannotExpandSystemButtonRoom() {
        assertEquals(48, NavigationBarRoom.keyboardRoom(true, true, 900, 48));
        assertEquals(0, NavigationBarRoom.keyboardRoom(true, true, 0, 48));
        assertEquals(900, NavigationBarRoom.keyboardRoom(true, false, 900, 48));
    }

    private static final int FLOATING_ROOM = 20;
    private static final int MAX_TUCK = 8;

    @Test public void withoutAMarginThePaddingIsTheFloorOfTheRoom() {
        assertEquals(FLOATING_ROOM, NavigationBarRoom.paddingRoom(0, FLOATING_ROOM, 0));
        assertEquals(FLOATING_ROOM, NavigationBarRoom.paddingRoom(FLOATING_ROOM, FLOATING_ROOM, 0));
        assertEquals(96, NavigationBarRoom.paddingRoom(96, FLOATING_ROOM, 0));
    }

    @Test public void theMarginIsAddedToTheSystemButtonsRoomAndToTheFloatingRoom() {
        // Gesture handle hidden: no room, so the floating room and the margin.
        assertEquals(FLOATING_ROOM + 96, NavigationBarRoom.paddingRoom(0, FLOATING_ROOM, 96));
        // Three button navigation: more room than the floating room, so that room and the margin.
        assertEquals(144 + 96, NavigationBarRoom.paddingRoom(144, FLOATING_ROOM, 96));
    }

    @Test public void takingTheMarginOutOfThePaddingGivesTheRoomTheAppHad() {
        for (int room : new int[]{0, 5, FLOATING_ROOM, 63, 144}) {
            for (int margin : new int[]{0, 2, 48, 144}) {
                final int padding = NavigationBarRoom.paddingRoom(room, FLOATING_ROOM, margin);
                assertEquals(Math.max(room, FLOATING_ROOM), NavigationBarRoom.appPadding(padding, margin));
            }
        }
    }

    @Test public void thePaddingNeverGoesNegativeWhenItIsSetBeforeTheMarginIsIn() {
        assertEquals(0, NavigationBarRoom.appPadding(0, 96));
        assertEquals(0, NavigationBarRoom.appPadding(40, 96));
    }

    @Test public void theCapsuleReachesIntoTheSystemButtonsRoomAsBeforeWithoutAMargin() {
        // The formula before the margin existed.
        for (int room = 0; room <= 200; room += 7) {
            final int expected = Math.max(0, Math.min(room - FLOATING_ROOM, MAX_TUCK));
            assertEquals(expected, NavigationBarRoom.capsuleTuck(room, FLOATING_ROOM, 0, MAX_TUCK));
        }
    }

    @Test public void theCapsuleNeverReachesIntoTheMargin() {
        // Only the floating room and the margin below the capsule: it is not moved down at all.
        assertEquals(0, NavigationBarRoom.capsuleTuck(FLOATING_ROOM + 96, FLOATING_ROOM, 96, MAX_TUCK));
        // The system buttons room is reached into by the same amount as without the margin.
        for (int margin : new int[]{0, 2, 48, 96}) {
            final int padding = NavigationBarRoom.paddingRoom(144, FLOATING_ROOM, margin);
            assertEquals(MAX_TUCK, NavigationBarRoom.capsuleTuck(padding, FLOATING_ROOM, margin, MAX_TUCK));
        }
        // Less system buttons room than the most the capsule reaches into.
        final int padding = NavigationBarRoom.paddingRoom(FLOATING_ROOM + 3, FLOATING_ROOM, 48);
        assertEquals(3, NavigationBarRoom.capsuleTuck(padding, FLOATING_ROOM, 48, MAX_TUCK));
    }

    @Test public void squareCornersAreSmallerThanRoundEndsAndKeepTheIndicatorOffAPill() {
        final float height = 64f;
        final float round = NavigationBarRoom.cornerRadiusFraction(true) * height;
        final float square = NavigationBarRoom.cornerRadiusFraction(false) * height;
        assertEquals(height / 2, round, 0f);
        assertTrue(square > 0 && square < round);

        final float indicatorHeight = height - 8;
        assertEquals(indicatorHeight / 2, GlassCapsuleGeometry.indicatorRadius(round, indicatorHeight, 4), 0f);
        assertTrue(GlassCapsuleGeometry.indicatorRadius(square, indicatorHeight, 4) < indicatorHeight / 2);
        assertEquals(square - 4, GlassCapsuleGeometry.indicatorRadius(square, indicatorHeight, 4), 0f);
    }

    @Test public void blurIsOnlyDrawnFromAndroid14() {
        // Android 12 (31) and 13 (33) crash while the player moves, also with the plain translucent style.
        assertFalse(NavigationBarRoom.useBlur(31, true, false));
        assertFalse(NavigationBarRoom.useBlur(33, true, false));
        assertTrue(NavigationBarRoom.useBlur(34, true, false));
        assertTrue(NavigationBarRoom.useBlur(36, true, false));
    }

    @Test public void blurNeedsAHardwareCanvasAndAStyleThatKeepsIt() {
        assertFalse(NavigationBarRoom.useBlur(34, false, false));
        assertFalse(NavigationBarRoom.useBlur(34, true, true));
        assertFalse(NavigationBarRoom.useBlur(34, false, true));
    }
}
