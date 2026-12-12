package app.voidhack.extension.discord.translation;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

final class TranslationSheet {
    static final String LANGUAGE_ICON = "languageicon";
    private static final String ICON_PREFIX = "design_components_icon_native_redesign_generated_images_";
    final Context context;
    final LinearLayout content;
    final LinearLayout actions;
    final int surface;
    final int text;
    final int muted;
    final int accent;
    final int secondary;
    final int border;
    final int input;
    private final Dialog dialog;
    private final FrameLayout sheet;
    private final Typeface normal;
    private final Typeface semibold;
    private Runnable dismissAction;

    TranslationSheet(Activity activity, String title, String closeLabel) {
        String theme = discordTheme().toLowerCase(Locale.ROOT);
        boolean light = "light".equals(theme);
        String neutralSurface;
        switch (theme) {
            case "light": neutralSurface = "neutral_1"; break;
            case "ash": neutralSurface = "neutral_65"; break;
            case "onyx": neutralSurface = "neutral_88"; break;
            default: neutralSurface = "neutral_76"; break;
        }
        surface = color(activity, neutralSurface);
        text = color(activity, light ? "neutral_92" : "neutral_4");
        muted = color(activity, light ? "neutral_47" : "neutral_17");
        accent = color(activity, "brand_560");
        secondary = color(activity, "control_secondary_background_default_" + theme);
        border = color(activity, "border_subtle_" + theme);
        input = color(activity, "input_background_default_" + theme);
        normal = Typeface.createFromAsset(activity.getAssets(), "fonts/ggsans-Normal.ttf");
        semibold = Typeface.createFromAsset(activity.getAssets(), "fonts/ggsans-Semibold.ttf");

        dialog = new Dialog(activity, resource(activity, "style", "Theme.Design.Light.BottomSheetDialog"));
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        context = dialog.getContext();
        View frame = dialog.getLayoutInflater().inflate(resource(context, "layout", "design_bottom_sheet_dialog"), null);
        sheet = frame.findViewById(resource(context, "id", "design_bottom_sheet"));
        frame.findViewById(resource(context, "id", "touch_outside")).setOnClickListener(view -> dialog.dismiss());
        sheet.setBackgroundColor(Color.TRANSPARENT);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0.55f);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        window.setNavigationBarColor(surface);
        if (light) window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        LinearLayout root = column();
        GradientDrawable top = new GradientDrawable();
        float corner = dp(24);
        top.setColor(surface);
        top.setCornerRadii(new float[]{corner, corner, corner, corner, 0, 0, 0, 0});
        root.setBackground(top);
        root.setPadding(dp(16), dp(8), dp(16), dp(16));
        sheet.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View handle = new View(context);
        handle.setBackground(rounded(muted, 2));
        LinearLayout.LayoutParams handleLayout = new LinearLayout.LayoutParams(dp(32), dp(4));
        handleLayout.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(handle, handleLayout);

        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = label(title, 20, text, true);
        if (Build.VERSION.SDK_INT >= 28) heading.setAccessibilityHeading(true);
        header.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        ImageButton close = new ImageButton(context);
        setIcon(close, "xsmallicon", muted);
        close.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        close.setPadding(dp(12), dp(12), dp(12), dp(12));
        close.setBackground(ripple(Color.TRANSPARENT, 20));
        close.setContentDescription(closeLabel);
        close.setOnClickListener(view -> dialog.dismiss());
        header.addView(close, new LinearLayout.LayoutParams(dp(44), dp(44)));
        root.addView(header);

        content = column();
        ScrollView scroll = new ScrollView(context);
        scroll.setNestedScrollingEnabled(true);
        scroll.setFillViewport(false);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, -2, 1));
        actions = new LinearLayout(context);
        actions.setVisibility(View.GONE);
        LinearLayout.LayoutParams actionsLayout = new LinearLayout.LayoutParams(-1, -2);
        actionsLayout.topMargin = dp(12);
        root.addView(actions, actionsLayout);

        dialog.setContentView(frame);
        configureNativeSheet(sheet, new DismissOnHidden(dialog));
        dialog.setOnDismissListener(ignored -> {
            if (dismissAction != null) dismissAction.run();
        });
    }

    void show() {
        dialog.show();
        dialog.getWindow().setLayout(-1, -1);
    }

    boolean isShowing() {
        return dialog.isShowing();
    }

    void dismiss() {
        dialog.dismiss();
    }

    void onDismiss(Runnable action) {
        dismissAction = action;
    }

    Button action(String title, boolean primary, Runnable onClick) {
        Button button = new Button(context);
        button.setAllCaps(false);
        button.setText(title);
        button.setTypeface(semibold);
        button.setTextSize(16);
        button.setTextColor(primary ? Color.WHITE : text);
        button.setBackgroundTintList(null);
        button.setBackground(ripple(primary ? accent : secondary, 12));
        button.setStateListAnimator(null);
        button.setMinHeight(dp(48));
        button.setPadding(dp(10), dp(8), dp(10), dp(8));
        if (onClick != null) button.setOnClickListener(view -> onClick.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, primary ? 1.25f : 1f);
        if (actions.getChildCount() != 0) params.setMarginStart(dp(8));
        actions.addView(button, params);
        actions.setVisibility(View.VISIBLE);
        return button;
    }

    TextView label(String value, int size, int color, boolean strong) {
        TextView label = new TextView(context);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setTypeface(strong ? semibold : normal);
        return label;
    }

    LinearLayout column() {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    int dp(int value) {
        return Math.round(context.getResources().getDisplayMetrics().density * value);
    }

    GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    RippleDrawable ripple(int background, int radius) {
        return new RippleDrawable(ColorStateList.valueOf(border), rounded(background, radius), rounded(Color.WHITE, radius));
    }

    static void setIcon(ImageView icon, String name, int color) {
        icon.setImageResource(resource(icon.getContext(), "drawable", ICON_PREFIX + name));
        icon.setImageTintList(ColorStateList.valueOf(color));
    }

    private static int color(Context context, String name) {
        return context.getColor(resource(context, "color", name));
    }

    private static int resource(Context context, String type, String name) {
        return context.getResources().getIdentifier(name, type, "com.discord");
    }

    // Replaced by the patch with calls into the targeted Discord build.
    private static String discordTheme() { return "DARK"; }

    private static void configureNativeSheet(View sheet, DismissOnHidden callback) {}

    // The patch makes this class extend the host BottomSheetBehavior callback.
    private static final class DismissOnHidden {
        private final Dialog dialog;

        DismissOnHidden(Dialog dialog) {
            this.dialog = dialog;
        }

        public void b(View sheet, float slideOffset) {}

        public void c(View sheet, int state) {
            if (state == 5) dialog.dismiss();
        }
    }
}
