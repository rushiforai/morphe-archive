/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.*;

import android.app.Activity;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.util.EnumSet;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Volume buttons change pins (#48): with the switch on, volume down pages the pin page in front to
 * the next pin and volume up to the one before, and Pinterest never sees the press or its release,
 * so the volume stays put. Anywhere else the key goes on as it came.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class VolumeKeysTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int DOWN = KeyEvent.KEYCODE_VOLUME_DOWN;
    private static final int UP = KeyEvent.KEYCODE_VOLUME_UP;

    private Activity activity;
    private FrameLayout holder;

    @Before public void setUp() {
        activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.VOLUME_KEYS));
        Settings.VOLUME_KEYS_CHANGE_PINS.save(true);
        holder = new FrameLayout(activity);
        activity.setContentView(holder);
        HookStatus.snapshotAndClear();
    }

    @After public void tearDown() {
        // Lets go of anything a test left held, so the next one starts clean.
        VolumeKeys.up(activity, DOWN, null);
        VolumeKeys.up(activity, UP, null);
        Settings.VOLUME_KEYS_CHANGE_PINS.resetToDefault();
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        HookStatus.snapshotAndClear();
    }

    private static void settle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static boolean counted(String what) {
        return String.join("\n", HookStatus.report()).contains(what);
    }

    private PinPageArrowsTest.LockablePager opened(int pins) {
        PinPageArrowsTest.LockablePager pager = new PinPageArrowsTest.LockablePager(activity, pins);
        PinPageArrows.pager(pager);
        holder.addView(pager, 0);
        settle();
        return pager;
    }

    private static KeyEvent press(int code, int repeat) {
        long now = SystemClock.uptimeMillis();
        return new KeyEvent(now, now, KeyEvent.ACTION_DOWN, code, repeat);
    }

    private static KeyEvent release(int code) {
        long now = SystemClock.uptimeMillis();
        return new KeyEvent(now, now, KeyEvent.ACTION_UP, code, 0);
    }

    /** A whole press and release, true when both went to the pin page. */
    private boolean click(int code) {
        int down = VolumeKeys.down(activity, code, press(code, 0));
        int up = VolumeKeys.up(activity, code, release(code));
        assertEquals("press and release go the same way", down, up);
        return down == VolumeKeys.TAKEN;
    }

    @Test
    public void downGoesToTheNextPinAndUpToTheOneBefore() {
        PinPageArrowsTest.LockablePager pager = opened(3);
        assertTrue(click(DOWN));
        assertEquals(1, pager.getCurrentItem());
        assertTrue(click(DOWN));
        assertEquals(2, pager.getCurrentItem());
        assertTrue("on the last pin the press is still taken, not a volume change", click(DOWN));
        assertEquals(2, pager.getCurrentItem());
        assertTrue(click(UP));
        assertEquals(1, pager.getCurrentItem());
        assertTrue(counted("volume button changed the pin"));
    }

    @Test
    public void theArrowsSwitchDoesNotMatter() {
        Settings.PIN_PAGE_ARROWS.save(false);
        try {
            PinPageArrowsTest.LockablePager pager = opened(3);
            assertEquals("no arrows drawn", 1, holder.getChildCount());
            assertTrue(click(DOWN));
            assertEquals(1, pager.getCurrentItem());
        } finally {
            Settings.PIN_PAGE_ARROWS.resetToDefault();
        }
    }

    @Test
    public void aHeldButtonMovesOnePinAndItsRepeatsAreTakenToo() {
        PinPageArrowsTest.LockablePager pager = opened(3);
        assertEquals(VolumeKeys.TAKEN, VolumeKeys.down(activity, DOWN, press(DOWN, 0)));
        assertEquals(VolumeKeys.TAKEN, VolumeKeys.down(activity, DOWN, press(DOWN, 1)));
        assertEquals(VolumeKeys.TAKEN, VolumeKeys.down(activity, DOWN, press(DOWN, 2)));
        assertEquals(VolumeKeys.TAKEN, VolumeKeys.up(activity, DOWN, release(DOWN)));
        assertEquals("one pin for one press", 1, pager.getCurrentItem());
    }

    @Test
    public void aRepeatOfAPressThePinPageNeverTookGoesOn() {
        Settings.VOLUME_KEYS_CHANGE_PINS.save(false);
        PinPageArrowsTest.LockablePager pager = opened(3);
        assertEquals(DOWN, VolumeKeys.down(activity, DOWN, press(DOWN, 0)));
        Settings.VOLUME_KEYS_CHANGE_PINS.save(true);
        assertEquals("turned on mid-press, the rest of it still changes the volume",
                DOWN, VolumeKeys.down(activity, DOWN, press(DOWN, 1)));
        assertEquals(DOWN, VolumeKeys.up(activity, DOWN, release(DOWN)));
        assertEquals(0, pager.getCurrentItem());
    }

    @Test
    public void aReleaseThatNeverCameDoesNotCarryOverToTheNextPress() {
        opened(3);
        assertEquals(VolumeKeys.TAKEN, VolumeKeys.down(activity, UP, press(UP, 0)));
        Settings.VOLUME_KEYS_CHANGE_PINS.save(false);
        assertEquals(UP, VolumeKeys.down(activity, UP, press(UP, 0)));
        assertEquals("the new press's release goes on too", UP, VolumeKeys.up(activity, UP, release(UP)));
    }

    @Test
    public void turnedOffBeforeTheReleaseItGoesOnAndIsNotHeldOver() {
        PinPageArrowsTest.LockablePager pager = opened(3);
        assertEquals(VolumeKeys.TAKEN, VolumeKeys.down(activity, DOWN, press(DOWN, 0)));
        Settings.VOLUME_KEYS_CHANGE_PINS.save(false);
        assertEquals("off since the press, the release goes on", DOWN, VolumeKeys.up(activity, DOWN, release(DOWN)));
        Settings.VOLUME_KEYS_CHANGE_PINS.save(true);
        assertEquals("no press was taken since, so this release goes on too", DOWN, VolumeKeys.up(activity, DOWN, release(DOWN)));
        assertEquals(1, pager.getCurrentItem());
    }

    @Test
    public void offPausedOrWithoutTheHookTheButtonsChangeTheVolume() {
        PinPageArrowsTest.LockablePager pager = opened(3);
        Settings.VOLUME_KEYS_CHANGE_PINS.save(false);
        assertFalse(VolumeKeys.on());
        assertFalse(click(DOWN));

        Settings.VOLUME_KEYS_CHANGE_PINS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(VolumeKeys.on());
        assertFalse(click(DOWN));
        PauseForTests.resume();

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertFalse(VolumeKeys.on());
        assertFalse(click(DOWN));
        assertEquals(0, pager.getCurrentItem());
    }

    @Test
    public void withNoPinPageInFrontTheButtonsChangeTheVolume() {
        assertFalse("nothing open", click(DOWN));
        // #67: a diagnostic report tells a press with no pin page found from one a pin page took.
        assertTrue(counted("volume button found no pin page"));
        assertFalse(counted("volume button changed the pin"));

        PinPageArrowsTest.LockablePager pager = opened(3);
        pager.setVisibility(View.GONE);
        assertFalse("a pin page under another screen", click(DOWN));
        pager.setVisibility(View.VISIBLE);

        Activity other = Robolectric.buildActivity(Activity.class).setup().visible().get();
        assertEquals("a pin page in another activity", DOWN, VolumeKeys.down(other, DOWN, press(DOWN, 0)));
        assertEquals(DOWN, VolumeKeys.up(other, DOWN, release(DOWN)));
        assertEquals(DOWN, VolumeKeys.down(null, DOWN, press(DOWN, 0)));
        assertEquals(DOWN, VolumeKeys.up(null, DOWN, release(DOWN)));

        holder.removeView(pager);
        settle();
        assertFalse("a pin page that was closed", click(DOWN));
        assertEquals(0, pager.getCurrentItem());
    }

    @Test
    public void otherKeysGoOnUntouched() {
        opened(3);
        int[] keys = {KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_VOLUME_MUTE, KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_MEDIA_NEXT};
        for (int key : keys) {
            assertEquals(key, VolumeKeys.down(activity, key, press(key, 0)));
            assertEquals(key, VolumeKeys.up(activity, key, release(key)));
        }
        assertEquals(0, VolumeKeys.direction(KeyEvent.KEYCODE_BACK));
        assertEquals(1, VolumeKeys.direction(DOWN));
        assertEquals(-1, VolumeKeys.direction(UP));
    }

    @Test
    public void thePinPageThatCameOnLastTakesThePress() {
        PinPageArrowsTest.LockablePager under = opened(3);
        FrameLayout top = new FrameLayout(activity);
        holder.addView(top);
        PinPageArrowsTest.LockablePager front = new PinPageArrowsTest.LockablePager(activity, 3);
        PinPageArrows.pager(front);
        top.addView(front);
        settle();

        assertTrue(click(DOWN));
        assertEquals(1, front.getCurrentItem());
        assertEquals(0, under.getCurrentItem());

        holder.removeView(top);
        settle();
        assertTrue("with the top one closed, the one under it takes the next press", click(DOWN));
        assertEquals(1, under.getCurrentItem());
    }
}
