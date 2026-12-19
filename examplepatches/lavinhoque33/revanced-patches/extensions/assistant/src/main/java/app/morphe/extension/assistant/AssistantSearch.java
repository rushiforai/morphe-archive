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
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

import app.morphe.extension.assistant.AssistantCatalog.SettingEntry;
import app.morphe.extension.assistant.AssistantKeywords.BuiltInMatch;
import app.morphe.extension.assistant.AssistantKeywords.KeywordCandidate;
import app.morphe.extension.assistant.AssistantKeywords.MatchResult;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.search.BaseSearchViewController;
import app.morphe.extension.shared.settings.search.SearchAssistant;
import app.morphe.extension.shared.settings.search.SparkleDrawable;
import app.morphe.extension.shared.ui.Dim;

/**
 * The settings assistant in the settings search bar of one settings screen. It shows a guide
 * under the search bar, and settings found by Gemini Nano, the downloaded search model or
 * keyword ranking above the results of the settings search.
 */
final class AssistantSearch implements SearchAssistant {
    /**
     * Lowest search model score of a setting that fits the query. Requests that have nothing to
     * do with the app score below it, but so do a few vague requests that do, so it is only used
     * if keyword search finds nothing either.
     */
    private static final float LOCAL_SEARCH_MIN_SCORE = 0.68f;
    private static final float LOCAL_SEARCH_GOOD_SCORE = 0.77f;
    /**
     * Next closest settings shown under the best results.
     */
    private static final int LOCAL_SEARCH_MORE_RESULTS = 5;

    private record CandidateBundle(String details, Set<String> keys, boolean hasBuiltIns) {
    }

    /**
     * What the guide shows under its description.
     */
    private static final class GuideStatus {
        @Nullable
        String text;
        @Nullable
        String buttonText;
        @Nullable
        Runnable buttonAction;
        /** Keep downloads and first-index progress or failure visible when the intro was dismissed. */
        boolean busy;
    }

    /**
     * Ranks settings and builds prompts, so typing stays smooth. One task runs at a time, and a
     * task of a search that was replaced is skipped.
     */
    private static final ExecutorService SEARCH_EXECUTOR = Executors.newSingleThreadExecutor(
            runnable -> AssistantLocalModel.newDaemonThread(runnable, "assistant-search"));

    final SettingsAssistantHost host;
    // Replaced on the main thread, read on the search thread. The lists are never changed.
    private volatile List<SettingEntry> entries = Collections.emptyList();
    private volatile List<BuiltInSetting> builtIns = Collections.emptyList();
    /**
     * If a setting changed since the entries were loaded, so their values and summaries are old.
     */
    private boolean entriesStale = true;
    private boolean catalogLoading;
    private List<AssistantLocalModel.SearchDocument> documents = List.of();
    private static final long NO_REQUEST = Long.MIN_VALUE;
    private volatile long activeRequest = NO_REQUEST;
    @Nullable
    private String queryWaitingForModel;
    @Nullable
    private List<AssistantLocalModel.SearchDocument> indexedDocuments;
    private boolean modelsPrepared;
    private volatile boolean closed;

    @Nullable
    private LinearLayout guideView;
    @Nullable
    private TextView loadingLabel;
    private TextView guideStatusView;
    private Button guideButton;
    private ImageView guideCloseButton;

    private final SharedPreferences.OnSharedPreferenceChangeListener enabledListener =
            (prefs, key) -> {
                if (BaseSettings.SETTINGS_SEARCH_ENTRIES.key.equals(key)) return;

                entriesStale = true;
                if (SettingsAssistant.TYPE_KEY.equals(key)) {
                    SettingsAssistant.onTypeChanged(this);
                    updateSearchIcon();
                }
            };

    AssistantSearch(SettingsAssistantHost host) {
        this.host = host;
        Setting.preferences.preferences.registerOnSharedPreferenceChangeListener(enabledListener);
    }

    @Override
    public void onControllerDetached() {
        close();
    }

    void close() {
        onSearchClosed();
        closed = true;
        Setting.preferences.preferences.unregisterOnSharedPreferenceChangeListener(enabledListener);
    }

    private void updateSearchIcon() {
        BaseSearchViewController controller = host.getSearchController();
        if (controller != null) {
            controller.updateSearchIcon(true);
        }
    }

    boolean isClosed() {
        return closed;
    }

    /**
     * @return If the settings search is open.
     */
    boolean isSearchActive() {
        BaseSearchViewController controller = host.getSearchController();
        return controller != null && controller.isSearchActive();
    }

    // region Models

    private boolean ensureCatalogLoaded() {
        if (catalogLoading) return false;
        if (!entriesStale) return true;

        Activity activity = host.getActivity();
        if (activity == null) return false;

        catalogLoading = true;
        // Let the search field draw before copying live preferences on the UI thread.
        activity.getWindow().getDecorView().postOnAnimation(() -> Utils.runOnMainThread(this::loadCatalog));
        return false;
    }

    private void loadCatalog() {
        if (!isActive()) {
            catalogLoading = false;
            return;
        }

        List<SettingEntry> snapshot = AssistantCatalog.snapshotEntries(host);
        boolean withDocuments = SettingsAssistant.usesLocalModel() && AssistantLocalModel.hasInstalledModelSetting();
        entriesStale = false;

        SEARCH_EXECUTOR.execute(() -> {
            try {
                AssistantCatalog.resolveResourceText(snapshot);
                List<BuiltInSetting> stockSettings = host.getBuiltInSettings();
                List<AssistantLocalModel.SearchDocument> searchDocuments =
                        withDocuments ? buildDocuments(snapshot, stockSettings) : List.of();
                Utils.runOnMainThread(() -> onCatalogLoaded(snapshot, stockSettings, searchDocuments));
            } catch (Exception ex) {
                Logger.printException(() -> "Could not build the settings assistant catalog", ex);
                Utils.runOnMainThread(this::onCatalogLoadFailed);
            }
        });
    }

    private void onCatalogLoaded(List<SettingEntry> snapshot, List<BuiltInSetting> stockSettings,
                                 List<AssistantLocalModel.SearchDocument> searchDocuments) {
        catalogLoading = false;
        if (!entriesStale) {
            entries = snapshot;
            builtIns = stockSettings;
            documents = searchDocuments;
        }
        if (!isActive()) return;

        if (queryWaitingForModel != null) {
            resumeSubmittedQuery();
        } else {
            prepareLocalSearch();
            refreshGuide();
        }
    }

    private void onCatalogLoadFailed() {
        catalogLoading = false;
        entriesStale = true;
        if (!isActive()) return;

        if (queryWaitingForModel != null) {
            queryWaitingForModel = null;
            showOffTopic(activeRequest);
        }
        refreshGuide();
    }

    private static List<AssistantLocalModel.SearchDocument> buildDocuments(List<SettingEntry> entries,
                                                                          List<BuiltInSetting> builtIns) {
        List<AssistantLocalModel.SearchDocument> built =
                new ArrayList<>(entries.size() + builtIns.size());
        for (SettingEntry entry : entries) {
            built.add(new AssistantLocalModel.SearchDocument(entry.key,
                    AssistantEmbeddingInput.document(
                            entry.title, entry.pagePath, AssistantKeywords.buildSearchText(entry))));
        }
        for (BuiltInSetting builtIn : builtIns) {
            if (!builtIn.title.isEmpty()) {
                built.add(new AssistantLocalModel.SearchDocument(builtIn.key,
                        AssistantEmbeddingInput.document(
                                builtIn.title, builtIn.path, AssistantKeywords.buildBuiltInSearchText(builtIn))));
            }
        }
        return Collections.unmodifiableList(built);
    }

    private void prepareModels() {
        Activity activity = host.getActivity();
        if (modelsPrepared || activity == null || !SettingsAssistant.isEnabled()) {
            return;
        }
        modelsPrepared = true;
        if (!SettingsAssistant.allowsGeminiNano()) {
            prepareLocalSearch();
            return;
        }
        SettingsAssistant.probeNano(activity);
    }

    void onNanoStateChanged() {
        if (SettingsAssistant.allowsGeminiNano() && !AssistantModel.isStatusChecking()) {
            resumeSubmittedQuery();
        }
    }

    void restartModels() {
        cancelSearch();
        modelsPrepared = false;
        indexedDocuments = null;
        entriesStale = true;
        if (isSearchActive()) {
            prepareModels();
        }
        refreshGuide();
    }

    void prepareLocalSearch() {
        Activity activity = host.getActivity();
        if (!isActive() || activity == null || !SettingsAssistant.usesLocalModel()
                || AssistantLocalModel.isUnsupported() || AssistantLocalModel.isSearchFailed()
                || !AssistantLocalModel.hasInstalledModelSetting()) {
            return;
        }
        if (!ensureCatalogLoaded() || documents.isEmpty()) return;

        if (documents.equals(indexedDocuments)
                && (AssistantLocalModel.isSearchReady() || AssistantLocalModel.isSearchPreparing())) {
            return;
        }
        indexedDocuments = documents;
        AssistantLocalModel.prepareSearch(activity, documents, new AssistantLocalModel.PrepareListener() {
            @Override
            public void onProgress(int percent) {
                SettingsAssistant.PREPARE_LISTENER.onProgress(percent);
                if (queryWaitingForModel != null) {
                    showLoading(activeRequest, indexProgress(percent));
                }
            }

            @Override
            public void onReady() {
                SettingsAssistant.PREPARE_LISTENER.onReady();
                resumeSubmittedQuery();
            }

            @Override
            public void onFailed() {
                SettingsAssistant.PREPARE_LISTENER.onFailed();
                String query = queryWaitingForModel;
                if (query != null && isActive()) {
                    queryWaitingForModel = null;
                    runLocalKeywordFallback(query, activeRequest);
                }
            }
        });
    }

    private boolean isActive() {
        return !closed && SettingsAssistant.isEnabled() && SettingsAssistant.isActiveSearch(this);
    }

    private void resumeSubmittedQuery() {
        refreshGuide();
        String query = queryWaitingForModel;
        if (query != null && isActive()) {
            queryWaitingForModel = null;
            runSearch(query, activeRequest);
        }
    }

    // endregion

    @Override
    public boolean isEnabled() {
        return SettingsAssistant.isEnabled();
    }

    @Override
    public boolean isGuideDismissed() {
        return SettingsAssistant.isGuideDismissed();
    }

    // region Guide

    @Nullable
    @Override
    public View getHistoryHeaderView() {
        if (closed || !SettingsAssistant.isEnabled()) {
            return null;
        }
        SettingsAssistant.activateSearch(this);
        prepareModels();
        return updateGuide() ? guideView : null;
    }

    void refreshGuide() {
        BaseSearchViewController controller = host.getSearchController();
        if (guideView != null && controller != null && SettingsAssistant.isActiveSearch(this)) {
            controller.setAssistantHistoryHeader(updateGuide() ? guideView : null);
        }
    }

    /**
     * @return If the guide is shown.
     */
    private boolean updateGuide() {
        Activity activity = host.getActivity();
        if (activity == null) {
            return false;
        }
        if (guideView == null) {
            createGuideView(activity);
        }
        GuideStatus status = getGuideStatus(activity);
        boolean dismissed = SettingsAssistant.isGuideDismissed();
        boolean show = SettingsAssistant.isEnabled() && (!dismissed || status.busy);

        guideStatusView.setText(status.text);
        guideStatusView.setVisibility(status.text != null ? View.VISIBLE : View.GONE);
        guideButton.setText(status.buttonText);
        Runnable buttonAction = status.buttonAction;
        guideButton.setOnClickListener(buttonAction != null
                ? v -> buttonAction.run()
                : null);
        guideButton.setVisibility(status.buttonText != null ? View.VISIBLE : View.GONE);
        // Once closed, the card only comes back while something is busy, and then can't be closed.
        guideCloseButton.setVisibility(dismissed ? View.GONE : View.VISIBLE);
        guideView.setVisibility(show ? View.VISIBLE : View.GONE);
        return show;
    }

    private GuideStatus getGuideStatus(Activity activity) {
        GuideStatus status = new GuideStatus();
        if (SettingsAssistant.allowsGeminiNano()) {
            String geminiStatus = SettingsAssistant.getGeminiStatus();
            status.text = geminiStatus;
            status.busy = AssistantModel.isDownloading();
            if (SettingsAssistant.hasNanoDownloadFailed()) {
                status.text = str("morphe_settings_assistant_model_download_failed");
            }
            if (AssistantModel.isDownloadRequired()) {
                status.buttonText = str("morphe_settings_assistant_model_download");
                status.buttonAction = () -> SettingsAssistant.showDownloadConfirmation(activity);
            } else if (AssistantModel.isDownloadRequested()) {
                status.buttonText = str("morphe_settings_assistant_model_cancel");
                status.buttonAction = SettingsAssistant::cancelDownload;
            } else if (AssistantModel.isUnavailable()) {
                status.text = str("morphe_settings_assistant_unavailable");
            }
        } else if (AssistantLocalModel.isUnsupported()) {
            status.text = str("morphe_settings_assistant_unavailable");
        } else if (AssistantLocalModel.isDownloading()) {
            status.text = AssistantLocalModel.isDownloadVerifying()
                    ? str("morphe_settings_assistant_model_verifying")
                    : String.format(Locale.getDefault(),
                            str("morphe_settings_assistant_model_downloading"),
                            Math.max(0, AssistantLocalModel.getDownloadPercent()));
            status.buttonText = str("morphe_settings_assistant_model_cancel");
            status.buttonAction = SettingsAssistant::cancelDownload;
            status.busy = true;
        } else if (!AssistantLocalModel.isDeleting()) {
            if (!AssistantLocalModel.hasInstalledModelSetting()) {
                String error = SettingsAssistant.getDownloadError();
                status.text = error != null
                        ? error
                        : str("morphe_settings_assistant_unavailable_download");
                status.buttonText = str("morphe_settings_assistant_model_download");
                status.buttonAction = () -> SettingsAssistant.showDownloadConfirmation(activity);
            } else if (AssistantLocalModel.isSearchFailed()) {
                status.text = str("morphe_settings_assistant_model_failed");
                status.busy = true;
            } else if (AssistantLocalModel.getSearchPreparePercent() >= 0) {
                status.text = indexProgress(AssistantLocalModel.getSearchPreparePercent());
                status.busy = true;
            } else if (catalogLoading || AssistantLocalModel.isSearchPreparing()) {
                status.text = str("morphe_settings_assistant_model_loading");
            }
        }
        return status;
    }

    private void createGuideView(Context context) {
        LinearLayout card = buildBannerCard(context, null);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(Dim.dp16, Dim.dp16, Dim.dp16, Dim.dp4);
        card.setLayoutParams(params);

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        int iconSize = Dim.dp24;
        ImageView sparkle = new ImageView(context);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconParams.setMarginEnd(Dim.dp(14));
        sparkle.setLayoutParams(iconParams);
        sparkle.setImageDrawable(new SparkleDrawable());
        titleRow.addView(sparkle);
        TextView titleView = new TextView(context);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleView.setText(str("morphe_settings_assistant_title"));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        setTextColor(titleView, host.getTextColor());
        titleRow.addView(titleView);

        guideCloseButton = new ImageView(context);
        int closeSize = Dim.dp32;
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(closeSize, closeSize);
        // Centered on the title, with a touch area larger than the row and the card padding,
        // so the row keeps the height of the icon and the X lines up with the text edge.
        closeParams.topMargin = (iconSize - closeSize) / 2;
        closeParams.bottomMargin = (iconSize - closeSize) / 2;
        closeParams.setMarginEnd(-Dim.dp10);
        guideCloseButton.setLayoutParams(closeParams);
        int closeColor = host.getSecondaryTextColor();
        guideCloseButton.setImageDrawable(new CloseDrawable(closeColor != 0 ? closeColor : Color.GRAY));
        // Dimmer than the summary, so the X doesn't draw the eye away from the guide.
        guideCloseButton.setAlpha(0.6f);
        guideCloseButton.setContentDescription(str("morphe_settings_close"));
        guideCloseButton.setOnClickListener(v -> {
            SettingsAssistant.dismissGuide();
            refreshGuide();
        });
        titleRow.addView(guideCloseButton);
        card.addView(titleRow);

        card.addView(buildSubTextView(context, SettingsAssistant.getGuideSummary(), Dim.dp8));
        String inputHint = host.getInputHint();
        if (!inputHint.isEmpty()) {
            card.addView(buildSubTextView(context, inputHint, 0));
        }

        guideStatusView = new TextView(context);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = Dim.dp8;
        guideStatusView.setLayoutParams(statusParams);
        guideStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        setTextColor(guideStatusView, host.getTextColor());
        card.addView(guideStatusView);

        guideButton = new Button(context, null, android.R.attr.borderlessButtonStyle);
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.topMargin = Dim.dp4;
        guideButton.setLayoutParams(buttonParams);
        guideButton.setAllCaps(false);
        guideButton.setMinimumHeight(0);
        guideButton.setMinimumWidth(0);
        guideButton.setPaddingRelative(0, Dim.dp4, Dim.dp8, Dim.dp4);
        guideButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        setTextColor(guideButton, host.getAccentColor());
        card.addView(guideButton);

        guideView = card;
    }

    // endregion

    // region Queries

    @Override
    public void onQueryChanged(String query, boolean submitted) {
        cancelSearch();
        BaseSearchViewController controller = host.getSearchController();
        if (!submitted || query.isEmpty() || closed || controller == null || !SettingsAssistant.isEnabled()) {
            return;
        }
        SettingsAssistant.activateSearch(this);
        activeRequest = controller.getAssistantQueryToken();
        prepareModels();
        runSearch(query, activeRequest);
    }

    @Override
    public void onSearchClosed() {
        cancelSearch();
        SettingsAssistant.deactivateSearch(this);
        modelsPrepared = false;
        indexedDocuments = null;
    }

    private void cancelSearch() {
        queryWaitingForModel = null;
        loadingLabel = null;
        activeRequest = NO_REQUEST;
        if (SettingsAssistant.isActiveSearch(this)) {
            AssistantModel.cancelReply();
            AssistantLocalModel.cancelSearch();
        }
    }

    private void runSearch(String query, long reqId) {
        if (!isCurrent(reqId)) {
            return;
        }
        if (!ensureCatalogLoaded()) {
            waitForModel(query, reqId);
            return;
        }
        if (entries.isEmpty() && builtIns.isEmpty()) {
            return;
        }
        if (SettingsAssistant.allowsGeminiNano()) {
            if (AssistantModel.isReady()) {
                showLoading(reqId, str("morphe_settings_assistant_suggestions"));
                runModelQuery(query, reqId);
                return;
            }
            if (AssistantModel.isStatusChecking()) {
                waitForModel(query, reqId);
                return;
            }
        } else if (SettingsAssistant.usesLocalModel()) {
            prepareLocalSearch();
            if (AssistantLocalModel.isSearchPreparing()) {
                waitForModel(query, reqId);
                return;
            }
            if (AssistantLocalModel.isSearchReady()) {
                showLoading(reqId, str("morphe_settings_assistant_suggestions"));
                runLocalSearch(query, reqId);
                return;
            }
            if (AssistantLocalModel.isSearchFailed()) {
                runLocalKeywordFallback(query, reqId);
                return;
            }
        }
        runKeywordSearch(query, reqId);
    }

    private void waitForModel(String query, long reqId) {
        queryWaitingForModel = query;
        int percent = SettingsAssistant.usesLocalModel() ? AssistantLocalModel.getSearchPreparePercent() : -1;
        showLoading(reqId, percent >= 0 ? indexProgress(percent) : str("morphe_settings_assistant_model_loading"));
    }

    private static String indexProgress(int percent) {
        return String.format(Locale.getDefault(), str("morphe_settings_assistant_model_indexing"), percent);
    }

    private boolean isCurrent(long reqId) {
        return reqId != NO_REQUEST && reqId == activeRequest && !closed;
    }

    /**
     * Runs work on the search thread, and the UI update it returns on the main thread, unless
     * the search was replaced meanwhile.
     */
    private void runInBackground(long reqId, Supplier<Runnable> work) {
        SEARCH_EXECUTOR.execute(() -> {
            if (!isCurrent(reqId)) {
                return;
            }
            Runnable update;
            try {
                update = work.get();
            } catch (Exception ex) {
                Logger.printException(() -> "runInBackground failure", ex);
                Utils.runOnMainThread(() -> {
                    if (isCurrent(reqId)) {
                        showOffTopic(reqId);
                    }
                });
                return;
            }
            Utils.runOnMainThread(() -> {
                if (isCurrent(reqId) && isActive()) {
                    update.run();
                }
            });
        });
    }

    private void runKeywordSearch(String query, long reqId) {
        runInBackground(reqId, () -> buildKeywordResults(query, reqId, null));
    }

    private void runLocalKeywordFallback(String query, long reqId) {
        String failure = str("morphe_settings_assistant_model_failed");
        runInBackground(reqId, () -> buildKeywordResults(query, reqId, failure));
    }

    private void runModelQuery(String query, long reqId) {
        Activity activity = host.getActivity();
        runInBackground(reqId, () -> {
            String pageMap = AssistantCatalog.getPageMap(entries, builtIns, host.getAppName());
            Map<String, String> pageTitles = AssistantModel.parsePageTitles(pageMap);
            String routePrompt = AssistantModel.buildRoutePrompt(
                    host.getAppName(), pageMap, query, !builtIns.isEmpty());
            return () -> AssistantModel.generateSteady(activity, routePrompt,
                    new AssistantModel.TextReplyListener() {
                        @Override
                        public void onReply(String replyText) {
                            if (isCurrent(reqId)) {
                                runInBackground(reqId, () ->
                                        handleRouteReply(query, reqId, pageTitles, replyText));
                            }
                        }

                        @Override
                        public void onError() {
                            if (isCurrent(reqId)) {
                                runKeywordSearch(query, reqId);
                            }
                        }
                    });
        });
    }

    /**
     * Runs on the search thread.
     */
    private Runnable handleRouteReply(
            String query, long reqId, Map<String, String> pageTitles, String replyText) {
        List<BuiltInSetting> keywordBuiltIns =
                AssistantKeywords.matchBuiltIns(host, builtIns, query);
        if (AssistantModel.isOffTopicReply(replyText)) {
            return buildModelFallbackResults(query, reqId, toBuiltInMatches(keywordBuiltIns));
        }
        List<String> chosenPages = AssistantModel.parsePageIds(pageTitles, replyText);
        if (chosenPages.isEmpty()) {
            return buildModelFallbackResults(query, reqId, toBuiltInMatches(keywordBuiltIns));
        }
        CandidateBundle bundle = buildCandidateDetails(query, chosenPages, keywordBuiltIns);
        if (bundle.details.isEmpty() || bundle.keys.isEmpty()) {
            return buildModelFallbackResults(query, reqId, toBuiltInMatches(keywordBuiltIns));
        }
        String detailPrompt = AssistantModel.buildDetailPrompt(
                host.getAppName(), bundle.details, query, bundle.hasBuiltIns);
        String firstPageTitle = pageTitles.get(chosenPages.get(0));
        return () -> {
            if (firstPageTitle != null && !firstPageTitle.isEmpty()) {
                showLoading(reqId, String.format(Locale.getDefault(),
                        str("morphe_settings_assistant_looking"), firstPageTitle));
            }
            runDetailQuery(query, reqId, bundle, detailPrompt, keywordBuiltIns);
        };
    }

    private void runDetailQuery(String query, long reqId, CandidateBundle bundle,
                                String detailPrompt, List<BuiltInSetting> keywordBuiltIns) {
        AssistantModel.generateSteady(host.getActivity(), detailPrompt, new AssistantModel.TextReplyListener() {
            @Override
            public void onReply(String replyText) {
                if (isCurrent(reqId)) {
                    runInBackground(reqId, () ->
                            handleDetailReply(query, reqId, bundle, keywordBuiltIns, replyText));
                }
            }

            @Override
            public void onError() {
                if (isCurrent(reqId)) {
                    runKeywordSearch(query, reqId);
                }
            }
        });
    }

    /**
     * Runs on the search thread.
     */
    private Runnable handleDetailReply(String query, long reqId, CandidateBundle bundle,
                                       List<BuiltInSetting> keywordBuiltIns, String replyText) {
        if (AssistantModel.isOffTopicReply(replyText)) {
            return buildModelFallbackResults(query, reqId, toBuiltInMatches(keywordBuiltIns));
        }
        AssistantModel.ModelReply reply = AssistantModel.parseModelReply(
                host, entries, builtIns, bundle.keys, query, replyText);
        List<BuiltInMatch> builtInMatches = !reply.builtIns.isEmpty()
                ? reply.builtIns
                : toBuiltInMatches(keywordBuiltIns);
        List<MatchResult> exact = reply.exactMatches;
        List<MatchResult> partial = reply.partialMatches;
        if (exact.isEmpty() && partial.isEmpty()) {
            return buildModelFallbackResults(query, reqId, builtInMatches);
        }
        if (!exact.isEmpty()) {
            exact = AssistantKeywords.addLinkedSettings(entries, exact);
        }
        List<MatchResult> looseCandidates = new ArrayList<>(partial);
        looseCandidates.addAll(
                AssistantKeywords.selectMoreKeywords(host, entries, query, null, false));
        List<MatchResult> loose = AssistantKeywords.filterOutSeen(exact, looseCandidates);
        List<MatchResult> exactResults = exact;
        return () -> renderResults(reqId, exactResults, loose, builtInMatches, true);
    }

    /**
     * Shows the settings closest in meaning to the query, then the ones keyword search finds.
     */
    private void runLocalSearch(String query, long reqId) {
        AssistantLocalModel.search(query, new AssistantLocalModel.SearchListener() {
            @Override
            public void onResults(List<AssistantLocalModel.SearchHit> hits) {
                if (isCurrent(reqId)) {
                    runInBackground(reqId, () -> buildLocalResults(query, reqId, hits));
                }
            }

            @Override
            public void onError() {
                if (isCurrent(reqId)) {
                    runLocalKeywordFallback(query, reqId);
                }
            }
        });
    }

    /**
     * Runs on the search thread.
     */
    private Runnable buildLocalResults(String query, long reqId, List<AssistantLocalModel.SearchHit> hits) {
        Map<String, SettingEntry> entriesByKey = new HashMap<>();
        for (SettingEntry entry : entries) {
            entriesByKey.put(entry.key, entry);
        }
        Map<String, BuiltInSetting> builtInsByKey = new HashMap<>();
        for (BuiltInSetting builtIn : builtIns) {
            builtInsByKey.put(builtIn.key, builtIn);
        }

        List<MatchResult> goodHits = new ArrayList<>();
        List<MatchResult> looseHits = new ArrayList<>();
        List<BuiltInMatch> builtInMatches = new ArrayList<>();
        Set<String> seenBuiltInKeys = new HashSet<>();

        for (AssistantLocalModel.SearchHit hit : hits) {
            if (hit.key().startsWith(BuiltInSetting.KEY_PREFIX)) {
                BuiltInSetting builtIn = builtInsByKey.get(hit.key());
                if (builtIn != null
                        && hit.score() >= LOCAL_SEARCH_MIN_SCORE
                        && builtInMatches.size() < AssistantKeywords.MAX_BUILTIN_RESULTS
                        && seenBuiltInKeys.add(builtIn.key)) {
                    builtInMatches.add(new BuiltInMatch(builtIn, null));
                }
                continue;
            }
            SettingEntry entry = entriesByKey.get(hit.key());
            if (entry == null) {
                continue;
            }
            if (hit.score() >= LOCAL_SEARCH_GOOD_SCORE) {
                goodHits.add(new MatchResult(entry, null));
            } else if (hit.score() >= LOCAL_SEARCH_MIN_SCORE) {
                looseHits.add(new MatchResult(entry, null));
            }
        }
        for (BuiltInSetting kw : AssistantKeywords.matchBuiltIns(host, builtIns, query)) {
            if (builtInMatches.size() >= AssistantKeywords.MAX_BUILTIN_RESULTS) {
                break;
            }
            if (seenBuiltInKeys.add(kw.key)) {
                builtInMatches.add(new BuiltInMatch(kw, null));
            }
        }

        List<KeywordCandidate> scored =
                AssistantKeywords.scoreKeywordCandidates(host, entries, query);
        // Every query has a closest setting, so a weak match with no keyword or app word
        // is taken as a request that has nothing to do with the app.
        AssistantLocalModel.SearchHit bestModHit = null;
        for (AssistantLocalModel.SearchHit hit : hits) {
            if (!hit.key().startsWith(BuiltInSetting.KEY_PREFIX)) {
                bestModHit = hit;
                break;
            }
        }
        boolean weak = bestModHit == null || bestModHit.score() < LOCAL_SEARCH_MIN_SCORE;
        if ((bestModHit == null || (weak && scored.isEmpty()
                && !AssistantKeywords.hasAppWord(host, query)))
                && builtInMatches.isEmpty()) {
            return () -> showOffTopic(reqId);
        }

        int split = Math.min(AssistantKeywords.MAX_RESULTS, goodHits.size());
        List<MatchResult> exact = split > 0
                ? AssistantKeywords.addLinkedSettings(entries, goodHits.subList(0, split))
                : Collections.emptyList();
        List<MatchResult> more = new ArrayList<>();
        for (int i = split; i < goodHits.size() && more.size() < LOCAL_SEARCH_MORE_RESULTS; i++) {
            more.add(goodHits.get(i));
        }
        for (int i = 0; i < looseHits.size() && more.size() < LOCAL_SEARCH_MORE_RESULTS; i++) {
            more.add(looseHits.get(i));
        }
        boolean weakOnly = exact.isEmpty() && more.isEmpty()
                && AssistantKeywords.selectTopKeywords(scored).isEmpty()
                && !scored.isEmpty();
        more.addAll(AssistantKeywords.selectMoreKeywords(host, entries, query, scored, weakOnly));
        List<MatchResult> loose = AssistantKeywords.filterOutSeen(exact, more);
        return () -> renderResults(reqId, exact, loose, builtInMatches, true);
    }

    private CandidateBundle buildCandidateDetails(
            String query, List<String> chosenPages, List<BuiltInSetting> keywordBuiltIns) {
        List<SettingEntry> ordered = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();

        for (String chosenId : chosenPages) {
            int slash = chosenId.indexOf('/');
            String pageId = slash >= 0 ? chosenId.substring(0, slash) : chosenId;
            String groupId = slash >= 0 ? chosenId : null;
            for (SettingEntry entry : entries) {
                if (!pageId.equals(entry.pageId)) {
                    continue;
                }
                if (groupId != null && !groupId.equals(entry.groupId)) {
                    continue;
                }
                if (seenKeys.add(entry.key)) {
                    ordered.add(entry);
                }
            }
        }

        int pageEntryCount = ordered.size();
        for (int i = 0; i < pageEntryCount; i++) {
            for (SettingEntry linked : AssistantCatalog.findLinkedEntries(ordered.get(i), entries)) {
                if (seenKeys.add(linked.key)) {
                    ordered.add(linked);
                }
            }
        }

        for (MatchResult kw : AssistantKeywords.rankByKeywords(
                host, entries, query, AssistantKeywords.MAX_RESULTS)) {
            if (seenKeys.add(kw.entry.key)) {
                ordered.add(kw.entry);
            }
        }

        String appName = host.getAppName();
        StringBuilder sb = new StringBuilder();
        Set<String> includedKeys = new HashSet<>();
        for (SettingEntry entry : ordered) {
            String detail = AssistantCatalog.getSettingDetail(entry, entries, appName);
            if (cannotAppendDetailBlock(sb, detail)) {
                break;
            }
            includedKeys.add(entry.key);
        }

        boolean hasBuiltIns = false;
        if (!builtIns.isEmpty()) {
            boolean builtInRouted = chosenPages.contains(AssistantCatalog.BUILTIN_PAGE_ID);
            List<BuiltInSetting> candidateBuiltIns = builtInRouted ? builtIns : keywordBuiltIns;
            for (BuiltInSetting builtIn : candidateBuiltIns) {
                if (!seenKeys.add(builtIn.key)) {
                    continue;
                }
                String detail = AssistantCatalog.getBuiltInDetail(builtIn);
                if (cannotAppendDetailBlock(sb, detail)) {
                    break;
                }
                includedKeys.add(builtIn.key);
                hasBuiltIns = true;
            }
        }
        return new CandidateBundle(sb.toString(), includedKeys, hasBuiltIns);
    }

    /**
     * Appends {@code detail} to {@code sb} if it fits within {@link AssistantModel#MAX_DETAIL_CHARS},
     * returning {@code true} if appending it would exceed the limit.
     */
    private static boolean cannotAppendDetailBlock(StringBuilder sb, String detail) {
        if (detail.isEmpty()) {
            return false;
        }
        boolean hasPrevious = sb.length() != 0;
        int extra = hasPrevious ? 2 + detail.length() : detail.length();
        if (hasPrevious && sb.length() + extra > AssistantModel.MAX_DETAIL_CHARS) {
            return true;
        }
        if (hasPrevious) {
            sb.append("\n\n");
        }
        sb.append(detail);
        return false;
    }

    /**
     * Runs on the search thread.
     */
    private Runnable buildModelFallbackResults(
            String query, long reqId, List<BuiltInMatch> builtInMatches) {
        List<KeywordCandidate> scored = AssistantKeywords.scoreKeywordCandidates(host, entries, query);
        if (scored.isEmpty() && builtInMatches.isEmpty() && !AssistantKeywords.hasAppWord(host, query)) {
            return () -> showOffTopic(reqId);
        }
        boolean weakOnly = AssistantKeywords.selectTopKeywords(scored).isEmpty() && !scored.isEmpty();
        List<MatchResult> loose = AssistantKeywords.selectMoreKeywords(
                host, entries, query, scored, weakOnly);
        return () -> renderResults(reqId, Collections.emptyList(), loose, builtInMatches, true);
    }

    /**
     * Runs on the search thread.
     */
    private Runnable buildKeywordResults(String query, long reqId, @Nullable String failure) {
        List<KeywordCandidate> scored = AssistantKeywords.scoreKeywordCandidates(host, entries, query);
        List<MatchResult> top = AssistantKeywords.selectTopKeywords(scored);
        List<BuiltInMatch> builtInMatches =
                toBuiltInMatches(AssistantKeywords.matchBuiltIns(host, builtIns, query));
        boolean weakOnly = top.isEmpty() && !scored.isEmpty();
        if (top.isEmpty() && scored.isEmpty() && builtInMatches.isEmpty()
                && !AssistantKeywords.hasAppWord(host, query)) {
            return () -> {
                Activity activity = host.getActivity();
                if (failure != null && activity != null) {
                    showRows(reqId, Collections.singletonList(Row.view(buildHeader(activity, failure, false))));
                } else {
                    showOffTopic(reqId);
                }
            };
        }
        if (weakOnly) {
            int split = Math.min(AssistantKeywords.MAX_RESULTS, scored.size());
            top = AssistantKeywords.toMatchResults(scored, split, false);
        }
        List<MatchResult> topResults = AssistantKeywords.addLinkedSettings(entries, top);
        List<MatchResult> more = AssistantKeywords.filterOutSeen(topResults,
                AssistantKeywords.selectMoreKeywords(host, entries, query, scored, weakOnly));
        return () -> renderResults(reqId, topResults, more, builtInMatches, false, failure);
    }

    private static List<BuiltInMatch> toBuiltInMatches(List<BuiltInSetting> list) {
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        List<BuiltInMatch> matches = new ArrayList<>(list.size());
        for (BuiltInSetting setting : list) {
            matches.add(new BuiltInMatch(setting, null));
        }
        return matches;
    }

    // endregion

    // region Results

    private void showRows(long reqId, List<Row> rows) {
        BaseSearchViewController controller = host.getSearchController();
        if (controller != null && isCurrent(reqId) && isActive()) {
            loadingLabel = null;
            controller.setAssistantRows(reqId, rows);
        }
    }

    private void showLoading(long reqId, String text) {
        if (!isCurrent(reqId) || !isActive()) {
            return;
        }
        if (loadingLabel != null) {
            loadingLabel.setText(text);
            return;
        }
        Activity activity = host.getActivity();
        BaseSearchViewController controller = host.getSearchController();
        if (activity != null && controller != null) {
            View header = buildHeader(activity, text, true);
            controller.setAssistantRows(reqId, Collections.singletonList(Row.view(header)));
        }
    }

    /**
     * @param ai If a model found the settings, rather than keyword ranking.
     */
    private void renderResults(
            long reqId,
            List<MatchResult> exactMatches,
            List<MatchResult> looseMatches,
            List<BuiltInMatch> builtInMatches,
            boolean ai) {
        renderResults(reqId, exactMatches, looseMatches, builtInMatches, ai, null);
    }

    private void renderResults(
            long reqId,
            List<MatchResult> exactMatches,
            List<MatchResult> looseMatches,
            List<BuiltInMatch> builtInMatches,
            boolean ai,
            @Nullable String failure) {
        Activity activity = host.getActivity();
        if (activity == null) {
            return;
        }
        List<Row> rows = new ArrayList<>();
        if (failure != null) {
            rows.add(Row.view(buildHeader(activity, failure, false)));
        }
        rows.add(Row.view(buildHeader(activity, str(ai
                ? "morphe_settings_assistant_suggestions"
                : "morphe_settings_assistant_best_matches"), false)));
        final boolean onlyLooseMatches = exactMatches.isEmpty() && builtInMatches.isEmpty()
                && !looseMatches.isEmpty();
        if (onlyLooseMatches) {
            // Show the loose matches as the suggestions, instead of a no match banner
            // above settings that may be what the user wants.
            addSettingRows(activity, rows, looseMatches);
            showRows(reqId, rows);
            return;
        }
        if (exactMatches.isEmpty()) {
            if (builtInMatches.isEmpty()) {
                rows.add(Row.view(wrapBanner(
                        buildBannerCard(activity, str("morphe_settings_assistant_no_match")))));
            } else {
                addBuiltInRows(activity, rows, builtInMatches);
            }
        } else {
            addSettingRows(activity, rows, exactMatches);
            addBuiltInRows(activity, rows, builtInMatches);
        }
        if (!looseMatches.isEmpty()) {
            rows.add(Row.view(buildHeader(activity, str("morphe_settings_assistant_more"), false)));
            addSettingRows(activity, rows, looseMatches);
        }
        showRows(reqId, rows);
    }

    private void addSettingRows(Activity activity, List<Row> rows, List<MatchResult> matches) {
        for (MatchResult match : matches) {
            View explanation = match.reason != null && !match.reason.isEmpty()
                    ? buildReasonView(activity, match.reason) : null;
            rows.add(Row.setting(match.entry.searchItem, explanation));
        }
    }

    private void addBuiltInRows(
            Activity activity, List<Row> rows, List<BuiltInMatch> builtInMatches) {
        if (builtInMatches.isEmpty()) {
            return;
        }
        String headerFmt = str("morphe_settings_assistant_builtin_header");
        String header = !headerFmt.isEmpty()
                ? String.format(Locale.getDefault(), headerFmt, host.getAppName())
                : "";
        rows.add(Row.view(buildHeader(activity, header, false)));
        for (BuiltInMatch builtIn : builtInMatches) {
            rows.add(Row.view(buildBuiltInRow(activity, builtIn)));
        }
        rows.add(Row.view(buildBuiltInHelpView(activity)));
    }

    private View buildBuiltInRow(Context context, BuiltInMatch match) {
        BuiltInSetting setting = match.setting;
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPaddingRelative(Dim.dp16, Dim.dp(12), Dim.dp16, Dim.dp(12));
        row.setMinimumHeight(Dim.dp48);
        row.setClickable(true);
        row.setFocusable(true);
        TypedValue selectableBackground = new TypedValue();
        if (context.getTheme().resolveAttribute(
                android.R.attr.selectableItemBackground, selectableBackground, true)) {
            row.setBackgroundResource(selectableBackground.resourceId);
        }
        String openCd = str("morphe_settings_assistant_builtin_open_cd");
        if (!openCd.isEmpty()) {
            row.setContentDescription(String.format(
                    Locale.getDefault(), openCd, setting.title, host.getAppName()));
        }
        row.setOnClickListener(v -> {
            if (setting.open != null) {
                setting.open.run();
            }
        });

        TextView titleView = new TextView(context);
        titleView.setText(setting.title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        setTextColor(titleView, host.getTextColor());
        row.addView(titleView);

        if (!setting.path.isEmpty()) {
            row.addView(buildSubTextView(context, setting.path, Dim.dp2));
        }
        if (!setting.does.isEmpty()) {
            row.addView(buildSubTextView(context, setting.does, Dim.dp2));
        }
        if (match.reason != null && !match.reason.isEmpty()) {
            row.addView(buildSubTextView(context, match.reason, Dim.dp4));
        }
        return row;
    }

    private TextView buildSubTextView(Context context, String text, int topMargin) {
        TextView view = new TextView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = topMargin;
        view.setLayoutParams(params);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        setTextColor(view, host.getSecondaryTextColor());
        return view;
    }

    private View buildBuiltInHelpView(Context context) {
        TextView helpView = new TextView(context);
        helpView.setPaddingRelative(Dim.dp16, Dim.dp4, Dim.dp16, Dim.dp16);
        String helpFmt = str("morphe_settings_assistant_builtin_help");
        helpView.setText(!helpFmt.isEmpty()
                ? String.format(Locale.getDefault(), helpFmt, host.getAppName())
                : "");
        helpView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        setTextColor(helpView, host.getSecondaryTextColor());
        return helpView;
    }

    /**
     * A search with nothing to do with the app shows no AI rows, only the keyword results.
     */
    private void showOffTopic(long reqId) {
        showRows(reqId, Collections.emptyList());
    }

    private View buildHeader(Context context, String text, boolean loading) {
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(Dim.dp16, Dim.dp16, Dim.dp16, Dim.dp4);

        int iconSize = Dim.dp(18);
        ImageView sparkle = new ImageView(context);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconParams.setMarginEnd(Dim.dp8);
        sparkle.setLayoutParams(iconParams);
        sparkle.setImageDrawable(new SparkleDrawable());
        header.addView(sparkle);

        TextView textView = new TextView(context);
        textView.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textView.setText(text);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        textView.setTypeface(textView.getTypeface(), Typeface.BOLD);
        setTextColor(textView, host.getAccentColor());
        header.addView(textView);

        if (loading) {
            loadingLabel = textView;
            int progressSize = Dim.dp(18);
            ProgressBar progress = new ProgressBar(context);
            progress.setLayoutParams(new LinearLayout.LayoutParams(progressSize, progressSize));
            progress.setIndeterminate(true);
            header.addView(progress);
        }
        return header;
    }

    private View buildReasonView(Context context, String reason) {
        TextView reasonView = new TextView(context);
        reasonView.setPaddingRelative(Dim.dp16, 0, Dim.dp16, Dim.dp8);
        reasonView.setText(reason);
        reasonView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        setTextColor(reasonView, host.getSecondaryTextColor());
        return reasonView;
    }

    private LinearLayout buildBannerCard(Context context, @Nullable String titleText) {
        LinearLayout banner = new LinearLayout(context);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setPaddingRelative(Dim.dp16, Dim.dp16, Dim.dp16, Dim.dp16);
        banner.setBackground(SettingsAssistant.buildTintedBackground(host));

        if (titleText != null && !titleText.isEmpty()) {
            TextView titleView = new TextView(context);
            titleView.setText(titleText);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            setTextColor(titleView, host.getTextColor());
            banner.addView(titleView);
        }
        return banner;
    }

    /**
     * List rows ignore margins, so a banner in the results gets its space from a wrapper.
     */
    private static View wrapBanner(View banner) {
        FrameLayout wrapper = new FrameLayout(banner.getContext());
        wrapper.setPaddingRelative(Dim.dp16, Dim.dp8, Dim.dp16, Dim.dp8);
        wrapper.addView(banner);
        return wrapper;
    }

    private static void setTextColor(TextView view, int color) {
        if (color != 0) {
            view.setTextColor(color);
        }
    }

    // endregion
}
