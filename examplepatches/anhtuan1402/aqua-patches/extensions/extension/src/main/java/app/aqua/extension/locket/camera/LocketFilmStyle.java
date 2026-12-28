package app.aqua.extension.locket.camera;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.WeakHashMap;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * iOS-style camera film & lens looks for Locket Android.
 * Supports full-resolution capture grading and GPU live preview parity via LocketPreviewWarp.
 */
@SuppressWarnings("unused")
public final class LocketFilmStyle {

    public static final String ORIGINAL_ID = "none";

    // Weakly tracks bitmaps already graded in CaptureState so CaptureState.copy(...) and
    // upload/draft scaling never double-apply filters, beauty, or frames.
    private static final WeakHashMap<Bitmap, Boolean> GRADED_BITMAPS = new WeakHashMap<>();
    private static final ThreadLocal<Boolean> SCALE_SOURCE_GRADED = new ThreadLocal<>();

    public static final class Preset {
        public final String id;
        public final String label;
        public final double saturation;
        public final double contrast;
        public final double brightness;
        public final double warmth;
        public final double fade;
        public final double grain;
        public final double vignette;
        public final int posterizeSteps;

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
        public double dust;
        public double[] tones;
        public double[] tonePositions;
        public double sharpRadius;
        public double sharpAmount;
        public double darkGrain;
        public double postExposure;
        public boolean previewChromaticAberration;
        public String category = "Film";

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

    private static final Preset[] PRESETS = {
        new Preset(ORIGINAL_ID, "Tắt", 1.0, 1.0, 0, 0, 0, 0, 0, 0),
        // Viral iOS Locket / Dazz Cam / 13-Camera presets
        new Preset("cpm35", "CPM35", 1.06, 0.94, 4, 0.42, 0.16, 11, 0.18, 0),
        new Preset("cybershot", "Cybershot", 1.18, 1.10, 6, -0.14, 0.04, 5, 0.08, 0),
        new Preset("digicam", "Digicam IXUS", 1.14, 1.08, 7, 0.18, 0.06, 6, 0.10, 0),
        new Preset("grd", "GRD Street", 0.88, 1.26, -3, -0.04, 0.04, 13, 0.24, 0),
        new Preset("classic_u", "Classic U", 1.04, 0.96, 3, 0.34, 0.14, 10, 0.16, 0),
        new Preset("inst_c", "Inst C", 0.88, 0.92, 14, 0.12, 0.24, 5, 0.08, 0),
        new Preset("film_135sr", "135 SR", 0.90, 1.06, 0, 0.24, 0.12, 12, 0.20, 0),
        new Preset("fqs_r", "FQS R", 0.96, 1.04, 4, -0.12, 0.16, 11, 0.18, 0),
        new Preset("nt16", "NT16 Cinema", 1.10, 1.18, -2, 0.22, 0.08, 14, 0.24, 0),
        new Preset("meitu_pink", "Hồng Phấn", 1.05, 0.92, 11, 0.26, 0.14, 2, 0.05, 0),
        new Preset("soda_kr", "Soda Hàn Quốc", 0.98, 0.95, 10, -0.06, 0.10, 2, 0.04, 0),
        new Preset("paris_dream", "Paris Mộng Mơ", 0.96, 0.90, 12, 0.20, 0.18, 3, 0.08, 0),
        new Preset("tokyo_bw", "Tokyo B&W", 0.0, 1.22, 4, 0.0, 0.12, 11, 0.20, 0),
        new Preset("cyberpunk", "Cyberpunk", 1.32, 1.20, 0, -0.38, 0.02, 7, 0.22, 0),
        // Requested & curated presets
        new Preset("kodak_gold", "Kodak Gold 200", 1.08, 0.96, 2, 0.48, 0.12, 9, 0.16, 0),
        new Preset("fuji_classic", "Fuji Classic", 0.84, 1.14, 0, -0.06, 0.08, 7, 0.18, 0),
        new Preset("bw_noir", "Noir B&W", 0.0, 1.34, -2, 0.0, 0.06, 15, 0.28, 0),
        new Preset("warm_golden_hour", "Golden Hour", 1.20, 1.08, 4, 0.68, 0.05, 6, 0.12, 0),
        new Preset("cool_moody", "Blue Hour", 0.92, 1.16, -2, -0.52, 0.08, 10, 0.26, 0),
        new Preset("ccd_y2k", "CCD / Y2K", 1.22, 1.12, 4, -0.10, 0.0, 4, 0.06, 0),
        new Preset("soft_glow", "Soft Glow", 0.94, 0.90, 8, 0.22, 0.14, 4, 0.08, 0),
        new Preset("fisheye", "Fisheye", 1.12, 1.0, 0, 0, 0, 5.1, 0, 0),
        // Classic Locket iOS & Film recipes
        new Preset("leica_m6", "Leica M6", 0.92, 1.05, 0, 0.5, 0.10, 14, 0.25, 0),
        new Preset("funsaver", "FunSaver", 1.15, 0.98, 12, 0.7, 0.05, 10, 0.10, 0),
        new Preset("polaroid_600", "Polaroid 600", 0.85, 0.92, 18, 0.4, 0.35, 6, 0.12, 0),
        new Preset("instax_mini_12", "Instax Mini 12", 0.90, 0.95, 22, 0.2, 0.25, 4, 0.05, 0),
        new Preset("kx_portra400", "Portra 400", 1.08, 0.94, 0, 0.36, 0.105, 8, 0.15, 0),
        new Preset("kx_cinestill800t", "CineStill 800T", 1.16, 1.22, 0, -0.52, 0.05, 12, 0.25, 0),
        new Preset("super_8", "Super 8", 0.80, 0.95, 6, 1.0, 0.30, 28, 0.40, 0),
        new Preset("vhs", "VHS", 0.70, 1.00, 0, 0.2, 0.20, 24, 0.20, 0),
    };

    static {
        presetFor(ORIGINAL_ID).category = "All";

        Preset cpm35 = presetFor("cpm35");
        cpm35.colorMode = 5;
        cpm35.category = "Dazz iOS";
        cpm35.halation = 0.26;
        cpm35.bloom = 0.14;
        cpm35.exposureEv = 0.10;

        Preset cybershot = presetFor("cybershot");
        cybershot.colorMode = 2;
        cybershot.category = "Dazz iOS";
        cybershot.exposureEv = 0.14;
        cybershot.sharpRadius = 1.0;
        cybershot.sharpAmount = 0.50;
        cybershot.ca = 0.0018;
        cybershot.previewChromaticAberration = true;

        Preset digicam = presetFor("digicam");
        digicam.colorMode = 7;
        digicam.category = "Dazz iOS";
        digicam.bloom = 0.22;
        digicam.bloomThreshold = 0.74;
        digicam.exposureEv = 0.12;
        digicam.sharpRadius = 1.0;
        digicam.sharpAmount = 0.38;

        Preset grd = presetFor("grd");
        grd.colorMode = 4;
        grd.category = "Dazz iOS";
        grd.sharpRadius = 1.0;
        grd.sharpAmount = 0.55;
        grd.darkGrain = 0.025;

        Preset classicU = presetFor("classic_u");
        classicU.colorMode = 5;
        classicU.category = "Dazz iOS";
        classicU.halation = 0.22;
        classicU.exposureEv = 0.06;

        Preset instC = presetFor("inst_c");
        instC.colorMode = 12;
        instC.category = "Instant";
        instC.exposureEv = 0.18;
        instC.cornerBlur = 0.22;

        Preset f135sr = presetFor("film_135sr");
        f135sr.colorMode = 4;
        f135sr.category = "Dazz iOS";
        f135sr.halation = 0.16;

        Preset fqsR = presetFor("fqs_r");
        fqsR.colorMode = 6;
        fqsR.category = "Dazz iOS";
        fqsR.halation = 0.18;
        fqsR.exposureEv = 0.08;

        Preset nt16 = presetFor("nt16");
        nt16.colorMode = 11;
        nt16.category = "Dazz iOS";
        nt16.halation = 0.34;
        nt16.grainSize = 1.3;

        Preset meitu = presetFor("meitu_pink");
        meitu.colorMode = 7;
        meitu.category = "Beauty iOS";
        meitu.bloom = 0.30;
        meitu.bloomThreshold = 0.68;
        meitu.exposureEv = 0.15;

        Preset soda = presetFor("soda_kr");
        soda.colorMode = 12;
        soda.category = "Beauty iOS";
        soda.bloom = 0.24;
        soda.bloomThreshold = 0.72;
        soda.exposureEv = 0.14;

        Preset paris = presetFor("paris_dream");
        paris.colorMode = 11;
        paris.category = "Beauty iOS";
        paris.bloom = 0.34;
        paris.bloomThreshold = 0.66;
        paris.centerBlur = 0.08;
        paris.exposureEv = 0.16;

        Preset tokyoBw = presetFor("tokyo_bw");
        tokyoBw.colorMode = 3;
        tokyoBw.category = "Film";
        tokyoBw.exposureEv = 0.08;

        Preset cyber = presetFor("cyberpunk");
        cyber.colorMode = 2;
        cyber.category = "Special";
        cyber.bloom = 0.32;
        cyber.bloomThreshold = 0.64;
        cyber.ca = 0.0032;
        cyber.previewChromaticAberration = true;

        Preset kodak = presetFor("kodak_gold");
        kodak.colorMode = 5;
        kodak.category = "Film";
        kodak.halation = 0.18;
        kodak.exposureEv = 0.08;

        Preset fuji = presetFor("fuji_classic");
        fuji.colorMode = 4;
        fuji.category = "Film";
        fuji.clip = 0.97;

        Preset noir = presetFor("bw_noir");
        noir.colorMode = 3;
        noir.category = "Film";
        noir.darkGrain = 0.03;

        Preset golden = presetFor("warm_golden_hour");
        golden.colorMode = 7;
        golden.category = "Special";
        golden.halation = 0.30;
        golden.bloom = 0.28;
        golden.bloomThreshold = 0.72;

        Preset cool = presetFor("cool_moody");
        cool.colorMode = 11;
        cool.category = "Film";
        cool.halation = 0.22;

        Preset ccd = presetFor("ccd_y2k");
        ccd.colorMode = 2;
        ccd.category = "Digital";
        ccd.exposureEv = 0.12;
        ccd.clip = 0.96;
        ccd.ca = 0.0022;
        ccd.sharpRadius = 1.0;
        ccd.sharpAmount = 0.45;
        ccd.previewChromaticAberration = true;

        Preset glow = presetFor("soft_glow");
        glow.colorMode = 11;
        glow.category = "Special";
        glow.bloom = 0.42;
        glow.bloomThreshold = 0.65;
        glow.centerBlur = 0.12;
        glow.cornerBlur = 0.18;

        Preset fisheye = presetFor("fisheye");
        fisheye.category = "Special";
        fisheye.colorMode = 12;
        fisheye.tones = new double[]{0, 0.23, 0.50, 0.78, 1};
        fisheye.tonePositions = new double[]{0, 0.25, 0.50, 0.75, 1};
        fisheye.ca = 1.0 / 240.0;
        fisheye.fisheyeK = 0.35;
        fisheye.sharpRadius = 1.0;
        fisheye.sharpAmount = 0.6;
        fisheye.previewChromaticAberration = true;

        Preset leica = presetFor("leica_m6");
        leica.colorMode = 5;
        leica.category = "Film";
        leica.halation = 0.35;
        leica.bloom = 0.15;

        Preset funsaver = presetFor("funsaver");
        funsaver.colorMode = 5;
        funsaver.category = "Film";
        funsaver.exposureEv = 0.2;

        Preset polaroid = presetFor("polaroid_600");
        polaroid.colorMode = 12;
        polaroid.category = "Instant";
        polaroid.cornerBlur = 0.3;
        polaroid.exposureEv = 0.1;

        Preset instax = presetFor("instax_mini_12");
        instax.colorMode = 11;
        instax.category = "Instant";
        instax.exposureEv = 0.25;

        Preset portra = presetFor("kx_portra400");
        portra.colorMode = 5;
        portra.category = "Film";
        portra.halation = 0.20;

        Preset cinestill = presetFor("kx_cinestill800t");
        cinestill.colorMode = 11;
        cinestill.category = "Film";
        cinestill.halation = 0.55;
        cinestill.bloom = 0.20;

        Preset super8 = presetFor("super_8");
        super8.colorMode = 7;
        super8.category = "Special";
        super8.leak = 0.50;
        super8.dust = 0.55;
        super8.grainSize = 1.6;

        Preset vhs = presetFor("vhs");
        vhs.colorMode = 6;
        vhs.category = "Special";
        vhs.ca = 0.004;
        vhs.grainSize = 2.0;
        vhs.previewChromaticAberration = true;
    }

    private LocketFilmStyle() { }

    public static Preset[] presets() {
        return PRESETS;
    }

    public static Preset presetFor(String id) {
        if (id != null && !"original".equals(id)) {
            for (Preset preset : PRESETS) {
                if (preset.id.equals(id)) {
                    return preset;
                }
            }
        }
        return PRESETS[0];
    }

    public static String labelFor(String id) {
        return presetFor(id).label;
    }

    public static void cyclePreset() {
        String current = LocketSettings.getFilmStyleId();
        int idx = 0;
        for (int i = 0; i < PRESETS.length; i++) {
            if (PRESETS[i].id.equals(current)) {
                idx = i;
                break;
            }
        }
        int next = (idx + 1) % PRESETS.length;
        LocketSettings.setFilmStyleId(PRESETS[next].id);
    }

    public static Bitmap applyFilterOnly(Bitmap bitmap) {
        if (!LocketSettings.cameraPatchRegistered()) {
            return bitmap;
        }
        Bitmap beautified = LocketBeautyEngine.applyCurrent(bitmap);
        Bitmap graded = apply(beautified, LocketSettings.getFilmStyleId());
        if (beautified != bitmap && beautified != graded && !beautified.isRecycled()) {
            beautified.recycle();
        }
        return graded;
    }

    private static boolean isAlreadyGraded(Bitmap bitmap) {
        if (bitmap == null) return false;
        synchronized (GRADED_BITMAPS) {
            return Boolean.TRUE.equals(GRADED_BITMAPS.get(bitmap));
        }
    }

    private static Bitmap markGraded(Bitmap bitmap) {
        if (bitmap != null) {
            synchronized (GRADED_BITMAPS) {
                GRADED_BITMAPS.put(bitmap, Boolean.TRUE);
            }
        }
        return bitmap;
    }

    /**
     * Converts any bitmap (including API 26+ Bitmap.Config.HARDWARE) into a mutable software
     * ARGB_8888 copy so Canvas/getPixels operations never fail with IllegalStateException.
     */
    static Bitmap toMutableSoftwareBitmap(Bitmap src) {
        if (src == null || src.isRecycled()) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= 0 || h <= 0) return null;
        if (Build.VERSION.SDK_INT >= 26 && src.getConfig() == Bitmap.Config.HARDWARE) {
            Bitmap copy = src.copy(Bitmap.Config.ARGB_8888, true);
            if (copy != null) return copy;
        }
        Bitmap work = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        new Canvas(work).drawBitmap(src, 0f, 0f, null);
        return work;
    }

    /**
     * Hooked into Locket's CaptureState constructor so captured photos immediately display the
     * active film filter, beauty preset, and frame on the "Gửi đến..." screen (and when saved).
     * Idempotent across CaptureState.copy(...) calls.
     */
    public static Bitmap applyForCaptureState(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()
                || !LocketSettings.cameraPatchRegistered()
                || LocketPhotobooth.isSessionActive()) {
            return bitmap;
        }
        if (isAlreadyGraded(bitmap)) {
            return bitmap;
        }
        Bitmap out = applyCurrent(bitmap);
        markGraded(out);
        if (out != bitmap) {
            markGraded(bitmap);
        }
        return out;
    }

    /**
     * Records whether the source bitmap entering Bitmap.createScaledBitmap in Locket's upload or
     * draft writer was already graded in CaptureState, preventing double-grading.
     */
    public static void beginScaleSource(Bitmap source) {
        SCALE_SOURCE_GRADED.set(isAlreadyGraded(source));
    }

    /**
     * Runs right after Bitmap.createScaledBitmap in upload/draft writers: preserves graded bitmaps
     * untouched and still grades any bitmap path that bypassed CaptureState.
     */
    public static Bitmap applyCurrentAfterScale(Bitmap scaled) {
        Boolean sourceGraded = SCALE_SOURCE_GRADED.get();
        SCALE_SOURCE_GRADED.remove();
        if (scaled == null || scaled.isRecycled()) {
            return scaled;
        }
        if (Boolean.TRUE.equals(sourceGraded) || isAlreadyGraded(scaled)) {
            return markGraded(scaled);
        }
        return markGraded(applyCurrent(scaled));
    }

    public static Bitmap applyCurrent(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled() || !LocketSettings.cameraPatchRegistered()) {
            return bitmap;
        }
        Bitmap out = applyFilterOnly(bitmap);
        if (!LocketPhotobooth.isSessionActive()) {
            String frameId = LocketSettings.getCameraFrameId();
            if (LocketOverlayFrames.isActive(frameId)) {
                out = LocketOverlayFrames.compositeOnBitmap(LocketSettings.getAppContext(), out, frameId);
            }
            String animId = LocketSettings.getAnimatedFrameId();
            if (LocketAnimatedFrames.isActive(animId)) {
                out = LocketAnimatedFrames.compositeOnBitmap(out, animId, LocketSettings.getFrameSignature());
            }
        }
        return out;
    }

    public static Bitmap apply(Bitmap bitmap, String presetId) {
        Preset preset = presetFor(presetId);
        if (bitmap == null || preset == PRESETS[0] || bitmap.isRecycled()) {
            return bitmap;
        }
        try {
            Bitmap work = toMutableSoftwareBitmap(bitmap);
            if (work == null) {
                return bitmap;
            }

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
            return work;
        } catch (Throwable ignored) {
            return bitmap;
        }
    }

    public static int[] applyToPixel(Preset preset, int r, int g, int b,
                                     int x, int y, int width, int height) {
        double[] rgb = new double[3];
        int[] out = new int[3];
        applyToPixelInto(preset, r, g, b, x, y, width, height, rgb, out);
        return out;
    }

    private static void applyToPixelInto(Preset preset, int r, int g, int b,
                                         int x, int y, int width, int height,
                                         double[] rgb, int[] out) {
        gradePixelInto(preset, r, g, b, rgb);
        double red = rgb[0];
        double green = rgb[1];
        double blue = rgb[2];

        if (preset.posterizeSteps > 0) {
            double levels = preset.posterizeSteps - 1;
            red = Math.round(red / 255.0 * levels) * 255.0 / levels;
            green = Math.round(green / 255.0 * levels) * 255.0 / levels;
            blue = Math.round(blue / 255.0 * levels) * 255.0 / levels;
        }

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

        if (preset.grain > 0) {
            double luma = (0.2126 * clamp(red) + 0.7152 * clamp(green) + 0.0722 * clamp(blue)) / 255.0;
            double weight;
            if (preset.colorMode == 1 || preset.colorMode == 2) {
                weight = 0.25 + 0.75 * smoothstep(0.55, 1.0, luma);
            } else if (preset.colorMode == 3 || preset.colorMode == 5 || preset.colorMode == 6) {
                weight = 0.35 + 0.65 * (4.0 * luma * (1.0 - luma));
            } else {
                weight = 1.0 - luma * 0.6;
            }
            int cellX = (int) Math.floor(x / Math.max(1.0, preset.grainSize));
            int cellY = (int) Math.floor(y / Math.max(1.0, preset.grainSize));
            double mono = (hash01(cellX, cellY) - 0.5) * 2.0;
            red += mono * preset.grain * weight;
            green += mono * preset.grain * weight;
            blue += mono * preset.grain * weight;
            if (preset.darkGrain > 0) {
                double dark = (hash01(cellX + 733, cellY + 389) - 0.5) * 2.0
                    * preset.darkGrain * 255.0 * (1.0 - luma);
                red += dark;
                green += dark;
                blue += dark;
            }
        }

        out[0] = clamp(red);
        out[1] = clamp(green);
        out[2] = clamp(blue);
    }

    static double[] gradePixel(Preset preset, double r255, double g255, double b255) {
        double[] out = new double[3];
        gradePixelInto(preset, r255, g255, b255, out);
        return out;
    }

    private static void gradePixelInto(Preset preset, double r255, double g255, double b255, double[] graded) {
        double red = r255 * (1.0 + 0.14 * preset.warmth);
        double green = g255 * (1.0 + 0.02 * preset.warmth);
        double blue = b255 * (1.0 - 0.16 * preset.warmth);
        double exposure = Math.pow(2.0, preset.exposureEv + preset.postExposure);
        red *= exposure;
        green *= exposure;
        blue *= exposure;

        double r01 = Math.min(1.0, Math.max(0.0, red / 255.0));
        double g01 = Math.min(1.0, Math.max(0.0, green / 255.0));
        double b01 = Math.min(1.0, Math.max(0.0, blue / 255.0));
        double y = 0.2126 * r01 + 0.7152 * g01 + 0.0722 * b01;

        double cr = lerp(y, r01, preset.saturation);
        double cg = lerp(y, g01, preset.saturation);
        double cb = lerp(y, b01, preset.saturation);

        if (preset.saturation <= 0.001) {
            graded[0] = y;
            graded[1] = y;
            graded[2] = y;
        } else {
            double low = 1.0 - smoothstep(0.0, 0.50, y);
            double high = smoothstep(0.45, 0.90, y);
            double mid = 4.0 * y * (1.0 - y);
            double mask = smoothstep(0.0, 0.08, y) * (1.0 - smoothstep(0.9, 1.0, y));
            double blueDom = Math.max(0.0, cb - Math.max(cr, cg));
            double redDom = Math.max(0.0, cr - Math.max(cg, cb));
            switch (preset.colorMode) {
                case 2: {
                    double cyan = Math.max(0.0, Math.min(cg, cb) - cr);
                    double magenta = Math.max(0.0, Math.min(cr, cb) - cg);
                    graded[0] = cr + 0.02 * redDom - 0.05 * magenta;
                    graded[1] = cg - 0.04 * cyan;
                    graded[2] = cb + 0.10 * (magenta + cyan);
                    break;
                }
                case 4: {
                    cr += -0.15 * 0.07 * low * mask;
                    cb += -0.1 * 0.07 * low * mask;
                    double warm = smoothstep(0.02, 0.15, cr - cb)
                        * (1.0 - smoothstep(0.12, 0.35, cr - cg))
                        * smoothstep(0.3, 0.7, y);
                    graded[0] = cr + 0.018 * mask * warm;
                    graded[1] = cg - 0.006 * mask * warm;
                    graded[2] = cb + 0.01 * mask * warm;
                    break;
                }
                case 5:
                    graded[0] = cr + mask * (0.035 * (low + 0.5 * mid) + 0.016 * high) + 0.20 * low * blueDom;
                    graded[1] = cg + mask * (0.012 * (low + 0.5 * mid) - 0.012 * high) - 0.08 * low * blueDom;
                    graded[2] = cb + mask * (-0.028 * (low + 0.5 * mid) - 0.018 * high) + 0.02 * low * blueDom;
                    break;
                case 6:
                    graded[0] = cr + mask * (-0.07 * 0.05 * low) - 0.02 * blueDom;
                    graded[1] = cg + 0.10 * blueDom;
                    graded[2] = cb + mask * (-0.15 * 0.05 * low);
                    break;
                case 7: {
                    double cr2 = cr + low * -0.04 + high * 0.06;
                    double cg2 = cg + low * 0.02 + high * -0.01;
                    double cb2 = cb + low * 0.06 + high * 0.02;
                    graded[0] = cr2 + 0.06 * preset.warmth * mid;
                    graded[1] = cg2 + 0.02 * preset.warmth * mid;
                    graded[2] = cb2 - 0.06 * preset.warmth * mid;
                    break;
                }
                case 11: {
                    double greenDom = Math.max(0.0, cg - Math.max(cr, cb));
                    double nr = cr * 1.02 + blueDom * -0.02 + redDom * 0.01 + greenDom * 0.02 + low * mask * 0.01;
                    double ng = cg * 1.0 + blueDom * 0.02 + redDom * 0.005 + greenDom * -0.015;
                    double nb = cb * 0.98 + blueDom * 0.01 + redDom * -0.01 + greenDom * -0.01 + low * mask * -0.01;
                    graded[0] = nr;
                    graded[1] = ng * lerp(1.0, 0.99, high);
                    graded[2] = nb * lerp(1.0, 0.965, high);
                    break;
                }
                case 12:
                    graded[0] = (cr - 0.5) * 1.06 + 0.5 + blueDom * -0.01;
                    graded[1] = (cg - 0.5) * 1.06 + 0.5;
                    graded[2] = (cb - 0.5) * 1.06 + 0.5 + blueDom * 0.02;
                    break;
                default:
                    graded[0] = cr;
                    graded[1] = cg;
                    graded[2] = cb;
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
        if (preset.tones != null && preset.tonePositions != null) {
            for (int i = 0; i < 3; i++) {
                graded[i] = applyToneCurve(preset.tones, preset.tonePositions, graded[i] / 255.0) * 255.0;
            }
        }
    }

    static double applyToneCurve(double[] tones, double[] positions, double value) {
        if (tones == null || positions == null || tones.length == 0 || tones.length != positions.length) {
            return value;
        }
        if (value <= positions[0]) return tones[0];
        for (int i = 1; i < positions.length; i++) {
            if (value <= positions[i]) {
                double span = positions[i] - positions[i - 1];
                if (span <= 0) return tones[i];
                double t = (value - positions[i - 1]) / span;
                return tones[i - 1] + t * (tones[i] - tones[i - 1]);
            }
        }
        return tones[tones.length - 1];
    }

    private static void gradeLoopInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        double[] scratchRgb = new double[3];
        int[] outRgb = new int[3];
        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                int argb = pixels[row + x];
                applyToPixelInto(preset,
                    (argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF,
                    x, y, width, height, scratchRgb, outRgb);
                pixels[row + x] = (argb & 0xFF000000) | (outRgb[0] << 16) | (outRgb[1] << 8) | outRgb[2];
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
    }

    private static void warpInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] src = new int[width * height];
        bitmap.getPixels(src, 0, width, 0, 0, width, height);
        int[] dst = new int[width * height];
        double minDim = Math.min(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double dx = (x + 0.5) - width / 2.0;
                double dy = (y + 0.5) - height / 2.0;
                double cx = dx / minDim;
                double cy = dy / minDim;
                double r2 = 4.0 * (cx * cx + cy * cy);
                double scale = 1.0 + preset.barrel * r2;
                if (preset.fisheyeK != 0) {
                    double k = Math.max(preset.fisheyeK, -0.45);
                    scale = (1.0 + k * r2) / (1.0 + 2.0 * k);
                }
                double sx = width / 2.0 + scale * dx - 0.5;
                double sy = height / 2.0 + scale * dy - 0.5;
                double shiftX = preset.ca * dx;
                double shiftY = preset.ca * dy;
                int r = sampleChannel(src, width, height, sx + shiftX, sy + shiftY, 16);
                int g = sampleChannel(src, width, height, sx, sy, 8);
                int b = sampleChannel(src, width, height, sx - shiftX, sy - shiftY, 0);
                dst[y * width + x] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        }
        bitmap.setPixels(dst, 0, width, 0, 0, width, height);
    }

    private static int sampleChannel(int[] pixels, int width, int height, double fx, double fy, int shift) {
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
        return clamp((v00 * (1 - tx) + v10 * tx) * (1 - ty) + (v01 * (1 - tx) + v11 * tx) * ty);
    }

    private static void sharpenInPlace(Bitmap bitmap, Preset preset) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] src = new int[width * height];
        bitmap.getPixels(src, 0, width, 0, 0, width, height);
        int[] dst = src.clone();
        int half = Math.max(1, (int) Math.round(preset.sharpRadius));
        double sigma = Math.max(0.5, preset.sharpRadius);
        double[] weights = new double[half * 2 + 1];
        double sum = 0;
        for (int i = -half; i <= half; i++) {
            double w = Math.exp(-(i * i) / (2.0 * sigma * sigma));
            weights[i + half] = w;
            sum += w;
        }
        for (int i = 0; i < weights.length; i++) weights[i] /= sum;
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
                int value = clamp(original + preset.sharpAmount * (original - blurred[i]));
                dst[i] = (dst[i] & ~(0xFF << shift)) | (value << shift);
            }
        }
        bitmap.setPixels(dst, 0, width, 0, 0, width, height);
    }

    private static void blurMixInPlace(Bitmap bitmap, Preset preset) {
        if (preset.halation <= 0 && preset.bloom <= 0 && preset.centerBlur <= 0 && preset.cornerBlur <= 0) {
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
                double wBloom = preset.bloom * smoothstep(preset.bloomThreshold, 1.0, luma);
                double wBlur = preset.centerBlur * (1.0 - Math.min(radius, 1.0)) + preset.cornerBlur * Math.min(radius, 1.0);
                double w = Math.min(1.0, wHal + wBloom + wBlur);
                if (w <= 0) continue;
                int alpha = (argb >>> 24) & 0xFF;
                int br = clamp(((blur[i] >> 16) & 0xFF) * (1.0 + 0.5 * Math.min(1.0, wHal * 2.0)));
                int bg = clamp(((blur[i] >> 8) & 0xFF) * 0.9);
                int bb = clamp((blur[i] & 0xFF) * 0.85);
                orig[i] = (alpha << 24)
                    | (clamp(r + (br - r) * w) << 16)
                    | (clamp(g + (bg - g) * w) << 8)
                    | clamp(b + (bb - b) * w);
            }
        }
        bitmap.setPixels(orig, 0, width, 0, 0, width, height);
    }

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
                    double edge = Math.max(0.0, 1.0 - (x / (double) width * 0.7 + y / (double) height * 0.5));
                    double amount = preset.leak * edge * edge * (0.4 + 0.6 * leakSeed);
                    r = clamp(r + 90 * amount);
                    g = clamp(g + 38 * amount);
                    b = clamp(b + 8 * amount);
                }
                if (preset.dust > 0) {
                    double h = hash01(x / 3, (y / 3) + (int) (tick & 0x3FF));
                    if (h > 1.0 - 0.0022 * preset.dust) {
                        int v = h > 0.9993 ? 235 : 25;
                        r = v; g = v; b = v;
                    }
                }
                pixels[i] = (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
    }

    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }

    private static double smoothstep(double edge0, double edge1, double x) {
        double t = Math.min(1.0, Math.max(0.0, (x - edge0) / (edge1 - edge0)));
        return t * t * (3.0 - 2.0 * t);
    }

    private static int clamp(double value) {
        return value < 0 ? 0 : (value > 255 ? 255 : (int) Math.round(value));
    }

    private static double hash01(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        h ^= h >> 16;
        return (h & 0xFFFF) / 65535.0;
    }

    // ------------------------------------------------------------------
    // Material 3 Film Preset Picker Dialog
    // ------------------------------------------------------------------

    public static void showFilmPicker(Activity activity, Runnable onPicked) {
        if (activity == null || activity.isFinishing()) return;
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF18181B);
        bg.setCornerRadius(dp(activity, 24));
        bg.setStroke(2, 0xFF2C2C32);
        root.setBackground(bg);
        root.setPadding(dp(activity, 16), dp(activity, 16), dp(activity, 16), dp(activity, 16));

        TextView title = new TextView(activity);
        title.setText("Film & Lens Styles");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTextColor(0xFFF5F5F7);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, dp(activity, 12));
        root.addView(title);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        String activeId = LocketSettings.getFilmStyleId();

        for (Preset preset : PRESETS) {
            boolean selected = preset.id.equals(activeId);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setColor(selected ? 0x33FFB000 : 0xFF232328);
            rowBg.setCornerRadius(dp(activity, 14));
            if (selected) rowBg.setStroke(2, 0xFFFFB000);
            row.setBackground(rowBg);

            View swatch = new View(activity);
            int[] rgb = applyToPixel(preset, 210, 165, 125, 50, 50, 100, 100);
            GradientDrawable swBg = new GradientDrawable();
            swBg.setShape(GradientDrawable.OVAL);
            swBg.setColor(Color.rgb(rgb[0], rgb[1], rgb[2]));
            swBg.setStroke(2, 0x44FFFFFF);
            swatch.setBackground(swBg);
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(dp(activity, 24), dp(activity, 24));
            swLp.rightMargin = dp(activity, 12);
            row.addView(swatch, swLp);

            LinearLayout textCol = new LinearLayout(activity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            TextView tv = new TextView(activity);
            tv.setText(preset.label);
            tv.setTextColor(selected ? 0xFFFFB000 : 0xFFF5F5F7);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            if (selected) tv.setTypeface(Typeface.DEFAULT_BOLD);
            textCol.addView(tv);

            TextView cat = new TextView(activity);
            cat.setText(preset.category);
            cat.setTextColor(0xFFA1A1AA);
            cat.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            textCol.addView(cat);
            row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            row.setOnClickListener(v -> {
                LocketSettings.setFilmStyleId(preset.id);
                dialog.dismiss();
                if (onPicked != null) onPicked.run();
            });

            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rLp.bottomMargin = dp(activity, 8);
            list.addView(row, rLp);
        }
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 420)));

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(dp(activity, 320), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
