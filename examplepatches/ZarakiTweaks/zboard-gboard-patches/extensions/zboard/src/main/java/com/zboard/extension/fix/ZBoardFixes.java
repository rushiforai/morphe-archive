package com.zboard.extension.fix;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.zboard.extension.settings.ZBoardSettingsActivity;
import com.zboard.extension.wallpaper.ZBoardWallpaperManager;

import java.io.File;
import java.lang.ref.WeakReference;

public final class ZBoardFixes {
    private static volatile boolean importing;
    private static volatile WeakReference<ZBoardSettingsActivity> activeActivityRef;

    private ZBoardFixes() {
    }

    /** Tracks the latest active settings activity so async imports refresh even after rotation. */
    public static void setActiveSettingsActivity(ZBoardSettingsActivity activity) {
        activeActivityRef = activity != null ? new WeakReference<>(activity) : null;
    }

    /** Applies the photo's EXIF orientation; returns the input if anything fails. */
    public static Bitmap orient(Bitmap src, File file) {
        if (src == null || file == null) return src;
        try {
            int o = new ExifInterface(file.getAbsolutePath())
                    .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            Matrix m = new Matrix();
            switch (o) {
                case ExifInterface.ORIENTATION_FLIP_HORIZONTAL: m.setScale(-1, 1); break;
                case ExifInterface.ORIENTATION_ROTATE_180: m.setRotate(180); break;
                case ExifInterface.ORIENTATION_FLIP_VERTICAL: m.setScale(1, -1); break;
                case ExifInterface.ORIENTATION_TRANSPOSE: m.setRotate(90); m.postScale(-1, 1); break;
                case ExifInterface.ORIENTATION_ROTATE_90: m.setRotate(90); break;
                case ExifInterface.ORIENTATION_TRANSVERSE: m.setRotate(270); m.postScale(-1, 1); break;
                case ExifInterface.ORIENTATION_ROTATE_270: m.setRotate(270); break;
                default: return src;
            }
            Bitmap out = Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
            if (out != src) src.recycle();
            return out;
        } catch (Throwable t) {
            return src;
        }
    }

    /** Called on the main thread. Imports wallpaper off the UI thread with EXIF orientation applied. */
    public static void importWallpaperAsync(final ZBoardSettingsActivity activity, final Uri uri) {
        if (activity == null || uri == null || importing) return;
        importing = true;
        setActiveSettingsActivity(activity);
        final Context appCtx = activity.getApplicationContext();
        final Handler main = new Handler(Looper.getMainLooper());
        Toast.makeText(activity, "Importing wallpaper\u2026", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            boolean result = false;
            try {
                result = ZBoardWallpaperManager.importWallpaper(appCtx != null ? appCtx : activity, uri) != null;
            } catch (Throwable ignored) {
                // reported as a failure below
            }
            final boolean ok = result;
            main.post(() -> {
                importing = false;
                ZBoardSettingsActivity current = activeActivityRef != null ? activeActivityRef.get() : null;
                ZBoardSettingsActivity toastCtx = (current != null && !current.isDestroyed()) ? current : activity;
                if (!toastCtx.isDestroyed()) {
                    Toast.makeText(toastCtx,
                            ok ? "Custom wallpaper applied!" : "Failed to load selected image",
                            Toast.LENGTH_SHORT).show();
                    if (ok) {
                        toastCtx.rebuildUi();
                    }
                }
            });
        }, "ZBoardWallpaperImport").start();
    }
}
