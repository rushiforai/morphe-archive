package dev.srwi.gintype.extension.customholdpopups;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import dev.srwi.gintype.extension.R;
import dev.srwi.gintype.extension.settings.GboardSettingsText;
import dev.srwi.gintype.extension.thicctopbar.ThiccTopBarGboardReflector;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sleek, modern, light/dark adaptive dialog for adding, editing, deleting, or resetting hold popup
 * symbols and built-in actions using Gboard itself as the active soft keyboard.
 */
public final class GboardCustomHoldPopupsEditorDialog {

    private static final String TAG = "GboardCustomHoldPopups";

    public static final String MODE_ADD = "add";
    public static final String MODE_EDIT = "edit";

    private GboardCustomHoldPopupsEditorDialog() {
    }

    /**
     * Shows the Custom Hold Popup editor dialog inside the given Activity.
     *
     * @param activity           host Activity
     * @param mode               {@link #MODE_ADD} or {@link #MODE_EDIT}
     * @param baseKey            normalized base key label (e.g. "a", ".", "1")
     * @param currentSymbol      current symbol or action token (empty in add mode; pre-filled in edit mode)
     * @param originalSymbol     original default symbol when editing a default entry, or empty
     * @param userAdded          true when editing a user-added entry, false for default symbol
     * @param addedIndex         index in user-added list when {@code userAdded} is true
     * @param onSavedOrMutated   optional callback invoked after any Add/Save/Delete/Reset mutation
     * @param onDialogDismissed  optional callback invoked when the dialog is dismissed
     */
    public static AlertDialog show(
            Activity activity,
            String mode,
            String baseKey,
            String currentSymbol,
            String originalSymbol,
            boolean userAdded,
            int addedIndex,
            Runnable onSavedOrMutated,
            Runnable onDialogDismissed) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDialogDismissed != null) {
                onDialogDismissed.run();
            }
            return null;
        }
        String normalizedBaseKey = GboardCustomHoldPopupsSettings.normalizeBaseKey(baseKey);
        if (normalizedBaseKey.isEmpty()) {
            if (onDialogDismissed != null) {
                onDialogDismissed.run();
            }
            return null;
        }
        boolean isAddMode = MODE_ADD.equals(mode);
        boolean nightMode = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        int surfaceColor = nightMode ? 0xFF1E1F22 : 0xFFF7F8FC;
        int inputBgColor = nightMode ? 0xFF2B2D31 : 0xFFFFFFFF;
        int inputStrokeColor = nightMode ? 0xFF44474E : 0xFFD8DCE6;
        int segmentTrackColor = nightMode ? 0xFF2A2C31 : 0xFFE9ECF4;
        int textPrimary = nightMode ? 0xFFE3E3E8 : 0xFF1B1C1F;
        int textSecondary = nightMode ? 0xFF9EA2AE : 0xFF5A5E6B;
        int accentColor = resolveThemeAccent(activity, nightMode);
        int onAccentColor = isLightColor(accentColor) ? 0xFF14161A : 0xFFFFFFFF;
        int dangerColor = nightMode ? 0xFFFF897D : 0xFFB3261E;
        int dangerBgColor = nightMode ? 0x33FF897D : 0x1AB3261E;

        String displayKey = formatDisplayKey(normalizedBaseKey);
        String safeCurrent = currentSymbol == null ? "" : currentSymbol;
        String safeOriginal = originalSymbol == null || originalSymbol.isEmpty()
                ? safeCurrent
                : originalSymbol;
        GboardCustomHoldPopupsAction initialAction =
                isAddMode ? null : GboardCustomHoldPopupsAction.fromToken(safeCurrent);
        final boolean[] actionTabActive = new boolean[] { initialAction != null };
        final GboardCustomHoldPopupsAction[] selectedAction =
                new GboardCustomHoldPopupsAction[] { initialAction };

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(activity, 24), dp(activity, 22), dp(activity, 24), dp(activity, 20));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(surfaceColor);
        cardBg.setCornerRadius(dp(activity, 28));
        card.setBackground(cardBg);

        // Header row: key badge + title
        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView keyBadge = new TextView(activity);
        keyBadge.setText(displayKey);
        keyBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        keyBadge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        keyBadge.setTextColor(accentColor);
        keyBadge.setGravity(Gravity.CENTER);
        keyBadge.setMinWidth(dp(activity, 40));
        keyBadge.setMinHeight(dp(activity, 40));
        keyBadge.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(withAlpha(accentColor, nightMode ? 0.20f : 0.14f));
        badgeBg.setCornerRadius(dp(activity, 12));
        keyBadge.setBackground(badgeBg);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeParams.rightMargin = dp(activity, 14);
        headerRow.addView(keyBadge, badgeParams);

        TextView titleView = new TextView(activity);
        String titleText = isAddMode
                ? GboardSettingsText.format(
                        activity, R.string.gboard_patches_custom_hold_popups_dialog_add_title, displayKey)
                : GboardSettingsText.format(
                        activity, R.string.gboard_patches_custom_hold_popups_dialog_edit_title, displayKey);
        titleView.setText(titleText);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleView.setTextColor(textPrimary);
        headerRow.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(headerRow);

        // Subtitle description
        TextView subtitleView = new TextView(activity);
        String subtitleText;
        if (isAddMode) {
            subtitleText = GboardSettingsText.format(
                    activity,
                    R.string.gboard_patches_custom_hold_popups_dialog_add_subtitle,
                    displayKey);
        } else if (userAdded) {
            subtitleText = GboardSettingsText.format(
                    activity,
                    R.string.gboard_patches_custom_hold_popups_dialog_edit_added_subtitle,
                    displayKey);
        } else {
            subtitleText = GboardSettingsText.format(
                    activity,
                    R.string.gboard_patches_custom_hold_popups_dialog_edit_default_subtitle,
                    displayKey,
                    safeOriginal);
        }
        subtitleView.setText(subtitleText);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        subtitleView.setTextColor(textSecondary);
        subtitleView.setLineSpacing(0f, 1.15f);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(activity, 12);
        subtitleParams.bottomMargin = dp(activity, 14);
        card.addView(subtitleView, subtitleParams);

        // Mode switcher: Text / Symbol | Action
        LinearLayout tabBar = new LinearLayout(activity);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));
        GradientDrawable tabTrackBg = new GradientDrawable();
        tabTrackBg.setColor(segmentTrackColor);
        tabTrackBg.setCornerRadius(dp(activity, 16));
        tabBar.setBackground(tabTrackBg);
        LinearLayout.LayoutParams tabBarParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tabBarParams.bottomMargin = dp(activity, 14);

        TextView textTabBtn = buildSegmentButton(
                activity,
                GboardSettingsText.get(
                        activity, R.string.gboard_patches_custom_hold_popups_dialog_tab_text));
        TextView actionTabBtn = buildSegmentButton(
                activity,
                GboardSettingsText.get(
                        activity, R.string.gboard_patches_custom_hold_popups_dialog_tab_action));
        tabBar.addView(textTabBtn, new LinearLayout.LayoutParams(
                0, dp(activity, 36), 1f));
        tabBar.addView(actionTabBtn, new LinearLayout.LayoutParams(
                0, dp(activity, 36), 1f));
        card.addView(tabBar, tabBarParams);

        // Input field (Text / Symbol tab)
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        input.setHint(GboardSettingsText.get(
                activity, R.string.gboard_patches_custom_hold_popups_dialog_input_hint));
        input.setHintTextColor(withAlpha(textSecondary, 0.72f));
        input.setTextColor(textPrimary);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        input.setPadding(dp(activity, 16), dp(activity, 14), dp(activity, 16), dp(activity, 14));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(inputBgColor);
        inputBg.setCornerRadius(dp(activity, 16));
        inputBg.setStroke(dp(activity, 1), inputStrokeColor);
        input.setBackground(inputBg);
        if (!isAddMode && initialAction == null) {
            input.setText(safeCurrent);
            input.setSelectAllOnFocus(true);
        }
        card.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Inline error message view
        TextView errorView = new TextView(activity);
        errorView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        errorView.setTextColor(dangerColor);
        errorView.setVisibility(View.GONE);
        LinearLayout.LayoutParams errorParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        errorParams.topMargin = dp(activity, 6);

        // Action picker container (Action tab)
        LinearLayout actionPickerContainer = new LinearLayout(activity);
        actionPickerContainer.setOrientation(LinearLayout.VERTICAL);

        final Map<GboardCustomHoldPopupsAction, ActionChipViews> chipViewsByAction =
                new LinkedHashMap<GboardCustomHoldPopupsAction, ActionChipViews>();

        Runnable refreshActionChipStyles = () -> {
            for (Map.Entry<GboardCustomHoldPopupsAction, ActionChipViews> entry
                    : chipViewsByAction.entrySet()) {
                boolean isSelected = entry.getKey() == selectedAction[0];
                ActionChipViews views = entry.getValue();
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(activity, 14));
                if (isSelected) {
                    bg.setColor(withAlpha(accentColor, nightMode ? 0.24f : 0.14f));
                    bg.setStroke(dp(activity, 2), accentColor);
                } else {
                    bg.setColor(inputBgColor);
                    bg.setStroke(dp(activity, 1), inputStrokeColor);
                }
                GradientDrawable mask = new GradientDrawable();
                mask.setColor(Color.WHITE);
                mask.setCornerRadius(dp(activity, 14));
                views.container.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(withAlpha(accentColor, 0.18f)), bg, mask));
                int fgColor = isSelected ? accentColor : textPrimary;
                views.labelView.setTextColor(fgColor);
                views.labelView.setTypeface(Typeface.create(
                        "sans-serif-medium", isSelected ? Typeface.BOLD : Typeface.NORMAL));
                if (views.iconView != null) {
                    views.iconView.setColorFilter(isSelected ? accentColor : textSecondary);
                }
            }
        };

        GboardCustomHoldPopupsAction.Category[] categories =
                GboardCustomHoldPopupsAction.Category.values();
        for (int cIdx = 0; cIdx < categories.length; cIdx++) {
            GboardCustomHoldPopupsAction.Category category = categories[cIdx];
            TextView catHeader = new TextView(activity);
            catHeader.setText(category.displayName);
            catHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            catHeader.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            catHeader.setTextColor(textSecondary);
            LinearLayout.LayoutParams catParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (cIdx > 0) {
                catParams.topMargin = dp(activity, 10);
            }
            catParams.bottomMargin = dp(activity, 6);
            actionPickerContainer.addView(catHeader, catParams);

            List<GboardCustomHoldPopupsAction> actions =
                    GboardCustomHoldPopupsAction.actionsInCategory(category);
            for (int i = 0; i < actions.size(); i += 2) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rowParams.bottomMargin = dp(activity, 8);

                for (int col = 0; col < 2; col++) {
                    int idx = i + col;
                    if (idx < actions.size()) {
                        GboardCustomHoldPopupsAction action = actions.get(idx);
                        ActionChipViews chip = buildActionChip(activity, action, textPrimary, textSecondary);
                        chipViewsByAction.put(action, chip);
                        chip.container.setOnClickListener(v -> {
                            selectedAction[0] = action;
                            if (errorView.getVisibility() == View.VISIBLE) {
                                errorView.setVisibility(View.GONE);
                            }
                            refreshActionChipStyles.run();
                        });
                        LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        if (col == 0) {
                            chipParams.rightMargin = dp(activity, 4);
                        } else {
                            chipParams.leftMargin = dp(activity, 4);
                        }
                        row.addView(chip.container, chipParams);
                    } else {
                        View emptyCell = new View(activity);
                        LinearLayout.LayoutParams emptyParams = new LinearLayout.LayoutParams(
                                0, 0, 1f);
                        emptyParams.leftMargin = dp(activity, 4);
                        row.addView(emptyCell, emptyParams);
                    }
                }
                actionPickerContainer.addView(row, rowParams);
            }
        }
        refreshActionChipStyles.run();

        ScrollView actionScroll = new ScrollView(activity);
        actionScroll.setVerticalScrollBarEnabled(true);
        actionScroll.addView(actionPickerContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams actionScrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 260));
        card.addView(actionScroll, actionScrollParams);

        card.addView(errorView, errorParams);

        Runnable applyTabState = () -> {
            boolean isAction = actionTabActive[0];
            styleSegmentButton(activity, textTabBtn, !isAction, accentColor, onAccentColor, textSecondary);
            styleSegmentButton(activity, actionTabBtn, isAction, accentColor, onAccentColor, textSecondary);
            input.setVisibility(isAction ? View.GONE : View.VISIBLE);
            actionScroll.setVisibility(isAction ? View.VISIBLE : View.GONE);
            if (errorView.getVisibility() == View.VISIBLE) {
                errorView.setVisibility(View.GONE);
            }
        };
        applyTabState.run();

        textTabBtn.setOnClickListener(v -> {
            if (!actionTabActive[0]) return;
            actionTabActive[0] = false;
            applyTabState.run();
            input.post(() -> {
                try {
                    input.requestFocus();
                    InputMethodManager imm = (InputMethodManager) activity.getSystemService(
                            Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                    }
                } catch (Throwable ignored) {
                }
            });
        });

        actionTabBtn.setOnClickListener(v -> {
            if (actionTabActive[0]) return;
            actionTabActive[0] = true;
            applyTabState.run();
            try {
                input.clearFocus();
                InputMethodManager imm = (InputMethodManager) activity.getSystemService(
                        Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
                }
            } catch (Throwable ignored) {
            }
        });

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (errorView.getVisibility() == View.VISIBLE) {
                    errorView.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Action buttons bar
        LinearLayout buttonRow = new LinearLayout(activity);
        buttonRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams buttonRowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonRowParams.topMargin = dp(activity, 20);

        ScrollView scrollContainer = new ScrollView(activity);
        scrollContainer.setFillViewport(true);
        scrollContainer.addView(card, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(scrollContainer)
                .create();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int softInputState = actionTabActive[0]
                    ? WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    : WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE;
            window.setSoftInputMode(softInputState
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        SharedPreferences preferences = GboardCustomHoldPopupsSettings.resolvePreferences(activity);

        // Secondary destructive/reset action on the left in Edit mode:
        // - Delete: only for user-added entries
        // - Reset: only for already modified default entries
        boolean isModifiedDefault = !isAddMode
                && !userAdded
                && isDefaultSymbolCurrentlyModified(preferences, normalizedBaseKey, safeOriginal, safeCurrent);
        String deleteDisplayTarget = GboardCustomHoldPopupsAction.formatForDisplay(safeCurrent);

        if (!isAddMode && userAdded) {
            TextView deleteBtn = buildPillButton(
                    activity,
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_custom_hold_popups_dialog_action_delete),
                    dangerColor,
                    dangerBgColor);
            deleteBtn.setOnClickListener(v -> {
                new AlertDialog.Builder(activity)
                        .setTitle(GboardSettingsText.get(
                                activity, R.string.gboard_patches_custom_hold_popups_dialog_action_delete))
                        .setMessage(GboardSettingsText.format(
                                activity,
                                R.string.gboard_patches_custom_hold_popups_dialog_delete_confirm_message,
                                deleteDisplayTarget,
                                displayKey))
                        .setNegativeButton(
                                GboardSettingsText.get(activity, R.string.gboard_patches_dialog_cancel),
                                null)
                        .setPositiveButton(
                                GboardSettingsText.get(
                                        activity, R.string.gboard_patches_custom_hold_popups_dialog_action_delete),
                                (d, which) -> {
                                    boolean deleted = GboardCustomHoldPopupsSettings.deleteAddedSymbol(
                                            preferences, normalizedBaseKey, addedIndex, safeCurrent);
                                    if (deleted) {
                                        GboardCustomHoldPopupsRuntime.invalidateAndRefreshActiveKeyboards(activity);
                                        if (onSavedOrMutated != null) {
                                            onSavedOrMutated.run();
                                        }
                                        dialog.dismiss();
                                    } else {
                                        errorView.setText("This entry was already modified or removed.");
                                        errorView.setVisibility(View.VISIBLE);
                                    }
                                })
                        .show();
            });
            deleteBtn.setMinHeight(dp(activity, 42));
            buttonRow.addView(deleteBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else if (isModifiedDefault) {
            TextView resetBtn = buildPillButton(
                    activity,
                    GboardSettingsText.get(
                            activity, R.string.gboard_patches_custom_hold_popups_dialog_action_reset),
                    dangerColor,
                    dangerBgColor);
            resetBtn.setOnClickListener(v -> {
                new AlertDialog.Builder(activity)
                        .setTitle(GboardSettingsText.get(
                                activity, R.string.gboard_patches_custom_hold_popups_dialog_action_reset))
                        .setMessage(GboardSettingsText.format(
                                activity,
                                R.string.gboard_patches_custom_hold_popups_dialog_reset_confirm_message,
                                safeOriginal,
                                displayKey))
                        .setNegativeButton(
                                GboardSettingsText.get(activity, R.string.gboard_patches_dialog_cancel),
                                null)
                        .setPositiveButton(
                                GboardSettingsText.get(
                                        activity, R.string.gboard_patches_custom_hold_popups_dialog_action_reset),
                                (d, which) -> {
                                    GboardCustomHoldPopupsSettings.resetModifiedDefaultSymbol(
                                            preferences, normalizedBaseKey, safeOriginal);
                                    GboardCustomHoldPopupsRuntime.invalidateAndRefreshActiveKeyboards(activity);
                                    if (onSavedOrMutated != null) {
                                        onSavedOrMutated.run();
                                    }
                                    dialog.dismiss();
                                })
                        .show();
            });
            resetBtn.setMinHeight(dp(activity, 42));
            buttonRow.addView(resetBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Spacer
        View spacer = new View(activity);
        buttonRow.addView(spacer, new LinearLayout.LayoutParams(0, 0, 1f));

        // Cancel button
        TextView cancelBtn = buildPillButton(
                activity,
                GboardSettingsText.get(activity, R.string.gboard_patches_dialog_cancel),
                textSecondary,
                Color.TRANSPARENT);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        cancelBtn.setMinHeight(dp(activity, 42));
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelParams.rightMargin = dp(activity, 8);
        buttonRow.addView(cancelBtn, cancelParams);

        // Primary button (Add or Save)
        String primaryLabel = GboardSettingsText.get(
                activity,
                isAddMode
                        ? R.string.gboard_patches_custom_hold_popups_dialog_action_add
                        : R.string.gboard_patches_custom_hold_popups_dialog_action_save);
        TextView primaryBtn = buildPillButton(activity, primaryLabel, onAccentColor, accentColor);
        primaryBtn.setMinHeight(dp(activity, 42));
        Runnable commitAction = () -> {
            String valueToSave;
            if (actionTabActive[0]) {
                if (selectedAction[0] == null) {
                    errorView.setText(GboardSettingsText.get(
                            activity,
                            R.string.gboard_patches_custom_hold_popups_dialog_error_no_action));
                    errorView.setVisibility(View.VISIBLE);
                    return;
                }
                valueToSave = selectedAction[0].toToken();
            } else {
                String rawInput = input.getText() == null ? "" : input.getText().toString();
                if (GboardCustomHoldPopupsSettings.PENCIL_SYMBOL.equals(rawInput.trim())) {
                    errorView.setText(GboardSettingsText.get(
                            activity,
                            R.string.gboard_patches_custom_hold_popups_dialog_error_reserved_pencil));
                    errorView.setVisibility(View.VISIBLE);
                    return;
                }
                String sanitized = GboardCustomHoldPopupsSettings.sanitizeSymbol(rawInput);
                if (sanitized.isEmpty()) {
                    errorView.setText(GboardSettingsText.get(
                            activity,
                            R.string.gboard_patches_custom_hold_popups_dialog_error_empty));
                    errorView.setVisibility(View.VISIBLE);
                    return;
                }
                valueToSave = sanitized;
            }
            boolean ok;
            if (isAddMode) {
                ok = GboardCustomHoldPopupsSettings.addCustomSymbol(
                        preferences, normalizedBaseKey, valueToSave);
            } else if (userAdded) {
                ok = GboardCustomHoldPopupsSettings.updateAddedSymbol(
                        preferences, normalizedBaseKey, addedIndex, safeCurrent, valueToSave);
            } else {
                ok = GboardCustomHoldPopupsSettings.setModifiedDefaultSymbol(
                        preferences, normalizedBaseKey, safeOriginal, valueToSave);
            }
            if (ok) {
                GboardCustomHoldPopupsRuntime.invalidateAndRefreshActiveKeyboards(activity);
                if (onSavedOrMutated != null) {
                    onSavedOrMutated.run();
                }
                dialog.dismiss();
            } else {
                errorView.setText("Unable to save changes. Please reopen the editor.");
                errorView.setVisibility(View.VISIBLE);
            }
        };
        primaryBtn.setOnClickListener(v -> commitAction.run());
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                commitAction.run();
                return true;
            }
            return false;
        });
        buttonRow.addView(primaryBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(buttonRow, buttonRowParams);

        dialog.setOnShowListener(ignored -> {
            if (!actionTabActive[0]) {
                input.post(() -> {
                    try {
                        input.requestFocus();
                        if (!isAddMode && input.getText() != null) {
                            input.selectAll();
                        }
                        InputMethodManager imm = (InputMethodManager) activity.getSystemService(
                                Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "Unable to focus custom hold popup editor input", t);
                    }
                });
            }
        });
        dialog.setOnDismissListener(ignored -> {
            if (onDialogDismissed != null) {
                try {
                    onDialogDismissed.run();
                } catch (Throwable ignoredErr) {
                }
            }
        });

        try {
            dialog.show();
            return dialog;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to show Custom Hold Popups editor dialog", t);
            if (onDialogDismissed != null) {
                onDialogDismissed.run();
            }
            return null;
        }
    }

    private static final class ActionChipViews {
        final LinearLayout container;
        final ImageView iconView;
        final TextView labelView;

        ActionChipViews(LinearLayout container, ImageView iconView, TextView labelView) {
            this.container = container;
            this.iconView = iconView;
            this.labelView = labelView;
        }
    }

    private static ActionChipViews buildActionChip(
            Context context,
            GboardCustomHoldPopupsAction action,
            int textPrimary,
            int textSecondary) {
        LinearLayout chip = new LinearLayout(context);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(dp(context, 10), dp(context, 10), dp(context, 10), dp(context, 10));
        chip.setClickable(true);
        chip.setFocusable(true);

        ImageView iconView = null;
        int iconResId = GboardCustomHoldPopupsRuntime.resolveActionIconResId(context, action);
        if (iconResId != 0) {
            try {
                Drawable drawable = context.getDrawable(iconResId);
                if (drawable != null) {
                    iconView = new ImageView(context);
                    iconView.setImageDrawable(drawable.mutate());
                    iconView.setColorFilter(textSecondary);
                    LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                            dp(context, 18), dp(context, 18));
                    iconParams.rightMargin = dp(context, 8);
                    chip.addView(iconView, iconParams);
                }
            } catch (Throwable ignored) {
            }
        }

        TextView label = new TextView(context);
        label.setText(action.displayName);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        label.setTextColor(textPrimary);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        chip.addView(label, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        return new ActionChipViews(chip, iconView, label);
    }

    private static TextView buildSegmentButton(Context context, String label) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        return btn;
    }

    private static void styleSegmentButton(
            Context context,
            TextView btn,
            boolean active,
            int accentColor,
            int onAccentColor,
            int inactiveTextColor) {
        btn.setTextColor(active ? onAccentColor : inactiveTextColor);
        btn.setTypeface(Typeface.create(
                "sans-serif-medium", active ? Typeface.BOLD : Typeface.NORMAL));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 12));
        bg.setColor(active ? accentColor : Color.TRANSPARENT);
        btn.setBackground(bg);
    }

    private static boolean isDefaultSymbolCurrentlyModified(
            SharedPreferences preferences,
            String normalizedBaseKey,
            String originalSymbol,
            String currentSymbol) {
        String normOrig = GboardCustomHoldPopupsSettings.normalizeDefaultKey(originalSymbol);
        if (normOrig.isEmpty()) {
            return false;
        }
        GboardCustomHoldPopupsSettings.KeyHoldRules rules =
                GboardCustomHoldPopupsSettings.readKeyRules(preferences, normalizedBaseKey);
        if (rules.modifiedDefaults.containsKey(normOrig)) {
            return true;
        }
        return !TextUtils.isEmpty(currentSymbol)
                && !normOrig.equals(GboardCustomHoldPopupsSettings.normalizeDefaultKey(currentSymbol));
    }

    private static String formatDisplayKey(String normalizedBaseKey) {
        if (normalizedBaseKey == null || normalizedBaseKey.isEmpty()) {
            return "?";
        }
        if (normalizedBaseKey.length() == 1 && Character.isLetter(normalizedBaseKey.charAt(0))) {
            return normalizedBaseKey.toUpperCase(java.util.Locale.ROOT);
        }
        return normalizedBaseKey;
    }

    private static TextView buildPillButton(
            Context context,
            String label,
            int textColor,
            int backgroundColor) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        btn.setClickable(true);
        btn.setFocusable(true);
        GradientDrawable content = new GradientDrawable();
        content.setColor(backgroundColor);
        content.setCornerRadius(dp(context, 21));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(context, 21));
        btn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(withAlpha(textColor, 0.16f)), content, mask));
        return btn;
    }

    private static int resolveThemeAccent(Context context, boolean nightMode) {
        return ThiccTopBarGboardReflector.resolveNormalAccentColor(context, nightMode);
    }

    private static boolean isLightColor(int color) {
        double r = Color.red(color) / 255.0;
        double g = Color.green(color) / 255.0;
        double b = Color.blue(color) / 255.0;
        double luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        return luminance > 0.58;
    }

    private static int withAlpha(int color, float alphaFraction) {
        int alpha = Math.max(0, Math.min(255, Math.round(255f * alphaFraction)));
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
