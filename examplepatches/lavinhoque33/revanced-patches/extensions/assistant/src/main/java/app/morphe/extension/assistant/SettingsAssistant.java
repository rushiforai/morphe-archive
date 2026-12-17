/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.assistant;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.music.settings.assistant.MusicSettingsAssistantHost;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.search.AiSearchAvailability;
import app.morphe.extension.shared.settings.search.AiSearchType;
import app.morphe.extension.shared.settings.search.BaseSearchViewController;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.assistant.YouTubeSettingsAssistantHost;

/** Coordinates local settings search and explicit model management. UI state is main-thread only. */
public final class SettingsAssistant {
    static final String TYPE_KEY = "morphe_settings_ai_search_type";
    private static final long NANO_STATUS_REFRESH_MS = 3_000;
    private static final Handler STATUS_HANDLER = new Handler(Looper.getMainLooper());
    private static final Runnable REFRESH_NANO_STATUS = SettingsAssistant::refreshExternalNanoDownload;

    private static final BooleanSetting GUIDE_DISMISSED = new BooleanSetting(
            "morphe_settings_ai_search_guide_dismissed", false, false, false);
    private static final SharedPreferences.OnSharedPreferenceChangeListener TYPE_LISTENER = (preferences, key) -> {
        if (TYPE_KEY.equals(key)) {
            Utils.runOnMainThreadNowOrLater(SettingsAssistant::applyTypeChange);
        }
    };

    private static WeakReference<AssistantSearch> activeSearch = new WeakReference<>(null);
    private static AiSearchType appliedType = AiSearchType.NONE;
    @Nullable
    private static String geminiStatus;
    @Nullable
    private static String downloadError;
    private static boolean nanoDownloadFailed;

    static {
        Setting.preferences.preferences.registerOnSharedPreferenceChangeListener(TYPE_LISTENER);
    }

    private SettingsAssistant() {
    }

    /** Patched callsite; unpatched shared search does not link against this module. */
    public static void attach(Activity activity, BaseSearchViewController controller) {
        if (!AiSearchAvailability.isSupported() || !isAvailable()) {
            return;
        }
        SettingsAssistantHost host = MusicSettingsAssistantHost.isMusic(activity)
                ? new MusicSettingsAssistantHost(activity, controller)
                : new YouTubeSettingsAssistantHost(activity, controller);
        controller.setSearchAssistant(new AssistantSearch(host));
    }

    static boolean isAvailable() {
        Setting<?> setting = Setting.getSettingFromPath(TYPE_KEY);
        return setting != null && setting.isAvailable();
    }

    static AiSearchType getActiveType() {
        Setting<?> setting = Setting.getSettingFromPath(TYPE_KEY);
        return setting != null && setting.isAvailable() && setting.get() instanceof AiSearchType type
                ? type : AiSearchType.NONE;
    }

    static void selectType(AiSearchType type) {
        Setting<?> setting = Setting.getSettingFromPath(TYPE_KEY);
        if (setting != null && setting.isAvailable()) {
            setting.saveValueFromString(type.name());
            applyTypeChange();
        }
    }

    static boolean isEnabled() {
        return getActiveType() != AiSearchType.NONE;
    }

    static boolean allowsGeminiNano() {
        return getActiveType() == AiSearchType.GEMINI_NANO;
    }

    static boolean allowsLocalModel() {
        return getActiveType() == AiSearchType.GEMMA_EMBEDDINGS;
    }

    static boolean usesLocalModel() {
        return allowsLocalModel();
    }

    static boolean namesGeminiNano() {
        return allowsGeminiNano();
    }

    static void onTypeChanged(AssistantSearch search) {
        if (isActiveSearch(search)) {
            applyTypeChange();
        } else {
            search.refreshGuide();
        }
    }

    private static void applyTypeChange() {
        AiSearchType selected = getActiveType();
        if (appliedType == selected) {
            return;
        }
        appliedType = selected;
        if (selected != AiSearchType.GEMINI_NANO) {
            AssistantModel.closeGemini();
            geminiStatus = null;
            nanoDownloadFailed = false;
        }
        if (selected != AiSearchType.GEMMA_EMBEDDINGS) {
            AssistantLocalModel.cancelDownload();
            AssistantLocalModel.resetSearch();
            AssistantLocalModel.closeEngine();
            downloadError = null;
        }
        GUIDE_DISMISSED.resetToDefault();

        AssistantSearch search = activeSearch.get();
        if (search != null) {
            search.restartModels();
        }
        refreshStatus();
        scheduleNanoStatusRefresh();
    }

    static void activateSearch(AssistantSearch search) {
        if (isActiveSearch(search)) {
            return;
        }
        if (activeSearch.get() != null) {
            stopSearchWork();
        }
        activeSearch = new WeakReference<>(search);
        applyTypeChange();
    }

    static boolean isActiveSearch(AssistantSearch search) {
        return activeSearch.get() == search;
    }

    static void deactivateSearch(AssistantSearch search) {
        if (!isActiveSearch(search)) {
            return;
        }
        activeSearch.clear();
        stopSearchWork();
        releaseIdleNano();
    }

    static void releaseIdleNano() {
        if (activeSearch.get() == null && !AssistantModel.isDownloadRequested() && !ModelOptionsDialog.isOpen()) {
            AssistantModel.closeGemini();
            geminiStatus = null;
        }
        scheduleNanoStatusRefresh();
    }

    private static void stopSearchWork() {
        AssistantModel.cancelReply();
        AssistantLocalModel.cancelSearch();
        AssistantLocalModel.resetSearch();
        AssistantLocalModel.closeEngine();
    }

    static boolean isGuideDismissed() {
        return GUIDE_DISMISSED.get();
    }

    static void dismissGuide() {
        GUIDE_DISMISSED.save(true);
    }

    static String getGuideSummary() {
        return str(namesGeminiNano() ? "morphe_settings_assistant_summary_gemini"
                : AssistantLocalModel.hasInstalledModelSetting() ? "morphe_settings_assistant_summary_local"
                : "morphe_settings_assistant_summary_search");
    }

    static GradientDrawable buildTintedBackground(SettingsAssistantHost host) {
        int base = host.getAccentColor();
        if (base == 0) {
            base = host.getTextColor();
        }
        int tint = base != 0 ? Color.argb(26, Color.red(base), Color.green(base), Color.blue(base)) : 0x14888888;
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(Dim.dp16);
        background.setColor(tint);
        return background;
    }

    @Nullable
    static String getGeminiStatus() {
        return geminiStatus;
    }

    static void setGeminiStatus(@Nullable String status) {
        geminiStatus = status;
        notifyNanoStateChanged();
    }

    private static void notifyNanoStateChanged() {
        AssistantSearch search = activeSearch.get();
        if (search != null && allowsGeminiNano()) {
            search.onNanoStateChanged();
        }
        refreshStatus();
        scheduleNanoStatusRefresh();
    }

    static void onModelDownloadStatus(String message) {
        setGeminiStatus(message.isEmpty() ? null : message);
    }

    static void onModelDownloadCompleted() {
        nanoDownloadFailed = false;
        setGeminiStatus(null);
        releaseIdleNano();
    }

    static boolean hasNanoDownloadFailed() {
        return nanoDownloadFailed;
    }

    static void onModelDownloadFailed() {
        nanoDownloadFailed = true;
        setGeminiStatus(null);
        releaseIdleNano();
    }

    @Nullable
    static String getDownloadError() {
        return downloadError;
    }

    static void showModelOptions(Activity activity) {
        if (canShow(activity)) {
            ModelOptionsDialog.show(activity);
        }
    }

    static void showDownloadConfirmation(Activity activity) {
        if (canShow(activity)) {
            ModelOptionsDialog.showDownloadConfirmation(activity, getActiveType());
        }
    }

    static boolean canShow(Activity activity) {
        return !activity.isFinishing() && !activity.isDestroyed();
    }

    static void probeNano(Context context) {
        if (allowsGeminiNano() && AiSearchAvailability.isGeminiNanoEligible()) {
            AssistantModel.prepare(context.getApplicationContext(), NANO_STATUS);
        }
    }

    /**
     * Reflects downloads started by Android or another app. This only checks feature status;
     * it cannot start or resume a download.
     */
    private static void scheduleNanoStatusRefresh() {
        STATUS_HANDLER.removeCallbacks(REFRESH_NANO_STATUS);
        if (allowsGeminiNano() && AssistantModel.isDownloading() && !AssistantModel.isDownloadRequested()
                && (activeSearch.get() != null || ModelOptionsDialog.isOpen())) {
            STATUS_HANDLER.postDelayed(REFRESH_NANO_STATUS, NANO_STATUS_REFRESH_MS);
        }
    }

    private static void refreshExternalNanoDownload() {
        if (!allowsGeminiNano() || !AssistantModel.isDownloading() || AssistantModel.isDownloadRequested()) {
            return;
        }
        if (!AssistantModel.isStatusChecking() && isNanoStatusVisible()) {
            probeNano(Utils.getContext());
        } else {
            scheduleNanoStatusRefresh();
        }
    }

    private static boolean isNanoStatusVisible() {
        if (ModelOptionsDialog.isVisible()) {
            return true;
        }
        AssistantSearch search = activeSearch.get();
        Activity activity = search == null || !search.isSearchActive() ? null : search.host.getActivity();
        return activity != null && canShow(activity)
                && activity.getWindow().getDecorView().getWindowVisibility() == View.VISIBLE;
    }

    /** Only the positive action of the consent dialog can call this method. */
    static void startConfirmedDownload(Activity activity, AiSearchType type) {
        if (!canShow(activity) || type == AiSearchType.NONE || getActiveType() != type) {
            return;
        }
        if (!Utils.isInternetReachable()) {
            Utils.showToastShort(str("morphe_settings_assistant_model_offline"));
            return;
        }

        Context context = activity.getApplicationContext();
        if (type == AiSearchType.GEMINI_NANO && AssistantModel.isDownloadRequired() && !AssistantModel.isDownloading()) {
            nanoDownloadFailed = false;
            AssistantModel.startDownload(context, NANO_STATUS);
            notifyNanoStateChanged();
            return;
        }
        if (type == AiSearchType.GEMMA_EMBEDDINGS && !AssistantLocalModel.isUnsupported()
                && !AssistantLocalModel.isDownloading() && !AssistantLocalModel.isDeleting()
                && !AssistantLocalModel.isModelInstalled(context)) {
            downloadError = null;
            AssistantLocalModel.resetSearch();
            AssistantLocalModel.startDownload(context, LOCAL_DOWNLOAD_STATUS);
        }
        refreshStatus();
    }

    static void cancelDownload() {
        if (allowsGeminiNano()) {
            AssistantModel.cancelDownload();
            nanoDownloadFailed = false;
            setGeminiStatus(null);
            probeNano(Utils.getContext());
            return;
        }
        if (usesLocalModel()) {
            AssistantLocalModel.cancelDownload();
        }
        refreshStatus();
    }

    static void onLocalInstallCorrupt() {
        downloadError = str("morphe_settings_assistant_model_integrity_failed");
        refreshStatus();
    }

    static void removeDownload(Context context) {
        AssistantLocalModel.deleteModel(context.getApplicationContext(), () -> {
            downloadError = null;
            refreshStatus();
        });
        refreshStatus();
    }

    private static void refreshStatus() {
        Utils.runOnMainThreadNowOrLater(() -> {
            AssistantSearch search = activeSearch.get();
            if (search != null) {
                search.refreshGuide();
            }
            ModelOptionsDialog.refreshOpenDialog();
        });
    }

    private static final AssistantModel.StatusListener NANO_STATUS = new AssistantModel.StatusListener() {
        @Override
        public void onReady() {
            onModelDownloadCompleted();
        }

        @Override
        public void onStatusMessage(String message) {
            onModelDownloadStatus(message);
        }

        @Override
        public void onUnavailable() {
            setGeminiStatus(null);
        }

        @Override
        public void onDownloadRequired() {
            setGeminiStatus(null);
        }

        @Override
        public void onDownloadFailed() {
            onModelDownloadFailed();
        }
    };

    private static final AssistantLocalModel.DownloadListener LOCAL_DOWNLOAD_STATUS =
            new AssistantLocalModel.DownloadListener() {
                @Override
                public void onProgress(int percent) {
                    refreshStatus();
                }

                @Override
                public void onVerifying() {
                    refreshStatus();
                }

                @Override
                public void onCompleted() {
                    AssistantSearch search = activeSearch.get();
                    if (search != null && usesLocalModel()) {
                        search.prepareLocalSearch();
                    }
                    refreshStatus();
                }

                @Override
                public void onFailed(@Nullable String message) {
                    downloadError = message;
                    refreshStatus();
                }
            };

    static final AssistantLocalModel.PrepareListener PREPARE_LISTENER =
            new AssistantLocalModel.PrepareListener() {
                @Override
                public void onProgress(int percent) {
                    refreshStatus();
                }

                @Override
                public void onReady() {
                    refreshStatus();
                }

                @Override
                public void onFailed() {
                    refreshStatus();
                }
            };
}
