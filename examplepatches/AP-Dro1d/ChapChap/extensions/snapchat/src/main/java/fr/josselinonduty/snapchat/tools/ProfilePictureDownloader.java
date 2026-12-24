package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.PixelCopy;
import android.view.Window;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/**
 * Profile picture downloader: captures the visible profile header with PixelCopy and crops the
 * top-left circular avatar region (UI-draw approach; no server API hook), then saves PNG to
 * Pictures/SnapTweaks/ProfilePictures.
 */
public final class ProfilePictureDownloader {
    private static final String TAG = "SnapTweaksProfilePic";
    private static final Handler main = new Handler(Looper.getMainLooper());

    private ProfilePictureDownloader() {}

    public static void save(final Activity activity) {
        final Activity a = activity != null ? activity : ModOverlay.getResumedActivity();
        if (a == null || a.getWindow() == null) {
            toast("Open a profile first");
            return;
        }
        if (Build.VERSION.SDK_INT < 26) {
            toast("PixelCopy requires Android 8+");
            return;
        }
        toast("Saving profile picture…");
        main.post(() -> {
            try {
                final Window w = a.getWindow();
                if (w == null) return;
                final int width = a.getResources().getDisplayMetrics().widthPixels;
                final int height = a.getResources().getDisplayMetrics().heightPixels;
                final Bitmap full = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                PixelCopy.request(w, full, copyResult -> {
                    if (copyResult != PixelCopy.SUCCESS) {
                        try { full.recycle(); } catch (Throwable ignored) {}
                        toast("Profile capture failed (" + copyResult + ")");
                        return;
                    }
                    new Thread(() -> {
                        Uri uri = null;
                        try {
                            int side = Math.max(96, (int) (width * 0.195f));
                            int left = Math.max(0, (int) (width * 0.04f));
                            int top = Math.max(0, (int) (height * 0.125f));
                            if (left + side > full.getWidth()) side = full.getWidth() - left;
                            if (top + side > full.getHeight()) side = full.getHeight() - top;
                            Bitmap crop = Bitmap.createBitmap(full, left, top, side, side);
                            uri = savePng(a.getApplicationContext(), crop);
                            crop.recycle();
                        } catch (Throwable t) {
                            android.util.Log.w(TAG, "crop failed: " + t);
                        } finally {
                            try { full.recycle(); } catch (Throwable ignored) {}
                        }
                        final Uri out = uri;
                        main.post(() -> toast(out != null ? "Saved profile picture: " + out : "Could not save profile picture"));
                    }, "SnapTweaksProfilePic").start();
                }, main);
            } catch (Throwable t) {
                android.util.Log.w(TAG, "capture failed: " + t);
                toast("Profile capture failed");
            }
        });
    }

    private static Uri savePng(Context app, Bitmap bmp) {
        try {
            String name = "profile_pic_" + System.currentTimeMillis() + ".png";
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver res = app.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SnapTweaks/ProfilePictures");
                cv.put(MediaStore.Images.Media.IS_PENDING, 1);
                Uri uri = res.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return null;
                try (OutputStream os = res.openOutputStream(uri)) {
                    if (os == null) return null;
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Images.Media.IS_PENDING, 0);
                res.update(uri, done, null, null);
                Prefs.setString("profile_picture_last_path", uri.toString());
                return uri;
            }
            File dir = app.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            if (dir == null) dir = app.getFilesDir();
            File out = new File(dir, name);
            try (FileOutputStream os = new FileOutputStream(out)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
            }
            Uri uri = Uri.fromFile(out);
            Prefs.setString("profile_picture_last_path", uri.toString());
            return uri;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "save failed: " + t);
            return null;
        }
    }

    private static void toast(String msg) {
        try {
            Activity a = ModOverlay.getResumedActivity();
            if (a != null) {
                a.runOnUiThread(() -> android.widget.Toast.makeText(a, Loc.t(msg), android.widget.Toast.LENGTH_SHORT).show());
            }
        } catch (Throwable ignored) {
        }
    }
}
