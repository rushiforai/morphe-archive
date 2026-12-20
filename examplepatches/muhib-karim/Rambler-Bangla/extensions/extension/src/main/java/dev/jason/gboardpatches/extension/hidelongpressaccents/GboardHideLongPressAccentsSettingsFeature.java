package dev.jason.gboardpatches.extension.hidelongpressaccents;

import android.content.*;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardHideLongPressAccentsSettingsFeature implements Feature {
    private static final String TAG = "GboardPatches"; private static final int PRESET_PREVIEW_MAX_CHARS = 24;
    private final Context context;

    public GboardHideLongPressAccentsSettingsFeature(Context context) { this.context = context; }
    @Override public String getEntryTitle() { return text(R.string.gboard_patches_hide_long_press_accents_title); }
    @Override public String getEntrySummary() { return text(R.string.gboard_patches_hide_long_press_accents_entry_summary); }
    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host, GboardPatchesFeatureAvailability.FEATURE_HIDE_LONG_PRESS_ACCENTS);
    }

    @Override public Screen buildScreen(FeatureHost host) {
        SharedPreferences prefs = null; GboardHideLongPressAccentsSettings.Snapshot snap = GboardHideLongPressAccentsSettings.Snapshot.DISABLED;
        try {
            Context owner = host == null ? null : host.getContext();
            prefs = owner == null ? null : GboardPatchesSettings.preferencesOrNull(owner);
            snap = GboardHideLongPressAccentsSettings.snapshot(prefs);
        } catch (Throwable e) { logWarn("Unable to read Hide Long-Press Accents setting", e); prefs = null; }
        final SharedPreferences target = prefs; final boolean enabled = snap.enabled; final String curKept = snap.keptChars;
        final Set<String> curKeys = GboardHideLongPressAccentsPolicy.parseKeptKeys(curKept);

        Row toggle = new ToggleRow(getEntryTitle(), "", target != null, enabled, v -> {
            if (target == null) return;
            try { target.edit().putBoolean(GboardHideLongPressAccentsSettings.ENABLED, v).commit(); GboardPatchesSettingsContract.refresh(host); }
            catch (Throwable e) { logWarn("Unable to save Hide Long-Press Accents setting", e); }
        }).setMasterToggle(true);
        String keptSummary = curKept.isEmpty() ? text(R.string.gboard_patches_hide_long_press_accents_kept_none)
                : GboardHideLongPressAccentsPolicy.formatKeptCharsForDisplay(curKept);
        Row keptRow = new ActionRow(text(R.string.gboard_patches_hide_long_press_accents_kept_title), keptSummary, target != null && enabled, () -> {
            try { GboardPatchesSettingsContract.showTextInputDialog(host, text(R.string.gboard_patches_hide_long_press_accents_kept_title),
                    "", curKept, raw -> saveKept(target, host, GboardHideLongPressAccentsPolicy.normalizeKeptChars(raw))); }
            catch (Throwable e) { logWarn("Unable to open kept accented letters dialog", e); }
        });
        Row presetsRow = new ActionRow(text(R.string.gboard_patches_hide_long_press_accents_presets_title),
                text(R.string.gboard_patches_hide_long_press_accents_presets_summary), target != null && enabled, () -> {
            try { openPresetsDialog(host, target, curKeys); } catch (Throwable e) { logWarn("Unable to open language presets dialog", e); }
        });
        return new Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                text(R.string.gboard_patches_hide_long_press_accents_summary), Collections.emptyList(),
                Collections.singletonList(new Section(getEntryTitle(), Arrays.asList(toggle, keptRow, presetsRow))));
    }

    private void openPresetsDialog(FeatureHost host, SharedPreferences target, Set<String> curKeys) {
        List<GboardHideLongPressAccentsPolicy.LanguagePreset> presets = GboardHideLongPressAccentsPolicy.LANGUAGE_PRESETS;
        String[] labels = new String[presets.size()], values = new String[presets.size()]; boolean[] selected = new boolean[presets.size()];
        for (int i = 0; i < presets.size(); i++) {
            GboardHideLongPressAccentsPolicy.LanguagePreset p = presets.get(i);
            String fmt = GboardHideLongPressAccentsPolicy.formatKeptCharsForDisplay(p.chars);
            if (fmt.length() > PRESET_PREVIEW_MAX_CHARS) { int cut = fmt.lastIndexOf(' ', PRESET_PREVIEW_MAX_CHARS); fmt = (cut > 0 ? fmt.substring(0, cut) : fmt) + " …"; }
            labels[i] = p.label + "\n" + fmt; values[i] = p.id; selected[i] = GboardHideLongPressAccentsPolicy.isPresetSelected(p, curKeys);
        }
        GboardPatchesSettingsContract.showMultiChoiceDialog(host, text(R.string.gboard_patches_hide_long_press_accents_presets_title),
                labels, values, selected, text(R.string.gboard_patches_hide_long_press_accents_presets_apply),
                chosen -> saveKept(target, host, GboardHideLongPressAccentsPolicy.mergePresetIds(chosen)));
    }

    private static void saveKept(SharedPreferences target, FeatureHost host, String normalized) {
        if (target == null) return;
        try { target.edit().putString(GboardHideLongPressAccentsSettings.KEPT_CHARS, normalized).commit(); GboardPatchesSettingsContract.refresh(host); }
        catch (Throwable e) { logWarn("Unable to save kept accented letters setting", e); }
    }

    private String text(int id) { return GboardSettingsText.get(context, id); }
    private static void logWarn(String msg, Throwable e) { try { Log.w(TAG, msg, e); } catch (Throwable ignored) {} }
}
