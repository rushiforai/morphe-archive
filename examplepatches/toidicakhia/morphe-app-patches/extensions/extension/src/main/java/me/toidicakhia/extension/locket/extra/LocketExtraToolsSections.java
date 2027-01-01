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
import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.camera.LocketAlwaysOnFlash;
import me.toidicakhia.extension.locket.camera.LocketDraftDialog;
import me.toidicakhia.extension.locket.camera.LocketDraftOverlay;
import me.toidicakhia.extension.locket.camera.LocketGridOverlay;
import me.toidicakhia.extension.locket.camera.LocketMicrophone;
import me.toidicakhia.extension.locket.camera.LocketTimer;
import me.toidicakhia.extension.locket.camera.LocketViewfinderDrawer;
import me.toidicakhia.extension.locket.camera.LocketZoomPicker;
import me.toidicakhia.extension.locket.captions.LocketCaptionPresets;
import me.toidicakhia.extension.locket.captions.LocketCustomCaptionsDialog;
import me.toidicakhia.extension.locket.debug.LocketCacheCleaner;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.history.LocketBookmarksDialog;
import me.toidicakhia.extension.locket.history.LocketHistoryFilterDialog;
import me.toidicakhia.extension.locket.history.LocketQuickActionPill;
import me.toidicakhia.extension.locket.history.LocketVipDialog;
import me.toidicakhia.extension.locket.privacy.LocketAccountPrivacy;
import me.toidicakhia.extension.locket.privacy.LocketGhostMode;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.spoof.LocketSpoofDialogs;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.OptionGroupViews;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.ToggleMode;
import me.toidicakhia.extension.locket.ui.LocketTheme;

/** Builds the Master and Tools sections of the Locket Extra sheet. */
final class LocketExtraToolsSections {
    private final LocketExtraDialog self;

    LocketExtraToolsSections(LocketExtraDialog self) {
        this.self = self;
    }

    // ------------------------------------------------------------------
    // Section 1: Master & Quick-Action Pill
    // ------------------------------------------------------------------

    void buildMasterAndPillSection(Activity host, LinearLayout content) {
        LinearLayout card = self.ui.buildCard();

        View pauseRow = self.ui.addToggleRow(
                card,
                "ic_pause",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                LocketStrings.t("locket.pause_locket_extra"),
                LocketSettings.PAUSED.localizedDescription(),
                ToggleMode.RESTART,
                LocketSettings.PAUSED.get(),
                checked -> {
                    LocketSettings.PAUSED.set(host, checked);
                    self.subtitles.applyPausedVisualState(checked);
                    LocketQuickActionPill.refresh();
                    LocketViewfinderDrawer.refresh();
                    LocketGridOverlay.apply(host);
                    LocketTimer.refresh(host);
                    LocketAlwaysOnFlash.refresh();
                    LocketZoomPicker.refresh();
                    LocketMicrophone.refresh();
                    LocketAccountPrivacy.invalidate(host);
                    LocketGhostMode.install(host);
                    LocketCaptionPresets.pushLiveCustomCaptions();
                },
                self.subtitles::showRestartBanner);
        self.search.registerSearchEntry(pauseRow, null, "master pause locket extra skip runtime hooks disable all", "",
                LocketExtraDialog.FilterCategory.MASTER, () -> LocketExtraFormat.isBoolModified(LocketSettings.PAUSED));

        if (LocketSettings.isViewfinderDrawerPatchApplied()) {
            View vfRow = self.ui.addToggleRow(
                    card,
                    "ic_photo_camera",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.viewfinder_icons"),
                    LocketSettings.VIEWFINDER_ICONS_VISIBLE.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.VIEWFINDER_ICONS_VISIBLE.get(),
                    checked -> {
                        LocketSettings.VIEWFINDER_ICONS_VISIBLE.set(host, checked);
                        self.subtitles.updateViewfinderIconsGroupState();
                        LocketViewfinderDrawer.refresh();
                    },
                    null);
            self.pauseAffectedRows.add(vfRow);

            final OptionGroupViews vfGroup = self.ui.addCollapsibleOptionGroup(card, self.fmt.buildViewfinderIconsSummary());
            self.viewfinderIconsGroup = vfGroup;
            vfGroup.setLazyContentBuilder(() -> {
                self.ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        LocketStrings.t("locket.grid"),
                        LocketSettings.DRAWER_SHOW_GRID.localizedDescription(),
                        LocketSettings.DRAWER_SHOW_GRID.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_GRID.set(host, checked);
                            vfGroup.refreshSummary(self.fmt.buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null);
                self.ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        LocketStrings.t("locket.timer"),
                        LocketSettings.DRAWER_SHOW_TIMER.localizedDescription(),
                        LocketSettings.DRAWER_SHOW_TIMER.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_TIMER.set(host, checked);
                            vfGroup.refreshSummary(self.fmt.buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null);
                self.ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        LocketStrings.t("locket.mic"),
                        LocketSettings.DRAWER_SHOW_MIC.localizedDescription(),
                        LocketSettings.DRAWER_SHOW_MIC.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_MIC.set(host, checked);
                            vfGroup.refreshSummary(self.fmt.buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null);
                self.ui.addOptionToggleRow(
                        vfGroup.trayContainer,
                        LocketStrings.t("locket.drafts"),
                        LocketSettings.DRAWER_SHOW_DRAFTS.localizedDescription(),
                        LocketSettings.DRAWER_SHOW_DRAFTS.get(),
                        checked -> {
                            LocketSettings.DRAWER_SHOW_DRAFTS.set(host, checked);
                            vfGroup.refreshSummary(self.fmt.buildViewfinderIconsSummary());
                            LocketViewfinderDrawer.refresh();
                        },
                        null);
                if (LocketSettings.DRAWER_SHOW_DUAL.isApplied()) {
                    self.ui.addOptionToggleRow(
                            vfGroup.trayContainer,
                            LocketStrings.t("locket.dual_camera"),
                            LocketSettings.DRAWER_SHOW_DUAL.localizedDescription(),
                            LocketSettings.DRAWER_SHOW_DUAL.get(),
                            checked -> {
                                LocketSettings.DRAWER_SHOW_DUAL.set(host, checked);
                                vfGroup.refreshSummary(self.fmt.buildViewfinderIconsSummary());
                                LocketViewfinderDrawer.refresh();
                            },
                            null);
                }
            });
            self.subtitles.updateViewfinderIconsGroupState();

            self.search.registerSearchEntry(
                    vfRow,
                    vfGroup,
                    "master viewfinder icons drawer overlay buttons camera tools live",
                    "grid timer mic microphone drafts dual camera",
                    LocketExtraDialog.FilterCategory.MASTER,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.VIEWFINDER_ICONS_VISIBLE)
                            || LocketExtraFormat.isBoolModified(LocketSettings.DRAWER_SHOW_GRID)
                            || LocketExtraFormat.isBoolModified(LocketSettings.DRAWER_SHOW_TIMER)
                            || LocketExtraFormat.isBoolModified(LocketSettings.DRAWER_SHOW_MIC)
                            || LocketExtraFormat.isBoolModified(LocketSettings.DRAWER_SHOW_DRAFTS)
                            || LocketExtraFormat.isBoolModified(LocketSettings.DRAWER_SHOW_DUAL));
        }

        if (LocketSettings.QUICK_ACTION_PILL.isApplied()
                || LocketSettings.HISTORY_SEARCH_BOOKMARKS.isApplied()
                || LocketSettings.VIP_AUTO_SAVE.isApplied()) {
            View pillRow = self.ui.addToggleRow(
                    card,
                    "ic_sparkle",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.quick_action_pill"),
                    LocketSettings.QUICK_ACTION_PILL.localizedDescription(),
                    ToggleMode.LIVE,
                    LocketSettings.QUICK_ACTION_PILL.get(),
                    checked -> {
                        LocketSettings.QUICK_ACTION_PILL.set(host, checked);
                        self.subtitles.updateQuickActionPillGroupState();
                        LocketQuickActionPill.refresh();
                    },
                    null);
            self.pauseAffectedRows.add(pillRow);

            final OptionGroupViews pillGroup = self.ui.addCollapsibleOptionGroup(card, self.fmt.buildQuickActionPillSummary());
            self.quickActionPillGroup = pillGroup;
            pillGroup.setLazyContentBuilder(() -> {
                addPillButtonRow(host, pillGroup, LocketSettings.PILL_SHOW_BOOKMARK, "locket.bookmark_button");
                addPillButtonRow(host, pillGroup, LocketSettings.PILL_SHOW_SEARCH, "locket.search_button");
                addPillButtonRow(host, pillGroup, LocketSettings.PILL_SHOW_VIP, "locket.add_to_vip_button");
                addPillButtonRow(host, pillGroup, LocketSettings.PILL_SHOW_GHOST_VIEW, "locket.mark_as_viewed_button");
                addPillButtonRow(host, pillGroup, LocketSettings.PILL_SHOW_EXPORT, "locket.export_animation_button");
                addPillButtonRow(host, pillGroup, LocketSettings.PILL_SHOW_METADATA, "locket.metadata_button");
                addPillButtonRow(host, pillGroup, LocketSettings.PILL_SHOW_SHUFFLE, "locket.shuffle_button");
            });
            self.subtitles.updateQuickActionPillGroupState();

            self.search.registerSearchEntry(
                    pillRow,
                    pillGroup,
                    "quick action pill floating viewfinder history bar buttons",
                    "bookmark button search button add to vip button ribbon star mark as viewed ghost eye "
                            + "export animation gif webp exif metadata info shuffle random",
                    LocketExtraDialog.FilterCategory.MASTER,
                    () -> LocketExtraFormat.isBoolModified(LocketSettings.QUICK_ACTION_PILL)
                            || LocketExtraFormat.isBoolModified(LocketSettings.PILL_SHOW_BOOKMARK)
                            || LocketExtraFormat.isBoolModified(LocketSettings.PILL_SHOW_SEARCH)
                            || LocketExtraFormat.isBoolModified(LocketSettings.PILL_SHOW_VIP)
                            || LocketExtraFormat.isBoolModified(LocketSettings.PILL_SHOW_GHOST_VIEW)
                            || LocketExtraFormat.isBoolModified(LocketSettings.PILL_SHOW_EXPORT)
                            || LocketExtraFormat.isBoolModified(LocketSettings.PILL_SHOW_METADATA)
                            || LocketExtraFormat.isBoolModified(LocketSettings.PILL_SHOW_SHUFFLE));
        }

        self.pickers.addDisplayLanguageRow(host, card);

        self.search.registerSection(content, LocketStrings.t("locket.master_2"), card);
    }

    private void addPillButtonRow(Activity host, OptionGroupViews group, FeatureBoolSetting setting, String titleId) {
        if (!setting.isApplied()) {
            return;
        }
        self.ui.addOptionToggleRow(
                group.trayContainer,
                LocketStrings.t(titleId),
                setting.localizedDescription(),
                setting.get(),
                checked -> {
                    setting.set(host, checked);
                    group.refreshSummary(self.fmt.buildQuickActionPillSummary());
                    LocketQuickActionPill.refresh();
                },
                null);
    }

    // ------------------------------------------------------------------
    // Section 2: Tools (grouped into 3 sub-groups)
    // ------------------------------------------------------------------

    void buildToolsSection(Activity host, LinearLayout content) {
        LinearLayout toolsCard = self.ui.buildCard();

        // 2a. Captions & Spoofers
        boolean hasCustomCaptions = LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied();
        boolean hasLocationSpoof = LocketSettings.LOCATION_SPOOF_ENABLED.isApplied();
        boolean hasStreakSpoof = LocketSettings.STREAK_SPOOF_ENABLED.isApplied();
        boolean hasTimeSpoof = LocketSettings.TIME_SPOOF_ENABLED.isApplied();
        boolean hasCustomFont = LocketSettings.CUSTOM_FONT.isApplied();
        if (hasCustomCaptions || hasLocationSpoof || hasStreakSpoof || hasTimeSpoof || hasCustomFont) {
            View subHeader = self.ui.addSubGroupHeader(toolsCard, LocketStrings.t("locket.captions_spoofers"));
            List<View> groupRows = new ArrayList<>();
            if (hasCustomCaptions) {
                self.customCaptionsToolSubtitle = self.ui.addActionRow(toolsCard, "ic_text", LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.custom_captions_studio"), self.fmt.buildCustomCaptionsSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> self.trackChildDialog(LocketCustomCaptionsDialog.show(host, self.subtitles::onCustomCaptionsChanged)));
                View row = LocketExtraFormat.rowFromSubtitle(self.customCaptionsToolSubtitle);
                groupRows.add(row);
                self.pauseAffectedRows.add(row);
                self.search.registerSearchEntry(row, null, "tools custom captions studio presets gradient emoji cards picker", "",
                        LocketExtraDialog.FilterCategory.TOOLS, () -> !LocketSettings.CUSTOM_CAPTIONS_SPEC.get().isEmpty());
            }
            if (hasLocationSpoof) {
                self.locationSpoofToolSubtitle = self.ui.addActionRow(
                        toolsCard,
                        "ic_location",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.location_spoofer"),
                        self.fmt.buildLocationSpoofSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> self.trackChildDialog(LocketSpoofDialogs.showLocationSpoofer(host, () -> {
                            self.subtitles.syncSpoofSubtitles();
                            self.subtitles.showRestartBanner();
                        })));
                View row = LocketExtraFormat.rowFromSubtitle(self.locationSpoofToolSubtitle);
                groupRows.add(row);
                self.pauseAffectedRows.add(row);
                self.search.registerSearchEntry(row, null,
                        "tools location spoofer coordinates weather city tokyo paris seoul fake gps", "",
                        LocketExtraDialog.FilterCategory.TOOLS,
                        () -> LocketSettings.LOCATION_SPOOF_ENABLED.get() || LocketSettings.hasSpoofCoordinates());
            }
            if (hasStreakSpoof) {
                self.streakSpoofToolSubtitle = self.ui.addActionRow(toolsCard, "ic_flame", LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.streak_spoofer"), self.fmt.buildStreakSpoofSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> self.trackChildDialog(LocketSpoofDialogs.showStreakSpoofer(host, self.subtitles::syncSpoofSubtitles)));
                View row = LocketExtraFormat.rowFromSubtitle(self.streakSpoofToolSubtitle);
                groupRows.add(row);
                self.pauseAffectedRows.add(row);
                self.search.registerSearchEntry(
                        row,
                        null,
                        "tools streak spoofer days count fire flame",
                        "",
                        LocketExtraDialog.FilterCategory.TOOLS,
                        () -> LocketSettings.STREAK_SPOOF_ENABLED.get() || LocketSettings.STREAK_SPOOF_DAYS.get() > 0);
            }
            if (hasTimeSpoof) {
                self.timeSpoofToolSubtitle = self.ui.addActionRow(
                        toolsCard,
                        "ic_clock",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.time_spoofer"),
                        self.fmt.buildTimeSpoofSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> self.trackChildDialog(LocketSpoofDialogs.showTimeSpoofer(host, () -> {
                            self.subtitles.syncSpoofSubtitles();
                            self.subtitles.showRestartBanner();
                        })));
                View row = LocketExtraFormat.rowFromSubtitle(self.timeSpoofToolSubtitle);
                groupRows.add(row);
                self.pauseAffectedRows.add(row);
                self.search.registerSearchEntry(
                        row,
                        null,
                        "tools time spoofer freeze clock date timestamp overlay",
                        "",
                        LocketExtraDialog.FilterCategory.TOOLS,
                        () -> LocketSettings.TIME_SPOOF_ENABLED.get() || LocketSettings.TIME_SPOOF_MILLIS.get() > 0L);
            }
            if (hasCustomFont) {
                self.customFontToolSubtitle = self.ui.addActionRow(toolsCard, "ic_font", LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.import_custom_font_ttf_otf"),
                        self.fmt.buildCustomFontImportSubtitle(host),
                        LocketTheme.COLOR_WHITE, () -> self.subtitles.launchFontFilePickerGuarded(host));
                View row = LocketExtraFormat.rowFromSubtitle(self.customFontToolSubtitle);
                groupRows.add(row);
                self.pauseAffectedRows.add(row);
                self.search.registerSearchEntry(
                        row,
                        null,
                        "tools appearance import custom font ttf otf typeface proxima soft file",
                        "",
                        LocketExtraDialog.FilterCategory.TOOLS,
                        () -> !LocketFonts.FAMILY_DEFAULT.equals(
                                LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.get())));
            }
            self.subGroups.add(new LocketExtraDialog.SubGroup(subHeader, groupRows));
        }

        // 2b. History, Bookmarks & VIP
        boolean hasHistorySearch = LocketSettings.HISTORY_SEARCH_BOOKMARKS.isApplied();
        boolean hasVip = LocketSettings.VIP_AUTO_SAVE.isApplied();
        boolean hasDrafts = LocketSettings.MOMENT_DRAFTS.isApplied();
        if (hasHistorySearch || hasVip || hasDrafts) {
            View subHeader = self.ui.addSubGroupHeader(toolsCard, LocketStrings.t("locket.history_bookmarks_vip"));
            List<View> groupRows = new ArrayList<>();
            if (hasHistorySearch) {
                self.bookmarksToolSubtitle = self.ui.addActionRow(
                        toolsCard,
                        "ic_bookmark",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.bookmarks_vault"),
                        LocketStrings.t("locket.browse_offline_cached_bookmarked_moments"),
                        LocketTheme.COLOR_WHITE,
                        () -> self.trackChildDialog(LocketBookmarksDialog.show(host, () -> {
                            self.subtitles.refreshDynamicSubtitlesAsync();
                            LocketQuickActionPill.refresh();
                        })));
                View bmRow = LocketExtraFormat.rowFromSubtitle(self.bookmarksToolSubtitle);
                groupRows.add(bmRow);
                self.pauseAffectedRows.add(bmRow);
                self.search.registerSearchEntry(bmRow, null, "tools bookmarks vault favorites saved moments offline backup gallery",
                        "", LocketExtraDialog.FilterCategory.TOOLS, null);

                self.historyFilterToolSubtitle = self.ui.addActionRow(
                        toolsCard,
                        "ic_search",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.history_search_filters"),
                        LocketHistoryFilterDialog.getActiveFilterSummaryLocalized(),
                        LocketTheme.COLOR_WHITE,
                        () -> self.trackChildDialog(LocketHistoryFilterDialog.show(host, () -> {
                            self.subtitles.syncHistoryFilterUi();
                            LocketQuickActionPill.refresh();
                        })));
                View hfRow = LocketExtraFormat.rowFromSubtitle(self.historyFilterToolSubtitle);
                groupRows.add(hfRow);
                self.pauseAffectedRows.add(hfRow);
                self.search.registerSearchEntry(hfRow, null,
                        "tools history search filter caption overlay photo video date range bookmarked", "",
                        LocketExtraDialog.FilterCategory.TOOLS, LocketHistoryFilterDialog::isFilterActive);
            }
            if (hasVip) {
                self.vipToolSubtitle = self.ui.addActionRow(
                        toolsCard,
                        "ic_star",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.vip_auto_save_manager"),
                        self.fmt.buildVipPreviewSummary(),
                        LocketTheme.COLOR_WHITE,
                        () -> self.trackChildDialog(LocketVipDialog.show(host, () -> {
                            self.subtitles.syncVipFolderUi();
                            LocketQuickActionPill.refresh();
                        })));
                View vipRow = LocketExtraFormat.rowFromSubtitle(self.vipToolSubtitle);
                groupRows.add(vipRow);
                self.pauseAffectedRows.add(vipRow);
                self.search.registerSearchEntry(
                        vipRow,
                        null,
                        "tools vip auto-save friends star archive incoming moments folder subfolder",
                        "pictures image dcim locket per person subfolder",
                        LocketExtraDialog.FilterCategory.TOOLS,
                        () -> LocketSettings.VIP_AUTO_SAVE.get()
                                || !"Pictures/Locket".equals(LocketSettings.VIP_SAVE_BASE_DIR.get()));
            }
            if (hasDrafts) {
                self.savedDraftsToolSubtitle = self.ui.addActionRow(
                        toolsCard,
                        "ic_draft",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        LocketStrings.t("locket.saved_drafts"),
                        LocketStrings.t("locket.manage_saved_local_photo_video_drafts"),
                        LocketTheme.COLOR_WHITE,
                        () -> self.trackChildDialog(LocketDraftDialog.show(host, () -> {
                            self.subtitles.refreshDynamicSubtitlesAsync();
                            LocketDraftOverlay.refresh(host);
                        })));
                View draftsRow = LocketExtraFormat.rowFromSubtitle(self.savedDraftsToolSubtitle);
                groupRows.add(draftsRow);
                self.pauseAffectedRows.add(draftsRow);
                self.search.registerSearchEntry(draftsRow, null, "tools saved drafts moment drafts photo video caption local", "",
                        LocketExtraDialog.FilterCategory.TOOLS, null);
            }
            self.subGroups.add(new LocketExtraDialog.SubGroup(subHeader, groupRows));
        }

        // 2c. Friends & Diagnostics
        View diagHeader = self.ui.addSubGroupHeader(toolsCard, LocketStrings.t("locket.friends_diagnostics"));
        List<View> diagRows = new ArrayList<>();

        TextView celebSub = self.ui.addActionRow(toolsCard, "ic_people", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT,
                LocketStrings.t("locket.celeb_finder"), LocketStrings.t("locket.find_a_public_celebrity_by_username_and_open_their_invite"),
                LocketTheme.COLOR_WHITE, () -> self.trackChildDialog(LocketToolsDialogs.showCelebFinder(host)));
        View celebRow = LocketExtraFormat.rowFromSubtitle(celebSub);
        diagRows.add(celebRow);
        self.search.registerSearchEntry(celebRow, null, "tools friends celeb finder celebrity username invite", "", LocketExtraDialog.FilterCategory.TOOLS, null);

        TextView friendInfoSub = self.ui.addActionRow(toolsCard, "ic_person", LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.friend_info"),
                LocketStrings.t("locket.look_up_a_user_by_username_or_uid_name_gold_status_and_more"),
                LocketTheme.COLOR_WHITE, () -> self.trackChildDialog(LocketToolsDialogs.showFriendInfo(host)));
        View friendInfoRow = LocketExtraFormat.rowFromSubtitle(friendInfoSub);
        diagRows.add(friendInfoRow);
        self.search.registerSearchEntry(friendInfoRow, null, "tools friends friend info lookup username uid gold status", "", LocketExtraDialog.FilterCategory.TOOLS, null);

        if (LocketSettings.REMOTE_CONFIG_EXPLORER.isApplied()) {
            self.rcExplorerSubtitle = self.ui.addActionRow(toolsCard, "ic_settings", LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT, LocketStrings.t("locket.remote_config_explorer"), self.fmt.buildRcExplorerSubtitle(),
                    LocketTheme.COLOR_WHITE, () -> self.trackChildDialog(LocketConfigEditorDialog.showRemoteConfig(host)));
            View rcRow = LocketExtraFormat.rowFromSubtitle(self.rcExplorerSubtitle);
            diagRows.add(rcRow);
            self.search.registerSearchEntry(rcRow, null, "tools debug remote config explorer snapshot keys firebase", "", LocketExtraDialog.FilterCategory.TOOLS, null);
        }

        if (LocketSettings.CONFIG_OVERRIDES_ENABLED.isApplied()) {
            self.configOverridesSubtitle = self.ui.addActionRow(
                    toolsCard,
                    "ic_settings",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketStrings.t("locket.edit_hidden_config"),
                    self.fmt.buildConfigOverridesSubtitle(),
                    LocketTheme.COLOR_WHITE,
                    () -> self.trackChildDialog(LocketConfigEditorDialog.showEditor(host, () -> {
                        if (self.configOverridesSubtitle != null) {
                            self.configOverridesSubtitle.setText(self.fmt.buildConfigOverridesSubtitle());
                        }
                        self.subtitles.showRestartBanner();
                    })));
            View cfgRow = LocketExtraFormat.rowFromSubtitle(self.configOverridesSubtitle);
            diagRows.add(cfgRow);
            self.search.registerSearchEntry(cfgRow, null, "tools debug edit hidden config overrides feature flags", "",
                    LocketExtraDialog.FilterCategory.TOOLS, () -> !LocketSettings.getConfigOverrides().isEmpty());
        }

        if (LocketSettings.isCacheCleanerPatchApplied()) {
            TextView cacheSub = self.ui.addActionRow(
                    toolsCard,
                    "ic_delete",
                    LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08,
                    LocketStrings.t("locket.clean_thumbnail_cache"),
                    LocketStrings.t("locket.clear_cached_thumbnails_and_temporary_media_files"),
                    LocketTheme.COLOR_WHITE,
                    () -> {
                        final Context appCtx =
                                host.getApplicationContext() != null ? host.getApplicationContext() : host;
                        LocketExtraDialog.DIALOG_IO_EXECUTOR.execute(() -> {
                            long freed = LocketCacheCleaner.cleanAll(appCtx);
                            Activity live = self.getHostActivity();
                            if (live != null) {
                                live.runOnUiThread(() -> {
                                    if (!self.isHostAlive()) {
                                        return;
                                    }
                                    Toast.makeText(
                                                    live,
                                                    LocketStrings.t("locket.cleaned_s", LocketCacheCleaner.formatBytes(freed)),
                                                    Toast.LENGTH_SHORT)
                                            .show();
                                });
                            }
                        });
                    });
            View cacheRow = LocketExtraFormat.rowFromSubtitle(cacheSub);
            diagRows.add(cacheRow);
            self.search.registerSearchEntry(cacheRow, null, "tools debug cache cleaner thumbnails clear storage", "", LocketExtraDialog.FilterCategory.TOOLS, null);
        }

        self.logLevelSubtitle = self.ui.addActionRow(toolsCard, "ic_settings", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.log_level"), LocketExtraPickers.localizedLogLevelDescription(LocketSettings.getLogLevel()),
                LocketTheme.COLOR_WHITE, () -> self.pickers.showLogLevelPicker(host));
        View logLevelRow = LocketExtraFormat.rowFromSubtitle(self.logLevelSubtitle);
        diagRows.add(logLevelRow);
        self.search.registerSearchEntry(logLevelRow, null, "tools debug log level minimal normal detailed verbose logging", "",
                LocketExtraDialog.FilterCategory.TOOLS, () -> !LocketLogger.LEVEL_NORMAL.equals(LocketSettings.getLogLevel()));

        TextView viewLogsSub = self.ui.addActionRow(toolsCard, "ic_bug", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.view_logs"), LocketStrings.t("locket.saved_extension_messages_plus_recent_native_logcat"),
                LocketTheme.COLOR_WHITE, () -> self.trackChildDialog(LocketToolsDialogs.showLogs(host)));
        View viewLogsRow = LocketExtraFormat.rowFromSubtitle(viewLogsSub);
        diagRows.add(viewLogsRow);
        self.search.registerSearchEntry(viewLogsRow, null, "tools debug view logs logcat crash diagnostics", "", LocketExtraDialog.FilterCategory.TOOLS, null);

        TextView exportLogsSub = self.ui.addActionRow(toolsCard, "ic_nav_share", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.export_logs"),
                LocketStrings.t("locket.saves_a_report_with_native_logcat_and_opens_the_share_sheet"),
                LocketTheme.COLOR_WHITE, () -> LocketLogger.exportReport(host));
        View exportLogsRow = LocketExtraFormat.rowFromSubtitle(exportLogsSub);
        diagRows.add(exportLogsRow);
        self.search.registerSearchEntry(exportLogsRow, null, "tools debug export logs share report bug", "", LocketExtraDialog.FilterCategory.TOOLS, null);

        self.logAutoDeleteSubtitle = self.ui.addActionRow(toolsCard, "ic_clock", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.log_auto_delete"),
                LocketExtraDialog.localizedLogAutoDeleteDescription(LocketSettings.getLogAutoDeleteHours()),
                LocketTheme.COLOR_WHITE, () -> self.pickers.showLogAutoDeletePicker(host));
        View logAutoDeleteRow = LocketExtraFormat.rowFromSubtitle(self.logAutoDeleteSubtitle);
        diagRows.add(logAutoDeleteRow);
        self.search.registerSearchEntry(logAutoDeleteRow, null, "tools debug log auto-delete retention storage cleanup", "",
                LocketExtraDialog.FilterCategory.TOOLS,
                () -> LocketSettings.getLogAutoDeleteHours() != LocketSettings.DEFAULT_LOG_AUTO_DELETE_HOURS);

        self.cacheAutoDeleteSubtitle = self.ui.addActionRow(toolsCard, "ic_clock", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.cache_auto_delete"),
                LocketExtraDialog.localizedCacheAutoDeleteDescription(LocketSettings.getCacheAutoDeleteHours()),
                LocketTheme.COLOR_WHITE, () -> self.pickers.showCacheAutoDeletePicker(host));
        View cacheAutoDeleteRow = LocketExtraFormat.rowFromSubtitle(self.cacheAutoDeleteSubtitle);
        diagRows.add(cacheAutoDeleteRow);
        self.search.registerSearchEntry(cacheAutoDeleteRow, null, "tools debug cache auto-delete temp storage cleanup", "",
                LocketExtraDialog.FilterCategory.TOOLS,
                () -> LocketSettings.getCacheAutoDeleteHours() != LocketSettings.DEFAULT_CACHE_AUTO_DELETE_HOURS);

        if (LocketSettings.MOMENT_DRAFTS.isApplied()) {
            self.draftAutoDeleteSubtitle = self.ui.addActionRow(toolsCard, "ic_clock", LocketTheme.COLOR_WHITE_88,
                    LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.drafts_auto_delete"),
                    LocketExtraDialog.localizedDraftAutoDeleteDescription(LocketSettings.getDraftAutoDeleteHours()),
                    LocketTheme.COLOR_WHITE, () -> self.pickers.showDraftAutoDeletePicker(host));
            View draftAutoDeleteRow = LocketExtraFormat.rowFromSubtitle(self.draftAutoDeleteSubtitle);
            diagRows.add(draftAutoDeleteRow);
            self.search.registerSearchEntry(draftAutoDeleteRow, null, "tools debug drafts auto-delete retention storage cleanup",
                    "", LocketExtraDialog.FilterCategory.TOOLS,
                    () -> LocketSettings.getDraftAutoDeleteHours() != LocketSettings.DEFAULT_DRAFT_AUTO_DELETE_HOURS);
        }

        View includeAppCacheRow = self.ui.addToggleRow(
                toolsCard,
                "ic_delete",
                LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08,
                LocketStrings.t("locket.include_locket_app_cache"),
                LocketStrings.t("locket.also_age_prunes_locket_s_own_cache_folders_while_preserving"),
                ToggleMode.LIVE,
                LocketSettings.isAutoCleanAppCacheEnabled(),
                enabled -> {
                    LocketSettings.setAutoCleanAppCacheEnabled(host, enabled);
                    self.pickers.refreshStorageUsageSubtitle();
                },
                null);
        diagRows.add(includeAppCacheRow);
        self.search.registerSearchEntry(includeAppCacheRow, null, "tools debug include locket app cache cleanup storage", "",
                LocketExtraDialog.FilterCategory.TOOLS, LocketSettings::isAutoCleanAppCacheEnabled);

        self.cleanStorageSubtitle = self.ui.addActionRow(toolsCard, "ic_delete", LocketTheme.COLOR_WHITE_88,
                LocketTheme.COLOR_WHITE_08, LocketStrings.t("locket.clean_logs_cache_now"), LocketStrings.t("locket.calculating_storage_usage"),
                LocketTheme.COLOR_WHITE, () -> self.pickers.confirmCleanStorageNow(host));
        View cleanStorageRow = LocketExtraFormat.rowFromSubtitle(self.cleanStorageSubtitle);
        diagRows.add(cleanStorageRow);
        self.search.registerSearchEntry(cleanStorageRow, null, "tools debug clean logs cache now storage usage free space", "",
                LocketExtraDialog.FilterCategory.TOOLS, null);

        self.subGroups.add(new LocketExtraDialog.SubGroup(diagHeader, diagRows));
        self.search.registerSection(content, LocketStrings.t("locket.tools_2"), toolsCard);
    }
}
