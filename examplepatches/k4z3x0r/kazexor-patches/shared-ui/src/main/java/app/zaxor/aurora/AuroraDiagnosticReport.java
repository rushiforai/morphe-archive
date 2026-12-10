/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.PersistableBundle;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Privacy-preserving diagnostic report builder, safe GitHub issue URL composer, safe email/share
 * launcher, and strictly non-root in-process crash buffer for Aurora X0R v3.0.
 *
 * <p>Never invokes {@code su}, root shells, or unrestricted {@code logcat}. Only collects
 * non-sensitive app/bundle/device metadata and explicitly opted-in redacted error excerpts.
 */
public final class AuroraDiagnosticReport {
    private AuroraDiagnosticReport() { }

    public static final String DIAG_PREFS_NAME = "zaxor_aurora_diag_prefs";
    public static final int MAX_ERROR_HISTORY = 20;
    private static final String KEY_ERROR_HISTORY = "aurora_error_history_v1";
    private static final String KEY_PREV_CRASH = "aurora_prev_session_crash_v1";
    private static final String KEY_DISMISSED_EXIT_TS = "aurora_dismissed_exit_ts_v1";
    private static final String ENTRY_SEP = "\n<<<AURORA_ERR_ENTRY>>>\n";
    private static final String FIELD_SEP = "\t|\t";

    /** Immutable redacted entry in the bounded in-process error history ring. */
    public static final class ErrorEntry {
        public final String timestampUtc;
        public final String tag;
        public final String excerpt;

        public ErrorEntry(String timestampUtc, String tag, String excerpt) {
            this.timestampUtc = timestampUtc == null ? currentUtcIso() : timestampUtc;
            this.tag = tag == null ? "runtime" : tag;
            this.excerpt = excerpt == null ? "" : excerpt;
        }
    }

    private static final Object ERROR_LOCK = new Object();
    private static final List<ErrorEntry> ERROR_RING = new ArrayList<>();
    private static final AtomicBoolean CRASH_HANDLER_INSTALLED = new AtomicBoolean(false);
    private static String lastRecordedError = "";
    private static String previousSessionCrash = "";
    private static long lastDismissedExitTimestampMs = 0L;
    private static boolean diagHydrated = false;

    /** Records an in-process caught error into a bounded redacted ring (zero network I/O). */
    public static void recordError(String tag, Throwable error) {
        recordError(null, tag, error);
    }

    /** Records an in-process caught error and optionally persists it locally in redacted form. */
    public static void recordError(Context ctx, String tag, Throwable error) {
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
            appendErrorEntry(ctx, tag == null ? "exception" : tag.trim(), redacted);
        } catch (Throwable ignored) { }
    }

    /** Records a pre-formatted non-root error excerpt (automatically redacted). */
    public static void recordErrorMessage(String tag, String message) {
        recordErrorMessage(null, tag, message);
    }

    /** Records and optionally persists a pre-formatted non-root redacted error excerpt. */
    public static void recordErrorMessage(Context ctx, String tag, String message) {
        if (message == null || message.trim().isEmpty()) return;
        String cleanTag = (tag != null && !tag.trim().isEmpty()) ? tag.trim() : "error";
        String combined = "[" + cleanTag + "] " + message;
        String redacted = AuroraRedactor.redactCrashExcerpt(combined);
        appendErrorEntry(ctx, cleanTag, redacted);
    }

    private static String sanitizeTag(String raw) {
        String base = (raw != null && !raw.trim().isEmpty()) ? raw.trim() : "error";
        String redacted = AuroraRedactor.redactSecrets(base)
            .replace(ENTRY_SEP, " ")
            .replace(FIELD_SEP, " ")
            .replace('\r', ' ')
            .replace('\n', ' ')
            .replace('\t', ' ')
            .trim();
        if (redacted.isEmpty()) redacted = "error";
        return redacted.length() > 64 ? redacted.substring(0, 64) : redacted;
    }

    private static void appendErrorEntry(Context ctx, String tag, String redacted) {
        if (redacted == null || redacted.isEmpty()) return;
        ErrorEntry entry = new ErrorEntry(currentUtcIso(), sanitizeTag(tag), redacted);
        synchronized (ERROR_LOCK) {
            ensureDiagHydratedLocked(ctx);
            lastRecordedError = redacted;
            ERROR_RING.add(0, entry);
            while (ERROR_RING.size() > MAX_ERROR_HISTORY) {
                ERROR_RING.remove(ERROR_RING.size() - 1);
            }
            persistErrorRingLocked(ctx);
        }
    }

    /** Returns up to {@link #MAX_ERROR_HISTORY} newest-first redacted local error entries. */
    public static List<ErrorEntry> getErrorHistory(Context ctx) {
        synchronized (ERROR_LOCK) {
            ensureDiagHydratedLocked(ctx);
            return Collections.unmodifiableList(new ArrayList<>(ERROR_RING));
        }
    }

    /**
     * Installs an idempotent non-root previous-session crash recorder chaining the host's existing
     * {@link Thread.UncaughtExceptionHandler}. Persists only a strictly redacted crash summary.
     */
    public static void installCrashRecorder(Context ctx) {
        if (ctx == null) return;
        if (!CRASH_HANDLER_INSTALLED.compareAndSet(false, true)) return;
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final Thread.UncaughtExceptionHandler prior = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                if (throwable != null) {
                    StringWriter sw = new StringWriter();
                    PrintWriter pw = new PrintWriter(sw);
                    pw.println("[Uncaught:" + (thread != null ? thread.getName() : "unknown") + "]");
                    throwable.printStackTrace(pw);
                    pw.flush();
                    String redacted = AuroraRedactor.redactCrashExcerpt(sw.toString());
                    SharedPreferences sp = diagPrefs(appCtx);
                    if (sp != null) {
                        sp.edit().putString(KEY_PREV_CRASH, currentUtcIso() + "\n" + redacted).commit();
                    }
                }
            } catch (Throwable ignored) { }
            if (prior != null) {
                prior.uncaughtException(thread, throwable);
            }
        });
    }

    /**
     * Returns redacted previous-session crash evidence if recorded via {@link #installCrashRecorder}
     * or reported by Android 11+ (API 30+) {@code ApplicationExitInfo}.
     */
    public static String getPreviousSessionCrash(Context ctx) {
        long dismissedTs;
        synchronized (ERROR_LOCK) {
            ensureDiagHydratedLocked(ctx);
            if (previousSessionCrash != null && !previousSessionCrash.isEmpty()) {
                return previousSessionCrash;
            }
            dismissedTs = lastDismissedExitTimestampMs;
        }
        if (ctx != null && Build.VERSION.SDK_INT >= 30) {
            String exitInfo = Api30ExitReasons.latestCrashSummary(ctx, dismissedTs);
            if (exitInfo != null && !exitInfo.isEmpty()) {
                return AuroraRedactor.redactCrashExcerpt(exitInfo);
            }
        }
        return "";
    }

    public static boolean hasPreviousSessionCrash(Context ctx) {
        return !getPreviousSessionCrash(ctx).isEmpty();
    }

    /** Returns the watermark timestamp used to suppress already-dismissed API 30+ exit reasons. */
    public static long getDismissedExitTimestampMs(Context ctx) {
        synchronized (ERROR_LOCK) {
            ensureDiagHydratedLocked(ctx);
            return lastDismissedExitTimestampMs;
        }
    }

    /** Outlined API 30+ ApplicationExitInfo reader so API 24-29 class verification stays spotless. */
    private static final class Api30ExitReasons {
        private Api30ExitReasons() { }

        static long latestCrashTimestampMs(Context ctx) {
            try {
                ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
                if (am == null) return 0L;
                List<android.app.ApplicationExitInfo> reasons =
                    am.getHistoricalProcessExitReasons(ctx.getPackageName(), 0, 5);
                if (reasons == null) return 0L;
                long maxTs = 0L;
                for (android.app.ApplicationExitInfo info : reasons) {
                    if (info == null) continue;
                    int r = info.getReason();
                    if (r == android.app.ApplicationExitInfo.REASON_CRASH
                            || r == android.app.ApplicationExitInfo.REASON_CRASH_NATIVE
                            || r == android.app.ApplicationExitInfo.REASON_ANR) {
                        maxTs = Math.max(maxTs, info.getTimestamp());
                    }
                }
                return maxTs;
            } catch (Throwable ignored) {
                return 0L;
            }
        }

        static String latestCrashSummary(Context ctx, long dismissedBeforeMs) {
            try {
                ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
                if (am == null) return "";
                List<android.app.ApplicationExitInfo> reasons =
                    am.getHistoricalProcessExitReasons(ctx.getPackageName(), 0, 5);
                if (reasons == null) return "";
                for (android.app.ApplicationExitInfo info : reasons) {
                    if (info == null) continue;
                    if (dismissedBeforeMs > 0L && info.getTimestamp() <= dismissedBeforeMs) continue;
                    int r = info.getReason();
                    if (r == android.app.ApplicationExitInfo.REASON_CRASH
                            || r == android.app.ApplicationExitInfo.REASON_CRASH_NATIVE
                            || r == android.app.ApplicationExitInfo.REASON_ANR) {
                        String desc = info.getDescription();
                        return "[PreviousExit reason=" + r + " status=" + info.getStatus() + "] "
                            + (desc == null ? "" : desc);
                    }
                }
            } catch (Throwable ignored) { }
            return "";
        }
    }

    public static String getLastRecordedError() {
        synchronized (ERROR_LOCK) {
            return lastRecordedError;
        }
    }

    /** Deletes all locally stored error history, previous-crash banners, and exported report files. */
    public static void clearAllSavedDiagnostics(Context ctx) {
        long latestExitTs = (ctx != null && Build.VERSION.SDK_INT >= 30)
            ? Api30ExitReasons.latestCrashTimestampMs(ctx) : 0L;
        long watermark = Math.max(System.currentTimeMillis(), latestExitTs);
        synchronized (ERROR_LOCK) {
            lastRecordedError = "";
            previousSessionCrash = "";
            ERROR_RING.clear();
            lastDismissedExitTimestampMs = Math.max(lastDismissedExitTimestampMs, watermark);
            diagHydrated = (ctx != null);
            SharedPreferences sp = diagPrefs(ctx);
            if (sp != null) {
                sp.edit()
                    .clear()
                    .putLong(KEY_DISMISSED_EXIT_TS, lastDismissedExitTimestampMs)
                    .apply();
            }
        }
        if (ctx != null) {
            deleteDirectoryContents(new File(ctx.getCacheDir(), "zaxor_diagnostics"));
            try {
                File docs = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
                if (docs != null) {
                    deleteDirectoryContents(new File(docs, "KazeXorDiagnostics"));
                }
            } catch (Throwable ignored) { }
        }
    }

    public static void clearRecordedErrorForTests() {
        synchronized (ERROR_LOCK) {
            lastRecordedError = "";
            previousSessionCrash = "";
            lastDismissedExitTimestampMs = 0L;
            ERROR_RING.clear();
            diagHydrated = false;
        }
    }

    private static SharedPreferences diagPrefs(Context ctx) {
        if (ctx == null) return null;
        try {
            Context app = ctx.getApplicationContext();
            return (app != null ? app : ctx).getSharedPreferences(DIAG_PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void ensureDiagHydratedLocked(Context ctx) {
        if (diagHydrated || ctx == null) return;
        SharedPreferences sp = diagPrefs(ctx);
        if (sp == null) return;
        diagHydrated = true;
        try {
            lastDismissedExitTimestampMs = Math.max(
                lastDismissedExitTimestampMs, sp.getLong(KEY_DISMISSED_EXIT_TS, 0L));
            String prev = sp.getString(KEY_PREV_CRASH, "");
            if (prev != null && !prev.trim().isEmpty()) {
                previousSessionCrash = AuroraRedactor.redactCrashExcerpt(prev);
            }
            String raw = sp.getString(KEY_ERROR_HISTORY, "");
            if (raw != null && !raw.isEmpty() && ERROR_RING.isEmpty()) {
                String[] parts = raw.split(java.util.regex.Pattern.quote(ENTRY_SEP));
                for (String part : parts) {
                    if (ERROR_RING.size() >= MAX_ERROR_HISTORY) break;
                    if (part == null || part.trim().isEmpty()) continue;
                    String[] cols = part.split(java.util.regex.Pattern.quote(FIELD_SEP), 3);
                    if (cols.length == 3) {
                        ERROR_RING.add(new ErrorEntry(cols[0], sanitizeTag(cols[1]), AuroraRedactor.redactCrashExcerpt(cols[2])));
                    }
                }
                if (!ERROR_RING.isEmpty() && lastRecordedError.isEmpty()) {
                    lastRecordedError = ERROR_RING.get(0).excerpt;
                }
            }
        } catch (Throwable ignored) { }
    }

    private static void persistErrorRingLocked(Context ctx) {
        SharedPreferences sp = diagPrefs(ctx);
        if (sp == null) return;
        try {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ERROR_RING.size(); i++) {
                ErrorEntry e = ERROR_RING.get(i);
                if (i > 0) sb.append(ENTRY_SEP);
                sb.append(e.timestampUtc).append(FIELD_SEP)
                    .append(e.tag).append(FIELD_SEP)
                    .append(AuroraRedactor.safeTruncate(e.excerpt, 800));
            }
            sp.edit().putString(KEY_ERROR_HISTORY, sb.toString()).apply();
        } catch (Throwable ignored) { }
    }

    private static void deleteDirectoryContents(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        try {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f != null && f.isFile()) {
                        //noinspection ResultOfMethodCallIgnored
                        f.delete();
                    }
                }
            }
        } catch (Throwable ignored) { }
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
            if (crash == null || crash.trim().isEmpty()) {
                crash = getPreviousSessionCrash(ctx);
            }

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
            sb.append("- **Governor:** `")
                .append(AuroraPerformanceGovernor.tierLabel(AuroraPerformanceGovernor.getLastResolvedTier()))
                .append("` (Thermal: `")
                .append(AuroraPerformanceGovernor.thermalLabel(AuroraPerformanceGovernor.getLastThermalStatus()))
                .append("`");
            if (AuroraMotion.getLastMeasuredFps() > 0f) {
                sb.append(String.format(Locale.US, ", FPS: %.1f, P95: %.1f ms",
                    AuroraMotion.getLastMeasuredFps(), AuroraMotion.getLastP95FrameMs()));
            }
            sb.append(")\n");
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

    /** Builds a strictly redacted machine-readable JSON diagnostic snapshot (zero external JSON deps). */
    public static String buildJsonReport(SupportContext ctx, ReportDraft draft, List<ErrorEntry> history) {
        StringBuilder sb = new StringBuilder(1024);
        sb.append("{\n");
        sb.append("  \"format\": \"kazexor-diagnostic-v3.5\",\n");
        sb.append("  \"timestampUtc\": \"").append(escapeJson(ctx.utcTimestamp)).append("\",\n");
        sb.append("  \"type\": \"").append(draft.isFeatureRequest ? "feature_request" : "bug_report").append("\",\n");
        sb.append("  \"category\": \"").append(escapeJson(draft.categoryLabel)).append("\",\n");
        sb.append("  \"summary\": \"").append(escapeJson(flattenSingleLine(AuroraRedactor.redactSecrets(draft.summary)))).append("\",\n");
        sb.append("  \"affectedFeature\": \"").append(escapeJson(flattenSingleLine(AuroraRedactor.redactSecrets(draft.affectedFeature)))).append("\",\n");
        sb.append("  \"details\": \"").append(escapeJson(AuroraRedactor.redactSecrets(draft.stepsOrDetails == null ? "" : draft.stepsOrDetails.trim()))).append("\",\n");
        if (draft.includeDeviceMeta) {
            sb.append("  \"device\": {\n");
            sb.append("    \"appName\": \"").append(escapeJson(ctx.appName)).append("\",\n");
            sb.append("    \"packageName\": \"").append(escapeJson(ctx.packageName)).append("\",\n");
            sb.append("    \"hostVersion\": \"").append(escapeJson(ctx.hostVersion)).append("\",\n");
            sb.append("    \"bundleVersion\": \"v").append(escapeJson(stripLeadingV(ctx.bundleVersion))).append("\",\n");
            sb.append("    \"android\": \"").append(escapeJson(ctx.androidVersionLabel)).append("\",\n");
            sb.append("    \"apiLevel\": ").append(ctx.apiLevel).append(",\n");
            sb.append("    \"deviceModel\": \"").append(escapeJson(ctx.deviceModel)).append("\",\n");
            sb.append("    \"primaryAbi\": \"").append(escapeJson(ctx.primaryAbi)).append("\",\n");
            sb.append("    \"uiLocale\": \"").append(escapeJson(ctx.uiLocale)).append("\",\n");
            sb.append("    \"rtl\": ").append(AuroraI18n.isRtl(ctx.uiLocale)).append(",\n");
            sb.append("    \"governorTier\": \"")
                .append(AuroraPerformanceGovernor.tierLabel(AuroraPerformanceGovernor.getLastResolvedTier()))
                .append("\",\n");
            sb.append("    \"thermalStatus\": \"")
                .append(AuroraPerformanceGovernor.thermalLabel(AuroraPerformanceGovernor.getLastThermalStatus()))
                .append("\",\n");
            sb.append("    \"lastMeasuredFps\": ")
                .append(String.format(Locale.US, "%.1f", AuroraMotion.getLastMeasuredFps()))
                .append(",\n");
            sb.append("    \"lastP95FrameMs\": ")
                .append(String.format(Locale.US, "%.1f", AuroraMotion.getLastP95FrameMs()))
                .append("\n");
            sb.append("  },\n");
        }
        if (draft.includePatchMeta) {
            sb.append("  \"patches\": {\n");
            sb.append("    \"activeCount\": ").append(ctx.activePatchCount).append(",\n");
            sb.append("    \"appliedCount\": ").append(ctx.appliedPatchCount).append(",\n");
            sb.append("    \"nonSensitiveFlags\": \"").append(escapeJson(AuroraRedactor.redactSecrets(ctx.nonSensitiveFlagsSummary))).append("\"\n");
            sb.append("  },\n");
        }
        sb.append("  \"errorHistory\": [");
        if (draft.includeCrashExcerpt && history != null && !history.isEmpty()) {
            sb.append('\n');
            for (int i = 0; i < history.size(); i++) {
                ErrorEntry e = history.get(i);
                sb.append("    {\"utc\":\"").append(escapeJson(e.timestampUtc))
                    .append("\",\"tag\":\"").append(escapeJson(sanitizeTag(e.tag)))
                    .append("\",\"excerpt\":\"").append(escapeJson(AuroraRedactor.redactCrashExcerpt(e.excerpt)))
                    .append("\"}").append(i + 1 < history.size() ? ",\n" : "\n");
            }
            sb.append("  ");
        }
        sb.append("]\n}\n");
        return sb.toString();
    }

    private static String escapeJson(String s) {
        if (s == null || s.isEmpty()) return "";
        StringBuilder out = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    if (ch < 0x20) {
                        out.append(String.format(Locale.US, "\\u%04x", (int) ch));
                    } else {
                        out.append(ch);
                    }
            }
        }
        return out.toString();
    }

    private static File resolveExportDir(Context ctx) {
        if (ctx == null) return null;
        try {
            File extDocs = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            if (extDocs != null) {
                File dir = new File(extDocs, "KazeXorDiagnostics");
                if (dir.isDirectory() || dir.mkdirs()) return dir;
            }
        } catch (Throwable ignored) { }
        try {
            File dir = new File(ctx.getCacheDir(), "zaxor_diagnostics");
            if (dir.isDirectory() || dir.mkdirs()) return dir;
        } catch (Throwable ignored) { }
        return null;
    }

    private static String buildExportStem(SupportContext sCtx) {
        String raw = (sCtx != null && sCtx.appName != null ? sCtx.appName : "kazexor")
            .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
        if (raw.isEmpty()) raw = "kazexor";
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        return raw + "_diag_" + ts;
    }

    /** Exports the strictly redacted Markdown/text diagnostic report to an app-private `.txt` file. */
    public static File exportReportTxt(Context ctx, SupportContext sCtx, ReportDraft draft, String overrideText) {
        File dir = resolveExportDir(ctx);
        if (dir == null) return null;
        String payload = AuroraRedactor.redactSecrets(
            overrideText != null && !overrideText.trim().isEmpty() ? overrideText : buildMarkdownBody(sCtx, draft));
        return writeUtf8File(new File(dir, buildExportStem(sCtx) + ".txt"), payload);
    }

    /** Exports the strictly redacted JSON diagnostic report to an app-private `.json` file. */
    public static File exportReportJson(Context ctx, SupportContext sCtx, ReportDraft draft) {
        File dir = resolveExportDir(ctx);
        if (dir == null) return null;
        String payload = buildJsonReport(sCtx, draft, getErrorHistory(ctx));
        return writeUtf8File(new File(dir, buildExportStem(sCtx) + ".json"), payload);
    }

    /** Exports a strictly redacted `.zip` bundle (`report.txt`, `report.json`, `error_history.txt`). */
    public static File exportReportZip(Context ctx, SupportContext sCtx, ReportDraft draft, String overrideText) {
        File dir = resolveExportDir(ctx);
        if (dir == null) return null;
        File out = new File(dir, buildExportStem(sCtx) + ".zip");
        String txt = AuroraRedactor.redactSecrets(
            overrideText != null && !overrideText.trim().isEmpty() ? overrideText : buildMarkdownBody(sCtx, draft));
        List<ErrorEntry> history = getErrorHistory(ctx);
        String json = buildJsonReport(sCtx, draft, history);
        StringBuilder histSb = new StringBuilder();
        if (draft != null && draft.includeCrashExcerpt) {
            for (ErrorEntry e : history) {
                histSb.append(e.timestampUtc).append(" [").append(sanitizeTag(e.tag)).append("]\n")
                    .append(AuroraRedactor.redactCrashExcerpt(e.excerpt)).append("\n---\n");
            }
        }
        if (histSb.length() == 0) {
            histSb.append(draft != null && !draft.includeCrashExcerpt
                ? "Error history omitted by user preference.\n"
                : "No recorded in-app errors.\n");
        }
        return writeDiagnosticZipFile(out, txt, json, histSb.toString());
    }

    /** Pure file-writing ZIP bundler (unit-testable on JVM without Android Context). */
    public static File writeDiagnosticZipFile(File targetZip, String txtBody, String jsonBody, String historyBody) {
        if (targetZip == null) return null;
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(targetZip))) {
            putZipEntry(zos, "report.txt", txtBody == null ? "" : txtBody);
            putZipEntry(zos, "report.json", jsonBody == null ? "{}" : jsonBody);
            putZipEntry(zos, "error_history.txt", historyBody == null ? "" : historyBody);
            zos.finish();
            return targetZip;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void putZipEntry(ZipOutputStream zos, String name, String content) throws java.io.IOException {
        ZipEntry ze = new ZipEntry(name);
        zos.putNextEntry(ze);
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    private static File writeUtf8File(File file, String content) {
        try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(content == null ? "" : content);
            w.flush();
            return file;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Built-in non-root troubleshooting checklist displayed inside Support Center. */
    public static String buildTroubleshootingChecklist() {
        return "1. Startup or crash loop: enable Safe Recovery Mode in Support Center, restart the app, then re-enable features one by one.\n\n"
            + "2. Side-by-side install conflict: enable the app's 'Change package name' patch before patching so it coexists cleanly with stock Play Store builds.\n\n"
            + "3. Theme or contrast glitch: open Aurora Theme Studio -> select Follow System + BALANCED, or tap Reset Appearance.\n\n"
            + "4. Non-root guarantee: KazeXor never uses root, Magisk, Xposed, or hidden system APIs. Standard Android user-space permissions only.\n\n"
            + "5. Reporting a bug: attach an exported TXT/JSON/ZIP report or open a pre-filled GitHub Issue after reviewing the redacted preview.";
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
