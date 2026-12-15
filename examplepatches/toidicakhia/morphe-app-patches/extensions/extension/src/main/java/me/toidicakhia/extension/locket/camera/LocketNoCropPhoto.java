// Adapted from RyuuseiAkira/locket-patches LocketPhotoProcessor (2026), GPL-3.0.
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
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

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketNoCropPhoto {

    private static final String TAG = "NoCropPhoto";
    private static final String SQUARE_CROP_ACTIVITY = "com.locket.media.SquareCropActivity";
    private static final int MAX_EDGE_PX = 1440;

    private LocketNoCropPhoto() {
    }

    static int[] foregroundRect(int srcWidth, int srcHeight, int canvasSize) {
        float scale = Math.min((float) canvasSize / srcWidth, (float) canvasSize / srcHeight);
        int width = Math.max(1, Math.round(srcWidth * scale));
        int height = Math.max(1, Math.round(srcHeight * scale));
        int left = (canvasSize - width) / 2;
        int top = (canvasSize - height) / 2;
        return new int[]{left, top, left + width, top + height};
    }

    public static Uri replaceCropResult(Activity activity, Uri croppedUri) {
        try {
            if (croppedUri == null || !LocketSettings.isPhotoNoCropActive()) {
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
            LocketLogger.d(TAG, "No-crop photo fallback to stock crop: " + t.getMessage());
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

    private static Uri composeBlurFit(Activity activity, Uri sourceUri) throws Exception {
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream in = activity.getContentResolver().openInputStream(sourceUri)) {
            if (in != null) {
                try {
                    orientation = new ExifInterface(in).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                } catch (Throwable ignored) {
                    // Stock crop is the fallback when EXIF cannot be read.
                }
            }
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = activity.getContentResolver().openInputStream(sourceUri)) {
            if (in == null) {
                return null;
            }
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int longest = Math.max(bounds.outWidth, bounds.outHeight);
        if (longest <= 0) {
            return null;
        }
        boolean rotated = orientation == ExifInterface.ORIENTATION_ROTATE_90
                || orientation == ExifInterface.ORIENTATION_ROTATE_270;
        int dispW = rotated ? bounds.outHeight : bounds.outWidth;
        int dispH = rotated ? bounds.outWidth : bounds.outHeight;
        if (dispW == dispH) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / options.inSampleSize > MAX_EDGE_PX) {
            options.inSampleSize *= 2;
        }
        Bitmap decoded;
        try (InputStream in = activity.getContentResolver().openInputStream(sourceUri)) {
            if (in == null) {
                return null;
            }
            decoded = BitmapFactory.decodeStream(in, null, options);
        }
        if (decoded == null) {
            return null;
        }
        Bitmap src = rotate(decoded, orientation);
        if (src == null) {
            return null;
        }
        try {
            int canvasSize = Math.min(MAX_EDGE_PX, Math.max(src.getWidth(), src.getHeight()));
            Bitmap out = Bitmap.createBitmap(canvasSize, canvasSize, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            Bitmap blur = Bitmap.createScaledBitmap(src, 96, 96, true);
            Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(blur, null, new Rect(0, 0, canvasSize, canvasSize), bgPaint);
            blur.recycle();
            canvas.drawColor(0x36000000);
            int[] fg = foregroundRect(src.getWidth(), src.getHeight(), canvasSize);
            Paint fgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(src, null, new RectF(fg[0], fg[1], fg[2], fg[3]), fgPaint);

            File dir = new File(activity.getCacheDir(), "locket_nocrop");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File file = new File(dir, "nocrop_" + System.currentTimeMillis() + ".jpg");
            try (OutputStream os = new FileOutputStream(file)) {
                out.compress(Bitmap.CompressFormat.JPEG, 90, os);
            }
            out.recycle();
            return Uri.fromFile(file);
        } finally {
            if (src != decoded && !src.isRecycled()) {
                src.recycle();
            }
            if (!decoded.isRecycled()) {
                decoded.recycle();
            }
        }
    }

    private static Bitmap rotate(Bitmap bitmap, int orientation) {
        float degrees;
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                degrees = 90f;
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                degrees = 180f;
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                degrees = 270f;
                break;
            default:
                return bitmap;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        return rotated != null ? rotated : bitmap;
    }
}
