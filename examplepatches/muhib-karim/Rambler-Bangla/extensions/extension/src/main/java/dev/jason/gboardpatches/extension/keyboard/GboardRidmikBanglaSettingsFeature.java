package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import java.util.Arrays;
import java.util.Collections;

/** Settings screen for Avro Phonetic and Ridmik-style fixed Bangla layouts (Probhat, Jatiya 2018, Jatiya). */
public final class GboardRidmikBanglaSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private final Context context;

    public GboardRidmikBanglaSettingsFeature(Context context) { this.context = context; }
    private String t(int id) { return GboardSettingsText.get(context, id); }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_ridmik_bangla_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_ridmik_bangla_summary); }
    @Override public boolean isAvailable(Context c) { return GboardRamblerKeyboardPrefs.isRidmikLayoutsAvailable(); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            Context c = host.getContext();
            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(),
                    t(R.string.gboard_patches_header_badge),
                    getEntryTitle(),
                    "",
                    Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                            t(R.string.gboard_patches_ridmik_setup_title),
                            t(R.string.gboard_patches_ridmik_setup_summary),
                            GboardPatchesSettingsContract.StatusTone.INFO)),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section(
                                    t(R.string.gboard_patches_ridmik_setup_section),
                                    Collections.singletonList(new GboardPatchesSettingsContract.ActionRow(
                                            t(R.string.gboard_patches_ridmik_open_languages_title),
                                            t(R.string.gboard_patches_ridmik_open_languages_summary),
                                            true,
                                            () -> openGboardLanguages(c)))),
                            new GboardPatchesSettingsContract.Section(
                                    t(R.string.gboard_patches_ridmik_avro_section),
                                    Arrays.asList(
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_avro_live_preview_title),
                                                    t(R.string.gboard_patches_avro_live_preview_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readAvroLivePreviewEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeAvroLivePreviewEnabled(c, v)),
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_avro_smart_suggestions_title),
                                                    t(R.string.gboard_patches_avro_smart_suggestions_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readAvroSmartSuggestionsEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeAvroSmartSuggestionsEnabled(c, v)),
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_avro_english_chip_title),
                                                    t(R.string.gboard_patches_avro_english_chip_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readAvroEnglishChipEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeAvroEnglishChipEnabled(c, v)),
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_avro_bengali_digits_title),
                                                    t(R.string.gboard_patches_avro_bengali_digits_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readAvroBengaliDigitsEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeAvroBengaliDigitsEnabled(c, v)),
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_avro_auto_dari_title),
                                                    t(R.string.gboard_patches_avro_auto_dari_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readAvroAutoDariEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeAvroAutoDariEnabled(c, v)),
                                            new GboardPatchesSettingsContract.ActionRow(
                                                    t(R.string.gboard_patches_avro_clear_learned_title),
                                                    t(R.string.gboard_patches_avro_clear_learned_summary),
                                                    true,
                                                    () -> GboardRamblerKeyboardPrefs.clearAvroLearnedPicks(c)))),
                            new GboardPatchesSettingsContract.Section(
                                    t(R.string.gboard_patches_ridmik_fixed_section),
                                    Arrays.asList(
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_fixed_auto_vowel_title),
                                                    t(R.string.gboard_patches_fixed_auto_vowel_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readFixedAutoVowelEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeFixedAutoVowelEnabled(c, v)),
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_fixed_old_kar_order_title),
                                                    t(R.string.gboard_patches_fixed_old_kar_order_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readFixedOldKarOrderEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeFixedOldKarOrderEnabled(c, v)),
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_fixed_old_reph_title),
                                                    t(R.string.gboard_patches_fixed_old_reph_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readFixedOldRephEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeFixedOldRephEnabled(c, v)),
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_fixed_auto_chandra_title),
                                                    t(R.string.gboard_patches_fixed_auto_chandra_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readFixedAutoChandraEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeFixedAutoChandraEnabled(c, v)),
                                            new GboardPatchesSettingsContract.ToggleRow(
                                                    t(R.string.gboard_patches_fixed_traditional_kar_title),
                                                    t(R.string.gboard_patches_fixed_traditional_kar_summary),
                                                    true,
                                                    GboardRamblerKeyboardPrefs.readFixedTraditionalKarEnabled(c),
                                                    v -> GboardRamblerKeyboardPrefs.writeFixedTraditionalKarEnabled(c, v))))),
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render Ridmik Bangla layout settings", throwable);
            return buildErrorScreen();
        }
    }

    private static void openGboardLanguages(Context c) {
        if (c == null) return;
        String pkg = c.getPackageName();
        String settingsCls = "com.google.android.apps.inputmethod.latin.preference.SettingsActivity";
        Intent[] candidates = {
            new Intent().setClassName(pkg, settingsCls)
                    .putExtra(":android:show_fragment", "com.google.android.apps.inputmethod.libs.languageselection.preference.LanguageSettingFragment"),
            new Intent().setClassName(pkg, settingsCls),
        };
        for (Intent intent : candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(intent);
                return;
            } catch (Throwable ignored) {}
        }
        try {
            Intent launch = c.getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(launch);
            }
        } catch (Throwable ignored) {}
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(),
                t(R.string.gboard_patches_header_badge),
                getEntryTitle(),
                "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        t(R.string.gboard_patches_flag_patch_error_title),
                        t(R.string.gboard_patches_flag_patch_error_summary),
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }
}
