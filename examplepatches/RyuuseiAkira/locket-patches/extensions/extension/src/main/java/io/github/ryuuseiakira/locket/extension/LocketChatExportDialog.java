// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketChatExportDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for searchable DM & Group Chat export (.txt & .json)

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
        ALL("All"),
        GROUPS("Groups"),
        DMS("DMs"),
        UNSENT("With unsent");

        final String label;

        ThreadFilter(String label) {
            this.label = label;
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
    private final Context appContext;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private View backdropView;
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
    private boolean userModifiedSelection;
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
        this.appContext = hostActivity.getApplicationContext();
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
        try {
            super.show();
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException t) {
            LocketLifecycle.unregisterDialog(this);
            LocketPatchesLogger.warn("Dialog", "LocketChatExportDialog show failed: " + t.getClass().getSimpleName());
        }
    }

    @Override
    public void dismiss() {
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
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(48);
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
        noteView.setText("Group chats export full local database history; 1-on-1 DMs include loaded messages + saved unsent vault.");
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
        LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow(), true);
        LocketSheetComponents.applyBottomSheetWindowInsets(
                backdropView, sheetContainer, theme.dp(28), 0, true);
        LocketSheetComponents.animateSheetEntrance(sheetContainer, theme.dp(56), 200L);
        reloadThreadsAsync(true);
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
        title.setText("Export conversations");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        titleCol.addView(title);

        headerSummaryView = new TextView(hostActivity);
        headerSummaryView.setText("Loading local groups & DM vault...");
        headerSummaryView.setTextColor(LocketTheme.COLOR_WHITE_60);
        headerSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        headerSummaryView.setTypeface(theme.fontMedium);
        headerSummaryView.setPadding(0, theme.dp(2), 0, 0);
        titleCol.addView(headerSummaryView);
        header.addView(titleCol);

        TextView syncBtn = new TextView(hostActivity);
        syncBtn.setText("Refresh");
        syncBtn.setContentDescription("Refresh conversations");
        syncBtn.setGravity(Gravity.CENTER);
        syncBtn.setMinimumHeight(theme.dp(44));
        syncBtn.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        syncBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        syncBtn.setTypeface(theme.fontBold);
        syncBtn.setPadding(theme.dp(12), theme.dp(8), theme.dp(12), theme.dp(8));
        GradientDrawable syncBg = new GradientDrawable();
        syncBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        syncBg.setCornerRadius(theme.dp(10));
        syncBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        syncBtn.setBackground(syncBg);
        LinearLayout.LayoutParams syncLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        syncLp.rightMargin = theme.dp(4);
        syncBtn.setLayoutParams(syncLp);
        syncBtn.setOnClickListener(v -> {
            if (!exporting) {
                reloadThreadsAsync(true);
            }
        });
        header.addView(syncBtn);

        View closeBtn = ui.buildCloseButton("Close export conversations", this::dismiss);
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
        search.setHint("Search group or friend name...");
        search.setContentDescription("Search group or friend conversations");
        search.setMinimumHeight(theme.dp(44));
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
        fmtLabel.setText("Format:");
        fmtLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        fmtLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        fmtLabel.setTypeface(theme.fontSemibold);
        fmtLabel.setPadding(theme.dp(4), 0, theme.dp(8), 0);
        formatRow.addView(fmtLabel);

        formatTxtChip = buildFormatOptionChip("Text (.txt)", LocketChatExporter.FORMAT_TXT);
        formatRow.addView(formatTxtChip);

        formatJsonChip = buildFormatOptionChip("JSON (.json)", LocketChatExporter.FORMAT_JSON);
        formatRow.addView(formatJsonChip);

        View spacer = new View(hostActivity);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        formatRow.addView(spacer);

        TextView selectAllBtn = buildMiniUtilityBtn("Select all", LocketTheme.COLOR_GOLD_LIGHT);
        selectAllBtn.setOnClickListener(v -> {
            userModifiedSelection = true;
            for (LocketChatExporter.ThreadSummary t : getFilteredThreads()) {
                selectedIds.add(t.id);
            }
            renderThreadList();
            refreshActionButtonsUi();
        });
        formatRow.addView(selectAllBtn);

        TextView clearBtn = buildMiniUtilityBtn("Clear", LocketTheme.COLOR_WHITE_60);
        clearBtn.setOnClickListener(v -> {
            userModifiedSelection = true;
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
        saveFileBtn.setText("Save file");
        saveFileBtn.setGravity(Gravity.CENTER);
        saveFileBtn.setMinimumHeight(theme.dp(48));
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
        exportShareBtn.setText("Export & share");
        exportShareBtn.setGravity(Gravity.CENTER);
        exportShareBtn.setMinimumHeight(theme.dp(48));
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
            chip.setText(filter.label);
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
            headerSummaryView.setText("Syncing conversations...");
        }
        IO_EXECUTOR.execute(() -> {
            final List<LocketChatExporter.ThreadSummary> localFirst =
                    LocketChatExporter.loadAvailableThreads(appContext);
            runOnUiSafe(() -> applyLoadedThreads(localFirst));

            if (requestJsSync) {
                LocketChatExporter.requestDmSnapshotFromJs(() -> IO_EXECUTOR.execute(() -> {
                    final List<LocketChatExporter.ThreadSummary> refreshed =
                            LocketChatExporter.loadAvailableThreads(appContext);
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
        if (!userModifiedSelection && !allThreads.isEmpty()) {
            selectedIds.addAll(validIds);
        }

        if (headerSummaryView != null) {
            String base = groupCount + (groupCount == 1 ? " group" : " groups")
                    + "  •  " + dmCount + (dmCount == 1 ? " DM" : " DMs");
            if (totalUnsent > 0) {
                base = base + "  •  " + totalUnsent + " [unsent]";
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
                    ? "No local Group Chats or loaded DM conversations found yet. Open a chat thread first, then tap Refresh."
                    : "No conversations match your current filter.");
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
        row.setMinimumHeight(theme.dp(48));
        row.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        row.setBackground(theme.buildRowRipple());
        row.setContentDescription(item.title + ", " + (isSelected ? "selected" : "not selected"));

        // Selection check indicator
        TextView checkBadge = new TextView(hostActivity);
        checkBadge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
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
                item.isGroup ? "[Group]" : "[DM]",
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
        meta.append(item.messageCount).append(item.messageCount == 1 ? " message" : " messages");
        if (item.unsentCount > 0) {
            meta.append("  •  ").append(item.unsentCount).append(" [unsent]");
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
            userModifiedSelection = true;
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
                exportShareBtn.setText("Exporting...");
            } else if (count > 0) {
                exportShareBtn.setText("Export & share (" + count + ")");
            } else {
                exportShareBtn.setText("Export & share");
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
        LocketAppLock.authenticateAction(
                hostActivity,
                "Export chat conversations",
                () -> performExportAndShare(chosen, fmt)
        );
    }

    private void performExportAndShare(final List<String> chosen, final String fmt) {
        if (exporting || chosen.isEmpty()) {
            return;
        }
        exporting = true;
        refreshActionButtonsUi();

        IO_EXECUTOR.execute(() -> {
            try {
                final File outFile = LocketChatExporter.exportThreadsToFile(appContext, chosen, fmt);
                mainHandler.post(() -> {
                    exporting = false;
                    if (isOriginalHostAlive()) {
                        refreshActionButtonsUi();
                    }
                    Activity liveHost = resolveLiveHostActivity();
                    if (liveHost != null) {
                        LocketChatExporter.shareExportFile(liveHost, outFile, fmt);
                    } else {
                        Toast.makeText(appContext, "Export ready — return to Locket to share", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException | RuntimeException ex) {
                LocketPatchesLogger.warn("ChatExport", "Export & share failed: " + ex.getMessage());
                mainHandler.post(() -> {
                    exporting = false;
                    if (isOriginalHostAlive()) {
                        refreshActionButtonsUi();
                    }
                    Activity liveHost = resolveLiveHostActivity();
                    Toast.makeText(
                            liveHost != null ? liveHost : appContext,
                            ex.getMessage() != null ? ex.getMessage() : "Chat export failed",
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
        LocketAppLock.authenticateAction(
                hostActivity,
                "Save chat export",
                () -> performExportToSafDocument(chosen, fmt)
        );
    }

    private void performExportToSafDocument(final List<String> chosen, final String fmt) {
        if (exporting || chosen.isEmpty()) {
            return;
        }
        Activity launchHost = resolveLiveHostActivity();
        if (launchHost == null) {
            return;
        }
        boolean isJson = LocketChatExporter.FORMAT_JSON.equalsIgnoreCase(fmt);
        Intent create = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        create.addCategory(Intent.CATEGORY_OPENABLE);
        create.setType(isJson ? "application/json" : "text/plain");
        create.putExtra(Intent.EXTRA_TITLE, "locket-chat-export." + (isJson ? "json" : "txt"));

        exporting = true;
        refreshActionButtonsUi();
        try {
            LocketResultActivity.launch(launchHost, create, (resultCode, data) -> {
                if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                    mainHandler.post(() -> {
                        exporting = false;
                        if (isOriginalHostAlive() && isShowing()) {
                            refreshActionButtonsUi();
                        }
                    });
                    return;
                }
                final Uri targetUri = data.getData();
                IO_EXECUTOR.execute(() -> {
                    try {
                        File staged = LocketChatExporter.exportThreadsToFile(appContext, chosen, fmt);
                        try (FileInputStream fis = new FileInputStream(staged);
                             OutputStream os = openOutputStreamCompat(targetUri)) {
                            if (os == null) {
                                throw new IOException("Could not open destination document");
                            }
                            byte[] buf = new byte[8192];
                            int n;
                            while ((n = fis.read(buf)) >= 0) {
                                os.write(buf, 0, n);
                            }
                            os.flush();
                        }
                        mainHandler.post(() -> {
                            exporting = false;
                            if (isOriginalHostAlive() && isShowing()) {
                                refreshActionButtonsUi();
                            }
                            Activity liveHost = resolveLiveHostActivity();
                            Toast.makeText(
                                    liveHost != null ? liveHost : appContext,
                                    "Saved chat export file",
                                    Toast.LENGTH_SHORT
                            ).show();
                        });
                    } catch (IOException | RuntimeException ex) {
                        LocketPatchesLogger.warn("ChatExport", "SAF chat export failed: " + ex.getMessage());
                        mainHandler.post(() -> {
                            exporting = false;
                            if (isOriginalHostAlive() && isShowing()) {
                                refreshActionButtonsUi();
                            }
                            Activity liveHost = resolveLiveHostActivity();
                            Toast.makeText(
                                    liveHost != null ? liveHost : appContext,
                                    "Save failed: " + ex.getMessage(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        });
                    }
                });
            });
        } catch (RuntimeException ex) {
            exporting = false;
            refreshActionButtonsUi();
            LocketPatchesLogger.warn("ChatExport", "Failed to launch SAF create document: " + ex.getMessage());
        }
    }

    private OutputStream openOutputStreamCompat(Uri uri) throws IOException {
        try {
            return appContext.getContentResolver().openOutputStream(uri, "wt");
        } catch (IllegalArgumentException unsupportedMode) {
            return appContext.getContentResolver().openOutputStream(uri, "w");
        }
    }

    private boolean isOriginalHostAlive() {
        return hostActivity != null && !hostActivity.isFinishing() && !hostActivity.isDestroyed();
    }

    private Activity resolveLiveHostActivity() {
        if (isOriginalHostAlive()) {
            return hostActivity;
        }
        return LocketPatchesEntry.getCurrentActivity();
    }

    private void runOnUiSafe(Runnable action) {
        if (!isOriginalHostAlive()) {
            return;
        }
        hostActivity.runOnUiThread(() -> {
            if (isOriginalHostAlive() && isShowing()) {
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
