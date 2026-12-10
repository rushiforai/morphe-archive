/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBitmapLoader.java
// Java / Android API 26+ / EXIF-orientation-aware downsampled Bitmap loader for all Locket Studios

package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * Shared EXIF-orientation-aware {@link Bitmap} loader used across all Gallery-picking Creative
 * Studios (Photo Editor, Story Card, Photobooth, Dual-Cam, Half-Frame) so Android portrait JPEGs
 * stored with {@code ORIENTATION_ROTATE_90/270} never load or export sideways.
 */
final class LocketBitmapLoader {

    private LocketBitmapLoader() {
    }

    /** Decodes a local {@link File} downsampled to fit within {@code maxSide} with EXIF rotation applied. */
    static Bitmap decodeOriented(File file, int maxSide) {
        if (file == null || !file.isFile() || maxSide <= 0) {
            return null;
        }
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (Throwable ignored) {
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight, maxSide);
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap raw = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
            return applyExifOrientation(raw, orientation);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Decodes a SAF {@link Uri} downsampled to fit within {@code maxSide} with EXIF rotation applied. */
    static Bitmap decodeOriented(Context context, Uri uri, int maxSide) {
        if (context == null || uri == null || maxSide <= 0) {
            return null;
        }
        ContentResolver cr = context.getContentResolver();
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream is = cr.openInputStream(uri)) {
            if (is != null) {
                ExifInterface exif = new ExifInterface(is);
                orientation = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            }
        } catch (Throwable ignored) {
        }
        int outW;
        int outH;
        try (InputStream is = cr.openInputStream(uri)) {
            if (is == null) {
                return null;
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(is, null, bounds);
            outW = bounds.outWidth;
            outH = bounds.outHeight;
        } catch (IOException | SecurityException ignored) {
            return null;
        }
        if (outW <= 0 || outH <= 0) {
            return null;
        }
        try (InputStream is = cr.openInputStream(uri)) {
            if (is == null) {
                return null;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeSampleSize(outW, outH, maxSide);
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap raw = BitmapFactory.decodeStream(is, null, opts);
            return applyExifOrientation(raw, orientation);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Applies EXIF orientation transform cleanly, recycling the raw bitmap if a new one is created. */
    static Bitmap applyExifOrientation(Bitmap raw, int orientation) {
        if (raw == null || raw.isRecycled()) {
            return null;
        }
        Matrix m = buildOrientationMatrix(orientation);
        if (m == null) {
            return raw;
        }
        try {
            Bitmap oriented = Bitmap.createBitmap(raw, 0, 0, raw.getWidth(), raw.getHeight(), m, true);
            if (oriented != null && oriented != raw) {
                raw.recycle();
                return oriented;
            }
            return raw;
        } catch (Throwable ignored) {
            return raw;
        }
    }

    /** Pure-JVM helper building the rotation/flip {@link Matrix} for an EXIF orientation tag, or {@code null}. */
    static Matrix buildOrientationMatrix(int orientation) {
        Matrix m = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                m.setScale(-1f, 1f);
                return m;
            case ExifInterface.ORIENTATION_ROTATE_180:
                m.setRotate(180f);
                return m;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                m.setRotate(180f);
                m.postScale(-1f, 1f);
                return m;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                m.setRotate(90f);
                m.postScale(-1f, 1f);
                return m;
            case ExifInterface.ORIENTATION_ROTATE_90:
                m.setRotate(90f);
                return m;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                m.setRotate(-90f);
                m.postScale(-1f, 1f);
                return m;
            case ExifInterface.ORIENTATION_ROTATE_270:
                m.setRotate(-90f);
                return m;
            default:
                return null;
        }
    }

    /** Pure-JVM power-of-2 sample-size helper. */
    public static int computeSampleSize(int rawW, int rawH, int maxSide) {
        int sample = 1;
        int longest = Math.max(rawW, rawH);
        while (longest / (sample * 2) >= maxSide) {
            sample *= 2;
        }
        return Math.max(1, sample);
    }
}
