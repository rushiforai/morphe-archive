// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBulkSaveDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for batch Moment downloading to DCIM/Locket

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Bottom sheet launched from {@link LocketPatchesDialog} under {@code BULK_SAVE_MOMENTS},
 * providing Moment index sync, scope filtering, deduplication toggle, live progress bar,
 * and clean cancellation.
 */
@SuppressWarnings("unused")
public final class LocketBulkSaveDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;

    private View backdropView;
    private View sheetContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    private TextView headerSummaryView;
    private TextView indexStatsView;
    private TextView friendTargetRowLabel;
    private View friendTargetRowContainer;
    private LinearLayout scopeChipsContainer;
    private TextView savedLedgerSubtitle;
    private ProgressBar progressBar;
    private TextView progressStatusView;
    private TextView primaryActionBtn;

    private TextView tabDownloadBtn;
    private TextView tabSearchBtn;
    private LinearLayout downloadModeContainer;
    private LinearLayout searchModeContainer;
    private EditText searchInput;
    private LinearLayout mediaFilterContainer;
    private TextView searchSummaryView;
    private LinearLayout searchResultsContainer;
    private boolean searchModeActive;
    private LocketBulkSaveManager.MediaFilter selectedMediaFilter = LocketBulkSaveManager.MediaFilter.ALL;
    private String currentSearchQuery = "";

    private LocketBulkSaveManager.Scope selectedScope = LocketBulkSaveManager.Scope.ALL;
    private String selectedFriendUid = "";
    private boolean skipAlreadySaved = true;

    private int totalLoadedCount;
    private int myMomentsCount;
    private int friendsMomentsCount;
    private List<String> availableAuthorUids = new ArrayList<>();
    private LocketBulkSaveManager.ProgressListener progressListener;

    public static void show(Activity hostActivity) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        new LocketBulkSaveDialog(hostActivity, new LocketTheme(hostActivity)).show();
    }

    public LocketBulkSaveDialog(Activity hostActivity, LocketTheme theme) {
        super(hostActivity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = hostActivity;
        this.theme = theme != null ? theme : new LocketTheme(hostActivity);
        this.ui = new LocketSheetComponents(this.theme);
        setCanceledOnTouchOutside(true);
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException t) {
            LocketLifecycle.unregisterDialog(this);
            LocketPatchesLogger.warn("Dialog", "LocketBulkSaveDialog show failed: " + t.getClass().getSimpleName());
        }
    }

    @Override
    public void dismiss() {
        LocketBulkSaveManager.clearProgressListenerIfMatches(progressListener);
        LocketLifecycle.unregisterDialog(this);
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(theme.buildSheetBackground());
        sheet.setClickable(true);
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        LinearLayout dragRegion = new LinearLayout(hostActivity);
        dragRegion.setOrientation(LinearLayout.VERTICAL);
        dragRegion.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dragRegion.addView(ui.buildGrabber());
        dragRegion.addView(buildHeader());
        attachSwipeToDismiss(dragRegion);
        sheet.addView(dragRegion);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(24));

        // 1. Loaded Moments Summary + Hint Card
        LinearLayout indexCard = ui.buildCard();
        indexCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        indexCard.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));

        indexStatsView = new TextView(hostActivity);
        indexStatsView.setText("Syncing loaded moments from memory...");
        indexStatsView.setTextColor(LocketTheme.COLOR_WHITE);
        indexStatsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        indexStatsView.setTypeface(theme.fontSemibold);
        indexCard.addView(indexStatsView);

        TextView hintView = new TextView(hostActivity);
        hintView.setText("Scroll History first to load older moments into memory. Photos and videos save in full quality to DCIM/Locket with original dates.");
        hintView.setTextColor(LocketTheme.COLOR_WHITE_60);
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hintView.setTypeface(theme.fontMedium);
        hintView.setPadding(0, theme.dp(5), 0, 0);
        indexCard.addView(hintView);
        ui.addSection(content, "LOADED HISTORY INDEX", indexCard);

        // Mode switcher: Bulk Download vs Offline Search History
        content.addView(buildModeSwitcherBar());

        downloadModeContainer = new LinearLayout(hostActivity);
        downloadModeContainer.setOrientation(LinearLayout.VERTICAL);
        downloadModeContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 2. Scope & Deduplication Options Card
        LinearLayout scopeCard = ui.buildCard();
        scopeCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout scopeInner = new LinearLayout(hostActivity);
        scopeInner.setOrientation(LinearLayout.VERTICAL);
        scopeInner.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scopeInner.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

        TextView scopeTitle = new TextView(hostActivity);
        scopeTitle.setText("Download scope");
        scopeTitle.setTextColor(LocketTheme.COLOR_WHITE);
        scopeTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        scopeTitle.setTypeface(theme.fontSemibold);
        scopeInner.addView(scopeTitle);

        HorizontalScrollView chipScroll = new HorizontalScrollView(hostActivity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams chipScrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipScrollLp.topMargin = theme.dp(10);
        chipScroll.setLayoutParams(chipScrollLp);

        scopeChipsContainer = new LinearLayout(hostActivity);
        scopeChipsContainer.setOrientation(LinearLayout.HORIZONTAL);
        chipScroll.addView(scopeChipsContainer);
        scopeInner.addView(chipScroll);
        scopeCard.addView(scopeInner);

        // Specific friend picker row (shown when SPECIFIC_FRIEND is selected)
        friendTargetRowContainer = buildFriendPickerRow();
        scopeCard.addView(friendTargetRowContainer);

        // Divider + Skip already saved toggle row
        View skipDivider = new View(hostActivity);
        skipDivider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        divLp.leftMargin = theme.dp(14);
        divLp.rightMargin = theme.dp(14);
        skipDivider.setLayoutParams(divLp);
        scopeCard.addView(skipDivider);

        scopeCard.addView(buildSkipSavedRow());
        ui.addSection(downloadModeContainer, "FILTER & DEDUPLICATION", scopeCard);

        // 3. Progress & Action Card
        LinearLayout jobCard = ui.buildCard();
        jobCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        jobCard.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

        progressStatusView = new TextView(hostActivity);
        progressStatusView.setText("Ready to download");
        progressStatusView.setTextColor(LocketTheme.COLOR_WHITE_60);
        progressStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        progressStatusView.setTypeface(theme.fontMedium);
        progressStatusView.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        jobCard.addView(progressStatusView);

        progressBar = new ProgressBar(hostActivity, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        progressBar.setProgressTintList(ColorStateList.valueOf(LocketTheme.COLOR_GOLD));
        progressBar.setProgressBackgroundTintList(ColorStateList.valueOf(LocketTheme.COLOR_WHITE_20));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(8));
        barLp.topMargin = theme.dp(8);
        barLp.bottomMargin = theme.dp(14);
        progressBar.setLayoutParams(barLp);
        jobCard.addView(progressBar);

        primaryActionBtn = new TextView(hostActivity);
        primaryActionBtn.setGravity(Gravity.CENTER);
        primaryActionBtn.setMinimumHeight(theme.dp(48));
        primaryActionBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        primaryActionBtn.setTypeface(theme.fontBold);
        primaryActionBtn.setPadding(theme.dp(16), theme.dp(13), theme.dp(16), theme.dp(13));
        primaryActionBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        primaryActionBtn.setOnClickListener(v -> onPrimaryActionClicked());
        jobCard.addView(primaryActionBtn);

        ui.addSection(downloadModeContainer, "BATCH DOWNLOAD", jobCard);
        content.addView(downloadModeContainer);

        searchModeContainer = buildSearchHistoryContainer();
        searchModeContainer.setVisibility(View.GONE);
        content.addView(searchModeContainer);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);

        renderScopeChips();
        renderMediaFilterChips();
        updateModeTabStyles();
        refreshActionAndCountsUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow(), true);
        LocketSheetComponents.applyBottomSheetWindowInsets(
                backdropView, sheetContainer, theme.dp(32), 0, true);
        LocketSheetComponents.animateSheetEntrance(sheetContainer, theme.dp(48), 200L);
        LocketBulkSaveManager.getCurrentIndexSummary((total, mine, friends, authors) -> {
            applyIndexResult(total, mine, friends, authors, false);
        });
        if (LocketBulkSaveManager.isJobRunning()) {
            attachRunningJobListener();
            refreshActionAndCountsUi();
        } else {
            syncMomentsFromJs();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        LocketBulkSaveManager.clearProgressListenerIfMatches(progressListener);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(6), theme.dp(16), theme.dp(10));

        LinearLayout titleCol = new LinearLayout(hostActivity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText("Bulk save & search history");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        titleCol.addView(title);

        headerSummaryView = new TextView(hostActivity);
        headerSummaryView.setText("Saves photos & videos to DCIM/Locket");
        headerSummaryView.setTextColor(LocketTheme.COLOR_WHITE_60);
        headerSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        headerSummaryView.setTypeface(theme.fontMedium);
        headerSummaryView.setPadding(0, theme.dp(2), 0, 0);
        titleCol.addView(headerSummaryView);
        header.addView(titleCol);

        TextView refreshBtn = new TextView(hostActivity);
        refreshBtn.setText("Sync");
        refreshBtn.setContentDescription("Sync loaded moments from History");
        refreshBtn.setGravity(Gravity.CENTER);
        refreshBtn.setMinimumHeight(theme.dp(44));
        refreshBtn.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        refreshBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        refreshBtn.setTypeface(theme.fontBold);
        refreshBtn.setPadding(theme.dp(12), theme.dp(8), theme.dp(12), theme.dp(8));
        GradientDrawable refreshBg = new GradientDrawable();
        refreshBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        refreshBg.setCornerRadius(theme.dp(10));
        refreshBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        refreshBtn.setBackground(refreshBg);
        LinearLayout.LayoutParams refreshLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        refreshLp.rightMargin = theme.dp(4);
        refreshBtn.setLayoutParams(refreshLp);
        refreshBtn.setOnClickListener(v -> {
            if (!LocketBulkSaveManager.isJobRunning()) {
                syncMomentsFromJs();
            }
        });
        header.addView(refreshBtn);

        View closeBtn = ui.buildCloseButton("Close bulk save and search history", this::dismiss);
        header.addView(closeBtn);
        return header;
    }

    private View buildFriendPickerRow() {
        LinearLayout wrapper = new LinearLayout(hostActivity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View divider = new View(hostActivity);
        divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        divLp.leftMargin = theme.dp(14);
        divLp.rightMargin = theme.dp(14);
        divider.setLayoutParams(divLp);
        wrapper.addView(divider);

        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(11), theme.dp(14), theme.dp(11));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> openFriendPickerDialog());

        TextView label = new TextView(hostActivity);
        label.setText("Selected friend");
        label.setTextColor(LocketTheme.COLOR_WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(label);

        friendTargetRowLabel = new TextView(hostActivity);
        friendTargetRowLabel.setText("Choose friend");
        friendTargetRowLabel.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        friendTargetRowLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        friendTargetRowLabel.setTypeface(theme.fontBold);
        friendTargetRowLabel.setSingleLine(true);
        friendTargetRowLabel.setEllipsize(TextUtils.TruncateAt.END);
        friendTargetRowLabel.setMaxWidth(theme.dp(180));
        friendTargetRowLabel.setPadding(theme.dp(10), theme.dp(5), theme.dp(10), theme.dp(5));
        friendTargetRowLabel.setBackground(theme.buildValueChipBackground());
        row.addView(friendTargetRowLabel);

        wrapper.addView(row);
        wrapper.setVisibility(View.GONE);
        return wrapper;
    }

    private View buildSkipSavedRow() {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText("Skip already saved moments");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        title.setTypeface(theme.fontSemibold);
        textCol.addView(title);

        savedLedgerSubtitle = new TextView(hostActivity);
        savedLedgerSubtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        savedLedgerSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        savedLedgerSubtitle.setTypeface(theme.fontMedium);
        savedLedgerSubtitle.setPadding(0, theme.dp(2), theme.dp(8), 0);
        textCol.addView(savedLedgerSubtitle);
        row.addView(textCol);

        final LocketToggleView toggle = new LocketToggleView(hostActivity, skipAlreadySaved, true);
        toggle.setOnToggleListener(checked -> {
            skipAlreadySaved = checked;
            refreshActionAndCountsUi();
        });
        row.setOnClickListener(v -> toggle.toggle());
        row.setOnLongClickListener(v -> {
            int saved = LocketBulkSaveManager.getSavedCount(hostActivity);
            if (saved <= 0 || LocketBulkSaveManager.isJobRunning()) {
                return false;
            }
            confirmClearSavedLedger(saved);
            return true;
        });
        row.addView(toggle);
        LocketSheetComponents.bindSwitchAccessibility(row, toggle, null);
        return row;
    }

    private void confirmClearSavedLedger(int savedCount) {
        ui.showConfirmSheet(
                hostActivity,
                "Reset saved moments ledger?",
                "Clear " + savedCount + " recorded moment UIDs so previously saved moments can be downloaded again? Existing files in DCIM/Locket will not be deleted.",
                "Reset",
                true,
                "Cancel",
                () -> {
                    LocketBulkSaveManager.clearSavedLedger(hostActivity);
                    refreshActionAndCountsUi();
                    Toast.makeText(
                            hostActivity,
                            "Reset saved moments history",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );
    }

    private void renderScopeChips() {
        scopeChipsContainer.removeAllViews();
        addScopeChip(LocketBulkSaveManager.Scope.ALL, "All loaded");
        addScopeChip(LocketBulkSaveManager.Scope.MINE_ONLY, "My moments");
        addScopeChip(LocketBulkSaveManager.Scope.FRIENDS_ONLY, "Friends' moments");
        addScopeChip(LocketBulkSaveManager.Scope.SPECIFIC_FRIEND, "Specific friend");

        if (friendTargetRowContainer != null) {
            friendTargetRowContainer.setVisibility(
                    selectedScope == LocketBulkSaveManager.Scope.SPECIFIC_FRIEND ? View.VISIBLE : View.GONE
            );
        }
        updateFriendTargetChipText();
    }

    private void addScopeChip(final LocketBulkSaveManager.Scope scope, String label) {
        boolean active = selectedScope == scope;
        TextView chip = new TextView(hostActivity);
        chip.setText(label);
        chip.setTextColor(active ? LocketTheme.COLOR_SHEET_BG : LocketTheme.COLOR_WHITE);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        chip.setTypeface(active ? theme.fontBold : theme.fontSemibold);
        chip.setPadding(theme.dp(13), theme.dp(6), theme.dp(13), theme.dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_SUBCARD_BG);
        bg.setCornerRadius(theme.dp(15));
        if (!active) {
            bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        }
        chip.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = theme.dp(8);
        chip.setLayoutParams(lp);
        chip.setOnClickListener(v -> {
            if (LocketBulkSaveManager.isJobRunning()) {
                return;
            }
            selectedScope = scope;
            if (scope == LocketBulkSaveManager.Scope.SPECIFIC_FRIEND && selectedFriendUid.isEmpty()) {
                if (!availableAuthorUids.isEmpty()) {
                    selectedFriendUid = availableAuthorUids.get(0);
                }
                openFriendPickerDialog();
            }
            renderScopeChips();
            refreshActionAndCountsUi();
        });
        scopeChipsContainer.addView(chip);
    }

    private void openFriendPickerDialog() {
        if (LocketBulkSaveManager.isJobRunning()) {
            return;
        }
        Map<String, Integer> counts = LocketBulkSaveManager.getFriendMomentCounts();
        final List<String> uids = new ArrayList<>(counts.keySet());
        if (uids.isEmpty()) {
            Toast.makeText(hostActivity, "No friend moments currently loaded in memory", Toast.LENGTH_SHORT).show();
            return;
        }
        CharSequence[] items = new CharSequence[uids.size()];
        int checkedIndex = 0;
        for (int i = 0; i < uids.size(); i++) {
            String uid = uids.get(i);
            if (uid.equals(selectedFriendUid)) {
                checkedIndex = i;
            }
            Integer count = counts.get(uid);
            int n = count != null ? count.intValue() : 0;
            String unit = n == 1 ? " moment" : " moments";
            items[i] = formatFriendDisplayLabel(uid) + " (" + n + unit + ")";
        }
        ui.showChoiceSheet(
                hostActivity,
                "Choose friend",
                items,
                checkedIndex,
                "Cancel",
                which -> {
                    if (which >= 0 && which < uids.size()) {
                        selectedFriendUid = uids.get(which);
                        updateFriendTargetChipText();
                        refreshActionAndCountsUi();
                    }
                }
        );
    }

    private void updateFriendTargetChipText() {
        if (friendTargetRowLabel == null) {
            return;
        }
        if (selectedFriendUid == null || selectedFriendUid.isEmpty()) {
            friendTargetRowLabel.setText("Choose friend");
            return;
        }
        friendTargetRowLabel.setText(formatFriendDisplayLabel(selectedFriendUid));
    }

    private View buildModeSwitcherBar() {
        LinearLayout bar = new LinearLayout(hostActivity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.topMargin = theme.dp(12);
        barLp.bottomMargin = theme.dp(4);
        bar.setLayoutParams(barLp);

        tabDownloadBtn = buildModeTabButton("Bulk Download", () -> {
            searchModeActive = false;
            updateModeTabStyles();
        });
        tabSearchBtn = buildModeTabButton("Search History", () -> {
            searchModeActive = true;
            updateModeTabStyles();
            refreshSearchResultsUi();
        });

        LinearLayout.LayoutParams lpLeft = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpLeft.rightMargin = theme.dp(8);
        bar.addView(tabDownloadBtn, lpLeft);
        bar.addView(tabSearchBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return bar;
    }

    private TextView buildModeTabButton(String label, Runnable onClick) {
        TextView tv = new TextView(hostActivity);
        tv.setText(label);
        tv.setGravity(Gravity.CENTER);
        tv.setMinimumHeight(theme.dp(44));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(theme.fontSemibold);
        tv.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        tv.setOnClickListener(v -> onClick.run());
        return tv;
    }

    private void updateModeTabStyles() {
        if (tabDownloadBtn != null) {
            styleModeTab(tabDownloadBtn, !searchModeActive);
        }
        if (tabSearchBtn != null) {
            styleModeTab(tabSearchBtn, searchModeActive);
        }
        if (downloadModeContainer != null) {
            downloadModeContainer.setVisibility(searchModeActive ? View.GONE : View.VISIBLE);
        }
        if (searchModeContainer != null) {
            searchModeContainer.setVisibility(searchModeActive ? View.VISIBLE : View.GONE);
        }
    }

    private void styleModeTab(TextView btn, boolean selected) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(11));
        if (selected) {
            bg.setColor(LocketTheme.COLOR_GOLD);
            btn.setTextColor(0xFF101010);
        } else {
            bg.setColor(LocketTheme.COLOR_CARD_BG);
            bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
            btn.setTextColor(LocketTheme.COLOR_WHITE_60);
        }
        btn.setBackground(bg);
    }

    private LinearLayout buildSearchHistoryContainer() {
        LinearLayout container = new LinearLayout(hostActivity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout searchCard = ui.buildCard();
        searchCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        searchCard.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

        searchInput = new EditText(hostActivity);
        searchInput.setHint("Search captions, friends, or yyyy-MM-dd...");
        searchInput.setContentDescription("Search loaded history captions, friends, or dates");
        searchInput.setMinimumHeight(theme.dp(44));
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchInput.setTextColor(LocketTheme.COLOR_WHITE);
        searchInput.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        searchInput.setTypeface(theme.fontMedium);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        searchInput.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(LocketTheme.COLOR_SUBCARD_BG);
        inputBg.setCornerRadius(theme.dp(10));
        inputBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        searchInput.setBackground(inputBg);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s != null ? s.toString() : "";
                refreshSearchResultsUi();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        searchCard.addView(searchInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        mediaFilterContainer = new LinearLayout(hostActivity);
        mediaFilterContainer.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams filterLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        filterLp.topMargin = theme.dp(10);
        searchCard.addView(mediaFilterContainer, filterLp);

        searchSummaryView = new TextView(hostActivity);
        searchSummaryView.setText("Type to filter loaded History moments offline");
        searchSummaryView.setTextColor(LocketTheme.COLOR_WHITE_60);
        searchSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        searchSummaryView.setTypeface(theme.fontMedium);
        searchSummaryView.setPadding(0, theme.dp(8), 0, 0);
        searchSummaryView.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        searchCard.addView(searchSummaryView);

        ui.addSection(container, "OFFLINE HISTORY SEARCH", searchCard);

        searchResultsContainer = new LinearLayout(hostActivity);
        searchResultsContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams resLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resLp.topMargin = theme.dp(8);
        container.addView(searchResultsContainer, resLp);
        return container;
    }

    private void renderMediaFilterChips() {
        if (mediaFilterContainer == null) {
            return;
        }
        mediaFilterContainer.removeAllViews();
        LocketBulkSaveManager.MediaFilter[] filters = {
                LocketBulkSaveManager.MediaFilter.ALL,
                LocketBulkSaveManager.MediaFilter.PHOTO_ONLY,
                LocketBulkSaveManager.MediaFilter.VIDEO_ONLY,
        };
        String[] labels = {"All", "Photos", "Videos"};
        for (int i = 0; i < filters.length; i++) {
            final LocketBulkSaveManager.MediaFilter f = filters[i];
            boolean selected = (f == selectedMediaFilter);
            TextView chip = new TextView(hostActivity);
            chip.setText(labels[i]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setTypeface(theme.fontSemibold);
            chip.setPadding(theme.dp(12), theme.dp(6), theme.dp(12), theme.dp(6));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(theme.dp(16));
            if (selected) {
                bg.setColor(LocketTheme.COLOR_GOLD_TINT);
                bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
                chip.setTextColor(LocketTheme.COLOR_GOLD);
            } else {
                bg.setColor(LocketTheme.COLOR_SUBCARD_BG);
                bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
                chip.setTextColor(LocketTheme.COLOR_WHITE_60);
            }
            chip.setBackground(bg);
            chip.setOnClickListener(v -> {
                selectedMediaFilter = f;
                renderMediaFilterChips();
                refreshSearchResultsUi();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = theme.dp(8);
            mediaFilterContainer.addView(chip, clp);
        }
    }

    private void refreshSearchResultsUi() {
        if (searchResultsContainer == null || searchSummaryView == null) {
            return;
        }
        searchResultsContainer.removeAllViews();
        List<LocketBulkSaveManager.MomentItem> results = LocketBulkSaveManager.searchMoments(
                hostActivity,
                currentSearchQuery,
                selectedMediaFilter,
                60
        );
        if (totalLoadedCount <= 0) {
            searchSummaryView.setText("0 loaded moments — scroll History first, then tap Sync");
            return;
        }
        searchSummaryView.setText(results.size() + " matching moment" + (results.size() == 1 ? "" : "s")
                + (results.size() >= 60 ? " (showing newest 60)" : ""));
        if (results.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText("No moments match your query.");
            empty.setTextColor(LocketTheme.COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setTypeface(theme.fontMedium);
            empty.setPadding(theme.dp(6), theme.dp(12), theme.dp(6), theme.dp(12));
            searchResultsContainer.addView(empty);
            return;
        }
        for (final LocketBulkSaveManager.MomentItem item : results) {
            searchResultsContainer.addView(buildSearchResultRow(item));
        }
    }

    private View buildSearchResultRow(final LocketBulkSaveManager.MomentItem item) {
        LinearLayout card = ui.buildCard();
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = theme.dp(8);
        card.setLayoutParams(clp);
        card.setPadding(theme.dp(13), theme.dp(11), theme.dp(13), theme.dp(11));

        LinearLayout metaRow = new LinearLayout(hostActivity);
        metaRow.setOrientation(LinearLayout.HORIZONTAL);
        metaRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView authorTv = new TextView(hostActivity);
        authorTv.setText(formatFriendDisplayLabel(item.authorUid));
        authorTv.setTextColor(LocketTheme.COLOR_WHITE);
        authorTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        authorTv.setTypeface(theme.fontSemibold);
        authorTv.setSingleLine(true);
        authorTv.setEllipsize(TextUtils.TruncateAt.END);
        metaRow.addView(authorTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView badge = new TextView(hostActivity);
        badge.setText(item.isVideo() ? "VIDEO" : "PHOTO");
        badge.setTextColor(item.isVideo() ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_LIVE_TEXT);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        badge.setTypeface(theme.fontBold);
        badge.setPadding(theme.dp(7), theme.dp(2), theme.dp(7), theme.dp(2));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(item.isVideo() ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_LIVE_BG);
        badgeBg.setCornerRadius(theme.dp(6));
        badge.setBackground(badgeBg);
        metaRow.addView(badge);
        card.addView(metaRow);

        String dateStr = LocketBulkSaveManager.formatMomentDate(item.timestampMs);
        if (!dateStr.isEmpty()) {
            TextView dateTv = new TextView(hostActivity);
            dateTv.setText(dateStr);
            dateTv.setTextColor(LocketTheme.COLOR_WHITE_50);
            dateTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            dateTv.setTypeface(theme.fontMedium);
            dateTv.setPadding(0, theme.dp(2), 0, 0);
            card.addView(dateTv);
        }

        if (!item.caption.isEmpty()) {
            TextView capTv = new TextView(hostActivity);
            capTv.setText(item.caption);
            capTv.setTextColor(LocketTheme.COLOR_WHITE_60);
            capTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            capTv.setTypeface(theme.fontMedium);
            capTv.setMaxLines(3);
            capTv.setEllipsize(TextUtils.TruncateAt.END);
            capTv.setPadding(0, theme.dp(5), 0, 0);
            card.addView(capTv);
        }

        LinearLayout actionRow = new LinearLayout(hostActivity);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setPadding(0, theme.dp(8), 0, 0);

        final TextView saveBtn = buildInlineRowAction("Save to DCIM/Locket", LocketTheme.COLOR_GOLD, 0xFF101010);
        saveBtn.setOnClickListener(v -> {
            saveBtn.setEnabled(false);
            saveBtn.setText("Saving...");
            LocketBulkSaveManager.saveSingleMomentAsync(hostActivity, item, saved -> runOnUiSafe(() -> {
                saveBtn.setEnabled(true);
                saveBtn.setText(saved ? "Saved" : "Save failed");
                Toast.makeText(
                        hostActivity,
                        saved ? "Saved to DCIM/Locket" : "Could not save moment",
                        Toast.LENGTH_SHORT
                ).show();
                refreshActionAndCountsUi();
            }));
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.rightMargin = theme.dp(8);
        actionRow.addView(saveBtn, saveLp);

        if (!item.caption.isEmpty()) {
            TextView copyBtn = buildInlineRowAction("Copy caption", LocketTheme.COLOR_SUBCARD_BG, LocketTheme.COLOR_WHITE);
            copyBtn.setOnClickListener(v -> {
                try {
                    ClipboardManager cm = (ClipboardManager) hostActivity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Locket Caption", item.caption));
                        Toast.makeText(hostActivity, "Caption copied", Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable ignored) {
                }
            });
            actionRow.addView(copyBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        card.addView(actionRow);
        return card;
    }

    private TextView buildInlineRowAction(String label, int bgColor, int fgColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(44));
        btn.setTextColor(fgColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        btn.setTypeface(theme.fontSemibold);
        btn.setPadding(theme.dp(12), theme.dp(8), theme.dp(12), theme.dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(8));
        btn.setBackground(bg);
        return btn;
    }

    private String formatFriendDisplayLabel(String uid) {
        if (uid == null || uid.isEmpty()) {
            return "Unknown friend";
        }
        String resolved = LocketFriendMuteStore.resolveDisplayName(hostActivity, uid);
        if (resolved != null && !resolved.trim().isEmpty()) {
            return resolved.trim();
        }
        String shortId = uid.length() > 8 ? uid.substring(0, 8) + "…" : uid;
        return "Friend " + shortId;
    }

    private void syncMomentsFromJs() {
        if (indexStatsView != null) {
            indexStatsView.setText("Syncing loaded moments from memory...");
        }
        LocketBulkSaveManager.requestMomentIndexFromJs((total, mine, friends, authors) -> runOnUiSafe(() -> {
            applyIndexResult(total, mine, friends, authors, true);
        }));
    }

    private void applyIndexResult(
            int total,
            int mine,
            int friends,
            List<String> authors,
            boolean updateReadyLabel
    ) {
        this.totalLoadedCount = total;
        this.myMomentsCount = mine;
        this.friendsMomentsCount = friends;
        this.availableAuthorUids = authors != null ? new ArrayList<>(authors) : new ArrayList<>();
        if (selectedFriendUid.isEmpty() && !availableAuthorUids.isEmpty()) {
            selectedFriendUid = availableAuthorUids.get(0);
        }
        if (indexStatsView != null) {
            if (total <= 0) {
                indexStatsView.setText("0 moments loaded — open History and scroll first, then tap Sync");
            } else {
                indexStatsView.setText(total + " loaded  •  " + mine + " mine  •  " + friends + " friends'");
            }
        }
        updateFriendTargetChipText();
        refreshActionAndCountsUi();
        if (searchModeActive) {
            refreshSearchResultsUi();
        }
        if (updateReadyLabel && !LocketBulkSaveManager.isJobRunning() && progressStatusView != null) {
            int candidateCount = LocketBulkSaveManager.countMatchingMoments(
                    selectedScope, selectedFriendUid, skipAlreadySaved, hostActivity);
            progressStatusView.setText(candidateCount > 0
                    ? "Ready: " + candidateCount + " moment" + (candidateCount == 1 ? "" : "s") + " queued for DCIM/Locket"
                    : "No unsaved moments match the current scope");
        }
    }

    private void refreshActionAndCountsUi() {
        int savedTotal = LocketBulkSaveManager.getSavedCount(hostActivity);
        if (savedLedgerSubtitle != null) {
            savedLedgerSubtitle.setText(savedTotal + " saved in ledger (long-press to reset history)");
        }
        if (headerSummaryView != null) {
            headerSummaryView.setText(totalLoadedCount + " loaded  •  " + savedTotal + " saved so far");
        }
        if (primaryActionBtn == null) {
            return;
        }
        boolean running = LocketBulkSaveManager.isJobRunning();
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setCornerRadius(theme.dp(14));
        if (running) {
            btnBg.setColor(LocketTheme.COLOR_DANGER_TINT);
            btnBg.setStroke(theme.dp(1), LocketTheme.COLOR_DANGER);
            primaryActionBtn.setTextColor(LocketTheme.COLOR_DANGER);
            primaryActionBtn.setText("Cancel download");
            primaryActionBtn.setEnabled(true);
            primaryActionBtn.setAlpha(1f);
        } else {
            int toDownload = LocketBulkSaveManager.countMatchingMoments(
                    selectedScope, selectedFriendUid, skipAlreadySaved, hostActivity);
            btnBg.setColor(LocketTheme.COLOR_GOLD);
            primaryActionBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
            if (toDownload > 0) {
                primaryActionBtn.setText("Start download (" + toDownload + ")");
                primaryActionBtn.setEnabled(true);
                primaryActionBtn.setAlpha(1f);
            } else {
                primaryActionBtn.setText("Start download");
                primaryActionBtn.setEnabled(false);
                primaryActionBtn.setAlpha(0.45f);
            }
        }
        primaryActionBtn.setBackground(btnBg);
    }

    private void onPrimaryActionClicked() {
        if (LocketBulkSaveManager.isJobRunning()) {
            primaryActionBtn.setEnabled(false);
            progressStatusView.setText("Cancelling active downloads...");
            LocketBulkSaveManager.cancelCurrentJob();
            return;
        }
        if (selectedScope == LocketBulkSaveManager.Scope.SPECIFIC_FRIEND && selectedFriendUid.isEmpty()) {
            openFriendPickerDialog();
            return;
        }
        progressBar.setMax(100);
        progressBar.setProgress(0);
        progressStatusView.setText("Starting download...");
        LocketBulkSaveManager.ProgressListener listener = createUiProgressListener();
        LocketBulkSaveManager.startDownloadJob(
                hostActivity,
                selectedScope,
                selectedFriendUid,
                skipAlreadySaved,
                listener
        );
        refreshActionAndCountsUi();
    }

    private void attachRunningJobListener() {
        LocketBulkSaveManager.setActiveProgressListener(createUiProgressListener());
    }

    private LocketBulkSaveManager.ProgressListener createUiProgressListener() {
        LocketBulkSaveManager.ProgressListener previous = progressListener;
        if (previous != null) {
            LocketBulkSaveManager.clearProgressListenerIfMatches(previous);
        }
        LocketBulkSaveManager.ProgressListener listener = new LocketBulkSaveManager.ProgressListener() {
            @Override
            public void onProgress(int processed, int total, int downloaded, int skipped, int failed) {
                runOnUiSafe(() -> {
                    if (total > 0) {
                        progressBar.setMax(total);
                        progressBar.setProgress(Math.min(processed, total));
                    }
                    progressStatusView.setText("Processed " + processed + "/" + total
                            + "  •  Downloaded: " + downloaded
                            + "  •  Skipped: " + skipped
                            + "  •  Failed: " + failed);
                });
            }

            @Override
            public void onFinished(int downloaded, int skipped, int failed, boolean cancelled) {
                runOnUiSafe(() -> {
                    if (!cancelled) {
                        progressBar.setMax(100);
                        progressBar.setProgress(100);
                    }
                    String prefix = cancelled ? "Cancelled" : "Completed";
                    String msg = prefix + "  •  Downloaded: " + downloaded
                            + "  •  Skipped: " + skipped
                            + "  •  Failed: " + failed;
                    progressStatusView.setText(msg);
                    refreshActionAndCountsUi();
                    Toast.makeText(
                            hostActivity,
                            cancelled
                                    ? "Bulk save cancelled (" + downloaded + " saved)"
                                    : "Saved " + downloaded + " moment" + (downloaded == 1 ? "" : "s") + " to DCIM/Locket",
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        };
        progressListener = listener;
        return listener;
    }

    private void runOnUiSafe(Runnable action) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        hostActivity.runOnUiThread(() -> {
            if (!hostActivity.isFinishing() && !hostActivity.isDestroyed() && isShowing()) {
                action.run();
            }
        });
    }

    private void attachSwipeToDismiss(View handle) {
        final int dismissThreshold = theme.dp(96);
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = true;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    sheetContainer.setTranslationY(dy);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    isDraggingSheet = false;
                    float dragged = sheetContainer.getTranslationY();
                    if (dragged >= dismissThreshold) {
                        LocketSheetComponents.animateSheetDismiss(sheetContainer, this::dismiss);
                    } else {
                        LocketSheetComponents.animateSheetSnapBack(sheetContainer);
                    }
                    return true;
                default:
                    return false;
            }
        });
    }
}
