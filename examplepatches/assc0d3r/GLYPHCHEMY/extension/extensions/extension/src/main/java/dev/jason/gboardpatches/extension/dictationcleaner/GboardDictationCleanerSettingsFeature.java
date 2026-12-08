package dev.jason.gboardpatches.extension.dictationcleaner;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Keyboard: Dictation filler cleaner.
 *
 * <p>Off by default. The toggle and the extra filler list are read by the recognizer callback at
 * dictation time; nothing changes until the user opts in.</p>
 */
public final class GboardDictationCleanerSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardDictationCleanerSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_dictation_cleaner_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_dictation_cleaner_entry_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.NONE;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_DICTATION_CLEANER);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context context = host == null ? textContext : host.getContext();
            if (context == null) {
                return unavailableScreen();
            }
            boolean enabled = GboardDictationCleanerSettings.isEnabled(context);
            String custom = GboardDictationCleanerSettings.readCustomFillers(context);
            String title = text(R.string.gboard_patches_dictation_cleaner_title);

            List<GboardPatchesSettingsContract.Row> featureRows = new ArrayList<>();
            featureRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_dictation_cleaner_enabled_title),
                    text(R.string.gboard_patches_dictation_cleaner_enabled_summary),
                    true, enabled,
                    value -> {
                        GboardDictationCleanerSettings.writeEnabled(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }).setMasterToggle(true));
            String customSummary = custom.trim().isEmpty()
                    ? text(R.string.gboard_patches_dictation_cleaner_custom_none)
                    : custom.trim();
            featureRows.add(new GboardPatchesSettingsContract.CommandRow(
                    text(R.string.gboard_patches_dictation_cleaner_custom_title),
                    customSummary,
                    true,
                    () -> GboardPatchesSettingsContract.showTextInputDialog(
                            host,
                            text(R.string.gboard_patches_dictation_cleaner_custom_dialog_title),
                            text(R.string.gboard_patches_dictation_cleaner_custom_hint),
                            custom,
                            value -> {
                                GboardDictationCleanerSettings.writeCustomFillers(context, value);
                                GboardPatchesSettingsContract.refresh(host);
                            })));
            featureRows.add(new GboardPatchesSettingsContract.InfoRow(
                    text(R.string.gboard_patches_dictation_cleaner_info_title),
                    text(R.string.gboard_patches_dictation_cleaner_info_summary),
                    true));

            return new GboardPatchesSettingsContract.Screen(
                    title,
                    text(R.string.gboard_patches_header_badge),
                    title,
                    text(R.string.gboard_patches_dictation_cleaner_summary),
                    Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                            enabled
                                    ? text(R.string.gboard_patches_dictation_cleaner_status_on)
                                    : text(R.string.gboard_patches_dictation_cleaner_status_off),
                            text(R.string.gboard_patches_dictation_cleaner_status_summary),
                            enabled
                                    ? GboardPatchesSettingsContract.StatusTone.NEUTRAL
                                    : GboardPatchesSettingsContract.StatusTone.INFO)),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section(
                            text(R.string.gboard_patches_dictation_cleaner_section_feature),
                            featureRows)),
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable unavailable) {
            try {
                Log.w("GboardPatches", "Failed to render dictation cleaner settings", unavailable);
            } catch (Throwable ignored) {
                // The unavailable screen remains the fallback.
            }
            return unavailableScreen();
        }
    }

    private GboardPatchesSettingsContract.Screen unavailableScreen() {
        return new GboardPatchesSettingsContract.Screen(
                text(R.string.gboard_patches_dictation_cleaner_title),
                text(R.string.gboard_patches_header_badge),
                text(R.string.gboard_patches_dictation_cleaner_title),
                text(R.string.gboard_patches_dictation_cleaner_summary),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_dictation_cleaner_error_title),
                        text(R.string.gboard_patches_dictation_cleaner_error_summary),
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
