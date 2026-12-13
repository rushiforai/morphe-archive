/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketRemoteConfigDialog.java
// Java / Android API 26+ / Locket-styled bottom-sheet Firebase Remote Config explorer & typed override editor

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Native explorer sheet for browsing live Firebase Remote Config keys, filtering by type or
 * modification state, toggling booleans inline, and editing numbers, JSON, or strings with
 * validation. Persists overrides into {@link LocketRemoteConfigStore}.
 */
final class LocketRemoteConfigDialog extends Dialog {

    private enum FilterMode {
        ALL("All"),
        MODIFIED("Modified"),
        BOOL("Bool"),
        JSON("JSON");

        final String label;

        FilterMode(String label) {
            this.label = label;
        }
    }

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;

    private View sheetContainer;
    private LinearLayout listCard;
    private LinearLayout chipsRow;
    private LinearLayout presetsRow;
    private TextView countSummary;
    private TextView resetAllBtn;
    private FilterMode activeFilter = FilterMode.ALL;
    private String searchQuery = "";
    private List<LocketRemoteConfigStore.RcEntry> allEntries = new ArrayList<>();

    LocketRemoteConfigDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        this.onChanged = onChanged;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        reloadEntries();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(LocketTheme.COLOR_BACKDROP));
        }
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
    }

    @SuppressWarnings("deprecation")
    private static int legacyTopInset(WindowInsets insets) {
        return insets.getSystemWindowInsetTop();
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(44);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets sys = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                topInset = sys.top;
                bottomInset = sys.bottom;
            } else {
                topInset = legacyTopInset(insets);
                bottomInset = legacyBottomInset(insets);
            }
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) sheet.getLayoutParams();
            lp.topMargin = topInset + theme.dp(24);
            sheet.setLayoutParams(lp);
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        sheet.addView(ui.buildGrabber());
        sheet.addView(buildHeader());
        sheet.addView(buildSearchAndFilters());

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(24));

        listCard = ui.buildCard();
        content.addView(listCard);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(8));

        LinearLayout col = new LinearLayout(hostActivity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Trình duyệt Remote Config", "Remote Config Explorer"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        col.addView(title);

        countSummary = new TextView(hostActivity);
        countSummary.setTextColor(LocketTheme.COLOR_WHITE_60);
        countSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        countSummary.setTypeface(theme.fontMedium);
        countSummary.setPadding(0, theme.dp(2), 0, 0);
        col.addView(countSummary);
        header.addView(col);

        resetAllBtn = new TextView(hostActivity);
        resetAllBtn.setText(LocketI18n.tr("Đặt lại hết", "Reset all"));
        resetAllBtn.setTextColor(LocketTheme.COLOR_DANGER);
        resetAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        resetAllBtn.setTypeface(theme.fontBold);
        resetAllBtn.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
        GradientDrawable resetBg = new GradientDrawable();
        resetBg.setColor(LocketTheme.COLOR_DANGER_TINT);
        resetBg.setCornerRadius(theme.dp(10));
        resetAllBtn.setBackground(resetBg);
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resetLp.rightMargin = theme.dp(8);
        resetAllBtn.setLayoutParams(resetLp);
        resetAllBtn.setOnClickListener(v -> {
            LocketRemoteConfigStore.clearAll(hostActivity);
            notifyChange();
            reloadEntries();
            Toast.makeText(
                    hostActivity,
                    LocketI18n.tr("Đã xóa toàn bộ ghi đè Remote Config", "Cleared all Remote Config overrides"),
                    Toast.LENGTH_SHORT
            ).show();
        });
        header.addView(resetAllBtn);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(14));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        return header;
    }

    private View buildSearchAndFilters() {
        LinearLayout container = new LinearLayout(hostActivity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(8));

        EditText search = new EditText(hostActivity);
        search.setHint(LocketI18n.tr("Tìm khóa hoặc giá trị Remote Config...", "Search Remote Config keys or values..."));
        search.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        search.setTextColor(LocketTheme.COLOR_WHITE);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setTypeface(theme.fontMedium);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_CARD_BG);
        bg.setCornerRadius(theme.dp(14));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        search.setBackground(bg);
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
                renderFilteredList();
            }
        });
        container.addView(search);

        HorizontalScrollView chipScroll = new HorizontalScrollView(hostActivity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = theme.dp(10);
        chipScroll.setLayoutParams(scrollLp);

        chipsRow = new LinearLayout(hostActivity);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipScroll.addView(chipsRow);
        container.addView(chipScroll);
        renderFilterChips();

        TextView presetHdr = new TextView(hostActivity);
        presetHdr.setText(LocketI18n.tr("Cờ ẩn đã xác minh (1 chạm):", "Verified Hidden Lab Presets (1-tap):"));
        presetHdr.setTextColor(LocketTheme.COLOR_WHITE_60);
        presetHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        presetHdr.setTypeface(theme.fontSemibold);
        presetHdr.setPadding(theme.dp(2), theme.dp(8), 0, theme.dp(4));
        container.addView(presetHdr);

        HorizontalScrollView presetScroll = new HorizontalScrollView(hostActivity);
        presetScroll.setHorizontalScrollBarEnabled(false);
        presetsRow = new LinearLayout(hostActivity);
        presetsRow.setOrientation(LinearLayout.HORIZONTAL);
        presetScroll.addView(presetsRow);
        container.addView(presetScroll);
        renderVerifiedPresets();

        return container;
    }

    private void renderVerifiedPresets() {
        if (presetsRow == null) return;
        presetsRow.removeAllViews();
        java.util.Map<String, String> overrides = LocketRemoteConfigStore.getAllOverrides();
        for (final String[] spec : LocketRemoteConfigStore.VERIFIED_LAB_PRESETS) {
            final String key = spec[0];
            final String targetVal = spec[1];
            final String label = LocketI18n.tr(spec[2], spec[3]);
            final boolean active = targetVal.equalsIgnoreCase(overrides.get(key));

            TextView chip = new TextView(hostActivity);
            chip.setText((active ? "✓ " : "+ ") + label);
            chip.setTextColor(active ? LocketTheme.COLOR_SHEET_BG : LocketTheme.COLOR_WHITE);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            chip.setTypeface(active ? theme.fontBold : theme.fontMedium);
            chip.setPadding(theme.dp(11), theme.dp(5), theme.dp(11), theme.dp(5));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_CARD_BG);
            bg.setCornerRadius(theme.dp(14));
            if (!active) {
                bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
            }
            chip.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = theme.dp(6);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> {
                if (active) {
                    LocketRemoteConfigStore.removeOverride(hostActivity, key);
                } else {
                    LocketRemoteConfigStore.setOverride(hostActivity, key, targetVal);
                }
                notifyChange();
                reloadEntries();
            });
            presetsRow.addView(chip);
        }
    }

    private void renderFilterChips() {
        chipsRow.removeAllViews();
        for (final FilterMode mode : FilterMode.values()) {
            boolean selected = mode == activeFilter;
            TextView chip = new TextView(hostActivity);
            String chipText = mode == FilterMode.ALL
                    ? LocketI18n.tr("Tất cả", "All")
                    : (mode == FilterMode.MODIFIED ? LocketI18n.tr("Đã sửa", "Modified") : mode.label);
            chip.setText(chipText);
            chip.setTextColor(selected ? LocketTheme.COLOR_SHEET_BG : LocketTheme.COLOR_WHITE);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setTypeface(selected ? theme.fontBold : theme.fontSemibold);
            chip.setPadding(theme.dp(14), theme.dp(6), theme.dp(14), theme.dp(6));
            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setColor(selected ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_CARD_BG);
            chipBg.setCornerRadius(theme.dp(16));
            if (!selected) {
                chipBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
            }
            chip.setBackground(chipBg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = theme.dp(8);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> {
                activeFilter = mode;
                renderFilterChips();
                renderFilteredList();
            });
            chipsRow.addView(chip);
        }
    }

    private void reloadEntries() {
        allEntries = LocketRemoteConfigStore.getAllEntries();
        int modifiedCount = LocketRemoteConfigStore.getOverrideCount();
        countSummary.setText(LocketI18n.isVietnamese()
                ? (allEntries.size() + " khóa  •  " + modifiedCount + " đang ghi đè  •  Native tức thì / JS cần khởi động lại")
                : (allEntries.size() + " keys  •  " + modifiedCount + " overridden  •  Native live / JS on restart"));
        resetAllBtn.setVisibility(modifiedCount > 0 ? View.VISIBLE : View.GONE);
        renderVerifiedPresets();
        renderFilteredList();
    }

    private void renderFilteredList() {
        listCard.removeAllViews();
        List<LocketRemoteConfigStore.RcEntry> visible = new ArrayList<>();
        for (LocketRemoteConfigStore.RcEntry entry : allEntries) {
            if (!matchesFilter(entry)) {
                continue;
            }
            if (!searchQuery.isEmpty()) {
                String k = entry.key.toLowerCase(Locale.US);
                String v = entry.effectiveValue.toLowerCase(Locale.US);
                if (!k.contains(searchQuery) && !v.contains(searchQuery)) {
                    continue;
                }
            }
            visible.add(entry);
        }

        if (visible.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(allEntries.isEmpty()
                    ? LocketI18n.tr(
                            "Chưa tải được khóa Firebase Remote Config nào. Hãy mở Locket một lần rồi quay lại.",
                            "No Firebase Remote Config keys loaded yet. Open Locket once and return here."
                    )
                    : LocketI18n.tr("Không có khóa nào khớp bộ lọc hiện tại.", "No keys match your current filter."));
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
            listCard.addView(buildEntryRow(visible.get(i)));
        }
    }

    private boolean matchesFilter(LocketRemoteConfigStore.RcEntry entry) {
        switch (activeFilter) {
            case MODIFIED:
                return entry.modified;
            case BOOL:
                return entry.kind == LocketRemoteConfigStore.ValueKind.BOOL;
            case JSON:
                return entry.kind == LocketRemoteConfigStore.ValueKind.JSON;
            case ALL:
            default:
                return true;
        }
    }

    private View buildEntryRow(final LocketRemoteConfigStore.RcEntry entry) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        row.setBackground(theme.buildRowRipple());

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        LinearLayout keyRow = new LinearLayout(hostActivity);
        keyRow.setOrientation(LinearLayout.HORIZONTAL);
        keyRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView keyText = new TextView(hostActivity);
        keyText.setText(entry.key);
        keyText.setTextColor(entry.modified ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE);
        keyText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        keyText.setTypeface(theme.fontSemibold);
        keyText.setSingleLine(true);
        keyText.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        keyText.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        keyRow.addView(keyText);

        if (entry.modified) {
            TextView modPill = ui.buildPill(
                    LocketI18n.tr("ĐÃ SỬA", "MOD"),
                    LocketTheme.COLOR_GOLD_TINT,
                    LocketTheme.COLOR_GOLD
            );
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            plp.leftMargin = theme.dp(6);
            modPill.setLayoutParams(plp);
            keyRow.addView(modPill);
        }
        textCol.addView(keyRow);

        TextView valPreview = new TextView(hostActivity);
        String preview = entry.effectiveValue.replace('\n', ' ').trim();
        if (preview.isEmpty()) {
            preview = LocketI18n.tr("(trống)", "(empty)");
        }
        valPreview.setText(preview);
        valPreview.setTextColor(LocketTheme.COLOR_WHITE_60);
        valPreview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        valPreview.setTypeface(Typeface.MONOSPACE);
        valPreview.setSingleLine(true);
        valPreview.setEllipsize(TextUtils.TruncateAt.END);
        valPreview.setPadding(0, theme.dp(3), 0, 0);
        textCol.addView(valPreview);
        row.addView(textCol);

        if (entry.kind == LocketRemoteConfigStore.ValueKind.BOOL) {
            boolean currentBool = "true".equalsIgnoreCase(entry.effectiveValue.trim());
            LocketToggleView toggle = new LocketToggleView(hostActivity, currentBool, true);
            toggle.setOnToggleListener(checked -> {
                String next = checked ? "true" : "false";
                if (next.equalsIgnoreCase(entry.baseValue.trim())) {
                    LocketRemoteConfigStore.removeOverride(hostActivity, entry.key);
                } else {
                    LocketRemoteConfigStore.setOverride(hostActivity, entry.key, next);
                }
                notifyChange();
                reloadEntries();
            });
            row.addView(toggle);
            row.setOnClickListener(v -> openEditorDialog(entry));
        } else {
            TextView kindPill = ui.buildPill(
                    entry.kind.name(),
                    LocketTheme.COLOR_WHITE_08,
                    LocketTheme.COLOR_WHITE_60
            );
            row.addView(kindPill);
            row.setOnClickListener(v -> openEditorDialog(entry));
        }
        return row;
    }

    private void openEditorDialog(final LocketRemoteConfigStore.RcEntry entry) {
        final Dialog editor = new Dialog(hostActivity, android.R.style.Theme_Translucent_NoTitleBar);
        editor.requestWindowFeature(Window.FEATURE_NO_TITLE);
        editor.setCanceledOnTouchOutside(true);

        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(v -> editor.dismiss());

        LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(theme.buildSheetBackground());
        card.setPadding(theme.dp(18), theme.dp(14), theme.dp(18), theme.dp(20));
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.BOTTOM;
        card.setLayoutParams(cardLp);

        card.addView(ui.buildGrabber());

        TextView title = new TextView(hostActivity);
        title.setText(entry.key);
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(theme.fontBold);
        title.setPadding(0, theme.dp(6), 0, theme.dp(2));
        card.addView(title);

        TextView meta = new TextView(hostActivity);
        meta.setText(LocketI18n.tr("Kiểu: ", "Type: ") + entry.kind.name()
                + LocketI18n.tr("  •  Nguồn: ", "  •  Source: ") + entry.source);
        meta.setTextColor(LocketTheme.COLOR_WHITE_60);
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        meta.setTypeface(theme.fontMedium);
        meta.setPadding(0, 0, 0, theme.dp(10));
        card.addView(meta);

        final EditText input = new EditText(hostActivity);
        String initial = entry.kind == LocketRemoteConfigStore.ValueKind.JSON
                ? LocketRemoteConfigStore.prettyPrintJson(entry.effectiveValue)
                : entry.effectiveValue;
        input.setText(initial);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        input.setTypeface(Typeface.MONOSPACE);
        if (entry.kind == LocketRemoteConfigStore.ValueKind.NUMBER) {
            input.setInputType(InputType.TYPE_CLASS_NUMBER
                    | InputType.TYPE_NUMBER_FLAG_DECIMAL
                    | InputType.TYPE_NUMBER_FLAG_SIGNED);
            input.setSingleLine(true);
        } else {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            input.setMinLines(entry.kind == LocketRemoteConfigStore.ValueKind.JSON ? 5 : 2);
            input.setMaxLines(10);
            input.setGravity(Gravity.TOP | Gravity.START);
        }
        input.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(LocketTheme.COLOR_CARD_BG);
        inBg.setCornerRadius(theme.dp(12));
        inBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        input.setBackground(inBg);
        card.addView(input);

        final TextView errLabel = new TextView(hostActivity);
        errLabel.setTextColor(LocketTheme.COLOR_DANGER);
        errLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        errLabel.setTypeface(theme.fontMedium);
        errLabel.setPadding(0, theme.dp(6), 0, 0);
        errLabel.setVisibility(View.GONE);
        card.addView(errLabel);

        LinearLayout btnRow = new LinearLayout(hostActivity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams btnRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnRowLp.topMargin = theme.dp(14);
        btnRow.setLayoutParams(btnRowLp);

        TextView copyBtn = buildSmallActionButton(LocketI18n.tr("Sao chép", "Copy"), LocketTheme.COLOR_WHITE_08, LocketTheme.COLOR_WHITE);
        copyBtn.setOnClickListener(v -> {
            copyToClipboard(entry.key, input.getText().toString());
            Toast.makeText(hostActivity, LocketI18n.tr("Đã sao chép giá trị", "Copied value"), Toast.LENGTH_SHORT).show();
        });
        btnRow.addView(copyBtn);

        if (entry.modified) {
            TextView resetBtn = buildSmallActionButton(LocketI18n.tr("Đặt lại", "Reset"), LocketTheme.COLOR_DANGER_TINT, LocketTheme.COLOR_DANGER);
            resetBtn.setOnClickListener(v -> {
                LocketRemoteConfigStore.removeOverride(hostActivity, entry.key);
                notifyChange();
                reloadEntries();
                editor.dismiss();
            });
            btnRow.addView(resetBtn);
        }

        TextView saveBtn = buildSmallActionButton(LocketI18n.tr("Lưu", "Save"), LocketTheme.COLOR_GOLD, LocketTheme.COLOR_SHEET_BG);
        saveBtn.setOnClickListener(v -> {
            String candidate = input.getText().toString();
            String err = LocketRemoteConfigStore.validateValue(entry.kind, candidate);
            if (err != null) {
                errLabel.setText(err);
                errLabel.setVisibility(View.VISIBLE);
                return;
            }
            LocketRemoteConfigStore.setOverride(hostActivity, entry.key, candidate);
            notifyChange();
            reloadEntries();
            editor.dismiss();
        });
        btnRow.addView(saveBtn);

        card.addView(btnRow);
        backdrop.addView(card);
        editor.setContentView(backdrop);

        Window w = editor.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        editor.show();
    }

    private TextView buildSmallActionButton(String label, int bgColor, int textColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(theme.fontBold);
        btn.setPadding(theme.dp(14), theme.dp(8), theme.dp(14), theme.dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(12));
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(8);
        btn.setLayoutParams(lp);
        return btn;
    }

    private void copyToClipboard(String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) hostActivity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText(label, text);
                if (android.os.Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
            }
        } catch (RuntimeException ignored) {
            // Clipboard unavailable.
        }
    }

    private void notifyChange() {
        if (onChanged != null) {
            onChanged.run();
        }
    }
}
