/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.player;

import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType.DEFAULT;
import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType.MINIMAL;
import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType.MINIMAL_BAR;
import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType.MINIMAL_BAR_2;
import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType.MODERN_1;
import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType.MODERN_2;
import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType.MODERN_3;
import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType.MODERN_4;
import static app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType.MODERN_5;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;
import android.graphics.Rect;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.util.EnumSet;
import java.util.Set;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.player.FloatingMiniplayerPatch.MiniplayerCornerController;
import app.morphe.extension.youtube.patches.player.FloatingMiniplayerPatch.MiniplayerCorners;
import app.morphe.extension.youtube.patches.player.MiniplayerPatch.MiniplayerType;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class FloatingMiniplayerPatchTest {
    private static final int SCREEN_WIDTH = 1080;

    private static final Rect TOP_LEFT = new Rect(36, 120, 612, 444);
    private static final Rect TOP_RIGHT = new Rect(468, 120, 1044, 444);
    private static final Rect BOTTOM_LEFT = new Rect(36, 1836, 612, 2160);
    private static final Rect BOTTOM_RIGHT = new Rect(468, 1836, 1044, 2160);

    private static final class FakeController implements MiniplayerCornerController {
        private final Rect current;
        private final Rect[] corners;

        FakeController(Rect current, Rect topLeft, Rect topRight, Rect bottomLeft, Rect bottomRight) {
            this.current = current;
            this.corners = new Rect[]{topLeft, topRight, bottomLeft, bottomRight};
        }

        @Override
        public Rect patch_getMiniplayerRect() {
            return current;
        }

        @Override
        public Rect patch_getCornerRect(int corner) {
            // Stock returns a new rect each time.
            return new Rect(corners[corner]);
        }
    }

    private static MiniplayerCorners floating(Rect current) {
        return new MiniplayerCorners(new FakeController(current, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT));
    }

    @Before
    public void setUp() {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.39.525";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Utils.setContext(application);

        // The gesture state is static.
        FloatingMiniplayerPatch.consumeSnapGesture();
    }

    // region Snap to sides.

    @Test
    public void dropOnTheLeftKeepsTheReleasedHeight() {
        Rect target = new Rect(BOTTOM_RIGHT);

        FloatingMiniplayerPatch.moveToSide(floating(new Rect(100, 900, 676, 1224)), target, SCREEN_WIDTH, 0);

        assertEquals(new Rect(36, 900, 612, 1224), target);
    }

    @Test
    public void dropOnTheRightKeepsTheReleasedHeight() {
        Rect target = new Rect(TOP_LEFT);

        FloatingMiniplayerPatch.moveToSide(floating(new Rect(500, 900, 1076, 1224)), target, SCREEN_WIDTH, 0);

        assertEquals(new Rect(468, 900, 1044, 1224), target);
    }

    @Test
    public void dropKeepsTheSizeOfTheCornerRect() {
        Rect target = new Rect(TOP_LEFT);

        FloatingMiniplayerPatch.moveToSide(floating(new Rect(300, 1000, 876, 1324)), target, SCREEN_WIDTH, 0);

        assertEquals(TOP_LEFT.width(), target.width());
        assertEquals(TOP_LEFT.height(), target.height());
    }

    @Test
    public void dropOutsideTheCornerHeightsIsClampedToThem() {
        Rect target = new Rect(BOTTOM_LEFT);
        FloatingMiniplayerPatch.moveToSide(floating(new Rect(100, 40, 676, 364)), target, SCREEN_WIDTH, 0);
        assertEquals(TOP_LEFT, target);

        target.set(TOP_RIGHT);
        FloatingMiniplayerPatch.moveToSide(floating(new Rect(500, 2000, 1076, 2324)), target, SCREEN_WIDTH, 0);
        assertEquals(BOTTOM_RIGHT, target);
    }

    @Test
    public void flingToTheRightKeepsTheReleasedHeight() {
        Rect target = new Rect(TOP_LEFT);

        // Center 388 plus 0.2 s of 1500 px/s is 688, which is the right side.
        FloatingMiniplayerPatch.moveToSide(floating(new Rect(100, 900, 676, 1224)), target, SCREEN_WIDTH, 1500);

        assertEquals(new Rect(468, 900, 1044, 1224), target);
    }

    @Test
    public void flingToTheLeftKeepsTheReleasedHeight() {
        Rect target = new Rect(BOTTOM_RIGHT);

        // Center 788 minus 0.2 s of 1500 px/s is 488, which is the left side.
        FloatingMiniplayerPatch.moveToSide(floating(new Rect(500, 900, 1076, 1224)), target, SCREEN_WIDTH, -1500);

        assertEquals(new Rect(36, 900, 612, 1224), target);
    }

    @Test
    public void slowFlingStaysOnTheSideItStartedOn() {
        Rect target = new Rect(BOTTOM_RIGHT);

        FloatingMiniplayerPatch.moveToSide(floating(new Rect(100, 900, 676, 1224)), target, SCREEN_WIDTH, 200);

        assertEquals(new Rect(36, 900, 612, 1224), target);
    }

    @Test
    public void flingReleasedOutsideTheCornerHeightsIsClampedToTheSideItGoesTo() {
        Rect target = new Rect(BOTTOM_LEFT);
        FloatingMiniplayerPatch.moveToSide(floating(new Rect(100, 40, 676, 364)), target, SCREEN_WIDTH, 1500);
        assertEquals(TOP_RIGHT, target);

        target.set(TOP_RIGHT);
        FloatingMiniplayerPatch.moveToSide(floating(new Rect(500, 2000, 1076, 2324)), target, SCREEN_WIDTH, -1500);
        assertEquals(BOTTOM_LEFT, target);
    }

    @Test
    public void dockedMiniplayerKeepsItsCornerRect() {
        // A docked bar has the same rect at every corner.
        Rect bar = new Rect(12, 2100, 1068, 2200);
        MiniplayerCorners docked = new MiniplayerCorners(new FakeController(new Rect(12, 2100, 1068, 2200),
                bar, bar, bar, bar));
        Rect target = new Rect(bar);

        FloatingMiniplayerPatch.moveToSide(docked, target, SCREEN_WIDTH, 800);

        assertEquals(bar, target);
    }

    @Test
    public void miniplayerOffscreenOrWithoutSizeKeepsItsCornerRect() {
        Rect target = new Rect(BOTTOM_RIGHT);

        // Dragged off the right edge, off the left edge, and not laid out yet.
        FloatingMiniplayerPatch.moveToSide(floating(new Rect(SCREEN_WIDTH, 900, 1656, 1224)), target,
                SCREEN_WIDTH, 0);
        FloatingMiniplayerPatch.moveToSide(floating(new Rect(-576, 900, 0, 1224)), target, SCREEN_WIDTH, 0);
        FloatingMiniplayerPatch.moveToSide(floating(new Rect()), target, SCREEN_WIDTH, 0);

        assertEquals(BOTTOM_RIGHT, target);
    }

    @Test
    public void rectOfAnotherSizeIsATransitionAndKeepsItsCornerRect() {
        Rect target = new Rect(BOTTOM_RIGHT);

        // The player is still as wide as the screen while it minimizes.
        FloatingMiniplayerPatch.moveToSide(floating(new Rect(0, 0, SCREEN_WIDTH, 608)), target, SCREEN_WIDTH, 0);

        assertEquals(BOTTOM_RIGHT, target);
    }

    @Test
    public void cornerChosenByAnActionThatNamesItIsNotASnapGesture() {
        // The TalkBack action sets the corner and moves to it, without a drop or a fling.
        assertFalse(FloatingMiniplayerPatch.consumeSnapGesture());
    }

    @Test
    public void dropIsASnapGestureOnce() {
        FloatingMiniplayerPatch.beginDrop();

        assertTrue(FloatingMiniplayerPatch.consumeSnapGesture());
        assertFalse(FloatingMiniplayerPatch.consumeSnapGesture());
    }

    @Test
    public void flingIsASnapGestureOnce() {
        FloatingMiniplayerPatch.beginFling(900);

        assertTrue(FloatingMiniplayerPatch.consumeSnapGesture());
        assertFalse(FloatingMiniplayerPatch.consumeSnapGesture());
    }

    @Test
    public void flingThatEndedWithoutASnapIsNotASnapGesture() {
        FloatingMiniplayerPatch.beginFling(900);
        FloatingMiniplayerPatch.clearFlingVelocity();

        assertFalse(FloatingMiniplayerPatch.consumeSnapGesture());
    }

    // endregion

    // region Stop auto-move on scroll.

    @Test
    public void scrollingKeepsTheHeightAboveTheBottomBarThatHides() {
        // The bottom bar hid, so the bottom corners are now lower than where the miniplayer is.
        Rect lowerBottomLeft = new Rect(36, 2076, 612, 2400);
        Rect lowerBottomRight = new Rect(468, 2076, 1044, 2400);
        MiniplayerCorners corners = new MiniplayerCorners(new FakeController(new Rect(36, 1836, 612, 2160),
                TOP_LEFT, TOP_RIGHT, lowerBottomLeft, lowerBottomRight));
        Rect bounds = new Rect(lowerBottomLeft);

        FloatingMiniplayerPatch.holdPosition(corners, bounds, SCREEN_WIDTH, false);

        assertEquals(new Rect(36, 1836, 612, 2160), bounds);
    }

    @Test
    public void scrollingKeepsTheSideOfTheNewLayout() {
        Rect bounds = new Rect(468, 2076, 1044, 2400);

        FloatingMiniplayerPatch.holdPosition(floating(new Rect(468, 1000, 1044, 1324)), bounds, SCREEN_WIDTH, false);

        assertEquals(new Rect(468, 1000, 1044, 1324), bounds);
    }

    @Test
    public void bottomBarChangeKeepsWhereTheMiniplayerIs() {
        Rect target = new Rect(BOTTOM_LEFT);

        FloatingMiniplayerPatch.holdPosition(floating(new Rect(300, 1000, 876, 1324)), target, SCREEN_WIDTH, true);

        assertEquals(new Rect(300, 1000, 876, 1324), target);
    }

    @Test
    public void bottomBarChangeKeepsTheMiniplayerBetweenTheSides() {
        Rect target = new Rect(TOP_LEFT);

        // Dragged partly off the right edge, which is not an offscreen miniplayer yet.
        FloatingMiniplayerPatch.holdPosition(floating(new Rect(700, 1000, 1276, 1324)), target, SCREEN_WIDTH, true);

        assertEquals(new Rect(468, 1000, 1044, 1324), target);
    }

    @Test
    public void scrollingHeightIsLimitedToTheCornersOfTheSide() {
        Rect target = new Rect(TOP_RIGHT);

        FloatingMiniplayerPatch.holdPosition(floating(new Rect(468, 2300, 1044, 2624)), target, SCREEN_WIDTH, true);

        assertEquals(BOTTOM_RIGHT, target);
    }

    @Test
    public void differentWidthIsARotationOrResizeAndMovesNothing() {
        Rect layout = new Rect(36, 120, 436, 345);
        Rect bottomBar = new Rect(TOP_LEFT);
        bottomBar.right = 600;

        FloatingMiniplayerPatch.holdPosition(floating(new Rect(468, 1000, 1044, 1324)), layout, SCREEN_WIDTH, false);
        FloatingMiniplayerPatch.holdPosition(floating(new Rect(468, 1000, 1044, 1324)), bottomBar, SCREEN_WIDTH, true);

        assertEquals(new Rect(36, 120, 436, 345), layout);
        assertEquals(new Rect(36, 120, 600, 444), bottomBar);
    }

    @Test
    public void dockedOrOffscreenMiniplayerIsNotHeldInPlace() {
        Rect bar = new Rect(12, 2100, 1068, 2200);
        MiniplayerCorners docked = new MiniplayerCorners(new FakeController(new Rect(12, 2100, 1068, 2200),
                bar, bar, bar, bar));
        Rect dockedBounds = new Rect(12, 2000, 1068, 2100);
        Rect offscreenBounds = new Rect(TOP_RIGHT);

        FloatingMiniplayerPatch.holdPosition(docked, dockedBounds, SCREEN_WIDTH, true);
        FloatingMiniplayerPatch.holdPosition(floating(new Rect(SCREEN_WIDTH, 1000, 1656, 1324)), offscreenBounds,
                SCREEN_WIDTH, true);

        assertEquals(new Rect(12, 2000, 1068, 2100), dockedBounds);
        assertEquals(TOP_RIGHT, offscreenBounds);
    }

    // endregion

    // region Which miniplayers use them.

    @Test
    public void snapToSidesNeedsAFloatingMiniplayerAndDragAndDrop() {
        Set<MiniplayerType> floating = EnumSet.of(MODERN_1, MODERN_2, MODERN_3, MODERN_4, MODERN_5);

        for (MiniplayerType type : MiniplayerType.values()) {
            assertEquals(type.name(), floating.contains(type), MiniplayerPatch.isSnapToSidesActive(type, true, true));
            assertFalse(MiniplayerPatch.isSnapToSidesActive(type, false, true));
            assertFalse(MiniplayerPatch.isSnapToSidesActive(type, true, false));
        }
    }

    @Test
    public void minimalBarsNeverSnapOrHoldWhateverTheSettingsHold() {
        for (MiniplayerType type : new MiniplayerType[]{MINIMAL_BAR, MINIMAL_BAR_2}) {
            assertFalse(MiniplayerPatch.isSnapToSidesActive(type, true, true));
            assertFalse(MiniplayerPatch.isStopAutoMoveOnScrollActive(type, true));
        }
    }

    @Test
    public void stopAutoMoveOnScrollDoesNotDependOnDragAndDropOrSnap() {
        // It takes the miniplayer type and its own setting, and nothing else.
        assertTrue(MiniplayerPatch.isStopAutoMoveOnScrollActive(MODERN_1, true));
        assertTrue(MiniplayerPatch.isStopAutoMoveOnScrollActive(MODERN_4, true));
        assertFalse(MiniplayerPatch.isStopAutoMoveOnScrollActive(MODERN_4, false));

        assertFalse(MiniplayerPatch.isStopAutoMoveOnScrollActive(DEFAULT, true));
        assertFalse(MiniplayerPatch.isStopAutoMoveOnScrollActive(MINIMAL, true));
    }

    @Test
    public void bothOptionsAreOffByDefaultAndLeaveTheStockRectsAlone() {
        assertFalse(MiniplayerPatch.isSnapToSidesEnabled());
        assertFalse(MiniplayerPatch.isStopAutoMoveOnScrollEnabled());

        MiniplayerCornerController controller = new FakeController(new Rect(100, 900, 676, 1224),
                TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT);
        Rect target = new Rect(BOTTOM_RIGHT);
        Rect bounds = new Rect(BOTTOM_LEFT);

        FloatingMiniplayerPatch.setFlingVelocity(1500);
        FloatingMiniplayerPatch.startDrop();
        FloatingMiniplayerPatch.snapToSide(controller, target);
        FloatingMiniplayerPatch.keepPositionOnLayout(controller, bounds);
        FloatingMiniplayerPatch.keepPositionOnBottomBarChange(controller, bounds);

        // Nothing was armed to snap.
        assertFalse(FloatingMiniplayerPatch.consumeSnapGesture());

        assertEquals(BOTTOM_RIGHT, target);
        assertEquals(BOTTOM_LEFT, bounds);
    }

    // endregion
}
