package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardAtMentionSettingsFeature implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_PERSONALIZED_STRIP = "personalized_strip";
    private final Context textContext;
    public GboardAtMentionSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_at_mention_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_at_mention_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.AT_SIGN; }
    @Override public String getEntryTone() { return "teal"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }
    @Override public boolean showRootEntryToggle() { return true; }
    @Override public boolean isAvailable(Context c) { return GboardRamblerKeyboardPrefs.isAtMentionFeatureAvailable(); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        boolean en = GboardRamblerKeyboardPrefs.readAtMentionsEnabled(ctx);
        int cnt = GboardRamblerKeyboardPrefs.readAtMentionCount(ctx); String prev = GboardRamblerKeyboardPrefs.readAtMentionPreview(ctx, 6);
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>(Arrays.asList(
                GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_at_mention_enabled_title, R.string.gboard_patches_at_mention_enabled_summary, true, en, v -> GboardRamblerKeyboardPrefs.writeAtMentionsEnabled(ctx, v)).setMasterToggle(true),
                GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_at_mention_hashtags_title, R.string.gboard_patches_at_mention_hashtags_summary, en, GboardRamblerKeyboardPrefs.readHashtagsEnabled(ctx), v -> GboardRamblerKeyboardPrefs.writeHashtagsEnabled(ctx, v)),
                GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_at_mention_macros_title, R.string.gboard_patches_at_mention_macros_summary, en, GboardRamblerKeyboardPrefs.readStripMacrosEnabled(ctx), v -> GboardRamblerKeyboardPrefs.writeStripMacrosEnabled(ctx, v)),
                new GboardPatchesSettingsContract.CommandRow(t(R.string.gboard_patches_at_mention_manage_title), t(R.string.gboard_patches_at_mention_manage_summary), true, () -> {
                    if (!GboardRamblerKeyboardPrefs.openRamblerSection(ctx, SECTION_PERSONALIZED_STRIP, true)) GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_rambler_hub_unavailable_toast));
                }),
                new GboardPatchesSettingsContract.CommandRow(t(R.string.gboard_patches_at_mention_add_title), t(R.string.gboard_patches_at_mention_add_summary), true,
                        () -> GboardPatchesSettingsContract.showTextInputDialog(host, t(R.string.gboard_patches_at_mention_add_dialog_title), t(R.string.gboard_patches_at_mention_add_dialog_hint), "", raw -> {
                            int added = GboardRamblerKeyboardPrefs.addAtMentionTokens(ctx, raw);
                            GboardPatchesSettingsContract.showMessage(host, added > 0 ? GboardSettingsText.format(textContext, R.string.gboard_patches_at_mention_added_toast, added) : t(R.string.gboard_patches_at_mention_add_invalid_toast));
                            GboardPatchesSettingsContract.refresh(host);
                        })),
                new GboardPatchesSettingsContract.DangerRow(t(R.string.gboard_patches_at_mention_learned_title),
                        cnt == 0 ? t(R.string.gboard_patches_at_mention_learned_empty) : GboardSettingsText.format(textContext, R.string.gboard_patches_at_mention_learned_preview, cnt, prev),
                        cnt > 0, () -> { GboardRamblerKeyboardPrefs.clearAtMentions(ctx); GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_at_mention_cleared_toast)); GboardPatchesSettingsContract.refresh(host); },
                        t(R.string.gboard_patches_at_mention_clear_confirm_title), t(R.string.gboard_patches_at_mention_clear_confirm_message))));
        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
        sections.add(new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_at_mention_section), rows));
        if (GboardRamblerKeyboardPrefs.isHiddenFlagsAvailable()) sections.add(new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_at_mention_email_section),
                Collections.singletonList(GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_native_email_completion_title, R.string.gboard_patches_native_email_completion_summary,
                        true, GboardRamblerKeyboardPrefs.readHiddenFlagOverride(ctx, GboardRamblerKeyboardPrefs.FLAG_NATIVE_EMAIL_COMPLETION, false),
                        v -> GboardRamblerKeyboardPrefs.writeHiddenFlagOverride(ctx, GboardRamblerKeyboardPrefs.FLAG_NATIVE_EMAIL_COMPLETION, v)))));
        return GboardKeyboardFeatureSupport.screen(textContext, R.string.gboard_patches_at_mention_title, R.string.gboard_patches_at_mention_summary, Collections.emptyList(), sections);
    }

    private String t(int id) { return GboardKeyboardFeatureSupport.t(textContext, id); }
}
