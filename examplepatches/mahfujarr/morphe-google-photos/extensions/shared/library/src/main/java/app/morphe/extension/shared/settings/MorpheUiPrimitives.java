package app.morphe.extension.shared.settings;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;

/**
 * Shared OLED/Light Material 3 UI primitives, semantic tokens, edge-to-edge inset handlers,
 * and unified Hub Switcher across Morphe Settings, Toolkit, and Export Queue.
 */
public final class MorpheUiPrimitives {

    public static final int HUB_SETTINGS = 0;
    public static final int HUB_TOOLKIT = 1;
    public static final int HUB_QUEUE = 2;

    private MorpheUiPrimitives() {}

    public static int dangerFg(Theme theme) {
        return theme.isDark ? 0xFFFF8A80 : 0xFFB3261E;
    }

    public static int dangerBg(Theme theme) {
        return theme.isDark ? 0xFF331416 : 0xFFFDECEC;
    }

    public static int successFg(Theme theme) {
        return theme.isDark ? 0xFF6EE7B7 : 0xFF146C43;
    }

    public static int successBg(Theme theme) {
        return theme.isDark ? 0xFF102C22 : 0xFFE6F4EC;
    }

    public static int hairlineColor(Theme theme) {
        return theme.isDark ? 0x26FFFFFF : 0x16000000;
    }

    public static void applyWindowChrome(Window window, Theme theme) {
        if (window == null || theme == null) return;
        window.setBackgroundDrawable(new ColorDrawable(theme.surface));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(theme.surface);
            window.setNavigationBarColor(theme.surface);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (!theme.isDark) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            } else {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    public static void applyEdgeToEdgeInsets(View root, View topBar, View scrollTarget,
                                             int sidePadPx, int topBasePadPx,
                                             int bottomBasePadPx, int fallbackStatusPx) {
        applyEdgeToEdgeInsets(root, topBar, scrollTarget, null,
                sidePadPx, topBasePadPx, bottomBasePadPx, fallbackStatusPx);
    }

    public static void applyEdgeToEdgeInsets(View root, View topBar, View scrollTarget, View bottomDock,
                                             int sidePadPx, int topBasePadPx,
                                             int bottomBasePadPx, int fallbackStatusPx) {
        if (root == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT_WATCH) return;
        final int barLeft = topBar != null && topBar.getPaddingLeft() > 0 ? topBar.getPaddingLeft() : sidePadPx;
        final int barRight = topBar != null && topBar.getPaddingRight() > 0 ? topBar.getPaddingRight() : sidePadPx;
        final int barBottom = topBar != null ? Math.max(topBar.getPaddingBottom(), topBasePadPx) : topBasePadPx;
        final int dockLeft = bottomDock != null ? bottomDock.getPaddingLeft() : sidePadPx;
        final int dockTop = bottomDock != null ? bottomDock.getPaddingTop() : 0;
        final int dockRight = bottomDock != null ? bottomDock.getPaddingRight() : sidePadPx;
        final int[] loc = new int[2];
        final int[] lastTop = new int[]{0};

        Runnable applyTop = () -> {
            if (topBar == null) return;
            root.getLocationInWindow(loc);
            int desiredTop = Math.max(0, lastTop[0] - loc[1]) + topBasePadPx;
            if (topBar.getPaddingTop() != desiredTop) {
                topBar.setPadding(barLeft, desiredTop, barRight, barBottom);
            }
        };

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = fallbackStatusPx;
            int bottom = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                int sbTop = insets.getInsets(WindowInsets.Type.statusBars()).top;
                int cutoutTop = insets.getInsets(WindowInsets.Type.displayCutout()).top;
                top = Math.max(top, Math.max(sbTop, cutoutTop));
                int navBottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                int cutoutBottom = insets.getInsets(WindowInsets.Type.displayCutout()).bottom;
                bottom = Math.max(navBottom, cutoutBottom);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && insets.getDisplayCutout() != null) {
                top = Math.max(top, Math.max(insets.getSystemWindowInsetTop(), insets.getDisplayCutout().getSafeInsetTop()));
                bottom = Math.max(insets.getSystemWindowInsetBottom(), insets.getDisplayCutout().getSafeInsetBottom());
            } else {
                top = Math.max(top, insets.getSystemWindowInsetTop());
                bottom = insets.getSystemWindowInsetBottom();
            }
            lastTop[0] = top;
            applyTop.run();
            if (scrollTarget != null) {
                scrollTarget.setPadding(sidePadPx, scrollTarget.getPaddingTop(), sidePadPx, bottom + bottomBasePadPx);
            }
            if (bottomDock != null) {
                bottomDock.setPadding(dockLeft, dockTop, dockRight, bottom + bottomBasePadPx);
            }
            return insets;
        });
        root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (lastTop[0] > 0) applyTop.run();
        });
    }

    public static android.app.AlertDialog showStyledAlertDialog(Context context, android.app.AlertDialog.Builder builder) {
        android.app.AlertDialog dialog = builder.create();
        styleAlertDialog(context, dialog);
        dialog.show();
        applyAlertDialogButtonColors(context, dialog);
        return dialog;
    }

    public static void styleAlertDialog(Context context, android.app.AlertDialog dialog) {
        if (dialog == null) return;
        Window win = dialog.getWindow();
        View decor = win != null ? win.getDecorView() : null;
        if (decor != null) {
            decor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    applyAlertDialogButtonColors(context, dialog);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {}
            });
        }
    }

    private static void applyAlertDialogButtonColors(Context context, android.app.AlertDialog dialog) {
        try {
            Theme palette = Theme.get(context);
            int disabled = (palette.textSecondary & 0x00FFFFFF) | 0x61000000;
            int[][] states = new int[][]{
                    new int[]{-android.R.attr.state_enabled},
                    new int[0]
            };
            ColorStateList pos = new ColorStateList(states, new int[]{disabled, palette.primary});
            ColorStateList sec = new ColorStateList(states, new int[]{disabled, palette.textSecondary});
            android.widget.Button bPos = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE);
            android.widget.Button bNeg = dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE);
            android.widget.Button bNeu = dialog.getButton(android.app.AlertDialog.BUTTON_NEUTRAL);
            if (bPos != null) bPos.setTextColor(pos);
            if (bNeg != null) bNeg.setTextColor(sec);
            if (bNeu != null) bNeu.setTextColor(sec);
        } catch (Throwable ignored) {}
    }

    public static int resolveFallbackStatusBarHeight(Activity activity, float density) {
        try {
            int resId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                int h = activity.getResources().getDimensionPixelSize(resId);
                if (h > 0) return h;
            }
        } catch (Throwable ignored) {}
        return (int) (24 * density);
    }

    public static GradientDrawable roundedDrawable(int color, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(radiusPx);
        gd.setColor(color);
        return gd;
    }

    public static GradientDrawable outlinedDrawable(int fillColor, int strokeColor, int strokePx, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(radiusPx);
        gd.setColor(fillColor);
        if (strokePx > 0 && strokeColor != Color.TRANSPARENT) {
            gd.setStroke(strokePx, strokeColor);
        }
        return gd;
    }

    public static Drawable ripplePillDrawable(int fillColor, int rippleColor, int strokeColor, int strokePx, float radiusPx) {
        GradientDrawable content = outlinedDrawable(fillColor, strokeColor, strokePx, radiusPx);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            GradientDrawable mask = roundedDrawable(Color.WHITE, radiusPx);
            return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
        }
        return content;
    }

    public static Drawable rowRippleDrawable(Theme theme) {
        int ripple = theme.isDark ? 0x1E5AE3CF : 0x16006A60;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            return new RippleDrawable(ColorStateList.valueOf(ripple), null, mask);
        }
        return new ColorDrawable(Color.TRANSPARENT);
    }

    public static Drawable circularRippleDrawable(Theme theme) {
        int ripple = theme.isDark ? 0x26FFFFFF : 0x18000000;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            return new RippleDrawable(ColorStateList.valueOf(ripple), null, mask);
        }
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(theme.surfaceContainer);
        return gd;
    }

    public static void clipToRoundedRect(View view, float radiusPx) {
        if (view != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            view.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View v, Outline outline) {
                    outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radiusPx);
                }
            });
            view.setClipToOutline(true);
        }
    }

    public static LinearLayout createOutlinedCard(Activity activity, float density, Theme theme) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, (int) (12 * density));
        card.setLayoutParams(lp);
        float radius = 18 * density;
        card.setBackground(outlinedDrawable(theme.surfaceContainer, theme.cardBorder, (int) Math.max(1, density), radius));
        clipToRoundedRect(card, radius);
        return card;
    }

    public static View createHeaderIconButton(Activity activity, Drawable iconDrawable,
                                              float density, Theme theme,
                                              String contentDescription, Runnable onClick) {
        FrameLayout btn = new FrameLayout(activity);
        int size = (int) (48 * density);
        btn.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setTag("toolkit_no_avatar");
        if (contentDescription != null) {
            btn.setContentDescription(contentDescription);
        }
        btn.setBackground(circularRippleDrawable(theme));

        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(iconDrawable);
        int icSize = (int) (22 * density);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(icSize, icSize, Gravity.CENTER);
        iv.setLayoutParams(ivLp);
        btn.addView(iv);
        if (onClick != null) {
            btn.setOnClickListener(v -> onClick.run());
        }
        return btn;
    }

    /**
     * Builds the unified 3-tab hub switcher (`Settings` | `Toolkit` | `Queue`)
     * with 44dp+ touch targets and live queue counter pill.
     */
    public static LinearLayout buildHubSwitcher(Activity activity, float density, Theme theme,
                                                int activeTab, int queueRemainingCount, boolean queuePaused,
                                                Runnable onSettings, Runnable onToolkit, Runnable onQueue) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        int pad = (int) (4 * density);
        bar.setPadding(pad, pad, pad, pad);
        bar.setBackground(outlinedDrawable(theme.card, theme.cardBorder, (int) Math.max(1, density), 16 * density));

        bar.addView(createHubTab(activity, density, theme, MaterialVectorDrawable.TYPE_TUNE,
                "Settings", activeTab == HUB_SETTINGS, null, false, onSettings));
        if (ToolkitBindings.isPatchIncluded()) {
            bar.addView(createHubTab(activity, density, theme, MaterialVectorDrawable.TYPE_TOOLKIT,
                    "Toolkit", activeTab == HUB_TOOLKIT, null, false, onToolkit));

            String queueBadge = queueRemainingCount > 0 ? String.valueOf(queueRemainingCount) : null;
            bar.addView(createHubTab(activity, density, theme, MaterialVectorDrawable.TYPE_QUEUE,
                    "Queue", activeTab == HUB_QUEUE, queueBadge, queuePaused, onQueue));
        }
        return bar;
    }

    private static View createHubTab(Activity activity, float density, Theme theme,
                                     int iconType, String label, boolean selected,
                                     String badgeText, boolean badgePaused, Runnable onClick) {
        LinearLayout tab = new LinearLayout(activity);
        tab.setOrientation(LinearLayout.HORIZONTAL);
        tab.setGravity(Gravity.CENTER);
        tab.setMinimumHeight((int) (42 * density));
        tab.setPadding((int) (8 * density), (int) (6 * density), (int) (8 * density), (int) (6 * density));
        tab.setClickable(true);
        tab.setFocusable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tab.setLayoutParams(lp);

        int fg = selected ? theme.onPrimary : theme.textSecondary;
        int fill = selected ? theme.primary : Color.TRANSPARENT;
        int stroke = selected ? theme.primary : Color.TRANSPARENT;
        int ripple = theme.isDark ? 0x225AE3CF : 0x16006A60;
        tab.setBackground(ripplePillDrawable(fill, ripple, stroke, selected ? (int) Math.max(1, density) : 0, 12 * density));

        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(new MaterialVectorDrawable(iconType, fg));
        int icSize = (int) (16 * density);
        LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(icSize, icSize);
        ivLp.rightMargin = (int) (6 * density);
        iv.setLayoutParams(ivLp);
        tab.addView(iv);

        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(13f);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setTextColor(fg);
        tv.setTypeface(Typeface.create("sans-serif-medium", selected ? Typeface.BOLD : Typeface.NORMAL));
        tab.addView(tv);

        if (badgeText != null && !badgeText.isEmpty()) {
            TextView badge = new TextView(activity);
            badge.setText(badgeText);
            badge.setTextSize(10f);
            badge.setTypeface(null, Typeface.BOLD);
            int badgeBg = selected
                    ? theme.onPrimary
                    : (badgePaused ? theme.surfaceContainer : theme.primary);
            int badgeFg = selected
                    ? theme.primary
                    : (badgePaused ? theme.onPrimaryContainer : theme.onPrimary);
            badge.setTextColor(badgeFg);
            badge.setBackground(roundedDrawable(badgeBg, 9 * density));
            badge.setPadding((int) (5 * density), (int) (1 * density), (int) (5 * density), (int) (1 * density));
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bLp.leftMargin = (int) (5 * density);
            badge.setLayoutParams(bLp);
            tab.addView(badge);
        }

        if (onClick != null && !selected) {
            tab.setOnClickListener(v -> onClick.run());
        }
        return tab;
    }

    public static TextView createChipPill(Activity activity, float density, Theme theme,
                                          String text, boolean active, Runnable onClick) {
        TextView chip = new TextView(activity);
        chip.setText(text);
        chip.setTextSize(12.5f);
        chip.setTypeface(Typeface.create("sans-serif-medium", active ? Typeface.BOLD : Typeface.NORMAL));
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setMinimumHeight((int) (40 * density));
        chip.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));
        int fg = active ? theme.onPrimary : theme.textPrimary;
        int fill = active ? theme.primary : theme.surfaceContainer;
        int stroke = active ? theme.primary : theme.cardBorder;
        int ripple = theme.isDark ? 0x225AE3CF : 0x16006A60;
        chip.setTextColor(fg);
        chip.setBackground(ripplePillDrawable(fill, ripple, stroke, (int) Math.max(1, density), 14 * density));
        if (onClick != null) {
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(v -> onClick.run());
        }
        return chip;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Programmatic Material 3 Vector Icons (Resolution-Independent)
    // ─────────────────────────────────────────────────────────────────────────

    public static class MaterialVectorDrawable extends Drawable {
        public static final int TYPE_TUNE = 1;
        public static final int TYPE_LOGS = 2;
        public static final int TYPE_SEARCH = 3;
        public static final int TYPE_ADD = 4;
        public static final int TYPE_MORE = 5;
        public static final int TYPE_CLOSE = 6;
        public static final int TYPE_CHEVRON_DOWN = 7;
        public static final int TYPE_CHEVRON_UP = 8;
        public static final int TYPE_SYNC = 9;
        public static final int TYPE_REFRESH = 9;
        public static final int TYPE_EXPAND = 10;
        public static final int TYPE_COLLAPSE = 11;
        public static final int TYPE_IMPORT = 12;
        public static final int TYPE_PASTE = 13;
        public static final int TYPE_EXPORT = 14;
        public static final int TYPE_CLIPBOARD = 15;
        public static final int TYPE_PRESETS = 16;
        public static final int TYPE_DIAGNOSTICS = 17;
        public static final int TYPE_DELETE = 18;
        public static final int TYPE_RESTART = 19;
        public static final int TYPE_CHECK = 20;
        public static final int TYPE_TOOLKIT = 21;
        public static final int TYPE_LOCK = 22;
        public static final int TYPE_FOLDER = 23;
        public static final int TYPE_STAR = 24;
        public static final int TYPE_CALENDAR = 25;
        public static final int TYPE_SORT = 26;
        public static final int TYPE_ARCHIVE = 27;
        public static final int TYPE_PHOTO = 28;
        public static final int TYPE_VIDEO = 29;
        public static final int TYPE_DOWNLOAD = 30;
        public static final int TYPE_GRID = 31;
        public static final int TYPE_LIST = 32;
        public static final int TYPE_TAG = 33;
        public static final int TYPE_SHIELD = 34;
        public static final int TYPE_SHARE = 35;
        public static final int TYPE_CHEVRON_RIGHT = 36;
        public static final int TYPE_ARROW_BACK = 37;
        public static final int TYPE_FILTER = 38;
        public static final int TYPE_CLOUD = 39;
        public static final int TYPE_STORAGE = 40;
        public static final int TYPE_QUEUE = 41;
        public static final int TYPE_CHEVRON_LEFT = 42;
        public static final int TYPE_CHEVRON_FIRST = 43;
        public static final int TYPE_CHEVRON_LAST = 44;
        public static final int TYPE_PLAY = 45;

        private final int type;
        private final Paint strokePaint;
        private final Paint fillPaint;

        public MaterialVectorDrawable(int type, int color) {
            this.type = type;

            this.strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.strokePaint.setColor(color);
            this.strokePaint.setStyle(Paint.Style.STROKE);
            this.strokePaint.setStrokeCap(Paint.Cap.ROUND);
            this.strokePaint.setStrokeJoin(Paint.Join.ROUND);

            this.fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.fillPaint.setColor(color);
            this.fillPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;

            float w = b.width();
            float h = b.height();
            float left = b.left;
            float top = b.top;

            float strokeW = Math.max(2.2f, Math.min(w, h) * 0.095f);
            strokePaint.setStrokeWidth(strokeW);

            canvas.save();
            canvas.translate(left, top);

            switch (type) {
                case TYPE_TUNE: {
                    // Line 1: y=0.28, knob at 0.40
                    canvas.drawLine(w * 0.12f, h * 0.28f, w * 0.88f, h * 0.28f, strokePaint);
                    canvas.drawCircle(w * 0.38f, h * 0.28f, Math.min(w, h) * 0.12f, fillPaint);

                    // Line 2: y=0.50, knob at 0.68
                    canvas.drawLine(w * 0.12f, h * 0.50f, w * 0.88f, h * 0.50f, strokePaint);
                    canvas.drawCircle(w * 0.68f, h * 0.50f, Math.min(w, h) * 0.12f, fillPaint);

                    // Line 3: y=0.72, knob at 0.32
                    canvas.drawLine(w * 0.12f, h * 0.72f, w * 0.88f, h * 0.72f, strokePaint);
                    canvas.drawCircle(w * 0.32f, h * 0.72f, Math.min(w, h) * 0.12f, fillPaint);
                    break;
                }
                case TYPE_LOGS: {
                    // Terminal & Console Log Screen
                    RectF screen = new RectF(w * 0.14f, h * 0.18f, w * 0.86f, h * 0.82f);
                    canvas.drawRoundRect(screen, w * 0.12f, h * 0.12f, strokePaint);

                    // Terminal Prompt Chevron '>'
                    Path prompt = new Path();
                    prompt.moveTo(w * 0.28f, h * 0.37f);
                    prompt.lineTo(w * 0.43f, h * 0.50f);
                    prompt.lineTo(w * 0.28f, h * 0.63f);
                    canvas.drawPath(prompt, strokePaint);

                    // Terminal Cursor Underscore '_'
                    canvas.drawLine(w * 0.51f, h * 0.63f, w * 0.72f, h * 0.63f, strokePaint);

                    // Live Log Status Indicator
                    canvas.drawCircle(w * 0.71f, h * 0.35f, Math.min(w, h) * 0.065f, fillPaint);
                    break;
                }
                case TYPE_SEARCH: {
                    float cx = w * 0.42f;
                    float cy = h * 0.42f;
                    float r = Math.min(w, h) * 0.26f;
                    canvas.drawCircle(cx, cy, r, strokePaint);
                    canvas.drawLine(w * 0.60f, h * 0.60f, w * 0.86f, h * 0.86f, strokePaint);
                    break;
                }
                case TYPE_ADD: {
                    canvas.drawLine(w * 0.50f, h * 0.18f, w * 0.50f, h * 0.82f, strokePaint);
                    canvas.drawLine(w * 0.18f, h * 0.50f, w * 0.82f, h * 0.50f, strokePaint);
                    break;
                }
                case TYPE_MORE: {
                    float r = Math.min(w, h) * 0.085f;
                    canvas.drawCircle(w * 0.50f, h * 0.24f, r, fillPaint);
                    canvas.drawCircle(w * 0.50f, h * 0.50f, r, fillPaint);
                    canvas.drawCircle(w * 0.50f, h * 0.76f, r, fillPaint);
                    break;
                }
                case TYPE_CLOSE: {
                    canvas.drawLine(w * 0.24f, h * 0.24f, w * 0.76f, h * 0.76f, strokePaint);
                    canvas.drawLine(w * 0.24f, h * 0.76f, w * 0.76f, h * 0.24f, strokePaint);
                    break;
                }
                case TYPE_CHEVRON_DOWN: {
                    Path p = new Path();
                    p.moveTo(w * 0.24f, h * 0.38f);
                    p.lineTo(w * 0.50f, h * 0.64f);
                    p.lineTo(w * 0.76f, h * 0.38f);
                    canvas.drawPath(p, strokePaint);
                    break;
                }
                case TYPE_CHEVRON_UP: {
                    Path p = new Path();
                    p.moveTo(w * 0.24f, h * 0.64f);
                    p.lineTo(w * 0.50f, h * 0.38f);
                    p.lineTo(w * 0.76f, h * 0.64f);
                    canvas.drawPath(p, strokePaint);
                    break;
                }
                case TYPE_SYNC: {
                    RectF arc = new RectF(w * 0.18f, h * 0.18f, w * 0.82f, h * 0.82f);
                    canvas.drawArc(arc, 45, 275, false, strokePaint);
                    Path arrow = new Path();
                    float ax = w * 0.74f;
                    float ay = h * 0.38f;
                    arrow.moveTo(ax, ay);
                    arrow.lineTo(ax + w * 0.18f, ay);
                    arrow.lineTo(ax, ay + h * 0.18f);
                    arrow.close();
                    canvas.drawPath(arrow, fillPaint);
                    break;
                }
                case TYPE_EXPAND: {
                    Path p = new Path();
                    p.moveTo(w * 0.16f, h * 0.28f);
                    p.lineTo(w * 0.42f, h * 0.28f);
                    p.lineTo(w * 0.52f, h * 0.38f);
                    p.lineTo(w * 0.84f, h * 0.38f);
                    p.lineTo(w * 0.84f, h * 0.78f);
                    p.lineTo(w * 0.16f, h * 0.78f);
                    p.close();
                    canvas.drawPath(p, strokePaint);
                    canvas.drawLine(w * 0.34f, h * 0.58f, w * 0.66f, h * 0.58f, strokePaint);
                    canvas.drawLine(w * 0.50f, h * 0.44f, w * 0.50f, h * 0.72f, strokePaint);
                    break;
                }
                case TYPE_COLLAPSE: {
                    Path p = new Path();
                    p.moveTo(w * 0.16f, h * 0.28f);
                    p.lineTo(w * 0.42f, h * 0.28f);
                    p.lineTo(w * 0.52f, h * 0.38f);
                    p.lineTo(w * 0.84f, h * 0.38f);
                    p.lineTo(w * 0.84f, h * 0.78f);
                    p.lineTo(w * 0.16f, h * 0.78f);
                    p.close();
                    canvas.drawPath(p, strokePaint);
                    canvas.drawLine(w * 0.34f, h * 0.58f, w * 0.66f, h * 0.58f, strokePaint);
                    break;
                }
                case TYPE_IMPORT: {
                    RectF doc = new RectF(w * 0.22f, h * 0.16f, w * 0.78f, h * 0.84f);
                    canvas.drawRoundRect(doc, w * 0.10f, h * 0.10f, strokePaint);
                    canvas.drawLine(w * 0.50f, h * 0.30f, w * 0.50f, h * 0.66f, strokePaint);
                    Path arr = new Path();
                    arr.moveTo(w * 0.34f, h * 0.52f);
                    arr.lineTo(w * 0.50f, h * 0.68f);
                    arr.lineTo(w * 0.66f, h * 0.52f);
                    canvas.drawPath(arr, strokePaint);
                    break;
                }
                case TYPE_PASTE: {
                    RectF clip = new RectF(w * 0.22f, h * 0.24f, w * 0.78f, h * 0.84f);
                    canvas.drawRoundRect(clip, w * 0.08f, h * 0.08f, strokePaint);
                    RectF topBar = new RectF(w * 0.36f, h * 0.16f, w * 0.64f, h * 0.30f);
                    canvas.drawRoundRect(topBar, w * 0.04f, h * 0.04f, strokePaint);
                    canvas.drawLine(w * 0.34f, h * 0.46f, w * 0.66f, h * 0.46f, strokePaint);
                    canvas.drawLine(w * 0.34f, h * 0.62f, w * 0.56f, h * 0.62f, strokePaint);
                    break;
                }
                case TYPE_EXPORT: {
                    RectF doc = new RectF(w * 0.22f, h * 0.16f, w * 0.78f, h * 0.84f);
                    canvas.drawRoundRect(doc, w * 0.10f, h * 0.10f, strokePaint);
                    canvas.drawLine(w * 0.50f, h * 0.68f, w * 0.50f, h * 0.32f, strokePaint);
                    Path arr = new Path();
                    arr.moveTo(w * 0.34f, h * 0.46f);
                    arr.lineTo(w * 0.50f, h * 0.30f);
                    arr.lineTo(w * 0.66f, h * 0.46f);
                    canvas.drawPath(arr, strokePaint);
                    break;
                }
                case TYPE_CLIPBOARD: {
                    RectF s1 = new RectF(w * 0.30f, h * 0.16f, w * 0.82f, h * 0.70f);
                    canvas.drawRoundRect(s1, w * 0.08f, h * 0.08f, strokePaint);
                    RectF s2 = new RectF(w * 0.18f, h * 0.30f, w * 0.70f, h * 0.84f);
                    canvas.drawRoundRect(s2, w * 0.08f, h * 0.08f, strokePaint);
                    break;
                }
                case TYPE_PRESETS: {
                    Path star = new Path();
                    float cx = w * 0.50f;
                    float cy = h * 0.50f;
                    star.moveTo(cx, h * 0.16f);
                    star.quadTo(cx, cy, w * 0.84f, cy);
                    star.quadTo(cx, cy, cx, h * 0.84f);
                    star.quadTo(cx, cy, w * 0.16f, cy);
                    star.quadTo(cx, cy, cx, h * 0.16f);
                    star.close();
                    canvas.drawPath(star, fillPaint);
                    break;
                }
                case TYPE_DIAGNOSTICS: {
                    RectF screen = new RectF(w * 0.14f, h * 0.18f, w * 0.86f, h * 0.82f);
                    canvas.drawRoundRect(screen, w * 0.12f, h * 0.12f, strokePaint);

                    Path prompt = new Path();
                    prompt.moveTo(w * 0.28f, h * 0.37f);
                    prompt.lineTo(w * 0.43f, h * 0.50f);
                    prompt.lineTo(w * 0.28f, h * 0.63f);
                    canvas.drawPath(prompt, strokePaint);

                    canvas.drawLine(w * 0.51f, h * 0.63f, w * 0.72f, h * 0.63f, strokePaint);
                    canvas.drawCircle(w * 0.71f, h * 0.35f, Math.min(w, h) * 0.065f, fillPaint);
                    break;
                }
                case TYPE_DELETE: {
                    canvas.drawLine(w * 0.20f, h * 0.28f, w * 0.80f, h * 0.28f, strokePaint);
                    canvas.drawLine(w * 0.38f, h * 0.20f, w * 0.62f, h * 0.20f, strokePaint);
                    Path can = new Path();
                    can.moveTo(w * 0.26f, h * 0.28f);
                    can.lineTo(w * 0.30f, h * 0.82f);
                    can.lineTo(w * 0.70f, h * 0.82f);
                    can.lineTo(w * 0.74f, h * 0.28f);
                    canvas.drawPath(can, strokePaint);
                    canvas.drawLine(w * 0.42f, h * 0.40f, w * 0.42f, h * 0.72f, strokePaint);
                    canvas.drawLine(w * 0.58f, h * 0.40f, w * 0.58f, h * 0.72f, strokePaint);
                    break;
                }
                case TYPE_RESTART: {
                    RectF arc = new RectF(w * 0.20f, h * 0.20f, w * 0.80f, h * 0.80f);
                    canvas.drawArc(arc, 125, 290, false, strokePaint);
                    canvas.drawLine(w * 0.50f, h * 0.12f, w * 0.50f, h * 0.46f, strokePaint);
                    break;
                }
                case TYPE_CHECK: {
                    Path p = new Path();
                    p.moveTo(w * 0.20f, h * 0.50f);
                    p.lineTo(w * 0.42f, h * 0.72f);
                    p.lineTo(w * 0.80f, h * 0.28f);
                    canvas.drawPath(p, strokePaint);
                    break;
                }
                case TYPE_TOOLKIT: {
                    // Wrench / Toolkit icon
                    Path wrench = new Path();
                    wrench.moveTo(w * 0.68f, h * 0.22f);
                    wrench.lineTo(w * 0.78f, h * 0.32f);
                    wrench.lineTo(w * 0.68f, h * 0.42f);
                    wrench.lineTo(w * 0.38f, h * 0.72f);
                    wrench.lineTo(w * 0.28f, h * 0.62f);
                    wrench.lineTo(w * 0.58f, h * 0.32f);
                    wrench.close();
                    canvas.drawPath(wrench, strokePaint);
                    canvas.drawLine(w * 0.28f, h * 0.62f, w * 0.22f, h * 0.68f, strokePaint);
                    canvas.drawCircle(w * 0.74f, h * 0.26f, Math.min(w, h) * 0.08f, fillPaint);
                    break;
                }
                case TYPE_LOCK: {
                    RectF shackle = new RectF(w * 0.32f, h * 0.16f, w * 0.68f, h * 0.52f);
                    canvas.drawArc(shackle, 180, 180, false, strokePaint);
                    canvas.drawLine(w * 0.32f, h * 0.34f, w * 0.32f, h * 0.50f, strokePaint);
                    canvas.drawLine(w * 0.68f, h * 0.34f, w * 0.68f, h * 0.50f, strokePaint);
                    RectF body = new RectF(w * 0.22f, h * 0.48f, w * 0.78f, h * 0.84f);
                    canvas.drawRoundRect(body, w * 0.08f, h * 0.08f, strokePaint);
                    canvas.drawCircle(w * 0.50f, h * 0.64f, Math.min(w, h) * 0.06f, fillPaint);
                    break;
                }
                case TYPE_FOLDER: {
                    Path folder = new Path();
                    folder.moveTo(w * 0.16f, h * 0.28f);
                    folder.lineTo(w * 0.42f, h * 0.28f);
                    folder.lineTo(w * 0.50f, h * 0.36f);
                    folder.lineTo(w * 0.84f, h * 0.36f);
                    folder.lineTo(w * 0.84f, h * 0.78f);
                    folder.lineTo(w * 0.16f, h * 0.78f);
                    folder.close();
                    canvas.drawPath(folder, strokePaint);
                    break;
                }
                case TYPE_STAR: {
                    Path star = new Path();
                    float scx = w * 0.50f, scy = h * 0.50f;
                    float rOuter = Math.min(w, h) * 0.36f, rInner = rOuter * 0.45f;
                    for (int si = 0; si < 10; si++) {
                        float r = (si % 2 == 0) ? rOuter : rInner;
                        double angle = -Math.PI / 2 + si * Math.PI / 5;
                        float x = (float) (scx + r * Math.cos(angle));
                        float y = (float) (scy + r * Math.sin(angle));
                        if (si == 0) star.moveTo(x, y); else star.lineTo(x, y);
                    }
                    star.close();
                    canvas.drawPath(star, strokePaint);
                    break;
                }
                case TYPE_CALENDAR: {
                    RectF cal = new RectF(w * 0.20f, h * 0.24f, w * 0.80f, h * 0.82f);
                    canvas.drawRoundRect(cal, w * 0.08f, h * 0.08f, strokePaint);
                    canvas.drawLine(w * 0.20f, h * 0.42f, w * 0.80f, h * 0.42f, strokePaint);
                    canvas.drawLine(w * 0.34f, h * 0.16f, w * 0.34f, h * 0.28f, strokePaint);
                    canvas.drawLine(w * 0.66f, h * 0.16f, w * 0.66f, h * 0.28f, strokePaint);
                    break;
                }
                case TYPE_SORT: {
                    canvas.drawLine(w * 0.35f, h * 0.76f, w * 0.35f, h * 0.24f, strokePaint);
                    Path up = new Path();
                    up.moveTo(w * 0.22f, h * 0.38f);
                    up.lineTo(w * 0.35f, h * 0.24f);
                    up.lineTo(w * 0.48f, h * 0.38f);
                    canvas.drawPath(up, strokePaint);
                    canvas.drawLine(w * 0.65f, h * 0.24f, w * 0.65f, h * 0.76f, strokePaint);
                    Path dn = new Path();
                    dn.moveTo(w * 0.52f, h * 0.62f);
                    dn.lineTo(w * 0.65f, h * 0.76f);
                    dn.lineTo(w * 0.78f, h * 0.62f);
                    canvas.drawPath(dn, strokePaint);
                    break;
                }
                case TYPE_ARCHIVE: {
                    RectF box = new RectF(w * 0.18f, h * 0.34f, w * 0.82f, h * 0.82f);
                    canvas.drawRoundRect(box, w * 0.06f, h * 0.06f, strokePaint);
                    RectF lid = new RectF(w * 0.14f, h * 0.20f, w * 0.86f, h * 0.34f);
                    canvas.drawRoundRect(lid, w * 0.04f, h * 0.04f, strokePaint);
                    canvas.drawLine(w * 0.38f, h * 0.54f, w * 0.62f, h * 0.54f, strokePaint);
                    break;
                }
                case TYPE_PHOTO: {
                    RectF frame = new RectF(w * 0.16f, h * 0.20f, w * 0.84f, h * 0.80f);
                    canvas.drawRoundRect(frame, w * 0.08f, h * 0.08f, strokePaint);
                    Path mtn = new Path();
                    mtn.moveTo(w * 0.22f, h * 0.72f);
                    mtn.lineTo(w * 0.44f, h * 0.46f);
                    mtn.lineTo(w * 0.58f, h * 0.60f);
                    mtn.lineTo(w * 0.68f, h * 0.50f);
                    mtn.lineTo(w * 0.78f, h * 0.72f);
                    canvas.drawPath(mtn, strokePaint);
                    canvas.drawCircle(w * 0.36f, h * 0.36f, Math.min(w, h) * 0.06f, fillPaint);
                    break;
                }
                case TYPE_VIDEO: {
                    RectF vf = new RectF(w * 0.16f, h * 0.24f, w * 0.64f, h * 0.76f);
                    canvas.drawRoundRect(vf, w * 0.08f, h * 0.08f, strokePaint);
                    Path tri = new Path();
                    tri.moveTo(w * 0.66f, h * 0.40f);
                    tri.lineTo(w * 0.84f, h * 0.26f);
                    tri.lineTo(w * 0.84f, h * 0.74f);
                    tri.lineTo(w * 0.66f, h * 0.60f);
                    tri.close();
                    canvas.drawPath(tri, strokePaint);
                    break;
                }
                case TYPE_DOWNLOAD: {
                    canvas.drawLine(w * 0.50f, h * 0.18f, w * 0.50f, h * 0.62f, strokePaint);
                    Path dArr = new Path();
                    dArr.moveTo(w * 0.32f, h * 0.46f);
                    dArr.lineTo(w * 0.50f, h * 0.64f);
                    dArr.lineTo(w * 0.68f, h * 0.46f);
                    canvas.drawPath(dArr, strokePaint);
                    canvas.drawLine(w * 0.22f, h * 0.78f, w * 0.78f, h * 0.78f, strokePaint);
                    break;
                }
                case TYPE_GRID: {
                    canvas.drawRoundRect(new RectF(w * 0.18f, h * 0.18f, w * 0.45f, h * 0.45f), w * 0.04f, h * 0.04f, strokePaint);
                    canvas.drawRoundRect(new RectF(w * 0.55f, h * 0.18f, w * 0.82f, h * 0.45f), w * 0.04f, h * 0.04f, strokePaint);
                    canvas.drawRoundRect(new RectF(w * 0.18f, h * 0.55f, w * 0.45f, h * 0.82f), w * 0.04f, h * 0.04f, strokePaint);
                    canvas.drawRoundRect(new RectF(w * 0.55f, h * 0.55f, w * 0.82f, h * 0.82f), w * 0.04f, h * 0.04f, strokePaint);
                    break;
                }
                case TYPE_LIST: {
                    canvas.drawLine(w * 0.20f, h * 0.30f, w * 0.80f, h * 0.30f, strokePaint);
                    canvas.drawLine(w * 0.20f, h * 0.50f, w * 0.80f, h * 0.50f, strokePaint);
                    canvas.drawLine(w * 0.20f, h * 0.70f, w * 0.80f, h * 0.70f, strokePaint);
                    break;
                }
                case TYPE_TAG: {
                    Path tag = new Path();
                    tag.moveTo(w * 0.20f, h * 0.24f);
                    tag.lineTo(w * 0.54f, h * 0.24f);
                    tag.lineTo(w * 0.82f, h * 0.52f);
                    tag.lineTo(w * 0.52f, h * 0.82f);
                    tag.lineTo(w * 0.20f, h * 0.50f);
                    tag.close();
                    canvas.drawPath(tag, strokePaint);
                    canvas.drawCircle(w * 0.34f, h * 0.38f, Math.min(w, h) * 0.06f, fillPaint);
                    break;
                }
                case TYPE_SHIELD: {
                    Path shld = new Path();
                    shld.moveTo(w * 0.50f, h * 0.18f);
                    shld.lineTo(w * 0.80f, h * 0.28f);
                    shld.quadTo(w * 0.80f, h * 0.64f, w * 0.50f, h * 0.84f);
                    shld.quadTo(w * 0.20f, h * 0.64f, w * 0.20f, h * 0.28f);
                    shld.close();
                    canvas.drawPath(shld, strokePaint);
                    break;
                }
                case TYPE_SHARE: {
                    float r = Math.min(w, h) * 0.07f;
                    canvas.drawCircle(w * 0.72f, h * 0.28f, r, strokePaint);
                    canvas.drawCircle(w * 0.28f, h * 0.50f, r, strokePaint);
                    canvas.drawCircle(w * 0.72f, h * 0.72f, r, strokePaint);
                    canvas.drawLine(w * 0.34f, h * 0.46f, w * 0.66f, h * 0.32f, strokePaint);
                    canvas.drawLine(w * 0.34f, h * 0.54f, w * 0.66f, h * 0.68f, strokePaint);
                    break;
                }
                case TYPE_CHEVRON_RIGHT: {
                    Path p = new Path();
                    p.moveTo(w * 0.38f, h * 0.26f);
                    p.lineTo(w * 0.62f, h * 0.50f);
                    p.lineTo(w * 0.38f, h * 0.74f);
                    canvas.drawPath(p, strokePaint);
                    break;
                }
                case TYPE_ARROW_BACK: {
                    canvas.drawLine(w * 0.22f, h * 0.50f, w * 0.78f, h * 0.50f, strokePaint);
                    Path arr = new Path();
                    arr.moveTo(w * 0.46f, h * 0.26f);
                    arr.lineTo(w * 0.22f, h * 0.50f);
                    arr.lineTo(w * 0.46f, h * 0.74f);
                    canvas.drawPath(arr, strokePaint);
                    break;
                }
                case TYPE_FILTER: {
                    canvas.drawLine(w * 0.16f, h * 0.28f, w * 0.84f, h * 0.28f, strokePaint);
                    canvas.drawLine(w * 0.28f, h * 0.50f, w * 0.72f, h * 0.50f, strokePaint);
                    canvas.drawLine(w * 0.40f, h * 0.72f, w * 0.60f, h * 0.72f, strokePaint);
                    break;
                }
                case TYPE_CLOUD: {
                    Path cloud = new Path();
                    cloud.moveTo(w * 0.28f, h * 0.72f);
                    cloud.lineTo(w * 0.74f, h * 0.72f);
                    cloud.cubicTo(w * 0.86f, h * 0.72f, w * 0.88f, h * 0.52f, w * 0.75f, h * 0.48f);
                    cloud.cubicTo(w * 0.74f, h * 0.30f, w * 0.52f, h * 0.24f, w * 0.40f, h * 0.36f);
                    cloud.cubicTo(w * 0.22f, h * 0.36f, w * 0.14f, h * 0.72f, w * 0.28f, h * 0.72f);
                    cloud.close();
                    canvas.drawPath(cloud, strokePaint);
                    break;
                }
                case TYPE_STORAGE: {
                    RectF box1 = new RectF(w * 0.18f, h * 0.22f, w * 0.82f, h * 0.46f);
                    RectF box2 = new RectF(w * 0.18f, h * 0.54f, w * 0.82f, h * 0.78f);
                    canvas.drawRoundRect(box1, w * 0.08f, h * 0.08f, strokePaint);
                    canvas.drawRoundRect(box2, w * 0.08f, h * 0.08f, strokePaint);
                    canvas.drawCircle(w * 0.31f, h * 0.34f, Math.min(w, h) * 0.045f, fillPaint);
                    canvas.drawCircle(w * 0.31f, h * 0.66f, Math.min(w, h) * 0.045f, fillPaint);
                    break;
                }
                case TYPE_QUEUE: {
                    canvas.drawLine(w * 0.18f, h * 0.30f, w * 0.82f, h * 0.30f, strokePaint);
                    canvas.drawLine(w * 0.18f, h * 0.50f, w * 0.60f, h * 0.50f, strokePaint);
                    canvas.drawLine(w * 0.18f, h * 0.70f, w * 0.60f, h * 0.70f, strokePaint);
                    Path play = new Path();
                    play.moveTo(w * 0.68f, h * 0.48f);
                    play.lineTo(w * 0.86f, h * 0.60f);
                    play.lineTo(w * 0.68f, h * 0.72f);
                    play.close();
                    canvas.drawPath(play, fillPaint);
                    break;
                }
                case TYPE_CHEVRON_LEFT: {
                    Path p = new Path();
                    p.moveTo(w * 0.62f, h * 0.26f);
                    p.lineTo(w * 0.38f, h * 0.50f);
                    p.lineTo(w * 0.62f, h * 0.74f);
                    canvas.drawPath(p, strokePaint);
                    break;
                }
                case TYPE_CHEVRON_FIRST: {
                    canvas.drawLine(w * 0.28f, h * 0.26f, w * 0.28f, h * 0.74f, strokePaint);
                    Path p = new Path();
                    p.moveTo(w * 0.72f, h * 0.26f);
                    p.lineTo(w * 0.46f, h * 0.50f);
                    p.lineTo(w * 0.72f, h * 0.74f);
                    canvas.drawPath(p, strokePaint);
                    break;
                }
                case TYPE_CHEVRON_LAST: {
                    Path p = new Path();
                    p.moveTo(w * 0.28f, h * 0.26f);
                    p.lineTo(w * 0.54f, h * 0.50f);
                    p.lineTo(w * 0.28f, h * 0.74f);
                    canvas.drawPath(p, strokePaint);
                    canvas.drawLine(w * 0.72f, h * 0.26f, w * 0.72f, h * 0.74f, strokePaint);
                    break;
                }
                case TYPE_PLAY: {
                    Path play = new Path();
                    play.moveTo(w * 0.30f, h * 0.22f);
                    play.lineTo(w * 0.78f, h * 0.50f);
                    play.lineTo(w * 0.30f, h * 0.78f);
                    play.close();
                    canvas.drawPath(play, fillPaint);
                    break;
                }
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { strokePaint.setAlpha(alpha); fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { strokePaint.setColorFilter(cf); fillPaint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // Dynamic Material 3 Palette Engine
    public static final class Theme {
        public final boolean isDark;
        public final int bg;
        public final int surface;
        public final int surfaceContainer;
        public final int headerCardBg;
        public final int card;
        public final int cardActive;
        public final int cardBorder;
        public final int cardBorderActive;
        public final int primary;
        public final int primaryContainer;
        public final int onPrimary;
        public final int onPrimaryContainer;
        public final int textPrimary;
        public final int textSecondary;
        public final int textTertiary;
        public final int outline;
        public final int searchInputBg;
        public final int disableAllText;
        public final int disableAllBg;
        public final int enableAllText;
        public final int enableAllBg;

        public Theme(boolean isDark, int bg, int surface, int surfaceContainer, int headerCardBg,
                     int card, int cardActive, int cardBorder, int cardBorderActive,
                     int primary, int primaryContainer, int onPrimary, int onPrimaryContainer,
                     int textPrimary, int textSecondary, int textTertiary, int outline,
                     int searchInputBg, int disableAllText, int disableAllBg,
                     int enableAllText, int enableAllBg) {
            this.isDark = isDark;
            this.bg = bg;
            this.surface = surface;
            this.surfaceContainer = surfaceContainer;
            this.headerCardBg = headerCardBg;
            this.card = card;
            this.cardActive = cardActive;
            this.cardBorder = cardBorder;
            this.cardBorderActive = cardBorderActive;
            this.primary = primary;
            this.primaryContainer = primaryContainer;
            this.onPrimary = onPrimary;
            this.onPrimaryContainer = onPrimaryContainer;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.textTertiary = textTertiary;
            this.outline = outline;
            this.searchInputBg = searchInputBg;
            this.disableAllText = disableAllText;
            this.disableAllBg = disableAllBg;
            this.enableAllText = enableAllText;
            this.enableAllBg = enableAllBg;
        }

        public static Theme get(Context context) {
            boolean isDark = isDarkTheme(context);
            if (context != null && isPhotosM3ThemeEnabled(context)) {
                java.util.Map<PhotosPalette.PaletteRole, Integer> m3 = PhotosPalette.resolveFromContext(context);
                if (m3 != null) {
                    return new Theme(
                            isDark,
                            m3.get(PhotosPalette.PaletteRole.BACKGROUND),
                            m3.get(PhotosPalette.PaletteRole.SURFACE),
                            m3.get(PhotosPalette.PaletteRole.SURFACE_CONTAINER),
                            m3.get(PhotosPalette.PaletteRole.HEADER_CARD),
                            m3.get(PhotosPalette.PaletteRole.CARD),
                            m3.get(PhotosPalette.PaletteRole.CARD_ACTIVE),
                            m3.get(PhotosPalette.PaletteRole.CARD_BORDER),
                            m3.get(PhotosPalette.PaletteRole.CARD_BORDER_ACTIVE),
                            m3.get(PhotosPalette.PaletteRole.PRIMARY),
                            m3.get(PhotosPalette.PaletteRole.PRIMARY_CONTAINER),
                            m3.get(PhotosPalette.PaletteRole.ON_PRIMARY),
                            m3.get(PhotosPalette.PaletteRole.ON_PRIMARY_CONTAINER),
                            m3.get(PhotosPalette.PaletteRole.TEXT_PRIMARY),
                            m3.get(PhotosPalette.PaletteRole.TEXT_SECONDARY),
                            m3.get(PhotosPalette.PaletteRole.TEXT_TERTIARY),
                            m3.get(PhotosPalette.PaletteRole.OUTLINE),
                            m3.get(PhotosPalette.PaletteRole.SEARCH_INPUT),
                            m3.get(PhotosPalette.PaletteRole.DISABLE_ALL_TEXT),
                            m3.get(PhotosPalette.PaletteRole.DISABLE_ALL_BACKGROUND),
                            m3.get(PhotosPalette.PaletteRole.ENABLE_ALL_TEXT),
                            m3.get(PhotosPalette.PaletteRole.ENABLE_ALL_BACKGROUND)
                    );
                }
            }
            if (isDark) {
                return new Theme(
                        true,
                        0xFF07090A, // bg (OLED canvas)
                        0xFF0C0F10, // surface (OLED primary surface)
                        0xFF161B1D, // surfaceContainer (distinct card surface)
                        0xFF1A2123, // headerCardBg (elevated hero card)
                        0xFF111517, // card (nested icon wells / sub-panels)
                        0xFF174E47, // cardActive (vivid unmistakable teal container)
                        0xFF273033, // cardBorder (crisp dark hairline)
                        0xFF5AE3CF, // cardBorderActive
                        0xFF5AE3CF, // primary (high-contrast teal)
                        0xFF19524B, // primaryContainer
                        0xFF00241F, // onPrimary (>10:1 on primary)
                        0xFFB8FFF3, // onPrimaryContainer (>11:1)
                        0xFFF2F5F4, // textPrimary (>15:1)
                        0xFFA7B3B0, // textSecondary (~7.4:1 contrast)
                        0xFF83908D, // textTertiary (~4.8:1 contrast)
                        0xFF2B3538, // outline
                        0xFF14191B, // searchInputBg
                        0xFFA7B3B0, // disableAllText
                        0xFF1C2325, // disableAllBg
                        0xFFB8FFF3, // enableAllText
                        0xFF19524B  // enableAllBg
                );
            } else {
                return new Theme(
                        false,
                        0xFFF2F5F4, // bg
                        0xFFF8FAFA, // surface
                        0xFFFFFFFF, // surfaceContainer
                        0xFFEDF4F2, // headerCardBg
                        0xFFEEF3F2, // card
                        0xFFC7EFE7, // cardActive
                        0xFFCFE0DC, // cardBorder
                        0xFF006A60, // cardBorderActive
                        0xFF006A60, // primary
                        0xFFB8EBE1, // primaryContainer
                        0xFFFFFFFF, // onPrimary
                        0xFF00332D, // onPrimaryContainer
                        0xFF141918, // textPrimary
                        0xFF43514E, // textSecondary (>7.5:1 contrast)
                        0xFF5D6B68, // textTertiary (~5.1:1 contrast)
                        0xFFD2DFDC, // outline
                        0xFFEAF0EE, // searchInputBg
                        0xFF43514E, // disableAllText
                        0xFFE6ECEA, // disableAllBg
                        0xFF00332D, // enableAllText
                        0xFFB8EBE1  // enableAllBg
                );
            }
        }
    }

    private static final String UI_PREFS = "morphe_ui_prefs";
    private static final String KEY_PHOTOS_M3_THEME = "use_photos_m3_theme";

    public static boolean isPhotosM3ThemeEnabled(Context context) {
        if (context == null) return true;
        try {
            return context.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE)
                    .getBoolean(KEY_PHOTOS_M3_THEME, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setPhotosM3ThemeEnabled(Context context, boolean enabled) {
        if (context == null) return;
        try {
            context.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_PHOTOS_M3_THEME, enabled)
                    .apply();
        } catch (Throwable ignored) {}
    }

    public static boolean isDarkTheme(Context context) {
        if (context != null) {
            try {
                int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                if (mode == Configuration.UI_MODE_NIGHT_YES) return true;
                if (mode == Configuration.UI_MODE_NIGHT_NO) return false;
            } catch (Throwable ignored) {}
        }
        return Utils.isDarkModeEnabled();
    }
}
