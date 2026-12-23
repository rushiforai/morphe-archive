/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.hardware.Camera;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Telegram's camera takes a photo through Camera.takePicture, and Android plays the shutter sound
 * for it from the camera service (#165). Telegram's own code plays no camera sound: no
 * MediaActionSound, no SoundPool, and its videos (the attachment menu's, a story's and a round
 * video's) record through its own encoder, which Android doesn't sound for. With
 * {@link Settings#MUTE_CAMERA_SHUTTER} on, the camera is asked to skip the sound right before each
 * photo, through Camera.enableShutterSound(false), Android's own switch for it. Phones sold where the
 * law requires the sound refuse that, and the photo is taken with it as before.
 */
public final class CameraShutter {
    /** Whether a camera in this process was asked to skip the sound, so turning the switch off asks for it back. */
    private static volatile boolean quieted;

    private CameraShutter() {}

    /** Android's shutter sound switch on one camera, as Camera.enableShutterSound answers it. */
    interface Sound {
        boolean enable(boolean on);
    }

    /**
     * Called in place of Telegram's Camera.takePicture in CameraController.takePicture, with the same
     * arguments. The photo is taken exactly as Telegram asked, whatever the sound question answers.
     */
    public static void takePicture(Camera camera, Camera.ShutterCallback shutter, Camera.PictureCallback raw,
                                   Camera.PictureCallback jpeg) {
        if (camera != null) quiet(camera::enableShutterSound);
        camera.takePicture(shutter, raw, jpeg);
    }

    /** Asks [sound] to skip the shutter with the switch on, and to play it again once it's off after that. */
    static void quiet(Sound sound) {
        boolean on = on();
        try {
            if (on) {
                quieted = true;
                if (sound.enable(false)) {
                    HookStatus.counted(FamilyNames.REAR_CAMERA_FIRST, "shutter sound skipped");
                } else {
                    HookStatus.counted(FamilyNames.REAR_CAMERA_FIRST, "this phone keeps the shutter sound");
                }
            } else if (quieted) {
                sound.enable(true);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.REAR_CAMERA_FIRST, "shutter sound", failure);
        }
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        HookStatus.invoked(FamilyNames.REAR_CAMERA_FIRST);
        try {
            return Utils.settingsReady() && Settings.MUTE_CAMERA_SHUTTER.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.REAR_CAMERA_FIRST, "shutter switch", failure);
            return false;
        }
    }

    /** Forgets that a camera was quieted, for tests. */
    static void forgetForTests() {
        quieted = false;
    }
}
