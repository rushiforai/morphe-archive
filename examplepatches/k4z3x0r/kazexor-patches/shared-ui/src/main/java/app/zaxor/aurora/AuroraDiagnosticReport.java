package app.zaxor.aurora;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.PersistableBundle;
import android.widget.Toast;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Privacy-preserving diagnostic report builder, safe GitHub issue URL composer, safe email/share
 * launcher, and strictly non-root in-process crash buffer for Aurora X0R v3.0.
 *
 * <p>Never invokes {@code su}, root shells, or unrestricted {@code logcat}. Only collects
 * non-sensitive app/bundle/device metadata and explicitly opted-in redacted error excerpts.
 */
public final class AuroraDiagnosticReport {
    private AuroraDiagnosticReport() { }

    private static final Object ERROR_LOCK = new Object();
    private static String lastRecordedError = "";

    /** Records an in-process caught error into a bounded memory ring (zero disk/network I/O). */
    public static void recordError(String tag, Throwable error) {
        if (error == null) return;
        try {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            if (tag != null && !tag.trim().isEmpty()) {
                pw.println("[" + tag.trim() + "]");
            }
            error.printStackTrace(pw);
            pw.flush();
            String redacted = AuroraRedactor.redactCrashExcerpt(sw.toString());
            synchronized (ERROR_LOCK) {
                lastRecordedError = redacted;
            }
        } catch (Throwable ignored) { }
    }

    /** Records a pre-formatted non-root error excerpt (automatically redacted). */
    public static void recordErrorMessage(String tag, String message) {
        if (message == null || message.trim().isEmpty()) return;
        String combined = (tag != null && !tag.trim().isEmpty()) ? ("[" + tag.trim() + "] " + message) : message;
        String redacted = AuroraRedactor.redactCrashExcerpt(combined);
        synchronized (ERROR_LOCK) {
            lastRecordedError = redacted;
        }
    }

    public static String getLastRecordedError() {
        synchronized (ERROR_LOCK) {
            return lastRecordedError;
        }
    }

    public static void clearRecordedErrorForTests() {
        synchronized (ERROR_LOCK) {
            lastRecordedError = "";
        }
    }

    /** Structured diagnostic context supplied by any patched host app. */
    public static final class SupportContext {
        public final String appName;
        public final String packageName;
        public final String hostVersion;
        public final String bundleVersion;
        public final int activePatchCount;
        public final int appliedPatchCount;
        public final String nonSensitiveFlagsSummary;
        public final String androidVersionLabel;
        public final int apiLevel;
        public final String deviceModel;
        public final String primaryAbi;
        public final String uiLocale;
        public final String lastErrorExcerpt;
        public final String utcTimestamp;

        public SupportContext(
                String appName,
                String packageName,
                String hostVersion,
                String bundleVersion,
                int activePatchCount,
                int appliedPatchCount,
                String nonSensitiveFlagsSummary,
                String androidVersionLabel,
                int apiLevel,
                String deviceModel,
                String primaryAbi,
                String uiLocale,
                String lastErrorExcerpt,
                String utcTimestamp) {
            this.appName = safe(appName, "Aurora X0R App");
            this.packageName = safe(packageName, "unknown.package");
            this.hostVersion = safe(hostVersion, "unknown");
            this.bundleVersion = safe(bundleVersion, "unknown");
            this.activePatchCount = Math.max(0, activePatchCount);
            this.appliedPatchCount = Math.max(0, appliedPatchCount);
            this.nonSensitiveFlagsSummary = nonSensitiveFlagsSummary == null ? "" : nonSensitiveFlagsSummary.trim();
            this.androidVersionLabel = safe(androidVersionLabel, "Android");
            this.apiLevel = apiLevel;
            this.deviceModel = safe(deviceModel, "Android Device");
            this.primaryAbi = safe(primaryAbi, "unknown");
            this.uiLocale = safe(uiLocale, AuroraI18n.LANG_EN);
            this.lastErrorExcerpt = lastErrorExcerpt == null ? "" : AuroraRedactor.redactCrashExcerpt(lastErrorExcerpt);
            this.utcTimestamp = safe(utcTimestamp, currentUtcIso());
        }

        /** Collects real non-root runtime metadata from the host Android {@link Context}. */
        public static SupportContext collect(Context ctx, AuroraTokens.BrandSpec brand,
                int activeCount, int appliedCount, String nonSensitiveFlagsSummary, String appCrashExcerpt) {
            String pkg = "";
            String hostVer = brand != null ? brand.hostVersion : "";
            if (ctx != null) {
                try {
                    pkg = ctx.getPackageName();
                } catch (Throwable ignored) { }
                try {
                    PackageInfo pi = ctx.getPackageManager().getPackageInfo(pkg, 0);
                    if (pi != null && pi.versionName != null && !pi.versionName.isEmpty()) {
                        @SuppressWarnings("deprecation")
                        long vc = pi.versionCode;
                        hostVer = pi.versionName + " (" + vc + ")";
                    }
                } catch (Throwable ignored) { }
            }
            String mfg = Build.MANUFACTURER != null ? Build.MANUFACTURER.trim() : "";
            String model = Build.MODEL != null ? Build.MODEL.trim() : "";
            String devModel = model;
            if (!mfg.isEmpty() && !model.toLowerCase(Locale.ROOT).startsWith(mfg.toLowerCase(Locale.ROOT))) {
                devModel = mfg + " " + model;
            }
            String abi = (Build.SUPPORTED_ABIS != null && Build.SUPPORTED_ABIS.length > 0)
                ? Build.SUPPORTED_ABIS[0] : "unknown";
            String effLocale = AuroraI18n.resolveEffective(
                ctx != null ? AuroraConfig.getLanguageMode(ctx) : AuroraI18n.getActiveLanguageMode());
            String crash = (appCrashExcerpt != null && !appCrashExcerpt.trim().isEmpty())
                ? appCrashExcerpt : getLastRecordedError();

            return new SupportContext(
                brand != null ? brand.appName : "Aurora X0R",
                pkg,
                hostVer,
                brand != null ? brand.bundleVersion : "",
                activeCount,
                appliedCount,
                nonSensitiveFlagsSummary,
                AuroraConfig.androidReleaseLabel(Build.VERSION.SDK_INT),
                Build.VERSION.SDK_INT,
                devModel,
                abi,
                effLocale,
                crash,
                currentUtcIso());
        }

        private static String safe(String val, String fallback) {
            return (val == null || val.trim().isEmpty()) ? fallback : val.trim();
        }
    }

    /** User-editable report draft controlled inside {@link AuroraSupportCenterDialog}. */
    public static final class ReportDraft {
        public boolean isFeatureRequest;
        public boolean isTranslationIssue;
        public String categoryLabel = "";
        public String summary = "";
        public String affectedFeature = "";
        public String stepsOrDetails = "";
        public boolean includeDeviceMeta = true;
        public boolean includePatchMeta = true;
        public boolean includeCrashExcerpt = false;
    }

    /** Result of building a safe GitHub New Issue URL with automatic length-cap fallback. */
    public static final class GitHubLaunchSpec {
        public final String url;
        public final boolean bodyCopiedFallback;

        public GitHubLaunchSpec(String url, boolean bodyCopiedFallback) {
            this.url = url;
            this.bodyCopiedFallback = bodyCopiedFallback;
        }
    }

    public static String currentUtcIso() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    /** Formats a single-line structured GitHub issue title. */
    public static String buildIssueTitle(SupportContext ctx, ReportDraft draft) {
        String tag = draft.isFeatureRequest ? "[Feature]" : (draft.isTranslationIssue ? "[Localization]" : "[Bug]");
        String summary = flattenSingleLine(AuroraRedactor.redactSecrets(draft.summary == null ? "" : draft.summary));
        if (summary.isEmpty()) {
            summary = draft.isFeatureRequest ? "Feature request" : "Issue report";
        }
        String raw = tag + "[" + flattenSingleLine(ctx.appName) + "] " + summary;
        return AuroraRedactor.safeTruncate(raw, 140);
    }

    /** Formats a single-line structured email subject matching KazeXor support conventions. */
    public static String buildEmailSubject(SupportContext ctx, ReportDraft draft) {
        String prefix;
        if (draft.isFeatureRequest) {
            prefix = "[Feature Request]";
        } else if (draft.isTranslationIssue) {
            prefix = "[Translation Issue]";
        } else {
            prefix = "[Patch Bug Report]";
        }
        String summary = flattenSingleLine(AuroraRedactor.redactSecrets(draft.summary == null ? "" : draft.summary));
        String base = prefix + " " + flattenSingleLine(ctx.appName) + " (" + flattenSingleLine(ctx.hostVersion) + ")";
        if (!summary.isEmpty()) {
            base = base + " — " + summary;
        }
        return AuroraRedactor.safeTruncate(base, 160);
    }

    static String flattenSingleLine(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.replaceAll("[\\r\\n\\t]+", " ").replaceAll(" {2,}", " ").trim();
    }

    static String stripLeadingV(String version) {
        if (version == null) return "";
        String t = version.trim();
        return (t.startsWith("v") || t.startsWith("V")) ? t.substring(1) : t;
    }

    /** Formats the sanitized, user-editable Markdown diagnostic report. */
    public static String buildMarkdownBody(SupportContext ctx, ReportDraft draft) {
        StringBuilder sb = new StringBuilder(1024);
        sb.append(draft.isFeatureRequest ? "### Feature Request\n" : "### Bug Report\n");
        if (!draft.isFeatureRequest && draft.categoryLabel != null && !draft.categoryLabel.trim().isEmpty()) {
            sb.append("- **Category:** ").append(draft.categoryLabel.trim()).append('\n');
        }
        if (draft.summary != null && !draft.summary.trim().isEmpty()) {
            sb.append("- **Summary:** ").append(flattenSingleLine(AuroraRedactor.redactSecrets(draft.summary))).append('\n');
        }
        if (draft.affectedFeature != null && !draft.affectedFeature.trim().isEmpty()) {
            sb.append("- **Affected Feature / Patch:** ")
                .append(flattenSingleLine(AuroraRedactor.redactSecrets(draft.affectedFeature))).append('\n');
        }

        sb.append(draft.isFeatureRequest ? "\n### Details & Use Case\n" : "\n### Steps to Reproduce / Details\n");
        String details = draft.stepsOrDetails != null ? AuroraRedactor.redactSecrets(draft.stepsOrDetails.trim()) : "";
        sb.append(details.isEmpty() ? "_(Describe what happened and what you expected)_" : details).append('\n');

        if (draft.includeDeviceMeta) {
            sb.append("\n### App & Device Environment\n");
            sb.append("- **App:** ").append(ctx.appName).append(" (`").append(ctx.packageName).append("`)\n");
            sb.append("- **App Version:** `").append(ctx.hostVersion).append("`\n");
            sb.append("- **Patch Bundle:** `v").append(stripLeadingV(ctx.bundleVersion)).append("`\n");
            sb.append("- **Android:** ").append(ctx.androidVersionLabel).append(" (API ").append(ctx.apiLevel).append(")\n");
            sb.append("- **Device:** ").append(ctx.deviceModel).append(" • ABI: `").append(ctx.primaryAbi).append("`\n");
            sb.append("- **UI Locale:** `").append(ctx.uiLocale)
                .append(AuroraI18n.isRtl(ctx.uiLocale) ? "` (RTL)\n" : "` (LTR)\n");
            sb.append("- **Timestamp (UTC):** `").append(ctx.utcTimestamp).append("`\n");
        }

        if (draft.includePatchMeta) {
            sb.append("\n### Patch Configuration (Non-Sensitive)\n");
            sb.append("- **Active / Applied Patches:** ").append(ctx.activePatchCount);
            if (ctx.appliedPatchCount > 0) {
                sb.append(" / ").append(ctx.appliedPatchCount);
            }
            sb.append('\n');
            if (!ctx.nonSensitiveFlagsSummary.isEmpty()) {
                sb.append("- **Active Flags:** `")
                    .append(AuroraRedactor.redactSecrets(ctx.nonSensitiveFlagsSummary))
                    .append("`\n");
            }
        }

        if (draft.includeCrashExcerpt) {
            sb.append("\n### Redacted Last Error Excerpt\n");
            if (ctx.lastErrorExcerpt != null && !ctx.lastErrorExcerpt.isEmpty()) {
                sb.append("```text\n").append(ctx.lastErrorExcerpt).append("\n```\n");
            } else {
                sb.append("_No in-app error recorded during this session._\n");
            }
        }

        String result = sb.toString();
        if (result.length() > AuroraSupportConfig.MAX_DIAGNOSTIC_CHARS) {
            result = AuroraRedactor.safeTruncate(result, AuroraSupportConfig.MAX_DIAGNOSTIC_CHARS) + "\n... [truncated]";
        }
        return result;
    }

    /**
     * Builds a safe GitHub New Issue URL with pre-filled title, labels, and body.
     * When the encoded URL exceeds {@link AuroraSupportConfig#MAX_GITHUB_URL_LENGTH}, falls back
     * cleanly to a short URL without {@code body=} and signals {@code bodyCopiedFallback = true}
     * so the caller copies the full report to clipboard before opening GitHub.
     */
    public static GitHubLaunchSpec buildGitHubIssueUrl(String title, String body, boolean isFeatureRequest) {
        String label = isFeatureRequest ? "enhancement" : "bug";
        String encTitle = encodeUrlParam(title == null ? "" : title);
        String encLabel = encodeUrlParam(label);
        String baseUrl = AuroraSupportConfig.GITHUB_NEW_ISSUE_URL
            + "?labels=" + encLabel + "&title=" + encTitle;
        if (body == null || body.isEmpty()) {
            return new GitHubLaunchSpec(baseUrl, false);
        }
        String fullUrl = baseUrl + "&body=" + encodeUrlParam(body);
        if (fullUrl.length() <= AuroraSupportConfig.MAX_GITHUB_URL_LENGTH) {
            return new GitHubLaunchSpec(fullUrl, false);
        }
        return new GitHubLaunchSpec(baseUrl, true);
    }

    static String encodeUrlParam(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Copies text to clipboard safely, marking diagnostic reports sensitive on Android 13+ (API 33+). */
    public static boolean copyToClipboard(Context ctx, String label, String text, boolean markSensitive) {
        if (ctx == null || text == null) return false;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return false;
            ClipData clip = ClipData.newPlainText(label, text);
            if (markSensitive && Build.VERSION.SDK_INT >= 33) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Opens a verified {@code https://} URL in the user's browser, with clipboard fallback if unavailable. */
    public static void openHttpsUrl(Activity activity, String url, String uiLang) {
        if (activity == null || url == null || url.isEmpty()) return;
        Uri uri;
        try {
            uri = Uri.parse(url);
        } catch (Throwable ignored) {
            return;
        }
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme())
                || uri.getHost() == null || uri.getHost().isEmpty()) {
            // Strictly reject non-HTTPS or hostless URIs without copying them to clipboard.
            return;
        }
        try {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW, uri);
            viewIntent.addCategory(Intent.CATEGORY_BROWSABLE);
            activity.startActivity(viewIntent);
            return;
        } catch (Throwable ignored) { }
        boolean containsDiagnostics = url.contains("body=");
        copyToClipboard(activity, "KazeXor Support URL", url, containsDiagnostics);
        try {
            Toast.makeText(activity,
                AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_NO_BROWSER),
                Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) { }
    }

    /**
     * Opens the user's email client via {@code ACTION_SENDTO} ({@code mailto:}) addressed to
     * {@link AuroraSupportConfig#DEVELOPER_EMAIL}. Never sends emails silently; falls back cleanly
     * to copying the recipient and report when no email client is installed.
     */
    public static void launchEmailComposer(Activity activity, String subject, String body, String uiLang) {
        if (activity == null) return;
        String safeSubject = subject == null ? "" : subject;
        String safeBody = body == null ? "" : body;
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:"));
            intent.putExtra(Intent.EXTRA_EMAIL, new String[] { AuroraSupportConfig.DEVELOPER_EMAIL });
            intent.putExtra(Intent.EXTRA_SUBJECT, safeSubject);
            intent.putExtra(Intent.EXTRA_TEXT, safeBody);
            activity.startActivity(intent);
            return;
        } catch (Throwable ignored) { }

        String fallbackPayload = "To: " + AuroraSupportConfig.DEVELOPER_EMAIL
            + "\nSubject: " + safeSubject + "\n\n" + safeBody;
        copyToClipboard(activity, "KazeXor Support Email", fallbackPayload, true);
        try {
            Toast.makeText(activity,
                AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_NO_EMAIL_APP),
                Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) { }
    }

    /** Shares the editable diagnostic report via the Android system share chooser. */
    public static void sharePlainText(Activity activity, String subject, String body, String uiLang) {
        if (activity == null || body == null) return;
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, subject == null ? "" : subject);
            send.putExtra(Intent.EXTRA_TEXT, body);
            activity.startActivity(Intent.createChooser(send,
                AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_SHARE_REPORT)));
        } catch (Throwable ignored) {
            copyToClipboard(activity, "KazeXor Support Report", body, true);
            try {
                Toast.makeText(activity,
                    AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_REPORT_COPIED),
                    Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored2) { }
        }
    }
}
