package app.notknownn.extension.smartlauncher;

import android.content.Context;

final class DualWallpaperApply implements Runnable {
    private final Context c;
    private final String path;
    private final int which;

    DualWallpaperApply(Context c, String path, int which) {
        this.c = c;
        this.path = path;
        this.which = which;
    }

    public void run() {
        DualWallpaper.apply(c, path, which);
    }
}
