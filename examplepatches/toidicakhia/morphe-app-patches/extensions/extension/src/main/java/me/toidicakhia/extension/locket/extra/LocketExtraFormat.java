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
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Process;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import me.toidicakhia.extension.BuildConfig;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.camera.LocketFilmStyle;
import me.toidicakhia.extension.locket.captions.LocketCaptionPresets;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketOptionPickerDialog;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.locket.widget.LocketCustomWidget;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/** Value formatters and small utilities for the Locket Extra sheet. */
final class LocketExtraFormat {
    private final LocketExtraDialog self;

    LocketExtraFormat(LocketExtraDialog self) {
        this.self = self;
    }

    // ------------------------------------------------------------------
    // Formatters & utilities
    // ------------------------------------------------------------------

    static boolean isBoolModified(BoolSetting setting) {
        return setting.get() != setting.defaultValue();
    }

    static View rowFromSubtitle(TextView subtitle) {
        return (View) subtitle.getParent().getParent();
    }

    static View rowFromChip(TextView chip) {
        return (View) chip.getParent();
    }

    String buildViewfinderIconsSummary() {
        StringBuilder sb = new StringBuilder(48);
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_GRID.get(), LocketStrings.t("locket.grid"));
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_TIMER.get(), LocketStrings.t("locket.timer"));
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_MIC.get(), LocketStrings.t("locket.mic"));
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_DRAFTS.get(), LocketStrings.t("locket.drafts"));
        appendSummaryItem(sb, LocketSettings.DRAWER_SHOW_DUAL.isApplied() && LocketSettings.DRAWER_SHOW_DUAL.get(),
                LocketStrings.t("locket.dual_camera"));
        return sb.length() > 0 ? sb.toString() : LocketStrings.t("locket.all_tools_hidden");
    }

    String buildAlwaysOnFlashSummary() {
        StringBuilder sb = new StringBuilder(48);
        sb.append(LocketStrings.t("locket.hold_d_ms", LocketSettings.TORCH_HOLD_DELAY_MS.get()));
        if (LocketSettings.TORCH_AUTO_OFF_AFTER_CAPTURE.get()) {
            sb.append(LocketStrings.t("locket.auto_off_2"));
        }
        sb.append(
                LocketSettings.TORCH_FRONT_BRIGHTNESS_BOOST.get()
                        ? LocketStrings.t("locket.front_boost_on_2")
                        : LocketStrings.t("locket.front_boost_off_2"));
        return sb.toString();
    }

    private static void appendSummaryItem(StringBuilder sb, boolean include, String label) {
        if (!include) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(" \u00B7 ");
        }
        sb.append(label);
    }

    private static void appendPillItem(StringBuilder sb, FeatureBoolSetting setting, String labelId) {
        appendSummaryItem(sb, setting.isApplied() && setting.get(), LocketStrings.t(labelId));
    }

    String buildQuickActionPillSummary() {
        StringBuilder sb = new StringBuilder(32);
        appendPillItem(sb, LocketSettings.PILL_SHOW_BOOKMARK, "locket.bookmark");
        appendPillItem(sb, LocketSettings.PILL_SHOW_SEARCH, "locket.search");
        appendPillItem(sb, LocketSettings.PILL_SHOW_VIP, "locket.vip");
        appendPillItem(sb, LocketSettings.PILL_SHOW_GHOST_VIEW, "locket.mark_as_viewed");
        appendPillItem(sb, LocketSettings.PILL_SHOW_EXPORT, "locket.animation_export");
        appendPillItem(sb, LocketSettings.PILL_SHOW_METADATA, "locket.metadata_inspector");
        appendPillItem(sb, LocketSettings.PILL_SHOW_SHUFFLE, "locket.shuffle");
        return sb.length() > 0 ? sb.toString() : LocketStrings.t("locket.all_buttons_hidden");
    }

    String buildVipFolderPreviewNow() {
        return LocketExtraDialog.formatVipFolderPreview(LocketSettings.VIP_SAVE_BASE_DIR.get(),
                LocketSettings.VIP_PER_PERSON_SUBFOLDER.get());
    }

    String buildVipPreviewSummary() {
        return (LocketSettings.VIP_AUTO_SAVE.get() ? LocketStrings.t("locket.on") : LocketStrings.t("locket.off")) + " \u00B7 " + buildVipFolderPreviewNow();
    }

    String buildCustomCaptionsSubtitle() {
        int userCount = LocketCaptionPresets.parseCustomCards(LocketSettings.CUSTOM_CAPTIONS_SPEC.get()).size();
        int patchCount = LocketCaptionPresets.parseCustomCards(LocketCaptionPresets.getPatchCustomPresets()).size();
        if (userCount <= 0 && patchCount <= 0) {
            return LocketStrings.t("locket.0_d_cards_design_emoji_gradient_captions",
                    LocketCaptionPresets.MAX_CUSTOM_CARDS);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(userCount == 1
                ? LocketStrings.t("locket.d_d_studio_card", userCount, LocketCaptionPresets.MAX_CUSTOM_CARDS)
                : LocketStrings.t("locket.d_d_studio_cards", userCount, LocketCaptionPresets.MAX_CUSTOM_CARDS));
        if (patchCount > 0) {
            sb.append(LocketStrings.t("locket.d_patch", patchCount));
        }
        return sb.toString();
    }

    String buildCustomCaptionsChipLabel() {
        int count = LocketCaptionPresets.parseCustomCards(LocketSettings.CUSTOM_CAPTIONS_SPEC.get()).size();
        return count > 0 ? LocketStrings.t("locket.d_cards", count) : LocketStrings.t("locket.open");
    }

    String buildLocationSpoofChip() {
        return LocketSettings.hasSpoofCoordinates()
                ? String.format(Locale.US, "%.4f, %.4f",
                        LocketSettings.getSpoofLatitude(), LocketSettings.getSpoofLongitude())
                : LocketStrings.t("locket.real_location");
    }

    String buildLocationSpoofSubtitle() {
        return LocketStrings.t("locket.s_s",
                LocketSettings.LOCATION_SPOOF_ENABLED.get()
                        ? LocketStrings.t("locket.on")
                        : LocketStrings.t("locket.off"),
                buildLocationSpoofChip());
    }

    String buildStreakSpoofSubtitle() {
        return LocketStrings.t("locket.s_s",
                LocketSettings.STREAK_SPOOF_ENABLED.get()
                        ? LocketStrings.t("locket.on")
                        : LocketStrings.t("locket.off"),
                LocketSettings.STREAK_SPOOF_DAYS.localizedDescription());
    }

    String buildTimeSpoofSubtitle() {
        return LocketStrings.t("locket.s_s",
                LocketSettings.TIME_SPOOF_ENABLED.get()
                        ? LocketStrings.t("locket.on")
                        : LocketStrings.t("locket.off"),
                LocketSettings.TIME_SPOOF_MILLIS.localizedDescription());
    }

    String buildCustomFontImportSubtitle(Context ctx) {
        return LocketFonts.hasCustomImportedFont(ctx)
                ? LocketStrings.t("locket.custom_font_file_imported_tap_to_replace")
                : LocketStrings.t("locket.select_a_ttf_or_otf_file_from_device_storage");
    }

    String currentFontLabel(Context ctx) {
        String family = LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get());
        if (LocketFonts.FAMILY_CUSTOM_FILE.equals(family)) {
            return LocketFonts.hasCustomImportedFont(ctx)
                    ? LocketExtraDialog.localizedFontDisplayName(LocketFonts.FAMILY_CUSTOM_FILE)
                    : LocketExtraDialog.localizedFontDisplayName(LocketFonts.FAMILY_DEFAULT);
        }
        return LocketExtraDialog.localizedFontDisplayName(family);
    }

    String buildRcExplorerSubtitle() {
        Map<String, String> snapshot = LocketSettings.getLastSnapshot();
        return snapshot == null
                ? LocketStrings.t("locket.no_snapshot_captured_yet")
                : LocketStrings.t("locket.d_feature_config_keys_captured", snapshot.size());
    }

    String buildConfigOverridesSubtitle() {
        int count = LocketSettings.getConfigOverrides().size();
        if (count <= 0) {
            return LocketStrings.t("locket.no_overrides_stock_values");
        }
        return count == 1
                ? LocketStrings.t("locket.1_override_active")
                : LocketStrings.t("locket.d_overrides_active", count);
    }

    String buildRecordVideoSummary() {
        return LocketStrings.t("locket.d_kbps_d_s_max",
                LocketSettings.VIDEO_BITRATE.get(), LocketSettings.MAX_VIDEO_LENGTH_SECONDS.get());
    }

    String formatVideoSizeChip() {
        int size = LocketSettings.VIDEO_SIZE.get();
        return size <= 0 ? LocketStrings.t("locket.auto_6_mib") : (size + "\u00D7" + size);
    }

    String formatPhotoUploadSizeChip() {
        return LocketSettings.PHOTO_UPLOAD_SIZE.get() + " px";
    }

    String formatPhotoUploadQualityChip() {
        return LocketSettings.PHOTO_UPLOAD_QUALITY.get() + "%";
    }

    String formatZoomStopsChip() {
        String raw = LocketSettings.getZoomTapStopsText();
        if (raw.isEmpty()) {
            return "0.5\u00D7 \u00B7 1\u00D7 \u00B7 2\u00D7 \u00B7 3\u00D7";
        }
        try {
            return LocketOptionPickerDialog.formatZoomStopsDisplay(raw);
        } catch (IllegalArgumentException ignored) {
            return raw;
        }
    }

    String formatZoomStopsEditableCurrent() {
        String raw = LocketSettings.getZoomTapStopsText();
        if (raw.isEmpty()) {
            return "0.5, 1, 2, 3";
        }
        try {
            return LocketOptionPickerDialog.formatZoomStopsEditable(raw);
        } catch (IllegalArgumentException ignored) {
            return raw;
        }
    }

    String formatQuickReactionsSummary() {
        List<String> list = LocketSettings.getCustomQuickReactionsList();
        return list.isEmpty() ? LocketStrings.t("locket.not_set") : String.join(" ", list);
    }

    String formatWidgetNightHours() {
        return LocketSettings.WIDGET_NIGHT_START_HOUR.get() + ":00 \u2013 " + LocketSettings.WIDGET_NIGHT_END_HOUR.get()
                + ":00";
    }

    private static String goldColorLabel(String hex) {
        if (hex != null) {
            String upper = hex.toUpperCase(Locale.US);
            for (String[] opt : LocketSettings.GOLD_COLOR_OPTIONS) {
                if (opt[0].equals(upper)) {
                    return opt[1];
                }
            }
        }
        return "Locket yellow";
    }

    static String localizedGoldColorLabel(String hex) {
        if (hex != null) {
            String upper = hex.toUpperCase(Locale.US);
            for (int i = 0; i < LocketSettings.GOLD_COLOR_OPTIONS.length; i++) {
                if (LocketSettings.GOLD_COLOR_OPTIONS[i][0].equals(upper)) {
                    return LocketStrings.t(LocketSettings.GOLD_COLOR_NAME_IDS[i]);
                }
            }
        }
        return LocketStrings.t("locket.locket_yellow");
    }

    void invalidateFilmTint(Activity host) {
        Window activityWindow = host.getWindow();
        View decor = activityWindow != null ? activityWindow.getDecorView() : null;
        View tint = decor != null ? decor.findViewWithTag(LocketFilmStyle.TINT_TAG) : null;
        if (tint != null) {
            LocketFilmStyle.refreshPreviewTint(tint);
        }
    }

    void notifyWidgetChanged(Activity host) {
        LocketPreferences.flush(host);
        LocketCustomWidget.requestWidgetRefresh(host);
    }

    void restartLocket() {
        Activity host = self.getHostActivity();
        if (host == null) {
            return;
        }
        if (!LocketPreferences.flush(host)) {
            Toast.makeText(host, LocketStrings.t("locket.couldn_t_save_settings_try_again"), Toast.LENGTH_SHORT).show();
            return;
        }
        Intent launch = host.getPackageManager().getLaunchIntentForPackage(host.getPackageName());
        if (launch == null) {
            Toast.makeText(host, LocketStrings.t("locket.couldn_t_restart_locket"), Toast.LENGTH_SHORT).show();
            return;
        }
        LocketExtraDialog.pendingRestart = false;
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        self.dismiss();
        LocketLogger.flushQuietly(500L);
        host.startActivity(launch);
        host.finishAffinity();
        Process.killProcess(Process.myPid());
    }

    void openExternalUrl(Activity host, String url, String fallbackLabel) {
        try {
            host.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException | SecurityException ignored) {
            copyTextWithToast(host, fallbackLabel, url,
                    LocketStrings.t("locket.no_browser_found_copied_s", fallbackLabel));
        }
    }

    void copyTextWithToast(Activity host, String clipLabel, String text, String toastMessage) {
        try {
            ClipboardManager clipboard = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText(clipLabel, text));
                if (toastMessage != null && !toastMessage.isEmpty() && LocketUiKit.shouldShowClipboardToast()) {
                    Toast.makeText(host, toastMessage, Toast.LENGTH_SHORT).show();
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    String appVersion(Activity host) {
        try {
            String version = host.getPackageManager().getPackageInfo(host.getPackageName(), 0).versionName;
            return version == null || version.isEmpty() ? LocketStrings.t("locket.unknown") : version;
        } catch (PackageManager.NameNotFoundException ignored) {
            return LocketStrings.t("locket.unknown");
        }
    }

    String bundleVersion() {
        return BuildConfig.BUNDLE_VERSION.isEmpty() ? LocketStrings.t("locket.unknown") : BuildConfig.BUNDLE_VERSION;
    }
}
