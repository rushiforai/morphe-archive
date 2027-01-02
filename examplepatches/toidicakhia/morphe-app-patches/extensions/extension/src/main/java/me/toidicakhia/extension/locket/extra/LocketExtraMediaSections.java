/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Java / Android API 27+ / Locket-native bottom-sheet Settings GUI matching old LocketPatchesDialog

package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.camera.LocketAlwaysOnFlash;
import me.toidicakhia.extension.locket.camera.LocketBrightnessBoost;
import me.toidicakhia.extension.locket.camera.LocketDisableHaptics;
import me.toidicakhia.extension.locket.camera.LocketDraftDialog;
import me.toidicakhia.extension.locket.camera.LocketDraftOverlay;
import me.toidicakhia.extension.locket.camera.LocketFilmStyle;
import me.toidicakhia.extension.locket.camera.LocketFlashlight;
import me.toidicakhia.extension.locket.camera.LocketFrontFlashColor;
import me.toidicakhia.extension.locket.camera.LocketGridOverlay;
import me.toidicakhia.extension.locket.camera.LocketLevelLine;
import me.toidicakhia.extension.locket.camera.LocketPhotoEditor;
import me.toidicakhia.extension.locket.camera.LocketCountdownSticker;
import me.toidicakhia.extension.locket.camera.LocketPocketShutter;
import me.toidicakhia.extension.locket.camera.LocketHighRefreshRate;
import me.toidicakhia.extension.locket.camera.LocketKeepAwake;
import me.toidicakhia.extension.locket.camera.LocketMicrophone;
import me.toidicakhia.extension.locket.camera.LocketShakeToFlip;
import me.toidicakhia.extension.locket.camera.LocketSpeedAltitudeOverlay;
import me.toidicakhia.extension.locket.camera.LocketTimer;
import me.toidicakhia.extension.locket.camera.LocketViewfinderDrawer;
import me.toidicakhia.extension.locket.captions.LocketCaptionPresets;
import me.toidicakhia.extension.locket.captions.LocketCustomCaptionsDialog;
import me.toidicakhia.extension.locket.chat.LocketChatBubbleColors;
import me.toidicakhia.extension.locket.chat.LocketChatWallpaper;
import me.toidicakhia.extension.locket.debug.LocketPhotoUploadSizeViewer;
import me.toidicakhia.extension.locket.history.LocketBookmarksDialog;
import me.toidicakhia.extension.locket.history.LocketHistoryFilterDialog;
import me.toidicakhia.extension.locket.history.LocketQuickActionPill;
import me.toidicakhia.extension.locket.history.LocketVipDialog;
import me.toidicakhia.extension.locket.music.LocketNowPlaying;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketOledTheme;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.OptionGroupViews;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.ToggleMode;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketUiDensity;

/** Builds the Appearance, Camera, Captions and History sections of the Locket Extra sheet. */
final class LocketExtraMediaSections {
    private final LocketExtraDialog self;

    LocketExtraMediaSections(LocketExtraDialog self) {
        this.self = self;
    }

    // ------------------------------------------------------------------
    // Section 3: Gold & Appearance
    // ------------------------------------------------------------------

    void buildGoldAndAppearanceSection(Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();
        if (LocketSettings.CUSTOM_APP_ICON.isApplied()) {
            self.ui.addOptionValueRow(card, LocketStrings.t("locket.custom_app_icon"),
                    LocketStrings.t("locket.choose_image"), false,
                    () -> host.startActivity(new android.content.Intent(host,
                        me.toidicakhia.extension.locket.ui.LocketCustomIconActivity.class)));
        }


        self.search.addFeatureToggle(host, card, LocketSettings.UNLOCK_ALL_GATED, "ic_sparkle", true, LocketStrings.t("locket.unlock_all_gated_features"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.APPEARANCE, "gold flags gates", null);
        self.search.addFeatureToggle(host, card, LocketSettings.UNLOCK_GOLD, "ic_crown", true, LocketStrings.t("locket.unlock_locket_gold"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.APPEARANCE, "gold premium subscription", null);
        self.search.addFeatureToggle(host, card, LocketSettings.GOLD_BADGE, "ic_crown", true, LocketStrings.t("locket.show_gold_badge"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.APPEARANCE, "gold badge crown profile badge", null);
        self.search.addFeatureToggle(host, card, LocketSettings.FEATURE_GATES, "ic_sparkle", true, LocketStrings.t("locket.force_feature_gates"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.APPEARANCE, "gold remote config flags", null);

        if (LocketSettings.GOLD_COLOR.isApplied()) {
            final TextView[] chipRef = new TextView[1];
            TextView chip = self.ui.addModeChoiceRow(card, "ic_palette", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.gold_colour"), LocketStrings.t("locket.accent_colour_used_for_gold_badges_and_highlights"), ToggleMode.RESTART,
                    LocketExtraFormat.localizedGoldColorLabel(LocketSettings.getGoldColor()), () -> self.pickers.showGoldColorPicker(host, chipRef[0]));
            chipRef[0] = chip;
            View row = LocketExtraFormat.rowFromChip(chip);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(row, null, "appearance gold colour color accent theme yellow pink cyan", "",
                    LocketExtraDialog.FilterCategory.APPEARANCE,
                    () -> !LocketSettings.STOCK_GOLD_COLOR.equalsIgnoreCase(LocketSettings.getGoldColor()));
        }

        self.search.addFeatureToggle(host, card, LocketSettings.HIDE_GOLD_BUTTON, "ic_gold_heart", false,
                LocketStrings.t("locket.hide_gold_subscribe_button"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.APPEARANCE,
                "upsell menu clutter", null);
        self.search.addFeatureToggle(host, card, LocketSettings.YEAR_OF_HORSE_ICON, "ic_year_of_the_horse_monochrome", true,
                LocketStrings.t("locket.year_of_the_horse_icon"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.APPEARANCE, "app icon seasonal", null);

        self.search.addFeatureToggle(
                host,
                card,
                LocketSettings.OLED_BLACK,
                "ic_moon_stars",
                true,
                LocketStrings.t("locket.pure_black_for_oled"),
                ToggleMode.RESTART,
                LocketExtraDialog.FilterCategory.APPEARANCE,
                "amoled dark theme black",
                enabled -> {
                    if (enabled) {
                        LocketOledTheme.apply(host);
                    }
                });

        if (LocketSettings.UI_DENSITY.isApplied()) {
            TextView[] densityChip = new TextView[1];
            densityChip[0] = self.ui.addModeChoiceRow(card, "ic_expand_content", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.ui_density"),
                    LocketStrings.t("locket.ui_density_description"), ToggleMode.RESTART,
                    LocketExtraPickers.uiDensityLabel(LocketUiDensity.savedChoice()),
                    () -> self.pickers.showUiDensityPicker(host, densityChip[0]));
            View row = LocketExtraFormat.rowFromChip(densityChip[0]);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(row, null, "appearance compact ui density dpi display scale size", "",
                    LocketExtraDialog.FilterCategory.APPEARANCE,
                    () -> LocketUiDensity.savedChoice() != LocketUiDensity.SYSTEM);
        }

        if (LocketSettings.CUSTOM_FONT.isApplied()) {
            self.customFontValueChip = self.ui.addModeChoiceRow(card, "ic_font", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.font"),
                    LocketStrings.t("locket.proxima_soft_by_default_system_family_or_custom_ttf_otf_file"), ToggleMode.RESTART,
                    self.fmt.currentFontLabel(host), () -> self.pickers.showFontPicker(host));
            View row = LocketExtraFormat.rowFromChip(self.customFontValueChip);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(
                    row,
                    null,
                    "appearance font typography proxima soft custom ttf otf serif monospace cursive",
                    "",
                    LocketExtraDialog.FilterCategory.APPEARANCE,
                    () -> !LocketFonts.FAMILY_DEFAULT.equals(
                            LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get())));
        }

        self.search.addFeatureToggle(host, card, LocketSettings.DISABLE_HAPTICS, "ic_flash_small", false, LocketStrings.t("locket.disable_haptic_feedback"),
                ToggleMode.LIVE, LocketExtraDialog.FilterCategory.APPEARANCE,
                "vibration tactile feedback", enabled -> LocketDisableHaptics.apply(host));
        self.search.addFeatureToggle(host, card, LocketSettings.HIGH_REFRESH_RATE, "ic_flash_small", true,
                LocketStrings.t("locket.high_refresh_rate_120hz"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.APPEARANCE,
                "fps display smooth 90hz 120hz", enabled -> LocketHighRefreshRate.apply(host));
        self.search.addFeatureToggle(host, card, LocketSettings.HIDE_UI_CLUTTER, "ic_block", false, LocketStrings.t("locket.hide_ui_clutter"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.APPEARANCE, "upsell prompts friend suggestions", null);
        self.search.addFeatureToggle(host, card, LocketSettings.HIDE_TIPS, "ic_block", false, LocketStrings.t("locket.hide_tips_discovery_popups"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.APPEARANCE, "tooltips qr username tips", null);
        self.search.addFeatureToggle(host, card, LocketSettings.FULL_RES_AVATAR, "ic_photo_library", true,
                LocketStrings.t("locket.full_res_avatar_viewer_save"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.APPEARANCE,
                "profile picture long press download", null);

        LocketExtraLocalFeatureSections.buildTheme(self, host, card);

        self.search.registerSection(content, LocketStrings.t("locket.gold_appearance"), card);
    }

    // ------------------------------------------------------------------
    // Section 4: Camera & Media
    // ------------------------------------------------------------------

    private void addNoCropOptions(Activity host, LinearLayout card) {
        if (!LocketSettings.PHOTO_NO_CROP.isApplied() && !LocketSettings.VIDEO_NO_CROP.isApplied()) return;
        View heading = self.ui.addSubGroupHeader(card, LocketStrings.t("locket.fit_without_cropping"));
        List<View> rows = new ArrayList<>(2);
        View photos = self.search.addFeatureToggle(host, card, LocketSettings.PHOTO_NO_CROP,
                "ic_photo_library", false, LocketStrings.t("locket.photos"), ToggleMode.LIVE,
                LocketExtraDialog.FilterCategory.CAMERA, "fit photos uncropped no crop gallery portrait landscape blur "
                        + LocketStrings.t("locket.fit_photos_uncropped"), null);
        if (photos != null) rows.add(photos);
        if (LocketSettings.VIDEO_NO_CROP.isApplied()) {
            View vncRow = self.ui.addToggleRow(card, "ic_videocam", LocketTheme.COLOR_WHITE_88, LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.videos"), LocketSettings.VIDEO_NO_CROP.localizedDescription(), ToggleMode.LIVE,
                    LocketSettings.VIDEO_NO_CROP.get(),
                    checked -> LocketSettings.VIDEO_NO_CROP.set(host, checked), null);
            rows.add(vncRow);
            self.pauseAffectedRows.add(vncRow);
            final OptionGroupViews vncGroup = self.ui.addInlineOptionGroup(card, LocketStrings.t("locket.video_size_s", self.fmt.formatVideoSizeChip()));
            self.pauseAffectedOptionGroups.add(vncGroup);
            vncGroup.setLazyContentBuilder(() -> {
                final TextView[] sizeChip = new TextView[1];
                sizeChip[0] = self.ui.addOptionValueRow(
                        vncGroup.trayContainer,
                        LocketStrings.t("locket.video_size"),
                        self.fmt.formatVideoSizeChip(),
                        false,
                        () -> self.pickers.showVideoSizePicker(host, () -> {
                            String label = self.fmt.formatVideoSizeChip();
                            if (sizeChip[0] != null) {
                                sizeChip[0].setText(label);
                            }
                            vncGroup.refreshSummary(LocketStrings.t("locket.video_size_s", label));
                        }));
            });
            self.search.registerSearchEntry(
                    vncRow,
                    vncGroup,
                    "camera fit videos uncropped no crop square " + LocketStrings.t("locket.fit_videos_uncropped")
                            + " " + LocketStrings.t("locket.videos"),
                    "video size resolution 720 576 480 auto " + LocketStrings.t("locket.video_size"),
                    LocketExtraDialog.FilterCategory.CAMERA,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.VIDEO_NO_CROP)
                            || !LocketSettings.VIDEO_SIZE.get().equals(LocketSettings.VIDEO_SIZE.defaultValue()));
        }
        self.subGroups.add(new LocketExtraDialog.SubGroup(heading, rows));
    }

    private void addMotionPhotoModeRow(Activity host, LinearLayout card) {
        boolean still = LocketMotionPhotoMode.STILL.isAvailable();
        boolean video = LocketMotionPhotoMode.VIDEO.isAvailable();
        if (!still && !video) return;
        TextView[] chip = new TextView[1];
        chip[0] = self.ui.addModeChoiceRow(card, "ic_photo_library", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, "locket.motion_photos", null, null,
                LocketMotionPhotoMode.current().label(), () -> self.pickers.showMotionPhotoModePicker(
                        host, () -> chip[0].setText(LocketMotionPhotoMode.current().label())));
        View row = LocketExtraFormat.rowFromChip(chip[0]);
        self.pauseAffectedRows.add(row);
        String terms = "camera motion photos live photo " + LocketStrings.t("locket.motion_photos")
                + " " + LocketMotionPhotoMode.DEFAULT.label();
        if (still) terms += " still photo " + LocketStrings.t("locket.motion_photo_still");
        if (video) terms += " upload motion photos as videos " + LocketStrings.t("locket.upload_motion_photos_as_videos");
        self.search.registerSearchEntry(row, null, terms, "", LocketExtraDialog.FilterCategory.CAMERA,
                () -> (still && LocketExtraFormat.isBoolModified(LocketSettings.MOTION_PHOTO_STILL))
                        || (video && LocketExtraFormat.isBoolModified(LocketSettings.MOTION_PHOTO_VIDEO)));
    }

    void buildCameraSection(Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();

        self.search.addFeatureToggle(host, card, LocketSettings.QUICK_SNAP, "ic_photo_camera", true, LocketStrings.t("locket.quick_snap_instant_send"),
                ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA, "shutter immediate send", null);
        self.search.addFeatureToggle(host, card, LocketSettings.SEND_WHOOSH, "ic_flash_small", true,
                LocketStrings.t("locket.send_whoosh"), ToggleMode.LIVE,
                LocketExtraDialog.FilterCategory.CAMERA, "send confirmation sound whoosh sfx", null);

        if (LocketSettings.isAlwaysOnFlashPatchApplied()) {
            View torchRow = self.ui.addToggleRow(
                    card,
                    "ic_flash_small",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.always_on_flash_hold_icon"),
                    LocketSettings.ALWAYS_ON_FLASH.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.ALWAYS_ON_FLASH.get(),
                    checked -> {
                        LocketSettings.ALWAYS_ON_FLASH.set(host, checked);
                        self.subtitles.updateAlwaysOnFlashGroupState();
                        LocketAlwaysOnFlash.refresh();
                    },
                    null);
            self.pauseAffectedRows.add(torchRow);

            final OptionGroupViews torchGroup = self.ui.addCollapsibleOptionGroup(card, self.fmt.buildAlwaysOnFlashSummary());
            self.alwaysOnFlashGroup = torchGroup;
            torchGroup.setLazyContentBuilder(() -> {
                final TextView[] delayChip = new TextView[1];
                delayChip[0] = self.ui.addOptionValueRow(
                        torchGroup.trayContainer,
                        LocketStrings.t("locket.hold_delay"),
                        LocketSettings.TORCH_HOLD_DELAY_MS.get() + LocketStrings.t("locket.ms"),
                        false,
                        () -> self.pickers.showTorchHoldDelayPicker(host, () -> {
                            if (delayChip[0] != null) {
                                delayChip[0].setText(LocketSettings.TORCH_HOLD_DELAY_MS.get() + LocketStrings.t("locket.ms"));
                            }
                            torchGroup.refreshSummary(self.fmt.buildAlwaysOnFlashSummary());
                            LocketAlwaysOnFlash.refresh();
                        }));
                self.ui.addOptionToggleRow(
                        torchGroup.trayContainer,
                        LocketStrings.t("locket.auto_off_after_capture"),
                        LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.localizedDescription(),
                        LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.get(),
                        checked -> {
                            LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.set(host, checked);
                            torchGroup.refreshSummary(self.fmt.buildAlwaysOnFlashSummary());
                            LocketAlwaysOnFlash.refresh();
                        },
                        null);
                self.ui.addOptionToggleRow(
                        torchGroup.trayContainer,
                        LocketStrings.t("locket.front_camera_brightness_boost"),
                        LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.localizedDescription(),
                        LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.get(),
                        checked -> {
                            LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.set(host, checked);
                            torchGroup.refreshSummary(self.fmt.buildAlwaysOnFlashSummary());
                            LocketAlwaysOnFlash.refresh();
                        },
                        null);
            });
            self.subtitles.updateAlwaysOnFlashGroupState();

            self.search.registerSearchEntry(
                    torchRow,
                    torchGroup,
                    "camera always on flash hold icon torch led continuous flashlight live",
                    "hold delay 250ms 350ms 500ms 750ms auto-off after capture front camera brightness boost",
                    LocketExtraDialog.FilterCategory.CAMERA,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.ALWAYS_ON_FLASH)
                            || LocketSettings.TORCH_HOLD_DELAY_MS.get()
                                    != LocketSettings.TORCH_HOLD_DELAY_MS.defaultValue()
                            || LocketExtraFormat.isBoolModified(LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE)
                            || LocketExtraFormat.isBoolModified(LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST));
        }

        self.search.addFeatureToggle(host, card, LocketSettings.FRONT_FLASH_COLOR_ENABLED, "ic_flash_small", true,
                LocketStrings.t("locket.front_flash_color"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "selfie screen flash light colour color white tint", null);
        if (LocketSettings.FRONT_FLASH_COLOR_ENABLED.isApplied()) {
            final TextView[] flashChip = new TextView[1];
            flashChip[0] = self.ui.addOptionValueRow(card, LocketStrings.t("locket.front_flash_color_pick"),
                    LocketFrontFlashColor.label(), false, () -> LocketFrontFlashColor.showPicker(host,
                            () -> flashChip[0].setText(LocketFrontFlashColor.label())));
            self.search.registerSearchEntry(LocketExtraFormat.rowFromChip(flashChip[0]), null,
                    "front flash color colour", "", LocketExtraDialog.FilterCategory.CAMERA, null);
        }

        if (LocketSettings.ZOOM_PILL_STOPS.isApplied()) {
            TextView[] value = new TextView[1];
            value[0] = self.ui.addOptionValueRow(card, LocketStrings.t("locket.zoom_pill"),
                    LocketSettings.ZOOM_PILL_STOPS.get(), false,
                    () -> me.toidicakhia.extension.locket.camera.LocketZoomPill.edit(host,
                        () -> value[0].setText(LocketSettings.ZOOM_PILL_STOPS.get())));
        }

        self.search.addFeatureToggle(host, card, LocketSettings.HIDE_CORNER_ZOOM, "ic_expand_content", true,
                LocketStrings.t("locket.hide_corner_zoom"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "hide corner zoom button native show restore", null);

        if (LocketSettings.ZOOM_TAP_STOPS.isApplied()) {
            final TextView[] zoomChipRef = new TextView[1];
            TextView zoomChip = self.ui.addModeChoiceRow(card, "ic_expand_content", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.extended_zoom_tap_stops"),
                    LocketStrings.t("locket.custom_zoom_cycle_when_tapping_the_viewfinder_zoom_pill_0_51"),
                    ToggleMode.LIVE, self.fmt.formatZoomStopsChip(), () -> self.pickers.showZoomTapStopsPicker(host, zoomChipRef[0]));
            zoomChipRef[0] = zoomChip;
            View row = LocketExtraFormat.rowFromChip(zoomChip);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(row, null, "camera extended zoom tap stops 0.5x 1x 2x 3x 5x ultrawide ratio cycle live",
                    "", LocketExtraDialog.FilterCategory.CAMERA,
                    () -> !Arrays.asList(0.5f, 1.0f, 2.0f, 3.0f).equals(LocketSettings.getZoomTapStopsList()));
        }

        self.search.addFeatureToggle(host, card, LocketSettings.ZOOM_WHILE_RECORDING, "ic_expand_content", true,
                LocketStrings.t("locket.zoom_while_recording"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "zoom video recording record pinch tap button", null);

        self.search.addFeatureToggle(host, card, LocketSettings.CAMERA_EXIF_WATERMARK, "ic_photo_camera", false,
                LocketStrings.t("locket.camera_exif_watermark_badge"), ToggleMode.LIVE,
                LocketExtraDialog.FilterCategory.CAMERA, "exif camera metadata watermark badge photo", null);

        if (LocketSettings.CAMERA_FILM_STYLE.isApplied()) {
            final TextView[] filmChipRef = new TextView[1];
            TextView filmChip = self.ui.addModeChoiceRow(card, "ic_palette", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.camera_film_style"), LocketStrings.t("locket.apply_film_colour_grading_to_new_captures"),
                    ToggleMode.LIVE, LocketSettings.CAMERA_FILM_STYLE.localizedDescription(),
                    () -> self.pickers.showCameraFilmStylePicker(host, filmChipRef[0]));
            filmChipRef[0] = filmChip;
            View filmRow = LocketExtraFormat.rowFromChip(filmChip);
            self.pauseAffectedRows.add(filmRow);

            OptionGroupViews filmGroup = self.ui.addCollapsibleOptionGroup(
                    card,
                    LocketSettings.FILM_BUTTON_ENABLED.get()
                            ? LocketStrings.t("locket.viewfinder_film_button_shown")
                            : LocketStrings.t("locket.viewfinder_film_button_hidden"));
            self.pauseAffectedOptionGroups.add(filmGroup);
            filmGroup.setLazyContentBuilder(() -> self.ui.addOptionToggleRow(
                    filmGroup.trayContainer,
                    LocketStrings.t("locket.show_film_button"),
                    LocketSettings.FILM_BUTTON_ENABLED.localizedDescription(),
                    LocketSettings.FILM_BUTTON_ENABLED.get(),
                    checked -> {
                        LocketSettings.FILM_BUTTON_ENABLED.set(host, checked);
                        filmGroup.refreshSummary(
                                checked ? LocketStrings.t("locket.viewfinder_film_button_shown") : LocketStrings.t("locket.viewfinder_film_button_hidden"));
                        self.fmt.invalidateFilmTint(host);
                    },
                    null));
            self.search.registerSearchEntry(
                    filmRow,
                    filmGroup,
                    "camera film style filter preset color grading",
                    "show film button viewfinder",
                    LocketExtraDialog.FilterCategory.CAMERA,
                    () -> !LocketFilmStyle.ORIGINAL_ID.equals(LocketSettings.getCameraFilmStyle())
                            || LocketExtraFormat.isBoolModified(LocketSettings.FILM_BUTTON_ENABLED));
        }

        self.search.addFeatureToggle(host, card, LocketSettings.VOLUME_ZOOM, "ic_expand_content", false, LocketStrings.t("locket.volume_key_zoom"),
                ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA, "volume rocker buttons zoom", null);
        self.search.addFeatureToggle(host, card, LocketSettings.ULTRAWIDE_CAMERA, "ic_photo_camera", true, LocketStrings.t("locket.ultrawide_camera"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.CAMERA, LocketStrings.t("locket.0_5x_wide_lens_standalone"), null);
        self.search.addFeatureToggle(host, card, LocketSettings.BACK_CAMERA, "ic_camera_flip", false, LocketStrings.t("locket.default_to_back_camera"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.CAMERA, "rear lens startup", null);
        self.search.addFeatureToggle(host, card, LocketSettings.MIRROR_FRONT, "ic_flip_24", false, LocketStrings.t("locket.mirror_front_camera"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.CAMERA, "selfie flip horizontal", null);
        self.search.addFeatureToggle(host, card, LocketSettings.FAST_CAMERA, "ic_photo_camera", true, LocketStrings.t("locket.fast_camera_shutter"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.CAMERA, "preview snapshot speed hdr", null);
        self.search.addFeatureToggle(host, card, LocketSettings.CAMERA_ROTATION, "ic_camera_flip", false,
                LocketStrings.t("locket.camera_orientation_rotation"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.CAMERA,
                "landscape tilt rotate", null);

        if (LocketSettings.RECORD_VIDEO.isApplied()) {
            View recRow = self.ui.addToggleRow(
                    card,
                    "ic_videocam",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.record_video"),
                    LocketSettings.RECORD_VIDEO.localizedDescription(),
                    ToggleMode.RESTART,
                    LocketSettings.RECORD_VIDEO.get(),
                    checked -> {
                        LocketSettings.RECORD_VIDEO.set(host, checked);
                        LocketMicrophone.refresh();
                    },
                    self.subtitles::showRestartBanner);
            self.pauseAffectedRows.add(recRow);

            final OptionGroupViews recGroup = self.ui.addCollapsibleOptionGroup(card, self.fmt.buildRecordVideoSummary());
            self.pauseAffectedOptionGroups.add(recGroup);
            recGroup.setLazyContentBuilder(() -> {
                final TextView[] bitrateChip = new TextView[1];
                bitrateChip[0] = self.ui.addOptionValueRow(
                        recGroup.trayContainer,
                        LocketStrings.t("locket.video_quality_bitrate"),
                        LocketSettings.VIDEO_BITRATE.get() + LocketStrings.t("locket.kbps"),
                        false,
                        () -> self.pickers.showVideoBitratePicker(host, () -> {
                            if (bitrateChip[0] != null) {
                                bitrateChip[0].setText(LocketSettings.VIDEO_BITRATE.get() + LocketStrings.t("locket.kbps"));
                            }
                            recGroup.refreshSummary(self.fmt.buildRecordVideoSummary());
                        }));
                final TextView[] maxLenChip = new TextView[1];
                maxLenChip[0] = self.ui.addOptionValueRow(
                        recGroup.trayContainer,
                        LocketStrings.t("locket.max_recording_time"),
                        LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get() + LocketStrings.t("locket.s"),
                        false,
                        () -> self.pickers.showMaxVideoLengthPicker(host, () -> {
                            if (maxLenChip[0] != null) {
                                maxLenChip[0].setText(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get() + LocketStrings.t("locket.s"));
                            }
                            recGroup.refreshSummary(self.fmt.buildRecordVideoSummary());
                        }));
            });
            self.search.registerSearchEntry(
                    recRow,
                    recGroup,
                    "camera record video audio duration",
                    "video quality bitrate kbps max recording time seconds length",
                    LocketExtraDialog.FilterCategory.CAMERA,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.RECORD_VIDEO)
                            || LocketSettings.VIDEO_BITRATE.get() != LocketSettings.VIDEO_BITRATE.defaultValue()
                            || LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get()
                                    != LocketSettings.MAX_VIDEO_LENGTH_SECONDS.defaultValue());
        }

        if (LocketSettings.PHOTO_QUALITY.isApplied()) {
            final TextView[] jpegChipRef = new TextView[1];
            TextView jpegChip = self.ui.addModeChoiceRow(card, "ic_photo_library", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.jpeg_quality"), LocketStrings.t("locket.full_photo_compression_quality_50100"),
                    ToggleMode.LIVE,
                    LocketSettings.PHOTO_QUALITY.get() + "%", () -> self.pickers.showPhotoQualityPicker(host, jpegChipRef[0]));
            jpegChipRef[0] = jpegChip;
            View row = LocketExtraFormat.rowFromChip(jpegChip);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(row, null, "camera jpeg photo quality compression percent", "", LocketExtraDialog.FilterCategory.CAMERA,
                    () -> LocketSettings.PHOTO_QUALITY.get() != LocketSettings.PHOTO_QUALITY.defaultValue());
        }

        self.search.addFeatureToggle(host, card, LocketSettings.HQ_THUMBNAILS, "ic_photo_library", true,
                LocketStrings.t("locket.high_quality_jpeg_thumbnails"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.CAMERA,
                LocketStrings.t("locket.1440px_jpeg_webp_upload"), null);

        if (LocketSettings.PHOTO_UPLOAD_SIZE.isApplied()) {
            OptionGroupViews uploadGroup = self.ui.addCollapsibleOptionGroup(card,
                    LocketStrings.t("locket.photo_upload_size_s", self.fmt.formatPhotoUploadSizeChip()));
            self.pauseAffectedOptionGroups.add(uploadGroup);
            uploadGroup.setLazyContentBuilder(() -> {
                final TextView[] sizeChip = new TextView[1];
                sizeChip[0] = self.ui.addOptionValueRow(uploadGroup.trayContainer,
                        LocketStrings.t("locket.photo_upload_size"),
                        self.fmt.formatPhotoUploadSizeChip(), false,
                        () -> self.pickers.showPhotoUploadSizePicker(host, () -> {
                            String label = self.fmt.formatPhotoUploadSizeChip();
                            if (sizeChip[0] != null) {
                                sizeChip[0].setText(label);
                            }
                            uploadGroup.refreshSummary(LocketStrings.t("locket.photo_upload_size_s", label));
                        }));
                final TextView[] qualityChip = new TextView[1];
                qualityChip[0] = self.ui.addOptionValueRow(uploadGroup.trayContainer,
                        LocketStrings.t("locket.photo_upload_quality"),
                        self.fmt.formatPhotoUploadQualityChip(), false,
                        () -> self.pickers.showPhotoUploadQualityPicker(host, () -> {
                            if (qualityChip[0] != null) {
                                qualityChip[0].setText(self.fmt.formatPhotoUploadQualityChip());
                            }
                        }));
            });
        }

        if (LocketSettings.PHOTO_UPLOAD_SIZE_VIEWER.isApplied()) {
            TextView[] latestPhotoSize = new TextView[1];
            self.search.addFeatureToggle(host, card, LocketSettings.PHOTO_UPLOAD_SIZE_VIEWER, "ic_photo_library", false,
                    LocketStrings.t("locket.photo_upload_size_viewer"), ToggleMode.LIVE,
                    LocketExtraDialog.FilterCategory.CAMERA, "camera photo upload file size compression resolution", enabled -> {
                        if (!enabled) {
                            LocketPhotoUploadSizeViewer.clear();
                        }
                        latestPhotoSize[0].setText(LocketPhotoUploadSizeViewer.summary());
                    });
            latestPhotoSize[0] = self.ui.addActionRow(card, "ic_info", LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.latest_photo_upload"),
                    LocketPhotoUploadSizeViewer.summary(), LocketTheme.COLOR_WHITE, null);
            self.search.registerSearchEntry(LocketExtraFormat.rowFromSubtitle(latestPhotoSize[0]), null,
                    "camera latest photo upload bytes dimensions", "", LocketExtraDialog.FilterCategory.CAMERA, null);
        }

        addNoCropOptions(host, card);
        addMotionPhotoModeRow(host, card);
        self.search.addFeatureToggle(host, card, LocketSettings.GIF_TO_VIDEO, "ic_videocam", false,
                LocketStrings.t("locket.gif_to_video"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "gif animated convert video gallery", null);
        self.search.addFeatureToggle(host, card, LocketSettings.HOLD_SHUTTER_VIDEO, "ic_videocam", false,
                LocketStrings.t("locket.hold_shutter_video"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "hold shutter record video release photo", null);
        self.search.addFeatureToggle(host, card, LocketSettings.HIDE_CAMERA_MODE_PILL, "ic_videocam", false,
                LocketStrings.t("locket.hide_camera_mode_pill"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "hide photo video mode pill switcher camera clean", null);
        self.search.addFeatureToggle(
                host,
                card,
                LocketSettings.CAMERA_TIMER_ENABLED,
                "ic_timer",
                false,
                LocketStrings.t("locket.camera_timer"),
                ToggleMode.LIVE,
                LocketExtraDialog.FilterCategory.CAMERA,
                "self timer countdown shutter 3s 5s 10s",
                enabled -> {
                    LocketTimer.refresh(host);
                    LocketViewfinderDrawer.refresh();
                });
        self.search.addFeatureToggle(host, card, LocketSettings.KEEP_SCREEN_AWAKE, "ic_brightness", false, LocketStrings.t("locket.keep_screen_awake"),
                ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "screen on sleep timeout", enabled -> LocketKeepAwake.apply(host));
        self.search.addFeatureToggle(host, card, LocketSettings.CAMERA_BRIGHTNESS_BOOST, "ic_brightness", true,
                LocketStrings.t("locket.camera_brightness_boost"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "screen brightness viewfinder composing percent", enabled -> LocketBrightnessBoost.apply(host));
        if (LocketSettings.CAMERA_BRIGHTNESS_PERCENT.isApplied()) {
            final TextView[] brightnessChip = new TextView[1];
            brightnessChip[0] = self.ui.addModeChoiceRow(card, "ic_brightness", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.camera_brightness_percent"),
                    LocketStrings.t("locket.camera_brightness_percent_description"), ToggleMode.LIVE,
                    LocketSettings.CAMERA_BRIGHTNESS_PERCENT.get() + "%",
                    () -> self.pickers.showCameraBrightnessPicker(host, brightnessChip[0]));
            View row = LocketExtraFormat.rowFromChip(brightnessChip[0]);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(row, null, "camera screen brightness percentage viewfinder", "",
                    LocketExtraDialog.FilterCategory.CAMERA,
                    () -> LocketSettings.CAMERA_BRIGHTNESS_PERCENT.get()
                            != LocketSettings.CAMERA_BRIGHTNESS_PERCENT.defaultValue());
        }
        self.search.addFeatureToggle(
                host,
                card,
                LocketSettings.CAMERA_GRID_OVERLAY,
                "ic_grid",
                false,
                LocketStrings.t("locket.camera_grid_overlay"),
                ToggleMode.LIVE,
                LocketExtraDialog.FilterCategory.CAMERA,
                "rule of thirds composition grid",
                enabled -> {
                    LocketGridOverlay.apply(host);
                    LocketViewfinderDrawer.refresh();
                });
        self.search.addFeatureToggle(host, card, LocketSettings.SPEED_ALTITUDE_OVERLAY, "ic_location", false,
                LocketStrings.t("locket.speed_altitude_overlay"), ToggleMode.LIVE,
                LocketExtraDialog.FilterCategory.CAMERA, "gps speedometer altitude elevation viewfinder",
                enabled -> LocketSpeedAltitudeOverlay.refresh(host, enabled));
        self.search.addFeatureToggle(host, card, LocketSettings.DUAL_CAMERA, "ic_photo_camera", true,
                LocketStrings.t("locket.dual_camera"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "front back both picture in picture pip bereal", enabled -> LocketViewfinderDrawer.refresh());
        self.search.addFeatureToggle(host, card, LocketSettings.CROP_ROTATE, "ic_photo_camera", true,
                LocketStrings.t("locket.crop_rotate_photos"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "edit straighten turn review", enabled -> LocketPhotoEditor.syncButton());
        self.search.addFeatureToggle(host, card, LocketSettings.COUNTDOWN_STICKER, "ic_photo_camera", true,
                LocketStrings.t("locket.countdown_sticker"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "countdown milestone date sticker photo review", enabled -> LocketCountdownSticker.syncButton());
        self.search.addFeatureToggle(host, card, LocketSettings.LEVEL_LINE, "ic_photo_camera", true,
                LocketStrings.t("locket.level_line"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "horizon straight tilt gyro middle center bar line viewfinder hide remove", enabled -> {
                    LocketLevelLine.apply(host);
                    LocketViewfinderDrawer.refresh();
                });
        self.search.addFeatureToggle(host, card, LocketSettings.SHAKE_TO_FLIP, "ic_photo_camera", true,
                LocketStrings.t("locket.shake_to_flip"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "shake flick wrist motion accelerometer switch flip front back lens", enabled -> LocketShakeToFlip.apply(host));
        self.search.addFeatureToggle(host, card, LocketSettings.POCKET_SHUTTER, "ic_photo_camera", false,
                LocketStrings.t("locket.pocket_shutter"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA,
                "pocket proximity accidental shutter capture", enabled -> LocketPocketShutter.apply(host));
        self.search.addFeatureToggle(host, card, LocketSettings.FLASHLIGHT, "ic_flash_small", true, LocketStrings.t("locket.flashlight"), ToggleMode.LIVE,
                LocketExtraDialog.FilterCategory.CAMERA, "led torch light", enabled -> LocketFlashlight.apply(host));
        self.search.addFeatureToggle(host, card, LocketSettings.REMOVE_SHARE_WATERMARKS, "ic_locket_watermark", false,
                LocketStrings.t("locket.remove_share_watermarks"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA, "strip watermark share clean", null);
        self.search.addFeatureToggle(host, card, LocketSettings.AUTO_SAVE_SENT, "ic_save", true, LocketStrings.t("locket.auto_save_sent_moments"),
                ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAMERA, "dcim locket sent photos", null);

        if (LocketSettings.MOMENT_DRAFTS.isApplied()) {
            View draftsRow = self.ui.addToggleRow(
                    card,
                    "ic_draft",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.moment_drafts"),
                    LocketSettings.MOMENT_DRAFTS.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.MOMENT_DRAFTS.get(),
                    checked -> {
                        LocketSettings.MOMENT_DRAFTS.set(host, checked);
                        LocketDraftOverlay.refresh(host);
                    },
                    null);
            self.pauseAffectedRows.add(draftsRow);
            final OptionGroupViews draftsGroup = self.ui.addCollapsibleOptionGroup(card,
                    LocketSettings.MOMENT_DRAFTS_SHOW_PILL.get() ? LocketStrings.t("locket.floating_pill_shown") : LocketStrings.t("locket.floating_pill_hidden"));
            self.pauseAffectedOptionGroups.add(draftsGroup);
            draftsGroup.setLazyContentBuilder(() -> {
                self.ui.addOptionToggleRow(
                        draftsGroup.trayContainer,
                        LocketStrings.t("locket.show_floating_draft_pill"),
                        LocketSettings.MOMENT_DRAFTS_SHOW_PILL.localizedDescription(),
                        LocketSettings.MOMENT_DRAFTS_SHOW_PILL.get(),
                        checked -> {
                            LocketSettings.MOMENT_DRAFTS_SHOW_PILL.set(host, checked);
                            draftsGroup.refreshSummary(checked ? LocketStrings.t("locket.floating_pill_shown") : LocketStrings.t("locket.floating_pill_hidden"));
                            LocketDraftOverlay.refresh(host);
                        },
                        null);
                self.savedDraftsOptionChip = self.ui.addOptionValueRow(
                        draftsGroup.trayContainer,
                        LocketStrings.t("locket.saved_drafts"),
                        LocketStrings.t("locket.open"),
                        false,
                        () -> self.trackChildDialog(LocketDraftDialog.show(host, () -> {
                            self.subtitles.refreshDynamicSubtitlesAsync();
                            LocketDraftOverlay.refresh(host);
                        })));
                self.subtitles.refreshDynamicSubtitlesAsync();
            });
            self.search.registerSearchEntry(
                    draftsRow,
                    draftsGroup,
                    "camera moment drafts save later",
                    "show floating draft pill button saved drafts",
                    LocketExtraDialog.FilterCategory.CAMERA,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.MOMENT_DRAFTS)
                            || LocketExtraFormat.isBoolModified(LocketSettings.MOMENT_DRAFTS_SHOW_PILL));
        }

        self.search.registerSection(content, LocketStrings.t("locket.camera_media"), card);
    }

    // ------------------------------------------------------------------
    // Section 5: Captions & Chat
    // ------------------------------------------------------------------

        void buildCaptionsAndChatSection(Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();
        self.search.addFeatureToggle(host, card, LocketSettings.MUSIC_CAPTION, "ic_music_note", false,
                LocketStrings.t("locket.music_caption_title"), ToggleMode.RESTART,
                LocketExtraDialog.FilterCategory.CAPTIONS, "now playing music caption card", null);

        self.search.addFeatureToggle(host, card, LocketSettings.NOW_PLAYING, "ic_music_note", false,
                LocketStrings.t("locket.now_playing_any_app"), ToggleMode.LIVE,
                LocketExtraDialog.FilterCategory.CAPTIONS,
                "now playing music youtube music nct zing media session notification",
                enabled -> {
                    LocketNowPlaying.refresh(host);
                    LocketCaptionPresets.pushLiveCustomCaptions();
                });
        if (LocketSettings.NOW_PLAYING.isApplied()) {
            TextView notificationAccessRow = self.ui.addActionRow(card, "ic_music_note",
                    LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.now_playing_notification_access"),
                    LocketStrings.t("locket.now_playing_notification_access_summary"),
                    LocketTheme.COLOR_WHITE_88,
                    () -> LocketNowPlaying.openNotificationAccessSettings(host));
            self.search.registerSearchEntry(notificationAccessRow, null,
                    "now playing notification access media session permission", "",
                    LocketExtraDialog.FilterCategory.CAPTIONS, null);
        }

        self.search.addFeatureToggle(host, card, LocketSettings.UNLOCK_ALL_OVERLAYS, "ic_music_note", true,
                LocketStrings.t("locket.unlock_all_caption_overlays"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.CAPTIONS,
                "polls weather location review streak star sign", null);

        self.search.addFeatureToggle(host, card, LocketSettings.BATTERY_TAG, "ic_text", true,
                LocketStrings.t("locket.battery_tag"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAPTIONS,
                "battery percentage charge level tag", enabled -> LocketCaptionPresets.pushLiveCustomCaptions());

        self.search.addFeatureToggle(host, card, LocketSettings.CAPTION_TAGS, "ic_text", true,
                LocketStrings.t("locket.dynamic_caption_tags"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAPTIONS,
                "time date streak placeholder custom caption", enabled -> LocketCaptionPresets.pushLiveCustomCaptions());

        if (LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied()) {
            View capRow = self.ui.addToggleRow(
                    card,
                    "ic_text",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.custom_captions_studio_2"),
                    LocketSettings.CUSTOM_CAPTIONS_STUDIO.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.CUSTOM_CAPTIONS_STUDIO.get(),
                    checked -> {
                        LocketSettings.CUSTOM_CAPTIONS_STUDIO.set(host, checked);
                        LocketPreferences.flush(host);
                        LocketCaptionPresets.pushLiveCustomCaptions();
                    },
                    null);
            self.customCaptionsSwitch = LocketSheetComponents.findToggleView(capRow);
            self.pauseAffectedRows.add(capRow);
            OptionGroupViews capGroup = self.ui.addCollapsibleOptionGroup(card, self.fmt.buildCustomCaptionsChipLabel());
            self.customCaptionsOptionGroup = capGroup;
            self.pauseAffectedOptionGroups.add(capGroup);
            capGroup.setLazyContentBuilder(() -> self.customCaptionsOptionChip = self.ui.addOptionValueRow(capGroup.trayContainer,
                    LocketStrings.t("locket.open_custom_captions_studio"), self.fmt.buildCustomCaptionsChipLabel(), false,
                    () -> self.trackChildDialog(LocketCustomCaptionsDialog.show(host, self.subtitles::onCustomCaptionsChanged))));
            self.search.registerSearchEntry(
                    capRow,
                    capGroup,
                    "captions custom captions studio gradient emoji",
                    "open custom captions studio cards",
                    LocketExtraDialog.FilterCategory.CAPTIONS,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.CUSTOM_CAPTIONS_STUDIO)
                            || !LocketSettings.CUSTOM_CAPTIONS_SPEC.get().isEmpty());
        }

        self.search.addFeatureToggle(host, card, LocketSettings.CHAT_PREVIEW, "ic_text", true,
                LocketStrings.t("locket.chat_preview"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAPTIONS,
                "conversation message long press hold peek unread seen", enabled -> LocketComposeBridge.notifySettingsChanged());
        self.search.addFeatureToggle(host, card, LocketSettings.UNSEND_MESSAGE, "ic_delete", true, LocketStrings.t("locket.unsend_message"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.CAPTIONS, "chat undo send dm 24h", null);

        if (LocketChatBubbleColors.FEATURE.isApplied()) {
            addChatBubbleColorRow(host, card, true);
            addChatBubbleColorRow(host, card, false);
        }

        if (LocketChatWallpaper.FEATURE.isApplied()) {
            TextView[] chip = new TextView[1];
            chip[0] = self.ui.addModeChoiceRow(card, "ic_photo_library", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.chat_wallpaper"),
                    LocketStrings.t("locket.chat_wallpaper_note"), ToggleMode.LIVE, LocketChatWallpaper.label(),
                    () -> self.showTrackedChildDialog(LocketChatWallpaper.createPicker(host,
                            () -> chip[0].setText(LocketChatWallpaper.label()))));
            View row = LocketExtraFormat.rowFromChip(chip[0]);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(row, null, "chat conversation wallpaper background custom image AMOLED black blurred snap",
                    "", LocketExtraDialog.FilterCategory.CAPTIONS, LocketChatWallpaper::hasOverride);
        }

        self.search.addFeatureToggle(host, card, LocketSettings.HISTORY_DOUBLE_TAP, "ic_heart", true,
                LocketStrings.t("locket.history_double_tap"), ToggleMode.LIVE, LocketExtraDialog.FilterCategory.CAPTIONS,
                "double tap like react heart history photo", enabled -> LocketComposeBridge.notifyHistoryChanged());

        if (LocketSettings.DEFAULT_REACTION.isApplied()) {
            final TextView[] reactChipRef = new TextView[1];
            TextView reactChip = self.ui.addModeChoiceRow(card, "ic_heart", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.default_reaction"), LocketStrings.t("locket.primary_reaction_emoji_shown_first"),
                    ToggleMode.RESTART, LocketSettings.DEFAULT_REACTION.localizedDescription(),
                    () -> self.pickers.showDefaultReactionPicker(host, reactChipRef[0]));
            reactChipRef[0] = reactChip;
            View row = LocketExtraFormat.rowFromChip(reactChip);
            self.pauseAffectedRows.add(row);
            self.search.registerSearchEntry(row, null, "chat default reaction emoji heart fire", "",
                    LocketExtraDialog.FilterCategory.CAPTIONS, () -> !LocketSettings.DEFAULT_REACTION.get().isEmpty());
        }

        if (LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.isApplied()) {
            View qrRow = self.ui.addToggleRow(card, "ic_heart", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.custom_quick_reactions"), LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.localizedDescription(),
                    ToggleMode.RESTART, LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.get(),
                    checked -> LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.set(host, checked),
                    self.subtitles::showRestartBanner);
            self.customQuickReactionsSwitch = LocketSheetComponents.findToggleView(qrRow);
            self.pauseAffectedRows.add(qrRow);
            final OptionGroupViews qrGroup = self.ui.addCollapsibleOptionGroup(card, self.fmt.formatQuickReactionsSummary());
            self.pauseAffectedOptionGroups.add(qrGroup);
            qrGroup.setLazyContentBuilder(() -> {
                final TextView[] emojiPreview = new TextView[1];
                emojiPreview[0] = self.ui.addOptionValueRow(
                        qrGroup.trayContainer,
                        LocketStrings.t("locket.reaction_emojis"),
                        self.fmt.formatQuickReactionsSummary(),
                        true,
                        () -> self.pickers.showCustomQuickReactionsPicker(host, () -> {
                            String summary = self.fmt.formatQuickReactionsSummary();
                            if (emojiPreview[0] != null) {
                                emojiPreview[0].setText(summary);
                            }
                            qrGroup.refreshSummary(summary);
                        }));
            });
            self.search.registerSearchEntry(
                    qrRow,
                    qrGroup,
                    "chat custom quick reactions emoji row",
                    "reaction emojis bar",
                    LocketExtraDialog.FilterCategory.CAPTIONS,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED)
                            || !LocketSettings.getCustomQuickReactionsList().isEmpty());
        }

        self.search.registerSection(content, LocketStrings.t("locket.captions_chat"), card);
    }

    private void addChatBubbleColorRow(Activity host, LinearLayout card, boolean sent) {
        TextView[] chip = new TextView[1];
        chip[0] = self.ui.addModeChoiceRow(card, "ic_palette", LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT, LocketChatBubbleColors.title(sent),
                LocketStrings.t("locket.chat_bubble_color_description"), ToggleMode.LIVE,
                LocketChatBubbleColors.label(sent),
                () -> LocketChatBubbleColors.showPicker(host, sent,
                        () -> chip[0].setText(LocketChatBubbleColors.label(sent))));
        View row = LocketExtraFormat.rowFromChip(chip[0]);
        self.pauseAffectedRows.add(row);
        self.search.registerSearchEntry(row, null, "chat bubble custom colors colours theme "
                        + (sent ? "sent outgoing" : "received incoming"), "",
                LocketExtraDialog.FilterCategory.CAPTIONS, () -> LocketChatBubbleColors.hasCustomColor(sent));
    }

    // ------------------------------------------------------------------
    // Section 6: History, Bookmarks & VIP Auto-Save
    // ------------------------------------------------------------------

    void buildHistoryAndVipSection(Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();

        if (LocketSettings.HISTORY_SEARCH_BOOKMARKS.isApplied()) {
            View hsbRow = self.ui.addToggleRow(
                    card,
                    "ic_bookmark",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.history_search_bookmarks_vault"),
                    LocketSettings.HISTORY_SEARCH_BOOKMARKS.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.HISTORY_SEARCH_BOOKMARKS.get(),
                    checked -> {
                        LocketSettings.HISTORY_SEARCH_BOOKMARKS.set(host, checked);
                        LocketQuickActionPill.refresh();
                    },
                    null);
            self.pauseAffectedRows.add(hsbRow);
            OptionGroupViews hsbGroup = self.ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.search_filter_bookmarks_vault"));
            self.pauseAffectedOptionGroups.add(hsbGroup);
            hsbGroup.setLazyContentBuilder(() -> {
                self.historyFilterOptionChip = self.ui.addOptionValueRow(
                        hsbGroup.trayContainer,
                        LocketStrings.t("locket.search_filter_history"),
                        LocketHistoryFilterDialog.getActiveFilterSummaryLocalized(),
                        false,
                        () -> self.trackChildDialog(LocketHistoryFilterDialog.show(host, () -> {
                            self.subtitles.syncHistoryFilterUi();
                            LocketQuickActionPill.refresh();
                        })));
                self.bookmarksOptionChip = self.ui.addOptionValueRow(
                        hsbGroup.trayContainer,
                        LocketStrings.t("locket.bookmarks_vault"),
                        LocketStrings.t("locket.open"),
                        false,
                        () -> self.trackChildDialog(LocketBookmarksDialog.show(host, () -> {
                            self.subtitles.refreshDynamicSubtitlesAsync();
                            LocketQuickActionPill.refresh();
                        })));
                self.subtitles.refreshDynamicSubtitlesAsync();
            });
            self.search.registerSearchEntry(
                    hsbRow,
                    hsbGroup,
                    "history search filter bookmarks vault favorites offline",
                    "search filter history bookmarks vault saved",
                    LocketExtraDialog.FilterCategory.PRIVACY,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.HISTORY_SEARCH_BOOKMARKS)
                            || LocketHistoryFilterDialog.isFilterActive());
        }

        if (LocketSettings.VIP_AUTO_SAVE.isApplied()) {
            View vipRow = self.ui.addToggleRow(
                    card,
                    "ic_star",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.vip_auto_save"),
                    LocketSettings.VIP_AUTO_SAVE.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.VIP_AUTO_SAVE.get(),
                    checked -> {
                        LocketSettings.VIP_AUTO_SAVE.set(host, checked);
                        self.subtitles.syncVipFolderUi();
                        LocketQuickActionPill.refresh();
                    },
                    null);
            self.pauseAffectedRows.add(vipRow);
            self.vipAutoSaveSwitch = LocketSheetComponents.findToggleView(vipRow);

            final OptionGroupViews vipGroup =
                    self.ui.addCollapsibleOptionGroup(card, LocketStrings.t("locket.folder") + self.fmt.buildVipFolderPreviewNow());
            self.vipOptionGroup = vipGroup;
            self.pauseAffectedOptionGroups.add(vipGroup);
            vipGroup.setLazyContentBuilder(() -> {
                self.vipFolderOptionChip = self.ui.addOptionValueRow(vipGroup.trayContainer, LocketStrings.t("locket.save_base_folder"),
                        LocketSettings.VIP_SAVE_BASE_DIR.localizedDescription(), false, () -> self.pickers.showVipFolderPicker(host));
                View ppRow = self.ui.addOptionToggleRow(
                        vipGroup.trayContainer,
                        LocketStrings.t("locket.per_person_subfolder"),
                        LocketStrings.t("locket.save_into") + self.fmt.buildVipFolderPreviewNow(),
                        LocketSettings.VIP_PER_PERSON_SUBFOLDER.get(),
                        checked -> {
                            LocketSettings.VIP_PER_PERSON_SUBFOLDER.set(host, checked);
                            self.subtitles.syncVipFolderUi();
                        },
                        null);
                self.vipPerPersonSwitch = LocketSheetComponents.findToggleView(ppRow);
                self.vipPerPersonSubtitle = LocketSheetComponents.findSubtitleView(ppRow);
                self.ui.addOptionValueRow(
                        vipGroup.trayContainer,
                        LocketStrings.t("locket.manage_vip_friends"),
                        LocketStrings.t("locket.manage"),
                        false,
                        () -> self.trackChildDialog(LocketVipDialog.show(host, () -> {
                            self.subtitles.syncVipFolderUi();
                            LocketQuickActionPill.refresh();
                        })));
            });
            self.search.registerSearchEntry(
                    vipRow,
                    vipGroup,
                    "history vip auto-save friends archive incoming moments",
                    "save base folder pictures image dcim locket per-person subfolder manage vip friends",
                    LocketExtraDialog.FilterCategory.PRIVACY,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.VIP_AUTO_SAVE)
                            || LocketExtraFormat.isBoolModified(LocketSettings.VIP_PER_PERSON_SUBFOLDER)
                            || !"Pictures/Locket".equals(LocketSettings.VIP_SAVE_BASE_DIR.get()));
        }

        self.search.addFeatureToggle(host, card, LocketSettings.MONTHLY_REWIND, "ic_videocam", true, LocketStrings.t("locket.monthly_rewind_24_7"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY, "history recap monthly yearly december", null);
        self.search.addFeatureToggle(host, card, LocketSettings.CATCH_UP_DECK, "ic_sparkle", false, LocketStrings.t("locket.unlock_catch_up_deck"),
                ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY, "history missed swipe deck", null);
        self.search.addFeatureToggle(host, card, LocketSettings.HISTORY_CACHE_BOOST, "ic_flash_small", false,
                LocketStrings.t("locket.larger_history_cache_pages"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY,
                "history 48 moments journal cache", null);
        self.search.addFeatureToggle(host, card, LocketSettings.ALL_SHARE_DESTINATIONS, "ic_nav_share", false,
                LocketStrings.t("locket.all_history_share_destinations"), ToggleMode.RESTART, LocketExtraDialog.FilterCategory.PRIVACY,
                "whatsapp telegram messenger zalo instagram", null);

        self.search.registerSection(content, LocketStrings.t("locket.history_vip"), card);
    }
}
