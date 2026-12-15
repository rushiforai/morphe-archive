package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.os.Build;
import android.graphics.drawable.GradientDrawable;
import android.opengl.GLSurfaceView;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayDeque;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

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

    /** One film preset: color grade + grain + vignette parameters. */
    public static final class Preset {
        public final String id;
        public final String label;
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

        Preset(String id, String label, double saturation, double contrast,
               double brightness, double warmth, double fade, double grain,
               double vignette, int posterizeSteps) {
            this.id = id;
            this.label = label;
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
    };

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
        presetFor("fisheye").tones = new double[]{0, 0.23, 0.50, 0.78, 1};
        presetFor("fisheye").tonePositions = new double[]{0, 0.25, 0.50, 0.75, 1};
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
    }

    public static final Object TINT_TAG = new Object();
    private static final Object TAG = TINT_TAG;
    private static final Object BUTTON_TAG = new Object();
    private static final Object CAROUSEL_TAG = new Object();

    private LocketFilmStyle() {
    }

    public static Preset[] presets() {
        return PRESETS;
    }

    public static Preset presetFor(String id) {
        if (id != null) {
            for (Preset preset : PRESETS) {
                if (preset.id.equals(id)) {
                    return preset;
                }
            }
        }
        return PRESETS[0];
    }

    public static boolean isValidId(String id) {
        if (id == null) {
            return false;
        }
        for (Preset preset : PRESETS) {
            if (preset.id.equals(id)) {
                return true;
            }
        }
        return false;
    }

    public static String labelFor(String id) {
        return presetFor(id).label;
    }

    /**
     * Applies one preset to a single pixel. Pure function over (r,g,b)
     * channels and pixel position; returns packed RGB in an int[3].
     * Grain uses a position hash (x,y) so it is stable per capture size.
     */
    public static int[] applyToPixel(Preset preset, int r, int g, int b,
                                     int x, int y, int width, int height) {
        double[] rgb = gradePixel(preset, r, g, b);
        double red = rgb[0];
        double green = rgb[1];
        double blue = rgb[2];

        // Posterize (non-lofi path; lofi uses its own kernel in apply()).
        if (preset.posterizeSteps > 0 && !"lofi".equals(preset.id)) {
            double levels = preset.posterizeSteps - 1;
            red = Math.round(red / 255.0 * levels) * 255.0 / levels;
            green = Math.round(green / 255.0 * levels) * 255.0 / levels;
            blue = Math.round(blue / 255.0 * levels) * 255.0 / levels;
        }

        // Vignette: recovered smoothstep ramp 0.20 -> 0.72 in short-side
        // units, centered at (0.47, 0.53) for mode 7, else frame center.
        if (preset.vignette > 0 && width > 1 && height > 1) {
            double cx = (preset.colorMode == 7 ? 0.47 : 0.5) * width;
            double cy = (preset.colorMode == 7 ? 0.53 : 0.5) * height;
            double minDim = Math.min(width, height);
            double dx = (x - cx) / minDim;
            double dy = (y - cy) / minDim;
            double radius = Math.sqrt(dx * dx + dy * dy);
            double smooth = smoothstep(0.20, 0.72, radius);
            double factor = 1.0 - preset.vignette * smooth;
            red *= factor;
            green *= factor;
            blue *= factor;
        }

        // Grain: brightness weighting follows the recovered mode families
        // (modes 1/2 highlight-emphasized, 3/5/6 midtone-emphasized,
        // others fade out as brightness rises). Grain size quantizes the
        // hash cell; chroma mixes independent channel noise.
        if (preset.grain > 0) {
            double luma = (0.2126 * clamp(red) + 0.7152 * clamp(green)
                    + 0.0722 * clamp(blue)) / 255.0;
            double weight;
            if (preset.colorMode == 1 || preset.colorMode == 2) {
                weight = 0.25 + 0.75 * smoothstep(0.55, 1.0, luma);
            } else if (preset.colorMode == 3 || preset.colorMode == 5
                    || preset.colorMode == 6) {
                weight = 0.35 + 0.65 * (4.0 * luma * (1.0 - luma));
            } else {
                weight = 1.0 - luma * 0.6;
            }
            int cellX = (int) Math.floor(x / Math.max(1.0, preset.grainSize));
            int cellY = (int) Math.floor(y / Math.max(1.0, preset.grainSize));
            double mono = (hash01(cellX, cellY) - 0.5) * 2.0;
            double chromaMix = Math.min(1.0, Math.max(0.0, preset.grainChroma));
            double nR = mono;
            double nG = mono;
            double nB = mono;
            if (chromaMix > 0) {
                nR = lerp(mono, (hash01(cellX + 911, cellY + 517) - 0.5) * 2.0, chromaMix);
                nG = lerp(mono, (hash01(cellX + 271, cellY + 829) - 0.5) * 2.0, chromaMix);
                nB = lerp(mono, (hash01(cellX + 613, cellY + 157) - 0.5) * 2.0, chromaMix);
            }
            red += nR * preset.grain * weight;
            green += nG * preset.grain * weight;
            blue += nB * preset.grain * weight;
            // Dark grain (recipe darkGrain): extra mono noise weighted
            // toward shadows. Zero for Fisheye.
            if (preset.darkGrain > 0) {
                double dark = (hash01(cellX + 733, cellY + 389) - 0.5) * 2.0
                        * preset.darkGrain * 255.0 * (1.0 - luma);
                red += dark;
                green += dark;
                blue += dark;
            }
        }

        return new int[]{clamp(red), clamp(green), clamp(blue)};
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double smoothstep(double edge0, double edge1, double x) {
        double t = Math.min(1.0, Math.max(0.0, (x - edge0) / (edge1 - edge0)));
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * Recovered color grading (cameraRefinement color function): warmth
     * gains, exposure, then the numeric mode branches with saturation
     * mix, shadow/highlight/midtone masks. Input/output in 0..255.
     * Flash weight is 0 (capture flash state is not exposed to writers).
     */
    static double[] gradePixel(Preset preset, double r255, double g255, double b255) {
        double red = r255 * (1.0 + 0.14 * preset.warmth);
        double green = g255 * (1.0 + 0.02 * preset.warmth);
        double blue = b255 * (1.0 - 0.16 * preset.warmth);
        double exposure = Math.pow(2.0, preset.exposureEv + preset.postExposure);
        red *= exposure;
        green *= exposure;
        blue *= exposure;

        double r = red / 255.0;
        double g = green / 255.0;
        double b = blue / 255.0;
        double[] graded;
        if (preset.colorMode == 3) {
            double y = 0.25 * r + 0.65 * g + 0.10 * b;
            graded = new double[]{y, y, y};
        } else {
            double y = 0.2126 * r + 0.7152 * g + 0.0722 * b;
            double sat = preset.saturation;
            double cr = y + (r - y) * sat;
            double cg = y + (g - y) * sat;
            double cb = y + (b - y) * sat;
            double low = 1.0 - smoothstep(0.10, 0.55, y);
            double high = smoothstep(0.45, 0.90, y);
            double mid = 4.0 * y * (1.0 - y);
            double mask = smoothstep(0.0, 0.08, y) * (1.0 - smoothstep(0.9, 1.0, y));
            double blueDom = Math.max(0.0, cb - Math.max(cr, cg));
            double redDom = Math.max(0.0, cr - Math.max(cg, cb));
            switch (preset.colorMode) {
                case 2: {
                    double cyan = Math.max(0.0, Math.min(cg, cb) - cr);
                    double magenta = Math.max(0.0, Math.min(cr, cb) - cg);
                    graded = new double[]{
                            cr + 0.02 * redDom - 0.05 * magenta,
                            cg - 0.04 * cyan,
                            cb + 0.10 * (magenta + cyan)};
                    break;
                }
                case 4: {
                    cr += -0.15 * 0.07 * low * mask;
                    cb += -0.1 * 0.07 * low * mask;
                    double warm = smoothstep(0.02, 0.15, cr - cb)
                            * (1.0 - smoothstep(0.12, 0.35, cr - cg))
                            * smoothstep(0.3, 0.7, y);
                    graded = new double[]{
                            cr + 0.018 * mask * warm,
                            cg - 0.006 * mask * warm,
                            cb + 0.01 * mask * warm};
                    break;
                }
                case 5:
                    graded = new double[]{
                            cr + mask * (0.035 * (low + 0.5 * mid) + 0.016 * high)
                                    + 0.20 * low * blueDom,
                            cg + mask * (0.012 * (low + 0.5 * mid) - 0.012 * high)
                                    - 0.08 * low * blueDom,
                            cb + mask * (-0.028 * (low + 0.5 * mid) - 0.018 * high)
                                    + 0.02 * low * blueDom};
                    break;
                case 6:
                    graded = new double[]{
                            cr + mask * (-0.07 * 0.05 * low) - 0.02 * blueDom,
                            cg + 0.10 * blueDom,
                            cb + mask * (-0.15 * 0.05 * low)};
                    break;
                case 7: {
                    double cr2 = cr + low * -0.04 + high * 0.06;
                    double cg2 = cg + low * 0.02 + high * -0.01;
                    double cb2 = cb + low * 0.06 + high * 0.02;
                    if (preset.warmth < 0) {
                        double t = -preset.warmth;
                        graded = new double[]{
                                lerp(cr2, 0.5 + (cr2 - 0.5) * 0.85 + low * -0.04, t),
                                lerp(cg2, 0.5 + (cg2 - 0.5) * 0.85 + low * 0.015, t),
                                lerp(cb2, 0.5 + (cb2 - 0.5) * 0.85 + low * 0.05, t)};
                    } else {
                        graded = new double[]{
                                cr2 + 0.06 * preset.warmth * mid,
                                cg2 + 0.02 * preset.warmth * mid,
                                cb2 - 0.06 * preset.warmth * mid};
                    }
                    break;
                }
                case 8:
                    graded = new double[]{
                            cr * (1.0 - 0.3 * blueDom) + 0.02 * mid,
                            cg * (1.0 - 0.3 * blueDom) - 0.02 * mid,
                            cb * (1.0 - 0.3 * blueDom) + 0.02 * mid};
                    break;
                case 10:
                    graded = new double[]{
                            lerp(y, cr + mask * -0.025, 1.0 - 0.15 * low),
                            lerp(y, cg, 1.0 - 0.15 * low),
                            lerp(y, cb + mask * 0.03, 1.0 - 0.15 * low)};
                    break;
                case 11: {
                    double greenDom = Math.max(0.0, cg - Math.max(cr, cb));
                    double nr = cr * 1.02 + blueDom * -0.02 + redDom * 0.01
                            + greenDom * 0.02 + low * mask * 0.01;
                    double ng = cg * 1.0 + blueDom * 0.02 + redDom * 0.005
                            + greenDom * -0.015;
                    double nb = cb * 0.98 + blueDom * 0.01 + redDom * -0.01
                            + greenDom * -0.01 + low * mask * -0.01;
                    graded = new double[]{
                            nr * lerp(1.0, 1.0, high),
                            ng * lerp(1.0, 0.99, high),
                            nb * lerp(1.0, 0.965, high)};
                    break;
                }
                case 12:
                    graded = new double[]{
                            (cr - 0.5) * 1.06 + 0.5 + blueDom * -0.01,
                            (cg - 0.5) * 1.06 + 0.5,
                            (cb - 0.5) * 1.06 + 0.5 + blueDom * 0.02};
                    break;
                default:
                    graded = new double[]{cr, cg, cb};
                    break;
            }
        }

        double contrast = preset.contrast;
        double lift = preset.fade * 42.0;
        double clip = preset.clip * 255.0;
        for (int i = 0; i < 3; i++) {
            double v = graded[i] * 255.0;
            v = (v - 128.0) * contrast + 128.0 + preset.brightness + lift;
            if (v > clip) {
                v = clip + (v - clip) * 0.3;
            }
            graded[i] = v;
        }
        // Recovered tone curve (host pass; recipe tones/tonePositions):
        // piecewise-linear per channel, after the mode color grade.
        if (preset.tones != null && preset.tonePositions != null) {
            for (int i = 0; i < 3; i++) {
                graded[i] = applyToneCurve(
                        preset.tones, preset.tonePositions, graded[i] / 255.0) * 255.0;
            }
        }
        return graded;
    }

    /**
     * Piecewise-linear tone curve through (tonePositions, tones) knots.
     * Values outside the knot range clamp to the end outputs.
     */
    static double applyToneCurve(double[] tones, double[] positions, double value) {
        if (tones == null || positions == null || tones.length == 0
                || tones.length != positions.length) {
            return value;
        }
        if (value <= positions[0]) {
            return tones[0];
        }
        for (int i = 1; i < positions.length; i++) {
            if (value <= positions[i]) {
                double span = positions[i] - positions[i - 1];
                if (span <= 0) {
                    return tones[i];
                }
                double t = (value - positions[i - 1]) / span;
                return tones[i - 1] + t * (tones[i] - tones[i - 1]);
            }
        }
        return tones[tones.length - 1];
    }

    /**
     * Composes the preset's linear grade (warmth → saturation →
     * contrast/brightness/fade) into one 4x5 ColorMatrix. Pure math,
     * mirroring {@link #applyToPixel} without grain/vignette/posterize.
     */
    public static float[] buildColorMatrix(Preset preset) {
        float[] warmth = {
                (float) (1.0 + 0.14 * preset.warmth), 0, 0, 0, 0,
                0, (float) (1.0 + 0.02 * preset.warmth), 0, 0, 0,
                0, 0, (float) (1.0 - 0.16 * preset.warmth), 0, 0,
                0, 0, 0, 1, 0,
        };
        double s = preset.saturation;
        double lr = 0.213 * (1.0 - s);
        double lg = 0.715 * (1.0 - s);
        double lb = 0.072 * (1.0 - s);
        float[] saturation = {
                (float) (s + lr), (float) lg, (float) lb, 0, 0,
                (float) lr, (float) (s + lg), (float) lb, 0, 0,
                (float) lr, (float) lg, (float) (s + lb), 0, 0,
                0, 0, 0, 1, 0,
        };
        double c = preset.contrast;
        double lift = 128.0 * (1.0 - c) + preset.brightness + preset.fade * 42.0;
        float[] contrast = {
                (float) c, 0, 0, 0, (float) lift,
                0, (float) c, 0, 0, (float) lift,
                0, 0, (float) c, 0, (float) lift,
                0, 0, 0, 1, 0,
        };
        return multiply4x5(contrast, multiply4x5(saturation, warmth));
    }

    /** Returns a∘b for row-major 4x5 color matrices (b applied first). */
    static float[] multiply4x5(float[] a, float[] b) {
        float[] result = new float[20];
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                float sum = (col == 4 ? a[row * 5 + 4] : 0f);
                for (int k = 0; k < 4; k++) {
                    sum += a[row * 5 + k] * b[k * 5 + col];
                }
                result[row * 5 + col] = sum;
            }
        }
        return result;
    }

    private static Bitmap noiseTile;
    private static final int NOISE_TILE_SIZE = 256;

    /** Deterministic grayscale noise tile shared by capture + preview. */
    static synchronized Bitmap noiseTile() {
        if (noiseTile != null) {
            return noiseTile;
        }
        Bitmap tile = Bitmap.createBitmap(
                NOISE_TILE_SIZE, NOISE_TILE_SIZE, Bitmap.Config.ARGB_8888);
        java.util.Random random = new java.util.Random(0xF17);
        int[] pixels = new int[NOISE_TILE_SIZE * NOISE_TILE_SIZE];
        for (int i = 0; i < pixels.length; i++) {
            int gray = random.nextInt(256);
            pixels[i] = 0xFF000000 | (gray << 16) | (gray << 8) | gray;
        }
        tile.setPixels(pixels, 0, NOISE_TILE_SIZE, 0, 0, NOISE_TILE_SIZE, NOISE_TILE_SIZE);
        noiseTile = tile;
        return tile;
    }

    /**
     * Applies the preset to a software copy of the bitmap via Canvas +
     * ColorMatrix (works for hardware-backed snapshot sources, unlike
     * pixel reads), then grain, vignette and optional posterize.
     * The input bitmap is left untouched.
     */
    public static Bitmap apply(Bitmap bitmap, String presetId) {
        Preset preset = presetFor(presetId);
        if (bitmap == null || preset == PRESETS[0] || bitmap.isRecycled()) {
            return bitmap;
        }
        try {
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            if (width <= 0 || height <= 0) {
                return bitmap;
            }
            // Software copy first (Canvas draw works for hardware-backed
            // snapshot sources where pixel reads would throw).
            Bitmap work = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            new Canvas(work).drawBitmap(bitmap, 0, 0, null);

            if ("lofi".equals(preset.id)) {
                lofiKernelInPlace(work, preset);
            } else {
                if (preset.fisheyeK != 0 || preset.barrel != 0 || preset.ca > 0.001) {
                    warpInPlace(work, preset);
                }
                gradeLoopInPlace(work, preset);
                if (preset.sharpAmount > 0) {
                    sharpenInPlace(work, preset);
                }
                blurMixInPlace(work, preset);
                if (preset.leak > 0 || preset.dust > 0) {
                    leakDustInPlace(work, preset);
                }
            }
            LocketLogger.d("LocketFilmStyle",
                    "Applied " + preset.id + " to " + width + "x" + height + " capture");
            return work;
        } catch (Throwable error) {
            LocketLogger.e("LocketFilmStyle", "Failed to apply film style", error);
            return bitmap;
        }
    }

    /**
     * Unsharp mask (recipe sharpRadius/sharpAmount): output =
     * src + amount * (src - gaussian(src)). Radius is in pixels;
     * sigma equals the radius. Pure pixel math lives in
     * {@link #sharpenPixels} so unit tests need no Bitmap.
     */
    private static void sharpenInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        int[] sharpened = sharpenPixels(pixels, width, height,
                preset.sharpRadius, preset.sharpAmount);
        bitmap.setPixels(sharpened, 0, width, 0, 0, width, height);
    }

    static int[] sharpenPixels(int[] src, int width, int height,
                               double radius, double amount) {
        int[] dst = src.clone();
        if (width <= 0 || height <= 0 || amount <= 0) {
            return dst;
        }
        int half = Math.max(1, (int) Math.round(radius));
        double sigma = Math.max(0.5, radius);
        double[] weights = new double[half * 2 + 1];
        double sum = 0;
        for (int i = -half; i <= half; i++) {
            double w = Math.exp(-(i * i) / (2.0 * sigma * sigma));
            weights[i + half] = w;
            sum += w;
        }
        for (int i = 0; i < weights.length; i++) {
            weights[i] /= sum;
        }
        for (int shift : new int[]{16, 8, 0}) {
            double[] horizontal = new double[width * height];
            double[] blurred = new double[width * height];
            for (int y = 0; y < height; y++) {
                int row = y * width;
                for (int x = 0; x < width; x++) {
                    double acc = 0;
                    for (int k = -half; k <= half; k++) {
                        int sx = Math.min(width - 1, Math.max(0, x + k));
                        acc += weights[k + half] * ((src[row + sx] >> shift) & 0xFF);
                    }
                    horizontal[row + x] = acc;
                }
            }
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    double acc = 0;
                    for (int k = -half; k <= half; k++) {
                        int sy = Math.min(height - 1, Math.max(0, y + k));
                        acc += weights[k + half] * horizontal[sy * width + x];
                    }
                    blurred[y * width + x] = acc;
                }
            }
            for (int i = 0; i < dst.length; i++) {
                int original = (src[i] >> shift) & 0xFF;
                int value = clamp(original + amount * (original - blurred[i]));
                dst[i] = (dst[i] & ~(0xFF << shift)) | (value << shift);
            }
        }
        return dst;
    }

    private static void gradeLoopInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                int argb = pixels[row + x];
                int[] rgb = applyToPixel(preset,
                        (argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF,
                        x, y, width, height);
                pixels[row + x] = (argb & 0xFF000000)
                        | (rgb[0] << 16) | (rgb[1] << 8) | rgb[2];
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
    }

    /**
     * Recovered lens warp (lens.frag): radial scale from barrel/fisheye
     * coefficients with per-channel shifted sampling for chromatic
     * aberration. Bilinear sampling, clamped to frame edges.
     */
    static float[] warpSamplePos(double fx, double fy, int width, int height,
                                 double barrel, double fisheyeK) {
        double dx = fx - width / 2.0;
        double dy = fy - height / 2.0;
        double minDim = Math.min(width, height);
        double cx = dx / minDim;
        double cy = dy / minDim;
        double radiusSquared = 4.0 * (cx * cx + cy * cy);
        double scale = 1.0 + barrel * radiusSquared;
        if (fisheyeK != 0) {
            double k = Math.max(fisheyeK, -0.45);
            scale = (1.0 + k * radiusSquared) / (1.0 + 2.0 * k);
        }
        return new float[]{
                (float) (width / 2.0 + scale * dx),
                (float) (height / 2.0 + scale * dy)};
    }

    private static void warpInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] src = new int[width * height];
        bitmap.getPixels(src, 0, width, 0, 0, width, height);
        int[] dst = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Metal uses pixel centers. Bilinear array indices start at zero.
                float[] pos = warpSamplePos(x + 0.5, y + 0.5, width, height,
                        preset.barrel, preset.fisheyeK);
                double shiftX = preset.ca * (x + 0.5 - width / 2.0);
                double shiftY = preset.ca * (y + 0.5 - height / 2.0);
                double sx = pos[0] - 0.5;
                double sy = pos[1] - 0.5;
                int r = sampleChannel(src, width, height, sx + shiftX, sy + shiftY, 16);
                int g = sampleChannel(src, width, height, sx, sy, 8);
                int b = sampleChannel(src, width, height, sx - shiftX, sy - shiftY, 0);
                dst[y * width + x] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        }
        bitmap.setPixels(dst, 0, width, 0, 0, width, height);
    }

    private static int sampleChannel(int[] pixels, int width, int height,
                                     double fx, double fy, int shift) {
        double cx = Math.min(Math.max(fx, 0.0), width - 1.0);
        double cy = Math.min(Math.max(fy, 0.0), height - 1.0);
        int x0 = (int) Math.floor(cx);
        int y0 = (int) Math.floor(cy);
        int x1 = Math.min(x0 + 1, width - 1);
        int y1 = Math.min(y0 + 1, height - 1);
        double tx = cx - x0;
        double ty = cy - y0;
        double v00 = (pixels[y0 * width + x0] >> shift) & 0xFF;
        double v10 = (pixels[y0 * width + x1] >> shift) & 0xFF;
        double v01 = (pixels[y1 * width + x0] >> shift) & 0xFF;
        double v11 = (pixels[y1 * width + x1] >> shift) & 0xFF;
        double v = (v00 * (1 - tx) + v10 * tx) * (1 - ty)
                + (v01 * (1 - tx) + v11 * tx) * ty;
        return clamp(v);
    }

    /**
     * Halation/bloom/blur mix against a downscaled-upscaled copy:
     * highlights bleed (tinted red at full halation), soft areas blur
     * radially for corner/center softness.
     */
    private static void blurMixInPlace(Bitmap bitmap, Preset preset) {
        if (preset.halation <= 0 && preset.bloom <= 0
                && preset.centerBlur <= 0 && preset.cornerBlur <= 0) {
            return;
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int smallW = Math.max(1, width / 6);
        int smallH = Math.max(1, height / 6);
        Bitmap small = Bitmap.createScaledBitmap(bitmap, smallW, smallH, true);
        Bitmap blurred = Bitmap.createScaledBitmap(small, width, height, true);
        small.recycle();
        int[] orig = new int[width * height];
        int[] blur = new int[width * height];
        bitmap.getPixels(orig, 0, width, 0, 0, width, height);
        blurred.getPixels(blur, 0, width, 0, 0, width, height);
        blurred.recycle();
        double minDim = Math.min(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                int argb = orig[i];
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                double luma = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0;
                double dx = (x - width / 2.0) / minDim;
                double dy = (y - height / 2.0) / minDim;
                double radius = Math.sqrt(dx * dx + dy * dy) * 2.0;
                double wHal = preset.halation * smoothstep(0.70, 1.0, luma);
                double wBloom = preset.bloom
                        * smoothstep(preset.bloomThreshold, 1.0, luma);
                double wBlur = preset.centerBlur * (1.0 - Math.min(radius, 1.0))
                        + preset.cornerBlur * Math.min(radius, 1.0);
                double w = Math.min(1.0, wHal + wBloom + wBlur);
                if (w <= 0) {
                    continue;
                }
                int alpha = (argb >>> 24) & 0xFF;
                int br = (blur[i] >> 16) & 0xFF;
                int bg = (blur[i] >> 8) & 0xFF;
                int bb = blur[i] & 0xFF;
                // Halation tint: crimson spread for the red component.
                br = clamp(br * (1.0 + 0.5 * Math.min(1.0, wHal * 2.0)));
                bg = clamp(bg * 0.9);
                bb = clamp(bb * 0.85);
                orig[i] = (alpha << 24)
                        | (clamp(r + (br - r) * w) << 16)
                        | (clamp(g + (bg - g) * w) << 8)
                        | clamp(b + (bb - b) * w);
            }
        }
        bitmap.setPixels(orig, 0, width, 0, 0, width, height);
    }

    /** Super 8 / VHS still artifacts: warm edge leak + seeded dust specks. */
    private static void leakDustInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        long tick = (long) Math.floor(System.currentTimeMillis() / 1000.0 * 18.0);
        double leakSeed = hash01((int) (tick & 0xFFFF), 12345);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                int argb = pixels[i];
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                if (preset.leak > 0) {
                    // Warm leak strongest at the left/top edges, seeded per tick.
                    double edge = Math.max(0.0,
                            1.0 - (x / (double) width * 0.7 + y / (double) height * 0.5));
                    double amount = preset.leak * edge * edge * (0.4 + 0.6 * leakSeed);
                    r = clamp(r + 90 * amount);
                    g = clamp(g + 38 * amount);
                    b = clamp(b + 8 * amount);
                }
                if (preset.dust > 0) {
                    double h = hash01(x / 3, (y / 3) + (int) (tick & 0x3FF));
                    if (h > 1.0 - 0.0022 * preset.dust) {
                        int v = h > 0.9993 ? 235 : 25;
                        r = v;
                        g = v;
                        b = v;
                    }
                }
                pixels[i] = (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
    }

    /** Recovered Lofi kernel: sharpen, contrast/lift, Bayer dither quantize. */
    private static void lofiKernelInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] src = new int[width * height];
        bitmap.getPixels(src, 0, width, 0, 0, width, height);
        int[] dst = new int[width * height];
        int[] bayer = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};
        double sharpen = 0.35;
        double contrast = preset.contrast;
        double lift = preset.brightness / 255.0;
        double steps = Math.max(1.0, preset.posterizeSteps);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double[] center = channels(src, width, height, x, y);
                double[] right = channels(src, width, height, x + 1, y);
                double[] left = channels(src, width, height, x - 1, y);
                double[] down = channels(src, width, height, x, y + 1);
                double[] up = channels(src, width, height, x, y - 1);
                int[] out = new int[3];
                double threshold = (bayer[(y & 3) * 4 + (x & 3)] + 0.5) / 16.0;
                for (int c = 0; c < 3; c++) {
                    double neighbors = right[c] + left[c] + down[c] + up[c];
                    double sharp = center[c] + sharpen * (center[c] - 0.25 * neighbors);
                    double color = sharp / 255.0;
                    color = Math.min(1.0, Math.max(0.0,
                            (color - 0.5) * contrast + 0.5 + lift));
                    double quantized = Math.floor(color * steps + threshold) / steps;
                    out[c] = clamp((0.06 + 0.9 * Math.min(1.0, Math.max(0.0, quantized))) * 255.0);
                }
                dst[y * width + x] = 0xFF000000 | (out[0] << 16) | (out[1] << 8) | out[2];
            }
        }
        bitmap.setPixels(dst, 0, width, 0, 0, width, height);
    }

    private static double[] channels(int[] pixels, int width, int height, int x, int y) {
        int cx = Math.min(width - 1, Math.max(0, x));
        int cy = Math.min(height - 1, Math.max(0, y));
        int argb = pixels[cy * width + cx];
        return new double[]{
                (argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF};
    }

    /** Quantizes a software bitmap (created by {@link #apply}) in place. */
    private static void posterizeInPlace(Bitmap bitmap, int steps) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        double levels = steps - 1;
        for (int i = 0; i < pixels.length; i++) {
            int argb = pixels[i];
            int r = quantize((argb >> 16) & 0xFF, levels);
            int g = quantize((argb >> 8) & 0xFF, levels);
            int b = quantize(argb & 0xFF, levels);
            pixels[i] = (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
    }

    private static int quantize(int value, double levels) {
        return (int) (Math.round(value / 255.0 * levels) * 255.0 / levels);
    }

    private static int clamp(double value) {
        if (value < 0) {
            return 0;
        }
        return value > 255 ? 255 : (int) Math.round(value);
    }

    private static double hash01(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        h ^= h >> 16;
        return (h & 0xFFFF) / 65535.0;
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
        int alpha = (int) (64 + Math.abs(preset.warmth) * 54);
        if (preset.warmth > 0.15) {
            return (alpha << 24) | (255 << 16) | (166 << 8) | 74;
        }
        if (preset.warmth < -0.15) {
            return (alpha << 24) | (128 << 16) | (174 << 8) | 255;
        }
        return (40 << 24) | (205 << 16) | (205 << 8) | 205;
    }

    private static int swatchColor(Preset preset) {
        int[] rgb = applyToPixel(preset, 200, 160, 120, 50, 50, 100, 100);
        return android.graphics.Color.rgb(rgb[0], rgb[1], rgb[2]);
    }

    /** Toggles the bottom carousel strip of film styles. */
    public static void toggleCarousel(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        FrameLayout decor = (FrameLayout) activity.getWindow().getDecorView();
        View existing = decor.findViewWithTag(CAROUSEL_TAG);
        if (existing != null) {
            ((ViewGroup) existing.getParent()).removeView(existing);
            return;
        }
        LinearLayout carousel = createCarouselView(activity);
        carousel.setTag(CAROUSEL_TAG);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL);
        float density = activity.getResources().getDisplayMetrics().density;
        params.setMargins((int) (12 * density), 0, (int) (12 * density),
                (int) (148 * density));
        decor.addView(carousel, params);
        LocketLogger.d("LocketFilmStyle", "Carousel opened");
    }

    private static LinearLayout createCarouselView(Activity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(0xE6000000);
        column.setPadding((int) (10 * density), (int) (10 * density),
                (int) (10 * density), (int) (6 * density));

        HorizontalScrollView scroller = new HorizontalScrollView(activity);
        scroller.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        scroller.addView(row);
        column.addView(scroller);
        rebuildCarouselTiles(activity, row);

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(android.view.Gravity.END);
        TextView more = new TextView(activity);
        more.setText("More");
        more.setTextColor(0xFFFFB000);
        more.setTextSize(13);
        more.setPadding((int) (12 * density), (int) (6 * density),
                (int) (12 * density), (int) (6 * density));
        more.setOnClickListener(v -> showGroupedSheet(activity));
        footer.addView(more);
        TextView close = new TextView(activity);
        close.setText("\u2715");
        close.setTextColor(0xFFFFFFFF);
        close.setTextSize(13);
        close.setPadding((int) (12 * density), (int) (6 * density),
                (int) (12 * density), (int) (6 * density));
        close.setOnClickListener(v -> toggleCarousel(activity));
        footer.addView(close);
        column.addView(footer);
        return column;
    }

    private static void rebuildCarouselTiles(Activity activity, LinearLayout row) {
        row.removeAllViews();
        float density = activity.getResources().getDisplayMetrics().density;
        String selectedId = LocketSettings.getCameraFilmStyle();
        for (Preset preset : PRESETS) {
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
            tile.setPadding((int) (6 * density), (int) (2 * density),
                    (int) (6 * density), (int) (2 * density));
            View swatch = new View(activity);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(swatchColor(preset));
            boolean selected = preset.id.equals(selectedId);
            circle.setStroke((int) ((selected ? 3 : 1) * density),
                    selected ? 0xFFFFB000 : 0x55FFFFFF);
            swatch.setBackground(circle);
            LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(
                    (int) (40 * density), (int) (40 * density));
            tile.addView(swatch, swatchParams);
            TextView label = new TextView(activity);
            label.setText(preset.label);
            label.setTextColor(0xFFFFFFFF);
            label.setTextSize(9);
            label.setSingleLine(true);
            label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            label.setGravity(android.view.Gravity.CENTER);
            label.setWidth((int) (64 * density));
            tile.addView(label);
            tile.setOnClickListener(v -> {
                applyStyleFromPicker(activity, preset.id);
                rebuildCarouselTiles(activity, row);
            });
            row.addView(tile);
        }
    }

    private static void applyStyleFromPicker(Activity activity, String presetId) {
        LocketSettings.setCameraFilmStyle(activity, presetId);
        LocketSettings.flush(activity);
        LocketLogger.d("LocketFilmStyle", "Selected film style: " + presetId);
        View tint = activity.getWindow().getDecorView().findViewWithTag(TAG);
        if (tint != null) {
            tint.invalidate();
        }
        View button = activity.getWindow().getDecorView().findViewWithTag(BUTTON_TAG);
        if (button instanceof Button) {
            float density = activity.getResources().getDisplayMetrics().density;
            updateButtonStyle((Button) button,
                    LocketSettings.isCameraFilmStyleActive(), density);
        }
    }

    /** Full grouped sheet (Digital / Film / Instant / Special + Original). */
    public static void showGroupedSheet(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        float density = activity.getResources().getDisplayMetrics().density;
        column.setPadding((int) (16 * density), (int) (8 * density),
                (int) (16 * density), (int) (16 * density));
        String selectedId = LocketSettings.getCameraFilmStyle();
        addSheetRow(activity, column, PRESETS[0], selectedId, null);
        for (String category : new String[]{"Digital", "Film", "Instant", "Special"}) {
            TextView header = new TextView(activity);
            header.setText(category);
            header.setTextColor(0xFFFFB000);
            header.setTextSize(13);
            header.setPadding(0, (int) (14 * density), 0, (int) (6 * density));
            column.addView(header);
            for (Preset preset : PRESETS) {
                if (category.equals(preset.category)) {
                    addSheetRow(activity, column, preset, selectedId, null);
                }
            }
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(column);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Pick a camera style")
                .setView(scroll)
                .setNegativeButton("Close", null)
                .create();
        // Rebuild rows with dialog-aware clicks (dismiss on select).
        for (int i = 0; i < column.getChildCount(); i++) {
            View child = column.getChildAt(i);
            Object tag = child.getTag();
            if (tag instanceof Preset) {
                Preset preset = (Preset) tag;
                child.setOnClickListener(v -> {
                    applyStyleFromPicker(activity, preset.id);
                    dialog.dismiss();
                });
            }
        }
        dialog.show();
    }

    private static void addSheetRow(Activity activity, LinearLayout column,
                                    Preset preset, String selectedId, Runnable onClick) {
        TextView row = new TextView(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        row.setText(preset.label + (preset.id.equals(selectedId) ? "  \u2713" : ""));
        row.setTextColor(0xFFFFFFFF);
        row.setTextSize(15);
        row.setPadding((int) (8 * density), (int) (10 * density),
                (int) (8 * density), (int) (10 * density));
        row.setTag(preset);
        row.setOnClickListener(v -> {
            if (onClick != null) {
                onClick.run();
            }
        });
        column.addView(row);
    }

    public static void applyPreviewTint(Activity activity) {
        // The overlay is added whenever the patch is present (even with
        // Original selected) so its left button can open the style list.
        // The tint itself only draws while a style is active.
        if (activity == null || !LocketSettings.isCameraFilmStylePatchApplied()) {
            return;
        }
        FrameLayout decor = (FrameLayout) activity.getWindow().getDecorView();
        decor.post(() -> {
            if (decor.findViewWithTag(TAG) == null) {
                TintView tint = new TintView(activity);
                tint.setTag(TAG);
                decor.addView(tint, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
            }
            if (decor.findViewWithTag(BUTTON_TAG) == null) {
                decor.addView(createFilmButton(activity), filmButtonParams(activity));
                if (!LocketSettings.isFilmTooltipShown()) {
                    LocketSettings.setFilmTooltipShown(activity);
                    Toast.makeText(activity, "Pick a camera style",
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /** Real Button (not a drawn hit-area) so taps use standard dispatch. */
    private static Button createFilmButton(Activity activity) {
        Button button = new Button(activity);
        button.setTag(BUTTON_TAG);
        button.setText("^");
        button.setTextSize(16);
        button.setTextColor(0xFFFFFFFF);
        button.setAllCaps(false);
        float density = activity.getResources().getDisplayMetrics().density;
        button.setMinWidth((int) (44 * density));
        button.setMinHeight((int) (44 * density));
        button.setPadding(0, 0, 0, 0);
        updateButtonStyle(button, LocketSettings.isCameraFilmStyleActive(), density);
        button.setOnClickListener(view -> {
            LocketLogger.d("LocketFilmStyle", "Film button tapped");
            toggleCarousel(activity);
        });
        return button;
    }

    private static View decorTintView(View from) {
        return from.getRootView().findViewWithTag(TAG);
    }

    private static FrameLayout.LayoutParams filmButtonParams(Activity activity) {
        // Initial placement only: the TintView repositions the button
        // into the preview's bottom-left corner on every draw (see
        // syncFilmButtonVisibility), following the live preview rect.
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.LEFT | Gravity.TOP);
        float density = activity.getResources().getDisplayMetrics().density;
        params.setMargins((int) (12 * density), (int) (12 * density), 0, 0);
        return params;
    }

    private static void updateButtonStyle(Button button, boolean active, float density) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(0xB3000000);
        background.setStroke(Math.max(1, (int) (2 * density)),
                active ? 0xFFFFB000 : 0xFFFFFFFF);
        button.setBackground(background);
    }

    /** Opens the preset list; {@code onApplied} runs after a selection. */
    public static void showFilmPicker(Activity activity, Runnable onApplied) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String[] labels = new String[PRESETS.length];
        for (int i = 0; i < PRESETS.length; i++) {
            labels[i] = PRESETS[i].label;
        }
        LocketLogger.d("LocketFilmStyle", "Opening film style picker");
        new AlertDialog.Builder(activity)
                .setTitle("Camera film style")
                .setItems(labels, (dialog, which) -> {
                    LocketSettings.setCameraFilmStyle(activity, PRESETS[which].id);
                    LocketSettings.flush(activity);
                    LocketLogger.d("LocketFilmStyle",
                            "Selected film style: " + PRESETS[which].id);
                    // Redraw now so the preview tint reflects the new
                    // style immediately, without a restart.
                    if (onApplied != null) {
                        onApplied.run();
                    }
                })
                .show();
    }

    private static final class TintView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ViewTreeObserver.OnGlobalLayoutListener layoutListener = this::invalidate;
        private boolean lastButtonActive;
        private View lastPreviewView;
        private Object fisheyeShader;
        private boolean fisheyeShaderFailed;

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
            ViewTreeObserver observer = getViewTreeObserver();
            if (observer.isAlive()) {
                observer.addOnGlobalLayoutListener(layoutListener);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            ViewTreeObserver observer = getViewTreeObserver();
            if (observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(layoutListener);
            }
            super.onDetachedFromWindow();
        }

        private float dp(float value) {
            return value * getResources().getDisplayMetrics().density;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Rect preview = findPreviewRect();
            syncFilmButtonVisibility(preview);
            syncFisheyeRenderEffect();
            if (preview == null) {
                return;
            }
            Preset preset = presetFor(LocketSettings.getCameraFilmStyle());
            if (LocketSettings.isCameraFilmStyleActive()) {
                paint.setShader(null);
                // Faded presets lift the blacks: white wash over the preview.
                if (preset.fade > 0) {
                    paint.setColor(((int) (preset.fade * 110) << 24) | 0xFFFFFF);
                    canvas.drawRect(preview, paint);
                }
                int color = previewTintColor(preset);
                if ((color >>> 24) > 0) {
                    paint.setColor(color);
                    canvas.drawRect(preview, paint);
                }
                if (preset.vignette > 0) {
                    float radius = Math.max(preview.width(), preview.height()) * 0.75f;
                    int edgeAlpha = (int) (preset.vignette * 190);
                    paint.setShader(new RadialGradient(
                            preview.centerX(), preview.centerY(), radius,
                            0x00000000, (edgeAlpha << 24), Shader.TileMode.CLAMP));
                    canvas.drawRect(preview, paint);
                    paint.setShader(null);
                }
                if (preset.grain > 0) {
                    android.graphics.Matrix matrix = new android.graphics.Matrix();
                    matrix.setTranslate(preview.left, preview.top);
                    BitmapShader shader = new BitmapShader(
                            noiseTile(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
                    shader.setLocalMatrix(matrix);
                    paint.setShader(shader);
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
            int desired = preview != null && LocketSettings.isFilmButtonEnabled()
                    ? View.VISIBLE : View.GONE;
            if (button.getVisibility() != desired) {
                button.setVisibility(desired);
            }
            if (preview != null && button.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                float density = getResources().getDisplayMetrics().density;
                int margin = (int) (12 * density);
                int size = (int) (44 * density);
                FrameLayout.LayoutParams params =
                        (FrameLayout.LayoutParams) button.getLayoutParams();
                int left = preview.left + margin;
                int top = preview.bottom - margin - size;
                if (params.gravity != (Gravity.LEFT | Gravity.TOP)
                        || params.leftMargin != left || params.topMargin != top) {
                    params.gravity = Gravity.LEFT | Gravity.TOP;
                    params.setMargins(left, top, 0, 0);
                    button.setLayoutParams(params);
                }
            }
            boolean active = LocketSettings.isCameraFilmStyleActive();
            if (button instanceof Button && active != lastButtonActive) {
                lastButtonActive = active;
                float density = getResources().getDisplayMetrics().density;
                updateButtonStyle((Button) button, active, density);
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
            if (target == null) {
                return;
            }
            Preset preset = presetFor(LocketSettings.getCameraFilmStyle());
            boolean want = Build.VERSION.SDK_INT >= 33 && !fisheyeShaderFailed
                    && LocketSettings.isCameraFilmStyleActive()
                    && "fisheye".equals(preset.id);
            if (!want) {
                setRenderEffectReflective(target, null);
                return;
            }
            if (target.getWidth() == 0 || target.getHeight() == 0) {
                return;
            }
            try {
                if (fisheyeShader == null) {
                    fisheyeShader = Class.forName("android.graphics.RuntimeShader")
                            .getConstructor(String.class)
                            .newInstance(FISHEYE_AGSL);
                }
                setUniform(fisheyeShader, "uK", (float) preset.fisheyeK);
                setUniform(fisheyeShader, "uCA", (float) preset.ca);
                setUniform(fisheyeShader, "uSize",
                        (float) target.getWidth(), (float) target.getHeight());
                Object effect = Class.forName("android.graphics.RenderEffect")
                        .getMethod("createRuntimeShaderEffect",
                                Class.forName("android.graphics.RuntimeShader"), String.class)
                        .invoke(null, fisheyeShader, "uInput");
                setRenderEffectReflective(target, effect);
            } catch (Throwable error) {
                fisheyeShaderFailed = true;
                LocketLogger.w("LocketFilmStyle", "Fisheye RenderEffect failed", error);
                setRenderEffectReflective(target, null);
            }
        }

        private static void setUniform(Object shader, String name, float value)
                throws Exception {
            shader.getClass().getMethod("setUniformValue", String.class, float.class)
                    .invoke(shader, name, value);
        }

        private static void setUniform(Object shader, String name, float x, float y)
                throws Exception {
            shader.getClass().getMethod("setUniformValue", String.class, float.class, float.class)
                    .invoke(shader, name, x, y);
        }

        private static void setRenderEffectReflective(View target, Object effect) {
            try {
                target.getClass().getMethod("setRenderEffect",
                                Class.forName("android.graphics.RenderEffect"))
                        .invoke(target, effect);
            } catch (Throwable ignored) {
                // Older API level than the compile SDK advertises; the
                // caller already guards on SDK_INT >= 33.
            }
        }

        private static final String FISHEYE_AGSL =
                "uniform shader uInput;\n"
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
                        + "  return vec4(r.r, g.g, b.b, 1.0);\n"
                        + "}\n";

        private Rect findPreviewRect() {
            if (!(getParent() instanceof ViewGroup) || getWidth() == 0) {
                return null;
            }
            Rect best = null;
            View bestView = null;
            long bestArea = 0;
            ArrayDeque<View> stack = new ArrayDeque<>();
            stack.push((View) getParent());
            while (!stack.isEmpty()) {
                View view = stack.pop();
                if (view == this) {
                    continue;
                }
                if (view instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) view;
                    for (int i = group.getChildCount() - 1; i >= 0; i--) {
                        stack.push(group.getChildAt(i));
                    }
                }
                boolean named = isNamedCameraView(view);
                boolean surface = !named && isSurfaceView(view) && !hasPlayerAncestor(view);
                if (!named && !surface) {
                    continue;
                }
                Rect rect = new Rect();
                if (!view.getGlobalVisibleRect(rect) || rect.isEmpty()) {
                    continue;
                }
                long area = (long) rect.width() * rect.height();
                if (area > bestArea) {
                    bestArea = area;
                    best = rect;
                    bestView = view;
                }
            }
            lastPreviewView = bestView;
            if (best == null) {
                return null;
            }
            int[] location = new int[2];
            getLocationInWindow(location);
            best.offset(-location[0], -location[1]);
            return best;
        }

        private static boolean isNamedCameraView(View view) {
            for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
                String name = type.getName();
                if (name.contains("PreviewView") || name.contains("CameraView")) {
                    return true;
                }
            }
            return false;
        }

        private static boolean isSurfaceView(View view) {
            return view instanceof TextureView
                    || view instanceof SurfaceView
                    || view instanceof GLSurfaceView;
        }

        private static boolean hasPlayerAncestor(View view) {
            ViewParent parent = view.getParent();
            while (parent instanceof View) {
                for (Class<?> type = parent.getClass(); type != null; type = type.getSuperclass()) {
                    if (type.getName().toLowerCase().contains("player")) {
                        return true;
                    }
                }
                parent = ((View) parent).getParent();
            }
            return false;
        }
    }
}
