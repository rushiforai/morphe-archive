package dev.zioyre.ramblercustomendpoint.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;
import android.widget.Checkable;
import android.widget.TextView;

/**
 * Material 3 / Material You color palette and lightweight custom widgets matching Gboard's native
 * Settings UI in both dark and light mode, using only pure Android SDK APIs (minSdk 26, dynamic
 * wallpaper colors on API 31+).
 */
public final class SettingsStyle {
    private SettingsStyle() {
    }

    public static final class Palette {
        public final boolean dark;
        public final int background;
        public final int toolbarCollapsed;
        public final int navBar;
        public final int onSurface;
        public final int onSurfaceVariant;
        public final int categoryAccent;
        public final int primary;
        public final int onPrimary;
        public final int switchOffTrack;
        public final int switchOffOutline;
        public final int dialogBg;
        public final int inputBg;
        public final int ripple;
        public final int error;

        private Palette(
                boolean dark,
                int background,
                int toolbarCollapsed,
                int navBar,
                int onSurface,
                int onSurfaceVariant,
                int categoryAccent,
                int primary,
                int onPrimary,
                int switchOffTrack,
                int switchOffOutline,
                int dialogBg,
                int inputBg,
                int ripple,
                int error) {
            this.dark = dark;
            this.background = background;
            this.toolbarCollapsed = toolbarCollapsed;
            this.navBar = navBar;
            this.onSurface = onSurface;
            this.onSurfaceVariant = onSurfaceVariant;
            this.categoryAccent = categoryAccent;
            this.primary = primary;
            this.onPrimary = onPrimary;
            this.switchOffTrack = switchOffTrack;
            this.switchOffOutline = switchOffOutline;
            this.dialogBg = dialogBg;
            this.inputBg = inputBg;
            this.ripple = ripple;
            this.error = error;
        }

        public static Palette resolve(Context ctx) {
            int nightMask = ctx.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            boolean dark = nightMask == Configuration.UI_MODE_NIGHT_YES;

            // Default M3 teal tones matching stock Android 13 / Gboard Settings baseline.
            int accent1_100 = 0xFF9EF0FC;
            int accent1_200 = 0xFF81D3DF;
            int accent1_600 = 0xFF006973;
            int accent1_800 = 0xFF00363C;
            int neutral1_10 = 0xFFFAFDFD;
            int neutral1_50 = 0xFFEFF1F1;
            int neutral1_100 = 0xFFE1E3E3;
            int neutral1_900 = 0xFF191C1D;
            int neutral2_100 = 0xFFDBE4E6;
            int neutral2_200 = 0xFFBFC8CA;
            int neutral2_400 = 0xFF899294;
            int neutral2_500 = 0xFF6E7879;
            int neutral2_700 = 0xFF3F484A;
            int neutral2_800 = 0xFF293234;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                accent1_100 = sysColor(ctx, android.R.color.system_accent1_100, accent1_100);
                accent1_200 = sysColor(ctx, android.R.color.system_accent1_200, accent1_200);
                accent1_600 = sysColor(ctx, android.R.color.system_accent1_600, accent1_600);
                accent1_800 = sysColor(ctx, android.R.color.system_accent1_800, accent1_800);
                neutral1_10 = sysColor(ctx, android.R.color.system_neutral1_10, neutral1_10);
                neutral1_50 = sysColor(ctx, android.R.color.system_neutral1_50, neutral1_50);
                neutral1_100 = sysColor(ctx, android.R.color.system_neutral1_100, neutral1_100);
                neutral1_900 = sysColor(ctx, android.R.color.system_neutral1_900, neutral1_900);
                neutral2_100 = sysColor(ctx, android.R.color.system_neutral2_100, neutral2_100);
                neutral2_200 = sysColor(ctx, android.R.color.system_neutral2_200, neutral2_200);
                neutral2_400 = sysColor(ctx, android.R.color.system_neutral2_400, neutral2_400);
                neutral2_500 = sysColor(ctx, android.R.color.system_neutral2_500, neutral2_500);
                neutral2_700 = sysColor(ctx, android.R.color.system_neutral2_700, neutral2_700);
                neutral2_800 = sysColor(ctx, android.R.color.system_neutral2_800, neutral2_800);
            }

            if (dark) {
                int bg = blend(neutral1_900, accent1_600, 0.065f);
                int collapsed = blend(bg, neutral2_200, 0.13f);
                int nav = blend(bg, 0xFF000000, 0.24f);
                int dialogBg = blend(neutral1_900, neutral1_100, 0.11f);
                int inputBg = blend(dialogBg, neutral1_100, 0.06f);
                int switchOffTrack = blend(neutral2_800, neutral2_700, 0.22f);
                return new Palette(
                        true,
                        bg,
                        collapsed,
                        nav,
                        neutral1_50,
                        neutral2_200,
                        accent1_100,
                        accent1_200,
                        accent1_800,
                        switchOffTrack,
                        neutral2_400,
                        dialogBg,
                        inputBg,
                        withAlpha(neutral1_100, 0x20),
                        0xFFF2B8B5);
            } else {
                int bg = blend(neutral1_10, accent1_600, 0.075f);
                int collapsed = blend(bg, accent1_600, 0.055f);
                int nav = 0xFFFDFDFE;
                int dialogBg = blend(0xFFFFFFFF, bg, 0.25f);
                int inputBg = blend(dialogBg, neutral2_100, 0.45f);
                return new Palette(
                        false,
                        bg,
                        collapsed,
                        nav,
                        neutral1_900,
                        neutral2_700,
                        accent1_600,
                        accent1_600,
                        0xFFFFFFFF,
                        neutral2_100,
                        neutral2_500,
                        dialogBg,
                        inputBg,
                        withAlpha(neutral1_900, 0x16),
                        0xFFB3261E);
            }
        }

        private static int sysColor(Context ctx, int resId, int fallback) {
            try {
                return ctx.getColor(resId);
            } catch (Throwable ignored) {
                return fallback;
            }
        }
    }

    public static int blend(int from, int to, float ratio) {
        float t = Math.max(0f, Math.min(1f, ratio));
        float inv = 1f - t;
        int a = Math.round(Color.alpha(from) * inv + Color.alpha(to) * t);
        int r = Math.round(Color.red(from) * inv + Color.red(to) * t);
        int g = Math.round(Color.green(from) * inv + Color.green(to) * t);
        int b = Math.round(Color.blue(from) * inv + Color.blue(to) * t);
        return Color.argb(a, r, g, b);
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    public static int dp(Context ctx, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    public static float dpf(Context ctx, float dp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics());
    }

    public static Typeface regularFont() {
        return Typeface.create("sans-serif", Typeface.NORMAL);
    }

    public static Typeface mediumFont() {
        return Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    public static Drawable rectRipple(int rippleColor) {
        return new RippleDrawable(
                ColorStateList.valueOf(rippleColor),
                null,
                new ColorDrawable(Color.WHITE));
    }

    public static Drawable roundedRipple(Context ctx, int rippleColor, float radiusDp) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dpf(ctx, radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
    }

    public static GradientDrawable roundedRect(Context ctx, int fillColor, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(dpf(ctx, radiusDp));
        return d;
    }

    public static GradientDrawable outlinedBox(
            Context ctx, int fillColor, int strokeColor, float strokeDp, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(dpf(ctx, radiusDp));
        d.setStroke(Math.max(1, dp(ctx, strokeDp)), strokeColor);
        return d;
    }

    public static TextView dialogButton(Context ctx, String label, Palette p, View.OnClickListener onClick) {
        TextView btn = new TextView(ctx);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(mediumFont());
        btn.setTextColor(p.primary);
        btn.setGravity(Gravity.CENTER);
        btn.setMinWidth(dp(ctx, 64));
        btn.setMinHeight(dp(ctx, 40));
        int h = dp(ctx, 14);
        int v = dp(ctx, 10);
        btn.setPadding(h, v, h, v);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setBackground(roundedRipple(ctx, p.ripple, 20));
        btn.setOnClickListener(onClick);
        return btn;
    }

    /** Crisp 24dp Material arrow_back inside a 56dp x 56dp touch target. */
    public static final class BackArrowView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        public BackArrowView(Context ctx, Palette p) {
            super(ctx);
            paint.setColor(p.onSurfaceVariant);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dpf(ctx, 2.0f));
            paint.setStrokeCap(Paint.Cap.SQUARE);
            paint.setStrokeJoin(Paint.Join.MITER);
            setContentDescription("Navigate up");
            setClickable(true);
            setFocusable(true);
            setBackground(roundedRipple(ctx, p.ripple, 28));
            setLayoutParams(new ViewGroup.LayoutParams(dp(ctx, 56), dp(ctx, 56)));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float r = dpf(getContext(), 7.5f);
            float head = dpf(getContext(), 6.8f);
            // Horizontal shaft
            canvas.drawLine(cx - r + dpf(getContext(), 1.2f), cy, cx + r, cy, paint);
            // Chevron arrowhead
            path.reset();
            path.moveTo(cx - r + head, cy - head);
            path.lineTo(cx - r, cy);
            path.lineTo(cx - r + head, cy + head);
            canvas.drawPath(path, paint);
        }
    }

    /**
     * Exact Material 3 Switch (52dp x 32dp pill track, 2dp unchecked outline, 16dp unchecked thumb
     * expanding to 24dp checked thumb) matching Gboard's native settings switches.
     */
    public static final class M3SwitchView extends View implements Checkable {
        private final Palette palette;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private boolean checked;
        private float progress;
        private ValueAnimator animator;

        public M3SwitchView(Context ctx, Palette palette) {
            super(ctx);
            this.palette = palette;
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(dpf(ctx, 2f));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(dp(getContext(), 52), dp(getContext(), 32));
        }

        @Override
        public boolean isChecked() {
            return checked;
        }

        @Override
        public void setChecked(boolean checked) {
            if (this.checked == checked) {
                return;
            }
            this.checked = checked;
            animateTo(checked ? 1f : 0f);
        }

        public void setCheckedImmediate(boolean checked) {
            this.checked = checked;
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
            this.progress = checked ? 1f : 0f;
            invalidate();
        }

        @Override
        public void toggle() {
            setChecked(!checked);
        }

        private void animateTo(float target) {
            if (animator != null) {
                animator.cancel();
            }
            if (!isAttachedToWindow()) {
                progress = target;
                invalidate();
                return;
            }
            animator = ValueAnimator.ofFloat(progress, target);
            animator.setDuration(160);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(a -> {
                progress = (Float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float radius = h * 0.5f;
            float strokeHalf = strokePaint.getStrokeWidth() * 0.5f;

            // Track fill
            trackRect.set(0f, 0f, w, h);
            fillPaint.setColor(blend(palette.switchOffTrack, palette.primary, progress));
            canvas.drawRoundRect(trackRect, radius, radius, fillPaint);

            // Track outline (fades out when checked)
            if (progress < 0.99f) {
                trackRect.set(strokeHalf, strokeHalf, w - strokeHalf, h - strokeHalf);
                strokePaint.setColor(withAlpha(
                        palette.switchOffOutline, Math.round(255f * (1f - progress))));
                canvas.drawRoundRect(trackRect, radius - strokeHalf, radius - strokeHalf, strokePaint);
            }

            // Thumb (16dp -> 24dp diameter; center moves from 16dp to w - 16dp)
            float thumbR = dpf(getContext(), 8f + 4f * progress);
            float startX = dpf(getContext(), 16f);
            float endX = w - dpf(getContext(), 16f);
            float cx = startX + (endX - startX) * progress;
            float cy = h * 0.5f;
            fillPaint.setColor(blend(palette.switchOffOutline, palette.onPrimary, progress));
            canvas.drawCircle(cx, cy, thumbR, fillPaint);
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.Switch");
            info.setCheckable(true);
            info.setChecked(checked);
        }
    }

    /** Crisp 20dp Material 3 radio button indicator for single-choice dialogs. */
    public static final class M3RadioView extends View {
        private final Palette palette;
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean selected;

        public M3RadioView(Context ctx, Palette palette, boolean selected) {
            super(ctx);
            this.palette = palette;
            this.selected = selected;
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(dpf(ctx, 2f));
            dotPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int s = dp(getContext(), 22);
            setMeasuredDimension(s, s);
        }

        public void setSelectedState(boolean selected) {
            this.selected = selected;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float outerR = dpf(getContext(), 9f);
            ringPaint.setColor(selected ? palette.primary : palette.onSurfaceVariant);
            canvas.drawCircle(cx, cy, outerR, ringPaint);
            if (selected) {
                dotPaint.setColor(palette.primary);
                canvas.drawCircle(cx, cy, dpf(getContext(), 4.8f), dotPaint);
            }
        }
    }
}
