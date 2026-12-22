/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;

import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.PausedProcess;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

/** The two controls Hide video overlays hands over on PineDrama: the Full screen pill and the Report gate. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
@LooperMode(LooperMode.Mode.PAUSED)
public class FeedOverlayControlsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private boolean originalFullscreen;

    @Before public void prepare() {
        originalFullscreen = Settings.HIDE_FULLSCREEN_BUTTON.get();
        Settings.HIDE_FULLSCREEN_BUTTON.save(true);
        FeedOverlayControls.resolveForTests("view_rootview", 1001);
    }

    @After public void restore() {
        PausedProcess.set(false);
        HookStatus.clear();
        Settings.HIDE_FULLSCREEN_BUTTON.save(originalFullscreen);
        Settings.HIDE_FEED_REPORT_BUTTON.resetToDefault();
    }

    /** The regional Report gate closes only with its own switch, and Pause hands PineDrama's answer back. */
    @Test public void theReportButtonGateIsLeftAloneUntilItsSwitchIsOn() {
        assertEquals(Boolean.FALSE, Settings.HIDE_FEED_REPORT_BUTTON.defaultValue);
        assertFalse("the Report switch should need no restart", Settings.HIDE_FEED_REPORT_BUTTON.rebootApp);
        assertFalse("the Full screen switch closed the Report gate", FeedOverlayControls.shouldHideReportButton());
        Settings.HIDE_FEED_REPORT_BUTTON.save(true);
        assertTrue(FeedOverlayControls.shouldHideReportButton());
        PausedProcess.set(true);
        assertFalse("a paused HushPine still closed the gate", FeedOverlayControls.shouldHideReportButton());
        PausedProcess.set(false);
        assertTrue(String.join(" ", HookStatus.report()).contains("feed report button"));
    }

    @Test public void theFullScreenPillAloneIsHiddenAndKeepsItsClickWhenItComesBack() {
        try (Fixture f = new Fixture()) {
            int[] clicks = {0};
            f.fullscreen.setOnClickListener(v -> clicks[0]++);
            FeedOverlayControls.bindFullscreen(f.fullscreen);
            idle();
            assertEquals(View.GONE, f.fullscreen.getVisibility());
            assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS, f.fullscreen.getImportantForAccessibility());
            assertEquals(View.VISIBLE, f.other.getVisibility());
            assertEquals(View.VISIBLE, f.cell.getVisibility());
            Settings.HIDE_FULLSCREEN_BUTTON.save(false);
            f.layout();
            assertEquals(View.VISIBLE, f.fullscreen.getVisibility());
            assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO, f.fullscreen.getImportantForAccessibility());
            f.fullscreen.performClick();
            assertEquals(1, clicks[0]);
        }
    }

    /** PineDrama shows the pill again as each landscape video binds; the next layout pass hides it again. */
    @Test public void aPillPineDramaShowsAgainIsHiddenAgainAndADetachedOneIsPutBack() {
        try (Fixture f = new Fixture()) {
            FeedOverlayControls.bindFullscreen(f.fullscreen);
            idle();
            f.fullscreen.setVisibility(View.VISIBLE);
            f.layout();
            assertEquals(View.GONE, f.fullscreen.getVisibility());
            f.cell.removeView(f.fullscreen);
            assertEquals("a recycled pill came back hidden", View.VISIBLE, f.fullscreen.getVisibility());
            f.cell.addView(f.fullscreen);
            idle();
            assertEquals(View.GONE, f.fullscreen.getVisibility());
        }
    }

    @Test public void outsideAFeedCellOrWithNoCellIdNothingIsHidden() {
        try (Fixture f = new Fixture()) {
            f.cell.setId(77);
            FeedOverlayControls.bindFullscreen(f.fullscreen);
            idle();
            assertEquals(View.VISIBLE, f.fullscreen.getVisibility());
        }
        try (Fixture f = new Fixture()) {
            FeedOverlayControls.resolveForTests("view_rootview", 0);
            FeedOverlayControls.bindFullscreen(f.fullscreen);
            idle();
            assertEquals(View.VISIBLE, f.fullscreen.getVisibility());
        }
    }

    @Test public void offDoesNothingAndAnInvisibleOrGonePillKeepsThatState() {
        Settings.HIDE_FULLSCREEN_BUTTON.save(false);
        try (Fixture f = new Fixture()) {
            FeedOverlayControls.bindFullscreen(f.fullscreen);
            idle();
            assertEquals(View.VISIBLE, f.fullscreen.getVisibility());
            assertEquals(Boolean.FALSE, Settings.HIDE_FULLSCREEN_BUTTON.defaultValue);
        }
        for (int visibility : new int[]{View.INVISIBLE, View.GONE}) {
            Settings.HIDE_FULLSCREEN_BUTTON.save(true);
            try (Fixture f = new Fixture()) {
                f.fullscreen.setVisibility(visibility);
                FeedOverlayControls.bindFullscreen(f.fullscreen);
                idle();
                Settings.HIDE_FULLSCREEN_BUTTON.save(false);
                f.layout();
                assertEquals(visibility, f.fullscreen.getVisibility());
            }
        }
    }

    private static void idle() {
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static final class Fixture implements AutoCloseable {
        final ActivityController<Activity> owner = Robolectric.buildActivity(Activity.class).setup().visible();
        final Activity activity = owner.get();
        final FrameLayout cell = new FrameLayout(activity);
        final View fullscreen = new View(activity);
        final View other = new View(activity);

        Fixture() {
            cell.setId(1001);
            FrameLayout content = new FrameLayout(activity);
            content.addView(cell, new FrameLayout.LayoutParams(400, 500));
            cell.addView(fullscreen, new FrameLayout.LayoutParams(150, 40));
            cell.addView(other, new FrameLayout.LayoutParams(40, 40));
            activity.setContentView(content);
            idle();
        }

        void layout() {
            cell.getViewTreeObserver().dispatchOnGlobalLayout();
            idle();
        }

        @Override public void close() {
            owner.close();
        }
    }
}
