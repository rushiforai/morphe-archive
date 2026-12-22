package app.template.extension.phaseai.wildlife;

/** Selected-patch registry for VPN by Google; the patch rewrites the selected getters. */
public final class WildlifeSettingsStatus {
    private static boolean telemetry;
    private static boolean compatibility;
    private static boolean eligibilityUi;

    private WildlifeSettingsStatus() {}

    public static boolean telemetry() {
        return telemetry;
    }

    public static boolean compatibility() {
        return compatibility;
    }

    public static boolean eligibilityUi() {
        return eligibilityUi;
    }

    public static void setInstalledForTests(String name, boolean installed) {
        if ("telemetry".equals(name)) telemetry = installed;
        else if ("compatibility".equals(name)) compatibility = installed;
        else if ("eligibilityUi".equals(name)) eligibilityUi = installed;
        else throw new IllegalArgumentException("Unknown status: " + name);
    }
}
