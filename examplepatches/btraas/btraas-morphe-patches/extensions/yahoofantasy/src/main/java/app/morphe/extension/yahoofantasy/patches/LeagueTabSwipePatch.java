package app.morphe.extension.yahoofantasy.patches;

import app.morphe.extension.yahoofantasy.settings.Settings;

/**
 * Stops swiping from moving between the tabs of the league screen.
 */
@SuppressWarnings("unused")
public final class LeagueTabSwipePatch {
    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * Injection point.
     *
     * @param enabled If the app turns swiping between the league tabs on.
     */
    public static boolean isSwipeEnabled(boolean enabled) {
        return enabled && !Settings.DISABLE_LEAGUE_TAB_SWIPE.get();
    }
}
