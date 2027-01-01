/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * iOS-style camera film looks for Android captures.
 *
 * <p>The Android build ships no camera-style presets, so the looks are applied
 * in the extension at upload-preparation time (on the already-scaled
 * bitmap, before JPEG/WebP compression) and hinted in the live preview
 * with a translucent tint + vignette overlay; Fisheye additionally
 * warps live frames via {@link LocketPreviewWarp}. Pixel math is pure and
 * deterministic (hash-based grain, no RNG state) so captures and tests
 * agree.
 */
public final class LocketFilmStyle {

    /**
     * One film preset: color grade + grain + vignette parameters.
     */
    public static final class Preset {
        public final String id;
        public final String label;
        public final String labelId;
        final double saturation;
        final double contrast;
        final double brightness;
        final double warmth;
        final double fade;
        final double grain;
        final double vignette;
        final int posterizeSteps;
        // Camera recipe fields (iOS CameraStyleRefinement.Recipe layout).
        // Defaults are neutral; per-preset calibration is assigned in the
        // static initializer below. Values are estimated calibrations
        // (see docs/camera-styles.md), not recovered iOS constants.
        public int colorMode;
        public double exposureEv;
        public double clip = 1.0;
        public double halation;
        public double bloom;
        public double bloomThreshold = 0.85;
        public double grainSize = 1.0;
        public double grainChroma;
        public double centerBlur;
        public double cornerBlur;
        public double ca;
        public double barrel;
        public double fisheyeK;
        public double leak;
        public double flickerAmp;
        public double weaveAmp;
        public double dust;
        // Recovered recipe fields added for the 2.77.1 Fisheye recipe.
        // Null tones = identity curve (stock behavior for other presets).
        public double[] tones;
        public double[] tonePositions;
        public double sharpRadius;
        public double sharpAmount;
        public double darkGrain;
        public double postExposure;
        // Stored for parity with the recovered recipe; the stock writers
        // own JPEG/WebP compression, so this is not applied here.
        public double jpegQuality = 1.0;
        public boolean previewChromaticAberration;
        public String category = "";
        /** Mosaic tiles across the short side; 0 leaves the photo sharp. */
        int pixelTiles;
        /** Optional fixed RGB palette for mosaic tiles. */
        int[] pixelPalette;

        public String localizedLabel() {
            String translated = LocketStrings.t(labelId);
            return labelId.equals(translated) ? label : translated;
        }

        Preset(String id, String label, double saturation, double contrast, double brightness, double warmth,
                double fade, double grain, double vignette, int posterizeSteps) {
            this.id = id;
            this.label = label;
            this.labelId = "original".equals(id) ? "locket.original" : "locket.film_" + id;
            this.saturation = saturation;
            this.contrast = contrast;
            this.brightness = brightness;
            this.warmth = warmth;
            this.fade = fade;
            this.grain = grain;
            this.vignette = vignette;
            this.posterizeSteps = posterizeSteps;
        }
    }

    public static final String ORIGINAL_ID = "original";

    private static final Preset[] PRESETS = {
        new Preset(ORIGINAL_ID, "Original", 1.0, 1.0, 0, 0, 0, 0, 0, 0),
        new Preset("leica_m6", "Leica M6", 0.92, 1.05, 0, 0.5, 0.10, 14, 0.25, 0),
        new Preset("funsaver", "FunSaver", 1.15, 0.98, 12, 0.7, 0.05, 10, 0.10, 0),
        new Preset("quicksnap", "QuickSnap", 1.05, 1.02, 4, 0.3, 0.15, 18, 0.20, 0),
        new Preset("polaroid_600", "Polaroid 600", 0.85, 0.92, 18, 0.4, 0.35, 6, 0.12, 0),
        new Preset("instax_mini_12", "Instax Mini 12", 0.90, 0.95, 22, 0.2, 0.25, 4, 0.05, 0),
        new Preset("digicam", "Digicam", 1.10, 1.12, 0, -0.2, 0, 5, 0.08, 0),
        new Preset("cybershot_w80", "Cyber-shot W80", 1.20, 1.10, 2, -0.1, 0, 4, 0.05, 0),
        new Preset("ricoh_gr_iii", "Ricoh GR III", 0.82, 1.08, 0, -0.1, 0.05, 8, 0.30, 0),
        new Preset("super_8", "Super 8", 0.80, 0.95, 6, 1.0, 0.30, 30, 0.45, 0),
        new Preset("vhs", "VHS", 0.70, 1.00, 0, 0.2, 0.20, 26, 0.20, 0),
        new Preset("fisheye", "Fisheye", 1.12, 1.0, 0, 0, 0, 5.1, 0, 0),
        new Preset("lofi", "Lofi", 0.95, 1.15, 8, 0.1, 0.08, 10, 0.15, 12),
        new Preset("laptop", "Laptop", 0.90, 1.05, 0, -0.3, 0.10, 8, 0.05, 0),
        // Extra curated film recipes (temp/contrast/saturation/fade
        // converted to this engine's parameters).
        new Preset("kx_portra400", "Kodak Portra 400 Warm", 1.08, 0.94, 0, 0.36, 0.105, 8, 0.15, 0),
        new Preset("kx_classic_chrome", "Fuji Classic Chrome", 0.78, 1.18, 0, -0.08, 0.07, 6, 0.20, 0),
        new Preset("kx_cinestill800t", "CineStill 800T", 1.16, 1.22, 0, -0.52, 0.05, 12, 0.25, 0),
        new Preset("kx_ricoh_gr", "Ricoh GR Positive", 1.14, 1.28, 0, 0.08, 0.02, 6, 0.30, 0),
        new Preset("kx_ilford_hp5", "Ilford HP5 B&W", 0.0, 1.26, 0, 0, 0.09, 16, 0.20, 0),
        new Preset("kx_disposable98", "Disposable 1998", 0.92, 0.90, 0, 0.44, 0.19, 20, 0.35, 0),
        new Preset("kx_pastel_y2k", "Soft Pastel Y2K", 0.88, 0.86, 10, 0.16, 0.16, 4, 0.05, 0),
        new Preset("kx_golden_hour", "Golden Hour Glow", 1.20, 1.10, 0, 0.64, 0.05, 6, 0.10, 0),
        new Preset("mono", "Mono", 0.0, 1.06, 0, 0, 0, 0, 0, 0),
        new Preset("noir", "Noir", 0.0, 1.55, -14, 0, 0, 6, 0.40, 0),
        new Preset("soft_gray", "Soft Gray", 0.0, 0.78, 6, 0, 0.22, 0, 0, 0),
        new Preset("pixelated", "Pixelated", 1.08, 1.04, 0, 0, 0, 0, 0, 0),
        pixelArtPreset("pixel_game_boy", "Game Boy", 0x0F380F, 0x306230, 0x8BAC0F, 0x9BBC0F),
        pixelArtPreset("pixel_pastel", "Pastel Pixel",
                0x47415E, 0x6D6887, 0x9B7893, 0xC28CA5, 0xF3B6CB, 0xF9CEC1,
                0xF6DEA7, 0xB6D6A8, 0x9BD9CC, 0xA8C8ED, 0xC5B8ED, 0xFFF3E5),
        pixelArtPreset("pixel_pico8", "PICO-8",
                0x000000, 0x1D2B53, 0x7E2553, 0x008751, 0xAB5236, 0x5F574F, 0xC2C3C7, 0xFFF1E8,
                0xFF004D, 0xFFA300, 0xFFEC27, 0x00E436, 0x29ADFF, 0x83769C, 0xFF77A8, 0xFFCCAA),
    };

    private static Preset pixelArtPreset(String id, String label, int... palette) {
        Preset preset = new Preset(id, label, 1, 1, 0, 0, 0, 0, 0, 0);
        preset.category = "Special";
        preset.pixelTiles = 72;
        preset.pixelPalette = palette;
        return preset;
    }

    static {
        // Per-preset recipe calibration (estimated; see docs/camera-styles.md
        // for recovered vs estimated provenance per field group).
        presetFor("digicam").colorMode = 12;
        presetFor("digicam").category = "Digital";
        presetFor("digicam").exposureEv = 0.15;
        presetFor("digicam").clip = 0.96;
        presetFor("digicam").ca = 0.001;
        presetFor("cybershot_w80").colorMode = 2;
        presetFor("cybershot_w80").category = "Digital";
        presetFor("cybershot_w80").exposureEv = 0.1;
        presetFor("ricoh_gr_iii").colorMode = 4;
        presetFor("ricoh_gr_iii").category = "Digital";
        presetFor("ricoh_gr_iii").clip = 0.98;
        presetFor("quicksnap").colorMode = 10;
        presetFor("quicksnap").category = "Film";
        presetFor("quicksnap").cornerBlur = 0.25;
        presetFor("quicksnap").grainSize = 1.4;
        presetFor("funsaver").colorMode = 5;
        presetFor("funsaver").category = "Film";
        presetFor("funsaver").exposureEv = 0.2;
        presetFor("leica_m6").colorMode = 5;
        presetFor("leica_m6").category = "Film";
        presetFor("leica_m6").halation = 0.35;
        presetFor("leica_m6").bloom = 0.15;
        presetFor("polaroid_600").colorMode = 12;
        presetFor("polaroid_600").category = "Instant";
        presetFor("polaroid_600").cornerBlur = 0.3;
        presetFor("polaroid_600").exposureEv = 0.1;
        presetFor("instax_mini_12").colorMode = 11;
        presetFor("instax_mini_12").category = "Instant";
        presetFor("instax_mini_12").exposureEv = 0.25;
        presetFor("super_8").colorMode = 7;
        presetFor("super_8").category = "Special";
        presetFor("super_8").leak = 0.5;
        presetFor("super_8").flickerAmp = 0.08;
        presetFor("super_8").weaveAmp = 0.6;
        presetFor("super_8").dust = 0.6;
        presetFor("super_8").grainSize = 1.6;
        presetFor("vhs").colorMode = 6;
        presetFor("vhs").category = "Special";
        presetFor("vhs").ca = 0.004;
        presetFor("vhs").grainSize = 2.0;
        presetFor("fisheye").category = "Special";
        // Recovered iOS 2.77.1 (6142) Fisheye recipe, identifier 12.
        // Grain is expressed in 8-bit levels here (0.02 * 255 = 5.1).
        presetFor("fisheye").colorMode = 12;
        presetFor("fisheye").exposureEv = 0;
        presetFor("fisheye").tones = new double[] {0, 0.23, 0.50, 0.78, 1};
        presetFor("fisheye").tonePositions = new double[] {0, 0.25, 0.50, 0.75, 1};
        presetFor("fisheye").clip = 1.0;
        presetFor("fisheye").halation = 0;
        presetFor("fisheye").bloom = 0;
        presetFor("fisheye").darkGrain = 0;
        presetFor("fisheye").grainSize = 1.0;
        presetFor("fisheye").grainChroma = 0;
        presetFor("fisheye").centerBlur = 0;
        presetFor("fisheye").cornerBlur = 0;
        presetFor("fisheye").barrel = 0;
        presetFor("fisheye").ca = 1.0 / 240.0;
        presetFor("fisheye").fisheyeK = 0.35;
        presetFor("fisheye").sharpRadius = 1.0;
        presetFor("fisheye").sharpAmount = 0.6;
        presetFor("fisheye").jpegQuality = 0.85;
        presetFor("fisheye").postExposure = 0;
        presetFor("fisheye").previewChromaticAberration = true;
        presetFor("lofi").category = "Special";
        presetFor("laptop").colorMode = 10;
        presetFor("laptop").category = "Special";
        presetFor("laptop").centerBlur = 0.2;
        presetFor("laptop").cornerBlur = 0.2;
        presetFor("laptop").exposureEv = -0.1;
        presetFor("kx_portra400").colorMode = 5;
        presetFor("kx_portra400").category = "Film";
        presetFor("kx_portra400").halation = 0.2;
        presetFor("kx_classic_chrome").colorMode = 4;
        presetFor("kx_classic_chrome").category = "Film";
        presetFor("kx_classic_chrome").clip = 0.97;
        presetFor("kx_cinestill800t").colorMode = 11;
        presetFor("kx_cinestill800t").category = "Film";
        presetFor("kx_cinestill800t").halation = 0.55;
        presetFor("kx_cinestill800t").bloom = 0.2;
        presetFor("kx_ricoh_gr").colorMode = 12;
        presetFor("kx_ricoh_gr").category = "Digital";
        presetFor("kx_ricoh_gr").clip = 0.95;
        presetFor("kx_ilford_hp5").colorMode = 3;
        presetFor("kx_ilford_hp5").category = "Film";
        presetFor("kx_disposable98").colorMode = 5;
        presetFor("kx_disposable98").category = "Film";
        presetFor("kx_disposable98").cornerBlur = 0.3;
        presetFor("kx_disposable98").grainSize = 1.5;
        presetFor("kx_pastel_y2k").colorMode = 11;
        presetFor("kx_pastel_y2k").category = "Special";
        presetFor("kx_golden_hour").colorMode = 7;
        presetFor("kx_golden_hour").category = "Special";
        presetFor("kx_golden_hour").halation = 0.25;
        presetFor("kx_golden_hour").bloom = 0.25;
        for (String id : new String[] {"mono", "noir", "soft_gray"}) {
            presetFor(id).colorMode = 3;
            presetFor(id).category = "Mono";
        }
        presetFor("pixelated").category = "Special";
        presetFor("pixelated").pixelTiles = 72;
    }

    public static final Object TINT_TAG = new Object();
    private static final Object TAG = TINT_TAG;
    private static final Object BUTTON_TAG = new Object();
    private static final Object CAROUSEL_TAG = new Object();
    private static final Object CAROUSEL_ROW_TAG = new Object();
    static final int CAROUSEL_STATE_TAG_KEY = 0x5F170001;
    private static final ConcurrentHashMap<String, Integer> SWATCH_CACHE = new ConcurrentHashMap<>();

    private static final class TileViews {
        final LinearLayout tile;
        final View swatch;
        final TextView label;
        final int swatchColor;

        TileViews(LinearLayout tile, View swatch, TextView label, int swatchColor) {
            this.tile = tile;
            this.swatch = swatch;
            this.label = label;
            this.swatchColor = swatchColor;
        }
    }

    private static final class CarouselState {
        final Map<String, TileViews> tilesById = new HashMap<>();
        String selectedId;
    }

    private LocketFilmStyle() {}

    /** Built-in styles followed by the imported ones. */
    public static Preset[] presets() {
        Preset[] imported = LocketLutStore.presets();
        if (imported.length == 0) {
            return PRESETS;
        }
        Preset[] all = Arrays.copyOf(PRESETS, PRESETS.length + imported.length);
        System.arraycopy(imported, 0, all, PRESETS.length, imported.length);
        return all;
    }

    private static Preset find(String id) {
        if (id == null) {
            return null;
        }
        for (Preset preset : id.startsWith(LocketLutStore.ID_PREFIX) ? LocketLutStore.presets() : PRESETS) {
            if (preset.id.equals(id)) {
                return preset;
            }
        }
        return null;
    }

    public static Preset presetFor(String id) {
        Preset preset = find(id);
        return preset != null ? preset : PRESETS[0];
    }

    public static boolean isValidId(String id) {
        return find(id) != null;
    }

    public static String labelFor(String id) {
        return presetFor(id).label;
    }

    public static String localizedLabelFor(String id) {
        return presetFor(id).localizedLabel();
    }

    private static String categoryLabelId(String category) {
        if ("Digital".equals(category)) {
            return "locket.digital";
        }
        if ("Film".equals(category)) {
            return "locket.film";
        }
        if ("Instant".equals(category)) {
            return "locket.instant";
        }
        if ("Special".equals(category)) {
            return "locket.special";
        }
        if ("Mono".equals(category)) {
            return "locket.black_and_white";
        }
        if (LocketLutStore.CATEGORY.equals(category)) {
            return "locket.imported";
        }
        return category;
    }

    /**
     * Applies one preset to a single pixel. Delegates pure math to
     * {@link LocketFilmProcessor#applyToPixel}.
     */
    public static int[] applyToPixel(Preset preset, int r, int g, int b, int x, int y, int width, int height) {
        return LocketFilmProcessor.applyToPixel(preset, r, g, b, x, y, width, height);
    }

    static double[] gradePixel(Preset preset, double r255, double g255, double b255) {
        return LocketFilmProcessor.gradePixel(preset, r255, g255, b255);
    }

    static double applyToneCurve(double[] tones, double[] positions, double value) {
        return LocketFilmProcessor.applyToneCurve(tones, positions, value);
    }

    /**
     * Composes the preset's linear grade (warmth → saturation →
     * contrast/brightness/fade) into one 4x5 ColorMatrix.
     */
    public static float[] buildColorMatrix(Preset preset) {
        return LocketFilmProcessor.buildColorMatrix(preset);
    }

    static float[] multiply4x5(float[] a, float[] b) {
        return LocketFilmProcessor.multiply4x5(a, b);
    }

    static Bitmap noiseTile() {
        return LocketFilmProcessor.noiseTile();
    }

    /**
     * Applies the preset to a software copy of the bitmap. The input bitmap is
     * left untouched.
     */
    public static Bitmap apply(Bitmap bitmap, String presetId) {
        Preset preset = presetFor(presetId);
        if (bitmap == null || preset == PRESETS[0] || bitmap.isRecycled()) {
            return bitmap;
        }
        return LocketFilmProcessor.applyPreset(bitmap, preset);
    }

    static int[] sharpenPixels(int[] src, int width, int height, double radius, double amount) {
        return LocketFilmProcessor.sharpenPixels(src, width, height, radius, amount);
    }

    static float[] warpSamplePos(double fx, double fy, int width, int height, double barrel, double fisheyeK) {
        return LocketFilmProcessor.warpSamplePos(fx, fy, width, height, barrel, fisheyeK);
    }

    static void blurMixPixelsInPlace(int[] orig, int[] blur, int width, int height, Preset preset) {
        LocketFilmProcessor.blurMixPixelsInPlace(orig, blur, width, height, preset);
    }

    // ------------------------------------------------------------------
    // Live-preview hint: translucent tint + vignette over the preview.
    // ------------------------------------------------------------------

    /**
     * Translucent preview tint color for a preset (0 alpha for Original)
     * so the tests can pin the warm/cool mapping without a Canvas.
     */
    public static int previewTintColor(Preset preset) {
        if (preset == null || ORIGINAL_ID.equals(preset.id)) {
            return 0;
        }
        int alpha = Math.max(0, Math.min(255, (int) (64 + Math.abs(preset.warmth) * 54)));
        if (preset.warmth > 0.15) {
            return (alpha << 24) | (255 << 16) | (166 << 8) | 74;
        }
        if (preset.warmth < -0.15) {
            return (alpha << 24) | (128 << 16) | (174 << 8) | 255;
        }
        if (preset.saturation == 0) {
            return (72 << 24) | (128 << 16) | (128 << 8) | 128;
        }
        return (40 << 24) | (205 << 16) | (205 << 8) | 205;
    }

    static int swatchColorFor(Preset preset) {
        if (preset == null) {
            return 0xFF808080;
        }
        if (LocketLutStore.isLut(preset)) {
            // Reading the table just for a dot would stall the list.
            return 0xFF8E7CC3;
        }
        Integer cached = SWATCH_CACHE.get(preset.id);
        if (cached != null) {
            return cached;
        }
        int[] rgb = applyToPixel(preset, 200, 160, 120, 50, 50, 100, 100);
        int argb = 0xFF000000 | ((rgb[0] & 0xFF) << 16) | ((rgb[1] & 0xFF) << 8) | (rgb[2] & 0xFF);
        SWATCH_CACHE.putIfAbsent(preset.id, argb);
        return argb;
    }

    static int swatchCacheSizeForTest() {
        return SWATCH_CACHE.size();
    }

    static void clearSwatchCacheForTest() {
        SWATCH_CACHE.clear();
    }

    /**
     * Toggles the bottom carousel strip of film styles.
     */
    public static void toggleCarousel(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof FrameLayout)) {
            return;
        }
        FrameLayout decor = (FrameLayout) decorView;
        View existing = decor.findViewWithTag(CAROUSEL_TAG);
        if (existing != null) {
            if (existing.getParent() instanceof ViewGroup) {
                ((ViewGroup) existing.getParent()).removeView(existing);
            }
            syncFilmButtonVisual(activity, decor, false);
            return;
        }
        TintView tint = (TintView) decor.findViewWithTag(TAG);
        if (tint == null || !tint.hasCachedPreviewRect) {
            return;
        }
        LinearLayout carousel = createCarouselView(activity);
        carousel.setTag(CAROUSEL_TAG);
        decor.addView(carousel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.LEFT | Gravity.BOTTOM));
        tint.positionCarousel(carousel, tint.cachedPreviewRect);
        syncFilmButtonVisual(activity, decor, true);
        LocketLogger.d("LocketFilmStyle", "Carousel opened");
    }

    private static LinearLayout createCarouselView(Activity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.HORIZONTAL);
        column.setGravity(Gravity.CENTER_VERTICAL);
        column.setBackground(LocketUiKit.roundedRect(0xB3000000, LocketUiKit.dp(density, 16), 0, 0));
        column.setClipToOutline(true);
        int padding = LocketUiKit.dp(density, 4);
        column.setPadding(padding, padding, padding, padding);

        HorizontalScrollView scroller = new HorizontalScrollView(activity);
        scroller.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(activity);
        row.setTag(CAROUSEL_ROW_TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        scroller.addView(row);
        column.addView(scroller, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        populateCarouselTiles(activity, row);

        int touchPx = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);
        TextView more = new TextView(activity);
        more.setText(LocketStrings.t("locket.more"));
        more.setTextColor(LocketUiKit.COLOR_ACCENT);
        more.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        more.setTypeface(LocketFonts.brandSemiBold(activity));
        more.setGravity(Gravity.CENTER);
        more.setMinimumHeight(touchPx);
        more.setMinimumWidth(touchPx);
        more.setPaddingRelative(LocketUiKit.dp(density, 14), LocketUiKit.dp(density, 8),
                LocketUiKit.dp(density, 14), LocketUiKit.dp(density, 8));
        more.setBackground(LocketUiKit.rippleBackground(null, LocketUiKit.dp(density, 12), LocketUiKit.COLOR_RIPPLE));
        more.setClickable(true);
        more.setFocusable(true);
        more.setContentDescription(LocketStrings.t("locket.browse_all_camera_styles"));
        LocketUiKit.setButtonRole(more);
        more.setOnClickListener(v -> showGroupedSheet(activity));
        column.addView(more, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, touchPx));
        return column;
    }

    private static void populateCarouselTiles(Activity activity, LinearLayout row) {
        row.removeAllViews();
        float density = activity.getResources().getDisplayMetrics().density;
        String selectedId = LocketSettings.getCameraFilmStyle();
        CarouselState state = new CarouselState();
        state.selectedId = selectedId;
        row.setTag(CAROUSEL_STATE_TAG_KEY, state);

        int tileRadius = LocketUiKit.dp(density, 12);
        int swatchPx = LocketUiKit.dp(density, 40);
        int tileWidthPx = LocketUiKit.dp(density, 72);
        int minHeightPx = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);

        for (Preset preset : presets()) {
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            tile.setMinimumHeight(minHeightPx);
            tile.setMinimumWidth(minHeightPx);
            tile.setPaddingRelative(LocketUiKit.dp(density, 6), LocketUiKit.dp(density, 4),
                    LocketUiKit.dp(density, 6), LocketUiKit.dp(density, 4));
            tile.setBackground(LocketUiKit.rippleBackground(null, tileRadius, LocketUiKit.COLOR_RIPPLE));
            tile.setClickable(true);
            tile.setFocusable(true);
            tile.setContentDescription(preset.localizedLabel());

            int swatchArgb = swatchColorFor(preset);
            View swatch = new View(activity);
            swatch.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(swatchPx, swatchPx);
            tile.addView(swatch, swatchParams);

            TextView label = new TextView(activity);
            label.setText(preset.localizedLabel());
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            label.setSingleLine(true);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            label.setGravity(Gravity.CENTER);
            label.setWidth(tileWidthPx);
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams labelLp =
                    new LinearLayout.LayoutParams(tileWidthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
            labelLp.topMargin = LocketUiKit.dp(density, 4);
            tile.addView(label, labelLp);

            TileViews tv = new TileViews(tile, swatch, label, swatchArgb);
            boolean selected = preset.id.equals(selectedId);
            applyTileSelectedVisual(activity, tv, selected, density);
            state.tilesById.put(preset.id, tv);

            tile.setOnClickListener(v -> {
                applyStyleFromPicker(activity, preset.id);
                updateCarouselSelection(activity, row, preset.id, density);
            });
            row.addView(tile);
        }
    }

    private static void applyTileSelectedVisual(Context context, TileViews tv, boolean selected, float density) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(tv.swatchColor);
        circle.setStroke(Math.max(1, LocketUiKit.dp(density, selected ? 2.5f : 1f)),
                selected ? LocketUiKit.COLOR_ACCENT : 0x55FFFFFF);
        tv.swatch.setBackground(circle);
        tv.label.setTextColor(selected ? LocketUiKit.COLOR_ACCENT : LocketUiKit.COLOR_TEXT_PRIMARY);
        tv.label.setTypeface(selected ? LocketFonts.brandSemiBold(context) : LocketFonts.brandRegular(context));
        LocketUiKit.setSelectedState(tv.tile, selected);
    }

    private static void updateCarouselSelection(Context context, LinearLayout row,
            String newSelectedId, float density) {
        if (row == null) {
            return;
        }
        Object rawState = row.getTag(CAROUSEL_STATE_TAG_KEY);
        if (!(rawState instanceof CarouselState)) {
            return;
        }
        CarouselState state = (CarouselState) rawState;
        if (newSelectedId != null && newSelectedId.equals(state.selectedId)) {
            return;
        }
        if (state.selectedId != null) {
            TileViews oldTile = state.tilesById.get(state.selectedId);
            if (oldTile != null) {
                applyTileSelectedVisual(context, oldTile, false, density);
            }
        }
        state.selectedId = newSelectedId;
        if (newSelectedId != null) {
            TileViews newTile = state.tilesById.get(newSelectedId);
            if (newTile != null) {
                applyTileSelectedVisual(context, newTile, true, density);
            }
        }
    }

    private static void applyStyleFromPicker(Activity activity, String presetId) {
        if (activity == null) {
            return;
        }
        LocketSettings.setCameraFilmStyle(activity, presetId);
        LocketPreferences.flush(activity);
        LocketLogger.d("LocketFilmStyle", "Selected film style: " + presetId);
        if (!LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        View tint = decor.findViewWithTag(TAG);
        refreshPreviewTint(tint);
        boolean carouselOpen = decor.findViewWithTag(CAROUSEL_TAG) != null;
        syncFilmButtonVisual(activity, decor, carouselOpen);
        if (carouselOpen) {
            View rowView = decor.findViewWithTag(CAROUSEL_ROW_TAG);
            if (rowView instanceof LinearLayout) {
                float density = activity.getResources().getDisplayMetrics().density;
                updateCarouselSelection(activity, (LinearLayout) rowView, presetId, density);
            }
        }
    }

    private static void syncFilmButtonVisual(Activity activity, View decor, boolean carouselOpen) {
        View button = decor.findViewWithTag(BUTTON_TAG);
        if (button instanceof ImageView) {
            float density = activity.getResources().getDisplayMetrics().density;
            updateButtonStyle(activity, (ImageView) button, LocketSettings.isCameraFilmStyleActive(),
                    carouselOpen, density);
        }
    }

    /**
     * Full grouped sheet (Digital / Film / Instant / Special + Original).
     */
    public static void showGroupedSheet(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPaddingRelative(LocketUiKit.dp(density, 20), LocketUiKit.dp(density, 20),
                LocketUiKit.dp(density, 20), LocketUiKit.dp(density, 16));

        TextView title = new TextView(activity);
        title.setText(LocketStrings.t("locket.camera_style"));
        title.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        title.setTypeface(LocketFonts.brandBold(activity));
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LocketUiKit.setHeadingRole(title);
        body.addView(title);

        final Dialog[] dialogRef = new Dialog[1];
        String selectedId = LocketSettings.getCameraFilmStyle();

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = LocketUiKit.dp(density, 12);
        listLp.bottomMargin = LocketUiKit.dp(density, 12);
        body.addView(list, listLp);

        addSheetRow(activity, list, PRESETS[0], selectedId, density, () -> {
            applyStyleFromPicker(activity, PRESETS[0].id);
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
        });
        for (String category : new String[] {"Digital", "Film", "Instant", "Special", "Mono", LocketLutStore.CATEGORY}) {
            if (LocketLutStore.CATEGORY.equals(category) && LocketLutStore.presets().length == 0) {
                continue;
            }
            TextView header = new TextView(activity);
            header.setText(LocketStrings.t(categoryLabelId(category)).toUpperCase(Locale.ROOT));
            header.setTextColor(LocketUiKit.COLOR_ACCENT);
            header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            header.setTypeface(LocketFonts.brandSemiBold(activity));
            header.setLetterSpacing(0.08f);
            header.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            header.setPaddingRelative(LocketUiKit.dp(density, 4), LocketUiKit.dp(density, 14),
                    LocketUiKit.dp(density, 4), LocketUiKit.dp(density, 6));
            LocketUiKit.setHeadingRole(header);
            list.addView(header);
            for (Preset preset : presets()) {
                if (category.equals(preset.category)) {
                    View row = addSheetRow(activity, list, preset, selectedId, density, () -> {
                        applyStyleFromPicker(activity, preset.id);
                        if (dialogRef[0] != null) {
                            dialogRef[0].dismiss();
                        }
                    });
                    if (LocketLutStore.isLut(preset)) {
                        row.setOnLongClickListener(v -> {
                            confirmRemoveLut(activity, preset, dialogRef[0]);
                            return true;
                        });
                    }
                }
            }
        }

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        TextView importBtn = LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.import_lut"),
                LocketUiKit.BUTTON_TEXT_SECONDARY, () -> LocketLutStore.pick(activity, () -> {
                    refreshCarousel(activity);
                    if (dialogRef[0] != null) {
                        dialogRef[0].dismiss();
                    }
                    showGroupedSheet(activity);
                }));
        footer.addView(importBtn);
        TextView closeBtn = LocketUiKit.buildModalButton(activity, LocketStrings.t("locket.close"), LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
        });
        footer.addView(closeBtn);
        body.addView(footer);

        Dialog dialog = LocketUiKit.createDarkDialog(activity, body, true);
        dialogRef[0] = dialog;
        LocketUiKit.showIfAlive(activity, dialog);
    }

    private static void confirmRemoveLut(Activity activity, Preset preset, Dialog sheet) {
        LocketUiKit.showConfirmDialog(activity, LocketStrings.t("locket.remove_lut"), preset.label,
                LocketStrings.t("locket.remove"), true, () -> {
                    if (preset.id.equals(LocketSettings.getCameraFilmStyle())) {
                        applyStyleFromPicker(activity, ORIGINAL_ID);
                    }
                    LocketLutStore.remove(preset);
                    refreshCarousel(activity);
                    if (sheet != null) {
                        sheet.dismiss();
                    }
                    showGroupedSheet(activity);
                });
    }

    private static void refreshCarousel(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        View row = decor == null ? null : decor.findViewWithTag(CAROUSEL_ROW_TAG);
        if (row instanceof LinearLayout) {
            populateCarouselTiles(activity, (LinearLayout) row);
        }
    }

    private static View addSheetRow(Activity activity, LinearLayout column, Preset preset, String selectedId,
            float density, Runnable onClick) {
        boolean isSelected = preset.id.equals(selectedId);
        int rowRadius = LocketUiKit.dp(density, 12);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP));
        row.setPaddingRelative(LocketUiKit.dp(density, 10), LocketUiKit.dp(density, 10),
                LocketUiKit.dp(density, 10), LocketUiKit.dp(density, 10));
        Drawable fill = isSelected ? LocketUiKit.roundedRect(LocketUiKit.COLOR_ACCENT_TINT, rowRadius) : null;
        row.setBackground(LocketUiKit.rippleBackground(fill, rowRadius, LocketUiKit.COLOR_RIPPLE));
        row.setClickable(true);
        row.setFocusable(true);
        row.setTag(preset);

        View swatch = new View(activity);
        GradientDrawable swatchBg = new GradientDrawable();
        swatchBg.setShape(GradientDrawable.OVAL);
        swatchBg.setColor(swatchColorFor(preset));
        swatchBg.setStroke(LocketUiKit.dp(density, 1), 0x44FFFFFF);
        swatch.setBackground(swatchBg);
        swatch.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int swatchPx = LocketUiKit.dp(density, 22);
        LinearLayout.LayoutParams swatchLp = new LinearLayout.LayoutParams(swatchPx, swatchPx);
        swatchLp.setMarginEnd(LocketUiKit.dp(density, 12));
        row.addView(swatch, swatchLp);

        TextView label = new TextView(activity);
        label.setText(preset.localizedLabel());
        label.setTextColor(isSelected ? LocketUiKit.COLOR_ACCENT : LocketUiKit.COLOR_TEXT_PRIMARY);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        label.setTypeface(isSelected ? LocketFonts.brandSemiBold(activity) : LocketFonts.brandRegular(activity));
        label.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView check = new ImageView(activity);
        check.setImageDrawable(LocketUiKit.checkmarkDrawable(activity, LocketUiKit.COLOR_ACCENT));
        check.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        check.setVisibility(isSelected ? View.VISIBLE : View.INVISIBLE);
        check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int checkPx = LocketUiKit.dp(density, 20);
        LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(checkPx, checkPx);
        checkLp.setMarginStart(LocketUiKit.dp(density, 10));
        row.addView(check, checkLp);

        row.setContentDescription(preset.localizedLabel());
        LocketUiKit.setSelectedState(row, isSelected);
        row.setOnClickListener(v -> {
            if (onClick != null) {
                onClick.run();
            }
        });
        column.addView(
                row,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    public static void applyPreviewTint(Activity activity) {
        // The overlay is added whenever the patch is present (even with
        // Original selected) so its left button can open the style list.
        // The tint itself only draws while a style is active.
        if (activity == null
                || activity.isFinishing()
                || activity.isDestroyed()
                || activity.getWindow() == null
                || !LocketSettings.CAMERA_FILM_STYLE.isApplied()) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof FrameLayout)) {
            return;
        }
        FrameLayout decor = (FrameLayout) decorView;
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (decor.findViewWithTag(TAG) == null) {
                TintView tint = new TintView(activity);
                tint.setTag(TAG);
                decor.addView(
                        tint,
                        new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            if (decor.findViewWithTag(BUTTON_TAG) == null) {
                ImageView button = createFilmButton(activity);
                button.setVisibility(View.GONE);
                decor.addView(button, filmButtonParams(activity));
                if (!LocketSettings.FILM_TOOLTIP_SHOWN.get()) {
                    LocketSettings.FILM_TOOLTIP_SHOWN.set(activity, true);
                    Toast.makeText(activity, LocketStrings.t("locket.pick_a_camera_style"), Toast.LENGTH_LONG)
                            .show();
                }
            }
        });
    }

    /** Accessible 48dp ImageView trigger using a crisp Canvas chevron icon. */
    private static ImageView createFilmButton(Activity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        int touchPx = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);
        ImageView button = new ImageView(activity);
        button.setTag(BUTTON_TAG);
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setMinimumWidth(touchPx);
        button.setMinimumHeight(touchPx);
        button.setClickable(true);
        button.setFocusable(true);
        LocketUiKit.setButtonRole(button);
        updateButtonStyle(activity, button, LocketSettings.isCameraFilmStyleActive(), false, density);
        button.setOnClickListener(view -> {
            LocketLogger.d("LocketFilmStyle", "Film button tapped");
            toggleCarousel(activity);
        });
        return button;
    }

    private static FrameLayout.LayoutParams filmButtonParams(Activity activity) {
        // Initial placement only: the TintView repositions the button
        // into the preview's bottom-start corner on layout (see
        // syncFilmButtonVisibility), following the live preview rect.
        float density = activity.getResources().getDisplayMetrics().density;
        int touchPx = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(touchPx, touchPx, Gravity.START | Gravity.TOP);
        params.setMarginStart(LocketUiKit.dp(density, 12));
        params.topMargin = LocketUiKit.dp(density, 12);
        return params;
    }

    private static void updateButtonStyle(Context context, ImageView button, boolean active,
            boolean carouselOpen, float density) {
        int touchPx = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);
        int visualPx = LocketUiKit.dp(density, LocketViewfinderDrawer.BTN_SIZE_DP);
        int accentOrWhite = active ? LocketUiKit.COLOR_ACCENT : LocketUiKit.COLOR_TEXT_PRIMARY;
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(LocketViewfinderDrawer.COLOR_DRAWER_BG_COLLAPSED);
        button.setBackground(LocketUiKit.createInsetTouchTarget(circle, visualPx, touchPx));
        button.setImageDrawable(LocketUiKit.upDownChevronDrawable(context, accentOrWhite, !carouselOpen));
        String currentLabel = localizedLabelFor(LocketSettings.getCameraFilmStyle());
        button.setContentDescription(
                carouselOpen
                        ? LocketStrings.t("locket.close_camera_style_picker_current_style_s", currentLabel)
                        : LocketStrings.t("locket.camera_style_s_tap_to_open_style_picker", currentLabel));
    }

    static boolean hasFisheyeRenderEffectHandles() {
        TintView.ensureRenderEffectReflection();
        return TintView.hasRenderEffectHandles();
    }

    static int desiredButtonVisibility(boolean hasPreview, boolean buttonEnabled) {
        return hasPreview && buttonEnabled ? View.VISIBLE : View.GONE;
    }

    static boolean shouldInvalidateTint(boolean shouldDraw, boolean lastDrawnActive,
            boolean rectChanged, boolean styleChanged) {
        return (shouldDraw || lastDrawnActive) && (rectChanged || styleChanged || shouldDraw != lastDrawnActive);
    }

    static boolean shouldUpdateButtonLayoutParams(int desiredVisibility, int currentGravity, int expectedGravity,
            int currentStartMargin, int currentTopMargin, int targetStartMargin, int targetTopMargin) {
        if (desiredVisibility != View.VISIBLE) {
            return false;
        }
        return currentGravity != expectedGravity
                || currentStartMargin != targetStartMargin
                || currentTopMargin != targetTopMargin;
    }

    /** Color matrix for the live preview of a black-and-white preset. */
    static float[] grayMatrix(Preset preset) {
        float contrast = (float) preset.contrast;
        float offset = 127.5f * (1f - contrast) + (float) preset.brightness;
        float[] row = {0.2126f * contrast, 0.7152f * contrast, 0.0722f * contrast, 0f, offset};
        float[] matrix = new float[20];
        for (int i = 0; i < 3; i++) {
            System.arraycopy(row, 0, matrix, i * 5, 5);
        }
        matrix[18] = 1f;
        return matrix;
    }

    /** Re-reads the style and button settings right away. */
    public static void refreshPreviewTint(View tint) {
        if (tint instanceof TintView) {
            TintView view = (TintView) tint;
            view.lastButtonStyleId = null;
            view.syncPreviewLayout();
        }
    }

    private static final class TintView extends View {
        private static volatile boolean reflectionInitialized;
        private static ReflectConstructor runtimeShaderCtor;
        private static ReflectMethod setUniform1fMethod;
        private static ReflectMethod setUniform2fMethod;
        private static ReflectMethod createRuntimeShaderEffectMethod;
        private static ReflectMethod setRenderEffectMethod;

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix grainMatrix = new Matrix();
        private final Rect cachedShaderRect = new Rect();
        private final Rect cachedPreviewRect = new Rect();
        private final Rect scratchPreviewRect = new Rect();
        private final LocketPreviewTracker tracker = new LocketPreviewTracker(this, this::syncPreviewLayout);
        private String lastButtonStyleId;
        private String lastDrawnStyleId;
        private boolean lastDrawnActive;
        private boolean hasCachedPreviewRect;
        private View lastPreviewView;
        private View tintHost;
        private final Drawable filmTint = new Drawable() {
            @Override
            public void draw(Canvas canvas) {
                drawFilmTint(canvas, getBounds());
            }

            @Override
            public void setAlpha(int alpha) {}

            @Override
            public void setColorFilter(ColorFilter colorFilter) {}

            @Override
            public int getOpacity() {
                return android.graphics.PixelFormat.TRANSLUCENT;
            }
        };
        private Preset cachedShaderPreset;
        private boolean hasCachedShaderRect;
        private RadialGradient cachedVignetteShader;
        private BitmapShader cachedGrainShader;
        private Object fisheyeShader;
        private boolean fisheyeShaderFailed;
        private View effectTarget;
        private Preset effectPreset;
        private int effectWidth;
        private int effectHeight;
        private Object cachedRenderEffect;
        private boolean effectApplied;

        TintView(Context context) {
            super(context);
            // Non-clickable so touches fall through to the preview and
            // to the real FILM button sibling added above this view.
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            tracker.attach();
        }

        @Override
        protected void onDetachedFromWindow() {
            tracker.detach();
            attachFilmTint(null);
            if (effectApplied && effectTarget != null) {
                setRenderEffectReflective(effectTarget, null);
            }
            effectApplied = false;
            effectTarget = null;
            effectPreset = null;
            effectWidth = 0;
            effectHeight = 0;
            cachedRenderEffect = null;
            lastPreviewView = null;
            hasCachedPreviewRect = false;
            super.onDetachedFromWindow();
        }

        private void syncPreviewLayout() {
            lastPreviewView = tracker.view();
            Rect preview = getWidth() > 0 && tracker.area(scratchPreviewRect) ? scratchPreviewRect : null;
            boolean hasPreview = preview != null;
            boolean rectChanged =
                    hasPreview != hasCachedPreviewRect || (hasPreview && !cachedPreviewRect.equals(preview));
            if (hasPreview) {
                cachedPreviewRect.set(preview);
            }
            hasCachedPreviewRect = hasPreview;
            Rect activePreview = hasPreview ? cachedPreviewRect : null;
            syncFilmButtonVisibility(activePreview);
            if (!hasPreview || !LocketSettings.FILM_BUTTON_ENABLED.get()) {
                closeCarousel();
            } else {
                View strip = ((ViewGroup) getParent()).findViewWithTag(CAROUSEL_TAG);
                if (strip != null) {
                    positionCarousel(strip, activePreview);
                }
            }
            syncFisheyeRenderEffect();
            boolean active = LocketSettings.isCameraFilmStyleActive();
            String currentStyleId = active ? LocketSettings.getCameraFilmStyle() : ORIGINAL_ID;
            boolean styleChanged = !currentStyleId.equals(lastDrawnStyleId);
            boolean shouldDraw = active && hasPreview;
            attachFilmTint(shouldDraw ? lastPreviewView : null);
            if (tintHost != null) {
                filmTint.setBounds(0, 0, tintHost.getWidth(), tintHost.getHeight());
            }
            if (shouldInvalidateTint(shouldDraw, lastDrawnActive, rectChanged, styleChanged)) {
                filmTint.invalidateSelf();
            }
            lastDrawnActive = shouldDraw;
            lastDrawnStyleId = currentStyleId;
        }

        // The camera host inherits the viewfinder clip and is composited below its Compose controls.
        private void attachFilmTint(View host) {
            if (tintHost == host) {
                return;
            }
            if (tintHost != null) {
                tintHost.getOverlay().remove(filmTint);
            }
            tintHost = host;
            if (host != null) {
                filmTint.setBounds(0, 0, host.getWidth(), host.getHeight());
                host.getOverlay().add(filmTint);
            }
        }

        private void positionCarousel(View strip, Rect preview) {
            float density = getResources().getDisplayMetrics().density;
            int inset = LocketUiKit.dp(density, 12);
            int width = Math.max(1, preview.width() - 2 * inset);
            int left = preview.left + inset;
            int bottom = getHeight() - preview.bottom + inset + LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) strip.getLayoutParams();
            if (params.width != width || params.leftMargin != left || params.bottomMargin != bottom) {
                params.width = width;
                params.leftMargin = left;
                params.bottomMargin = bottom;
                strip.setLayoutParams(params);
            }
        }

        private void ensureShadersFor(Preset preset, Rect preview) {
            if (preset == cachedShaderPreset && hasCachedShaderRect && cachedShaderRect.equals(preview)) {
                return;
            }
            cachedShaderPreset = preset;
            cachedShaderRect.set(preview);
            hasCachedShaderRect = true;
            if (preset.vignette > 0) {
                float radius = Math.max(preview.width(), preview.height()) * 0.75f;
                int edgeAlpha = (int) (preset.vignette * 190);
                cachedVignetteShader = radius > 0f
                        ? new RadialGradient(preview.centerX(), preview.centerY(), radius, 0x00000000,
                                (edgeAlpha << 24), Shader.TileMode.CLAMP)
                        : null;
            } else {
                cachedVignetteShader = null;
            }
            if (preset.grain > 0) {
                grainMatrix.setTranslate(preview.left, preview.top);
                cachedGrainShader = new BitmapShader(noiseTile(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
                cachedGrainShader.setLocalMatrix(grainMatrix);
            } else {
                cachedGrainShader = null;
            }
        }

        private void drawFilmTint(Canvas canvas, Rect preview) {
            Preset preset = presetFor(LocketSettings.getCameraFilmStyle());
            paint.setShader(null);
            // Faded presets lift the blacks: white wash over the preview.
            if (preset.fade > 0) {
                paint.setColor(((int) (preset.fade * 110) << 24) | 0xFFFFFF);
                canvas.drawRect(preview, paint);
            }
            boolean gray = effectApplied && preset.saturation == 0;
            int color = gray ? 0 : previewTintColor(preset);
            if ((color >>> 24) > 0) {
                paint.setColor(color);
                canvas.drawRect(preview, paint);
            }
            if (preset.vignette > 0 || preset.grain > 0) {
                ensureShadersFor(preset, preview);
                if (cachedVignetteShader != null) {
                    paint.setShader(cachedVignetteShader);
                    canvas.drawRect(preview, paint);
                    paint.setShader(null);
                }
                if (cachedGrainShader != null) {
                    paint.setShader(cachedGrainShader);
                    paint.setAlpha(Math.min(130, (int) (preset.grain * 3.0)));
                    canvas.drawRect(preview, paint);
                    paint.setShader(null);
                    paint.setAlpha(255);
                }
            }
        }

        /**
         * Shows the real FILM button only while a camera preview is on
         * screen, pinned to the preview's bottom-left corner (inside the
         * viewfinder, clear of the shutter row and mode pill).
         */
        private void syncFilmButtonVisibility(Rect preview) {
            if (!(getParent() instanceof ViewGroup)) {
                return;
            }
            View button = ((ViewGroup) getParent()).findViewWithTag(BUTTON_TAG);
            if (button == null) {
                return;
            }
            int desired = desiredButtonVisibility(preview != null,
                    !LocketSettings.isPaused() && LocketSettings.FILM_BUTTON_ENABLED.get());
            if (button.getVisibility() != desired) {
                button.setVisibility(desired);
            }
            if (desired != View.VISIBLE || preview == null) {
                return;
            }
            if (button.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                float density = getResources().getDisplayMetrics().density;
                int margin = LocketUiKit.dp(density, 12);
                int size = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);
                FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) button.getLayoutParams();
                boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                int start = rtl ? Math.max(0, getWidth() - preview.right + margin) : preview.left + margin;
                int top = preview.bottom - margin - size;
                int expectedGravity = Gravity.START | Gravity.TOP;
                if (shouldUpdateButtonLayoutParams(desired, params.gravity, expectedGravity, params.getMarginStart(),
                        params.topMargin, start, top)) {
                    params.gravity = expectedGravity;
                    params.setMarginStart(start);
                    params.topMargin = top;
                    params.setMarginEnd(0);
                    params.bottomMargin = 0;
                    button.setLayoutParams(params);
                }
            }
            String currentStyleId = LocketSettings.getCameraFilmStyle();
            if (button instanceof ImageView && !currentStyleId.equals(lastButtonStyleId)) {
                lastButtonStyleId = currentStyleId;
                boolean active = LocketSettings.isCameraFilmStyleActive();
                float density = getResources().getDisplayMetrics().density;
                boolean carouselOpen = ((ViewGroup) getParent()).findViewWithTag(CAROUSEL_TAG) != null;
                updateButtonStyle(getContext(), (ImageView) button, active, carouselOpen, density);
            }
        }

        /**
         * Live Fisheye geometry on API 33+ via a RuntimeShader
         * RenderEffect on the stock preview TextureView (based on
         * Dino's private locketwidget research): applies immediately when the style
         * changes, with no surface-provider interposition. On older
         * API levels the GLES surface warp in LocketPreviewWarp is the
         * fallback, so this is a no-op there.
         */
        private void syncFisheyeRenderEffect() {
            View target = lastPreviewView;
            Preset preset = presetFor(LocketSettings.getCameraFilmStyle());
            boolean texture = hasTexture(target);
            boolean gray = Build.VERSION.SDK_INT >= 31 && preset.saturation == 0 && texture;
            boolean fisheye = Build.VERSION.SDK_INT >= 33 && !fisheyeShaderFailed && texture
                    && "fisheye".equals(preset.id);
            boolean want = target != null && LocketSettings.isCameraFilmStyleActive() && (gray || fisheye);
            if (!want) {
                if (effectApplied && effectTarget != null) {
                    setRenderEffectReflective(effectTarget, null);
                    effectApplied = false;
                    effectTarget = null;
                    effectPreset = null;
                    effectWidth = 0;
                    effectHeight = 0;
                    cachedRenderEffect = null;
                }
                return;
            }
            int width = target.getWidth();
            int height = target.getHeight();
            if (width == 0 || height == 0) {
                return;
            }
            if (effectApplied
                    && target == effectTarget
                    && preset == effectPreset
                    && width == effectWidth
                    && height == effectHeight) {
                return;
            }
            if (effectApplied && effectTarget != null && effectTarget != target) {
                setRenderEffectReflective(effectTarget, null);
                effectApplied = false;
            }
            ensureRenderEffectReflection();
            if (gray) {
                Object effect = grayEffect(preset);
                setRenderEffectReflective(target, effect);
                effectTarget = target;
                effectPreset = preset;
                effectWidth = width;
                effectHeight = height;
                cachedRenderEffect = null;
                effectApplied = true;
                return;
            }
            if (!hasRenderEffectHandles()) {
                fisheyeShaderFailed = true;
                return;
            }
            try {
                if (cachedRenderEffect == null
                        || preset != effectPreset
                        || width != effectWidth
                        || height != effectHeight) {
                    if (fisheyeShader == null) {
                        fisheyeShader = runtimeShaderCtor.newInstance(FISHEYE_AGSL);
                    }
                    setUniform1fMethod.invoke(fisheyeShader, "uK", (float) preset.fisheyeK);
                    setUniform1fMethod.invoke(fisheyeShader, "uCA", (float) preset.ca);
                    setUniform2fMethod.invoke(fisheyeShader, "uSize", (float) width, (float) height);
                    cachedRenderEffect = createRuntimeShaderEffectMethod.invoke(null, fisheyeShader, "uInput");
                    effectPreset = preset;
                    effectWidth = width;
                    effectHeight = height;
                }
                setRenderEffectReflective(target, cachedRenderEffect);
                effectTarget = target;
                effectApplied = true;
            } catch (Throwable error) {
                fisheyeShaderFailed = true;
                LocketLogger.w("LocketFilmStyle", "Fisheye RenderEffect failed", error);
                setRenderEffectReflective(target, null);
                effectApplied = false;
                effectTarget = null;
                cachedRenderEffect = null;
            }
        }

        /** A SurfaceView is drawn outside the app's window, where effects cannot reach it. */
        private static boolean hasTexture(View view) {
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (hasTexture(group.getChildAt(i))) {
                        return true;
                    }
                }
            }
            return view instanceof TextureView;
        }

        private static Object grayEffect(Preset preset) {
            try {
                return Reflect.method(Reflect.loadClass("android.graphics.RenderEffect"), "createColorFilterEffect", ColorFilter.class)
                        .invoke(null, new ColorMatrixColorFilter(grayMatrix(preset)));
            } catch (Throwable error) {
                LocketLogger.w("LocketFilmStyle", "Gray preview unavailable", error);
                return null;
            }
        }

        private static boolean hasRenderEffectHandles() {
            return runtimeShaderCtor != null
                    && setUniform1fMethod != null
                    && setUniform2fMethod != null
                    && createRuntimeShaderEffectMethod != null
                    && setRenderEffectMethod != null;
        }

        private static void ensureRenderEffectReflection() {
            if (reflectionInitialized) {
                return;
            }
            synchronized (TintView.class) {
                if (reflectionInitialized) {
                    return;
                }
                try {
                    Class<?> renderEffectClass = Reflect.loadClass("android.graphics.RenderEffect");
                    setRenderEffectMethod = Reflect.method(View.class, "setRenderEffect", renderEffectClass);
                    Class<?> runtimeShaderClass = Reflect.loadClass("android.graphics.RuntimeShader");
                    runtimeShaderCtor = Reflect.constructor(runtimeShaderClass, String.class);
                    setUniform1fMethod = Reflect.method(runtimeShaderClass, "setFloatUniform", String.class, float.class);
                    setUniform2fMethod =
                            Reflect.method(runtimeShaderClass, "setFloatUniform", String.class, float.class, float.class);
                    createRuntimeShaderEffectMethod =
                            Reflect.method(renderEffectClass, "createRuntimeShaderEffect", runtimeShaderClass, String.class);
                } catch (Throwable ignored) {
                    // Older API level than the compile SDK advertises; callers
                    // check cached handles and guard on SDK_INT >= 33.
                } finally {
                    reflectionInitialized = true;
                }
            }
        }

        private static void setRenderEffectReflective(View target, Object effect) {
            ensureRenderEffectReflection();
            ReflectMethod method = setRenderEffectMethod;
            if (method == null) {
                return;
            }
            try {
                method.invoke(target, effect);
            } catch (Throwable ignored) {
                // Older API level than the compile SDK advertises; the
                // caller already guards on SDK_INT >= 33.
            }
        }

        private static final String FISHEYE_AGSL = "uniform shader uInput;\n"
                + "uniform float uK;\n"
                + "uniform float uCA;\n"
                + "uniform vec2 uSize;\n"
                + "vec4 main(vec2 coord) {\n"
                + "  vec2 center = 0.5 * uSize;\n"
                + "  vec2 delta = coord - center;\n"
                + "  float minDim = min(uSize.x, uSize.y);\n"
                + "  vec2 centered = delta / minDim;\n"
                + "  float r2 = 4.0 * dot(centered, centered);\n"
                + "  float k = max(uK, -0.45);\n"
                + "  float scale = (1.0 + k * r2) / (1.0 + 2.0 * k);\n"
                + "  vec2 pos = center + delta * scale;\n"
                + "  vec2 shift = uCA * delta;\n"
                + "  vec2 lo = vec2(0.5);\n"
                + "  vec2 hi = uSize - vec2(0.5);\n"
                + "  vec4 r = uInput.eval(clamp(pos + shift, lo, hi));\n"
                + "  vec4 g = uInput.eval(clamp(pos, lo, hi));\n"
                + "  vec4 b = uInput.eval(clamp(pos - shift, lo, hi));\n"
                + "  return vec4(r.r, g.g, b.b, g.a);\n"
                + "}\n";

        /** The style strip belongs to the camera, not to the photo under review. */
        private void closeCarousel() {
            View strip = getParent() instanceof ViewGroup ? ((ViewGroup) getParent()).findViewWithTag(CAROUSEL_TAG) : null;
            if (strip != null && strip.getParent() instanceof ViewGroup) {
                ((ViewGroup) strip.getParent()).removeView(strip);
                lastButtonStyleId = null;
            }
        }
    }
}
