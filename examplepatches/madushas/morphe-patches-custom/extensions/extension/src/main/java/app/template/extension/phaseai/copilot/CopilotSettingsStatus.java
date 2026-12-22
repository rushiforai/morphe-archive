package app.template.extension.phaseai.copilot;

/** Selected-patch registry for Microsoft Copilot (Office hub); patches rewrite the getters. */
public final class CopilotSettingsStatus {
    private static boolean telemetry;
    private static boolean updatePrompts;
    private static boolean developerTools;
    private static boolean googleSignIn;
    private static boolean skipOnboarding;
    private static boolean hideUpsells;

    private CopilotSettingsStatus() {}

    public static boolean telemetry() { return telemetry; }

    public static boolean updatePrompts() { return updatePrompts; }

    public static boolean developerTools() { return developerTools; }

    public static boolean googleSignIn() { return googleSignIn; }

    public static boolean skipOnboarding() { return skipOnboarding; }

    public static boolean hideUpsells() { return hideUpsells; }

    public static void setInstalledForTests(String name, boolean installed) {
        if ("telemetry".equals(name)) telemetry = installed;
        else if ("updatePrompts".equals(name)) updatePrompts = installed;
        else if ("developerTools".equals(name)) developerTools = installed;
        else if ("googleSignIn".equals(name)) googleSignIn = installed;
        else if ("skipOnboarding".equals(name)) skipOnboarding = installed;
        else if ("hideUpsells".equals(name)) hideUpsells = installed;
        else throw new IllegalArgumentException("Unknown status: " + name);
    }
}
