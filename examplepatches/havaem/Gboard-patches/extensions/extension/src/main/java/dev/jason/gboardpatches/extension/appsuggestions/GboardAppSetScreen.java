package dev.jason.gboardpatches.extension.appsuggestions;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** A settings page with the on/off switch and the app picker of a {@link GboardAppSet}. */
public final class GboardAppSetScreen {
    private GboardAppSetScreen() { }

    public static GboardPatchesSettingsContract.Screen build(
            GboardPatchesSettingsContract.FeatureHost host, GboardAppSet set, String title,
            String summary, String appsTitle) {
        Context context = host.getContext();
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        boolean writable = preferences != null;
        var toggle = new GboardPatchesSettingsContract.ToggleRow(
                title, "", writable, set.enabled(preferences),
                value -> {
                    if (!preferences.edit().putBoolean(set.enabledKey, value).commit()) {
                        throw new IllegalStateException("Unable to save " + set.enabledKey);
                    }
                })
                .setMasterToggle(true);
        Map<String, String> chosen = set.apps(preferences);
        var apps = new GboardPatchesSettingsContract.ActionRow(appsTitle,
                chosen.isEmpty() ? text(context, R.string.gboard_patches_app_suggestions_apps_off)
                        : String.join(", ", chosen.values()),
                writable, () -> chooseApps(host, preferences, set, appsTitle));
        return new GboardPatchesSettingsContract.Screen(
                title, text(context, R.string.gboard_patches_header_badge), title,
                summary, List.of(),
                List.of(new GboardPatchesSettingsContract.Section(
                        text(context, R.string.gboard_patches_flag_patch_section_feature),
                        List.of(toggle, apps))),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    /** Lists chosen apps first, then apps the keyboard was recently used in. */
    private static void chooseApps(GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences preferences, GboardAppSet set, String title) {
        Context context = host.getContext();
        Map<String, String> chosen = set.apps(preferences);
        Map<String, String> options = new LinkedHashMap<>(chosen);
        GboardAppSuggestionsRuntime.recentApps(preferences).forEach(options::putIfAbsent);
        if (options.isEmpty()) {
            GboardPatchesSettingsContract.showMessage(host,
                    text(context, R.string.gboard_patches_app_suggestions_apps_empty));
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
                selected, text(context, R.string.gboard_patches_app_suggestions_apps_save),
                values -> {
                    Map<String, String> updated = new LinkedHashMap<>();
                    for (String packageName : values) {
                        String label = options.get(packageName);
                        if (label != null) updated.put(packageName, label);
                    }
                    preferences.edit().putString(set.appsKey,
                            GboardManualIncognitoSettings.encodeApps(updated)).commit();
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private static String text(Context context, int id) {
        return GboardSettingsText.get(context, id);
    }
}
