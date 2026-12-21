package dev.filmcraft.extension.neofilm;

/**
 * Runtime hooks for remembering camera controls (zoom ratio and flash toggle)
 * that NeoFilm does not persist in DataStore between sessions.
 * Respects live toggles configured in FilmCraft Settings.
 */
@SuppressWarnings("unused")
public final class CameraPrefsHook {
    private CameraPrefsHook() {
    }

    public static void onZoomChanged(float zoomRatio) {
        if (NeoFilmPrefs.isRememberZoomEnabled()) {
            NeoFilmPrefs.saveZoomRatio(zoomRatio);
        }
    }

    public static float getInitialZoom(float defaultZoom) {
        if (!NeoFilmPrefs.isRememberZoomEnabled()) {
            return defaultZoom;
        }
        return NeoFilmPrefs.loadZoomRatio(defaultZoom);
    }

    public static void onFlashChanged(boolean enabled) {
        if (NeoFilmPrefs.isRememberFlashEnabled()) {
            NeoFilmPrefs.saveFlashEnabled(enabled);
        }
    }

    public static boolean getInitialFlash(boolean defaultFlash) {
        if (!NeoFilmPrefs.isRememberFlashEnabled()) {
            return defaultFlash;
        }
        return NeoFilmPrefs.loadFlashEnabled(defaultFlash);
    }

    public static void onResetAllSettings() {
        NeoFilmPrefs.clearRememberedCameraState();
    }
}
