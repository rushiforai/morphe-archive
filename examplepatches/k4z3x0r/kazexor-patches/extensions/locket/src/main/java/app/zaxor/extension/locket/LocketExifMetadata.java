/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketExifMetadata.java
// Java / Android API 26+ / Genuine EXIF lens metadata reader & corner-safe photography signature painter

package app.zaxor.extension.locket;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;

import java.io.File;
import java.io.InputStream;
import java.util.Locale;

/**
 * Extracts real device & optical EXIF telemetry (`Build.MODEL`, focal length, aperture, shutter
 * speed, ISO) for Leica / 35mm archival frames and paints optional corner-safe photography
 * signatures that never collide with Locket's rounded corners or bottom-right Retro Date Stamp.
 */
@SuppressWarnings("unused")
public final class LocketExifMetadata {

    public static final String PREF_SIGNATURE_TEXT = "lp_photo_signature_text";
    public static final String PREF_EXIF_BRAND_OVERRIDE = "lp_exif_brand_override";

    public static final String STYLE_OFF = "off";
    public static final String STYLE_MINIMAL_MONO = "minimal_mono";
    public static final String STYLE_LEICA_PILL = "leica_pill";
    public static final String STYLE_FILM_SCRIPT = "film_script";

    public static final String POS_BOTTOM_LEFT = "bottom_left";
    public static final String POS_TOP_LEFT = "top_left";
    public static final String POS_TOP_RIGHT = "top_right";

    public static final class CameraTelemetry {
        public final String brandLine;
        public final String opticalSpecLine;

        public CameraTelemetry(String brandLine, String opticalSpecLine) {
            this.brandLine = brandLine;
            this.opticalSpecLine = opticalSpecLine;
        }
    }

    private static volatile String lastObservedOpticalSpec = "";

    private LocketExifMetadata() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.EXIF_WATERMARK_SIGNATURE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.EXIF_WATERMARK_SIGNATURE);
    }

    /** Reads EXIF tags from a JPEG file path (if available) and caches optical specs for frame rendering. */
    public static void captureFromFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }
        File f = new File(filePath);
        if (!f.isFile()) {
            return;
        }
        lastObservedOpticalSpec = "";
        try {
            ExifInterface exif = new ExifInterface(filePath);
            String spec = formatOpticalSpec(
                    exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM),
                    exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH),
                    exif.getAttribute(ExifInterface.TAG_F_NUMBER),
                    exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME),
                    exif.getAttribute(ExifInterface.TAG_ISO_SPEED_RATINGS)
            );
            if (!spec.isEmpty()) {
                lastObservedOpticalSpec = spec;
            }
        } catch (Throwable ignored) {
        }
    }

    /** Captures live VisionCamera 5 sensor telemetry (focal length, aperture, shutter, ISO) at camera snap time. */
    public static void captureFromLiveSensor() {
        try {
            LocketCameraHardwarePro.SensorTelemetry t = LocketCameraHardwarePro.readLiveSensorTelemetry();
            if (t == null || !t.connected) {
                return;
            }
            String focalRaw = t.focalLengthMm > 0.5d ? String.format(Locale.US, "%.2f", t.focalLengthMm) : null;
            String fNum = t.aperture >= 0.8d ? String.format(Locale.US, "%.2f", t.aperture) : null;
            String expSec = t.exposureDurationSec > 0.0d ? String.format(Locale.US, "%.6f", t.exposureDurationSec) : null;
            String iso = t.iso >= 10.0d ? Integer.toString((int) Math.round(t.iso)) : null;
            String spec = formatOpticalSpec(null, focalRaw, fNum, expSec, iso);
            if (!spec.isEmpty()) {
                lastObservedOpticalSpec = spec;
            }
        } catch (Throwable ignored) {
        }
    }

    /** Reads EXIF optical specs from a gallery {@code content://} or {@code file://} URI. */
    public static void captureFromUri(Context context, Uri uri) {
        // Clear stale optical spec from any previous camera snap so screenshots/PNGs never inherit it.
        lastObservedOpticalSpec = "";
        if (uri == null) {
            return;
        }
        String scheme = uri.getScheme();
        if ("file".equalsIgnoreCase(scheme) || scheme == null) {
            String path = uri.getPath();
            if (path != null && !path.isEmpty()) {
                captureFromFile(path);
            }
            return;
        }
        if (context == null) {
            return;
        }
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            if (is == null) {
                return;
            }
            ExifInterface exif = new ExifInterface(is);
            String spec = formatOpticalSpec(
                    exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM),
                    exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH),
                    exif.getAttribute(ExifInterface.TAG_F_NUMBER),
                    exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME),
                    exif.getAttribute(ExifInterface.TAG_ISO_SPEED_RATINGS)
            );
            if (!spec.isEmpty()) {
                lastObservedOpticalSpec = spec;
            }
        } catch (Throwable ignored) {
        }
    }

    /** Resolves header brand & optical specs for Leica / 35mm archival frames. */
    public static CameraTelemetry resolveArchivalTelemetry(String dateStr) {
        boolean useReal = isFeatureActive()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.EXIF_REAL_DEVICE_META);
        String customBrand = LocketPatchesSettings.getExtraString(PREF_EXIF_BRAND_OVERRIDE, "").trim();
        String brand;
        if (!customBrand.isEmpty() && isFeatureActive()) {
            brand = customBrand.toUpperCase(Locale.US);
        } else if (useReal) {
            brand = buildCleanDeviceLabel();
        } else {
            brand = "LEICA  •  LOCKET";
        }

        String optical = (useReal && !lastObservedOpticalSpec.isEmpty())
                ? lastObservedOpticalSpec
                : (useReal ? "23mm  f/1.7  ISO 100" : "24mm  f/1.8");
        String rightLine = (dateStr != null && !dateStr.isEmpty())
                ? (optical + "  •  " + dateStr)
                : optical;
        return new CameraTelemetry(brand, rightLine);
    }

    /** Formats a readable hardware label from Android's Build metadata (safe in pure JVM unit tests too). */
    public static String buildCleanDeviceLabel() {
        String mfg = safeBuildField(Build.MANUFACTURER);
        String model = safeBuildField(Build.MODEL);
        if (model.isEmpty() && mfg.isEmpty()) {
            return "LOCKET PRO CAM";
        }
        String combined;
        if (!mfg.isEmpty() && !model.toUpperCase(Locale.US).startsWith(mfg.toUpperCase(Locale.US))) {
            combined = mfg + " " + model;
        } else {
            combined = !model.isEmpty() ? model : mfg;
        }
        String clean = combined.trim().replaceAll("\\s+", " ").toUpperCase(Locale.US);
        if (clean.length() > 22) {
            clean = clean.substring(0, 22).trim();
        }
        return clean + "  •  LOCKET";
    }

    /** Pure-JVM formatter converting raw EXIF strings into a crisp photography spec string. */
    public static String formatOpticalSpec(String focal35, String focalRaw, String fNumber,
                                           String exposureSec, String iso) {
        StringBuilder sb = new StringBuilder();
        int mm = parsePositiveInt(focal35);
        if (mm > 0 && mm < 600) {
            sb.append(mm).append("mm");
        } else {
            double rawMm = parseRationalOrDouble(focalRaw);
            if (rawMm > 0.5d && rawMm < 600.0d) {
                // Convert typical smartphone ~5-7mm actual focal length gently if not 35mm-eq
                int displayMm = rawMm < 12.0d ? (int) Math.round(rawMm * 4.2d) : (int) Math.round(rawMm);
                sb.append(Math.max(12, displayMm)).append("mm");
            }
        }
        double f = parseRationalOrDouble(fNumber);
        if (f >= 0.8d && f <= 32.0d) {
            if (sb.length() > 0) sb.append("  ");
            sb.append(String.format(Locale.US, "f/%.1f", f));
        }
        double exp = parseRationalOrDouble(exposureSec);
        if (exp > 0.0d && exp < 60.0d) {
            if (sb.length() > 0) sb.append("  ");
            if (exp < 0.5d) {
                int denom = Math.max(2, (int) Math.round(1.0d / exp));
                sb.append("1/").append(denom).append("s");
            } else {
                sb.append(String.format(Locale.US, "%.1fs", exp));
            }
        }
        int isoVal = parsePositiveInt(iso);
        if (isoVal >= 10 && isoVal <= 204800) {
            if (sb.length() > 0) sb.append("  ");
            sb.append("ISO ").append(isoVal);
        }
        return sb.toString();
    }

    /** Paints the optional corner-safe photography signature directly onto [canvas] if enabled. */
    public static void drawSignatureOverlayIfEnabled(Canvas canvas, int width, int height) {
        if (canvas == null || width <= 0 || height <= 0 || !isFeatureActive()) {
            return;
        }
        String style = LocketPatchesSettings.getOptionString(LocketPatchOption.PHOTO_SIGNATURE_STYLE);
        if (style == null || style.isEmpty() || STYLE_OFF.equals(style)) {
            return;
        }
        String pos = LocketPatchesSettings.getOptionString(LocketPatchOption.PHOTO_SIGNATURE_POSITION);
        String text = resolveSignatureDisplayText();
        drawSignatureOverlay(canvas, width, height, style, pos, text);
    }

    public static String resolveSignatureDisplayText() {
        String custom = LocketPatchesSettings.getExtraString(PREF_SIGNATURE_TEXT, "").trim();
        if (!custom.isEmpty()) {
            return custom.length() > 36 ? custom.substring(0, 36) : custom;
        }
        String label = buildCleanDeviceLabel().replace("  •  LOCKET", "").trim();
        return "SHOT ON " + label;
    }

    static void drawSignatureOverlay(Canvas canvas, int width, int height,
                                     String style, String position, String rawText) {
        if (canvas == null || rawText == null || rawText.trim().isEmpty()) {
            return;
        }
        String text = rawText.trim();
        int minDim = Math.min(width, height);
        // Corner-safe margins matching our verified Retro Date Stamp squircle clearance.
        // Top-left/top-right stay 100% clear of the bottom caption bar; if bottom_left is chosen,
        // lift safely above Locket's centered bottom caption pill so zero overlap ever occurs.
        float marginX = width * 0.068f;
        float marginY = height * 0.056f;
        boolean bottomLeft = POS_BOTTOM_LEFT.equals(position);
        boolean top = !bottomLeft;
        boolean right = POS_TOP_RIGHT.equals(position);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float textSize = Math.max(13f, minDim * (STYLE_FILM_SCRIPT.equals(style) ? 0.022f : 0.0175f));
        p.setTextSize(textSize);
        if (STYLE_FILM_SCRIPT.equals(style)) {
            p.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC));
            p.setLetterSpacing(0.03f);
        } else {
            p.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            p.setLetterSpacing(0.07f);
        }
        p.setColor(0xEBFFFFFF);
        p.setShadowLayer(Math.max(2f, minDim * 0.004f), 0f, 1.5f, 0xCC000000);

        float textW = p.measureText(text);
        Paint.FontMetrics fm = p.getFontMetrics();
        float textH = fm.descent - fm.ascent;

        if (STYLE_LEICA_PILL.equals(style)) {
            float dotR = textSize * 0.28f;
            float padH = textSize * 0.65f;
            float padV = textSize * 0.36f;
            float pillW = padH * 2f + dotR * 2f + textSize * 0.35f + textW;
            float pillH = textH + padV * 2f;
            float leftX = right ? (width - marginX - pillW) : marginX;
            float topY = top ? marginY : (height * 0.77f - pillH);

            Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
            bg.setColor(0x99101014);
            RectF rect = new RectF(leftX, topY, leftX + pillW, topY + pillH);
            canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, bg);

            Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(Math.max(1f, minDim * 0.0018f));
            border.setColor(0x40FFFFFF);
            canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, border);

            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(0xFFE31D2B);
            canvas.drawCircle(leftX + padH + dotR, topY + pillH * 0.5f, dotR, dot);

            p.clearShadowLayer();
            p.setTextAlign(Paint.Align.LEFT);
            float baseline = topY + padV - fm.ascent;
            canvas.drawText(text, leftX + padH + dotR * 2f + textSize * 0.35f, baseline, p);
            return;
        }

        p.setTextAlign(right ? Paint.Align.RIGHT : Paint.Align.LEFT);
        float x = right ? (width - marginX) : marginX;
        float baseline = top ? (marginY - fm.ascent) : (height * 0.77f - fm.descent);
        canvas.drawText(text, x, baseline, p);
    }

    private static String safeBuildField(String v) {
        return (v == null || "unknown".equalsIgnoreCase(v.trim())) ? "" : v.trim();
    }

    private static int parsePositiveInt(String s) {
        if (s == null || s.trim().isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(s.trim().split("\\.")[0]);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static double parseRationalOrDouble(String s) {
        if (s == null || s.trim().isEmpty()) {
            return -1.0d;
        }
        String t = s.trim();
        try {
            int slash = t.indexOf('/');
            if (slash > 0 && slash < t.length() - 1) {
                double num = Double.parseDouble(t.substring(0, slash));
                double den = Double.parseDouble(t.substring(slash + 1));
                return den > 0.0d ? (num / den) : -1.0d;
            }
            return Double.parseDouble(t);
        } catch (NumberFormatException ignored) {
            return -1.0d;
        }
    }
}
