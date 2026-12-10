// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesDialog.java
// Java / Android API 26+ / Data-driven Locket-native bottom-sheet Settings GUI

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Process;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Bottom-sheet modal styled after Locket's {@code AccountManagementSheet}, rendering toggle
 * sections directly from {@link LocketPatchFeature} via {@link LocketTheme} and
 * {@link LocketSheetComponents}.
 */
final class LocketPatchesDialog extends LocketBaseSheetDialog {

    static final String AUTHOR_NAME = "RyuuseiAkira";
    static final String GITHUB_REPO_URL = "https://github.com/RyuuseiAkira/locket-patches";
    static final String GITHUB_REPO_LABEL = "RyuuseiAkira/locket-patches";
    static final String DISCORD_USERNAME = "_4k1ra1310";
    static final String DISCORD_APP_URI = "discord://-/channels/@me";
    static final String KAZEXOR_REPO_URL = "https://github.com/k4z3x0r/kazexor-patches";
    static final String KAZEXOR_REPO_LABEL = "k4z3x0r/kazexor-patches";
    static final String TOIDICAKHIA_REPO_URL = "https://github.com/toidicakhia/morphe-app-patches";
    static final String TOIDICAKHIA_REPO_LABEL = "toidicakhia/morphe-app-patches";

    private static final ExecutorService DIALOG_IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketDialogIO");
        t.setDaemon(true);
        return t;
    });

    private enum FilterCategory {
        ALL("All"),
        TOOLS("Tools"),
        APPEARANCE("Appearance"),
        CAPTIONS("Captions"),
        CAMERA("Camera"),
        PRIVACY("Privacy"),
        SYSTEM("System"),
        MODIFIED("Modified");

        final String label;

        FilterCategory(String label) {
            this.label = label;
        }
    }

    private interface RowGate {
        boolean isAllowed();
    }

    private static final class SearchEntry {
        final View rowView;
        final LocketSheetComponents.OptionGroupViews optionGroup;
        final String primaryText;
        final String subOptionsText;
        final RowGate gate;
        final FilterCategory category;
        final LocketPatchFeature feature;
        final RowGate modifiedCheck;

        SearchEntry(
                View rowView,
                LocketSheetComponents.OptionGroupViews optionGroup,
                String primaryText,
                String subOptionsText,
                RowGate gate,
                FilterCategory category,
                LocketPatchFeature feature,
                RowGate modifiedCheck
        ) {
            this.rowView = rowView;
            this.optionGroup = optionGroup;
            this.primaryText = primaryText;
            this.subOptionsText = subOptionsText;
            this.gate = gate;
            this.category = category;
            this.feature = feature;
            this.modifiedCheck = modifiedCheck;
        }
    }

    private static final class SearchSection {
        final TextView headerView;
        final LinearLayout card;

        SearchSection(TextView headerView, LinearLayout card) {
            this.headerView = headerView;
            this.card = card;
        }
    }

    private static final class SubGroup {
        final View headerView;
        final List<View> rows;

        SubGroup(View headerView, List<View> rows) {
            this.headerView = headerView;
            this.rows = rows;
        }
    }

    private final List<View> pauseAffectedRows = new ArrayList<>();
    private final Map<LocketPatchFeature, LocketSheetComponents.OptionGroupViews> featureOptionGroups =
            new EnumMap<>(LocketPatchFeature.class);
    private final Map<LocketPatchFeature, LocketToggleView> featureToggleViews =
            new EnumMap<>(LocketPatchFeature.class);
    private final Map<LocketPatchOption, LocketToggleView> optionToggleViews =
            new EnumMap<>(LocketPatchOption.class);
    private final Map<LocketPatchOption, TextView> optionValueChips =
            new EnumMap<>(LocketPatchOption.class);
    private final List<SearchEntry> searchEntries = new ArrayList<>();
    private final List<SearchSection> searchSections = new ArrayList<>();
    private final List<SubGroup> subGroups = new ArrayList<>();
    private final Map<FilterCategory, TextView> categoryChips = new EnumMap<>(FilterCategory.class);

    private FilterCategory activeCategory = FilterCategory.ALL;
    private LocketSheetComponents.OptionGroupViews viewfinderIconsOptionGroup;
    private LocketSheetComponents.OptionGroupViews quickActionPillOptionGroup;

    private View restartBanner;
    private View warningBanner;
    private TextView warningBannerLabel;
    private ScrollView contentScrollView;
    private EditText searchInput;
    private TextView searchCountPill;
    private View searchClearBtn;
    private View emptySearchView;
    private TextView emptySearchBtn;
    private TextView legendView;
    private TextView headerPausedPill;
    private TextView logModeChip;
    private TextView rcExplorerSubtitle;
    private TextView clearUnsentSubtitle;
    private TextView friendMuteSubtitle;
    private TextView savedDraftsSubtitle;
    private TextView recipientPresetsSubtitle;
    private TextView recipientPresetsOptionChip;
    private TextView historyFilterSubtitle;
    private TextView historyFilterOptionChip;
    private TextView bookmarksVaultSubtitle;
    private TextView bookmarksVaultOptionChip;
    private TextView bulkSaveSubtitle;
    private TextView chatExportSubtitle;
    private TextView vipAutoSaveSubtitle;
    private TextView spooferStudioSubtitle;
    private TextView musicSpooferSubtitle;
    private TextView customFontImportSubtitle;
    private TextView customCaptionsSubtitle;
    private TextView exportLogSubtitle;
    private View exportLogRow;
    private TextView clearLogsSubtitle;
    private boolean initialFocusSeen;

    LocketPatchesDialog(Activity activity) {
        super(activity, null);
        buildUi();
    }

    @Override
    protected int getTopInsetGapPx() {
        return theme.dp(28);
    }

    @Override
    protected float getEntranceOffsetPx() {
        return theme.dp(64);
    }

    @Override
    protected long getEntranceDurationMs() {
        return 220L;
    }

    @Override
    protected int getSwipeDismissThresholdPx() {
        return theme.dp(110);
    }

    @Override
    protected void onSheetStarted() {
        initialFocusSeen = false;
        refreshStoreSubtitlesAsync();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            if (!initialFocusSeen) {
                initialFocusSeen = true;
                return;
            }
            refreshStoreSubtitlesAsync();
            String historySummary = LocketHistoryFilterDialog.getActiveFilterSummary();
            if (historyFilterSubtitle != null) {
                historyFilterSubtitle.setText(historySummary);
            }
            if (historyFilterOptionChip != null) {
                historyFilterOptionChip.setText(historySummary);
            }
            syncFeatureOptionsUi(LocketPatchFeature.HISTORY_SEARCH_FILTER);
            syncFeatureOptionsUi(LocketPatchFeature.BOOKMARKS_VAULT);
            syncFeatureOptionsUi(LocketPatchFeature.BULK_SAVE_MOMENTS);
            if (spooferStudioSubtitle != null) {
                spooferStudioSubtitle.setText(buildSpooferStudioSubtitle());
            }
            syncFeatureOptionsUi(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
            syncFeatureOptionsUi(LocketPatchFeature.CHAT_EXPORT);
            if (customCaptionsSubtitle != null) {
                customCaptionsSubtitle.setText(buildCustomCaptionsSubtitle());
            }
            syncFeatureOptionsUi(LocketPatchFeature.UNLOCK_OVERLAYS);
            if (rcExplorerSubtitle != null) {
                rcExplorerSubtitle.setText(buildRcExplorerSubtitle());
            }
            if (musicSpooferSubtitle != null) {
                musicSpooferSubtitle.setText(buildMusicSpooferSubtitle());
            }
            syncFeatureOptionsUi(LocketPatchFeature.MUSIC_CAPTION_SPOOFER);
            if (customFontImportSubtitle != null) {
                customFontImportSubtitle.setText(buildCustomFontImportSubtitle());
            }
            if (viewfinderIconsOptionGroup != null) {
                syncViewfinderIconTogglesUi();
            }
            if (quickActionPillOptionGroup != null) {
                syncQuickActionPillTogglesUi();
            }
            if (restartBanner != null && LocketPatchesSettings.isPendingRestart()) {
                restartBanner.setVisibility(View.VISIBLE);
            }
        }
    }

    private void refreshStoreSubtitlesAsync() {
        final Context appCtx = hostActivity != null ? hostActivity.getApplicationContext() : null;
        if (appCtx == null) {
            return;
        }
        final boolean needCustomFont = customFontImportSubtitle != null;
        final boolean needClearLogs = clearLogsSubtitle != null;
        final boolean needDrafts = savedDraftsSubtitle != null;
        final boolean needRecipients = recipientPresetsSubtitle != null || recipientPresetsOptionChip != null;
        final boolean needBookmarks = bookmarksVaultSubtitle != null || bookmarksVaultOptionChip != null;
        final boolean needHistoryFilter = historyFilterSubtitle != null || historyFilterOptionChip != null;
        final boolean needBulk = bulkSaveSubtitle != null;
        final boolean needVip = vipAutoSaveSubtitle != null;
        final boolean needMute = friendMuteSubtitle != null;
        final boolean needUnsent = clearUnsentSubtitle != null;
        if (!needCustomFont && !needClearLogs && !needDrafts && !needRecipients
                && !needBookmarks && !needHistoryFilter && !needBulk
                && !needVip && !needMute && !needUnsent) {
            return;
        }
        DIALOG_IO_EXECUTOR.execute(() -> {
            final String customFontText = needCustomFont ? buildCustomFontImportSubtitle() : null;
            final String clearLogsText = needClearLogs ? buildClearLogsSubtitle() : null;
            if (needDrafts) {
                LocketDraftStore.init(appCtx);
            }
            if (needRecipients) {
                LocketRecipientStore.init(appCtx);
            }
            if (needBookmarks) {
                LocketBookmarksStore.init(appCtx);
            }
            if (needVip) {
                LocketVipStore.init(appCtx);
            }
            if (needMute) {
                LocketFriendMuteStore.init(appCtx);
            }
            if (needUnsent) {
                LocketDeletedMomentsStore.init(appCtx);
            }
            final String draftsText = needDrafts ? buildSavedDraftsSubtitle() : null;
            final String recipientsText = needRecipients ? buildRecipientPresetsSubtitle(appCtx) : null;
            final String recipientsChip = needRecipients ? buildRecipientPresetsChipLabel(appCtx) : null;
            final String bookmarksText = needBookmarks ? buildBookmarksVaultSubtitle(appCtx) : null;
            final String bookmarksChip = needBookmarks ? buildBookmarksVaultChipLabel(appCtx) : null;
            final String historyFilterText = needHistoryFilter ? LocketHistoryFilterDialog.getActiveFilterSummary() : null;
            final String bulkText = needBulk ? buildBulkSaveSubtitle(appCtx) : null;
            final String vipText = needVip ? buildVipAutoSaveSubtitle() : null;
            final String muteText = needMute ? buildFriendMuteSubtitle(appCtx) : null;
            final String unsentText = needUnsent ? buildClearUnsentSubtitle() : null;
            hostActivity.runOnUiThread(() -> {
                if (!isShowing() || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                    return;
                }
                if (customFontText != null && customFontImportSubtitle != null) {
                    customFontImportSubtitle.setText(customFontText);
                }
                if (clearLogsText != null && clearLogsSubtitle != null) {
                    clearLogsSubtitle.setText(clearLogsText);
                }
                if (draftsText != null && savedDraftsSubtitle != null) {
                    savedDraftsSubtitle.setText(draftsText);
                }
                if (recipientsText != null && recipientPresetsSubtitle != null) {
                    recipientPresetsSubtitle.setText(recipientsText);
                }
                if (recipientsChip != null && recipientPresetsOptionChip != null) {
                    recipientPresetsOptionChip.setText(recipientsChip);
                }
                if (bookmarksText != null && bookmarksVaultSubtitle != null) {
                    bookmarksVaultSubtitle.setText(bookmarksText);
                }
                if (bookmarksChip != null && bookmarksVaultOptionChip != null) {
                    bookmarksVaultOptionChip.setText(bookmarksChip);
                }
                if (historyFilterText != null) {
                    if (historyFilterSubtitle != null) {
                        historyFilterSubtitle.setText(historyFilterText);
                    }
                    if (historyFilterOptionChip != null) {
                        historyFilterOptionChip.setText(historyFilterText);
                    }
                }
                if (bulkText != null && bulkSaveSubtitle != null) {
                    bulkSaveSubtitle.setText(bulkText);
                }
                if (vipText != null && vipAutoSaveSubtitle != null) {
                    vipAutoSaveSubtitle.setText(vipText);
                }
                if (muteText != null && friendMuteSubtitle != null) {
                    friendMuteSubtitle.setText(muteText);
                }
                if (unsentText != null && clearUnsentSubtitle != null) {
                    clearUnsentSubtitle.setText(unsentText);
                }
            });
        });
    }

    private void syncFeatureOptionsUi(LocketPatchFeature feature) {
        if (feature == null) {
            return;
        }
        LocketToggleView featureToggle = featureToggleViews.get(feature);
        if (featureToggle != null) {
            featureToggle.setChecked(LocketPatchesSettings.isEnabled(feature), false);
        }
        LocketSheetComponents.OptionGroupViews group = featureOptionGroups.get(feature);
        if (group == null || group.isContentInflated()) {
            List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
            for (LocketPatchOption opt : options) {
                if (opt.type == LocketPatchOption.Type.BOOL) {
                    LocketToggleView toggle = optionToggleViews.get(opt);
                    if (toggle != null) {
                        toggle.setChecked(LocketPatchesSettings.getOptionBoolean(opt), false);
                    }
                } else {
                    TextView chip = optionValueChips.get(opt);
                    if (chip != null) {
                        chip.setText(LocketPatchesSettings.formatOptionValue(opt));
                    }
                }
            }
        }
        if (group != null) {
            group.refreshSummary(formatFeatureOptionGroupSummary(feature));
        }
        updateFeatureOptionRowStates(feature);
    }

    private String formatFeatureOptionGroupSummary(LocketPatchFeature feature) {
        if (feature == LocketPatchFeature.HISTORY_SEARCH_FILTER) {
            return "Search & Filter History";
        }
        if (feature == LocketPatchFeature.BOOKMARKS_VAULT) {
            return "Bookmarks Vault";
        }
        return LocketPatchesSettings.formatFeatureOptionsSummary(feature);
    }

    private void buildUi() {
        pauseAffectedRows.clear();
        featureOptionGroups.clear();
        featureToggleViews.clear();
        optionToggleViews.clear();
        optionValueChips.clear();
        searchEntries.clear();
        searchSections.clear();
        subGroups.clear();
        categoryChips.clear();
        activeCategory = FilterCategory.ALL;
        viewfinderIconsOptionGroup = null;
        quickActionPillOptionGroup = null;
        warningBanner = null;
        warningBannerLabel = null;
        searchCountPill = null;
        emptySearchBtn = null;
        rcExplorerSubtitle = null;
        clearUnsentSubtitle = null;
        friendMuteSubtitle = null;
        savedDraftsSubtitle = null;
        recipientPresetsSubtitle = null;
        recipientPresetsOptionChip = null;
        historyFilterSubtitle = null;
        historyFilterOptionChip = null;
        bookmarksVaultSubtitle = null;
        bookmarksVaultOptionChip = null;
        bulkSaveSubtitle = null;
        chatExportSubtitle = null;
        vipAutoSaveSubtitle = null;
        spooferStudioSubtitle = null;
        customCaptionsSubtitle = null;
        musicSpooferSubtitle = null;
        customFontImportSubtitle = null;
        exportLogSubtitle = null;
        exportLogRow = null;
        clearLogsSubtitle = null;

        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setFocusable(true);
        sheet.setFocusableInTouchMode(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(48);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());
        dragHandle.addView(buildHeader());
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        sheet.addView(buildSearchBar());
        sheet.addView(buildCategoryChipBar());

        restartBanner = buildRestartBanner();
        restartBanner.setVisibility(LocketPatchesSettings.isPendingRestart() ? View.VISIBLE : View.GONE);
        sheet.addView(restartBanner);

        warningBanner = buildWarningBanner();
        warningBanner.setVisibility(View.GONE);
        sheet.addView(warningBanner);

        ScrollView scrollView = new ScrollView(hostActivity);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        this.contentScrollView = scrollView;

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // 1. Tools — positioned FIRST at the top, organized into 4 distinct sub-groups
        LinearLayout toolsCard = ui.buildCard();

        // 1a. Captions & Overlays
        boolean hasUnlockOverlays = LocketPatchesSettings.isApplied(LocketPatchFeature.UNLOCK_OVERLAYS);
        boolean hasWeatherSpoofer = LocketPatchesSettings.isApplied(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
        boolean hasMusicSpoofer = LocketPatchesSettings.isApplied(LocketPatchFeature.MUSIC_CAPTION_SPOOFER);
        boolean hasCustomFont = LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_FONT);
        if (hasUnlockOverlays || hasWeatherSpoofer || hasMusicSpoofer || hasCustomFont) {
            View subHeader = ui.addSubGroupHeader(toolsCard, "CAPTIONS & OVERLAYS");
            List<View> groupRows = new ArrayList<>();
            if (hasUnlockOverlays) {
                customCaptionsSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_text",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Custom caption presets",
                        buildCustomCaptionsSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> LocketCustomCaptionsDialog.show(hostActivity, () -> {
                            if (customCaptionsSubtitle != null) {
                                customCaptionsSubtitle.setText(buildCustomCaptionsSubtitle());
                            }
                            syncFeatureOptionsUi(LocketPatchFeature.UNLOCK_OVERLAYS);
                            if (LocketCaptionPresets.wasLastPushLive()) {
                                Toast.makeText(hostActivity, "Applied live", Toast.LENGTH_SHORT).show();
                            } else {
                                showRestartBanner();
                            }
                        })
                );
                View customCapRow = (View) customCaptionsSubtitle.getParent().getParent();
                groupRows.add(customCapRow);
                registerSearchEntry(
                        customCapRow,
                        null,
                        "tools captions overlays custom caption presets studio gradient emoji cards picker",
                        "",
                        this::isCustomCaptionsLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        () -> !LocketPatchesSettings.getCustomCaptionsSpec().isEmpty()
                );
            }
            if (hasWeatherSpoofer) {
                spooferStudioSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_search",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Weather & Location spoofer",
                        buildSpooferStudioSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> LocketOverlaySpooferDialog.show(hostActivity, () -> {
                            if (spooferStudioSubtitle != null) {
                                spooferStudioSubtitle.setText(buildSpooferStudioSubtitle());
                            }
                            syncFeatureOptionsUi(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
                        })
                );
                View spoofRow = (View) spooferStudioSubtitle.getParent().getParent();
                groupRows.add(spoofRow);
                registerSearchEntry(
                        spoofRow,
                        null,
                        "tools captions overlays weather location spoofer custom city place tokyo paris temperature",
                        "",
                        this::isWeatherSpooferLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            if (hasMusicSpoofer) {
                musicSpooferSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_music_note",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Now Playing Music & Auto-Sync",
                        buildMusicSpooferSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> LocketMusicSpooferDialog.show(hostActivity, () -> {
                            if (musicSpooferSubtitle != null) {
                                musicSpooferSubtitle.setText(buildMusicSpooferSubtitle());
                            }
                            syncFeatureOptionsUi(LocketPatchFeature.MUSIC_CAPTION_SPOOFER);
                        })
                );
                View musicRow = (View) musicSpooferSubtitle.getParent().getParent();
                groupRows.add(musicRow);
                registerSearchEntry(
                        musicRow,
                        null,
                        "tools captions overlays now playing music spoofer auto sync live spotify apple youtube soundcloud song artist",
                        "",
                        () -> LocketPatchesSettings.isApplied(LocketPatchFeature.MUSIC_CAPTION_SPOOFER)
                                && !LocketPatchesSettings.isPaused(),
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            if (hasCustomFont) {
                customFontImportSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_text",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Import custom font (.ttf / .otf)",
                        "Select a .ttf or .otf file from device storage",
                        LocketTheme.COLOR_WHITE,
                        () -> LocketFonts.launchFontFilePicker(hostActivity, () -> {
                            if (customFontImportSubtitle != null) {
                                customFontImportSubtitle.setText(buildCustomFontImportSubtitle());
                            }
                            syncFeatureOptionsUi(LocketPatchFeature.CUSTOM_FONT);
                            showRestartBanner();
                        })
                );
                View fontRow = (View) customFontImportSubtitle.getParent().getParent();
                groupRows.add(fontRow);
                registerSearchEntry(
                        fontRow,
                        null,
                        "tools appearance custom font import ttf otf typeface file",
                        "",
                        () -> LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_FONT)
                                && !LocketPatchesSettings.isPaused(),
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 1b. Moments & Media
        boolean hasMomentDrafts = LocketPatchesSettings.isApplied(LocketPatchFeature.MOMENT_DRAFTS);
        boolean hasRememberRecipients = LocketPatchesSettings.isApplied(LocketPatchFeature.REMEMBER_RECIPIENTS);
        boolean hasBulkSave = LocketPatchesSettings.isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS);
        if (hasMomentDrafts || hasRememberRecipients || hasBulkSave) {
            View subHeader = ui.addSubGroupHeader(toolsCard, "MOMENTS & MEDIA");
            List<View> groupRows = new ArrayList<>();
            if (hasRememberRecipients) {
                recipientPresetsSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_save",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Manage recipient presets",
                        "Create & activate saved friend groups for post-capture auto-select",
                        LocketTheme.COLOR_WHITE,
                        this::openRecipientPresetsDialog
                );
                View presetsRow = (View) recipientPresetsSubtitle.getParent().getParent();
                groupRows.add(presetsRow);
                registerSearchEntry(
                        presetsRow,
                        null,
                        "tools moments media manage recipient presets remember recipients close friends everyone active preset",
                        "",
                        this::isRecipientPresetsLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            if (hasMomentDrafts) {
                savedDraftsSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_save",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Saved drafts",
                        "Manage saved local photo & video drafts",
                        LocketTheme.COLOR_WHITE,
                        () -> LocketDraftDialog.show(
                                hostActivity,
                                () -> {
                                    if (savedDraftsSubtitle != null) {
                                        savedDraftsSubtitle.setText(buildSavedDraftsSubtitle());
                                    }
                                },
                                this::dismiss
                        )
                );
                View draftsRow = (View) savedDraftsSubtitle.getParent().getParent();
                groupRows.add(draftsRow);
                registerSearchEntry(
                        draftsRow,
                        null,
                        "tools moments media saved drafts moment drafts photo video caption local post-capture",
                        "",
                        this::isMomentDraftsLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            if (hasBulkSave) {
                bulkSaveSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_save",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Bulk save moments",
                        "Batch-download moments to DCIM/Locket",
                        LocketTheme.COLOR_WHITE,
                        () -> LocketBulkSaveDialog.show(hostActivity)
                );
                View bulkSaveRow = (View) bulkSaveSubtitle.getParent().getParent();
                groupRows.add(bulkSaveRow);
                registerSearchEntry(
                        bulkSaveRow,
                        null,
                        "tools moments media bulk save moments open bulk moment downloader batch save photos videos dcim gallery",
                        "",
                        this::isBulkSaveLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );

                vipAutoSaveSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_sparkle",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Manage VIP auto-save friends",
                        "Star VIP friends for incoming auto-save",
                        LocketTheme.COLOR_WHITE,
                        () -> LocketVipDialog.show(hostActivity)
                );
                View vipRow = (View) vipAutoSaveSubtitle.getParent().getParent();
                groupRows.add(vipRow);
                registerSearchEntry(
                        vipRow,
                        null,
                        "tools moments media manage vip auto-save friends star archive incoming moments dcim subfolder",
                        "",
                        this::isVipAutoSaveLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 1c. Friends & Chats
        boolean hasHistoryFilter = LocketPatchesSettings.isApplied(LocketPatchFeature.HISTORY_SEARCH_FILTER);
        boolean hasBookmarksVault = LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT);
        boolean hasChatExport = LocketPatchesSettings.isApplied(LocketPatchFeature.CHAT_EXPORT);
        boolean hasFriendMute = LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                || LocketPatchesSettings.isApplied(LocketPatchFeature.FRIEND_NOTIF_MUTE);
        boolean hasAntiUnsend = LocketPatchesSettings.isApplied(LocketPatchFeature.ANTI_UNSEND);
        if (hasHistoryFilter || hasBookmarksVault || hasChatExport || hasFriendMute || hasAntiUnsend) {
            View subHeader = ui.addSubGroupHeader(toolsCard, "FRIENDS & CHATS");
            List<View> groupRows = new ArrayList<>();
            if (hasHistoryFilter) {
                historyFilterSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_search",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Search & Filter History",
                        LocketHistoryFilterDialog.getActiveFilterSummary(),
                        LocketTheme.COLOR_WHITE,
                        this::openHistoryFilterDialog
                );
                View historyFilterRow = (View) historyFilterSubtitle.getParent().getParent();
                groupRows.add(historyFilterRow);
                registerSearchEntry(
                        historyFilterRow,
                        null,
                        "tools friends chats history search filter caption overlay media photo video date range bookmarked",
                        "",
                        this::isHistoryFilterLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            if (hasBookmarksVault) {
                bookmarksVaultSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_heart",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Bookmarks Vault",
                        "Browse offline cached bookmarked moments",
                        LocketTheme.COLOR_WHITE,
                        this::openBookmarksVaultDialog
                );
                View bookmarksVaultRow = (View) bookmarksVaultSubtitle.getParent().getParent();
                groupRows.add(bookmarksVaultRow);
                registerSearchEntry(
                        bookmarksVaultRow,
                        null,
                        "tools friends chats bookmarks vault favorites saved moments offline backup gallery",
                        "",
                        this::isBookmarksVaultLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            if (hasChatExport) {
                chatExportSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_nav_share",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Export chat conversations",
                        "Select 1-on-1 DM and Group Chat threads to export as .txt or .json",
                        LocketTheme.COLOR_WHITE,
                        () -> LocketAppLock.authenticateAction(
                                hostActivity,
                                "Export chat conversations",
                                () -> LocketChatExportDialog.show(hostActivity)
                        )
                );
                View chatExportRow = (View) chatExportSubtitle.getParent().getParent();
                groupRows.add(chatExportRow);
                registerSearchEntry(
                        chatExportRow,
                        null,
                        "tools friends chats export chat conversations dm direct messages group chats txt json unsent",
                        "",
                        this::isChatExportLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            if (hasFriendMute) {
                friendMuteSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_eye_slash",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Manage muted friends",
                        "Mute feed moments or notifications per friend",
                        LocketTheme.COLOR_WHITE,
                        this::openFriendMuteDialog
                );
                View friendMuteRow = (View) friendMuteSubtitle.getParent().getParent();
                groupRows.add(friendMuteRow);
                registerSearchEntry(
                        friendMuteRow,
                        null,
                        "tools friends chats local friend feed mute per-friend notification mute manage muted friends hide silence uid",
                        "",
                        this::isFriendMuteLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            if (hasAntiUnsend) {
                clearUnsentSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_delete",
                        LocketTheme.COLOR_WHITE,
                        LocketTheme.COLOR_WHITE_08,
                        "Clear saved unsent messages",
                        "Manage locally saved unsent messages",
                        LocketTheme.COLOR_WHITE,
                        this::confirmClearSavedUnsent
                );
                View clearUnsentRow = (View) clearUnsentSubtitle.getParent().getParent();
                groupRows.add(clearUnsentRow);
                registerSearchEntry(
                        clearUnsentRow,
                        null,
                        "tools friends chats anti-unsend clear saved unsent messages deleted lockets markers erase disk vault",
                        "",
                        this::isClearUnsentLauncherActive,
                        FilterCategory.TOOLS,
                        null,
                        null
                );
            }
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 1d. Storage & Backup
        {
            View subHeader = ui.addSubGroupHeader(toolsCard, "STORAGE & BACKUP");
            List<View> groupRows = new ArrayList<>();
            TextView backupSubtitle = ui.addActionRow(
                    toolsCard,
                    "ic_save",
                    LocketTheme.COLOR_WHITE,
                    LocketTheme.COLOR_WHITE_08,
                    "Backup & restore settings",
                    "Export or import toggles, options, VIP & muted friends, and Remote Config overrides as JSON",
                    LocketTheme.COLOR_WHITE,
                    () -> {
                        try {
                            new LocketBackupDialog(hostActivity, theme, () -> {
                                dismiss();
                                LocketPatchesEntry.show(hostActivity);
                            }).show();
                        } catch (RuntimeException ex) {
                            LocketPatchesLogger.error("Backup", "Failed to open Backup & restore dialog", ex);
                            Toast.makeText(
                                    hostActivity,
                                    "Unable to open Backup & restore settings",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );
            View backupRow = (View) backupSubtitle.getParent().getParent();
            groupRows.add(backupRow);
            registerSearchEntry(
                    backupRow,
                    null,
                    "tools storage backup restore export import settings json file clipboard share unsent vault friend mutes vip",
                    "",
                    null,
                    FilterCategory.TOOLS,
                    null,
                    null
            );
            TextView cacheManagerSubtitle = ui.addActionRow(
                    toolsCard,
                    "ic_delete",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Manage cache & storage",
                    "Inspect Glide image cache, video cache, and camera temp files with 1-tap safe cleanup",
                    LocketTheme.COLOR_WHITE,
                    () -> LocketCacheDialog.show(hostActivity)
            );
            View cacheRow = (View) cacheManagerSubtitle.getParent().getParent();
            groupRows.add(cacheRow);
            registerSearchEntry(
                    cacheRow,
                    null,
                    "tools storage backup manage cache storage clear clean disk glide temp image video",
                    "",
                    null,
                    FilterCategory.TOOLS,
                    null,
                    null
            );
            subGroups.add(new SubGroup(subHeader, groupRows));
        }
        registerSearchSection(ui.addSection(content, "TOOLS", toolsCard), toolsCard);

        // 2. Master control
        LinearLayout masterCard = ui.buildCard();
        final View[] pauseRowRef = new View[1];
        View pauseRow = ui.addToggleRow(
                masterCard,
                "ic_settings",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Pause all patches",
                "Temporarily restore stock Locket behavior across toggleable patches",
                LocketPatchFeature.ToggleMode.RESTART,
                LocketPatchesSettings.isPaused(),
                checked -> {
                    if (checked && LocketAppLock.isActionAuthRequired(hostActivity)) {
                        LocketToggleView toggle = findToggleView(pauseRowRef[0]);
                        if (toggle != null) {
                            toggle.setChecked(false, false);
                        }
                        LocketAppLock.authenticateAction(
                                hostActivity,
                                "Pause all patches",
                                () -> {
                                    if (toggle != null) {
                                        toggle.setChecked(true, true);
                                    }
                                    LocketPatchesSettings.setPaused(hostActivity, true);
                                    applyPausedVisualState(true);
                                    showRestartBanner();
                                }
                        );
                        return;
                    }
                    LocketPatchesSettings.setPaused(hostActivity, checked);
                    applyPausedVisualState(checked);
                    showRestartBanner();
                },
                null
        );
        pauseRowRef[0] = pauseRow;
        registerSearchEntry(
                pauseRow,
                null,
                "master pause all patches stock restore restart",
                "",
                null,
                FilterCategory.SYSTEM,
                null,
                LocketPatchesSettings::isPaused
        );
        if (LocketPatchesSettings.hasAnyViewfinderIconFeatureApplied()) {
            View vfRow = ui.addToggleRow(
                    masterCard,
                    "ic_photo_camera",
                    LocketTheme.COLOR_WHITE,
                    LocketTheme.COLOR_WHITE_08,
                    "Viewfinder icons",
                    "Show overlay buttons on the camera viewfinder (grid, timer, mic, EV, drafts)",
                    LocketPatchFeature.ToggleMode.LIVE,
                    LocketPatchesSettings.isViewfinderIconsVisible(),
                    checked -> {
                        LocketPatchesSettings.setViewfinderIconsVisible(hostActivity, checked);
                        updateViewfinderIconsGroupState();
                    },
                    null
            );
            pauseAffectedRows.add(vfRow);
            vfRow.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(8));

            final LocketSheetComponents.OptionGroupViews vfGroup = ui.addCollapsibleOptionGroup(
                    masterCard,
                    buildViewfinderIconsSummary()
            );
            viewfinderIconsOptionGroup = vfGroup;
            StringBuilder vfSubKeywords = new StringBuilder();
            appendViewfinderIconKeywords(vfSubKeywords);
            vfGroup.setLazyContentBuilder(() -> inflateViewfinderIconRows(vfGroup));
            updateViewfinderIconsGroupState();
            registerSearchEntry(
                    vfRow,
                    vfGroup,
                    "master viewfinder icons overlay buttons camera grid timer mic microphone ev exposure drafts saved live",
                    vfSubKeywords.toString(),
                    null,
                    FilterCategory.SYSTEM,
                    null,
                    this::isViewfinderIconsModified
            );
        }
        if (LocketPatchesSettings.hasAnyQuickActionPillFeatureApplied()) {
            View pillRow = ui.addToggleRow(
                    masterCard,
                    "ic_sparkle",
                    LocketTheme.COLOR_WHITE,
                    LocketTheme.COLOR_WHITE_08,
                    "Quick-action pill",
                    "Show floating pill on History moments & camera viewfinder (bookmark, search, VIP)",
                    LocketPatchFeature.ToggleMode.LIVE,
                    LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SHOW_MOMENT_ACTION_PILL),
                    checked -> {
                        LocketPatchesSettings.setOptionBoolean(
                                hostActivity, LocketPatchOption.SHOW_MOMENT_ACTION_PILL, checked);
                        updateQuickActionPillGroupState();
                    },
                    null
            );
            pauseAffectedRows.add(pillRow);
            LocketToggleView pillMasterToggle = findToggleView(pillRow);
            if (pillMasterToggle != null) {
                optionToggleViews.put(LocketPatchOption.SHOW_MOMENT_ACTION_PILL, pillMasterToggle);
            }
            pillRow.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(8));

            final LocketSheetComponents.OptionGroupViews pillGroup = ui.addCollapsibleOptionGroup(
                    masterCard,
                    buildQuickActionPillSummary()
            );
            quickActionPillOptionGroup = pillGroup;
            StringBuilder pillSubKeywords = new StringBuilder();
            appendQuickActionPillKeywords(pillSubKeywords);
            pillGroup.setLazyContentBuilder(() -> inflateQuickActionPillRows(pillGroup));
            updateQuickActionPillGroupState();
            registerSearchEntry(
                    pillRow,
                    pillGroup,
                    "master quick action pill icons floating history viewfinder bookmark vault feed search vip live",
                    pillSubKeywords.toString(),
                    null,
                    FilterCategory.SYSTEM,
                    null,
                    this::isQuickActionPillModified
            );
        }
        registerSearchSection(ui.addSection(content, "MASTER", masterCard), masterCard);

        // 3. Data-driven feature sections from LocketPatchFeature registry
        for (LocketPatchFeature.Section section : LocketPatchFeature.Section.values()) {
            LinearLayout card = ui.buildCard();
            for (LocketPatchFeature feature : LocketPatchFeature.values()) {
                if (feature.section != section || !LocketPatchesSettings.isApplied(feature)) {
                    continue;
                }
                int iconTint;
                int iconBg;
                if (!feature.isToggleable()) {
                    iconTint = LocketTheme.COLOR_WHITE_60;
                    iconBg = LocketTheme.COLOR_WHITE_08;
                } else if (feature.goldAccent) {
                    iconTint = LocketTheme.COLOR_GOLD;
                    iconBg = LocketTheme.COLOR_GOLD_TINT;
                } else {
                    iconTint = LocketTheme.COLOR_WHITE;
                    iconBg = LocketTheme.COLOR_WHITE_08;
                }

                final LocketPatchFeature currentFeature = feature;
                final View[] featureRowRef = new View[1];
                LocketSheetComponents.ToggleListener listener = feature.isToggleable()
                        ? checked -> {
                            if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK
                                    && !checked
                                    && LocketAppLock.isActionAuthRequired(hostActivity)) {
                                LocketToggleView toggle = findToggleView(featureRowRef[0]);
                                if (toggle != null) {
                                    toggle.setChecked(true, false);
                                }
                                LocketAppLock.authenticateAction(
                                        hostActivity,
                                        "Disable App & chat lock",
                                        () -> {
                                            if (toggle != null) {
                                                toggle.setChecked(false, true);
                                            }
                                            LocketPatchesSettings.setEnabled(hostActivity, currentFeature, false);
                                            updateFeatureOptionRowStates(currentFeature);
                                        }
                                );
                                return;
                            }
                            LocketPatchesSettings.setEnabled(hostActivity, currentFeature, checked);
                            updateFeatureOptionRowStates(currentFeature);
                            if (currentFeature == LocketPatchFeature.MICROPHONE_AUDIO && checked) {
                                LocketMicrophone.requestIfNeeded(hostActivity);
                            }
                            if (currentFeature == LocketPatchFeature.UNLOCK_OVERLAYS
                                    || currentFeature == LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS) {
                                LocketCaptionPresets.pushLiveOverlayItemsToJs();
                            }
                            if (currentFeature == LocketPatchFeature.LOCAL_FRIEND_MUTE
                                    || currentFeature == LocketPatchFeature.FRIEND_NOTIF_MUTE
                                    || currentFeature == LocketPatchFeature.BULK_SAVE_MOMENTS
                                    || currentFeature == LocketPatchFeature.CHAT_EXPORT
                                    || currentFeature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER
                                    || currentFeature == LocketPatchFeature.MUSIC_CAPTION_SPOOFER
                                    || currentFeature == LocketPatchFeature.UNLOCK_OVERLAYS
                                    || currentFeature == LocketPatchFeature.ANTI_UNSEND
                                    || currentFeature == LocketPatchFeature.REMOTE_CONFIG_EXPLORER
                                    || currentFeature == LocketPatchFeature.MOMENT_DRAFTS
                                    || currentFeature == LocketPatchFeature.HISTORY_SEARCH_FILTER
                                    || currentFeature == LocketPatchFeature.BOOKMARKS_VAULT) {
                                if (currentFeature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER
                                        && spooferStudioSubtitle != null) {
                                    spooferStudioSubtitle.setText(buildSpooferStudioSubtitle());
                                }
                                if (currentFeature == LocketPatchFeature.MUSIC_CAPTION_SPOOFER
                                        && musicSpooferSubtitle != null) {
                                    musicSpooferSubtitle.setText(buildMusicSpooferSubtitle());
                                }
                                if (currentFeature == LocketPatchFeature.HISTORY_SEARCH_FILTER
                                        || currentFeature == LocketPatchFeature.BOOKMARKS_VAULT) {
                                    updateQuickActionPillGroupState();
                                }
                                refreshConditionalActionRows();
                            }
                            if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK) {
                                if (checked && !LocketAppLock.isDeviceSecure(hostActivity)) {
                                    showWarningBanner(
                                            "No device screen lock set — App & chat lock stays bypassed until you add a PIN or biometric"
                                    );
                                } else {
                                    hideWarningBanner();
                                }
                            } else if (currentFeature == LocketPatchFeature.SELFIE_SCREEN_FLASH
                                    && LocketPatchesSettings.isPendingRestart()) {
                                showRestartBanner();
                            }
                        }
                        : null;

                View row = ui.addToggleRow(
                        card,
                        feature.iconDrawable,
                        iconTint,
                        iconBg,
                        feature.title,
                        feature.subtitle,
                        feature.mode,
                        LocketPatchesSettings.isEnabled(feature),
                        listener,
                        this::showRestartBanner
                );
                featureRowRef[0] = row;
                if (feature.isToggleable()) {
                    pauseAffectedRows.add(row);
                    LocketToggleView featureToggle = findToggleView(row);
                    if (featureToggle != null) {
                        featureToggleViews.put(feature, featureToggle);
                    }
                }

                LocketSheetComponents.OptionGroupViews group = null;
                StringBuilder optionKeywords = new StringBuilder();
                List<LocketPatchOption> allOptions = LocketPatchOption.forFeature(feature);
                List<LocketPatchOption> options = new ArrayList<>(allOptions.size());
                for (LocketPatchOption opt : allOptions) {
                    if (!LocketPatchOption.isViewfinderIconQuickToggle(opt)
                            && !LocketPatchOption.isQuickActionPillOption(opt)) {
                        options.add(opt);
                    }
                }
                boolean hasCustomActionTray = currentFeature == LocketPatchFeature.HISTORY_SEARCH_FILTER
                        || currentFeature == LocketPatchFeature.BOOKMARKS_VAULT;
                if (!options.isEmpty() || hasCustomActionTray) {
                    // Tighten parent bottom padding so the nested summary strip groups cleanly with its owner.
                    row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(8));

                    String summaryText = formatFeatureOptionGroupSummary(currentFeature);
                    final LocketSheetComponents.OptionGroupViews createdGroup = ui.addCollapsibleOptionGroup(
                            card,
                            summaryText
                    );
                    group = createdGroup;
                    for (final LocketPatchOption option : options) {
                        optionKeywords.append(' ').append(option.title)
                                .append(' ').append(option.subtitle);
                        for (LocketPatchOption.Preset p : option.presets) {
                            optionKeywords.append(' ').append(p.label).append(' ').append(p.value);
                        }
                    }
                    final List<LocketPatchOption> lazyOptions = options;
                    createdGroup.setLazyContentBuilder(() ->
                            inflateFeatureOptionRows(currentFeature, lazyOptions, createdGroup));
                    featureOptionGroups.put(currentFeature, createdGroup);
                }

                registerSearchEntry(
                        row,
                        group,
                        section.header + " " + feature.title + " " + feature.subtitle + " " + feature.mode.label,
                        optionKeywords.toString(),
                        null,
                        categoryForSection(section),
                        currentFeature,
                        null
                );
            }
            if (card.getChildCount() > 0) {
                registerSearchSection(ui.addSection(content, section.header, card), card);
            }
        }

        // 4. Diagnostics
        LinearLayout diagCard = ui.buildCard();
        logModeChip = ui.addModeChoiceRow(
                diagCard,
                "ic_text",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Diagnostic logging",
                "Turn off bug logs completely or enable detailed runtime traces",
                LocketPatchFeature.ToggleMode.LIVE,
                LocketPatchesSettings.getLogMode().label,
                () -> LocketOptionPickerDialog.forLogMode(
                        hostActivity,
                        theme,
                        this::refreshLoggingUi
                ).show()
        );
        registerSearchEntry(
                (View) logModeChip.getParent(),
                null,
                "diagnostics diagnostic logging bug logs detailed runtime traces live",
                "",
                null,
                FilterCategory.SYSTEM,
                null,
                () -> LocketPatchesSettings.getLogMode() != LocketPatchesLogger.LogMode.STANDARD
        );
        exportLogSubtitle = ui.addActionRow(
                diagCard,
                "ic_nav_share",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Export log",
                buildExportLogSubtitle(),
                LocketTheme.COLOR_WHITE,
                () -> LocketPatchesLogger.exportLog(hostActivity)
        );
        exportLogRow = (View) exportLogSubtitle.getParent().getParent();
        registerSearchEntry(exportLogRow, null, "diagnostics export log share crash history logcat", "");
        clearLogsSubtitle = ui.addActionRow(
                diagCard,
                "ic_delete",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Clear saved logs",
                "Tap to erase local diagnostic history",
                LocketTheme.COLOR_WHITE,
                this::clearSavedLogs
        );
        registerSearchEntry(
                (View) clearLogsSubtitle.getParent().getParent(),
                null,
                "diagnostics clear saved logs erase diagnostic history",
                ""
        );
        TextView copyDebugSubtitle = ui.addActionRow(
                diagCard,
                "ic_copy",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Copy debug info",
                "Copy Locket version, patch version, and toggle states for issue reports",
                LocketTheme.COLOR_WHITE,
                this::copyDebugInfo
        );
        registerSearchEntry(
                (View) copyDebugSubtitle.getParent().getParent(),
                null,
                "diagnostics copy debug info version toggle states issue reports",
                ""
        );
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.REMOTE_CONFIG_EXPLORER)) {
            rcExplorerSubtitle = ui.addActionRow(
                    diagCard,
                    "ic_admin_panel_settings",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Remote Config explorer",
                    buildRcExplorerSubtitle(),
                    LocketTheme.COLOR_WHITE,
                    () -> new LocketRemoteConfigDialog(
                            hostActivity,
                            theme,
                            () -> {
                                if (rcExplorerSubtitle != null) {
                                    rcExplorerSubtitle.setText(buildRcExplorerSubtitle());
                                }
                                showRestartBanner();
                            }
                    ).show()
            );
            View rcRow = (View) rcExplorerSubtitle.getParent().getParent();
            registerSearchEntry(
                    rcRow,
                    null,
                    "diagnostics remote config explorer firebase override keys",
                    "",
                    this::isRcExplorerLauncherActive,
                    FilterCategory.SYSTEM,
                    null,
                    () -> LocketRemoteConfigStore.getOverrideCount() > 0
            );
        }
        registerSearchSection(ui.addSection(content, "DIAGNOSTICS", diagCard), diagCard);
        refreshLoggingUi();

        // 5. Actions
        LinearLayout actionsCard = ui.buildCard();
        TextView restartSubtitle = ui.addActionRow(
                actionsCard,
                "ic_refresh",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Restart Locket",
                "Apply pending JS toggle changes immediately",
                LocketTheme.COLOR_GOLD,
                this::restartApp
        );
        registerSearchEntry(
                (View) restartSubtitle.getParent().getParent(),
                null,
                "actions restart locket apply pending toggle changes",
                ""
        );
        TextView resetSubtitle = ui.addActionRow(
                actionsCard,
                "ic_close_v2",
                LocketTheme.COLOR_DANGER,
                LocketTheme.COLOR_DANGER_TINT,
                "Reset to defaults",
                "Restore all switches and options back to their default state",
                LocketTheme.COLOR_DANGER,
                () -> ui.showConfirmSheet(
                        hostActivity,
                        "Reset all settings?",
                        "This restores all switches and custom options back to their default values.",
                        "Reset",
                        true,
                        "Cancel",
                        () -> LocketAppLock.authenticateAction(
                                hostActivity,
                                "Reset to defaults",
                                () -> {
                                    Activity active = LocketPatchesEntry.getCurrentActivity();
                                    Activity target = (active != null && !active.isFinishing() && !active.isDestroyed())
                                            ? active
                                            : hostActivity;
                                    LocketPatchesSettings.resetToDefaults(target != null ? target : getContext());
                                    dismiss();
                                    if (target != null && !target.isFinishing() && !target.isDestroyed()) {
                                        LocketPatchesEntry.show(target);
                                    }
                                }
                        )
                )
        );
        registerSearchEntry(
                (View) resetSubtitle.getParent().getParent(),
                null,
                "actions reset to defaults restore switches options default",
                ""
        );
        registerSearchSection(ui.addSection(content, "ACTIONS", actionsCard), actionsCard);

        // 6. Credits — Featured main-author spotlight + quieter community GPL-3.0 attributions
        LinearLayout creditsCard = ui.buildCard();
        View authorSpotlight = ui.addAuthorSpotlightCard(
                creditsCard,
                "A",
                AUTHOR_NAME,
                "AUTHOR",
                "Creator & Lead Maintainer · Akira Patches",
                GITHUB_REPO_LABEL + " · GPL-3.0",
                LocketBrandIcons.buildGitHubDrawable(LocketTheme.COLOR_GOLD),
                "GitHub",
                () -> openExternalUrl(GITHUB_REPO_URL, "GitHub URL"),
                () -> copyTextWithToast("Akira Patches GitHub", GITHUB_REPO_URL, "Copied GitHub URL"),
                LocketBrandIcons.buildDiscordDrawable(LocketTheme.COLOR_WHITE),
                "@" + DISCORD_USERNAME,
                this::copyAndOpenDiscord,
                () -> copyTextWithToast(
                        "Discord username",
                        DISCORD_USERNAME,
                        "Copied Discord username: " + DISCORD_USERNAME
                )
        );
        registerSearchEntry(
                authorSpotlight,
                null,
                "credits about author lead developer maintainer ryuuseiakira akira github repo repository source code releases issues contact discord username " + DISCORD_USERNAME + " 4k1ra1310 locket-patches",
                "",
                null,
                null,
                null,
                null
        );

        View communityHeader = ui.addSubGroupHeader(creditsCard, "COMMUNITY & ATTRIBUTIONS");
        List<View> communityRows = new ArrayList<>();
        View kazexorRow = ui.addCompactCreditRow(
                creditsCard,
                LocketBrandIcons.buildGitHubDrawable(LocketTheme.COLOR_WHITE_60),
                KAZEXOR_REPO_LABEL,
                "Community Locket patches, hardening & research (GPL-3.0)",
                "ic_chevron_right",
                () -> openExternalUrl(KAZEXOR_REPO_URL, KAZEXOR_REPO_LABEL),
                () -> copyTextWithToast(KAZEXOR_REPO_LABEL, KAZEXOR_REPO_URL, "Copied " + KAZEXOR_REPO_LABEL + " URL")
        );
        communityRows.add(kazexorRow);
        registerSearchEntry(
                kazexorRow,
                null,
                "credits community attributions kazexor k4z3x0r toidicakhia morphe-app-patches github gpl hardening",
                "",
                null,
                null,
                null,
                null
        );
        View toidicakhiaRow = ui.addCompactCreditRow(
                creditsCard,
                LocketBrandIcons.buildGitHubDrawable(LocketTheme.COLOR_WHITE_60),
                TOIDICAKHIA_REPO_LABEL,
                "Keep Deleted Lockets, Music & Holiday Captions, Gold Colour, Custom Font, Mic, 10 MiB video & @username research (GPL-3.0)",
                "ic_chevron_right",
                () -> openExternalUrl(TOIDICAKHIA_REPO_URL, TOIDICAKHIA_REPO_LABEL),
                () -> copyTextWithToast(
                        TOIDICAKHIA_REPO_LABEL,
                        TOIDICAKHIA_REPO_URL,
                        "Copied " + TOIDICAKHIA_REPO_LABEL + " URL"
                )
        );
        communityRows.add(toidicakhiaRow);
        registerSearchEntry(
                toidicakhiaRow,
                null,
                "credits community attributions kazexor k4z3x0r toidicakhia morphe-app-patches github gpl mic video 10mib username fhd zsl deleted lockets holiday music caption gold color custom font",
                "",
                null,
                null,
                null,
                null
        );
        subGroups.add(new SubGroup(communityHeader, communityRows));
        registerSearchSection(ui.addSection(content, "CREDITS", creditsCard), creditsCard);

        applyPausedVisualState(LocketPatchesSettings.isPaused());
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.APP_CHAT_LOCK)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.APP_CHAT_LOCK)
                && !LocketAppLock.isDeviceSecure(hostActivity)) {
            showWarningBanner(
                    "No device screen lock set — App & chat lock stays bypassed until you add a PIN or biometric"
            );
        }

        emptySearchView = buildEmptySearchState();
        emptySearchView.setVisibility(View.GONE);
        content.addView(emptySearchView);

        TextView legend = new TextView(hostActivity);
        legend.setText("LIVE = instant  •  RESTART = tap Restart  •  PATCH-TIME = baked into APK");
        legend.setTextColor(LocketTheme.COLOR_WHITE_50);
        legend.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        legend.setTypeface(theme.fontMedium);
        legend.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams legendLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        legendLp.topMargin = theme.dp(18);
        legend.setLayoutParams(legendLp);
        this.legendView = legend;
        content.addView(legend);

        TextView footer = new TextView(hostActivity);
        footer.setText(
                "Akira Patches v" + BuildConfig.BUNDLE_VERSION
                        + "  •  Locket " + LocketPatchesSettings.getLocketVersion(hostActivity)
                        + "  •  " + LocketPatchesSettings.getAppliedPatchCount()
                        + " patches"
        );
        footer.setTextColor(LocketTheme.COLOR_WHITE_50);
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTypeface(theme.fontSemibold);
        footer.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = theme.dp(6);
        footer.setLayoutParams(footerLp);
        content.addView(footer);

        scrollView.addView(content);
        sheet.addView(scrollView);
        backdrop.addView(sheet);
        setContentView(backdrop);
        backdrop.requestApplyInsets();
    }

    private View buildSearchBar() {
        LinearLayout bar = new LinearLayout(hostActivity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(theme.dp(48));
        bar.setPadding(theme.dp(12), 0, theme.dp(2), 0);
        final GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(LocketTheme.COLOR_CARD_BG);
        barBg.setCornerRadius(theme.dp(14));
        barBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        bar.setBackground(barBg);

        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.leftMargin = theme.dp(16);
        barLp.rightMargin = theme.dp(16);
        barLp.bottomMargin = theme.dp(8);
        bar.setLayoutParams(barLp);

        final ImageView searchIcon = ui.buildTintedIcon("ic_search", LocketTheme.COLOR_WHITE_50, theme.dp(16));
        if (searchIcon != null) {
            searchIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(theme.dp(16), theme.dp(16));
            iconLp.rightMargin = theme.dp(10);
            searchIcon.setLayoutParams(iconLp);
            bar.addView(searchIcon);
        }

        final EditText input = new EditText(hostActivity);
        input.setHint("Search patches, options, or actions...");
        input.setContentDescription("Search patches and options");
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setTypeface(theme.fontMedium);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setPadding(0, theme.dp(10), theme.dp(6), theme.dp(10));
        input.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        input.setOnFocusChangeListener((v, hasFocus) -> {
            barBg.setStroke(theme.dp(1), hasFocus ? LocketTheme.COLOR_GOLD_STROKE : LocketTheme.COLOR_WHITE_08);
            if (searchIcon != null) {
                Drawable d = searchIcon.getDrawable();
                if (d != null) {
                    d.mutate().setColorFilter(
                            hasFocus ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_50,
                            PorterDuff.Mode.SRC_IN
                    );
                }
            }
        });
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                hideSoftKeyboard(v);
                return true;
            }
            return false;
        });
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applySearchFilter(s == null ? "" : s.toString());
            }
        });
        this.searchInput = input;
        bar.addView(input);

        TextView countPill = new TextView(hostActivity);
        countPill.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        countPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        countPill.setTypeface(theme.fontBold);
        countPill.setPadding(theme.dp(8), theme.dp(3), theme.dp(8), theme.dp(3));
        GradientDrawable countBg = new GradientDrawable();
        countBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        countBg.setCornerRadius(theme.dp(9));
        countBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        countPill.setBackground(countBg);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.rightMargin = theme.dp(6);
        countPill.setLayoutParams(countLp);
        countPill.setVisibility(View.GONE);
        this.searchCountPill = countPill;
        bar.addView(countPill);

        View clearBtn = ui.buildIconTouchButton(
                "ic_close_v2",
                LocketTheme.COLOR_WHITE_60,
                LocketTheme.COLOR_WHITE_08,
                theme.dp(24),
                theme.dp(11),
                "Clear search",
                () -> clearSearch(true)
        );
        clearBtn.setVisibility(View.GONE);
        this.searchClearBtn = clearBtn;
        bar.addView(clearBtn);

        return bar;
    }

    private View buildCategoryChipBar() {
        HorizontalScrollView hsv = new HorizontalScrollView(hostActivity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setClipToPadding(false);
        hsv.setPadding(theme.dp(16), 0, theme.dp(16), 0);
        LinearLayout.LayoutParams hsvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hsvLp.bottomMargin = theme.dp(10);
        hsv.setLayoutParams(hsvLp);

        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        for (final FilterCategory category : FilterCategory.values()) {
            TextView chip = new TextView(hostActivity);
            chip.setText(category.label);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumHeight(theme.dp(38));
            chip.setPadding(theme.dp(14), theme.dp(8), theme.dp(14), theme.dp(8));
            chip.setContentDescription("Filter by " + category.label);
            chip.setClickable(true);
            chip.setFocusable(true);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = theme.dp(8);
            chip.setLayoutParams(clp);
            chip.setOnClickListener(v -> {
                if (activeCategory != category) {
                    activeCategory = category;
                    refreshCategoryChipStyles();
                    String q = (searchInput != null && searchInput.getText() != null)
                            ? searchInput.getText().toString()
                            : "";
                    applySearchFilter(q, true);
                }
            });
            categoryChips.put(category, chip);
            row.addView(chip);
        }
        refreshCategoryChipStyles();
        hsv.addView(row);
        return hsv;
    }

    private void refreshCategoryChipStyles() {
        for (Map.Entry<FilterCategory, TextView> e : categoryChips.entrySet()) {
            boolean selected = e.getKey() == activeCategory;
            TextView chip = e.getValue();
            chip.setSelected(selected);
            chip.setTextColor(selected ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_60);
            chip.setTypeface(selected ? theme.fontBold : theme.fontSemibold);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(selected ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_CARD_BG);
            bg.setCornerRadius(theme.dp(18));
            bg.setStroke(theme.dp(1), selected ? LocketTheme.COLOR_GOLD_STROKE : LocketTheme.COLOR_WHITE_08);
            chip.setBackground(bg);
        }
    }

    private static FilterCategory categoryForSection(LocketPatchFeature.Section section) {
        if (section == null) {
            return FilterCategory.SYSTEM;
        }
        switch (section) {
            case APPEARANCE:
                return FilterCategory.APPEARANCE;
            case CAPTIONS:
                return FilterCategory.CAPTIONS;
            case CAMERA_MEDIA:
                return FilterCategory.CAMERA;
            case FEED_PRIVACY:
                return FilterCategory.PRIVACY;
            case WIDGETS_SYSTEM:
            default:
                return FilterCategory.SYSTEM;
        }
    }

    private static boolean isFeatureModified(LocketPatchFeature feature) {
        if (feature == null) {
            return false;
        }
        if (feature.isToggleable()
                && LocketPatchesSettings.isEnabled(feature) != feature.defaultEnabled) {
            return true;
        }
        List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
        for (LocketPatchOption opt : options) {
            if (LocketPatchOption.isQuickActionPillOption(opt)) {
                continue;
            }
            if (LocketPatchesSettings.isOptionModified(opt)) {
                return true;
            }
        }
        return false;
    }

    private boolean isViewfinderIconsModified() {
        if (!LocketPatchesSettings.isViewfinderIconsVisible()) {
            return true;
        }
        LocketPatchOption[] iconOpts = {
                LocketPatchOption.GRID_QUICK_TOGGLE,
                LocketPatchOption.TIMER_QUICK_TOGGLE,
                LocketPatchOption.MIC_QUICK_TOGGLE,
                LocketPatchOption.EXPOSURE_QUICK_TOGGLE,
                LocketPatchOption.DRAFTS_QUICK_TOGGLE,
        };
        for (LocketPatchOption opt : iconOpts) {
            if (LocketPatchesSettings.isOptionModified(opt)) {
                return true;
            }
        }
        return false;
    }

    private View buildWarningBanner() {
        LinearLayout banner = new LinearLayout(hostActivity);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF261910);
        bg.setCornerRadius(theme.dp(16));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        banner.setBackground(bg);
        banner.setPadding(theme.dp(14), theme.dp(6), theme.dp(4), theme.dp(6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        banner.setLayoutParams(lp);

        TextView label = new TextView(hostActivity);
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        label.setTypeface(theme.fontMedium);
        label.setLineSpacing(theme.dp(2), 1.0f);
        label.setPadding(0, theme.dp(4), theme.dp(8), theme.dp(4));
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        this.warningBannerLabel = label;
        banner.addView(label);

        View dismissBtn = ui.buildCloseButton("Dismiss warning", this::hideWarningBanner);
        banner.addView(dismissBtn);

        return banner;
    }

    private void showWarningBanner(String message) {
        if (warningBannerLabel != null && message != null) {
            warningBannerLabel.setText(message);
        }
        if (warningBanner != null) {
            warningBanner.setVisibility(View.VISIBLE);
        }
    }

    private void hideWarningBanner() {
        if (warningBanner != null) {
            warningBanner.setVisibility(View.GONE);
        }
    }

    private View buildEmptySearchState() {
        LinearLayout card = ui.buildCard();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        card.setPadding(theme.dp(20), theme.dp(26), theme.dp(20), theme.dp(24));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(14);
        card.setLayoutParams(lp);

        View badge = ui.buildIconBadge(
                "ic_search", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(42), theme.dp(20));
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(42), theme.dp(42));
        badgeLp.bottomMargin = theme.dp(12);
        badge.setLayoutParams(badgeLp);
        card.addView(badge);

        TextView title = new TextView(hostActivity);
        title.setText("No matching settings");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);

        TextView subtitle = new TextView(hostActivity);
        subtitle.setText("Try searching for another feature, option, or category");
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setGravity(Gravity.CENTER_HORIZONTAL);
        subtitle.setPadding(0, theme.dp(4), 0, theme.dp(14));
        card.addView(subtitle);

        TextView clearBtn = new TextView(hostActivity);
        clearBtn.setText("Clear search");
        clearBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        clearBtn.setTypeface(theme.fontBold);
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setMinimumHeight(theme.dp(48));
        clearBtn.setPadding(theme.dp(20), theme.dp(12), theme.dp(20), theme.dp(12));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(20));
        clearBtn.setBackground(btnBg);
        clearBtn.setOnClickListener(v -> {
            activeCategory = FilterCategory.ALL;
            refreshCategoryChipStyles();
            clearSearch(true);
            applySearchFilter("", true);
        });
        this.emptySearchBtn = clearBtn;
        card.addView(clearBtn);

        return card;
    }

    private void registerSearchEntry(
            View rowView,
            LocketSheetComponents.OptionGroupViews optionGroup,
            String primaryText,
            String subOptionsText
    ) {
        registerSearchEntry(
                rowView, optionGroup, primaryText, subOptionsText, null, FilterCategory.SYSTEM, null, null);
    }

    private void registerSearchEntry(
            View rowView,
            LocketSheetComponents.OptionGroupViews optionGroup,
            String primaryText,
            String subOptionsText,
            RowGate gate,
            FilterCategory category,
            LocketPatchFeature feature,
            RowGate modifiedCheck
    ) {
        if (rowView == null) {
            return;
        }
        String normPrimary = normalizeForSearch(primaryText);
        String normSub = normalizeForSearch(subOptionsText);
        searchEntries.add(new SearchEntry(
                rowView, optionGroup, normPrimary, normSub, gate, category, feature, modifiedCheck));
    }

    private void registerSearchSection(TextView headerView, LinearLayout card) {
        if (headerView != null && card != null) {
            searchSections.add(new SearchSection(headerView, card));
        }
    }

    private void clearSearch(boolean dismissKeyboard) {
        if (searchInput != null) {
            searchInput.setText("");
            searchInput.clearFocus();
            if (dismissKeyboard) {
                hideSoftKeyboard(searchInput);
            }
        }
        if (sheetContainer != null) {
            sheetContainer.requestFocus();
        }
    }

    private void hideSoftKeyboard(View view) {
        try {
            InputMethodManager imm = (InputMethodManager) hostActivity
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && view != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (RuntimeException ignored) {
            // Soft keyboard unavailable.
        }
    }

    private void refreshConditionalActionRows() {
        String currentQuery = (searchInput != null && searchInput.getText() != null)
                ? searchInput.getText().toString()
                : "";
        applySearchFilter(currentQuery, false);
    }

    private void applySearchFilter(String rawQuery) {
        applySearchFilter(rawQuery, true);
    }

    private void applySearchFilter(String rawQuery, boolean resetScroll) {
        String trimmed = normalizeForSearch(rawQuery);
        boolean queryActive = !trimmed.isEmpty();
        boolean categoryActive = activeCategory != FilterCategory.ALL;
        boolean filtering = queryActive || categoryActive;
        if (searchClearBtn != null) {
            searchClearBtn.setVisibility(queryActive ? View.VISIBLE : View.GONE);
        }

        String[] tokens = tokenizeQuery(trimmed);
        int visibleCount = 0;

        for (SearchEntry entry : searchEntries) {
            if (entry.gate != null && !entry.gate.isAllowed()) {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
                continue;
            }
            boolean matchesCategory;
            if (!categoryActive) {
                matchesCategory = true;
            } else if (activeCategory == FilterCategory.MODIFIED) {
                matchesCategory = (entry.feature != null && isFeatureModified(entry.feature))
                        || (entry.modifiedCheck != null && entry.modifiedCheck.isAllowed());
            } else {
                matchesCategory = entry.category == activeCategory;
            }
            if (!matchesCategory) {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
                continue;
            }
            if (!queryActive) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(true);
                }
                visibleCount++;
                continue;
            }
            boolean matchesCombined = matchesAllTokens(entry.primaryText, entry.subOptionsText, tokens);
            if (matchesCombined) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    boolean expandForSubOption = !entry.subOptionsText.isEmpty()
                            && matchesAnyToken(entry.subOptionsText, tokens);
                    entry.optionGroup.setGroupVisible(true);
                    entry.optionGroup.setSearchExpanded(expandForSubOption);
                }
                visibleCount++;
            } else {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
            }
        }

        for (SubGroup sg : subGroups) {
            boolean anyRowVisible = false;
            for (View row : sg.rows) {
                if (row != null && row.getVisibility() == View.VISIBLE) {
                    anyRowVisible = true;
                    break;
                }
            }
            sg.headerView.setVisibility(anyRowVisible ? View.VISIBLE : View.GONE);
        }

        for (SearchSection section : searchSections) {
            boolean hasVisible = ui.syncCardDividers(section.card);
            int vis = hasVisible ? View.VISIBLE : View.GONE;
            section.headerView.setVisibility(vis);
            section.card.setVisibility(vis);
        }

        if (searchCountPill != null) {
            if (filtering) {
                searchCountPill.setText(visibleCount == 1 ? "1 match" : (visibleCount + " matches"));
                searchCountPill.setVisibility(View.VISIBLE);
            } else {
                searchCountPill.setVisibility(View.GONE);
            }
        }
        if (emptySearchBtn != null) {
            emptySearchBtn.setText(queryActive ? "Clear search" : "Show all");
        }
        if (emptySearchView != null) {
            emptySearchView.setVisibility(filtering && visibleCount == 0 ? View.VISIBLE : View.GONE);
        }
        if (legendView != null) {
            legendView.setVisibility(filtering ? View.GONE : View.VISIBLE);
        }
        if (resetScroll && contentScrollView != null) {
            contentScrollView.scrollTo(0, 0);
        }
    }

    /**
     * Normalizes text to lowercase ASCII with diacritics stripped (NFD decomposition + {@code đ}/{@code Đ}
     * mapped to {@code d}, {@code ×} to {@code x}, en/em dashes to {@code -}, collapsed whitespace runs,
     * and trimmed) for forgiving search matching.
     */
    static String normalizeForSearch(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String lower = input.toLowerCase(Locale.US)
                .replace('\u0111', 'd')
                .replace('\u00D7', 'x')
                .replace('\u2013', '-')
                .replace('\u2014', '-');
        String nfd = Normalizer.normalize(lower, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(nfd.length());
        boolean prevSpace = true;
        for (int i = 0; i < nfd.length(); i++) {
            char c = nfd.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) {
                continue;
            }
            if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                if (!prevSpace) {
                    out.append(' ');
                    prevSpace = true;
                }
            } else {
                out.append(c);
                prevSpace = false;
            }
        }
        int len = out.length();
        if (len > 0 && out.charAt(len - 1) == ' ') {
            out.setLength(len - 1);
        }
        return out.toString();
    }

    /** Pure multi-token search matcher shared with deterministic JVM unit tests. */
    static String[] tokenizeQuery(String normalizedQuery) {
        if (normalizedQuery == null) {
            return new String[0];
        }
        String trimmed = normalizedQuery.trim();
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        return trimmed.split("\\s+");
    }

    static boolean matchesAllTokens(String primaryText, String subOptionsText, String[] tokens) {
        if (tokens == null || tokens.length == 0) {
            return true;
        }
        String p = primaryText == null ? "" : primaryText;
        String s = subOptionsText == null ? "" : subOptionsText;
        for (String token : tokens) {
            if (!token.isEmpty() && !p.contains(token) && !s.contains(token)) {
                return false;
            }
        }
        return true;
    }

    static boolean matchesAnyToken(String text, String[] tokens) {
        if (text == null || text.isEmpty() || tokens == null || tokens.length == 0) {
            return false;
        }
        for (String token : tokens) {
            if (!token.isEmpty() && text.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(6), theme.dp(8), theme.dp(10));

        View logoBadge = ui.buildIconBadge(
                "ic_locket_logomark", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(34), theme.dp(19));
        logoBadge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(theme.dp(34), theme.dp(34));
        logoLp.rightMargin = theme.dp(12);
        logoBadge.setLayoutParams(logoLp);
        header.addView(logoBadge);

        TextView title = new TextView(hostActivity);
        title.setText("Akira Patches");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        headerPausedPill = ui.buildPill(
                "PAUSED",
                LocketTheme.COLOR_GOLD_TINT,
                LocketTheme.COLOR_GOLD
        );
        LinearLayout.LayoutParams pausedLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pausedLp.rightMargin = theme.dp(4);
        headerPausedPill.setLayoutParams(pausedLp);
        headerPausedPill.setVisibility(LocketPatchesSettings.isPaused() ? View.VISIBLE : View.GONE);
        header.addView(headerPausedPill);

        View closeBtn = ui.buildCloseButton("Close Akira Patches", this::dismiss);
        header.addView(closeBtn);

        return header;
    }

    private View buildRestartBanner() {
        LinearLayout banner = new LinearLayout(hostActivity);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_GOLD_BANNER);
        bg.setCornerRadius(theme.dp(16));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        banner.setBackground(bg);
        banner.setPadding(theme.dp(14), theme.dp(8), theme.dp(10), theme.dp(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        banner.setLayoutParams(lp);

        TextView label = new TextView(hostActivity);
        label.setText("Restart Locket to apply changes");
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(label);

        TextView btn = new TextView(hostActivity);
        btn.setText("Restart");
        btn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(theme.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(44));
        btn.setPadding(theme.dp(16), theme.dp(11), theme.dp(16), theme.dp(11));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(20));
        btn.setBackground(btnBg);
        btn.setOnClickListener(v -> restartApp());
        banner.addView(btn);

        return banner;
    }

    private static LocketToggleView findToggleView(View row) {
        if (row instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) row;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View child = vg.getChildAt(i);
                if (child instanceof LocketToggleView) {
                    return (LocketToggleView) child;
                }
            }
        }
        return null;
    }

    private void showRestartBanner() {
        LocketPatchesSettings.markPendingRestart();
        if (restartBanner != null) {
            restartBanner.setVisibility(View.VISIBLE);
        }
    }

    private void applyPausedVisualState(boolean paused) {
        if (headerPausedPill != null) {
            headerPausedPill.setVisibility(paused ? View.VISIBLE : View.GONE);
        }
        float targetAlpha = paused ? 0.45f : 1.0f;
        for (View row : pauseAffectedRows) {
            row.setAlpha(targetAlpha);
        }
        for (LocketPatchFeature feature : featureOptionGroups.keySet()) {
            updateFeatureOptionRowStates(feature);
        }
        updateViewfinderIconsGroupState();
        updateQuickActionPillGroupState();
        refreshConditionalActionRows();
    }

    private void inflateFeatureOptionRows(
            final LocketPatchFeature currentFeature,
            final List<LocketPatchOption> options,
            final LocketSheetComponents.OptionGroupViews createdGroup
    ) {
        for (final LocketPatchOption option : options) {
            final boolean liveOverlayOption = option == LocketPatchOption.CUSTOM_CAPTION_PRESETS
                    || option == LocketPatchOption.INCLUDE_POLL_CAPTION
                    || option == LocketPatchOption.INCLUDE_STREAK_CAPTION
                    || option == LocketPatchOption.INCLUDE_STAR_SIGN_CAPTION;
            Runnable restartHook = option.isLive()
                    ? null
                    : (liveOverlayOption
                            ? () -> {
                                if (!LocketCaptionPresets.wasLastPushLive()) {
                                    showRestartBanner();
                                }
                            }
                            : this::showRestartBanner);
            if (option.type == LocketPatchOption.Type.BOOL) {
                final View[] optRowRef = new View[1];
                View optRow = ui.addOptionToggleRow(
                        createdGroup.trayContainer,
                        option.title,
                        option.subtitle,
                        LocketPatchesSettings.getOptionBoolean(option),
                        checked -> {
                            if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK
                                    && LocketAppLock.isActionAuthRequired(hostActivity)) {
                                LocketToggleView toggle = findToggleView(optRowRef[0]);
                                if (toggle != null) {
                                    toggle.setChecked(!checked, false);
                                }
                                LocketAppLock.authenticateAction(
                                        hostActivity,
                                        "Modify App & chat lock",
                                        () -> {
                                            if (toggle != null) {
                                                toggle.setChecked(checked, true);
                                            }
                                            LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                                            createdGroup.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                                        }
                                );
                                return;
                            }
                            LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                            if (liveOverlayOption) {
                                LocketCaptionPresets.pushLiveOverlayItemsToJs();
                            }
                            if (option == LocketPatchOption.MUSIC_AUTO_SYNC_LIVE
                                    && musicSpooferSubtitle != null) {
                                musicSpooferSubtitle.setText(buildMusicSpooferSubtitle());
                            }
                            createdGroup.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                        },
                        restartHook
                );
                optRowRef[0] = optRow;
                LocketToggleView optToggle = findToggleView(optRow);
                if (optToggle != null) {
                    optionToggleViews.put(option, optToggle);
                }
            } else {
                final TextView[] chipRef = new TextView[1];
                boolean isEmoji = option.type == LocketPatchOption.Type.EMOJI_TEXT;
                Runnable openPicker = () -> new LocketOptionPickerDialog(
                        hostActivity,
                        theme,
                        option,
                        () -> {
                            if (chipRef[0] != null) {
                                chipRef[0].setText(LocketPatchesSettings.formatOptionValue(option));
                            }
                            createdGroup.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                            if (currentFeature == LocketPatchFeature.ANTI_UNSEND && clearUnsentSubtitle != null) {
                                clearUnsentSubtitle.setText(buildClearUnsentSubtitle());
                            }
                            if (restartHook != null) {
                                restartHook.run();
                            }
                        }
                ).show();
                TextView chip = ui.addOptionValueRow(
                        createdGroup.trayContainer,
                        option.title,
                        LocketPatchesSettings.formatOptionValue(option),
                        isEmoji,
                        () -> {
                            if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK
                                    && LocketAppLock.isActionAuthRequired(hostActivity)) {
                                LocketAppLock.authenticateAction(
                                        hostActivity,
                                        "Modify App & chat lock",
                                        openPicker
                                );
                                return;
                            }
                            openPicker.run();
                        }
                );
                chipRef[0] = chip;
                if (chip != null) {
                    optionValueChips.put(option, chip);
                }
            }
        }
        if (currentFeature == LocketPatchFeature.REMEMBER_RECIPIENTS) {
            recipientPresetsOptionChip = ui.addOptionValueRow(
                    createdGroup.trayContainer,
                    "Manage recipient presets",
                    "Manage",
                    false,
                    this::openRecipientPresetsDialog
            );
        } else if (currentFeature == LocketPatchFeature.HISTORY_SEARCH_FILTER) {
            historyFilterOptionChip = ui.addOptionValueRow(
                    createdGroup.trayContainer,
                    "Search & Filter History",
                    LocketHistoryFilterDialog.getActiveFilterSummary(),
                    false,
                    this::openHistoryFilterDialog
            );
        } else if (currentFeature == LocketPatchFeature.BOOKMARKS_VAULT) {
            bookmarksVaultOptionChip = ui.addOptionValueRow(
                    createdGroup.trayContainer,
                    "Bookmarks Vault",
                    "Open",
                    false,
                    this::openBookmarksVaultDialog
            );
            refreshStoreSubtitlesAsync();
        }
    }

    private void appendViewfinderIconKeywords(StringBuilder keywords) {
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)) {
            appendOptionKeywords(keywords, "Grid button", LocketPatchOption.GRID_QUICK_TOGGLE);
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)) {
            appendOptionKeywords(keywords, "Self-timer button", LocketPatchOption.TIMER_QUICK_TOGGLE);
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)) {
            appendOptionKeywords(keywords, "Microphone button", LocketPatchOption.MIC_QUICK_TOGGLE);
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)) {
            appendOptionKeywords(keywords, "Exposure (EV) button", LocketPatchOption.EXPOSURE_QUICK_TOGGLE);
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MOMENT_DRAFTS)) {
            appendOptionKeywords(keywords, "Saved drafts button", LocketPatchOption.DRAFTS_QUICK_TOGGLE);
        }
    }

    private static void appendOptionKeywords(StringBuilder keywords, String label, LocketPatchOption option) {
        keywords.append(' ').append(label)
                .append(' ').append(option.title)
                .append(' ').append(option.subtitle);
    }

    private void inflateViewfinderIconRows(final LocketSheetComponents.OptionGroupViews vfGroup) {
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)) {
            addViewfinderIconToggleRow(vfGroup, LocketPatchOption.GRID_QUICK_TOGGLE, "Grid button");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)) {
            addViewfinderIconToggleRow(vfGroup, LocketPatchOption.TIMER_QUICK_TOGGLE, "Self-timer button");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)) {
            addViewfinderIconToggleRow(vfGroup, LocketPatchOption.MIC_QUICK_TOGGLE, "Microphone button");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)) {
            addViewfinderIconToggleRow(vfGroup, LocketPatchOption.EXPOSURE_QUICK_TOGGLE, "Exposure (EV) button");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MOMENT_DRAFTS)) {
            addViewfinderIconToggleRow(vfGroup, LocketPatchOption.DRAFTS_QUICK_TOGGLE, "Saved drafts button");
        }
    }

    private void addViewfinderIconToggleRow(
            final LocketSheetComponents.OptionGroupViews group,
            final LocketPatchOption option,
            String label
    ) {
        View optRow = ui.addOptionToggleRow(
                group.trayContainer,
                label,
                option.subtitle,
                LocketPatchesSettings.getOptionBoolean(option),
                checked -> {
                    LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                    group.refreshSummary(buildViewfinderIconsSummary());
                },
                null
        );
        LocketToggleView optToggle = findToggleView(optRow);
        if (optToggle != null) {
            optionToggleViews.put(option, optToggle);
        }
    }

    private void syncViewfinderIconTogglesUi() {
        if (viewfinderIconsOptionGroup == null || viewfinderIconsOptionGroup.isContentInflated()) {
            LocketPatchOption[] iconOpts = {
                    LocketPatchOption.GRID_QUICK_TOGGLE,
                    LocketPatchOption.TIMER_QUICK_TOGGLE,
                    LocketPatchOption.MIC_QUICK_TOGGLE,
                    LocketPatchOption.EXPOSURE_QUICK_TOGGLE,
                    LocketPatchOption.DRAFTS_QUICK_TOGGLE,
            };
            for (LocketPatchOption opt : iconOpts) {
                LocketToggleView toggle = optionToggleViews.get(opt);
                if (toggle != null) {
                    toggle.setChecked(LocketPatchesSettings.getOptionBoolean(opt), false);
                }
            }
        }
        if (viewfinderIconsOptionGroup != null) {
            viewfinderIconsOptionGroup.refreshSummary(buildViewfinderIconsSummary());
        }
    }

    private void updateViewfinderIconsGroupState() {
        if (viewfinderIconsOptionGroup == null) {
            return;
        }
        boolean active = !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isViewfinderIconsVisible();
        viewfinderIconsOptionGroup.setActive(active);
    }

    private String buildViewfinderIconsSummary() {
        StringBuilder sb = new StringBuilder(48);
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.GRID_QUICK_TOGGLE)) {
            sb.append("Grid");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.TIMER_QUICK_TOGGLE)) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("Timer");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.MIC_QUICK_TOGGLE)) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("Mic");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.EXPOSURE_QUICK_TOGGLE)) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("EV");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MOMENT_DRAFTS)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.DRAFTS_QUICK_TOGGLE)) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("Drafts");
        }
        return sb.length() > 0 ? sb.toString() : "All buttons hidden";
    }

    private boolean isQuickActionPillModified() {
        LocketPatchOption[] pillOpts = {
                LocketPatchOption.SHOW_MOMENT_ACTION_PILL,
                LocketPatchOption.PILL_SHOW_BOOKMARK_ICON,
                LocketPatchOption.PILL_SHOW_SEARCH_ICON,
                LocketPatchOption.PILL_SHOW_VIP_ICON,
        };
        for (LocketPatchOption opt : pillOpts) {
            if (LocketPatchesSettings.isOptionModified(opt)) {
                return true;
            }
        }
        return false;
    }

    private void appendQuickActionPillKeywords(StringBuilder keywords) {
        appendOptionKeywords(keywords, "Quick-action pill", LocketPatchOption.SHOW_MOMENT_ACTION_PILL);
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)) {
            appendOptionKeywords(keywords, "Bookmark button", LocketPatchOption.PILL_SHOW_BOOKMARK_ICON);
            appendOptionKeywords(keywords, "Add to VIP button", LocketPatchOption.PILL_SHOW_VIP_ICON);
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.HISTORY_SEARCH_FILTER)) {
            appendOptionKeywords(keywords, "Search button", LocketPatchOption.PILL_SHOW_SEARCH_ICON);
        }
    }

    private void inflateQuickActionPillRows(final LocketSheetComponents.OptionGroupViews pillGroup) {
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)) {
            addQuickActionPillToggleRow(pillGroup, LocketPatchOption.PILL_SHOW_BOOKMARK_ICON, "Bookmark button");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.HISTORY_SEARCH_FILTER)) {
            addQuickActionPillToggleRow(pillGroup, LocketPatchOption.PILL_SHOW_SEARCH_ICON, "Search button");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)) {
            addQuickActionPillToggleRow(pillGroup, LocketPatchOption.PILL_SHOW_VIP_ICON, "Add to VIP button");
        }
    }

    private void addQuickActionPillToggleRow(
            final LocketSheetComponents.OptionGroupViews group,
            final LocketPatchOption option,
            String label
    ) {
        View optRow = ui.addOptionToggleRow(
                group.trayContainer,
                label,
                option.subtitle,
                LocketPatchesSettings.getOptionBoolean(option),
                checked -> {
                    LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                    group.refreshSummary(buildQuickActionPillSummary());
                },
                null
        );
        LocketToggleView optToggle = findToggleView(optRow);
        if (optToggle != null) {
            optionToggleViews.put(option, optToggle);
        }
    }

    private void syncQuickActionPillTogglesUi() {
        LocketToggleView masterToggle = optionToggleViews.get(LocketPatchOption.SHOW_MOMENT_ACTION_PILL);
        if (masterToggle != null) {
            masterToggle.setChecked(
                    LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SHOW_MOMENT_ACTION_PILL),
                    false
            );
        }
        if (quickActionPillOptionGroup == null || quickActionPillOptionGroup.isContentInflated()) {
            LocketPatchOption[] pillOpts = {
                    LocketPatchOption.PILL_SHOW_BOOKMARK_ICON,
                    LocketPatchOption.PILL_SHOW_SEARCH_ICON,
                    LocketPatchOption.PILL_SHOW_VIP_ICON,
            };
            for (LocketPatchOption opt : pillOpts) {
                LocketToggleView toggle = optionToggleViews.get(opt);
                if (toggle != null) {
                    toggle.setChecked(LocketPatchesSettings.getOptionBoolean(opt), false);
                }
            }
        }
        if (quickActionPillOptionGroup != null) {
            quickActionPillOptionGroup.refreshSummary(buildQuickActionPillSummary());
        }
        updateQuickActionPillGroupState();
    }

    private void updateQuickActionPillGroupState() {
        if (quickActionPillOptionGroup == null) {
            return;
        }
        boolean active = !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.BOOKMARKS_VAULT)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SHOW_MOMENT_ACTION_PILL);
        quickActionPillOptionGroup.setActive(active);
    }

    private String buildQuickActionPillSummary() {
        StringBuilder sb = new StringBuilder(32);
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.PILL_SHOW_BOOKMARK_ICON)) {
            sb.append("Bookmark");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.HISTORY_SEARCH_FILTER)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.PILL_SHOW_SEARCH_ICON)) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("Search");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.PILL_SHOW_VIP_ICON)) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("VIP");
        }
        return sb.length() > 0 ? sb.toString() : "All buttons hidden";
    }

    private boolean isFriendMuteLauncherActive() {
        return (LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_FRIEND_MUTE))
                || (LocketPatchesSettings.isApplied(LocketPatchFeature.FRIEND_NOTIF_MUTE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.FRIEND_NOTIF_MUTE));
    }

    private boolean isBulkSaveLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BULK_SAVE_MOMENTS);
    }

    private boolean isMomentDraftsLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.MOMENT_DRAFTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.MOMENT_DRAFTS);
    }

    private boolean isRecipientPresetsLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.REMEMBER_RECIPIENTS)
                && !LocketPatchesSettings.isPaused();
    }

    private boolean isHistoryFilterLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.HISTORY_SEARCH_FILTER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.HISTORY_SEARCH_FILTER);
    }

    private boolean isBookmarksVaultLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BOOKMARKS_VAULT);
    }

    private String buildBookmarksVaultSubtitle(Context ctx) {
        int count = LocketBookmarksStore.getCount(ctx);
        if (count == 0) {
            return "No bookmarked moments yet — bookmark any moment from History";
        }
        return count == 1
                ? "1 saved moment cached offline"
                : count + " saved moments cached offline";
    }

    private String buildBookmarksVaultChipLabel(Context ctx) {
        int count = LocketBookmarksStore.getCount(ctx);
        return count > 0 ? (count + " saved") : "Open";
    }

    private void openHistoryFilterDialog() {
        LocketHistoryFilterDialog.show(hostActivity, () -> {
            String summary = LocketHistoryFilterDialog.getActiveFilterSummary();
            if (historyFilterSubtitle != null) {
                historyFilterSubtitle.setText(summary);
            }
            if (historyFilterOptionChip != null) {
                historyFilterOptionChip.setText(summary);
            }
            refreshStoreSubtitlesAsync();
        });
    }

    private void openBookmarksVaultDialog() {
        LocketBookmarksDialog.show(hostActivity, this::refreshStoreSubtitlesAsync);
    }

    private void openRecipientPresetsDialog() {
        LocketRecipientPresetsDialog.show(hostActivity, () -> {
            if (recipientPresetsSubtitle != null) {
                recipientPresetsSubtitle.setText(buildRecipientPresetsSubtitle(hostActivity));
            }
            if (recipientPresetsOptionChip != null) {
                recipientPresetsOptionChip.setText(buildRecipientPresetsChipLabel(hostActivity));
            }
        });
    }

    private String buildRecipientPresetsSubtitle(Context ctx) {
        int count = LocketRecipientStore.listPresets(ctx).size();
        String active = LocketRecipientStore.getActivePresetName(ctx);
        if (count == 0) {
            return "No presets saved yet — tap to create one";
        }
        String base = count + (count == 1 ? " preset" : " presets");
        return active.isEmpty()
                ? (base + " — tap to select or edit")
                : (base + " \u00B7 Active: " + active);
    }

    private String buildRecipientPresetsChipLabel(Context ctx) {
        String active = LocketRecipientStore.getActivePresetName(ctx);
        if (!active.isEmpty()) {
            return active;
        }
        int count = LocketRecipientStore.listPresets(ctx).size();
        return count > 0 ? (count + " saved") : "Manage";
    }

    private boolean isChatExportLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.CHAT_EXPORT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CHAT_EXPORT);
    }

    private boolean isWeatherSpooferLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)
                && !LocketPatchesSettings.isPaused();
    }

    private boolean isVipAutoSaveLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BULK_SAVE_MOMENTS);
    }

    private boolean isCustomCaptionsLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.UNLOCK_OVERLAYS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.UNLOCK_OVERLAYS);
    }

    private boolean isClearUnsentLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.ANTI_UNSEND)
                && LocketPatchesSettings.isActive(LocketPatchFeature.ANTI_UNSEND);
    }

    private boolean isRcExplorerLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.REMOTE_CONFIG_EXPLORER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.REMOTE_CONFIG_EXPLORER);
    }

    private String buildCustomCaptionsSubtitle() {
        int userCount = LocketCaptionPresets.parseCustomCards(
                LocketPatchesSettings.getCustomCaptionsSpec()).size();
        int patchCount = LocketCaptionPresets.parseCustomCards(
                LocketCaptionPresets.getPatchCustomPresets()).size();
        if (userCount <= 0 && patchCount <= 0) {
            return "Design 2/3-stop gradient caption cards (up to 16) \u00B7 applies live";
        }
        if (patchCount <= 0) {
            return userCount + (userCount == 1 ? " custom card" : " custom cards")
                    + " \u00B7 applies live";
        }
        if (userCount <= 0) {
            return patchCount + (patchCount == 1 ? " patch-time card" : " patch-time cards")
                    + " \u00B7 applies live";
        }
        return userCount + (userCount == 1 ? " custom card" : " custom cards")
                + " + " + patchCount + " patch-time \u00B7 applies live";
    }

    private String buildSpooferStudioSubtitle() {
        String loc = LocketPatchesSettings.getExtraString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME, "Tokyo");
        if (loc == null || loc.trim().isEmpty()) {
            loc = "Tokyo";
        }
        boolean enabled = LocketPatchesSettings.isEnabled(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
        return (enabled ? "ON" : "OFF") + " \u00B7 " + loc
                + (enabled ? " — tap to toggle or edit" : " — tap to enable or edit");
    }

    private String buildMusicSpooferSubtitle() {
        String title = LocketPatchesSettings.getExtraString(LocketMusicSpooferDialog.PREF_MUSIC_TITLE, "").trim();
        boolean enabled = LocketPatchesSettings.isEnabled(LocketPatchFeature.MUSIC_CAPTION_SPOOFER);
        boolean autoSync = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.MUSIC_AUTO_SYNC_LIVE);
        String state = enabled ? "LIVE" : "OFF";
        if (autoSync) {
            boolean granted = LocketMediaListenerService.isPermissionGranted(hostActivity);
            if (!granted) {
                return state + " \u00B7 Auto-sync ready (tap to grant Notification Access)";
            }
            String live = LocketLiveMusicReader.getCurrentLivePreviewLabel(hostActivity);
            if (!live.isEmpty()) {
                return state + " \u00B7 Auto-sync: " + live;
            }
            return state + " \u00B7 Auto-sync YT Music / Spotify" + (title.isEmpty() ? "" : " + custom fallback");
        }
        if (title.isEmpty()) {
            return state + " \u00B7 No custom track set — tap to configure";
        }
        return state + " \u00B7 " + title + " — tap to edit";
    }

    private String buildCustomFontImportSubtitle() {
        return LocketFonts.hasCustomImportedFont()
                ? "Custom font file imported — tap to replace"
                : "Select a .ttf or .otf file from device storage";
    }

    private String buildVipAutoSaveSubtitle() {
        int vips = LocketVipStore.getVipCount();
        int saved = LocketVipStore.getSavedVipCount();
        return vips + (vips == 1 ? " VIP friend" : " VIP friends")
                + " · " + saved + (saved == 1 ? " moment archived" : " moments archived");
    }

    private String buildFriendMuteSubtitle() {
        return buildFriendMuteSubtitle(hostActivity);
    }

    private String buildFriendMuteSubtitle(Context ctx) {
        int feedCount = LocketFriendMuteStore.getFeedMutedCount(ctx);
        int notifCount = LocketFriendMuteStore.getNotifMutedCount(ctx);
        if (feedCount == 0 && notifCount == 0) {
            return "No friends muted — tap to mute feed moments or notifications";
        }
        return feedCount + " feed muted · " + notifCount + " notif muted — tap to manage";
    }

    private void openFriendMuteDialog() {
        final int prevFeedCount = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
        final String prevFeedSnapshot = LocketFriendMuteStore.buildFeedMutedUidsStartupJson();
        LocketFriendMuteDialog.show(hostActivity, () -> {
            if (friendMuteSubtitle != null) {
                friendMuteSubtitle.setText(buildFriendMuteSubtitle());
            }
            int newFeedCount = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
            String newFeedSnapshot = LocketFriendMuteStore.buildFeedMutedUidsStartupJson();
            boolean feedChanged = newFeedCount != prevFeedCount
                    || !String.valueOf(prevFeedSnapshot).equals(String.valueOf(newFeedSnapshot));
            if (LocketPatchesSettings.isPendingRestart()
                    || (feedChanged
                    && LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_FRIEND_MUTE))) {
                showRestartBanner();
            }
        });
    }

    private String buildBulkSaveSubtitle() {
        return buildBulkSaveSubtitle(hostActivity);
    }

    private String buildBulkSaveSubtitle(Context ctx) {
        int saved = LocketBulkSaveManager.getSavedCount(ctx);
        if (saved <= 0) {
            return "No moments saved yet — tap to batch-download to DCIM/Locket";
        }
        return saved + (saved == 1 ? " saved moment" : " saved moments")
                + " in ledger — tap to batch-download";
    }

    private String buildSavedDraftsSubtitle() {
        int count = LocketDraftStore.getDraftCount();
        if (count <= 0) {
            return "No saved drafts yet — tap DRAFT after capturing a moment";
        }
        return count + (count == 1 ? " draft saved" : " drafts saved")
                + " (" + count + " / " + LocketDraftStore.MAX_DRAFTS + ") — tap to open";
    }

    private void updateFeatureOptionRowStates(LocketPatchFeature feature) {
        LocketSheetComponents.OptionGroupViews group = featureOptionGroups.get(feature);
        if (group == null) {
            return;
        }
        // Default-OFF features with sub-options stay interactive while unpaused so users can
        // configure details before arming the parent toggle.
        boolean active = !feature.isToggleable()
                || (!LocketPatchesSettings.isPaused()
                && (!feature.defaultEnabled || LocketPatchesSettings.isEnabled(feature)));
        group.setActive(active);
    }

    private String buildClearUnsentSubtitle() {
        LocketUnsentStore.Stats stats = LocketUnsentStore.getStats();
        int deletedLockets = LocketDeletedMomentsStore.getCount();
        if (stats.unsentCount == 0 && stats.cachedCount == 0 && deletedLockets == 0) {
            return "No saved unsent messages or deleted Locket markers on disk";
        }
        StringBuilder sb = new StringBuilder();
        if (stats.unsentCount > 0 || stats.cachedCount > 0) {
            String sizeStr;
            if (stats.fileBytes < 1024L) {
                sizeStr = stats.fileBytes + " B";
            } else {
                sizeStr = String.format(Locale.US, "%.1f KB", stats.fileBytes / 1024.0);
            }
            sb.append(stats.unsentCount).append(" unsent");
            if (stats.convCount > 0) {
                sb.append(" across ").append(stats.convCount)
                        .append(stats.convCount == 1 ? " chat" : " chats");
            }
            if (stats.cachedCount > 0) {
                sb.append(" \u00B7 ").append(stats.cachedCount).append(" cached");
            }
            sb.append(" (").append(sizeStr).append(')');
        }
        if (deletedLockets > 0) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append(deletedLockets)
                    .append(deletedLockets == 1 ? " deleted Locket" : " deleted Lockets");
        }
        sb.append(" \u2014 tap to erase");
        return sb.toString();
    }

    private void confirmClearSavedUnsent() {
        LocketUnsentStore.Stats stats = LocketUnsentStore.getStats();
        int deletedLockets = LocketDeletedMomentsStore.getCount();
        if (stats.unsentCount == 0 && stats.cachedCount == 0 && deletedLockets == 0) {
            Toast.makeText(
                    hostActivity,
                    "No saved unsent messages or deleted Locket markers to clear",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        ui.showConfirmSheet(
                hostActivity,
                "Clear saved unsent messages?",
                "This erases all locally saved 1-on-1 DM unsent messages, vault cache, and deleted Locket badge markers from disk. Group chat history is unaffected.",
                "Clear",
                true,
                "Cancel",
                () -> {
                    LocketUnsentStore.clearAll();
                    LocketDeletedMomentsStore.clearAll();
                    if (clearUnsentSubtitle != null) {
                        clearUnsentSubtitle.setText(buildClearUnsentSubtitle());
                    }
                    showRestartBanner();
                    Toast.makeText(
                            hostActivity,
                            "Cleared saved unsent messages & deleted Locket markers",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );
    }

    private String buildRcExplorerSubtitle() {
        int count = LocketRemoteConfigStore.getOverrideCount();
        if (count == 0) {
            return "Browse & override live Firebase Remote Config keys";
        }
        return count + (count == 1 ? " active override" : " active overrides")
                + " — tap to browse or edit";
    }

    private String buildExportLogSubtitle() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (mode == LocketPatchesLogger.LogMode.OFF) {
            return "Enable diagnostic logging above to record & export logs";
        }
        if (mode == LocketPatchesLogger.LogMode.DETAILED) {
            return "Save & share verbose hook, bridge, video & crash traces";
        }
        return "Save & share diagnostic log, toggle states, crash history, and recent logcat";
    }

    private String buildClearLogsSubtitle() {
        if (LocketPatchesSettings.getLogMode() == LocketPatchesLogger.LogMode.OFF) {
            return "Logging disabled — no bug logs stored";
        }
        return LocketPatchesLogger.formatSavedLogSize() + " — erase local diagnostic history";
    }

    private void refreshLoggingUi() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (logModeChip != null) {
            logModeChip.setText(mode.label);
        }
        if (exportLogSubtitle != null) {
            exportLogSubtitle.setText(buildExportLogSubtitle());
        }
        if (exportLogRow != null) {
            exportLogRow.setAlpha(mode == LocketPatchesLogger.LogMode.OFF ? 0.45f : 1.0f);
        }
        if (clearLogsSubtitle != null) {
            clearLogsSubtitle.setText(buildClearLogsSubtitle());
        }
    }

    private void clearSavedLogs() {
        LocketPatchesLogger.clearLogs(() -> hostActivity.runOnUiThread(() -> {
            if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                return;
            }
            if (clearLogsSubtitle != null) {
                clearLogsSubtitle.setText(buildClearLogsSubtitle());
            }
            Toast.makeText(hostActivity, "Cleared saved logs", Toast.LENGTH_SHORT).show();
        }));
    }

    private void copyDebugInfo() {
        copyTextWithToast(
                "Akira Patches Debug Info",
                LocketPatchesSettings.buildDebugSummary(hostActivity),
                "Copied debug info"
        );
    }

    private void copyTextWithToast(String clipLabel, String text, String toastMessage) {
        try {
            ClipboardManager clipboard = (ClipboardManager) hostActivity
                    .getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText(clipLabel, text));
                if (toastMessage != null && !toastMessage.isEmpty()) {
                    Toast.makeText(hostActivity, toastMessage, Toast.LENGTH_SHORT).show();
                }
            }
        } catch (RuntimeException ignored) {
            // Clipboard unavailable in restricted context.
        }
    }

    private void openExternalUrl(String url, String fallbackLabel) {
        try {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            hostActivity.startActivity(viewIntent);
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("Dialog", "Unable to open external URL (" + url + "): " + ex.getMessage());
            copyTextWithToast(fallbackLabel, url, "No browser found — copied " + fallbackLabel);
        }
    }

    private void copyAndOpenDiscord() {
        copyTextWithToast(
                "Discord username",
                DISCORD_USERNAME,
                "Copied Discord username: " + DISCORD_USERNAME
        );
        try {
            Intent discordIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(DISCORD_APP_URI));
            hostActivity.startActivity(discordIntent);
        } catch (RuntimeException ignored) {
            // Discord app not installed; username is already on the clipboard with a toast confirmation.
        }
    }

    private void restartApp() {
        LocketPatchesLogger.info("Dialog", "User triggered Restart Locket");
        LocketPatchesSettings.clearPendingRestart();
        dismiss();
        Intent launch = hostActivity.getPackageManager()
                .getLaunchIntentForPackage(hostActivity.getPackageName());
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            hostActivity.startActivity(launch);
        }
        hostActivity.finishAffinity();
        LocketPatchesSettings.flushPendingWritesSync();
        Process.killProcess(Process.myPid());
    }
}
