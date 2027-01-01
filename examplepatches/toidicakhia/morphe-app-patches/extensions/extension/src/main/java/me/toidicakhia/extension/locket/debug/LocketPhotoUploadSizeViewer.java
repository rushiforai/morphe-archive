/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.debug;

import android.graphics.BitmapFactory;
import android.net.Uri;
import java.io.File;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.shared.reflect.Reflect;

/** Keeps the size of the latest photo payload submitted to storage for this process. */
public final class LocketPhotoUploadSizeViewer {
    private static volatile PhotoSize lastPhoto;

    private LocketPhotoUploadSizeViewer() {}

    /** Invoked immediately after the moment image is handed to the storage uploader. */
    public static void onPhotoUpload(Uri uri, Object queuedMoment) {
        try {
            if (!LocketSettings.PHOTO_UPLOAD_SIZE_VIEWER.isActive()
                    || uri == null || !"file".equals(uri.getScheme()) || !isPhotoMoment(queuedMoment)) {
                return;
            }
            String path = uri.getPath();
            if (path == null || path.isEmpty()) {
                return;
            }
            long bytes = LocketUploadDebug.fileSizeOrUnknown(new File(path));
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            if (bytes > 0) {
                bounds.inJustDecodeBounds = true;
                try {
                    BitmapFactory.decodeFile(path, bounds);
                } catch (RuntimeException ignored) {
                    // The size still applies if the image header cannot be read.
                }
            }
            record(new PhotoSize(bytes, bounds.outWidth, bounds.outHeight));
        } catch (RuntimeException ignored) {
            // Inspection must never interrupt the upload coroutine.
        }
    }

    static boolean isPhotoMoment(Object queuedMoment) {
        if (queuedMoment == null) {
            return false;
        }
        try {
            // Ly3e.x (Lhig) holds video upload metadata, including the video object path.
            return Reflect.field(queuedMoment.getClass(), "x").get(queuedMoment) == null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static synchronized void record(PhotoSize size) {
        if (LocketSettings.PHOTO_UPLOAD_SIZE_VIEWER.isActive()) {
            lastPhoto = size;
        }
    }

    public static synchronized void clear() {
        lastPhoto = null;
    }

    public static String summary() {
        if (!LocketSettings.PHOTO_UPLOAD_SIZE_VIEWER.isActive()) {
            return LocketStrings.t(LocketSettings.isPaused() ? "locket.paused" : "locket.off_2");
        }
        PhotoSize photo = lastPhoto;
        return photo == null ? LocketStrings.t("locket.photo_upload_size_empty") : photo.summary();
    }

    static final class PhotoSize {
        final long bytes;
        final int width;
        final int height;

        PhotoSize(long bytes, int width, int height) {
            this.bytes = bytes;
            this.width = width;
            this.height = height;
        }

        String summary() {
            if (bytes < 0) {
                return LocketStrings.t("locket.photo_upload_size_unavailable");
            }
            String size = LocketStrings.t("locket.photo_upload_size_bytes", bytes);
            return width > 0 && height > 0
                    ? LocketStrings.t("locket.photo_upload_size_with_dimensions", size, width, height)
                    : size;
        }
    }
}
