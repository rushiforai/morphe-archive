package app.template.extension.phaseai.grok;

/** Selected-patch registry. Each selected Kotlin patch rewrites its method to return true. */
public final class GrokSettingsStatus {
    private static boolean settings;
    private static boolean debugMenu;
    private static boolean watermark;
    private static boolean promotions;
    private static boolean trackers;
    private static boolean sessionReplay;
    private static boolean paywall;
    private static boolean premiumReminders;

    private GrokSettingsStatus() {
    }

    public static boolean settings() {
        return settings;
    }

    public static boolean debugMenu() {
        return debugMenu;
    }

    public static boolean watermark() {
        return watermark;
    }

    public static boolean promotions() {
        return promotions;
    }

    public static boolean trackers() {
        return trackers;
    }

    public static boolean sessionReplay() {
        return sessionReplay;
    }

    public static boolean paywall() {
        return paywall;
    }

    public static boolean premiumReminders() {
        return premiumReminders;
    }

    /** JVM-only patch-presence control; patched APKs rewrite the public methods instead. */
    static void setInstalledForTests(String name, boolean installed) {
        if ("settings".equals(name)) settings = installed;
        else if ("debugMenu".equals(name)) debugMenu = installed;
        else if ("watermark".equals(name)) watermark = installed;
        else if ("promotions".equals(name)) promotions = installed;
        else if ("trackers".equals(name)) trackers = installed;
        else if ("sessionReplay".equals(name)) sessionReplay = installed;
        else if ("paywall".equals(name)) paywall = installed;
        else if ("premiumReminders".equals(name)) premiumReminders = installed;
        else throw new IllegalArgumentException("Unknown status: " + name);
    }
}
