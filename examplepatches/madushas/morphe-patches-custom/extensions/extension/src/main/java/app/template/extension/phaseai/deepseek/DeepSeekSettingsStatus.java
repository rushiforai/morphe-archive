package app.template.extension.phaseai.deepseek;

/** Selected-patch registry for DeepSeek; patches rewrite the public methods to return true. */
public final class DeepSeekSettingsStatus {
    private static boolean knobs;
    private static boolean trackers;
    private static boolean updatePrompts;
    private static boolean expertVision;
    private static boolean accountSwitcher;

    private DeepSeekSettingsStatus() {}

    public static boolean accountSwitcher() {
        return accountSwitcher;
    }

    public static boolean knobs() {
        return knobs;
    }

    public static boolean trackers() {
        return trackers;
    }

    public static boolean updatePrompts() {
        return updatePrompts;
    }

    public static boolean expertVision() {
        return expertVision;
    }

    public static void setInstalledForTests(String name, boolean installed) {
        if ("knobs".equals(name)) knobs = installed;
        else if ("trackers".equals(name)) trackers = installed;
        else if ("updatePrompts".equals(name)) updatePrompts = installed;
        else if ("expertVision".equals(name)) expertVision = installed;
        else if ("accountSwitcher".equals(name)) accountSwitcher = installed;
        else throw new IllegalArgumentException("Unknown status: " + name);
    }
}