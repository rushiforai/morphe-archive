/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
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

        shift.apply(miniplayer, artwork, OFFSET);

        assertEquals(undocked, readSlotLikeTheApp(), 0f);
        assertEquals(0f, miniplayer.getTranslationY(), 0f);
        assertEquals(OFFSET, shift.getApplied(miniplayer), 0f);

        shift.restore();

        assertEquals(undocked, readSlotLikeTheApp(), 0f);
        assertEquals(0f, shift.getApplied(miniplayer), 0f);
    }

    @Test
    public void artworkStaysOnItsSlotThroughLayoutsAndRepeatedCollapses() {
        for (int collapse = 0; collapse < 3; collapse++) {
            // The player opens, which puts everything back, and collapses again.
            shift.apply(miniplayer, artwork, 0);
            placeArtworkLikeTheApp();
            shift.apply(miniplayer, artwork, OFFSET);
            assertArtworkOnSlot();

            // Layouts of the app while docked, from a touch or the pager, read the miniplayer and place the
            // artwork again, and the move is made again before the next frame.
            for (int layout = 0; layout < 3; layout++) {
                placeArtworkLikeTheApp();
                shift.apply(miniplayer, artwork, OFFSET);
                assertArtworkOnSlot();
            }
        }
    }

    @Test
    public void sectionIsMovedOnceWithTheViewsDrawnAlongWithTheMiniplayer() {
        final int miniplayerBefore = windowTop(miniplayer);
        final int timeBarBefore = windowTop(timeBar);
        final int pagerBefore = windowTop(pager);

        shift.apply(miniplayer, artwork, OFFSET);
        shift.apply(miniplayer, artwork, OFFSET);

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
        pager.addView(artwork, new FrameLayout.LayoutParams(SLOT_SIZE, SLOT_SIZE));
        shadowOf(Looper.getMainLooper()).idle();
        final int before = windowTop(artwork);

        shift.apply(miniplayer, artwork, OFFSET);

        assertEquals(before + OFFSET, windowTop(artwork), 0f);
        assertEquals(ARTWORK_TRANSLATION, artwork.getTranslationY(), 0f);
    }

    @Test
    public void restoreGivesBackTheTranslationOfTheAppToEveryView() {
        shift.apply(miniplayer, artwork, OFFSET);

        shift.restore();

        assertEquals(0f, section.getTranslationY(), 0f);
        assertEquals(ARTWORK_TRANSLATION, artwork.getTranslationY(), 0f);
        assertEquals(LAYER_TRANSLATION, layer.getTranslationY(), 0f);

        // Nothing is left to move again.
        shift.restore();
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

    private void assertArtworkOnSlot() {
        assertEquals(windowTop(slot), windowTop(artwork), 0f);
    }

    private static int windowTop(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        return location[1];
    }
}
