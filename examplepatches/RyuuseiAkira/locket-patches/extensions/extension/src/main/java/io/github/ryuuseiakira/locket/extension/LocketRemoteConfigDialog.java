// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketRemoteConfigDialog.java
// Java / Android API 26+ / Locket-styled bottom-sheet Firebase Remote Config explorer & typed override editor

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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

    private View backdropView;
    private View sheetContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;
    private LinearLayout listCard;
    private LinearLayout chipsRow;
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
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException t) {
            LocketLifecycle.unregisterDialog(this);
            LocketPatchesLogger.warn("Dialog", "LocketRemoteConfigDialog show failed: " + t.getClass().getSimpleName());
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
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow(), true);
        LocketSheetComponents.applyBottomSheetWindowInsets(
                backdropView, sheetContainer, theme.dp(24), 0, true);
        LocketSheetComponents.animateSheetEntrance(sheetContainer, theme.dp(56), 200L);
    }

    private void buildUi() {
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
        sheetLp.topMargin = theme.dp(44);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());
        dragHandle.addView(buildHeader());
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);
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
        title.setText("Remote Config Explorer");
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
        resetAllBtn.setText("Reset all");
        resetAllBtn.setContentDescription("Reset all Remote Config overrides");
        resetAllBtn.setGravity(Gravity.CENTER);
        resetAllBtn.setMinimumHeight(theme.dp(44));
        resetAllBtn.setTextColor(LocketTheme.COLOR_DANGER);
        resetAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        resetAllBtn.setTypeface(theme.fontBold);
        resetAllBtn.setPadding(theme.dp(11), theme.dp(8), theme.dp(11), theme.dp(8));
        GradientDrawable resetBg = new GradientDrawable();
        resetBg.setColor(LocketTheme.COLOR_DANGER_TINT);
        resetBg.setCornerRadius(theme.dp(10));
        resetAllBtn.setBackground(resetBg);
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resetLp.rightMargin = theme.dp(4);
        resetAllBtn.setLayoutParams(resetLp);
        resetAllBtn.setOnClickListener(v -> ui.showConfirmSheet(
                hostActivity,
                "Reset all overrides?",
                "This clears every custom Remote Config override back to Locket's default values.",
                "Reset all",
                true,
                "Cancel",
                () -> {
                    LocketRemoteConfigStore.clearAll(hostActivity);
                    notifyChange();
                    reloadEntries();
                    Toast.makeText(hostActivity, "Cleared all Remote Config overrides", Toast.LENGTH_SHORT).show();
                }
        ));
        header.addView(resetAllBtn);

        View closeBtn = ui.buildCloseButton("Close Remote Config Explorer", this::dismiss);
        header.addView(closeBtn);
        return header;
    }

    private View buildSearchAndFilters() {
        LinearLayout container = new LinearLayout(hostActivity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(8));

        EditText search = new EditText(hostActivity);
        search.setHint("Search Remote Config keys or values...");
        search.setContentDescription("Search Remote Config keys or values");
        search.setMinimumHeight(theme.dp(44));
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

        return container;
    }

    private void renderFilterChips() {
        chipsRow.removeAllViews();
        for (final FilterMode mode : FilterMode.values()) {
            boolean selected = mode == activeFilter;
            TextView chip = new TextView(hostActivity);
            chip.setText(mode.label);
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
        countSummary.setText(allEntries.size() + " keys  •  " + modifiedCount + " overridden"
                + "  •  Native live / JS on restart");
        resetAllBtn.setVisibility(modifiedCount > 0 ? View.VISIBLE : View.GONE);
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
                    ? "No Firebase Remote Config keys loaded yet. Open Locket once and return here."
                    : "No keys match your current filter.");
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
        row.setMinimumHeight(theme.dp(48));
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
            TextView modPill = ui.buildPill("MOD", LocketTheme.COLOR_GOLD_TINT, LocketTheme.COLOR_GOLD);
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
            preview = "(empty)";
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
            final LocketToggleView toggle = new LocketToggleView(hostActivity, currentBool, true);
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
            FrameLayout toggleContainer = new FrameLayout(hostActivity);
            toggleContainer.setMinimumWidth(theme.dp(48));
            toggleContainer.setMinimumHeight(theme.dp(48));
            toggleContainer.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            toggleContainer.setBackground(theme.buildRowRipple());
            toggleContainer.setClickable(true);
            FrameLayout.LayoutParams tLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            toggleContainer.addView(toggle, tLp);
            LocketSheetComponents.bindSwitchAccessibility(toggleContainer, toggle, "Toggle " + entry.key);
            toggleContainer.setOnClickListener(v -> toggle.toggle());
            row.addView(toggleContainer);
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
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        final FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(theme.buildSheetBackground());
        card.setPadding(theme.dp(18), theme.dp(14), theme.dp(18), theme.dp(20));
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.BOTTOM;
        card.setLayoutParams(cardLp);

        final Dialog editor = new Dialog(hostActivity, android.R.style.Theme_Translucent_NoTitleBar) {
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
                    LocketPatchesLogger.warn("Dialog", "LocketRemoteConfigDialog editor modal show failed: " + t.getClass().getSimpleName());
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
            protected void onStart() {
                super.onStart();
                LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow(), true);
                LocketSheetComponents.applyBottomSheetWindowInsets(
                        backdrop, card, theme.dp(48), theme.dp(20), true);
                LocketSheetComponents.animateSheetEntrance(card, theme.dp(48), 180L);
            }
        };
        editor.requestWindowFeature(Window.FEATURE_NO_TITLE);
        editor.setCanceledOnTouchOutside(true);
        backdrop.setOnClickListener(v -> editor.dismiss());

        card.addView(ui.buildGrabber());

        ScrollView formScroll = new ScrollView(hostActivity);
        formScroll.setVerticalScrollBarEnabled(false);
        formScroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout formBody = new LinearLayout(hostActivity);
        formBody.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(hostActivity);
        title.setText(entry.key);
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(theme.fontBold);
        title.setPadding(0, theme.dp(6), 0, theme.dp(2));
        formBody.addView(title);

        TextView meta = new TextView(hostActivity);
        meta.setText("Type: " + entry.kind.name() + "  •  Source: " + entry.source);
        meta.setTextColor(LocketTheme.COLOR_WHITE_60);
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        meta.setTypeface(theme.fontMedium);
        meta.setPadding(0, 0, 0, theme.dp(10));
        formBody.addView(meta);

        final EditText input = new EditText(hostActivity);
        String initial = entry.kind == LocketRemoteConfigStore.ValueKind.JSON
                ? LocketRemoteConfigStore.prettyPrintJson(entry.effectiveValue)
                : entry.effectiveValue;
        input.setText(initial);
        input.setContentDescription("Value for " + entry.key);
        input.setMinimumHeight(theme.dp(48));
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
        formBody.addView(input);

        final TextView errLabel = new TextView(hostActivity);
        errLabel.setTextColor(LocketTheme.COLOR_DANGER);
        errLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        errLabel.setTypeface(theme.fontMedium);
        errLabel.setPadding(0, theme.dp(6), 0, 0);
        errLabel.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        errLabel.setVisibility(View.GONE);
        formBody.addView(errLabel);

        formScroll.addView(formBody);
        card.addView(formScroll);

        LinearLayout btnRow = new LinearLayout(hostActivity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams btnRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnRowLp.topMargin = theme.dp(14);
        btnRow.setLayoutParams(btnRowLp);

        TextView copyBtn = buildSmallActionButton("Copy", LocketTheme.COLOR_WHITE_08, LocketTheme.COLOR_WHITE);
        copyBtn.setOnClickListener(v -> {
            copyToClipboard(entry.key, input.getText().toString());
            Toast.makeText(hostActivity, "Copied value", Toast.LENGTH_SHORT).show();
        });
        btnRow.addView(copyBtn);

        if (entry.modified) {
            TextView resetBtn = buildSmallActionButton("Reset", LocketTheme.COLOR_DANGER_TINT, LocketTheme.COLOR_DANGER);
            resetBtn.setOnClickListener(v -> {
                LocketRemoteConfigStore.removeOverride(hostActivity, entry.key);
                notifyChange();
                reloadEntries();
                editor.dismiss();
            });
            btnRow.addView(resetBtn);
        }

        TextView saveBtn = buildSmallActionButton("Save", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_SHEET_BG);
        saveBtn.setOnClickListener(v -> {
            String candidate = input.getText().toString();
            String err = LocketRemoteConfigStore.validateValue(entry.kind, candidate);
            if (err != null) {
                errLabel.setText(err);
                errLabel.setVisibility(View.VISIBLE);
                return;
            }
            String valueToPersist = (entry.kind == LocketRemoteConfigStore.ValueKind.BOOL
                    || entry.kind == LocketRemoteConfigStore.ValueKind.NUMBER)
                    ? candidate.trim()
                    : candidate;
            LocketRemoteConfigStore.setOverride(hostActivity, entry.key, valueToPersist);
            notifyChange();
            reloadEntries();
            editor.dismiss();
        });
        btnRow.addView(saveBtn);

        card.addView(btnRow);
        backdrop.addView(card);
        editor.setContentView(backdrop);
        editor.show();
    }

    private TextView buildSmallActionButton(String label, int bgColor, int textColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(theme.dp(48));
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(theme.fontBold);
        btn.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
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
                    if (sheetContainer.getTranslationY() >= dismissThreshold) {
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

    private void copyToClipboard(String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) hostActivity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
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
