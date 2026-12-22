package app.template.extension.phaseai.liner;

/** Selected-patch registry for Liner; patches rewrite the public methods to return true. */
public final class LinerSettingsStatus {
    private static boolean telemetry;
    private static boolean ads;

    private LinerSettingsStatus() {}

    public static boolean telemetry() {
        return telemetry;
    }

    public static boolean ads() {
        return ads;
    }

    public static void setInstalledForTests(String name, boolean installed) {
        if ("telemetry".equals(name)) telemetry = installed;
        else if ("ads".equals(name)) ads = installed;
        else throw new IllegalArgumentException("Unknown status: " + name);
    }
}
