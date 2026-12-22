package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.text.InputType;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Dialogs for creating and editing saved AI Write ("Describe your edit") custom instructions.
 */
final class RamblerWritingToolsDialogs {
    interface PromptSavedCallback {
        void onSaved(RamblerWritingToolsPrompts.SavedPrompt saved);
    }

    private RamblerWritingToolsDialogs() {
    }

    private static int dp(Activity activity, int value) {
        return (int) (value * activity.getResources().getDisplayMetrics().density + 0.5f);
    }

    static void showPromptEditorDialog(
            Activity activity,
            RamblerWritingToolsPrompts.SavedPrompt existing,
            PromptSavedCallback onSave,
            Runnable onDelete) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        int dp = dp(activity, 1);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp * 20, dp * 12, dp * 20, dp * 6);
        scroll.addView(container, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView labelHeader = new TextView(activity);
        labelHeader.setText("Chip label (optional)");
        labelHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        labelHeader.setTypeface(Typeface.DEFAULT_BOLD);
        labelHeader.setTextColor(pal.accent);
        container.addView(labelHeader);

        EditText labelInput = new EditText(activity);
        labelInput.setHint("e.g. Formal French (auto-generated if blank)");
        labelInput.setSingleLine(true);
        labelInput.setText(existing == null ? "" : existing.displayLabel());
        container.addView(labelInput);

        TextView instrHeader = new TextView(activity);
        instrHeader.setText("Edit instruction");
        instrHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        instrHeader.setTypeface(Typeface.DEFAULT_BOLD);
        instrHeader.setTextColor(pal.accent);
        LinearLayout.LayoutParams instrHeaderLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        instrHeaderLp.topMargin = dp * 12;
        container.addView(instrHeader, instrHeaderLp);

        EditText instrInput = new EditText(activity);
        instrInput.setHint("e.g. Rewrite in polite, concise English and fix grammar");
        instrInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        instrInput.setMinLines(3);
        instrInput.setMaxLines(7);
        instrInput.setText(existing == null ? "" : existing.instruction);
        container.addView(instrInput);

        android.widget.CheckBox showInMainCheck = new android.widget.CheckBox(activity);
        showInMainCheck.setText("Show on AI Rewrite bar");
        showInMainCheck.setTextColor(pal.primary);
        showInMainCheck.setChecked(existing == null || existing.showInMainPanel);
        LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        checkLp.topMargin = dp * 10;
        container.addView(showInMainCheck, checkLp);

        if (existing == null) {
            TextView starterButton = new TextView(activity);
            starterButton.setText("Starter prompts\u2026");
            starterButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            starterButton.setTypeface(Typeface.DEFAULT_BOLD);
            starterButton.setTextColor(pal.accent);
            starterButton.setPadding(0, dp * 12, 0, 0);
            starterButton.setClickable(true);
            starterButton.setFocusable(true);
            starterButton.setOnClickListener(v -> showStarterTemplatePicker(
                    activity, labelInput, instrInput));
            container.addView(starterButton);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(existing == null ? "Add AI Write prompt" : "Edit AI Write prompt")
                .setView(scroll)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null);

        if (existing != null && onDelete != null) {
            builder.setNeutralButton("Delete", (d, w) -> onDelete.run());
        }

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String instr = instrInput.getText() == null
                            ? ""
                            : instrInput.getText().toString().trim();
                    if (instr.isEmpty()) {
                        Toast.makeText(
                                activity,
                                "Enter an edit instruction first.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String lbl = labelInput.getText() == null
                            ? ""
                            : labelInput.getText().toString().trim();
                    RamblerWritingToolsPrompts.SavedPrompt saved =
                            RamblerWritingToolsPrompts.upsertPrompt(
                                    activity,
                                    existing == null ? null : existing.id,
                                    lbl,
                                    instr,
                                    showInMainCheck.isChecked());
                    dialog.dismiss();
                    if (saved != null && onSave != null) {
                        onSave.onSaved(saved);
                    }
                }));
        dialog.show();
    }

    private static void showStarterTemplatePicker(
            Activity activity,
            EditText labelInput,
            EditText instrInput) {
        final List<RamblerWritingToolsPrompts.StarterTemplate> templates =
                new ArrayList<RamblerWritingToolsPrompts.StarterTemplate>(
                        RamblerWritingToolsPrompts.STARTER_TEMPLATES);
        if (templates.isEmpty()) {
            return;
        }
        final String[] items = new String[templates.size()];
        for (int i = 0; i < templates.size(); i++) {
            RamblerWritingToolsPrompts.StarterTemplate tmpl = templates.get(i);
            items[i] = tmpl.label + "\n" + tmpl.instruction;
        }
        new AlertDialog.Builder(activity)
                .setTitle("Starter prompts")
                .setItems(items, (dialog, which) -> {
                    if (which < 0 || which >= templates.size()) {
                        return;
                    }
                    RamblerWritingToolsPrompts.StarterTemplate tmpl = templates.get(which);
                    labelInput.setText(tmpl.label);
                    labelInput.setSelection(labelInput.getText().length());
                    instrInput.setText(tmpl.instruction);
                    instrInput.setSelection(instrInput.getText().length());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
