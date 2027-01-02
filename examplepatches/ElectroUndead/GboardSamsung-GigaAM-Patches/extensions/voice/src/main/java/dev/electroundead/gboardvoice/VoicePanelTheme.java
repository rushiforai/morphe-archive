package dev.electroundead.gboardvoice;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;

/**
 * Palette, continuous dimensions, surface styling, ripple drawables, and monochrome
 * vector icons for the customizable Gboard ASR dictation panel (including SwiftKey-style
 * one-handed side rail controls).
 */
final class VoicePanelTheme {
    static final int COLOR_REC_RED = 0xFFEF4444;
    static final int COLOR_DEFAULT_BLUE = 0xFF2563EB;

    private VoicePanelTheme() {}

    static final class Palette {
        final boolean dark;
        final int bgCol;
        final int bgColMid;
        final int bgColEnd;
        final int cardCol;
        final int strokeCol;
        final int buttonStrokeCol;
        final int fgCol;
        final int subCol;
        final int previewBgCol;
        final int accentFill;
        final int accentSoft;
        final int waveCol;
        final int recCol;
        final int rippleCol;
        final int cornerDp;
        final int buttonCornerDp;
        final int strokeDp;
        final int sideMarginDp;
        final int bottomMarginDp;
        final boolean allCornersRounded;
        final int editorBgCol;
        final int editorCardCol;
        final int editorStrokeCol;

        Palette(boolean dark, int bgCol, int bgColMid, int bgColEnd, int cardCol,
                int strokeCol, int buttonStrokeCol, int fgCol, int subCol,
                int previewBgCol, int accentFill, int accentSoft, int waveCol, int recCol,
                int rippleCol, int cornerDp, int buttonCornerDp, int strokeDp,
                int sideMarginDp, int bottomMarginDp, boolean allCornersRounded,
                int editorBgCol, int editorCardCol, int editorStrokeCol) {
            this.dark = dark;
            this.bgCol = bgCol;
            this.bgColMid = bgColMid;
            this.bgColEnd = bgColEnd;
            this.cardCol = cardCol;
            this.strokeCol = strokeCol;
            this.buttonStrokeCol = buttonStrokeCol;
            this.fgCol = fgCol;
            this.subCol = subCol;
            this.previewBgCol = previewBgCol;
            this.accentFill = accentFill;
            this.accentSoft = accentSoft;
            this.waveCol = waveCol;
            this.recCol = recCol;
            this.rippleCol = rippleCol;
            this.cornerDp = cornerDp;
            this.buttonCornerDp = buttonCornerDp;
            this.strokeDp = strokeDp;
            this.sideMarginDp = sideMarginDp;
            this.bottomMarginDp = bottomMarginDp;
            this.allCornersRounded = allCornersRounded;
            this.editorBgCol = editorBgCol;
            this.editorCardCol = editorCardCol;
            this.editorStrokeCol = editorStrokeCol;
        }
    }

    static final class Dimensions {
        final int padH;
        final int padTop;
        final int padBottom;
        final int centerTopGap;
        final int centerBottomGap;
        final int previewHeightDp;
        final int statusHeightDp;
        final int waveWidthDp;
        final int waveHeightDp;
        final int pauseSizeDp;
        final int row1HeightDp;
        final int row2HeightDp;
        final int rowGapDp;

        Dimensions(int padH, int padTop, int padBottom, int centerTopGap, int centerBottomGap,
                   int previewHeightDp, int statusHeightDp, int waveWidthDp, int waveHeightDp,
                   int pauseSizeDp, int row1HeightDp, int row2HeightDp, int rowGapDp) {
            this.padH = padH;
            this.padTop = padTop;
            this.padBottom = padBottom;
            this.centerTopGap = centerTopGap;
            this.centerBottomGap = centerBottomGap;
            this.previewHeightDp = previewHeightDp;
            this.statusHeightDp = statusHeightDp;
            this.waveWidthDp = waveWidthDp;
            this.waveHeightDp = waveHeightDp;
            this.pauseSizeDp = pauseSizeDp;
            this.row1HeightDp = row1HeightDp;
            this.row2HeightDp = row2HeightDp;
            this.rowGapDp = rowGapDp;
        }
    }

    static boolean isDark(Context ctx) {
        int mode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    static int accentSwatchColor(String accentId) {
        if (VoicePanelConfig.ACCENT_RED.equals(accentId)) return 0xFFEF4444;
        if (VoicePanelConfig.ACCENT_BLUE.equals(accentId)) return 0xFF2563EB;
        if (VoicePanelConfig.ACCENT_EMERALD.equals(accentId)) return 0xFF10B981;
        if (VoicePanelConfig.ACCENT_VIOLET.equals(accentId)) return 0xFF8B5CF6;
        if (VoicePanelConfig.ACCENT_AMBER.equals(accentId)) return 0xFFF59E0B;
        return 0xFF3B82F6;
    }

    static Palette resolvePalette(Context ctx, VoicePanelConfig cfg) {
        boolean dark = isDark(ctx);
        int accentFill = resolveAccentFill(cfg.accentColor);
        int waveCol = resolveWaveColor(cfg.accentColor, dark);
        int accentSoft = withAlpha(accentFill, dark ? 0x38 : 0x26);
        int recCol = VoicePanelConfig.ACCENT_RED.equals(cfg.accentColor) ? 0xFFDC2626 : COLOR_REC_RED;
        int rippleCol = dark ? 0x38FFFFFF : 0x24000000;
        int fgCol = dark ? 0xFFF8FAFC : 0xFF111827;
        int subCol = dark ? 0xFF9CA3AF : 0xFF4B5563;
        int editorBgCol = dark ? 0xFF141720 : 0xFFF3F6FB;
        int editorCardCol = dark ? 0xFF202432 : 0xFFFFFFFF;
        int editorStrokeCol = dark ? 0xFF313545 : 0xFFD6DCE6;

        if (VoicePanelConfig.SURFACE_GLASS.equals(cfg.surfaceStyle)) {
            int bgCol = dark ? 0xD42E4366 : 0xE3F2F8FF;
            int bgColMid = dark ? 0xCC162238 : 0xD4DCEEFF;
            int bgColEnd = dark ? 0xD90D1524 : 0xDEC8DDF8;
            int cardCol = dark ? 0x614A6490 : 0xE0FFFFFF;
            int strokeCol = dark ? 0xCCA6CAFF : 0xCC7CA9EB;
            int buttonStrokeCol = dark ? 0x8CC2DCFF : 0xB39AB8E3;
            int previewBgCol = dark ? 0x6B1D2C47 : 0xC4DCE8FA;
            return new Palette(dark, bgCol, bgColMid, bgColEnd, cardCol, strokeCol, buttonStrokeCol,
                    fgCol, subCol, previewBgCol, accentFill, accentSoft, waveCol, recCol, rippleCol,
                    24, 15, 2, 8, 4, true, editorBgCol, editorCardCol, editorStrokeCol);
        }

        if (VoicePanelConfig.SURFACE_CAPSULE.equals(cfg.surfaceStyle)) {
            int bgCol = dark ? blendColors(0xFF1D2233, accentFill, 0.16f) : 0xFFFFFFFF;
            int bgColMid = dark ? 0xFF191D2C : 0xFFFAFCFF;
            int bgColEnd = dark ? 0xFF121520 : blendColors(0xFFF0F4FA, accentFill, 0.08f);
            int cardCol = dark ? 0xFF2B3146 : 0xFFEDF2FA;
            int strokeCol = withAlpha(accentFill, dark ? 0xE0 : 0xB3);
            int buttonStrokeCol = withAlpha(accentFill, dark ? 0x66 : 0x44);
            int previewBgCol = dark ? 0xFF212638 : 0xFFE8EEF8;
            return new Palette(dark, bgCol, bgColMid, bgColEnd, cardCol, strokeCol, buttonStrokeCol,
                    fgCol, subCol, previewBgCol, accentFill, accentSoft, waveCol, recCol, rippleCol,
                    30, 22, 2, 16, 10, true, editorBgCol, editorCardCol, editorStrokeCol);
        }

        int bgCol = dark ? 0xFF16181F : 0xFFF4F6FA;
        int cardCol = dark ? 0xFF232631 : 0xFFFFFFFF;
        int strokeCol = dark ? 0xFF313545 : 0xFFD6DCE6;
        int previewBgCol = dark ? 0xFF1D202A : 0xFFEBF0F7;
        return new Palette(dark, bgCol, bgCol, bgCol, cardCol, strokeCol, strokeCol,
                fgCol, subCol, previewBgCol, accentFill, accentSoft, waveCol, recCol, rippleCol,
                16, 9, 1, 0, 0, false, editorBgCol, editorCardCol, editorStrokeCol);
    }

    static Dimensions resolveDimensions(VoicePanelConfig cfg) {
        return resolveDimensions(cfg, 0);
    }

    /**
     * Resolves responsive dimensions for any screen height, landscape/split-screen mode,
     * or non-standard keyboard height so the panel never overflows or hides the text field.
     */
    static Dimensions resolveDimensions(VoicePanelConfig cfg, int availableHeightDp) {
        float hScale = Math.max(VoicePanelConfig.HEIGHT_SCALE_MIN,
                Math.min(VoicePanelConfig.HEIGHT_SCALE_MAX, cfg.heightScale)) / 100f;
        if (availableHeightDp > 0 && availableHeightDp < 460) {
            // Landscape or compact split-screen: compress vertical scale gently so text field stays visible
            float cap = Math.max(0.72f, Math.min(1.0f, availableHeightDp / 460f));
            hScale = Math.min(hScale, cap);
        }
        int effWidth = cfg.effectiveWidthPercent();
        boolean narrow = cfg.isOneHand() || effWidth <= 86;

        int basePauseDp = 48;
        if (VoicePanelConfig.PAUSE_SIZE_S.equals(cfg.pauseSize)) basePauseDp = 40;
        else if (VoicePanelConfig.PAUSE_SIZE_L.equals(cfg.pauseSize)) basePauseDp = 58;
        int pauseDp = Math.max(32, Math.min(64, Math.round(basePauseDp * (0.76f + 0.24f * hScale))));

        int padH = narrow ? 10 : 14;
        int padTop = scaleInt(10, hScale, 5, 16);
        int padBottom = scaleInt(10, hScale, 6, 16);
        int centerTopGap = scaleInt(6, hScale, 3, 12);
        int centerBottomGap = scaleInt(8, hScale, 4, 14);
        int previewHeightDp = scaleInt(52, hScale, 36, 86);
        int statusHeightDp = scaleInt(20, hScale, 16, 26);
        int baseWaveW = scaleInt(128, hScale, 108, 144);
        int waveWidthDp = Math.max(82, Math.round(baseWaveW * (narrow ? (effWidth / 100f) : 1f)));
        int waveHeightDp = scaleInt(38, hScale, 26, 48);
        int row1HeightDp = scaleInt(34, hScale, 27, 42);
        int row2HeightDp = scaleInt(40, hScale, 33, 46);
        int rowGapDp = scaleInt(8, hScale, 5, 11);

        return new Dimensions(
                padH, padTop, padBottom, centerTopGap, centerBottomGap,
                previewHeightDp, statusHeightDp, waveWidthDp, waveHeightDp,
                pauseDp, row1HeightDp, row2HeightDp, rowGapDp);
    }

    private static int scaleInt(int base, float scale, int min, int max) {
        return Math.max(min, Math.min(max, Math.round(base * scale)));
    }

    private static int resolveAccentFill(String accentId) {
        if (VoicePanelConfig.ACCENT_RED.equals(accentId)) return 0xFFEF4444;
        if (VoicePanelConfig.ACCENT_BLUE.equals(accentId)) return 0xFF2563EB;
        if (VoicePanelConfig.ACCENT_EMERALD.equals(accentId)) return 0xFF10B981;
        if (VoicePanelConfig.ACCENT_VIOLET.equals(accentId)) return 0xFF8B5CF6;
        if (VoicePanelConfig.ACCENT_AMBER.equals(accentId)) return 0xFFD97706;
        return COLOR_DEFAULT_BLUE;
    }

    private static int resolveWaveColor(String accentId, boolean dark) {
        if (VoicePanelConfig.ACCENT_RED.equals(accentId)) return dark ? 0xFFF87171 : 0xFFEF4444;
        if (VoicePanelConfig.ACCENT_BLUE.equals(accentId)) return dark ? 0xFF60A5FA : 0xFF2563EB;
        if (VoicePanelConfig.ACCENT_EMERALD.equals(accentId)) return dark ? 0xFF34D399 : 0xFF10B981;
        if (VoicePanelConfig.ACCENT_VIOLET.equals(accentId)) return dark ? 0xFFA78BFA : 0xFF8B5CF6;
        if (VoicePanelConfig.ACCENT_AMBER.equals(accentId)) return dark ? 0xFFFBBF24 : 0xFFD97706;
        return dark ? 0xFF60A5FA : 0xFF2563EB;
    }

    static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    static int blendColors(int base, int tint, float ratio) {
        float inv = 1f - ratio;
        int a = Color.alpha(base);
        int r = Math.round(Color.red(base) * inv + Color.red(tint) * ratio);
        int g = Math.round(Color.green(base) * inv + Color.green(tint) * ratio);
        int b = Math.round(Color.blue(base) * inv + Color.blue(tint) * ratio);
        return Color.argb(a, Math.min(255, Math.max(0, r)), Math.min(255, Math.max(0, g)), Math.min(255, Math.max(0, b)));
    }

    static GradientDrawable makePanelBackground(Context ctx, Palette p, boolean forceAllRounded) {
        GradientDrawable gd;
        if (p.bgCol != p.bgColEnd || p.bgCol != p.bgColMid) {
            gd = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{p.bgCol, p.bgColMid, p.bgColEnd});
        } else {
            gd = new GradientDrawable();
            gd.setColor(p.bgCol);
        }
        float r = dp(ctx, p.cornerDp);
        if (p.allCornersRounded || forceAllRounded) {
            gd.setCornerRadius(r);
        } else {
            gd.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        }
        gd.setStroke(dp(ctx, p.strokeDp), p.strokeCol);
        return gd;
    }

    static Drawable makeRipplePill(Context ctx, int fill, int stroke, int strokeDp, int radiusDp, int rippleColor) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(fill);
        content.setCornerRadius(dp(ctx, radiusDp));
        if (strokeDp > 0) {
            content.setStroke(dp(ctx, strokeDp), stroke);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(ctx, radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    static Drawable makeOvalRipple(Context ctx, int fill, int rippleColor) {
        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.OVAL);
        content.setColor(fill);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    static final class PausePlayIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF r1 = new RectF();
        private final RectF r2 = new RectF();
        private final float d;
        private boolean isPaused = false;

        PausePlayIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
        }

        void setPaused(boolean pausedState) {
            this.isPaused = pausedState;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float scale = Math.min(w, h) / (48f * d);
            if (!isPaused) {
                float barW = 4.2f * d * scale;
                float barH = 15f * d * scale;
                float gap = 4.2f * d * scale;
                float cr = 1.5f * d * scale;
                r1.set(cx - gap / 2f - barW, cy - barH / 2f, cx - gap / 2f, cy + barH / 2f);
                r2.set(cx + gap / 2f, cy - barH / 2f, cx + gap / 2f + barW, cy + barH / 2f);
                canvas.drawRoundRect(r1, cr, cr, paint);
                canvas.drawRoundRect(r2, cr, cr, paint);
            } else {
                float sz = 7.5f * d * scale;
                float ox = 1.5f * d * scale;
                path.reset();
                path.moveTo(cx - sz * 0.7f + ox, cy - sz);
                path.lineTo(cx + sz + ox, cy);
                path.lineTo(cx - sz * 0.7f + ox, cy + sz);
                path.close();
                canvas.drawPath(path, paint);
            }
        }
    }

    static final class EditPencilIconView extends View {
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float d;

        EditPencilIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            stroke.setColor(color);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(Math.max(1.8f, 1.7f * d));
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float s = 6.2f * d;
            path.reset();
            path.moveTo(cx - s, cy + s);
            path.lineTo(cx - s * 0.72f, cy + s * 0.12f);
            path.lineTo(cx + s * 0.42f, cy - s);
            path.lineTo(cx + s, cy - s * 0.42f);
            path.lineTo(cx - s * 0.12f, cy + s * 0.72f);
            path.close();
            path.moveTo(cx + s * 0.12f, cy - s * 0.70f);
            path.lineTo(cx + s * 0.70f, cy - s * 0.12f);
            canvas.drawPath(path, stroke);
        }
    }

    static final class CloseIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float d;

        CloseIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 1.9f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float r = 5.2f * d;
            canvas.drawLine(cx - r, cy - r, cx + r, cy + r, paint);
            canvas.drawLine(cx + r, cy - r, cx - r, cy + r, paint);
        }
    }

    static final class PlusIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float d;

        PlusIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 2.0f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float r = 5.5f * d;
            canvas.drawLine(cx - r, cy, cx + r, cy, paint);
            canvas.drawLine(cx, cy - r, cx, cy + r, paint);
        }
    }

    static final class EnterIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float d;

        EnterIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 2.0f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float baseW = 16f * d;
            float baseH = 11f * d;
            float pad = 2f * d;
            float scale = Math.min(1f, Math.min(Math.max(4f, w - pad) / baseW, Math.max(4f, h - pad) / baseH));
            float iw = baseW * scale;
            float ih = baseH * scale;
            paint.setStrokeWidth(Math.max(1.6f, 2.0f * d * Math.max(0.75f, scale)));
            float left = cx - iw / 2f;
            float right = cx + iw / 2f;
            float top = cy - ih / 2f;
            float midY = cy + ih * 0.22f;
            float head = 4.2f * d * scale;

            path.reset();
            path.moveTo(right, top);
            path.lineTo(right, midY);
            path.lineTo(left, midY);
            path.moveTo(left + head, midY - head);
            path.lineTo(left, midY);
            path.lineTo(left + head, midY + head);
            canvas.drawPath(path, paint);
        }
    }

    static final class BackspaceIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float d;

        BackspaceIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 2.0f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float baseW = 19f * d;
            float baseH = 13f * d;
            float pad = 2f * d;
            float scale = Math.min(1f, Math.min(Math.max(4f, w - pad) / baseW, Math.max(4f, h - pad) / baseH));
            float iw = baseW * scale;
            float ih = baseH * scale;
            paint.setStrokeWidth(Math.max(1.6f, 2.0f * d * Math.max(0.75f, scale)));
            float left = cx - iw / 2f;
            float right = cx + iw / 2f;
            float top = cy - ih / 2f;
            float bottom = cy + ih / 2f;
            float tipX = left + 5.2f * d * scale;

            path.reset();
            path.moveTo(left, cy);
            path.lineTo(tipX, top);
            path.lineTo(right, top);
            path.lineTo(right, bottom);
            path.lineTo(tipX, bottom);
            path.close();

            float xCx = cx + 2.0f * d * scale;
            float xR = 2.8f * d * scale;
            path.moveTo(xCx - xR, cy - xR);
            path.lineTo(xCx + xR, cy + xR);
            path.moveTo(xCx + xR, cy - xR);
            path.lineTo(xCx - xR, cy + xR);
            canvas.drawPath(path, paint);
        }
    }

    /** SwiftKey-style expand-to-full-width diagonal outward arrows icon. */
    static final class ExpandFullIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float d;

        ExpandFullIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 1.9f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float r = 6.5f * d;
            float head = 4.2f * d;

            path.reset();
            // Top-right outward arrow
            path.moveTo(cx + 1.4f * d, cy - 1.4f * d);
            path.lineTo(cx + r, cy - r);
            path.moveTo(cx + r - head, cy - r);
            path.lineTo(cx + r, cy - r);
            path.lineTo(cx + r, cy - r + head);
            // Bottom-left outward arrow
            path.moveTo(cx - 1.4f * d, cy + 1.4f * d);
            path.lineTo(cx - r, cy + r);
            path.moveTo(cx - r + head, cy + r);
            path.lineTo(cx - r, cy + r);
            path.lineTo(cx - r, cy + r - head);
            canvas.drawPath(path, paint);
        }
    }

    /** SwiftKey-style flip-hand directional arrow (left when docked right, right when docked left). */
    static final class FlipHandIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float d;
        private final boolean pointLeft;

        FlipHandIconView(Context ctx, int color, boolean pointLeft) {
            super(ctx);
            this.pointLeft = pointLeft;
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 2.0f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float half = 6.8f * d;
            float head = 4.8f * d;

            path.reset();
            if (pointLeft) {
                float tip = cx - half;
                path.moveTo(cx + half, cy);
                path.lineTo(tip, cy);
                path.moveTo(tip + head, cy - head);
                path.lineTo(tip, cy);
                path.lineTo(tip + head, cy + head);
            } else {
                float tip = cx + half;
                path.moveTo(cx - half, cy);
                path.lineTo(tip, cy);
                path.moveTo(tip - head, cy - head);
                path.lineTo(tip, cy);
                path.lineTo(tip - head, cy + head);
            }
            canvas.drawPath(path, paint);
        }
    }

    /** Vertical resize icon (↕) for opening size/layout controls directly from the side rail. */
    static final class ResizeArrowsIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float d;

        ResizeArrowsIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 1.9f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float half = 7.0f * d;
            float head = 3.8f * d;

            path.reset();
            path.moveTo(cx, cy - half);
            path.lineTo(cx, cy + half);
            // Up head
            path.moveTo(cx - head, cy - half + head);
            path.lineTo(cx, cy - half);
            path.lineTo(cx + head, cy - half + head);
            // Down head
            path.moveTo(cx - head, cy + half - head);
            path.lineTo(cx, cy + half);
            path.lineTo(cx + head, cy + half - head);
            canvas.drawPath(path, paint);
        }
    }

    static Paint makeActionStrokePaint(Context ctx, int color, float dpWidth) {
        float d = ctx.getResources().getDisplayMetrics().density;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.8f, dpWidth * d));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        return p;
    }

    static final class CopyIconView extends View {
        private final Paint paint;
        private final RectF rect = new RectF();
        private final float d;

        CopyIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 1.7f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f;
            float rw = 9.5f * d * s, rh = 11.5f * d * s, off = 2.6f * d * s, cr = 2.2f * d * s;
            paint.setStrokeWidth(Math.max(1.5f, 1.7f * d * Math.max(0.75f, s)));
            rect.set(cx - rw / 2f - off, cy - rh / 2f - off, cx + rw / 2f - off, cy + rh / 2f - off);
            canvas.drawRoundRect(rect, cr, cr, paint);
            rect.set(cx - rw / 2f + off, cy - rh / 2f + off, cx + rw / 2f + off, cy + rh / 2f + off);
            canvas.drawRoundRect(rect, cr, cr, paint);
        }
    }

    static final class PasteIconView extends View {
        private final Paint paint;
        private final RectF rect = new RectF();
        private final float d;

        PasteIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 1.7f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f;
            float rw = 11.5f * d * s, rh = 13f * d * s, cr = 2.2f * d * s;
            paint.setStrokeWidth(Math.max(1.5f, 1.7f * d * Math.max(0.75f, s)));
            rect.set(cx - rw / 2f, cy - rh / 2f + 1.2f * d * s, cx + rw / 2f, cy + rh / 2f + 1.2f * d * s);
            canvas.drawRoundRect(rect, cr, cr, paint);
            rect.set(cx - 3.3f * d * s, cy - rh / 2f - 1.2f * d * s, cx + 3.3f * d * s, cy - rh / 2f + 2.6f * d * s);
            canvas.drawRoundRect(rect, 1.2f * d * s, 1.2f * d * s, paint);
        }
    }

    static final class ClearIconView extends View {
        private final Paint paint;
        private final Path path = new Path();
        private final float d;

        ClearIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 1.7f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f;
            float top = cy - 4.2f * d * s, bot = cy + 6.8f * d * s;
            paint.setStrokeWidth(Math.max(1.5f, 1.7f * d * Math.max(0.75f, s)));
            path.reset();
            // Lid
            path.moveTo(cx - 6.8f * d * s, top);
            path.lineTo(cx + 6.8f * d * s, top);
            path.moveTo(cx - 2.6f * d * s, top);
            path.lineTo(cx - 2.2f * d * s, top - 2.5f * d * s);
            path.lineTo(cx + 2.2f * d * s, top - 2.5f * d * s);
            path.lineTo(cx + 2.6f * d * s, top);
            // Body
            path.moveTo(cx - 5.2f * d * s, top);
            path.lineTo(cx - 4.4f * d * s, bot);
            path.lineTo(cx + 4.4f * d * s, bot);
            path.lineTo(cx + 5.2f * d * s, top);
            // Inner ribs
            path.moveTo(cx - 1.6f * d * s, top + 3.0f * d * s);
            path.lineTo(cx - 1.4f * d * s, bot - 2.4f * d * s);
            path.moveTo(cx + 1.6f * d * s, top + 3.0f * d * s);
            path.lineTo(cx + 1.4f * d * s, bot - 2.4f * d * s);
            canvas.drawPath(path, paint);
        }
    }

    static final class SelectAllIconView extends View {
        private final Paint paint;
        private final Path path = new Path();
        private final float d;

        SelectAllIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 1.7f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f;
            float r = 6.8f * d * s, c = 3.2f * d * s;
            paint.setStrokeWidth(Math.max(1.5f, 1.7f * d * Math.max(0.75f, s)));
            path.reset();
            // 4 corner brackets
            path.moveTo(cx - r, cy - r + c); path.lineTo(cx - r, cy - r); path.lineTo(cx - r + c, cy - r);
            path.moveTo(cx + r - c, cy - r); path.lineTo(cx + r, cy - r); path.lineTo(cx + r, cy - r + c);
            path.moveTo(cx - r, cy + r - c); path.lineTo(cx - r, cy + r); path.lineTo(cx - r + c, cy + r);
            path.moveTo(cx + r - c, cy + r); path.lineTo(cx + r, cy + r); path.lineTo(cx + r, cy + r - c);
            // Inner lines representing text
            path.moveTo(cx - 3.2f * d * s, cy - 1.8f * d * s); path.lineTo(cx + 3.2f * d * s, cy - 1.8f * d * s);
            path.moveTo(cx - 3.2f * d * s, cy + 1.8f * d * s); path.lineTo(cx + 1.6f * d * s, cy + 1.8f * d * s);
            canvas.drawPath(path, paint);
        }
    }

    static final class SendIconView extends View {
        private final Paint paint;
        private final Path path = new Path();
        private final float d;

        SendIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 1.7f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f;
            float r = 7.0f * d * s;
            paint.setStrokeWidth(Math.max(1.5f, 1.7f * d * Math.max(0.75f, s)));
            path.reset();
            path.moveTo(cx - r, cy + 1.0f * d * s);
            path.lineTo(cx + r, cy - r * 0.85f);
            path.lineTo(cx + 1.8f * d * s, cy + r);
            path.lineTo(cx - 0.8f * d * s, cy + 2.2f * d * s);
            path.close();
            path.moveTo(cx - 0.8f * d * s, cy + 2.2f * d * s);
            path.lineTo(cx + r, cy - r * 0.85f);
            canvas.drawPath(path, paint);
        }
    }

    /** Distinct slanted eraser icon for ACTION_CLEAR ("Стереть") so it never duplicates trash can (ACTION_CLEAR_ALL). */
    static final class EraserIconView extends View {
        private final Paint paint;
        private final Path path = new Path();
        private final float d;

        EraserIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 1.7f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f;
            paint.setStrokeWidth(Math.max(1.5f, 1.7f * d * Math.max(0.75f, s)));
            path.reset();
            // Slanted eraser body
            path.moveTo(cx - 2.4f * d * s, cy + 5.6f * d * s);
            path.lineTo(cx - 6.8f * d * s, cy + 1.2f * d * s);
            path.lineTo(cx + 1.4f * d * s, cy - 6.4f * d * s);
            path.lineTo(cx + 6.4f * d * s, cy - 1.4f * d * s);
            path.lineTo(cx - 0.6f * d * s, cy + 5.6f * d * s);
            // Mid band divider
            path.moveTo(cx - 3.6f * d * s, cy - 1.7f * d * s);
            path.lineTo(cx + 1.4f * d * s, cy + 3.3f * d * s);
            // Baseline
            path.moveTo(cx - 5.2f * d * s, cy + 5.6f * d * s);
            path.lineTo(cx + 6.8f * d * s, cy + 5.6f * d * s);
            canvas.drawPath(path, paint);
        }
    }

    static final class SettingsGearIconView extends View {
        private final Paint paint;
        private final Path gearPath = new Path();
        private final float d;

        SettingsGearIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 1.55f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f;
            paint.setStrokeWidth(Math.max(1.4f, 1.55f * d * Math.max(0.75f, s)));

            // Connected 8-tooth cog outline (reads unambiguously as Settings, never like a sun)
            int teeth = 8;
            float rOuter = 7.4f * d * s;
            float rInner = 5.4f * d * s;
            double step = (Math.PI * 2.0) / teeth;
            gearPath.reset();
            for (int i = 0; i < teeth; i++) {
                double a0 = i * step - step * 0.28;
                double a1 = i * step - step * 0.16;
                double a2 = i * step + step * 0.16;
                double a3 = i * step + step * 0.28;
                float x0 = cx + (float) Math.cos(a0) * rInner;
                float y0 = cy + (float) Math.sin(a0) * rInner;
                float x1 = cx + (float) Math.cos(a1) * rOuter;
                float y1 = cy + (float) Math.sin(a1) * rOuter;
                float x2 = cx + (float) Math.cos(a2) * rOuter;
                float y2 = cy + (float) Math.sin(a2) * rOuter;
                float x3 = cx + (float) Math.cos(a3) * rInner;
                float y3 = cy + (float) Math.sin(a3) * rInner;
                if (i == 0) gearPath.moveTo(x0, y0);
                else gearPath.lineTo(x0, y0);
                gearPath.lineTo(x1, y1);
                gearPath.lineTo(x2, y2);
                gearPath.lineTo(x3, y3);
            }
            gearPath.close();
            canvas.drawPath(gearPath, paint);
            canvas.drawCircle(cx, cy, 2.5f * d * s, paint);
        }
    }

    static final class CheckIconView extends View {
        private final Paint paint;
        private final Path path = new Path();
        private final float d;

        CheckIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 2.2f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f;
            paint.setStrokeWidth(Math.max(1.8f, 2.2f * d * Math.max(0.75f, s)));
            path.reset();
            path.moveTo(cx - 6.0f * d * s, cy + 0.5f * d * s);
            path.lineTo(cx - 1.6f * d * s, cy + 4.8f * d * s);
            path.lineTo(cx + 6.5f * d * s, cy - 4.4f * d * s);
            canvas.drawPath(path, paint);
        }
    }

    static final class GlobeIconView extends View {
        private final Paint paint;
        private final RectF oval = new RectF();
        private final float d;

        GlobeIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 1.6f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f, r = 6.8f * d * s;
            paint.setStrokeWidth(Math.max(1.4f, 1.6f * d * Math.max(0.75f, s)));
            canvas.drawCircle(cx, cy, r, paint);
            oval.set(cx - r * 0.45f, cy - r, cx + r * 0.45f, cy + r);
            canvas.drawOval(oval, paint);
            canvas.drawLine(cx - r, cy, cx + r, cy, paint);
        }
    }

    static final class EngineIconView extends View {
        private final Paint paint;
        private final float d;

        EngineIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint = makeActionStrokePaint(ctx, color, 1.9f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float s = Math.min(1f, Math.min(w, h) / (26f * d));
            float cx = w / 2f, cy = h / 2f, gap = 4.4f * d * s;
            paint.setStrokeWidth(Math.max(1.6f, 1.9f * d * Math.max(0.75f, s)));
            canvas.drawLine(cx - gap, cy - 3.6f * d * s, cx - gap, cy + 3.6f * d * s, paint);
            canvas.drawLine(cx, cy - 6.8f * d * s, cx, cy + 6.8f * d * s, paint);
            canvas.drawLine(cx + gap, cy - 4.6f * d * s, cx + gap, cy + 4.6f * d * s, paint);
        }
    }

    static final class WaveformView extends View {
        private static final int BARS = 14;
        private final float[] levels = new float[BARS];
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        WaveformView(Context ctx, int color) {
            super(ctx);
            paint.setColor(color);
            for (int i = 0; i < BARS; i++) {
                levels[i] = 0.18f + (i % 3) * 0.08f;
            }
        }

        void pushLevel(float lvl) {
            System.arraycopy(levels, 1, levels, 0, BARS - 1);
            levels[BARS - 1] = Math.max(0.12f, Math.min(1f, lvl));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float slot = (float) w / BARS;
            float barW = Math.max(3f, slot * 0.52f);
            float r = barW / 2f;
            for (int i = 0; i < BARS; i++) {
                float bh = Math.max(barW, h * levels[i]);
                float cx = i * slot + slot / 2f;
                float top = (h - bh) / 2f;
                rect.set(cx - barW / 2f, top, cx + barW / 2f, top + bh);
                canvas.drawRoundRect(rect, r, r, paint);
            }
        }
    }
}
