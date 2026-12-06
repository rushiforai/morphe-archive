package io.github.matthewriley05.machu.extension.mars;

/**
 * Maps a Mars wallpaper service class name to its desk position. Injected
 * into SuperWallpaperUtils.getSuperWallpaperHomePosition() so the official
 * position lookup never needs to read or write MIUI Settings.Secure keys.
 */
@SuppressWarnings("unused")
public final class MarsPosition {

    private MarsPosition() {
    }

    /**
     * @param className The wallpaper service class name.
     * @return 0-4 for a known Mars service, or -1 to fall back to the app's
     *         original lookup.
     */
    public static int get(String className) {
        if (className == null) {
            return -1;
        }
        if (className.endsWith("MarsSuperWallpaper1")) {
            return 1;
        }
        if (className.endsWith("MarsSuperWallpaper2")) {
            return 2;
        }
        if (className.endsWith("MarsSuperWallpaper3")) {
            return 3;
        }
        if (className.endsWith("MarsSuperWallpaper4")) {
            return 4;
        }
        if (className.endsWith("MarsSuperWallpaper")) {
            return 0;
        }
        return -1;
    }
}
