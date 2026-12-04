package dev.jason.gboardpatches.extension.textexpander;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.LinkedHashMap;
import java.util.Map;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Adds or edits one shortcut in a single dialog: shortcut, text, variable buttons, and Delete
 * when editing. The dialog stays open until what was typed is valid.
 */
final class GboardTextExpanderEditDialog {
    private static final String[] VARIABLES = {"{date}", "{time}", "{clipboard}", "{cursor}"};

    private GboardTextExpanderEditDialog() { }

    interface Save {
        void save(Map<String, String> shortcuts);
    }

    /** {@code original} is null when adding a shortcut. */
    static void show(GboardPatchesSettingsContract.FeatureHost host, Map<String, String> current,
            String original, Save save) {
        GboardPatchesSettingsContract.showManagedDialog(host, onDismiss -> {
            Context context = host.getContext();
            LinearLayout content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(context, 20);
            content.setPadding(pad, dp(context, 8), pad, 0);

            EditText shortcut = new EditText(context);
            shortcut.setSingleLine(true);
            shortcut.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            shortcut.setHint(text(context, R.string.gboard_patches_text_expander_shortcut_hint));
            shortcut.setText(original == null ? "" : original);
            content.addView(shortcut);

            EditText expansion = new EditText(context);
            expansion.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            expansion.setMinLines(3);
            expansion.setMaxLines(8);
            expansion.setGravity(Gravity.TOP | Gravity.START);
            expansion.setHint(text(context, R.string.gboard_patches_text_expander_expansion_hint));
            String initial = original == null ? null : current.get(original);
            expansion.setText(initial == null ? "" : initial);
            content.addView(expansion);

            // Variables go in at the cursor of the text box.
            LinearLayout chips = new LinearLayout(context);
            chips.setOrientation(LinearLayout.HORIZONTAL);
            for (String variable : VARIABLES) {
                TextView chip = chip(context, variable);
                chip.setOnClickListener(clicked -> {
                    int start = Math.max(0, expansion.getSelectionStart());
                    int end = Math.max(0, expansion.getSelectionEnd());
                    expansion.getText().replace(Math.min(start, end), Math.max(start, end),
                            variable);
                    expansion.requestFocus();
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMarginEnd(dp(context, 8));
                chips.addView(chip, params);
            }
            HorizontalScrollView chipScroll = new HorizontalScrollView(context);
            chipScroll.setHorizontalScrollBarEnabled(false);
            chipScroll.setPadding(0, dp(context, 8), 0, dp(context, 4));
            chipScroll.addView(chips);
            content.addView(chipScroll);

            ScrollView scroll = new ScrollView(context);
            scroll.addView(content);
            AlertDialog.Builder builder = new AlertDialog.Builder(context)
                    .setTitle(text(context, original == null
                            ? R.string.gboard_patches_text_expander_add
                            : R.string.gboard_patches_text_expander_edit))
                    .setView(scroll)
                    .setPositiveButton(text(context, R.string.gboard_patches_text_expander_save),
                            null)
                    .setNegativeButton(android.R.string.cancel, null);
            if (original != null) {
                builder.setNeutralButton(text(context, R.string.gboard_patches_text_expander_delete),
                        (button, which) -> {
                            Map<String, String> updated = new LinkedHashMap<>(current);
                            updated.remove(original);
                            save.save(updated);
                        });
            }
            AlertDialog dialog = builder.create();
            dialog.setOnDismissListener(ignored -> onDismiss.run());
            dialog.show();
            // Set after show so a mistake keeps the dialog open with the error on the field.
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(clicked -> {
                String name = shortcut.getText().toString().trim();
                String value = expansion.getText().toString();
                if (!GboardTextExpander.validShortcut(name)) {
                    shortcut.setError(text(context,
                            R.string.gboard_patches_text_expander_invalid_shortcut));
                    return;
                }
                if (!name.equals(original) && current.containsKey(name)) {
                    shortcut.setError(text(context, R.string.gboard_patches_text_expander_exists));
                    return;
                }
                if (value.isEmpty()) {
                    expansion.setError(text(context,
                            R.string.gboard_patches_text_expander_expansion_required));
                    return;
                }
                save.save(withShortcut(current, original, name, value));
                dialog.dismiss();
            });
            if (original == null) shortcut.requestFocus();
            return true;
        });
    }

    /** A renamed shortcut keeps its place in the list; a new one goes last. */
    static Map<String, String> withShortcut(Map<String, String> current, String original,
            String name, String value) {
        Map<String, String> updated = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : current.entrySet()) {
            if (entry.getKey().equals(original)) {
                updated.put(name, value);
            } else {
                updated.put(entry.getKey(), entry.getValue());
            }
        }
        updated.put(name, value);
        return updated;
    }

    private static TextView chip(Context context, String label) {
        TextView chip = new TextView(context);
        chip.setText(label);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        chip.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(context, 16));
        background.setStroke(dp(context, 1), (chip.getCurrentTextColor() & 0x00FFFFFF) | 0x55000000);
        chip.setBackground(background);
        return chip;
    }

    private static String text(Context context, int id) {
        return GboardSettingsText.get(context, id);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
