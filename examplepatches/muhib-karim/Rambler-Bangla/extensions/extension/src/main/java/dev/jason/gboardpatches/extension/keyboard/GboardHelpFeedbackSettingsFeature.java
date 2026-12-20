package dev.jason.gboardpatches.extension.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardHelpFeedbackSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    public static final String GITHUB_ISSUES_URL = "https://github.com/muhib-karim/Rambler-Bangla/issues";
    private final Context textContext;
    public GboardHelpFeedbackSettingsFeature(Context context) { this.textContext = context; }

    public static Intent buildIssuesIntent(Context ctx) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_ISSUES_URL));
        if (ctx != null && !(ctx instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return intent;
    }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_help_feedback_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_help_feedback_summary); }
    @Override public String getEntryBadge(Context context) { return "GitHub"; }
    @Override public int getEntryIcon() { return GboardPatchesIcons.SPARKLE; }
    @Override public String getEntryTone() { return "blue"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM; }
    @Override public boolean isAvailable(Context context) { return true; }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        if (ctx == null) {
            GboardPatchesSettingsContract.showMessage(host, GboardKeyboardFeatureSupport.t(
                    textContext, R.string.gboard_patches_help_feedback_unavailable_toast));
            return;
        }
        try {
            ctx.startActivity(buildIssuesIntent(ctx));
        } catch (Throwable err) {
            try { Log.w(TAG, "Failed to open GitHub Issues: " + GITHUB_ISSUES_URL, err); } catch (Throwable ignored) { }
            GboardPatchesSettingsContract.showMessage(host, GboardKeyboardFeatureSupport.t(
                    textContext, R.string.gboard_patches_help_feedback_unavailable_toast));
        }
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        return GboardKeyboardFeatureSupport.emptyScreen(textContext,
                R.string.gboard_patches_help_feedback_title, R.string.gboard_patches_help_feedback_summary);
    }
}
