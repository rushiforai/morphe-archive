package dev.jason.gboardpatches.extension.toprowswipe;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.text.*;
import android.text.method.KeyListener;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;

public final class GboardTopRowSwipeSlotEditorDialog {
    interface SaveCallback { void onSave(GboardTopRowSwipeSettings.SlotText slot); }
    private GboardTopRowSwipeSlotEditorDialog() {}

    static void show(Activity activity, int slotIndex, GboardTopRowSwipeSettings.SlotText currentSlot, SaveCallback saveCallback) {
        show(activity, slotIndex, currentSlot, null, false, saveCallback, null);
    }

    static void show(Activity activity, int slotIndex, GboardTopRowSwipeSettings.SlotText currentSlot,
            List<GboardTopRowSwipeSettings.ActionGroup> groups, boolean isNewSlot, SaveCallback saveCallback, Runnable deleteCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || currentSlot == null) return;
        GboardTopRowSwipeStrings strings = GboardTopRowSwipeStrings.from(activity);
        Controller controller = new Controller(activity, currentSlot, groups, strings);
        ScrollView scrollView = GboardTopRowUi.wrapInScroll(activity, controller.buildContentView(deleteCallback));
        controller.attachScrollView(scrollView);
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(isNewSlot ? strings.addActionTitle : strings.slotTitle(slotIndex))
                .setView(scrollView).setPositiveButton(strings.saveButton, null).setNegativeButton(strings.cancelButton, null);
        if (!isNewSlot) builder.setNeutralButton(strings.resetButton, null);
        AlertDialog dialog = builder.create();
        controller.attachDialog(dialog);
        dialog.setOnShowListener(GboardTopRowSwipeUiSafety.show("GboardTopRowSwipeSlotEditorDialog setOnShowListener", ignored -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotEditorDialog setOnClickListener", view -> {
                GboardTopRowSwipeSettings.SlotText edited = controller.editedSlot();
                if (edited == null) return;
                if (saveCallback != null) saveCallback.onSave(edited);
                dialog.dismiss();
            }));
            Button neutral = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (neutral != null) {
                neutral.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotEditorDialog setOnClickListener", view -> {
                    controller.resetToDefaultSlot(slotIndex);
                }));
            }
        }));
        dialog.show();
    }

    private static final class Controller {
        private final Activity activity; private final GboardTopRowSwipeSettings.SlotText currentSlot;
        private final List<GboardTopRowSwipeSettings.ActionGroup> groups; private final GboardTopRowSwipeStrings strings;
        private String selectedGroupId, selectedToolbarIcon, lastRenderedToolbarIcon;
        private AlertDialog hostDialog;
        private boolean commitManuallyEdited, updatingCommitFromDisplay, scriptLocked = true;
        private TextView groupSelectorLabelView, autoUseAllInputSummary, showInToolbarSummary, toolbarLabelLabel, toolbarLabelSummary;
        private TextView commitLabel, scriptLabel, scriptLockButton, timeoutLabel, testButton, testResult;
        private EditText displayInput, commitInput, toolbarLabelInput, scriptInput, timeoutInput, testInput;
        private CheckBox useJavaScriptInput, autoUseAllInputInput, showInToolbarInput;
        private LinearLayout toolbarIconHeaderRow, toolbarIconPickerRow, scriptHeaderRow;
        private ImageView toolbarIconPreview; private HorizontalScrollView toolbarIconPickerScroll; private ScrollView scrollView;
        private final List<ImageView> toolbarIconOptionViews = new ArrayList<>(); private final List<String> toolbarIconOptionIds = new ArrayList<>();
        private KeyListener scriptEditableKeyListener; private int scriptEditableInputType;
        private final Map<String, Drawable> staticPresetDrawableCache = new HashMap<>();

        Controller(Activity activity, GboardTopRowSwipeSettings.SlotText currentSlot,
                List<GboardTopRowSwipeSettings.ActionGroup> groups, GboardTopRowSwipeStrings strings) {
            this.activity = activity; this.currentSlot = currentSlot; this.groups = groups; this.strings = strings;
            this.selectedGroupId = (currentSlot != null && currentSlot.groupId != null && !currentSlot.groupId.isEmpty())
                    ? currentSlot.groupId : GboardTopRowSwipeSettings.DEFAULT_GROUP_ID;
            this.selectedToolbarIcon = currentSlot != null ? GboardSnippetToolbarIcons.sanitizeIconPreset(currentSlot.toolbarIcon) : GboardSnippetToolbarIcons.ICON_AUTO;
            this.commitManuallyEdited = !safeTrim(currentSlot.displayText).equals(safeTrim(currentSlot.commitText));
        }

        void attachDialog(AlertDialog dialog) { this.hostDialog = dialog; }
        void attachScrollView(ScrollView scrollView) { this.scrollView = scrollView; }

        LinearLayout buildContentView(Runnable deleteCallback) {
            LinearLayout container = new LinearLayout(activity); container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(dp(24), dp(8), dp(24), dp(24));
            if (groups != null && groups.size() > 1) {
                container.addView(buildLabel(strings.editorGroupLabel));
                container.addView(buildGroupSelectorCard(), GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(6)));
                updateGroupButtonText();
            }

            displayInput = buildInput(strings.editorDisplayHint, currentSlot.displayText);
            commitInput = buildInput(strings.editorCommitHint, currentSlot.commitText);
            useJavaScriptInput = buildCheckBox(strings.editorUseJavaScriptLabel, currentSlot.isJavaScript);
            autoUseAllInputInput = buildCheckBox(strings.editorAutoUseAllInputLabel, currentSlot.isJavaScript && currentSlot.autoUseAllInput);
            autoUseAllInputSummary = buildHelperSummary(strings.editorAutoUseAllInputSummary, 32);
            showInToolbarInput = buildCheckBox(strings.editorShowInToolbarLabel, currentSlot.showInToolbar);
            showInToolbarSummary = buildHelperSummary(strings.editorShowInToolbarSummary, 32);
            toolbarIconHeaderRow = buildToolbarIconHeaderRow(); toolbarIconPickerScroll = buildToolbarIconPicker();
            toolbarLabelLabel = buildLabel(strings.editorToolbarLabelLabel);
            toolbarLabelInput = buildInput("AI / Pr / \u8b6f", currentSlot.toolbarLabel);
            toolbarLabelInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            toolbarLabelInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(128) });
            toolbarLabelSummary = buildHelperSummary(strings.editorToolbarLabelHint, 4);
            scriptInput = buildScriptInput(currentSlot.scriptText);
            timeoutInput = buildTimeoutInput(Integer.toString(currentSlot.timeoutMs));
            testInput = buildInput(strings.editorTestInputHint, "");
            testButton = buildTonalActionPill(strings.editorTestButton);
            testButton.setFocusable(false); testButton.setFocusableInTouchMode(false);
            testResult = new TextView(activity);
            testResult.setTextIsSelectable(true);
            testResult.setLongClickable(true);
            configureTestInput();

            ViewGroup.LayoutParams mw = GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            container.addView(buildLabel(strings.editorDisplayLabel)); container.addView(displayInput, mw);
            container.addView(useJavaScriptInput, mw); container.addView(autoUseAllInputInput, mw); container.addView(autoUseAllInputSummary, mw);
            container.addView(showInToolbarInput, mw); container.addView(showInToolbarSummary, mw);
            container.addView(toolbarIconHeaderRow, mw);
            container.addView(toolbarIconPickerScroll, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(6)));
            container.addView(toolbarLabelLabel); container.addView(toolbarLabelInput, mw); container.addView(toolbarLabelSummary, mw);
            container.addView(commitLabel = buildLabel(strings.editorCommitLabel)); container.addView(commitInput, mw);
            scriptLabel = new TextView(activity); scriptLabel.setText(strings.editorScriptLabel); scriptLabel.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            scriptLockButton = GboardTopRowUi.buildEditorLockButton(activity);
            container.addView(scriptHeaderRow = buildScriptHeaderRow(), mw); container.addView(scriptInput, mw);
            container.addView(timeoutLabel = buildLabel(strings.editorTimeoutLabel)); container.addView(timeoutInput, mw);
            container.addView(testInput, mw);
            container.addView(testButton, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(8)));
            container.addView(testResult, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(6)));
            if (deleteCallback != null) {
                LinearLayout deletePill = buildDeleteActionPill(strings.editorDeleteButton);
                deletePill.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotEditorDialog setOnClickListener", v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); deleteCallback.run();
                    if (hostDialog != null) hostDialog.dismiss();
                }));
                container.addView(deletePill, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(18)));
            }

            displayInput.addTextChangedListener(afterWatcher(value -> GboardTopRowSwipeUiSafety.run(
                    "GboardTopRowSwipeSlotEditorDialog displayInput afterTextChanged", () -> {
                        refreshToolbarIconPreview();
                        if (commitManuallyEdited || commitInput == null) return;
                        updatingCommitFromDisplay = true;
                        try { commitInput.setText(value != null ? value.toString() : ""); commitInput.setSelection(commitInput.getText().length()); }
                        finally { updatingCommitFromDisplay = false; }
                    })));
            toolbarLabelInput.addTextChangedListener(afterWatcher(v -> GboardTopRowSwipeUiSafety.run(
                    "GboardTopRowSwipeSlotEditorDialog toolbarLabel afterTextChanged", Controller.this::refreshToolbarIconPreview)));
            showInToolbarInput.setOnCheckedChangeListener(GboardTopRowSwipeUiSafety.checkedChange(
                    "GboardTopRowSwipeSlotEditorDialog showInToolbar toggle", (b, checked) -> updateModeVisibility()));
            commitInput.addTextChangedListener(afterWatcher(value -> GboardTopRowSwipeUiSafety.run(
                    "GboardTopRowSwipeSlotEditorDialog commitInput afterTextChanged", () -> {
                        if (!updatingCommitFromDisplay) commitManuallyEdited = commitManuallyEditedAfterUserEdit(value);
                    })));
            useJavaScriptInput.setOnCheckedChangeListener(GboardTopRowSwipeUiSafety.checkedChange(
                    "GboardTopRowSwipeSlotEditorDialog useJavaScript toggle", (b, checked) -> updateModeVisibility()));
            scriptLockButton.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotEditorDialog setOnClickListener", v -> {
                scriptLocked = !scriptLocked; applyScriptLockState();
            }));
            testButton.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotEditorDialog setOnClickListener", v -> {
                revealViewNearKeyboard(testResult); runJavaScriptTest();
            }));
            applyScriptLockState(); updateModeVisibility();
            displayInput.requestFocus(); displayInput.setSelection(displayInput.getText().length());
            return container;
        }

        private CheckBox buildCheckBox(String text, boolean checked) { CheckBox cb = new CheckBox(activity); cb.setText(text); cb.setChecked(checked); return cb; }

        private TextView buildHelperSummary(String text, int startPadDp) {
            TextView tv = new TextView(activity); tv.setText(text); tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            tv.setTextColor(isNightMode() ? 0xFFAAB0BC : 0xFF5F6368); tv.setPadding(dp(startPadDp), 0, dp(4), dp(4)); return tv;
        }

        private interface AfterText { void onAfter(Editable e); }
        private static TextWatcher afterWatcher(AfterText callback) {
            return new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) { callback.onAfter(s); }
            };
        }

        GboardTopRowSwipeSettings.SlotText editedSlot() {
            String display = displayInput != null ? displayInput.getText().toString() : "";
            if (display.trim().isEmpty()) { if (displayInput != null) displayInput.setError(strings.editorDisplayBlankError); return null; }
            boolean useJs = useJavaScriptInput != null && useJavaScriptInput.isChecked();
            boolean autoAll = useJs && autoUseAllInputInput != null && autoUseAllInputInput.isChecked();
            GboardTopRowSwipeSettings.SlotText base = slotFromEditorFields(currentSlot, useJs, display,
                    commitInput != null ? commitInput.getText().toString() : "", scriptInput != null ? scriptInput.getText().toString() : "",
                    timeoutInput != null ? timeoutInput.getText().toString() : "", commitManuallyEdited, currentTimeoutMaxMs(), autoAll);
            if (base == null) return null;
            boolean showInToolbar = showInToolbarInput != null && showInToolbarInput.isChecked();
            String toolbarLabel = (toolbarLabelInput != null && toolbarLabelInput.getText() != null) ? toolbarLabelInput.getText().toString() : "";
            return new GboardTopRowSwipeSettings.SlotText(currentSlot != null ? currentSlot.id : "", selectedGroupId,
                    base.displayText, base.commitText, base.isJavaScript, base.scriptText, base.timeoutMs,
                    base.autoUseAllInput, showInToolbar, selectedToolbarIcon, toolbarLabel);
        }

        private void updateGroupButtonText() { if (groupSelectorLabelView != null) groupSelectorLabelView.setText(strings.groupDisplayNameById(groups, selectedGroupId)); }

        private LinearLayout buildGroupSelectorCard() {
            boolean night = isNightMode();
            LinearLayout card = new LinearLayout(activity); card.setOrientation(LinearLayout.HORIZONTAL); card.setGravity(Gravity.CENTER_VERTICAL);
            card.setMinimumHeight(dp(44)); card.setPadding(dp(14), dp(10), dp(12), dp(10)); card.setClickable(true); card.setFocusable(true);
            card.setBackground(GboardTopRowUi.ripplePill(night ? 0xFF2A2E34 : 0xFFE3E7EE, night ? 0x29E2E2E6 : 0x1F44474E, dp(1), dp(14), night ? 0x26A8C7FA : 0x170B57D0));
            card.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotEditorDialog setOnClickListener", v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); showGroupPickerDialog();
            }));
            groupSelectorLabelView = new TextView(activity); groupSelectorLabelView.setTextColor(night ? 0xFFE2E2E6 : 0xFF191C20);
            groupSelectorLabelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f); groupSelectorLabelView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            groupSelectorLabelView.setSingleLine(true); groupSelectorLabelView.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(groupSelectorLabelView, GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView caret = new TextView(activity); caret.setText("\u25BE"); caret.setTextColor(night ? 0xFFC4C6D0 : 0xFF44474E); caret.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            LinearLayout.LayoutParams cp = GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); cp.setMarginStart(dp(8));
            card.addView(caret, cp);
            return card;
        }

        private TextView buildTonalActionPill(String text) {
            boolean night = isNightMode();
            TextView pill = new TextView(activity); pill.setText(text); pill.setGravity(Gravity.CENTER);
            pill.setTextColor(night ? 0xFFD6E2FF : 0xFF0842A0); pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            pill.setMinimumHeight(dp(44)); pill.setPadding(dp(20), dp(10), dp(20), dp(10)); pill.setClickable(true);
            pill.setBackground(GboardTopRowUi.ripplePill(night ? 0xFF435174 : 0xFFD3E3FD, Color.TRANSPARENT, 0, dp(999), night ? 0x33A8C7FA : 0x220B57D0));
            return pill;
        }

        private LinearLayout buildDeleteActionPill(String text) {
            boolean night = isNightMode();
            int fillColor = night ? 0xFF4C1F1D : 0xFFFFDAD6, strokeColor = night ? 0x40F2B8B5 : 0x29B3261E;
            int textColor = night ? 0xFFFFDAD6 : 0xFF8C1D18, rippleColor = night ? 0x33F2B8B5 : 0x22B3261E;
            LinearLayout pill = new LinearLayout(activity); pill.setOrientation(LinearLayout.HORIZONTAL); pill.setGravity(Gravity.CENTER);
            pill.setMinimumHeight(dp(44)); pill.setPadding(dp(20), dp(10), dp(20), dp(10)); pill.setClickable(true); pill.setFocusable(true);
            pill.setBackground(GboardTopRowUi.ripplePill(fillColor, strokeColor, dp(1), dp(999), rippleColor));
            Drawable trashIcon = GboardPatchesIcons.create(GboardPatchesIcons.DELETE, textColor, activity.getResources().getDisplayMetrics().density);
            if (trashIcon != null) {
                ImageView iv = new ImageView(activity); iv.setImageDrawable(trashIcon); iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                LinearLayout.LayoutParams ip = GboardTopRowUi.lp(dp(18), dp(18)); ip.setMarginEnd(dp(8)); pill.addView(iv, ip);
            }
            TextView label = new TextView(activity); label.setText(text); label.setTextColor(textColor); label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            pill.addView(label, GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return pill;
        }

        private boolean isNightMode() { return GboardTopRowUi.isNight(activity); }

        private void showGroupPickerDialog() {
            if (groups == null || groups.isEmpty() || activity.isFinishing() || activity.isDestroyed()) return;
            String[] labels = new String[groups.size()]; int checkedIndex = 0;
            for (int i = 0; i < groups.size(); i++) {
                labels[i] = strings.groupDisplayName(groups.get(i));
                if (groups.get(i).id.equals(selectedGroupId)) checkedIndex = i;
            }
            new AlertDialog.Builder(activity).setTitle(strings.editorGroupLabel)
                    .setSingleChoiceItems(labels, checkedIndex, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotEditorDialog select group", (dlg, which) -> {
                        if (which >= 0 && which < groups.size()) { selectedGroupId = groups.get(which).id; updateGroupButtonText(); }
                        dlg.dismiss();
                    })).setNegativeButton(strings.cancelButton, null).show();
        }

        void resetToDefaultSlot(int slotIndex) { applySlotDraft(GboardTopRowSwipeSettings.defaultSlot(slotIndex)); }

        private void applySlotDraft(GboardTopRowSwipeSettings.SlotText slot) {
            GboardTopRowSwipeSettings.SlotText safe = slot != null ? slot : new GboardTopRowSwipeSettings.SlotText("", "");
            String display = safe.displayText != null ? safe.displayText : "", commit = safe.commitText != null ? safe.commitText : "";
            updatingCommitFromDisplay = true;
            try {
                if (displayInput != null) { displayInput.setText(display); displayInput.setError(null); displayInput.setSelection(displayInput.getText().length()); }
                if (commitInput != null) { commitInput.setText(commit); commitInput.setSelection(commitInput.getText().length()); }
            } finally { updatingCommitFromDisplay = false; }
            commitManuallyEdited = !safeTrim(display).equals(safeTrim(commit));
            if (useJavaScriptInput != null) useJavaScriptInput.setChecked(safe.isJavaScript);
            if (autoUseAllInputInput != null) autoUseAllInputInput.setChecked(safe.isJavaScript && safe.autoUseAllInput);
            if (showInToolbarInput != null) showInToolbarInput.setChecked(safe.showInToolbar);
            selectedToolbarIcon = GboardSnippetToolbarIcons.sanitizeIconPreset(safe.toolbarIcon);
            if (toolbarLabelInput != null) toolbarLabelInput.setText(safe.toolbarLabel != null ? safe.toolbarLabel : "");
            if (scriptInput != null) { scriptInput.setText(safe.scriptText != null ? safe.scriptText : ""); scriptInput.setSelection(scriptInput.getText().length()); }
            if (timeoutInput != null) { timeoutInput.setText(Integer.toString(safe.timeoutMs)); timeoutInput.setSelection(timeoutInput.getText().length()); }
            if (testInput != null) testInput.setText(""); if (testResult != null) testResult.setText("");
            scriptLocked = true; applyScriptLockState(); updateModeVisibility();
        }

        private EditText buildInput(String hint, String value) {
            EditText i = new EditText(activity); i.setSingleLine(false); i.setMinLines(1); i.setMaxLines(3); i.setHint(hint);
            i.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            i.setText(value != null ? value : ""); i.setSelectAllOnFocus(false); return i;
        }

        private EditText buildScriptInput(String value) {
            EditText input = buildInput(strings.editorScriptHint, value);
            input.setMinLines(4); input.setMaxLines(8);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            input.setTypeface(Typeface.SANS_SERIF); input.setHorizontallyScrolling(true); input.setHorizontalScrollBarEnabled(true);
            input.setVerticalScrollBarEnabled(true); input.setTextIsSelectable(true);
            scriptEditableKeyListener = input.getKeyListener(); scriptEditableInputType = input.getInputType();
            input.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus && !scriptLocked) showSoftInputForEditor(input, false); });
            input.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotEditorDialog setOnClickListener", v -> { if (!scriptLocked) showSoftInputForEditor(input, false); }));
            return input;
        }

        private EditText buildTimeoutInput(String value) {
            EditText i = new EditText(activity); i.setSingleLine(true); i.setHint(strings.editorTimeoutHint);
            i.setInputType(InputType.TYPE_CLASS_NUMBER); i.setText(value != null ? value : ""); i.setSelectAllOnFocus(false); return i;
        }

        private void configureTestInput() {
            if (testInput == null) return;
            Runnable reveal = () -> { showSoftInputForEditor(testInput, false); revealViewNearKeyboard(testButton); revealViewNearKeyboard(testResult); };
            testInput.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus) reveal.run(); });
            testInput.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotEditorDialog setOnClickListener", v -> reveal.run()));
        }

        private TextView buildLabel(String text) {
            TextView l = new TextView(activity); l.setText(text);
            l.setLayoutParams(GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(12))); return l;
        }

        private LinearLayout buildScriptHeaderRow() {
            LinearLayout r = new LinearLayout(activity); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER_VERTICAL);
            r.setLayoutParams(GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(12)));
            r.addView(scriptLabel, GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            r.addView(scriptLockButton, GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return r;
        }

        private LinearLayout buildToolbarIconHeaderRow() {
            LinearLayout r = new LinearLayout(activity); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER_VERTICAL);
            r.setLayoutParams(GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(8)));
            TextView l = new TextView(activity); l.setText(strings.editorToolbarIconLabel); r.addView(l, GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            toolbarIconPreview = new ImageView(activity); toolbarIconPreview.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            toolbarIconPreview.setBackground(GboardTopRowUi.ripplePill(isNightMode() ? 0xFF2A2E34 : 0xFFE3E7EE,
                    isNightMode() ? 0x33E2E2E6 : 0x2644474E, dp(1), dp(10), Color.TRANSPARENT));
            int pad = dp(6); toolbarIconPreview.setPadding(pad, pad, pad, pad);
            r.addView(toolbarIconPreview, GboardTopRowUi.lp(dp(36), dp(36)));
            return r;
        }

        private HorizontalScrollView buildToolbarIconPicker() {
            HorizontalScrollView scroll = new HorizontalScrollView(activity); scroll.setHorizontalScrollBarEnabled(false);
            toolbarIconPickerRow = new LinearLayout(activity); toolbarIconPickerRow.setOrientation(LinearLayout.HORIZONTAL); toolbarIconPickerRow.setGravity(Gravity.CENTER_VERTICAL);
            toolbarIconOptionViews.clear(); toolbarIconOptionIds.clear();
            List<String> presets = GboardSnippetToolbarIcons.allPresetIds();
            for (int i = 0; i < presets.size(); i++) {
                String presetId = presets.get(i);
                ImageView opt = new ImageView(activity); opt.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                int pad = dp(7); opt.setPadding(pad, pad, pad, pad); opt.setClickable(true); opt.setFocusable(true); opt.setContentDescription(presetId);
                opt.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotEditorDialog selectToolbarIcon", v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); selectedToolbarIcon = presetId; updateModeVisibility();
                }));
                LinearLayout.LayoutParams lp = GboardTopRowUi.lp(dp(40), dp(40)); if (i > 0) lp.setMarginStart(dp(6));
                toolbarIconPickerRow.addView(opt, lp); toolbarIconOptionViews.add(opt); toolbarIconOptionIds.add(presetId);
            }
            scroll.addView(toolbarIconPickerRow, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return scroll;
        }

        private void refreshToolbarIconPreview() {
            if (showInToolbarInput == null || !showInToolbarInput.isChecked()) return;
            boolean night = isNightMode();
            int iconColor = night ? 0xFFE2E2E6 : 0xFF1F1F1F, selFill = night ? 0xFF435174 : 0xFFD3E3FD, selStroke = night ? 0xFFA8C7FA : 0xFF0B57D0;
            int selIcon = night ? 0xFFD6E2FF : 0xFF0842A0, normFill = night ? 0xFF2A2E34 : 0xFFF1F3F6, normStroke = night ? 0x26E2E2E6 : 0x1F44474E;
            int ripple = night ? 0x26A8C7FA : 0x170B57D0;
            String display = (displayInput != null && displayInput.getText() != null) ? displayInput.getText().toString() : "";
            String customBadge = (toolbarLabelInput != null && toolbarLabelInput.getText() != null) ? toolbarLabelInput.getText().toString() : "";
            boolean isJs = useJavaScriptInput != null && useJavaScriptInput.isChecked();
            String previewDisplay = display.isEmpty() ? "Aa" : display;
            if (toolbarIconPreview != null) {
                toolbarIconPreview.setImageDrawable(GboardSnippetToolbarIcons.createPreviewDrawable(activity, selectedToolbarIcon, customBadge, previewDisplay, isJs, iconColor));
            }
            boolean selectionChanged = !selectedToolbarIcon.equals(lastRenderedToolbarIcon);
            for (int i = 0; i < toolbarIconOptionViews.size(); i++) {
                String presetId = toolbarIconOptionIds.get(i); ImageView option = toolbarIconOptionViews.get(i);
                boolean selected = presetId.equals(selectedToolbarIcon);
                if (selectionChanged || option.getBackground() == null) {
                    option.setBackground(GboardTopRowUi.ripplePill(selected ? selFill : normFill, selected ? selStroke : normStroke, dp(selected ? 2 : 1), dp(10), ripple));
                }
                int tint = selected ? selIcon : iconColor;
                if (GboardSnippetToolbarIcons.isTextBadgePreset(presetId)) {
                    option.setImageDrawable(GboardSnippetToolbarIcons.createPreviewDrawable(activity, presetId, customBadge, previewDisplay, isJs, tint));
                } else if (selectionChanged || option.getDrawable() == null) {
                    String cacheKey = presetId + ":" + tint;
                    Drawable cached = staticPresetDrawableCache.get(cacheKey);
                    if (cached == null) {
                        cached = GboardSnippetToolbarIcons.createPreviewDrawable(activity, presetId, "", "", isJs, tint);
                        if (cached != null) staticPresetDrawableCache.put(cacheKey, cached);
                    }
                    option.setImageDrawable(cached);
                }
            }
            lastRenderedToolbarIcon = selectedToolbarIcon;
        }

        private void updateModeVisibility() {
            boolean js = useJavaScriptInput != null && useJavaScriptInput.isChecked();
            boolean showToolbar = showInToolbarInput != null && showInToolbarInput.isChecked();
            boolean textBadge = GboardSnippetToolbarIcons.isTextBadgePreset(selectedToolbarIcon);
            setMultiVisible(!js, commitLabel, commitInput);
            setMultiVisible(js, autoUseAllInputInput, autoUseAllInputSummary, scriptHeaderRow, scriptInput, timeoutLabel, timeoutInput, testInput, testButton, testResult);
            setMultiVisible(showToolbar, toolbarIconHeaderRow, toolbarIconPickerScroll);
            setMultiVisible(showToolbar && textBadge, toolbarLabelLabel, toolbarLabelInput, toolbarLabelSummary);
            refreshToolbarIconPreview();
        }

        private void applyScriptLockState() {
            if (scriptInput == null || scriptLockButton == null) return;
            scriptInput.setFocusable(true); scriptInput.setFocusableInTouchMode(true); scriptInput.setClickable(true); scriptInput.setLongClickable(true);
            if (scriptLocked) {
                scriptInput.setKeyListener(null); scriptInput.setCursorVisible(false); scriptInput.setShowSoftInputOnFocus(false);
                GboardTopRowUi.hideSoftInput(scriptInput); scriptInput.clearFocus();
                scriptLockButton.setText("\uD83D\uDD12 " + strings.editorLockedState);
                return;
            }
            scriptInput.setKeyListener(scriptEditableKeyListener); scriptInput.setInputType(scriptEditableInputType);
            scriptInput.setCursorVisible(true); scriptInput.setShowSoftInputOnFocus(true);
            scriptLockButton.setText("\uD83D\uDD13 " + strings.editorUnlockedState);
            showSoftInputForEditor(scriptInput, true);
        }

        private void showSoftInputForEditor(EditText input, boolean moveCursorToEnd) { GboardTopRowUi.requestSoftInput(input, moveCursorToEnd); }

        private void revealViewNearKeyboard(View view) {
            if (scrollView == null || view == null) return;
            scrollView.post(() -> {
                int targetScrollY = Math.max(0, view.getBottom() + dp(24) - scrollView.getHeight());
                scrollView.smoothScrollTo(0, targetScrollY);
            });
        }

        private void runJavaScriptTest() {
            if (scriptInput == null || timeoutInput == null || testResult == null) return;
            String sampleText = (testInput != null && testInput.getText() != null) ? testInput.getText().toString() : "";
            int selStart = testInput != null ? testInput.getSelectionStart() : 0, selEnd = testInput != null ? testInput.getSelectionEnd() : 0;
            String input = testInputFromSelection(sampleText, selStart, selEnd, autoUseAllInputInput != null && autoUseAllInputInput.isChecked());
            String script = scriptInput.getText() != null ? scriptInput.getText().toString() : "";
            int timeoutMs = parseTimeout(timeoutInput.getText() != null ? timeoutInput.getText().toString() : "", currentTimeoutMaxMs());
            testButton.setEnabled(false); testResult.setText(strings.editorTestRunning);
            String globalJs = GboardTopRowSwipeSettings.readGlobalJavaScript(activity);
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits = GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(activity);
            Thread t = new Thread(() -> {
                String msg;
                try {
                    QuickJsScriptEvaluator.Result r = QuickJsScriptEvaluator.evaluate(script, input, timeoutMs, globalJs, limits, activity, sampleText, selStart, selEnd);
                    msg = strings.testResultMessage(r.success, r.timedOut, r.shouldCommit, r.committedText, r.errorMessage);
                } catch (Throwable throwable) { msg = strings.testResultMessage(false, false, false, null, throwable.getMessage()); }
                String finalMsg = msg;
                activity.runOnUiThread(GboardTopRowSwipeUiSafety.runnable("GboardTopRowSwipeSlotEditorDialog render test result", () -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (testResult != null) { testResult.setText(finalMsg); revealViewNearKeyboard(testResult); }
                    if (testButton != null) testButton.setEnabled(true);
                }));
            }, "gboard-patches-js-test");
            t.setDaemon(true); t.start();
        }

        private static void setMultiVisible(boolean visible, View... views) {
            int vis = visible ? View.VISIBLE : View.GONE;
            for (View v : views) if (v != null) v.setVisibility(vis);
        }
        private int dp(int value) { return GboardTopRowUi.dp(activity, value); }
        private static String safeTrim(String value) { return value == null ? "" : value.trim(); }
        private int currentTimeoutMaxMs() { return GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(activity).timeoutMaxMs; }
    }

    public static GboardTopRowSwipeSettings.SlotText slotFromEditorFields(GboardTopRowSwipeSettings.SlotText currentSlot,
            boolean useJavaScript, String display, String commit, String script, String timeout, boolean commitManuallyEdited) {
        return slotFromEditorFields(currentSlot, useJavaScript, display, commit, script, timeout, commitManuallyEdited, GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS, false);
    }
    public static GboardTopRowSwipeSettings.SlotText slotFromEditorFields(GboardTopRowSwipeSettings.SlotText currentSlot,
            boolean useJavaScript, String display, String commit, String script, String timeout, boolean commitManuallyEdited, int timeoutMaxMs) {
        return slotFromEditorFields(currentSlot, useJavaScript, display, commit, script, timeout, commitManuallyEdited, timeoutMaxMs, false);
    }
    public static GboardTopRowSwipeSettings.SlotText slotFromEditorFields(GboardTopRowSwipeSettings.SlotText currentSlot,
            boolean useJavaScript, String display, String commit, String script, String timeout, boolean commitManuallyEdited, int timeoutMaxMs, boolean autoUseAllInput) {
        if (!useJavaScript) return GboardTopRowSwipeSettings.resolveEditedSlot(
                currentSlot != null ? currentSlot.displayText : "", currentSlot != null ? currentSlot.commitText : "", display, commit, commitManuallyEdited);
        String displayText = display != null ? display.trim() : "";
        String fallbackCommit = (commit != null && !commit.trim().isEmpty()) ? commit.trim() : displayText;
        return new GboardTopRowSwipeSettings.SlotText(displayText, fallbackCommit, true, script != null ? script : "", parseTimeout(timeout, timeoutMaxMs), autoUseAllInput);
    }

    private static int parseTimeout(String timeout, int timeoutMaxMs) {
        int parsed = GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS;
        if (timeout != null) try { parsed = Integer.parseInt(timeout.trim()); } catch (NumberFormatException ignored) {}
        return Math.max(GboardTopRowSwipeSettings.MIN_TIMEOUT_MS, Math.min(parsed, timeoutMaxMs));
    }

    public static String testInputFromSelection(String value, int selectionStart, int selectionEnd) { return testInputFromSelection(value, selectionStart, selectionEnd, false); }
    public static String testInputFromSelection(String value, int selectionStart, int selectionEnd, boolean autoUseAllInput) {
        String text = value != null ? value : "";
        int start = Math.min(selectionStart, selectionEnd), end = Math.max(selectionStart, selectionEnd);
        return (start < 0 || end > text.length() || start == end) ? (autoUseAllInput ? text : "") : text.substring(start, end);
    }
    public static String testResultMessage(boolean success, boolean timedOut, boolean shouldCommit, String committedText, String errorMessage) {
        return GboardTopRowSwipeStrings.from(null).testResultMessage(success, timedOut, shouldCommit, committedText, errorMessage);
    }
    public static boolean commitManuallyEditedAfterUserEdit(CharSequence value) { return value != null && !value.toString().trim().isEmpty(); }
}
