/*
 * Scaling and orientation logic adapted from AKS-Labs CircleToSearch ImageUtils.
 * Copyright (C) 2025 AKS-Labs (original author)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.lensenhanced;

import android.graphics.*;
import android.media.ExifInterface;
import android.os.Build;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import java.io.*;

final class Pixels {
    static final int MAX_BYTES = 12 * 1024 * 1024;

    static final String[] LOCAL_TYPES = {"image/jpeg", "image/png", "image/webp", "image/heif", "image/heic", "image/avif"};

    static Bitmap decode(byte[] data) throws IOException {
        if (data.length > MAX_BYTES) throw new IOException();
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, o);
        if (o.outWidth < 1 || o.outHeight < 1 || o.outWidth > 20000 || o.outHeight > 20000 ||
            !java.util.Arrays.asList(LOCAL_TYPES).contains(o.outMimeType)) throw new IOException();
        o.inSampleSize = 1;
        while ((long) o.outWidth * o.outHeight / o.inSampleSize / o.inSampleSize > 4000000 ||
                Math.max(o.outWidth, o.outHeight) / o.inSampleSize > 3200) o.inSampleSize *= 2;
        o.inJustDecodeBounds = false;
        o.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length, o);
        if (bitmap == null) throw new IOException();
        if (Build.VERSION.SDK_INT < 24) return bitmap;
        int exif;
        try {
            exif = new ExifInterface(new ByteArrayInputStream(data)).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1);
        } catch (IOException ignored) { return bitmap; }
        Matrix transform = new Matrix();
        switch (exif) {
            case 2: transform.setScale(-1, 1); break;
            case 3: transform.setRotate(180); break;
            case 4: transform.setScale(1, -1); break;
            case 5: transform.setRotate(90); transform.postScale(-1, 1); break;
            case 6: transform.setRotate(90); break;
            case 7: transform.setRotate(270); transform.postScale(-1, 1); break;
            case 8: transform.setRotate(270); break;
            default: return bitmap;
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), transform, false);
    }

    // Draw exactly the crop into a fresh opaque sRGB bitmap. Do not sample outside
    // the selected rectangle when resizing. Hidden RGB under alpha stays hidden.
    static Bitmap crop(Bitmap src, Rect r, int edge) throws IOException {
        if (r.isEmpty() || !new Rect(0, 0, src.getWidth(), src.getHeight()).contains(r)
                || edge < 1 || edge > 2048) throw new IOException();
        Bitmap portion = Bitmap.createBitmap(src, r.left, r.top, r.width(), r.height());
        double factor = Math.min(1.0, (double) edge / Math.max(r.width(), r.height()));
        int w = Math.max(1, (int) Math.round(r.width() * factor));
        int h = Math.max(1, (int) Math.round(r.height() * factor));
        Bitmap clean = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(clean);
        canvas.drawColor(Color.WHITE);
        canvas.drawBitmap(portion, null, new Rect(0, 0, w, h), new Paint(Paint.FILTER_BITMAP_FLAG));
        if (portion != src) portion.recycle();
        return clean;
    }

    static byte[] jpeg(Bitmap clean, int quality) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        if (quality < 50 || quality > 95 || !clean.compress(Bitmap.CompressFormat.JPEG, quality, bytes))
            throw new IOException();
        return withoutMetadata(bytes.toByteArray());
    }

    // Only called on a fresh encoder output, never on an untrusted source file.
    static byte[] withoutMetadata(byte[] input) throws IOException {
        if (input.length < 4 || input[0] != -1 || input[1] != (byte) 0xd8) throw new IOException();
        ByteArrayOutputStream clean = new ByteArrayOutputStream();
        clean.write(input, 0, 2);
        for (int i = 2; i + 3 < input.length;) {
            if (input[i] != -1) throw new IOException();
            int marker = input[i + 1] & 255;
            int length = (input[i + 2] & 255) * 256 + (input[i + 3] & 255);
            if (length < 2 || i + 2 + length > input.length) throw new IOException();
            if (marker == 0xda) {
                clean.write(input, i, input.length - i);
                return clean.toByteArray();
            }
            if ((marker < 0xe0 || marker > 0xef) && marker != 0xfe)
                clean.write(input, i, 2 + length);
            i += 2 + length;
        }
        throw new IOException();
    }

    static String scan(Bitmap clean) throws NotFoundException {
        int w = clean.getWidth(), h = clean.getHeight();
        int[] pixels = new int[w * h];
        clean.getPixels(pixels, 0, w, 0, 0, w, h);
        LuminanceSource source = new RGBLuminanceSource(w, h, pixels);
        MultiFormatReader reader = new MultiFormatReader();
        try { return reader.decode(new BinaryBitmap(new HybridBinarizer(source))).getText(); }
        catch (NotFoundException first) {
            reader.reset();
            return reader.decode(new BinaryBitmap(new HybridBinarizer(source.invert()))).getText();
        }
    }
}
