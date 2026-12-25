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
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import java.lang.ref.WeakReference;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.camera.LocketDraftStore;
import me.toidicakhia.extension.locket.captions.LocketCaptionPresets;
import me.toidicakhia.extension.locket.history.LocketBookmarksStore;
import me.toidicakhia.extension.locket.history.LocketHistoryFilterDialog;
import me.toidicakhia.extension.locket.history.LocketVipStore;
import me.toidicakhia.extension.locket.ui.LocketSheetComponents.OptionGroupViews;
import me.toidicakhia.extension.locket.ui.LocketTheme;

/** Keeps the Locket Extra row subtitles in sync with live settings and storage state. */
final class LocketExtraSubtitles {
    private final LocketExtraDialog self;

    LocketExtraSubtitles(LocketExtraDialog self) {
        this.self = self;
    }

    // ------------------------------------------------------------------
    // Dynamic subtitle sync (off-thread I/O + UI-thread update)
    // ------------------------------------------------------------------

    void refreshDynamicSubtitlesAsync() {
        Activity host = self.getHostActivity();
        if (host == null) {
            return;
        }
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        final boolean needBookmarks = self.bookmarksToolSubtitle != null || self.bookmarksOptionChip != null;
        final boolean needVip = self.vipToolSubtitle != null;
        final boolean needDrafts = self.savedDraftsToolSubtitle != null || self.savedDraftsOptionChip != null;
        final boolean needFont = self.customFontToolSubtitle != null || self.customFontValueChip != null;
        if (!needBookmarks && !needVip && !needDrafts && !needFont) {
            return;
        }
        LocketExtraDialog.DIALOG_IO_EXECUTOR.execute(() -> {
            if (needBookmarks) {
                LocketBookmarksStore.init(appCtx);
            }
            if (needVip) {
                LocketVipStore.init(appCtx);
            }
            if (needDrafts) {
                LocketDraftStore.init(appCtx);
            }
            final int bmCount = needBookmarks ? LocketBookmarksStore.getCount(appCtx) : 0;
            final int vipCount = needVip ? LocketVipStore.getVipCount() : 0;
            final int vipSaved = needVip ? LocketVipStore.getSavedVipCount() : 0;
            final int draftCount = needDrafts ? LocketDraftStore.getDraftCount() : 0;
            final String fontImportSub = needFont ? self.fmt.buildCustomFontImportSubtitle(appCtx) : null;
            final String fontChipText = needFont ? self.fmt.currentFontLabel(appCtx) : null;

            Activity live = self.getHostActivity();
            if (live == null) {
                return;
            }
            live.runOnUiThread(() -> {
                if (!self.isShowing() || !self.isHostAlive()) {
                    return;
                }
                self.pickers.refreshStorageUsageSubtitle();
                if (needBookmarks) {
                    String bmSub = bmCount <= 0
                            ? LocketStrings.t("locket.no_bookmarked_moments_yet_tap_bookmark_in_history")
                            : (bmCount == 1
                                    ? LocketStrings.t("locket.d_saved_moment_cached_offline", bmCount)
                                    : LocketStrings.t("locket.d_saved_moments_cached_offline", bmCount));
                    if (self.bookmarksToolSubtitle != null) {
                        self.bookmarksToolSubtitle.setText(bmSub);
                    }
                    if (self.bookmarksOptionChip != null) {
                        self.bookmarksOptionChip.setText(bmCount > 0 ? LocketStrings.t("locket.d_saved", bmCount) : LocketStrings.t("locket.open"));
                    }
                }
                if (needVip && self.vipToolSubtitle != null) {
                    self.vipToolSubtitle.setText(LocketStrings.t(
                            "locket.s_d_s_d_archived_s",
                            LocketSettings.VIP_AUTO_SAVE.get()
                                    ? LocketStrings.t("locket.on")
                                    : LocketStrings.t("locket.off"),
                            vipCount,
                            vipCount == 1
                                    ? LocketStrings.t("locket.vip")
                                    : LocketStrings.t("locket.vips"),
                            vipSaved,
                            self.fmt.buildVipFolderPreviewNow()));
                }
                if (needDrafts) {
                    String draftSub = LocketExtraDialog.localizedSavedDraftsDescription(draftCount, LocketDraftStore.MAX_DRAFTS);
                    if (self.savedDraftsToolSubtitle != null) {
                        self.savedDraftsToolSubtitle.setText(draftSub);
                    }
                    if (self.savedDraftsOptionChip != null) {
                        self.savedDraftsOptionChip.setText(draftCount > 0 ? LocketStrings.t("locket.d_saved", draftCount) : LocketStrings.t("locket.open"));
                    }
                }
                if (needFont) {
                    if (self.customFontToolSubtitle != null && fontImportSub != null) {
                        self.customFontToolSubtitle.setText(fontImportSub);
                    }
                    if (self.customFontValueChip != null && fontChipText != null) {
                        self.customFontValueChip.setText(fontChipText);
                    }
                }
            });
        });
    }

    void syncLiveSubtitlesImmediate() {
        syncLiveSubtitlesImmediate(true);
    }

    void syncLiveSubtitlesImmediate(boolean refreshVipAsync) {
        syncHistoryFilterUi();
        syncSpoofSubtitles();
        syncVipFolderUi(refreshVipAsync);
        if (self.customCaptionsSwitch != null) {
            self.customCaptionsSwitch.setChecked(LocketSettings.CUSTOM_CAPTIONS_STUDIO.get(), false);
        }
        if (self.customCaptionsToolSubtitle != null) {
            self.customCaptionsToolSubtitle.setText(self.fmt.buildCustomCaptionsSubtitle());
        }
        if (self.customCaptionsOptionChip != null) {
            self.customCaptionsOptionChip.setText(self.fmt.buildCustomCaptionsChipLabel());
        }
        if (self.customCaptionsOptionGroup != null) {
            self.customCaptionsOptionGroup.refreshSummary(self.fmt.buildCustomCaptionsChipLabel());
        }
        if (self.customQuickReactionsSwitch != null) {
            self.customQuickReactionsSwitch.setChecked(LocketSettings.CUSTOM_QUICK_REACTIONS_ENABLED.get(), false);
        }
        if (self.rcExplorerSubtitle != null) {
            self.rcExplorerSubtitle.setText(self.fmt.buildRcExplorerSubtitle());
        }
        if (self.configOverridesSubtitle != null) {
            self.configOverridesSubtitle.setText(self.fmt.buildConfigOverridesSubtitle());
        }
        if (self.restartBanner != null && LocketExtraDialog.pendingRestart) {
            self.restartBanner.setVisibility(View.VISIBLE);
        }
    }

    void syncHistoryFilterUi() {
        String summary = LocketHistoryFilterDialog.getActiveFilterSummaryLocalized();
        if (self.historyFilterToolSubtitle != null) {
            self.historyFilterToolSubtitle.setText(summary);
        }
        if (self.historyFilterOptionChip != null) {
            self.historyFilterOptionChip.setText(summary);
        }
    }

    void syncVipFolderUi() {
        syncVipFolderUi(true);
    }

    void syncVipFolderUi(boolean refreshVipAsync) {
        String preview = self.fmt.buildVipFolderPreviewNow();
        if (self.vipAutoSaveSwitch != null) {
            self.vipAutoSaveSwitch.setChecked(LocketSettings.VIP_AUTO_SAVE.get(), false);
        }
        if (self.vipPerPersonSwitch != null) {
            self.vipPerPersonSwitch.setChecked(LocketSettings.VIP_PER_PERSON_SUBFOLDER.get(), false);
        }
        if (self.vipPerPersonSubtitle != null) {
            self.vipPerPersonSubtitle.setText(LocketStrings.t("locket.save_into_s", preview));
        }
        if (self.vipFolderOptionChip != null) {
            self.vipFolderOptionChip.setText(LocketStrings.t(LocketSettings.VIP_SAVE_BASE_DIR.localizedDescription()));
        }
        if (self.vipOptionGroup != null) {
            self.vipOptionGroup.refreshSummary(LocketStrings.t("locket.folder_s", preview));
        }
        if (refreshVipAsync && self.vipToolSubtitle != null) {
            refreshDynamicSubtitlesAsync();
        }
    }

    void syncSpoofSubtitles() {
        if (self.locationSpoofToolSubtitle != null) {
            self.locationSpoofToolSubtitle.setText(self.fmt.buildLocationSpoofSubtitle());
        }
        if (self.locationSpoofOptionChip != null) {
            self.locationSpoofOptionChip.setText(self.fmt.buildLocationSpoofChip());
        }
        if (self.locationSpoofSwitch != null) {
            self.locationSpoofSwitch.setChecked(LocketSettings.LOCATION_SPOOF_ENABLED.get(), false);
        }
        if (self.streakSpoofToolSubtitle != null) {
            self.streakSpoofToolSubtitle.setText(self.fmt.buildStreakSpoofSubtitle());
        }
        if (self.streakSpoofOptionChip != null) {
            self.streakSpoofOptionChip.setText(LocketStrings.t(LocketSettings.STREAK_SPOOF_DAYS.localizedDescription()));
        }
        if (self.streakSpoofSwitch != null) {
            self.streakSpoofSwitch.setChecked(LocketSettings.STREAK_SPOOF_ENABLED.get(), false);
        }
        if (self.timeSpoofToolSubtitle != null) {
            self.timeSpoofToolSubtitle.setText(self.fmt.buildTimeSpoofSubtitle());
        }
        if (self.timeSpoofOptionChip != null) {
            self.timeSpoofOptionChip.setText(LocketStrings.t(LocketSettings.TIME_SPOOF_MILLIS.localizedDescription()));
        }
        if (self.timeSpoofSwitch != null) {
            self.timeSpoofSwitch.setChecked(LocketSettings.TIME_SPOOF_ENABLED.get(), false);
        }
        for (Runnable r : self.liveRefreshCallbacks) {
            r.run();
        }
    }

    void launchFontFilePickerGuarded(Activity host) {
        final WeakReference<LocketExtraDialog> dialogRef = new WeakReference<>(self);
        LocketFonts.launchFontFilePicker(host, () -> {
            LocketExtraDialog dialog = dialogRef.get();
            if (dialog == null || !dialog.isShowing() || !dialog.isHostAlive()) {
                return;
            }
            Activity live = dialog.getHostActivity();
            if (live == null) {
                return;
            }
            dialog.subtitles.syncFontUi(live);
            dialog.subtitles.showRestartBanner();
        });
    }

    void syncFontUi(Context ctx) {
        if (self.customFontToolSubtitle != null) {
            self.customFontToolSubtitle.setText(self.fmt.buildCustomFontImportSubtitle(ctx));
        }
        if (self.customFontValueChip != null) {
            self.customFontValueChip.setText(self.fmt.currentFontLabel(ctx));
        }
    }

    void onCustomCaptionsChanged() {
        String chipLabel = self.fmt.buildCustomCaptionsChipLabel();
        if (self.customCaptionsSwitch != null) {
            self.customCaptionsSwitch.setChecked(LocketSettings.CUSTOM_CAPTIONS_STUDIO.get(), false);
        }
        if (self.customCaptionsToolSubtitle != null) {
            self.customCaptionsToolSubtitle.setText(self.fmt.buildCustomCaptionsSubtitle());
        }
        if (self.customCaptionsOptionChip != null) {
            self.customCaptionsOptionChip.setText(chipLabel);
        }
        if (self.customCaptionsOptionGroup != null) {
            self.customCaptionsOptionGroup.refreshSummary(chipLabel);
        }
        if (!LocketCaptionPresets.isLiveSyncAvailable()) {
            showRestartBanner();
        }
    }

    void showRestartBanner() {
        LocketExtraDialog.pendingRestart = true;
        if (self.restartBanner != null) {
            self.restartBanner.setVisibility(View.VISIBLE);
        }
    }

    void applyPausedVisualState(boolean paused) {
        if (self.headerStatusPill != null) {
            self.headerStatusPill.setText(paused
                    ? LocketStrings.t("locket.paused")
                    : LocketStrings.t("locket.live"));
            self.headerStatusPill.setTextColor(paused ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_LIVE_TEXT);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(paused ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_LIVE_BG);
            bg.setCornerRadius(self.theme.dp(8));
            self.headerStatusPill.setBackground(bg);
        }
        if (self.pausedBanner != null) {
            self.pausedBanner.setVisibility(paused ? View.VISIBLE : View.GONE);
        }
        float alpha = paused ? 0.45f : 1.0f;
        for (View row : self.pauseAffectedRows) {
            row.setAlpha(alpha);
        }
        for (OptionGroupViews group : self.pauseAffectedOptionGroups) {
            group.setActive(!paused);
        }
        updateViewfinderIconsGroupState();
        updateQuickActionPillGroupState();
        updateAlwaysOnFlashGroupState();
    }

    void updateViewfinderIconsGroupState() {
        if (self.viewfinderIconsGroup != null) {
            boolean active = !LocketSettings.PAUSED.get() && LocketSettings.VIEWFINDER_ICONS_VISIBLE.get();
            self.viewfinderIconsGroup.setActive(active);
        }
    }

    void updateQuickActionPillGroupState() {
        if (self.quickActionPillGroup != null) {
            boolean active = !LocketSettings.PAUSED.get() && LocketSettings.QUICK_ACTION_PILL.get();
            self.quickActionPillGroup.setActive(active);
        }
    }

    void updateAlwaysOnFlashGroupState() {
        if (self.alwaysOnFlashGroup != null) {
            boolean active = !LocketSettings.PAUSED.get() && LocketSettings.ALWAYS_ON_FLASH.get();
            self.alwaysOnFlashGroup.setActive(active);
        }
    }
}
