package me.toidicakhia.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import me.toidicakhia.extension.BuildConfig;
import me.toidicakhia.extension.patchesmenu.SettingsRows;
import me.toidicakhia.extension.patchesmenu.SettingsStyle;

/**
 * Full-screen Locket Extra menu, built in the compact card/section style used by
 * hxreborn's patches menu.
 *
 * <p>It is a Dialog rather than an Activity: Locket is a single React Native
 * activity, and a dialog needs no manifest component. The dialog opens over
 * MainActivity from the Locket Extra row in Locket's settings (profile menu).
 */
public final class LocketExtraDialog extends Dialog {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;
    private static final int BACK_ICON_SIZE_SP = 28;

    /** Display name from patches/build.gradle.kts. */
    private static final String BUNDLE_NAME = "toidicakhia's patches";

    private final Activity activity;
    private final SettingsStyle style;
    private final SettingsRows rows;

    public LocketExtraDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.activity = activity;
        this.style = createStyle(activity);
        this.rows = new SettingsRows(activity, style);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(false);
    }

    @Override
    public void show() {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(style.screenBackground);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                );
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsets.CONSUMED;
            });
        }

        root.addView(appBar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                style.dp(SettingsStyle.APP_BAR_HEIGHT_DP)
        ));

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.addView(createContent(), new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));

        setContentView(root);
        styleWindow();
        super.show();
    }

    private View appBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(style.dp(4), 0, style.dp(16), 0);

        TextView back = style.text("\u2190", BACK_ICON_SIZE_SP, style.primaryText, null);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setBackground(style.ripple(SettingsStyle.BACK_TOUCH_TARGET_DP / 2));
        back.setOnClickListener(view -> dismiss());
        bar.addView(back, new LinearLayout.LayoutParams(
                style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP),
                style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP)
        ));

        TextView title = style.text("Locket Extra", 24f, style.primaryText, style.mediumTypeface);
        title.setPadding(style.dp(12), 0, 0, 0);
        SettingsStyle.markHeading(title);
        bar.addView(title);

        return bar;
    }

    private View createContent() {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(
                style.dp(SettingsStyle.SCREEN_INSET_DP),
                0,
                style.dp(SettingsStyle.SCREEN_INSET_DP),
                style.dp(CONTENT_BOTTOM_PADDING_DP)
        );

        // These switches only work when the Unlock Locket Gold patch is part
        // of the APK; hide them instead of exposing dead controls.
        if (LocketSettings.isGoldPatchApplied()) {
            LinearLayout gold = rows.card();
            rows.switchRow(gold, android.R.drawable.btn_star_big_on, "Unlock Locket Gold",
                    "Treats this account as Gold. Applies after refresh/restart.",
                    LocketSettings.isUnlockGold(),
                    enabled -> LocketSettings.setUnlockGold(activity, enabled));
            rows.switchRow(gold, android.R.drawable.ic_menu_manage, "Force feature gates",
                    "Forces feature gates on. Applies after refresh/restart.",
                    LocketSettings.isForceFeatureGates(),
                    enabled -> LocketSettings.setForceFeatureGates(activity, enabled));
            addSection(column, "Gold", gold);
        }

        if (LocketSettings.isFastCameraPatchApplied()) {
            LinearLayout camera = rows.card();
            rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Fast camera shutter",
                    "Uses the current preview frame. Turn off for a full photo with focus, "
                            + "exposure and HDR. Applies after restart.",
                    LocketSettings.isFastCamera(),
                    enabled -> LocketSettings.setFastCamera(activity, enabled));
            addSection(column, "Camera", camera);
        }

        LinearLayout extra = rows.card();
        rows.switchRow(extra, android.R.drawable.ic_media_pause, "Pause Locket Extra",
                "Skips runtime hooks. Applies after refresh/restart.",
                LocketSettings.isPaused(activity),
                paused -> LocketSettings.setPaused(activity, paused));
        addSection(column, "Locket Extra", extra);

        LinearLayout about = rows.card();
        rows.actionRow(about, android.R.drawable.ic_menu_revert, "Reset settings",
                "Clears the menu's saved settings.", this::confirmReset);
        rows.infoRow(about, android.R.drawable.ic_menu_info_details, "App version", appVersion());
        rows.infoRow(about, android.R.drawable.ic_menu_agenda, "Patch bundle",
                BUNDLE_NAME + " " + bundleVersion());
        addSection(column, "About", about);

        return column;
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(rows.sectionHeader(title));
        column.addView(card);
    }

    private void confirmReset() {
        Dialog resetDialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        resetDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        resetDialog.setCanceledOnTouchOutside(true);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
                style.dp(24),
                style.dp(24),
                style.dp(24),
                style.dp(12)
        );
        content.setBackground(style.rounded(style.cardSurface, SettingsStyle.CARD_RADIUS_DP));

        TextView title = style.text("Reset settings", 20f, style.primaryText, style.mediumTypeface);
        SettingsStyle.markHeading(title);
        content.addView(title);

        TextView message = style.text(
                "Clear Locket Extra's saved settings?",
                15f,
                style.secondaryText,
                null
        );
        message.setPadding(0, style.dp(12), 0, style.dp(24));
        content.addView(message);

        LinearLayout actions = new LinearLayout(activity);
        actions.setGravity(Gravity.END);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancel = style.text("Cancel", 14f, style.secondaryText, style.mediumTypeface);
        cancel.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        cancel.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        cancel.setOnClickListener(view -> resetDialog.dismiss());
        actions.addView(cancel);

        TextView reset = style.text("Reset", 14f, style.accent, style.mediumTypeface);
        reset.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        reset.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        reset.setOnClickListener(view -> {
            resetDialog.dismiss();
            LocketSettings.resetToDefaults(activity);
            dismiss();
            View decor = activity.getWindow().getDecorView();
            decor.postDelayed(() -> LocketExtraEntry.show(activity), 150L);
        });
        actions.addView(reset);

        content.addView(actions);
        resetDialog.setContentView(content);
        styleResetDialog(resetDialog);
        resetDialog.show();
    }

    private void styleResetDialog(Dialog dialog) {
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0.6f);
        window.setLayout(
                Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.86f),
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
    }

    private String appVersion() {
        try {
            String version = activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0)
                    .versionName;
            return version == null || version.isEmpty() ? "unknown" : version;
        } catch (PackageManager.NameNotFoundException ignored) {
            return "unknown";
        }
    }

    private String bundleVersion() {
        return BuildConfig.BUNDLE_VERSION.isEmpty() ? "unknown" : BuildConfig.BUNDLE_VERSION;
    }

    @SuppressWarnings("deprecation")
    private void styleWindow() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setBackgroundDrawable(new ColorDrawable(style.screenBackground));
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.setStatusBarColor(style.screenBackground);
        window.setNavigationBarColor(style.screenBackground);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            if (window.getInsetsController() != null) {
                window.getInsetsController().setSystemBarsAppearance(0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } else {
            window.getDecorView().setSystemUiVisibility(0);
        }
    }

    private static SettingsStyle createStyle(Activity activity) {
        Typeface regular = null;
        Typeface medium = null;
        try {
            regular = Typeface.createFromAsset(activity.getAssets(), "fonts/ProximaSoft.otf");
        } catch (RuntimeException ignored) {
            // Fall back to the platform font.
        }
        try {
            medium = Typeface.createFromAsset(activity.getAssets(), "fonts/ProximaSoftMedium.otf");
        } catch (RuntimeException ignored) {
            // Fall back to the platform font.
        }
        if (medium == null) {
            medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        }

        return new SettingsStyle(
                activity,
                true,
                Color.BLACK,
                0xFF1C1C1E,
                0x33FFFFFF,
                0xFFFFFFFF,
                0xB3FFFFFF,
                0xFFE8B84B,
                regular,
                medium
        );
    }
}
