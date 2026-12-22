/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.EnumSet;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * No tap sound when saving (#67): Android's click on a Save button and in a Save to sheet goes with
 * the switch on, or on the button while a picked sound plays for the save, and comes back after.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class SilentSavesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void setUp() {
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.SILENT_SAVE_TAPS));
    }

    @After public void tearDown() {
        Settings.SILENT_SAVE_TAPS.resetToDefault();
        Settings.CUSTOM_SAVE_SOUND.resetToDefault();
        SaveSound.PICKED.resetToDefault();
        SilentSaves.tapSoundForTests(-1);
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
    }

    private static View view() {
        return new View(RuntimeEnvironment.getApplication());
    }

    @Test public void aSaveButtonLosesItsClickOnlyWhileTheSwitchIsOn() {
        View button = view();
        SilentSaves.saveButton(button);
        assertTrue("off by default", button.isSoundEffectsEnabled());
        Settings.SILENT_SAVE_TAPS.save(true);
        SilentSaves.saveButton(button);
        assertFalse(button.isSoundEffectsEnabled());
        SilentSaves.saveButton(button);
        assertFalse("a second pin on the same button", button.isSoundEffectsEnabled());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        SilentSaves.saveButton(button);
        assertTrue("paused, a reused button clicks again", button.isSoundEffectsEnabled());
    }

    @Test public void aPickedSoundTakesTheClickOfItsOwnSaveToo() {
        View button = view();
        SaveSound.PICKED.save("content://sounds/1");
        SilentSaves.saveButton(button);
        assertTrue("picked, with Custom save sound off", button.isSoundEffectsEnabled());
        Settings.CUSTOM_SAVE_SOUND.save(true);
        SilentSaves.saveButton(button);
        assertFalse("one save, one sound", button.isSoundEffectsEnabled());
        SaveSound.PICKED.save("");
        SilentSaves.saveButton(button);
        assertTrue("nothing picked", button.isSoundEffectsEnabled());
    }

    @Test public void withoutItsHooksTheButtonIsLeftAlone() {
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        Settings.SILENT_SAVE_TAPS.save(true);
        Settings.CUSTOM_SAVE_SOUND.save(true);
        SaveSound.PICKED.save("content://sounds/1");
        View button = view();
        SilentSaves.saveButton(button);
        assertTrue(button.isSoundEffectsEnabled());
        SilentSaves.saveButton(null);
        SilentSaves.sheet(null);
    }

    @Test public void aSheetIsSilentThroughAndThroughAndSoIsABoardThatLoadsLater() {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Context context = controller.get();
            LinearLayout sheet = new LinearLayout(context);
            FrameLayout row = new FrameLayout(context);
            View board = new View(context);
            row.addView(board);
            sheet.addView(row);
            Settings.SILENT_SAVE_TAPS.save(true);
            SilentSaves.sheet(sheet);
            for (View view : new View[] {sheet, row, board}) assertFalse(view.isSoundEffectsEnabled());

            controller.get().setContentView(sheet);
            ShadowLooper.idleMainLooper();
            FrameLayout later = new FrameLayout(context);
            View laterBoard = new View(context);
            later.addView(laterBoard);
            sheet.addView(later);
            assertTrue("before it's laid out", laterBoard.isSoundEffectsEnabled());
            ShadowLooper.idleMainLooper();
            assertFalse(later.isSoundEffectsEnabled());
            assertFalse("a board that loaded with the sheet open", laterBoard.isSoundEffectsEnabled());
        }
    }

    @Test public void offOrPausedASheetKeepsItsClicks() {
        LinearLayout sheet = new LinearLayout(RuntimeEnvironment.getApplication());
        View board = view();
        sheet.addView(board);
        SilentSaves.sheet(sheet);
        assertTrue(board.isSoundEffectsEnabled());
        Settings.SILENT_SAVE_TAPS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        SilentSaves.sheet(sheet);
        assertTrue(sheet.isSoundEffectsEnabled());
        assertTrue(board.isSoundEffectsEnabled());
    }

    @Test public void onlyPinterestsTapSoundIsQuieted() {
        Context context = RuntimeEnvironment.getApplication();
        SilentSaves.tapSoundForTests(77);
        assertFalse("off by default", SilentSaves.quiets(context, 77));
        Settings.SILENT_SAVE_TAPS.save(true);
        assertTrue(SilentSaves.quiets(context, 77));
        assertFalse("the chime", SilentSaves.quiets(context, 78));
        assertFalse(SilentSaves.quiets(null, 77));
        SilentSaves.tapSoundForTests(0);
        assertFalse("a build without the sound", SilentSaves.quiets(context, 0));
    }

    @Test public void theSwitchStartsOff() {
        assertEquals(false, Settings.SILENT_SAVE_TAPS.defaultValue);
    }
}
