package dev.jason.gboardpatches.extension.textshortcuts;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardNewSettingsHighlight;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Samsung Keyboard-style Text Shortcuts management screen.
 */
public final class GboardTextShortcutsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardTextShortcutsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_text_shortcuts_title);
    }

    @Override
    public String getEntrySummary() {
        int count = GboardTextShortcutsSettings.readEntries(context).size();
        if (count > 0) {
            return text(context, R.string.gboard_text_shortcuts_summary) + " (" + count + ")";
        }
        return text(context, R.string.gboard_text_shortcuts_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.TAG;
    }

    @Override
    public String getEntryTone() {
        return "indigo";
    }

    @Override
    public void onVisible(GboardPatchesSettingsContract.FeatureHost host) {
        if (GboardTextShortcutsRuntime.consumePendingQuickAddDialog()) {
            showEditorDialog(host, null, true);
        }
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_TEXT_SHORTCUTS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        GboardNewSettingsHighlight.markItemViewed(ctx, GboardNewSettingsHighlight.ITEM_TEXT_SHORTCUTS);

        boolean enabled = GboardTextShortcutsSettings.isEnabled(ctx);
        int mode = GboardTextShortcutsSettings.getExpansionMode(ctx);
        List<GboardTextShortcutsSettings.Entry> entries = GboardTextShortcutsSettings.readEntries(ctx);

        List<GboardPatchesSettingsContract.Row> controlRows = new ArrayList<>();
        controlRows.add(new GboardPatchesSettingsContract.SwitchRow(
                text(ctx, R.string.gboard_text_shortcuts_enable_title),
                text(ctx, R.string.gboard_text_shortcuts_enable_summary),
                true,
                enabled,
                checked -> {
                    GboardNewSettingsHighlight.markItemViewed(ctx, GboardNewSettingsHighlight.ITEM_TEXT_SHORTCUTS);
                    GboardTextShortcutsSettings.setEnabled(ctx, checked);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        controlRows.add(new GboardPatchesSettingsContract.NavigationRow(
                text(ctx, R.string.gboard_text_shortcuts_mode_title),
                modeLabel(ctx, mode),
                enabled,
                () -> showModeDialog(host, mode)));
        controlRows.add(new GboardPatchesSettingsContract.NavigationRow(
                text(ctx, R.string.gboard_patches_preview_label),
                text(ctx, R.string.gboard_text_shortcuts_mode_title),
                enabled,
                () -> GboardPatchesSettingsContract.showPreviewDialog(
                        host, buildModesPreviewSpec(ctx, mode))));
        controlRows.add(new GboardPatchesSettingsContract.CommandRow(
                text(ctx, R.string.gboard_text_shortcuts_add_title),
                text(ctx, R.string.gboard_text_shortcuts_add_summary),
                true,
                () -> showEditorDialog(host, null)));

        List<GboardPatchesSettingsContract.Row> entryRows = new ArrayList<>();
        if (entries.isEmpty()) {
            entryRows.add(new GboardPatchesSettingsContract.InfoRow(
                    text(ctx, R.string.gboard_text_shortcuts_empty_title),
                    text(ctx, R.string.gboard_text_shortcuts_empty_summary),
                    false));
        } else {
            for (GboardTextShortcutsSettings.Entry entry : entries) {
                String preview = formatPhrasePreview(entry.phrase);
                entryRows.add(new GboardPatchesSettingsContract.CommandRow(
                        entry.shortcut,
                        preview,
                        true,
                        () -> showEditorDialog(host, entry)));
            }
        }

        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
        sections.add(new GboardPatchesSettingsContract.Section(
                text(ctx, R.string.gboard_text_shortcuts_title),
                null,
                GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                controlRows));
        String listHeader = text(ctx, R.string.gboard_text_shortcuts_list_section)
                + (entries.isEmpty() ? "" : " (" + entries.size() + ")");
        sections.add(new GboardPatchesSettingsContract.Section(
                listHeader,
                null,
                GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                entryRows));

        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_text_shortcuts_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_text_shortcuts_title),
                text(ctx, R.string.gboard_text_shortcuts_summary),
                Collections.emptyList(),
                sections);
    }

    private static void showModeDialog(GboardPatchesSettingsContract.FeatureHost host, int currentMode) {
        Context ctx = host.getContext();
        String[] labels = new String[] {
                text(ctx, R.string.gboard_text_shortcuts_mode_suggestion),
                text(ctx, R.string.gboard_text_shortcuts_mode_auto_space),
                text(ctx, R.string.gboard_text_shortcuts_mode_both)
        };
        String[] values = new String[] {"0", "1", "2"};
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                text(ctx, R.string.gboard_text_shortcuts_mode_title),
                labels,
                values,
                String.valueOf(currentMode),
                null,
                null,
                chosen -> {
                    try {
                        GboardTextShortcutsSettings.setExpansionMode(ctx, Integer.parseInt(chosen));
                        GboardPatchesSettingsContract.refresh(host);
                    } catch (Throwable ignored) {
                    }
                });
    }

    private static String modeLabel(Context ctx, int mode) {
        if (mode == GboardTextShortcutsSettings.MODE_AUTO_SPACE) {
            return text(ctx, R.string.gboard_text_shortcuts_mode_auto_space);
        }
        if (mode == GboardTextShortcutsSettings.MODE_BOTH) {
            return text(ctx, R.string.gboard_text_shortcuts_mode_both);
        }
        return text(ctx, R.string.gboard_text_shortcuts_mode_suggestion);
    }

    private static GboardPatchesSettingsContract.PreviewSpec buildModesPreviewSpec(
            Context ctx, int currentMode) {
        String samsungCaption = modeCaption(
                ctx, GboardTextShortcutsSettings.MODE_SUGGESTION, currentMode);
        String autoCaption = modeCaption(
                ctx, GboardTextShortcutsSettings.MODE_AUTO_SPACE, currentMode);
        String bothCaption = modeCaption(
                ctx, GboardTextShortcutsSettings.MODE_BOTH, currentMode);
        return new GboardPatchesSettingsContract.PreviewSpec(
                text(ctx, R.string.gboard_text_shortcuts_mode_title),
                "",
                GboardPatchesSettingsContract.PreviewLayout.STACKED,
                GboardPatchesSettingsContract.PreviewVideo.fromAsset(
                        "settings-previews/textshortcuts/mode_samsung.mp4",
                        samsungCaption,
                        currentMode == GboardTextShortcutsSettings.MODE_SUGGESTION),
                GboardPatchesSettingsContract.PreviewVideo.fromAsset(
                        "settings-previews/textshortcuts/mode_auto_space.mp4",
                        autoCaption,
                        currentMode == GboardTextShortcutsSettings.MODE_AUTO_SPACE),
                GboardPatchesSettingsContract.PreviewVideo.fromAsset(
                        "settings-previews/textshortcuts/mode_both.mp4",
                        bothCaption,
                        currentMode == GboardTextShortcutsSettings.MODE_BOTH));
    }

    private static String modeCaption(Context ctx, int mode, int currentMode) {
        String label = modeLabel(ctx, mode);
        return mode == currentMode ? "✓ " + label : label;
    }

    private static void showEditorDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            GboardTextShortcutsSettings.Entry existing) {
        showEditorDialog(host, existing, false);
    }

    private static void showEditorDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            GboardTextShortcutsSettings.Entry existing,
            boolean finishOnDismiss) {
        Context ctx = host.getContext();
        GboardPatchesSettingsContract.showManagedDialog(host, onDismiss -> {
            LinearLayout container = new LinearLayout(ctx);
            container.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(ctx, 20);
            container.setPadding(pad, dp(ctx, 12), pad, dp(ctx, 4));

            TextView shortcutLabel = new TextView(ctx);
            shortcutLabel.setText(text(ctx, R.string.gboard_text_shortcuts_field_shortcut));
            shortcutLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            container.addView(shortcutLabel);

            EditText shortcutInput = new EditText(ctx);
            shortcutInput.setSingleLine(true);
            shortcutInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            shortcutInput.setHint(text(ctx, R.string.gboard_text_shortcuts_field_shortcut_hint));
            if (existing != null) {
                shortcutInput.setText(existing.shortcut);
                shortcutInput.setSelection(existing.shortcut.length());
            }
            container.addView(shortcutInput);

            TextView phraseLabel = new TextView(ctx);
            phraseLabel.setText(text(ctx, R.string.gboard_text_shortcuts_field_phrase));
            phraseLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            labelLp.topMargin = dp(ctx, 12);
            container.addView(phraseLabel, labelLp);

            EditText phraseInput = new EditText(ctx);
            phraseInput.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            phraseInput.setMinLines(2);
            phraseInput.setMaxLines(6);
            phraseInput.setGravity(Gravity.TOP | Gravity.START);
            phraseInput.setHint(text(ctx, R.string.gboard_text_shortcuts_field_phrase_hint));
            if (existing != null) {
                phraseInput.setText(existing.phrase);
            }
            container.addView(phraseInput);

            boolean dark = (ctx.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            boolean[] keepScreenOpen = new boolean[] {false};
            Dialog[] dialogRef = new Dialog[1];
            android.view.View activityContent = (finishOnDismiss && existing == null && ctx instanceof Activity act)
                    ? act.findViewById(android.R.id.content)
                    : null;
            if (activityContent != null) {
                activityContent.setAlpha(0f);
            }

            int tonalBg = dark ? Color.parseColor("#263244") : Color.parseColor("#E4EBF7");
            int tonalFg = dark ? Color.parseColor("#EDF1F7") : Color.parseColor("#141820");
            int tonalStroke = dark ? Color.parseColor("#3B4C66") : Color.parseColor("#C7D6EE");
            int cancelBg = dark ? Color.parseColor("#C62828") : Color.parseColor("#D93025");
            int cancelFg = Color.WHITE;
            int saveBg = dark ? Color.parseColor("#2979FF") : Color.parseColor("#0A66FF");
            int saveFg = Color.WHITE;
            int rippleColor = dark ? Color.parseColor("#3DFFFFFF") : Color.parseColor("#26000000");
            int gap = dp(ctx, 10);

            LinearLayout utilityRow = new LinearLayout(ctx);
            utilityRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams utilityRowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            utilityRowLp.topMargin = dp(ctx, 12);

            if (finishOnDismiss && existing == null) {
                Button viewAllBtn = createDialogPillButton(
                        ctx,
                        text(ctx, R.string.gboard_text_shortcuts_view_all),
                        tonalBg,
                        tonalFg,
                        tonalStroke,
                        rippleColor,
                        42);
                viewAllBtn.setOnClickListener(v -> {
                    keepScreenOpen[0] = true;
                    if (activityContent != null) {
                        activityContent.setAlpha(1f);
                    }
                    Dialog active = dialogRef[0];
                    if (active != null) {
                        active.dismiss();
                    }
                });
                LinearLayout.LayoutParams viewAllLp = new LinearLayout.LayoutParams(
                        0, dp(ctx, 42), 1f);
                viewAllLp.rightMargin = gap;
                utilityRow.addView(viewAllBtn, viewAllLp);
            }

            Button pasteBtn = createDialogPillButton(
                    ctx,
                    text(ctx, R.string.gboard_text_shortcuts_from_clipboard),
                    tonalBg,
                    tonalFg,
                    tonalStroke,
                    rippleColor,
                    42);
            pasteBtn.setOnClickListener(v -> {
                try {
                    ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                            && cm.getPrimaryClip().getItemCount() > 0) {
                        CharSequence clip = cm.getPrimaryClip().getItemAt(0).coerceToText(ctx);
                        if (clip != null && clip.length() > 0) {
                            phraseInput.setText(clip);
                            phraseInput.setSelection(clip.length());
                        }
                    }
                } catch (Throwable ignored) {
                }
            });
            utilityRow.addView(pasteBtn, new LinearLayout.LayoutParams(
                    0, dp(ctx, 42), 1f));
            container.addView(utilityRow, utilityRowLp);

            LinearLayout primaryRow = new LinearLayout(ctx);
            primaryRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams primaryRowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            primaryRowLp.topMargin = dp(ctx, 10);
            primaryRowLp.bottomMargin = dp(ctx, 12);

            Button cancelBtn = createDialogPillButton(
                    ctx,
                    text(ctx, R.string.gboard_patches_dialog_cancel),
                    cancelBg,
                    cancelFg,
                    0,
                    rippleColor,
                    44);
            cancelBtn.setOnClickListener(v -> {
                Dialog active = dialogRef[0];
                if (active != null) {
                    active.dismiss();
                }
            });
            LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                    0, dp(ctx, 44), 1f);
            cancelLp.rightMargin = gap;
            primaryRow.addView(cancelBtn, cancelLp);

            Button saveBtn = createDialogPillButton(
                    ctx,
                    text(ctx, R.string.gboard_text_shortcuts_save),
                    saveBg,
                    saveFg,
                    0,
                    rippleColor,
                    44);
            saveBtn.setOnClickListener(v -> {
                String s = shortcutInput.getText() == null ? "" : shortcutInput.getText().toString().trim();
                String p = phraseInput.getText() == null ? "" : phraseInput.getText().toString();
                if (!GboardTextShortcutsSettings.isValidShortcut(s)
                        || !GboardTextShortcutsSettings.isValidPhrase(p)) {
                    GboardPatchesSettingsContract.showMessage(
                            host, text(ctx, R.string.gboard_text_shortcuts_invalid));
                    return;
                }
                GboardTextShortcutsSettings.upsertEntry(
                        ctx, existing == null ? null : existing.shortcut, s, p);
                GboardPatchesSettingsContract.refresh(host);
                Dialog active = dialogRef[0];
                if (active != null) {
                    active.dismiss();
                }
            });
            primaryRow.addView(saveBtn, new LinearLayout.LayoutParams(
                    0, dp(ctx, 44), 1f));
            container.addView(primaryRow, primaryRowLp);

            if (existing != null) {
                int deleteStroke = dark ? Color.parseColor("#EF5350") : Color.parseColor("#D93025");
                int deleteFg = dark ? Color.parseColor("#FF8A80") : Color.parseColor("#D93025");
                Button deleteBtn = createDialogOutlinedButton(
                        ctx,
                        text(ctx, R.string.gboard_text_shortcuts_delete),
                        deleteStroke,
                        deleteFg,
                        rippleColor,
                        40);
                deleteBtn.setOnClickListener(v -> {
                    GboardTextShortcutsSettings.deleteEntry(ctx, existing.shortcut);
                    GboardPatchesSettingsContract.refresh(host);
                    Dialog active = dialogRef[0];
                    if (active != null) {
                        active.dismiss();
                    }
                });
                LinearLayout.LayoutParams deleteLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 40));
                deleteLp.bottomMargin = dp(ctx, 12);
                primaryRowLp.bottomMargin = dp(ctx, 8);
                container.addView(deleteBtn, deleteLp);
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(ctx)
                    .setTitle(existing == null
                            ? text(ctx, R.string.gboard_text_shortcuts_add_title)
                            : text(ctx, R.string.gboard_text_shortcuts_edit_title))
                    .setView(container);

            Dialog dialog = builder.create();
            dialogRef[0] = dialog;
            dialog.setOnDismissListener(d -> {
                if (onDismiss != null) {
                    onDismiss.run();
                }
                if (finishOnDismiss
                        && !keepScreenOpen[0]
                        && ctx instanceof Activity activity
                        && !activity.isFinishing()
                        && !activity.isDestroyed()) {
                    activity.finish();
                    try {
                        activity.overridePendingTransition(0, 0);
                    } catch (Throwable ignored) {
                    }
                } else if (activityContent != null) {
                    activityContent.setAlpha(1f);
                }
            });
            Window win = dialog.getWindow();
            if (win != null) {
                win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            }
            dialog.show();
            shortcutInput.requestFocus();
            return true;
        });
    }

    private static Button createDialogPillButton(
            Context ctx,
            String label,
            int bgColor,
            int fgColor,
            int strokeColor,
            int rippleColor,
            int heightDp) {
        Button button = new Button(ctx);
        button.setText(label);
        button.setAllCaps(false);
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextColor(fgColor);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(ctx, 12), 0, dp(ctx, 12), 0);
        button.setStateListAnimator(null);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bgColor);
        if (strokeColor != 0) {
            shape.setStroke(Math.max(1, dp(ctx, 1)), strokeColor);
        }
        shape.setCornerRadius(dp(ctx, Math.max(12, heightDp / 2)));
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(rippleColor), shape, shape));
        return button;
    }

    private static Button createDialogOutlinedButton(
            Context ctx,
            String label,
            int strokeColor,
            int fgColor,
            int rippleColor,
            int heightDp) {
        Button button = createDialogPillButton(
                ctx, label, Color.TRANSPARENT, fgColor, 0, rippleColor, heightDp);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.TRANSPARENT);
        shape.setStroke(Math.max(1, dp(ctx, 1)), strokeColor);
        shape.setCornerRadius(dp(ctx, Math.max(12, heightDp / 2)));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(ctx, Math.max(12, heightDp / 2)));
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(rippleColor), shape, mask));
        return button;
    }

    private static String formatPhrasePreview(String phrase) {
        if (phrase == null) {
            return "";
        }
        String single = phrase.replace('\n', ' ').trim();
        return single.length() > 90 ? single.substring(0, 89) + "…" : single;
    }

    private static int dp(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
