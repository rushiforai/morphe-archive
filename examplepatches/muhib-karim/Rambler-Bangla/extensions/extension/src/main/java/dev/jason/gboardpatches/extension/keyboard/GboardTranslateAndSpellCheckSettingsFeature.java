package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardTranslateAndSpellCheckSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;
    public GboardTranslateAndSpellCheckSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_translate_spell_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_translate_spell_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.TRANSLATE; }
    @Override public String getEntryTone() { return "teal"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isUnlimitedTranslateAvailable()
                || GboardRamblerKeyboardPrefs.isSpellCheckerChipsAvailable();
    }

    @Override
    public Boolean isEntryActive(Context context) {
        return context == null ? null : GboardRamblerKeyboardPrefs.readUnlimitedTranslateEnabled(context)
                || GboardRamblerKeyboardPrefs.readSpellCheckerChipsEnabled(context);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<GboardPatchesSettingsContract.Row>();
        if (GboardRamblerKeyboardPrefs.isUnlimitedTranslateAvailable()) {
            rows.add(GboardKeyboardFeatureSupport.toggle(textContext, host,
                    R.string.gboard_patches_unlimited_translate_title,
                    R.string.gboard_patches_unlimited_translate_summary,
                    true, GboardRamblerKeyboardPrefs.readUnlimitedTranslateEnabled(ctx),
                    v -> GboardRamblerKeyboardPrefs.writeUnlimitedTranslateEnabled(ctx, v)));
        }
        if (GboardRamblerKeyboardPrefs.isSpellCheckerChipsAvailable()) {
            rows.add(GboardKeyboardFeatureSupport.toggle(textContext, host,
                    R.string.gboard_patches_spell_checker_chips_title,
                    R.string.gboard_patches_spell_checker_chips_summary,
                    true, GboardRamblerKeyboardPrefs.readSpellCheckerChipsEnabled(ctx),
                    v -> GboardRamblerKeyboardPrefs.writeSpellCheckerChipsEnabled(ctx, v)));
        }
        return GboardKeyboardFeatureSupport.screen(textContext, R.string.gboard_patches_translate_spell_title,
                R.string.gboard_patches_translate_spell_summary, Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_translate_spell_section), rows)));
    }
}
