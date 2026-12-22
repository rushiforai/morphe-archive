package dev.jason.gboardpatches.extension.suggestionslots;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** How many words the suggestion strip above the keys shows: Gboard's 3, or 5. */
public final class GboardSuggestionSlotsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context context;

    public GboardSuggestionSlotsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override public String getEntryTitle() {
        return text(R.string.gboard_patches_suggestion_slots_title);
    }

    @Override public String getEntrySummary() {
        return text(R.string.gboard_patches_suggestion_slots_summary);
    }

    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host,
                GboardPatchesFeatureAvailability.FEATURE_SUGGESTION_SLOTS);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(host.getContext());
        var count = new GboardPatchesSettingsContract.SliderRow(
                text(R.string.gboard_patches_suggestion_slots_count_title),
                text(R.string.gboard_patches_suggestion_slots_count_summary),
                GboardSuggestionSlotsRuntime.STOCK, GboardSuggestionSlotsRuntime.MAX, 2,
                GboardSuggestionSlotsRuntime.read(preferences), preferences != null,
                String::valueOf,
                value -> {
                    if (!preferences.edit()
                            .putInt(GboardSuggestionSlotsRuntime.PREF_COUNT, value).commit()) {
                        throw new IllegalStateException("Unable to save suggestion slots");
                    }
                })
                .setDefaultValue(GboardSuggestionSlotsRuntime.DEFAULT,
                        text(R.string.gboard_patches_suggestion_slots_reset));
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                getEntrySummary(), List.of(),
                List.of(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_patches_flag_patch_section_feature),
                        List.of(count))),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
