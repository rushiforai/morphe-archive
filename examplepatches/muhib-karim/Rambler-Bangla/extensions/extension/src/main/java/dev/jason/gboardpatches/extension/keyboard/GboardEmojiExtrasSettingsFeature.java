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
 * Patches -> Keyboard -> Appearance & Theme: Emoji Kitchen Browse & Frequent Emojis Restored.
 */
public final class GboardEmojiExtrasSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardEmojiExtrasSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_emoji_extras_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_emoji_extras_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.SPARKLE;
    }

    @Override
    public String getEntryTone() {
        return "orange";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable();
    }

    @Override
    public Boolean isEntryActive(Context context) {
        return context == null
                ? null
                : GboardRamblerKeyboardPrefs.readEmojiKitchenBrowseEnabled(context)
                        || GboardRamblerKeyboardPrefs.readFrequentEmojisEnabled(context);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        String title = text(R.string.gboard_patches_emoji_extras_title);
        String summary = text(R.string.gboard_patches_emoji_extras_summary);
        String badge = text(R.string.gboard_patches_header_badge);

        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_emoji_kitchen_browse_title),
                text(R.string.gboard_patches_emoji_kitchen_browse_summary),
                true,
                GboardRamblerKeyboardPrefs.readEmojiKitchenBrowseEnabled(ctx),
                value -> {
                    GboardRamblerKeyboardPrefs.writeEmojiKitchenBrowseEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }).setRestartRequired(GboardRamblerKeyboardPrefs.PREF_KEY_EMOJI_KITCHEN_BROWSE_ENABLED));
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_frequent_emojis_title),
                text(R.string.gboard_patches_frequent_emojis_summary),
                true,
                GboardRamblerKeyboardPrefs.readFrequentEmojisEnabled(ctx),
                value -> {
                    GboardRamblerKeyboardPrefs.writeFrequentEmojisEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));

        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_patches_emoji_extras_section),
                        rows)));
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
