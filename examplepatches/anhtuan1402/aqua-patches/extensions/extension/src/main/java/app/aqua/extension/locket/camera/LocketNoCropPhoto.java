package app.aqua.extension.locket.camera;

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

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Replaces forced square center-crop with a 1:1 blurred backdrop fit when enabled.
 */
@SuppressWarnings("unused")
public final class LocketNoCropPhoto {

    private static final String SQUARE_CROP_ACTIVITY = "com.locket.media.SquareCropActivity";
    private static final int MAX_EDGE_PX = 1440;

    private LocketNoCropPhoto() { }

    public static Uri replaceCropResult(Activity activity, Uri croppedUri) {
        try {
            if (croppedUri == null || !LocketSettings.isNoCropPhotoEnabled()) {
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
                return composed;
            }
        } catch (Throwable ignored) {
        }
        return croppedUri;
    }

    private static Uri sourceUri(Activity activity) {
        Intent intent = activity.getIntent();
        if (intent == null) return null;
        Bundle bundle = intent.getBundleExtra("CROP_IMAGE_EXTRA_BUNDLE");
        if (bundle == null) return null;
        return bundle.getParcelable("CROP_IMAGE_EXTRA_SOURCE");
    }

    private static Uri composeBlurFit(Activity activity, Uri sourceUri) throws Exception {
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            try (InputStream in = activity.getContentResolver().openInputStream(sourceUri)) {
                if (in != null) {
                    try {
                        orientation = new ExifInterface(in).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = activity.getContentResolver().openInputStream(sourceUri)) {
            if (in == null) return null;
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int longest = Math.max(bounds.outWidth, bounds.outHeight);
        if (longest <= 0) return null;

        boolean rotated = orientation == ExifInterface.ORIENTATION_ROTATE_90
            || orientation == ExifInterface.ORIENTATION_ROTATE_270;
        int dispW = rotated ? bounds.outHeight : bounds.outWidth;
        int dispH = rotated ? bounds.outWidth : bounds.outHeight;
        if (dispW == dispH) return null;

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / options.inSampleSize > MAX_EDGE_PX) {
            options.inSampleSize *= 2;
        }
        Bitmap decoded;
        try (InputStream in = activity.getContentResolver().openInputStream(sourceUri)) {
            if (in == null) return null;
            decoded = BitmapFactory.decodeStream(in, null, options);
        }
        if (decoded == null) return null;

        Bitmap source = applyOrientation(decoded, orientation);
        int size = Math.min(MAX_EDGE_PX, Math.max(source.getWidth(), source.getHeight()));
        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        // Draw blurred cover backdrop
        Bitmap small = Bitmap.createScaledBitmap(source, 24, 24, true);
        Bitmap backdrop = Bitmap.createScaledBitmap(small, size, size, true);
        small.recycle();
        Paint bgPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(backdrop, 0, 0, bgPaint);
        backdrop.recycle();
        canvas.drawColor(0x44000000);

        // Draw centered aspect-fit foreground
        float scale = Math.min((float) size / source.getWidth(), (float) size / source.getHeight());
        int w = Math.max(1, Math.round(source.getWidth() * scale));
        int h = Math.max(1, Math.round(source.getHeight() * scale));
        int left = (size - w) / 2;
        int top = (size - h) / 2;
        Paint fgPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        canvas.drawBitmap(source, new Rect(0, 0, source.getWidth(), source.getHeight()),
            new RectF(left, top, left + w, top + h), fgPaint);
        source.recycle();

        File outFile = new File(activity.getCacheDir(), "aqua_nocrop_" + System.currentTimeMillis() + ".jpg");
        try (OutputStream out = new FileOutputStream(outFile)) {
            output.compress(Bitmap.CompressFormat.JPEG, 96, out);
        }
        output.recycle();
        return Uri.fromFile(outFile);
    }

    private static Bitmap applyOrientation(Bitmap src, int orientation) {
        Matrix m = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90: m.postRotate(90); break;
            case ExifInterface.ORIENTATION_ROTATE_180: m.postRotate(180); break;
            case ExifInterface.ORIENTATION_ROTATE_270: m.postRotate(270); break;
            default: return src;
        }
        Bitmap rotated = Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
        if (rotated != src) src.recycle();
        return rotated;
    }
}
