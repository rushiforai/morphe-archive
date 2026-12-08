package app.zaxor.extension.chess.settings;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Checkable;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.x0r.BiometricAppLock;

/**
 * Reusable Material You 3 / One UI 7 inspired native Android UI component library for Chess X0R Studio.
 * Zero per-frame onDraw allocations, full lifecycle/detach animator cleanup, 48dp accessibility targets,
 * FLAG_SECURE-aware bottom sheets with sticky footers & responsive width/height bounds.
 */
public final class StudioComponents {
    private StudioComponents() {}

    public interface OnToggle {
        void onChanged(boolean checked);
    }

    public interface OnIndex {
        void onIndex(int index);
    }

    public interface OnSliderChange {
        void onValue(int value);
    }

    // ---- System Bar Styling (Light & Dark Icon Safe, API 26+) ----

    public static void applySystemBars(Activity act, StudioThemeEngine.Tokens t, int navColor) {
        applySystemBars(act, t, t.statusBarColor, navColor);
    }

    @SuppressWarnings("deprecation")
    public static void applySystemBars(Activity act, StudioThemeEngine.Tokens t, int statusColor, int navColor) {
        if (act == null || act.getWindow() == null) return;
        Window w = act.getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.setStatusBarColor(statusColor);
        w.setNavigationBarColor(navColor);
        applyLightBarIcons(w, t.isLight);
    }

    @SuppressWarnings("deprecation")
    private static void applyLightBarIcons(Window w, boolean isLight) {
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController ctrl = w.getInsetsController();
            if (ctrl != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                ctrl.setSystemBarsAppearance(isLight ? mask : 0, mask);
            }
        } else {
            int flags = decor.getSystemUiVisibility();
            int lightFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) {
                lightFlags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            if (isLight) flags |= lightFlags;
            else flags &= ~lightFlags;
            decor.setSystemUiVisibility(flags);
        }
    }

    // ---- Haptics & Micro-Interactions ----

    public static void hapticTap(View v, StudioThemeEngine.Tokens t) {
        if (v != null && t != null && t.hapticsEnabled) {
            try {
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            } catch (Throwable ignored) {}
        }
    }

    /** Subtle tactile spring scale-down on press; uses cached animScale (zero Binder IPC on move). */
    public static void attachPressSpring(View v, StudioThemeEngine.Tokens t) {
        if (v == null || t == null) return;
        v.setOnTouchListener((view, event) -> {
            int action = event.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL) {
                return false;
            }
            long dur = t.animDuration(110L);
            if (dur == 0L) return false;
            if (action == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.982f).scaleY(0.982f).setDuration(dur).start();
            } else {
                view.animate().scaleX(1f).scaleY(1f)
                    .setDuration(Math.max(90L, dur + 40L))
                    .setInterpolator(new OvershootInterpolator(1.2f))
                    .start();
            }
            return false;
        });
    }

    /** Bounded staggered fade + gentle slide-up reveal (never infinite; respects Reduced Motion). */
    public static void animateEntrance(View v, StudioThemeEngine.Tokens t, int index) {
        if (v == null || t == null) return;
        long dur = t.animDuration(210L);
        if (dur == 0L) return;
        long delay = Math.min(index, 6) * Math.max(16L, dur / 8L);
        v.setAlpha(0f);
        v.setTranslationY(dp(v.getContext(), 10));
        v.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(dur)
            .setInterpolator(new DecelerateInterpolator(1.6f))
            .start();
    }

    // ---- Drawables & Surface Builders ----

    public static GradientDrawable roundedRect(int fill, float radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0 && Color.alpha(strokeColor) > 0) {
            d.setStroke(strokeWidthPx, strokeColor);
        }
        return d;
    }

    public static GradientDrawable gradientRect(int startColor, int endColor, float radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR, new int[] {startColor, endColor});
        d.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0 && Color.alpha(strokeColor) > 0) {
            d.setStroke(strokeWidthPx, strokeColor);
        }
        return d;
    }

    public static Drawable ripple(StudioThemeEngine.Tokens t, Drawable content, float radiusPx) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(t.ripple), content, mask);
    }

    public static Drawable rowRipple(StudioThemeEngine.Tokens t) {
        return new RippleDrawable(ColorStateList.valueOf(t.ripple), null, new ColorDrawable(Color.WHITE));
    }

    public static LinearLayout card(Context ctx, StudioThemeEngine.Tokens t) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        float radius = dp(ctx, t.cornerDp);
        int strokeW = StudioThemeEngine.SURFACE_FLAT.equals(t.surfaceStyle) ? 0 : Math.max(1, dp(ctx, 1));
        if (StudioThemeEngine.SURFACE_GLASS.equals(t.surfaceStyle)) {
            int topTint = StudioThemeEngine.blend(t.card, t.isLight ? Color.WHITE : t.accent, t.isLight ? 0.14f : 0.08f);
            card.setBackground(gradientRect(topTint, t.card, radius, strokeW, t.border));
        } else {
            card.setBackground(roundedRect(t.card, radius, strokeW, t.border));
        }
        card.setClipToOutline(true);
        if (StudioThemeEngine.SURFACE_ELEVATED.equals(t.surfaceStyle)) {
            card.setElevation(dp(ctx, t.isLight ? 3 : 2));
        }
        return card;
    }

    public static LinearLayout.LayoutParams cardParams(Context ctx, StudioThemeEngine.Tokens t, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int mh = dp(ctx, t.cardMarginH());
        lp.setMargins(mh, dp(ctx, topDp), mh, 0);
        return lp;
    }

    /** Gradient Hero Dashboard Card with subtle geometric chessboard watermark (zero onDraw allocations). */
    public static LinearLayout heroCard(Context ctx, StudioThemeEngine.Tokens t) {
        ChessWatermarkLayout hero = new ChessWatermarkLayout(ctx, t);
        hero.setOrientation(LinearLayout.VERTICAL);
        float radius = dp(ctx, Math.min(28, t.cornerDp + 4));
        if (t.headerGradient) {
            hero.setBackground(gradientRect(t.heroGradStart, t.heroGradEnd, radius, Math.max(1, dp(ctx, 1)), 0x38FFFFFF));
        } else {
            hero.setBackground(roundedRect(t.card, radius, Math.max(1, dp(ctx, 1)), t.accentBorder));
        }
        hero.setClipToOutline(true);
        hero.setElevation(dp(ctx, t.isLight ? 6 : 4));
        return hero;
    }

    private static final class ChessWatermarkLayout extends LinearLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean drawWatermark;

        ChessWatermarkLayout(Context ctx, StudioThemeEngine.Tokens t) {
            super(ctx);
            setWillNotDraw(false);
            this.drawWatermark = t.headerGradient;
            paint.setColor(0x0BFFFFFF);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (!drawWatermark) return;
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float sq = dp(getContext(), 22);
            int cols = 5, rows = 4;
            float startX = w - cols * sq + dp(getContext(), 10);
            float startY = -dp(getContext(), 4);
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if ((r + c) % 2 == 0) {
                        float left = startX + c * sq;
                        float top = startY + r * sq;
                        canvas.drawRoundRect(left, top, left + sq - 2f, top + sq - 2f, 4f, 4f, paint);
                    }
                }
            }
        }
    }

    // ---- Section Header & Badges ----

    public static LinearLayout sectionHeader(Context ctx, StudioThemeEngine.Tokens t, String title, int colorStart, int colorEnd, String countText) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(ctx, 20), dp(ctx, t.sectionTopDp()), dp(ctx, 18), dp(ctx, 7));

        int readableStart = t.isLight ? StudioThemeEngine.ensureLightBgContrast(colorStart) : colorStart;
        View dot = new View(ctx);
        dot.setBackground(gradientRect(readableStart, colorEnd, dp(ctx, 4), 0, 0));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(ctx, 5), dp(ctx, 16));
        dotLp.setMarginEnd(dp(ctx, 9));
        row.addView(dot, dotLp);

        TextView tv = text(ctx, title, 13.5f, readableStart, true);
        tv.setLetterSpacing(0.02f);
        row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (countText != null && !countText.isEmpty()) {
            TextView pill = badgePill(ctx, countText, StudioThemeEngine.withAlpha(readableStart, t.isLight ? 0x1A : 0x26), readableStart);
            row.addView(pill);
        }
        return row;
    }

    public static TextView badgePill(Context ctx, String label, int bgColor, int fgColor) {
        TextView tv = text(ctx, label, 11f, fgColor, true);
        tv.setPadding(dp(ctx, 8), dp(ctx, 3), dp(ctx, 8), dp(ctx, 3));
        tv.setBackground(roundedRect(bgColor, dp(ctx, 99), 0, 0));
        return tv;
    }

    public static View divider(Context ctx, StudioThemeEngine.Tokens t, int startDp) {
        View d = new View(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(ctx, 1) / 2));
        lp.setMarginStart(dp(ctx, startDp));
        lp.setMarginEnd(dp(ctx, 14));
        d.setLayoutParams(lp);
        d.setBackgroundColor(t.divider);
        return d;
    }

    public static TextView caption(Context ctx, StudioThemeEngine.Tokens t, String value) {
        TextView tv = text(ctx, value, 12.5f, t.textSecondary, false);
        tv.setLineSpacing(dp(ctx, 2), 1f);
        tv.setPadding(dp(ctx, 20), dp(ctx, 9), dp(ctx, 20), dp(ctx, 4));
        return tv;
    }

    public static TextView text(Context ctx, String value, float sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(value);
        tv.setTextColor(color);
        tv.setTextSize(sp);
        if (bold) tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return tv;
    }

    // ---- Colorful Icon Badge Container ----

    public static FrameLayout iconBadge(Context ctx, StudioThemeEngine.Tokens t, Drawable glyph, int colorStart, int colorEnd, int sizeDp) {
        FrameLayout box = new FrameLayout(ctx);
        int px = dp(ctx, sizeDp);
        box.setLayoutParams(new LinearLayout.LayoutParams(px, px));
        String style = t.iconStyle;
        float radius = StudioThemeEngine.ICON_CIRCLE.equals(style)
            ? px / 2f
            : dp(ctx, Math.min(sizeDp * 0.34f, Math.max(8, t.cornerDp * 0.65f)));

        int readableColor = t.isLight ? StudioThemeEngine.ensureLightBgContrast(colorStart) : colorStart;
        int tintColor;
        if (StudioThemeEngine.ICON_GRADIENT.equals(style)) {
            int[] g = StudioThemeEngine.harmonizeGradientWithInk(colorStart, colorEnd);
            box.setBackground(gradientRect(g[0], g[1], radius, 0, 0));
            tintColor = g[2];
        } else if (StudioThemeEngine.ICON_OUTLINED.equals(style)) {
            box.setBackground(roundedRect(
                StudioThemeEngine.withAlpha(readableColor, t.isLight ? 0x0E : 0x16),
                radius, Math.max(1, dp(ctx, 1.5f)), StudioThemeEngine.withAlpha(readableColor, 0x99)));
            tintColor = readableColor;
        } else {
            box.setBackground(roundedRect(
                StudioThemeEngine.withAlpha(readableColor, t.isLight ? 0x1C : 0x26),
                radius, Math.max(1, dp(ctx, 1)), StudioThemeEngine.withAlpha(readableColor, t.isLight ? 0x38 : 0x44)));
            tintColor = readableColor;
        }

        if (glyph != null) {
            Drawable mutated = glyph.mutate();
            mutated.setTint(tintColor);
            ImageView iv = new ImageView(ctx);
            iv.setImageDrawable(mutated);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int iconPx = dp(ctx, Math.round(sizeDp * 0.52f));
            box.addView(iv, new FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER));
        }
        return box;
    }

    public static Drawable hostOrStudioIcon(Context ctx, String hostName, int fallbackStudioId, int color) {
        if (hostName != null && !hostName.isEmpty()) {
            int id = Utils.resourceId(hostName, "drawable");
            if (id != 0) {
                try {
                    Drawable d = ctx.getDrawable(id);
                    if (d != null) return d.mutate();
                } catch (Throwable ignored) {}
            }
        }
        return StudioIcons.create(fallbackStudioId, color);
    }

    // ---- Custom Material 3 Animated Toggle Switch (48dp touch height, zero boxing, clean detach) ----

    public static final class StudioSwitch extends View implements Checkable {
        private final StudioThemeEngine.Tokens tokens;
        private final int onTrackColor;
        private final int onThumbColor;
        private boolean checked;
        private float progress;
        private ValueAnimator animator;
        private OnToggle listener;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path checkPath = new Path();
        private final RectF trackRect = new RectF();

        public StudioSwitch(Context ctx, StudioThemeEngine.Tokens tokens, boolean initial, OnToggle listener) {
            this(ctx, tokens, initial, tokens.accent, listener);
        }

        public StudioSwitch(Context ctx, StudioThemeEngine.Tokens tokens, boolean initial, int accentOverride, OnToggle listener) {
            super(ctx);
            this.tokens = tokens;
            this.onTrackColor = accentOverride;
            this.onThumbColor = StudioThemeEngine.contrastInk(accentOverride);
            this.checked = initial;
            this.progress = initial ? 1f : 0f;
            this.listener = listener;
            setClickable(true);
            setFocusable(true);
            checkPaint.setStyle(Paint.Style.STROKE);
            checkPaint.setStrokeCap(Paint.Cap.ROUND);
            checkPaint.setStrokeJoin(Paint.Join.ROUND);
            setOnClickListener(v -> toggle());
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            // Full 48dp accessible vertical touch target with 30dp visual track centered inside
            setMeasuredDimension(dp(getContext(), 52), dp(getContext(), 48));
        }

        @Override
        protected void onDetachedFromWindow() {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            super.onDetachedFromWindow();
        }

        @Override
        public boolean isChecked() {
            return checked;
        }

        @Override
        public void setChecked(boolean newChecked) {
            setCheckedInternal(newChecked, false);
        }

        private void setCheckedInternal(boolean newChecked, boolean notify) {
            if (this.checked == newChecked) return;
            this.checked = newChecked;
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            long dur = isAttachedToWindow() ? tokens.animDuration(210L) : 0L;
            float target = checked ? 1f : 0f;
            if (dur == 0L) {
                progress = target;
                invalidate();
            } else {
                animator = ValueAnimator.ofFloat(progress, target);
                animator.setDuration(dur);
                animator.setInterpolator(new OvershootInterpolator(1.2f));
                animator.addUpdateListener(a -> {
                    progress = (Float) a.getAnimatedValue();
                    invalidate();
                });
                animator.start();
            }
            sendAccessibilityEvent(notify ? AccessibilityEvent.TYPE_VIEW_CLICKED : AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
            if (notify && listener != null) {
                hapticTap(this, tokens);
                listener.onChanged(checked);
            }
        }

        @Override
        public void toggle() {
            setCheckedInternal(!checked, true);
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.Switch");
            info.setCheckable(true);
            info.setChecked(checked);
            info.setClickable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float trackH = Math.min(h, dp(getContext(), 30));
            float top = (h - trackH) / 2f;
            float bottom = top + trackH;
            float p = Math.max(0f, Math.min(1f, progress));
            float stroke = dp(getContext(), 1.5f);
            float r = trackH / 2f;

            int offTrack = tokens.isLight ? 0xFFE2E8F0 : 0xFF282E3A;
            int trackColor = StudioThemeEngine.blend(offTrack, onTrackColor, p);
            trackRect.set(stroke / 2f, top + stroke / 2f, w - stroke / 2f, bottom - stroke / 2f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(trackColor);
            canvas.drawRoundRect(trackRect, r, r, paint);

            if (p < 0.98f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                int offBorder = tokens.isLight ? 0xFF94A3B8 : 0xFF4B5568;
                paint.setColor(StudioThemeEngine.withAlpha(offBorder, Math.round((1f - p) * 200)));
                canvas.drawRoundRect(trackRect, r, r, paint);
            }

            float thumbR = dp(getContext(), 8.0f + 3.0f * p);
            float pad = dp(getContext(), 4f);
            float minX = pad + dp(getContext(), 8.5f);
            float maxX = w - pad - dp(getContext(), 10.5f);
            float cx = minX + (maxX - minX) * progress;
            cx = Math.max(thumbR + dp(getContext(), 2.5f), Math.min(w - thumbR - dp(getContext(), 2.5f), cx));
            float cy = h / 2f;

            int offThumb = tokens.isLight ? 0xFF64748B : 0xFF9CA3AF;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(StudioThemeEngine.blend(offThumb, onThumbColor, p));
            canvas.drawCircle(cx, cy, thumbR, paint);

            if (p > 0.35f) {
                float alpha = Math.min(1f, (p - 0.35f) / 0.65f);
                checkPaint.setColor(StudioThemeEngine.withAlpha(onTrackColor, Math.round(alpha * 255)));
                checkPaint.setStrokeWidth(dp(getContext(), 2.0f));
                float s = thumbR * 0.42f;
                checkPath.reset();
                checkPath.moveTo(cx - s, cy + s * 0.05f);
                checkPath.lineTo(cx - s * 0.2f, cy + s * 0.78f);
                checkPath.lineTo(cx + s * 1.05f, cy - s * 0.68f);
                canvas.drawPath(checkPath, checkPaint);
            }
        }
    }

    // ---- Animated Circular Dashboard Progress Ring (Theme-Harmonized, Cached Shader) ----

    public static final class StudioProgressRing extends View {
        private final StudioThemeEngine.Tokens tokens;
        private final float targetRatio;
        private float currentRatio;
        private final String centerText;
        private final String subText;
        private final boolean onHero;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint numPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        private ValueAnimator anim;

        public StudioProgressRing(Context ctx, StudioThemeEngine.Tokens t, float ratio, String centerText, String subText, boolean onHero) {
            super(ctx);
            this.tokens = t;
            this.targetRatio = Math.max(0f, Math.min(1f, ratio));
            this.currentRatio = this.targetRatio;
            this.centerText = centerText;
            this.subText = subText;
            this.onHero = onHero;
            setContentDescription(centerText + " " + subText);
            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setStrokeCap(Paint.Cap.ROUND);
            arcPaint.setStyle(Paint.Style.STROKE);
            arcPaint.setStrokeCap(Paint.Cap.ROUND);
            numPaint.setTextAlign(Paint.Align.CENTER);
            numPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            subPaint.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            float side = Math.min(w, h);
            if (side <= 0) return;
            float stroke = dp(getContext(), 6.5f);
            float pad = stroke / 2f + dp(getContext(), 2);
            oval.set((w - side) / 2f + pad, (h - side) / 2f + pad, (w + side) / 2f - pad, (h + side) / 2f - pad);
            if (onHero && tokens.headerGradient) {
                int warmTip = StudioThemeEngine.blend(Color.WHITE, tokens.accentSecondary, 0.22f);
                arcPaint.setShader(new LinearGradient(oval.left, oval.top, oval.right, oval.bottom,
                    Color.WHITE, warmTip, Shader.TileMode.CLAMP));
            } else {
                arcPaint.setShader(new LinearGradient(oval.left, oval.top, oval.right, oval.bottom,
                    tokens.accent, tokens.accentSecondary, Shader.TileMode.CLAMP));
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            long dur = tokens.animDuration(460L);
            if (dur > 0L && targetRatio > 0f) {
                currentRatio = 0f;
                if (anim != null) anim.cancel();
                anim = ValueAnimator.ofFloat(0f, targetRatio);
                anim.setDuration(dur);
                anim.setInterpolator(new DecelerateInterpolator(2.0f));
                anim.addUpdateListener(a -> {
                    currentRatio = (Float) a.getAnimatedValue();
                    invalidate();
                });
                anim.start();
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            if (oval.width() <= 0 || w <= 0 || h <= 0) return;
            float stroke = dp(getContext(), 6.5f);
            int fg = onHero && tokens.headerGradient ? Color.WHITE : tokens.textPrimary;
            trackPaint.setStrokeWidth(stroke);
            trackPaint.setColor(onHero && tokens.headerGradient ? 0x35FFFFFF : StudioThemeEngine.withAlpha(tokens.accent, 0x26));
            canvas.drawArc(oval, 0f, 360f, false, trackPaint);

            arcPaint.setStrokeWidth(stroke);
            canvas.drawArc(oval, -90f, 360f * currentRatio, false, arcPaint);

            numPaint.setColor(fg);
            numPaint.setTextSize(dp(getContext(), 15.5f));
            canvas.drawText(centerText, w / 2f, h / 2f + dp(getContext(), 1.5f), numPaint);

            subPaint.setColor(onHero && tokens.headerGradient ? 0xD4FFFFFF : tokens.textSecondary);
            subPaint.setTextSize(dp(getContext(), 10f));
            canvas.drawText(subText, w / 2f, h / 2f + dp(getContext(), 13.5f), subPaint);
        }
    }

    // ---- Sliding Pill Segmented Control (Cached Shader, Hairline Dividers, Auto-Fit Text, Safe Detach) ----

    public static View segmentedControl(Context ctx, StudioThemeEngine.Tokens t, String[] labels, int selected, OnIndex onIndex) {
        return new SegmentedBar(ctx, t, labels, selected, onIndex);
    }

    private static final class SegmentedBar extends FrameLayout {
        private final StudioThemeEngine.Tokens t;
        private final TextView[] items;
        private int selectedIndex;
        private float indicatorPos;
        private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sepPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF pillRect = new RectF();
        private final Matrix shaderMatrix = new Matrix();
        private LinearGradient pillShader;
        private ValueAnimator slideAnim;
        private Runnable pendingCallback;

        SegmentedBar(Context ctx, StudioThemeEngine.Tokens t, String[] labels, int selected, OnIndex onIndex) {
            super(ctx);
            this.t = t;
            this.selectedIndex = Math.max(0, Math.min(selected, Math.max(0, labels.length - 1)));
            this.indicatorPos = this.selectedIndex;
            setWillNotDraw(false);
            int pad = dp(ctx, 5);
            setPadding(pad, pad, pad, pad);
            float outerR = dp(ctx, Math.min(18, t.cornerDp));
            setBackground(roundedRect(t.card, outerR, Math.max(1, dp(ctx, 1)), t.border));
            sepPaint.setColor(StudioThemeEngine.withAlpha(t.textMuted, 0x33));
            sepPaint.setStrokeWidth(Math.max(1, dp(ctx, 1)));

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            items = new TextView[labels.length];
            int maxSp = labels.length >= 4 ? 13 : 14;
            for (int i = 0; i < labels.length; i++) {
                final int idx = i;
                boolean chosen = idx == selectedIndex;
                TextView tv = text(ctx, labels[i], maxSp, chosen ? t.onPillGrad : t.textPrimary, chosen);
                tv.setGravity(Gravity.CENTER);
                tv.setMinHeight(dp(ctx, 42));
                tv.setPadding(dp(ctx, 5), dp(ctx, 9), dp(ctx, 5), dp(ctx, 9));
                tv.setMaxLines(1);
                tv.setEllipsize(TextUtils.TruncateAt.END);
                tv.setSelected(chosen);
                if (Build.VERSION.SDK_INT >= 26) {
                    tv.setAutoSizeTextTypeUniformWithConfiguration(10, maxSp, 1, TypedValue.COMPLEX_UNIT_SP);
                }
                tv.setOnClickListener(v -> {
                    hapticTap(v, t);
                    animateTo(idx, () -> onIndex.onIndex(idx));
                });
                items[i] = tv;
                row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            addView(row, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (items.length == 0 || w <= 0 || h <= 0) return;
            float segW = Math.max(1f, (w - getPaddingLeft() - getPaddingRight()) / (float) items.length);
            float innerH = Math.max(1f, h - getPaddingTop() - getPaddingBottom());
            pillShader = new LinearGradient(0f, 0f, segW, innerH, t.pillGradStart, t.pillGradEnd, Shader.TileMode.CLAMP);
            pillPaint.setShader(pillShader);
        }

        @Override
        protected void onDetachedFromWindow() {
            if (pendingCallback != null) {
                removeCallbacks(pendingCallback);
                pendingCallback = null;
            }
            if (slideAnim != null) {
                slideAnim.cancel();
                slideAnim = null;
            }
            super.onDetachedFromWindow();
        }

        private void animateTo(int target, Runnable after) {
            if (target == selectedIndex) return;
            if (pendingCallback != null) {
                removeCallbacks(pendingCallback);
                pendingCallback = null;
            }
            int prev = selectedIndex;
            selectedIndex = target;
            if (prev >= 0 && prev < items.length) {
                items[prev].setTextColor(t.textPrimary);
                items[prev].setTypeface(Typeface.DEFAULT);
                items[prev].setSelected(false);
            }
            if (target >= 0 && target < items.length) {
                items[target].setTextColor(t.onPillGrad);
                items[target].setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                items[target].setSelected(true);
            }
            long dur = t.animDuration(180L);
            if (slideAnim != null) {
                slideAnim.cancel();
                slideAnim = null;
            }
            if (dur == 0L) {
                indicatorPos = target;
                invalidate();
                after.run();
                return;
            }
            slideAnim = ValueAnimator.ofFloat(indicatorPos, target);
            slideAnim.setDuration(dur);
            slideAnim.setInterpolator(new DecelerateInterpolator(1.8f));
            slideAnim.addUpdateListener(a -> {
                indicatorPos = (Float) a.getAnimatedValue();
                invalidate();
            });
            slideAnim.start();
            pendingCallback = () -> {
                pendingCallback = null;
                if (isAttachedToWindow()) after.run();
            };
            postDelayed(pendingCallback, Math.min(dur, 140L));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (items.length == 0) return;
            float pad = getPaddingLeft();
            float innerW = getWidth() - pad * 2f;
            float innerH = getHeight() - getPaddingTop() - getPaddingBottom();
            if (innerW <= 0 || innerH <= 0) return;
            float segW = innerW / items.length;

            // Hairline separators between inactive segments
            float sepInset = dp(getContext(), 10);
            for (int i = 1; i < items.length; i++) {
                if (Math.abs(i - indicatorPos) < 0.85f || Math.abs((i - 1) - indicatorPos) < 0.85f) continue;
                float x = pad + i * segW;
                canvas.drawLine(x, getPaddingTop() + sepInset, x, getPaddingTop() + innerH - sepInset, sepPaint);
            }

            float left = pad + indicatorPos * segW;
            pillRect.set(left, getPaddingTop(), left + segW, getPaddingTop() + innerH);
            float innerR = dp(getContext(), Math.max(6, Math.min(14, t.cornerDp - 4)));
            if (pillShader != null) {
                shaderMatrix.setTranslate(left, getPaddingTop());
                pillShader.setLocalMatrix(shaderMatrix);
            }
            canvas.drawRoundRect(pillRect, innerR, innerR, pillPaint);
        }
    }

    // ---- Modern Tactile Slider Row with Value Badge Pill ----

    public static LinearLayout sliderRow(
        Context ctx, StudioThemeEngine.Tokens t,
        String label, int min, int max, int current, String suffix,
        OnSliderChange onChange, Runnable onCommit
    ) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(ctx, 16), dp(ctx, t.rowPadV()), dp(ctx, 16), dp(ctx, t.rowPadV()));

        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(text(ctx, label, 14.5f, t.textPrimary, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valuePill = badgePill(ctx, current + suffix, t.accentContainer, t.accent);
        top.addView(valuePill);
        box.addView(top);

        SeekBar sb = new SeekBar(ctx);
        sb.setContentDescription(label);
        sb.setMax(Math.max(1, max - min));
        sb.setProgress(Math.max(0, Math.min(max - min, current - min)));
        sb.setProgressTintList(ColorStateList.valueOf(t.accent));
        sb.setThumbTintList(ColorStateList.valueOf(t.accent));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(StudioThemeEngine.withAlpha(t.textMuted, 0x55)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            int lastHaptic = current;
            @Override public void onProgressChanged(SeekBar seekBar, int p, boolean fromUser) {
                int val = min + p;
                valuePill.setText(val + suffix);
                if (fromUser) {
                    if (Math.abs(val - lastHaptic) >= Math.max(1, (max - min) / 20)) {
                        hapticTap(seekBar, t);
                        lastHaptic = val;
                    }
                    if (onChange != null) onChange.onValue(val);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                if (onCommit != null) onCommit.run();
            }
        });
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = dp(ctx, 6);
        box.addView(sb, sLp);
        return box;
    }

    // ---- Expandable Disclosure Card ----

    public static LinearLayout expandableCard(
        Context ctx, StudioThemeEngine.Tokens t,
        String title, String subtitle, int iconId, int colorStart, int colorEnd,
        boolean initiallyExpanded, View content
    ) {
        LinearLayout container = card(ctx, t);
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(ctx, 14), dp(ctx, t.rowPadV()), dp(ctx, 14), dp(ctx, t.rowPadV()));
        header.setBackground(rowRipple(t));

        FrameLayout badge = iconBadge(ctx, t, StudioIcons.create(iconId, Color.WHITE), colorStart, colorEnd, 36);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(ctx, 36), dp(ctx, 36));
        bLp.setMarginEnd(dp(ctx, 12));
        header.addView(badge, bLp);

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(ctx, title, 14.5f, t.textPrimary, true));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = text(ctx, subtitle, 12f, t.textSecondary, false);
            sub.setPadding(0, dp(ctx, 2), 0, 0);
            texts.addView(sub);
        }
        header.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chev = new ImageView(ctx);
        chev.setImageDrawable(StudioIcons.create(StudioIcons.IC_CHEVRON_DOWN, t.textSecondary));
        chev.setRotation(initiallyExpanded ? 180f : 0f);
        header.addView(chev, new LinearLayout.LayoutParams(dp(ctx, 20), dp(ctx, 20)));
        container.addView(header);

        View div = divider(ctx, t, 14);
        div.setVisibility(initiallyExpanded ? View.VISIBLE : View.GONE);
        container.addView(div);

        content.setVisibility(initiallyExpanded ? View.VISIBLE : View.GONE);
        container.addView(content);

        final boolean[] expanded = {initiallyExpanded};
        header.setOnClickListener(v -> {
            hapticTap(v, t);
            expanded[0] = !expanded[0];
            long dur = t.animDuration(180L);
            if (dur == 0L) {
                chev.setRotation(expanded[0] ? 180f : 0f);
                div.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
                content.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
            } else {
                chev.animate().rotation(expanded[0] ? 180f : 0f).setDuration(dur).start();
                if (expanded[0]) {
                    div.setVisibility(View.VISIBLE);
                    content.setAlpha(0f);
                    content.setVisibility(View.VISIBLE);
                    content.animate().alpha(1f).setDuration(dur).start();
                } else {
                    content.animate().alpha(0f).setDuration(dur / 2).withEndAction(() -> {
                        content.setVisibility(View.GONE);
                        div.setVisibility(View.GONE);
                        content.setAlpha(1f);
                    }).start();
                }
            }
        });
        return container;
    }

    // ---- Animated Rounded Bottom Sheet Dialog (Bounded Size, Sticky Footer, FLAG_SECURE, Zero WindowLeaked) ----

    public static Dialog createBottomSheet(Activity act, StudioThemeEngine.Tokens t, String title, String subtitle, View body) {
        return createBottomSheet(act, t, title, subtitle, body, null);
    }

    public static Dialog createBottomSheet(
        Activity act, StudioThemeEngine.Tokens t,
        String title, String subtitle, View body, View stickyFooter
    ) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return null;
        Dialog dialog = new Dialog(act);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout sheet = new LinearLayout(act);
        sheet.setOrientation(LinearLayout.VERTICAL);
        float topR = dp(act, Math.min(28, t.cornerDp + 6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(t.card);
        bg.setCornerRadii(new float[] {topR, topR, topR, topR, 0, 0, 0, 0});
        bg.setStroke(Math.max(1, dp(act, 1)), t.border);
        sheet.setBackground(bg);
        int hPad = dp(act, 16);
        int baseBottom = dp(act, 14);
        sheet.setPadding(hPad, dp(act, 10), hPad, baseBottom);

        // Drag handle pill
        View handle = new View(act);
        handle.setBackground(roundedRect(StudioThemeEngine.withAlpha(t.textMuted, 0x66), dp(act, 3), 0, 0));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(act, 42), dp(act, 4));
        hLp.gravity = Gravity.CENTER_HORIZONTAL;
        hLp.bottomMargin = dp(act, 8);
        sheet.addView(handle, hLp);

        // Header row with title + crisp dismiss button
        LinearLayout headerRow = new LinearLayout(act);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout hdrTexts = new LinearLayout(act);
        hdrTexts.setOrientation(LinearLayout.VERTICAL);
        if (title != null && !title.isEmpty()) {
            hdrTexts.addView(text(act, title, 17.5f, t.textPrimary, true));
        }
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView tvSub = text(act, subtitle, 12f, t.textSecondary, false);
            tvSub.setPadding(0, dp(act, 2), 0, 0);
            hdrTexts.addView(tvSub);
        }
        headerRow.addView(hdrTexts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeWrap = new FrameLayout(act);
        closeWrap.setBackground(ripple(t, roundedRect(t.cardElevated, dp(act, 20), 0, 0), dp(act, 20)));
        closeWrap.setContentDescription(ChessI18n.t("Đóng", "Close"));
        ImageView closeIv = new ImageView(act);
        closeIv.setImageDrawable(StudioIcons.create(StudioIcons.IC_CLEAR, t.textSecondary));
        closeWrap.addView(closeIv, new FrameLayout.LayoutParams(dp(act, 18), dp(act, 18), Gravity.CENTER));
        closeWrap.setOnClickListener(v -> {
            hapticTap(v, t);
            dialog.dismiss();
        });
        headerRow.addView(closeWrap, new LinearLayout.LayoutParams(dp(act, 40), dp(act, 40)));
        LinearLayout.LayoutParams hdrLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hdrLp.bottomMargin = dp(act, 8);
        sheet.addView(headerRow, hdrLp);

        // Height-bounded ScrollView so sticky footer is NEVER pushed off screen
        int screenH = act.getResources().getDisplayMetrics().heightPixels;
        int maxScrollH = Math.round(screenH * (stickyFooter != null ? 0.56f : 0.72f));
        MaxHeightScrollView scroller = new MaxHeightScrollView(act, maxScrollH);
        scroller.setClipToPadding(false);
        scroller.addView(body, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sheet.addView(scroller, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (stickyFooter != null) {
            View fDiv = divider(act, t, 0);
            LinearLayout.LayoutParams fdLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(act, 1) / 2));
            fdLp.topMargin = dp(act, 8);
            fdLp.bottomMargin = dp(act, 10);
            sheet.addView(fDiv, fdLp);
            sheet.addView(stickyFooter, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Respect bottom navigation bar & IME keyboard insets cleanly and shrink scroller when IME opens
        sheet.setOnApplyWindowInsetsListener((view, insets) -> {
            int bottom = 0;
            if (Build.VERSION.SDK_INT >= 30) {
                bottom = Math.max(
                    insets.getInsets(WindowInsets.Type.systemBars()).bottom,
                    insets.getInsets(WindowInsets.Type.ime()).bottom
                );
            } else {
                bottom = insets.getSystemWindowInsetBottom();
            }
            int availH = Math.max(dp(act, 140), screenH - bottom);
            int dynMaxH = Math.max(dp(act, 110), Math.round(availH * (stickyFooter != null ? 0.52f : 0.68f)));
            scroller.setMaxHeight(dynMaxH);
            view.setPadding(hPad, dp(act, 10), hPad, baseBottom + bottom);
            return insets;
        });

        dialog.setContentView(sheet);
        Window w = dialog.getWindow();
        if (w != null) {
            int screenW = act.getResources().getDisplayMetrics().widthPixels;
            int maxW = Math.min(screenW, dp(act, 560));
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            w.setLayout(maxW, WindowManager.LayoutParams.WRAP_CONTENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.dimAmount = t.isLight ? 0.42f : 0.65f;
            w.setAttributes(lp);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            applyLightBarIcons(w, t.isLight);
        }

        // Inherit FLAG_SECURE privacy shield whenever Recents Shield or App Lock is active
        if (BiometricAppLock.recentsShieldEnabled() || BiometricAppLock.isLocked()) {
            BiometricAppLock.secureSensitiveDialog(dialog);
        }

        // Owner Activity destroy watcher prevents WindowLeaked across rotation
        Application app = act.getApplication();
        final Application.ActivityLifecycleCallbacks[] watcher = new Application.ActivityLifecycleCallbacks[1];
        if (app != null) {
            watcher[0] = new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityResumed(Activity a) {}
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {
                    if (a == act) {
                        if (dialog.isShowing()) {
                            try { dialog.dismiss(); } catch (Throwable ignored) {}
                        }
                        if (watcher[0] != null) {
                            try { app.unregisterActivityLifecycleCallbacks(watcher[0]); } catch (Throwable ignored) {}
                            watcher[0] = null;
                        }
                    }
                }
            };
            app.registerActivityLifecycleCallbacks(watcher[0]);
        }

        dialog.setOnDismissListener(d -> {
            sheet.animate().cancel();
            if (app != null && watcher[0] != null) {
                try { app.unregisterActivityLifecycleCallbacks(watcher[0]); } catch (Throwable ignored) {}
                watcher[0] = null;
            }
        });

        dialog.setOnShowListener(d -> {
            long dur = t.animDuration(220L);
            if (dur > 0L) {
                sheet.setTranslationY(dp(act, 100));
                sheet.setAlpha(0f);
                sheet.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(dur)
                    .setInterpolator(new DecelerateInterpolator(2.0f))
                    .start();
            }
        });
        return dialog;
    }

    private static final class MaxHeightScrollView extends ScrollView {
        private int maxHeightPx;

        MaxHeightScrollView(Context ctx, int maxHeightPx) {
            super(ctx);
            this.maxHeightPx = maxHeightPx;
        }

        void setMaxHeight(int px) {
            if (px > 0 && px != this.maxHeightPx) {
                this.maxHeightPx = px;
                requestLayout();
            }
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int mode = MeasureSpec.getMode(heightMeasureSpec);
            int size = MeasureSpec.getSize(heightMeasureSpec);
            int cap = (mode == MeasureSpec.UNSPECIFIED) ? maxHeightPx : Math.min(size, maxHeightPx);
            int bounded = MeasureSpec.makeMeasureSpec(Math.max(0, cap), MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, bounded);
        }
    }

    // ---- WCAG AA Primary & Secondary Buttons ----

    public static TextView primaryButton(Context ctx, StudioThemeEngine.Tokens t, String label, View.OnClickListener click) {
        TextView btn = text(ctx, label, 14.5f, t.onPillGrad, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(ctx, 18), dp(ctx, 13), dp(ctx, 18), dp(ctx, 13));
        float r = dp(ctx, Math.min(18, t.cornerDp));
        btn.setBackground(ripple(t, gradientRect(t.pillGradStart, t.pillGradEnd, r, 0, 0), r));
        attachPressSpring(btn, t);
        btn.setOnClickListener(v -> {
            hapticTap(v, t);
            click.onClick(v);
        });
        return btn;
    }

    /** Primary gradient CTA button with crisp leading StudioIcons vector (zero blurry emojis!). */
    public static LinearLayout primaryButton(Context ctx, StudioThemeEngine.Tokens t, int iconId, String label, View.OnClickListener click) {
        LinearLayout btn = new LinearLayout(ctx);
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(ctx, 18), dp(ctx, 13), dp(ctx, 18), dp(ctx, 13));
        float r = dp(ctx, Math.min(18, t.cornerDp));
        btn.setBackground(ripple(t, gradientRect(t.pillGradStart, t.pillGradEnd, r, 0, 0), r));

        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(StudioIcons.create(iconId, t.onPillGrad));
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(ctx, 18), dp(ctx, 18));
        iLp.setMarginEnd(dp(ctx, 8));
        btn.addView(iv, iLp);
        btn.addView(text(ctx, label, 14.5f, t.onPillGrad, true));

        attachPressSpring(btn, t);
        btn.setOnClickListener(v -> {
            hapticTap(v, t);
            click.onClick(v);
        });
        return btn;
    }

    public static TextView secondaryButton(Context ctx, StudioThemeEngine.Tokens t, String label, View.OnClickListener click) {
        TextView btn = text(ctx, label, 14f, t.accent, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(ctx, 16), dp(ctx, 12), dp(ctx, 16), dp(ctx, 12));
        float r = dp(ctx, Math.min(18, t.cornerDp));
        btn.setBackground(ripple(t, roundedRect(t.accentContainer, r, Math.max(1, dp(ctx, 1)), t.accentBorder), r));
        attachPressSpring(btn, t);
        btn.setOnClickListener(v -> {
            hapticTap(v, t);
            click.onClick(v);
        });
        return btn;
    }

    public static int dp(Context ctx, float value) {
        float density = ctx == null ? 2.5f : ctx.getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
}
