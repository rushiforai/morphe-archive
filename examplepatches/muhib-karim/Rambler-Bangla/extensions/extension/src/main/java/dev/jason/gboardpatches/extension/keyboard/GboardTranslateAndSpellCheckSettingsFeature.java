package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches -> Keyboard Tools: live controls for Unlimited Translate (with automatic chunking)
 * and Android 12+ Inline Spell Checker Chips.
 */
public final class GboardTranslateAndSpellCheckSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardTranslateAndSpellCheckSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_translate_spell_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_translate_spell_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.TRANSLATE;
    }

    @Override
    public String getEntryTone() {
        return "teal";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isUnlimitedTranslateAvailable()
                || GboardRamblerKeyboardPrefs.isSpellCheckerChipsAvailable();
    }

    @Override
    public Boolean isEntryActive(Context context) {
        return context == null
                ? null
                : GboardRamblerKeyboardPrefs.readUnlimitedTranslateEnabled(context)
                        || GboardRamblerKeyboardPrefs.readSpellCheckerChipsEnabled(context);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        String title = text(R.string.gboard_patches_translate_spell_title);
        String summary = text(R.string.gboard_patches_translate_spell_summary);
        String badge = text(R.string.gboard_patches_header_badge);

        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        if (GboardRamblerKeyboardPrefs.isUnlimitedTranslateAvailable()) {
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_unlimited_translate_title),
                    text(R.string.gboard_patches_unlimited_translate_summary),
                    true,
                    GboardRamblerKeyboardPrefs.readUnlimitedTranslateEnabled(ctx),
                    value -> {
                        GboardRamblerKeyboardPrefs.writeUnlimitedTranslateEnabled(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
        }
        if (GboardRamblerKeyboardPrefs.isSpellCheckerChipsAvailable()) {
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_spell_checker_chips_title),
                    text(R.string.gboard_patches_spell_checker_chips_summary),
                    true,
                    GboardRamblerKeyboardPrefs.readSpellCheckerChipsEnabled(ctx),
                    value -> {
                        GboardRamblerKeyboardPrefs.writeSpellCheckerChipsEnabled(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
        }

        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_patches_translate_spell_section),
                        rows)));
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
