package com.caltcoder.snapchat;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Handles downloading/saving Snaps, Stories, and Spotlight media
 * directly to the user's Downloads or Pictures/Snapchat directory
 * without triggering screenshot notifications or watermarks.
 * (Morphe Request ID 1238 - 114 votes)
 */
public final class MediaDownloader {
    private static final String TAG = "MorpheSnapDownloader";
    private static final String FOLDER_NAME = "Snapchat";

    private MediaDownloader() {}

    /**
     * Called by hook when a user triggers saving media from viewer or chat.
     */
    public static boolean saveMediaFile(Context context, File sourceFile, boolean isVideo) {
        if (!Features.isMediaDownloadEnabled()) {
            return false;
        }
        if (sourceFile == null || !sourceFile.exists() || !sourceFile.canRead()) {
            Log.e(TAG, "Source media file does not exist or is unreadable");
            return false;
        }

        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String extension = isVideo ? ".mp4" : ".jpg";
            String fileName = "Snap_" + timeStamp + extension;
            String mimeType = isVideo ? "video/mp4" : "image/jpeg";

            boolean success = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES) + File.separator + FOLDER_NAME);

                Uri collection = isVideo
                        ? MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                        : MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);

                ContentResolver resolver = context.getContentResolver();
                Uri itemUri = resolver.insert(collection, values);
                if (itemUri != null) {
                    try (InputStream in = new FileInputStream(sourceFile);
                         OutputStream out = resolver.openOutputStream(itemUri)) {
                        if (out != null) {
                            byte[] buffer = new byte[8192];
                            int read;
                            while ((read = in.read(buffer)) != -1) {
                                out.write(buffer, 0, read);
                            }
                            out.flush();
                            success = true;
                        }
                    }
                }
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                        isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES), FOLDER_NAME);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                File dest = new File(dir, fileName);
                try (InputStream in = new FileInputStream(sourceFile);
                     OutputStream out = new FileOutputStream(dest)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                    out.flush();
                    success = true;
                }
            }

            if (success) {
                Toast.makeText(context, "Saved to " + FOLDER_NAME + "/" + fileName, Toast.LENGTH_SHORT).show();
                return true;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving media file", e);
        }
        return false;
    }

    /**
     * Saves an in-memory Bitmap (e.g. from active snap view) to storage.
     */
    public static boolean saveBitmap(Context context, Bitmap bitmap) {
        if (!Features.isMediaDownloadEnabled() || bitmap == null) {
            return false;
        }

        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String fileName = "Snap_" + timeStamp + ".jpg";

            boolean success = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + File.separator + FOLDER_NAME);

                ContentResolver resolver = context.getContentResolver();
                Uri itemUri = resolver.insert(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values);
                if (itemUri != null) {
                    try (OutputStream out = resolver.openOutputStream(itemUri)) {
                        if (out != null) {
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                            out.flush();
                            success = true;
                        }
                    }
                }
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), FOLDER_NAME);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                File dest = new File(dir, fileName);
                try (OutputStream out = new FileOutputStream(dest)) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                    out.flush();
                    success = true;
                }
            }

            if (success) {
                Toast.makeText(context, "Snap saved: " + fileName, Toast.LENGTH_SHORT).show();
                return true;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving bitmap", e);
        }
        return false;
    }
}
