package dev.jason.gboardpatches.extension.japaneseconversion;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Settings screen of the Japanese conversion features (live conversion, Zenz). */
public final class GboardJapaneseConversionSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;

    public GboardJapaneseConversionSettingsFeature(Context context) {
        entryTitle = GboardSettingsText.get(context, R.string.gboard_patches_japanese_conversion_title);
        entrySummary = GboardSettingsText.get(context, R.string.gboard_patches_japanese_conversion_summary);
        headerBadge = GboardSettingsText.get(context, R.string.gboard_patches_header_badge);
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.TRANSLATE;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_JAPANESE_CONVERSION);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null || host.getContext() == null) {
            return new GboardPatchesSettingsContract.Screen(
                    entryTitle, headerBadge, entryTitle, entrySummary, Collections.emptyList());
        }
        Context context = host.getContext();
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        GboardJapaneseConversionSettings.Values values = GboardJapaneseConversionSettings.read(preferences);
        String resetLabel = GboardSettingsText.get(
                context, R.string.gboard_patches_japanese_conversion_reset);

        List<GboardPatchesSettingsContract.Row> liveRows = Arrays.asList(
                new GboardPatchesSettingsContract.ToggleRow(
                        GboardSettingsText.get(context,
                                R.string.gboard_patches_japanese_conversion_live_title),
                        GboardSettingsText.get(context,
                                R.string.gboard_patches_japanese_conversion_live_summary),
                        true,
                        values.liveConversion,
                        new WriteBoolean(host, GboardJapaneseConversionSettings.LIVE_CONVERSION_ENABLED)),
                new GboardPatchesSettingsContract.SliderRow(
                        GboardSettingsText.get(context,
                                R.string.gboard_patches_japanese_conversion_delay_title),
                        GboardSettingsText.get(context,
                                R.string.gboard_patches_japanese_conversion_delay_summary),
                        GboardJapaneseConversionSettings.MIN_DELAY_MS,
                        GboardJapaneseConversionSettings.MAX_DELAY_MS,
                        GboardJapaneseConversionSettings.DELAY_STEP_MS,
                        values.delayMs,
                        values.liveConversion,
                        new Milliseconds(context),
                        new WriteDelay(context))
                        .setDefaultValue(GboardJapaneseConversionSettings.DEFAULT_DELAY_MS, resetLabel));

        List<GboardPatchesSettingsContract.Row> zenzRows = Collections.singletonList(
                new GboardPatchesSettingsContract.ToggleRow(
                        GboardSettingsText.get(context,
                                R.string.gboard_patches_japanese_conversion_zenz_title),
                        GboardSettingsText.get(context,
                                R.string.gboard_patches_japanese_conversion_zenz_summary),
                        true,
                        values.zenz,
                        new WriteBoolean(host, GboardJapaneseConversionSettings.ZENZ_ENABLED)));

        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                entrySummary,
                Collections.emptyList(),
                Arrays.asList(
                        new GboardPatchesSettingsContract.Section(
                                GboardSettingsText.get(context,
                                        R.string.gboard_patches_japanese_conversion_live_section),
                                liveRows),
                        new GboardPatchesSettingsContract.Section(
                                GboardSettingsText.get(context,
                                        R.string.gboard_patches_japanese_conversion_zenz_section),
                                zenzRows)));
    }

    private static final class WriteBoolean implements GboardPatchesSettingsContract.ToggleAction {
        private final GboardPatchesSettingsContract.FeatureHost host;
        private final String key;

        WriteBoolean(GboardPatchesSettingsContract.FeatureHost host, String key) {
            this.host = host;
            this.key = key;
        }

        @Override
        public void accept(boolean value) {
            SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(host.getContext());
            if (preferences != null) {
                preferences.edit().putBoolean(key, value).apply();
            }
            GboardPatchesSettingsContract.refresh(host);
        }
    }

    private static final class WriteDelay implements GboardPatchesSettingsContract.IntValueConsumer {
        private final Context context;

        WriteDelay(Context context) {
            this.context = context;
        }

        @Override
        public void accept(int value) {
            SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
            if (preferences != null) {
                preferences.edit().putInt(GboardJapaneseConversionSettings.LIVE_CONVERSION_DELAY_MS,
                        GboardJapaneseConversionSettings.clampDelay(value)).apply();
            }
        }
    }

    private static final class Milliseconds implements GboardPatchesSettingsContract.IntValueFormatter {
        private final Context context;

        Milliseconds(Context context) {
            this.context = context;
        }

        @Override
        public String format(int value) {
            return GboardSettingsText.format(context,
                    R.string.gboard_patches_japanese_conversion_delay_value, value);
        }
    }
}
