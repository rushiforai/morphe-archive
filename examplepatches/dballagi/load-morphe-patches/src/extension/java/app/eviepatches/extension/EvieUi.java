package app.eviepatches.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.os.Build;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class EvieUi {
    private EvieUi() {}

    public static void transparentSystemBars(Activity activity) {
        Window window = activity.getWindow();
        // Initial attachment can overwrite window attributes; apply them on the next UI turn.
        window.getDecorView().post(() -> {
            window.setStatusBarColor(0);
            window.setNavigationBarColor(0);
            if (Build.VERSION.SDK_INT >= 29) {
                window.setStatusBarContrastEnforced(false);
                window.setNavigationBarContrastEnforced(false);
            }
            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams attributes = window.getAttributes();
                attributes.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= 30
                        ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                        : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                window.setAttributes(attributes);
            }
        });
    }

    public static void dockBackground(Activity activity) {
        // DeviceProfile's legacy display-height offsets can place the dock background over navigation.
        activity.getWindow().getDecorView().post(() -> {
            View dock = activity.findViewById(EvieAppearance.id(activity, "hotseat"));
            View background = activity.findViewById(EvieAppearance.id(activity, "hotseat_bg"));
            background.setLayoutParams(new FrameLayout.LayoutParams((FrameLayout.LayoutParams) dock.getLayoutParams()));
            ((ViewGroup) background.getParent()).setClipToPadding(true);
        });
    }

    public static void drawerInsets(View root) {
        Activity activity = EvieAppearance.activity(root.getContext());
        // Settings embeds the same fragment as a preview, without a launcher drawer container.
        if (!activity.getClass().getName().equals("com.voxel.launcher3.Launcher")) return;
        root.post(() -> {
            View container = activity.findViewById(EvieAppearance.id(root.getContext(), "all_apps_container"));
            ViewGroup list = root.findViewById(EvieAppearance.id(root.getContext(), "fastscroll_list"));
            ViewGroup grid = root.findViewById(EvieAppearance.id(root.getContext(), "scrollbar_list"));
            int listBottom = list.getPaddingBottom();
            int gridBottom = grid.getPaddingBottom();
            list.setClipToPadding(false);
            grid.setClipToPadding(false);
            java.util.function.IntConsumer apply = bottom -> {
                if (list.getPaddingBottom() != listBottom + bottom) {
                    list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), listBottom + bottom);
                }
                if (grid.getPaddingBottom() != gridBottom + bottom) {
                    grid.setPadding(grid.getPaddingLeft(), grid.getPaddingTop(), grid.getPaddingRight(), gridBottom + bottom);
                }
            };
            container.setOnApplyWindowInsetsListener((view, insets) -> {
                android.view.WindowInsets remaining = view.onApplyWindowInsets(insets);
                android.view.WindowInsets window = view.getRootWindowInsets();
                apply.accept(Math.max(navigationBottom(insets), window == null ? 0 : navigationBottom(window)));
                return remaining;
            });
            android.view.WindowInsets initial = container.getRootWindowInsets();
            if (initial != null) apply.accept(navigationBottom(initial));
            root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                android.view.WindowInsets window = root.getRootWindowInsets();
                if (window != null) {
                    int bottom = navigationBottom(window);
                    apply.accept(bottom);
                }
            });
            container.requestApplyInsets();
        });
    }

    private static int navigationBottom(android.view.WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= 30) {
            return insets.getInsetsIgnoringVisibility(android.view.WindowInsets.Type.navigationBars()).bottom;
        }
        return Math.max(insets.getSystemWindowInsetBottom(), insets.getStableInsetBottom());
    }

    public static View backupView(LayoutInflater inflater) {
        Context context = inflater.getContext();
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(context, 24);
        layout.setPadding(padding, padding, padding, padding);
        layout.addView(backupText(context, "Keep your setup safe", 22, false));
        TextView introduction = backupText(context, "Keep a copy of your Evie layout and settings.", 14, true);
        LinearLayout.LayoutParams introductionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        introductionParams.setMargins(0, dp(context, 8), 0, dp(context, 24));
        layout.addView(introduction, introductionParams);
        layout.addView(backupAction(context, "Create backup",
                "Save a ZIP to a folder or storage provider.", android.R.drawable.ic_menu_save,
                EvieBackupActivity.EXPORT));
        View divider = new View(context);
        divider.setBackgroundColor(introduction.getCurrentTextColor());
        divider.setAlpha(0.2f);
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 1));
        dividerParams.setMarginStart(dp(context, 44));
        layout.addView(divider, dividerParams);
        layout.addView(backupAction(context, "Restore backup",
                "Choose a ZIP created by this patch.", android.R.drawable.ic_menu_revert,
                EvieBackupActivity.IMPORT));
        TextView heading = backupText(context, "Good to know", 14, false);
        heading.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headingParams.setMargins(0, dp(context, 24), 0, dp(context, 8));
        layout.addView(heading, headingParams);
        layout.addView(backupText(context, "Restoring replaces your current layout and settings. "
                + "A recovery snapshot is kept privately on this device.", 14, true));
        TextView legacy = backupText(context, "Legacy Google Drive backups cannot be imported.", 14, true);
        LinearLayout.LayoutParams legacyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        legacyParams.setMargins(0, dp(context, 12), 0, 0);
        layout.addView(legacy, legacyParams);
        scroll.addView(layout);
        return scroll;
    }

    private static TextView backupText(Context context, String value, int size, boolean secondary) {
        TextView text = new TextView(context);
        text.setText(value);
        EvieAppearance.text(text, size, secondary);
        text.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        text.setLineSpacing(dp(context, 2), 1);
        return text;
    }

    private static View backupAction(Context context, String title, String description, int icon, String action) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 80));
        row.setPadding(0, dp(context, 16), 0, dp(context, 16));
        TypedArray background = context.obtainStyledAttributes(new int[] {android.R.attr.selectableItemBackground});
        try {
            row.setBackground(background.getDrawable(0));
        } finally {
            background.recycle();
        }
        row.setFocusable(true);
        row.setContentDescription(title + ". " + description);
        row.setOnClickListener(view -> context.startActivity(
                new Intent(context, EvieBackupActivity.class).setAction(action)));
        TextView label = backupText(context, title, 16, false);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        ImageView image = new ImageView(context);
        image.setImageResource(icon);
        image.setColorFilter(label.getCurrentTextColor(), PorterDuff.Mode.SRC_IN);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(dp(context, 24), dp(context, 24));
        imageParams.setMarginEnd(dp(context, 20));
        row.addView(image, imageParams);
        LinearLayout text = new LinearLayout(context);
        text.setOrientation(LinearLayout.VERTICAL);
        text.addView(label);
        TextView detail = backupText(context, description, 14, true);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailParams.setMargins(0, dp(context, 4), 0, 0);
        text.addView(detail, detailParams);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return row;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
