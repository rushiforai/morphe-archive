package app.voidhack.extension.applemusic.appearance;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.text.LineBreakConfig;
import android.os.Build;
import android.text.Layout;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.voidhack.extension.applemusic.predictiveback.PredictiveBack;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class SettingsPage {
    public final Activity activity;
    public final Dialog dialog;
    protected final LinearLayout root;
    public final int background;
    public final int primary;
    public final int secondary;
    public final int accent;
    public final int cardFill;
    public final int separator;
    public final int systemGray;
    final Typeface regular;
    private final Typeface semibold;

    public SettingsPage(Activity activity, String title, String backLabel) {
        this(activity);
        FrameLayout toolbar = new FrameLayout(activity);
        TextView heading = text(title, 17, true, primary);
        heading.setGravity(Gravity.CENTER);
        heading.setSingleLine(true);
        heading.setEllipsize(TextUtils.TruncateAt.END);
        FrameLayout.LayoutParams headingParams = new FrameLayout.LayoutParams(-1, -1);
        headingParams.setMargins(dp(56), 0, dp(56), 0);
        toolbar.addView(heading, headingParams);

        ImageButton back = new ImageButton(activity);
        int backIcon = resourceId("drawable", "sf_chevron_backward_monochrome_medium_medium");
        if (backIcon != 0) {
            back.setImageResource(backIcon);
            back.setImageTintList(ColorStateList.valueOf(accent));
        }
        back.setBackground(ripple(null));
        back.setContentDescription(backLabel);
        back.setOnClickListener(v -> PredictiveBack.close(dialog, dialog::dismiss));
        toolbar.addView(back, new FrameLayout.LayoutParams(dp(52), -1, Gravity.START));
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(52)));
        root.addView(separator(), new LinearLayout.LayoutParams(-1, 1));
    }

    protected SettingsPage(Activity activity) {
        this.activity = activity;
        this.background = resolveColor("background_color", 0xFF1C1C1E);
        this.primary = resolveColor("label_color", Color.WHITE);
        this.secondary = resolveColor("secondary_label_color", 0xFFAEAEB2);
        this.accent = resolveColor("key_color", 0xFFFA2D48);
        this.cardFill = resolveColor("tertiary_fill_color", 0xFF2C2C2E);
        this.separator = resolveColor("separator_color", 0x338E8E93);
        this.systemGray = resolveColor("system_gray", 0xFF8E8E93);
        this.regular = resolveFont("regular", Typeface.DEFAULT);
        this.semibold = resolveFont("semibold", Typeface.DEFAULT_BOLD);

        int themeId = resourceId("style", "AppTheme.FullScreenDialog");
        this.dialog = themeId != 0 ? new Dialog(activity, themeId) : new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);
        if (Build.VERSION.SDK_INT >= 29) root.setForceDarkAllowed(false);
        if (Build.VERSION.SDK_INT >= 30) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets safe = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime()
                );
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return insets;
            });
        }

        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(background));
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS
                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR);
            if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(false);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(background);
        }
        PredictiveBack.prepare(dialog);
        dialog.show();
        if (window != null) {
            window.setLayout(-1, -1);
            if (Build.VERSION.SDK_INT >= 30 && window.getInsetsController() != null) {
                boolean light = Color.luminance(background) > 0.5;
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                window.getInsetsController().setSystemBarsAppearance(light ? mask : 0, mask);
            } else if (Build.VERSION.SDK_INT < 30) {
                int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) mask |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                View decor = window.getDecorView();
                boolean light = Color.luminance(background) > 0.5;
                int flags = decor.getSystemUiVisibility();
                decor.setSystemUiVisibility(light ? flags | mask : flags & ~mask);
            }
        }
        root.requestApplyInsets();
        PredictiveBack.attach(dialog, root);
    }

    public LinearLayout createScrollBody() {
        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(12), dp(20), dp(24));
        scroll.addView(content, new FrameLayout.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        return content;
    }

    public LinearLayout card() {
        LinearLayout ll = new LinearLayout(activity);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setBackground(round(cardFill, 12));
        ll.setPadding(dp(16), dp(12), dp(16), dp(12));
        return ll;
    }

    public LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(8), 0, dp(4));
        return lp;
    }

    public LinearLayout.LayoutParams sepParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 1);
        lp.setMargins(0, dp(10), 0, dp(10));
        return lp;
    }

    public TextView sectionHeader(String label) {
        // Màn hình Settings gốc viết hoa và dãn chữ cho tiêu đề nhóm (LIBRARY, AUDIO).
        TextView tv = text(label.toUpperCase(activity.getResources().getConfiguration().getLocales().get(0)), 13, false, secondary);
        tv.setLetterSpacing(0.07f);
        tv.setPadding(dp(4), dp(16), dp(4), dp(4));
        tv.setContentDescription(label);
        tv.setAccessibilityHeading(true);
        return tv;
    }

    /** Ghi chú nhỏ màu xám dưới một nhóm, giống chú thích cuối nhóm của màn hình Settings. */
    public TextView sectionFooter(String label) {
        TextView tv = text(label, 13, false, secondary);
        tv.setLineSpacing(0, 1.1f);
        tv.setPadding(dp(16), dp(8), dp(16), dp(8));
        return tv;
    }

    public LinearLayout addListGroup(LinearLayout body) {
        LinearLayout group = card();
        group.setPadding(dp(20), 0, dp(20), 0);
        if ((activity.getResources().getConfiguration().uiMode & 48) != 32) group.setBackground(round(0xFFF3F2F7, 12));
        body.addView(group, cardParams());
        return group;
    }

    protected void separateRows(LinearLayout group) {
        if (group.getChildCount() > 0) group.addView(separator(), new LinearLayout.LayoutParams(-1, 1));
    }

    public void addActionRow(LinearLayout parent, String title, String summary, Runnable onClick) {
        addActionRow(parent, title, summary, null, onClick);
    }

    protected void addActionRow(LinearLayout parent, String title, String summary, Drawable linkIcon, Runnable onClick) {
        separateRows(parent);
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(66));
        row.setPaddingRelative(0, dp(15), 0, dp(15));
        row.setBackground(ripple(null));
        row.setFocusable(true);
        row.setOnClickListener(v -> onClick.run());

        if (linkIcon != null) {
            ImageView icon = new ImageView(activity);
            icon.setImageDrawable(linkIcon);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(30), dp(30));
            params.setMarginEnd(dp(14));
            row.addView(icon, params);
        }
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(title, 18, false, primary));
        if (!TextUtils.isEmpty(summary)) {
            TextView detail = text(summary, 13, false, secondary);
            detail.setPadding(0, dp(3), 0, 0);
            detail.setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED);
            if (Build.VERSION.SDK_INT >= 33) {
                detail.setLineBreakWordStyle(LineBreakConfig.LINE_BREAK_WORD_STYLE_PHRASE);
            }
            labels.addView(detail);
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));
        boolean rtl = activity.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        TextView chevron = linkIcon == null ? text(rtl ? "‹" : "›", 22, false, secondary)
                : text("↗︎", 17, false, secondary);
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        chevron.setPaddingRelative(dp(12), 0, 0, 0);
        row.addView(chevron);
        parent.addView(row);
    }

    public AppleToggle addSwitchRow(LinearLayout parent, String title, String summary, boolean checked, Consumer<Boolean> onChanged) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(title, 18, false, primary));
        if (summary != null && !summary.isEmpty()) {
            TextView sum = text(summary, 13, false, secondary);
            sum.setPadding(0, dp(3), dp(12), 0);
            sum.setLineSpacing(dp(2), 1f);
            labels.addView(sum);
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));

        AppleToggle sw = new AppleToggle(activity, accent, systemGray);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener((b, isChecked) -> onChanged.accept(isChecked));
        sw.setContentDescription(title);
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        parent.addView(row);
        return sw;
    }

    public View addRadioRow(LinearLayout parent, String title, String summary, boolean selected, Runnable onSelect) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(ripple(null));
        row.setPadding(0, dp(4), 0, dp(4));

        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(title, 18, selected, selected ? accent : primary));
        if (summary != null && !summary.isEmpty()) {
            TextView sum = text(summary, 13, false, secondary);
            sum.setPadding(0, dp(3), dp(12), 0);
            sum.setLineSpacing(dp(2), 1f);
            labels.addView(sum);
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView check = text(selected ? "✓" : "", 18, true, accent);
        check.setMinWidth(dp(24));
        check.setGravity(Gravity.END);
        row.addView(check);

        row.setSelected(selected);
        row.setOnClickListener(v -> onSelect.run());
        parent.addView(row);
        return row;
    }

    public void addSegments(LinearLayout parent, int[] values, String[] labels, int current,
                            IntConsumer onChange) {
        LinearLayout controls = new LinearLayout(activity);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(0, dp(10), 0, dp(2));

        for (int i = 0; i < values.length; i++) {
            final int v = values[i];
            boolean active = (v == current);
            TextView btn = text(labels[i], 13, true, active ? MaterialYouAccent.foregroundOnAccent(activity, accent) : primary);
            btn.setGravity(Gravity.CENTER);
            btn.setBackground(ripple(round(active ? accent : ((primary & 0x00FFFFFF) | 0x1A000000), 8)));
            btn.setSelected(active);
            btn.setClickable(true);
            btn.setFocusable(true);
            btn.setOnClickListener(view -> onChange.accept(v));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(34), 1f);
            p.setMarginStart(i == 0 ? 0 : dp(6));
            controls.addView(btn, p);
        }
        parent.addView(controls);
    }

    public TextView text(String value, int sp, boolean bold, int color) {
        TextView tv = new TextView(activity);
        tv.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        tv.setTypeface(bold ? semibold : regular);
        tv.setIncludeFontPadding(false);
        tv.setLetterSpacing(0.01f);
        return tv;
    }

    public View separator() {
        View v = new View(activity);
        v.setBackgroundColor(separator);
        return v;
    }

    public GradientDrawable round(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    public RippleDrawable ripple(Drawable content) {
        return new RippleDrawable(
                ColorStateList.valueOf((primary & 0x00FFFFFF) | 0x18000000),
                content,
                new ColorDrawable(Color.WHITE)
        );
    }

    public int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    final int resourceId(String type, String name) {
        return activity.getResources().getIdentifier(name, type, activity.getPackageName());
    }

    final int resolveColor(String name, int fallback) {
        return resolveColor(activity, name, fallback);
    }

    public static int resolveColor(Activity activity, String name, int fallback) {
        int resId = activity.getResources().getIdentifier(name, "color", activity.getPackageName());
        if (resId == 0) return fallback;
        try {
            int color = activity.getColor(resId);
            return "key_color".equals(name) ? MaterialYouAccent.custom(activity, color) : color;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private Typeface resolveFont(String name, Typeface fallback) {
        int resId = resourceId("font", name);
        if (resId == 0 || Build.VERSION.SDK_INT < 26) return fallback;
        try {
            return activity.getResources().getFont(resId);
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }
}
