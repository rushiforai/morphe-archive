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
        // Gboard only works with 3 or 5 here, so this is a switch and not a count.
        var toggle = new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_suggestion_slots_five_title),
                text(R.string.gboard_patches_suggestion_slots_count_summary),
                preferences != null,
                GboardSuggestionSlotsRuntime.read(preferences)
                        == GboardSuggestionSlotsRuntime.MAX,
                value -> {
                    if (!preferences.edit()
                            .putInt(GboardSuggestionSlotsRuntime.PREF_COUNT,
                                    value ? GboardSuggestionSlotsRuntime.MAX
                                            : GboardSuggestionSlotsRuntime.STOCK)
                            .commit()) {
                        throw new IllegalStateException("Unable to save suggestion slots");
                    }
                },
                new GboardPatchesSettingsContract.PreviewSpec(
                        text(R.string.gboard_patches_suggestion_slots_five_title), "",
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/suggestionslots/three_words.png", ""),
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/suggestionslots/five_words.png", "")))
                .setMasterToggle(true);
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                getEntrySummary(), List.of(),
                List.of(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_patches_flag_patch_section_feature),
                        List.of(toggle))),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
