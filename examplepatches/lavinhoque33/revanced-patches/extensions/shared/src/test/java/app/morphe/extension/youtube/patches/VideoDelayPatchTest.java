/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;

import android.content.pm.PackageInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class VideoDelayPatchTest {
    private static final long POSITION_US = 10_000_000L;

    @Before
    public void setUp() throws ReflectiveOperationException {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, app);

        BaseSettings.DEBUG.save(false);
        Settings.VIDEO_DELAY.save(0);
        Settings.VIDEO_DELAY_BLUETOOTH_ONLY.save(false);
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        Settings.VIDEO_DELAY.save(0);
        Settings.VIDEO_DELAY_BLUETOOTH_ONLY.save(false);
        setBluetoothAudioConnected(false);
    }

    @Test
    public void positiveDelayHoldsTheVideoBack() {
        Settings.VIDEO_DELAY.save(250);

        assertEquals(POSITION_US - 250_000L, VideoDelayPatch.delayPositionUs(POSITION_US));
    }

    @Test
    public void negativeDelayAdvancesTheVideoByTheSameAmount() {
        Settings.VIDEO_DELAY.save(-250);

        assertEquals(POSITION_US + 250_000L, VideoDelayPatch.delayPositionUs(POSITION_US));
    }

    @Test
    public void zeroDelayAndMissingPositionPassThrough() {
        assertEquals(POSITION_US, VideoDelayPatch.delayPositionUs(POSITION_US));

        Settings.VIDEO_DELAY.save(-5000);
        assertEquals(Long.MIN_VALUE, VideoDelayPatch.delayPositionUs(Long.MIN_VALUE));
        Settings.VIDEO_DELAY.save(5000);
        assertEquals(Long.MIN_VALUE, VideoDelayPatch.delayPositionUs(Long.MIN_VALUE));
    }

    @Test
    public void bothEndsOfTheRangeAreHonored() {
        Settings.VIDEO_DELAY.save(-5000);
        assertEquals(POSITION_US + 5_000_000L, VideoDelayPatch.delayPositionUs(POSITION_US));

        Settings.VIDEO_DELAY.save(5000);
        assertEquals(POSITION_US - 5_000_000L, VideoDelayPatch.delayPositionUs(POSITION_US));
    }

    @Test
    public void storedValuesOutsideTheRangeAreClampedOnEachSide() {
        Settings.VIDEO_DELAY.save(-9999);
        assertEquals(POSITION_US + 5_000_000L, VideoDelayPatch.delayPositionUs(POSITION_US));

        Settings.VIDEO_DELAY.save(9999);
        assertEquals(POSITION_US - 5_000_000L, VideoDelayPatch.delayPositionUs(POSITION_US));
    }

    @Test
    public void delayDoesNotOverflowNearTheLimitsOfThePosition() {
        Settings.VIDEO_DELAY.save(-5000);
        assertEquals(Long.MAX_VALUE - 4_999_999L, VideoDelayPatch.delayPositionUs(Long.MAX_VALUE - 9_999_999L));

        Settings.VIDEO_DELAY.save(5000);
        assertEquals(-4_999_999L, VideoDelayPatch.delayPositionUs(1L));
    }

    @Test
    public void bluetoothOnlyLeavesThePositionAloneWithoutBluetoothForBothSigns() throws ReflectiveOperationException {
        Settings.VIDEO_DELAY_BLUETOOTH_ONLY.save(true);
        setBluetoothAudioConnected(false);

        Settings.VIDEO_DELAY.save(-250);
        assertEquals(POSITION_US, VideoDelayPatch.delayPositionUs(POSITION_US));

        Settings.VIDEO_DELAY.save(250);
        assertEquals(POSITION_US, VideoDelayPatch.delayPositionUs(POSITION_US));
    }

    @Test
    public void bluetoothOnlyAppliesBothSignsWhileBluetoothAudioIsConnected() throws ReflectiveOperationException {
        Settings.VIDEO_DELAY_BLUETOOTH_ONLY.save(true);
        setBluetoothAudioConnected(true);

        Settings.VIDEO_DELAY.save(-250);
        assertEquals(POSITION_US + 250_000L, VideoDelayPatch.delayPositionUs(POSITION_US));

        Settings.VIDEO_DELAY.save(250);
        assertEquals(POSITION_US - 250_000L, VideoDelayPatch.delayPositionUs(POSITION_US));
    }

    @Test
    public void delayWithoutTheBluetoothRestrictionIgnoresTheConnectedDevices() throws ReflectiveOperationException {
        setBluetoothAudioConnected(false);
        Settings.VIDEO_DELAY.save(-100);

        assertEquals(POSITION_US + 100_000L, VideoDelayPatch.delayPositionUs(POSITION_US));
    }

    /**
     * Sets the state the audio device callback keeps, and marks the callback registered so that the
     * test never depends on the audio devices of the test environment.
     */
    private static void setBluetoothAudioConnected(boolean connected) throws ReflectiveOperationException {
        Field registered = VideoDelayPatch.class.getDeclaredField("deviceCallbackRegistered");
        registered.setAccessible(true);
        registered.setBoolean(null, true);

        Field state = VideoDelayPatch.class.getDeclaredField("bluetoothAudioConnected");
        state.setAccessible(true);
        state.setBoolean(null, connected);
    }
}
