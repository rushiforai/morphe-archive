package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;

import java.io.OutputStream;

/**
 * Captures the current Harpy Activity window and opens the Android share sheet.
 * Uses MediaStore scoped storage on API 29+ (no legacy storage permission required).
 */
final class ScreenshotShare {

    private ScreenshotShare() {
    }

    static void captureAndShare(Activity activity, HarpyTheme theme) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity.getWindow() == null) return;
        View root = activity.getWindow().getDecorView().getRootView();
        if (root == null || root.getWidth() <= 0 || root.getHeight() <= 0) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("system.screenshot_failed", "could not capture screen"), true);
            return;
        }
        Bitmap bitmap = null;
        try {
            bitmap = Bitmap.createBitmap(root.getWidth(), root.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            root.draw(canvas);
        } catch (Throwable t) {
            if (bitmap != null) bitmap.recycle();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("system.screenshot_failed", "could not capture screen"), true);
            return;
        }

        Uri savedUri = saveToMediaStore(activity, bitmap);
        bitmap.recycle();
        if (savedUri == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("system.screenshot_failed", "could not capture screen"), true);
            return;
        }
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("image/jpeg");
            send.putExtra(Intent.EXTRA_STREAM, savedUri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(send,
                    HarpyI18n.t("system.share_screenshot", "share screenshot"));
            activity.startActivity(chooser);
        } catch (Throwable t) {
            deleteMedia(activity, savedUri);
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("system.screenshot_failed", "could not capture screen"), true);
        }
    }

    private static void deleteMedia(Activity activity, Uri uri) {
        if (activity == null || uri == null) return;
        try {
            activity.getContentResolver().delete(uri, null, null);
        } catch (Throwable ignored) {
        }
    }

    private static Uri saveToMediaStore(Activity activity, Bitmap bitmap) {
        // Host manifest minSdk is raised to 31, so scoped MediaStore is always available.
        if (Build.VERSION.SDK_INT < 29) return null;
        Uri uri = null;
        OutputStream os = null;
        boolean success = false;
        try {
            ContentResolver resolver = activity.getContentResolver();
            ContentValues values = new ContentValues();
            String name = "harpy_" + System.currentTimeMillis() + ".jpg";
            values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/Harpy");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
            uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return null;
            os = resolver.openOutputStream(uri);
            if (os == null) return null;
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 92, os)) return null;
            os.flush();
            os.close();
            os = null;
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            resolver.update(uri, done, null, null);
            success = true;
            return uri;
        } catch (Throwable t) {
            return null;
        } finally {
            if (os != null) {
                try {
                    os.close();
                } catch (Throwable ignored) {
                }
            }
            if (!success && uri != null) {
                deleteMedia(activity, uri);
            }
        }
    }
}
