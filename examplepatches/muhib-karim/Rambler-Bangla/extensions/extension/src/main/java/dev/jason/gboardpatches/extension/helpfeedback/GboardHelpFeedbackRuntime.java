package dev.jason.gboardpatches.extension.helpfeedback;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

/**
 * Opens the Rambler Bangla GitHub issue tracker from Gboard's "Help & feedback" entry.
 */
public final class GboardHelpFeedbackRuntime {
    public static final String GITHUB_ISSUES_URL =
        "https://github.com/muhib-karim/Rambler-Bangla/issues";

    private GboardHelpFeedbackRuntime() {
    }

    public static void openGitHubIssues(Context context) {
        if (context == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_ISSUES_URL));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable ignored) {
            // A missing browser or activity must never crash Gboard settings.
        }
    }
}
