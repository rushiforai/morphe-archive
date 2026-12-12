package me.toidicakhia.extension.locket.extra;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import me.toidicakhia.extension.BuildConfig;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.debug.LocketUploadDebug;
import me.toidicakhia.extension.locket.friends.LocketCelebFinder;
import me.toidicakhia.extension.locket.privacy.LocketHideFromRecents;
import me.toidicakhia.extension.locket.privacy.LocketScreenshotPrivacy;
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
    private static final float FALLBACK_BACK_ICON_SIZE_SP = 28f;

    /** Display name from patches/build.gradle.kts. */
    private static final String BUNDLE_NAME = "toidicakhia's patches";
    private static final String DONATION_URL = "https://ko-fi.com/toidicakhia";

    private final Activity activity;
    private final SettingsStyle style;
    private final SettingsRows rows;
    private ScrollView contentScroll;
    private LinearLayout photoQualityRow;
    private LinearLayout videoQualityRow;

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
            ModernSystemBars.applyInsets(root);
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

        View back = backButton();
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

    /**
     * Uses Locket's own Material back vector so the arrow matches the native
     * screens, falling back to the old glyph only if the drawable is missing.
     */
    private View backButton() {
        int iconId = activity.getResources().getIdentifier(
                "ic_arrow_back_24", "drawable", activity.getPackageName());
        Drawable icon = style.icon(iconId, style.primaryText);
        if (icon != null) {
            ImageView view = new ImageView(activity);
            view.setImageDrawable(icon);
            view.setScaleType(ImageView.ScaleType.CENTER);
            view.setClickable(true);
            view.setFocusable(true);
            return view;
        }

        TextView view = style.text(
                "\u2190", FALLBACK_BACK_ICON_SIZE_SP, style.primaryText, null);
        view.setGravity(Gravity.CENTER);
        view.setClickable(true);
        view.setFocusable(true);
        return view;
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

        if (LocketSettings.isCustomFontPatchApplied()
                || LocketSettings.isDisableHapticsPatchApplied()
                || LocketSettings.isHighRefreshRatePatchApplied()
                || LocketSettings.isHideClutterPatchApplied()) {
            LinearLayout appearance = rows.card();
            if (LocketSettings.isCustomFontPatchApplied()) {
                rows.actionRow(appearance, android.R.drawable.ic_menu_edit, "Font",
                        fontDescription(LocketSettings.getCustomFont()), this::showFontDialog);
            }
            if (LocketSettings.isDisableHapticsPatchApplied()) {
                rows.switchRow(appearance, android.R.drawable.ic_menu_manage, "Disable haptic feedback",
                        "Turns off vibration feedback on taps and gestures. Applies after restart.",
                        LocketSettings.isDisableHapticsEnabled(),
                        enabled -> LocketSettings.setDisableHapticsEnabled(activity, enabled));
            }
            if (LocketSettings.isHighRefreshRatePatchApplied()) {
                rows.switchRow(appearance, android.R.drawable.ic_menu_manage, "High refresh rate (120Hz)",
                        "Uses the highest display refresh rate while Locket is open. Applies after restart.",
                        LocketSettings.isHighRefreshRateEnabled(),
                        enabled -> LocketSettings.setHighRefreshRateEnabled(activity, enabled));
            }
            if (LocketSettings.isHideClutterPatchApplied()) {
                rows.switchRow(appearance, android.R.drawable.ic_menu_view, "Hide UI clutter",
                        "Hides Gold upsell prompts and History friend-suggestion cards. " +
                                "Applies after restart.",
                        LocketSettings.isHideUiClutterEnabled(),
                        enabled -> LocketSettings.setHideUiClutterEnabled(activity, enabled));
            }
            addSection(column, "Appearance", appearance);
        }

        if (LocketSettings.isFastCameraPatchApplied()
                || LocketSettings.isBackCameraPatchApplied()
                || LocketSettings.isRecordVideoPatchApplied()
                || LocketSettings.isPhotoQualityPatchApplied()
                || LocketSettings.isMirrorFrontPatchApplied()
                || LocketSettings.isKeepScreenAwakePatchApplied()
                || LocketSettings.isCameraBrightnessBoostPatchApplied()
                || LocketSettings.isCameraGridOverlayPatchApplied()
                || LocketSettings.isRemoveShareWatermarksPatchApplied()) {
            LinearLayout camera = rows.card();
            if (LocketSettings.isMirrorFrontPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Mirror front camera",
                        "Mirrors the front preview and photo. Turn off to keep the camera "
                                + "unmirrored. Applies after restart.",
                        LocketSettings.isMirrorFrontEnabled(),
                        enabled -> LocketSettings.setMirrorFrontEnabled(activity, enabled));
            }            if (LocketSettings.isBackCameraPatchApplied()) {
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
                videoQualityRow = rows.actionRow(camera, android.R.drawable.ic_media_play,
                        "Video quality",
                        videoQualityDescription(LocketSettings.getVideoBitrateKbps()),
                        this::showVideoQualityDialog);
            }
            if (LocketSettings.isPhotoQualityPatchApplied()) {
                photoQualityRow = rows.actionRow(camera, android.R.drawable.ic_menu_gallery,
                        "JPEG quality",
                        photoQualityDescription(LocketSettings.getPhotoQualityPercent()),
                        this::showPhotoQualityDialog);
            }
            if (LocketSettings.isKeepScreenAwakePatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Keep screen awake",
                        "Keeps the screen on while Locket is open. Applies after restart.",
                        LocketSettings.isKeepScreenAwakeEnabled(),
                        enabled -> LocketSettings.setKeepScreenAwakeEnabled(activity, enabled));
            }
            if (LocketSettings.isCameraBrightnessBoostPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Camera brightness boost",
                        "Raises screen brightness to full while Locket is open. Applies after restart.",
                        LocketSettings.isCameraBrightnessBoostEnabled(),
                        enabled -> LocketSettings.setCameraBrightnessBoostEnabled(activity, enabled));
            }
            if (LocketSettings.isCameraGridOverlayPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Camera grid overlay",
                        "Draws a rule-of-thirds grid over the viewfinder. Applies after restart.",
                        LocketSettings.isCameraGridOverlayEnabled(),
                        enabled -> LocketSettings.setCameraGridOverlayEnabled(activity, enabled));
            }
            if (LocketSettings.isRemoveShareWatermarksPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_share, "Remove share watermarks",
                        "Strips Locket overlays when sharing images. Takes effect immediately.",
                        LocketSettings.isRemoveShareWatermarksEnabled(),
                        enabled -> LocketSettings.setRemoveShareWatermarksEnabled(activity, enabled));
            }
            addSection(column, "Camera", camera);
        }

        if (LocketSettings.isUnsendMessagePatchApplied()
                || LocketSettings.isDefaultReactionPatchApplied()) {
            LinearLayout chat = rows.card();
            if (LocketSettings.isUnsendMessagePatchApplied()) {
                rows.switchRow(chat, android.R.drawable.ic_menu_send, "Unsend message",
                        "Shows Undo Send for your own chat messages within 24 hours. "
                                + "Turn off to hide it. Applies after restart.",
                        LocketSettings.isUnsendMessageEnabled(),
                        enabled -> LocketSettings.setUnsendMessageEnabled(activity, enabled));
            }
            if (LocketSettings.isDefaultReactionPatchApplied()) {
                String emoji = LocketSettings.getDefaultReaction();
                rows.actionRow(chat, android.R.drawable.ic_menu_send, "Default reaction",
                        emoji == null || emoji.isEmpty() ? "Locket's order" : emoji,
                        this::showDefaultReactionDialog);
            }
            addSection(column, "Chat", chat);
        }

        LinearLayout friends = rows.card();
        rows.actionRow(friends, android.R.drawable.ic_menu_search, "Celeb finder",
                "Find a public celebrity by @username and open their invite.",
                this::showCelebFinder);
        if (LocketSettings.isUnlockSocialPatchApplied()) {
            rows.switchRow(friends, android.R.drawable.ic_menu_agenda, "Unlock Groups, Rollcall & Birthday",
                    "Enables Groups chat and creation, Rollcall and Birthday frames. " +
                            "Applies after restart.",
                    LocketSettings.isUnlockSocial(),
                    enabled -> LocketSettings.setUnlockSocial(activity, enabled));
        }
        if (LocketSettings.isQrScannerPatchApplied()) {
            rows.switchRow(friends, android.R.drawable.ic_menu_camera, "QR code scanner",
                    "Enables the camera QR scanner and your profile QR sheet. " +
                            "Applies after restart.",
                    LocketSettings.isQrScannerEnabled(),
                    enabled -> LocketSettings.setQrScannerEnabled(activity, enabled));
        }
        addSection(column, "Friends", friends);

        if (LocketSettings.isUnlimitedCaptionsPatchApplied()) {
            LinearLayout captions = rows.card();
            rows.switchRow(captions, android.R.drawable.ic_menu_edit, "Unlimited captions",
                    "Raises the Moment caption limit to 1000 characters / 100 lines. " +
                            "Applies after restart.",
                    LocketSettings.isUnlimitedCaptionsEnabled(),
                    enabled -> LocketSettings.setUnlimitedCaptionsEnabled(activity, enabled));
            addSection(column, "Captions", captions);
        }

        if (LocketSettings.isHistoryAdsPatchApplied()
                || LocketSettings.isTelemetryPatchApplied()
                || LocketSettings.isGhostChatPatchApplied()
                || LocketSettings.isGhostLocketsPatchApplied()
                || LocketSettings.isHideFromRecentsPatchApplied()
                || LocketSettings.isStreakSilencerPatchApplied()
                || LocketSettings.isScreenshotPrivacyPatchApplied()) {
            LinearLayout privacy = rows.card();
            if (LocketSettings.isGhostChatPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_send,
                        "Ghost mode for chat",
                        "Stops the other person from seeing when you read their messages. " +
                                "Applies after restart.",
                        LocketSettings.isGhostChatEnabled(),
                        enabled -> LocketSettings.setGhostChatEnabled(activity, enabled));
            }
            if (LocketSettings.isGhostLocketsPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_view,
                        "Ghost mode for Lockets",
                        "Stops the sender from seeing that you viewed their Locket. " +
                                "Applies after restart.",
                        LocketSettings.isGhostLocketsEnabled(),
                        enabled -> LocketSettings.setGhostLocketsEnabled(activity, enabled));
            }
            if (LocketSettings.isScreenshotPrivacyPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_camera,
                        "Screenshot privacy",
                        "Allows screenshots and screen recording. Applies immediately.",
                        LocketSettings.isScreenshotPrivacyEnabled(), enabled -> {
                            LocketSettings.setScreenshotPrivacyEnabled(activity, enabled);
                            LocketScreenshotPrivacy.apply(activity);
                        });
            }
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
            if (LocketSettings.isHideFromRecentsPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_recent_history,
                        "Hide Locket in recents",
                        "Blanks Locket's card in the recents/overview screen. Applies immediately.",
                        LocketSettings.isHideFromRecentsEnabled(), enabled -> {
                            LocketSettings.setHideFromRecentsEnabled(activity, enabled);
                            LocketHideFromRecents.apply(activity);
                        });
            }
            if (LocketSettings.isStreakSilencerPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_view,
                        "Streak & nudge silencer",
                        "Silences daily streak reminder nudges. Applies after restart.",
                        LocketSettings.isStreakSilencerEnabled(),
                        enabled -> LocketSettings.setStreakSilencerEnabled(activity, enabled));
            }
            addSection(column, "Privacy", privacy);
        }

        LinearLayout debug = rows.card();
        if (LocketSettings.isUploadDebugPatchApplied()) {
            rows.switchRow(debug, android.R.drawable.ic_menu_info_details,
                    "Upload size debug",
                    "Shows the size of the file being uploaded as a toast and in logcat. " +
                            "Applies immediately.",
                    LocketSettings.isUploadDebugEnabled(),
                    enabled -> LocketSettings.setUploadDebugEnabled(activity, enabled));
            rows.infoRow(debug, android.R.drawable.ic_menu_save, "Last upload",
                    LocketUploadDebug.getLastUpload());
        }
        String lastExit = LocketLogger.getLastExitSummary();
        if (lastExit != null) {
            rows.infoRow(debug, android.R.drawable.stat_notify_error, "Last exit", lastExit);
        }
        rows.actionRow(debug, android.R.drawable.ic_menu_sort_by_size, "View logs",
                "Saved extension messages plus recent native logcat.",
                this::showLogsDialog);
        rows.actionRow(debug, android.R.drawable.ic_menu_share, "Export logs",
                "Saves a report with native logcat and opens the share sheet.",
                () -> LocketLogger.exportReport(activity));
        addSection(column, "Debug", debug);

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

    private void showLogsDialog() {
        Dialog logsDialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        logsDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        logsDialog.setCanceledOnTouchOutside(true);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
                style.dp(24),
                style.dp(24),
                style.dp(24),
                style.dp(12)
        );
        content.setBackground(style.rounded(style.cardSurface, SettingsStyle.CARD_RADIUS_DP));

        TextView title = style.text("Debug logs", 20f, style.primaryText, style.mediumTypeface);
        SettingsStyle.markHeading(title);
        content.addView(title);

        TextView hint = style.text(
                "Extension messages are saved. Recent process logcat, including native "
                        + "libraries, is added when you open this screen.",
                14f,
                style.secondaryText,
                null
        );
        hint.setPadding(0, style.dp(6), 0, style.dp(12));
        content.addView(hint);

        TextView logText = style.text(
                LocketLogger.getLogText(),
                12f,
                style.primaryText,
                Typeface.MONOSPACE
        );
        logText.setTextIsSelectable(true);
        logText.setPadding(style.dp(12), style.dp(12), style.dp(12), style.dp(12));
        logText.setBackground(style.rounded(0x22000000, 12));
        logText.setContentDescription("Locket Extra debug logs");

        ScrollView logScroll = new ScrollView(activity);
        logScroll.setFillViewport(true);
        logScroll.addView(logText, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        int logHeight = Math.min(
                style.dp(380),
                Math.max(
                        style.dp(200),
                        Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.4f)
                )
        );
        content.addView(logScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                logHeight
        ));

        LinearLayout actions = new LinearLayout(activity);
        actions.setGravity(Gravity.END);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        final boolean[] cleared = {false};
        TextView clear = style.text("Clear", 14f, style.secondaryText, style.mediumTypeface);
        clear.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        clear.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        clear.setOnClickListener(view -> {
            cleared[0] = true;
            LocketLogger.clear();
            logText.setText(LocketLogger.getLogText());
            Toast.makeText(activity, "Logs cleared", Toast.LENGTH_SHORT).show();
        });
        actions.addView(clear);

        TextView copy = style.text("Copy", 14f, style.secondaryText, style.mediumTypeface);
        copy.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        copy.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        copy.setOnClickListener(view -> copyLogs());
        actions.addView(copy);

        TextView close = style.text("Close", 14f, style.accent, style.mediumTypeface);
        close.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        close.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        close.setOnClickListener(view -> logsDialog.dismiss());
        actions.addView(close);

        content.addView(actions);
        logsDialog.setContentView(content);
        styleDialog(logsDialog);
        logsDialog.show();
        logScroll.post(() -> logScroll.fullScroll(View.FOCUS_DOWN));

        new Thread(() -> {
            String nativeLog = LocketLogger.captureRecentLogcat(500);
            activity.runOnUiThread(() -> {
                if (cleared[0] || !logsDialog.isShowing()) {
                    return;
                }
                String current = logText.getText().toString();
                logText.setText(current
                        + "\n\n=== Recent process logcat (native included) ===\n"
                        + (nativeLog.isEmpty() ? "No logcat output." : nativeLog));
                logScroll.post(() -> logScroll.fullScroll(View.FOCUS_DOWN));
            });
        }, "LocketLogcat").start();
    }

    private void copyLogs() {
        ClipboardManager clipboard = activity.getSystemService(ClipboardManager.class);
        if (clipboard == null) {
            Toast.makeText(activity, "Couldn't access the clipboard.", Toast.LENGTH_SHORT).show();
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText(
                "Locket Extra logs",
                LocketLogger.getLogText()
        ));
        Toast.makeText(activity, "Logs copied", Toast.LENGTH_SHORT).show();
    }

    private void showDefaultReactionDialog() {
        String[] emojis = {"💛", "🔥", "😂", "👍", "💀", "😍", "💝", "❤️", "🥰", "😮", "😢", "👏"};
        new AlertDialog.Builder(activity)
                .setTitle("Default reaction")
                .setItems(emojis, (dialog, which) -> {
                    LocketSettings.setDefaultReaction(activity, emojis[which]);
                    LocketSettings.flush(activity);
                    Toast.makeText(activity, "Reaction applies after restart", Toast.LENGTH_SHORT)
                            .show();
                    refreshContent();
                })
                .show();
    }

    private String fontDescription(String family) {
        return family == null || family.isEmpty() ? "System" : family;
    }

    private void showFontDialog() {
        String[] labels = {
                "System",
                "Sans serif",
                "Serif",
                "Monospace",
                "Condensed",
                "Light",
                "Medium",
                "Cursive"
        };
        String[] families = {
                "",
                "sans-serif",
                "serif",
                "monospace",
                "sans-serif-condensed",
                "sans-serif-light",
                "sans-serif-medium",
                "cursive"
        };
        new AlertDialog.Builder(activity)
                .setTitle("Font")
                .setItems(labels, (dialog, which) -> {
                    LocketSettings.setCustomFont(activity, families[which]);
                    LocketSettings.flush(activity);
                    Toast.makeText(activity, "Font applies after restart", Toast.LENGTH_SHORT)
                            .show();
                    refreshContent();
                })
                .show();
    }

    private void showCelebFinder() {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(style.dp(24), style.dp(24), style.dp(24), style.dp(16));
        content.setBackground(style.rounded(style.cardSurface, SettingsStyle.CARD_RADIUS_DP));

        TextView title = style.text("Celeb finder", 22f, style.primaryText, style.mediumTypeface);
        content.addView(title);

        TextView hint = style.text(
                "Enter a celebrity's Locket @username. Locket will open their public invite.",
                14f,
                style.secondaryText,
                null
        );
        hint.setPadding(0, style.dp(6), 0, style.dp(16));
        content.addView(hint);

        EditText input = new EditText(activity);
        input.setHint("@username");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setTextColor(style.primaryText);
        input.setHintTextColor(style.secondaryText);
        input.setBackground(style.rounded(0x22FFFFFF, 12));
        input.setPadding(style.dp(14), style.dp(12), style.dp(14), style.dp(12));
        content.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView status = style.text("", 14f, style.secondaryText, null);
        status.setPadding(0, style.dp(12), 0, 0);
        content.addView(status);

        Button search = new Button(activity);
        search.setText("Search");
        search.setAllCaps(false);
        search.setTextColor(0xFF141414);
        search.setBackgroundTintList(ColorStateList.valueOf(style.accent));
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        searchParams.topMargin = style.dp(16);
        content.addView(search, searchParams);

        Button open = new Button(activity);
        open.setText("Open invite");
        open.setAllCaps(false);
        open.setTextColor(0xFF141414);
        open.setBackgroundTintList(ColorStateList.valueOf(style.accent));
        open.setVisibility(View.GONE);
        LinearLayout.LayoutParams openParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        openParams.topMargin = style.dp(8);
        content.addView(open, openParams);

        final String[] inviteUrl = new String[1];
        search.setOnClickListener(view -> {
            String username = input.getText().toString().trim();
            status.setText("Looking up " + (username.startsWith("@") ? username : "@" + username) + "…");
            open.setVisibility(View.GONE);
            inviteUrl[0] = null;
            LocketCelebFinder.search(username, result -> {
                if (result.error != null) {
                    status.setText(result.error);
                    return;
                }
                if (!result.found) {
                    status.setText("No public Locket page for @" + result.username + ".");
                    return;
                }
                if (!result.celebrity) {
                    status.setText("@" + result.username + " is not a public celebrity account.");
                    return;
                }
                status.setText(result.name + " · @" + result.username);
                inviteUrl[0] = result.inviteUrl;
                open.setVisibility(View.VISIBLE);
            });
        });

        open.setOnClickListener(view -> {
            if (inviteUrl[0] == null) {
                return;
            }
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(inviteUrl[0])));
                dialog.dismiss();
            } catch (ActivityNotFoundException ignored) {
                status.setText("Couldn't open Locket's invite screen.");
            }
        });

        dialog.setContentView(content);
        styleDialog(dialog);
        dialog.show();
    }

    private static String photoQualityDescription(int percent) {
        return percent + "%. Full-photo quality; lower is smaller and faster.";
    }

    private static String videoQualityDescription(int kbps) {
        return kbps + " kbps. Higher keeps more detail but uploads a larger file.";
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
        showSliderDialog(
                "JPEG quality",
                LocketSettings.MIN_PHOTO_QUALITY,
                LocketSettings.MAX_PHOTO_QUALITY,
                1,
                LocketSettings.getPhotoQualityPercent(),
                "%",
                "Lower quality makes full photos smaller and faster to save. "
                        + "Higher quality keeps more detail. Applies when the camera opens next.",
                percent -> {
                    LocketSettings.setPhotoQualityPercent(activity, percent);
                    rows.setDescription(photoQualityRow, photoQualityDescription(percent));
                }
        );
    }

    private void showVideoQualityDialog() {
        showSliderDialog(
                "Video quality",
                LocketSettings.MIN_VIDEO_BITRATE_KBPS,
                LocketSettings.MAX_VIDEO_BITRATE_KBPS,
                LocketSettings.VIDEO_BITRATE_STEP_KBPS,
                LocketSettings.getVideoBitrateKbps(),
                " kbps",
                LocketSettings.MIN_VIDEO_BITRATE_KBPS + " kbps is about 5.5 MB per 60 seconds "
                        + "with audio; " + LocketSettings.MAX_VIDEO_BITRATE_KBPS
                        + " kbps is about 10 MB. Applies to the next recording.",
                kbps -> {
                    LocketSettings.setVideoBitrateKbps(activity, kbps);
                    rows.setDescription(videoQualityRow, videoQualityDescription(kbps));
                }
        );
    }

    private void showSliderDialog(
            String titleText,
            int min,
            int max,
            int step,
            int current,
            String suffix,
            String hintText,
            SliderCallback onSave) {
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

        TextView title = style.text(titleText, 20f, style.primaryText, style.mediumTypeface);
        SettingsStyle.markHeading(title);
        content.addView(title);

        TextView value = style.text(
                current + suffix,
                32f,
                style.accent,
                style.mediumTypeface
        );
        value.setPadding(0, style.dp(16), 0, style.dp(4));
        content.addView(value);

        SeekBar seek = new SeekBar(activity);
        seek.setProgressTintList(ColorStateList.valueOf(style.accent));
        seek.setThumbTintList(ColorStateList.valueOf(style.accent));
        seek.setMax((max - min) / step);
        seek.setProgress((current - min) / step);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                value.setText((min + progress * step) + suffix);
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

        TextView hint = style.text(hintText, 14f, style.secondaryText, null);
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
            onSave.save(min + seek.getProgress() * step);
            qualityDialog.dismiss();
        });
        actions.addView(save);

        content.addView(actions);
        qualityDialog.setContentView(content);
        styleDialog(qualityDialog);
        qualityDialog.show();
    }

    private interface SliderCallback {
        void save(int value);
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
            ModernSystemBars.styleWindow(window);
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

    /**
     * API 30 (Android 11) system-bar handling kept separate so devices below
     * Android 11 (down to Locket's Android 8.1 floor) never load the
     * {@code WindowInsets} type helpers or {@code WindowInsetsController}.
     * Only called behind an {@code SDK_INT >= R} check.
     */
    @TargetApi(Build.VERSION_CODES.R)
    private static final class ModernSystemBars {
        static void applyInsets(View root) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                );
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsets.CONSUMED;
            });
        }

        static void styleWindow(Window window) {
            window.setDecorFitsSystemWindows(false);
            if (window.getInsetsController() != null) {
                window.getInsetsController().setSystemBarsAppearance(0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        }
    }
}
