/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCustomFontManager.java
// Java / Android API 26+ / Global React Native & native Studio custom Typeface manager + .ttf/.otf SAF importer

package app.zaxor.extension.locket;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Replaces Locket's bundled React Native font families (and Locket X0R native dialogs) with either
 * a curated Android typeface family or a user-imported {@code .ttf} / {@code .otf} font file stored
 * inside app-private {@code filesDir/zaxor_fonts/custom_font.ttf}.
 */
@SuppressWarnings("unused")
public final class LocketCustomFontManager {

    public static final String PRESET_SYSTEM = "system";
    public static final String PRESET_SERIF = "serif";
    public static final String PRESET_MONOSPACE = "monospace";
    public static final String PRESET_CONDENSED = "sans_condensed";
    public static final String PRESET_CASUAL = "casual";
    public static final String PRESET_THIN = "sans_thin";
    public static final String PRESET_CURSIVE = "cursive";
    public static final String PRESET_SANS_LIGHT = "sans_light";
    public static final String PRESET_SANS_BLACK = "sans_black";
    public static final String PRESET_CUSTOM_FILE = "custom_file";

    public static final String PREF_CUSTOM_FONT_LABEL = "lp_custom_font_label";

    private static final String FONT_DIR = "zaxor_fonts";
    private static final String CUSTOM_FONT_FILE = "custom_font.ttf";
    private static final long MAX_FONT_BYTES = 16L * 1024L * 1024L;

    private static volatile File appFilesDir;
    private static volatile Typeface cachedCustomBase;
    private static volatile long cachedCustomMtime = -1L;
    private static volatile boolean styleCacheDirty = true;
    private static volatile boolean cachedFontActive;
    private static volatile boolean cachedForceBold;
    private static volatile float cachedFontScale = 1.0f;
    private static volatile Typeface[] cachedStyleFaces;

    private LocketCustomFontManager() {
    }

    public static void init(Context context) {
        if (context != null) {
            appFilesDir = context.getApplicationContext().getFilesDir();
        }
        invalidateCache();
    }

    /** Clears the O(1) Typeface &amp; scale cache so live Jetpack Compose draws pick up new fonts instantly. */
    public static void invalidateCache() {
        styleCacheDirty = true;
    }

    private static void ensureStyleCache() {
        if (!styleCacheDirty) {
            return;
        }
        boolean paused = LocketPatchesSettings.isPaused();
        boolean applied = LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_APP_FONT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CUSTOM_APP_FONT);
        if (paused || !applied) {
            cachedFontActive = false;
            cachedForceBold = false;
            cachedFontScale = 1.0f;
            cachedStyleFaces = null;
            styleCacheDirty = false;
            return;
        }
        int pct = LocketPatchesSettings.getOptionInt(LocketPatchOption.CUSTOM_FONT_SCALE_PCT);
        cachedFontScale = normalizeFontScaleFactor(pct);
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.CUSTOM_FONT_PRESET);
        boolean forceBold = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CUSTOM_FONT_WEIGHT_BOLD);
        cachedForceBold = forceBold;
        if (preset == null || preset.isEmpty() || PRESET_SYSTEM.equals(preset)) {
            cachedFontActive = forceBold;
            cachedStyleFaces = null;
        } else {
            Typeface[] faces = new Typeface[4];
            for (int style = 0; style < 4; style++) {
                int eff = forceBold ? (style | Typeface.BOLD) : style;
                faces[style] = buildTypefaceForPreset(preset, eff);
            }
            cachedStyleFaces = faces;
            cachedFontActive = faces[0] != null || forceBold;
        }
        styleCacheDirty = false;
    }

    /** Pure-JVM font scale clamp mapping {@code 85..125} percent into {@code 0.85f..1.25f}. */
    public static float normalizeFontScaleFactor(int pct) {
        if (pct < 85 || pct > 125) {
            return 1.0f;
        }
        return pct / 100.0f;
    }

    /**
     * Hooked in place of {@code Paint.setTypeface(Typeface)} across Jetpack Compose text layout,
     * {@code TypefaceSpan}, and Home Widget Canvas renderers on Locket Native 2.2.3+.
     */
    public static Typeface applyTypefaceToPaint(Paint paint, Typeface stockTypeface) {
        if (paint == null) {
            return stockTypeface;
        }
        ensureStyleCache();
        if (!cachedFontActive) {
            return paint.setTypeface(stockTypeface);
        }
        int style = stockTypeface != null ? (stockTypeface.getStyle() & 3) : Typeface.NORMAL;
        Typeface[] faces = cachedStyleFaces;
        Typeface chosen = (faces != null && style >= 0 && style < faces.length) ? faces[style] : null;
        if (chosen == null && cachedForceBold) {
            chosen = Typeface.create(stockTypeface != null ? stockTypeface : Typeface.DEFAULT, style | Typeface.BOLD);
        }
        return paint.setTypeface(chosen != null ? chosen : stockTypeface);
    }

    /**
     * Hooked into Jetpack Compose {@code AndroidTextPaint.setTextSize(float)} for live UI font scaling.
     */
    public static void applyTextSizeToPaint(Paint paint, float stockSizePx) {
        if (paint == null) {
            return;
        }
        ensureStyleCache();
        float scale = cachedFontScale;
        if (scale != 1.0f && stockSizePx > 0f) {
            paint.setTextSize(stockSizePx * scale);
        } else {
            paint.setTextSize(stockSizePx);
        }
    }

    public static boolean isCustomFontActive() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_APP_FONT)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.CUSTOM_APP_FONT)) {
            return false;
        }
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.CUSTOM_FONT_PRESET);
        boolean hasPreset = preset != null && !preset.isEmpty() && !PRESET_SYSTEM.equals(preset);
        boolean bold = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CUSTOM_FONT_WEIGHT_BOLD);
        return hasPreset || bold;
    }

    /**
     * Hooked directly into React Native's companion font loader ({@code (String, int, AssetManager) -> Typeface}).
     * Returning {@code null} preserves stock Locket typography.
     */
    public static Typeface resolveOverride(int requestedStyle) {
        if (!isCustomFontActive()) {
            return null;
        }
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.CUSTOM_FONT_PRESET);
        boolean forceBold = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CUSTOM_FONT_WEIGHT_BOLD);
        int effectiveStyle = forceBold ? (requestedStyle | Typeface.BOLD) : requestedStyle;
        return buildTypefaceForPreset(preset, effectiveStyle);
    }

    /** Resolves a Typeface for a specific preset + style (also used by live Studio preview & LocketTheme). */
    public static Typeface buildTypefaceForPreset(String preset, int style) {
        if (preset == null || preset.isEmpty() || PRESET_SYSTEM.equals(preset)) {
            return null;
        }
        try {
            if (PRESET_CUSTOM_FILE.equals(preset)) {
                Typeface base = loadCachedCustomTypeface();
                if (base != null) {
                    return style == Typeface.NORMAL ? base : Typeface.create(base, style);
                }
                return null;
            }
            String family = androidFamilyNameForPreset(preset);
            if (family == null) {
                return null;
            }
            return Typeface.create(family, style);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("CustomFont", "Typeface create failed for " + preset + ": " + t.getMessage());
            return null;
        }
    }

    /** Pure-JVM mapping from preset ID to Android system font family name. */
    public static String androidFamilyNameForPreset(String preset) {
        if (preset == null) {
            return null;
        }
        switch (preset) {
            case PRESET_SERIF:
                return "serif";
            case PRESET_MONOSPACE:
                return "monospace";
            case PRESET_CONDENSED:
                return "sans-serif-condensed";
            case PRESET_CASUAL:
                return "casual";
            case PRESET_THIN:
                return "sans-serif-thin";
            case PRESET_CURSIVE:
                return "cursive";
            case PRESET_SANS_LIGHT:
                return "sans-serif-light";
            case PRESET_SANS_BLACK:
                return "sans-serif-black";
            default:
                return null;
        }
    }

    /** Pure-JVM magic header validator accepting TrueType (.ttf), OpenType (.otf), or TrueType Collection (.ttc). */
    public static boolean isValidFontMagic(byte[] header) {
        if (header == null || header.length < 4) {
            return false;
        }
        int b0 = header[0] & 0xFF;
        int b1 = header[1] & 0xFF;
        int b2 = header[2] & 0xFF;
        int b3 = header[3] & 0xFF;
        // TrueType: 00 01 00 00
        if (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00) return true;
        // OpenType CFF: 'OTTO'
        if (b0 == 'O' && b1 == 'T' && b2 == 'T' && b3 == 'O') return true;
        // Apple TrueType: 'true'
        if (b0 == 't' && b1 == 'r' && b2 == 'u' && b3 == 'e') return true;
        // TrueType Collection: 'ttcf'
        return b0 == 't' && b1 == 't' && b2 == 'c' && b3 == 'f';
    }

    public static File getCustomFontFile(Context context) {
        File base = context != null ? context.getApplicationContext().getFilesDir() : appFilesDir;
        if (base == null) {
            return null;
        }
        return new File(new File(base, FONT_DIR), CUSTOM_FONT_FILE);
    }

    public static boolean hasImportedCustomFont(Context context) {
        File f = getCustomFontFile(context);
        return f != null && f.isFile() && f.length() >= 256L;
    }

    public static String getImportedFontLabel() {
        String lbl = LocketPatchesSettings.getExtraString(PREF_CUSTOM_FONT_LABEL, "").trim();
        return lbl.isEmpty() ? "custom_font.ttf" : lbl;
    }

    /**
     * Imports a user-picked {@code .ttf}/{@code .otf} file immediately inside the SAF callback
     * (Android 15 transient URI-grant safe), validates its SFNT magic header, and verifies Android can parse it.
     */
    public static boolean importCustomFontFromUri(Context context, Uri uri, String displayName) {
        if (context == null || uri == null) {
            return false;
        }
        init(context);
        File dst = getCustomFontFile(context);
        if (dst == null) {
            return false;
        }
        File dir = dst.getParentFile();
        if (dir != null && !dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File tmp = new File(dir, "tmp_import.ttf");
        try (InputStream is = context.getContentResolver().openInputStream(uri);
             FileOutputStream fos = new FileOutputStream(tmp)) {
            if (is == null) {
                return false;
            }
            byte[] buf = new byte[16384];
            byte[] magic = new byte[4];
            int magicLen = 0;
            long total = 0L;
            int n;
            while ((n = is.read(buf)) != -1) {
                if (magicLen < 4) {
                    int take = Math.min(4 - magicLen, n);
                    System.arraycopy(buf, 0, magic, magicLen, take);
                    magicLen += take;
                }
                total += n;
                if (total > MAX_FONT_BYTES) {
                    throw new IllegalArgumentException("Font exceeds 16 MiB limit");
                }
                fos.write(buf, 0, n);
            }
            fos.flush();
            if (total < 256L || !isValidFontMagic(magic)) {
                throw new IllegalArgumentException("Not a valid TTF/OTF font file");
            }
        } catch (Throwable t) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            LocketPatchesLogger.warn("CustomFont", "Import failed: " + t.getMessage());
            return false;
        }

        // Verify Android Typeface loader parses it cleanly before replacing active font.
        try {
            Typeface test = Typeface.createFromFile(tmp);
            if (test == null) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return false;
            }
            if (dst.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dst.delete();
            }
            if (!tmp.renameTo(dst)) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return false;
            }
            cachedCustomBase = test;
            cachedCustomMtime = dst.lastModified();
            String cleanLabel = (displayName != null && !displayName.trim().isEmpty())
                    ? displayName.trim() : "custom_font.ttf";
            LocketPatchesSettings.setExtraString(context, PREF_CUSTOM_FONT_LABEL, cleanLabel);
            LocketPatchesSettings.setOptionString(context, LocketPatchOption.CUSTOM_FONT_PRESET, PRESET_CUSTOM_FILE);
            LocketPatchesSettings.setEnabled(context, LocketPatchFeature.CUSTOM_APP_FONT, true);
            invalidateCache();
            LocketPatchesLogger.info("CustomFont", "Imported custom font: " + cleanLabel + " (" + dst.length() + " B)");
            return true;
        } catch (Throwable t) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            LocketPatchesLogger.warn("CustomFont", "Typeface parse rejected font: " + t.getMessage());
            return false;
        }
    }

    /**
     * Validates, parses, and atomically restores raw custom font bytes (e.g. from an encrypted
     * {@code .zaxor} backup) without clobbering the restored font preset option.
     */
    public static boolean importCustomFontBytes(Context context, byte[] fontBytes) {
        if (context == null || fontBytes == null || fontBytes.length < 256 || fontBytes.length > MAX_FONT_BYTES) {
            return false;
        }
        if (!isValidFontMagic(fontBytes)) {
            LocketPatchesLogger.warn("CustomFont", "Rejected restored font with invalid SFNT magic");
            return false;
        }
        init(context);
        File dst = getCustomFontFile(context);
        if (dst == null) {
            return false;
        }
        File dir = dst.getParentFile();
        if (dir != null && !dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File tmp = new File(dir, "tmp_restore_" + System.nanoTime() + ".ttf");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(fontBytes);
            fos.flush();
        } catch (Throwable t) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            LocketPatchesLogger.warn("CustomFont", "Failed staging restored font: " + t.getMessage());
            return false;
        }
        try {
            Typeface test = Typeface.createFromFile(tmp);
            if (test == null) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return false;
            }
            if (dst.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dst.delete();
            }
            if (!tmp.renameTo(dst)) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return false;
            }
            cachedCustomBase = test;
            cachedCustomMtime = dst.lastModified();
            return true;
        } catch (Throwable t) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            LocketPatchesLogger.warn("CustomFont", "Typeface parse rejected restored font: " + t.getMessage());
            return false;
        }
    }

    private static Typeface loadCachedCustomTypeface() {
        File f = getCustomFontFile(null);
        if (f == null || !f.isFile() || f.length() < 256L) {
            return null;
        }
        long mt = f.lastModified();
        Typeface cached = cachedCustomBase;
        if (cached != null && mt == cachedCustomMtime) {
            return cached;
        }
        try {
            Typeface loaded = Typeface.createFromFile(f);
            cachedCustomBase = loaded;
            cachedCustomMtime = mt;
            return loaded;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
