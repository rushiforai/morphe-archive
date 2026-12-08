package dev.jason.gboardpatches.extension.learnwords;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.template.extension.learnwords.LearnedWordsBackupActivity;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Keyboard: Learned words.
 *
 * <p>The screen itself is the activity that exports and imports the learned-word store; this only
 * gives it a home in the patch settings. It stays hidden unless the Learn typed words patch added
 * its manifest marker, so other installs cannot open a screen that has no store behind it.</p>
 */
public final class GboardLearnedWordsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardLearnedWordsSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_learned_words_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_learned_words_entry_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.BACKUP;
    }

    @Override
    public String getEntryTone() {
        return "slate";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_LEARNED_WORDS_BACKUP);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context hostContext = host == null ? null : host.getContext();
        final Context context = hostContext != null ? hostContext : textContext;

        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
        rows.add(new GboardPatchesSettingsContract.CommandRow(
                text(R.string.gboard_patches_learned_words_open_title),
                text(R.string.gboard_patches_learned_words_open_summary),
                true,
                () -> openBackup(context)));

        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
        sections.add(new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_learned_words_section_backup),
                rows));

        String title = text(R.string.gboard_patches_learned_words_title);
        return new GboardPatchesSettingsContract.Screen(
                title,
                text(R.string.gboard_patches_header_badge),
                title,
                text(R.string.gboard_patches_learned_words_summary),
                Collections.emptyList(),
                sections);
    }

    private static void openBackup(Context context) {
        try {
            Intent intent = new Intent(context, LearnedWordsBackupActivity.class);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable ignored) {
            // A missing picker or a closed settings host must not take Gboard down.
        }
    }

    private String text(int resourceId) {
        return GboardSettingsText.get(textContext, resourceId);
    }
}
