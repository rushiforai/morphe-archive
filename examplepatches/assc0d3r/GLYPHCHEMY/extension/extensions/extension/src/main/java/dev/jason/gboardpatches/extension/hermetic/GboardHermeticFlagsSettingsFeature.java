package dev.jason.gboardpatches.extension.hermetic;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Settings UI for FlagManager (V5) HERMETRIC_OVERRIDE ports (18.8.3+).
 */
public final class GboardHermeticFlagsSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String PREFS_NAME = "gboard_patches_hermetic_flags";
    private static final String KEY_PREFIX = "hermetic_";

    private final Context context;

    public GboardHermeticFlagsSettingsFeature(Context context) {
        this.context = context != null ? context.getApplicationContext() : null;
    }

    @Override
    public String getEntryTitle() {
        return GboardSettingsText.get(context, R.string.gboard_patches_hermetic_flags_title);
    }

    @Override
    public String getEntrySummary() {
        return GboardSettingsText.get(context, R.string.gboard_patches_hermetic_flags_summary);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        SharedPreferences prefs = prefs(context);

        List<GboardPatchesSettingsContract.Row> voice = new ArrayList<GboardPatchesSettingsContract.Row>();
        voice.add(toggle(prefs, "seamless_voice_typing", "Seamless voice typing", "Enable direct-to-dictation access point/global behavior."));
        voice.add(toggle(prefs, "rambler_correction_list", "Rambler correction list & import/export", "Enable Rambler voice correction list and import/export settings flags."));
        voice.add(toggle(prefs, "hide_rambler_promos", "Hide Rambler promos", "Disable Rambler promo banner/survey/tooltips."));
        voice.add(toggle(prefs, "calm_rambler_animations", "Calm Rambler animations", "Disable Rambler motion dots/gradient/teleport animations."));
        voice.add(toggle(prefs, "voice_auto_punctuation", "Voice auto punctuation", "Enable S3 auto punctuation."));
        voice.add(toggle(prefs, "voice_end_beep", "Voice end beep", "Play beep at recognition end."));
        voice.add(toggle(prefs, "voice_toolbar_enter_key", "Voice toolbar Enter key", "Keep action/enter key on voice toolbar."));
        voice.add(toggle(prefs, "no_rambler_voice_clips", "No Rambler voice clips (privacy)", "Disable Rambler training cache audio/logging."));

        List<GboardPatchesSettingsContract.Row> layout = new ArrayList<GboardPatchesSettingsContract.Row>();
        layout.add(slider(prefs, "portrait_keyboard_height", "Portrait keyboard height", "Portrait/foldable portrait height ratio (%).", 50, 150, 5, 110, "%d%%"));
        layout.add(slider(prefs, "landscape_keyboard_height", "Landscape keyboard height", "Landscape/foldable landscape height ratio (%).", 50, 150, 5, 85, "%d%%"));
        layout.add(slider(prefs, "landscape_keyboard_width", "Landscape keyboard side padding", "More dp = narrower landscape keyboard (per-side padding).", 0, 400, 10, 160, "%d dp"));
        layout.add(slider(prefs, "split_keyboard_width", "Split keyboard width", "Split input area width (dp).", 400, 1000, 10, 600, "%d dp"));
        layout.add(toggle(prefs, "split_gap_trackpad", "Split gap trackpad", "Enable free cursor in split keyboard gap."));

        List<GboardPatchesSettingsContract.Row> typing = new ArrayList<GboardPatchesSettingsContract.Row>();
        typing.add(toggle(prefs, "hold_for_numbers_option", "Hold for numbers option", "Enable secondary digits/long-press-for-symbols preference flag."));
        typing.add(toggle(prefs, "keep_manual_capitals", "Keep manual capitals", "Protect manual capitalization from autocorrect."));
        typing.add(toggle(prefs, "pk_auto_cap", "Physical keyboard auto-capitalization", "Enable auto-capitalization for physical keyboards."));
        typing.add(toggle(prefs, "no_emoji_kitchen_suggestions", "No Emoji Kitchen suggestions", "Disable Emoji Kitchen mix suggestions in expression moment."));

        List<GboardPatchesSettingsContract.Row> appearance = new ArrayList<GboardPatchesSettingsContract.Row>();
        appearance.add(toggle(prefs, "rounded_keyboard_corners", "Rounded keyboard corners", "Enable top rounded keyboard flags."));
        appearance.add(slider(prefs, "rounded_keyboard_corners", "Rounded keyboard radius", "Top rounded keyboard radius (dp).", 4, 40, 2, 20, "%d dp"));
        appearance.add(toggle(prefs, "plain_text_paste_chip", "Paste as plain text chip", "Enable plain-text chip for quick paste."));
        appearance.add(toggle(prefs, "hide_tips_and_promos", "Hide tips and promos", "Suppress layout/handwriting/language/tooltip promo flags."));

        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<GboardPatchesSettingsContract.Section>();
        sections.add(new GboardPatchesSettingsContract.Section("Voice & Rambler", voice));
        sections.add(new GboardPatchesSettingsContract.Section("Layout & sizing", layout));
        sections.add(new GboardPatchesSettingsContract.Section("Typing", typing));
        sections.add(new GboardPatchesSettingsContract.Section("Appearance / Clipboard / Misc", appearance));

        GboardPatchesSettingsContract.StatusBlock status = new GboardPatchesSettingsContract.StatusBlock(
                "Restart required",
                "These overrides are applied when Gboard creates FlagManager flags. Restart Gboard after changes.",
                GboardPatchesSettingsContract.StatusTone.INFO);

        String title = GboardSettingsText.get(context, R.string.gboard_patches_hermetic_flags_title);
        String summary = GboardSettingsText.get(context, R.string.gboard_patches_hermetic_flags_summary);
        return new GboardPatchesSettingsContract.Screen(
                title,
                "",
                title,
                summary,
                Collections.singletonList(status),
                sections);
    }

    private static SharedPreferences prefs(Context context) {
        Context base = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        SharedPreferences prefs = GboardPatchesSettings.openPreferences(base, PREFS_NAME);
        if (prefs != null) return prefs;
        Context dp = base.isDeviceProtectedStorage() ? base : base.createDeviceProtectedStorageContext();
        return dp.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String enabledKey(String featureKey) {
        return KEY_PREFIX + featureKey + "_enabled";
    }

    private static String valueKey(String featureKey) {
        return KEY_PREFIX + featureKey + "_value";
    }

    private static GboardPatchesSettingsContract.ToggleRow toggle(SharedPreferences prefs,
            String featureKey, String title, String summary) {
        boolean checked = prefs.getBoolean(enabledKey(featureKey), false);
        return new GboardPatchesSettingsContract.ToggleRow(title, summary, true, checked, value -> {
            prefs.edit().putBoolean(enabledKey(featureKey), value).apply();
        });
    }

    private static GboardPatchesSettingsContract.SliderRow slider(SharedPreferences prefs,
            String featureKey, String title, String summary, int min, int max, int step,
            int defaultValue, final String format) {
        int current = prefs.getInt(valueKey(featureKey), defaultValue);
        return new GboardPatchesSettingsContract.SliderRow(
                title,
                summary,
                min,
                max,
                step,
                current,
                true,
                value -> String.format(java.util.Locale.US, format, Integer.valueOf(value)),
                value -> prefs.edit().putInt(valueKey(featureKey), value).apply());
    }
}
