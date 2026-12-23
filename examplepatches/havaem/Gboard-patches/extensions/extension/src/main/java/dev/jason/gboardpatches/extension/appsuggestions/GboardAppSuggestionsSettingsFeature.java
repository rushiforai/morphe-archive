package dev.jason.gboardpatches.extension.appsuggestions;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** The on/off switch and the apps where suggestions and autocorrect are off. */
public final class GboardAppSuggestionsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context context;

    public GboardAppSuggestionsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override public String getEntryTitle() {
        return text(R.string.gboard_patches_app_suggestions_title);
    }

    @Override public String getEntrySummary() {
        return text(R.string.gboard_patches_app_suggestions_summary);
    }

    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host,
                GboardPatchesFeatureAvailability.FEATURE_APP_SUGGESTIONS);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(host.getContext());
        boolean writable = preferences != null;
        var toggle = new GboardPatchesSettingsContract.ToggleRow(
                getEntryTitle(), "", writable,
                GboardAppSuggestionsRuntime.enabled(preferences),
                value -> {
                    if (!preferences.edit()
                            .putBoolean(GboardAppSuggestionsRuntime.PREF_ENABLED, value)
                            .commit()) {
                        throw new IllegalStateException("Unable to save per-app suggestions");
                    }
                })
                .setMasterToggle(true);
        Map<String, String> chosen = GboardAppSuggestionsRuntime.apps(preferences);
        String title = text(R.string.gboard_patches_app_suggestions_apps_title);
        var apps = new GboardPatchesSettingsContract.ActionRow(title,
                chosen.isEmpty() ? text(R.string.gboard_patches_app_suggestions_apps_off)
                        : String.join(", ", chosen.values()),
                writable, () -> chooseApps(host, preferences, title));
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                getEntrySummary(), List.of(),
                List.of(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_patches_flag_patch_section_feature),
                        List.of(toggle, apps))),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    /** Lists chosen apps first, then apps the keyboard was recently used in. */
    private void chooseApps(GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences preferences, String title) {
        Map<String, String> chosen = GboardAppSuggestionsRuntime.apps(preferences);
        Map<String, String> options = new LinkedHashMap<>(chosen);
        GboardAppSuggestionsRuntime.recentApps(preferences).forEach(options::putIfAbsent);
        if (options.isEmpty()) {
            GboardPatchesSettingsContract.showMessage(host,
                    text(R.string.gboard_patches_app_suggestions_apps_empty));
            return;
        }
        String[] packages = options.keySet().toArray(new String[0]);
        String[] labels = new String[packages.length];
        boolean[] selected = new boolean[packages.length];
        for (int i = 0; i < packages.length; i++) {
            String label = options.get(packages[i]);
            // The package name only helps when two apps share a name.
            labels[i] = Collections.frequency(options.values(), label) > 1
                    ? label + "\n" + packages[i] : label;
            selected[i] = chosen.containsKey(packages[i]);
        }
        GboardPatchesSettingsContract.showMultiChoiceDialog(host, title, labels, packages,
                selected, text(R.string.gboard_patches_app_suggestions_apps_save), values -> {
                    Map<String, String> updated = new LinkedHashMap<>();
                    for (String packageName : values) {
                        String label = options.get(packageName);
                        if (label != null) updated.put(packageName, label);
                    }
                    preferences.edit().putString(GboardAppSuggestionsRuntime.PREF_APPS,
                            GboardManualIncognitoSettings.encodeApps(updated)).commit();
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
