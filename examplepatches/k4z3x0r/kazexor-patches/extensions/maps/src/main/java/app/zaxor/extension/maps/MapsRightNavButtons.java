package app.zaxor.extension.maps;

/**
 * Runtime ON/OFF and configurable dp controller for elevating right-side navigation
 * buttons (Search, Mute, Report, Media) above the media bar in portrait mode.
 */
public final class MapsRightNavButtons {
    private MapsRightNavButtons() {}

    public static boolean shouldElevate(boolean originalFlag) {
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS) {
            ZaxorMapsPrefs.recordHit("nav_buttons.elevate");
            return true;
        }
        return originalFlag;
    }

    public static int applyElevationDp(int calculatedDp) {
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS) {
            int minDp = ZaxorMapsPrefs.ELEVATE_NAV_DP;
            return Math.max(calculatedDp, minDp);
        }
        return calculatedDp;
    }
}
