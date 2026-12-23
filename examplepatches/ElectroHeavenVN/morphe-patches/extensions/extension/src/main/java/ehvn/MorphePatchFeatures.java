package ehvn;

/**
 * Build-time feature flags \[will be\] read by ZaloXposed to decide
 * which features should be visible for configuration inside the
 * ZaloXposed settings menu.
 */
public final class MorphePatchFeatures
{
    private MorphePatchFeatures() { }

    public static boolean enableChatHead() { return false; }
    public static boolean enableTTLOverride() { return false; }
    public static boolean enableAntiRecall() { return false; }
    public static boolean enableAntiDelete() { return false; }
    public static boolean allowShareHiddenStickerPack() { return false; }
    public static boolean disableFullscreenEffects() { return false; }
    public static boolean isOriginalQualityDefault() { return false; }
    public static boolean enableSilentTyping() { return false; }
    public static boolean blockSendSeen() { return false; }
    public static boolean hideMediaBox() { return false; }
    public static boolean hideBizBox() { return false; }
    public static boolean isBlockAdsAndTracking() { return false; }
    public static boolean enableCustomBackground() { return false; }
    public static boolean enableExtendedConversationMenu() { return false; }
    public static boolean enableBottomRowCustomization() { return false; }
    public static boolean enableCustomRingtone() { return false; }
    public static boolean unlockZCloud() { return false; }
    public static boolean unlockZStyle() { return false; }
    public static boolean enableFakeGroupRole() { return false; }
    public static boolean restoreProfileMusic() { return false; }
    public static boolean restoreGoogleDriveBackup() { return false; }
    public static boolean enableCustomTheme() { return false; }
}