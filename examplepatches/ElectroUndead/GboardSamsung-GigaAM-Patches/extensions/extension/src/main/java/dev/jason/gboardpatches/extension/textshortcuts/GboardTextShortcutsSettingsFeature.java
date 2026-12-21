package dev.jason.gboardpatches.extension.textshortcuts;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipboardManager;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.content.Context;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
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
        controlRows.add(new GboardPatchesSettingsContract.CommandRow(
                text(ctx, R.string.gboard_text_shortcuts_mode_title),
                modeLabel(ctx, mode),
                enabled,
                () -> showModeDialog(host, mode)));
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

            Button pasteBtn = new Button(ctx);
            pasteBtn.setText(text(ctx, R.string.gboard_text_shortcuts_from_clipboard));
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
            LinearLayout.LayoutParams pasteLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            pasteLp.gravity = Gravity.END;
            pasteLp.topMargin = dp(ctx, 6);
            container.addView(pasteBtn, pasteLp);

            AlertDialog.Builder builder = new AlertDialog.Builder(ctx)
                    .setTitle(existing == null
                            ? text(ctx, R.string.gboard_text_shortcuts_add_title)
                            : text(ctx, R.string.gboard_text_shortcuts_edit_title))
                    .setView(container)
                    .setPositiveButton(text(ctx, R.string.gboard_text_shortcuts_save), (d, which) -> {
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
                    })
                    .setNegativeButton(android.R.string.cancel, null);

            if (existing != null) {
                builder.setNeutralButton(text(ctx, R.string.gboard_text_shortcuts_delete), (d, which) -> {
                    GboardTextShortcutsSettings.deleteEntry(ctx, existing.shortcut);
                    GboardPatchesSettingsContract.refresh(host);
                });
            }

            Dialog dialog = builder.create();
            dialog.setOnDismissListener(d -> {
                if (onDismiss != null) {
                    onDismiss.run();
                }
                if (finishOnDismiss
                        && ctx instanceof Activity activity
                        && !activity.isFinishing()
                        && !activity.isDestroyed()) {
                    activity.finish();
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
