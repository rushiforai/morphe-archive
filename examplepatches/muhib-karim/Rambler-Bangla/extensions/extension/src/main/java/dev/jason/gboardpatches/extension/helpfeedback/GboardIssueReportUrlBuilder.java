package dev.jason.gboardpatches.extension.helpfeedback;

import android.net.Uri;

/**
 * Builds pre-filled GitHub Issue Form URLs while staying well under browser/login URL limits
 * (GitHub double-encodes query strings inside {@code return_to=} when signed out).
 */
public final class GboardIssueReportUrlBuilder {
    public static final String GITHUB_ISSUES_URL = "https://github.com/muhib-karim/Rambler-Bangla/issues";
    public static final String GITHUB_NEW_ISSUE_URL = "https://github.com/muhib-karim/Rambler-Bangla/issues/new";
    public static final String TEMPLATE_BUG = "bug_report.yml";
    public static final String TEMPLATE_BANGLA_VOICE = "bangla_voice_report.yml";
    public static final String TEMPLATE_FEATURE = "feature_request.yml";
    public static final String INSTALL_METHOD_DIRECT_SIGNED = "Direct Signed APK (from GitHub Releases)";
    public static final int MAX_GITHUB_URL_LENGTH = 3800;

    static final String TRIM_NOTICE = "... (trimmed for URL length; use \"Copy anonymous logs\" in Help & feedback for full report)";

    private GboardIssueReportUrlBuilder() { }

    public static String buildBugReportUrl(GboardAnonymousDiagnosticsCollector.Report report, boolean includeLogs) {
        if (report == null) {
            return Uri.parse(GITHUB_NEW_ISSUE_URL).buildUpon()
                    .appendQueryParameter("template", TEMPLATE_BUG)
                    .build().toString();
        }
        Uri.Builder base = Uri.parse(GITHUB_NEW_ISSUE_URL).buildUpon()
                .appendQueryParameter("template", TEMPLATE_BUG)
                .appendQueryParameter("version", report.ramblerVersion)
                .appendQueryParameter("device_android", report.deviceAndroid);
        if (report.officialSignedBuild) {
            base.appendQueryParameter("install_method", INSTALL_METHOD_DIRECT_SIGNED);
        }
        if (!includeLogs) {
            return base.build().toString();
        }
        return appendBoundedLogs(base, report, false);
    }

    public static String buildBanglaVoiceReportUrl(GboardAnonymousDiagnosticsCollector.Report report, boolean includeLogs) {
        if (report == null) {
            return Uri.parse(GITHUB_NEW_ISSUE_URL).buildUpon()
                    .appendQueryParameter("template", TEMPLATE_BANGLA_VOICE)
                    .build().toString();
        }
        Uri.Builder base = Uri.parse(GITHUB_NEW_ISSUE_URL).buildUpon()
                .appendQueryParameter("template", TEMPLATE_BANGLA_VOICE)
                .appendQueryParameter("version", report.ramblerVersion);
        if (report.activeKeyboardModeLabel != null && !report.activeKeyboardModeLabel.isEmpty()) {
            base.appendQueryParameter("keyboard_mode", report.activeKeyboardModeLabel);
        }
        if (!includeLogs) {
            return base.build().toString();
        }
        return appendBoundedLogs(base, report, true);
    }

    public static String buildFeatureRequestUrl() {
        return Uri.parse(GITHUB_NEW_ISSUE_URL).buildUpon()
                .appendQueryParameter("template", TEMPLATE_FEATURE)
                .build().toString();
    }

    private static String appendBoundedLogs(
            Uri.Builder base,
            GboardAnonymousDiagnosticsCollector.Report report,
            boolean voiceFocused) {
        String baseUrl = base.build().toString();
        if (baseUrl.length() >= MAX_GITHUB_URL_LENGTH - 12) {
            return baseUrl;
        }
        String fullCompact = report.formatCompactForUrl(MAX_GITHUB_URL_LENGTH, voiceFocused);
        String fullCandidate = base.build().buildUpon()
                .appendQueryParameter("logs", fullCompact)
                .build().toString();
        if (fullCandidate.length() <= MAX_GITHUB_URL_LENGTH) {
            return fullCandidate;
        }

        int charBudget = Math.min(fullCompact.length(), MAX_GITHUB_URL_LENGTH - baseUrl.length());
        for (int attempt = 0; attempt < 16 && charBudget > TRIM_NOTICE.length() + 16; attempt++) {
            int bodyBudget = charBudget - TRIM_NOTICE.length() - 1;
            String trimmedBody = report.formatCompactForUrl(bodyBudget, voiceFocused) + "\n" + TRIM_NOTICE;
            String url = base.build().buildUpon()
                    .appendQueryParameter("logs", trimmedBody)
                    .build().toString();
            if (url.length() <= MAX_GITHUB_URL_LENGTH) {
                return url;
            }
            int excess = url.length() - MAX_GITHUB_URL_LENGTH;
            int step = Math.max(40, (int) Math.ceil(excess / 1.5));
            charBudget -= step;
        }

        String minimal = base.build().buildUpon()
                .appendQueryParameter("logs", TRIM_NOTICE)
                .build().toString();
        return minimal.length() <= MAX_GITHUB_URL_LENGTH ? minimal : baseUrl;
    }
}
