/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.camera;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.ExifInterface;
import android.text.TextPaint;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/** Burns a compact badge containing source JPEG camera EXIF into a new photo draft. */
public final class LocketExifWatermark {
    private static final ThreadLocal<String[]> PENDING = new ThreadLocal<>();

    private LocketExifWatermark() {}

    /**
     * Called with the draft's source JPEG where the draft writer loads it. Both the file itself
     * and the draft object that holds it in field {@code c} are accepted.
     */
    public static void rememberSource(Object source) {
        PENDING.remove();
        if (!LocketSettings.CAMERA_EXIF_WATERMARK.isActive() || source == null) {
            return;
        }
        try {
            Object value = source instanceof File ? source : LocketDraftReflect.readField(source, "c");
            if (!(value instanceof File) || !((File) value).isFile()) {
                return;
            }
            ExifInterface exif = new ExifInterface(((File) value).getAbsolutePath());
            String[] lines = badgeLines(
                    exif.getAttribute(ExifInterface.TAG_MAKE),
                    exif.getAttribute(ExifInterface.TAG_MODEL),
                    exif.getAttribute(ExifInterface.TAG_F_NUMBER),
                    exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME),
                    exif.getAttribute(ExifInterface.TAG_ISO_SPEED_RATINGS),
                    exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH),
                    exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL));
            if (lines.length > 0) {
                PENDING.set(lines);
            }
        } catch (Throwable error) {
            LocketLogger.w("ExifWatermark", "Could not read source EXIF", error);
        }
    }

    /** Leaves the input untouched when disabled or when the source has no usable EXIF. */
    public static Bitmap apply(Bitmap bitmap) {
        String[] lines = PENDING.get();
        PENDING.remove();
        if (bitmap == null || lines == null || !LocketSettings.CAMERA_EXIF_WATERMARK.isActive()) {
            return bitmap;
        }
        try {
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            if (width < 160 || height < 160) {
                return bitmap;
            }
            Bitmap output = bitmap.copy(Bitmap.Config.ARGB_8888, true);
            if (output == null) {
                return bitmap;
            }
            Canvas canvas = new Canvas(output);
            float size = Math.max(11f, Math.min(width, height) * 0.025f);
            float pad = size * 0.65f;
            TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            text.setColor(Color.WHITE);
            text.setTextSize(size);
            text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            float maxWidth = width - 4 * pad;
            String[] fitted = new String[lines.length];
            float textWidth = 0;
            for (int i = 0; i < lines.length; i++) {
                fitted[i] = android.text.TextUtils.ellipsize(lines[i], text,
                        maxWidth, android.text.TextUtils.TruncateAt.END).toString();
                textWidth = Math.max(textWidth, text.measureText(fitted[i]));
            }
            float boxWidth = textWidth + 2 * pad;
            float boxHeight = lines.length * size * 1.3f + 1.2f * pad;
            float right = width - pad;
            float bottom = height - pad;
            Paint background = new Paint(Paint.ANTI_ALIAS_FLAG);
            background.setColor(Color.argb(190, 0, 0, 0));
            canvas.drawRoundRect(new RectF(right - boxWidth, bottom - boxHeight, right, bottom),
                    pad * 0.6f, pad * 0.6f, background);
            for (int i = 0; i < fitted.length; i++) {
                canvas.drawText(fitted[i], right - boxWidth + pad,
                        bottom - boxHeight + pad + size * (i + 0.8f) * 1.3f, text);
            }
            return output;
        } catch (Throwable error) {
            LocketLogger.w("ExifWatermark", "Could not draw badge", error);
            return bitmap;
        }
    }

    static String[] badgeLines(String make, String model, String aperture, String exposure,
            String iso, String focalLength, String dateTime) {
        List<String> lines = new ArrayList<>(3);
        String maker = clean(make);
        String camera = clean(model);
        if (!camera.isEmpty()) {
            lines.add(maker.isEmpty() || camera.toLowerCase(Locale.ROOT).startsWith(maker.toLowerCase(Locale.ROOT))
                    ? camera : maker + " " + camera);
        } else if (!maker.isEmpty()) {
            lines.add(maker);
        }
        List<String> exposureParts = new ArrayList<>(4);
        double f = positiveNumber(aperture);
        if (f > 0) exposureParts.add(String.format(Locale.US, "f/%.1f", f));
        double seconds = positiveNumber(exposure);
        if (seconds > 0) exposureParts.add(seconds < 1
                ? "1/" + Math.round(1 / seconds) + "s" : String.format(Locale.US, "%.1fs", seconds));
        double sensitivity = positiveNumber(iso);
        if (sensitivity > 0) exposureParts.add("ISO " + Math.round(sensitivity));
        double mm = positiveNumber(focalLength);
        if (mm > 0) exposureParts.add(String.format(Locale.US, "%.0fmm", mm));
        if (!exposureParts.isEmpty()) lines.add(String.join("  ·  ", exposureParts));
        String date = clean(dateTime);
        if (date.matches("\\d{4}:\\d{2}:\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
            lines.add(date.substring(0, 10).replace(':', '-') + date.substring(10, 16));
        }
        return lines.toArray(new String[0]);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim().replaceAll("[\\p{Cntrl}]+", " ").trim();
    }

    private static double positiveNumber(String value) {
        try {
            String text = clean(value);
            String[] fraction = text.split("/", -1);
            double number = Double.parseDouble(fraction[0]);
            if (fraction.length == 2) number /= Double.parseDouble(fraction[1]);
            return Double.isFinite(number) && number > 0 && number < 100000 ? number : 0;
        } catch (RuntimeException ignored) {
            return 0;
        }
    }
}
