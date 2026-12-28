/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/** Turns a non-square gallery photo into a square one with a blurred backdrop, so the crop keeps it whole. */
final class LocketPhotoFit {
    private static final int MAX_SIDE = 2048;
    private static final int BLUR_SIDE = 24;

    private LocketPhotoFit() {
    }

    static Uri fit(Context context, Uri source) {
        try {
            String type = context.getContentResolver().getType(source);
            if (type == null || !type.startsWith("image/") || type.equals("image/gif")) return source;
            Bitmap photo = ImageDecoder.decodeBitmap(
                    ImageDecoder.createSource(context.getContentResolver(), source),
                    (decoder, info, src) -> {
                        int longest = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                        decoder.setTargetSampleSize(Math.max(1, (longest + MAX_SIDE - 1) / MAX_SIDE));
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    });
            int width = photo.getWidth();
            int height = photo.getHeight();
            if (width == height) return source;

            int side = Math.max(width, height);
            Bitmap square = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(square);
            Paint smooth = new Paint(Paint.FILTER_BITMAP_FLAG);
            int crop = Math.min(width, height);
            Bitmap middle = Bitmap.createBitmap(photo, (width - crop) / 2, (height - crop) / 2, crop, crop);
            Bitmap tiny = Bitmap.createScaledBitmap(middle, BLUR_SIDE, BLUR_SIDE, true);
            Bitmap soft = Bitmap.createScaledBitmap(tiny, BLUR_SIDE * 8, BLUR_SIDE * 8, true);
            canvas.drawBitmap(soft, null, new Rect(0, 0, side, side), smooth);
            canvas.drawColor(0x33000000);
            canvas.drawBitmap(photo, (side - width) / 2f, (side - height) / 2f, smooth);

            File folder = new File(context.getCacheDir(), "shared-photos/kx_photo_fit");
            if (!folder.isDirectory() && !folder.mkdirs()) return source;
            File[] stale = folder.listFiles();
            long expired = System.currentTimeMillis() - 24L * 60 * 60 * 1000;
            if (stale != null) {
                for (File file : stale) {
                    if (file.lastModified() < expired) file.delete();
                }
            }
            File output = File.createTempFile("fit", ".jpg", folder);
            try (OutputStream stream = new FileOutputStream(output)) {
                if (!square.compress(Bitmap.CompressFormat.JPEG, 95, stream)) return source;
            }
            Class<?> fp = app.zaxor.aurora.AuroraReflectCache.findClass("androidx.core.content.FileProvider");
            if (fp != null) {
                Object provided = app.zaxor.aurora.AuroraReflectCache.invokeStatic(
                        fp,
                        "getUriForFile",
                        new Class<?>[]{Context.class, String.class, File.class},
                        context,
                        context.getPackageName() + ".photos",
                        output);
                if (provided instanceof Uri) return (Uri) provided;
            }
            return Uri.fromFile(output);
        } catch (IOException | RuntimeException | OutOfMemoryError unreadable) {
            android.util.Log.w("LocketPhotoFit", "Keeping the original photo", unreadable);
            return source;
        }
    }
}
