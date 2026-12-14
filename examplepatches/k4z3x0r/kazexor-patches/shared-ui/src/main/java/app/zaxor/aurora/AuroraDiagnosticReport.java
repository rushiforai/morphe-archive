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
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.PersistableBundle;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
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

    /** Live diagnostic log readiness state surfaced in Support Center & Bug Composer UI. */
    public enum LogReadinessState {
        LOGGING_DISABLED,
        LOG_READY,
        NO_ERROR_YET
    }

    /** Immutable snapshot of whether actionable redacted error logs are ready to attach. */
    public static final class LogReadiness {
        public final LogReadinessState state;
        public final int lineCount;
        public final int errorEntryCount;
        public final boolean hasPreviousCrash;

        public LogReadiness(LogReadinessState state, int lineCount, int errorEntryCount, boolean hasPreviousCrash) {
            this.state = state;
            this.lineCount = Math.max(0, lineCount);
            this.errorEntryCount = Math.max(0, errorEntryCount);
            this.hasPreviousCrash = hasPreviousCrash;
        }
    }

    /** Evaluates whether redacted crash/error diagnostics are ready, missing, or disabled. */
    public static LogReadiness assessLogReadiness(Context ctx, SupportContext sCtx, boolean providerLoggingDisabled) {
        String excerpt = (sCtx != null && sCtx.lastErrorExcerpt != null) ? sCtx.lastErrorExcerpt.trim() : "";
        boolean prevCrash = ctx != null && hasPreviousSessionCrash(ctx);
        int entries = ctx != null ? getErrorHistory(ctx).size() : 0;
        boolean flagsSayOff = providerLoggingDisabled;
        if (!flagsSayOff && sCtx != null && sCtx.nonSensitiveFlagsSummary != null) {
            String lower = sCtx.nonSensitiveFlagsSummary.toLowerCase(Locale.US);
            if (lower.contains("buglog=off") || lower.contains("logmode=off")) {
                flagsSayOff = true;
            }
        }
        int lines = excerpt.isEmpty() ? 0 : excerpt.split("\\r?\\n").length;
        if (!excerpt.isEmpty() || prevCrash || entries > 0) {
            return new LogReadiness(LogReadinessState.LOG_READY, Math.max(lines, entries), entries, prevCrash);
        }
        if (flagsSayOff) {
            return new LogReadiness(LogReadinessState.LOGGING_DISABLED, 0, 0, false);
        }
        return new LogReadiness(LogReadinessState.NO_ERROR_YET, 0, 0, false);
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

    /** Public Downloads subfolder name used on Android 10+ (API 29+) so file pickers can attach logs easily. */
    public static final String PUBLIC_DOWNLOADS_SUBFOLDER = "KazeXorLogs";

    /** Exports the strictly redacted Markdown/text diagnostic report to `.txt` (and mirrors to Downloads/KazeXorLogs on API 29+). */
    public static File exportReportTxt(Context ctx, SupportContext sCtx, ReportDraft draft, String overrideText) {
        File dir = resolveExportDir(ctx);
        if (dir == null) return null;
        String payload = AuroraRedactor.redactSecrets(
            overrideText != null && !overrideText.trim().isEmpty() ? overrideText : buildMarkdownBody(sCtx, draft));
        File out = writeUtf8File(new File(dir, buildExportStem(sCtx) + ".txt"), payload);
        if (out != null && ctx != null && Build.VERSION.SDK_INT >= 29) {
            Api29PublicDownloads.mirrorFile(ctx, out, "text/plain");
        }
        return out;
    }

    /** Exports the strictly redacted JSON diagnostic report to `.json` (and mirrors to Downloads/KazeXorLogs on API 29+). */
    public static File exportReportJson(Context ctx, SupportContext sCtx, ReportDraft draft) {
        File dir = resolveExportDir(ctx);
        if (dir == null) return null;
        String payload = buildJsonReport(sCtx, draft, getErrorHistory(ctx));
        File out = writeUtf8File(new File(dir, buildExportStem(sCtx) + ".json"), payload);
        if (out != null && ctx != null && Build.VERSION.SDK_INT >= 29) {
            Api29PublicDownloads.mirrorFile(ctx, out, "application/json");
        }
        return out;
    }

    /** Exports a strictly redacted `.zip` bundle (`report.txt`, `report.json`, `error_history.txt`) and mirrors to Downloads/KazeXorLogs on API 29+. */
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
        File written = writeDiagnosticZipFile(out, txt, json, histSb.toString());
        if (written != null && ctx != null && Build.VERSION.SDK_INT >= 29) {
            Api29PublicDownloads.mirrorFile(ctx, written, "application/zip");
        }
        return written;
    }

    /** Outlined Android 10+ (API 29+) MediaStore.Downloads writer so API 26 verification stays clean. */
    private static final class Api29PublicDownloads {
        private Api29PublicDownloads() { }

        static boolean mirrorFile(Context ctx, File source, String mimeType) {
            if (ctx == null || source == null || !source.isFile()) return false;
            try {
                ContentResolver resolver = ctx.getContentResolver();
                if (resolver == null) return false;
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, source.getName());
                values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/" + PUBLIC_DOWNLOADS_SUBFOLDER);
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                boolean committed = false;
                try (OutputStream out = resolver.openOutputStream(uri);
                     FileInputStream in = new FileInputStream(source)) {
                    if (out == null) return false;
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) >= 0) {
                        if (n > 0) out.write(buf, 0, n);
                    }
                    out.flush();
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    resolver.update(uri, done, null, null);
                    committed = true;
                    return true;
                } finally {
                    if (!committed) {
                        try {
                            resolver.delete(uri, null, null);
                        } catch (Throwable ignored) { }
                    }
                }
            } catch (Throwable ignored) {
                return false;
            }
        }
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
        return buildTroubleshootingChecklist(AuroraI18n.LANG_EN);
    }

    /** Localized troubleshooting checklist (Vietnamese, Turkish, and English). */
    public static String buildTroubleshootingChecklist(String uiLang) {
        String eff = AuroraI18n.resolveEffective(uiLang);
        if (AuroraI18n.LANG_VI.equals(eff)) {
            return "1. V\u0103ng app khi kh\u1edfi \u0111\u1ed9ng: b\u1eadt Ch\u1ebf \u0111\u1ed9 C\u1ee9u h\u1ed9 An to\u00e0n (Safe Recovery Mode) trong Trung t\u00e2m H\u1ed7 tr\u1ee3, m\u1edf l\u1ea1i app r\u1ed3i b\u1eadt l\u1ea1i t\u1eebng t\u00ednh n\u0103ng.\n\n"
                + "2. Xung \u0111\u1ed9t c\u00e0i \u0111\u00e8 b\u1ea3n g\u1ed1c: b\u1eadt b\u1ea3n v\u00e1 \u0111\u1ed5i t\u00ean g\u00f3i (Clone) tr\u01b0\u1edbc khi patch trong Morphe \u0111\u1ec3 c\u00e0i song song c\u00f9ng b\u1ea3n Play Store.\n\n"
                + "3. L\u1ed7i m\u00e0u s\u1eafc ho\u1eb7c gi\u1eadt lag: m\u1edf Aurora Theme Studio -> ch\u1ecdn Theo h\u1ec7 th\u1ed1ng + BALANCED, ho\u1eb7c nh\u1ea5n \u0110\u1eb7t l\u1ea1i giao di\u1ec7n.\n\n"
                + "4. Cam k\u1ebft kh\u00f4ng root: KazeXor tuy\u1ec7t \u0111\u1ed1i kh\u00f4ng d\u00f9ng root, Magisk, Xposed hay quy\u1ec1n h\u1ec7 th\u1ed1ng x\u00e2m l\u1ea5n.\n\n"
                + "5. B\u00e1o l\u1ed7i nhanh & chu\u1ea9n: xu\u1ea5t g\u00f3i .ZIP ho\u1eb7c sao ch\u00e9p b\u1ea3n b\u00e1o c\u00e1o \u0111\u00e3 \u1ea9n danh PII r\u1ed3i g\u1eedi l\u00ean GitHub Issues ho\u1eb7c chia s\u1ebb qua Telegram.";
        }
        if (AuroraI18n.LANG_TR.equals(eff)) {
            return "1. Ba\u015flatma \u00e7\u00f6kmesi: Destek Merkezinde G\u00fcvenli Kurtarma Modunu a\u00e7\u0131n, uygulamay\u0131 yeniden ba\u015flat\u0131n ve \u00f6zellikleri tek tek etkinle\u015ftirin.\n\n"
                + "2. Kurulum \u00e7ak\u0131\u015fmas\u0131: Play Store s\u00fcr\u00fcm\u00fcyle yan yana kurmak i\u00e7in yamalamadan \u00f6nce paket ad\u0131 de\u011fi\u015ftirme (Clone) yamas\u0131n\u0131 se\u00e7in.\n\n"
                + "3. Tema veya kontrast sorunu: Aurora Theme Studio -> Sistemi Takip Et + BALANCED se\u00e7in.\n\n"
                + "4. Root gerektirmez: KazeXor root, Magisk veya Xposed kullanmaz.\n\n"
                + "5. Hata bildirimi: Gizlilik temizlenmi\u015f .ZIP raporunu d\u0131\u015fa aktar\u0131n ve GitHub Issues veya Telegram \u00fczerinden payla\u015f\u0131n.";
        }
        return "1. Startup or crash loop: enable Safe Recovery Mode in Support Center, restart the app, then re-enable features one by one.\n\n"
            + "2. Side-by-side install conflict: enable the app's 'Change package name' (Clone) patch before patching so it coexists cleanly with stock Play Store builds.\n\n"
            + "3. Theme or contrast glitch: open Aurora Theme Studio -> select Follow System + BALANCED, or tap Reset Appearance.\n\n"
            + "4. Non-root guarantee: KazeXor never uses root, Magisk, Xposed, or hidden system APIs. Standard Android user-space permissions only.\n\n"
            + "5. Reporting a bug: export the redacted .ZIP/TXT/JSON log bundle or copy the clean summary, then submit via GitHub Issues or share directly to Telegram.";
    }

    /**
     * Builds a comprehensive 4-stage user guide covering GitHub Issues (Priority #1 — fastest fix),
     * Developer Email (private / no GitHub account needed), and Telegram (quick chat / video clips),
     * localized in VI / TR / EN with zero fabricated handles.
     */
    public static String buildFeedbackGuideText(String uiLang, String packageName) {
        String eff = AuroraI18n.resolveEffective(uiLang);
        String safePkg = (packageName != null && !packageName.trim().isEmpty())
            ? packageName.trim() : "<package>";
        String downloadsPath = "Downloads/" + PUBLIC_DOWNLOADS_SUBFOLDER + "/";
        String legacyPath = "Android/data/" + safePkg + "/files/Documents/KazeXorDiagnostics/";
        if (AuroraI18n.LANG_VI.equals(eff)) {
            return "\u2605 K\u00caNH \u01afU TI\u00caN S\u1ed0 1: GitHub Issues (V\u00c1 L\u1ed6I S\u1edaM NH\u1ea4T)\n"
                + "\u2022 T\u1ea1i sao n\u00ean g\u1eedi GitHub Issues? M\u1ecdi b\u00e1o l\u1ed7i tr\u00ean GitHub \u0111\u01b0\u1ee3c g\u1eafn m\u00e3 theo d\u00f5i, li\u00ean k\u1ebft tr\u1ef1c ti\u1ebfp v\u1edbi b\u1ea3n v\u00e1 v\u00e0 b\u00e1o t\u1ef1 \u0111\u1ed9ng ngay khi c\u00f3 b\u1ea3n s\u1eeda m\u1edbi.\n\n"
                + "=== C\u00c1CH 1: B\u00c1O L\u1ed6I QUA GitHub Issues (KHUY\u00caN D\u00d9NG) ===\n"
                + "Giai \u0111o\u1ea1n 1 \u2014 T\u00e1i hi\u1ec7n l\u1ed7i & Ch\u1ee5p \u1ea3nh:\n"
                + "  \u2022 B\u1eadt ghi log (n\u1ebfu \u0111ang t\u1eaft), thao t\u00e1c l\u1ea1i \u0111\u00fang ch\u1ed7 l\u1ed7i 1 l\u1ea7n r\u1ed3i m\u1edf l\u1ea1i Trung t\u00e2m H\u1ed7 tr\u1ee3.\n"
                + "  \u2022 Ch\u1ee5p \u1ea3nh m\u00e0n h\u00ecnh ho\u1eb7c quay clip ng\u1eafn n\u1ebfu l\u00e0 l\u1ed7i giao di\u1ec7n.\n"
                + "Giai \u0111o\u1ea1n 2 \u2014 Xu\u1ea5t g\u00f3i Log S\u1ea1ch (1 ch\u1ea1m):\n"
                + "  \u2022 B\u1ea5m [Xu\u1ea5t .ZIP] (l\u01b0u th\u1eb3ng t\u1ea1i " + downloadsPath + " tr\u00ean Android 10+ ho\u1eb7c " + legacyPath + ").\n"
                + "  \u2022 H\u1ec7 th\u1ed1ng t\u1ef1 t\u1ea9y s\u1ea1ch m\u1eadt kh\u1ea9u, cookie, token, S\u0110T & tin nh\u1eafn ri\u00eang t\u01b0.\n"
                + "Giai \u0111o\u1ea1n 3 \u2014 So\u1ea1n & M\u1edf GitHub Issues:\n"
                + "  \u2022 B\u1ea5m [B\u00e1o l\u1ed7i] \u2192 ch\u1ecdn lo\u1ea1i l\u1ed7i \u2192 g\u00f5 ng\u1eafn g\u1ecdn b\u01b0\u1edbc g\u00e2y l\u1ed7i \u2192 b\u1ea5m [M\u1edf GitHub].\n"
                + "  \u2022 Ti\u00eau \u0111\u1ec1, th\u00f4ng s\u1ed1 m\u00e1y & log s\u1ea1ch t\u1ef1 \u0111i\u1ec1n s\u1eb5n (n\u1ebfu log d\u00e0i s\u1ebd t\u1ef1 ch\u00e9p Clipboard \u0111\u1ec3 b\u1ea1n D\u00e1n).\n"
                + "Giai \u0111o\u1ea1n 4 \u2014 \u0110\u00ednh k\u00e8m & G\u1eedi (Submit):\n"
                + "  \u2022 Tr\u00ean GitHub, b\u1ea5m n\u00fat \u0111\u00ednh k\u00e8m (\ud83d\udcce) \u2192 ch\u1ecdn t\u1ec7p .ZIP trong " + downloadsPath + " + \u1ea3nh ch\u1ee5p \u2192 b\u1ea5m Submit new issue.\n\n"
                + "=== C\u00c1CH 2: G\u1eecI EMAIL DEV (RI\u00caNG T\u01af / KH\u00d4NG C\u1ea6N T\u00c0I KHO\u1ea2N GITHUB) ===\n"
                + "  1. B\u1ea5m [Xu\u1ea5t .ZIP] \u0111\u1ec3 t\u1ea1o g\u00f3i log s\u1ea1ch trong " + downloadsPath + "\n"
                + "  2. B\u1ea5m [G\u1eedi Email] \u2192 m\u1edf s\u1eb5n ng\u01b0\u1eddi nh\u1eadn " + AuroraSupportConfig.DEVELOPER_EMAIL + " k\u00e8m ti\u00eau \u0111\u1ec1 & th\u00f4ng s\u1ed1.\n"
                + "  3. Ghi 2\u20133 d\u00f2ng m\u00f4 t\u1ea3 l\u1ed7i, \u0111\u00ednh k\u00e8m t\u1ec7p .ZIP + \u1ea3nh/video r\u1ed3i b\u1ea5m G\u1eedi.\n\n"
                + "=== C\u00c1CH 3: TELEGRAM (NH\u1eaeN NHANH & G\u1eecI VIDEO) ===\n"
                + "  1. B\u1ea5m [Ch\u00e9p Log] ho\u1eb7c [Xu\u1ea5t .ZIP] \u0111\u1ec3 chu\u1ea9n b\u1ecb b\u00e1o c\u00e1o s\u1ea1ch.\n"
                + "  2. B\u1ea5m [Telegram] trong Trung t\u00e2m H\u1ed7 tr\u1ee3 \u0111\u1ec3 m\u1edf k\u00eanh Telegram ch\u00ednh th\u1ee9c ho\u1eb7c chia s\u1ebb th\u1eb3ng sang app Telegram.\n"
                + "  3. G\u1eedi \u0111\u1ee7 3 m\u00f3n: (a) t\u00ean app + b\u01b0\u1edbc g\u00e2y l\u1ed7i, (b) b\u00e1o c\u00e1o log, (c) \u1ea3nh/video m\u00e0n h\u00ecnh.\n\n"
                + "\u2713 KazeXor 100% kh\u00f4ng t\u1ef1 g\u1eedi d\u1eef li\u1ec7u ng\u1ea7m \u2014 b\u1ea1n lu\u00f4n xem v\u00e0 ch\u1ec9nh s\u1eeda tr\u01b0\u1edbc khi g\u1eedi.";
        }
        if (AuroraI18n.LANG_TR.equals(eff)) {
            return "\u2605 \u00d6NCEL\u0130KL\u0130 KANAL #1: GitHub Issues (EN HIZLI D\u00dcZELTME)\n"
                + "\u2022 GitHub raporlar\u0131 do\u011frudan g\u00fcncelleme s\u00fcrecine ba\u011flan\u0131r ve en h\u0131zl\u0131 \u015fekilde \u00e7\u00f6z\u00fcl\u00fcr.\n\n"
                + "1) GitHub Issues (\u00d6nerilen):\n"
                + "  \u2022 A\u015fama 1: Hatay\u0131 bir kez tekrarlay\u0131n ve gerekirse ekran g\u00f6r\u00fcnt\u00fcs\u00fc al\u0131n.\n"
                + "  \u2022 A\u015fama 2: [ZIP D\u0131\u015fa Aktar] (" + downloadsPath + ") veya [Log Kopyala] ile PII temizli rapor olu\u015fturun.\n"
                + "  \u2022 A\u015fama 3: [Hata Bildir] \u2192 [GitHub'da A\u00e7] ile haz\u0131r formu a\u00e7\u0131n.\n"
                + "  \u2022 A\u015fama 4: .ZIP dosyas\u0131n\u0131 ve ekran g\u00f6r\u00fcnt\u00fcs\u00fcn\u00fc ekleyip g\u00f6nderin.\n\n"
                + "2) E-posta (" + AuroraSupportConfig.DEVELOPER_EMAIL + " \u2014 Gizli):\n"
                + "  \u2022 .ZIP d\u0131\u015fa aktar\u0131n \u2192 [E-posta G\u00f6nder] \u2192 k\u0131sa a\u00e7\u0131klama + .ZIP ekleyip g\u00f6nderin.\n\n"
                + "3) Telegram (H\u0131zl\u0131 Sohbet):\n"
                + "  \u2022 [Log Kopyala] / [Telegram] ile temiz raporu ve ekran videosunu payla\u015f\u0131n.";
        }
        return "Why Attach a Clean Log?\n"
            + "\u2022 Writing only \"app crashes\" doesn't show which hook failed. A redacted log includes the exact stack trace & patch config so we can fix it 10x faster.\n"
            + "\u2022 Priority #1: GitHub Issues are tracked directly with commits & CI builds for the fastest fix.\n\n"
            + "=== METHOD 1: GitHub Issues (RECOMMENDED) ===\n"
            + "Stage 1 \u2014 Reproduce Once & Capture Screenshot:\n"
            + "  \u2022 Ensure logging is ON, trigger the bug once, then reopen Support Center.\n"
            + "  \u2022 Take a screenshot or short screen recording if it's a visual issue.\n"
            + "Stage 2 \u2014 Export Clean Log Package (1-Tap):\n"
            + "  \u2022 Tap [Export .ZIP] (saved to " + downloadsPath + " on Android 10+ or " + legacyPath + ").\n"
            + "  \u2022 Passwords, cookies, OAuth tokens, phone numbers & messages are auto-redacted.\n"
            + "Stage 3 \u2014 Compose & Open GitHub Issues:\n"
            + "  \u2022 Tap [Report Bug] \u2192 pick category \u2192 describe what you tapped \u2192 tap [Open GitHub].\n"
            + "  \u2022 Title, device/patch info & clean log are pre-filled (or copied to Clipboard to Paste).\n"
            + "Stage 4 \u2014 Attach & Submit:\n"
            + "  \u2022 On GitHub, tap Attach (\ud83d\udcce) \u2192 select the .ZIP in " + downloadsPath + " + screenshot \u2192 Submit new issue.\n\n"
            + "=== METHOD 2: DEVELOPER EMAIL (PRIVATE / NO GITHUB ACCOUNT) ===\n"
            + "  1. Tap [Export .ZIP] to save a clean log in " + downloadsPath + "\n"
            + "  2. Tap [Email Developer] \u2192 pre-fills " + AuroraSupportConfig.DEVELOPER_EMAIL + " with subject & diagnostics.\n"
            + "  3. Add 2\u20133 lines explaining the bug, attach the .ZIP + screenshot, and Send.\n\n"
            + "=== METHOD 3: TELEGRAM (QUICK CHAT & VIDEO CLIPS) ===\n"
            + "  1. Tap [Copy Log] or [Export .ZIP].\n"
            + "  2. Tap [Telegram] in Support Center to open the official Telegram channel or share straight to your Telegram app.\n"
            + "  3. Send all 3 together: app + steps, clean log, and screenshot/video.\n\n"
            + "\u2713 Zero background uploads \u2014 you always review and edit before sending.";
    }

    /** Formats a clean, readable path hint for an exported diagnostic file. */
    public static String formatExportLocationHint(Context ctx, File exportedFile) {
        if (exportedFile == null) return "";
        if (Build.VERSION.SDK_INT >= 29) {
            return "Downloads/" + PUBLIC_DOWNLOADS_SUBFOLDER + "/" + exportedFile.getName();
        }
        String pkg = ctx != null ? ctx.getPackageName() : "<package>";
        return "Android/data/" + pkg + "/files/Documents/KazeXorDiagnostics/" + exportedFile.getName();
    }

    /**
     * Shares a strictly redacted diagnostic report directly to an installed Telegram client
     * (falling back seamlessly to Android's system Share Chooser so the user can pick Telegram or
     * any messaging app with zero fabricated URLs and zero broad package-query permissions).
     */
    public static boolean shareToTelegramOrChooser(Activity activity, String subject, String body, String uiLang) {
        if (activity == null || body == null) return false;
        String cleanBody = AuroraRedactor.redactSecrets(body);
        copyToClipboard(activity, "KazeXor Support Report", cleanBody, true);
        String[] telegramPackages = {
            "org.telegram.messenger",
            "org.telegram.messenger.web",
            "org.thunderdog.challegram",
            "nekox.messenger"
        };
        for (String pkg : telegramPackages) {
            try {
                Intent tg = new Intent(Intent.ACTION_SEND);
                tg.setType("text/plain");
                tg.setPackage(pkg);
                tg.putExtra(Intent.EXTRA_SUBJECT, subject == null ? "" : subject);
                tg.putExtra(Intent.EXTRA_TEXT, cleanBody);
                activity.startActivity(tg);
                return true;
            } catch (Throwable ignored) { }
        }
        sharePlainText(activity, subject, cleanBody, uiLang);
        return false;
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
