package com.akshaykadam.pixelboard.extension.keyboard;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.akshaykadam.pixelboard.extension.settings.GboardPatchesSettingsContract;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Settings screen inside Advanced settings for Vixa Keyboard Quick Paste,
 * offline Smart Shortcuts, and on-device custom snippets.
 */
public final class VixaAdvancedSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private static final String TAG = "VixaSettings";

    public VixaAdvancedSettingsFeature(Context ignored) {
    }

    @Override
    public String getEntryTitle() {
        return "Vixa Tools";
    }

    @Override
    public String getEntrySummary() {
        return "Quick Paste, calculator, date shortcuts, and local snippets";
    }

    @Override
    public boolean isAvailable(Context context) {
        return true;
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null || host.getContext() == null) {
            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(),
                    "Vixa",
                    getEntryTitle(),
                    "",
                    Collections.emptyList());
        }
        Context context = host.getContext();
        boolean longPressPaste = VixaQuickPasteRuntime.isLongPressVPasteEnabled(context);
        boolean shortcutsEnabled = VixaSmartShortcutsRuntime.isEnabled(context);
        Map<String, String> snippets = VixaSmartShortcutsRuntime.parseSnippets(
                VixaSmartShortcutsRuntime.readCustomSnippetsRaw(context));
        String snippetsSummary = snippets.isEmpty()
                ? "Add local trigger=expansion lines (e.g. ;mail=you@example.com)"
                : snippets.size() + " local snippet(s) saved on device";

        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                "Long-press V to Paste",
                "Paste immediately when holding Latin V (Bangla layout unaffected)",
                true,
                longPressPaste,
                value -> {
                    VixaQuickPasteRuntime.writeLongPressVPasteEnabled(context, value);
                    refreshSafely(host);
                }));
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                "Smart Shortcuts",
                "Offline =calc= math, ;date, ;bdate, ;time, and custom snippets (off in passwords)",
                true,
                shortcutsEnabled,
                value -> {
                    VixaSmartShortcutsRuntime.writeEnabled(context, value);
                    refreshSafely(host);
                }));
        rows.add(new GboardPatchesSettingsContract.ActionRow(
                "Custom Snippets",
                snippetsSummary,
                shortcutsEnabled,
                false,
                () -> showSnippetsDialog(host, context)));

        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(),
                "Vixa",
                getEntryTitle(),
                "On-device tools \u2022 zero network calls \u2022 stored only in local preferences",
                Collections.emptyList(),
                Collections.singletonList(
                        new GboardPatchesSettingsContract.Section("Productivity", rows)),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private void showSnippetsDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context context) {
        GboardPatchesSettingsContract.ManagedDialogAction action = onDismiss -> {
            EditText editor = new EditText(context);
            editor.setHint(";mail=you@example.com\n;addr=Your address");
            editor.setText(VixaSmartShortcutsRuntime.readCustomSnippetsRaw(context));
            editor.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            editor.setMinLines(6);
            editor.setMaxLines(12);
            editor.setGravity(Gravity.TOP | Gravity.START);
            int pad = Math.round(context.getResources().getDisplayMetrics().density * 16f);
            LinearLayout wrapper = new LinearLayout(context);
            wrapper.setOrientation(LinearLayout.VERTICAL);
            wrapper.setPadding(pad, pad / 2, pad, 0);
            wrapper.addView(editor, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));

            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle("Custom Snippets")
                    .setMessage("One trigger=expansion per line. Trigger must include ';'.")
                    .setView(wrapper)
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Save", (d, w) -> {
                        String text = editor.getText() == null ? "" : editor.getText().toString();
                        boolean ok = VixaSmartShortcutsRuntime.writeCustomSnippetsRaw(context, text);
                        if (!ok) {
                            Toast.makeText(context, "Failed to save snippets", Toast.LENGTH_SHORT).show();
                        }
                        refreshSafely(host);
                    })
                    .create();
            dialog.setOnDismissListener(ignored -> {
                if (onDismiss != null) {
                    onDismiss.run();
                }
            });
            dialog.show();
            return true;
        };
        try {
            GboardPatchesSettingsContract.showManagedDialog(host, action);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to open Custom Snippets dialog", t);
        }
    }

    private void refreshSafely(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            GboardPatchesSettingsContract.refresh(host);
        } catch (Throwable ignored) {
        }
    }
}
