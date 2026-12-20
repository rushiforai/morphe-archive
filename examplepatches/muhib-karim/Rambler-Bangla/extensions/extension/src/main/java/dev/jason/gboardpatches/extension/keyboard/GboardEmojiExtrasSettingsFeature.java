package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardEmojiExtrasSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;
    public GboardEmojiExtrasSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_emoji_extras_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_emoji_extras_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.SPARKLE; }
    @Override public String getEntryTone() { return "orange"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable(); }

    @Override
    public Boolean isEntryActive(Context context) {
        return context == null ? null : GboardRamblerKeyboardPrefs.readEmojiKitchenBrowseEnabled(context)
                || GboardRamblerKeyboardPrefs.readFrequentEmojisEnabled(context);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        GboardPatchesSettingsContract.Row browseRow = GboardKeyboardFeatureSupport.toggle(textContext, host,
                R.string.gboard_patches_emoji_kitchen_browse_title, R.string.gboard_patches_emoji_kitchen_browse_summary,
                true, GboardRamblerKeyboardPrefs.readEmojiKitchenBrowseEnabled(ctx),
                v -> GboardRamblerKeyboardPrefs.writeEmojiKitchenBrowseEnabled(ctx, v))
                .setRestartRequired(GboardRamblerKeyboardPrefs.PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED);
        GboardPatchesSettingsContract.Row freqRow = GboardKeyboardFeatureSupport.toggle(textContext, host,
                R.string.gboard_patches_frequent_emojis_title, R.string.gboard_patches_frequent_emojis_summary,
                true, GboardRamblerKeyboardPrefs.readFrequentEmojisEnabled(ctx),
                v -> GboardRamblerKeyboardPrefs.writeFrequentEmojisEnabled(ctx, v));
        return GboardKeyboardFeatureSupport.screen(textContext, R.string.gboard_patches_emoji_extras_title,
                R.string.gboard_patches_emoji_extras_summary, Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_emoji_extras_section),
                        Arrays.asList(browseRow, freqRow))));
    }
}
