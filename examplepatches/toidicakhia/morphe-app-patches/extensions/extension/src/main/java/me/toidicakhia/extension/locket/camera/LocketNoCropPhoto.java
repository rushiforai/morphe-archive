/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

@SuppressWarnings("unused")
public final class LocketNoCropPhoto {

    private static final String TAG = "NoCropPhoto";
    private static final String SQUARE_CROP_ACTIVITY = "com.locket.media.SquareCropActivity";
    private static final int MAX_EDGE_PX = 1440;
    /** Keep the blur-fit canvas bounded so an 8K upload option does not OOM while composing. */
    private static final int MAX_CANVAS_EDGE_PX = 4096;
    private static final int MAX_CACHED_FILES = 5;
    private static final int EXIF_MARK_BYTES = 512 * 1024;
    private static final int BOUNDS_MARK_BYTES = 64 * 1024;

    private LocketNoCropPhoto() {}

    static boolean swapsDimensions(int orientation) {
        return orientation == ExifInterface.ORIENTATION_ROTATE_90
                || orientation == ExifInterface.ORIENTATION_ROTATE_270
                || orientation == ExifInterface.ORIENTATION_TRANSPOSE
                || orientation == ExifInterface.ORIENTATION_TRANSVERSE;
    }

    /**
     * Returns {@code {rotateDegrees, scaleX, scaleY}} to apply in order
     * ({@code postRotate} then {@code postScale}) for any EXIF orientation 1..8.
     */
    static float[] exifTransform(int orientation) {
        switch (orientation) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                return new float[] {0f, -1f, 1f};
            case ExifInterface.ORIENTATION_ROTATE_180:
                return new float[] {180f, 1f, 1f};
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                return new float[] {0f, 1f, -1f};
            case ExifInterface.ORIENTATION_TRANSPOSE:
                return new float[] {90f, -1f, 1f};
            case ExifInterface.ORIENTATION_ROTATE_90:
                return new float[] {90f, 1f, 1f};
            case ExifInterface.ORIENTATION_TRANSVERSE:
                return new float[] {270f, -1f, 1f};
            case ExifInterface.ORIENTATION_ROTATE_270:
                return new float[] {270f, 1f, 1f};
            default:
                return new float[] {0f, 1f, 1f};
        }
    }

    static void pruneOldTempFiles(File dir, int maxKeep) {
        if (dir == null || !dir.isDirectory() || maxKeep < 0) {
            return;
        }
        File[] files = dir.listFiles((d, name) -> name.startsWith("nocrop_") && name.endsWith(".jpg"));
        if (files == null || files.length <= maxKeep) {
            return;
        }
        Arrays.sort(files, (a, b) -> {
            int cmp = Long.compare(b.lastModified(), a.lastModified());
            return cmp != 0 ? cmp : b.getName().compareTo(a.getName());
        });
        for (int i = maxKeep; i < files.length; i++) {
            //noinspection ResultOfMethodCallIgnored
            files[i].delete();
        }
    }

    static int targetEdgePx() {
        return Math.min(MAX_CANVAS_EDGE_PX, LocketSettings.effectivePhotoUploadSize(MAX_EDGE_PX));
    }

    static int[] foregroundRect(int srcWidth, int srcHeight, int canvasSize) {
        float scale = Math.min((float) canvasSize / srcWidth, (float) canvasSize / srcHeight);
        int width = Math.max(1, Math.round(srcWidth * scale));
        int height = Math.max(1, Math.round(srcHeight * scale));
        int left = (canvasSize - width) / 2;
        int top = (canvasSize - height) / 2;
        return new int[] {left, top, left + width, top + height};
    }

    public static Uri replaceCropResult(Activity activity, Uri croppedUri) {
        try {
            if (croppedUri == null || !LocketSettings.PHOTO_NO_CROP.isActive()) {
                return croppedUri;
            }
            if (!SQUARE_CROP_ACTIVITY.equals(activity.getClass().getName())) {
                return croppedUri;
            }
            Uri sourceUri = sourceUri(activity);
            if (sourceUri == null) {
                return croppedUri;
            }
            Uri composed = composeBlurFit(activity, sourceUri);
            if (composed != null) {
                LocketLogger.d(TAG, "Replaced square crop with uncropped blur fit");
                return composed;
            }
        } catch (Throwable t) {
            LocketLogger.w(TAG, "No-crop photo fallback to stock crop", t);
        }
        return croppedUri;
    }

    private static Uri sourceUri(Activity activity) {
        Intent intent = activity.getIntent();
        if (intent == null) {
            return null;
        }
        Bundle bundle = intent.getBundleExtra("CROP_IMAGE_EXTRA_BUNDLE");
        if (bundle == null) {
            return null;
        }
        return bundle.getParcelable("CROP_IMAGE_EXTRA_SOURCE");
    }

    /**
     * Replaces the square-cropped source of a Moment upload with a square
     * blur-fit composition while the photo stays uncropped.
     */
    public static File prepareMomentSource(File source) {
        try {
            if (source == null || !source.isFile() || !LocketSettings.PHOTO_NO_CROP.isActive()) {
                return source;
            }
            Context context = LocketPreferences.getAppContext();
            if (context == null) {
                return source;
            }
            int orientation = ExifInterface.ORIENTATION_NORMAL;
            try {
                orientation = new ExifInterface(source.getAbsolutePath())
                        .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            } catch (Throwable ignored) {
                // Stock crop is the fallback when EXIF cannot be read.
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(source.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0 || bounds.outWidth == bounds.outHeight) {
                return source;
            }
            int targetEdge = targetEdgePx();
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, targetEdge * 2);
            Bitmap decoded = BitmapFactory.decodeFile(source.getAbsolutePath(), options);
            if (decoded == null) {
                return source;
            }
            File composed = composeBlurFitFile(context, decoded, orientation, targetEdge);
            if (composed != null) {
                LocketLogger.d(TAG, "Replaced Moment square crop with uncropped blur fit");
                return composed;
            }
        } catch (Throwable t) {
            LocketLogger.w(TAG, "No-crop Moment fallback to stock crop", t);
        }
        return source;
    }

    static int computeInSampleSize(int width, int height, int maxEdgePx) {
        int longest = Math.max(width, height);
        int sampleSize = 1;
        if (longest <= 0 || maxEdgePx <= 0) {
            return sampleSize;
        }
        while (longest / sampleSize > maxEdgePx) {
            sampleSize *= 2;
        }
        return sampleSize;
    }

    private static BufferedInputStream resetOrReopen(Activity activity, Uri sourceUri, BufferedInputStream current)
            throws IOException {
        if (current != null) {
            try {
                current.reset();
                return current;
            } catch (IOException ignored) {
                try {
                    current.close();
                } catch (IOException closeIgnored) {
                }
            }
        }
        InputStream reopened = activity.getContentResolver().openInputStream(sourceUri);
        return reopened != null ? new BufferedInputStream(reopened) : null;
    }

    private static Uri composeBlurFit(Activity activity, Uri sourceUri) throws Exception {
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        Bitmap decoded = null;
        BufferedInputStream bis = null;
        try {
            InputStream initial = activity.getContentResolver().openInputStream(sourceUri);
            if (initial == null) {
                return null;
            }
            bis = new BufferedInputStream(initial);
            bis.mark(EXIF_MARK_BYTES);
            try {
                orientation = new ExifInterface(bis)
                        .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            } catch (Throwable ignored) {
                // Stock crop is the fallback when EXIF cannot be read.
            }

            bis = resetOrReopen(activity, sourceUri, bis);
            if (bis == null) {
                return null;
            }
            bis.mark(BOUNDS_MARK_BYTES);
            BitmapFactory.decodeStream(bis, null, bounds);
            int longest = Math.max(bounds.outWidth, bounds.outHeight);
            if (longest <= 0) {
                return null;
            }
            boolean rotated = swapsDimensions(orientation);
            int dispW = rotated ? bounds.outHeight : bounds.outWidth;
            int dispH = rotated ? bounds.outWidth : bounds.outHeight;
            if (dispW == dispH) {
                return null;
            }

            bis = resetOrReopen(activity, sourceUri, bis);
            if (bis == null) {
                return null;
            }
            int targetEdge = targetEdgePx();
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, targetEdge);
            decoded = BitmapFactory.decodeStream(bis, null, options);
        } finally {
            if (bis != null) {
                try {
                    bis.close();
                } catch (IOException ignored) {
                }
            }
        }
        if (decoded == null) {
            return null;
        }
        File file = composeBlurFitFile(activity, decoded, orientation, targetEdgePx());
        return file != null ? Uri.fromFile(file) : null;
    }

    private static File composeBlurFitFile(Context context, Bitmap decoded, int orientation, int targetEdge)
            throws Exception {
        Bitmap src = null;
        Bitmap out = null;
        Bitmap blur = null;
        try {
            src = rotate(decoded, orientation);
            if (src == null) {
                return null;
            }
            int canvasSize = Math.min(targetEdge, Math.max(src.getWidth(), src.getHeight()));
            out = Bitmap.createBitmap(canvasSize, canvasSize, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            blur = Bitmap.createScaledBitmap(src, 96, 96, true);
            Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(blur, null, new Rect(0, 0, canvasSize, canvasSize), bgPaint);
            if (blur != src && blur != decoded && !blur.isRecycled()) {
                blur.recycle();
            }
            blur = null;
            canvas.drawColor(0x36000000);
            int[] fg = foregroundRect(src.getWidth(), src.getHeight(), canvasSize);
            Paint fgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(src, null, new RectF(fg[0], fg[1], fg[2], fg[3]), fgPaint);

            File dir = new File(context.getCacheDir(), "locket_nocrop");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            pruneOldTempFiles(dir, MAX_CACHED_FILES - 1);
            File file = new File(dir, "nocrop_" + System.currentTimeMillis() + ".jpg");
            boolean compressed = false;
            try (OutputStream os = new FileOutputStream(file)) {
                compressed = out.compress(Bitmap.CompressFormat.JPEG, 90, os);
                if (compressed) {
                    os.flush();
                }
            } catch (Throwable error) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
                throw error;
            }
            if (!compressed || file.length() <= 0L) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
                LocketLogger.w(TAG, "Failed compressing no-crop JPEG; falling back to stock crop");
                return null;
            }
            return file;
        } finally {
            if (blur != null && blur != src && blur != decoded && !blur.isRecycled()) {
                blur.recycle();
            }
            if (out != null && out != src && out != decoded && !out.isRecycled()) {
                out.recycle();
            }
            if (src != null && src != decoded && !src.isRecycled()) {
                src.recycle();
            }
            if (!decoded.isRecycled()) {
                decoded.recycle();
            }
        }
    }

    private static Bitmap rotate(Bitmap bitmap, int orientation) {
        float[] transform = exifTransform(orientation);
        float degrees = transform[0];
        float scaleX = transform[1];
        float scaleY = transform[2];
        if (degrees == 0f && scaleX == 1f && scaleY == 1f) {
            return bitmap;
        }
        Matrix matrix = new Matrix();
        if (degrees != 0f) {
            matrix.postRotate(degrees);
        }
        if (scaleX != 1f || scaleY != 1f) {
            matrix.postScale(scaleX, scaleY);
        }
        Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        return rotated != null ? rotated : bitmap;
    }
}
