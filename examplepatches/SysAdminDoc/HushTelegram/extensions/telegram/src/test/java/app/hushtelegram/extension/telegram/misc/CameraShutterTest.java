/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.hardware.Camera;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowCamera;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.shared.SettingsContextRule;

/** Mute the camera shutter (#165): Android's own shutter switch, asked right before each photo. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CameraShutterTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.MUTE_CAMERA_SHUTTER);
        Settings.MUTE_CAMERA_SHUTTER.resetToDefault();
        CameraShutter.forgetForTests();
        ShadowCamera.clearCameraInfo();
        HookStatus.clear();
    }

    /** Off, the photo is taken as Telegram asked and the camera keeps its sound. */
    @Test public void offByDefaultThePhotoKeepsItsSound() {
        assertFalse(Settings.MUTE_CAMERA_SHUTTER.get());
        Camera camera = Camera.open();
        AtomicInteger taken = new AtomicInteger();
        CameraShutter.takePicture(camera, null, null, (data, which) -> taken.incrementAndGet());
        assertEquals("the photo is taken", 1, taken.get());
        assertTrue(shadowOf(camera).isShutterSoundEnabled());
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.REAR_CAMERA_FIRST));
    }

    /** On, the camera is asked to skip the sound before the photo, and every callback still runs. */
    @Test public void onThePhotoIsTakenWithoutTheShutterSound() {
        Settings.MUTE_CAMERA_SHUTTER.save(true);
        Camera camera = Camera.open();
        List<String> calls = new ArrayList<>();
        CameraShutter.takePicture(camera, () -> calls.add("shutter"), (data, which) -> calls.add("raw"),
                (data, which) -> calls.add("jpeg " + shadowOf(which).isShutterSoundEnabled()));
        assertEquals("the sound was already off when the photo was taken",
                java.util.Arrays.asList("shutter", "raw", "jpeg false"), calls);
        assertFalse(shadowOf(camera).isShutterSoundEnabled());
    }

    /** Turning the switch off while the camera is open gives the next photo its sound back. */
    @Test public void turningTheSwitchOffBringsTheSoundBack() {
        Settings.MUTE_CAMERA_SHUTTER.save(true);
        Camera camera = Camera.open();
        CameraShutter.takePicture(camera, null, null, null);
        assertFalse(shadowOf(camera).isShutterSoundEnabled());
        Settings.MUTE_CAMERA_SHUTTER.save(false);
        CameraShutter.takePicture(camera, null, null, null);
        assertTrue(shadowOf(camera).isShutterSoundEnabled());
    }

    /** A phone that must sound the shutter says no, and the photo is still taken, with the sound. */
    @Test public void aPhoneThatMustSoundTheShutterKeepsIt() {
        Camera.CameraInfo info = new Camera.CameraInfo();
        info.canDisableShutterSound = false;
        ShadowCamera.addCameraInfo(0, info);
        Settings.MUTE_CAMERA_SHUTTER.save(true);
        Camera camera = Camera.open(0);
        AtomicInteger taken = new AtomicInteger();
        CameraShutter.takePicture(camera, null, null, (data, which) -> taken.incrementAndGet());
        assertEquals(1, taken.get());
        assertTrue(shadowOf(camera).isShutterSoundEnabled());
        assertTrue(String.join("\n", HookStatus.report()).contains("this phone keeps the shutter sound"));
    }

    /** Pause, an early start, an unreadable switch or a camera that throws all leave the sound alone. */
    @Test public void pausingAnEarlyStartOrAFailureKeepsTheSound() {
        Settings.MUTE_CAMERA_SHUTTER.save(true);
        List<Boolean> asked = new ArrayList<>();
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            CameraShutter.quiet(on -> asked.add(on));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> CameraShutter.quiet(on -> asked.add(on)));
        SettingReadsForTests.breakReads(Settings.MUTE_CAMERA_SHUTTER);
        CameraShutter.quiet(on -> asked.add(on));
        assertTrue("nothing was asked while off: " + asked, asked.isEmpty());
        assertFalse(HookStatus.missing(FamilyNames.REAR_CAMERA_FIRST).isEmpty());

        SettingReadsForTests.mend(Settings.MUTE_CAMERA_SHUTTER);
        CameraShutter.quiet(on -> { throw new IllegalStateException("camera released"); });
        Camera camera = Camera.open();
        AtomicInteger taken = new AtomicInteger();
        CameraShutter.takePicture(camera, null, null, (data, which) -> taken.incrementAndGet());
        assertEquals("a failed question never costs the photo", 1, taken.get());
    }
}
