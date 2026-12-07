/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.music.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.graphics.RectF;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

/**
 * The layout is the one of the merged miniplayer: the app laid the section of the miniplayer out at the top of
 * the page, and the merge moves the miniplayer down by {@link #SHIFT}, so its bottom is outside the section.
 * Touches there miss the section in the app's own routing and come to the view under the page, as the dock does.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MusicGlassDockTouchRouterTest {
    private static final int WIDTH = 1000;
    private static final int HEIGHT = 2000;
    private static final int SECTION_TOP = 1000;

    /**
     * The section is not at the left edge of the layout the dock is in, so the touches are moved sideways too.
     */
    private static final int SECTION_LEFT = 40;
    private static final int MINIPLAYER_HEIGHT = 68;
    private static final int SHIFT = 24;
    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_HEIGHT = 48;
    private static final int BUTTON_TOP = (MINIPLAYER_HEIGHT - BUTTON_HEIGHT) / 2;

    /**
     * Where the section ends, and where the moved miniplayer does.
     */
    private static final int SECTION_BOTTOM = SECTION_TOP + MINIPLAYER_HEIGHT;
    private static final int MINIPLAYER_TOP = SECTION_TOP + SHIFT;

    /**
     * A point on the button that is past the end of the section, and the same on the body.
     */
    private static final float BUTTON_X = WIDTH - BUTTON_WIDTH / 2f;
    private static final float BODY_X = 300;
    private static final float PAST_SECTION_Y = SECTION_BOTTOM + 7;

    /**
     * A point on the button that the section has.
     */
    private static final float IN_SECTION_Y = MINIPLAYER_TOP + MINIPLAYER_HEIGHT / 2f;

    private ActivityController<Activity> controller;
    private Scene scene;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup();
    }

    @After
    public void tearDown() {
        controller.close();
    }

    @Test
    public void tapOnAButtonPastTheEndOfItsParentClicksThatButtonOnly() {
        scene = new Scene(true);

        assertTrue(scene.down(BUTTON_X, PAST_SECTION_Y));
        scene.up(BUTTON_X, PAST_SECTION_Y);
        scene.idle();

        assertEquals(1, scene.buttonClicks);
        assertEquals(0, scene.bodyClicks);
        assertEquals(0, scene.behindClicks);

        // The next gesture starts clean.
        scene.tap(BUTTON_X, PAST_SECTION_Y);
        assertEquals(2, scene.buttonClicks);
    }

    @Test
    public void tapOnTheBodyPastTheEndOfTheSectionClicksTheBodyNotTheButton() {
        scene = new Scene(true);

        scene.tap(BODY_X, PAST_SECTION_Y);

        assertEquals(1, scene.bodyClicks);
        assertEquals(0, scene.buttonClicks);
        assertEquals(0, scene.behindClicks);
    }

    @Test
    public void touchThatTheLayoutOfTheAppReachesIsLeftToIt() {
        scene = new Scene(true);

        scene.tap(BUTTON_X, IN_SECTION_Y);

        assertEquals(1, scene.buttonClicks);
        assertEquals(0, scene.dock.received);
        assertNull(scene.dock.router.getTarget());
    }

    @Test
    public void viewGetsTheWholeGestureInItsOwnCoordinates() {
        scene = new Scene(true);
        final float buttonLeft = WIDTH - BUTTON_WIDTH;
        final float buttonTop = MINIPLAYER_TOP + BUTTON_TOP;

        scene.down(BUTTON_X, PAST_SECTION_Y);
        scene.move(BUTTON_X, PAST_SECTION_Y + 5);
        scene.up(BUTTON_X, PAST_SECTION_Y + 5);

        assertEquals(List.of(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP),
                scene.button.actions());
        assertEquals(BUTTON_X - buttonLeft, scene.button.touches.get(0).x(), 0f);
        assertEquals(PAST_SECTION_Y - buttonTop, scene.button.touches.get(0).y(), 0f);
        assertEquals(PAST_SECTION_Y + 5 - buttonTop, scene.button.touches.get(1).y(), 0f);
        assertEquals(PAST_SECTION_Y + 5 - buttonTop, scene.button.touches.get(2).y(), 0f);
    }

    @Test
    public void movingOffTheButtonBeforeLiftingTheFingerClicksNothing() {
        scene = new Scene(true);

        scene.down(BUTTON_X, PAST_SECTION_Y);
        scene.move(BODY_X, PAST_SECTION_Y);
        scene.up(BODY_X, PAST_SECTION_Y);
        scene.idle();

        // The button keeps the gesture it took, and the body never gets one.
        assertEquals(0, scene.buttonClicks);
        assertEquals(0, scene.bodyClicks);
        assertTrue(scene.body.touches.isEmpty());
    }

    @Test
    public void appTakingTheGestureToDragCancelsTheViewAndKeepsTheDrag() {
        scene = new Scene(true);
        scene.root.takeOverOnMove = true;

        scene.down(BUTTON_X, PAST_SECTION_Y);
        scene.move(BUTTON_X, PAST_SECTION_Y - 20);
        scene.move(BUTTON_X, PAST_SECTION_Y - 40);
        scene.up(BUTTON_X, PAST_SECTION_Y - 40);
        scene.idle();

        assertEquals(List.of(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_CANCEL), scene.button.actions());
        assertEquals(0, scene.buttonClicks);
        assertTrue(scene.root.dragged);
        assertNull(scene.dock.router.getTarget());

        // The next gesture is not the one of the drag.
        scene.root.takeOverOnMove = false;
        scene.tap(BUTTON_X, PAST_SECTION_Y);
        assertEquals(1, scene.buttonClicks);
    }

    @Test
    public void cancelDuringAGestureCancelsTheViewOnceAndIgnoresTheRest() {
        scene = new Scene(true);

        scene.down(BUTTON_X, PAST_SECTION_Y);
        scene.dock.router.cancel();
        scene.dock.router.cancel();
        scene.move(BUTTON_X, PAST_SECTION_Y + 5);
        scene.up(BUTTON_X, PAST_SECTION_Y + 5);
        scene.idle();

        assertEquals(List.of(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_CANCEL), scene.button.actions());
        assertEquals(0, scene.buttonClicks);
        assertEquals(0, scene.behindClicks);
    }

    @Test
    public void gestureThatNoViewTakesDoesNotReachThePageBehind() {
        scene = new Scene(false);

        assertTrue(scene.down(BODY_X, PAST_SECTION_Y));
        scene.move(BODY_X + 5, PAST_SECTION_Y);
        scene.up(BODY_X + 5, PAST_SECTION_Y);
        scene.idle();

        assertEquals(0, scene.behindClicks);
        assertEquals(0, scene.bodyClicks);
        assertNull(scene.dock.router.getTarget());

        // The area is released with the gesture.
        scene.tap(BODY_X, SECTION_BOTTOM + 200);
        assertEquals(1, scene.behindClicks);
    }

    @Test
    public void touchOutsideTheAreaIsLeftToWhatIsBehindIt() {
        scene = new Scene(true);

        // Below the moved miniplayer, where the navigation bar is.
        scene.down(BODY_X, MINIPLAYER_TOP + MINIPLAYER_HEIGHT + 30);
        scene.up(BODY_X, MINIPLAYER_TOP + MINIPLAYER_HEIGHT + 30);
        scene.idle();

        assertEquals(1, scene.behindClicks);
        assertEquals(0, scene.bodyClicks);
        assertEquals(0, scene.buttonClicks);
    }

    @Test
    public void noGroupOfViewsLeavesTheTouchToWhatIsBehindIt() {
        scene = new Scene(true);
        scene.dock.group = null;

        scene.tap(BUTTON_X, PAST_SECTION_Y);

        assertEquals(1, scene.behindClicks);
        assertEquals(0, scene.buttonClicks);
        assertNull(scene.dock.router.getTarget());
    }

    /**
     * The views a miniplayer has in a layout that does not reach where the merge draws it.
     */
    private final class Scene {
        final Root root;
        final View behind;
        final Dock dock;
        final Recording body;
        final Recording button;

        int behindClicks;
        int bodyClicks;
        int buttonClicks;

        private long downTime = 1000;

        Scene(boolean bodyClickable) {
            Activity activity = controller.get();
            root = new Root(activity);

            behind = new View(activity);
            behind.setOnClickListener(view -> behindClicks++);
            root.addView(behind, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            dock = new Dock(activity);
            root.addView(dock, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            FrameLayout page = new FrameLayout(activity);
            root.addView(page, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            FrameLayout section = new FrameLayout(activity);
            FrameLayout.LayoutParams sectionParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, MINIPLAYER_HEIGHT);
            sectionParams.topMargin = SECTION_TOP;
            sectionParams.leftMargin = SECTION_LEFT;
            page.addView(section, sectionParams);

            LinearLayout miniplayer = new LinearLayout(activity);
            miniplayer.setOrientation(LinearLayout.HORIZONTAL);
            section.addView(miniplayer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, MINIPLAYER_HEIGHT));

            body = new Recording(activity);
            if (bodyClickable) body.setOnClickListener(view -> bodyClicks++);
            miniplayer.addView(body, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));

            button = new Recording(activity);
            button.setOnClickListener(view -> buttonClicks++);
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(BUTTON_WIDTH, BUTTON_HEIGHT);
            buttonParams.gravity = Gravity.CENTER_VERTICAL;
            miniplayer.addView(button, buttonParams);

            // The merge draws the miniplayer lower than the app laid it out.
            miniplayer.setTranslationY(SHIFT);

            activity.setContentView(root, new ViewGroup.LayoutParams(WIDTH, HEIGHT));
            idle();
            assertEquals(MINIPLAYER_HEIGHT, section.getHeight());
            assertEquals(SECTION_TOP, section.getTop());

            int[] origin = new int[2];
            root.getLocationInWindow(origin);
            dock.group = section;
            dock.area.set(origin[0], origin[1] + MINIPLAYER_TOP,
                    origin[0] + WIDTH, origin[1] + MINIPLAYER_TOP + MINIPLAYER_HEIGHT);
        }

        void idle() {
            shadowOf(Looper.getMainLooper()).idle();
        }

        void tap(float x, float y) {
            down(x, y);
            up(x, y);
            idle();
        }

        boolean down(float x, float y) {
            downTime += 1000;
            return send(MotionEvent.ACTION_DOWN, downTime, x, y);
        }

        boolean move(float x, float y) {
            return send(MotionEvent.ACTION_MOVE, downTime + 10, x, y);
        }

        boolean up(float x, float y) {
            return send(MotionEvent.ACTION_UP, downTime + 20, x, y);
        }

        private boolean send(int action, long time, float x, float y) {
            MotionEvent event = MotionEvent.obtain(downTime, time, action, x, y, 0);
            try {
                return root.dispatchTouchEvent(event);
            } finally {
                event.recycle();
            }
        }
    }

    /**
     * The layout the pages are in. It can take a gesture over, as the player does to be dragged.
     */
    private static final class Root extends FrameLayout {
        boolean takeOverOnMove;
        boolean dragged;

        Root(Context context) {
            super(context);
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent event) {
            return takeOverOnMove && event.getActionMasked() == MotionEvent.ACTION_MOVE;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_MOVE) dragged = true;
            return true;
        }
    }

    /**
     * What the dock does with the touches it gets.
     */
    private static final class Dock extends View {
        final MusicGlassDockTouchRouter router = new MusicGlassDockTouchRouter();
        final RectF area = new RectF();
        ViewGroup group;
        int received;

        Dock(Context context) {
            super(context);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            received++;
            return router.route(this, event, area, group);
        }
    }

    private record Touch(int action, float x, float y) {
    }

    /**
     * A view that has the click of a view and tells the touches it got.
     */
    private static final class Recording extends View {
        final List<Touch> touches = new ArrayList<>();

        Recording(Context context) {
            super(context);
        }

        List<Integer> actions() {
            List<Integer> actions = new ArrayList<>();
            for (Touch touch : touches) actions.add(touch.action());
            return actions;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            touches.add(new Touch(event.getActionMasked(), event.getX(), event.getY()));
            return super.onTouchEvent(event);
        }
    }
}
