package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Compact visual cheat-sheet card showing the Spacebar hold-to-talk swipe directions:
 * Left = Cancel, Up = Lock, Right = Pause (when Pause &amp; resume is enabled).
 */
final class RamblerSpacebarGestureGuideView extends LinearLayout {
    private final DiagramCanvasView diagramView;
    private final TextView captionView;
    private String mode = RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID;
    private boolean pauseEnabled = true;

    RamblerSpacebarGestureGuideView(Context context) {
        super(context);
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
        setOrientation(VERTICAL);
        setTag("spacebar_gesture_guide");
        setPadding(dp(16), dp(12), dp(16), dp(13));

        TextView title = new TextView(context);
        title.setText(RamblerText.get(context, R.string.rambler_beh_gesture_guide_title));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(pal.accent);
        addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        diagramView = new DiagramCanvasView(context, pal);
        LinearLayout.LayoutParams diagLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(104));
        diagLp.topMargin = dp(8);
        addView(diagramView, diagLp);

        captionView = new TextView(context);
        captionView.setTag("spacebar_gesture_guide_caption");
        captionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        captionView.setTextColor(pal.secondary);
        captionView.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capLp.topMargin = dp(6);
        addView(captionView, capLp);

        updateState(mode, pauseEnabled);
    }

    void updateState(String spacebarMode, boolean pauseEnabled) {
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD.equals(spacebarMode)
                || RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(spacebarMode)) {
            this.mode = spacebarMode;
        } else {
            this.mode = RamblerEnhancementsSettings.SPACEBAR_MODE_HYBRID;
        }
        this.pauseEnabled = pauseEnabled;
        diagramView.setPauseEnabled(pauseEnabled);
        if (RamblerEnhancementsSettings.SPACEBAR_MODE_HOLD.equals(this.mode)) {
            captionView.setText(RamblerText.get(getContext(), R.string.rambler_beh_gesture_mode_hold));
        } else if (RamblerEnhancementsSettings.SPACEBAR_MODE_TOGGLE.equals(this.mode)) {
            captionView.setText(RamblerText.get(getContext(), R.string.rambler_beh_gesture_mode_toggle));
        } else {
            captionView.setText(RamblerText.get(getContext(), R.string.rambler_beh_gesture_mode_hybrid));
        }
    }

    private int dp(int value) {
        return RamblerUiKit.dp(getContext(), value);
    }

    private static final class DiagramCanvasView extends View {
        private final RamblerWaveformDialogs.Palette pal;
        private final float density;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path arrowPath = new Path();

        private final String cancelLabel;
        private final String lockLabel;
        private final String pauseLabel;
        private final String spaceLabel;
        private boolean pauseEnabled = true;

        DiagramCanvasView(Context context, RamblerWaveformDialogs.Palette pal) {
            super(context);
            this.pal = pal;
            this.density = context.getResources().getDisplayMetrics().density;
            this.cancelLabel = "\u2715 " + RamblerText.get(context, R.string.rambler_spacebar_gesture_cancel);
            this.lockLabel = RamblerText.get(context, R.string.rambler_spacebar_gesture_lock);
            this.pauseLabel = "\u2016 " + RamblerText.get(context, R.string.rambler_spacebar_gesture_pause);
            this.spaceLabel = RamblerText.get(context, R.string.rambler_beh_gesture_spacebar_label);

            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(1.2f * density);
            arrowPaint.setStyle(Paint.Style.STROKE);
            arrowPaint.setStrokeWidth(1.8f * density);
            arrowPaint.setStrokeCap(Paint.Cap.ROUND);
            arrowPaint.setStrokeJoin(Paint.Join.ROUND);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        void setPauseEnabled(boolean enabled) {
            this.pauseEnabled = enabled;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float cx = w * 0.5f;

            // Subtle backdrop frame
            rect.set(0f, 0f, w, h);
            fillPaint.setColor(pal.surfaceAlt);
            canvas.drawRoundRect(rect, 14f * density, 14f * density, fillPaint);

            int cancelFg = pal.primary;
            int cancelBg = pal.surface;
            int lockFg = pal.accent;
            int lockBg = pal.selected;
            int pauseFg = pal.primary;
            int pauseBg = pal.surface;

            float pillH = 26f * density;
            textPaint.setTextSize(11.5f * density);

            // Top: Lock pill
            float lockW = Math.max(66f * density, textPaint.measureText(lockLabel) + 22f * density);
            float lockTop = 10f * density;
            drawPill(canvas, cx - lockW * 0.5f, lockTop, cx + lockW * 0.5f, lockTop + pillH,
                    lockBg, lockFg, lockLabel, 255);

            // Bottom center: Spacebar key
            float spaceW = Math.min(w * 0.36f, Math.max(96f * density, textPaint.measureText(spaceLabel) + 22f * density));
            float spaceH = 30f * density;
            float spaceBottom = h - 10f * density;
            float spaceTop = spaceBottom - spaceH;
            float spaceCy = (spaceTop + spaceBottom) * 0.5f;
            drawPill(canvas, cx - spaceW * 0.5f, spaceTop, cx + spaceW * 0.5f, spaceBottom,
                    pal.surface, pal.primary, spaceLabel, 255);

            // Up arrow from Space to Lock
            drawArrow(canvas, cx, spaceTop - 4f * density, cx, lockTop + pillH + 5f * density,
                    RamblerWaveformDialogs.withAlpha(lockFg, 200));

            // Left: Cancel pill
            float cancelW = Math.min(w * 0.27f, Math.max(64f * density, textPaint.measureText(cancelLabel) + 18f * density));
            float sideMargin = 10f * density;
            drawPill(canvas, sideMargin, spaceCy - pillH * 0.5f, sideMargin + cancelW, spaceCy + pillH * 0.5f,
                    cancelBg, cancelFg, cancelLabel, 255);
            drawArrow(canvas, cx - spaceW * 0.5f - 5f * density, spaceCy,
                    sideMargin + cancelW + 5f * density, spaceCy,
                    RamblerWaveformDialogs.withAlpha(cancelFg, 200));

            // Right: Pause pill (muted when Pause & resume is off)
            float pauseW = Math.min(w * 0.27f, Math.max(64f * density, textPaint.measureText(pauseLabel) + 18f * density));
            int pauseAlpha = pauseEnabled ? 255 : 95;
            drawPill(canvas, w - sideMargin - pauseW, spaceCy - pillH * 0.5f, w - sideMargin, spaceCy + pillH * 0.5f,
                    pauseBg, pauseFg, pauseLabel, pauseAlpha);
            drawArrow(canvas, cx + spaceW * 0.5f + 5f * density, spaceCy,
                    w - sideMargin - pauseW - 5f * density, spaceCy,
                    RamblerWaveformDialogs.withAlpha(pauseFg, pauseEnabled ? 200 : 75));
        }

        private void drawPill(
                Canvas canvas,
                float left,
                float top,
                float right,
                float bottom,
                int bgColor,
                int fgColor,
                String label,
                int alpha) {
            float r = (bottom - top) * 0.5f;
            rect.set(left, top, right, bottom);
            fillPaint.setColor(RamblerWaveformDialogs.withAlpha(
                    bgColor, Math.round(android.graphics.Color.alpha(bgColor) * (alpha / 255f))));
            canvas.drawRoundRect(rect, r, r, fillPaint);

            strokePaint.setColor(RamblerWaveformDialogs.withAlpha(fgColor, Math.round(alpha * 0.45f)));
            canvas.drawRoundRect(rect, r, r, strokePaint);

            textPaint.setColor(RamblerWaveformDialogs.withAlpha(fgColor, alpha));
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = (top + bottom) * 0.5f - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(label, (left + right) * 0.5f, textY, textPaint);
        }

        private void drawArrow(Canvas canvas, float x1, float y1, float x2, float y2, int color) {
            arrowPaint.setColor(color);
            canvas.drawLine(x1, y1, x2, y2, arrowPaint);
            float dx = x2 - x1;
            float dy = y2 - y1;
            float len = (float) Math.hypot(dx, dy);
            if (len < 2f) {
                return;
            }
            float ux = dx / len;
            float uy = dy / len;
            float head = 4.8f * density;
            float px = -uy;
            float py = ux;
            arrowPath.reset();
            arrowPath.moveTo(x2 - ux * head + px * head * 0.7f, y2 - uy * head + py * head * 0.7f);
            arrowPath.lineTo(x2, y2);
            arrowPath.lineTo(x2 - ux * head - px * head * 0.7f, y2 - uy * head - py * head * 0.7f);
            canvas.drawPath(arrowPath, arrowPaint);
        }
    }
}
