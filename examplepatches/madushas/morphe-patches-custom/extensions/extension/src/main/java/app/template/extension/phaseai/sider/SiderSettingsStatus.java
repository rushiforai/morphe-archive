package app.template.extension.phaseai.sider;

/** Selected-patch registry for Sider; patches rewrite the public methods to return true. */
public final class SiderSettingsStatus {
    private static boolean telemetry;
    private static boolean firebaseAnalytics;
    private static boolean awsAnalytics;
    private static boolean push;
    private static boolean promotions;

    private SiderSettingsStatus() {}

    public static boolean telemetry() {
        return telemetry;
    }

    public static boolean firebaseAnalytics() {
        return firebaseAnalytics;
    }

    public static boolean awsAnalytics() {
        return awsAnalytics;
    }

    public static boolean push() {
        return push;
    }

    public static boolean promotions() {
        return promotions;
    }

    public static void setInstalledForTests(String name, boolean installed) {
        if ("telemetry".equals(name)) telemetry = installed;
        else if ("firebaseAnalytics".equals(name)) firebaseAnalytics = installed;
        else if ("awsAnalytics".equals(name)) awsAnalytics = installed;
        else if ("push".equals(name)) push = installed;
        else if ("promotions".equals(name)) promotions = installed;
        else throw new IllegalArgumentException("Unknown status: " + name);
    }
}
