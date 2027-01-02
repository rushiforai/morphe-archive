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
import android.app.Dialog;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import java.util.Locale;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketLocale;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.camera.LocketAlwaysOnFlash;
import me.toidicakhia.extension.locket.camera.LocketBrightnessBoost;
import me.toidicakhia.extension.locket.camera.LocketFilmStyle;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.debug.LocketStorageCleaner;
import me.toidicakhia.extension.locket.friends.LocketFriendExtras;
import me.toidicakhia.extension.locket.privacy.LocketAccountPrivacy;
import me.toidicakhia.extension.locket.settings.FeatureIntSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketOptionPickerDialog;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketUiDensity;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Option pickers and modal child dialogs opened from Locket Extra rows. */
final class LocketExtraPickers {
    private final LocketExtraDialog self;

    LocketExtraPickers(LocketExtraDialog self) {
        this.self = self;
    }

    // ------------------------------------------------------------------
    // Picker & modal helpers (100% dark bottom sheets)
    // ------------------------------------------------------------------

    void showGoldColorPicker(Activity host, TextView chip) {
        String[][] options = LocketSettings.GOLD_COLOR_OPTIONS;
        LocketOptionPickerDialog.Spec.Builder b = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.gold_colour"))
                .subtitle(LocketStrings.t("locket.applies_after_restarting_locket"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(LocketSettings.getGoldColor().toUpperCase(Locale.US))
                .defaultValue(LocketSettings.STOCK_GOLD_COLOR);
        for (int i = 0; i < options.length; i++) {
            String[] opt = options[i];
            b.addPreset(LocketStrings.t(LocketSettings.GOLD_COLOR_NAME_IDS[i]) + " (" + opt[0] + ")", opt[0]);
        }
        b.onSave(val -> {
            LocketSettings.setGoldColor(host, val);
            LocketPreferences.flush(host);
            if (chip != null) {
                chip.setText(LocketExtraFormat.localizedGoldColorLabel(val));
            }
            self.subtitles.showRestartBanner();
        });
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, b.build(), null));
    }

    static String uiDensityLabel(int choice) {
        return switch (choice) {
            case LocketUiDensity.SYSTEM -> LocketStrings.t("locket.system");
            case LocketUiDensity.COMPACT -> LocketStrings.t("locket.ui_density_compact");
            default -> LocketStrings.t("locket.ui_density_dpi", choice);
        };
    }

    void showUiDensityPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.ui_density"))
                .subtitle(LocketStrings.t("locket.applies_after_restarting_locket"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketUiDensity.MIN_CUSTOM_DPI, LocketUiDensity.MAX_CUSTOM_DPI)
                .unit("DPI")
                .currentValue(Integer.toString(LocketUiDensity.savedChoice()))
                .defaultValue(Integer.toString(LocketUiDensity.SYSTEM))
                .addPreset(uiDensityLabel(LocketUiDensity.SYSTEM), Integer.toString(LocketUiDensity.SYSTEM))
                .addPreset(uiDensityLabel(LocketUiDensity.COMPACT), Integer.toString(LocketUiDensity.COMPACT),
                        LocketStrings.t("locket.ui_density_compact_description"))
                .onSave(value -> {
                    int choice = Integer.parseInt(value);
                    if (choice != LocketUiDensity.savedChoice()) {
                        LocketSettings.UI_DENSITY.set(host, choice);
                        LocketPreferences.flush(host);
                        chip.setText(uiDensityLabel(choice));
                        self.subtitles.showRestartBanner();
                    }
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    void showFontPicker(Activity host) {
        String normalized = LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
        LocketOptionPickerDialog.Spec.Builder b = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.app_font"))
                .subtitle(LocketStrings.t("locket.choose_proxima_soft_default_a_system_family_or_import_a_ttf"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(normalized)
                .defaultValue(LocketFonts.FAMILY_DEFAULT)
                .addPreset(LocketStrings.t("locket.proxima_soft_default"),
                        LocketFonts.FAMILY_DEFAULT, LocketStrings.t("locket.locket_s_bundled_proxima_soft_typeface"))
                .addPreset(LocketStrings.t("locket.import_ttf_otf_file"), "__import__", LocketStrings.t("locket.pick_a_font_file_from_device_storage"));
        if (LocketFonts.hasCustomImportedFont(host)) {
            b.addPreset(LocketStrings.t("locket.imported_custom_font"), LocketFonts.FAMILY_CUSTOM_FILE, LocketStrings.t("locket.use_your_saved_ttf_otf_file"));
        }
        b.addPreset(LocketStrings.t("locket.sans_serif"), "sans-serif")
                .addPreset(LocketStrings.t("locket.sans_serif_medium"), "sans-serif-medium")
                .addPreset(LocketStrings.t("locket.sans_serif_light"), "sans-serif-light")
                .addPreset(LocketStrings.t("locket.sans_serif_condensed"), "sans-serif-condensed")
                .addPreset(LocketStrings.t("locket.serif"), "serif")
                .addPreset(LocketStrings.t("locket.monospace"), "monospace")
                .addPreset(LocketStrings.t("locket.cursive"), "cursive")
                .onSave(val -> {
                    if ("__import__".equals(val)) {
                        self.subtitles.launchFontFilePickerGuarded(host);
                        return;
                    }
                    LocketSettings.CUSTOM_FONT.set(host, LocketFonts.FAMILY_DEFAULT.equals(val) ? "" : val);
                    LocketPreferences.flush(host);
                    self.subtitles.syncFontUi(host);
                    self.subtitles.showRestartBanner();
                })
                .onReset(() -> {
                    LocketSettings.CUSTOM_FONT.set(host, "");
                    LocketPreferences.flush(host);
                    self.subtitles.syncFontUi(host);
                    self.subtitles.showRestartBanner();
                });
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, b.build(), null));
    }

    void showCameraFilmStylePicker(Activity host, TextView chip) {
        LocketFilmStyle.Preset[] presets = LocketFilmStyle.presets();
        LocketOptionPickerDialog.Spec.Builder b = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.camera_film_style"))
                .subtitle(LocketStrings.t("locket.applies_to_new_captures_immediately"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(LocketSettings.getCameraFilmStyle())
                .defaultValue(LocketFilmStyle.ORIGINAL_ID);
        for (LocketFilmStyle.Preset p : presets) {
            b.addPreset(p.label, p.id);
        }
        b.onSave(val -> {
            LocketSettings.setCameraFilmStyle(host, val);
            LocketPreferences.flush(host);
            if (chip != null) {
                chip.setText(LocketStrings.t(LocketSettings.CAMERA_FILM_STYLE.localizedDescription()));
            }
            self.fmt.invalidateFilmTint(host);
        });
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, b.build(), null));
    }

    void showTorchHoldDelayPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.hold_delay"))
                .subtitle(LocketStrings.t("locket.how_long_to_hold_the_viewfinder_flash_icon_to_toggle_always"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.TORCH_HOLD_DELAY_MS.min(), LocketSettings.TORCH_HOLD_DELAY_MS.max())
                .unit("ms")
                .currentValue(Integer.toString(LocketSettings.TORCH_HOLD_DELAY_MS.get()))
                .defaultValue(Integer.toString(LocketSettings.TORCH_HOLD_DELAY_MS.defaultValue()))
                .addPreset(LocketStrings.t("locket.250_ms"), "250")
                .addPreset(LocketStrings.t("locket.350_ms_default"), "350")
                .addPreset(LocketStrings.t("locket.500_ms"), "500")
                .addPreset(LocketStrings.t("locket.750_ms"), "750")
                .onSave(val -> {
                    LocketSettings.TORCH_HOLD_DELAY_MS.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                    LocketAlwaysOnFlash.refresh();
                })
                .onReset(() -> {
                    LocketSettings.TORCH_HOLD_DELAY_MS.set(host, LocketSettings.TORCH_HOLD_DELAY_MS.defaultValue());
                    LocketPreferences.flush(host);
                    LocketAlwaysOnFlash.refresh();
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showZoomTapStopsPicker(Activity host, TextView chip) {
        String currentEditable = self.fmt.formatZoomStopsEditableCurrent();
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.extended_zoom_tap_stops"))
                .subtitle(
                        LocketStrings.t("locket.custom_stop_cycle_when_tapping_the_viewfinder_zoom_pill_28_s"))
                .kind(LocketOptionPickerDialog.InputKind.ZOOM_STOPS)
                .currentValue(currentEditable)
                .defaultValue("0.5, 1, 2, 3")
                .addPreset(LocketStrings.t("locket.0_5_1_2"), "0.5, 1, 2")
                .addPreset(LocketStrings.t("locket.0_5_1_3"), "0.5, 1, 3")
                .addPreset(LocketStrings.t("locket.0_5_1_2_3_default"), "0.5, 1, 2, 3")
                .addPreset(LocketStrings.t("locket.0_5_1_2_3_5"), "0.5, 1, 2, 3, 5")
                .addPreset(LocketStrings.t("locket.1_2_3_no_ultrawide"), "1, 2, 3")
                .validator(LocketExtraDialog::validateZoomTapStopsInput)
                .onSave(val -> {
                    LocketSettings.setZoomTapStops(host, LocketExtraDialog.normalizeZoomTapStopsInput(val));
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(self.fmt.formatZoomStopsChip());
                    }
                    Toast.makeText(host, LocketStrings.t("locket.zoom_stops_updated_live"), Toast.LENGTH_SHORT)
                            .show();
                })
                .onReset(() -> {
                    LocketSettings.setZoomTapStops(host, LocketSettings.ZOOM_TAP_STOPS.defaultValue());
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(self.fmt.formatZoomStopsChip());
                    }
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    void showCameraBrightnessPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(
                LocketStrings.t("locket.camera_brightness_percent"))
                .subtitle(LocketStrings.t("locket.camera_brightness_percent_description"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.CAMERA_BRIGHTNESS_PERCENT.min(), LocketSettings.CAMERA_BRIGHTNESS_PERCENT.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.CAMERA_BRIGHTNESS_PERCENT.get()))
                .defaultValue(Integer.toString(LocketSettings.CAMERA_BRIGHTNESS_PERCENT.defaultValue()))
                .addPreset("50%", "50")
                .addPreset("75%", "75")
                .addPreset("100%", "100")
                .onSave(val -> {
                    LocketSettings.CAMERA_BRIGHTNESS_PERCENT.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                    if (chip != null) chip.setText(LocketSettings.CAMERA_BRIGHTNESS_PERCENT.get() + "%");
                    LocketBrightnessBoost.apply(host);
                })
                .onReset(() -> {
                    LocketSettings.CAMERA_BRIGHTNESS_PERCENT.set(host,
                            LocketSettings.CAMERA_BRIGHTNESS_PERCENT.defaultValue());
                    LocketPreferences.flush(host);
                    if (chip != null) chip.setText(LocketSettings.CAMERA_BRIGHTNESS_PERCENT.get() + "%");
                    LocketBrightnessBoost.apply(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    void showPhotoQualityPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.jpeg_quality"))
                .subtitle(LocketStrings.t("locket.full_photo_compression_quality_50100_applies_to_the_next_pho"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.PHOTO_QUALITY.min(), LocketSettings.PHOTO_QUALITY.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.PHOTO_QUALITY.get()))
                .defaultValue(Integer.toString(LocketSettings.PHOTO_QUALITY.defaultValue()))
                .addPreset(LocketStrings.t("locket.70_smaller_files"), "70")
                .addPreset(LocketStrings.t("locket.80_default"), "80")
                .addPreset(LocketStrings.t("locket.90_high_quality"), "90")
                .addPreset(LocketStrings.t("locket.95_very_high"), "95")
                .addPreset(LocketStrings.t("locket.100_max"), "100")
                .onSave(val -> {
                    LocketSettings.PHOTO_QUALITY.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(LocketSettings.PHOTO_QUALITY.get() + "%");
                    }
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    void showVideoBitratePicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.video_quality_bitrate"))
                .subtitle(LocketStrings.t("locket.higher_bitrate_keeps_more_detail_6001200_kbps_applies_to_nex"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.VIDEO_BITRATE.min(), LocketSettings.VIDEO_BITRATE.max())
                .unit("kbps")
                .currentValue(Integer.toString(LocketSettings.VIDEO_BITRATE.get()))
                .defaultValue(Integer.toString(LocketSettings.VIDEO_BITRATE.defaultValue()))
                .addPreset(LocketStrings.t("locket.600_kbps_data_saver"), "600")
                .addPreset(LocketStrings.t("locket.800_kbps_balanced"), "800")
                .addPreset(LocketStrings.t("locket.1000_kbps_default"), "1000")
                .addPreset(LocketStrings.t("locket.1200_kbps_max_detail"), "1200")
                .onSave(val -> {
                    LocketSettings.VIDEO_BITRATE.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showMaxVideoLengthPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.max_recording_time"))
                .subtitle(LocketStrings.t("locket.camera_recordings_stop_at_this_length_160_seconds"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.min(), LocketSettings.MAX_VIDEO_LENGTH_SECONDS.max())
                .unit("s")
                .currentValue(Integer.toString(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get()))
                .defaultValue(Integer.toString(LocketSettings.MAX_VIDEO_LENGTH_SECONDS.defaultValue()))
                .addPreset(LocketStrings.t("locket.10_seconds_stock"), "10")
                .addPreset(LocketStrings.t("locket.15_seconds"), "15")
                .addPreset(LocketStrings.t("locket.30_seconds"), "30")
                .addPreset(LocketStrings.t("locket.60_seconds_default"), "60")
                .onSave(val -> {
                    LocketSettings.MAX_VIDEO_LENGTH_SECONDS.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showMotionPhotoModePicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec.Builder builder = new LocketOptionPickerDialog.Spec.Builder(
                LocketStrings.t("locket.motion_photos"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(LocketMotionPhotoMode.current().name())
                .defaultValue(LocketMotionPhotoMode.DEFAULT.name())
                .onSave(value -> LocketMotionPhotoMode.valueOf(value).save(host));
        for (LocketMotionPhotoMode mode : LocketMotionPhotoMode.values()) {
            if (mode.isAvailable()) builder.addPreset(mode.label(), mode.name());
        }
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, builder.build(), onSaved));
    }
    void showVideoSizePicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.video_size"))
                .subtitle(LocketStrings.t("locket.square_upload_target_resolution_applies_to_the_next_video"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(0, LocketSettings.MAX_CUSTOM_VIDEO_SIZE)
                .unit("px")
                .currentValue(Integer.toString(LocketSettings.VIDEO_SIZE.get()))
                .defaultValue("0")
                .validator(raw -> {
                    try {
                        int value = Integer.parseInt(raw.trim());
                        if (value == 0 || (value >= LocketSettings.MIN_CUSTOM_VIDEO_SIZE
                                && value <= LocketSettings.MAX_CUSTOM_VIDEO_SIZE)) {
                            return null;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                    return LocketStrings.t("locket.must_be_between_d_and_d",
                            LocketSettings.MIN_CUSTOM_VIDEO_SIZE, LocketSettings.MAX_CUSTOM_VIDEO_SIZE);
                })
                .addPreset(LocketStrings.t("locket.auto_fit_6_mib"), "0")
                .addPreset(LocketStrings.t("locket.10801080"), "1080")
                .addPreset(LocketStrings.t("locket.720720"), "720")
                .addPreset(LocketStrings.t("locket.576576"), "576")
                .addPreset(LocketStrings.t("locket.480480"), "480")
                .addPreset(LocketStrings.t("locket.368368"), "368")
                .addPreset(LocketStrings.t("locket.256256"), "256")
                .addPreset(LocketStrings.t("locket.176176"), "176")
                .onSave(val -> {
                    LocketSettings.VIDEO_SIZE.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showPhotoUploadSizePicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(
                LocketStrings.t("locket.photo_upload_size"))
                .subtitle(LocketStrings.t("locket.photo_upload_size_description_1440_2160_3840_7680"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.PHOTO_UPLOAD_SIZE.get()))
                .defaultValue(Integer.toString(LocketSettings.PHOTO_UPLOAD_SIZE.defaultValue()))
                .addPreset("1440 px", "1440")
                .addPreset("2160 px", "2160")
                .addPreset("3840 px (4K)", "3840")
                .addPreset("7680 px (8K)", "7680")
                .onSave(val -> {
                    LocketSettings.PHOTO_UPLOAD_SIZE.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showPhotoUploadQualityPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(
                LocketStrings.t("locket.photo_upload_quality"))
                .subtitle(LocketStrings.t("locket.photo_upload_quality_description_50100"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.PHOTO_UPLOAD_QUALITY.min(), LocketSettings.PHOTO_UPLOAD_QUALITY.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.PHOTO_UPLOAD_QUALITY.get()))
                .defaultValue(Integer.toString(LocketSettings.PHOTO_UPLOAD_QUALITY.defaultValue()))
                .onSave(val -> {
                    LocketSettings.PHOTO_UPLOAD_QUALITY.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showDefaultReactionPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.default_reaction"))
                .subtitle(LocketStrings.t("locket.enter_1_emoji_or_choose_a_preset_applies_after_restart"))
                .kind(LocketOptionPickerDialog.InputKind.EMOJI_TEXT)
                .range(1, 1)
                .currentValue(LocketSettings.DEFAULT_REACTION.get())
                .defaultValue("")
                .addPreset(LocketStrings.t("locket.locket_s_order_default"), "")
                .addPreset(LocketStrings.t("locket.yellow_heart"), "\uD83D\uDC9B")
                .addPreset(LocketStrings.t("locket.fire"), "\uD83D\uDD25")
                .addPreset(LocketStrings.t("locket.laugh"), "\uD83D\uDE02")
                .addPreset(LocketStrings.t("locket.red_heart"), "\u2764\uFE0F")
                .addPreset(LocketStrings.t("locket.skull"), "\uD83D\uDC80")
                .addPreset(LocketStrings.t("locket.smiling_hearts"), "\uD83E\uDD70")
                .onSave(val -> {
                    LocketSettings.DEFAULT_REACTION.set(host, val);
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(LocketStrings.t(LocketSettings.DEFAULT_REACTION.localizedDescription()));
                    }
                    self.subtitles.showRestartBanner();
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    void showCustomQuickReactionsPicker(Activity host, Runnable onSaved) {
        String current = String.join(" ", LocketSettings.getCustomQuickReactionsList());
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.reaction_emojis"))
                .subtitle(LocketStrings.t("locket.120_emojis_shown_on_the_quick_reaction_bar_applies_after_res"))
                .kind(LocketOptionPickerDialog.InputKind.EMOJI_TEXT)
                .range(1, 20)
                .currentValue(current)
                .defaultValue("")
                .addPreset(LocketStrings.t("locket.classic_2"),
                        "\u2764\uFE0F \uD83D\uDD25 \uD83D\uDE02 \uD83D\uDE2D \uD83D\uDC80")
                .addPreset(LocketStrings.t("locket.warm"),
                        "\uD83D\uDC9B \uD83E\uDD70 \u2728 \uD83D\uDD25 \uD83D\uDE02")
                .addPreset(LocketStrings.t("locket.hype_2"),
                        "\uD83D\uDD25 \uD83D\uDC80 \uD83D\uDE2D \uD83D\uDCAF \uD83E\uDEF6")
                .validator(LocketExtraDialog::validateCustomQuickReactionsInput)
                .onSave(val -> {
                    LocketSettings.setCustomQuickReactions(host, val);
                    LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.set(host, true);
                    LocketPreferences.flush(host);
                    if (self.customQuickReactionsSwitch != null) {
                        self.customQuickReactionsSwitch.setChecked(true, false);
                    }
                    self.subtitles.showRestartBanner();
                })
                .onReset(() -> {
                    LocketSettings.setCustomQuickReactions(host, "");
                    LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.set(host, false);
                    LocketPreferences.flush(host);
                    if (self.customQuickReactionsSwitch != null) {
                        self.customQuickReactionsSwitch.setChecked(false, false);
                    }
                    self.subtitles.showRestartBanner();
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showVipFolderPicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.vip_save_base_folder"))
                .subtitle(
                        LocketStrings.t("locket.choose_a_base_gallery_folder_under_pictures_dcim_or_movies_e"))
                .kind(LocketOptionPickerDialog.InputKind.FOLDER_PATH)
                .currentValue(LocketSettings.VIP_SAVE_BASE_DIR.get())
                .defaultValue("Pictures/Locket")
                .addPreset(LocketStrings.t("locket.pictures_locket_default"), "Pictures/Locket")
                .addPreset("DCIM/Locket", "DCIM/Locket")
                .addPreset("Pictures/image", "Pictures/image")
                .onSave(val -> {
                    LocketSettings.VIP_SAVE_BASE_DIR.set(host, val);
                    LocketPreferences.flush(host);
                    self.subtitles.syncVipFolderUi();
                })
                .onReset(() -> {
                    LocketSettings.VIP_SAVE_BASE_DIR.set(host, "Pictures/Locket");
                    LocketPreferences.flush(host);
                    self.subtitles.syncVipFolderUi();
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    void showBiometricTimeoutPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.lock_timeout"))
                .subtitle(LocketStrings.t("locket.grace_period_in_background_before_re_locking_03600_s"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(0, 3600)
                .unit("s")
                .currentValue(Integer.toString(LocketSettings.BIOMETRIC_TIMEOUT.get()))
                .defaultValue(Integer.toString(LocketSettings.BIOMETRIC_TIMEOUT.defaultValue()))
                .addPreset(LocketStrings.t("locket.immediately_0_s"), "0")
                .addPreset(LocketStrings.t("locket.30_seconds"), "30")
                .addPreset(LocketStrings.t("locket.1_minute_default"), "60")
                .addPreset(LocketStrings.t("locket.5_minutes"), "300")
                .addPreset(LocketStrings.t("locket.15_minutes"), "900")
                .onSave(val -> {
                    LocketSettings.BIOMETRIC_TIMEOUT.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showWidgetRefreshPicker(Activity host, TextView chip) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.widget_refresh_interval"))
                .subtitle(LocketStrings.t("locket.background_polling_interval_in_minutes_160_applies_after_res"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.WIDGET_REFRESH_MINUTES.min(), LocketSettings.WIDGET_REFRESH_MINUTES.max())
                .unit("min")
                .currentValue(Integer.toString(LocketSettings.WIDGET_REFRESH_MINUTES.get()))
                .defaultValue(Integer.toString(LocketSettings.WIDGET_REFRESH_MINUTES.defaultValue()))
                .addPreset(LocketStrings.t("locket.5_minutes"), "5")
                .addPreset(LocketStrings.t("locket.8_minutes_default"), "8")
                .addPreset(LocketStrings.t("locket.15_minutes"), "15")
                .addPreset(LocketStrings.t("locket.30_minutes"), "30")
                .addPreset(LocketStrings.t("locket.60_minutes"), "60")
                .onSave(val -> {
                    LocketSettings.WIDGET_REFRESH_MINUTES.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                    if (chip != null) {
                        chip.setText(LocketSettings.WIDGET_REFRESH_MINUTES.get() + LocketStrings.t("locket.min"));
                    }
                    self.subtitles.showRestartBanner();
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    void showWidgetBatteryThresholdPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.low_battery_threshold"))
                .subtitle(LocketStrings.t("locket.pause_widget_refreshes_at_or_below_this_battery_percentage_5"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.WIDGET_LOW_BATTERY_PCT.min(), LocketSettings.WIDGET_LOW_BATTERY_PCT.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.WIDGET_LOW_BATTERY_PCT.get()))
                .defaultValue(Integer.toString(LocketSettings.WIDGET_LOW_BATTERY_PCT.defaultValue()))
                .addPreset(LocketStrings.t("locket.10"), "10")
                .addPreset(LocketStrings.t("locket.15_default"), "15")
                .addPreset(LocketStrings.t("locket.20"), "20")
                .addPreset(LocketStrings.t("locket.30"), "30")
                .onSave(val -> {
                    LocketSettings.WIDGET_LOW_BATTERY_PCT.set(host, Integer.parseInt(val));
                    LocketPreferences.flush(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showWidgetBlurStrengthPicker(Activity host, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.widget_blur_strength"))
                .subtitle(LocketStrings.t("locket.privacy_blur_intensity_on_the_home_screen_widget_20100"))
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(LocketSettings.WIDGET_BLUR_STRENGTH.min(), LocketSettings.WIDGET_BLUR_STRENGTH.max())
                .unit("%")
                .currentValue(Integer.toString(LocketSettings.WIDGET_BLUR_STRENGTH.get()))
                .defaultValue(Integer.toString(LocketSettings.WIDGET_BLUR_STRENGTH.defaultValue()))
                .addPreset(LocketStrings.t("locket.light_40"), "40")
                .addPreset(LocketStrings.t("locket.medium_70_default"), "70")
                .addPreset(LocketStrings.t("locket.heavy_95"), "95")
                .onSave(val -> {
                    LocketSettings.WIDGET_BLUR_STRENGTH.set(host, Integer.parseInt(val));
                    self.fmt.notifyWidgetChanged(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showWidgetDimmingLevelPicker(Activity host, String title, FeatureIntSetting setting, Runnable onSaved) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(title)
                .kind(LocketOptionPickerDialog.InputKind.NUMERIC)
                .range(setting.min(), setting.max())
                .unit("%")
                .currentValue(Integer.toString(setting.get()))
                .defaultValue(Integer.toString(setting.defaultValue()))
                .onSave(value -> {
                    setting.set(host, Integer.parseInt(value));
                    self.fmt.notifyWidgetChanged(host);
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, onSaved));
    }

    void showFriendNicknamesSheet(Activity host) {
        self.showTrackedChildDialog(
                new LocketExtraDialog.SimpleModalSheet(host, self.theme, LocketStrings.t("locket.friend_nicknames"), LocketStrings.t("locket.set_or_remove_custom_display_nicknames"), true) {
                    @Override
                    protected void populateBody(Activity a, LinearLayout body) {
                        LinearLayout card = ui.buildCard();
                        card.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

                        EditText friendInput =
                                buildModalInput(a, "", LocketStrings.t("locket.friend_name_or_username"), InputType.TYPE_CLASS_TEXT);
                        card.addView(friendInput);

                        EditText nickInput = buildModalInput(
                                a, "", LocketStrings.t("locket.custom_nickname_leave_empty_to_remove"), InputType.TYPE_CLASS_TEXT);
                        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        nlp.topMargin = theme.dp(10);
                        nickInput.setLayoutParams(nlp);
                        card.addView(nickInput);

                        TextView current = new TextView(a);
                        current.setText(LocketStrings.t("locket.saved_s", LocketSettings.getFriendNicknamesJson()));
                        current.setTextColor(LocketTheme.COLOR_WHITE_60);
                        current.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        current.setTypeface(theme.fontMedium);
                        current.setPadding(0, theme.dp(10), 0, 0);
                        card.addView(current);

                        body.addView(card);
                        body.addView(buildModalActionRow(a, LocketStrings.t("locket.close"), LocketStrings.t("locket.save"), this::dismiss, () -> {
                            String friendKey = friendInput.getText() == null
                                    ? ""
                                    : friendInput.getText().toString().trim();
                            String nickname = nickInput.getText() == null
                                    ? ""
                                    : nickInput.getText().toString().trim();
                            if (friendKey.isEmpty()) {
                                friendInput.setError(LocketStrings.t("locket.enter_a_friend_name_or_username"));
                                return;
                            }
                            LocketFriendExtras.setNickname(a, friendKey, nickname);
                            LocketPreferences.flush(a);
                            dismiss();
                        }));
                    }
                });
    }

    void showFriendLastSendSheet(Activity host) {
        List<String> lines = LocketFriendExtras.getFormattedLastSends();
        String message = lines.isEmpty()
                ? LocketStrings.t("locket.no_friend_locket_timestamps_recorded_yet")
                : TextUtils.join("\n", lines);
        self.showTrackedChildDialog(
                new LocketExtraDialog.SimpleModalSheet(
                        host, self.theme, LocketStrings.t("locket.friend_last_locket_sent_2"), LocketStrings.t("locket.most_recent_recorded_moment_per_friend"), false) {
                    @Override
                    protected void populateBody(Activity a, LinearLayout body) {
                        LinearLayout card = ui.buildCard();
                        card.setPadding(theme.dp(16), theme.dp(14), theme.dp(16), theme.dp(14));
                        TextView tv = new TextView(a);
                        tv.setText(message);
                        tv.setTextColor(LocketTheme.COLOR_WHITE_88);
                        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                        tv.setTypeface(theme.fontMedium);
                        tv.setLineSpacing(theme.dp(4), 1.0f);
                        card.addView(tv);
                        body.addView(card);
                    }
                });
    }

    void showWidgetNightHoursSheet(Activity host, Runnable onSaved) {
        self.showTrackedChildDialog(
                new LocketExtraDialog.SimpleModalSheet(
                        host, self.theme, LocketStrings.t("locket.sleep_hours_window_2"), LocketStrings.t("locket.enter_24_hour_start_and_end_hours_023"), true) {
                    @Override
                    protected void populateBody(Activity a, LinearLayout body) {
                        LinearLayout card = ui.buildCard();
                        card.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

                        EditText startInput = buildModalInput(
                                a,
                                String.valueOf(LocketSettings.getWidgetNightStartHour()),
                                LocketStrings.t("locket.start_hour_0_23_default_23"),
                                InputType.TYPE_CLASS_NUMBER);
                        card.addView(startInput);

                        EditText endInput = buildModalInput(
                                a,
                                String.valueOf(LocketSettings.getWidgetNightEndHour()),
                                LocketStrings.t("locket.end_hour_0_23_default_6"),
                                InputType.TYPE_CLASS_NUMBER);
                        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        elp.topMargin = theme.dp(10);
                        endInput.setLayoutParams(elp);
                        card.addView(endInput);

                        body.addView(card);
                        body.addView(buildModalActionRow(a, LocketStrings.t("locket.cancel"), LocketStrings.t("locket.save"), this::dismiss, () -> {
                            String startRaw = startInput.getText() == null
                                    ? ""
                                    : startInput.getText().toString().trim();
                            String endRaw = endInput.getText() == null
                                    ? ""
                                    : endInput.getText().toString().trim();
                            final int start;
                            final int end;
                            try {
                                start = Integer.parseInt(startRaw);
                                end = Integer.parseInt(endRaw);
                            } catch (NumberFormatException ignored) {
                                startInput.setError(LocketStrings.t("locket.enter_hours_between_0_and_23"));
                                return;
                            }
                            if (start < 0 || start > 23) {
                                startInput.setError(LocketStrings.t("locket.start_hour_must_be_023"));
                                return;
                            }
                            if (end < 0 || end > 23) {
                                endInput.setError(LocketStrings.t("locket.end_hour_must_be_023"));
                                return;
                            }
                            LocketSettings.setWidgetNightHours(a, start, end);
                            if (LocketSettings.WIDGET_NIGHT_DIMMING.isActive()) {
                                self.fmt.notifyWidgetChanged(a);
                            } else {
                                LocketPreferences.flush(a);
                            }
                            if (onSaved != null) {
                                onSaved.run();
                            }
                            dismiss();
                        }));
                    }
                });
    }

    private static String logLevelDescription(String level) {
        String normalized = LocketLogger.normalizeLevel(level);
        if (LocketLogger.LEVEL_MINIMAL.equals(normalized)) {
            return "Minimal (errors and crashes only)";
        }
        if (LocketLogger.LEVEL_DETAILED.equals(normalized)) {
            return "Detailed (includes debug traces and startup logcat)";
        }
        return "Normal (errors, warnings, and key events)";
    }

    static String localizedLogLevelDescription(String level) {
        String normalized = LocketLogger.normalizeLevel(level);
        if (LocketLogger.LEVEL_MINIMAL.equals(normalized)) {
            return LocketStrings.t("locket.minimal_errors_and_crashes_only");
        }
        if (LocketLogger.LEVEL_DETAILED.equals(normalized)) {
            return LocketStrings.t("locket.detailed_includes_debug_traces_and_startup_logcat");
        }
        return LocketStrings.t("locket.normal_errors_warnings_and_key_events");
    }

    void addDisplayLanguageRow(Activity host, LinearLayout card) {
        String current = LocketSettings.DISPLAY_LANGUAGE.get();
        TextView chip = self.ui.addModeChoiceRow(
                card,
                "ic_settings",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketStrings.t("locket.display_language"),
                LocketStrings.t("locket.applies_to_every_locket_extra_screen_right_away"),
                null,
                LocketStrings.languageLabel(current),
                () -> showDisplayLanguagePicker(host));
        self.search.registerSearchEntry(LocketExtraFormat.rowFromChip(chip), null,
                "display language locale translation english vietnamese", "", LocketExtraDialog.FilterCategory.MASTER,
                () -> !LocketSettings.DISPLAY_LANGUAGE.defaultValue().equals(LocketSettings.DISPLAY_LANGUAGE.get()));
    }

    private void showDisplayLanguagePicker(Activity host) {
        String current = LocketSettings.DISPLAY_LANGUAGE.get();
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.choose_display_language"))
                .subtitle(LocketStrings.t("locket.applies_to_every_locket_extra_screen_right_away"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(current)
                .defaultValue("auto")
                .addPreset(LocketStrings.t("locket.auto"), "auto")
                .addPreset(LocketStrings.t("locket.tieng_viet"), "vi")
                .addPreset(LocketStrings.t("locket.english"), "en")
                .onSave(val -> applyDisplayLanguage(host, val))
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    private void applyDisplayLanguage(Activity host, String value) {
        int scrollY = self.contentScrollView != null ? self.contentScrollView.getScrollY() : 0;
        LocketSettings.DISPLAY_LANGUAGE.set(host, value);
        LocketPreferences.flush(host);
        LocketStrings.setLanguage(LocketSettings.resolveEffectiveLanguage());
        self.buildUi(host);
        LocketLocale.applyHostLanguage(host, value);
        if (self.contentScrollView != null) {
            self.contentScrollView.post(() -> {
                if (self.contentScrollView != null) {
                    self.contentScrollView.scrollTo(0, scrollY);
                }
            });
        }
    }

    void showLogLevelPicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.log_level"))
                .subtitle(LocketStrings.t("locket.controls_verbosity_and_local_log_retention_cap_takes_effect"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(LocketSettings.getLogLevel())
                .defaultValue(LocketLogger.LEVEL_NORMAL)
                .addPreset(LocketStrings.t("locket.minimal_errors_crashes"), LocketLogger.LEVEL_MINIMAL)
                .addPreset(LocketStrings.t("locket.normal_default"), LocketLogger.LEVEL_NORMAL)
                .addPreset(LocketStrings.t("locket.detailed_debug_startup_logcat"), LocketLogger.LEVEL_DETAILED)
                .onSave(val -> {
                    LocketSettings.setLogLevel(host, val);
                    LocketPreferences.flush(host);
                    if (self.logLevelSubtitle != null) {
                        self.logLevelSubtitle.setText(localizedLogLevelDescription(LocketSettings.getLogLevel()));
                    }
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    private static String autoDeleteDurationLabel(int hours) {
        if (hours <= 0) {
            return "Off";
        }
        if (hours == 24) {
            return "24 hours";
        }
        if (hours % 24 == 0) {
            int days = hours / 24;
            return days + (days == 1 ? " day" : " days");
        }
        return hours + " hours";
    }

    private static String localizedAutoDeleteDurationLabel(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_2");
        }
        if (hours == 24) {
            return LocketStrings.t("locket.24_hours");
        }
        if (hours % 24 == 0) {
            int days = hours / 24;
            return days == 1 ? LocketStrings.t("locket.1_day") : LocketStrings.t("locket.d_days", days);
        }
        return LocketStrings.t("locket.d_hours", hours);
    }

    private static String logAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_saved_logs_are_kept_until_cleared_manually");
        }
        return LocketStrings.t("locket.s_auto_deletes_older_extension_and_exported_logs",
                localizedAutoDeleteDurationLabel(hours));
    }

    void showLogAutoDeletePicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.log_auto_delete"))
                .subtitle(LocketStrings.t("locket.removes_saved_extension_and_exported_logs_older_than_this_in"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.getLogAutoDeleteHours()))
                .defaultValue(Integer.toString(LocketSettings.DEFAULT_LOG_AUTO_DELETE_HOURS))
                .addPreset(LocketStrings.t("locket.off_2"), "0")
                .addPreset(LocketStrings.t("locket.24_hours"), "24")
                .addPreset(LocketStrings.t("locket.3_days"), "72")
                .addPreset(LocketStrings.t("locket.7_days_default"), "168")
                .addPreset(LocketStrings.t("locket.30_days"), "720")
                .onSave(val -> {
                    int hours = Integer.parseInt(val);
                    LocketSettings.setLogAutoDeleteHours(host, hours);
                    LocketPreferences.flush(host);
                    if (self.logAutoDeleteSubtitle != null) {
                        self.logAutoDeleteSubtitle.setText(LocketExtraDialog.localizedLogAutoDeleteDescription(LocketSettings.getLogAutoDeleteHours()));
                    }
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    private static String cacheAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_temporary_extension_files_are_kept_until_cleared_manuall");
        }
        return LocketStrings.t("locket.s_prunes_extension_temp_files_preserving_files_1h_old",
                localizedAutoDeleteDurationLabel(hours));
    }

    void showCacheAutoDeletePicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.cache_auto_delete"))
                .subtitle(LocketStrings.t("locket.prunes_temporary_extension_media_files_older_than_this_inter"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.getCacheAutoDeleteHours()))
                .defaultValue(Integer.toString(LocketSettings.DEFAULT_CACHE_AUTO_DELETE_HOURS))
                .addPreset(LocketStrings.t("locket.off_2"), "0")
                .addPreset(LocketStrings.t("locket.24_hours"), "24")
                .addPreset(LocketStrings.t("locket.3_days"), "72")
                .addPreset(LocketStrings.t("locket.7_days_default"), "168")
                .addPreset(LocketStrings.t("locket.30_days"), "720")
                .onSave(val -> {
                    int hours = Integer.parseInt(val);
                    LocketSettings.setCacheAutoDeleteHours(host, hours);
                    LocketPreferences.flush(host);
                    if (self.cacheAutoDeleteSubtitle != null) {
                        self.cacheAutoDeleteSubtitle.setText(
                                LocketExtraDialog.localizedCacheAutoDeleteDescription(LocketSettings.getCacheAutoDeleteHours()));
                    }
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    private static String draftAutoDeleteDescription(int hours) {
        if (hours <= 0) {
            return LocketStrings.t("locket.off_saved_drafts_are_never_auto_deleted");
        }
        return LocketStrings.t("locket.s_deletes_saved_drafts_older_than_this_interval",
                localizedAutoDeleteDurationLabel(hours));
    }

    void showDraftAutoDeletePicker(Activity host) {
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder(LocketStrings.t("locket.drafts_auto_delete"))
                .subtitle(LocketStrings.t("locket.deletes_saved_drafts_older_than_this_interval_off_by_default"))
                .kind(LocketOptionPickerDialog.InputKind.PRESET_ONLY)
                .currentValue(Integer.toString(LocketSettings.getDraftAutoDeleteHours()))
                .defaultValue(Integer.toString(LocketSettings.DEFAULT_DRAFT_AUTO_DELETE_HOURS))
                .addPreset(LocketStrings.t("locket.off_default"), "0")
                .addPreset(LocketStrings.t("locket.7_days"), "168")
                .addPreset(LocketStrings.t("locket.14_days"), "336")
                .addPreset(LocketStrings.t("locket.30_days"), "720")
                .onSave(val -> {
                    int hours = Integer.parseInt(val);
                    LocketSettings.setDraftAutoDeleteHours(host, hours);
                    LocketPreferences.flush(host);
                    if (self.draftAutoDeleteSubtitle != null) {
                        self.draftAutoDeleteSubtitle.setText(
                                LocketExtraDialog.localizedDraftAutoDeleteDescription(LocketSettings.getDraftAutoDeleteHours()));
                    }
                })
                .build();
        self.showTrackedChildDialog(new LocketOptionPickerDialog(host, self.theme, spec, null));
    }

    void refreshStorageUsageSubtitle() {
        final TextView targetSub = self.cleanStorageSubtitle;
        final Activity host = self.getHostActivity();
        if (targetSub == null || host == null) {
            return;
        }
        LocketStorageCleaner.measureUsageAsync(host, stats -> {
            Activity live = self.getHostActivity();
            if (live == null) {
                return;
            }
            live.runOnUiThread(() -> {
                if (!self.isHostAlive() || !self.isShowing() || self.cleanStorageSubtitle != targetSub) {
                    return;
                }
                boolean includeAppCache = LocketSettings.isAutoCleanAppCacheEnabled();
                String summary = LocketStrings.t("locket.logs_s_temp_cache_s",
                        LocketStorageCleaner.formatBytes(stats.logBytes),
                        LocketStorageCleaner.formatBytes(stats.extensionCacheBytes));
                if (includeAppCache) {
                    summary += LocketStrings.t("locket.app_cache_s",
                            LocketStorageCleaner.formatBytes(stats.appCacheBytes));
                }
                targetSub.setText(summary);
            });
        });
    }

    void confirmCleanStorageNow(Activity host) {
        boolean includeAppCache = LocketSettings.isAutoCleanAppCacheEnabled();
        String message = LocketStrings.t(includeAppCache
                ? "locket.clear_saved_extension_logs_temporary_cache_files_and_locket"
                : "locket.clear_saved_extension_logs_and_temporary_extension_cache_fil");
        Dialog dialog = LocketUiKit.showConfirmDialog(
                host,
                LocketStrings.t("locket.clean_logs_cache_now"),
                message,
                LocketStrings.t("locket.clean_now"),
                LocketStrings.t("locket.cancel"),
                true,
                () -> LocketStorageCleaner.cleanNowAsync(host, result -> {
                    Activity live = self.getHostActivity();
                    if (live == null) {
                        return;
                    }
                    live.runOnUiThread(() -> {
                        if (!self.isHostAlive()) {
                            return;
                        }
                        int count = result.totalDeletedFiles();
                        String freed = LocketStorageCleaner.formatBytes(result.totalFreedBytes());
                        String toastText = count > 0
                                ? LocketStrings.t(
                                        count == 1 ? LocketStrings.t("locket.cleaned_d_file_s_freed") : LocketStrings.t("locket.cleaned_d_files_s_freed"),
                                        count, freed)
                                : LocketStrings.t("locket.nothing_to_clean");
                        Toast.makeText(live, toastText, Toast.LENGTH_SHORT).show();
                        refreshStorageUsageSubtitle();
                    });
                }));
        self.trackChildDialog(dialog);
    }

    void confirmReset(Activity host) {
        Dialog dialog = LocketUiKit.showConfirmDialog(
                host,
                LocketStrings.t("locket.reset_settings_2"),
                LocketStrings.t("locket.this_clears_all_saved_locket_extra_settings_back_to_defaults"),
                LocketStrings.t("locket.reset"),
                LocketStrings.t("locket.cancel"),
                true,
                () -> {
                    LocketPreferences.resetToDefaults(host);
                    LocketLogger.setLevel(LocketLogger.LEVEL_NORMAL);
                    LocketPreferences.flush(host);
                    LocketAccountPrivacy.invalidate(host);
                    self.subtitles.showRestartBanner();
                    Toast.makeText(host, LocketStrings.t("locket.settings_reset_to_defaults"), Toast.LENGTH_SHORT)
                            .show();
                    self.dismiss();
                });
        self.trackChildDialog(dialog);
    }

    void confirmRestart(Activity host) {
        Dialog dialog = LocketUiKit.showConfirmDialog(host, LocketStrings.t("locket.restart_locket"),
                LocketStrings.t("locket.locket_will_close_and_reopen_so_your_pending_changes_take_ef"), LocketStrings.t("locket.restart_2"), LocketStrings.t("locket.cancel"),
                true, self.fmt::restartLocket);
        self.trackChildDialog(dialog);
    }
}
