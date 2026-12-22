package app.template.extension.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Small UI helper that gives the extension screens a Gboard-like look without depending on Gboard
 * resources.
 */
public final class GboardUi {
    public static final int ICON_NONE = 0;
    public static final int ICON_WORDS = 1;
    public static final int ICON_GLOBE = 2;

    public static final int KIND_SINGLE = 0;
    public static final int KIND_TOP = 1;
    public static final int KIND_MIDDLE = 2;
    public static final int KIND_BOTTOM = 3;

    private static final int BACKGROUND = 0xFFF8F9FA;
    private static final int SURFACE = 0xFFFFFFFF;
    private static final int OUTLINE = 0xFFE0E3E7;

    public final int textPrimary = 0xFF1F1F1F;
    public final int textSecondary = 0xFF5F6368;
    public final int accent = 0xFF1A73E8;

    private final Activity activity;

    private GboardUi(Activity activity) {
        this.activity = activity;
    }

    public static GboardUi begin(Activity activity) {
        return new GboardUi(activity);
    }

    public void configureWindow() {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
        }
        window.setStatusBarColor(BACKGROUND);
        window.setNavigationBarColor(BACKGROUND);
        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    @SuppressWarnings("deprecation")
    public void applySystemBarInsets(final View root, final boolean includeIme) {
        if (root == null) {
            return;
        }
        final int baseLeft = root.getPaddingLeft();
        final int baseTop = root.getPaddingTop();
        final int baseRight = root.getPaddingRight();
        final int baseBottom = root.getPaddingBottom();
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left;
            int top;
            int right;
            int bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                int types = WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout();
                if (includeIme) {
                    types |= WindowInsets.Type.ime();
                }
                Insets bars = insets.getInsets(types);
                left = bars.left;
                top = bars.top;
                right = bars.right;
                bottom = bars.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft();
                top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(baseLeft + left, baseTop + top, baseRight + right,
                    baseBottom + bottom);
            return insets;
        });
        root.requestApplyInsets();
    }

    public int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, activity.getResources().getDisplayMetrics()));
    }

    public LinearLayout root(String title) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);
        root.setPadding(dp(16), dp(16), dp(16), 0);
        if (!TextUtils.isEmpty(title)) {
            TextView header = text(title, 20, textPrimary);
            header.setPadding(0, 0, 0, dp(12));
            root.addView(header, wrapParams(0, 0));
        }
        return root;
    }

    public LinearLayout column() {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    public Group group(LinearLayout parent) {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackground(rowBackground(KIND_SINGLE));
        container.setClipToOutline(true);
        parent.addView(container, wrapParams(0, 0));
        return new Group(container);
    }

    public View row(int icon, String title, String subtitle) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));
        row.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        row.setBackgroundColor(SURFACE);

        String glyph = icon == ICON_GLOBE ? "\uD83C\uDF10" : icon == ICON_WORDS ? "\u2605" : "\u2022";
        TextView iconView = text(glyph, 20, textSecondary);
        iconView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(32), dp(32));
        iconParams.setMarginEnd(dp(16));
        row.addView(iconView, iconParams);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = text(title, 16, textPrimary);
        TextView subtitleView = text(subtitle, 13, textSecondary);
        texts.addView(titleView);
        texts.addView(subtitleView);
        row.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    public TextView hint(String message) {
        TextView view = text(message, 14, textSecondary);
        view.setLineSpacing(0, 1.15f);
        return view;
    }

    public EditText searchField(String hint) {
        EditText field = new EditText(activity);
        field.setHint(hint);
        field.setSingleLine(true);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        field.setTextColor(textPrimary);
        field.setHintTextColor(textSecondary);
        field.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable background = new GradientDrawable();
        background.setColor(SURFACE);
        background.setCornerRadius(dp(24));
        background.setStroke(dp(1), OUTLINE);
        field.setBackground(background);
        return field;
    }

    public TextView text(String value, int sp, int color) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        return view;
    }

    public static void ellipsize(TextView view) {
        if (view == null) {
            return;
        }
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
    }

    public LinearLayout.LayoutParams wrapParams(int width, int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                width > 0 ? width : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topMarginDp);
        return params;
    }

    public LinearLayout.LayoutParams fillParams() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
    }

    public int dialogTheme() {
        return android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    public void styleDialog(AlertDialog dialog) {
        if (dialog != null) {
            dialog.setOnShowListener(null);
        }
    }

    public GradientDrawable rowBackground(int kind) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(SURFACE);
        float radius = dp(16);
        switch (kind) {
            case KIND_TOP:
                drawable.setCornerRadii(new float[] {radius, radius, radius, radius, 0, 0, 0, 0});
                break;
            case KIND_BOTTOM:
                drawable.setCornerRadii(new float[] {0, 0, 0, 0, radius, radius, radius, radius});
                break;
            case KIND_MIDDLE:
                drawable.setCornerRadius(0);
                break;
            default:
                drawable.setCornerRadius(radius);
                break;
        }
        return drawable;
    }

    public void addScrolling(LinearLayout root, LinearLayout column) {
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.addView(column, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, fillParams());
    }

    public static final class Group {
        private final LinearLayout container;

        private Group(LinearLayout container) {
            this.container = container;
        }

        public void add(View view) {
            container.addView(view, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }
}
