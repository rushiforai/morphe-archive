package dev.arch.gboardairewrite;

import android.animation.ValueAnimator;
import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.Checkable;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Material You (Monet on Android 12+) &amp; M3 Expressive UI primitives for One-Tap AI Rewrite:
 * dynamic color palette, grouped rounded cards, animated pill switches, procedural icons, and
 * edge-to-edge top bar scaffold.
 */
final class AiRewriteTheme {
    enum CardPosition {
        SINGLE,
        TOP,
        MIDDLE,
        BOTTOM
    }

    enum IconType {
        SPARKLES,
        BACK,
        CHEVRON,
        SEND,
        STYLE,
        PROMPT,
        SETTINGS,
        CHECK
    }

    static final class Palette {
        final int background;
        final int primary;
        final int secondary;
        final int surfaceAlt;
        final int surface;
        final int stroke;
        final int accentContainer;
        final int accent;
        final int pressed;
        final int onAccentContainer;
        final boolean isDark;

        Palette(
                int background,
                int primary,
                int secondary,
                int surfaceAlt,
                int surface,
                int stroke,
                int accentContainer,
                int accent,
                int pressed,
                int onAccentContainer,
                boolean isDark) {
            this.background = background;
            this.primary = primary;
            this.secondary = secondary;
            this.surfaceAlt = surfaceAlt;
            this.surface = surface;
            this.stroke = stroke;
            this.accentContainer = accentContainer;
            this.accent = accent;
            this.pressed = pressed;
            this.onAccentContainer = onAccentContainer;
            this.isDark = isDark;
        }
    }

    static final class TopBarScaffold {
        final LinearLayout root;
        final LinearLayout topBar;
        final ScrollView scrollView;
        final LinearLayout contentContainer;

        TopBarScaffold(
                LinearLayout root,
                LinearLayout topBar,
                ScrollView scrollView,
                LinearLayout contentContainer) {
            this.root = root;
            this.topBar = topBar;
            this.scrollView = scrollView;
            this.contentContainer = contentContainer;
        }
    }

    private AiRewriteTheme() {
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static float dpf(Context context, float value) {
        return value * context.getResources().getDisplayMetrics().density;
    }

    static boolean isDarkMode(Context context) {
        if (context == null) {
            return false;
        }
        int mask = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    static Palette palette(Context context) {
        boolean dark = isDarkMode(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context != null) {
            Palette monet = tryMonetPalette(context, dark);
            if (monet != null) {
                return monet;
            }
        }
        return dark
                ? new Palette(
                        Color.parseColor("#FF0E1117"), Color.parseColor("#FFF3F5F8"),
                        Color.parseColor("#FFAAB3C0"), Color.parseColor("#FF181F2A"),
                        Color.parseColor("#FF161B22"), Color.parseColor("#24FFFFFF"),
                        Color.parseColor("#FF1E2D4A"), Color.parseColor("#FF8AB4F8"),
                        Color.parseColor("#248AB4F8"), Color.parseColor("#FFD2E3FC"), true)
                : new Palette(
                        Color.parseColor("#FFF4F6FA"), Color.parseColor("#FF101828"),
                        Color.parseColor("#FF586578"), Color.parseColor("#FFE8EEF7"),
                        Color.WHITE, Color.parseColor("#180F172A"),
                        Color.parseColor("#FFDCE8FD"), Color.parseColor("#FF1A73E8"),
                        Color.parseColor("#181A73E8"), Color.parseColor("#FF0B57D0"), false);
    }

    private static Palette tryMonetPalette(Context context, boolean dark) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || context == null) {
            return null;
        }
        try {
            if (dark) {
                int n1000 = context.getColor(android.R.color.system_neutral1_1000);
                int n900 = context.getColor(android.R.color.system_neutral1_900);
                int n800 = context.getColor(android.R.color.system_neutral1_800);
                int n100 = context.getColor(android.R.color.system_neutral1_100);
                int n2_300 = context.getColor(android.R.color.system_neutral2_300);
                int n2_500 = context.getColor(android.R.color.system_neutral2_500);
                int a100 = context.getColor(android.R.color.system_accent1_100);
                int a200 = context.getColor(android.R.color.system_accent1_200);
                int a700 = context.getColor(android.R.color.system_accent1_700);
                int a800 = context.getColor(android.R.color.system_accent1_800);
                if (Color.alpha(a200) == 0 || Color.alpha(n900) == 0) {
                    return null;
                }
                return new Palette(
                        blendColors(n900, n1000, 0.48f),
                        n100,
                        n2_300,
                        blendColors(n900, n800, 0.56f),
                        blendColors(n900, n800, 0.14f),
                        withAlpha(n2_500, 56),
                        blendColors(a800, a700, 0.30f),
                        a200,
                        withAlpha(a200, 44),
                        a100,
                        true);
            } else {
                int n0 = context.getColor(android.R.color.system_neutral1_0);
                int n10 = context.getColor(android.R.color.system_neutral1_10);
                int n50 = context.getColor(android.R.color.system_neutral1_50);
                int n100 = context.getColor(android.R.color.system_neutral1_100);
                int n900 = context.getColor(android.R.color.system_neutral1_900);
                int n2_400 = context.getColor(android.R.color.system_neutral2_400);
                int n2_600 = context.getColor(android.R.color.system_neutral2_600);
                int a100 = context.getColor(android.R.color.system_accent1_100);
                int a600 = context.getColor(android.R.color.system_accent1_600);
                int a900 = context.getColor(android.R.color.system_accent1_900);
                if (Color.alpha(a600) == 0 || Color.alpha(n50) == 0) {
                    return null;
                }
                return new Palette(
                        blendColors(n50, n10, 0.42f),
                        n900,
                        n2_600,
                        blendColors(n50, n100, 0.35f),
                        n0,
                        withAlpha(n2_400, 52),
                        a100,
                        a600,
                        withAlpha(a600, 30),
                        a900,
                        false);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    static int blendColors(int from, int to, float ratio) {
        float t = Math.max(0f, Math.min(1f, ratio));
        float inv = 1f - t;
        int a = Math.round(Color.alpha(from) * inv + Color.alpha(to) * t);
        int r = Math.round(Color.red(from) * inv + Color.red(to) * t);
        int g = Math.round(Color.green(from) * inv + Color.green(to) * t);
        int b = Math.round(Color.blue(from) * inv + Color.blue(to) * t);
        return Color.argb(a, r, g, b);
    }

    static int withAlpha(int color, int alpha) {
        return Color.argb(
                Math.max(0, Math.min(255, alpha)),
                Color.red(color),
                Color.green(color),
                Color.blue(color));
    }

    static int contrastOnAccent(int accentColor, boolean dark) {
        double lum = (0.299 * Color.red(accentColor)
                + 0.587 * Color.green(accentColor)
                + 0.114 * Color.blue(accentColor)) / 255.0;
        if (lum > 0.55) {
            return Color.parseColor("#FF0B1220");
        }
        return dark ? Color.parseColor("#FF0B1220") : Color.WHITE;
    }

    @SuppressWarnings("deprecation")
    static TopBarScaffold createEdgeToEdgeScaffold(
            Activity activity,
            String title,
            String subtitle,
            Runnable onNavigateUp) {
        try {
            activity.requestWindowFeature(Window.FEATURE_NO_TITLE);
        } catch (Throwable ignored) {
            // Window feature may already be initialized.
        }
        ActionBar actionBar = activity.getActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }

        Palette pal = palette(activity);
        Window window = activity.getWindow();
        if (window != null) {
            try {
                window.setSoftInputMode(
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                window.setStatusBarColor(Color.TRANSPARENT);
                window.setNavigationBarColor(Color.TRANSPARENT);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    window.setDecorFitsSystemWindows(false);
                    WindowInsetsController controller = window.getInsetsController();
                    if (controller != null) {
                        int lightFlags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                        controller.setSystemBarsAppearance(pal.isDark ? 0 : lightFlags, lightFlags);
                    }
                } else {
                    View decor = window.getDecorView();
                    if (decor != null) {
                        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                        if (!pal.isDark) {
                            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                                    | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                        }
                        decor.setSystemUiVisibility(flags);
                    }
                }
            } catch (Throwable ignored) {
                // Safe in restricted hosts.
            }
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(pal.background);

        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.VERTICAL);
        topBar.setBackgroundColor(pal.background);

        LinearLayout barInner = new LinearLayout(activity);
        barInner.setOrientation(LinearLayout.HORIZONTAL);
        barInner.setGravity(Gravity.CENTER_VERTICAL);
        barInner.setPadding(dp(activity, 8), dp(activity, 6), dp(activity, 16), dp(activity, 6));
        barInner.setMinimumHeight(dp(activity, 56));

        FrameLayout backBtn = new FrameLayout(activity);
        backBtn.setClickable(true);
        backBtn.setFocusable(true);
        backBtn.setContentDescription("Navigate up");
        backBtn.setBackground(ovalRipple(activity, Color.TRANSPARENT, pal.pressed));
        backBtn.setOnClickListener(v -> {
            if (onNavigateUp != null) {
                onNavigateUp.run();
            } else {
                activity.finish();
            }
        });
        VectorIconView backIcon = new VectorIconView(activity, IconType.BACK, pal.primary);
        backBtn.addView(backIcon, new FrameLayout.LayoutParams(
                dp(activity, 22), dp(activity, 22), Gravity.CENTER));
        barInner.addView(backBtn, new LinearLayout.LayoutParams(
                dp(activity, 44), dp(activity, 44)));

        LinearLayout titleStack = new LinearLayout(activity);
        titleStack.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(activity);
        titleView.setText(title == null ? "" : title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleView.setTextColor(pal.primary);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleStack.addView(titleView);

        if (subtitle != null && !subtitle.trim().isEmpty()) {
            TextView subView = new TextView(activity);
            subView.setText(subtitle.trim());
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            subView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            subView.setTextColor(pal.accent);
            subView.setSingleLine(true);
            subView.setEllipsize(TextUtils.TruncateAt.END);
            titleStack.addView(subView);
        }

        LinearLayout.LayoutParams stackLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        stackLp.leftMargin = dp(activity, 8);
        barInner.addView(titleStack, stackLp);
        topBar.addView(barInner);

        View divider = new View(activity);
        divider.setBackgroundColor(pal.stroke);
        topBar.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1));
        root.addView(topBar);

        ScrollView scrollView = new ScrollView(activity);
        scrollView.setClipToPadding(false);
        scrollView.setFillViewport(true);

        LinearLayout contentContainer = new LinearLayout(activity);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(
                dp(activity, 16), dp(activity, 12), dp(activity, 16), dp(activity, 28));
        scrollView.addView(contentContainer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        final int baseBottomPad = dp(activity, 28);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset;
            int leftInset;
            int rightInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets sys = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
                topInset = sys.top;
                leftInset = sys.left;
                rightInset = sys.right;
                bottomInset = Math.max(sys.bottom, ime.bottom);
            } else {
                topInset = insets.getSystemWindowInsetTop();
                leftInset = insets.getSystemWindowInsetLeft();
                rightInset = insets.getSystemWindowInsetRight();
                bottomInset = insets.getSystemWindowInsetBottom();
            }
            topBar.setPadding(leftInset, topInset, rightInset, 0);
            contentContainer.setPadding(
                    dp(activity, 16) + leftInset,
                    dp(activity, 12),
                    dp(activity, 16) + rightInset,
                    baseBottomPad + bottomInset);
            return insets;
        });

        return new TopBarScaffold(root, topBar, scrollView, contentContainer);
    }

    static Drawable groupedCardBackground(
            Context context, Palette pal, CardPosition pos, boolean selected) {
        float big = dpf(context, 20f);
        float small = dpf(context, 6f);
        float[] radii;
        if (pos == CardPosition.SINGLE) {
            radii = new float[]{big, big, big, big, big, big, big, big};
        } else if (pos == CardPosition.TOP) {
            radii = new float[]{big, big, big, big, small, small, small, small};
        } else if (pos == CardPosition.BOTTOM) {
            radii = new float[]{small, small, small, small, big, big, big, big};
        } else {
            radii = new float[]{small, small, small, small, small, small, small, small};
        }

        GradientDrawable content = new GradientDrawable();
        content.setColor(selected ? pal.accentContainer : pal.surface);
        content.setCornerRadii(radii);
        content.setStroke(dp(context, selected ? 2 : 1), selected ? pal.accent : pal.stroke);

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadii(radii);
        return new RippleDrawable(ColorStateList.valueOf(pal.pressed), content, mask);
    }

    static Drawable pillBackground(
            Context context, int fillColor, int strokeColor, int rippleColor, int cornerDp) {
        float r = dpf(context, cornerDp);
        GradientDrawable content = new GradientDrawable();
        content.setColor(fillColor);
        content.setCornerRadius(r);
        if (Color.alpha(strokeColor) > 0) {
            content.setStroke(dp(context, 1), strokeColor);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(r);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    static Drawable ovalRipple(Context context, int fillColor, int rippleColor) {
        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.OVAL);
        content.setColor(fillColor);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    static TextView sectionHeader(Context context, Palette pal, String title) {
        TextView tv = new TextView(context);
        tv.setText(title);
        tv.setTextColor(pal.accent);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(context, 6);
        lp.topMargin = dp(context, 14);
        lp.bottomMargin = dp(context, 6);
        tv.setLayoutParams(lp);
        return tv;
    }

    /** Material 3 animated pill toggle switch requiring no AndroidX/Material XML resources. */
    static final class PillSwitch extends View implements Checkable {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private Palette palette;
        private boolean checked;
        private float progress;
        private ValueAnimator animator;

        PillSwitch(Context context, Palette palette, boolean initialChecked) {
            super(context);
            this.palette = palette;
            this.checked = initialChecked;
            this.progress = initialChecked ? 1f : 0f;
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(dpf(context, 1.5f));
        }

        void updatePalette(Palette palette) {
            this.palette = palette;
            invalidate();
        }

        @Override
        public void setChecked(boolean checked) {
            if (this.checked == checked) {
                return;
            }
            this.checked = checked;
            if (animator != null) {
                animator.cancel();
            }
            animator = ValueAnimator.ofFloat(progress, checked ? 1f : 0f);
            animator.setDuration(190L);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(a -> {
                progress = (Float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        @Override
        public boolean isChecked() {
            return checked;
        }

        @Override
        public void toggle() {
            setChecked(!checked);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(dp(getContext(), 50), dp(getContext(), 30));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float inset = dpf(getContext(), 1.5f);
            trackRect.set(inset, inset, w - inset, h - inset);
            float corner = (h - 2f * inset) / 2f;

            int offTrack = palette.surfaceAlt;
            int onTrack = palette.accent;
            trackPaint.setColor(blendColors(offTrack, onTrack, progress));
            canvas.drawRoundRect(trackRect, corner, corner, trackPaint);

            if (progress < 0.99f) {
                strokePaint.setColor(withAlpha(palette.secondary, Math.round(140 * (1f - progress))));
                canvas.drawRoundRect(trackRect, corner, corner, strokePaint);
            }

            float thumbRadiusOff = dpf(getContext(), 7.5f);
            float thumbRadiusOn = dpf(getContext(), 10.5f);
            float radius = thumbRadiusOff + (thumbRadiusOn - thumbRadiusOff) * progress;
            float cxOff = inset + corner;
            float cxOn = w - inset - corner;
            float cx = cxOff + (cxOn - cxOff) * progress;
            float cy = h / 2f;

            int offThumb = palette.secondary;
            int onThumb = contrastOnAccent(palette.accent, palette.isDark);
            thumbPaint.setColor(blendColors(offThumb, onThumb, progress));
            canvas.drawCircle(cx, cy, radius, thumbPaint);
        }
    }

    /** Crisp procedural 24dp vector icon view needing zero APK drawable XMLs. */
    static final class VectorIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final IconType iconType;

        VectorIconView(Context context, IconType iconType, int color) {
            super(context);
            this.iconType = iconType;
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float s = Math.min(w, h) / 24.0f;
            switch (iconType) {
                case SPARKLES:
                    paint.setStyle(Paint.Style.FILL);
                    drawStar(canvas, 10.2f * s, 12.6f * s, 6.8f * s, 2.0f * s);
                    drawStar(canvas, 18.2f * s, 6.2f * s, 3.4f * s, 1.0f * s);
                    drawStar(canvas, 17.8f * s, 17.8f * s, 2.4f * s, 0.75f * s);
                    break;
                case BACK:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.1f * s);
                    path.reset();
                    path.moveTo(19f * s, 12f * s);
                    path.lineTo(5f * s, 12f * s);
                    path.moveTo(11.5f * s, 5.5f * s);
                    path.lineTo(5f * s, 12f * s);
                    path.lineTo(11.5f * s, 18.5f * s);
                    canvas.drawPath(path, paint);
                    break;
                case CHEVRON:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.1f * s);
                    path.reset();
                    path.moveTo(9.5f * s, 6.5f * s);
                    path.lineTo(15.5f * s, 12f * s);
                    path.lineTo(9.5f * s, 17.5f * s);
                    canvas.drawPath(path, paint);
                    break;
                case SEND:
                    paint.setStyle(Paint.Style.FILL);
                    path.reset();
                    path.moveTo(3f * s, 20f * s);
                    path.lineTo(21.5f * s, 12f * s);
                    path.lineTo(3f * s, 4f * s);
                    path.lineTo(3f * s, 10.2f * s);
                    path.lineTo(15.5f * s, 12f * s);
                    path.lineTo(3f * s, 13.8f * s);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;
                case STYLE:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.0f * s);
                    path.reset();
                    path.moveTo(4f * s, 7f * s);
                    path.lineTo(20f * s, 7f * s);
                    path.moveTo(4f * s, 12f * s);
                    path.lineTo(16f * s, 12f * s);
                    path.moveTo(4f * s, 17f * s);
                    path.lineTo(12f * s, 17f * s);
                    canvas.drawPath(path, paint);
                    break;
                case PROMPT:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f * s);
                    path.reset();
                    path.moveTo(4f * s, 17.5f * s);
                    path.lineTo(4f * s, 20f * s);
                    path.lineTo(6.5f * s, 20f * s);
                    path.lineTo(18.2f * s, 8.3f * s);
                    path.lineTo(15.7f * s, 5.8f * s);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;
                case CHECK:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.3f * s);
                    path.reset();
                    path.moveTo(5.5f * s, 12.5f * s);
                    path.lineTo(10f * s, 17f * s);
                    path.lineTo(18.5f * s, 7.5f * s);
                    canvas.drawPath(path, paint);
                    break;
                case SETTINGS:
                default:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.0f * s);
                    canvas.drawCircle(12f * s, 12f * s, 3.2f * s, paint);
                    for (int i = 0; i < 8; i++) {
                        double ang = i * Math.PI / 4.0;
                        float x1 = (float) (12.0 + Math.cos(ang) * 6.0) * s;
                        float y1 = (float) (12.0 + Math.sin(ang) * 6.0) * s;
                        float x2 = (float) (12.0 + Math.cos(ang) * 8.6) * s;
                        float y2 = (float) (12.0 + Math.sin(ang) * 8.6) * s;
                        canvas.drawLine(x1, y1, x2, y2, paint);
                    }
                    break;
            }
        }

        private void drawStar(Canvas canvas, float cx, float cy, float outerR, float innerR) {
            path.reset();
            path.moveTo(cx, cy - outerR);
            path.lineTo(cx + innerR, cy - innerR);
            path.lineTo(cx + outerR, cy);
            path.lineTo(cx + innerR, cy + innerR);
            path.lineTo(cx, cy + outerR);
            path.lineTo(cx - innerR, cy + innerR);
            path.lineTo(cx - outerR, cy);
            path.lineTo(cx - innerR, cy - innerR);
            path.close();
            canvas.drawPath(path, paint);
        }
    }
}
