package app.aqua.extension.locket.camera;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.media.FaceDetector;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Pure-Android offline Portrait Beauty & Makeup engine (zero third-party dependencies):
 * - Edge-preserving skin-tone smoothing (YCbCr skin mask keeps eyes/hair/eyebrows sharp)
 * - Natural brightening & tone lift
 * - On-device FaceDetector cheek blush & soft feathered lip tint
 */
@SuppressWarnings("unused")
public final class LocketBeautyEngine {

    public static final String NONE_ID = "none";

    public static final class Preset {
        public final String id;
        public final String label;
        public final String icon;
        public final float smoothStrength;   // 0..1
        public final float brightenLift;     // 0..1
        public final float blushAlpha;       // 0..1
        public final int blushColor;
        public final float lipAlpha;         // 0..1
        public final int lipColor;
        public final int previewSwatch;

        Preset(
            String id,
            String label,
            String icon,
            float smoothStrength,
            float brightenLift,
            float blushAlpha,
            int blushColor,
            float lipAlpha,
            int lipColor,
            int previewSwatch
        ) {
            this.id = id;
            this.label = label;
            this.icon = icon;
            this.smoothStrength = smoothStrength;
            this.brightenLift = brightenLift;
            this.blushAlpha = blushAlpha;
            this.blushColor = blushColor;
            this.lipAlpha = lipAlpha;
            this.lipColor = lipColor;
            this.previewSwatch = previewSwatch;
        }
    }

    public static final Preset[] PRESETS = {
        new Preset(NONE_ID, "Tắt", "✕", 0f, 0f, 0f, 0, 0f, 0, 0xFF23232A),
        new Preset("natural", "Tự nhiên", "✨", 0.42f, 0.14f, 0.16f, 0xFFFF8BA7, 0.22f, 0xFFE85D75, 0xFFE8A598),
        new Preset("korean", "Hàn Quốc", "🍑", 0.58f, 0.22f, 0.22f, 0xFFFF96A8, 0.28f, 0xFFE6496C, 0xFFFFB5C2),
        new Preset("rosy", "Hồng Hào", "🌸", 0.50f, 0.16f, 0.28f, 0xFFFF6B93, 0.32f, 0xFFD9385A, 0xFFF472B6),
        new Preset("clear", "Trong Trẻo", "💧", 0.36f, 0.24f, 0.10f, 0xFFFFA8BA, 0.14f, 0xFFEB6E85, 0xFFBAE6FD),
    };

    private LocketBeautyEngine() { }

    public static boolean isActive(String id) {
        return id != null && !id.isEmpty() && !NONE_ID.equals(id) && findById(id) != PRESETS[0];
    }

    public static Preset findById(String id) {
        if (id != null) {
            for (Preset p : PRESETS) {
                if (p.id.equals(id)) return p;
            }
        }
        return PRESETS[0];
    }

    public static String labelFor(String id) {
        return findById(id).label;
    }

    public static Bitmap applyCurrent(Bitmap src) {
        if (!LocketSettings.cameraPatchRegistered()) return src;
        String id = LocketSettings.getBeautyPresetId();
        return apply(src, id);
    }

    public static Bitmap apply(Bitmap src, String presetId) {
        Preset preset = findById(presetId);
        if (src == null || src.isRecycled() || preset == PRESETS[0]) {
            return src;
        }
        try {
            int w = src.getWidth();
            int h = src.getHeight();
            if (w < 16 || h < 16) return src;

            Bitmap work = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            new Canvas(work).drawBitmap(src, 0f, 0f, null);

            // 1. Edge-preserving YCbCr skin-mask smoothing + natural radiance brighten
            applySkinSmoothAndBrighten(work, preset);

            // 2. Offline FaceDetector blush & lip tint (runs on tiny RGB_565 copy in ~15ms)
            if (preset.blushAlpha > 0f || preset.lipAlpha > 0f) {
                applyFaceMakeup(work, preset);
            }
            return work;
        } catch (Throwable ignored) {
            return src;
        }
    }

    private static void applySkinSmoothAndBrighten(Bitmap bmp, Preset preset) {
        int w = bmp.getWidth();
        int h = bmp.getHeight();

        // Low-frequency smooth layer via bilinear downscale + upscale
        int smallW = Math.max(8, w / 6);
        int smallH = Math.max(8, h / 6);
        Bitmap small = Bitmap.createScaledBitmap(bmp, smallW, smallH, true);
        Bitmap smooth = Bitmap.createScaledBitmap(small, w, h, true);
        small.recycle();

        int[] origPx = new int[w * h];
        int[] smoothPx = new int[w * h];
        bmp.getPixels(origPx, 0, w, 0, 0, w, h);
        smooth.getPixels(smoothPx, 0, w, 0, 0, w, h);
        smooth.recycle();

        float smoothK = preset.smoothStrength;
        float lift = preset.brightenLift;

        for (int i = 0; i < origPx.length; i++) {
            int argb = origPx[i];
            int a = (argb >>> 24) & 0xFF;
            int r = (argb >> 16) & 0xFF;
            int g = (argb >> 8) & 0xFF;
            int b = argb & 0xFF;

            // Fast integer YCbCr skin-tone detector
            float cb = 128f - 0.1687f * r - 0.3313f * g + 0.5000f * b;
            float cr = 128f + 0.5000f * r - 0.4187f * g - 0.0813f * b;
            boolean isSkin = (cb >= 77f && cb <= 128f && cr >= 132f && cr <= 174f && r > 65 && r > g && r > b);

            float nr = r;
            float ng = g;
            float nb = b;

            if (isSkin && smoothK > 0f) {
                int sArg = smoothPx[i];
                int sr = (sArg >> 16) & 0xFF;
                int sg = (sArg >> 8) & 0xFF;
                int sb = sArg & 0xFF;
                int diff = Math.abs(r - sr) + Math.abs(g - sg) + Math.abs(b - sb);
                // Edge-preserving bilateral falloff so eyes, brows, and lips stay sharp
                if (diff < 78) {
                    float edgeWeight = 1f - (diff / 78f);
                    float wMix = smoothK * edgeWeight;
                    nr = r + (sr - r) * wMix;
                    ng = g + (sg - g) * wMix;
                    nb = b + (sb - b) * wMix;
                }
                // Extra gentle skin brightening + slight rosy warmth
                if (lift > 0f) {
                    nr += (255f - nr) * (lift * 0.42f);
                    ng += (255f - ng) * (lift * 0.36f);
                    nb += (255f - nb) * (lift * 0.34f);
                }
            } else if (lift > 0f) {
                // Subtle global radiance lift so background blends harmoniously
                float globalLift = lift * 0.14f;
                nr += (255f - nr) * globalLift;
                ng += (255f - ng) * globalLift;
                nb += (255f - nb) * globalLift;
            }

            origPx[i] = (a << 24)
                | (clamp((int) Math.round(nr)) << 16)
                | (clamp((int) Math.round(ng)) << 8)
                | clamp((int) Math.round(nb));
        }
        bmp.setPixels(origPx, 0, w, 0, 0, w, h);
    }

    private static void applyFaceMakeup(Bitmap bmp, Preset preset) {
        int w = bmp.getWidth();
        int h = bmp.getHeight();

        // FaceDetector requires RGB_565 with even width
        int detMax = 320;
        float scale = Math.min(1f, detMax / (float) Math.max(w, h));
        int dw = Math.max(32, (Math.round(w * scale) / 2) * 2);
        int dh = Math.max(32, Math.round(h * scale));

        Bitmap scaled = Bitmap.createScaledBitmap(bmp, dw, dh, true);
        Bitmap rgb565 = scaled.copy(Bitmap.Config.RGB_565, false);
        if (scaled != bmp && !scaled.isRecycled()) scaled.recycle();
        if (rgb565 == null) return;

        FaceDetector.Face[] faces = new FaceDetector.Face[3];
        int found;
        try {
            FaceDetector detector = new FaceDetector(dw, dh, faces.length);
            found = detector.findFaces(rgb565, faces);
        } finally {
            rgb565.recycle();
        }
        if (found <= 0) return;

        float sx = w / (float) dw;
        float sy = h / (float) dh;
        Canvas canvas = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        PointF mid = new PointF();

        for (int i = 0; i < found; i++) {
            FaceDetector.Face face = faces[i];
            if (face == null || face.confidence() < 0.35f) continue;
            face.getMidPoint(mid);
            float eyeDist = face.eyesDistance() * sx;
            if (eyeDist < w * 0.04f) continue;

            float fx = mid.x * sx;
            float fy = mid.y * sy;

            // Soft radial cheek blush (left & right cheeks)
            if (preset.blushAlpha > 0f) {
                float blushR = eyeDist * 0.44f;
                int blushCenter = withAlpha(preset.blushColor, preset.blushAlpha);
                int blushEdge = withAlpha(preset.blushColor, 0f);
                float[] cheekXs = {fx - eyeDist * 0.62f, fx + eyeDist * 0.62f};
                float cheekY = fy + eyeDist * 0.56f;
                for (float cx : cheekXs) {
                    p.setShader(new RadialGradient(cx, cheekY, blushR,
                        blushCenter, blushEdge, Shader.TileMode.CLAMP));
                    canvas.drawCircle(cx, cheekY, blushR, p);
                }
            }

            // Soft feathered lip tint (elliptical radial gradient scaled to natural mouth proportions)
            if (preset.lipAlpha > 0f) {
                float lipX = fx;
                float lipY = fy + eyeDist * 1.04f;
                float lipRx = eyeDist * 0.36f;
                float lipRy = eyeDist * 0.14f;
                int lipCenter = withAlpha(preset.lipColor, preset.lipAlpha);
                int lipMid = withAlpha(preset.lipColor, preset.lipAlpha * 0.55f);
                int lipEdge = withAlpha(preset.lipColor, 0f);

                int save = canvas.save();
                canvas.translate(lipX, lipY);
                canvas.scale(1f, lipRy / Math.max(1f, lipRx));
                p.setShader(new RadialGradient(0f, 0f, lipRx,
                    new int[]{lipCenter, lipMid, lipEdge},
                    new float[]{0f, 0.58f, 1f},
                    Shader.TileMode.CLAMP));
                canvas.drawCircle(0f, 0f, lipRx, p);
                canvas.restoreToCount(save);
            }
        }
    }

    private static int withAlpha(int rgb, float alpha01) {
        int a = clamp(Math.round(alpha01 * 255f));
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : Math.min(255, v);
    }
}
