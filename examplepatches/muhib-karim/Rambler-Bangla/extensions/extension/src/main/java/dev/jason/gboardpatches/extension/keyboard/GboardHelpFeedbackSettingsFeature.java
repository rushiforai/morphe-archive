package dev.jason.gboardpatches.extension.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → System &amp; Preferences: 1-tap direct launcher to the Rambler Bangla GitHub Issues
 * page for bug reports and feature requests.
 */
public final class GboardHelpFeedbackSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    public static final String GITHUB_ISSUES_URL =
            "https://github.com/muhib-karim/Rambler-Bangla/issues";

    private final Context textContext;

    public GboardHelpFeedbackSettingsFeature(Context context) {
        this.textContext = context;
    }

    public static Intent buildIssuesIntent(Context ctx) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_ISSUES_URL));
        if (ctx != null && !(ctx instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        return intent;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_help_feedback_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_help_feedback_summary);
    }

    @Override
    public String getEntryBadge(Context context) {
        return "GitHub";
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.SPARKLE;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM;
    }

    @Override
    public boolean isAvailable(Context context) {
        return true;
    }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        if (ctx == null) {
            GboardPatchesSettingsContract.showMessage(
                    host, text(R.string.gboard_patches_help_feedback_unavailable_toast));
            return;
        }
        try {
            ctx.startActivity(buildIssuesIntent(ctx));
        } catch (Throwable err) {
            try {
                Log.w(TAG, "Failed to open GitHub Issues: " + GITHUB_ISSUES_URL, err);
            } catch (Throwable ignored) {
            }
            GboardPatchesSettingsContract.showMessage(
                    host, text(R.string.gboard_patches_help_feedback_unavailable_toast));
        }
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        String title = text(R.string.gboard_patches_help_feedback_title);
        String summary = text(R.string.gboard_patches_help_feedback_summary);
        String badge = text(R.string.gboard_patches_header_badge);
        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.emptyList());
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
