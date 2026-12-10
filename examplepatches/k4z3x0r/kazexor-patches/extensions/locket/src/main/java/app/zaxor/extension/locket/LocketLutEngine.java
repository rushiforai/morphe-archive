/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketLutEngine.java
// Java / Android API 26+ / Pure-Java Adobe/DaVinci .cube 3D/1D LUT parser & trilinear color grading engine

package app.zaxor.extension.locket;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Build;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Pure-Java 3D/1D `.cube` LUT color grading engine (100% non-root, zero JNI dependencies).
 *
 * <p>Supports Adobe / DaVinci `.cube` files (`LUT_3D_SIZE` 9..65, `LUT_1D_SIZE` 2..4096) with
 * trilinear interpolation, plus 4 mathematically synthesized built-in cinema 3D LUTs
 * (`kodak_2383`, `fuji_eterna`, `tokyo_neon`, `pastel_dream`) cached at 17x17x17 lattice size.
 */
@SuppressWarnings("unused")
public final class LocketLutEngine {

    public static final String LUT_OFF = "off";
    public static final String LUT_KODAK_2383 = "kodak_2383";
    public static final String LUT_FUJI_ETERNA = "fuji_eterna";
    public static final String LUT_TOKYO_NEON = "tokyo_neon";
    public static final String LUT_PASTEL_DREAM = "pastel_dream";
    public static final String LUT_CUSTOM_CUBE = "custom_cube";

    static final String PREF_CUSTOM_LUT_NAME = "lp_custom_lut_name";
    private static final String LUT_DIR_NAME = "zaxor_luts";
    private static final String CUSTOM_CUBE_FILE = "custom.cube";
    private static final int MAX_CUBE_BYTES = 2 * 1024 * 1024;
    private static final int BUILTIN_SIZE = 17;

    public static final class LutTable {
        public final String title;
        public final int size;
        public final boolean is3D;
        public final float[] data; // interleaved R, G, B in [0..1]
        public final float domMinR, domMinG, domMinB;
        public final float domMaxR, domMaxG, domMaxB;

        LutTable(String title, int size, boolean is3D, float[] data,
                 float minR, float minG, float minB, float maxR, float maxG, float maxB) {
            this.title = title;
            this.size = size;
            this.is3D = is3D;
            this.data = data;
            this.domMinR = minR;
            this.domMinG = minG;
            this.domMinB = minB;
            this.domMaxR = maxR > minR ? maxR : 1.0f;
            this.domMaxG = maxG > minG ? maxG : 1.0f;
            this.domMaxB = maxB > minB ? maxB : 1.0f;
        }
    }

    private static final Object CACHE_LOCK = new Object();
    private static final Map<String, LutTable> BUILTIN_CACHE = new HashMap<>();
    private static volatile File appFilesDir;
    private static LutTable cachedCustomLut;
    private static long cachedCustomMtime = -1L;

    private LocketLutEngine() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        File files = (app != null ? app : context).getFilesDir();
        if (files != null) {
            appFilesDir = files;
        }
    }

    public static boolean isActive() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_LUT_3D_STUDIO)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.CUSTOM_LUT_3D_STUDIO)) {
            return false;
        }
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET);
        return preset != null && !preset.isEmpty() && !LUT_OFF.equals(preset);
    }

    public static String getCustomLutName() {
        return LocketPatchesSettings.getExtraString(PREF_CUSTOM_LUT_NAME, "");
    }

    public static boolean hasCustomLutFile(Context context) {
        init(context);
        File f = getCustomCubeFile();
        return f != null && f.isFile() && f.length() > 32L;
    }

    /** Imports and validates a `.cube` file stream, persisting it privately into `filesDir/zaxor_luts/custom.cube`. */
    public static LutTable importCustomCubeStream(Context context, InputStream in, String fallbackName) throws IOException {
        init(context);
        if (in == null) {
            throw new IOException("Empty .cube stream");
        }
        byte[] raw = readBounded(in, MAX_CUBE_BYTES);
        String text = new String(raw, StandardCharsets.UTF_8);
        LutTable parsed = parseCubeText(text, fallbackName);
        File dir = getLutDir();
        if (dir == null) {
            throw new IOException("Storage unavailable");
        }
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Cannot create LUT directory");
        }
        File dst = new File(dir, CUSTOM_CUBE_FILE);
        try (FileOutputStream fos = new FileOutputStream(dst)) {
            fos.write(raw);
            fos.flush();
        }
        String cleanTitle = (parsed.title != null && !parsed.title.trim().isEmpty())
                ? parsed.title.trim()
                : (fallbackName != null && !fallbackName.trim().isEmpty() ? fallbackName.trim() : "Custom .cube");
        synchronized (CACHE_LOCK) {
            cachedCustomLut = parsed;
            cachedCustomMtime = dst.lastModified();
        }
        LocketPatchesSettings.setExtraString(context, PREF_CUSTOM_LUT_NAME, cleanTitle);
        LocketPatchesSettings.setOptionString(context, LocketPatchOption.LUT_3D_PRESET, LUT_CUSTOM_CUBE);
        LocketPatchesLogger.info("Lut3D", "Imported custom LUT '" + cleanTitle + "' (size=" + parsed.size + ", 3D=" + parsed.is3D + ")");
        return parsed;
    }

    public static void deleteCustomLut(Context context) {
        init(context);
        File f = getCustomCubeFile();
        if (f != null && f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
        synchronized (CACHE_LOCK) {
            cachedCustomLut = null;
            cachedCustomMtime = -1L;
        }
        LocketPatchesSettings.setExtraString(context, PREF_CUSTOM_LUT_NAME, "");
        if (LUT_CUSTOM_CUBE.equals(LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET))) {
            LocketPatchesSettings.setOptionString(context, LocketPatchOption.LUT_3D_PRESET, LUT_OFF);
        }
    }

    /** Applies the currently configured 3D LUT (if active) onto [src], returning a newly graded bitmap or [src]. */
    public static Bitmap applyActiveLutIfEnabled(Bitmap src) {
        if (src == null || src.isRecycled() || !isActive()) {
            return src;
        }
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET);
        int intensityPct = LocketPatchesSettings.getOptionInt(LocketPatchOption.LUT_3D_INTENSITY_PCT);
        return applyLutPreset(src, preset, intensityPct);
    }

    public static Bitmap applyLutPreset(Bitmap src, String preset, int intensityPct) {
        if (src == null || src.isRecycled() || preset == null || LUT_OFF.equals(preset)) {
            return src;
        }
        LutTable table = resolveTable(preset);
        if (table == null) {
            return src;
        }
        float alpha = Math.max(0f, Math.min(1f, intensityPct / 100.0f));
        if (alpha <= 0.001f) {
            return src;
        }
        return applyTableToBitmap(src, table, alpha);
    }

    /**
     * Extracts a fast 4-corner affine 4x5 {@link android.graphics.ColorMatrix} approximation of the
     * active 3D/1D LUT so {@code TextureView.setLayerPaint} previews 3D LUTs live on the viewfinder.
     */
    public static float[] extractActiveLutPreviewMatrix() {
        if (!isActive()) {
            return null;
        }
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET);
        int intensityPct = LocketPatchesSettings.getOptionInt(LocketPatchOption.LUT_3D_INTENSITY_PCT);
        LutTable table = resolveTable(preset);
        if (table == null || table.data == null || table.size < 2) {
            return null;
        }
        float[] black = sampleCorner(table, 0, 0, 0);
        float[] red = sampleCorner(table, table.size - 1, 0, 0);
        float[] green = sampleCorner(table, 0, table.size - 1, 0);
        float[] blue = sampleCorner(table, 0, 0, table.size - 1);
        return LocketColorToneEngine.approximateLutAsColorMatrix(black, red, green, blue, intensityPct / 100f);
    }

    private static float[] sampleCorner(LutTable table, int ri, int gi, int bi) {
        int n = table.size;
        if (!table.is3D) {
            int maxIdx = n - 1;
            float r = table.data[Math.min(maxIdx, ri) * 3];
            float g = table.data[Math.min(maxIdx, gi) * 3 + 1];
            float b = table.data[Math.min(maxIdx, bi) * 3 + 2];
            return new float[]{r, g, b};
        }
        int base = ((bi * n + gi) * n + ri) * 3;
        if (base < 0 || base + 2 >= table.data.length) {
            return new float[]{ri > 0 ? 1f : 0f, gi > 0 ? 1f : 0f, bi > 0 ? 1f : 0f};
        }
        return new float[]{table.data[base], table.data[base + 1], table.data[base + 2]};
    }

    /** Parses Adobe / DaVinci `.cube` format text into a validated {@link LutTable}. */
    public static LutTable parseCubeText(String text, String fallbackTitle) throws IOException {
        if (text == null || text.trim().isEmpty()) {
            throw new IOException("Empty .cube file");
        }
        String title = fallbackTitle != null ? fallbackTitle : "Custom LUT";
        int size3d = -1;
        int size1d = -1;
        float minR = 0f, minG = 0f, minB = 0f;
        float maxR = 1f, maxG = 1f, maxB = 1f;

        String[] lines = text.split("\\r?\\n");
        // First pass: header metadata
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String upper = line.toUpperCase(Locale.US);
            if (upper.startsWith("TITLE")) {
                String rest = line.substring(5).trim();
                if (rest.startsWith("\"") && rest.endsWith("\"") && rest.length() >= 2) {
                    rest = rest.substring(1, rest.length() - 1);
                }
                if (!rest.isEmpty()) {
                    title = rest;
                }
            } else if (upper.startsWith("LUT_3D_SIZE")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 2) {
                    size3d = parseSafeInt(parts[1], -1);
                }
            } else if (upper.startsWith("LUT_1D_SIZE")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 2) {
                    size1d = parseSafeInt(parts[1], -1);
                }
            } else if (upper.startsWith("DOMAIN_MIN")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 4) {
                    minR = parseSafeFloat(parts[1], 0f);
                    minG = parseSafeFloat(parts[2], 0f);
                    minB = parseSafeFloat(parts[3], 0f);
                }
            } else if (upper.startsWith("DOMAIN_MAX")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 4) {
                    maxR = parseSafeFloat(parts[1], 1f);
                    maxG = parseSafeFloat(parts[2], 1f);
                    maxB = parseSafeFloat(parts[3], 1f);
                }
            }
        }

        boolean is3D;
        int size;
        int expectedTriples;
        if (size3d >= 2 && size3d <= 65) {
            is3D = true;
            size = size3d;
            expectedTriples = size * size * size;
        } else if (size1d >= 2 && size1d <= 4096) {
            is3D = false;
            size = size1d;
            expectedTriples = size;
        } else {
            throw new IOException("Unsupported or missing LUT_3D_SIZE (2..65) / LUT_1D_SIZE (2..4096)");
        }

        float[] data = new float[expectedTriples * 3];
        int idx = 0;
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            char c0 = line.charAt(0);
            if (!((c0 >= '0' && c0 <= '9') || c0 == '-' || c0 == '.' || c0 == '+')) {
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts.length < 3) {
                continue;
            }
            if (idx + 3 > data.length) {
                break;
            }
            data[idx++] = clamp01(parseSafeFloat(parts[0], 0f));
            data[idx++] = clamp01(parseSafeFloat(parts[1], 0f));
            data[idx++] = clamp01(parseSafeFloat(parts[2], 0f));
        }

        if (idx < data.length) {
            throw new IOException("Incomplete .cube LUT data (" + (idx / 3) + "/" + expectedTriples + " entries)");
        }
        return new LutTable(title, size, is3D, data, minR, minG, minB, maxR, maxG, maxB);
    }

    /** Core trilinear / linear LUT processor directly on an ARGB_8888 bitmap. */
    public static Bitmap applyTableToBitmap(Bitmap src, LutTable table, float alpha) {
        if (src == null || src.isRecycled() || table == null) {
            return src;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= 0 || h <= 0) {
            return src;
        }
        Bitmap working = src;
        if (Build.VERSION.SDK_INT >= 26 && src.getConfig() == Bitmap.Config.HARDWARE) {
            working = src.copy(Bitmap.Config.ARGB_8888, false);
            if (working == null) {
                return src;
            }
        }
        int[] pixels;
        try {
            pixels = new int[w * h];
            working.getPixels(pixels, 0, w, 0, 0, w, h);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("LutEngine", "Pixel read failed: " + t.getMessage());
            return src;
        } finally {
            if (working != src && !working.isRecycled()) {
                working.recycle();
            }
        }

        applyTableToPixels(pixels, table, alpha);

        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(pixels, 0, w, 0, 0, w, h);
        return out;
    }

    /** Pure-JVM pixel array grading helper (also directly unit-testable). */
    public static void applyTableToPixels(int[] pixels, LutTable table, float alpha) {
        if (pixels == null || table == null || alpha <= 0.001f) {
            return;
        }
        final float inv255 = 1.0f / 255.0f;
        final float invAlpha = 1.0f - alpha;
        final int n = table.size;
        final int maxIdx = n - 1;
        final float[] lut = table.data;
        final float scaleR = 1.0f / (table.domMaxR - table.domMinR);
        final float scaleG = 1.0f / (table.domMaxG - table.domMinG);
        final float scaleB = 1.0f / (table.domMaxB - table.domMinB);

        if (table.is3D) {
            final int strideB = n * n;
            for (int i = 0; i < pixels.length; i++) {
                int argb = pixels[i];
                int a = (argb >>> 24) & 0xFF;
                float rIn = ((argb >>> 16) & 0xFF) * inv255;
                float gIn = ((argb >>> 8) & 0xFF) * inv255;
                float bIn = (argb & 0xFF) * inv255;

                float rn = clamp01((rIn - table.domMinR) * scaleR) * maxIdx;
                float gn = clamp01((gIn - table.domMinG) * scaleG) * maxIdx;
                float bn = clamp01((bIn - table.domMinB) * scaleB) * maxIdx;

                int r0 = (int) rn;
                int g0 = (int) gn;
                int b0 = (int) bn;
                int r1 = r0 < maxIdx ? r0 + 1 : maxIdx;
                int g1 = g0 < maxIdx ? g0 + 1 : maxIdx;
                int b1 = b0 < maxIdx ? b0 + 1 : maxIdx;

                float dr = rn - r0;
                float dg = gn - g0;
                float db = bn - b0;

                // .cube spec: R varies fastest, then G, then B -> index = (b*N*N + g*N + r)*3
                int i000 = (b0 * strideB + g0 * n + r0) * 3;
                int i100 = (b0 * strideB + g0 * n + r1) * 3;
                int i010 = (b0 * strideB + g1 * n + r0) * 3;
                int i110 = (b0 * strideB + g1 * n + r1) * 3;
                int i001 = (b1 * strideB + g0 * n + r0) * 3;
                int i101 = (b1 * strideB + g0 * n + r1) * 3;
                int i011 = (b1 * strideB + g1 * n + r0) * 3;
                int i111 = (b1 * strideB + g1 * n + r1) * 3;

                float rOut = trilerp(lut[i000], lut[i100], lut[i010], lut[i110],
                        lut[i001], lut[i101], lut[i011], lut[i111], dr, dg, db);
                float gOut = trilerp(lut[i000 + 1], lut[i100 + 1], lut[i010 + 1], lut[i110 + 1],
                        lut[i001 + 1], lut[i101 + 1], lut[i011 + 1], lut[i111 + 1], dr, dg, db);
                float bOut = trilerp(lut[i000 + 2], lut[i100 + 2], lut[i010 + 2], lut[i110 + 2],
                        lut[i001 + 2], lut[i101 + 2], lut[i011 + 2], lut[i111 + 2], dr, dg, db);

                int rFinal = clampByte((rIn * invAlpha + rOut * alpha) * 255.0f);
                int gFinal = clampByte((gIn * invAlpha + gOut * alpha) * 255.0f);
                int bFinal = clampByte((bIn * invAlpha + bOut * alpha) * 255.0f);
                pixels[i] = (a << 24) | (rFinal << 16) | (gFinal << 8) | bFinal;
            }
        } else {
            for (int i = 0; i < pixels.length; i++) {
                int argb = pixels[i];
                int a = (argb >>> 24) & 0xFF;
                float rIn = ((argb >>> 16) & 0xFF) * inv255;
                float gIn = ((argb >>> 8) & 0xFF) * inv255;
                float bIn = (argb & 0xFF) * inv255;

                float rOut = sample1D(lut, maxIdx, clamp01((rIn - table.domMinR) * scaleR), 0);
                float gOut = sample1D(lut, maxIdx, clamp01((gIn - table.domMinG) * scaleG), 1);
                float bOut = sample1D(lut, maxIdx, clamp01((bIn - table.domMinB) * scaleB), 2);

                int rFinal = clampByte((rIn * invAlpha + rOut * alpha) * 255.0f);
                int gFinal = clampByte((gIn * invAlpha + gOut * alpha) * 255.0f);
                int bFinal = clampByte((bIn * invAlpha + bOut * alpha) * 255.0f);
                pixels[i] = (a << 24) | (rFinal << 16) | (gFinal << 8) | bFinal;
            }
        }
    }

    /** Generates a vibrant synthetic portrait/sunset gradient sample card for instant Studio preview. */
    public static Bitmap createPreviewSampleCard(int width, int height) {
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint sky = new Paint(Paint.ANTI_ALIAS_FLAG);
        sky.setShader(new LinearGradient(0, 0, width, height,
                new int[]{0xFF1A2A6C, 0xFFB21F1F, 0xFFFDBB2D},
                new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, width, height, sky);

        // Warm skin/sun circle & teal shadow band to showcase split-toning clearly
        Paint sun = new Paint(Paint.ANTI_ALIAS_FLAG);
        sun.setColor(0xFFFFD8A8);
        c.drawCircle(width * 0.68f, height * 0.36f, Math.min(width, height) * 0.18f, sun);

        Paint hill = new Paint(Paint.ANTI_ALIAS_FLAG);
        hill.setColor(0xFF18303B);
        c.drawCircle(width * 0.28f, height * 0.96f, width * 0.56f, hill);

        Paint mint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mint.setColor(0xFF3AB795);
        c.drawCircle(width * 0.80f, height * 0.88f, width * 0.34f, mint);
        return bmp;
    }

    public static LutTable resolveTable(String preset) {
        if (preset == null || LUT_OFF.equals(preset)) {
            return null;
        }
        if (LUT_CUSTOM_CUBE.equals(preset)) {
            return loadCustomCubeIfPresent();
        }
        synchronized (CACHE_LOCK) {
            LutTable cached = BUILTIN_CACHE.get(preset);
            if (cached != null) {
                return cached;
            }
        }
        LutTable built = synthesizeBuiltinLut(preset);
        if (built != null) {
            synchronized (CACHE_LOCK) {
                BUILTIN_CACHE.put(preset, built);
            }
        }
        return built;
    }

    private static LutTable loadCustomCubeIfPresent() {
        File f = getCustomCubeFile();
        if (f == null || !f.isFile() || f.length() <= 32L || f.length() > MAX_CUBE_BYTES) {
            return null;
        }
        long mtime = f.lastModified();
        synchronized (CACHE_LOCK) {
            if (cachedCustomLut != null && cachedCustomMtime == mtime) {
                return cachedCustomLut;
            }
        }
        try (FileInputStream fis = new FileInputStream(f)) {
            byte[] raw = readBounded(fis, MAX_CUBE_BYTES);
            LutTable parsed = parseCubeText(new String(raw, StandardCharsets.UTF_8), getCustomLutName());
            synchronized (CACHE_LOCK) {
                cachedCustomLut = parsed;
                cachedCustomMtime = mtime;
            }
            return parsed;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Lut3D", "Failed reading custom .cube: " + t.getMessage());
            return null;
        }
    }

    /** Builds genuine non-linear 17x17x17 3D LUT lattices with split-toning & S-curve film response. */
    static LutTable synthesizeBuiltinLut(String preset) {
        final int n = BUILTIN_SIZE;
        float[] data = new float[n * n * n * 3];
        int ptr = 0;
        for (int bi = 0; bi < n; bi++) {
            float b = bi / (float) (n - 1);
            for (int gi = 0; gi < n; gi++) {
                float g = gi / (float) (n - 1);
                for (int ri = 0; ri < n; ri++) {
                    float r = ri / (float) (n - 1);
                    float lum = 0.2126f * r + 0.7152f * g + 0.0722f * b;
                    float outR = r, outG = g, outB = b;

                    if (LUT_KODAK_2383.equals(preset)) {
                        // Classic Hollywood 2383 print film: deep teal shadows, warm amber highlights, S-curve contrast
                        float scR = sCurve(r, 0.22f);
                        float scG = sCurve(g, 0.18f);
                        float scB = sCurve(b, 0.20f);
                        float shadow = (1.0f - lum) * (1.0f - lum);
                        float high = lum * lum;
                        outR = clamp01(scR - shadow * 0.08f + high * 0.11f);
                        outG = clamp01(scG + shadow * 0.03f + high * 0.03f);
                        outB = clamp01(scB + shadow * 0.11f - high * 0.10f);
                    } else if (LUT_FUJI_ETERNA.equals(preset)) {
                        // Soft cinema low-contrast film: lifted blacks, muted lush greens, smooth rolled highlights
                        float lift = 0.045f;
                        float rollR = lift + r * 0.89f;
                        float rollG = lift + g * 0.91f;
                        float rollB = lift + b * 0.90f;
                        outR = clamp01(rollR * 0.92f + lum * 0.08f - (1f - lum) * 0.02f);
                        outG = clamp01(rollG * 0.96f + lum * 0.05f + 0.015f);
                        outB = clamp01(rollB * 0.93f + lum * 0.07f + (1f - lum) * 0.03f);
                    } else if (LUT_TOKYO_NEON.equals(preset)) {
                        // Cyberpunk Tokyo night: electric cyan shadows, magenta-violet mids, crisp highlights
                        float scR = sCurve(r, 0.26f);
                        float scG = sCurve(g, 0.22f);
                        float scB = sCurve(b, 0.28f);
                        float mid = 4.0f * lum * (1.0f - lum);
                        outR = clamp01(scR + mid * 0.09f - (1f - lum) * 0.07f);
                        outG = clamp01(scG - mid * 0.06f + (1f - lum) * 0.05f);
                        outB = clamp01(scB + 0.08f + mid * 0.06f);
                    } else if (LUT_PASTEL_DREAM.equals(preset)) {
                        // Airy Japanese pastel film: bright lifted shadows, rosy peach skin tones, airy sky
                        outR = clamp01(0.08f + r * 0.86f + lum * 0.08f);
                        outG = clamp01(0.06f + g * 0.86f + lum * 0.05f);
                        outB = clamp01(0.09f + b * 0.85f + (1f - lum) * 0.05f);
                    } else {
                        return null;
                    }
                    data[ptr++] = outR;
                    data[ptr++] = outG;
                    data[ptr++] = outB;
                }
            }
        }
        return new LutTable(preset, n, true, data, 0f, 0f, 0f, 1f, 1f, 1f);
    }

    private static float sCurve(float x, float strength) {
        float c = (float) (0.5d - 0.5d * Math.cos(x * Math.PI));
        return clamp01(x * (1.0f - strength) + c * strength);
    }

    private static float trilerp(float c000, float c100, float c010, float c110,
                                 float c001, float c101, float c011, float c111,
                                 float dr, float dg, float db) {
        float c00 = c000 + (c100 - c000) * dr;
        float c10 = c010 + (c110 - c010) * dr;
        float c01 = c001 + (c101 - c001) * dr;
        float c11 = c011 + (c111 - c011) * dr;
        float c0 = c00 + (c10 - c00) * dg;
        float c1 = c01 + (c11 - c01) * dg;
        return c0 + (c1 - c0) * db;
    }

    private static float sample1D(float[] lut, int maxIdx, float x, int channel) {
        float pos = x * maxIdx;
        int i0 = (int) pos;
        int i1 = i0 < maxIdx ? i0 + 1 : maxIdx;
        float frac = pos - i0;
        float v0 = lut[i0 * 3 + channel];
        float v1 = lut[i1 * 3 + channel];
        return v0 + (v1 - v0) * frac;
    }

    private static File getLutDir() {
        File base = appFilesDir;
        return base != null ? new File(base, LUT_DIR_NAME) : null;
    }

    private static File getCustomCubeFile() {
        File dir = getLutDir();
        return dir != null ? new File(dir, CUSTOM_CUBE_FILE) : null;
    }

    private static byte[] readBounded(InputStream in, int maxBytes) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int r;
        while ((r = in.read(buf)) != -1) {
            total += r;
            if (total > maxBytes) {
                throw new IOException(".cube file exceeds 2 MB limit");
            }
            out.write(buf, 0, r);
        }
        return out.toByteArray();
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static int clampByte(float v) {
        int i = Math.round(v);
        return i < 0 ? 0 : (i > 255 ? 255 : i);
    }

    private static int parseSafeInt(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static float parseSafeFloat(String s, float fallback) {
        try {
            float v = Float.parseFloat(s.trim());
            return Float.isNaN(v) || Float.isInfinite(v) ? fallback : v;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
