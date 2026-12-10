package app.aqua.extension.facebook.settings;

/**
 * Compile-time patch registration flags for Facebook. Each Aqua Facebook patch flips its flag
 * method to return true so Aqua Settings only exposes options for patches actually applied.
 */
@SuppressWarnings("unused")
public final class FacebookSettings {
    private FacebookSettings() { }

    public static boolean hideAdsRegistered() { return false; }

    public static boolean focusModeRegistered() { return false; }

    public static boolean externalBrowserRegistered() { return false; }

    public static boolean hideMetaAiRegistered() { return false; }

    public static boolean hideNavTabsRegistered() { return false; }

    public static boolean disableUpdatePromptsRegistered() { return false; }

    public static boolean anonymousStoryViewRegistered() { return false; }

    public static boolean disableAutoRefreshRegistered() { return false; }

    public static boolean antiStalkConfirmRegistered() { return false; }

    public static boolean mediaDownloaderRegistered() { return false; }

    public static boolean allowScreenshotsRegistered() { return false; }

    public static boolean copyEverythingRegistered() { return false; }

    public static boolean liquidGlassNavRegistered() { return false; }

    public static boolean checkPatchUpdatesRegistered() { return false; }
}
