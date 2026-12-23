package dev.jason.gboardpatches.extension.textexpander;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.GboardExportFileNames;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardTextExpanderSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardTextExpander";
    private final Context context;

    public GboardTextExpanderSettingsFeature(Context context) {
        this.context = context;
    }

    @Override public String getEntryTitle() {
        return text(R.string.gboard_patches_text_expander_title);
    }

    @Override public String getEntrySummary() {
        return text(R.string.gboard_patches_text_expander_entry_summary);
    }

    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host,
                GboardPatchesFeatureAvailability.FEATURE_TEXT_EXPANDER);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            return buildSettingsScreen(host);
        } catch (Throwable failure) {
            try {
                Log.w(TAG, "Failed to render text expander settings", failure);
            } catch (Throwable ignored) {
                // The warning screen below is still returned.
            }
            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                    text(R.string.gboard_patches_text_expander_summary),
                    List.of(new GboardPatchesSettingsContract.StatusBlock(
                            text(R.string.gboard_patches_flag_patch_error_title),
                            text(R.string.gboard_patches_flag_patch_error_summary),
                            GboardPatchesSettingsContract.StatusTone.WARNING)), List.of());
        }
    }

    private GboardPatchesSettingsContract.Screen buildSettingsScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(host.getContext());
        boolean writable = preferences != null;
        var toggle = new GboardPatchesSettingsContract.ToggleRow(
                getEntryTitle(), "", writable,
                GboardTextExpanderSettings.enabled(preferences),
                value -> {
                    if (!preferences.edit().putBoolean(GboardTextExpanderSettings.ENABLED, value)
                            .commit()) {
                        throw new IllegalStateException("Unable to save text expander");
                    }
                },
                new GboardPatchesSettingsContract.PreviewSpec(
                        getEntryTitle(), "",
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/textexpander/shortcut_typed.png", ""),
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/textexpander/shortcut_expanded.png", "")))
                .setMasterToggle(true);
        var suggestions = new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_text_expander_suggestions_title),
                text(R.string.gboard_patches_text_expander_suggestions_summary), writable,
                GboardTextExpanderSettings.suggestions(preferences),
                value -> {
                    if (!preferences.edit()
                            .putBoolean(GboardTextExpanderSettings.SUGGESTIONS, value).commit()) {
                        throw new IllegalStateException("Unable to save text expander");
                    }
                },
                new GboardPatchesSettingsContract.PreviewSpec(
                        text(R.string.gboard_patches_text_expander_suggestions_title), "",
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/textexpander/shortcut_typed.png", "")));
        var personalDictionary = new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_text_expander_personal_dictionary_title),
                text(R.string.gboard_patches_text_expander_personal_dictionary_summary), writable,
                GboardTextExpanderSettings.personalDictionary(preferences),
                value -> {
                    if (!preferences.edit()
                            .putBoolean(GboardTextExpanderSettings.PERSONAL_DICTIONARY, value)
                            .commit()) {
                        throw new IllegalStateException("Unable to save text expander");
                    }
                });
        var stripAccents = new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_text_expander_strip_accents_title),
                text(R.string.gboard_patches_text_expander_strip_accents_summary), writable,
                GboardTextExpanderSettings.stripAccents(preferences),
                value -> {
                    if (!preferences.edit()
                            .putBoolean(GboardTextExpanderSettings.STRIP_ACCENTS, value)
                            .commit()) {
                        throw new IllegalStateException("Unable to save text expander");
                    }
                },
                new GboardPatchesSettingsContract.PreviewSpec(
                        text(R.string.gboard_patches_text_expander_strip_accents_title), "",
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/textexpander/remove_accents.png", "")));
        var wrapSelection = new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_text_expander_wrap_selection_title),
                text(R.string.gboard_patches_text_expander_wrap_selection_summary), writable,
                GboardTextExpanderSettings.wrapSelection(preferences),
                value -> {
                    if (!preferences.edit()
                            .putBoolean(GboardTextExpanderSettings.WRAP_SELECTION, value)
                            .commit()) {
                        throw new IllegalStateException("Unable to save text expander");
                    }
                },
                new GboardPatchesSettingsContract.PreviewSpec(
                        text(R.string.gboard_patches_text_expander_wrap_selection_title), "",
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/textexpander/wrap_selection.png", "")));

        Map<String, String> shortcuts = GboardTextExpanderSettings.shortcuts(preferences);
        Map<String, String> appLabels = GboardTextExpanderSettings.recentApps(preferences);
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
        for (Map.Entry<String, String> entry : shortcuts.entrySet()) {
            String key = entry.getKey();
            String summary = preview(entry.getValue());
            if (!GboardTextExpander.apps(key).isEmpty()) {
                summary = GboardTextExpanderEditDialog.appsLabel(context,
                        GboardTextExpander.apps(key), appLabels) + "\n" + summary;
            }
            rows.add(new GboardPatchesSettingsContract.ActionRow(GboardTextExpander.name(key),
                    summary, writable,
                    () -> GboardTextExpanderEditDialog.show(host, shortcuts, appLabels, key,
                            updated -> save(host, preferences, updated))));
        }
        if (shortcuts.isEmpty()) {
            rows.add(new GboardPatchesSettingsContract.InfoRow(
                    text(R.string.gboard_patches_text_expander_empty), "", true));
        }
        List<GboardPatchesSettingsContract.Row> fileRows = new ArrayList<>();
        if (!shortcuts.isEmpty()) {
            fileRows.add(new GboardPatchesSettingsContract.ActionRow(
                    text(R.string.gboard_patches_text_expander_export),
                    text(R.string.gboard_patches_text_expander_export_summary), writable,
                    () -> exportShortcuts(host, preferences)));
        }
        fileRows.add(new GboardPatchesSettingsContract.ActionRow(
                text(R.string.gboard_patches_text_expander_import),
                text(R.string.gboard_patches_text_expander_import_summary), writable,
                () -> importShortcuts(host, preferences)));

        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                text(R.string.gboard_patches_text_expander_summary), List.of(),
                List.of(new GboardPatchesSettingsContract.Section(
                                text(R.string.gboard_patches_flag_patch_section_feature),
                                List.of(toggle, suggestions, personalDictionary)),
                        new GboardPatchesSettingsContract.Section(
                                text(R.string.gboard_patches_text_expander_section_shortcuts),
                                rows),
                        new GboardPatchesSettingsContract.Section(
                                text(R.string.gboard_patches_text_expander_section_selection),
                                List.of(stripAccents, wrapSelection)),
                        new GboardPatchesSettingsContract.Section(
                                text(R.string.gboard_patches_text_expander_section_file),
                                fileRows)),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT,
                new GboardPatchesSettingsContract.CommandRow(
                        text(R.string.gboard_patches_text_expander_add), "", writable,
                        () -> GboardTextExpanderEditDialog.show(host, shortcuts, appLabels, null,
                                updated -> save(host, preferences, updated))));
    }

    /** The file uses the stored format: one shortcut per line, a tab, then its text. */
    private void exportShortcuts(GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences preferences) {
        Map<String, String> shortcuts = GboardTextExpanderSettings.shortcuts(preferences);
        GboardPatchesSettingsContract.createTextDocument(host,
                GboardExportFileNames.timestamped("text-expander-shortcuts.txt"), "text/plain",
                GboardTextExpander.encode(shortcuts),
                () -> GboardPatchesSettingsContract.showMessage(host,
                        text(R.string.gboard_patches_text_expander_exported)));
    }

    /** Imported shortcuts are added; one with the same name replaces the existing one. */
    private void importShortcuts(GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences preferences) {
        GboardPatchesSettingsContract.openTextDocument(host, new String[] {"text/plain"},
                content -> {
                    Map<String, String> imported = GboardTextExpander.decode(content);
                    if (imported.isEmpty()) {
                        GboardPatchesSettingsContract.showMessage(host,
                                text(R.string.gboard_patches_text_expander_import_empty));
                        return;
                    }
                    Map<String, String> merged =
                            new LinkedHashMap<>(GboardTextExpanderSettings.shortcuts(preferences));
                    merged.putAll(imported);
                    if (!save(host, preferences, merged)) return;
                    GboardPatchesSettingsContract.showMessage(host, String.format(
                            java.util.Locale.ROOT,
                            text(R.string.gboard_patches_text_expander_imported),
                            imported.size()));
                });
    }

    @SuppressLint("ApplySharedPref")
    private boolean save(GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences preferences, Map<String, String> shortcuts) {
        boolean saved = GboardTextExpanderSettings.writeShortcuts(preferences, shortcuts);
        if (!saved) {
            GboardPatchesSettingsContract.showMessage(host,
                    text(R.string.gboard_patches_text_expander_save_failed));
        }
        GboardPatchesSettingsContract.refresh(host);
        return saved;
    }

    private static String preview(String expansion) {
        String line = expansion.replace('\n', ' ');
        return line.length() > 80 ? line.substring(0, 80) + "…" : line;
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
