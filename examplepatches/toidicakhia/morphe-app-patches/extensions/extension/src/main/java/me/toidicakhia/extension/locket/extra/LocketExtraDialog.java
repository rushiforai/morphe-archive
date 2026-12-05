package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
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
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import me.toidicakhia.extension.BuildConfig;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.privacy.LocketTelemetry;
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
    private static final String DONATION_URL = "https://ko-fi.com/toidicakhia";

    private final Activity activity;
    private final SettingsStyle style;
    private final SettingsRows rows;
    private ScrollView contentScroll;
    private LinearLayout photoQualityRow;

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
        contentScroll = scroll;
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

        if (LocketSettings.isFastCameraPatchApplied()
                || LocketSettings.isBackCameraPatchApplied()
                || LocketSettings.isRecordVideoPatchApplied()
                || LocketSettings.isPhotoQualityPatchApplied()) {
            LinearLayout camera = rows.card();
            if (LocketSettings.isBackCameraPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera,
                        "Default to back camera",
                        "Starts the camera with the rear lens. Turn off to start with the "
                                + "front camera. Applies after restart.",
                        LocketSettings.isBackCameraDefault(),
                        enabled -> LocketSettings.setBackCameraDefault(activity, enabled));
            }
            if (LocketSettings.isFastCameraPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Fast camera shutter",
                        "Uses the current preview frame. Turn off for a full photo with focus, "
                                + "exposure and HDR. Applies after restart.",
                        LocketSettings.isFastCamera(),
                        enabled -> LocketSettings.setFastCamera(activity, enabled));
            }
            if (LocketSettings.isRecordVideoPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_slideshow, "Record video",
                        "Shows the video camera mode and records up to 60 seconds with audio. "
                                + "Applies after restart.",
                        LocketSettings.isRecordVideoEnabled(),
                        enabled -> LocketSettings.setRecordVideo(activity, enabled));
            }
            if (LocketSettings.isPhotoQualityPatchApplied()) {
                photoQualityRow = rows.actionRow(camera, android.R.drawable.ic_menu_gallery,
                        "JPEG quality",
                        photoQualityDescription(LocketSettings.getPhotoQualityPercent()),
                        this::showPhotoQualityDialog);
            }
            addSection(column, "Camera", camera);
        }

        if (LocketSettings.isUnsendMessagePatchApplied()) {
            LinearLayout chat = rows.card();
            rows.switchRow(chat, android.R.drawable.ic_menu_send, "Unsend message",
                    "Shows Undo Send for your own chat messages within 24 hours. "
                            + "Turn off to hide it. Applies after restart.",
                    LocketSettings.isUnsendMessageEnabled(),
                    enabled -> LocketSettings.setUnsendMessageEnabled(activity, enabled));
            addSection(column, "Chat", chat);
        }

        if (LocketSettings.isHistoryAdsPatchApplied()
                || LocketSettings.isTelemetryPatchApplied()) {
            LinearLayout privacy = rows.card();
            if (LocketSettings.isHistoryAdsPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_recent_history,
                        "Disable History ads",
                        "Hides sponsored cards in History. Turn off to allow ads. " +
                                "Applies after restart.",
                        LocketSettings.isHistoryAdsDisabled(activity),
                        disabled -> LocketSettings.setHistoryAdsDisabled(activity, disabled));
            }
            if (LocketSettings.isTelemetryPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_view, "Disable telemetry",
                        "Stops Firebase, Sentry, AppsFlyer and Amplitude analytics. " +
                                "Firebase applies immediately; other SDKs after restart.",
                        LocketSettings.isTelemetryDisabled(activity), disabled -> {
                            LocketSettings.setTelemetryDisabled(activity, disabled);
                            LocketTelemetry.apply(activity);
                        });
            }
            addSection(column, "Privacy", privacy);
        }

        LinearLayout extra = rows.card();
        rows.switchRow(extra, android.R.drawable.ic_media_pause, "Pause Locket Extra",
                "Skips runtime hooks. Applies after refresh/restart.",
                LocketSettings.isPaused(activity),
                paused -> LocketSettings.setPaused(activity, paused));
        rows.actionRow(extra, android.R.drawable.ic_menu_rotate, "Restart Locket",
                "Closes and reopens Locket so changed settings take effect.",
                this::restartLocket);
        addSection(column, "Locket Extra", extra);

        LinearLayout about = rows.card();
        rows.actionRow(about, android.R.drawable.ic_menu_revert, "Reset settings",
                "Clears the menu's saved settings.", this::confirmReset);
        rows.infoRow(about, android.R.drawable.ic_menu_info_details, "App version", appVersion());
        rows.infoRow(about, android.R.drawable.ic_menu_agenda, "Patch bundle",
                BUNDLE_NAME + " " + bundleVersion());
        rows.actionRow(about, android.R.drawable.ic_menu_share, "Donate",
                "Supports development via Ko-fi. Opens in your browser.",
                this::openDonationLink);
        addSection(column, "About", about);

        return column;
    }

    /** Rebuilds the rows in place, so resetting does not flash Locket's settings. */
    private void refreshContent() {
        if (contentScroll == null) {
            return;
        }
        contentScroll.removeAllViews();
        contentScroll.addView(createContent(), new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
    }

    private static String photoQualityDescription(int percent) {
        return percent + "%. Full-photo quality; lower is smaller and faster.";
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(rows.sectionHeader(title));
        column.addView(card);
    }

    /**
     * Relaunches Locket in a fresh process. The launcher intent is submitted
     * before this process exits, so the system starts the new process for it.
     */
    private void restartLocket() {
        if (!LocketSettings.flush(activity)) {
            Toast.makeText(activity, "Couldn't save settings. Try again.", Toast.LENGTH_SHORT)
                    .show();
            return;
        }

        Intent launch = activity.getPackageManager()
                .getLaunchIntentForPackage(activity.getPackageName());
        if (launch == null) {
            Toast.makeText(activity, "Couldn't restart Locket.", Toast.LENGTH_SHORT).show();
            return;
        }

        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        dismiss();
        activity.startActivity(launch);
        activity.finishAffinity();
        Runtime.getRuntime().exit(0);
    }

    private void openDonationLink() {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DONATION_URL)));
        } catch (ActivityNotFoundException ignored) {
            Toast.makeText(activity, "Couldn't open the donation link.", Toast.LENGTH_SHORT)
                    .show();
        }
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
            refreshContent();
        });
        actions.addView(reset);

        content.addView(actions);
        resetDialog.setContentView(content);
        styleDialog(resetDialog);
        resetDialog.show();
    }

    private void showPhotoQualityDialog() {
        int current = LocketSettings.getPhotoQualityPercent();

        Dialog qualityDialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        qualityDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        qualityDialog.setCanceledOnTouchOutside(true);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
                style.dp(24),
                style.dp(24),
                style.dp(24),
                style.dp(12)
        );
        content.setBackground(style.rounded(style.cardSurface, SettingsStyle.CARD_RADIUS_DP));

        TextView title = style.text("JPEG quality", 20f, style.primaryText, style.mediumTypeface);
        SettingsStyle.markHeading(title);
        content.addView(title);

        TextView value = style.text(
                current + "%",
                32f,
                style.accent,
                style.mediumTypeface
        );
        value.setPadding(0, style.dp(16), 0, style.dp(4));
        content.addView(value);

        SeekBar seek = new SeekBar(activity);
        seek.setProgressTintList(ColorStateList.valueOf(style.accent));
        seek.setThumbTintList(ColorStateList.valueOf(style.accent));
        seek.setMax(LocketSettings.MAX_PHOTO_QUALITY - LocketSettings.MIN_PHOTO_QUALITY);
        seek.setProgress(current - LocketSettings.MIN_PHOTO_QUALITY);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                value.setText((LocketSettings.MIN_PHOTO_QUALITY + progress) + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        content.addView(seek, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView hint = style.text(
                "Lower quality makes full photos smaller and faster to save. "
                        + "Higher quality keeps more detail. Applies when the camera opens next.",
                14f,
                style.secondaryText,
                null
        );
        hint.setPadding(0, style.dp(4), 0, style.dp(20));
        content.addView(hint);

        LinearLayout actions = new LinearLayout(activity);
        actions.setGravity(Gravity.END);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancel = style.text("Cancel", 14f, style.secondaryText, style.mediumTypeface);
        cancel.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        cancel.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        cancel.setOnClickListener(view -> qualityDialog.dismiss());
        actions.addView(cancel);

        TextView save = style.text("Save", 14f, style.accent, style.mediumTypeface);
        save.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        save.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        save.setOnClickListener(view -> {
            int percent = LocketSettings.MIN_PHOTO_QUALITY + seek.getProgress();
            LocketSettings.setPhotoQualityPercent(activity, percent);
            rows.setDescription(photoQualityRow, photoQualityDescription(percent));
            qualityDialog.dismiss();
        });
        actions.addView(save);

        content.addView(actions);
        qualityDialog.setContentView(content);
        styleDialog(qualityDialog);
        qualityDialog.show();
    }

    private void styleDialog(Dialog dialog) {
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
