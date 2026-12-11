/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBulkSaveDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for batch Moment downloading to DCIM/Locket

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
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

    private LocketBulkSaveManager.Scope selectedScope = LocketBulkSaveManager.Scope.ALL;
    private String selectedFriendUid = "";
    private boolean skipAlreadySaved = true;

    private int totalLoadedCount;
    private int myMomentsCount;
    private int friendsMomentsCount;
    private List<String> availableAuthorUids = new ArrayList<>();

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
        super.show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            applySystemBarColors(window);
        }

        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(theme.buildSheetBackground());
        sheet.setClickable(true);
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
        LocketSheetComponents.applyBottomInsets(backdrop, sheet, 0, 0, 0, 0, false);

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
        indexStatsView.setText(LocketI18n.tr("Đang đồng bộ danh sách khoảnh khắc từ bộ nhớ...", "Syncing loaded moments from memory..."));
        indexStatsView.setTextColor(LocketTheme.COLOR_WHITE);
        indexStatsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        indexStatsView.setTypeface(theme.fontSemibold);
        indexCard.addView(indexStatsView);

        TextView hintView = new TextView(hostActivity);
        hintView.setText(LocketI18n.tr(
                "Hãy cuộn Lịch sử trước để tải thêm ảnh cũ vào bộ nhớ. Ảnh và video sẽ lưu nguyên chất lượng vào DCIM/Locket giữ nguyên ngày chụp.",
                "Scroll History first to load older moments into memory. Photos and videos save in full quality to DCIM/Locket with original dates."
        ));
        hintView.setTextColor(LocketTheme.COLOR_WHITE_60);
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hintView.setTypeface(theme.fontMedium);
        hintView.setPadding(0, theme.dp(5), 0, 0);
        indexCard.addView(hintView);
        ui.addSection(content, LocketI18n.tr("KHOẢNH KHẮC ĐÃ NẠP", "LOADED HISTORY INDEX"), indexCard);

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
        scopeTitle.setText(LocketI18n.tr("Phạm vi tải xuống", "Download scope"));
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
        ui.addSection(content, LocketI18n.tr("BỘ LỌC & CHỐNG TRÙNG", "FILTER & DEDUPLICATION"), scopeCard);

        // 3. Progress & Action Card
        LinearLayout jobCard = ui.buildCard();
        jobCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        jobCard.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

        progressStatusView = new TextView(hostActivity);
        progressStatusView.setText(LocketI18n.tr("Sẵn sàng tải xuống", "Ready to download"));
        progressStatusView.setTextColor(LocketTheme.COLOR_WHITE_60);
        progressStatusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        progressStatusView.setTypeface(theme.fontMedium);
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
        primaryActionBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        primaryActionBtn.setTypeface(theme.fontBold);
        primaryActionBtn.setPadding(theme.dp(16), theme.dp(13), theme.dp(16), theme.dp(13));
        primaryActionBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        primaryActionBtn.setOnClickListener(v -> onPrimaryActionClicked());
        jobCard.addView(primaryActionBtn);

        ui.addSection(content, LocketI18n.tr("TẢI HÀNG LOẠT", "BATCH DOWNLOAD"), jobCard);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);

        renderScopeChips();
        refreshActionAndCountsUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(48));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(200L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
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
        if (LocketBulkSaveManager.isJobRunning()) {
            LocketBulkSaveManager.setActiveProgressListener(null);
        }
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
        title.setText(LocketI18n.tr("Tải hàng loạt khoảnh khắc", "Bulk save moments"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        titleCol.addView(title);

        headerSummaryView = new TextView(hostActivity);
        headerSummaryView.setText(LocketI18n.tr("Lưu ảnh & video vào DCIM/Locket", "Saves photos & videos to DCIM/Locket"));
        headerSummaryView.setTextColor(LocketTheme.COLOR_WHITE_60);
        headerSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        headerSummaryView.setTypeface(theme.fontMedium);
        headerSummaryView.setPadding(0, theme.dp(2), 0, 0);
        titleCol.addView(headerSummaryView);
        header.addView(titleCol);

        TextView refreshBtn = new TextView(hostActivity);
        refreshBtn.setText(LocketI18n.tr("Đồng bộ", "Sync"));
        refreshBtn.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        refreshBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        refreshBtn.setTypeface(theme.fontBold);
        refreshBtn.setPadding(theme.dp(11), theme.dp(6), theme.dp(11), theme.dp(6));
        GradientDrawable refreshBg = new GradientDrawable();
        refreshBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        refreshBg.setCornerRadius(theme.dp(10));
        refreshBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        refreshBtn.setBackground(refreshBg);
        LinearLayout.LayoutParams refreshLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        refreshLp.rightMargin = theme.dp(8);
        refreshBtn.setLayoutParams(refreshLp);
        refreshBtn.setOnClickListener(v -> {
            if (!LocketBulkSaveManager.isJobRunning()) {
                syncMomentsFromJs();
            }
        });
        header.addView(refreshBtn);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(14));
        closeBtn.setOnClickListener(v -> dismiss());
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
        row.setPadding(theme.dp(14), theme.dp(11), theme.dp(14), theme.dp(11));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> openFriendPickerDialog());

        TextView label = new TextView(hostActivity);
        label.setText(LocketI18n.tr("Bạn bè đã chọn", "Selected friend"));
        label.setTextColor(LocketTheme.COLOR_WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(label);

        friendTargetRowLabel = new TextView(hostActivity);
        friendTargetRowLabel.setText(LocketI18n.tr("Chọn bạn bè", "Choose friend"));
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
        row.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Bỏ qua khoảnh khắc đã lưu", "Skip already saved moments"));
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
        return row;
    }

    private void confirmClearSavedLedger(int savedCount) {
        app.zaxor.aurora.AuroraComponents.showGlassMessageModal(hostActivity, LocketTheme.brandSpec(hostActivity),
                LocketI18n.tr("Đặt lại danh sách đã lưu?", "Reset saved moments ledger?"),
                LocketI18n.tr("Tải hàng loạt DCIM/Locket", "Batch Moment Exporter"),
                LocketI18n.tr(
                        "Xóa " + savedCount + " mã khoảnh khắc đã ghi nhận để tải lại từ đầu? Ảnh và video hiện có trong DCIM/Locket sẽ không bị xóa.",
                        "Clear " + savedCount + " recorded moment UIDs so previously saved moments can be downloaded again? Existing files in DCIM/Locket will not be deleted."
                ),
                false,
                LocketI18n.tr("Đặt lại", "Reset"), () -> {
                    LocketBulkSaveManager.clearSavedLedger(hostActivity);
                    refreshActionAndCountsUi();
                    Toast.makeText(
                            hostActivity,
                            LocketI18n.tr("Đã đặt lại lịch sử tải hàng loạt", "Reset saved moments history"),
                            Toast.LENGTH_SHORT
                    ).show();
                },
                LocketI18n.tr("Hủy", "Cancel"), null, null, null);
    }

    private void renderScopeChips() {
        scopeChipsContainer.removeAllViews();
        addScopeChip(LocketBulkSaveManager.Scope.ALL, LocketI18n.tr("Tất cả đã nạp", "All loaded"));
        addScopeChip(LocketBulkSaveManager.Scope.MINE_ONLY, LocketI18n.tr("Ảnh của tôi", "My moments"));
        addScopeChip(LocketBulkSaveManager.Scope.FRIENDS_ONLY, LocketI18n.tr("Ảnh bạn bè", "Friends' moments"));
        addScopeChip(LocketBulkSaveManager.Scope.SPECIFIC_FRIEND, LocketI18n.tr("Một người bạn", "Specific friend"));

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
            Toast.makeText(
                    hostActivity,
                    LocketI18n.tr("Chưa có ảnh bạn bè nào trong bộ nhớ", "No friend moments currently loaded in memory"),
                    Toast.LENGTH_SHORT
            ).show();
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
            String unit = LocketI18n.tr(" ảnh/video", n == 1 ? " moment" : " moments");
            items[i] = formatFriendDisplayLabel(uid) + " (" + n + unit + ")";
        }
        java.util.List<app.zaxor.aurora.AuroraComponents.SheetAction> actions = new java.util.ArrayList<>(items.length);
        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            actions.add(app.zaxor.aurora.AuroraComponents.SheetAction.choice(String.valueOf(items[i]), null, i == checkedIndex, () -> {
                if (idx >= 0 && idx < uids.size()) {
                    selectedFriendUid = uids.get(idx);
                    updateFriendTargetChipText();
                    refreshActionAndCountsUi();
                }
            }));
        }
        app.zaxor.aurora.AuroraComponents.showGlassActionSheet(hostActivity, LocketTheme.brandSpec(hostActivity),
                LocketI18n.tr("Chọn bạn bè", "Choose friend"),
                LocketI18n.tr("Lọc khoảnh khắc để tải về DCIM/Locket", "Filter moments to export"),
                actions, LocketI18n.tr("Hủy", "Cancel"), null);
    }

    private void updateFriendTargetChipText() {
        if (friendTargetRowLabel == null) {
            return;
        }
        if (selectedFriendUid == null || selectedFriendUid.isEmpty()) {
            friendTargetRowLabel.setText(LocketI18n.tr("Chọn bạn bè", "Choose friend"));
            return;
        }
        friendTargetRowLabel.setText(formatFriendDisplayLabel(selectedFriendUid));
    }

    private String formatFriendDisplayLabel(String uid) {
        if (uid == null || uid.isEmpty()) {
            return LocketI18n.tr("Bạn chưa rõ tên", "Unknown friend");
        }
        String resolved = LocketFriendMuteStore.resolveDisplayName(hostActivity, uid);
        if (resolved != null && !resolved.trim().isEmpty()) {
            return resolved.trim();
        }
        String shortId = uid.length() > 8 ? uid.substring(0, 8) + "…" : uid;
        return LocketI18n.tr("Bạn ", "Friend ") + shortId;
    }

    private void syncMomentsFromJs() {
        if (indexStatsView != null) {
            indexStatsView.setText(LocketI18n.tr("Đang đồng bộ danh sách khoảnh khắc từ bộ nhớ...", "Syncing loaded moments from memory..."));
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
                indexStatsView.setText(LocketI18n.tr(
                        "Chưa nạp khoảnh khắc nào — mở Lịch sử cuộn xuống rồi bấm Đồng bộ",
                        "0 moments loaded — open History and scroll first, then tap Sync"
                ));
            } else {
                indexStatsView.setText(LocketI18n.tr(
                        total + " đã nạp  •  " + mine + " của tôi  •  " + friends + " bạn bè",
                        total + " loaded  •  " + mine + " mine  •  " + friends + " friends'"
                ));
            }
        }
        updateFriendTargetChipText();
        refreshActionAndCountsUi();
        if (updateReadyLabel && !LocketBulkSaveManager.isJobRunning() && progressStatusView != null) {
            int candidateCount = LocketBulkSaveManager.countMatchingMoments(
                    selectedScope, selectedFriendUid, skipAlreadySaved, hostActivity);
            progressStatusView.setText(candidateCount > 0
                    ? LocketI18n.tr(
                            "Sẵn sàng: " + candidateCount + " khoảnh khắc chờ lưu vào DCIM/Locket",
                            "Ready: " + candidateCount + " moment" + (candidateCount == 1 ? "" : "s") + " queued for DCIM/Locket"
                    )
                    : LocketI18n.tr(
                            "Không có khoảnh khắc mới nào khớp bộ lọc hiện tại",
                            "No unsaved moments match the current scope"
                    ));
        }
    }

    private void refreshActionAndCountsUi() {
        int savedTotal = LocketBulkSaveManager.getSavedCount(hostActivity);
        if (savedLedgerSubtitle != null) {
            savedLedgerSubtitle.setText(LocketI18n.tr(
                    "Đã lưu " + savedTotal + " mục trong sổ nhớ (nhấn giữ để đặt lại)",
                    savedTotal + " saved in ledger (long-press to reset history)"
            ));
        }
        if (headerSummaryView != null) {
            headerSummaryView.setText(LocketI18n.tr(
                    totalLoadedCount + " đã nạp  •  " + savedTotal + " đã lưu",
                    totalLoadedCount + " loaded  •  " + savedTotal + " saved so far"
            ));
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
            primaryActionBtn.setText(LocketI18n.tr("Hủy tải xuống", "Cancel download"));
            primaryActionBtn.setEnabled(true);
            primaryActionBtn.setAlpha(1f);
        } else {
            int toDownload = LocketBulkSaveManager.countMatchingMoments(
                    selectedScope, selectedFriendUid, skipAlreadySaved, hostActivity);
            btnBg.setColor(LocketTheme.COLOR_GOLD);
            primaryActionBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
            if (toDownload > 0) {
                primaryActionBtn.setText(LocketI18n.tr("Bắt đầu tải (" + toDownload + ")", "Start download (" + toDownload + ")"));
                primaryActionBtn.setEnabled(true);
                primaryActionBtn.setAlpha(1f);
            } else {
                primaryActionBtn.setText(LocketI18n.tr("Bắt đầu tải xuống", "Start download"));
                primaryActionBtn.setEnabled(false);
                primaryActionBtn.setAlpha(0.45f);
            }
        }
        primaryActionBtn.setBackground(btnBg);
    }

    private void onPrimaryActionClicked() {
        if (LocketBulkSaveManager.isJobRunning()) {
            primaryActionBtn.setEnabled(false);
            progressStatusView.setText(LocketI18n.tr("Đang hủy lượt tải hiện tại...", "Cancelling active downloads..."));
            LocketBulkSaveManager.cancelCurrentJob();
            return;
        }
        if (selectedScope == LocketBulkSaveManager.Scope.SPECIFIC_FRIEND && selectedFriendUid.isEmpty()) {
            openFriendPickerDialog();
            return;
        }
        progressBar.setMax(100);
        progressBar.setProgress(0);
        progressStatusView.setText(LocketI18n.tr("Đang bắt đầu tải xuống...", "Starting download..."));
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
        return new LocketBulkSaveManager.ProgressListener() {
            @Override
            public void onProgress(int processed, int total, int downloaded, int skipped, int failed) {
                runOnUiSafe(() -> {
                    if (total > 0) {
                        progressBar.setMax(total);
                        progressBar.setProgress(Math.min(processed, total));
                    }
                    progressStatusView.setText(LocketI18n.tr(
                            "Đã xử lý " + processed + "/" + total
                                    + "  •  Đã lưu: " + downloaded
                                    + "  •  Bỏ qua: " + skipped
                                    + "  •  Lỗi: " + failed,
                            "Processed " + processed + "/" + total
                                    + "  •  Downloaded: " + downloaded
                                    + "  •  Skipped: " + skipped
                                    + "  •  Failed: " + failed
                    ));
                });
            }

            @Override
            public void onFinished(int downloaded, int skipped, int failed, boolean cancelled) {
                runOnUiSafe(() -> {
                    if (!cancelled) {
                        progressBar.setMax(100);
                        progressBar.setProgress(100);
                    }
                    String msg = cancelled
                            ? LocketI18n.tr(
                                    "Đã hủy  •  Đã lưu: " + downloaded + "  •  Bỏ qua: " + skipped + "  •  Lỗi: " + failed,
                                    "Cancelled  •  Downloaded: " + downloaded + "  •  Skipped: " + skipped + "  •  Failed: " + failed
                            )
                            : LocketI18n.tr(
                                    "Hoàn tất  •  Đã lưu: " + downloaded + "  •  Bỏ qua: " + skipped + "  •  Lỗi: " + failed,
                                    "Completed  •  Downloaded: " + downloaded + "  •  Skipped: " + skipped + "  •  Failed: " + failed
                            );
                    progressStatusView.setText(msg);
                    refreshActionAndCountsUi();
                    Toast.makeText(
                            hostActivity,
                            cancelled
                                    ? LocketI18n.tr("Đã hủy tải hàng loạt (đã lưu " + downloaded + ")", "Bulk save cancelled (" + downloaded + " saved)")
                                    : LocketI18n.tr(
                                            "Đã lưu " + downloaded + " khoảnh khắc vào DCIM/Locket",
                                            "Saved " + downloaded + " moment" + (downloaded == 1 ? "" : "s") + " to DCIM/Locket"
                                    ),
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        };
    }

    private void runOnUiSafe(Runnable action) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        hostActivity.runOnUiThread(() -> {
            if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                action.run();
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static void applySystemBarColors(Window window) {
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        window.setStatusBarColor(0x00000000);
        window.setNavigationBarColor(LocketTheme.COLOR_SHEET_BG);
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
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
                        sheetContainer.animate()
                                .translationY(sheetContainer.getHeight())
                                .setDuration(160L)
                                .withEndAction(this::dismiss)
                                .start();
                    } else {
                        sheetContainer.animate()
                                .translationY(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                    return true;
                default:
                    return false;
            }
        });
    }
}
