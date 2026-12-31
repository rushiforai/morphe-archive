/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-08.
 */

package app.morphe.extension.music.patches;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.os.Looper;
import android.view.Gravity;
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

/**
 * The views are the ones of the player page when it is collapsed: the section of the miniplayer in the bottom layer
 * the app moves, the artwork of the player next to that layer, and the app that places the artwork on the slot of
 * it in the miniplayer from where the miniplayer is, as it does at every layout.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MusicGlassDockShiftTest {
    private static final int WIDTH = 1000;
    private static final int HEIGHT = 2000;
    private static final int LAYER_TOP = 1000;
    private static final int MINIPLAYER_HEIGHT = 68;
    private static final int SLOT_SIZE = 48;
    private static final int SLOT_TOP = (MINIPLAYER_HEIGHT - SLOT_SIZE) / 2;
    private static final float OFFSET = 24;

    /**
     * The translation the app gives the layer and the artwork on its own, for the move of the player.
     */
    private static final float LAYER_TRANSLATION = 30;
    private static final float ARTWORK_TRANSLATION = 5;

    private final MusicGlassDockShift shift = new MusicGlassDockShift();
    private final MusicGlassArtworkTransform transform = new MusicGlassArtworkTransform();
    private final MusicGlassArtworkTransform.Handoff handoff = new MusicGlassArtworkTransform.Handoff();

    private ActivityController<Activity> controller;
    private FrameLayout layer;
    private FrameLayout section;
    private LinearLayout miniplayer;
    private View slot;
    private View timeBar;
    private FrameLayout pager;
    private View artwork;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = controller.get();

        FrameLayout page = new FrameLayout(activity);

        layer = new FrameLayout(activity);
        FrameLayout.LayoutParams layerParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, MINIPLAYER_HEIGHT * 3);
        layerParams.topMargin = LAYER_TOP;
        page.addView(layer, layerParams);
        layer.setTranslationY(LAYER_TRANSLATION);

        section = new FrameLayout(activity);
        layer.addView(section, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, MINIPLAYER_HEIGHT));

        miniplayer = new LinearLayout(activity);
        miniplayer.setOrientation(LinearLayout.HORIZONTAL);
        section.addView(miniplayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, MINIPLAYER_HEIGHT));

        slot = new View(activity);
        LinearLayout.LayoutParams slotParams = new LinearLayout.LayoutParams(SLOT_SIZE, SLOT_SIZE);
        slotParams.gravity = Gravity.CENTER_VERTICAL;
        miniplayer.addView(slot, slotParams);

        timeBar = new View(activity);
        FrameLayout.LayoutParams timeBarParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 4);
        timeBarParams.gravity = Gravity.BOTTOM;
        section.addView(timeBar, timeBarParams);

        pager = new FrameLayout(activity);
        section.addView(pager, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        artwork = new View(activity);
        page.addView(artwork, new FrameLayout.LayoutParams(SLOT_SIZE, SLOT_SIZE));
        artwork.setTranslationY(ARTWORK_TRANSLATION);

        activity.setContentView(page, new ViewGroup.LayoutParams(WIDTH, HEIGHT));
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(SLOT_TOP, slot.getTop());
    }

    @After
    public void tearDown() {
        controller.close();
    }

    @Test
    public void layoutOfTheAppReadsTheSameSlotWhileTheMiniplayerIsMovedDown() {
        final float undocked = readSlotLikeTheApp();

        position(OFFSET, 1f);

        assertEquals(undocked, readSlotLikeTheApp(), 0f);
        assertEquals(0f, miniplayer.getTranslationY(), 0f);
        assertEquals(OFFSET, shift.getApplied(miniplayer), 0f);

        restore();

        assertEquals(undocked, readSlotLikeTheApp(), 0f);
        assertEquals(0f, shift.getApplied(miniplayer), 0f);
    }

    @Test
    public void artworkStaysOnItsSlotThroughLayoutsAndRepeatedCollapses() {
        for (int collapse = 0; collapse < 3; collapse++) {
            // The player opens, which puts everything back, and collapses again.
            restore();
            placeArtworkLikeTheApp();
            position(OFFSET, 1f);
            assertArtworkOnSlot();

            // Layouts of the app while docked, from a touch or the pager, read the miniplayer and place the
            // artwork again, and the move is made again before the next frame.
            for (int layout = 0; layout < 3; layout++) {
                placeArtworkLikeTheApp();
                position(OFFSET, 1f);
                assertArtworkOnSlot();
            }
        }
    }

    @Test
    public void sectionIsMovedOnceWithTheViewsDrawnAlongWithTheMiniplayer() {
        final int miniplayerBefore = windowTop(miniplayer);
        final int timeBarBefore = windowTop(timeBar);
        final int pagerBefore = windowTop(pager);

        position(OFFSET, 1f);
        position(OFFSET, 1f);

        assertEquals(miniplayerBefore + OFFSET, windowTop(miniplayer), 0f);
        assertEquals(timeBarBefore + OFFSET, windowTop(timeBar), 0f);
        assertEquals(pagerBefore + OFFSET, windowTop(pager), 0f);

        // The views in the section have no move of their own, or they would be moved twice.
        assertEquals(0f, miniplayer.getTranslationY(), 0f);
        assertEquals(0f, timeBar.getTranslationY(), 0f);
        assertEquals(0f, pager.getTranslationY(), 0f);
        assertEquals(OFFSET, section.getTranslationY(), 0f);
    }

    @Test
    public void artworkInsideTheMovedSectionIsNotMovedAgain() {
        ((ViewGroup) artwork.getParent()).removeView(artwork);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(SLOT_SIZE, SLOT_SIZE);
        params.topMargin = SLOT_TOP - (int) ARTWORK_TRANSLATION;
        pager.addView(artwork, params);
        shadowOf(Looper.getMainLooper()).idle();
        final int before = windowTop(artwork);

        position(OFFSET, 1f);

        assertEquals(before + OFFSET, windowTop(artwork), 0f);
        assertEquals(ARTWORK_TRANSLATION, artwork.getTranslationY(), 0f);
    }

    @Test
    public void restoreGivesBackTheTranslationOfTheAppToEveryView() {
        position(OFFSET, 1f);

        restore();

        assertEquals(0f, section.getTranslationY(), 0f);
        assertEquals(ARTWORK_TRANSLATION, artwork.getTranslationY(), 0f);
        assertEquals(LAYER_TRANSLATION, layer.getTranslationY(), 0f);

        // Nothing is left to move again.
        restore();
        assertEquals(ARTWORK_TRANSLATION, artwork.getTranslationY(), 0f);
    }

    /**
     * What the layout of the app reads at every measure to find the slot of the artwork in the miniplayer: where
     * the miniplayer is in its section, and where the slot is in the miniplayer.
     */
    private float readSlotLikeTheApp() {
        return miniplayer.getY() + slot.getY();
    }

    /**
     * Places the artwork on its slot as the app does, on the layer it is next to, and not moving it if it is there.
     */
    private void placeArtworkLikeTheApp() {
        final float target = layer.getTop() + layer.getTranslationY() + readSlotLikeTheApp();
        if (artwork.getY() != target) artwork.setY(target);
    }

    @Test
    public void growingCoverStaysCenteredThroughDragReversalAcrossDockThreshold() {
        artwork.layout(0, 1050, 96, 1146);
        artwork.setPivotY(48);
        artwork.setTranslationY(12f);

        for (float alpha : new float[]{1f, 0.86f, 0.84f, 0.65f, 0.84f, 0.86f, 1f}) {
            layer.setTranslationY(LAYER_TRANSLATION * alpha);
            position(alpha == 1f ? OFFSET : 0, alpha);
            assertEquals(SLOT_SIZE, artwork.getHeight() * artwork.getScaleY(), 0.01f);
            assertArtworkOnSlot();
        }

        restore();
        assertEquals(12f, artwork.getTranslationY(), 0f);
        assertEquals(1f, artwork.getScaleY(), 0f);
    }

    @Test
    public void fadingCardContainsGrowingCoverOnHoldAndReversalWithEitherDockSetting() {
        for (float offset : new float[]{0, OFFSET}) {
            position(offset, 1f);
            for (float alpha : new float[]{0.65f, 0.4f, 0.25f, 0.08f, 0.08f, 0.25f, 0.4f, 0.65f, 1f}) {
                int size = SLOT_SIZE + Math.round((1 - alpha) * 240);
                layer.setTranslationY(LAYER_TRANSLATION - (1 - alpha) * 160);
                artwork.layout(0, 1000, size, 1000 + size);
                artwork.setPivotY(size / 2f);
                artwork.setTranslationY(110f);

                position(alpha == 1f ? offset : 0, alpha);
                assertArtworkOnSlot();
                assertEquals(SLOT_SIZE, size * artwork.getScaleY(), 0.01f);
            }
            restore();
        }
    }

    @Test
    public void spinningWideCoverCentersItsClippedSquareEvenWithAnOffCenterPivot() {
        artwork.layout(0, 0, 192, 96);
        artwork.setPivotX(0);
        artwork.setPivotY(0);
        artwork.setRotation(90f);
        position(0, 0.12f);

        // Rotation about the origin sends the scaled center (48, 24) to (-24, 48).
        assertEquals(SLOT_SIZE / 2f, artwork.getTranslationX() - 24, 0.01f);
        assertEquals(LAYER_TOP + LAYER_TRANSLATION + MINIPLAYER_HEIGHT / 2f,
                artwork.getTranslationY() + 48, 0.01f);
    }

    @Test
    public void hiddenCardReleasesLatestTransformAndRetracesTheSamePathWithoutDrift() {
        position(OFFSET, 1f);
        artwork.setTranslationY(90f);
        artwork.setScaleX(1.5f);
        position(0, 0.08f);
        assertArtworkOnSlot();

        layer.setTranslationY(LAYER_TRANSLATION - MINIPLAYER_HEIGHT * 1.5f);
        position(0, 0);
        float halfway = artwork.getTranslationY();
        assertEquals(1.25f, artwork.getScaleX(), 0f);
        position(0, 0);
        assertEquals(halfway, artwork.getTranslationY(), 0f);

        artwork.setTranslationX(33f);
        layer.setTranslationY(LAYER_TRANSLATION - MINIPLAYER_HEIGHT * 4);
        position(0, 0);
        assertEquals(90f, artwork.getTranslationY(), 0f);
        assertEquals(33f, artwork.getTranslationX(), 0f);
        assertEquals(1.5f, artwork.getScaleX(), 0f);

        layer.setTranslationY(LAYER_TRANSLATION - MINIPLAYER_HEIGHT * 1.5f);
        position(0, 0);
        assertEquals(halfway, artwork.getTranslationY(), 0f);
        layer.setTranslationY(LAYER_TRANSLATION);
        position(0, 0.08f);
        assertArtworkOnSlot();
    }

    @Test
    public void hiddenRowThatStopsMovingStillHandsOffAsThePlayerPageOpens() {
        int[] card = {0, 1100};
        handoff.weight(card, 1000, MINIPLAYER_HEIGHT, true, true);
        assertEquals(0.5f, handoff.weight(card, 898, MINIPLAYER_HEIGHT, false, true), 0.001f);
        assertEquals(998, card[1]);
        assertEquals(0f, handoff.weight(card, 0, MINIPLAYER_HEIGHT, false, false), 0f);
    }

    private void position(float offset, float alpha) {
        shift.apply(miniplayer, offset);
        int[] card = new int[2];
        int[] parent = new int[2];
        miniplayer.getLocationInWindow(card);
        ((View) artwork.getParent()).getLocationInWindow(parent);
        float weight = handoff.weight(card, 0, MINIPLAYER_HEIGHT, alpha > 0, true);
        if (weight == 0) {
            transform.restore(artwork);
            return;
        }
        transform.fit(artwork, card, parent, WIDTH, MINIPLAYER_HEIGHT, 0, SLOT_SIZE, false, weight);
    }

    private void restore() {
        shift.restore();
        transform.restore(artwork);
    }

    private void assertArtworkOnSlot() {
        assertEquals(windowTop(slot), windowTop(artwork), 0f);
    }

    private static int windowTop(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        return location[1];
    }
}
