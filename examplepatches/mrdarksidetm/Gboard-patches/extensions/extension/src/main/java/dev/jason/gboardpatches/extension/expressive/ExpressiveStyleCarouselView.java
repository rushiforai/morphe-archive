package dev.jason.gboardpatches.extension.expressive;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/** Horizontal scrollable carousel of live-drawn mini-keyboard cards for all 9 Expressive design styles. */
public final class ExpressiveStyleCarouselView {
    private ExpressiveStyleCarouselView() {
    }

    public static View create(GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        float d = context.getResources().getDisplayMetrics().density;
        SharedPreferences prefs = ExpressiveSettings.preferences(context);
        ExpressiveConfig.Snapshot snap = ExpressiveSettings.readSnapshot(prefs);

        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        int padH = Math.round(12 * d);
        int padV = Math.round(8 * d);
        scroll.setPadding(padH, padV, padH, padV);

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        scroll.addView(row);

        for (ExpressiveConfig.DesignStyle style : ExpressiveConfig.DesignStyle.values()) {
            boolean selected = snap.designStyle == style;
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            int cardW = Math.round(128 * d);
            int cardPad = Math.round(8 * d);
            card.setPadding(cardPad, cardPad, cardPad, cardPad);

            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setCornerRadius(18 * d);
            cardBg.setColor(selected ? 0x1F6750A4 : 0x0D000000);
            cardBg.setStroke(Math.round((selected ? 2f : 1f) * d),
                    selected ? style.previewAccentColor : 0x22888888);
            card.setBackground(cardBg);

            MiniKeyboardPreview preview = new MiniKeyboardPreview(context, style, d);
            LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                    Math.round(112 * d), Math.round(62 * d));
            card.addView(preview, prevLp);

            TextView title = new TextView(context);
            title.setText(style.title);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            title.setMaxLines(1);
            title.setEllipsize(TextUtils.TruncateAt.END);
            title.setGravity(Gravity.CENTER);
            title.setPadding(0, Math.round(6 * d), 0, 0);
            title.setTypeface(null, selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
            card.addView(title);

            card.setOnClickListener(v -> {
                ExpressiveSettings.applyDesignStyle(prefs, style);
                GboardPatchesSettingsContract.refresh(host);
            });

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    cardW, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardLp.rightMargin = Math.round(10 * d);
            row.addView(card, cardLp);
        }

        return scroll;
    }

    private static final class MiniKeyboardPreview extends View {
        private final ExpressiveConfig.DesignStyle style;
        private final float d;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        MiniKeyboardPreview(Context context, ExpressiveConfig.DesignStyle style, float d) {
            super(context);
            this.style = style;
            this.d = d;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            rect.set(0, 0, w, h);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(style.previewBackgroundColor);
            canvas.drawRoundRect(rect, 12 * d, 12 * d, paint);

            float pad = 5 * d;
            float gap = 3 * d;
            float rowH = (h - pad * 2 - gap * 2) / 3f;
            float keyR = Math.min(style.defaultCornerDp * d * 0.35f, rowH * 0.45f);

            // Row 1 & 2: 6 keys
            for (int r = 0; r < 2; r++) {
                float y = pad + r * (rowH + gap);
                int cols = r == 0 ? 6 : 5;
                float xOff = r == 1 ? (w - pad * 2) * 0.06f : 0f;
                float keyW = ((w - pad * 2 - xOff * 2) - gap * (cols - 1)) / cols;
                for (int c = 0; c < cols; c++) {
                    float x = pad + xOff + c * (keyW + gap);
                    rect.set(x, y, x + keyW, y + rowH);
                    drawMiniKey(canvas, rect, keyR, false);
                }
            }

            // Row 3: func + spacebar + accent enter
            float y3 = pad + 2 * (rowH + gap);
            float usableW = w - pad * 2 - gap * 2;
            float funcW = usableW * 0.2f;
            float spaceW = usableW * 0.56f;
            float enterW = usableW * 0.24f;

            rect.set(pad, y3, pad + funcW, y3 + rowH);
            drawMiniKey(canvas, rect, keyR, false);

            rect.set(pad + funcW + gap, y3, pad + funcW + gap + spaceW, y3 + rowH);
            drawMiniKey(canvas, rect, keyR, false);

            rect.set(pad + funcW + gap + spaceW + gap, y3, w - pad, y3 + rowH);
            drawMiniKey(canvas, rect, keyR, true);
        }

        private void drawMiniKey(Canvas canvas, RectF r, float keyR, boolean accent) {
            if (accent && style == ExpressiveConfig.DesignStyle.EXPRESSIVE) {
                Path p = ExpressiveShapesPath.buildStarWavePath(r, 8, 0.1f, false);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(style.previewAccentColor);
                canvas.drawPath(p, paint);
                return;
            }
            if (style == ExpressiveConfig.DesignStyle.NEON) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(style.previewKeyColor);
                canvas.drawRoundRect(r, keyR, keyR, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1.2f * d);
                paint.setColor(accent ? style.previewSecondaryColor : style.previewAccentColor);
                canvas.drawRoundRect(r, keyR, keyR, paint);
                return;
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(accent ? style.previewAccentColor : style.previewKeyColor);
            canvas.drawRoundRect(r, keyR, keyR, paint);
            if (style == ExpressiveConfig.DesignStyle.GLASS) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(0.9f * d);
                paint.setColor(0x99FFFFFF);
                canvas.drawRoundRect(r, keyR, keyR, paint);
            }
        }
    }
}
