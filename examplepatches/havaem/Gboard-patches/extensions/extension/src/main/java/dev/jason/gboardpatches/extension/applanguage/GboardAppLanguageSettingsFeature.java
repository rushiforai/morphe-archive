package dev.jason.gboardpatches.extension.applanguage;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** The on/off switch and the remembered apps, each of which can be forgotten. */
public final class GboardAppLanguageSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context context;

    public GboardAppLanguageSettingsFeature(Context context) {
        this.context = context;
    }

    @Override public String getEntryTitle() {
        return text(R.string.gboard_patches_app_language_title);
    }

    @Override public String getEntrySummary() {
        return text(R.string.gboard_patches_app_language_summary);
    }

    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host,
                GboardPatchesFeatureAvailability.FEATURE_APP_LANGUAGE);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(host.getContext());
        boolean writable = preferences != null;
        var toggle = new GboardPatchesSettingsContract.ToggleRow(
                getEntryTitle(), "", writable,
                GboardAppLanguageSettings.enabled(preferences),
                value -> {
                    if (!preferences.edit().putBoolean(GboardAppLanguageSettings.ENABLED, value)
                            .commit()) {
                        throw new IllegalStateException("Unable to save per-app language");
                    }
                })
                .setMasterToggle(true);

        Map<String, GboardAppLanguageSettings.Entry> apps =
                GboardAppLanguageSettings.apps(preferences);
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
        for (Map.Entry<String, GboardAppLanguageSettings.Entry> app : apps.entrySet()) {
            rows.add(new GboardPatchesSettingsContract.ActionRow(app.getValue().appLabel,
                    String.format(text(R.string.gboard_patches_app_language_row),
                            app.getValue().languageLabel),
                    writable, () -> {
                        Map<String, GboardAppLanguageSettings.Entry> updated =
                                new LinkedHashMap<>(apps);
                        updated.remove(app.getKey());
                        save(host, preferences, updated);
                    }));
        }
        rows.add(new GboardPatchesSettingsContract.DangerRow(
                text(R.string.gboard_patches_app_language_forget_all),
                apps.isEmpty() ? text(R.string.gboard_patches_app_language_empty) : "",
                writable && !apps.isEmpty(),
                () -> save(host, preferences, new LinkedHashMap<>()),
                text(R.string.gboard_patches_app_language_forget_all),
                text(R.string.gboard_patches_app_language_forget_all_confirm)));

        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                getEntrySummary(), List.of(),
                List.of(new GboardPatchesSettingsContract.Section(
                                text(R.string.gboard_patches_flag_patch_section_feature),
                                List.of(toggle)),
                        new GboardPatchesSettingsContract.Section(
                                text(R.string.gboard_patches_app_language_section_apps), rows)),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private void save(GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences preferences, Map<String, GboardAppLanguageSettings.Entry> apps) {
        GboardAppLanguageSettings.writeApps(preferences, apps);
        GboardPatchesSettingsContract.refresh(host);
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
