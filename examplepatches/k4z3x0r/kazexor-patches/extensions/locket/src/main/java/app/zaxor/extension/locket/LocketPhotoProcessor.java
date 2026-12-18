/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPhotoProcessor.java
// Java / Android API 26+ / Live GPU Camera Filters, Retro Film Date Stamp & No-Crop Blur Fit / Polaroid processor

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import java.io.File;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

import java.util.Calendar;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.TimeZone;
import java.util.WeakHashMap;

/**
 * Native photo & live viewfinder processing engine powering three flagship Locket features:
 *
 * <ol>
 *   <li><b>Live Camera Filters</b>: 10 curated iOS / Dazz Cam color grades applied at 120 fps on
 *       the GPU via Android 12+ {@link RenderEffect} on {@code PreviewView}'s child
 *       {@link TextureView} (leaving {@code ViewOverlay} HUD icons crisp and untinted) and baked
 *       identically into captured snapshots &amp; gallery Moment bitmaps.</li>
 *   <li><b>Retro Film Date Stamp</b>: glowing amber-orange film-camera date imprint
 *       ({@code '26 12 06}) painted onto the bottom-right corner of Moment photos.</li>
 *   <li><b>No-Crop Blur Fit / Polaroid Frame</b>: replaces Locket's destructive 1:1 center-crop on
 *       non-square gallery imports with a full uncropped photo over a fast Gaussian-blurred
 *       background or archival Polaroid frame.</li>
 * </ol>
 */
@SuppressWarnings("unused")
public final class LocketPhotoProcessor {

    /** Shared monitor coordinating mutually exclusive camera capture modes (Burst, Dual-Cam, Half-Frame). */
    static final Object CAMERA_MODE_LOCK = new Object();

    public static final String FILTER_NONE = "none";
    public static final String FILTER_IOS_VIVID = "ios_vivid";
    public static final String FILTER_FUJI_CLASSIC = "fuji_classic";
    public static final String FILTER_GOLDEN_HOUR = "golden_hour";
    public static final String FILTER_COOL_TOKYO = "cool_tokyo";
    public static final String FILTER_BW_NOIR = "bw_noir";
    public static final String FILTER_PASTEL_DREAM = "pastel_dream";
    public static final String FILTER_KODAK_90S = "kodak_90s";
    public static final String FILTER_MOODY_NIGHT = "moody_night";
    public static final String FILTER_PEACH_GLOW = "peach_glow";
    public static final String FILTER_CPM35 = "cpm35";
    public static final String FILTER_D_CLASSIC = "d_classic";
    public static final String FILTER_GRD_R = "grd_r";
    public static final String FILTER_SOFT_PINK = "soft_pink";
    public static final String FILTER_CINE_TEAL = "cine_teal";
    public static final String FILTER_DISPOSABLE = "disposable";
    public static final String FILTER_CCD_2005 = "ccd_2005";
    public static final String FILTER_CANON_IXUS = "canon_ixus";
    public static final String FILTER_SONY_CYBERSHOT = "sony_cybershot";
    public static final String FILTER_OLYMPUS_U = "olympus_u";
    public static final String FILTER_RICOH_GR_POS = "ricoh_gr_pos";

    public static final String[] FILTER_ORDER = {
            FILTER_NONE,
            FILTER_IOS_VIVID,
            FILTER_FUJI_CLASSIC,
            FILTER_GOLDEN_HOUR,
            FILTER_COOL_TOKYO,
            FILTER_BW_NOIR,
            FILTER_PASTEL_DREAM,
            FILTER_KODAK_90S,
            FILTER_MOODY_NIGHT,
            FILTER_PEACH_GLOW,
            FILTER_CPM35,
            FILTER_D_CLASSIC,
            FILTER_GRD_R,
            FILTER_SOFT_PINK,
            FILTER_CINE_TEAL,
            FILTER_DISPOSABLE,
            FILTER_CCD_2005,
            FILTER_CANON_IXUS,
            FILTER_SONY_CYBERSHOT,
            FILTER_OLYMPUS_U,
            FILTER_RICOH_GR_POS,
    };

    public static final String STAMP_YY_MM_DD = "film_yy_mm_dd";
    public static final String STAMP_DD_MM_YY = "film_dd_mm_yy";
    public static final String STAMP_DATETIME = "film_datetime";
    public static final String STAMP_MINIMAL_WHITE = "minimal_white";

    public static final String FIT_BLUR = "blur_fit";
    public static final String FIT_POLAROID_WHITE = "polaroid_white";
    public static final String FIT_POLAROID_BLACK = "polaroid_black";
    public static final String FIT_POLAROID_DATE = "polaroid_date";
    public static final String FIT_CINEMA_MATTE = "cinema_matte";

    public static final String FILM_EFFECT_OFF = "off";
    public static final String FILM_EFFECT_VIGNETTE = "vignette";
    public static final String FILM_EFFECT_GRAIN = "grain";
    public static final String FILM_EFFECT_ANALOG = "analog";

    public static final String POS_BOTTOM_RIGHT = "bottom_right";
    public static final String POS_BOTTOM_LEFT = "bottom_left";
    public static final String POS_TOP_RIGHT = "top_right";
    public static final String POS_TOP_LEFT = "top_left";

    public static final String COLOR_AMBER = "amber";
    public static final String COLOR_GOLD = "gold";
    public static final String COLOR_WHITE = "white";
    public static final String COLOR_RED = "red";
    public static final String COLOR_CYAN = "cyan";

    private static final float[] IDENTITY_MATRIX = {
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
    };

    private static final int MAX_PROCESSED_PATHS = 32;
    private static final int MAX_NO_CROP_CANVAS_PX = 2048;
    private static final long CAMERA_SOURCE_TTL_MS = 15_000L;

    private static final Object PATH_LOCK = new Object();
    private static final Object DRAFT_GRADE_LOCK = new Object();
    private static final LinkedHashSet<String> PROCESSED_CAMERA_NAMES = new LinkedHashSet<>();

    private static final Object FILTER_SYNC_LOCK = new Object();
    private static final WeakHashMap<TextureView, String> APPLIED_FILTER_KEYS = new WeakHashMap<>();
    private static final WeakHashMap<View, String> PENDING_FILTER_SYNC_KEYS = new WeakHashMap<>();
    private static final WeakHashMap<Object, Boolean> LAST_PREVIEW_COMPAT_MODE = new WeakHashMap<>();
    private static final String PREVIEW_IMPL_MODE_CLASS = "com.margelo.nitro.camera.PreviewImplementationMode";

    private static final String[] STUDIO_EXPORT_PREFIXES = {
            "locket_photobooth_",
            "locket_dualcam_",
            "locket_halfframe_",
            "locket_edit_",
            "locket_story_",
            "locket_storycard_",
            "locket_status_",
    };

    private static volatile boolean lastManipulatorIsProcessedCamera;
    private static volatile boolean lastManipulatorIsStudioExport;
    private static volatile long lastManipulatorRecordedMs;

    private LocketPhotoProcessor() {
    }

    // =========================================================================
    // Pure-JVM helpers (unit-tested without Android runtime)
    // =========================================================================

    public static String normalizeFilterId(String raw) {
        if (raw == null) {
            return FILTER_NONE;
        }
        String trimmed = raw.trim().toLowerCase(Locale.US);
        for (String id : FILTER_ORDER) {
            if (id.equals(trimmed)) {
                return id;
            }
        }
        return FILTER_NONE;
    }

    public static String cycleNextFilterPreset(String current) {
        String norm = normalizeFilterId(current);
        for (int i = 0; i < FILTER_ORDER.length; i++) {
            if (FILTER_ORDER[i].equals(norm)) {
                return FILTER_ORDER[(i + 1) % FILTER_ORDER.length];
            }
        }
        return FILTER_IOS_VIVID;
    }

    public static String filterDisplayName(String presetId, boolean vietnamese) {
        String id = normalizeFilterId(presetId);
        if (FILTER_IOS_VIVID.equals(id)) return vietnamese ? "iOS Sống động" : "iOS Vivid";
        if (FILTER_FUJI_CLASSIC.equals(id)) return "Fuji Classic";
        if (FILTER_GOLDEN_HOUR.equals(id)) return vietnamese ? "Hoàng hôn ấm" : "Golden Hour";
        if (FILTER_COOL_TOKYO.equals(id)) return "Cool Tokyo";
        if (FILTER_BW_NOIR.equals(id)) return vietnamese ? "Đen trắng Noir" : "B&W Noir";
        if (FILTER_PASTEL_DREAM.equals(id)) return "Pastel Dream";
        if (FILTER_KODAK_90S.equals(id)) return "Kodak 90s";
        if (FILTER_MOODY_NIGHT.equals(id)) return "Moody Night";
        if (FILTER_PEACH_GLOW.equals(id)) return "Peach Glow";
        if (FILTER_CPM35.equals(id)) return "CPM35 Film";
        if (FILTER_D_CLASSIC.equals(id)) return "D Classic";
        if (FILTER_GRD_R.equals(id)) return "GRD R";
        if (FILTER_SOFT_PINK.equals(id)) return vietnamese ? "Hồng Pastel" : "Soft Pink";
        if (FILTER_CINE_TEAL.equals(id)) return "CineTeal";
        if (FILTER_DISPOSABLE.equals(id)) return "Disposable 98";
        if (FILTER_CCD_2005.equals(id)) return vietnamese ? "Máy ảnh CCD 2005" : "CCD 2005 Digicam";
        if (FILTER_CANON_IXUS.equals(id)) return "Canon IXUS Digital";
        if (FILTER_SONY_CYBERSHOT.equals(id)) return "Sony Cyber-shot";
        if (FILTER_OLYMPUS_U.equals(id)) return "Olympus µ-mini";
        if (FILTER_RICOH_GR_POS.equals(id)) return "Ricoh GR Positive";
        return vietnamese ? "Gốc (Tắt bộ lọc)" : "Original";
    }

    /**
     * Returns a 20-element 5x4 RGBA {@link ColorMatrix} array for [presetId], or {@code null} for
     * {@link #FILTER_NONE}. Matrices are calibrated to avoid clipped highlights and harsh banding.
     */
    public static float[] getFilterColorMatrix(String presetId) {
        String id = normalizeFilterId(presetId);
        if (FILTER_IOS_VIVID.equals(id)) {
            // Punchy iPhone Vivid photographic style: +22% vibrance, crisp contrast, subtle warmth.
            return new float[]{
                    1.18f, -0.07f, -0.04f, 0f, 4f,
                    -0.05f, 1.16f, -0.04f, 0f, 3f,
                    -0.04f, -0.06f, 1.17f, 0f, 1f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_FUJI_CLASSIC.equals(id)) {
            // Classic Chrome / Fuji C200: subtle teal shadows, soft lifted blacks, gentle organic greens.
            return new float[]{
                    0.98f, 0.05f, -0.02f, 0f, 6f,
                    0.01f, 1.04f, 0.03f, 0f, 8f,
                    -0.02f, 0.05f, 0.96f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_GOLDEN_HOUR.equals(id)) {
            // Warm sunset golden glow: boosted red/amber highlights, gentle shadow warmth.
            return new float[]{
                    1.14f, 0.06f, -0.02f, 0f, 10f,
                    0.02f, 1.03f, -0.01f, 0f, 4f,
                    -0.03f, -0.02f, 0.86f, 0f, -4f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_COOL_TOKYO.equals(id)) {
            // Cool cyan-blue cinematic Tokyo street tone: clean highlights, crisp contrast.
            return new float[]{
                    0.92f, 0.00f, 0.04f, 0f, -4f,
                    0.00f, 1.02f, 0.05f, 0f, 2f,
                    0.02f, 0.06f, 1.15f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_BW_NOIR.equals(id)) {
            // High-contrast Leica monochrome with deep blacks and luminous skin midtones.
            return new float[]{
                    0.36f, 0.68f, 0.14f, 0f, -18f,
                    0.36f, 0.68f, 0.14f, 0f, -18f,
                    0.36f, 0.68f, 0.14f, 0f, -18f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_PASTEL_DREAM.equals(id)) {
            // Airy Japanese pastel film: lifted shadows, creamy highlights, soft saturation.
            return new float[]{
                    0.96f, 0.08f, 0.04f, 0f, 18f,
                    0.04f, 0.96f, 0.06f, 0f, 16f,
                    0.06f, 0.06f, 0.98f, 0f, 22f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_KODAK_90S.equals(id)) {
            // Dazz Cam / Kodak Gold 200 90s disposable vibe: nostalgic amber-green fade + matte lift.
            return new float[]{
                    1.08f, 0.10f, -0.05f, 0f, 12f,
                    0.02f, 1.02f, 0.02f, 0f, 10f,
                    -0.04f, 0.04f, 0.84f, 0f, 14f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_MOODY_NIGHT.equals(id)) {
            // Deep moody contrast with cool slate shadows & muted highlights.
            return new float[]{
                    1.02f, -0.04f, -0.02f, 0f, -14f,
                    -0.02f, 1.00f, 0.02f, 0f, -12f,
                    0.00f, 0.04f, 1.08f, 0f, -4f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_PEACH_GLOW.equals(id)) {
            // Flattering Korean selfie peach/pink skin glow.
            return new float[]{
                    1.09f, 0.05f, 0.02f, 0f, 10f,
                    0.02f, 1.01f, 0.02f, 0f, 5f,
                    0.03f, 0.02f, 0.96f, 0f, 8f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_CPM35.equals(id)) {
            // Dazz Cam CPM35 signature: warm nostalgic golden highlights + muted teal shadows + gentle fade.
            return new float[]{
                    1.11f, 0.07f, -0.04f, 0f, 9f,
                    0.02f, 1.03f, 0.01f, 0f, 7f,
                    -0.03f, 0.05f, 0.90f, 0f, 11f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_D_CLASSIC.equals(id)) {
            // D Classic digital retro: rich contrast, punchy warm reds & crisp skin tones.
            return new float[]{
                    1.15f, 0.04f, -0.05f, 0f, -4f,
                    0.00f, 1.09f, -0.02f, 0f, -3f,
                    -0.04f, 0.01f, 0.97f, 0f, -2f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_GRD_R.equals(id)) {
            // Ricoh GR Positive Film: deep contrasty blacks, crisp micro-contrast & neutral-cool highlights.
            return new float[]{
                    1.16f, -0.06f, -0.04f, 0f, -15f,
                    -0.05f, 1.15f, -0.03f, 0f, -14f,
                    -0.04f, -0.04f, 1.18f, 0f, -11f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_SOFT_PINK.equals(id)) {
            // Soft rosy Korean/iOS filter: creamy bright whites, delicate sakura pink tint.
            return new float[]{
                    1.07f, 0.06f, 0.04f, 0f, 14f,
                    0.02f, 0.96f, 0.04f, 0f, 9f,
                    0.05f, 0.03f, 1.02f, 0f, 15f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_CINE_TEAL.equals(id)) {
            // Cinema Teal & Orange: warm skin midtones contrasting deep cyan-teal shadows.
            return new float[]{
                    1.12f, 0.06f, -0.10f, 0f, -2f,
                    -0.02f, 1.04f, 0.04f, 0f, 0f,
                    -0.06f, 0.08f, 1.14f, 0f, 6f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_DISPOSABLE.equals(id)) {
            // 1998 disposable flash film: characteristic green-cyan shadow cast + warm faded whites.
            return new float[]{
                    0.96f, 0.07f, -0.02f, 0f, 10f,
                    0.03f, 1.09f, 0.03f, 0f, 14f,
                    -0.02f, 0.06f, 0.92f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_CCD_2005.equals(id)) {
            // Classic 2005 compact CCD sensor (#148): cool crisp blue-cyan shadows + punchy flash pop.
            return new float[]{
                    1.05f, -0.02f, 0.03f, 0f, 4f,
                    0.00f, 1.07f, 0.04f, 0f, 6f,
                    -0.02f, 0.05f, 1.16f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_CANON_IXUS.equals(id)) {
            // Canon IXUS / IXY Digital (#148): creamy warm skin tones, gentle highlight roll-off.
            return new float[]{
                    1.12f, 0.04f, -0.03f, 0f, 8f,
                    0.02f, 1.05f, -0.01f, 0f, 5f,
                    -0.02f, 0.01f, 0.97f, 0f, 3f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_SONY_CYBERSHOT.equals(id)) {
            // Sony Cyber-shot W-series (#148): crisp micro-contrast + cool emerald/cobalt digicam cast.
            return new float[]{
                    1.02f, -0.04f, 0.02f, 0f, 2f,
                    0.01f, 1.11f, 0.04f, 0f, 4f,
                    -0.03f, 0.04f, 1.15f, 0f, 8f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_OLYMPUS_U.equals(id)) {
            // Olympus Mju-mini Digital (#148): nostalgic warm cream highlights + soft olive shadows.
            return new float[]{
                    1.08f, 0.05f, -0.04f, 0f, 10f,
                    0.03f, 1.06f, -0.02f, 0f, 8f,
                    -0.03f, 0.02f, 0.90f, 0f, 4f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        if (FILTER_RICOH_GR_POS.equals(id)) {
            // Ricoh GR Positive Film (#148): rich deep street contrast, vivid reds/blues, tight blacks.
            return new float[]{
                    1.20f, -0.06f, -0.04f, 0f, -8f,
                    -0.04f, 1.14f, -0.02f, 0f, -6f,
                    -0.03f, -0.02f, 1.18f, 0f, -4f,
                    0f, 0f, 0f, 1f, 0f,
            };
        }
        return null;
    }

    /**
     * Linearly interpolates a 20-element 5x4 ColorMatrix from Identity ({@code 0%}) to full
     * {@code fullMatrix} ({@code 100%}) so users can dial live filter intensity cleanly.
     */
    public static float[] blendColorMatrix(float[] fullMatrix, int intensityPct) {
        if (fullMatrix == null || fullMatrix.length != 20) {
            return fullMatrix;
        }
        int clamped = clamp(intensityPct, 0, 100);
        if (clamped <= 0) {
            return null;
        }
        if (clamped >= 100) {
            return fullMatrix;
        }
        float alpha = clamped / 100.0f;
        float[] out = new float[20];
        for (int i = 0; i < 20; i++) {
            out[i] = IDENTITY_MATRIX[i] + alpha * (fullMatrix[i] - IDENTITY_MATRIX[i]);
        }
        return out;
    }

    /**
     * Converts a 20-element row-major Android {@link ColorMatrix} (with [0..255] offsets) into a
     * 16-element OpenGL column-major 4x4 {@code uRgbMatrix} (with [0..1] offsets) matching
     * Media3's {@code gl_FragColor = uRgbMatrix * vec4(inputColor.rgb, 1.0)} shader contract.
     */
    public static float[] toOpenGlRgbMatrix4x4(float[] m) {
        if (m == null || m.length != 20) {
            return new float[]{
                    1f, 0f, 0f, 0f,
                    0f, 1f, 0f, 0f,
                    0f, 0f, 1f, 0f,
                    0f, 0f, 0f, 1f,
            };
        }
        return new float[]{
                // Col 0 (R input -> R, G, B, 0)
                m[0], m[5], m[10], 0f,
                // Col 1 (G input -> R, G, B, 0)
                m[1], m[6], m[11], 0f,
                // Col 2 (B input -> R, G, B, 0)
                m[2], m[7], m[12], 0f,
                // Col 3 (Constant translation normalized to [0..1], 1)
                m[4] / 255f, m[9] / 255f, m[14] / 255f, 1f,
        };
    }

    /** Subtle translucent tint overlay used only on API 26-30 where GPU RenderEffect is unavailable. */
    public static int getPreviewFallbackTintColor(String presetId) {
        String id = normalizeFilterId(presetId);
        if (FILTER_IOS_VIVID.equals(id)) return 0x14FFAA44;
        if (FILTER_FUJI_CLASSIC.equals(id)) return 0x1826A69A;
        if (FILTER_GOLDEN_HOUR.equals(id)) return 0x24FF9800;
        if (FILTER_COOL_TOKYO.equals(id)) return 0x2229B6F6;
        if (FILTER_BW_NOIR.equals(id)) return 0x2E1A1A1A;
        if (FILTER_PASTEL_DREAM.equals(id)) return 0x1FF8BBD0;
        if (FILTER_KODAK_90S.equals(id)) return 0x22D4A017;
        if (FILTER_MOODY_NIGHT.equals(id)) return 0x26102030;
        if (FILTER_PEACH_GLOW.equals(id)) return 0x1EFFAB91;
        if (FILTER_CPM35.equals(id)) return 0x20E6A84C;
        if (FILTER_D_CLASSIC.equals(id)) return 0x18D87A4A;
        if (FILTER_GRD_R.equals(id)) return 0x221E242B;
        if (FILTER_SOFT_PINK.equals(id)) return 0x20F48FB1;
        if (FILTER_CINE_TEAL.equals(id)) return 0x2200838F;
        if (FILTER_DISPOSABLE.equals(id)) return 0x2066BB6A;
        if (FILTER_CCD_2005.equals(id)) return 0x1E38BDF8;
        if (FILTER_CANON_IXUS.equals(id)) return 0x1AFDA4AF;
        if (FILTER_SONY_CYBERSHOT.equals(id)) return 0x1E2DD4BF;
        if (FILTER_OLYMPUS_U.equals(id)) return 0x20FDE68A;
        if (FILTER_RICOH_GR_POS.equals(id)) return 0x221E293B;
        return 0;
    }

    /** Formats the retro film camera date string deterministically for unit tests and drawing. */
    public static String formatRetroDate(long epochMillis, String style, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz != null ? tz : TimeZone.getDefault(), Locale.US);
        cal.setTimeInMillis(epochMillis);
        int yearFull = cal.get(Calendar.YEAR);
        int year2 = yearFull % 100;
        int month = cal.get(Calendar.MONTH) + 1;
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        if (STAMP_DD_MM_YY.equals(style)) {
            return String.format(Locale.US, "%02d.%02d.%02d", day, month, year2);
        }
        if (STAMP_DATETIME.equals(style)) {
            return String.format(Locale.US, "'%02d %02d %02d  %02d:%02d", year2, month, day, hour, minute);
        }
        if (STAMP_MINIMAL_WHITE.equals(style)) {
            return String.format(Locale.US, "%04d.%02d.%02d", yearFull, month, day);
        }
        // Default classic 90s quartz date-back format: '26 12 06
        return String.format(Locale.US, "'%02d %02d %02d", year2, month, day);
    }

    /**
     * Returns {@code true} when a non-square image is about to be center-cropped into a 1:1 square
     * (Locket's gallery Moment import path). Already-square images and non-square crops pass
     * through untouched.
     */
    public static boolean shouldApplyNoCropSquareFit(int srcW, int srcH, double cropW, double cropH) {
        if (srcW <= 0 || srcH <= 0 || cropW <= 0.0 || cropH <= 0.0) {
            return false;
        }
        int minDim = Math.min(srcW, srcH);
        int aspectDiff = Math.abs(srcW - srcH);
        if (aspectDiff <= Math.max(4, Math.round(minDim * 0.04f))) {
            return false;
        }
        double cropMin = Math.min(cropW, cropH);
        boolean isSquareCrop = Math.abs(cropW - cropH) <= Math.max(4.0, cropMin * 0.03);
        if (!isSquareCrop) {
            return false;
        }
        return cropW < (srcW - 4.0) || cropH < (srcH - 4.0);
    }

    /**
     * Computes foreground destination rect {@code [left, top, right, bottom]} for placing a
     * {@code srcW x srcH} image uncropped inside a {@code canvasSize x canvasSize} square.
     */
    public static float[] computeNoCropForegroundRect(int srcW, int srcH, int canvasSize, String style) {
        if (srcW <= 0 || srcH <= 0 || canvasSize <= 0) {
            return new float[]{0f, 0f, 0f, 0f};
        }
        boolean polaroid = FIT_POLAROID_WHITE.equals(style)
                || FIT_POLAROID_BLACK.equals(style)
                || FIT_POLAROID_DATE.equals(style);
        boolean cinema = FIT_CINEMA_MATTE.equals(style);
        float padSide = polaroid ? canvasSize * 0.055f : (cinema ? canvasSize * 0.032f : 0f);
        float padTop = polaroid ? canvasSize * 0.055f : (cinema ? canvasSize * 0.032f : 0f);
        float padBottom = polaroid ? canvasSize * 0.135f : (cinema ? canvasSize * 0.032f : 0f);

        float availW = Math.max(1f, canvasSize - padSide * 2f);
        float availH = Math.max(1f, canvasSize - padTop - padBottom);
        float scale = Math.min(availW / (float) srcW, availH / (float) srcH);
        float drawW = srcW * scale;
        float drawH = srcH * scale;
        float left = padSide + (availW - drawW) * 0.5f;
        float top = padTop + (availH - drawH) * 0.5f;
        return new float[]{left, top, left + drawW, top + drawH};
    }

    static String extractFileNameKey(String pathOrUri) {
        if (pathOrUri == null || pathOrUri.isEmpty()) {
            return "";
        }
        String s = pathOrUri;
        int q = s.indexOf('?');
        if (q >= 0) {
            s = s.substring(0, q);
        }
        int slash = s.lastIndexOf('/');
        return slash >= 0 && slash + 1 < s.length() ? s.substring(slash + 1) : s;
    }

    // =========================================================================
    // Live Viewfinder GPU Preview Integration
    // =========================================================================

    /**
     * Returns {@code true} only when a non-original live filter, non-neutral color tone, or live
     * 3D LUT preview is actively selected on the viewfinder. When no live effect is active, Locket
     * stays in native zero-copy {@code PERFORMANCE} ({@code SurfaceView}) mode (Issue #32 fix).
     */
    public static boolean hasActiveLivePreviewEffect() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        String preset = getActiveFilterPreset(true);
        int intensity = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_FILTER_INTENSITY_PCT);
        return !FILTER_NONE.equals(buildLiveFilterKey(preset, intensity));
    }

    /**
     * Called by {@code LiveCameraFiltersPatch} DEX hook on Nitro Camera {@code HybridPreviewView}
     * to request {@code COMPATIBLE} ({@link TextureView}) mode ONLY while an active live GPU
     * filter/tone/LUT effect is enabled — preserving native zero-copy {@code SurfaceView}
     * ({@code PERFORMANCE}) when no filter is active to eliminate Android 15–17 black-camera and
     * multi-lens zoom preview stalls.
     */
    public static boolean shouldUseCompatiblePreviewMode() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.LIVE_CAMERA_FILTERS)
                && hasActiveLivePreviewEffect();
    }

    /**
     * Dynamically transitions the active VisionCamera 5 {@code HybridPreviewView} between
     * {@code COMPATIBLE} ({@link TextureView}) and {@code PERFORMANCE} ({@code SurfaceView})
     * whenever the user enables or clears a live filter/tone/LUT.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void syncPreviewImplementationMode() {
        final Object previewView = LocketCameraProController.getActivePreviewView();
        if (previewView == null) {
            return;
        }
        final boolean wantCompat = shouldUseCompatiblePreviewMode();
        synchronized (FILTER_SYNC_LOCK) {
            Boolean prev = LAST_PREVIEW_COMPAT_MODE.get(previewView);
            if (prev != null && prev.booleanValue() == wantCompat) {
                return;
            }
        }
        Runnable applyMode = () -> {
            try {
                ClassLoader cl = previewView.getClass().getClassLoader();
                Class<?> modeEnum = AuroraReflectCache.findClass(cl, PREVIEW_IMPL_MODE_CLASS);
                if (modeEnum == null) {
                    return;
                }
                Object modeValue = Enum.valueOf((Class<Enum>) modeEnum, wantCompat ? "COMPATIBLE" : "PERFORMANCE");
                java.lang.reflect.Method setter = AuroraReflectCache.findPublicMethod(
                        previewView.getClass(), "setImplementationMode", modeEnum);
                if (setter == null) {
                    return;
                }
                setter.invoke(previewView, modeValue);
                synchronized (FILTER_SYNC_LOCK) {
                    LAST_PREVIEW_COMPAT_MODE.put(previewView, wantCompat);
                }
                java.lang.reflect.Method getViewMethod = AuroraReflectCache.findPublicMethod(
                        previewView.getClass(), "getView");
                Object rawView = getViewMethod != null ? getViewMethod.invoke(previewView) : null;
                if (rawView instanceof View) {
                    View v = (View) rawView;
                    v.post(() -> applyLivePreviewFilter(v));
                }
            } catch (Throwable t) {
                LocketPatchesLogger.debug("PhotoFilter", "syncPreviewImplementationMode skipped: " + t.getMessage());
            }
        };
        try {
            android.os.Looper main = android.os.Looper.getMainLooper();
            if (main != null && android.os.Looper.myLooper() != main) {
                new android.os.Handler(main).post(applyMode);
            } else {
                applyMode.run();
            }
        } catch (Throwable ignored) {
            applyMode.run();
        }
    }

    /**
     * Returns the currently active filter preset ID for camera captures / live viewfinder,
     * honoring separate Front-Camera override when {@link LocketPatchFeature#CAMERA_EXPOSURE_FOCUS}
     * is active and the selfie lens is open.
     */
    public static String getActiveFilterPreset() {
        return getActiveFilterPreset(true);
    }

    /**
     * Returns the active filter preset ID. When {@code isCameraCapture} is {@code false} (gallery
     * imports, videos, Photobooth studio), the selfie-only {@link LocketPatchOption#FRONT_CAMERA_FILTER_PRESET}
     * override is never leaked onto rear/gallery media.
     */
    public static String getActiveFilterPreset(boolean isCameraCapture) {
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.LIVE_CAMERA_FILTERS)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.LIVE_CAMERA_FILTERS)) {
            return FILTER_NONE;
        }
        if (isCameraCapture
                && LocketCameraProController.isProCameraActive()
                && LocketCameraProController.isFrontCameraActive()) {
            String frontOverride = LocketPatchesSettings.getOptionString(LocketPatchOption.FRONT_CAMERA_FILTER_PRESET);
            if (frontOverride != null && !"same".equalsIgnoreCase(frontOverride.trim())) {
                return normalizeFilterId(frontOverride);
            }
        }
        return normalizeFilterId(LocketPatchesSettings.getOptionString(LocketPatchOption.CAMERA_FILTER_PRESET));
    }

    static boolean isStudioExportFileName(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        String lower = key.toLowerCase(Locale.US);
        for (String prefix : STUDIO_EXPORT_PREFIXES) {
            if (lower.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    static boolean isUnmirrorSelfieActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.UNMIRROR_SELFIE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.UNMIRROR_SELFIE);
    }

    static Bitmap flipHorizontal(Bitmap src) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        Bitmap readable = ensureSoftwareReadable(src);
        try {
            Matrix m = new Matrix();
            m.setScale(-1f, 1f);
            Bitmap flipped = Bitmap.createBitmap(readable, 0, 0, readable.getWidth(), readable.getHeight(), m, false);
            return flipped != null ? flipped : src;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("PhotoProcessor", "flipHorizontal fallback: " + t.getMessage());
            return src;
        } finally {
            if (readable != src && readable != null && !readable.isRecycled()) {
                readable.recycle();
            }
        }
    }

    /**
     * Builds a canonical cache key for the live viewfinder filter state (`"none"` or
     * `"<preset>@<intensity>"`) so redundant GPU {@link RenderEffect} assignments are skipped.
     */
    static String buildLiveFilterKey(String presetId, int intensityPct) {
        String norm = normalizeFilterId(presetId);
        int clamped = clamp(intensityPct, 0, 100);
        String base = (FILTER_NONE.equals(norm) || clamped <= 0) ? FILTER_NONE : (norm + "@" + clamped);
        StringBuilder sb = new StringBuilder(base);
        if (LocketColorToneEngine.hasNonNeutralTone()) {
            sb.append("|t=").append(LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_TEMP_SHIFT))
              .append(',').append(LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_CONTRAST_SHIFT))
              .append(',').append(LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_SATURATION_SHIFT))
              .append(',').append(LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_FADE_PCT));
        }
        if (LocketColorToneEngine.shouldPreviewLutOnViewfinder()) {
            sb.append("|l=").append(LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET))
              .append('@').append(LocketPatchesSettings.getOptionInt(LocketPatchOption.LUT_3D_INTENSITY_PCT));
        }
        return sb.toString();
    }

    /**
     * Fast non-mutating check called from {@link LocketGridDrawable#draw(Canvas)} to detect a newly
     * added CameraX {@link TextureView} child (or a filter/pause state change) without touching
     * {@code ViewGroup.setOnHierarchyChangeListener}. Posts {@link #applyLivePreviewFilter(View)}
     * at most once per {@code (previewView, desiredKey)} transition.
     */
    public static void syncLivePreviewFilterAsync(final View previewView) {
        if (previewView == null) {
            return;
        }
        String preset = getActiveFilterPreset();
        int intensity = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_FILTER_INTENSITY_PCT);
        final String desiredKey = buildLiveFilterKey(preset, intensity);
        if (!hasUnsyncedTextureView(previewView, desiredKey)) {
            return;
        }
        synchronized (FILTER_SYNC_LOCK) {
            if (desiredKey.equals(PENDING_FILTER_SYNC_KEYS.get(previewView))) {
                return;
            }
            PENDING_FILTER_SYNC_KEYS.put(previewView, desiredKey);
        }
        previewView.post(() -> applyLivePreviewFilter(previewView));
    }

    private static boolean hasUnsyncedTextureView(View view, String desiredKey) {
        if (view == null) {
            return false;
        }
        if (view instanceof TextureView) {
            String applied;
            synchronized (FILTER_SYNC_LOCK) {
                applied = APPLIED_FILTER_KEYS.get((TextureView) view);
            }
            if (applied == null) {
                // Fresh TextureView starts with layerPaint == null; only sync if a filter is active.
                return !FILTER_NONE.equals(desiredKey);
            }
            return !desiredKey.equals(applied);
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasUnsyncedTextureView(vg.getChildAt(i), desiredKey)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Applies (or clears) the live GPU {@link ColorMatrixColorFilter} onto {@code previewView}'s
     * child {@link TextureView} via {@link TextureView#setLayerPaint(Paint)}.
     *
     * <p>Using {@code setLayerPaint} composites the color matrix directly in HWUI's
     * {@code TextureLayer} pass rather than forcing an intermediate offscreen {@code RenderEffect}
     * FBO copy, avoiding the Qualcomm Adreno / Android 15 Vulkan bug where
     * {@code TextureView.setRenderEffect()} blanks external YUV camera textures to black.
     * Never mutates {@code previewView} itself so {@link LocketGridDrawable} HUD overlays stay
     * crisp and untinted.
     */
    public static void applyLivePreviewFilter(View previewView) {
        if (previewView == null) {
            return;
        }
        String preset = getActiveFilterPreset();
        int intensity = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_FILTER_INTENSITY_PCT);
        String desiredKey = buildLiveFilterKey(preset, intensity);
        synchronized (FILTER_SYNC_LOCK) {
            PENDING_FILTER_SYNC_KEYS.remove(previewView);
        }
        float[] rawMatrix = FILTER_NONE.equals(preset) ? null : getFilterColorMatrix(preset);
        float[] blended = rawMatrix != null ? blendColorMatrix(rawMatrix, intensity) : null;
        float[] matrix = LocketColorToneEngine.composePreviewOrExportMatrix(blended, true);
        Paint layerPaint = null;
        if (matrix != null) {
            layerPaint = new Paint();
            layerPaint.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(matrix)));
        }
        applyLayerPaintToTextureViews(previewView, layerPaint, desiredKey);
    }

    private static void applyLayerPaintToTextureViews(View view, Paint layerPaint, String desiredKey) {
        if (view == null) {
            return;
        }
        if (view instanceof TextureView) {
            TextureView tv = (TextureView) view;
            synchronized (FILTER_SYNC_LOCK) {
                String applied = APPLIED_FILTER_KEYS.get(tv);
                if (desiredKey.equals(applied) || (applied == null && layerPaint == null)) {
                    APPLIED_FILTER_KEYS.put(tv, desiredKey);
                    return;
                }
            }
            try {
                tv.setLayerPaint(layerPaint);
                tv.invalidate();
                synchronized (FILTER_SYNC_LOCK) {
                    APPLIED_FILTER_KEYS.put(tv, desiredKey);
                }
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("PhotoFilter", "setLayerPaint failed: " + ex.getMessage());
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyLayerPaintToTextureViews(vg.getChildAt(i), layerPaint, desiredKey);
            }
        }
    }

    // =========================================================================
    // Native Photo Capture & Gallery Processing Hooks
    // =========================================================================

    /**
     * Hooked from Nitro Image's {@code saveToFile} ({@code LUf/g.a(Bitmap, String, ImageFormat, int)}).
     * Executes a strict 3-stage pipeline:
     * <ol>
     *   <li><b>Stage 1 (Per-shot Grading)</b>: ColorMatrix, 3D LUT, Pro-Mist, Cinema FX (Halation/Leak/Prism),
     *       and Analog Film Grain/Vignette — always BEFORE archival frames so borders stay crisp.</li>
     *   <li><b>Stage 2 (Multi-Shot Composition)</b>: Dual-Cam PiP, 35mm Half-Frame, or Live Burst Photobooth.
     *       Intermediate shots (1..N-1) skip Stage 3 finishing and Drafts archiving cleanly.</li>
     *   <li><b>Stage 3 (Final Finishing)</b>: Retro Date Stamp, EXIF Signature, Archival Camera Frame,
     *       Dynamic Badges (inset cleanly below Leica/35mm headers), and Drafts Vault archival.</li>
     * </ol>
     * When {@link LocketPatchFeature#UNMIRROR_SELFIE} is active on the front lens, right-side-up
     * compensation pre-flips before Stage 2/3, archives the unmirrored final bitmap, and flips the
     * returned bitmap once so JS {@code scaleX: -1} preview and {@code ImageManipulator.flip} upload
     * both land 100% unmirrored with readable text, badges, and frames.
     */
    private static volatile String lastGradedDraftKey;
    private static volatile long lastPreviewGradedMs;
    private static volatile long lastCaptureCompressGradedMs;
    public static final long MAX_SAFE_DRAFT_BYTES = 900 * 1024L;

    /**
    /**
     * Pure safe max-dimension cap for Native 2.4.1 draft JPEG re-encoding (LOCKET-NEW-03):
     * keeps graded drafts crisp while staying well below Locket's upload payload ceiling
     * and tightening resolution on metered cellular when Wi-Fi-Only HD Upload Guard is active.
     */
    public static int resolveSafeDraftMaxDimensionPx(boolean meteredCellularGuardActive) {
        return meteredCellularGuardActive ? 1440 : 1920;
    }

    /** Pure safe JPEG quality for Native 2.4.1 draft grading (LOCKET-NEW-03). */
    public static int resolveSafeDraftJpegQuality(boolean meteredCellularGuardActive) {
        return meteredCellularGuardActive ? 86 : 90;
    }

    /**
     * Atomically replaces {@code target} by writing to a sibling temp file, flushing/syncing
     * its file descriptor, and performing a POSIX rename so concurrent upload readers never
     * observe a 0-byte or partially written JPEG (LOCKET-NEW-03).
     */
    public static boolean writeFileAtomically(File target, byte[] payload) {
        if (target == null || payload == null || payload.length == 0) {
            return false;
        }
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            return false;
        }
        File tmp = new File(parent, "." + target.getName() + ".zaxor.tmp");
        try {
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tmp, false)) {
                fos.write(payload);
                fos.flush();
                try {
                    fos.getFD().sync();
                } catch (Throwable ignored) {
                }
            }
            if (tmp.renameTo(target)) {
                return true;
            }
            // Fallback on filesystems where renameTo fails over an existing target (e.g., Windows JVM tests).
            if (target.exists() && target.delete() && tmp.renameTo(target)) {
                return true;
            }
            return false;
        } catch (Throwable t) {
            return false;
        } finally {
            if (tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
    }

    /**
     * Structural Native 2.4.1+ draft photo hook invoked immediately after Locket writes
     * {@code files/drafts/<uuid>/image.jpg} and BEFORE the Review screen displays it.
     * Grades the newly captured JPEG atomically with safe payload caps so concurrent upload
     * readers never observe a truncated file or oversized >1.5 MB JPEG (LOCKET-NEW-03).
     */
    /**
     * Pre-flight upload payload guard invoked before Firebase/Locket storage upload (including retries).
     * If a still image exceeds {@link #MAX_SAFE_DRAFT_BYTES} (e.g. 2160px/3072px JPEG), downscales
     * and atomically re-encodes it within safe upload bounds so retries succeed reliably (Issue #49).
     */
    public static boolean ensureSafeUploadPayloadFile(Context ctx, String localPath) {
        if (localPath == null || localPath.trim().isEmpty()) {
            return false;
        }
        try {
            String cleanPath = localPath.startsWith("file://") ? localPath.substring(7) : localPath;
            File file = new File(cleanPath);
            if (!file.isFile() || file.length() <= MAX_SAFE_DRAFT_BYTES) {
                return false;
            }
            boolean meteredGuard = ctx != null && LocketWave14ApexEngine.isOnMeteredCellularForHdGuard(ctx);
            int maxDim = resolveSafeDraftMaxDimensionPx(meteredGuard);
            int quality = Math.min(88, resolveSafeDraftJpegQuality(meteredGuard));
            Bitmap decoded = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (decoded == null || decoded.isRecycled()) {
                return false;
            }
            Bitmap scaled = null;
            try {
                Bitmap target = decoded;
                int w = decoded.getWidth();
                int h = decoded.getHeight();
                int maxSide = Math.max(w, h);
                if (maxSide > maxDim && maxSide > 0) {
                    float ratio = maxDim / (float) maxSide;
                    int tw = Math.max(1, Math.round(w * ratio));
                    int th = Math.max(1, Math.round(h * ratio));
                    scaled = Bitmap.createScaledBitmap(decoded, tw, th, true);
                    if (scaled != null && !scaled.isRecycled()) {
                        target = scaled;
                    }
                }
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream(196 * 1024);
                if (target.compress(Bitmap.CompressFormat.JPEG, quality, baos)) {
                    byte[] bytes = baos.toByteArray();
                    if (bytes.length > 0 && bytes.length < file.length() && writeFileAtomically(file, bytes)) {
                        LocketPatchesLogger.info("PhotoProcessor",
                                "Pre-flight capped oversized upload " + target.getWidth() + "x" + target.getHeight()
                                        + " (" + (bytes.length / 1024L) + " KB)");
                        return true;
                    }
                }
            } finally {
                if (scaled != null && scaled != decoded && !scaled.isRecycled()) {
                    scaled.recycle();
                }
                if (!decoded.isRecycled()) {
                    decoded.recycle();
                }
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("PhotoProcessor", "Pre-flight upload cap skipped: " + t.getMessage());
        }
        return false;
    }

    public static boolean shouldSkipDraftRegrade(
            int width,
            int height,
            long fileBytes,
            int maxDim,
            boolean recentlyCompressed
    ) {
        return recentlyCompressed
                && width > 0
                && height > 0
                && Math.max(width, height) <= maxDim
                && fileBytes > 0L
                && fileBytes <= MAX_SAFE_DRAFT_BYTES;
    }

    public static void gradeLatestNative241DraftImage() {
        if (LocketPatchesSettings.isPaused()
                || Boolean.TRUE.equals(NATIVE241_COMPRESS_IN_FLIGHT.get())) {
            return;
        }
        Context ctx = LocketPatchesSettings.getAppContext();
        if (ctx == null) {
            return;
        }
        synchronized (DRAFT_GRADE_LOCK) {
            try {
                File draftsDir = new File(ctx.getFilesDir(), "drafts");
                if (!draftsDir.isDirectory()) {
                    return;
                }
                File[] subdirs = draftsDir.listFiles();
                if (subdirs == null || subdirs.length == 0) {
                    return;
                }
                File newestImg = null;
                long newestMod = 0L;
                long cutoff = System.currentTimeMillis() - 15_000L;
                for (File sub : subdirs) {
                    if (sub == null || !sub.isDirectory()) {
                        continue;
                    }
                    File img = new File(sub, "image.jpg");
                    if (img.isFile() && img.length() > 1024L) {
                        long lm = img.lastModified();
                        if (lm >= cutoff && lm > newestMod) {
                            newestMod = lm;
                            newestImg = img;
                        }
                    }
                }
                if (newestImg == null) {
                    return;
                }
                String key = newestImg.getAbsolutePath() + ":" + newestMod + ":" + newestImg.length();
                if (key.equals(lastGradedDraftKey)) {
                    return;
                }
                boolean meteredGuard = LocketWave14ApexEngine.isOnMeteredCellularForHdGuard(ctx);
                int maxDim = resolveSafeDraftMaxDimensionPx(meteredGuard);
                int quality = resolveSafeDraftJpegQuality(meteredGuard);
                BitmapFactory.Options boundsOpts = new BitmapFactory.Options();
                boundsOpts.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(newestImg.getAbsolutePath(), boundsOpts);
                boolean recentlyCompressed = (System.currentTimeMillis() - lastCaptureCompressGradedMs) < 5_000L;
                // Issue #274: Staged Gallery / Text Status photos are already graded & sized by
                // prepareGalleryUploadBitmap(); never re-grade/atomically overwrite image.jpg while
                // Locket 2.5.1's upload worker is reading it (also avoids accidental HalfFrame buffering).
                if ((System.currentTimeMillis() - lastStagedGalleryDeliveredMs) < 120_000L) {
                    lastGradedDraftKey = key;
                    LocketPatchesLogger.debug("PhotoProcessor",
                            "Skipped draft re-grade for recently staged gallery photo (preserving upload integrity)");
                    return;
                }
                if (shouldSkipDraftRegrade(boundsOpts.outWidth, boundsOpts.outHeight, newestImg.length(), maxDim, recentlyCompressed)) {
                    lastGradedDraftKey = key;
                    return;
                }
                Bitmap decoded = BitmapFactory.decodeFile(newestImg.getAbsolutePath());
                if (decoded == null || decoded.isRecycled()) {
                    return;
                }
                Bitmap graded = null;
                Bitmap scaled = null;
                try {
                    graded = processCameraSnapshot(decoded, newestImg.getAbsolutePath());
                    Bitmap target = (graded != null && !graded.isRecycled()) ? graded : decoded;
                    int gw = target.getWidth();
                    int gh = target.getHeight();
                    int maxSide = Math.max(gw, gh);
                    Bitmap toEncode = target;
                    if (maxSide > maxDim && maxSide > 0) {
                        float ratio = maxDim / (float) maxSide;
                        int tw = Math.max(1, Math.round(gw * ratio));
                        int th = Math.max(1, Math.round(gh * ratio));
                        scaled = Bitmap.createScaledBitmap(target, tw, th, true);
                        if (scaled != null && !scaled.isRecycled()) {
                            toEncode = scaled;
                        }
                    }
                    if (toEncode != decoded || newestImg.length() > MAX_SAFE_DRAFT_BYTES || maxSide > maxDim) {
                        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream(196 * 1024);
                        if (toEncode.compress(Bitmap.CompressFormat.JPEG, quality, baos)) {
                            byte[] jpegBytes = baos.toByteArray();
                            if (writeFileAtomically(newestImg, jpegBytes)) {
                                lastGradedDraftKey = newestImg.getAbsolutePath() + ":" + newestImg.lastModified() + ":" + jpegBytes.length;
                                lastCaptureCompressGradedMs = System.currentTimeMillis();
                                LocketPatchesLogger.info("PhotoProcessor",
                                        "Native atomically graded draft image.jpg " + toEncode.getWidth() + "x"
                                                + toEncode.getHeight() + " (" + (jpegBytes.length / 1024L) + " KB, q=" + quality + ")");
                            }
                        }
                    } else {
                        lastGradedDraftKey = key;
                    }
                } finally {
                    if (scaled != null && scaled != graded && scaled != decoded && !scaled.isRecycled()) {
                        scaled.recycle();
                    }
                    if (graded != null && graded != decoded && !graded.isRecycled()) {
                        graded.recycle();
                    }
                    if (!decoded.isRecycled()) {
                        decoded.recycle();
                    }
                }
            } catch (Throwable t) {
                LocketPatchesLogger.warn("PhotoProcessor", "Native draft grade skipped: " + t.getMessage());
            }
        }
    }

    private static volatile long lastStagedGalleryDeliveredMs = 0L;
    private static final ThreadLocal<Boolean> NATIVE241_COMPRESS_IN_FLIGHT = new ThreadLocal<>();
    private static final java.util.Set<Bitmap> NATIVE241_GRADED_BITMAPS =
            java.util.Collections.synchronizedSet(java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()));

    /**
     * Native 2.4.1+ structural hook on {@code Bitmap.createBitmap(Bitmap, int, int, int, int, Matrix, boolean)}
     * used by CameraX capture crop/rotate pipelines so the on-screen Review preview IMMEDIATELY displays
     * all active filters (Kelvin WB, 35mm Grain, Vignette, Mood Aura, EXIF Signature, GPU Film Filters).
     */
    public static Bitmap createNative241CapturedBitmap(
            Bitmap source,
            int x,
            int y,
            int width,
            int height,
            Matrix m,
            boolean filter
    ) {
        Bitmap created = Bitmap.createBitmap(source, x, y, width, height, m, filter);
        if (created == null
                || Boolean.TRUE.equals(NATIVE241_COMPRESS_IN_FLIGHT.get())
                || LocketPatchesSettings.isPaused()) {
            return created;
        }
        int w = created.getWidth();
        int h = created.getHeight();
        // Grade only full-resolution square Locket captures (>=720px, aspect ~1:1).
        if (w < 720 || h < 720 || Math.abs(w - h) > 32) {
            return created;
        }
        NATIVE241_COMPRESS_IN_FLIGHT.set(Boolean.TRUE);
        try {
            Bitmap processed = processCameraSnapshot(created, "native241_preview");
            if (processed != null && !processed.isRecycled()) {
                NATIVE241_GRADED_BITMAPS.add(processed);
                if (processed != created) {
                    lastPreviewGradedMs = System.currentTimeMillis();
                    if (!created.isRecycled()) {
                        created.recycle();
                    }
                    LocketPatchesLogger.info("PhotoProcessor",
                            "Native 2.4.1 graded live capture preview " + processed.getWidth() + "x" + processed.getHeight());
                }
                return processed;
            }
            return created;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("PhotoProcessor", "Native 2.4.1 createBitmap hook fallback: " + t.getMessage());
            return created;
        } finally {
            NATIVE241_COMPRESS_IN_FLIGHT.remove();
        }
    }

    /**
     * Native 2.4.1+ structural photo capture hook replacing {@code Bitmap.compress(CompressFormat, int, OutputStream)}
     * inside app-owned JPEG capture/upload paths. Grades full-size captured photos (>=480px) exactly once via
     * {@link #processCameraSnapshot(Bitmap, String)} before compressing to JPEG.
     */
    public static boolean compressNative241CapturedPhoto(
            Bitmap bitmap,
            Bitmap.CompressFormat format,
            int quality,
            java.io.OutputStream out
    ) {
        if (bitmap == null || format == null || out == null) {
            return false;
        }
        if (Boolean.TRUE.equals(NATIVE241_COMPRESS_IN_FLIGHT.get())
                || LocketPatchesSettings.isPaused()
                || format != Bitmap.CompressFormat.JPEG
                || bitmap.getWidth() < 480
                || bitmap.getHeight() < 480) {
            return bitmap.compress(format, quality, out);
        }
        NATIVE241_COMPRESS_IN_FLIGHT.set(Boolean.TRUE);
        Bitmap processed = null;
        Bitmap scaled = null;
        try {
            Bitmap target = bitmap;
            if (!NATIVE241_GRADED_BITMAPS.contains(bitmap)) {
                processed = processCameraSnapshot(bitmap, "native241_capture");
                if (processed != null && !processed.isRecycled()) {
                    target = processed;
                }
            }
            Context ctx = LocketPatchesSettings.getAppContext();
            boolean meteredGuard = ctx != null && LocketWave14ApexEngine.isOnMeteredCellularForHdGuard(ctx);
            int maxDim = resolveSafeDraftMaxDimensionPx(meteredGuard);
            int maxSide = Math.max(target.getWidth(), target.getHeight());
            int effectiveQuality = quality;
            if (maxSide > maxDim && Math.abs(target.getWidth() - target.getHeight()) <= 32) {
                float ratio = maxDim / (float) maxSide;
                int tw = Math.max(1, Math.round(target.getWidth() * ratio));
                int th = Math.max(1, Math.round(target.getHeight() * ratio));
                scaled = Bitmap.createScaledBitmap(target, tw, th, true);
                if (scaled != null && !scaled.isRecycled()) {
                    target = scaled;
                }
                effectiveQuality = Math.min(quality, resolveSafeDraftJpegQuality(meteredGuard));
            }
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream(256 * 1024);
            if (!target.compress(format, effectiveQuality, baos)) {
                return bitmap.compress(format, quality, out);
            }
            // Enforce strict < 900 KB ceiling so Firebase Storage (1 MB security rule) never returns 403 Permission denied.
            if (baos.size() > MAX_SAFE_DRAFT_BYTES) {
                int[] fallbackQualities = {82, 74, 64};
                for (int fq : fallbackQualities) {
                    if (fq >= effectiveQuality && baos.size() > MAX_SAFE_DRAFT_BYTES) {
                        continue;
                    }
                    baos.reset();
                    if (target.compress(format, fq, baos)) {
                        effectiveQuality = fq;
                        if (baos.size() <= MAX_SAFE_DRAFT_BYTES) {
                            break;
                        }
                    }
                }
            }
            // Issue #278: High-detail screenshots/photos can still exceed 900 KB even at q=64;
            // progressively downscale (1440px -> 1080px) so Firebase Storage never silently rejects upload.
            if (baos.size() > MAX_SAFE_DRAFT_BYTES) {
                int[] fallbackDims = {1440, 1080};
                int[] dimQualities = {76, 68};
                for (int i = 0; i < fallbackDims.length && baos.size() > MAX_SAFE_DRAFT_BYTES; i++) {
                    int cap = fallbackDims[i];
                    int curMax = Math.max(target.getWidth(), target.getHeight());
                    if (curMax <= cap || curMax <= 0) {
                        continue;
                    }
                    float ratio = cap / (float) curMax;
                    int tw = Math.max(1, Math.round(target.getWidth() * ratio));
                    int th = Math.max(1, Math.round(target.getHeight() * ratio));
                    Bitmap downscaled = Bitmap.createScaledBitmap(target, tw, th, true);
                    if (downscaled != null && !downscaled.isRecycled()) {
                        if (scaled != null && scaled != processed && scaled != bitmap && !scaled.isRecycled()) {
                            scaled.recycle();
                        }
                        scaled = downscaled;
                        target = scaled;
                        baos.reset();
                        if (target.compress(format, dimQualities[i], baos)) {
                            effectiveQuality = dimQualities[i];
                        }
                    }
                }
            }
            baos.writeTo(out);
            if (target != bitmap || baos.size() <= MAX_SAFE_DRAFT_BYTES) {
                lastCaptureCompressGradedMs = System.currentTimeMillis();
                LocketPatchesLogger.info("PhotoProcessor",
                        "Native 2.4.1 graded captured photo " + target.getWidth() + "x" + target.getHeight()
                                + " (q=" + effectiveQuality + ", " + (baos.size() / 1024) + " KB)");
            }
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("PhotoProcessor", "Native 2.4.1 compress hook fallback: " + t.getMessage());
            return bitmap.compress(format, quality, out);
        } finally {
            if (scaled != null && scaled != processed && scaled != bitmap && !scaled.isRecycled()) {
                scaled.recycle();
            }
            if (processed != null && processed != bitmap && !processed.isRecycled()) {
                processed.recycle();
            }
            NATIVE241_COMPRESS_IN_FLIGHT.remove();
        }
    }

    public static Bitmap processCameraSnapshot(Bitmap src, String outputPath) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        String key = extractFileNameKey(outputPath);
        if (!key.isEmpty()) {
            synchronized (PATH_LOCK) {
                if (PROCESSED_CAMERA_NAMES.size() >= MAX_PROCESSED_PATHS) {
                    String oldest = PROCESSED_CAMERA_NAMES.iterator().next();
                    PROCESSED_CAMERA_NAMES.remove(oldest);
                }
                PROCESSED_CAMERA_NAMES.add(key);
            }
        }
        // 1-shot Gallery Photo Upload / Text Status / Scheduled Locket staged card override: deliver directly to review!
        Bitmap stagedOverride = LocketTextStatusRenderer.consumeStagedNextReview();
        if (stagedOverride != null && !stagedOverride.isRecycled()) {
            boolean needFrontFlip = isUnmirrorSelfieActive() && LocketCameraProController.isFrontCameraActive();
            if (needFrontFlip) {
                Bitmap flipped = flipHorizontal(stagedOverride);
                if (flipped != null && flipped != stagedOverride) {
                    stagedOverride.recycle();
                    stagedOverride = flipped;
                }
            }
            lastStagedGalleryDeliveredMs = System.currentTimeMillis();
            LocketPatchesLogger.info("PhotoProcessor", "Delivered staged Gallery / Text Status bitmap directly to review");
            return stagedOverride;
        }
        // Play optional procedural mechanical camera shutter (respects Force-Silent Shutter).
        LocketMechanicalShutter.playShutterIfEnabled(null);
        boolean skipColorMatrix = isLiveLayerPaintAppliedForActiveFilter();
        LocketExifMetadata.captureFromLiveSensor();

        // Stage 1: Per-shot color grading & optical film physics (always before borders/multi-shot).
        Bitmap graded = applyPerShotGrading(src, "camera", true, !skipColorMatrix);
        if (graded == null || graded.isRecycled()) {
            return src;
        }

        boolean compensateUnmirror = isUnmirrorSelfieActive()
                && LocketCameraProController.isFrontCameraActive();
        boolean multiShotArmed = LocketDualCamEngine.isArmed()
                || LocketHalfFrameEngine.isArmed()
                || LocketBurstPhotoboothEngine.isArmed();
        boolean finishingActive = hasAnyFinalFinishing(true, true, true, true);

        Bitmap working = graded;
        boolean preFlippedForUnmirror = false;
        if (compensateUnmirror && (multiShotArmed || finishingActive)) {
            Bitmap flipped = flipHorizontal(working);
            if (flipped != null && flipped != working) {
                if (working != src) {
                    working.recycle();
                }
                working = flipped;
                preFlippedForUnmirror = true;
            }
        }

        // Stage 2: Mutually exclusive multi-shot interceptors (Dual-Cam, Half-Frame, Live Burst).
        boolean intermediateShot = false;
        boolean compositedShot = false;

        int dualState = LocketDualCamEngine.STATE_NONE;
        if (LocketDualCamEngine.isArmed()) {
            Bitmap dual = LocketDualCamEngine.interceptCameraSnapshot(working);
            dualState = LocketDualCamEngine.consumeLastShotState();
            if (dual != null && dual != working) {
                if (working != src) {
                    working.recycle();
                }
                working = dual;
            }
            if (dualState == LocketDualCamEngine.STATE_BUFFERED) {
                intermediateShot = true;
            } else if (dualState == LocketDualCamEngine.STATE_COMPOSITED) {
                compositedShot = true;
            }
        }
        if (dualState == LocketDualCamEngine.STATE_NONE && LocketHalfFrameEngine.isArmed()) {
            Bitmap half = LocketHalfFrameEngine.interceptCameraSnapshot(working);
            int halfState = LocketHalfFrameEngine.consumeLastShotState();
            if (half != null && half != working) {
                if (working != src) {
                    working.recycle();
                }
                working = half;
            }
            if (halfState == LocketHalfFrameEngine.STATE_BUFFERED) {
                intermediateShot = true;
            } else if (halfState == LocketHalfFrameEngine.STATE_COMPOSITED) {
                compositedShot = true;
            }
        } else if (dualState == LocketDualCamEngine.STATE_NONE && LocketBurstPhotoboothEngine.isArmed()) {
            Bitmap burst = LocketBurstPhotoboothEngine.interceptCameraSnapshot(working);
            int burstState = LocketBurstPhotoboothEngine.consumeLastShotState();
            if (burst != null && burst != working) {
                if (working != src) {
                    working.recycle();
                }
                working = burst;
            }
            if (burstState == LocketBurstPhotoboothEngine.STATE_BUFFERED) {
                intermediateShot = true;
            } else if (burstState == LocketBurstPhotoboothEngine.STATE_COMPOSITED) {
                compositedShot = true;
            }
        }

        // Intermediate shots (1..N-1) skip Stage 3 finishing and Drafts Vault archival.
        if (intermediateShot) {
            if (preFlippedForUnmirror) {
                Bitmap restored = flipHorizontal(working);
                if (restored != null && restored != working) {
                    if (working != src) {
                        working.recycle();
                    }
                    working = restored;
                }
            }
            return working;
        }

        // Stage 3: Final archival frame, Retro Date Stamp, EXIF Signature & Dynamic Badges.
        Bitmap finished = applyFinalFinishing(working, "camera", true, true, true, true);
        if (finished != null && finished != working) {
            if (working != src) {
                working.recycle();
            }
            working = finished;
        }

        // Archive final right-side-up image to Drafts Vault (bypass dedup for completed multi-shot composites).
        String tag = buildDraftSummaryTag();
        if (compensateUnmirror && !preFlippedForUnmirror) {
            if (LocketDraftsManager.isAutoArchiveActive()) {
                Bitmap draftRightSideUp = flipHorizontal(working);
                try {
                    LocketDraftsManager.archiveCaptureAsync(
                            draftRightSideUp != null ? draftRightSideUp : working, tag, compositedShot);
                } finally {
                    if (draftRightSideUp != null && draftRightSideUp != working && !draftRightSideUp.isRecycled()) {
                        draftRightSideUp.recycle();
                    }
                }
            }
            return working;
        }

        LocketDraftsManager.archiveCaptureAsync(working, tag, compositedShot);

        if (preFlippedForUnmirror) {
            Bitmap outForJsFlip = flipHorizontal(working);
            if (outForJsFlip != null && outForJsFlip != working) {
                if (working != src) {
                    working.recycle();
                }
                working = outForJsFlip;
            }
        }
        return working;
    }

    private static String buildDraftSummaryTag() {
        String lut = LocketLutEngine.isActive()
                ? LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET)
                : "";
        if (lut != null && !lut.isEmpty() && !LocketLutEngine.LUT_OFF.equals(lut)) {
            return "LUT:" + lut;
        }
        String f = getActiveFilterPreset();
        return (f != null && !FILTER_NONE.equals(f)) ? f : "original";
    }

    private static boolean isLiveLayerPaintAppliedForActiveFilter() {
        String desiredKey = buildLiveFilterKey(
                getActiveFilterPreset(),
                LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_FILTER_INTENSITY_PCT)
        );
        if (FILTER_NONE.equals(desiredKey)) {
            return false;
        }
        synchronized (FILTER_SYNC_LOCK) {
            for (WeakHashMap.Entry<TextureView, String> entry : APPLIED_FILTER_KEYS.entrySet()) {
                TextureView tv = entry.getKey();
                if (tv != null && tv.isAttachedToWindow() && desiredKey.equals(entry.getValue())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Hooked from {@code expo-image-manipulator}'s URI context loader ({@code LLh/b.w(Uri)}).
     * Flags whether the incoming image is a Nitro Camera temp file or a Studio export already
     * processed so downstream gallery hooks never double-apply filters, frames, or stamps.
     */
    public static void recordManipulatorSourceUri(Uri uri) {
        String key = uri != null ? extractFileNameKey(uri.toString()) : "";
        boolean matchedCamera = false;
        boolean matchedStudio = false;
        if (!key.isEmpty()) {
            synchronized (PATH_LOCK) {
                matchedCamera = PROCESSED_CAMERA_NAMES.contains(key);
            }
            matchedStudio = isStudioExportFileName(key);
        }
        lastManipulatorIsProcessedCamera = matchedCamera;
        lastManipulatorIsStudioExport = matchedStudio;
        lastManipulatorRecordedMs = SystemClock.uptimeMillis();
        if (!matchedCamera && !matchedStudio && uri != null) {
            LocketExifMetadata.captureFromUri(LocketPatchesSettings.getAppContext(), uri);
        }
    }

    private static boolean isRecentProcessedCameraSource() {
        if (!lastManipulatorIsProcessedCamera && !lastManipulatorIsStudioExport) {
            return false;
        }
        return (SystemClock.uptimeMillis() - lastManipulatorRecordedMs) <= CAMERA_SOURCE_TTL_MS;
    }

    /**
     * Hooked at the entry of {@code expo-image-manipulator}'s {@code CropTransformer.transform(Bitmap)}.
     * When No-Crop Blur Fit / Polaroid is active on a non-square gallery photo, returns the full
     * uncropped 1:1 framed image (with active Filter &amp; Date Stamp already baked) so the caller
     * bypasses the destructive square crop. Returns {@code null} to let stock cropping proceed.
     */
    public static Bitmap interceptCropAndProcess(Bitmap src, double cropW, double cropH) {
        if (src == null || src.isRecycled()) {
            return null;
        }
        // Fallback delivery for staged Gallery / Text Status uploads when FAST_CAMERA is OFF (takePhoto path).
        Bitmap stagedOverride = LocketTextStatusRenderer.consumeStagedNextReview();
        if (stagedOverride != null && !stagedOverride.isRecycled()) {
            boolean needFrontFlip = isUnmirrorSelfieActive() && LocketCameraProController.isFrontCameraActive();
            if (needFrontFlip) {
                Bitmap flipped = flipHorizontal(stagedOverride);
                if (flipped != null && flipped != stagedOverride) {
                    stagedOverride.recycle();
                    stagedOverride = flipped;
                }
            }
            lastStagedGalleryDeliveredMs = System.currentTimeMillis();
            LocketPatchesLogger.info("PhotoProcessor", "Delivered staged Gallery / Text Status bitmap via CropTransformer");
            return stagedOverride;
        }
        if (isRecentProcessedCameraSource()) {
            return null;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.NO_CROP_GALLERY_FIT)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.NO_CROP_GALLERY_FIT)) {
            return null;
        }
        if (!shouldApplyNoCropSquareFit(src.getWidth(), src.getHeight(), cropW, cropH)) {
            return null;
        }
        return applyNoCropGalleryFitDirect(src);
    }

    /**
     * Formats an external gallery still photo for Locket's 1:1 review screen, honoring active
     * No-Crop Blur Fit / Polaroid, Live Camera Filters, 3D LUT, Pro-Mist, Archival Frames,
     * Retro Date Stamp, EXIF Signature, and Dynamic Badges.
     */
    static Bitmap prepareGalleryUploadBitmap(Bitmap src, int targetSizePx) {
        if (src == null || src.isRecycled()) {
            return null;
        }
        int dim = Math.max(720, Math.min(2160, targetSizePx));
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.NO_CROP_GALLERY_FIT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.NO_CROP_GALLERY_FIT)
                && shouldApplyNoCropSquareFit(src.getWidth(), src.getHeight(), dim, dim)) {
            Bitmap noCrop = applyNoCropGalleryFitDirect(src);
            if (noCrop != null && !noCrop.isRecycled()) {
                return noCrop;
            }
        }
        Bitmap readable = ensureSoftwareReadable(src);
        Bitmap square = Bitmap.createBitmap(dim, dim, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(square);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        Rect srcRect = computeCenterCropRect(readable.getWidth(), readable.getHeight(), dim, dim);
        c.drawBitmap(readable, srcRect, new Rect(0, 0, dim, dim), p);
        if (readable != src && !readable.isRecycled()) {
            readable.recycle();
        }
        Bitmap processed = applyActiveFilterAndDateStamp(square, "gallery_upload");
        if (processed != null && processed != square && !square.isRecycled()) {
            square.recycle();
        }
        return processed != null ? processed : square;
    }

    private static Bitmap applyNoCropGalleryFitDirect(Bitmap src) {
        try {
            String style = LocketPatchesSettings.getOptionString(LocketPatchOption.NO_CROP_FIT_STYLE);
            boolean framedStyle = FIT_POLAROID_WHITE.equals(style)
                    || FIT_POLAROID_BLACK.equals(style)
                    || FIT_POLAROID_DATE.equals(style)
                    || FIT_CINEMA_MATTE.equals(style);
            Bitmap result;
            if (framedStyle) {
                // Apply color filter & analog film texture ONLY to the foreground photo so
                // archival Polaroid / Cinema Matte borders stay crisp and untinted.
                Bitmap gradedSrc = applyFilterAndFilmOnly(src, "gallery_nocrop_fg");
                try {
                    result = buildNoCropSquareBitmap(gradedSrc, style);
                } finally {
                    if (gradedSrc != src && gradedSrc != null && !gradedSrc.isRecycled()) {
                        gradedSrc.recycle();
                    }
                }
                if (result == null) {
                    return null;
                }
                // FIT_POLAROID_DATE already prints the date on the Polaroid chin; skip duplicate corner stamp,
                // while still allowing EXIF Signature & Dynamic Badges independently.
                boolean stampActive = LocketPatchesSettings.isApplied(LocketPatchFeature.RETRO_DATE_STAMP)
                        && LocketPatchesSettings.isActive(LocketPatchFeature.RETRO_DATE_STAMP);
                boolean signatureActive = LocketExifMetadata.isFeatureActive()
                        && !LocketExifMetadata.STYLE_OFF.equals(
                                LocketPatchesSettings.getOptionString(LocketPatchOption.PHOTO_SIGNATURE_STYLE));
                if ((stampActive && !FIT_POLAROID_DATE.equals(style)) || signatureActive) {
                    float[] fg = computeNoCropForegroundRect(src.getWidth(), src.getHeight(), result.getWidth(), style);
                    int fgW = Math.max(1, Math.round(fg[2] - fg[0]));
                    int fgH = Math.max(1, Math.round(fg[3] - fg[1]));
                    Canvas c = new Canvas(result);
                    c.save();
                    c.translate(fg[0], fg[1]);
                    if (stampActive && !FIT_POLAROID_DATE.equals(style)) {
                        String stampStyle = LocketPatchesSettings.getOptionString(LocketPatchOption.DATE_STAMP_STYLE);
                        String stampPos = LocketPatchesSettings.getOptionString(LocketPatchOption.DATE_STAMP_POSITION);
                        String stampColor = LocketPatchesSettings.getOptionString(LocketPatchOption.DATE_STAMP_COLOR);
                        drawRetroDateStamp(
                                c, fgW, fgH, stampStyle, stampPos, stampColor, System.currentTimeMillis());
                    }
                    if (signatureActive) {
                        LocketExifMetadata.drawSignatureOverlayIfEnabled(c, fgW, fgH);
                    }
                    c.restore();
                }
                Bitmap badged = LocketDynamicBadgeEngine.applyDynamicBadgesIfEnabled(result);
                if (badged != null && badged != result) {
                    if (!result.isRecycled()) {
                        result.recycle();
                    }
                    result = badged;
                }
            } else {
                Bitmap fitted = buildNoCropSquareBitmap(src, style);
                if (fitted == null) {
                    return null;
                }
                result = applyActiveFilterAndDateStamp(fitted, "gallery_nocrop");
                if (result != fitted && !fitted.isRecycled()) {
                    fitted.recycle();
                }
            }
            LocketPatchesLogger.info("PhotoProcessor",
                    "Applied No-Crop (" + style + ") to " + src.getWidth() + "x" + src.getHeight()
                            + " -> " + result.getWidth() + "x" + result.getHeight());
            return result;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("PhotoProcessor", "No-Crop fit fallback to stock crop: " + t.getMessage());
            return null;
        }
    }

    /**
     * Hooked right before {@code CropTransformer.transform(Bitmap)} returns on normal square crops.
     * Applies active Live Camera Filter and Retro Date Stamp to gallery imports (skipping already-
     * processed camera snapshots so effects are never double-applied).
     */
    public static Bitmap postProcessCroppedMoment(Bitmap cropped) {
        if (cropped == null || cropped.isRecycled()) {
            return cropped;
        }
        if (isRecentProcessedCameraSource()) {
            return cropped;
        }
        return applyActiveFilterAndDateStamp(cropped, "gallery_crop");
    }

    private static Bitmap ensureSoftwareReadable(Bitmap src) {
        if (src == null || src.isRecycled()) {
            return src;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && src.getConfig() == Bitmap.Config.HARDWARE) {
            Bitmap copy = src.copy(Bitmap.Config.ARGB_8888, false);
            return copy != null ? copy : src;
        }
        return src;
    }

    private static Bitmap applyFilterAndFilmOnly(Bitmap src, String sourceTag) {
        return applyPerShotGrading(src, sourceTag, false, true);
    }

    private static Bitmap applyActiveFilterAndDateStamp(Bitmap src, String sourceTag) {
        Bitmap graded = applyPerShotGrading(src, sourceTag, false, true);
        if (graded == null || graded.isRecycled()) {
            return src;
        }
        Bitmap finished = applyFinalFinishing(graded, sourceTag, true, true, true, true);
        if (finished != null && finished != graded && graded != src && !graded.isRecycled()) {
            graded.recycle();
        }
        return finished != null ? finished : graded;
    }

    /** Public bridge used by {@link LocketPhotoboothDialog} to grade each collage photo cleanly without a duplicate date stamp. */
    static Bitmap applyExternalEffectsIfEnabled(Bitmap src) {
        if (src == null) {
            return null;
        }
        return applyPerShotGrading(src, "photobooth", false, true);
    }

    /**
     * Stage 1: Per-shot color grading &amp; optical film effects (ColorMatrix -> 3D LUT -> Pro-Mist ->
     * Cinema FX Halation/LightLeak/RGB Prism -> Analog Grain/Vignette). Always executes BEFORE
     * multi-shot composition and archival borders so frames stay clean and untinted.
     */
    private static Bitmap applyPerShotGrading(
            Bitmap src,
            String sourceTag,
            boolean isCameraCapture,
            boolean allowColorMatrix
    ) {
        String filterId = getActiveFilterPreset(isCameraCapture);
        float[] rawMatrix = allowColorMatrix ? getFilterColorMatrix(filterId) : null;
        int intensity = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_FILTER_INTENSITY_PCT);
        float[] blendedMatrix = rawMatrix != null ? blendColorMatrix(rawMatrix, intensity) : null;
        boolean liveLutPreviewBaked = !allowColorMatrix && LocketColorToneEngine.shouldPreviewLutOnViewfinder();
        float[] filterMatrix;
        boolean skipSecondLutPass = false;
        if (allowColorMatrix) {
            filterMatrix = LocketColorToneEngine.composePreviewOrExportMatrix(blendedMatrix, false);
        } else if (liveLutPreviewBaked) {
            // TextureView.getBitmap() already baked (lutApprox * tone * blended). Undo the linear
            // LUT approximation cleanly before applying the exact 3D LUT cube so it is never double-graded.
            filterMatrix = LocketColorToneEngine.invertActiveLutPreviewMatrix();
            if (filterMatrix == null) {
                skipSecondLutPass = true;
            }
        } else {
            // TextureView.getBitmap() already baked (tone * blended). Do NOT re-apply tone!
            filterMatrix = null;
        }
        boolean lensFxActive = LocketLensFxEngine.isActive();
        boolean filtersFeatureActive = LocketPatchesSettings.isApplied(LocketPatchFeature.LIVE_CAMERA_FILTERS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.LIVE_CAMERA_FILTERS);
        String filmEffect = filtersFeatureActive
                ? LocketPatchesSettings.getOptionString(LocketPatchOption.CAMERA_FILM_EFFECT)
                : FILM_EFFECT_OFF;
        boolean hasFilmEffect = FILM_EFFECT_VIGNETTE.equals(filmEffect)
                || FILM_EFFECT_GRAIN.equals(filmEffect)
                || FILM_EFFECT_ANALOG.equals(filmEffect);
        boolean proStudioActive = LocketPatchesSettings.isApplied(LocketPatchFeature.PRO_CAMERA_STUDIO)
                && LocketPatchesSettings.isActive(LocketPatchFeature.PRO_CAMERA_STUDIO);
        String proMistMode = proStudioActive
                ? LocketPatchesSettings.getOptionString(LocketPatchOption.PRO_MIST_BLOOM)
                : "off";
        boolean hasProMist = "mist_1_8".equals(proMistMode)
                || "mist_1_4".equals(proMistMode)
                || "mist_1_2".equals(proMistMode);
        boolean lutActive = LocketLutEngine.isActive() && !skipSecondLutPass;
        boolean cinemaFxActive = LocketCinemaFxEngine.isFeatureActive()
                && !LocketCinemaFxEngine.FX_OFF.equals(
                        LocketCinemaFxEngine.normalizePreset(
                                LocketPatchesSettings.getOptionString(LocketPatchOption.CINEMA_FX_PRESET)));
        boolean wave14Active = LocketWave14ApexEngine.hasAnyWave14PhotoEffect();

        if (filterMatrix == null && !lutActive && !hasFilmEffect && !hasProMist && !cinemaFxActive && !lensFxActive && !wave14Active) {
            return src;
        }
        Bitmap readable = ensureSoftwareReadable(src);
        Bitmap out = null;
        try {
            int w = readable.getWidth();
            int h = readable.getHeight();
            if (w <= 0 || h <= 0) {
                return src;
            }
            out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            if (filterMatrix != null) {
                paint.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(filterMatrix)));
            }
            canvas.drawBitmap(readable, 0f, 0f, paint);

            if (lensFxActive) {
                Bitmap lensed = LocketLensFxEngine.applyLensFxIfEnabled(out);
                if (lensed != null && lensed != out) {
                    out.recycle();
                    out = lensed;
                    canvas = new Canvas(out);
                }
            }

            if (lutActive) {
                Bitmap graded = LocketLutEngine.applyActiveLutIfEnabled(out);
                if (graded != null && graded != out) {
                    out.recycle();
                    out = graded;
                    canvas = new Canvas(out);
                }
            }

            if (hasProMist) {
                applyProMistBloom(out, canvas, proMistMode);
            }

            if (cinemaFxActive) {
                Bitmap cinema = LocketCinemaFxEngine.applyCinemaFxIfEnabled(out);
                if (cinema != null && cinema != out) {
                    out.recycle();
                    out = cinema;
                    canvas = new Canvas(out);
                }
            }

            if (hasFilmEffect) {
                applyAnalogFilmEffects(out, canvas, filmEffect);
            }

            if (wave14Active) {
                Bitmap w14 = LocketWave14ApexEngine.applyWave14PhotoGradingIfEnabled(out);
                if (w14 != null && w14 != out) {
                    out.recycle();
                    out = w14;
                    canvas = new Canvas(out);
                }
            }

            LocketPatchesLogger.debug("PhotoProcessor",
                    "Graded " + sourceTag + " " + w + "x" + h
                            + " (cam=" + isCameraCapture + ", filter=" + filterId + "@" + intensity + "%"
                            + ", lut=" + (lutActive ? LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET) : "off")
                            + ", mist=" + proMistMode + ", cinema=" + cinemaFxActive + ", film=" + filmEffect + ")");
            return out;
        } catch (Throwable t) {
            if (out != null && !out.isRecycled()) {
                out.recycle();
            }
            LocketPatchesLogger.warn("PhotoProcessor", "Grading render failed, keeping original: " + t.getMessage());
            return src;
        } finally {
            if (readable != src && readable != null && !readable.isRecycled()) {
                readable.recycle();
            }
        }
    }

    private static String resolveActiveArchivalFrame(boolean allowArchivalFrame) {
        if (!allowArchivalFrame) {
            return "off";
        }
        boolean proStudioActive = LocketPatchesSettings.isApplied(LocketPatchFeature.PRO_CAMERA_STUDIO)
                && LocketPatchesSettings.isActive(LocketPatchFeature.PRO_CAMERA_STUDIO);
        if (!proStudioActive) {
            return "off";
        }
        String frame = LocketPatchesSettings.getOptionString(LocketPatchOption.ARCHIVAL_CAMERA_FRAME);
        if ("leica_white".equals(frame) || "leica_black".equals(frame) || "film_35mm".equals(frame)) {
            return frame;
        }
        return "off";
    }

    private static boolean hasAnyFinalFinishing(
            boolean allowArchivalFrame,
            boolean allowDateStamp,
            boolean allowSignature,
            boolean allowDynamicBadges
    ) {
        if (!"off".equals(resolveActiveArchivalFrame(allowArchivalFrame))) {
            return true;
        }
        if (allowDateStamp
                && LocketPatchesSettings.isApplied(LocketPatchFeature.RETRO_DATE_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.RETRO_DATE_STAMP)) {
            return true;
        }
        if (allowSignature
                && LocketExifMetadata.isFeatureActive()
                && !LocketExifMetadata.STYLE_OFF.equals(
                        LocketPatchesSettings.getOptionString(LocketPatchOption.PHOTO_SIGNATURE_STYLE))) {
            return true;
        }
        return allowDynamicBadges && LocketDynamicBadgeEngine.isAnyBadgeEnabled();
    }

    /**
     * Stage 3: Final framing &amp; text overlays applied once to the completed Moment image:
     * Retro Date Stamp (inside the photo), EXIF Signature (independent of Date Stamp), Archival
     * Camera Frame (aspect-preserving), and Dynamic Badges (automatically shifted clear of Leica/35mm
     * headers so badges never collide with brand/telemetry markings).
     */
    private static Bitmap applyFinalFinishing(
            Bitmap src,
            String sourceTag,
            boolean allowArchivalFrame,
            boolean allowDateStamp,
            boolean allowSignature,
            boolean allowDynamicBadges
    ) {
        String archivalFrame = resolveActiveArchivalFrame(allowArchivalFrame);
        boolean hasArchivalFrame = !"off".equals(archivalFrame);
        boolean stampActive = allowDateStamp
                && LocketPatchesSettings.isApplied(LocketPatchFeature.RETRO_DATE_STAMP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.RETRO_DATE_STAMP);
        boolean signatureActive = allowSignature
                && !hasArchivalFrame
                && LocketExifMetadata.isFeatureActive()
                && !LocketExifMetadata.STYLE_OFF.equals(
                        LocketPatchesSettings.getOptionString(LocketPatchOption.PHOTO_SIGNATURE_STYLE));
        boolean badgesActive = allowDynamicBadges && LocketDynamicBadgeEngine.isAnyBadgeEnabled();

        boolean filmStyleActive = LocketWave15NativeEngine.isCameraStylesActive();
        boolean portraitGlowActive = LocketWave16ApexEngine.isPortraitSkinGlowActive();
        if (!hasArchivalFrame && !stampActive && !signatureActive && !badgesActive
                && !filmStyleActive && !portraitGlowActive) {
            return src;
        }
        Bitmap styled = LocketWave15NativeEngine.applyCameraStyle(src);
        Bitmap glowInput = styled != null ? styled : src;
        Bitmap glowed = LocketWave16ApexEngine.applyPortraitSkinGlow(glowInput);
        if (styled != null && styled != src && styled != glowed && !styled.isRecycled()) {
            styled.recycle();
        }
        Bitmap readable = ensureSoftwareReadable(glowed != null ? glowed : src);
        if (glowed != null && glowed != src && glowed != readable && !glowed.isRecycled()) {
            glowed.recycle();
        }
        Bitmap out = null;
        try {
            int w = readable.getWidth();
            int h = readable.getHeight();
            if (w <= 0 || h <= 0) {
                return src;
            }
            if (stampActive || signatureActive) {
                out = readable.copy(Bitmap.Config.ARGB_8888, true);
                if (out == null) {
                    return src;
                }
                Canvas canvas = new Canvas(out);
                if (stampActive) {
                    String stampStyle = LocketPatchesSettings.getOptionString(LocketPatchOption.DATE_STAMP_STYLE);
                    String stampPos = LocketPatchesSettings.getOptionString(LocketPatchOption.DATE_STAMP_POSITION);
                    String stampColor = LocketPatchesSettings.getOptionString(LocketPatchOption.DATE_STAMP_COLOR);
                    long stampEpoch = LocketWave15NativeEngine.resolveEffectiveDate(new java.util.Date()).getTime();
                    drawRetroDateStamp(canvas, w, h, stampStyle, stampPos, stampColor, stampEpoch);
                }
                if (signatureActive) {
                    LocketExifMetadata.drawSignatureOverlayIfEnabled(canvas, w, h);
                }
            } else {
                out = readable;
            }

            if (hasArchivalFrame) {
                Bitmap framed = applyArchivalCameraFrame(out, archivalFrame);
                if (framed != null && framed != out) {
                    if (out != readable && out != src && !out.isRecycled()) {
                        out.recycle();
                    }
                    out = framed;
                }
            }

            if (badgesActive) {
                float topInsetFrac = ("leica_white".equals(archivalFrame) || "leica_black".equals(archivalFrame))
                        ? 0.145f
                        : ("film_35mm".equals(archivalFrame) ? 0.085f : 0.072f);
                float sideInsetFrac = "film_35mm".equals(archivalFrame) ? 0.125f : 0.068f;
                Bitmap badged = LocketDynamicBadgeEngine.applyDynamicBadgesIfEnabled(out, topInsetFrac, sideInsetFrac);
                if (badged != null && badged != out) {
                    if (out != readable && out != src && !out.isRecycled()) {
                        out.recycle();
                    }
                    out = badged;
                }
            }

            if (out == readable && readable != src) {
                // Transfer ownership of software copy cleanly so finally block does not recycle it.
                readable = src;
            }
            LocketPatchesLogger.debug("PhotoProcessor",
                    "Finished " + sourceTag + " (frame=" + archivalFrame
                            + ", stamp=" + stampActive + ", sig=" + signatureActive
                            + ", badges=" + badgesActive + ")");
            return out;
        } catch (Throwable t) {
            if (out != null && out != readable && out != src && !out.isRecycled()) {
                out.recycle();
            }
            LocketPatchesLogger.warn("PhotoProcessor", "Final finishing failed, keeping graded image: " + t.getMessage());
            return src;
        } finally {
            if (readable != src && readable != null && !readable.isRecycled()) {
                readable.recycle();
            }
        }
    }

    /**
     * Optical Tiffen Pro-Mist highlight halation / dreamy soft-glow bloom: extracts bright highlights
     * on a fast 128px working buffer, blurs smoothly, and blends via {@link PorterDuff.Mode#SCREEN}.
     */
    private static void applyProMistBloom(Bitmap out, Canvas canvas, String mode) {
        int w = out.getWidth();
        int h = out.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        int alpha;
        int threshold;
        int blurRadius;
        if ("mist_1_2".equals(mode)) {
            alpha = 148;
            threshold = 145;
            blurRadius = 7;
        } else if ("mist_1_4".equals(mode)) {
            alpha = 104;
            threshold = 162;
            blurRadius = 6;
        } else {
            alpha = 68;
            threshold = 178;
            blurRadius = 5;
        }
        int tiny = 128;
        Bitmap small = Bitmap.createScaledBitmap(out, tiny, tiny, true);
        try {
            int[] px = new int[tiny * tiny];
            small.getPixels(px, 0, tiny, 0, 0, tiny, tiny);
            for (int i = 0; i < px.length; i++) {
                int c = px[i];
                int r = (c >>> 16) & 0xFF;
                int g = (c >>> 8) & 0xFF;
                int b = c & 0xFF;
                int luma = (r * 77 + g * 150 + b * 29) >>> 8;
                if (luma <= threshold) {
                    px[i] = 0xFF000000;
                } else {
                    float boost = (luma - threshold) / (float) Math.max(1, 255 - threshold);
                    int nr = Math.min(255, Math.round(r * boost * 1.15f));
                    int ng = Math.min(255, Math.round(g * boost * 1.10f));
                    int nb = Math.min(255, Math.round(b * boost * 1.05f));
                    px[i] = 0xFF000000 | (nr << 16) | (ng << 8) | nb;
                }
            }
            int[] tmp = new int[px.length];
            for (int pass = 0; pass < 2; pass++) {
                boxBlurHorizontal(px, tmp, tiny, tiny, blurRadius);
                boxBlurVertical(tmp, px, tiny, tiny, blurRadius);
            }
            Bitmap bloom = Bitmap.createBitmap(px, tiny, tiny, Bitmap.Config.ARGB_8888);
            try {
                Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                bp.setAlpha(alpha);
                bp.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SCREEN));
                canvas.drawBitmap(bloom, null, new Rect(0, 0, w, h), bp);
            } finally {
                if (!bloom.isRecycled()) bloom.recycle();
            }
        } finally {
            if (!small.isRecycled()) small.recycle();
        }
    }

    /**
     * Wraps a square Moment bitmap inside an authentic Leica archival border (with red dot & focal
     * metadata) or a 35mm Kodak Portra film strip with sprocket perforations.
     */
    private static Bitmap applyArchivalCameraFrame(Bitmap src, String frameMode) {
        int w = src.getWidth();
        int h = src.getHeight();
        int size = Math.max(w, h);
        if (size <= 0) {
            return src;
        }
        Bitmap framed = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(framed);
        Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        if ("film_35mm".equals(frameMode)) {
            c.drawColor(0xFF0C0C0E);
            float sideRail = size * 0.105f;
            float imgLeft = sideRail;
            float imgRight = size - sideRail;
            float imgTop = size * 0.058f;
            float imgBottom = size - size * 0.032f;
            RectF dst = new RectF(imgLeft, imgTop, imgRight, imgBottom);
            c.drawBitmap(src, computeCenterCropRect(w, h, dst.width(), dst.height()), dst, imgPaint);

            Paint holePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            holePaint.setColor(0xFFEAE6DF);
            float holeW = sideRail * 0.44f;
            float holeH = size * 0.054f;
            float holeR = holeW * 0.22f;
            // Place 6 perforations evenly along the flat vertical side edges [14.5%..85.5%]
            // so Locket's large rounded card corners never clip the outer sprocket holes.
            int holes = 6;
            float topCy = size * 0.145f;
            float bottomCy = size * 0.855f;
            float step = (bottomCy - topCy) / (float) (holes - 1);
            for (int i = 0; i < holes; i++) {
                float cy = topCy + step * i;
                c.drawRoundRect(new RectF(sideRail * 0.28f, cy - holeH * 0.5f, sideRail * 0.28f + holeW, cy + holeH * 0.5f), holeR, holeR, holePaint);
                c.drawRoundRect(new RectF(size - sideRail * 0.28f - holeW, cy - holeH * 0.5f, size - sideRail * 0.28f, cy + holeH * 0.5f), holeR, holeR, holePaint);
            }
            // Top film edge marking honors real EXIF telemetry when enabled and stays clear of bottom caption pill.
            Paint markPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            markPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            markPaint.setColor(0xD9FFA62B);
            markPaint.setTextSize(Math.max(11f, size * 0.017f));
            markPaint.setTextAlign(Paint.Align.CENTER);
            String filmDate = formatRetroDate(System.currentTimeMillis(), STAMP_MINIMAL_WHITE, TimeZone.getDefault());
            String filmHeader;
            if (LocketExifMetadata.isFeatureActive()) {
                LocketExifMetadata.CameraTelemetry telemetry = LocketExifMetadata.resolveArchivalTelemetry(filmDate);
                filmHeader = "35MM  •  " + telemetry.opticalSpecLine;
            } else {
                filmHeader = "KODAK PORTRA 400   •   36A   •   " + filmDate;
            }
            c.drawText(filmHeader, size * 0.5f, imgTop * 0.68f, markPaint);
            return framed;
        }

        boolean dark = "leica_black".equals(frameMode);
        c.drawColor(dark ? 0xFF0E0E11 : 0xFFFAF9F6);
        float padSide = size * 0.052f;
        float headerH = size * 0.125f;
        float padBottom = size * 0.052f;
        RectF dst = new RectF(padSide, headerH, size - padSide, size - padBottom);
        c.drawBitmap(src, computeCenterCropRect(w, h, dst.width(), dst.height()), dst, imgPaint);

        Paint hairline = new Paint(Paint.ANTI_ALIAS_FLAG);
        hairline.setStyle(Paint.Style.STROKE);
        hairline.setStrokeWidth(Math.max(1f, size * 0.0018f));
        hairline.setColor(dark ? 0x26FFFFFF : 0x1E000000);
        c.drawRect(dst, hairline);

        // Top archival Leica gallery header bar — never overlaps Locket's bottom caption pill!
        float headerCy = headerH * 0.54f;
        Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setColor(0xFFE31D2B);
        float dotR = size * 0.016f;
        float dotCx = padSide + dotR * 1.4f;
        c.drawCircle(dotCx, headerCy, dotR, dotPaint);

        Paint brandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        brandPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        brandPaint.setColor(dark ? 0xF2FFFFFF : 0xF2141416);
        brandPaint.setTextSize(Math.max(14f, size * 0.022f));
        brandPaint.setLetterSpacing(0.06f);
        String dateStr = formatRetroDate(System.currentTimeMillis(), STAMP_MINIMAL_WHITE, TimeZone.getDefault());
        LocketExifMetadata.CameraTelemetry telemetry = LocketExifMetadata.resolveArchivalTelemetry(dateStr);
        c.drawText(telemetry.brandLine, dotCx + dotR * 2.0f, headerCy + size * 0.008f, brandPaint);

        Paint metaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        metaPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL));
        metaPaint.setColor(dark ? 0x99FFFFFF : 0x99333338);
        metaPaint.setTextSize(Math.max(11f, size * 0.016f));
        metaPaint.setTextAlign(Paint.Align.RIGHT);
        c.drawText(telemetry.opticalSpecLine, size - padSide, headerCy + size * 0.006f, metaPaint);
        return framed;
    }

    /** Aspect-preserving center-crop source rect so archival frames never squash non-square photos. */
    static Rect computeCenterCropRect(int srcW, int srcH, float dstW, float dstH) {
        if (srcW <= 0 || srcH <= 0 || dstW <= 0f || dstH <= 0f) {
            return new Rect(0, 0, Math.max(1, srcW), Math.max(1, srcH));
        }
        float srcAspect = (float) srcW / (float) srcH;
        float dstAspect = dstW / dstH;
        if (srcAspect > dstAspect) {
            int cropW = Math.max(1, Math.min(srcW, Math.round(srcH * dstAspect)));
            int ox = (srcW - cropW) / 2;
            return new Rect(ox, 0, ox + cropW, srcH);
        } else {
            int cropH = Math.max(1, Math.min(srcH, Math.round(srcW / dstAspect)));
            int oy = (srcH - cropH) / 2;
            return new Rect(0, oy, srcW, oy + cropH);
        }
    }

    /** Renders optional 35mm luminance grain and/or optical darkroom vignette onto {@code out}. */
    private static void applyAnalogFilmEffects(Bitmap out, Canvas canvas, String effectMode) {
        int w = out.getWidth();
        int h = out.getHeight();
        boolean doGrain = FILM_EFFECT_GRAIN.equals(effectMode) || FILM_EFFECT_ANALOG.equals(effectMode);
        boolean doVignette = FILM_EFFECT_VIGNETTE.equals(effectMode) || FILM_EFFECT_ANALOG.equals(effectMode);

        if (doGrain && w > 0 && h > 0) {
            // Crisp 128x128 1:1 tiled luminance grain via BitmapShader (no blurry upscaling, dynamic seed).
            int tileSize = 128;
            int[] grainPixels = new int[tileSize * tileSize];
            long now = System.nanoTime();
            int seed = (int) (0x517CC1B7L ^ (w * 31L + h) ^ now ^ (now >>> 32));
            if (seed == 0) {
                seed = 0x517CC1B7;
            }
            for (int i = 0; i < grainPixels.length; i++) {
                seed ^= (seed << 13);
                seed ^= (seed >>> 17);
                seed ^= (seed << 5);
                int n = (seed & 0xFF);
                if (n > 152) {
                    int alpha = ((n - 152) * 28) / 103;
                    grainPixels[i] = (alpha << 24) | 0x00FFFFFF;
                } else if (n < 104) {
                    int alpha = ((104 - n) * 28) / 104;
                    grainPixels[i] = (alpha << 24);
                } else {
                    grainPixels[i] = 0;
                }
            }
            Bitmap grainBmp = Bitmap.createBitmap(grainPixels, tileSize, tileSize, Bitmap.Config.ARGB_8888);
            try {
                Paint gp = new Paint();
                gp.setShader(new BitmapShader(grainBmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
                canvas.drawRect(0f, 0f, w, h, gp);
            } finally {
                if (!grainBmp.isRecycled()) {
                    grainBmp.recycle();
                }
            }
        }

        if (doVignette && w > 0 && h > 0) {
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float radius = (float) Math.hypot(cx, cy);
            RadialGradient grad = new RadialGradient(
                    cx, cy, Math.max(1f, radius),
                    new int[]{0x00000000, 0x00000000, 0x42000000, 0x8A000000},
                    new float[]{0f, 0.54f, 0.84f, 1.0f},
                    Shader.TileMode.CLAMP
            );
            Paint vp = new Paint(Paint.ANTI_ALIAS_FLAG);
            vp.setShader(grad);
            canvas.drawRect(0f, 0f, w, h, vp);
        }
    }

    // =========================================================================
    // Retro Film Date Stamp Renderer
    // =========================================================================

    static void drawRetroDateStamp(Canvas canvas, int width, int height, String style, long epochMillis) {
        drawRetroDateStamp(canvas, width, height, style, POS_BOTTOM_RIGHT, COLOR_AMBER, epochMillis);
    }

    static void drawRetroDateStamp(
            Canvas canvas,
            int width,
            int height,
            String style,
            String position,
            String colorPreset,
            long epochMillis
    ) {
        String text = formatRetroDate(epochMillis, style, TimeZone.getDefault());
        float minDim = Math.min(width, height);
        boolean minimalTypography = STAMP_MINIMAL_WHITE.equals(style);
        boolean crispWhiteColor = COLOR_WHITE.equals(colorPreset)
                || (minimalTypography && (colorPreset == null || colorPreset.isEmpty()));

        boolean left = POS_BOTTOM_LEFT.equals(position) || POS_TOP_LEFT.equals(position);
        boolean top = POS_TOP_LEFT.equals(position) || POS_TOP_RIGHT.equals(position);

        // Keep date digits inside Locket's large squircle rounded-corner safe zone (~6.8% X / 5.6% Y
        // clears the 16%-radius corner mask by >40px on 1220px cards) while staying compact enough
        // that the centered floating caption pill ("Add a message") never overlaps bottom corners.
        float textSize = Math.max(
                15f,
                minDim * (top
                        ? (minimalTypography ? 0.034f : 0.040f)
                        : (minimalTypography ? 0.028f : 0.031f))
        );
        float marginX = minDim * 0.068f;
        float marginY = minDim * 0.056f;

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        paint.setTextSize(textSize);
        paint.setTextAlign(left ? Paint.Align.LEFT : Paint.Align.RIGHT);
        paint.setLetterSpacing(top ? (minimalTypography ? 0.07f : 0.12f) : (minimalTypography ? 0.03f : 0.05f));

        float x = left ? marginX : (width - marginX);
        float y = top ? (marginY + textSize) : (height - marginY);

        if (crispWhiteColor) {
            paint.setShadowLayer(Math.min(25f, textSize * 0.18f), 0f, textSize * 0.05f, 0xCC000000);
            paint.setColor(0xF0FFFFFF);
            canvas.drawText(text, x, y, paint);
            return;
        }

        int haloColor;
        int midColor;
        int coreColor;
        if (COLOR_GOLD.equals(colorPreset)) {
            haloColor = 0x66D48800;
            midColor = 0xD9FFB800;
            coreColor = 0xFFFFF1B8;
        } else if (COLOR_RED.equals(colorPreset)) {
            haloColor = 0x66C8001E;
            midColor = 0xD9FF2B45;
            coreColor = 0xFFFFC1C8;
        } else if (COLOR_CYAN.equals(colorPreset)) {
            haloColor = 0x660097A7;
            midColor = 0xD900E5FF;
            coreColor = 0xFFD6FBFF;
        } else {
            // Authentic classic quartz-date LED glow (deep red-orange halo -> warm amber -> glowing core)
            haloColor = 0x66FF2A00;
            midColor = 0xD9FF7A1A;
            coreColor = 0xFFFFD88A;
        }

        paint.setColor(haloColor);
        paint.setShadowLayer(Math.min(25f, textSize * 0.34f), 0f, 0f, midColor);
        canvas.drawText(text, x, y, paint);

        paint.setColor(midColor);
        paint.setShadowLayer(Math.min(25f, textSize * 0.16f), 0f, 0f, midColor);
        canvas.drawText(text, x, y, paint);

        paint.clearShadowLayer();
        paint.setColor(coreColor);
        canvas.drawText(text, x, y, paint);
    }

    // =========================================================================
    // No-Crop Blur Fit & Polaroid Frame Compositor
    // =========================================================================

    private static Bitmap buildNoCropSquareBitmap(Bitmap src, String style) {
        Bitmap readable = ensureSoftwareReadable(src);
        Bitmap out = null;
        try {
            int srcW = readable.getWidth();
            int srcH = readable.getHeight();
            int canvasSize = Math.min(MAX_NO_CROP_CANVAS_PX, Math.max(srcW, srcH));
            if (canvasSize <= 0) {
                return null;
            }

            out = Bitmap.createBitmap(canvasSize, canvasSize, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);

            boolean polaroidWhite = FIT_POLAROID_WHITE.equals(style) || FIT_POLAROID_DATE.equals(style);
            boolean polaroidBlack = FIT_POLAROID_BLACK.equals(style);
            boolean cinemaMatte = FIT_CINEMA_MATTE.equals(style);

            if (polaroidWhite) {
                canvas.drawColor(0xFFF7F5F0);
            } else if (polaroidBlack || cinemaMatte) {
                canvas.drawColor(cinemaMatte ? 0xFF0A0A0C : 0xFF111114);
            } else {
                // Fast, OOM-safe Gaussian-like blurred background using a tiny 96x96 working buffer.
                Bitmap blurBg = createBlurredBackground(readable, 96, 6);
                if (blurBg != null) {
                    try {
                        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                        canvas.drawBitmap(blurBg, null, new Rect(0, 0, canvasSize, canvasSize), bgPaint);
                    } finally {
                        if (!blurBg.isRecycled()) {
                            blurBg.recycle();
                        }
                    }
                } else {
                    canvas.drawColor(0xFF141416);
                }
                // Subtle dark scrim so the sharp foreground photo pops cleanly.
                canvas.drawColor(0x36000000);
            }

            float[] fg = computeNoCropForegroundRect(srcW, srcH, canvasSize, style);
            RectF dstRect = new RectF(fg[0], fg[1], fg[2], fg[3]);

            // Subtle elevation border / shadow behind the sharp foreground image.
            if (polaroidWhite || polaroidBlack || cinemaMatte) {
                Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(Math.max(1.5f, canvasSize * (cinemaMatte ? 0.0025f : 0.002f)));
                borderPaint.setColor(polaroidWhite ? 0x22000000 : (cinemaMatte ? 0x44FFFFFF : 0x2AFFFFFF));
                canvas.drawRect(dstRect, borderPaint);
            } else {
                Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                shadowPaint.setColor(0x40000000);
                float pad = Math.max(2f, canvasSize * 0.004f);
                canvas.drawRect(dstRect.left - pad, dstRect.top - pad, dstRect.right + pad, dstRect.bottom + pad, shadowPaint);
            }

            Paint fgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(readable, null, dstRect, fgPaint);

            if (FIT_POLAROID_DATE.equals(style)) {
                Paint chinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                chinPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
                chinPaint.setColor(0xB8332E2A);
                chinPaint.setTextAlign(Paint.Align.CENTER);
                float chinSize = Math.max(14f, canvasSize * 0.030f);
                chinPaint.setTextSize(chinSize);
                chinPaint.setLetterSpacing(0.14f);
                String dateLabel = formatRetroDate(System.currentTimeMillis(), STAMP_MINIMAL_WHITE, TimeZone.getDefault());
                canvas.drawText(dateLabel, canvasSize * 0.5f, canvasSize * 0.945f, chinPaint);
            }
            return out;
        } catch (Throwable t) {
            if (out != null && !out.isRecycled()) {
                out.recycle();
            }
            throw t;
        } finally {
            if (readable != src && readable != null && !readable.isRecycled()) {
                readable.recycle();
            }
        }
    }

    /**
     * Generates a smooth center-cropped blurred square bitmap using a 2-pass separable box blur
     * (pure Java, API 26-35 compatible, zero RenderScript deprecation, runs in ~2 ms).
     */
    private static Bitmap createBlurredBackground(Bitmap src, int size, int radius) {
        int sw = src.getWidth();
        int sh = src.getHeight();
        int crop = Math.min(sw, sh);
        int ox = (sw - crop) / 2;
        int oy = (sh - crop) / 2;

        Bitmap small = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        try {
            Canvas c = new Canvas(small);
            Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
            c.drawBitmap(src, new Rect(ox, oy, ox + crop, oy + crop), new Rect(0, 0, size, size), p);

            int[] pixels = new int[size * size];
            int[] temp = new int[size * size];
            small.getPixels(pixels, 0, size, 0, 0, size, size);

            // Two separable box-blur passes closely approximate a true Gaussian blur kernel.
            for (int pass = 0; pass < 2; pass++) {
                boxBlurHorizontal(pixels, temp, size, size, radius);
                boxBlurVertical(temp, pixels, size, size, radius);
            }
            small.setPixels(pixels, 0, size, 0, 0, size, size);
            return small;
        } catch (Throwable t) {
            if (!small.isRecycled()) {
                small.recycle();
            }
            throw t;
        }
    }

    private static void boxBlurHorizontal(int[] src, int[] dst, int w, int h, int r) {
        int div = r * 2 + 1;
        for (int y = 0; y < h; y++) {
            int row = y * w;
            int sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int px = src[row + clamp(i, 0, w - 1)];
                sr += (px >> 16) & 0xff;
                sg += (px >> 8) & 0xff;
                sb += px & 0xff;
            }
            for (int x = 0; x < w; x++) {
                dst[row + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
                int removePx = src[row + clamp(x - r, 0, w - 1)];
                int addPx = src[row + clamp(x + r + 1, 0, w - 1)];
                sr += ((addPx >> 16) & 0xff) - ((removePx >> 16) & 0xff);
                sg += ((addPx >> 8) & 0xff) - ((removePx >> 8) & 0xff);
                sb += (addPx & 0xff) - (removePx & 0xff);
            }
        }
    }

    private static void boxBlurVertical(int[] src, int[] dst, int w, int h, int r) {
        int div = r * 2 + 1;
        for (int x = 0; x < w; x++) {
            int sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int px = src[clamp(i, 0, h - 1) * w + x];
                sr += (px >> 16) & 0xff;
                sg += (px >> 8) & 0xff;
                sb += px & 0xff;
            }
            for (int y = 0; y < h; y++) {
                dst[y * w + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
                int removePx = src[clamp(y - r, 0, h - 1) * w + x];
                int addPx = src[clamp(y + r + 1, 0, h - 1) * w + x];
                sr += ((addPx >> 16) & 0xff) - ((removePx >> 16) & 0xff);
                sg += ((addPx >> 8) & 0xff) - ((removePx >> 8) & 0xff);
                sb += (addPx & 0xff) - (removePx & 0xff);
            }
        }
    }

    private static int clamp(int val, int min, int max) {
        return val < min ? min : Math.min(val, max);
    }
}
