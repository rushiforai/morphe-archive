/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Light yellow.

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
import android.view.Choreographer;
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
import me.toidicakhia.extension.locket.camera.LocketBrightnessBoost;
import me.toidicakhia.extension.locket.camera.LocketDisableHaptics;
import me.toidicakhia.extension.locket.camera.LocketGridOverlay;
import me.toidicakhia.extension.locket.camera.LocketHighRefreshRate;
import me.toidicakhia.extension.locket.camera.LocketKeepAwake;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.debug.LocketUploadDebug;
import me.toidicakhia.extension.locket.friends.LocketCelebFinder;
import me.toidicakhia.extension.locket.privacy.LocketHideFromRecents;
import me.toidicakhia.extension.locket.privacy.LocketScreenshotPrivacy;
import me.toidicakhia.extension.locket.privacy.LocketTelemetry;
import me.toidicakhia.extension.patchesmenu.SettingsRows;
import me.toidicakhia.extension.patchesmenu.SettingsStyle;

public final class LocketExtraDialog extends Dialog {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;
    private static final float FALLBACK_BACK_ICON_SIZE_SP = 28f;

    private static final String BUNDLE_NAME = "toidicakhia's patches";
    private static final String DONATION_URL = "https://ko-fi.com/toidicakhia";

    private final Activity activity;
    private final SettingsStyle style;
    private final SettingsRows rows;
    private ScrollView contentScroll;
    private LinearLayout photoQualityRow;
    private LinearLayout videoQualityRow;
    private LinearLayout maxVideoLengthRow;
    private LinearLayout widgetRefreshRow;
    private java.util.List<Runnable> pendingSections;
    private int pendingSectionIndex;
    private int pendingRestoreScrollY;
    private long sectionBuildStartMs;
    private int sectionBuildFrames;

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
        long showStartMs = System.nanoTime() / 1_000_000L;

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
        LinearLayout column = createColumn();
        beginSectionBuild(column, 0);
        scroll.addView(column, new ScrollView.LayoutParams(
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
        scheduleRemainingSections();
        LocketLogger.d("LocketExtraDialog", "Synchronous build before first frame took "
                + (System.nanoTime() / 1_000_000L - showStartMs) + " ms");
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

    private LinearLayout createColumn() {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(
                style.dp(SettingsStyle.SCREEN_INSET_DP),
                0,
                style.dp(SettingsStyle.SCREEN_INSET_DP),
                style.dp(CONTENT_BOTTOM_PADDING_DP)
        );
        return column;
    }

    private java.util.List<Runnable> sectionBuilders(LinearLayout column) {
        java.util.List<Runnable> sections = new java.util.ArrayList<>();
        sections.add(() -> addGoldSection(column));
        sections.add(() -> addAppearanceSection(column));
        sections.add(() -> addCameraSection(column));
        sections.add(() -> addChatSection(column));
        sections.add(() -> addFriendsSection(column));
        sections.add(() -> addCaptionsSection(column));
        sections.add(() -> addWidgetSection(column));
        sections.add(() -> addHistorySection(column));
        sections.add(() -> addPrivacySection(column));
        sections.add(() -> addDebugSection(column));
        sections.add(() -> addExtraSection(column));
        sections.add(() -> addAboutSection(column));
        return sections;
    }

    private void beginSectionBuild(LinearLayout column, int restoreScrollY) {
        photoQualityRow = null;
        videoQualityRow = null;
        maxVideoLengthRow = null;
        widgetRefreshRow = null;
        java.util.List<Runnable> sections = sectionBuilders(column);
        int index = 0;
        while (index < sections.size()
                && (index < 2 || column.getChildCount() == 0)) {
            sections.get(index++).run();
        }
        pendingSections = sections;
        pendingSectionIndex = index;
        pendingRestoreScrollY = restoreScrollY;
        sectionBuildStartMs = System.nanoTime() / 1_000_000L;
        sectionBuildFrames = 0;
    }

    private void scheduleRemainingSections() {
        if (pendingSections != null && pendingSectionIndex < pendingSections.size()) {
            Choreographer.getInstance().postFrameCallback(frameTimeNanos -> {
                java.util.List<Runnable> sections = pendingSections;
                if (sections == null || !isShowing()) {
                    pendingSections = null;
                    return;
                }
                if (pendingSectionIndex < sections.size()) {
                    sections.get(pendingSectionIndex++).run();
                    sectionBuildFrames++;
                }
                if (pendingSectionIndex < sections.size()) {
                    scheduleRemainingSections();
                } else {
                    pendingSections = null;
                    LocketLogger.d("LocketExtraDialog", "All sections built in "
                            + (System.nanoTime() / 1_000_000L - sectionBuildStartMs)
                            + " ms over " + sectionBuildFrames + " frames");
                    if (pendingRestoreScrollY > 0 && contentScroll != null) {
                        contentScroll.scrollTo(0, pendingRestoreScrollY);
                    }
                    pendingRestoreScrollY = 0;
                }
            });
        }
    }

    private void addGoldSection(LinearLayout column) {

        if (LocketSettings.isGoldPatchApplied()
                || LocketSettings.isGoldColorPatchApplied()
                || LocketSettings.isHideGoldButtonPatchApplied()
                || LocketSettings.isYearOfHorseIconPatchApplied()
                || LocketSettings.isUnlockAllGatedPatchApplied()) {
            LinearLayout gold = rows.card();
            if (LocketSettings.isUnlockAllGatedPatchApplied()) {
                rows.switchRow(gold, android.R.drawable.btn_star_big_on, "Unlock all gated features",
                        "Turns on every switched-off feature gate in the app config, including "
                                + "gates added by future updates. Ads/telemetry keys are skipped "
                                + "and specific toggles below still win. Applies after refresh/restart.",
                        LocketSettings.isUnlockAllGatedEnabled(),
                        enabled -> LocketSettings.setUnlockAllGatedEnabled(activity, enabled));
            }
            if (LocketSettings.isGoldPatchApplied()) {
                rows.switchRow(gold, android.R.drawable.btn_star_big_on, "Unlock Locket Gold",
                        "Treats this account as Gold. Applies after refresh/restart.",
                        LocketSettings.isUnlockGold(),
                        enabled -> LocketSettings.setUnlockGold(activity, enabled));
                rows.switchRow(gold, android.R.drawable.ic_menu_manage, "Force feature gates",
                        "Forces feature gates on. Applies after refresh/restart.",
                        LocketSettings.isForceFeatureGates(),
                        enabled -> LocketSettings.setForceFeatureGates(activity, enabled));
            }
            if (LocketSettings.isGoldColorPatchApplied()) {
                rows.actionRow(gold, android.R.drawable.ic_menu_edit, "Gold colour",
                        goldColorDescription(LocketSettings.getGoldColor()), this::showGoldColorDialog);
            }
            if (LocketSettings.isHideGoldButtonPatchApplied()) {
                rows.switchRow(gold, android.R.drawable.btn_star_big_on,
                        "Hide Gold subscribe button",
                        "Hides the Subscribe-to-Gold button in menus. "
                                + "Applies after restart.",
                        LocketSettings.isHideGoldButtonEnabled(),
                        enabled -> LocketSettings.setHideGoldButtonEnabled(activity, enabled));
            }
            if (LocketSettings.isYearOfHorseIconPatchApplied()) {
                rows.switchRow(gold, android.R.drawable.btn_star_big_on,
                        "Year of the Horse icon",
                        "Enables the seasonal Year of the Horse app icon. "
                                + "Applies after restart.",
                        LocketSettings.isYearOfHorseIconEnabled(),
                        enabled -> LocketSettings.setYearOfHorseIconEnabled(activity, enabled));
            }
            addSection(column, "Gold", gold);
        }
    }

    private void addAppearanceSection(LinearLayout column) {
        if (LocketSettings.isCustomFontPatchApplied()
                || LocketSettings.isDisableHapticsPatchApplied()
                || LocketSettings.isHighRefreshRatePatchApplied()
                || LocketSettings.isHideClutterPatchApplied()
                || LocketSettings.isHideTipsPatchApplied()) {
            LinearLayout appearance = rows.card();
            if (LocketSettings.isCustomFontPatchApplied()) {
                rows.actionRow(appearance, android.R.drawable.ic_menu_edit, "Font",
                        fontDescription(LocketSettings.getCustomFont()), this::showFontDialog);
            }
            if (LocketSettings.isDisableHapticsPatchApplied()) {
                rows.switchRow(appearance, android.R.drawable.ic_menu_manage, "Disable haptic feedback",
                        "Turns off vibration feedback on taps and gestures. Takes effect immediately.",
                        LocketSettings.isDisableHapticsEnabled(), enabled -> {
                            LocketSettings.setDisableHapticsEnabled(activity, enabled);
                            LocketDisableHaptics.apply(activity);
                        });
            }
            if (LocketSettings.isHighRefreshRatePatchApplied()) {
                rows.switchRow(appearance, android.R.drawable.ic_menu_manage, "High refresh rate (120Hz)",
                        "Uses the highest display refresh rate while Locket is open. Takes effect immediately.",
                        LocketSettings.isHighRefreshRateEnabled(), enabled -> {
                            LocketSettings.setHighRefreshRateEnabled(activity, enabled);
                            LocketHighRefreshRate.apply(activity);
                        });
            }
            if (LocketSettings.isHideClutterPatchApplied()) {
                rows.switchRow(appearance, android.R.drawable.ic_menu_view, "Hide UI clutter",
                        "Hides Gold upsell prompts and History friend-suggestion cards. " +
                                "Applies after restart.",
                        LocketSettings.isHideUiClutterEnabled(),
                        enabled -> LocketSettings.setHideUiClutterEnabled(activity, enabled));
            }
            if (LocketSettings.isHideTipsPatchApplied()) {
                rows.switchRow(appearance, android.R.drawable.ic_menu_view,
                        "Hide tips & discovery popups",
                        "Hides caption tips, the username tip, QR discovery tooltips and "
                                + "feature-discovery popups. Applies after restart.",
                        LocketSettings.isHideTipsEnabled(),
                        enabled -> LocketSettings.setHideTipsEnabled(activity, enabled));
            }
            addSection(column, "Appearance", appearance);
        }
    }

    private void addCameraSection(LinearLayout column) {
        if (LocketSettings.isFastCameraPatchApplied()
                || LocketSettings.isBackCameraPatchApplied()
                || LocketSettings.isRecordVideoPatchApplied()
                || LocketSettings.isPhotoQualityPatchApplied()
                || LocketSettings.isMirrorFrontPatchApplied()
                || LocketSettings.isKeepScreenAwakePatchApplied()
                || LocketSettings.isCameraBrightnessBoostPatchApplied()
                || LocketSettings.isCameraGridOverlayPatchApplied()
                || LocketSettings.isVideoCropPatchApplied()
                || LocketSettings.isUltrawideCameraPatchApplied()
                || LocketSettings.isHqThumbnailsPatchApplied()
                || LocketSettings.isCameraRotationPatchApplied()
                || LocketSettings.isAutoSaveSentPatchApplied()
                || LocketSettings.isZoomTapStopsPatchApplied()
                || LocketSettings.isVolumeZoomPatchApplied()
                || LocketSettings.isFlashlightPatchApplied()
                || LocketSettings.isRemoveShareWatermarksPatchApplied()
                || LocketSettings.isCameraTimerPatchApplied()
                || LocketSettings.isCameraFilmStylePatchApplied()) {
            LinearLayout camera = rows.card();
            if (LocketSettings.isCameraFilmStylePatchApplied()) {
                rows.actionRow(camera, android.R.drawable.ic_menu_camera, "[Indev] Camera film style",
                        me.toidicakhia.extension.locket.camera.LocketFilmStyle.labelFor(
                                LocketSettings.getCameraFilmStyle()),
                        this::showCameraFilmStyleDialog);
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Show film button",
                        "Shows the small film button in the preview's bottom-left corner. "
                                + "Turning this off hides the button; styles can still be "
                                + "picked here or in Locket Extra. Takes effect immediately.",
                        LocketSettings.isFilmButtonEnabled(),
                        enabled -> {
                            LocketSettings.setFilmButtonEnabled(activity, enabled);
                            View tint = activity.getWindow().getDecorView()
                                    .findViewWithTag(me.toidicakhia.extension.locket.camera
                                            .LocketFilmStyle.TINT_TAG);
                            if (tint != null) {
                                tint.invalidate();
                            }
                        });
            }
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
                        "Shows the video camera mode and records videos with audio, up to the "
                                + "max recording time below. Applies after restart.",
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
            if (LocketSettings.isVideoCropPatchApplied()) {
                rows.actionRow(camera, android.R.drawable.ic_menu_slideshow, "Video size",
                        videoSizeDescription(LocketSettings.getVideoSizePx()),
                        this::showVideoSizeDialog);
                rows.switchRow(camera, android.R.drawable.ic_menu_slideshow, "Fit videos uncropped",
                        "Fits portrait/landscape videos inside the square upload instead of "
                                + "centre-cropping them. Applies to subsequent uploads.",
                        LocketSettings.isVideoNoCropEnabled(),
                        enabled -> LocketSettings.setVideoNoCropEnabled(activity, enabled));
            }
            if (LocketSettings.isMotionPhotoVideoPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_slideshow, "[Indev] Upload motion photos as videos",
                        "[Indev] Extracts the embedded video from a gallery motion (live) photo and "
                                + "sends it through the video pipeline instead of a still photo. "
                                + "Requires the gallery videos patch. Applies to subsequent picks.",
                        LocketSettings.isMotionPhotoVideoEnabled(),
                        enabled -> LocketSettings.setMotionPhotoVideoEnabled(activity, enabled));
            }
            if (LocketSettings.isCameraTimerPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "[Indev] Camera timer",
                        "Shows a timer button in the preview's bottom-right corner. "
                                + "Tap to count down (3s, long-press cycles 3/5/10s), then "
                                + "it taps the shutter for you. Takes effect immediately.",
                        LocketSettings.isCameraTimerEnabled(), enabled -> {
                            LocketSettings.setCameraTimerEnabled(activity, enabled);
                            me.toidicakhia.extension.locket.camera.LocketTimer.refresh(activity);
                        });
            }
            if (LocketSettings.isPhotoNoCropPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_gallery, "Fit photos uncropped",
                        "Keeps the full portrait/landscape gallery photo inside a 1:1 blurred "
                                + "backdrop instead of the square centre-crop. Applies after "
                                + "confirming the crop screen.",
                        LocketSettings.isPhotoNoCropEnabled(),
                        enabled -> LocketSettings.setPhotoNoCropEnabled(activity, enabled));
            }
            if (LocketSettings.isRecordVideoPatchApplied()) {
                maxVideoLengthRow = rows.actionRow(camera, android.R.drawable.ic_menu_recent_history,
                        "Max recording time",
                        maxVideoLengthDescription(LocketSettings.getMaxVideoLengthSeconds()),
                        this::showMaxVideoLengthDialog);
            }
            if (LocketSettings.isKeepScreenAwakePatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Keep screen awake",
                        "Keeps the screen on while Locket is open. Takes effect immediately.",
                        LocketSettings.isKeepScreenAwakeEnabled(), enabled -> {
                            LocketSettings.setKeepScreenAwakeEnabled(activity, enabled);
                            LocketKeepAwake.apply(activity);
                        });
            }
            if (LocketSettings.isCameraBrightnessBoostPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Camera brightness boost",
                        "Raises screen brightness to full while Locket is open. Takes effect immediately.",
                        LocketSettings.isCameraBrightnessBoostEnabled(), enabled -> {
                            LocketSettings.setCameraBrightnessBoostEnabled(activity, enabled);
                            LocketBrightnessBoost.apply(activity);
                        });
            }
            if (LocketSettings.isCameraGridOverlayPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Camera grid overlay",
                        "Draws a rule-of-thirds grid over the viewfinder. Takes effect immediately.",
                        LocketSettings.isCameraGridOverlayEnabled(), enabled -> {
                            LocketSettings.setCameraGridOverlayEnabled(activity, enabled);
                            LocketGridOverlay.apply(activity);
                        });
            }
            if (LocketSettings.isRemoveShareWatermarksPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_share, "Remove share watermarks",
                        "Strips Locket overlays when sharing images. Takes effect immediately.",
                        LocketSettings.isRemoveShareWatermarksEnabled(),
                        enabled -> LocketSettings.setRemoveShareWatermarksEnabled(activity, enabled));
            }
            if (LocketSettings.isUltrawideCameraPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Ultrawide camera",
                        "Enables the standalone ultrawide lens mode where the device offers one. "
                                + "Applies after restart.",
                        LocketSettings.isUltrawideCameraEnabled(),
                        enabled -> LocketSettings.setUltrawideCameraEnabled(activity, enabled));
            }
            if (LocketSettings.isHqThumbnailsPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_gallery,
                        "High-quality JPEG thumbnails",
                        "Uploads 1440px JPEG thumbnails at 92% quality instead of WebP. "
                                + "Applies after restart.",
                        LocketSettings.isHqThumbnailsEnabled(),
                        enabled -> LocketSettings.setHqThumbnailsEnabled(activity, enabled));
            }
            if (LocketSettings.isCameraRotationPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera,
                        "Camera orientation rotation",
                        "Lets the camera viewfinder rotate with the device. "
                                + "Applies after restart.",
                        LocketSettings.isCameraRotationEnabled(),
                        enabled -> LocketSettings.setCameraRotationEnabled(activity, enabled));
            }
            if (LocketSettings.isAutoSaveSentPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_save,
                        "Auto-save sent moments",
                        "Copies every photo moment you send into DCIM/Locket. "
                                + "Takes effect immediately.",
                        LocketSettings.isAutoSaveSentEnabled(),
                        enabled -> LocketSettings.setAutoSaveSentEnabled(activity, enabled));
            }
            if (LocketSettings.isZoomTapStopsPatchApplied()) {
                rows.actionRow(camera, android.R.drawable.ic_menu_camera, "Zoom tap stops",
                        zoomTapStopsDescription(), this::showZoomTapStopsDialog);
            }
            if (LocketSettings.isVolumeZoomPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Volume key zoom",
                        "Volume up/down step zoom stops while the camera is open. "
                                + "Takes effect immediately.",
                        LocketSettings.isVolumeZoomEnabled(),
                        enabled -> LocketSettings.setVolumeZoomEnabled(activity, enabled));
            }
            if (LocketSettings.isFlashlightPatchApplied()) {
                rows.switchRow(camera, android.R.drawable.ic_menu_camera, "Flashlight",
                        "Keeps the LED torch on while the camera is open. "
                                + "Takes effect immediately.",
                        LocketSettings.isFlashlightEnabled(), enabled -> {
                            LocketSettings.setFlashlightEnabled(activity, enabled);
                            me.toidicakhia.extension.locket.camera.LocketFlashlight
                                    .apply(activity);
                        });
            }
            addSection(column, "Camera", camera);
        }
    }

    private void addChatSection(LinearLayout column) {
        if (LocketSettings.isUnsendMessagePatchApplied()
                || LocketSettings.isDefaultReactionPatchApplied()
                || LocketSettings.isCustomQuickReactionsPatchApplied()) {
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
            if (LocketSettings.isCustomQuickReactionsPatchApplied()) {
                rows.switchRow(chat, android.R.drawable.ic_menu_send, "Custom quick reactions",
                        "Replaces the quick-reaction row with your own emojis. "
                                + "Applies after restart.",
                        LocketSettings.isCustomQuickReactionsEnabled(),
                        enabled -> LocketSettings.setCustomQuickReactionsEnabled(
                                activity, enabled));
                java.util.List<String> reactions =
                        LocketSettings.getCustomQuickReactionsList();
                rows.actionRow(chat, android.R.drawable.ic_menu_edit, "Reaction emojis",
                        reactions.isEmpty() ? "Not set" : String.join(" ", reactions),
                        this::showCustomQuickReactionsDialog);
            }
            addSection(column, "Chat", chat);
        }
    }

    private void addFriendsSection(LinearLayout column) {
        LinearLayout friends = rows.card();
        rows.actionRow(friends, android.R.drawable.ic_menu_search, "Celeb finder",
                "Find a public celebrity by @username and open their invite.",
                this::showCelebFinder);
        rows.actionRow(friends, android.R.drawable.ic_menu_info_details, "Friend info",
                "Look up a user by @username or uid: name, Gold status and more.",
                this::showFriendInfoDialog);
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
        if (LocketSettings.isRaiseFriendLimitPatchApplied()) {
            rows.switchRow(friends, android.R.drawable.ic_menu_agenda, "Raise friend limit",
                    "Raises the client-side friend cap from 20 to 1000. The server limit "
                            + "may still apply. Applies after restart.",
                    LocketSettings.isRaiseFriendLimitEnabled(),
                    enabled -> LocketSettings.setRaiseFriendLimitEnabled(activity, enabled));
        }
        if (LocketSettings.isUsernameSuggestionsPatchApplied()) {
            rows.switchRow(friends, android.R.drawable.ic_menu_edit, "Username suggestions",
                    "Shows username suggestions while claiming a username. "
                            + "Applies after restart.",
                    LocketSettings.isUsernameSuggestionsEnabled(),
                    enabled -> LocketSettings.setUsernameSuggestionsEnabled(activity, enabled));
        }
        if (LocketSettings.isFofSuggestionsPatchApplied()) {
            rows.switchRow(friends, android.R.drawable.ic_menu_agenda,
                    "Friends-of-friends suggestions",
                    "Shows people your friends know in the friends list so you can add "
                            + "new friends. Applies after restart.",
                    LocketSettings.isFofSuggestionsEnabled(),
                    enabled -> LocketSettings.setFofSuggestionsEnabled(activity, enabled));
        }
        if (LocketSettings.isFresherCachePatchApplied()) {
            rows.switchRow(friends, android.R.drawable.ic_menu_agenda,
                    "Fresher friend & profile cache",
                    "Refreshes friends and profiles in 1 hour instead of 1-7 days. "
                            + "Applies after restart.",
                    LocketSettings.isFresherCacheEnabled(),
                    enabled -> LocketSettings.setFresherCacheEnabled(activity, enabled));
        }
        if (LocketSettings.isGroupsHeartbeatPatchApplied()) {
            rows.switchRow(friends, android.R.drawable.ic_menu_agenda,
                    "Groups heartbeat (data saver)",
                    "Sets the Groups websocket heartbeat to 5 minutes instead of 30 "
                            + "seconds. Applies after restart.",
                    LocketSettings.isGroupsHeartbeatEnabled(),
                    enabled -> LocketSettings.setGroupsHeartbeatEnabled(activity, enabled));
        }
        addSection(column, "Friends", friends);
    }

    private void addCaptionsSection(LinearLayout column) {
        if (LocketSettings.isUnlockAllOverlaysPatchApplied()) {
            LinearLayout captions = rows.card();
            if (LocketSettings.isUnlockAllOverlaysPatchApplied()) {
                rows.switchRow(captions, android.R.drawable.ic_menu_edit,
                        "Unlock all caption overlays",
                        "Enables every caption overlay kind (polls, weather, location, "
                                + "review, streak, star sign and more). Applies after restart.",
                        LocketSettings.isUnlockAllOverlaysEnabled(),
                        enabled -> LocketSettings.setUnlockAllOverlaysEnabled(activity, enabled));
            }
            addSection(column, "Captions", captions);
        }
    }

    private void addWidgetSection(LinearLayout column) {
        if (LocketSettings.isWidgetRefreshPatchApplied()) {
            LinearLayout widget = rows.card();
            widgetRefreshRow = rows.actionRow(widget, android.R.drawable.ic_menu_recent_history,
                    "Widget refresh interval",
                    widgetRefreshDescription(LocketSettings.getWidgetRefreshMinutes()),
                    this::showWidgetRefreshDialog);
            addSection(column, "Widget", widget);
        }
    }

    private void addHistorySection(LinearLayout column) {
        if (LocketSettings.isMonthlyRewindPatchApplied()
                || LocketSettings.isCatchUpDeckPatchApplied()
                || LocketSettings.isAllShareDestinationsPatchApplied()
                || LocketSettings.isHistoryCacheBoostPatchApplied()) {
            LinearLayout history = rows.card();
            if (LocketSettings.isMonthlyRewindPatchApplied()) {
                rows.switchRow(history, android.R.drawable.ic_menu_recent_history,
                        "Monthly Rewind 24/7",
                        "Keeps the monthly recap window open throughout the month. "
                                + "Applies after restart; recap availability still depends on Locket.",
                        LocketSettings.isMonthlyRewindEnabled(),
                        enabled -> LocketSettings.setMonthlyRewindEnabled(activity, enabled));
            }
            if (LocketSettings.isCatchUpDeckPatchApplied()) {
                rows.switchRow(history, android.R.drawable.ic_menu_recent_history,
                        "Unlock Catch Up deck",
                        "Shows the Catch Up swipe deck for moments you missed. "
                                + "Applies after restart.",
                        LocketSettings.isCatchUpDeckEnabled(),
                        enabled -> LocketSettings.setCatchUpDeckEnabled(activity, enabled));
            }
            if (LocketSettings.isHistoryCacheBoostPatchApplied()) {
                rows.switchRow(history, android.R.drawable.ic_menu_recent_history,
                        "Larger History cache & pages",
                        "Fetches 48 moments per History page, caches 12 months of journal "
                                + "and batches friend lookups. Applies after restart.",
                        LocketSettings.isHistoryCacheBoostEnabled(),
                        enabled -> LocketSettings.setHistoryCacheBoostEnabled(activity, enabled));
            }
            if (LocketSettings.isAllShareDestinationsPatchApplied()) {
                rows.switchRow(history, android.R.drawable.ic_menu_share,
                        "All History share destinations",
                        "Offers every share destination (WhatsApp, Telegram, Messenger, "
                                + "Line, KakaoTalk, Zalo, Instagram and more) when sharing "
                                + "from History. Applies after restart.",
                        LocketSettings.isAllShareDestinationsEnabled(),
                        enabled -> LocketSettings.setAllShareDestinationsEnabled(
                                activity, enabled));
            }
            addSection(column, "History", history);
        }
    }

    private void addPrivacySection(LinearLayout column) {
        if (LocketSettings.isAccountDataExportPatchApplied()
                || LocketSettings.isBypassRecaptchaPatchApplied()
                || LocketSettings.isHistoryAdsPatchApplied()
                || LocketSettings.isTelemetryPatchApplied()
                || LocketSettings.isGhostChatPatchApplied()
                || LocketSettings.isGhostLocketsPatchApplied()
                || LocketSettings.isHideFromRecentsPatchApplied()
                || LocketSettings.isStreakSilencerPatchApplied()
                || LocketSettings.isPrivacyChoicesPatchApplied()
                || LocketSettings.isUploadFailureNotificationsPatchApplied()
                || LocketSettings.isDailyReminderSilencerPatchApplied()
                || LocketSettings.isStoreReviewSilencerPatchApplied()
                || LocketSettings.isHideReferralPopupsPatchApplied()
                || LocketSettings.isBiometricLockPatchApplied()
                || LocketSettings.isNotificationShieldPatchApplied()
                || LocketSettings.isScreenshotPrivacyPatchApplied()
                || LocketSettings.isExifScrubberPatchApplied()
                || LocketSettings.isStreakSpoofPatchApplied()
                || LocketSettings.isLocationSpoofPatchApplied()
                || LocketSettings.isTimeSpoofPatchApplied()
                || LocketSettings.isHideAccountDetailsPatchApplied()) {
            LinearLayout privacy = rows.card();
            if (LocketSettings.isAccountDataExportPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_save,
                        "Account data export",
                        "Shows Account Data Export in Privacy & Data. Applies after restart; "
                                + "server approval may still be required.",
                        LocketSettings.isAccountDataExportEnabled(),
                        enabled -> LocketSettings.setAccountDataExportEnabled(activity, enabled));
            }
            if (LocketSettings.isBypassRecaptchaPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_manage,
                        "Bypass reCAPTCHA gates",
                        "Skips client-side reCAPTCHA on supported account and social actions. "
                                + "Applies after restart; server checks may still apply.",
                        LocketSettings.isBypassRecaptchaEnabled(),
                        enabled -> LocketSettings.setBypassRecaptchaEnabled(activity, enabled));
            }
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
            if (LocketSettings.isExifScrubberPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_myplaces,
                        "Strip upload metadata",
                        "Removes JPEG metadata and MP4/MOV GPS tags from local upload files. "
                                + "Preserves photo orientation. Applies to subsequent uploads.",
                        LocketSettings.isExifScrubberEnabled(),
                        enabled -> LocketSettings.setExifScrubberEnabled(activity, enabled));
            }
            if (LocketSettings.isStreakSpoofPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_recent_history, "[Indev] Spoof streak",
                        "Shows a custom streak count instead of the real one. "
                                + "Applies to streaks fetched after the change.",
                        LocketSettings.isStreakSpoofEnabled(),
                        enabled -> LocketSettings.setStreakSpoofEnabled(activity, enabled));
                rows.actionRow(privacy, android.R.drawable.ic_menu_recent_history, "Streak days",
                        LocketSettings.getStreakSpoofDays() > 0
                                ? LocketSettings.getStreakSpoofDays() + " days"
                                : "Real streak",
                        this::showStreakDaysDialog);
            }
            if (LocketSettings.isLocationSpoofPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_myplaces, "[Indev] Spoof location",
                        "Reports custom coordinates to the weather/location overlays, "
                                + "so weather shows for the spoofed place. Applies after restart.",
                        LocketSettings.isLocationSpoofEnabled(),
                        enabled -> LocketSettings.setLocationSpoofEnabled(activity, enabled));
                rows.actionRow(privacy, android.R.drawable.ic_menu_myplaces, "Spoof coordinates",
                        LocketSettings.hasSpoofCoordinates()
                                ? String.format(java.util.Locale.US, "%.4f, %.4f",
                                        LocketSettings.getSpoofLatitude(),
                                        LocketSettings.getSpoofLongitude())
                                : "Real location",
                        this::showSpoofCoordinatesDialog);
            }
            if (LocketSettings.isTimeSpoofPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_recent_history, "[Indev] Spoof time",
                        "Freezes the app clock at a custom date/time for time-based "
                                + "overlays. Applies after restart; may affect cache timing.",
                        LocketSettings.isTimeSpoofEnabled(),
                        enabled -> LocketSettings.setTimeSpoofEnabled(activity, enabled));
                rows.actionRow(privacy, android.R.drawable.ic_menu_recent_history, "Spoofed time",
                        spoofTimeDescription(),
                        this::showTimeSpoofDialog);
            }
            if (LocketSettings.isHideAccountDetailsPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_lock_lock,
                        "[Indev] Hide email & phone in settings",
                        "[Indev] Covers your email address and phone number on the "
                                + "settings screen. Best effort; may not apply everywhere. "
                                + "Applies immediately.",
                        LocketSettings.isHideAccountDetailsEnabled(),
                        enabled -> LocketSettings.setHideAccountDetailsEnabled(activity, enabled));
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
                                "Firebase follows this switch immediately; the other SDKs " +
                                "stay off while the patch is applied.",
                        LocketSettings.isTelemetryDisabled(activity), disabled -> {
                            LocketSettings.setTelemetryDisabled(activity, disabled);
                            LocketTelemetry.apply(activity);
                        });
            }
            if (LocketSettings.isHideFromRecentsPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_recent_history,
                        "Hide Locket in recents",
                        "Blanks Locket's card in the recents/overview screen. "
                                + "Applies immediately on Android 14+.",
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
            if (LocketSettings.isPrivacyChoicesPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_manage,
                        "Privacy Choices setting",
                        "Shows the Privacy Choices row in Locket settings. "
                                + "Applies after restart.",
                        LocketSettings.isPrivacyChoicesEnabled(),
                        enabled -> LocketSettings.setPrivacyChoicesEnabled(activity, enabled));
            }
            if (LocketSettings.isUploadFailureNotificationsPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_send,
                        "Upload failure notifications",
                        "Notifies you when a moment upload fails. Applies after restart.",
                        LocketSettings.isUploadFailureNotificationsEnabled(),
                        enabled -> LocketSettings.setUploadFailureNotificationsEnabled(
                                activity, enabled));
            }
            if (LocketSettings.isDailyReminderSilencerPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_view,
                        "Disable daily reminders",
                        "Stops Locket's scheduled daily reminder notifications. "
                                + "Applies after restart.",
                        LocketSettings.isDailyReminderSilencerEnabled(),
                        enabled -> LocketSettings.setDailyReminderSilencerEnabled(
                                activity, enabled));
            }
            if (LocketSettings.isStoreReviewSilencerPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_view,
                        "Disable store review prompts",
                        "Stops Locket asking you to review it on the Play Store. "
                                + "Applies after restart.",
                        LocketSettings.isStoreReviewSilencerEnabled(),
                        enabled -> LocketSettings.setStoreReviewSilencerEnabled(
                                activity, enabled));
            }
            if (LocketSettings.isHideReferralPopupsPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_view,
                        "Hide rewarded referral popups",
                        "Stops rewarded-referral popups from appearing. "
                                + "Applies after restart.",
                        LocketSettings.isHideReferralPopupsEnabled(),
                        enabled -> LocketSettings.setHideReferralPopupsEnabled(
                                activity, enabled));
            }
            if (LocketSettings.isBiometricLockPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_manage,
                        "App biometric lock",
                        "Asks for fingerprint, face, or device PIN after the timeout "
                                + "in the background. Takes effect immediately.",
                        LocketSettings.isBiometricLockEnabled(),
                        enabled -> LocketSettings.setBiometricLockEnabled(activity, enabled));
                rows.actionRow(privacy, android.R.drawable.ic_menu_manage, "Lock timeout",
                        biometricTimeoutDescription(LocketSettings.getBiometricTimeoutSec()),
                        this::showBiometricTimeoutDialog);
            }
            if (LocketSettings.isNotificationShieldPatchApplied()) {
                rows.switchRow(privacy, android.R.drawable.ic_menu_manage,
                        "Notification privacy shield",
                        "Silences push notifications (no sender or message previews) "
                                + "while on; widget updates pause too. Takes effect "
                                + "immediately.",
                        LocketSettings.isNotificationShieldEnabled(),
                        enabled -> LocketSettings.setNotificationShieldEnabled(
                                activity, enabled));
            }
            addSection(column, "Privacy", privacy);
        }
    }

    private void addDebugSection(LinearLayout column) {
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
        if (LocketSettings.isRemoteConfigExplorerPatchApplied()) {
            java.util.Map<String, String> snapshot = LocketSettings.getLastSnapshot();
            rows.actionRow(debug, android.R.drawable.ic_menu_info_details, "Remote Config",
                    snapshot == null ? "No snapshot captured yet"
                            : snapshot.size() + " feature-config keys from the last snapshot",
                    this::showRemoteConfigDialog);
        }
        if (LocketSettings.isConfigEditorPatchApplied()) {
            int overrideCount = LocketSettings.getConfigOverrides().size();
            rows.switchRow(debug, android.R.drawable.ic_menu_edit, "Config overrides",
                    "Applies your edited feature-config values on top of everything else. "
                            + "With none set, stock values are used. Applies after restart.",
                    LocketSettings.isConfigOverridesEnabled(),
                    enabled -> LocketSettings.setConfigOverridesEnabled(activity, enabled));
            rows.actionRow(debug, android.R.drawable.ic_menu_edit, "Edit hidden config",
                    overrideCount == 0 ? "No overrides — stock values"
                            : overrideCount + " override(s) active",
                    this::showConfigEditorDialog);
        }
        rows.actionRow(debug, android.R.drawable.ic_menu_sort_by_size, "View logs",
                "Saved extension messages plus recent native logcat.",
                this::showLogsDialog);
        rows.actionRow(debug, android.R.drawable.ic_menu_share, "Export logs",
                "Saves a report with native logcat and opens the share sheet.",
                () -> LocketLogger.exportReport(activity));
        addSection(column, "Debug", debug);
    }

    private void addExtraSection(LinearLayout column) {
        LinearLayout extra = rows.card();
        rows.switchRow(extra, android.R.drawable.ic_media_pause, "Pause Locket Extra",
                "Skips runtime hooks. Applies after refresh/restart.",
                LocketSettings.isPaused(activity),
                paused -> LocketSettings.setPaused(activity, paused));
        rows.actionRow(extra, android.R.drawable.ic_menu_rotate, "Restart Locket",
                "Closes and reopens Locket so changed settings take effect.",
                this::restartLocket);
        addSection(column, "Locket Extra", extra);
    }

    private void addAboutSection(LinearLayout column) {
        LinearLayout about = rows.card();
        rows.actionRow(about, android.R.drawable.ic_menu_revert, "Reset settings",
                "Clears the menu's saved settings.", this::confirmReset);
        rows.infoRow(about, android.R.drawable.ic_menu_info_details, "App version", appVersion());
        rows.infoRow(about, android.R.drawable.ic_menu_agenda, "Patch bundle",
                BUNDLE_NAME + " " + bundleVersion());
        rows.actionRow(about, android.R.drawable.ic_menu_share, "Donate",
                "Supports development via Ko-fi. Opens in your browser.",
                this::openDonationLink);
        rows.actionRow(about, android.R.drawable.ic_menu_agenda, "Owner",
                "toidicakhia — official repository. Opens in your browser.",
                () -> openExternalUrl("https://github.com/toidicakhia/morphe-app-patches"));
        rows.actionRow(about, android.R.drawable.ic_menu_manage, "Collaborator / Maintainer",
                "dinokhoa. Opens in your browser.",
                () -> openExternalUrl("https://github.com/n0td1n0kh0a"));
        rows.actionRow(about, android.R.drawable.ic_menu_edit, "Patches",
                "Adapted from Akira (RyuuseiAkira/locket-patches). Opens in your browser.",
                () -> openExternalUrl("https://github.com/RyuuseiAkira/locket-patches"));
        rows.infoRow(about, android.R.drawable.ic_menu_info_details, "Disclaimer",
                "If you paid for this build, or got it from anywhere other than the "
                        + "owner's official repository above, you are using a fake or "
                        + "replica version. Only download from the official source.");
        addSection(column, "About", about);
    }

    private void refreshContent() {
        if (contentScroll == null) {
            return;
        }
        int restoreScrollY = contentScroll.getScrollY();
        contentScroll.removeAllViews();
        LinearLayout column = createColumn();
        beginSectionBuild(column, restoreScrollY);
        contentScroll.addView(column, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        // 🐉 extra-dialog-469495
        scheduleRemainingSections();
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

    private String spoofTimeDescription() {
        long millis = LocketSettings.getTimeSpoofMillis();
        if (millis <= 0) {
            return "Not set";
        }
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                .format(new java.util.Date(millis));
    }

    private void showStreakDaysDialog() {
        EditText input = new EditText(activity);
        input.setHint("0 = real streak");
        input.setText(LocketSettings.getStreakSpoofDays() > 0
                ? String.valueOf(LocketSettings.getStreakSpoofDays()) : "");
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(activity)
                .setTitle("Spoofed streak days")
                .setMessage("Enter the streak count to display (0-36500). 0 or empty = your real streak.")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    int days = 0;
                    if (!text.isEmpty()) {
                        try {
                            days = Integer.parseInt(text);
                        } catch (NumberFormatException ignored) {
                            days = 0;
                        }
                    }
                    LocketSettings.setStreakSpoofDays(activity, days);
                    LocketSettings.flush(activity);
                    refreshContent();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showSpoofCoordinatesDialog() {
        EditText input = new EditText(activity);
        input.setHint("35.6762, 139.6503 for Tokyo");
        if (LocketSettings.hasSpoofCoordinates()) {
            input.setText(String.format(java.util.Locale.US, "%.4f, %.4f",
                    LocketSettings.getSpoofLatitude(), LocketSettings.getSpoofLongitude()));
        }
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(activity)
                .setTitle("Spoof coordinates")
                .setMessage("Enter latitude, longitude. Leave empty and Save to use your real location.")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    String[] parts = text.split("[,\\s]+");
                    if (text.isEmpty()) {
                        LocketSettings.setSpoofCoordinates(activity, Double.NaN, Double.NaN);
                        LocketSettings.flush(activity);
                    } else if (parts.length == 2) {
                        try {
                            LocketSettings.setSpoofCoordinates(activity,
                                    Double.parseDouble(parts[0]),
                                    Double.parseDouble(parts[1]));
                            LocketSettings.flush(activity);
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    refreshContent();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showTimeSpoofDialog() {
        EditText input = new EditText(activity);
        input.setHint("2026-12-25 09:30");
        if (LocketSettings.getTimeSpoofMillis() > 0) {
            input.setText(spoofTimeDescription());
        }
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(activity)
                .setTitle("Spoofed time")
                .setMessage("Enter a date and time (yyyy-MM-dd HH:mm, device timezone). "
                        + "Leave empty and Save to clear.")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    long millis = 0;
                    if (!text.isEmpty()) {
                        try {
                            millis = new java.text.SimpleDateFormat(
                                    "yyyy-MM-dd HH:mm", java.util.Locale.US)
                                    .parse(text).getTime();
                        } catch (Exception ignored) {
                            millis = 0;
                        }
                    }
                    LocketSettings.setTimeSpoofMillis(activity, millis);
                    LocketSettings.flush(activity);
                    refreshContent();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showFriendInfoDialog() {
        EditText input = new EditText(activity);
        input.setHint("@username or user id");
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(activity)
                .setTitle("Friend info")
                .setMessage("Enter a username or user id to look up.")
                .setView(input)
                .setPositiveButton("Look up", (dialog, which) -> {
                    String query = input.getText().toString().trim();
                    if (query.isEmpty()) {
                        return;
                    }
                    Toast.makeText(activity, "Looking up " + query + "…",
                            Toast.LENGTH_SHORT).show();
                    new Thread(() -> {
                        String info = me.toidicakhia.extension.locket.friends
                                .LocketUsernameLookup.describeUserBlocking(query);
                        activity.runOnUiThread(() -> new AlertDialog.Builder(activity)
                                .setTitle("Friend info")
                                .setMessage(info)
                                .setPositiveButton("Close", null)
                                .show());
                    }, "locket-friend-info").start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCameraFilmStyleDialog() {
        me.toidicakhia.extension.locket.camera.LocketFilmStyle.Preset[] presets =
                me.toidicakhia.extension.locket.camera.LocketFilmStyle.presets();
        String[] labels = new String[presets.length];
        for (int i = 0; i < presets.length; i++) {
            labels[i] = presets[i].label;
        }
        new AlertDialog.Builder(activity)
                .setTitle("Camera film style")
                .setItems(labels, (dialog, which) -> {
                    LocketSettings.setCameraFilmStyle(activity, presets[which].id);
                    LocketSettings.flush(activity);
                    Toast.makeText(activity, "Film style applies to new captures",
                            Toast.LENGTH_SHORT).show();
                    refreshContent();
                })
                .show();
    }

    private String zoomTapStopsDescription() {
        String custom = LocketSettings.getZoomTapStopsText();
        return custom.isEmpty() ? "Default (0.5, 1, 2, 3, 5)" : custom;
    }

    private void showZoomTapStopsDialog() {
        EditText input = new EditText(activity);
        input.setHint("0.5 1 2 3 5");
        input.setText(LocketSettings.getZoomTapStopsText());
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(activity)
                .setTitle("Zoom tap stops")
                .setMessage("Enter up to 8 zoom ratios separated by spaces "
                        + "(for example: 0.5 1 1.5 2 3 5). Stored stops cycle "
                        + "in order, limited to the lens range.")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    LocketSettings.setZoomTapStops(activity, input.getText().toString());
                    LocketSettings.flush(activity);
                    Toast.makeText(activity, "Zoom stops updated", Toast.LENGTH_SHORT).show();
                    refreshContent();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCustomQuickReactionsDialog() {
        EditText input = new EditText(activity);
        input.setHint("💛 🔥 😂 👍 💀");
        input.setText(String.join(
                " ", LocketSettings.getCustomQuickReactionsList()));
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(activity)
                .setTitle("Custom quick reactions")
                .setMessage("Enter up to 20 emojis separated by spaces. They replace "
                        + "the whole quick-reaction row.")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    LocketSettings.setCustomQuickReactions(
                            activity, input.getText().toString());
                    LocketSettings.setCustomQuickReactionsEnabled(activity, true);
                    LocketSettings.flush(activity);
                    Toast.makeText(activity, "Reactions apply after restart",
                            Toast.LENGTH_SHORT).show();
                    refreshContent();
                })
                .setNegativeButton("Cancel", null)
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

    private static String goldColorDescription(String color) {
        String name;
        switch (color == null ? "" : color.toUpperCase(java.util.Locale.US)) {
            case "#FFD871":
                name = "Light yellow";
                break;
            case "#FF2D65":
                name = "Hot pink";
                break;
            case "#19F1FF":
                name = "Cyan";
                break;
            case "#88FF6A":
                name = "Lime";
                break;
            case "#EAAAFF":
                name = "Lavender";
                break;
            case "#FFB800":
                name = "Amber";
                break;
            case "#FFFFFF":
                name = "White";
                break;
            case "#000000":
                name = "Black";
                break;
            default:
                name = "Locket yellow";
                break;
        }
        return name + ". Applies after restart.";
    }

    private void showGoldColorDialog() {
        String[] labels = {
                "Locket yellow",
                "Light yellow",
                "Hot pink",
                "Cyan",
                "Lime",
                "Lavender",
                "Amber",
                "White",
                "Black"
        };
        String[] colors = {
                "#FFB703",
                "#FFD871",
                "#FF2D65",
                "#19F1FF",
                "#88FF6A",
                "#EAAAFF",
                "#FFB800",
                "#FFFFFF",
                "#000000"
        };
        new AlertDialog.Builder(activity)
                .setTitle("Gold colour")
                .setItems(labels, (dialog, which) -> {
                    LocketSettings.setGoldColor(activity, colors[which]);
                    LocketSettings.flush(activity);
                    Toast.makeText(activity, "Gold colour applies after restart", Toast.LENGTH_SHORT)
                            .show();
                    refreshContent();
                })
                .show();
    }

    private static String videoSizeDescription(int size) {
        if (size <= 0) {
            return "Auto (fit 6 MiB). Applies to the next video.";
        }
        return size + "x" + size + ". Applies to the next video.";
    }

    private void showVideoSizeDialog() {
        String[] labels = {
                "Auto (fit 6 MiB)",
                "720x720",
                "576x576",
                "480x480",
                "368x368",
                "256x256",
                "176x176"
        };
        int[] sizes = {0, 720, 576, 480, 368, 256, 176};
        new AlertDialog.Builder(activity)
                .setTitle("Video size")
                .setItems(labels, (dialog, which) -> {
                    LocketSettings.setVideoSizePx(activity, sizes[which]);
                    LocketSettings.flush(activity);
                    Toast.makeText(activity, "Video size applies to the next video", Toast.LENGTH_SHORT)
                            .show();
                    refreshContent();
                })
                .show();
    }

    private static String maxVideoLengthDescription(int seconds) {
        return seconds + " seconds. Recordings stop at this length. Applies to "
                + "the next video you record.";
    }

    private void showMaxVideoLengthDialog() {
        showSliderDialog(
                "Max recording time",
                LocketSettings.MIN_MAX_VIDEO_LENGTH_SECONDS,
                LocketSettings.MAX_MAX_VIDEO_LENGTH_SECONDS,
                1,
                LocketSettings.getMaxVideoLengthSeconds(),
                " seconds",
                "Camera recordings stop at this length. Gallery videos are not "
                        + "limited by this value. Applies to the next video you "
                        + "record.",
                seconds -> {
                    LocketSettings.setMaxVideoLengthSeconds(activity, seconds);
                    rows.setDescription(maxVideoLengthRow, maxVideoLengthDescription(seconds));
                }
        );
    }

    private static String widgetRefreshDescription(int minutes) {
        return minutes + (minutes == 1 ? " minute" : " minutes")
                + ". Applies after restart.";
    }

    private void showWidgetRefreshDialog() {
        showSliderDialog(
                "Widget refresh interval",
                LocketSettings.MIN_WIDGET_REFRESH_MINUTES,
                LocketSettings.MAX_WIDGET_REFRESH_MINUTES,
                1,
                LocketSettings.getWidgetRefreshMinutes(),
                " minutes",
                "How often the widget asks Locket for new Lockets. The alarm is "
                        + "rescheduled on restart, so the new interval applies then.",
                minutes -> {
                    LocketSettings.setWidgetRefreshMinutes(activity, minutes);
                    rows.setDescription(widgetRefreshRow, widgetRefreshDescription(minutes));
                }
        );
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
        return percent + "%. Full-photo quality; lower is smaller and faster. "
                + "Applies to the next photo.";
    }

    private static String videoQualityDescription(int kbps) {
        return kbps + " kbps. Higher keeps more detail but uploads a larger file. "
                + "Applies to the next video.";
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(rows.sectionHeader(title));
        column.addView(card);
    }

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

    private void openExternalUrl(String url) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException ignored) {
            Toast.makeText(activity, "Couldn't open the link.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRemoteConfigDialog() {
        java.util.Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        TextView body = new TextView(activity);
        body.setTextSize(11);
        body.setTypeface(android.graphics.Typeface.MONOSPACE);
        body.setTextColor(style.primaryText);
        body.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        if (snapshot == null || snapshot.isEmpty()) {
            body.setText("No feature-config snapshot captured yet. "
                    + "Restart Locket once with this patch applied, then check again.");
        } else {
            StringBuilder text = new StringBuilder();
            java.util.List<String> keys =
                    new java.util.ArrayList<>(snapshot.keySet());
            java.util.Collections.sort(keys);
            for (String key : keys) {
                String value = snapshot.get(key);
                if (value != null && value.length() > 160) {
                    value = value.substring(0, 160) + "…";
                }
                text.append(key).append(" = ").append(value).append("\n\n");
            }
            body.setText(text.toString().trim());
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);
        new AlertDialog.Builder(activity)
                .setTitle("Remote Config snapshot")
                .setView(scroll)
                .setNegativeButton("Close", null)
                .show();
    }

    private void showConfigEditorDialog() {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(style.dp(20), style.dp(20), style.dp(20), style.dp(12));
        content.setBackground(style.rounded(style.cardSurface, SettingsStyle.CARD_RADIUS_DP));

        TextView title = style.text("Config editor", 22f, style.primaryText, style.mediumTypeface);
        content.addView(title);
        TextView hint = style.text(
                "Every hidden feature-config key from the last snapshot. Tap a key to edit "
                        + "its value — your overrides win over all other toggles and apply "
                        + "after restart. Unedited keys keep stock values.",
                13f, style.secondaryText, null);
        hint.setPadding(0, style.dp(6), 0, style.dp(12));
        content.addView(hint);

        EditText search = new EditText(activity);
        search.setHint("Search keys");
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT);
        search.setTextColor(style.primaryText);
        search.setHintTextColor(style.secondaryText);
        search.setBackground(style.rounded(0x22FFFFFF, 12));
        search.setPadding(style.dp(14), style.dp(10), style.dp(14), style.dp(10));
        content.addView(search, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout rowsBox = new LinearLayout(activity);
        rowsBox.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(rowsBox);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollParams.topMargin = style.dp(12);
        content.addView(scroll, scrollParams);

        Runnable rebuild = () -> rebuildConfigRows(rowsBox, search);
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                rebuild.run();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        rebuild.run();

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setPadding(0, style.dp(12), 0, 0);
        TextView addKey = style.text("Add key", 14f, style.accent, style.mediumTypeface);
        addKey.setPadding(style.dp(8), style.dp(10), style.dp(20), style.dp(10));
        addKey.setOnClickListener(view -> {
            EditText keyInput = new EditText(activity);
            keyInput.setHint("android_some_feature_enabled");
            keyInput.setSingleLine(true);
            new AlertDialog.Builder(activity)
                    .setTitle("New config key")
                    .setView(keyInput)
                    .setPositiveButton("Next", (d, which) -> {
                        String newKey = keyInput.getText().toString().trim();
                        if (newKey.matches("[A-Za-z0-9_.\\-]{1,128}")) {
                            showConfigValueEditor(newKey, rebuild);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        footer.addView(addKey);
        TextView clearAll = style.text("Clear overrides", 14f, style.secondaryText,
                style.mediumTypeface);
        clearAll.setPadding(style.dp(8), style.dp(10), style.dp(20), style.dp(10));
        clearAll.setOnClickListener(view -> new AlertDialog.Builder(activity)
                .setTitle("Clear all overrides?")
                .setMessage("Removes every edited config value. Stock values apply again after restart.")
                .setPositiveButton("Clear", (d, which) -> {
                    LocketSettings.clearConfigOverrides(activity);
                    LocketSettings.flush(activity);
                    rebuild.run();
                    Toast.makeText(activity, "Overrides cleared. Restart Locket to apply.",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show());
        footer.addView(clearAll);
        TextView close = style.text("Close", 14f, style.accent, style.mediumTypeface);
        close.setPadding(style.dp(8), style.dp(10), style.dp(8), style.dp(10));
        close.setOnClickListener(view -> dialog.dismiss());
        footer.addView(close);
        content.addView(footer);

        dialog.setContentView(content);
        dialog.getWindow().setLayout(
                (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.94),
                (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.82));
        dialog.show();
    }

    private static String configValuePreview(String value) {
        if (value == null || value.isEmpty()) {
            return "(empty)";
        }
        String flat = value.replace('\n', ' ');
        return flat.length() > 90 ? flat.substring(0, 90) + "…" : flat;
    }

    private void rebuildConfigRows(LinearLayout rowsBox, EditText search) {
        String filter = search.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
        rowsBox.removeAllViews();
        java.util.Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        java.util.Map<String, String> overrides = LocketSettings.getConfigOverrides();
        java.util.TreeSet<String> keys = new java.util.TreeSet<>();
        if (snapshot != null) {
            keys.addAll(snapshot.keySet());
        }
        keys.addAll(overrides.keySet());
        int shown = 0;
        for (String key : keys) {
            if (!filter.isEmpty() && !key.toLowerCase(java.util.Locale.ROOT).contains(filter)) {
                continue;
            }
            if (++shown > 300) {
                TextView more = style.text("…refine search to see more", 13f,
                        style.secondaryText, null);
                more.setPadding(0, style.dp(8), 0, style.dp(8));
                rowsBox.addView(more);
                break;
            }
            boolean overridden = overrides.containsKey(key);
            String effective = overridden ? overrides.get(key)
                    : snapshot == null ? "" : snapshot.get(key);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(style.dp(10), style.dp(8), style.dp(10), style.dp(8));
            row.setBackground(style.rounded(overridden ? 0x33FFB000 : 0x18FFFFFF, 10));
            TextView keyView = style.text(key, 13f,
                    overridden ? style.accent : style.primaryText, style.mediumTypeface);
            row.addView(keyView);
            TextView valueView = style.text(
                    configValuePreview(effective)
                            + (overridden ? "  • overridden" : ""),
                    12f, style.secondaryText, null);
            row.addView(valueView);
            row.setOnClickListener(view -> showConfigValueEditor(key, () -> rebuildConfigRows(rowsBox, search)));
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowParams.topMargin = style.dp(6);
            rowsBox.addView(row, rowParams);
        }
        if (shown == 0) {
            TextView empty = style.text(
                    "No keys yet. Restart Locket once so a config snapshot is captured, "
                            + "or tap Add key to create an override by hand.",
                    13f, style.secondaryText, null);
            empty.setPadding(0, style.dp(12), 0, style.dp(12));
            rowsBox.addView(empty);
        }
    }

    private void showConfigValueEditor(String key, Runnable onChanged) {
        java.util.Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        java.util.Map<String, String> overrides = LocketSettings.getConfigOverrides();
        String snapshotValue = snapshot == null ? null : snapshot.get(key);
        String current = overrides.containsKey(key) ? overrides.get(key) : snapshotValue;

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(style.dp(16), style.dp(4), style.dp(16), 0);
        EditText input = new EditText(activity);
        input.setText(current == null ? "" : current);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setTextColor(style.primaryText);
        box.addView(input);
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, style.dp(10), 0, 0);
        String trimmed = current == null ? "" : current.trim();
        if ("true".equalsIgnoreCase(trimmed) || "false".equalsIgnoreCase(trimmed)
                || "1".equals(trimmed) || "0".equals(trimmed)) {
            TextView toggle = style.text("Toggle", 14f, style.accent, style.mediumTypeface);
            toggle.setPadding(style.dp(8), style.dp(8), style.dp(20), style.dp(8));
            toggle.setOnClickListener(view -> {
                String flipped;
                if ("true".equalsIgnoreCase(trimmed)) {
                    flipped = "false";
                } else if ("false".equalsIgnoreCase(trimmed)) {
                    flipped = "true";
                } else {
                    flipped = "1".equals(trimmed) ? "0" : "1";
                }
                LocketSettings.setConfigOverride(activity, key, flipped);
                LocketSettings.flush(activity);
                onChanged.run();
                Toast.makeText(activity, key + " = " + flipped + " (applies after restart)",
                        Toast.LENGTH_SHORT).show();
            });
            actions.addView(toggle);
        }
        if (overrides.containsKey(key)) {
            TextView remove = style.text("Remove override", 14f, style.secondaryText,
                    style.mediumTypeface);
            remove.setPadding(style.dp(8), style.dp(8), style.dp(20), style.dp(8));
            remove.setOnClickListener(view -> {
                LocketSettings.setConfigOverride(activity, key, null);
                LocketSettings.flush(activity);
                onChanged.run();
            });
            actions.addView(remove);
        }
        box.addView(actions);

        String message = snapshotValue == null
                ? "Not present in the last snapshot; saving creates an override."
                : "Stock value: " + configValuePreview(snapshotValue)
                        + (overrides.containsKey(key) ? "\nCurrently overridden." : "");
        new AlertDialog.Builder(activity)
                .setTitle(key)
                .setMessage(message)
                .setView(box)
                .setPositiveButton("Save override", (d, which) -> {
                    LocketSettings.setConfigOverride(activity, key,
                            input.getText().toString());
                    LocketSettings.flush(activity);
                    onChanged.run();
                    Toast.makeText(activity, "Saved. Restart Locket to apply.",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String biometricTimeoutDescription(int seconds) {
        if (seconds <= 0) {
            return "Immediately";
        }
        if (seconds < 60) {
            return seconds + " seconds";
        }
        if (seconds == 60) {
            return "1 minute";
        }
        return (seconds / 60) + " minutes";
    }

    private void showBiometricTimeoutDialog() {
        String[] labels = {"Immediately", "30 seconds", "1 minute", "5 minutes", "15 minutes"};
        int[] values = {0, 30, 60, 300, 900};
        new AlertDialog.Builder(activity)
                .setTitle("Lock timeout")
                .setItems(labels, (dialog, which) -> {
                    LocketSettings.setBiometricTimeoutSec(activity, values[which]);
                    LocketSettings.flush(activity);
                    Toast.makeText(activity, "Lock timeout updated", Toast.LENGTH_SHORT).show();
                    refreshContent();
                })
                .show();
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
            LocketSettings.flush(activity);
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

    private static volatile Typeface cachedRegularTypeface;
    private static volatile Typeface cachedMediumTypeface;
    private static volatile boolean typefacesLoaded;

    private static SettingsStyle createStyle(Activity activity) {
        Typeface regular = cachedRegularTypeface;
        Typeface medium = cachedMediumTypeface;
        if (!typefacesLoaded) {
            synchronized (LocketExtraDialog.class) {
                if (!typefacesLoaded) {
                    try {
                        regular = Typeface.createFromAsset(
                                activity.getAssets(), "fonts/ProximaSoft.otf");
                    } catch (RuntimeException ignored) {

                    }
                    try {
                        medium = Typeface.createFromAsset(
                                activity.getAssets(), "fonts/ProximaSoftMedium.otf");
                    } catch (RuntimeException ignored) {

                    }
                    cachedRegularTypeface = regular;
                    cachedMediumTypeface = medium;
                    typefacesLoaded = true;
                } else {
                    regular = cachedRegularTypeface;
                    medium = cachedMediumTypeface;
                }
            }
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
