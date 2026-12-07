package app.zaxor.extension.maps;

/**
 * Runtime ON/OFF controller for Android 15/16 Live Update promoted navigation notifications.
 * When NO_LIVE_UPDATE is enabled, clears android.requestPromotedOngoing so Maps posts
 * a standard ongoing notification instead of a promoted Live Update pill.
 */
public final class MapsLiveUpdateControl {
    private MapsLiveUpdateControl() {}

    public static boolean filterPromotedOngoing(boolean requested) {
        ZaxorMapsPrefs.recordHit("notification.live_update");
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.NO_LIVE_UPDATE) {
            return false;
        }
        return requested;
    }
}
