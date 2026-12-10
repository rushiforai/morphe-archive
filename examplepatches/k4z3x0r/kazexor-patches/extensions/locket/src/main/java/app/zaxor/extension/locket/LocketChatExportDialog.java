/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketChatExportDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for searchable DM & Group Chat export (.txt & .json)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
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
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Bottom sheet launched from {@link LocketPatchesDialog} under {@code CHAT_EXPORT}, offering
 * live searchable selection of Group Chats and 1-on-1 DMs, `.txt` vs `.json` format toggle,
 * Select All / Clear controls, and one-tap FileProvider share or SAF file save.
 */
@SuppressWarnings("unused")
public final class LocketChatExportDialog extends Dialog {

    private enum ThreadFilter {
        ALL("Tất cả", "All"),
        GROUPS("Nhóm", "Groups"),
        DMS("Tin nhắn 1-1", "DMs"),
        UNSENT("Có thu hồi", "With unsent");

        final String viLabel;
        final String enLabel;

        ThreadFilter(String viLabel, String enLabel) {
            this.viLabel = viLabel;
            this.enLabel = enLabel;
        }

        String displayLabel() {
            return LocketI18n.tr(viLabel, enLabel);
        }
    }

    private static final DateTimeFormatter SHORT_DATE_FMT =
            DateTimeFormatter.ofPattern("MMM d, HH:mm", Locale.US)
                    .withZone(ZoneId.systemDefault());

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketChatExportIO");
        t.setDaemon(true);
        return t;
    });

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;

    private View sheetContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    private TextView headerSummaryView;
    private LinearLayout filterChipsRow;
    private TextView formatTxtChip;
    private TextView formatJsonChip;
    private LinearLayout listCard;
    private TextView exportShareBtn;
    private TextView saveFileBtn;

    private final Set<String> selectedIds = new LinkedHashSet<>();
    private List<LocketChatExporter.ThreadSummary> allThreads = new ArrayList<>();
    private ThreadFilter activeFilter = ThreadFilter.ALL;
    private String searchQuery = "";
    private String selectedFormat = LocketChatExporter.FORMAT_TXT;
    private boolean initialAutoSelectionDone;
    private boolean exporting;

    public static void show(Activity hostActivity) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        new LocketChatExportDialog(hostActivity, new LocketTheme(hostActivity)).show();
    }

    public LocketChatExportDialog(Activity hostActivity, LocketTheme theme) {
        super(hostActivity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = hostActivity;
        this.theme = theme != null ? theme : new LocketTheme(hostActivity);
        this.ui = new LocketSheetComponents(this.theme);
        setCanceledOnTouchOutside(true);

        String configuredFormat = LocketPatchesSettings.getOptionString(LocketPatchOption.CHAT_EXPORT_FORMAT);
        if (LocketChatExporter.FORMAT_JSON.equalsIgnoreCase(configuredFormat)) {
            this.selectedFormat = LocketChatExporter.FORMAT_JSON;
        } else {
            this.selectedFormat = LocketChatExporter.FORMAT_TXT;
        }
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
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(48);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= 30) {
                topInset = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).top;
                bottomInset = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime()).bottom;
            } else {
                topInset = legacyTopInset(insets);
                bottomInset = legacyBottomInset(insets);
            }
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) sheet.getLayoutParams();
            lp.topMargin = topInset + theme.dp(28);
            sheet.setLayoutParams(lp);
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        LinearLayout dragRegion = new LinearLayout(hostActivity);
        dragRegion.setOrientation(LinearLayout.VERTICAL);
        dragRegion.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dragRegion.addView(ui.buildGrabber());
        dragRegion.addView(buildHeader());
        attachSwipeToDismiss(dragRegion);
        sheet.addView(dragRegion);

        sheet.addView(buildControlsBar());

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout scrollContent = new LinearLayout(hostActivity);
        scrollContent.setOrientation(LinearLayout.VERTICAL);
        scrollContent.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scrollContent.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(12));

        // Scope banner note
        LinearLayout noteCard = ui.buildCard();
        noteCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        noteCard.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        TextView noteView = new TextView(hostActivity);
        noteView.setText(LocketI18n.tr(
                "Nhóm chat xuất toàn bộ lịch sử cơ sở dữ liệu cục bộ; tin nhắn 1-1 gồm tin đã nạp + kho tin nhắn thu hồi đã lưu.",
                "Group chats export full local database history; 1-on-1 DMs include loaded messages + saved unsent vault."
        ));
        noteView.setTextColor(LocketTheme.COLOR_WHITE_60);
        noteView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        noteView.setTypeface(theme.fontMedium);
        noteCard.addView(noteView);
        scrollContent.addView(noteCard);

        listCard = ui.buildCard();
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = theme.dp(12);
        listCard.setLayoutParams(listLp);
        scrollContent.addView(listCard);

        scroll.addView(scrollContent);
        sheet.addView(scroll);

        sheet.addView(buildFooterBar());

        backdrop.addView(sheet);
        setContentView(backdrop);

        renderFilterChips();
        refreshFormatChipsUi();
        refreshActionButtonsUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(56));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(200L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
        reloadThreadsAsync(true);
    }

    @Override
    protected void onStop() {
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(6), theme.dp(16), theme.dp(8));

        LinearLayout titleCol = new LinearLayout(hostActivity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Xuất lịch sử hội thoại", "Export conversations"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        titleCol.addView(title);

        headerSummaryView = new TextView(hostActivity);
        headerSummaryView.setText(LocketI18n.tr("Đang nạp nhóm chat & kho tin nhắn 1-1...", "Loading local groups & DM vault..."));
        headerSummaryView.setTextColor(LocketTheme.COLOR_WHITE_60);
        headerSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        headerSummaryView.setTypeface(theme.fontMedium);
        headerSummaryView.setPadding(0, theme.dp(2), 0, 0);
        titleCol.addView(headerSummaryView);
        header.addView(titleCol);

        TextView syncBtn = new TextView(hostActivity);
        syncBtn.setText(LocketI18n.tr("Làm mới", "Refresh"));
        syncBtn.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        syncBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        syncBtn.setTypeface(theme.fontBold);
        syncBtn.setPadding(theme.dp(11), theme.dp(6), theme.dp(11), theme.dp(6));
        GradientDrawable syncBg = new GradientDrawable();
        syncBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        syncBg.setCornerRadius(theme.dp(10));
        syncBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        syncBtn.setBackground(syncBg);
        LinearLayout.LayoutParams syncLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        syncLp.rightMargin = theme.dp(8);
        syncBtn.setLayoutParams(syncLp);
        syncBtn.setOnClickListener(v -> {
            if (!exporting) {
                reloadThreadsAsync(true);
            }
        });
        header.addView(syncBtn);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(14));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        return header;
    }

    private View buildControlsBar() {
        LinearLayout bar = new LinearLayout(hostActivity);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bar.setPadding(theme.dp(16), theme.dp(2), theme.dp(16), theme.dp(8));

        EditText search = new EditText(hostActivity);
        search.setHint(LocketI18n.tr("Tìm tên nhóm hoặc bạn bè...", "Search group or friend name..."));
        search.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        search.setTextColor(LocketTheme.COLOR_WHITE);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setTypeface(theme.fontMedium);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(LocketTheme.COLOR_CARD_BG);
        searchBg.setCornerRadius(theme.dp(14));
        searchBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        search.setBackground(searchBg);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                searchQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                renderThreadList();
            }
        });
        bar.addView(search);

        // Filter chips + Select All / Clear row
        HorizontalScrollView chipScroll = new HorizontalScrollView(hostActivity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = theme.dp(9);
        chipScroll.setLayoutParams(scrollLp);

        filterChipsRow = new LinearLayout(hostActivity);
        filterChipsRow.setOrientation(LinearLayout.HORIZONTAL);
        filterChipsRow.setGravity(Gravity.CENTER_VERTICAL);
        chipScroll.addView(filterChipsRow);
        bar.addView(chipScroll);

        // Format selector + Bulk selection row
        LinearLayout formatRow = new LinearLayout(hostActivity);
        formatRow.setOrientation(LinearLayout.HORIZONTAL);
        formatRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams fmtRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fmtRowLp.topMargin = theme.dp(9);
        formatRow.setLayoutParams(fmtRowLp);

        TextView fmtLabel = new TextView(hostActivity);
        fmtLabel.setText(LocketI18n.tr("Định dạng:", "Format:"));
        fmtLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        fmtLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        fmtLabel.setTypeface(theme.fontSemibold);
        fmtLabel.setPadding(theme.dp(4), 0, theme.dp(8), 0);
        formatRow.addView(fmtLabel);

        formatTxtChip = buildFormatOptionChip(LocketI18n.tr("Văn bản (.txt)", "Text (.txt)"), LocketChatExporter.FORMAT_TXT);
        formatRow.addView(formatTxtChip);

        formatJsonChip = buildFormatOptionChip("JSON (.json)", LocketChatExporter.FORMAT_JSON);
        formatRow.addView(formatJsonChip);

        View spacer = new View(hostActivity);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        formatRow.addView(spacer);

        TextView selectAllBtn = buildMiniUtilityBtn(LocketI18n.tr("Chọn hết", "Select all"), LocketTheme.COLOR_GOLD_LIGHT);
        selectAllBtn.setOnClickListener(v -> {
            for (LocketChatExporter.ThreadSummary t : getFilteredThreads()) {
                selectedIds.add(t.id);
            }
            renderThreadList();
            refreshActionButtonsUi();
        });
        formatRow.addView(selectAllBtn);

        TextView clearBtn = buildMiniUtilityBtn(LocketI18n.tr("Bỏ chọn", "Clear"), LocketTheme.COLOR_WHITE_60);
        clearBtn.setOnClickListener(v -> {
            selectedIds.clear();
            renderThreadList();
            refreshActionButtonsUi();
        });
        formatRow.addView(clearBtn);

        bar.addView(formatRow);
        return bar;
    }

    private View buildFooterBar() {
        LinearLayout footer = new LinearLayout(hostActivity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        footer.setPadding(theme.dp(16), theme.dp(10), theme.dp(16), theme.dp(16));

        saveFileBtn = new TextView(hostActivity);
        saveFileBtn.setText(LocketI18n.tr("Lưu tệp", "Save file"));
        saveFileBtn.setGravity(Gravity.CENTER);
        saveFileBtn.setTextColor(LocketTheme.COLOR_WHITE);
        saveFileBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        saveFileBtn.setTypeface(theme.fontBold);
        saveFileBtn.setPadding(theme.dp(16), theme.dp(13), theme.dp(16), theme.dp(13));
        GradientDrawable saveBg = new GradientDrawable();
        saveBg.setColor(LocketTheme.COLOR_CARD_BG);
        saveBg.setCornerRadius(theme.dp(14));
        saveBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        saveFileBtn.setBackground(saveBg);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.rightMargin = theme.dp(10);
        saveFileBtn.setLayoutParams(saveLp);
        saveFileBtn.setOnClickListener(v -> exportToSafDocument());
        footer.addView(saveFileBtn);

        exportShareBtn = new TextView(hostActivity);
        exportShareBtn.setText(LocketI18n.tr("Xuất & chia sẻ", "Export & share"));
        exportShareBtn.setGravity(Gravity.CENTER);
        exportShareBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        exportShareBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        exportShareBtn.setTypeface(theme.fontBold);
        exportShareBtn.setPadding(theme.dp(16), theme.dp(13), theme.dp(16), theme.dp(13));
        GradientDrawable shareBg = new GradientDrawable();
        shareBg.setColor(LocketTheme.COLOR_GOLD);
        shareBg.setCornerRadius(theme.dp(14));
        exportShareBtn.setBackground(shareBg);
        exportShareBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        exportShareBtn.setOnClickListener(v -> exportAndShare());
        footer.addView(exportShareBtn);

        return footer;
    }

    private TextView buildFormatOptionChip(String label, final String formatCode) {
        TextView chip = new TextView(hostActivity);
        chip.setText(label);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setPadding(theme.dp(10), theme.dp(5), theme.dp(10), theme.dp(5));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = theme.dp(6);
        chip.setLayoutParams(lp);
        chip.setOnClickListener(v -> {
            selectedFormat = formatCode;
            LocketPatchesSettings.setOptionString(
                    hostActivity,
                    LocketPatchOption.CHAT_EXPORT_FORMAT,
                    formatCode
            );
            refreshFormatChipsUi();
        });
        return chip;
    }

    private TextView buildMiniUtilityBtn(String label, int textColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(theme.fontBold);
        btn.setPadding(theme.dp(9), theme.dp(5), theme.dp(9), theme.dp(5));
        btn.setBackground(theme.buildValueChipBackground());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(6);
        btn.setLayoutParams(lp);
        return btn;
    }

    private void refreshFormatChipsUi() {
        styleSelectableChip(formatTxtChip, LocketChatExporter.FORMAT_TXT.equals(selectedFormat));
        styleSelectableChip(formatJsonChip, LocketChatExporter.FORMAT_JSON.equals(selectedFormat));
    }

    private void styleSelectableChip(TextView chip, boolean selected) {
        if (chip == null) {
            return;
        }
        chip.setTextColor(selected ? LocketTheme.COLOR_SHEET_BG : LocketTheme.COLOR_WHITE);
        chip.setTypeface(selected ? theme.fontBold : theme.fontSemibold);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(selected ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_CARD_BG);
        bg.setCornerRadius(theme.dp(12));
        if (!selected) {
            bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        }
        chip.setBackground(bg);
    }

    private void renderFilterChips() {
        filterChipsRow.removeAllViews();
        for (final ThreadFilter filter : ThreadFilter.values()) {
            boolean active = filter == activeFilter;
            TextView chip = new TextView(hostActivity);
            chip.setText(filter.displayLabel());
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setPadding(theme.dp(13), theme.dp(6), theme.dp(13), theme.dp(6));
            styleSelectableChip(chip, active);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = theme.dp(8);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> {
                activeFilter = filter;
                renderFilterChips();
                renderThreadList();
            });
            filterChipsRow.addView(chip);
        }
    }

    private void reloadThreadsAsync(final boolean requestJsSync) {
        if (headerSummaryView != null) {
            headerSummaryView.setText(LocketI18n.tr("Đang đồng bộ hội thoại...", "Syncing conversations..."));
        }
        IO_EXECUTOR.execute(() -> {
            final List<LocketChatExporter.ThreadSummary> localFirst =
                    LocketChatExporter.loadAvailableThreads(hostActivity);
            runOnUiSafe(() -> applyLoadedThreads(localFirst));

            if (requestJsSync) {
                LocketChatExporter.requestDmSnapshotFromJs(() -> IO_EXECUTOR.execute(() -> {
                    final List<LocketChatExporter.ThreadSummary> refreshed =
                            LocketChatExporter.loadAvailableThreads(hostActivity);
                    runOnUiSafe(() -> applyLoadedThreads(refreshed));
                }));
            }
        });
    }

    private void applyLoadedThreads(List<LocketChatExporter.ThreadSummary> loaded) {
        this.allThreads = loaded != null ? loaded : new ArrayList<>();
        Set<String> validIds = new LinkedHashSet<>();
        int groupCount = 0;
        int dmCount = 0;
        int totalUnsent = 0;
        for (LocketChatExporter.ThreadSummary t : allThreads) {
            validIds.add(t.id);
            if (t.isGroup) {
                groupCount++;
            } else {
                dmCount++;
            }
            totalUnsent += t.unsentCount;
        }
        selectedIds.retainAll(validIds);
        if (!initialAutoSelectionDone && !allThreads.isEmpty()) {
            initialAutoSelectionDone = true;
            selectedIds.addAll(validIds);
        }

        if (headerSummaryView != null) {
            String base = LocketI18n.tr(
                    groupCount + " nhóm  •  " + dmCount + " hội thoại 1-1",
                    groupCount + (groupCount == 1 ? " group" : " groups")
                            + "  •  " + dmCount + (dmCount == 1 ? " DM" : " DMs")
            );
            if (totalUnsent > 0) {
                base = base + "  •  " + totalUnsent + LocketI18n.tr(" [đã thu hồi]", " [unsent]");
            }
            headerSummaryView.setText(base);
        }
        renderThreadList();
        refreshActionButtonsUi();
    }

    private List<LocketChatExporter.ThreadSummary> getFilteredThreads() {
        List<LocketChatExporter.ThreadSummary> out = new ArrayList<>();
        for (LocketChatExporter.ThreadSummary t : allThreads) {
            if (activeFilter == ThreadFilter.GROUPS && !t.isGroup) {
                continue;
            }
            if (activeFilter == ThreadFilter.DMS && t.isGroup) {
                continue;
            }
            if (activeFilter == ThreadFilter.UNSENT && t.unsentCount <= 0) {
                continue;
            }
            if (!searchQuery.isEmpty()) {
                String titleLower = t.title.toLowerCase(Locale.US);
                String idLower = t.id.toLowerCase(Locale.US);
                if (!titleLower.contains(searchQuery) && !idLower.contains(searchQuery)) {
                    continue;
                }
            }
            out.add(t);
        }
        return out;
    }

    private void renderThreadList() {
        listCard.removeAllViews();
        List<LocketChatExporter.ThreadSummary> visible = getFilteredThreads();
        if (visible.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(allThreads.isEmpty()
                    ? LocketI18n.tr(
                            "Chưa có nhóm chat hoặc hội thoại 1-1 nào được nạp. Hãy mở một cuộc trò chuyện trước rồi bấm Làm mới.",
                            "No local Group Chats or loaded DM conversations found yet. Open a chat thread first, then tap Refresh."
                    )
                    : LocketI18n.tr(
                            "Không có hội thoại nào khớp bộ lọc hiện tại.",
                            "No conversations match your current filter."
                    ));
            empty.setTextColor(LocketTheme.COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            empty.setTypeface(theme.fontMedium);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(theme.dp(20), theme.dp(28), theme.dp(20), theme.dp(28));
            listCard.addView(empty);
            return;
        }

        for (int i = 0; i < visible.size(); i++) {
            if (i > 0) {
                View divider = new View(hostActivity);
                divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1);
                dlp.leftMargin = theme.dp(14);
                dlp.rightMargin = theme.dp(14);
                divider.setLayoutParams(dlp);
                listCard.addView(divider);
            }
            listCard.addView(buildThreadRow(visible.get(i)));
        }
    }

    private View buildThreadRow(final LocketChatExporter.ThreadSummary item) {
        final boolean isSelected = selectedIds.contains(item.id);

        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        row.setBackground(theme.buildRowRipple());

        // Selection check indicator
        TextView checkBadge = new TextView(hostActivity);
        checkBadge.setText(isSelected ? "✓" : "");
        checkBadge.setGravity(Gravity.CENTER);
        checkBadge.setTextColor(LocketTheme.COLOR_SHEET_BG);
        checkBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        checkBadge.setTypeface(theme.fontBold);
        GradientDrawable checkBg = new GradientDrawable();
        checkBg.setShape(GradientDrawable.OVAL);
        if (isSelected) {
            checkBg.setColor(LocketTheme.COLOR_GOLD);
        } else {
            checkBg.setColor(LocketTheme.COLOR_WHITE_06);
            checkBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        }
        checkBadge.setBackground(checkBg);
        LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(theme.dp(24), theme.dp(24));
        checkLp.rightMargin = theme.dp(12);
        checkBadge.setLayoutParams(checkLp);
        row.addView(checkBadge);

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout titleRow = new LinearLayout(hostActivity);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(hostActivity);
        titleView.setText(item.title);
        titleView.setTextColor(LocketTheme.COLOR_WHITE);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        titleView.setTypeface(theme.fontSemibold);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(titleView);

        TextView kindPill = ui.buildPill(
                item.isGroup ? LocketI18n.tr("[Nhóm]", "[Group]") : LocketI18n.tr("[1-1]", "[DM]"),
                item.isGroup ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_WHITE_08,
                item.isGroup ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE_60
        );
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = theme.dp(8);
        kindPill.setLayoutParams(pillLp);
        titleRow.addView(kindPill);
        textCol.addView(titleRow);

        StringBuilder meta = new StringBuilder();
        meta.append(item.messageCount).append(LocketI18n.tr(" tin nhắn", item.messageCount == 1 ? " message" : " messages"));
        if (item.unsentCount > 0) {
            meta.append("  •  ").append(item.unsentCount).append(LocketI18n.tr(" [đã thu hồi]", " [unsent]"));
        }
        if (item.lastTimestampMs > 0L) {
            meta.append("  •  ").append(SHORT_DATE_FMT.format(Instant.ofEpochMilli(item.lastTimestampMs)));
        }

        TextView subView = new TextView(hostActivity);
        subView.setText(meta.toString());
        subView.setTextColor(item.unsentCount > 0 ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE_60);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subView.setTypeface(theme.fontMedium);
        subView.setPadding(0, theme.dp(3), 0, 0);
        textCol.addView(subView);
        row.addView(textCol);

        row.setOnClickListener(v -> {
            if (selectedIds.contains(item.id)) {
                selectedIds.remove(item.id);
            } else {
                selectedIds.add(item.id);
            }
            renderThreadList();
            refreshActionButtonsUi();
        });
        return row;
    }

    private void refreshActionButtonsUi() {
        int count = selectedIds.size();
        boolean canExport = count > 0 && !exporting;
        if (exportShareBtn != null) {
            exportShareBtn.setEnabled(canExport);
            exportShareBtn.setAlpha(canExport ? 1f : 0.45f);
            if (exporting) {
                exportShareBtn.setText(LocketI18n.tr("Đang xuất...", "Exporting..."));
            } else if (count > 0) {
                exportShareBtn.setText(LocketI18n.tr("Xuất & chia sẻ (" + count + ")", "Export & share (" + count + ")"));
            } else {
                exportShareBtn.setText(LocketI18n.tr("Xuất & chia sẻ", "Export & share"));
            }
        }
        if (saveFileBtn != null) {
            saveFileBtn.setEnabled(canExport);
            saveFileBtn.setAlpha(canExport ? 1f : 0.45f);
        }
    }

    private void exportAndShare() {
        if (exporting || selectedIds.isEmpty()) {
            return;
        }
        final List<String> chosen = new ArrayList<>(selectedIds);
        final String fmt = selectedFormat;
        exporting = true;
        refreshActionButtonsUi();

        IO_EXECUTOR.execute(() -> {
            try {
                final File outFile = LocketChatExporter.exportThreadsToFile(hostActivity, chosen, fmt);
                runOnUiSafe(() -> {
                    exporting = false;
                    refreshActionButtonsUi();
                    LocketChatExporter.shareExportFile(hostActivity, outFile, fmt);
                });
            } catch (IOException | RuntimeException ex) {
                LocketPatchesLogger.warn("ChatExport", "Export & share failed: " + ex.getMessage());
                runOnUiSafe(() -> {
                    exporting = false;
                    refreshActionButtonsUi();
                    Toast.makeText(
                            hostActivity,
                            ex.getMessage() != null ? ex.getMessage() : LocketI18n.tr("Xuất hội thoại thất bại", "Chat export failed"),
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        });
    }

    private void exportToSafDocument() {
        if (exporting || selectedIds.isEmpty()) {
            return;
        }
        final List<String> chosen = new ArrayList<>(selectedIds);
        final String fmt = selectedFormat;
        boolean isJson = LocketChatExporter.FORMAT_JSON.equalsIgnoreCase(fmt);
        Intent create = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        create.addCategory(Intent.CATEGORY_OPENABLE);
        create.setType(isJson ? "application/json" : "text/plain");
        create.putExtra(Intent.EXTRA_TITLE, "locket-chat-export." + (isJson ? "json" : "txt"));

        LocketResultActivity.launch(hostActivity, create, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return;
            }
            final Uri targetUri = data.getData();
            // Open OutputStream synchronously BEFORE LocketResultActivity finishes (Android 15 SAF grant).
            final OutputStream openedOs;
            try {
                openedOs = openOutputStreamCompat(targetUri);
            } catch (IOException | RuntimeException ex) {
                LocketPatchesLogger.warn("ChatExport", "Failed opening SAF destination: " + ex.getMessage());
                runOnUiSafe(() -> Toast.makeText(
                        hostActivity,
                        LocketI18n.tr("Lưu thất bại: ", "Save failed: ") + ex.getMessage(),
                        Toast.LENGTH_SHORT
                ).show());
                return;
            }
            if (openedOs == null) {
                runOnUiSafe(() -> Toast.makeText(
                        hostActivity,
                        LocketI18n.tr("Không thể mở tệp đích", "Could not open destination document"),
                        Toast.LENGTH_SHORT
                ).show());
                return;
            }
            runOnUiSafe(() -> {
                exporting = true;
                refreshActionButtonsUi();
            });
            IO_EXECUTOR.execute(() -> {
                try (OutputStream os = openedOs) {
                    File staged = LocketChatExporter.exportThreadsToFile(hostActivity, chosen, fmt);
                    try (FileInputStream fis = new FileInputStream(staged)) {
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = fis.read(buf)) >= 0) {
                            os.write(buf, 0, n);
                        }
                        os.flush();
                    }
                    runOnUiSafe(() -> {
                        exporting = false;
                        refreshActionButtonsUi();
                        Toast.makeText(hostActivity, LocketI18n.tr("Đã lưu tệp lịch sử chat", "Saved chat export file"), Toast.LENGTH_SHORT).show();
                    });
                } catch (IOException | RuntimeException ex) {
                    LocketPatchesLogger.warn("ChatExport", "SAF chat export failed: " + ex.getMessage());
                    runOnUiSafe(() -> {
                        exporting = false;
                        refreshActionButtonsUi();
                        Toast.makeText(
                                hostActivity,
                                LocketI18n.tr("Lưu thất bại: ", "Save failed: ") + ex.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    });
                }
            });
        });
    }

    private OutputStream openOutputStreamCompat(Uri uri) throws IOException {
        try {
            return hostActivity.getContentResolver().openOutputStream(uri, "wt");
        } catch (IllegalArgumentException unsupportedMode) {
            return hostActivity.getContentResolver().openOutputStream(uri, "w");
        }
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
    private static int legacyTopInset(WindowInsets insets) {
        return insets.getSystemWindowInsetTop();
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
