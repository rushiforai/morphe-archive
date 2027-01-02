package dev.jason.gboardpatches.extension.helpfeedback;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Opens the in-app Help &amp; feedback screen (or falls back to pre-filled GitHub Issues). */
public final class GboardHelpFeedbackRuntime {
    public static final String GITHUB_ISSUES_URL = GboardIssueReportUrlBuilder.GITHUB_ISSUES_URL;
    static final String HELP_FEEDBACK_FEATURE_CLASS =
            "dev.jason.gboardpatches.extension.keyboard.GboardHelpFeedbackSettingsFeature";

    private GboardHelpFeedbackRuntime() { }

    public static void openGitHubIssues(Context context) {
        if (context == null) return;
        try {
            Intent settingsIntent = buildHelpFeedbackScreenIntent(context);
            PackageManager pm = context.getPackageManager();
            if (pm != null && pm.resolveActivity(settingsIntent, 0) != null) {
                context.startActivity(settingsIntent);
                return;
            }
        } catch (Throwable ignored) { }

        boolean includeLogs = GboardPatchesSettings.readHelpFeedbackIncludeAnonymousLogs(context);
        if (!includeLogs) {
            launchFallbackUrl(context, GboardIssueReportUrlBuilder.buildBugReportUrl(null, false));
            return;
        }
        try {
            GboardAnonymousDiagnosticsCollector.collectAsync(context, report -> {
                boolean currentInclude = GboardPatchesSettings.readHelpFeedbackIncludeAnonymousLogs(context);
                launchFallbackUrl(context, GboardIssueReportUrlBuilder.buildBugReportUrl(report, currentInclude));
            });
        } catch (Throwable ignored) {
            launchFallbackUrl(context, GboardIssueReportUrlBuilder.buildBugReportUrl(null, false));
        }
    }

    private static void launchFallbackUrl(Context context, String url) {
        if (!openUrl(context, url)) {
            showUnavailableToast(context);
        }
    }

    private static void showUnavailableToast(Context context) {
        try {
            String msg = GboardSettingsText.get(context, R.string.gboard_patches_help_feedback_unavailable_toast);
            Runnable show = () -> {
                try { Toast.makeText(context, msg, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) { }
            };
            Looper main = Looper.getMainLooper();
            if (main == null || Looper.myLooper() == main) {
                show.run();
            } else {
                new Handler(main).post(show);
            }
        } catch (Throwable ignored) { }
    }

    public static Intent buildHelpFeedbackScreenIntent(Context context) {
        Intent intent = new Intent(context, GboardPatchesSettingsActivity.class);
        ArrayList<String> navPath = new ArrayList<>(Collections.singletonList(HELP_FEEDBACK_FEATURE_CLASS));
        intent.putStringArrayListExtra(GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH, navPath);
        intent.putExtra(GboardPatchesSettingsActivity.EXTRA_EXIT_ON_BACK, true);
        if (context != null && !(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        return intent;
    }

    public static boolean openUrl(Context context, String url) {
        if (context == null || url == null || url.trim().isEmpty()) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim()));
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
