package nl.johninnl.soundcloud;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;

/**
 * Renders RemoteViews-compatible dark glassmorphism card backgrounds and rounded artwork bitmaps.
 */
final class GlassWidgetRenderer {

    private static final int MAX_BG_PIXELS = 98_000;
    private static final int MAX_ART_SIZE_PX = 192;
    /** Opacity of the tinted glass base (0-255). Lower it for a more see-through card. */
    private static final int GLASS_BASE_ALPHA = 214;

    private GlassWidgetRenderer() {
    }

    static int[] computeBoundedCanvasSize(float widthDp, float heightDp, float density) {
        float safeW = Math.max(180f, Math.min(560f, widthDp));
        float safeH = Math.max(76f, Math.min(240f, heightDp));
        float scale = Math.max(1.25f, Math.min(2.0f, density));

        int pxW = Math.round(safeW * scale);
        int pxH = Math.round(safeH * scale);
        long total = (long) pxW * pxH;
        if (total > MAX_BG_PIXELS) {
            double shrink = Math.sqrt((double) MAX_BG_PIXELS / total);
            pxW = Math.max(160, (int) Math.round(pxW * shrink));
            pxH = Math.max(68, (int) Math.round(pxH * shrink));
        }
        return new int[]{pxW, pxH};
    }

    static Bitmap renderGlassBackground(
            int widthPx,
            int heightPx,
            float widthDp,
            WidgetPaletteExtractor.PaletteColors palette
    ) {
        Bitmap out = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);

        float pxPerDp = widthPx / Math.max(180f, widthDp);
        float inset = Math.max(2f, 2.5f * pxPerDp);

        RectF card = new RectF(inset, inset, widthPx - inset, heightPx - inset);
        float cardW = card.width();
        float cardH = card.height();
        float radius = Math.min(26f * pxPerDp, cardH * 0.34f);

        Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setStyle(Paint.Style.FILL);
        RectF shadowRect = new RectF(
                card.left - 0.5f * pxPerDp,
                card.top + 1.0f * pxPerDp,
                card.right + 0.5f * pxPerDp,
                card.bottom + 2.0f * pxPerDp
        );
        shadowPaint.setColor(0x44000000);
        canvas.drawRoundRect(shadowRect, radius + 1f * pxPerDp, radius + 1f * pxPerDp, shadowPaint);

        Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        haloPaint.setShader(new RadialGradient(
                card.left + cardH * 0.25f,
                card.top + cardH * 0.15f,
                cardH * 0.85f,
                new int[]{
                        WidgetPaletteExtractor.withAlpha(palette.primaryAccent, 56),
                        WidgetPaletteExtractor.withAlpha(palette.primaryAccent, 16),
                        0x00000000
                },
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(new RectF(0f, 0f, widthPx, heightPx), radius + inset, radius + inset, haloPaint);

        haloPaint.setShader(new RadialGradient(
                card.right - cardH * 0.20f,
                card.bottom - cardH * 0.12f,
                cardH * 0.85f,
                new int[]{
                        WidgetPaletteExtractor.withAlpha(palette.secondaryAccent, 52),
                        WidgetPaletteExtractor.withAlpha(palette.secondaryAccent, 14),
                        0x00000000
                },
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(new RectF(0f, 0f, widthPx, heightPx), radius + inset, radius + inset, haloPaint);

        Path clip = new Path();
        clip.addRoundRect(card, radius, radius, Path.Direction.CW);
        int save = canvas.save();
        canvas.clipPath(clip);

        Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        basePaint.setStyle(Paint.Style.FILL);
        basePaint.setColor(WidgetPaletteExtractor.withAlpha(palette.glassTint, GLASS_BASE_ALPHA));
        canvas.drawRect(card, basePaint);

        Paint diagonalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        diagonalPaint.setShader(new LinearGradient(
                card.left, card.top, card.right, card.bottom,
                new int[]{
                        WidgetPaletteExtractor.withAlpha(palette.primaryAccent, 30),
                        0x10FFFFFF,
                        WidgetPaletteExtractor.withAlpha(palette.secondaryAccent, 28)
                },
                new float[]{0f, 0.48f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(card, diagonalPaint);

        Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        sheenPaint.setShader(new LinearGradient(
                card.left, card.top, card.left, card.bottom,
                new int[]{0x22FFFFFF, 0x06FFFFFF, 0x2605070C},
                new float[]{0f, 0.36f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(card, sheenPaint);

        Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setShader(new RadialGradient(
                card.left + cardH * 0.42f,
                card.top + cardH * 0.10f,
                cardW * 0.52f,
                new int[]{
                        WidgetPaletteExtractor.withAlpha(palette.primaryAccent, 68),
                        WidgetPaletteExtractor.withAlpha(palette.primaryAccent, 20),
                        0x00000000
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(card, glowPaint);

        glowPaint.setShader(new RadialGradient(
                card.right - cardH * 0.16f,
                card.bottom - cardH * 0.08f,
                cardW * 0.46f,
                new int[]{
                        WidgetPaletteExtractor.withAlpha(palette.secondaryAccent, 66),
                        WidgetPaletteExtractor.withAlpha(palette.secondaryAccent, 18),
                        0x00000000
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(card, glowPaint);

        glowPaint.setShader(new RadialGradient(
                card.centerX(),
                card.top - cardH * 0.15f,
                cardW * 0.58f,
                new int[]{0x1AFFFFFF, 0x00FFFFFF},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(card, glowPaint);

        canvas.restoreToCount(save);

        float rimStroke = Math.max(1.0f, 0.7f * pxPerDp);
        Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(rimStroke);
        rimPaint.setShader(new LinearGradient(
                card.left, card.top, card.right, card.bottom,
                new int[]{
                        WidgetPaletteExtractor.withAlpha(brightenForRim(palette.primaryAccent), 205),
                        0x40FFFFFF,
                        0x22FFFFFF,
                        WidgetPaletteExtractor.withAlpha(brightenForRim(palette.secondaryAccent), 195)
                },
                new float[]{0f, 0.34f, 0.68f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(card, radius, radius, rimPaint);

        float bevelInset = rimStroke * 0.85f;
        RectF innerBevel = new RectF(
                card.left + bevelInset,
                card.top + bevelInset,
                card.right - bevelInset,
                card.bottom - bevelInset
        );
        Paint bevelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bevelPaint.setStyle(Paint.Style.STROKE);
        bevelPaint.setStrokeWidth(Math.max(0.9f, 0.55f * pxPerDp));
        bevelPaint.setShader(new LinearGradient(
                innerBevel.left, innerBevel.top, innerBevel.left, innerBevel.bottom,
                new int[]{0x38FFFFFF, 0x08FFFFFF, 0x18000000},
                new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(innerBevel, Math.max(2f, radius - bevelInset), Math.max(2f, radius - bevelInset), bevelPaint);

        return out;
    }

    static Bitmap renderRoundedArtwork(Bitmap source, int targetPx, float cornerRadiusPx) {
        if (source == null || source.isRecycled() || source.getWidth() <= 0 || source.getHeight() <= 0) {
            return null;
        }
        int size = Math.max(48, Math.min(MAX_ART_SIZE_PX, targetPx));
        Bitmap working = source;
        boolean needRecycleWorking = false;
        try {
            if (isHardware(source)) {
                working = source.copy(Bitmap.Config.ARGB_8888, false);
                if (working == null) return null;
                needRecycleWorking = true;
            }

            Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);

            int sw = working.getWidth();
            int sh = working.getHeight();
            float scale = Math.max((float) size / sw, (float) size / sh);
            float dx = (size - sw * scale) * 0.5f;
            float dy = (size - sh * scale) * 0.5f;

            Matrix matrix = new Matrix();
            matrix.setScale(scale, scale);
            matrix.postTranslate(dx, dy);

            BitmapShader shader = new BitmapShader(working, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            shader.setLocalMatrix(matrix);

            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            paint.setShader(shader);

            float pad = 1.5f;
            RectF rect = new RectF(pad, pad, size - pad, size - pad);
            float r = Math.min(cornerRadiusPx, rect.width() * 0.28f);
            canvas.drawRoundRect(rect, r, r, paint);

            Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(Math.max(1.2f, size * 0.012f));
            border.setShader(new LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    new int[]{0x48FFFFFF, 0x18FFFFFF, 0x30FFFFFF},
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP
            ));
            canvas.drawRoundRect(rect, r, r, border);

            return out;
        } finally {
            if (needRecycleWorking && working != null && !working.isRecycled()) {
                working.recycle();
            }
        }
    }

    static Bitmap renderPlaceholderArtwork(int targetPx, float cornerRadiusPx, WidgetPaletteExtractor.PaletteColors palette) {
        int size = Math.max(48, Math.min(MAX_ART_SIZE_PX, targetPx));
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);

        float pad = 1.5f;
        RectF rect = new RectF(pad, pad, size - pad, size - pad);
        float r = Math.min(cornerRadiusPx, rect.width() * 0.28f);

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setShader(new LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                new int[]{
                        WidgetPaletteExtractor.withAlpha(palette.primaryAccent, 64),
                        0xCC1A1E2A,
                        WidgetPaletteExtractor.withAlpha(palette.secondaryAccent, 54)
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(rect, r, r, fill);

        Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
        glyph.setColor(0xB8FFFFFF);
        glyph.setStyle(Paint.Style.STROKE);
        glyph.setStrokeCap(Paint.Cap.ROUND);
        glyph.setStrokeJoin(Paint.Join.ROUND);
        glyph.setStrokeWidth(Math.max(2f, size * 0.042f));

        float cx = rect.centerX();
        float cy = rect.centerY();
        float unit = size * 0.14f;
        canvas.drawLine(cx - unit * 1.1f, cy + unit * 0.5f, cx - unit * 1.1f, cy - unit * 0.3f, glyph);
        canvas.drawLine(cx, cy + unit * 0.7f, cx, cy - unit * 0.8f, glyph);
        canvas.drawLine(cx + unit * 1.1f, cy + unit * 0.5f, cx + unit * 1.1f, cy - unit * 0.1f, glyph);

        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(Math.max(1.2f, size * 0.012f));
        border.setColor(0x38FFFFFF);
        canvas.drawRoundRect(rect, r, r, border);

        return out;
    }

    private static boolean isHardware(Bitmap bitmap) {
        return Build.VERSION.SDK_INT >= 26 && bitmap.getConfig() == Bitmap.Config.HARDWARE;
    }

    private static int brightenForRim(int color) {
        return WidgetPaletteExtractor.lerpArgb(color, Color.WHITE, 0.32f);
    }
}
