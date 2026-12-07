/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.swipecontrols.controller.gesture;

import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import static app.morphe.extension.youtube.swipecontrols.SwipeOverlayTestSupport.assertOnSide;
import static app.morphe.extension.youtube.swipecontrols.SwipeOverlayTestSupport.shownFeedback;

import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.util.ReflectionHelpers;

import java.time.Duration;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.SwipeOverlayStyle;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsConfigurationProvider.SwipeZoneAction;
import app.morphe.extension.youtube.swipecontrols.SwipeControlsHostActivity;
import app.morphe.extension.youtube.swipecontrols.controller.SwipeZonesController;
import app.morphe.extension.youtube.swipecontrols.controller.gesture.core.GestureController;
import app.morphe.extension.youtube.swipecontrols.misc.Rectangle;
import app.morphe.extension.youtube.swipecontrols.misc.SwipeSide;
import app.morphe.extension.youtube.swipecontrols.views.SwipeControlsOverlayLayout;

/**
 * Drives the real gesture controllers with touches and checks where the vertical bar ends up.
 * The host activity is the real one, and only its overlay and zone rectangle are replaced:
 * the overlay for one that finds the icons without the app's resources, the zones for fixed player bounds.
 */
@RunWith(RobolectricTestRunner.class)
// The harness supplies different app resources from the overlay rendering tests.
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "mdpi",
        instrumentedPackages = "app.morphe.extension.youtube.swipecontrols.controller.gesture.SwipeGestureOverlaySideTest")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SwipeGestureOverlaySideTest {
    private static final int ICON_ID = 0x7f080010;
    private static final int PLAYER_WIDTH = 1000;
    private static final int PLAYER_HEIGHT = 500;

    /** Both controls move one step per ten pixels, so the short swipes of the test reach the overlay. */
    private static final int UNIT_DISTANCE = 10;
    private static final float STEP = 40f;
    private static final int START_VOLUME = 1;
    private static final double START_BRIGHTNESS = 40.0;

    private ActivityController<SwipeControlsHostActivity> activityController;
    private SwipeControlsHostActivity host;
    private SwipeControlsOverlayLayout overlay;
    private SwipeZonesController zones;

    @Before
    public void setUp() {
        Application application = RuntimeEnvironment.getApplication();
        PackageInfo appInfo = new PackageInfo();
        appInfo.packageName = application.getPackageName();
        appInfo.applicationInfo = application.getApplicationInfo();
        appInfo.versionName = "21.45.90";
        Shadows.shadowOf(application.getPackageManager()).installPackage(appInfo);
        Utils.setContext(application);

        Settings.SWIPE_OVERLAY_STYLE.save(SwipeOverlayStyle.VERTICAL);
        Settings.SWIPE_DELAY.save(0L);
        Settings.SWIPE_VOLUME_DISTANCE.save(UNIT_DISTANCE);
        Settings.SWIPE_BRIGHTNESS_DISTANCE.save(UNIT_DISTANCE);
        assignZones(SwipeZoneAction.VOLUME, SwipeZoneAction.BRIGHTNESS);
        PlayerType.setFromString("WATCH_WHILE_FULLSCREEN");

        activityController = Robolectric.buildActivity(SwipeControlsHostActivity.class).create();
        host = activityController.get();

        Context iconContext = contextFindingIcons(host);
        Utils.setContext(iconContext);
        overlay = new SwipeControlsOverlayLayout(iconContext, host.getConfig());
        host.setOverlay(overlay);

        zones = new SwipeZonesController(host.getConfig(), host,
                () -> new Rectangle(0, 0, PLAYER_WIDTH, PLAYER_HEIGHT));
        host.setZones(zones);

        // The delayed swipe of the classic controller only runs while the host has a gesture in progress.
        ReflectionHelpers.setField(host, "swipeGestureInProgress", true);
    }

    @After
    public void tearDown() {
        // Destroy first: the host listens to the player type.
        activityController.close();
        PlayerType.setFromString("NONE");

        Settings.SWIPE_OVERLAY_STYLE.resetToDefault();
        Settings.SWIPE_DELAY.resetToDefault();
        Settings.SWIPE_VOLUME_DISTANCE.resetToDefault();
        Settings.SWIPE_BRIGHTNESS_DISTANCE.resetToDefault();
        Settings.SWIPE_LEFT_ZONE.resetToDefault();
        Settings.SWIPE_RIGHT_ZONE.resetToDefault();
    }

    @Test
    public void classicSwipeKeepsTheBarOppositeTheStartSideThroughTheWholeGesture() {
        // The controllers take the overlay when they are created, so they are created after it was replaced.
        verifyEveryStartSideAndZoneAssignment(new ClassicSwipeController(host, host.getConfig()), false);
    }

    @Test
    public void pressToSwipeKeepsTheBarOppositeTheStartSideThroughTheWholeGesture() {
        verifyEveryStartSideAndZoneAssignment(new PressToSwipeController(host, host.getConfig()), true);
    }

    @Test
    public void aVolumeKeyAfterASwipeFromTheLeftReturnsTheBarToItsDefaultSide() {
        GestureController controller = new ClassicSwipeController(host, host.getConfig());

        resetControls();
        swipe(controller, false, leftX(), rightX(), SwipeSide.RIGHT);
        pauseBetweenGestures();

        // The key has no touch: the left start of the swipe before it must not decide where the bar goes.
        host.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_VOLUME_UP));
        assertOnSide("volume key after a swipe from the left", SwipeSide.LEFT, shownFeedback(overlay));
    }

    private void verifyEveryStartSideAndZoneAssignment(GestureController controller, boolean pressFirst) {
        SwipeZoneAction[][] assignments = {
                {SwipeZoneAction.VOLUME, SwipeZoneAction.BRIGHTNESS},
                {SwipeZoneAction.BRIGHTNESS, SwipeZoneAction.VOLUME},
        };

        for (SwipeZoneAction[] leftAndRight : assignments) {
            assignZones(leftAndRight[0], leftAndRight[1]);

            // Several gestures on one controller: no start side is kept for the next one.
            for (int round = 0; round < 2; round++) {
                resetControls();
                swipe(controller, pressFirst, leftX(), rightX(), SwipeSide.RIGHT);
                assertControlChanged(leftAndRight[0]);
                pauseBetweenGestures();

                resetControls();
                swipe(controller, pressFirst, rightX(), leftX(), SwipeSide.LEFT);
                assertControlChanged(leftAndRight[1]);
                pauseBetweenGestures();
            }
        }
    }

    /**
     * One gesture: the finger goes up in its start zone, then to the other zone, and the bar sits on
     * {@code barSide} both times and when the finger moves back.
     */
    private void swipe(GestureController controller, boolean pressFirst, int startX, int otherX, SwipeSide barSide) {
        float y = zoneMiddleY();
        long downTime = SystemClock.uptimeMillis();
        controller.submitTouchEvent(touch(downTime, MotionEvent.ACTION_DOWN, startX, y));
        if (pressFirst) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ViewConfiguration.getLongPressTimeout() + 100L));
        }

        controller.submitTouchEvent(touch(downTime, MotionEvent.ACTION_MOVE, startX, y - STEP));
        // The classic controller confirms a swipe after its delay, press to swipe applies it right away.
        shadowOf(Looper.getMainLooper()).idle();
        assertOnSide("inside the start zone", barSide, shownFeedback(overlay));

        controller.submitTouchEvent(touch(downTime, MotionEvent.ACTION_MOVE, otherX, y - STEP * 2));
        assertOnSide("past the middle", barSide, shownFeedback(overlay));

        controller.submitTouchEvent(touch(downTime, MotionEvent.ACTION_MOVE, startX, y - STEP * 3));
        assertOnSide("back in the start zone", barSide, shownFeedback(overlay));

        controller.submitTouchEvent(touch(downTime, MotionEvent.ACTION_UP, startX, y - STEP * 3));
    }

    private static MotionEvent touch(long downTime, int action, float x, float y) {
        return MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, y, 0);
    }

    /** Past the double tap time, so the next DOWN is a new gesture, and past the time the feedback stays. */
    private static void pauseBetweenGestures() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(2));
    }

    private void assignZones(SwipeZoneAction left, SwipeZoneAction right) {
        Settings.SWIPE_LEFT_ZONE.save(left);
        Settings.SWIPE_RIGHT_ZONE.save(right);
    }

    private void resetControls() {
        host.getAudio().setVolume(START_VOLUME);
        host.getScreen().setScreenBrightness(START_BRIGHTNESS);
    }

    /** The swipe went up, so the control of the zone where it started is the one that rose. */
    private void assertControlChanged(SwipeZoneAction action) {
        if (action == SwipeZoneAction.VOLUME) {
            assertTrue("volume " + host.getAudio().getVolume(), host.getAudio().getVolume() > START_VOLUME);
        } else {
            double brightness = host.getScreen().getScreenBrightness();
            assertTrue("brightness " + brightness, brightness > START_BRIGHTNESS + 1);
        }
    }

    private int leftX() {
        Rectangle left = zones.getLeft();
        return (left.getLeft() + left.getRight()) / 2;
    }

    private int rightX() {
        Rectangle right = zones.getRight();
        return (right.getLeft() + right.getRight()) / 2;
    }

    private float zoneMiddleY() {
        Rectangle left = zones.getLeft();
        return (left.getTop() + left.getBottom()) / 2f;
    }

    /** A context that finds the overlay icons the app packs, as the overlay layout tests do. */
    private static Context contextFindingIcons(Context host) {
        Resources base = host.getResources();
        Resources resources = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
            @Override
            public int getIdentifier(String name, String type, String packageName) {
                if ("drawable".equals(type) && name.startsWith("revanced_ic_sc_")) return ICON_ID;
                return super.getIdentifier(name, type, packageName);
            }

            @Override
            public Drawable getDrawable(int id, Theme theme) throws NotFoundException {
                if (id != ICON_ID) return super.getDrawable(id, theme);
                return new ColorDrawable(Color.WHITE);
            }
        };
        return new ContextWrapper(host) {
            @Override
            public Resources getResources() {
                return resources;
            }
        };
    }
}
