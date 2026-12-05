package dev.jason.gboardpatches.extension.vietnamesetone;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Chooses where Vietnamese tone marks go in oa, oe and uy: as typed, old or new style. */
public final class GboardVietnameseToneSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String[] VALUES = {GboardVietnameseToneStyle.OFF,
            GboardVietnameseToneStyle.OLD, GboardVietnameseToneStyle.NEW};
    private final Context context;

    public GboardVietnameseToneSettingsFeature(Context context) {
        this.context = context;
    }

    @Override public String getEntryTitle() {
        return text(R.string.gboard_patches_vietnamese_tone_title);
    }

    @Override public String getEntrySummary() {
        return text(R.string.gboard_patches_vietnamese_tone_summary);
    }

    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host,
                GboardPatchesFeatureAvailability.FEATURE_VIETNAMESE_TONE_STYLE);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(host.getContext());
        String current = GboardVietnameseToneRuntime.read(preferences);
        String[] labels = {text(R.string.gboard_patches_vietnamese_tone_off),
                text(R.string.gboard_patches_vietnamese_tone_old),
                text(R.string.gboard_patches_vietnamese_tone_new)};
        String label = labels[java.util.Arrays.asList(VALUES).indexOf(current)];
        GboardPatchesSettingsContract.SelectorRow selector =
                new GboardPatchesSettingsContract.SelectorRow(
                        text(R.string.gboard_patches_vietnamese_tone_style_title),
                        text(R.string.gboard_patches_vietnamese_tone_style_summary), label,
                        preferences != null,
                        () -> GboardPatchesSettingsContract.showChoiceDialog(host,
                                text(R.string.gboard_patches_vietnamese_tone_style_title),
                                labels, VALUES, current, null, null, value -> {
                                    preferences.edit().putString(
                                            GboardVietnameseToneRuntime.PREF_STYLE, value)
                                            .commit();
                                    GboardPatchesSettingsContract.refresh(host);
                                }));
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                getEntrySummary(), List.of(),
                List.of(new GboardPatchesSettingsContract.Section(null, List.of(selector))),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
