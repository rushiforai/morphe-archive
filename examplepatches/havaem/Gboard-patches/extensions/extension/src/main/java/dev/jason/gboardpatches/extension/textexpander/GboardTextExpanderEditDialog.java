package dev.jason.gboardpatches.extension.textexpander;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Adds or edits one shortcut in a single dialog: shortcut, the apps it works in, text,
 * variable buttons, and Delete when editing. The dialog stays open until what was typed is
 * valid.
 */
final class GboardTextExpanderEditDialog {
    private static final String[] VARIABLES = {"{date}", "{time}", "{date+1d}",
            "{date:dd/MM/yyyy}", "{time:HH:mm}", "{clipboard}", "{cursor}"};

    private GboardTextExpanderEditDialog() { }

    interface Save {
        void save(Map<String, String> shortcuts);
    }

    /**
     * {@code original} is the stored key, null when adding a shortcut. {@code appLabels} maps
     * the packages that can be picked to their names.
     */
    static void show(GboardPatchesSettingsContract.FeatureHost host, Map<String, String> current,
            Map<String, String> appLabels, String original, Save save) {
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
            shortcut.setText(original == null ? "" : GboardTextExpander.name(original));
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
            TextView help = new TextView(context);
            help.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            help.setText(text(context, R.string.gboard_patches_text_expander_variables_help));
            content.addView(help);

            // Most shortcuts work everywhere, so the app picker comes last.
            Set<String> apps = new LinkedHashSet<>(original == null
                    ? Set.of() : GboardTextExpander.apps(original));
            TextView appsRow = chip(context, appsLabel(context, apps, appLabels));
            appsRow.setOnClickListener(clicked -> pickApps(context, apps, appLabels,
                    () -> appsRow.setText(appsLabel(context, apps, appLabels))));
            LinearLayout.LayoutParams appsParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            appsParams.setMargins(0, dp(context, 4), 0, dp(context, 4));
            content.addView(appsRow, appsParams);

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
                builder.setNeutralButton(
                        text(context, R.string.gboard_patches_text_expander_delete), null);
            }
            AlertDialog dialog = builder.create();
            dialog.setOnDismissListener(ignored -> onDismiss.run());
            // A stray tap outside must not throw away typed text.
            dialog.setCanceledOnTouchOutside(false);
            if (original == null && dialog.getWindow() != null) {
                dialog.getWindow().setSoftInputMode(
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            }
            dialog.show();
            if (original != null) {
                // Set after show so cancelling the confirmation returns to the open editor.
                dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(clicked ->
                        new AlertDialog.Builder(context)
                                .setMessage(String.format(text(context,
                                        R.string.gboard_patches_text_expander_delete_confirm),
                                        GboardTextExpander.name(original)))
                                .setPositiveButton(text(context,
                                        R.string.gboard_patches_text_expander_delete),
                                        (button, which) -> {
                                            Map<String, String> updated =
                                                    new LinkedHashMap<>(current);
                                            updated.remove(original);
                                            save.save(updated);
                                            dialog.dismiss();
                                        })
                                .setNegativeButton(android.R.string.cancel, null)
                                .show());
            }
            // Set after show so a mistake keeps the dialog open with the error on the field.
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(clicked -> {
                String name = shortcut.getText().toString().trim();
                String value = expansion.getText().toString();
                if (!GboardTextExpander.validShortcut(name)) {
                    shortcut.setError(text(context,
                            R.string.gboard_patches_text_expander_invalid_shortcut));
                    return;
                }
                String key = GboardTextExpander.key(name, apps);
                if (!key.equals(original) && current.containsKey(key)) {
                    shortcut.setError(text(context, R.string.gboard_patches_text_expander_exists));
                    return;
                }
                if (value.isEmpty()) {
                    expansion.setError(text(context,
                            R.string.gboard_patches_text_expander_expansion_required));
                    return;
                }
                save.save(withShortcut(current, original, key, value));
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

    /** "Every app", or "Only in" with the app names. */
    static String appsLabel(Context context, Collection<String> apps,
            Map<String, String> appLabels) {
        if (apps.isEmpty()) return text(context, R.string.gboard_patches_text_expander_apps_all);
        List<String> names = new ArrayList<>();
        for (String app : apps) names.add(appLabels.getOrDefault(app, app));
        return String.format(text(context, R.string.gboard_patches_text_expander_apps_only),
                String.join(", ", names));
    }

    /** Apps come from where the keyboard was opened, as Android hides the installed list. */
    private static void pickApps(Context context, Set<String> apps,
            Map<String, String> appLabels, Runnable changed) {
        Map<String, String> options = new LinkedHashMap<>();
        for (String app : apps) options.put(app, appLabels.getOrDefault(app, app));
        appLabels.forEach(options::putIfAbsent);
        if (options.isEmpty()) {
            new AlertDialog.Builder(context)
                    .setMessage(text(context, R.string.gboard_patches_text_expander_apps_empty))
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        String[] packages = options.keySet().toArray(new String[0]);
        String[] labels = options.values().toArray(new String[0]);
        boolean[] checked = new boolean[packages.length];
        for (int i = 0; i < packages.length; i++) checked[i] = apps.contains(packages[i]);
        new AlertDialog.Builder(context)
                .setTitle(text(context, R.string.gboard_patches_text_expander_apps_title))
                .setMultiChoiceItems(labels, checked, (dialog, which, isChecked) ->
                        checked[which] = isChecked)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    apps.clear();
                    for (int i = 0; i < packages.length; i++) {
                        if (checked[i]) apps.add(packages[i]);
                    }
                    changed.run();
                })
                .setNeutralButton(text(context, R.string.gboard_patches_text_expander_apps_all),
                        (dialog, which) -> {
                            apps.clear();
                            changed.run();
                        })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static TextView chip(Context context, String label) {
        TextView chip = new TextView(context);
        chip.setText(label);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        chip.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        chip.setMinHeight(dp(context, 48));
        chip.setGravity(Gravity.CENTER_VERTICAL);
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
