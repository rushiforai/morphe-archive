package app.dabrogost.extension.twitch.gql;

/**
 * Compile-time feature flags toggled by individual Morphe patches at patch time.
 *
 * <p>Each boolean getter defaults to {@code false} and has its bytecode body replaced with
 * {@code return true} when its corresponding patch is applied.
 */
public final class GqlFeedFilterConfig {
    public static final String TAG = "MorpheTwitchFilter";

    private GqlFeedFilterConfig() {
    }

    public static boolean isHideStoriesEnabled() {
        return false;
    }

    public static boolean isHideRecapsEnabled() {
        return false;
    }

    public static boolean isHideFollowingTurboEnabled() {
        return false;
    }

    public static boolean isHideContinueWatchingEnabled() {
        return false;
    }

    public static boolean isHideOfflineChannelsEnabled() {
        return false;
    }

    public static boolean isHidePromoBannersEnabled() {
        return false;
    }

    public static boolean isHideGiftLeaderboardEnabled() {
        return false;
    }

    public static boolean isHideHypeTrainEnabled() {
        return false;
    }

    public static boolean isHideBannersEnabled() {
        return false;
    }

    public static boolean isHideExtensionIconsEnabled() {
        return false;
    }

    public static boolean isHideExtensionPanelsEnabled() {
        return false;
    }

    public static boolean isHideExtensionVideoOverlaysEnabled() {
        return false;
    }

    public static boolean isAnyExtensionFilterEnabled() {
        return isHideExtensionIconsEnabled()
                || isHideExtensionPanelsEnabled()
                || isHideExtensionVideoOverlaysEnabled();
    }

    public static boolean isDisableComscoreEnabled() {
        return false;
    }

    public static boolean isDisableCrashReportingEnabled() {
        return false;
    }

    public static boolean isAnyPrivacyBlockEnabled() {
        return isDisableComscoreEnabled() || isDisableCrashReportingEnabled();
    }

    public static boolean isAnyFilterEnabled() {
        return isHideStoriesEnabled()
                || isHideRecapsEnabled()
                || isHideFollowingTurboEnabled()
                || isHideContinueWatchingEnabled()
                || isHideOfflineChannelsEnabled()
                || isHidePromoBannersEnabled()
                || isHideGiftLeaderboardEnabled()
                || isHideHypeTrainEnabled()
                || isHideBannersEnabled()
                || isAnyExtensionFilterEnabled()
                || isAnyPrivacyBlockEnabled();
    }
}
