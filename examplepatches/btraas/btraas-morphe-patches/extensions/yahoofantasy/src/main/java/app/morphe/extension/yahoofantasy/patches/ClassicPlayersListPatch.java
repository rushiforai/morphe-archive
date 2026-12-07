package app.morphe.extension.yahoofantasy.patches;

import app.morphe.extension.yahoofantasy.settings.Settings;

/**
 * Brings back the league's Players tab from before May 2026.
 */
@SuppressWarnings("unused")
public final class ClassicPlayersListPatch {
    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * Injection point.
     *
     * @param redesign If the app shows the redesigned Players tab.
     */
    public static boolean useRedesign(boolean redesign) {
        return redesign && !Settings.CLASSIC_PLAYERS_LIST.get();
    }
}
