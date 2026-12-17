/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.media.AudioManager;
import android.widget.Toast;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Clean-room Media, Document Scan &amp; Voice Privacy engine bundling 5 high-value offline tools
 * inside existing Zalo Flagship Suites (keeps portfolio at exactly 50 patches):
 * <ol>
 *   <li>Multi-Preset Watermark Studio (CCCD / Shop + SĐT / Internal Doc)</li>
 *   <li>CamScanner-Style B&amp;W Document Scan Filter (pure-Java contrast/threshold)</li>
 *   <li>Auto Earpiece Voice Privacy (proximity-sensor speakerphone -&gt; earpiece routing)</li>
 *   <li>Voice -&gt; Text -&gt; Translate Pipeline bridge</li>
 *   <li>1-Tap Chat Media ZIP Archive (buffered 64KB, Zip-Slip safe)</li>
 * </ol>
 */
public final class ZaloMediaDocSuite {
    public static final int WATERMARK_PRESET_CCCD = 0;
    public static final int WATERMARK_PRESET_SHOP = 1;
    public static final int WATERMARK_PRESET_CONFIDENTIAL = 2;

    private static final int ZIP_BUFFER_BYTES = 65_536;

    private ZaloMediaDocSuite() { }

    // ==================== #5 Multi-Preset Watermark Studio ====================

    public static String resolveWatermarkText(Context context, int preset, String customText) {
        if (customText != null && !customText.trim().isEmpty()) return customText.trim();
        if (preset == WATERMARK_PRESET_SHOP) {
            return "OFFICIAL SHOP \u2022 DO NOT REUPLOAD";
        }
        if (preset == WATERMARK_PRESET_CONFIDENTIAL) {
            return "T\u00c0I LI\u1ec6U N\u1ed8I B\u1ed8 \u2022 CONFIDENTIAL";
        }
        return "CH\u1ec8 D\u00d9NG X\u00c1C TH\u1ef0C \u2022 KH\u00d4NG SAO CH\u00c9P";
    }

    /** Renders a tiled diagonal semi-transparent watermark onto a copy of {@code source}. */
    public static Bitmap applyDiagonalWatermark(Bitmap source, String text, int alpha0To255) {
        if (source == null || source.isRecycled()) return source;
        String label = (text == null || text.trim().isEmpty()) ? "KazeXor Watermark" : text.trim();
        int clampedAlpha = Math.max(20, Math.min(220, alpha0To255));
        Bitmap out = source.copy(Bitmap.Config.ARGB_8888, true);
        if (out == null) return source;
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.argb(clampedAlpha, 220, 38, 38));
        paint.setTextSize(Math.max(18f, Math.min(out.getWidth(), out.getHeight()) * 0.045f));
        paint.setFakeBoldText(true);

        int stepX = Math.max(120, (int) (paint.measureText(label) * 1.45f));
        int stepY = Math.max(90, (int) (paint.getTextSize() * 4.2f));
        canvas.save();
        canvas.rotate(-28f, out.getWidth() * 0.5f, out.getHeight() * 0.5f);
        for (int y = -out.getHeight(); y < out.getHeight() * 2; y += stepY) {
            for (int x = -out.getWidth(); x < out.getWidth() * 2; x += stepX) {
                canvas.drawText(label, x, y, paint);
            }
        }
        canvas.restore();
        return out;
    }

    // ==================== #7 CamScanner-Style B&W Document Filter ====================

    /**
     * Pure-Java adaptive luminance &amp; contrast enhancement transforming dimly-lit document
     * photos into crisp white-paper, dark-ink scans (off-UI-thread recommended).
     */
    public static Bitmap applyDocumentScanFilter(Bitmap source, boolean highContrastBw) {
        if (source == null || source.isRecycled()) return source;
        int w = source.getWidth();
        int h = source.getHeight();
        if (w <= 0 || h <= 0) return source;
        int[] pixels = new int[w * h];
        source.getPixels(pixels, 0, w, 0, 0, w, h);

        long lumSum = 0L;
        for (int p : pixels) {
            int r = (p >> 16) & 0xFF;
            int g = (p >> 8) & 0xFF;
            int b = p & 0xFF;
            lumSum += (r * 77 + g * 150 + b * 29) >> 8;
        }
        int meanLum = (int) (lumSum / pixels.length);
        int threshold = Math.max(85, Math.min(200, (int) (meanLum * 0.88f)));

        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            int r = (p >> 16) & 0xFF;
            int g = (p >> 8) & 0xFF;
            int b = p & 0xFF;
            int lum = (r * 77 + g * 150 + b * 29) >> 8;
            int outLum;
            if (highContrastBw) {
                outLum = lum < threshold ? 18 : 255;
            } else {
                int stretched = (int) ((lum - threshold * 0.45f) * 1.65f);
                outLum = Math.max(0, Math.min(255, stretched));
            }
            pixels[i] = 0xFF000000 | (outLum << 16) | (outLum << 8) | outLum;
        }
        Bitmap result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        result.setPixels(pixels, 0, w, 0, 0, w, h);
        return result;
    }

    // ==================== #9 Auto Earpiece Voice Privacy ====================

    public static boolean isAutoEarpieceEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.AUTO_EARPIECE_VOICE, false);
    }

    /** Routes voice playback to the private earpiece when proximity sensor detects ear-near. */
    public static SensorEventListener createEarpieceProximityListener(Context context, Sensor proximitySensor) {
        final Context appCtx = context != null ? context.getApplicationContext() : null;
        final float maxRange = proximitySensor != null ? proximitySensor.getMaximumRange() : 5f;
        return new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                if (appCtx == null || event == null || event.values == null || event.values.length == 0) return;
                if (!isAutoEarpieceEnabled(appCtx)) return;
                boolean nearEar = event.values[0] < Math.min(4f, maxRange);
                AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
                if (am == null) return;
                try {
                    am.setMode(nearEar ? AudioManager.MODE_IN_COMMUNICATION : AudioManager.MODE_NORMAL);
                    am.setSpeakerphoneOn(!nearEar);
                } catch (Throwable ignored) { }
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) { }
        };
    }

    // ==================== #14 Voice -> Text -> Translate Pipeline ====================

    public static boolean isVoiceToTranslateEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.VOICE_TO_TRANSLATE, false);
    }

    /** Formats a dual transcript + translated line cleanly for chat display. */
    public static String formatVoiceTranslationResult(String originalTranscript, String translatedText) {
        String orig = originalTranscript == null ? "" : originalTranscript.trim();
        String trans = translatedText == null ? "" : translatedText.trim();
        if (orig.isEmpty()) return trans;
        if (trans.isEmpty() || trans.equalsIgnoreCase(orig)) return orig;
        return orig + "\n\u21B3 " + trans;
    }

    // ==================== #17 1-Tap Chat Media ZIP Archive ====================

    /** Sanitizes a ZIP entry filename to block path traversal (Zip Slip). */
    public static String sanitizeZipEntryName(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) return "file.bin";
        String name = rawName.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) name = name.substring(slash + 1);
        name = name.replace("..", "_").trim();
        return name.isEmpty() ? "file.bin" : name;
    }

    /** Archives a list of verified local media/document files into a single ZIP file (64KB buffer). */
    public static int createMediaZipArchive(List<File> files, File outZip) throws IOException {
        if (files == null || outZip == null) return 0;
        File parent = outZip.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        int written = 0;
        byte[] buf = new byte[ZIP_BUFFER_BYTES];
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outZip)))) {
            for (File f : files) {
                if (f == null || !f.isFile() || !f.canRead()) continue;
                String entryName = sanitizeZipEntryName(f.getName());
                zos.putNextEntry(new ZipEntry(written + "_" + entryName));
                try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(f))) {
                    int n;
                    while ((n = bis.read(buf)) > 0) {
                        zos.write(buf, 0, n);
                    }
                }
                zos.closeEntry();
                written++;
            }
        }
        return written;
    }

    // ==================== Interactive Studio Sheet ====================

    public static void openStudio(Activity activity, boolean darkMode, boolean vi, Runnable onRefresh) {
        if (activity == null || activity.isFinishing()) return;
        SharedPreferences sp = ZaxorPrefs.of(activity);
        String[] items = {
            (sp.getBoolean(ZaxorPrefs.WATERMARK_PRESETS, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "D\u1ea5u ch\u00ecm Watermark \u0111a m\u1eabu (CCCD / Shop / N\u1ed9i b\u1ed9)" : "Multi-Preset Watermark Studio"),
            (sp.getBoolean(ZaxorPrefs.DOC_BW_SCAN_FILTER, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "L\u1ecdc Scan gi\u1ea5y t\u1edd tr\u1eafng-\u0111en s\u1eafc n\u00e9t (CamScanner)" : "B&W Document Scan Filter"),
            (isAutoEarpieceEnabled(activity) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "\u00c1p tai nghe tin tho\u1ea1i loa trong ri\u00eang t\u01b0" : "Auto Earpiece Voice Privacy"),
            (isVoiceToTranslateEnabled(activity) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "Chuy\u1ec3n tin tho\u1ea1i ngo\u1ea1i ng\u1eef sang ch\u1eef + d\u1ecbch ngay" : "Voice -> Text -> Instant Translate"),
            (sp.getBoolean(ZaxorPrefs.CHAT_MEDIA_ZIP_ARCHIVE, false) ? "[B\u1eacT] " : "[T\u1eaeT] ")
                + (vi ? "\u0110\u00f3ng g\u00f3i media & t\u00e0i li\u1ec7u h\u1ed9i tho\u1ea1i th\u00e0nh 1 file .ZIP" : "1-Tap Chat Media ZIP Archive")
        };
        new AlertDialog.Builder(activity, app.zaxor.extension.zalo.ui.ZaloUi.dialogTheme(
                app.zaxor.extension.zalo.ui.ZaloUi.auroraPalette(activity, darkMode).dark))
            .setTitle(vi ? "Media, Scan Gi\u1ea5y T\u1edd & Tho\u1ea1i Ri\u00eang T\u01b0" : "Media, Document Scan & Voice Suite")
            .setItems(items, (dlg, which) -> {
                String[] keys = {
                    ZaxorPrefs.WATERMARK_PRESETS,
                    ZaxorPrefs.DOC_BW_SCAN_FILTER,
                    ZaxorPrefs.AUTO_EARPIECE_VOICE,
                    ZaxorPrefs.VOICE_TO_TRANSLATE,
                    ZaxorPrefs.CHAT_MEDIA_ZIP_ARCHIVE
                };
                String key = keys[which];
                sp.edit().putBoolean(key, !sp.getBoolean(key, false)).apply();
                Toast.makeText(activity, vi ? "\u0110\u00e3 c\u1eadp nh\u1eadt c\u00f4ng c\u1ee5 Media" : "Media tool updated", Toast.LENGTH_SHORT).show();
                if (onRefresh != null) onRefresh.run();
            })
            .setNegativeButton(vi ? "\u0110\u00f3ng" : "Close", null)
            .show();
    }
}
