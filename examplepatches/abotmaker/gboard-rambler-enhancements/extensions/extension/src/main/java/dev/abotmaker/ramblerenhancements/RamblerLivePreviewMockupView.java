package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Interactive live-preview mockup card embedded at the top of the Live Transcription Preview
 * settings screen. Updates in place whenever the user toggles Floating Pill vs. Docked Bar,
 * 1 vs. 2 lines, or Speaking vs. Waiting stage.
 */
final class RamblerLivePreviewMockupView extends LinearLayout {
    static volatile boolean disableAutoTickForTesting = false;

    private final RamblerWaveformDialogs.Palette pal;
    private final FrameLayout stageFrame;
    private final LinearLayout previewSlot;
    private final LinearLayout previewSurface;
    private final LinearLayout activeBadgesRow;
    private final MiniWaveBarsView waveBars;
    private final TextView previewText;
    private final LinearLayout miniKeyboardBar;

    private String style = RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_PILL;
    private boolean compactOneLine = false;
    private boolean showWhileWaiting = true;
    private boolean waitingStage = false;
    private boolean showActiveBadges = false;

    RamblerLivePreviewMockupView(Context context) {
        super(context);
        this.pal = RamblerWaveformDialogs.palette(context);
        setOrientation(VERTICAL);
        setTag("live_preview_mockup_view");

        // Phone-like keyboard viewport frame derived from the active Material You / theme palette
        stageFrame = new FrameLayout(context);
        int stageBg = RamblerWaveformDialogs.blendColors(
                pal.background, pal.surfaceAlt, pal.isDark ? 0.35f : 0.45f);
        stageFrame.setBackground(RamblerUiKit.roundedBackground(
                context, 16, stageBg, pal.stroke, 1));
        stageFrame.setClipToPadding(false);

        LinearLayout stack = new LinearLayout(context);
        stack.setOrientation(VERTICAL);
        stack.setGravity(Gravity.BOTTOM);

        // Simulated app canvas hint (faint message bubbles so floating vs docked is unmistakable)
        LinearLayout mockAppSpace = new LinearLayout(context);
        mockAppSpace.setOrientation(VERTICAL);
        mockAppSpace.setPadding(dp(14), dp(10), dp(14), dp(8));

        View ghostLine1 = new View(context);
        ghostLine1.setBackground(RamblerUiKit.roundedBackground(
                context, 8, RamblerWaveformDialogs.withAlpha(pal.secondary, 36), 0, 0));
        mockAppSpace.addView(ghostLine1, new LinearLayout.LayoutParams(dp(140), dp(8)));

        View ghostLine2 = new View(context);
        ghostLine2.setBackground(RamblerUiKit.roundedBackground(
                context, 8, RamblerWaveformDialogs.withAlpha(pal.secondary, 26), 0, 0));
        LinearLayout.LayoutParams gl2 = new LinearLayout.LayoutParams(dp(96), dp(8));
        gl2.topMargin = dp(6);
        mockAppSpace.addView(ghostLine2, gl2);

        stack.addView(mockAppSpace, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Slot holding either the floating pill (with margin) or docked bar (full width)
        previewSlot = new LinearLayout(context);
        previewSlot.setOrientation(VERTICAL);
        previewSlot.setGravity(Gravity.CENTER_HORIZONTAL);

        previewSurface = new LinearLayout(context);
        previewSurface.setTag("live_preview_mockup_surface");
        previewSurface.setOrientation(VERTICAL);

        activeBadgesRow = new LinearLayout(context);
        activeBadgesRow.setTag("live_preview_mockup_badges");
        activeBadgesRow.setOrientation(HORIZONTAL);
        activeBadgesRow.setGravity(Gravity.CENTER_VERTICAL);
        activeBadgesRow.addView(createSampleBadge(
                context,
                RamblerText.get(context, R.string.rambler_lp_badge_sample_translate),
                pal.selected,
                pal.accent));
        LinearLayout.LayoutParams ruleBadgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ruleBadgeLp.leftMargin = dp(6);
        activeBadgesRow.addView(createSampleBadge(
                context,
                RamblerText.get(context, R.string.rambler_lp_badge_sample_style),
                pal.isDark ? 0x1EFFFFFF : 0x12000000,
                pal.primary), ruleBadgeLp);
        LinearLayout.LayoutParams badgeRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeRowLp.bottomMargin = dp(5);
        activeBadgesRow.setVisibility(View.GONE);
        previewSurface.addView(activeBadgesRow, badgeRowLp);

        LinearLayout contentRow = new LinearLayout(context);
        contentRow.setOrientation(HORIZONTAL);
        contentRow.setGravity(Gravity.CENTER_VERTICAL);

        waveBars = new MiniWaveBarsView(context, pal.isDark);
        LinearLayout.LayoutParams waveLp = new LinearLayout.LayoutParams(dp(18), dp(16));
        waveLp.rightMargin = dp(10);
        contentRow.addView(waveBars, waveLp);

        previewText = new TextView(context);
        previewText.setTag("live_preview_mockup_text");
        previewText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        previewText.setLineSpacing(0f, 1.12f);
        contentRow.addView(previewText, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        previewSurface.addView(contentRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        previewSlot.addView(previewSurface, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        stack.addView(previewSlot, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Mini keyboard top bar to anchor the visual relationship
        miniKeyboardBar = new LinearLayout(context);
        miniKeyboardBar.setOrientation(HORIZONTAL);
        miniKeyboardBar.setGravity(Gravity.CENTER_VERTICAL);
        miniKeyboardBar.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable kbBg = new GradientDrawable();
        kbBg.setColor(pal.surfaceAlt);
        float bottomR = RamblerUiKit.dpf(context, 15f);
        kbBg.setCornerRadii(new float[]{0f, 0f, 0f, 0f, bottomR, bottomR, bottomR, bottomR});
        miniKeyboardBar.setBackground(kbBg);

        int keyFill = RamblerWaveformDialogs.blendColors(
                pal.surface, pal.primary, pal.isDark ? 0.08f : 0.0f);
        for (int i = 0; i < 4; i++) {
            View key = new View(context);
            key.setBackground(RamblerUiKit.roundedBackground(context, 6, keyFill, 0, 0));
            LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                    i == 2 ? 0 : dp(24), dp(14), i == 2 ? 1.0f : 0f);
            if (i > 0) {
                klp.leftMargin = dp(8);
            }
            miniKeyboardBar.addView(key, klp);
        }
        stack.addView(miniKeyboardBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        stageFrame.addView(stack, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addView(stageFrame, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        applyState();
    }

    void setPreviewOptions(
            String style,
            boolean compactOneLine,
            boolean showWhileWaiting,
            boolean waitingStage) {
        setPreviewOptions(style, compactOneLine, showWhileWaiting, waitingStage, showActiveBadges);
    }

    void setPreviewOptions(
            String style,
            boolean compactOneLine,
            boolean showWhileWaiting,
            boolean waitingStage,
            boolean showActiveBadges) {
        this.style = RamblerEnhancementsSettings.normalizeLivePreviewStyle(style);
        this.compactOneLine = compactOneLine;
        this.showWhileWaiting = showWhileWaiting;
        this.waitingStage = waitingStage;
        this.showActiveBadges = showActiveBadges;
        applyState();
    }

    boolean isShowingActiveBadges() {
        return showActiveBadges;
    }

    boolean isDockedMode() {
        return RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED.equals(style);
    }

    boolean isCompactOneLine() {
        return compactOneLine;
    }

    private void applyState() {
        boolean docked = isDockedMode();
        int bgColor = RamblerLivePreviewOverlay.resolveSurfaceBgColor(getContext(), pal.isDark);
        int strokeColor = RamblerLivePreviewOverlay.resolveSurfaceStrokeColor(getContext(), pal.isDark);
        int finalColor = pal.primary;
        int partialColor = RamblerWaveformDialogs.withAlpha(pal.secondary, 210);

        if (docked) {
            previewSlot.setPadding(0, 0, 0, 0);
            previewSurface.setPadding(dp(14), dp(8), dp(14), dp(8));
            GradientDrawable barBg = new GradientDrawable();
            barBg.setColor(bgColor);
            barBg.setStroke(Math.max(1, dp(1)), strokeColor);
            previewSurface.setBackground(barBg);
        } else {
            previewSlot.setPadding(dp(12), dp(2), dp(12), dp(8));
            previewSurface.setPadding(dp(13), dp(9), dp(14), dp(9));
            previewSurface.setBackground(RamblerUiKit.roundedBackground(
                    getContext(), 20, bgColor, strokeColor, 1));
        }

        activeBadgesRow.setVisibility(showActiveBadges ? View.VISIBLE : View.GONE);

        if (waitingStage) {
            previewSurface.setAlpha(showWhileWaiting ? 1.0f : 0.25f);
            previewText.setMaxLines(1);
            previewText.setSingleLine(true);
            previewText.setEllipsize(TextUtils.TruncateAt.END);
            previewText.setText(RamblerText.get(
                    getContext(), R.string.rambler_lp_preview_waiting_sample));
            previewText.setTextColor(partialColor);
            waveBars.setWaitingMode(true);
        } else {
            previewSurface.setAlpha(1.0f);
            previewText.setSingleLine(compactOneLine);
            previewText.setMaxLines(compactOneLine ? 1 : 2);
            previewText.setEllipsize(compactOneLine
                    ? TextUtils.TruncateAt.START
                    : TextUtils.TruncateAt.END);

            String committed = RamblerText.get(
                    getContext(), R.string.rambler_lp_preview_sample_committed);
            String partial = RamblerText.get(
                    getContext(), R.string.rambler_lp_preview_sample_partial);
            SpannableStringBuilder sb = new SpannableStringBuilder();
            sb.append(committed);
            sb.setSpan(new ForegroundColorSpan(finalColor),
                    0, committed.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            int pStart = sb.length();
            sb.append(partial);
            sb.setSpan(new ForegroundColorSpan(partialColor),
                    pStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            previewText.setText(sb);
            waveBars.setWaitingMode(false);
        }
    }

    private TextView createSampleBadge(Context context, String label, int bgColor, int fgColor) {
        TextView tv = new TextView(context);
        tv.setText(label);
        tv.setSingleLine(true);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(fgColor);
        tv.setPadding(dp(8), dp(2), dp(8), dp(2));
        tv.setBackground(RamblerUiKit.roundedBackground(context, 999, bgColor, 0, 0));
        return tv;
    }

    private int dp(int value) {
        return RamblerUiKit.dp(getContext(), value);
    }

    private static final class MiniWaveBarsView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private final float density;
        private boolean waitingMode;
        private boolean animating;
        private float phase;
        private long lastMs;

        private final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                if (disableAutoTickForTesting || !animating || !isAttachedToWindow()) {
                    return;
                }
                long now = SystemClock.uptimeMillis();
                float dt = lastMs == 0L ? 0.016f : Math.min(0.05f, (now - lastMs) / 1000f);
                lastMs = now;
                phase += dt * (waitingMode ? 3.2f : 5.4f);
                invalidate();
                postOnAnimation(this);
            }
        };

        MiniWaveBarsView(Context context, boolean dark) {
            super(context);
            this.density = context.getResources().getDisplayMetrics().density;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFFF28B82 : 0xFFEA4335);
        }

        void setWaitingMode(boolean waiting) {
            this.waitingMode = waiting;
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            startTicking();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == VISIBLE) {
                startTicking();
            } else {
                stopTicking();
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            stopTicking();
            super.onDetachedFromWindow();
        }

        private void startTicking() {
            if (disableAutoTickForTesting || !isAttachedToWindow() || getWindowVisibility() != VISIBLE) {
                return;
            }
            if (!animating) {
                animating = true;
                lastMs = SystemClock.uptimeMillis();
                postOnAnimation(ticker);
            }
        }

        private void stopTicking() {
            animating = false;
            removeCallbacks(ticker);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float barW = Math.max(2.2f * density, w * 0.21f);
            float gap = (w - barW * 3f) / 2f;
            float[] offsets = {0.0f, 1.3f, 2.5f};
            for (int i = 0; i < 3; i++) {
                float wave = (float) (0.5 + 0.5 * Math.sin(phase + offsets[i]));
                float minFrac = waitingMode ? 0.25f : 0.30f;
                float maxFrac = waitingMode ? 0.58f : (i == 1 ? 0.92f : 0.76f);
                float bh = h * (minFrac + (maxFrac - minFrac) * wave);
                float left = i * (barW + gap);
                float top = (h - bh) * 0.5f;
                barRect.set(left, top, left + barW, top + bh);
                canvas.drawRoundRect(barRect, barW * 0.5f, barW * 0.5f, paint);
            }
        }
    }
}
