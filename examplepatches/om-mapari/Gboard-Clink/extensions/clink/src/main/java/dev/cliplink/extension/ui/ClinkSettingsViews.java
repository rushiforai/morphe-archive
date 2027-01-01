package dev.cliplink.extension.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Native widgets used by the Clink settings activity. */
public final class ClinkSettingsViews {
    private static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT;
    private static final int WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;

    private ClinkSettingsViews() {}

    public static void configureWindow(Activity activity, ClinkPalette palette) {
        activity.setTheme(palette.theme());
        Window window = activity.getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
        }
    }

    public static void configureSystemBars(Activity activity, ClinkPalette palette) {
        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(palette.dark ? 0 : mask, mask);
            }
        } else {
            int layout = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            int lightBars = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            window.getDecorView().setSystemUiVisibility(layout | (palette.dark ? 0 : lightBars));
        }
    }

    public static final class Page {
        public final LinearLayout root;
        public final LinearLayout content;

        private Page(LinearLayout root, LinearLayout content) {
            this.root = root;
            this.content = content;
        }
    }

    public static Page page(Activity activity, ClinkPalette palette, String title, String description) {
        LinearLayout root = column(activity);
        root.setBackgroundColor(palette.background);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            applySafeArea(view, insets);
            return insets;
        });

        LinearLayout header = new LinearLayout(activity);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setMinimumHeight(dp(activity, 56));
        header.setBackgroundColor(palette.header);
        header.setPaddingRelative(dp(activity, 12), 0, dp(activity, 18), 0);
        View back = backButton(activity, palette.text, palette.ripple);
        back.setOnClickListener(view -> activity.finish());
        header.addView(back, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
        TextView heading = text(activity, title, 22, palette.text, false);
        header.addView(heading, new LinearLayout.LayoutParams(0, WRAP, 1f));
        root.addView(header, new LinearLayout.LayoutParams(MATCH, WRAP));

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        root.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        LinearLayout content = column(activity);
        content.setPaddingRelative(dp(activity, 16), dp(activity, 6), dp(activity, 16), dp(activity, 28));
        scroll.addView(content, new ScrollView.LayoutParams(MATCH, WRAP));
        TextView summary = text(activity, description, 15, palette.secondary, false);
        summary.setPaddingRelative(dp(activity, 8), dp(activity, 4), dp(activity, 8), dp(activity, 16));
        content.addView(summary);
        return new Page(root, content);
    }

    @SuppressWarnings("deprecation")
    private static void applySafeArea(View view, WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= 30) {
            Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
        } else {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        }
    }

    public static View backButton(Context context, int color, int ripple) {
        TextView back = text(context, "\u2190", 24, color, false);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setFocusable(true);
        back.setBackground(new RippleDrawable(
                ColorStateList.valueOf(ripple), null, shape(Color.WHITE, dp(context, 12), 0, 0)));
        return back;
    }

    public static TextView section(Context context, ClinkPalette palette, String name) {
        TextView title = text(context, name, 14, palette.accent, true);
        title.setPaddingRelative(dp(context, 14), dp(context, 20), 0, dp(context, 8));
        if (Build.VERSION.SDK_INT >= 28) {
            title.setAccessibilityHeading(true);
        }
        return title;
    }

    public static final class Toggle {
        public final LinearLayout root;
        public final Switch control;

        private Toggle(LinearLayout root, Switch control) {
            this.root = root;
            this.control = control;
        }

        public void setEnabled(boolean enabled) {
            ClinkSettingsViews.setEnabled(root, enabled);
            control.setEnabled(enabled);
        }
    }

    public static Toggle primaryToggle(Context context, ClinkPalette palette, String label, String description) {
        return toggle(context, palette, 0, label, description, true);
    }

    public static Toggle toggle(Context context, ClinkPalette palette, int icon, String label, String description) {
        return toggle(context, palette, icon, label, description, false);
    }

    private static Toggle toggle(Context context, ClinkPalette palette, int icon, String label,
            String description, boolean prominent) {
        LinearLayout row = card(context, palette, true, prominent ? palette.highlight : palette.surface);
        addLeadingIcon(row, palette, icon);
        row.addView(labels(context, palette, label, description), new LinearLayout.LayoutParams(0, WRAP, 1f));
        Switch control = new Switch(context);
        ClinkSwitchStyle.apply(control, palette, prominent);
        control.setContentDescription(label);
        LinearLayout.LayoutParams controlLayout = new LinearLayout.LayoutParams(WRAP, WRAP);
        controlLayout.setMarginStart(dp(context, 14));
        row.addView(control, controlLayout);
        row.setOnClickListener(view -> control.performClick());
        return new Toggle(row, control);
    }

    public static final class Status {
        public final LinearLayout root;
        private final ClinkPalette palette;
        private final TextView title;
        private final TextView description;
        private final TextView action;

        private Status(LinearLayout root, ClinkPalette palette, TextView title, TextView description,
                TextView action) {
            this.root = root;
            this.palette = palette;
            this.title = title;
            this.description = description;
            this.action = action;
        }

        public void update(String headline, String detail, ClinkPalette.StatusTone tone) {
            update(headline, detail, tone, null, null);
        }

        public void update(String headline, String detail, ClinkPalette.StatusTone tone,
                String actionLabel, View.OnClickListener listener) {
            title.setText(headline);
            title.setTextColor(palette.statusColor(tone));
            description.setText(detail);
            action.setVisibility(listener == null ? View.GONE : View.VISIBLE);
            action.setText(actionLabel);
            action.setOnClickListener(listener);
        }

        public void setActionEnabled(boolean enabled) {
            ClinkSettingsViews.setEnabled(action, enabled);
        }
    }

    public static Status status(Context context, ClinkPalette palette) {
        LinearLayout row = card(context, palette, false, palette.highlight);
        LinearLayout labels = column(context);
        TextView title = text(context, "", 16, palette.text, true);
        TextView detail = text(context, "", 14, palette.secondary, false);
        title.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        labels.addView(title);
        labels.addView(detail);
        row.addView(labels, new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView action = trailing(context, palette, "");
        action.setTextColor(palette.text);
        action.setPaddingRelative(dp(context, 13), 0, dp(context, 13), 0);
        action.setBackground(new RippleDrawable(ColorStateList.valueOf(palette.ripple),
                shape(palette.chip, dp(context, 24), 0, 0), null));
        row.addView(action);
        return new Status(row, palette, title, detail, action);
    }

    public static LinearLayout action(Context context, ClinkPalette palette, int icon, String title,
            String description, String trailing) {
        return informationRow(context, palette, icon, title, description, trailing, true);
    }

    public static View externalLink(Context context, ClinkPalette palette, int icon, String title,
            String description, View.OnClickListener listener) {
        LinearLayout row = action(context, palette, icon, title, description, null);
        TextView indicator = trailing(context, palette, "\u2197");
        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(indicator);
        row.setOnClickListener(listener);
        return row;
    }

    public static LinearLayout detail(Context context, ClinkPalette palette, int icon, String title,
            String description) {
        return informationRow(context, palette, icon, title, description, null, false);
    }

    private static LinearLayout informationRow(Context context, ClinkPalette palette, int icon,
            String title, String description, String trailing, boolean interactive) {
        LinearLayout row = card(context, palette, interactive, palette.surface);
        addLeadingIcon(row, palette, icon);
        row.addView(labels(context, palette, title, description), new LinearLayout.LayoutParams(0, WRAP, 1f));
        if (trailing != null) {
            row.addView(trailing(context, palette, trailing));
        }
        return row;
    }

    private static void addLeadingIcon(LinearLayout row, ClinkPalette palette, int icon) {
        if (icon == 0) {
            return;
        }
        Context context = row.getContext();
        ImageView symbol = new ImageView(context);
        symbol.setImageResource(icon);
        symbol.setImageTintList(ColorStateList.valueOf(palette.iconColor));
        symbol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int inset = dp(context, 10);
        symbol.setPadding(inset, inset, inset, inset);
        symbol.setBackground(shape(palette.iconBackground, dp(context, 21), 0, 0));
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(dp(context, 42), dp(context, 42));
        layout.setMarginEnd(dp(context, 14));
        row.addView(symbol, layout);
    }

    public static View preferenceGroup(Context context, ClinkPalette palette, View first, View second) {
        LinearLayout group = column(context);
        group.setBackground(shape(palette.surface, dp(context, 24), 0, 0));
        group.setClipToOutline(true);
        View divider = new View(context);
        divider.setBackgroundColor(palette.background);
        group.addView(first, new LinearLayout.LayoutParams(MATCH, WRAP));
        group.addView(divider, new LinearLayout.LayoutParams(MATCH, dp(context, 2)));
        group.addView(second, new LinearLayout.LayoutParams(MATCH, WRAP));
        for (View row : new View[]{first, second}) {
            row.setBackground(row.isClickable()
                    ? new RippleDrawable(ColorStateList.valueOf(palette.ripple),
                            shape(palette.surface, 0, 0, 0), null)
                    : null);
        }
        return group;
    }

    public static void setEnabled(View view, boolean enabled) {
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1f : 0.5f);
    }

    private static TextView trailing(Context context, ClinkPalette palette, String label) {
        TextView view = text(context, label, 14, palette.accent, true);
        view.setMinHeight(dp(context, 48));
        view.setPaddingRelative(dp(context, 12), 0, dp(context, 3), 0);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    private static LinearLayout labels(Context context, ClinkPalette palette, String title,
            String description) {
        LinearLayout group = column(context);
        group.addView(text(context, title, 16, palette.text, true));
        if (description != null && !description.isEmpty()) {
            TextView secondary = text(context, description, 14, palette.secondary, false);
            secondary.setPadding(0, dp(context, 3), 0, 0);
            group.addView(secondary);
        }
        return group;
    }

    private static LinearLayout card(Context context, ClinkPalette palette, boolean interactive, int fill) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 64));
        row.setPaddingRelative(dp(context, 18), dp(context, 14), dp(context, 18), dp(context, 14));
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(MATCH, WRAP);
        layout.bottomMargin = dp(context, 8);
        row.setLayoutParams(layout);
        GradientDrawable base = shape(fill, dp(context, 24), 0, 0);
        row.setBackground(interactive
                ? new RippleDrawable(ColorStateList.valueOf(palette.ripple), base, null)
                : base);
        return row;
    }

    private static GradientDrawable shape(int color, int radius, int strokeWidth, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (strokeWidth > 0) {
            drawable.setStroke(strokeWidth, stroke);
        }
        return drawable;
    }

    private static LinearLayout column(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private static TextView text(Context context, String label, int size, int color, boolean emphasized) {
        TextView view = new TextView(context);
        view.setText(label);
        view.setTextSize(size);
        view.setTextColor(color);
        if (emphasized) {
            view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }
        return view;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
