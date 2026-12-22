package app.template.extension.phaseai.pixelstudio;

/** Selected-patch registry for Pixel Studio; patches rewrite the public methods to return true. */
public final class PixelStudioSettingsStatus {
    private static boolean telemetry;

    private PixelStudioSettingsStatus() {}

    public static boolean telemetry() {
        return telemetry;
    }

    public static void setInstalledForTests(String name, boolean installed) {
        if ("telemetry".equals(name)) telemetry = installed;
        else throw new IllegalArgumentException("Unknown status: " + name);
    }
}
