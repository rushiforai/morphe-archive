/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

/** Asks {@link CameraShutter} about a photo without a camera, which a probe can't open. */
public final class CameraShutterForTests {
    private CameraShutterForTests() {}

    /** Whether a photo taken now would be asked to skip its shutter sound. */
    public static boolean quiets() {
        boolean[] skipped = {false};
        CameraShutter.quiet(on -> {
            if (!on) skipped[0] = true;
            return true;
        });
        CameraShutter.forgetForTests();
        return skipped[0];
    }
}
