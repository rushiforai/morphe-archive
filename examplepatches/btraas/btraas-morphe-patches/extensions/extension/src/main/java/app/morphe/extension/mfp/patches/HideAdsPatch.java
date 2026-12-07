package app.morphe.extension.mfp.patches;

import java.util.regex.Pattern;

import app.morphe.extension.mfp.settings.Settings;

@SuppressWarnings("unused")
public final class HideAdsPatch {

    /**
     * Matches MyFitnessPal remote feature flags that control ads, e.g.
     * "native-app-ads-today-android-2026-09", "bid-cache-today-home-top-android-2025-10",
     * "today-ad-roadblock-android-2026-09", "ad-placement-today-details-android-2026-10".
     * Matches whole dash separated words only, so "adopt-..." and "adaptive-..." are not matched.
     */
    private static final Pattern AD_FLAG = Pattern.compile(
            "(^|-)(ad|ads|bid-cache|roadblock|digital-turbine)(-|$)");

    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    private static boolean hideAds() {
        try {
            return Settings.HIDE_ADS.get();
        } catch (Exception ex) {
            return true;
        }
    }

    static boolean isAdFlag(String flagName) {
        return isPatchIncluded() && hideAds() && AD_FLAG.matcher(flagName).find();
    }

    /**
     * Injection point. Called with the "user has the ad free entitlement" result
     * of the Today screen ad card visibility check.
     *
     * @return True to remove the ad card and its empty space.
     */
    public static boolean hideTodayAdCard(boolean isAdFree) {
        return isAdFree || hideAds();
    }

    /**
     * Injection point. Called with the "diary v2 milestone 1" flag result where the
     * full diary screen builds its ad slot configuration.
     *
     * @return False to skip the ad slot and its empty space.
     */
    public static boolean showDiaryAdSlot(boolean original) {
        return original && !hideAds();
    }

    /**
     * Injection point. Called at the start of Google Mobile Ads banner loading.
     *
     * @return If the ad request should be dropped.
     */
    public static boolean blockBannerAd() {
        return hideAds();
    }
}
