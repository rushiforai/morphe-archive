package app.template.extension.phaseai.minimax;

/** Selected-patch registry for MiniMax; patches rewrite the public methods to return true. */
public final class MiniMaxSettingsStatus {
    private static boolean telemetry;
    private static boolean gatedModels;
    private static boolean bundledWebAssets;

    private MiniMaxSettingsStatus() {}

    public static boolean telemetry() {
        return telemetry;
    }

    public static boolean gatedModels() {
        return gatedModels;
    }

    public static boolean bundledWebAssets() {
        return bundledWebAssets;
    }

    public static void setInstalledForTests(String name, boolean installed) {
        if ("telemetry".equals(name)) telemetry = installed;
        else if ("gatedModels".equals(name)) gatedModels = installed;
        else if ("bundledWebAssets".equals(name)) bundledWebAssets = installed;
        else throw new IllegalArgumentException("Unknown status: " + name);
    }
}
