package me.toidicakhia.extension.locket;

/** Maps VisionCamera's mirror mode to CameraX while honouring the Extra switch. */
public final class LocketMirror {

    private LocketMirror() {
    }

    public static int value(Object mode) {
        String name = String.valueOf(mode);
        if ("ON".equals(name)) {
            return LocketSettings.isMirrorFrontActive() ? 1 : 0;
        }
        if ("OFF".equals(name)) {
            return 0;
        }
        return 2;
    }
}
