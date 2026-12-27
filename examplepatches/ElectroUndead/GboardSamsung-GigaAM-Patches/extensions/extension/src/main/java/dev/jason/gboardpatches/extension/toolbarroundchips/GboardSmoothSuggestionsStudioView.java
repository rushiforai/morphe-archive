package dev.jason.gboardpatches.extension.toolbarroundchips;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Keys Cafe-style live visual picker for Smooth Suggestion Animations:
 * - Interactive 3-word suggestion bar preview at top (tap to replay + gentle auto-demo)
 * - 3x2 grid of live-animated style tiles (Soft wave, Bounce, Shrink, Grow, Wobble, Slide)
 */
public final class GboardSmoothSuggestionsStudioView {
    private static final int ACCENT_PURPLE = 0xFF9C72E8;

    private GboardSmoothSuggestionsStudioView() {
    }

    public static View create(GboardPatchesSettingsContract.FeatureHost host) {
        return new StudioController(host.getContext()).root;
    }

    private static final class StudioController {
        final Context context;
        final boolean dark;
        final float density;
        final LinearLayout root;
        final SuggestionStripPreview previewView;
        final LinearLayout gridContainer;

        StudioController(Context context) {
            this.context = context;
            int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            this.dark = night == Configuration.UI_MODE_NIGHT_YES;
            this.density = context.getResources().getDisplayMetrics().density;

            root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            int padH = dp(4);
            root.setPadding(padH, dp(4), padH, dp(8));

            // 1. Live 3-word suggestion bar preview
            previewView = new SuggestionStripPreview(context, dark);
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(64));
            pLp.bottomMargin = dp(14);
            root.addView(previewView, pLp);

            // 2. 3x2 grid of live-animated style tiles
            gridContainer = new LinearLayout(context);
            gridContainer.setOrientation(LinearLayout.VERTICAL);
            root.addView(gridContainer);

            rebuildGrid();
        }

        private void rebuildGrid() {
            gridContainer.removeAllViews();
            int currentStyle = GboardToolbarRoundChipsSettings.readSmoothSuggestionsStyle(context);

            int[] styles = {
                    GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SOFT_WAVE,
                    GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_BOUNCE,
                    GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SHRINK,
                    GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_GROW,
                    GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_TILT,
                    GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SLIDE
            };
            int[] labels = {
                    R.string.gboard_patches_smooth_suggestions_style_soft_wave,
                    R.string.gboard_patches_smooth_suggestions_style_bounce,
                    R.string.gboard_patches_smooth_suggestions_style_shrink,
                    R.string.gboard_patches_smooth_suggestions_style_grow,
                    R.string.gboard_patches_smooth_suggestions_style_tilt,
                    R.string.gboard_patches_smooth_suggestions_style_slide
            };

            int cols = 3;
            int rows = (styles.length + cols - 1) / cols;
            for (int r = 0; r < rows; r++) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (r > 0) rLp.topMargin = dp(10);

                for (int c = 0; c < cols; c++) {
                    int idx = r * cols + c;
                    final int styleVal = styles[idx];
                    boolean selected = (styleVal == currentStyle);

                    LinearLayout cell = new LinearLayout(context);
                    cell.setOrientation(LinearLayout.VERTICAL);
                    cell.setGravity(Gravity.CENTER_HORIZONTAL);

                    StyleTileView tile = new StyleTileView(context, dark, styleVal, selected, idx);
                    cell.addView(tile, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(76)));

                    TextView caption = new TextView(context);
                    caption.setText(GboardSettingsText.get(context, labels[idx]));
                    caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                    caption.setGravity(Gravity.CENTER);
                    caption.setMaxLines(2);
                    caption.setTextColor(selected
                            ? (dark ? 0xFFC4B5FD : 0xFF6D28D9)
                            : (dark ? 0xFFB0B7C3 : 0xFF4B5563));
                    LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    capLp.topMargin = dp(4);
                    cell.addView(caption, capLp);

                    cell.setOnClickListener(v -> {
                        GboardToolbarRoundChipsSettings.writeSmoothSuggestionsStyle(context, styleVal);
                        if (!GboardToolbarRoundChipsSettings.readSmoothSuggestionsEnabled(context)) {
                            GboardToolbarRoundChipsSettings.writeSmoothSuggestionsEnabled(context, true);
                        }
                        rebuildGrid();
                        previewView.triggerDemo();
                    });

                    LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (c > 0) cellLp.leftMargin = dp(8);
                    row.addView(cell, cellLp);
                }
                gridContainer.addView(row, rLp);
            }
        }

        private int dp(int v) {
            return Math.round(v * density);
        }
    }

    /** Live interactive 3-word suggestion strip preview (tap to replay, gentle auto-loop). */
    private static final class SuggestionStripPreview extends View {
        private static final String[][] WORD_SETS = {
                {"привет", "как", "дела"},
                {"hello", "world", "today"},
                {"отлично", "супер", "круто"}
        };
        private final boolean dark;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private final RectF slotRect = new RectF();

        private int wordSetIndex = 0;
        private long animStartMs = 0L;

        private final Runnable autoLoop = new Runnable() {
            @Override
            public void run() {
                if (!canRunLoop()) return;
                wordSetIndex = (wordSetIndex + 1) % WORD_SETS.length;
                animStartMs = SystemClock.uptimeMillis();
                invalidate();
                postDelayed(this, 1450L);
            }
        };

        private boolean canRunLoop() {
            return isAttachedToWindow() && getWindowVisibility() == VISIBLE && isShown();
        }

        private void syncAutoLoopState(long initialDelayMs) {
            removeCallbacks(autoLoop);
            if (canRunLoop()) {
                postDelayed(autoLoop, initialDelayMs);
            }
        }

        SuggestionStripPreview(Context context, boolean dark) {
            super(context);
            this.dark = dark;
            this.density = context.getResources().getDisplayMetrics().density;
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(15f * density);
            animStartMs = SystemClock.uptimeMillis();
        }

        void triggerDemo() {
            wordSetIndex = (wordSetIndex + 1) % WORD_SETS.length;
            animStartMs = SystemClock.uptimeMillis();
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            syncAutoLoopState(500L);
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(autoLoop);
            super.onDetachedFromWindow();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == VISIBLE) {
                syncAutoLoopState(500L);
            } else {
                removeCallbacks(autoLoop);
            }
        }

        @Override
        protected void onVisibilityChanged(View changedView, int visibility) {
            super.onVisibilityChanged(changedView, visibility);
            if (visibility == VISIBLE) {
                syncAutoLoopState(500L);
            } else {
                removeCallbacks(autoLoop);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                triggerDemo();
                return true;
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            barRect.set(0, 0, w, h);
            float radius = 16f * density;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFF171A23 : 0xFFE5E9F0);
            canvas.drawRoundRect(barRect, radius, radius, paint);

            int style = GboardToolbarRoundChipsSettings.readSmoothSuggestionsStyle(getContext());
            long elapsed = SystemClock.uptimeMillis() - animStartMs;
            String[] words = WORD_SETS[wordSetIndex];
            float slotW = w / 3f;
            boolean anyRunning = false;

            for (int i = 0; i < 3; i++) {
                float delay = i * 45f;
                float localMs = elapsed - delay;
                float p = Math.max(0f, Math.min(1f, localMs / 360f));
                if (localMs < 360f) {
                    anyRunning = true;
                }
                slotRect.set(i * slotW, 0, (i + 1) * slotW, h);
                int save = canvas.save();
                float alpha = applyStyleTransform(canvas, slotRect, style, p, i, density);
                int baseColor = dark ? 0xFFF3F4F6 : 0xFF1F2937;
                int a = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
                textPaint.setColor((baseColor & 0x00FFFFFF) | (a << 24));
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float ty = slotRect.centerY() - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(words[i], slotRect.centerX(), ty, textPaint);
                canvas.restoreToCount(save);
            }

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1f * density);
            paint.setColor(dark ? 0xFF2D3140 : 0xFFCBD5E1);
            canvas.drawRoundRect(barRect, radius, radius, paint);

            if (anyRunning && canRunLoop()) {
                postInvalidateOnAnimation();
            }
        }
    }

    /** Live-animated preview tile for each suggestion animation style. */
    private static final class StyleTileView extends View {
        private static final long CYCLE_MS = 1450L;
        private final boolean dark;
        private final int style;
        private final boolean selected;
        private final int phaseIndex;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cardRect = new RectF();
        private final RectF pillRect = new RectF();
        private final Path cardClip = new Path();

        StyleTileView(Context context, boolean dark, int style, boolean selected, int phaseIndex) {
            super(context);
            this.dark = dark;
            this.style = style;
            this.selected = selected;
            this.phaseIndex = phaseIndex;
            this.density = context.getResources().getDisplayMetrics().density;
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(12.5f * density);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (getWindowVisibility() == VISIBLE && isShown()) {
                postInvalidateOnAnimation();
            }
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == VISIBLE && isAttachedToWindow()) {
                postInvalidateOnAnimation();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float pad = 3f * density;
            cardRect.set(pad, pad, w - pad, h - pad);
            float cardRadius = 14f * density;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFF1D202A : 0xFFF3F4F6);
            canvas.drawRoundRect(cardRect, cardRadius, cardRadius, paint);

            long now = SystemClock.uptimeMillis() + phaseIndex * 200L;
            float cyclePos = (now % CYCLE_MS) / (float) CYCLE_MS;
            float p = Math.min(1f, cyclePos / 0.42f);

            float pw = w * 0.68f;
            float ph = 30f * density;
            pillRect.set(w * 0.5f - pw * 0.5f, h * 0.5f - ph * 0.5f,
                    w * 0.5f + pw * 0.5f, h * 0.5f + ph * 0.5f);

            int save = canvas.save();
            cardClip.reset();
            cardClip.addRoundRect(cardRect, cardRadius, cardRadius, Path.Direction.CW);
            canvas.clipPath(cardClip);

            int itemSave = canvas.save();
            float alpha = applyStyleTransform(canvas, pillRect, style, p, phaseIndex, density);
            int pillColor = dark ? 0xFF2E3343 : 0xFFFFFFFF;
            int pillAlpha = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
            paint.setColor((pillColor & 0x00FFFFFF) | (pillAlpha << 24));
            canvas.drawRoundRect(pillRect, 9f * density, 9f * density, paint);

            int txtColor = dark ? 0xFFF3F4F6 : 0xFF1F2937;
            textPaint.setColor((txtColor & 0x00FFFFFF) | (pillAlpha << 24));
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float ty = pillRect.centerY() - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText("Abc", pillRect.centerX(), ty, textPaint);
            canvas.restoreToCount(itemSave);

            canvas.restoreToCount(save);

            if (selected) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.2f * density);
                paint.setColor(ACCENT_PURPLE);
                canvas.drawRoundRect(cardRect, cardRadius, cardRadius, paint);

                float br = 9f * density;
                float bx = cardRect.right - 2f * density;
                float by = cardRect.top + 2f * density;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(ACCENT_PURPLE);
                canvas.drawCircle(bx, by, br, paint);

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2f * density);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(0xFFFFFFFF);
                Path check = new Path();
                check.moveTo(bx - 3.8f * density, by + 0.4f * density);
                check.lineTo(bx - 1f * density, by + 3.2f * density);
                check.lineTo(bx + 4.2f * density, by - 2.8f * density);
                canvas.drawPath(check, paint);
                paint.setStyle(Paint.Style.FILL);
            }

            if (isAttachedToWindow() && getWindowVisibility() == VISIBLE && isShown()) {
                postInvalidateOnAnimation();
            }
        }
    }

    private static float applyStyleTransform(
            Canvas canvas, RectF rect, int style, float p, int slotIdx, float density) {
        // Spring ease-out with subtle overshoot
        float inv = 1f - p;
        float easeOut = 1f - inv * inv * inv;
        float overshoot = 1f - (float) Math.cos(p * Math.PI * 1.5) * inv * inv;

        switch (style) {
            case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_BOUNCE: {
                float hop = -9.5f * density * (float) Math.sin(p * Math.PI) * (1f - 0.2f * p);
                float sc = 1f + 0.10f * (float) Math.sin(p * Math.PI);
                canvas.translate(0f, hop);
                canvas.scale(sc, sc, rect.centerX(), rect.centerY());
                return Math.min(1f, 0.35f + 0.65f * easeOut);
            }
            case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SHRINK: {
                float sc = 0.72f + 0.28f * overshoot;
                canvas.scale(sc, sc, rect.centerX(), rect.centerY());
                return Math.min(1f, 0.25f + 0.75f * easeOut);
            }
            case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_GROW: {
                float sc = 1.24f - 0.24f * overshoot;
                canvas.scale(sc, sc, rect.centerX(), rect.centerY());
                return Math.min(1f, 0.25f + 0.75f * easeOut);
            }
            case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_TILT: {
                float dir = (slotIdx % 2 == 0) ? -1f : 1f;
                float angle = dir * 10f * (1f - easeOut) * (float) Math.cos(p * Math.PI);
                float sc = 0.88f + 0.12f * overshoot;
                canvas.rotate(angle, rect.centerX(), rect.centerY());
                canvas.scale(sc, sc, rect.centerX(), rect.centerY());
                return Math.min(1f, 0.3f + 0.7f * easeOut);
            }
            case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SLIDE: {
                float dx = 12f * density * (1f - easeOut);
                canvas.translate(dx, 0f);
                return easeOut;
            }
            case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SOFT_WAVE:
            default: {
                float sc = 0.86f + 0.14f * easeOut;
                float dy = 3f * density * (1f - easeOut);
                canvas.translate(0f, dy);
                canvas.scale(sc, sc, rect.centerX(), rect.centerY());
                return easeOut;
            }
        }
    }
}
