package app.template.extension.phaseai.kimi;

/** Selected-patch registry for Kimi; patches rewrite the public methods to return true. */
public final class KimiSettingsStatus {
    private static boolean trackers;
    private static boolean gatedModels;
    private static boolean abFeatures;
    private static boolean debugPanels;
    private static boolean asrProvider;

    private KimiSettingsStatus() {}

    public static boolean trackers() {
        return trackers;
    }

    public static boolean gatedModels() {
        return gatedModels;
    }

    public static boolean abFeatures() {
        return abFeatures;
    }

    public static boolean asrProvider() {
        return asrProvider;
    }

    public static boolean debugPanels() {
        return debugPanels;
    }

    public static void setInstalledForTests(String name, boolean installed) {
        if ("trackers".equals(name)) trackers = installed;
        else if ("gatedModels".equals(name)) gatedModels = installed;
        else if ("abFeatures".equals(name)) abFeatures = installed;
        else if ("debugPanels".equals(name)) debugPanels = installed;
        else if ("asrProvider".equals(name)) asrProvider = installed;
        else throw new IllegalArgumentException("Unknown status: " + name);
    }
}
