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
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

import me.toidicakhia.extension.BuildConfig;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.camera.LocketBrightnessBoost;
import me.toidicakhia.extension.locket.camera.LocketDisableHaptics;
import me.toidicakhia.extension.locket.camera.LocketDraftDialog;
import me.toidicakhia.extension.locket.camera.LocketDraftOverlay;
import me.toidicakhia.extension.locket.camera.LocketDraftStore;
import me.toidicakhia.extension.locket.camera.LocketGridOverlay;
import me.toidicakhia.extension.locket.camera.LocketHighRefreshRate;
import me.toidicakhia.extension.locket.camera.LocketKeepAwake;
import me.toidicakhia.extension.locket.captions.LocketCaptionPresets;
import me.toidicakhia.extension.locket.captions.LocketCustomCaptionsDialog;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.debug.LocketUploadDebug;
import me.toidicakhia.extension.locket.privacy.LocketAccountPrivacy;
import me.toidicakhia.extension.locket.privacy.LocketHideFromRecents;
import me.toidicakhia.extension.locket.privacy.LocketScreenshotPrivacy;
import me.toidicakhia.extension.locket.privacy.LocketTelemetry;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.widget.LocketCustomWidget;
import me.toidicakhia.extension.patchesmenu.SettingsRows;
import me.toidicakhia.extension.patchesmenu.SettingsStyle;
import me.toidicakhia.extension.shared.settings.BoolSetting;
import me.toidicakhia.extension.shared.settings.IntSetting;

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
    private LinearLayout widgetBlurStrengthRow;
    private LinearLayout savedDraftsRow;
    private LinearLayout customCaptionsSwitchRow;
    private LinearLayout customCaptionsStudioRow;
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
        widgetBlurStrengthRow = null;
        savedDraftsRow = null;
        customCaptionsSwitchRow = null;
        customCaptionsStudioRow = null;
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

        if (LocketSettings.UNLOCK_GOLD.isApplied()
                || LocketSettings.GOLD_COLOR.isApplied()
                || LocketSettings.HIDE_GOLD_BUTTON.isApplied()
                || LocketSettings.YEAR_OF_HORSE_ICON.isApplied()
                || LocketSettings.UNLOCK_ALL_GATED.isApplied()) {
            LinearLayout gold = rows.card();
            switchSetting(gold, LocketSettings.UNLOCK_ALL_GATED, android.R.drawable.btn_star_big_on, "Unlock all gated features");
            switchSetting(gold, LocketSettings.UNLOCK_GOLD, android.R.drawable.btn_star_big_on, "Unlock Locket Gold");
            switchSetting(gold, LocketSettings.FEATURE_GATES, android.R.drawable.ic_menu_manage, "Force feature gates");
            if (LocketSettings.GOLD_COLOR.isApplied()) {
                rows.actionRow(gold, android.R.drawable.ic_menu_edit, "Gold colour",
                        LocketSettings.GOLD_COLOR.description(), this::showGoldColorDialog);
            }
            switchSetting(gold, LocketSettings.HIDE_GOLD_BUTTON, android.R.drawable.btn_star_big_on, "Hide Gold subscribe button");
            switchSetting(gold, LocketSettings.YEAR_OF_HORSE_ICON, android.R.drawable.btn_star_big_on, "Year of the Horse icon");
            addSection(column, "Gold", gold);
        }
    }

    private void addAppearanceSection(LinearLayout column) {
        if (LocketSettings.CUSTOM_FONT.isApplied()
                || LocketSettings.OLED_BLACK.isApplied()
                || LocketSettings.DISABLE_HAPTICS.isApplied()
                || LocketSettings.HIGH_REFRESH_RATE.isApplied()
                || LocketSettings.HIDE_UI_CLUTTER.isApplied()
                || LocketSettings.HIDE_TIPS.isApplied()
                || LocketSettings.FULL_RES_AVATAR.isApplied()) {
            LinearLayout appearance = rows.card();
            if (LocketSettings.OLED_BLACK.isApplied()) {
                switchSetting(appearance, android.R.drawable.ic_menu_view, "Pure black for OLED",
                        LocketSettings.OLED_BLACK, enabled -> {
                            if (enabled) {
                                me.toidicakhia.extension.locket.ui.LocketOledTheme.apply(activity);
                            } else {
                                Toast.makeText(activity,
                                        "Restart Locket to restore stock surfaces.",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
            }
            if (LocketSettings.CUSTOM_FONT.isApplied()) {
                rows.actionRow(appearance, android.R.drawable.ic_menu_edit, "Font",
                        LocketSettings.CUSTOM_FONT.description(), this::showFontDialog);
            }
            switchSetting(appearance, LocketSettings.DISABLE_HAPTICS, android.R.drawable.ic_menu_manage, "Disable haptic feedback", enabled -> LocketDisableHaptics.apply(activity));
            switchSetting(appearance, LocketSettings.HIGH_REFRESH_RATE, android.R.drawable.ic_menu_manage, "High refresh rate (120Hz)", enabled -> LocketHighRefreshRate.apply(activity));
            switchSetting(appearance, LocketSettings.HIDE_UI_CLUTTER, android.R.drawable.ic_menu_view, "Hide UI clutter");
            switchSetting(appearance, LocketSettings.HIDE_TIPS, android.R.drawable.ic_menu_view, "Hide tips & discovery popups");
            switchSetting(appearance, LocketSettings.FULL_RES_AVATAR, android.R.drawable.ic_menu_gallery, "Full-res avatar viewer & save");
            addSection(column, "Appearance", appearance);
        }
    }

    private void addCameraSection(LinearLayout column) {
        if (LocketSettings.FAST_CAMERA.isApplied()
                || LocketSettings.BACK_CAMERA.isApplied()
                || LocketSettings.RECORD_VIDEO.isApplied()
                || LocketSettings.PHOTO_QUALITY.isApplied()
                || LocketSettings.MIRROR_FRONT.isApplied()
                || LocketSettings.KEEP_SCREEN_AWAKE.isApplied()
                || LocketSettings.CAMERA_BRIGHTNESS_BOOST.isApplied()
                || LocketSettings.CAMERA_GRID_OVERLAY.isApplied()
                || LocketSettings.VIDEO_NO_CROP.isApplied()
                || LocketSettings.PHOTO_NO_CROP.isApplied()
                || LocketSettings.MOTION_PHOTO_VIDEO.isApplied()
                || LocketSettings.ULTRAWIDE_CAMERA.isApplied()
                || LocketSettings.HQ_THUMBNAILS.isApplied()
                || LocketSettings.CAMERA_ROTATION.isApplied()
                || LocketSettings.AUTO_SAVE_SENT.isApplied()
                || LocketSettings.ZOOM_TAP_STOPS.isApplied()
                || LocketSettings.VOLUME_ZOOM.isApplied()
                || LocketSettings.FLASHLIGHT.isApplied()
                || LocketSettings.REMOVE_SHARE_WATERMARKS.isApplied()
                || LocketSettings.CAMERA_TIMER_ENABLED.isApplied()
                || LocketSettings.CAMERA_FILM_STYLE.isApplied()
                || LocketSettings.QUICK_SNAP.isApplied()
                || LocketSettings.PRO_MODE.isApplied()
                || LocketSettings.WATERMARK_FREE_DOWNLOAD.isApplied()
                || LocketSettings.MOMENT_DRAFTS.isApplied()) {
            LinearLayout camera = rows.card();
            if (LocketSettings.QUICK_SNAP.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_send, "Quick snap (Instant send)",
                        LocketSettings.QUICK_SNAP);
            }
            if (LocketSettings.PRO_MODE.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_manage, "Camera Pro Mode",
                        LocketSettings.PRO_MODE);
            }
            if (LocketSettings.WATERMARK_FREE_DOWNLOAD.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_save, "Watermark-free download",
                        LocketSettings.WATERMARK_FREE_DOWNLOAD);
            }
            if (LocketSettings.CAMERA_FILM_STYLE.isApplied()) {
                rows.actionRow(camera, android.R.drawable.ic_menu_camera, "Camera film style",
                        LocketSettings.CAMERA_FILM_STYLE.description(),
                        this::showCameraFilmStyleDialog);
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Show film button", LocketSettings.FILM_BUTTON_ENABLED, enabled -> {
                    Window activityWindow = activity.getWindow();
                    View decor = activityWindow != null ? activityWindow.getDecorView() : null;
                    View tint = decor != null
                            ? decor.findViewWithTag(me.toidicakhia.extension.locket.camera
                            .LocketFilmStyle.TINT_TAG)
                            : null;
                    if (tint != null) {
                        tint.invalidate();
                    }
                });
            }
            if (LocketSettings.MIRROR_FRONT.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Mirror front camera", LocketSettings.MIRROR_FRONT);
            }
            if (LocketSettings.BACK_CAMERA.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Default to back camera", LocketSettings.BACK_CAMERA);
            }
            if (LocketSettings.FAST_CAMERA.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Fast camera shutter", LocketSettings.FAST_CAMERA);
            }
            if (LocketSettings.RECORD_VIDEO.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_slideshow, "Record video", LocketSettings.RECORD_VIDEO);
                videoQualityRow = rows.actionRow(camera, android.R.drawable.ic_media_play,
                        "Video quality",
                        LocketSettings.VIDEO_BITRATE.description(),
                        this::showVideoQualityDialog);
            }
            if (LocketSettings.PHOTO_QUALITY.isApplied()) {
                photoQualityRow = rows.actionRow(camera, android.R.drawable.ic_menu_gallery,
                        "JPEG quality",
                        LocketSettings.PHOTO_QUALITY.description(),
                        this::showPhotoQualityDialog);
            }
            if (LocketSettings.VIDEO_NO_CROP.isApplied()) {
                rows.actionRow(camera, android.R.drawable.ic_menu_slideshow, "Video size",
                        LocketSettings.VIDEO_SIZE.description(),
                        this::showVideoSizeDialog);
                switchSetting(camera, android.R.drawable.ic_menu_slideshow, "Fit videos uncropped", LocketSettings.VIDEO_NO_CROP);
            }
            if (LocketSettings.MOTION_PHOTO_VIDEO.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_slideshow, "Upload motion photos as videos", LocketSettings.MOTION_PHOTO_VIDEO);
            }
            if (LocketSettings.CAMERA_TIMER_ENABLED.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Camera timer", LocketSettings.CAMERA_TIMER_ENABLED, enabled -> {
                    me.toidicakhia.extension.locket.camera.LocketTimer.refresh(activity);
                });
            }
            if (LocketSettings.PHOTO_NO_CROP.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_gallery, "Fit photos uncropped", LocketSettings.PHOTO_NO_CROP);
            }
            if (LocketSettings.RECORD_VIDEO.isApplied()) {
                maxVideoLengthRow = rows.actionRow(camera, android.R.drawable.ic_menu_recent_history,
                        "Max recording time",
                        LocketSettings.MAX_VIDEO_LENGTH_SECONDS.description(),
                        this::showMaxVideoLengthDialog);
            }
            if (LocketSettings.KEEP_SCREEN_AWAKE.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Keep screen awake", LocketSettings.KEEP_SCREEN_AWAKE, enabled -> {
                    LocketKeepAwake.apply(activity);
                });
            }
            if (LocketSettings.CAMERA_BRIGHTNESS_BOOST.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Camera brightness boost", LocketSettings.CAMERA_BRIGHTNESS_BOOST, enabled -> {
                    LocketBrightnessBoost.apply(activity);
                });
            }
            if (LocketSettings.CAMERA_GRID_OVERLAY.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Camera grid overlay", LocketSettings.CAMERA_GRID_OVERLAY, enabled -> {
                    LocketGridOverlay.apply(activity);
                });
            }
            if (LocketSettings.REMOVE_SHARE_WATERMARKS.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_share, "Remove share watermarks", LocketSettings.REMOVE_SHARE_WATERMARKS);
            }
            if (LocketSettings.ULTRAWIDE_CAMERA.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Ultrawide camera", LocketSettings.ULTRAWIDE_CAMERA);
            }
            if (LocketSettings.HQ_THUMBNAILS.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_gallery, "High-quality JPEG thumbnails", LocketSettings.HQ_THUMBNAILS);
            }
            if (LocketSettings.CAMERA_ROTATION.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Camera orientation rotation", LocketSettings.CAMERA_ROTATION);
            }
            if (LocketSettings.AUTO_SAVE_SENT.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_save, "Auto-save sent moments", LocketSettings.AUTO_SAVE_SENT);
            }
            if (LocketSettings.ZOOM_TAP_STOPS.isApplied()) {
                rows.actionRow(camera, android.R.drawable.ic_menu_camera, "Zoom tap stops",
                        zoomTapStopsDescription(), this::showZoomTapStopsDialog);
            }
            if (LocketSettings.VOLUME_ZOOM.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Volume key zoom", LocketSettings.VOLUME_ZOOM);
            }
            if (LocketSettings.FLASHLIGHT.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_camera, "Flashlight", LocketSettings.FLASHLIGHT, enabled -> {
                    me.toidicakhia.extension.locket.camera.LocketFlashlight.apply(activity);
                });
            }
            if (LocketSettings.MOMENT_DRAFTS.isApplied()) {
                switchSetting(camera, android.R.drawable.ic_menu_save, "Moment drafts", LocketSettings.MOMENT_DRAFTS, enabled -> {
                    LocketDraftOverlay.refresh(activity);
                });
                switchSetting(camera, android.R.drawable.ic_menu_view, "Show floating draft pill", LocketSettings.MOMENT_DRAFTS_SHOW_PILL, enabled -> {
                    LocketDraftOverlay.refresh(activity);
                });
                savedDraftsRow = rows.actionRow(camera, android.R.drawable.ic_menu_agenda,
                        "Saved drafts",
                        savedDraftsDescription(),
                        this::showSavedDraftsDialog);
            }
            addSection(column, "Camera", camera);
        }
    }

    private void addChatSection(LinearLayout column) {
        if (LocketSettings.UNSEND_MESSAGE.isApplied()
                || LocketSettings.DEFAULT_REACTION.isApplied()
                || LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.isApplied()) {
            LinearLayout chat = rows.card();
            if (LocketSettings.UNSEND_MESSAGE.isApplied()) {
                switchSetting(chat, android.R.drawable.ic_menu_send, "Unsend message", LocketSettings.UNSEND_MESSAGE);
            }
            if (LocketSettings.DEFAULT_REACTION.isApplied()) {
                rows.actionRow(chat, android.R.drawable.ic_menu_send, "Default reaction",
                        LocketSettings.DEFAULT_REACTION.description(),
                        this::showDefaultReactionDialog);
            }
            if (LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.isApplied()) {
                switchSetting(chat, android.R.drawable.ic_menu_send, "Custom quick reactions", LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED);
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
                () -> LocketToolsDialogs.showCelebFinder(activity, style));
        rows.actionRow(friends, android.R.drawable.ic_menu_info_details, "Friend info",
                "Look up a user by @username or uid: name, Gold status and more.",
                () -> LocketToolsDialogs.showFriendInfo(activity));
        if (LocketSettings.UNLOCK_SOCIAL.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_agenda, "Unlock Groups, Rollcall & Birthday", LocketSettings.UNLOCK_SOCIAL);
        }
        if (LocketSettings.QR_SCANNER.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_camera, "QR code scanner", LocketSettings.QR_SCANNER);
        }
        if (LocketSettings.RAISE_FRIEND_LIMIT.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_agenda, "Raise friend limit", LocketSettings.RAISE_FRIEND_LIMIT);
        }
        if (LocketSettings.USERNAME_SUGGESTIONS.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_edit, "Username suggestions", LocketSettings.USERNAME_SUGGESTIONS);
        }
        if (LocketSettings.FOF_SUGGESTIONS.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_agenda, "Friends-of-friends suggestions", LocketSettings.FOF_SUGGESTIONS);
        }
        if (LocketSettings.FRESHER_CACHE.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_agenda, "Fresher friend & profile cache", LocketSettings.FRESHER_CACHE);
        }
        if (LocketSettings.GROUPS_HEARTBEAT.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_agenda, "Groups heartbeat (data saver)", LocketSettings.GROUPS_HEARTBEAT);
        }
        if (LocketSettings.FRIEND_NICKNAMES_ENABLED.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_edit,
                    "Custom friend nicknames", LocketSettings.FRIEND_NICKNAMES_ENABLED);
            rows.actionRow(friends, android.R.drawable.ic_menu_edit,
                    "Manage friend nicknames",
                    "Set or remove custom nicknames for friends.",
                    this::showFriendNicknamesDialog);
        }
        if (LocketSettings.FRIEND_LAST_SEND_ENABLED.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_recent_history,
                    "Friend last locket timestamp", LocketSettings.FRIEND_LAST_SEND_ENABLED);
            rows.actionRow(friends, android.R.drawable.ic_menu_recent_history,
                    "Friend last locket sent",
                    "View when each friend last sent a Locket.",
                    this::showFriendLastSendDialog);
        }
        if (LocketSettings.DATA_SAVER.isApplied()) {
            switchSetting(friends, android.R.drawable.ic_menu_manage,
                    "Data saver (lower image quality)", LocketSettings.DATA_SAVER);
        }
        addSection(column, "Friends", friends);
    }

    private void addCaptionsSection(LinearLayout column) {
        if (LocketSettings.UNLOCK_ALL_OVERLAYS.isApplied()
                || LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied()) {
            LinearLayout captions = rows.card();
            if (LocketSettings.UNLOCK_ALL_OVERLAYS.isApplied()) {
                switchSetting(captions, android.R.drawable.ic_menu_edit, "Unlock all caption overlays", LocketSettings.UNLOCK_ALL_OVERLAYS);
            }
            if (LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied()) {
                customCaptionsSwitchRow = switchSetting(captions, android.R.drawable.ic_menu_edit, "Custom captions studio", LocketSettings.CUSTOM_CAPTIONS_STUDIO);
                customCaptionsStudioRow = rows.actionRow(captions, android.R.drawable.ic_menu_manage,
                        "Open Custom Captions Studio",
                        customCaptionsStudioDescription(),
                        this::showCustomCaptionsStudioDialog);
            }
            addSection(column, "Captions", captions);
        }
    }

    private void addWidgetSection(LinearLayout column) {
        if (LocketSettings.WIDGET_REFRESH_MINUTES.isApplied()
                || LocketSettings.CUSTOM_WIDGET.isApplied()
                || LocketSettings.WIDGET_FRIEND_FILTER.isApplied()) {
            LinearLayout widget = rows.card();
            if (LocketSettings.WIDGET_REFRESH_MINUTES.isApplied()) {
                widgetRefreshRow = rows.actionRow(widget, android.R.drawable.ic_menu_recent_history,
                        "Widget refresh interval",
                        LocketSettings.WIDGET_REFRESH_MINUTES.description(),
                        this::showWidgetRefreshDialog);
                switchSetting(widget, android.R.drawable.ic_lock_idle_lock,
                        "Pause widget refreshes at night", LocketSettings.WIDGET_PAUSE_NIGHT);
                rows.actionRow(widget, android.R.drawable.ic_menu_recent_history,
                        "Sleep hours window",
                        LocketSettings.WIDGET_NIGHT_START_HOUR.get() + ":00 - "
                                + LocketSettings.WIDGET_NIGHT_END_HOUR.get() + ":00",
                        this::showWidgetNightHoursDialog);
                switchSetting(widget, android.R.drawable.ic_lock_idle_low_battery,
                        "Pause widget on low battery", LocketSettings.WIDGET_PAUSE_LOW_BATTERY);
            }
            if (LocketSettings.CUSTOM_WIDGET.isApplied()) {
                switchSetting(widget, android.R.drawable.ic_menu_view, "Hide captions", LocketSettings.WIDGET_HIDE_CAPTIONS, enabled -> {
                    notifyWidgetChanged();
                });
                switchSetting(widget, android.R.drawable.ic_menu_view, "Hide sender avatar", LocketSettings.WIDGET_HIDE_SENDER_AVATAR, enabled -> {
                    notifyWidgetChanged();
                });
                switchSetting(widget, android.R.drawable.ic_menu_view, "Hide badges & streak", LocketSettings.WIDGET_HIDE_BADGES, enabled -> {
                    notifyWidgetChanged();
                });
                switchSetting(widget, android.R.drawable.ic_menu_view, "Hide widget frame", LocketSettings.WIDGET_HIDE_FRAME, enabled -> {
                    notifyWidgetChanged();
                });
                switchSetting(widget, android.R.drawable.ic_menu_view, "Widget privacy blur", LocketSettings.WIDGET_PRIVACY_BLUR, enabled -> {
                    notifyWidgetChanged();
                });
                widgetBlurStrengthRow = rows.actionRow(widget, android.R.drawable.ic_menu_manage,
                        "Blur strength",
                        LocketSettings.WIDGET_BLUR_STRENGTH.description(),
                        this::showWidgetBlurStrengthDialog);
            }
            if (LocketSettings.WIDGET_FRIEND_FILTER.isApplied()) {
                String filter = LocketSettings.WIDGET_FRIEND_FILTER.get();
                rows.actionRow(widget, android.R.drawable.ic_menu_myplaces,
                        "Custom friend widget filter",
                        filter.isEmpty() ? "All friends (stock)" : "Filtered: " + filter,
                        this::showWidgetFriendFilterDialog);
            }
            addSection(column, "Widget", widget);
        }
    }

    private void addHistorySection(LinearLayout column) {
        if (LocketSettings.MONTHLY_REWIND.isApplied()
                || LocketSettings.CATCH_UP_DECK.isApplied()
                || LocketSettings.ALL_SHARE_DESTINATIONS.isApplied()
                || LocketSettings.HISTORY_CACHE_BOOST.isApplied()) {
            LinearLayout history = rows.card();
            if (LocketSettings.MONTHLY_REWIND.isApplied()) {
                switchSetting(history, android.R.drawable.ic_menu_recent_history, "Monthly Rewind 24/7", LocketSettings.MONTHLY_REWIND);
            }
            if (LocketSettings.CATCH_UP_DECK.isApplied()) {
                switchSetting(history, android.R.drawable.ic_menu_recent_history, "Unlock Catch Up deck", LocketSettings.CATCH_UP_DECK);
            }
            if (LocketSettings.HISTORY_CACHE_BOOST.isApplied()) {
                switchSetting(history, android.R.drawable.ic_menu_recent_history, "Larger History cache & pages", LocketSettings.HISTORY_CACHE_BOOST);
            }
            if (LocketSettings.ALL_SHARE_DESTINATIONS.isApplied()) {
                switchSetting(history, android.R.drawable.ic_menu_share, "All History share destinations", LocketSettings.ALL_SHARE_DESTINATIONS);
            }
            addSection(column, "History", history);
        }
    }

    private void addPrivacySection(LinearLayout column) {
        if (LocketSettings.ACCOUNT_DATA_EXPORT.isApplied()
                || LocketSettings.BYPASS_RECAPTCHA.isApplied()
                || LocketSettings.DISABLE_HISTORY_ADS.isApplied()
                || LocketSettings.DISABLE_TELEMETRY.isApplied()
                || LocketSettings.GHOST_CHAT.isApplied()
                || LocketSettings.GHOST_LOCKETS.isApplied()
                || LocketSettings.HIDE_FROM_RECENTS.isApplied()
                || LocketSettings.STREAK_SILENCER.isApplied()
                || LocketSettings.PRIVACY_CHOICES.isApplied()
                || LocketSettings.UPLOAD_FAILURE_NOTIFICATIONS.isApplied()
                || LocketSettings.DAILY_REMINDER_SILENCER.isApplied()
                || LocketSettings.STORE_REVIEW_SILENCER.isApplied()
                || LocketSettings.HIDE_REFERRAL_POPUPS.isApplied()
                || LocketSettings.BIOMETRIC_LOCK.isApplied()
                || LocketSettings.NOTIFICATION_SHIELD.isApplied()
                || LocketSettings.SCREENSHOT_PRIVACY.isApplied()
                || LocketSettings.EXIF_SCRUBBER.isApplied()
                || LocketSettings.STREAK_SPOOF_ENABLED.isApplied()
                || LocketSettings.LOCATION_SPOOF_ENABLED.isApplied()
                || LocketSettings.TIME_SPOOF_ENABLED.isApplied()
                || LocketSettings.HIDE_ACCOUNT_DETAILS.isApplied()) {
            LinearLayout privacy = rows.card();
            if (LocketSettings.ACCOUNT_DATA_EXPORT.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_save, "Account data export", LocketSettings.ACCOUNT_DATA_EXPORT);
            }
            if (LocketSettings.BYPASS_RECAPTCHA.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_manage, "Bypass reCAPTCHA gates", LocketSettings.BYPASS_RECAPTCHA);
            }
            if (LocketSettings.GHOST_CHAT.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_send, "Ghost mode for chat", LocketSettings.GHOST_CHAT);
            }
            if (LocketSettings.GHOST_LOCKETS.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_view, "Ghost mode for Lockets", LocketSettings.GHOST_LOCKETS);
            }
            if (LocketSettings.EXIF_SCRUBBER.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_myplaces, "Strip upload metadata", LocketSettings.EXIF_SCRUBBER);
            }
            if (LocketSettings.STREAK_SPOOF_ENABLED.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_recent_history, "Spoof streak", LocketSettings.STREAK_SPOOF_ENABLED);
                rows.actionRow(privacy, android.R.drawable.ic_menu_recent_history, "Streak days",
                        LocketSettings.STREAK_SPOOF_DAYS.description(),
                        this::showStreakDaysDialog);
            }
            if (LocketSettings.LOCATION_SPOOF_ENABLED.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_myplaces, "Spoof location", LocketSettings.LOCATION_SPOOF_ENABLED);
                rows.actionRow(privacy, android.R.drawable.ic_menu_myplaces, "Spoof coordinates",
                        LocketSettings.hasSpoofCoordinates()
                                ? String.format(java.util.Locale.US, "%.4f, %.4f",
                                LocketSettings.getSpoofLatitude(),
                                LocketSettings.getSpoofLongitude())
                                : "Real location",
                        this::showSpoofCoordinatesDialog);
            }
            if (LocketSettings.TIME_SPOOF_ENABLED.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_recent_history, "Spoof time", LocketSettings.TIME_SPOOF_ENABLED);
                rows.actionRow(privacy, android.R.drawable.ic_menu_recent_history, "Spoofed time",
                        LocketSettings.TIME_SPOOF_MILLIS.description(),
                        this::showTimeSpoofDialog);
            }
            if (LocketSettings.HIDE_ACCOUNT_DETAILS.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_lock_lock, "Hide email & phone in settings", LocketSettings.HIDE_ACCOUNT_DETAILS, enabled -> {
                    LocketAccountPrivacy.invalidate(activity);
                });
            }
            if (LocketSettings.SCREENSHOT_PRIVACY.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_camera, "Screenshot privacy", LocketSettings.SCREENSHOT_PRIVACY, enabled -> {
                    LocketScreenshotPrivacy.apply(activity);
                });
            }
            if (LocketSettings.DISABLE_HISTORY_ADS.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_recent_history, "Disable History ads", LocketSettings.DISABLE_HISTORY_ADS);
            }
            if (LocketSettings.DISABLE_TELEMETRY.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_view, "Disable telemetry", LocketSettings.DISABLE_TELEMETRY, disabled -> {
                    LocketTelemetry.apply(activity);
                });
            }
            if (LocketSettings.HIDE_FROM_RECENTS.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_recent_history, "Hide Locket in recents", LocketSettings.HIDE_FROM_RECENTS, enabled -> {
                    LocketHideFromRecents.apply(activity);
                });
            }
            if (LocketSettings.STREAK_SILENCER.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_view, "Streak & nudge silencer", LocketSettings.STREAK_SILENCER);
            }
            if (LocketSettings.PRIVACY_CHOICES.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_manage, "Privacy Choices setting", LocketSettings.PRIVACY_CHOICES);
            }
            if (LocketSettings.UPLOAD_FAILURE_NOTIFICATIONS.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_send, "Upload failure notifications", LocketSettings.UPLOAD_FAILURE_NOTIFICATIONS);
            }
            if (LocketSettings.DAILY_REMINDER_SILENCER.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_view, "Disable daily reminders", LocketSettings.DAILY_REMINDER_SILENCER);
            }
            if (LocketSettings.STORE_REVIEW_SILENCER.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_view, "Disable store review prompts", LocketSettings.STORE_REVIEW_SILENCER);
            }
            if (LocketSettings.HIDE_REFERRAL_POPUPS.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_view, "Hide rewarded referral popups", LocketSettings.HIDE_REFERRAL_POPUPS);
            }
            if (LocketSettings.BIOMETRIC_LOCK.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_manage, "App biometric lock", LocketSettings.BIOMETRIC_LOCK);
                rows.actionRow(privacy, android.R.drawable.ic_menu_manage, "Lock timeout",
                        LocketSettings.BIOMETRIC_TIMEOUT.description(),
                        this::showBiometricTimeoutDialog);
            }
            if (LocketSettings.NOTIFICATION_SHIELD.isApplied()) {
                switchSetting(privacy, android.R.drawable.ic_menu_manage, "Notification privacy shield", LocketSettings.NOTIFICATION_SHIELD);
            }
            addSection(column, "Privacy", privacy);
        }
    }

    private void addDebugSection(LinearLayout column) {
        LinearLayout debug = rows.card();
        if (LocketSettings.UPLOAD_DEBUG.isApplied()) {
            switchSetting(debug, android.R.drawable.ic_menu_info_details, "Upload size debug", LocketSettings.UPLOAD_DEBUG);
            rows.infoRow(debug, android.R.drawable.ic_menu_save, "Last upload",
                    LocketUploadDebug.getLastUpload());
        }
        String lastExit = LocketLogger.getLastExitSummary();
        if (lastExit != null) {
            rows.infoRow(debug, android.R.drawable.stat_notify_error, "Last exit", lastExit);
        }
        if (LocketSettings.REMOTE_CONFIG_EXPLORER.isApplied()) {
            java.util.Map<String, String> snapshot = LocketSettings.getLastSnapshot();
            rows.actionRow(debug, android.R.drawable.ic_menu_info_details, "Remote Config",
                    snapshot == null ? "No snapshot captured yet"
                            : snapshot.size() + " feature-config keys from the last snapshot",
                    () -> LocketConfigEditorDialog.showRemoteConfig(activity, style));
        }
        if (LocketSettings.CONFIG_OVERRIDES_ENABLED.isApplied()) {
            int overrideCount = LocketSettings.getConfigOverrides().size();
            switchSetting(debug, android.R.drawable.ic_menu_edit, "Config overrides", LocketSettings.CONFIG_OVERRIDES_ENABLED);
            rows.actionRow(debug, android.R.drawable.ic_menu_edit, "Edit hidden config",
                    overrideCount == 0 ? "No overrides — stock values"
                            : overrideCount + " override(s) active",
                    () -> LocketConfigEditorDialog.showEditor(activity, style, this::refreshContent));
        }
        if (LocketSettings.isCacheCleanerPatchApplied()) {
            rows.actionRow(debug, android.R.drawable.ic_menu_delete, "Clean thumbnail & cache",
                    "Tap to clear cached thumbnails and media.",
                    () -> new Thread(() -> {
                        long freed = me.toidicakhia.extension.locket.debug.LocketCacheCleaner.cleanAll(activity);
                        activity.runOnUiThread(() -> {
                            Toast.makeText(activity,
                                    "Cleaned " + me.toidicakhia.extension.locket.debug.LocketCacheCleaner.formatBytes(freed),
                                    Toast.LENGTH_SHORT).show();
                            refreshContent();
                        });
                    }, "LocketCacheClean").start());
        }
        rows.actionRow(debug, android.R.drawable.ic_menu_sort_by_size, "View logs",
                "Saved extension messages plus recent native logcat.",
                () -> LocketToolsDialogs.showLogs(activity, style));
        rows.actionRow(debug, android.R.drawable.ic_menu_share, "Export logs",
                "Saves a report with native logcat and opens the share sheet.",
                () -> LocketLogger.exportReport(activity));
        addSection(column, "Debug", debug);
    }

    private void addExtraSection(LinearLayout column) {
        LinearLayout extra = rows.card();
        switchSetting(extra, android.R.drawable.ic_media_pause, "Pause Locket Extra", LocketSettings.PAUSED);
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
        rows.actionRow(about, android.R.drawable.ic_menu_edit, "Upstream credits",
                "KazeXor Patches — k4z3x0r (k4z3x0r/kazexor-patches, GPL-3.0). Opens in your browser.",
                () -> openExternalUrl("https://github.com/k4z3x0r/kazexor-patches"));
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
        scheduleRemainingSections();
    }

    private void showChoiceDialog(String title, String[] labels, String toastMessage,
                                  IntConsumer onPick) {
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setItems(labels, (dialog, which) -> {
                    onPick.accept(which);
                    LocketPreferences.flush(activity);
                    if (toastMessage != null) {
                        Toast.makeText(activity, toastMessage, Toast.LENGTH_SHORT).show();
                    }
                    refreshContent();
                })
                .show();
    }

    private void showTextDialog(String title, String message, String hint, String initialText,
                                int inputType, String toastMessage, Consumer<String> onSave) {
        EditText input = new EditText(activity);
        input.setHint(hint);
        if (initialText != null) {
            input.setText(initialText);
        }
        input.setInputType(inputType);
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(message)
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    onSave.accept(input.getText().toString());
                    LocketPreferences.flush(activity);
                    if (toastMessage != null) {
                        Toast.makeText(activity, toastMessage, Toast.LENGTH_SHORT).show();
                    }
                    refreshContent();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDefaultReactionDialog() {
        String[] emojis = {"💛", "🔥", "😂", "👍", "💀", "😍", "💝", "❤️", "🥰", "😮", "😢", "👏"};
        showChoiceDialog("Default reaction", emojis, "Reaction applies after restart",
                which -> LocketSettings.DEFAULT_REACTION.set(activity, emojis[which]));
    }

    private void showStreakDaysDialog() {
        showTextDialog("Spoofed streak days",
                "Enter the streak count to display (0-36500). 0 or empty = your real streak.",
                "0 = real streak",
                LocketSettings.STREAK_SPOOF_DAYS.get() > 0
                        ? String.valueOf(LocketSettings.STREAK_SPOOF_DAYS.get()) : null,
                InputType.TYPE_CLASS_NUMBER, null,
                text -> {
                    String trimmed = text.trim();
                    int days = 0;
                    if (!trimmed.isEmpty()) {
                        try {
                            days = Integer.parseInt(trimmed);
                        } catch (NumberFormatException ignored) {
                            days = 0;
                        }
                    }
                    LocketSettings.STREAK_SPOOF_DAYS.set(activity, days);
                });
    }

    private void showSpoofCoordinatesDialog() {
        showTextDialog("Spoof coordinates",
                "Enter latitude, longitude. Leave empty and Save to use your real location.",
                "35.6762, 139.6503 for Tokyo",
                LocketSettings.hasSpoofCoordinates()
                        ? String.format(java.util.Locale.US, "%.4f, %.4f",
                        LocketSettings.getSpoofLatitude(), LocketSettings.getSpoofLongitude())
                        : null,
                InputType.TYPE_CLASS_TEXT, null,
                text -> {
                    String trimmed = text.trim();
                    String[] parts = trimmed.split("[,\\s]+");
                    if (trimmed.isEmpty()) {
                        LocketSettings.setSpoofCoordinates(activity, Double.NaN, Double.NaN);
                    } else if (parts.length == 2) {
                        try {
                            LocketSettings.setSpoofCoordinates(activity,
                                    Double.parseDouble(parts[0]),
                                    Double.parseDouble(parts[1]));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                });
    }

    private void showTimeSpoofDialog() {
        showTextDialog("Spoofed time",
                "Enter a date and time (yyyy-MM-dd HH:mm, device timezone). "
                        + "Leave empty and Save to clear.",
                "2026-12-25 09:30",
                LocketSettings.TIME_SPOOF_MILLIS.get() > 0 ? LocketSettings.TIME_SPOOF_MILLIS.description() : null,
                InputType.TYPE_CLASS_TEXT, null,
                text -> {
                    String trimmed = text.trim();
                    long millis = 0;
                    if (!trimmed.isEmpty()) {
                        try {
                            millis = new java.text.SimpleDateFormat(
                                    "yyyy-MM-dd HH:mm", java.util.Locale.US)
                                    .parse(trimmed).getTime();
                        } catch (Exception ignored) {
                            millis = 0;
                        }
                    }
                    LocketSettings.TIME_SPOOF_MILLIS.set(activity, millis);
                });
    }

    private void showCameraFilmStyleDialog() {
        me.toidicakhia.extension.locket.camera.LocketFilmStyle.Preset[] presets =
                me.toidicakhia.extension.locket.camera.LocketFilmStyle.presets();
        String[] labels = new String[presets.length];
        for (int i = 0; i < presets.length; i++) {
            labels[i] = presets[i].label;
        }
        showChoiceDialog("Camera film style", labels, "Film style applies to new captures",
                which -> LocketSettings.setCameraFilmStyle(activity, presets[which].id));
    }

    private String zoomTapStopsDescription() {
        String custom = LocketSettings.getZoomTapStopsText();
        return custom.isEmpty() ? "Default (0.5, 1, 2, 3, 5)" : custom;
    }

    private void showZoomTapStopsDialog() {
        showTextDialog("Zoom tap stops",
                "Enter up to 8 zoom ratios separated by spaces "
                        + "(for example: 0.5 1 1.5 2 3 5). Stored stops cycle "
                        + "in order, limited to the lens range.",
                "0.5 1 2 3 5",
                LocketSettings.getZoomTapStopsText(),
                InputType.TYPE_CLASS_TEXT, "Zoom stops updated",
                text -> LocketSettings.setZoomTapStops(activity, text));
    }

    private void showCustomQuickReactionsDialog() {
        showTextDialog("Custom quick reactions",
                "Enter up to 20 emojis separated by spaces. They replace "
                        + "the whole quick-reaction row.",
                "💛 🔥 😂 👍 💀",
                String.join(" ", LocketSettings.getCustomQuickReactionsList()),
                InputType.TYPE_CLASS_TEXT, "Reactions apply after restart",
                text -> {
                    LocketSettings.setCustomQuickReactions(activity, text);
                    LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.set(activity, true);
                });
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
        showChoiceDialog("Font", labels, "Font applies after restart",
                which -> LocketSettings.CUSTOM_FONT.set(activity, families[which]));
    }

    private void showGoldColorDialog() {
        String[][] options = LocketSettings.GOLD_COLOR_OPTIONS;
        String[] labels = new String[options.length];
        String[] colors = new String[options.length];
        for (int i = 0; i < options.length; i++) {
            colors[i] = options[i][0];
            labels[i] = options[i][1];
        }
        showChoiceDialog("Gold colour", labels, "Gold colour applies after restart.",
                which -> LocketSettings.setGoldColor(activity, colors[which]));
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
        showChoiceDialog("Video size", labels, "Video size applies to the next video",
                which -> LocketSettings.VIDEO_SIZE.set(activity, sizes[which]));
    }

    private void showMaxVideoLengthDialog() {
        showSliderDialog("Max recording time", LocketSettings.MAX_VIDEO_LENGTH_SECONDS, 1,
                " seconds",
                "Camera recordings stop at this length. Gallery videos are not "
                        + "limited by this value. Applies to the next video you "
                        + "record.",
                maxVideoLengthRow);
    }

    private void showFriendNicknamesDialog() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, 0);

        EditText friendInput = new EditText(activity);
        friendInput.setHint("Friend name or username");
        EditText nickInput = new EditText(activity);
        nickInput.setHint("Custom nickname (leave empty to remove)");
        box.addView(friendInput);
        box.addView(nickInput);

        TextView current = new TextView(activity);
        current.setText("Saved: " + LocketSettings.getFriendNicknamesJson());
        current.setPadding(0, pad / 2, 0, 0);
        box.addView(current);

        new AlertDialog.Builder(activity)
                .setTitle("Friend Nicknames")
                .setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    me.toidicakhia.extension.locket.friends.LocketFriendExtras.setNickname(
                            activity,
                            friendInput.getText().toString(),
                            nickInput.getText().toString());
                    LocketPreferences.flush(activity);
                    refreshContent();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showFriendLastSendDialog() {
        java.util.List<String> lines = me.toidicakhia.extension.locket.friends.LocketFriendExtras
                .getFormattedLastSends();
        String message = lines.isEmpty()
                ? "No friend Locket timestamps recorded yet."
                : android.text.TextUtils.join("\n", lines);
        new AlertDialog.Builder(activity)
                .setTitle("Friend Last Locket Sent")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showWidgetNightHoursDialog() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, 0);

        EditText startInput = new EditText(activity);
        startInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        startInput.setHint("Start hour (0-23, default 23)");
        startInput.setText(String.valueOf(LocketSettings.getWidgetNightStartHour()));

        EditText endInput = new EditText(activity);
        endInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        endInput.setHint("End hour (0-23, default 6)");
        endInput.setText(String.valueOf(LocketSettings.getWidgetNightEndHour()));

        box.addView(startInput);
        box.addView(endInput);

        new AlertDialog.Builder(activity)
                .setTitle("Sleep Hours Window")
                .setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        int start = Integer.parseInt(startInput.getText().toString().trim());
                        int end = Integer.parseInt(endInput.getText().toString().trim());
                        LocketSettings.setWidgetNightHours(activity, start, end);
                        LocketPreferences.flush(activity);
                    } catch (Throwable ignored) {
                    }
                    refreshContent();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showWidgetFriendFilterDialog() {
        EditText input = new EditText(activity);
        input.setHint("Friend name/username/UID (comma-separated, empty = all)");
        input.setText(LocketSettings.getWidgetFriendFilter());
        new AlertDialog.Builder(activity)
                .setTitle("Custom Friend Widget Filter")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    LocketSettings.setWidgetFriendFilter(activity, input.getText().toString());
                    LocketPreferences.flush(activity);
                    refreshContent();
                })
                .setNeutralButton("All Friends", (d, w) -> {
                    LocketSettings.setWidgetFriendFilter(activity, "");
                    LocketPreferences.flush(activity);
                    refreshContent();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showWidgetRefreshDialog() {
        showSliderDialog("Widget refresh interval", LocketSettings.WIDGET_REFRESH_MINUTES, 1,
                " minutes",
                "How often the widget asks Locket for new Lockets. The alarm is "
                        + "rescheduled on restart, so the new interval applies then.",
                widgetRefreshRow);
    }

    private void showWidgetBlurStrengthDialog() {
        String[] labels = {"Light (40%)", "Medium (70%)", "Heavy (95%)"};
        int[] values = {40, 70, 95};
        new AlertDialog.Builder(activity)
                .setTitle("Blur strength")
                .setItems(labels, (dialog, which) -> {
                    int strength = values[which];
                    LocketSettings.WIDGET_BLUR_STRENGTH.set(activity, strength);
                    notifyWidgetChanged();
                    rows.setDescription(widgetBlurStrengthRow,
                            LocketSettings.WIDGET_BLUR_STRENGTH.descriptionFor(strength));
                })
                .show();
    }

    private void notifyWidgetChanged() {
        LocketPreferences.flush(activity);
        LocketCustomWidget.requestWidgetRefresh(activity);
    }

    private String savedDraftsDescription() {
        LocketDraftStore.init(activity);
        int count = LocketDraftStore.getDraftCountFast();
        if (count <= 0) {
            return "No saved drafts yet.";
        }
        return count + (count == 1 ? " saved draft" : " saved drafts")
                + " (" + count + " / " + LocketDraftStore.MAX_DRAFTS + ").";
    }

    private void showSavedDraftsDialog() {
        LocketDraftDialog.show(activity, this::updateSavedDraftsSubtitle);
    }

    private void updateSavedDraftsSubtitle() {
        rows.setDescription(savedDraftsRow, savedDraftsDescription());
        LocketDraftOverlay.refresh(activity);
    }

    private String customCaptionsStudioDescription() {
        int userCount = LocketCaptionPresets.parseCustomCards(
                LocketSettings.CUSTOM_CAPTIONS_SPEC.get()).size();
        int patchCount = LocketCaptionPresets.parseCustomCards(
                LocketCaptionPresets.getPatchCustomPresets()).size();
        if (userCount <= 0 && patchCount <= 0) {
            return "0 / " + LocketCaptionPresets.MAX_CUSTOM_CARDS
                    + " custom cards. Design emoji & gradient captions.";
        }
        StringBuilder desc = new StringBuilder();
        desc.append(userCount).append(" / ").append(LocketCaptionPresets.MAX_CUSTOM_CARDS)
                .append(userCount == 1 ? " studio card" : " studio cards");
        if (patchCount > 0) {
            desc.append(" (+").append(patchCount).append(" patch ")
                    .append(patchCount == 1 ? "preset" : "presets").append(')');
        }
        desc.append(". Restart Locket to refresh the caption picker.");
        return desc.toString();
    }

    private void showCustomCaptionsStudioDialog() {
        LocketCustomCaptionsDialog.show(activity, this::onCustomCaptionsChanged);
    }

    private void onCustomCaptionsChanged() {
        if (customCaptionsSwitchRow != null) {
            boolean enabled = LocketSettings.CUSTOM_CAPTIONS_STUDIO.get();
            for (int i = 0; i < customCaptionsSwitchRow.getChildCount(); i++) {
                View child = customCaptionsSwitchRow.getChildAt(i);
                if (child instanceof Switch) {
                    Switch toggle = (Switch) child;
                    if (toggle.isChecked() != enabled) {
                        toggle.setChecked(enabled);
                    }
                    break;
                }
            }
        }
        if (customCaptionsStudioRow != null) {
            rows.setDescription(customCaptionsStudioRow, customCaptionsStudioDescription());
        }
    }

    /**
     * Adds a switch row bound to a registry bool setting; the subtitle comes
     * from the setting's own description. The feature-bound overload only
     * shows the row when the setting's feature patch is applied.
     */
    private LinearLayout switchSetting(LinearLayout card, int iconRes,
                                       String title, BoolSetting setting) {
        return switchSetting(card, iconRes, title, setting, null);
    }

    private LinearLayout switchSetting(LinearLayout card, FeatureBoolSetting setting, int iconRes,
                                       String title) {
        return switchSetting(card, setting, iconRes, title, null);
    }

    private LinearLayout switchSetting(LinearLayout card, FeatureBoolSetting setting, int iconRes,
                                       String title, SettingsRows.OnSwitchChanged afterChange) {
        if (!setting.isApplied()) {
            return null;
        }
        return switchSetting(card, iconRes, title, setting, afterChange);
    }

    private LinearLayout switchSetting(LinearLayout card, int iconRes,
                                       String title, BoolSetting setting,
                                       SettingsRows.OnSwitchChanged afterChange) {
        return rows.switchRow(card, iconRes, title, setting.description(),
                setting.get(),
                enabled -> {
                    setting.set(activity, enabled);
                    if (afterChange != null) {
                        afterChange.onChanged(enabled);
                    }
                });
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(rows.sectionHeader(title));
        column.addView(card);
    }

    private void restartLocket() {
        if (!LocketPreferences.flush(activity)) {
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

    private void showBiometricTimeoutDialog() {
        String[] labels = {"Immediately", "30 seconds", "1 minute", "5 minutes", "15 minutes"};
        int[] values = {0, 30, 60, 300, 900};
        new AlertDialog.Builder(activity)
                .setTitle("Lock timeout")
                .setItems(labels, (dialog, which) -> {
                    LocketSettings.BIOMETRIC_TIMEOUT.set(activity, values[which]);
                    LocketPreferences.flush(activity);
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
            LocketPreferences.resetToDefaults(activity);
            refreshContent();
        });
        actions.addView(reset);

        content.addView(actions);
        resetDialog.setContentView(content);
        styleDialog(resetDialog);
        resetDialog.show();
    }

    private void showPhotoQualityDialog() {
        showSliderDialog("JPEG quality", LocketSettings.PHOTO_QUALITY, 1, "%",
                "Lower quality makes full photos smaller and faster to save. "
                        + "Higher quality keeps more detail. Applies when the camera opens next.",
                photoQualityRow);
    }

    private void showVideoQualityDialog() {
        showSliderDialog("Video quality", LocketSettings.VIDEO_BITRATE,
                LocketSettings.VIDEO_BITRATE_STEP_KBPS, " kbps",
                LocketSettings.VIDEO_BITRATE.min() + " kbps is about 5.5 MB per 60 seconds "
                        + "with audio; " + LocketSettings.VIDEO_BITRATE.max()
                        + " kbps is about 10 MB. Applies to the next recording.",
                videoQualityRow);
    }

    private void showSliderDialog(String titleText, IntSetting setting, int step,
                                  String suffix, String hintText, LinearLayout row) {
        showSliderDialog(titleText, setting.min(), setting.max(), step, setting.get(),
                suffix, hintText,
                value -> {
                    setting.set(activity, value);
                    if (row != null) {
                        rows.setDescription(row, setting.descriptionFor(value));
                    }
                });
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
            LocketPreferences.flush(activity);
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
        styleDialog(activity, dialog);
    }

    static void styleDialog(Activity activity, Dialog dialog) {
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
            View decor = window.getDecorView();
            if (decor != null) {
                decor.setSystemUiVisibility(0);
            }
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
