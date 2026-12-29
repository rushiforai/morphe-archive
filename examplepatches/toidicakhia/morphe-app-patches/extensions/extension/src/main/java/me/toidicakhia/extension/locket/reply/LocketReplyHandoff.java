/*
 * Copyright (C) 2026 toidicakhia
 * This file is part of morphe-app-patches; GPL-3.0-only.
 */
package me.toidicakhia.extension.locket.reply;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;

/** Standard Android share/save/edit routes; deliberately no linked-upload semantics. */
final class LocketReplyHandoff {
    private LocketReplyHandoff() {}

    static Uri writableContentUri(Activity activity, File photo) {
        if (activity == null || photo == null || !photo.isFile()) {
            return null;
        }
        try {
            Class<?> provider = Class.forName("androidx.core.content.FileProvider");
            Method getter;
            try {
                getter = provider.getMethod("getUriForFile", Context.class, String.class, File.class);
            } catch (NoSuchMethodException obfuscated) {
                // Locket 2.6.2's existing bookmark sharing resolves this exact renamed method.
                getter = provider.getMethod("c", Context.class, String.class, File.class);
            }
            String packageName = activity.getPackageName();
            String[] authorities = {packageName + ".cropper.fileprovider", packageName + ".photos"};
            for (String authority : authorities) {
                try {
                    Object uri = getter.invoke(null, activity, authority, photo);
                    if (uri instanceof Uri) {
                        return (Uri) uri;
                    }
                } catch (ReflectiveOperationException | RuntimeException unavailable) {
                    // Try the next already-declared provider; never invent a custom URI type.
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Saving and local editing do not depend on FileProvider being present.
        }
        return null;
    }

    static boolean share(Activity activity, File newPhoto) {
        if (!LocketReplySettings.isHandoffEnabled()) {
            return false;
        }
        Uri uri = writableContentUri(activity, newPhoto);
        if (uri == null) {
            toast(activity, "No supported image-sharing provider. Save to gallery instead.");
            return false;
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/jpeg");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.setClipData(ClipData.newRawUri("New photo", uri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        // No replyMomentId, source id, or unpublished proprietary extras. This is an ordinary photo.
        try {
            activity.startActivity(Intent.createChooser(intent,
                    LocketReplySettings.text("locket.reply.share_new_photo", "Share new photo")));
            return true;
        } catch (ActivityNotFoundException unavailable) {
            toast(activity, "No image sharing app is available");
            return false;
        }
    }

    static boolean edit(Activity activity, File newPhoto, int requestCode) {
        if (!LocketReplySettings.isCaptureEnabled()) {
            return false;
        }
        Uri uri = writableContentUri(activity, newPhoto);
        if (uri == null) {
            toast(activity, "No supported photo editor is available");
            return false;
        }
        Intent intent = new Intent(Intent.ACTION_EDIT);
        intent.setDataAndType(uri, "image/*");
        intent.setClipData(ClipData.newRawUri("New photo", uri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        try {
            activity.startActivityForResult(intent, requestCode);
            return true;
        } catch (ActivityNotFoundException unavailable) {
            toast(activity, "No photo editor is available. Camera and gallery still work.");
            return false;
        }
    }

    /** MediaStore accepts JPEG bytes directly; no storage permission is requested by this feature. */
    static boolean saveToGallery(Context context, File newPhoto) {
        if (!LocketReplySettings.isHandoffEnabled()) {
            return false;
        }
        if (Build.VERSION.SDK_INT < 29) {
            toast(context, "Gallery saving needs Android 10+. You can still share the new photo.");
            return false;
        }
        Uri collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, "Locket-new-" + System.currentTimeMillis() + ".jpg");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Locket");
        values.put(MediaStore.Images.Media.IS_PENDING, 1);
        Uri output = null;
        boolean published = false;
        try {
            output = context.getContentResolver().insert(collection, values);
            if (output == null) {
                throw new IOException("Gallery insert unavailable");
            }
            try (OutputStream target = context.getContentResolver().openOutputStream(output, "w")) {
                if (target == null) {
                    throw new IOException("Gallery output unavailable");
                }
                copyFile(newPhoto, target);
            }
            values.clear();
            values.put(MediaStore.Images.Media.IS_PENDING, 0);
            context.getContentResolver().update(output, values, null, null);
            published = true;
            return true;
        } catch (IOException | SecurityException | UnsupportedOperationException unavailable) {
            toast(context, "Could not save new photo to gallery. Share remains available.");
            return false;
        } finally {
            if (output != null && !published) {
                try {
                    context.getContentResolver().delete(output, null, null);
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    private static void copyFile(File source, OutputStream output) throws IOException {
        try (java.io.InputStream input = new java.io.FileInputStream(source)) {
            byte[] buffer = new byte[16384];
            int count;
            while ((count = input.read(buffer)) >= 0) {
                if (count > 0) {
                    output.write(buffer, 0, count);
                }
            }
        }
    }

    private static void toast(Context context, String text) {
        Toast.makeText(context, text, Toast.LENGTH_LONG).show();
    }
}
