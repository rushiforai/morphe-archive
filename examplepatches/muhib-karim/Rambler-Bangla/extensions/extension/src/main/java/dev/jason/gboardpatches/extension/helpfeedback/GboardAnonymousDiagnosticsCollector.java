package dev.jason.gboardpatches.extension.helpfeedback;

import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import dev.jason.gboardpatches.extension.BuildConfig;
import dev.jason.gboardpatches.extension.clipboardcontentlimit.GboardClipboardContentLimitSettings;
import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;
import dev.jason.gboardpatches.extension.roundedkeyboard.GboardRoundedKeyboardConfig;
import dev.jason.gboardpatches.extension.roundedkeyboard.GboardRoundedKeyboardSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.spacebarlogo.GboardSpacebarLogoSettings;
import dev.jason.gboardpatches.extension.writingtools.GboardAiWritingToolsSettings;

/**
 * Collects a strictly allowlisted, anonymized diagnostic report for in-app GitHub issue filing.
 * Never reads typed/dictated text, clipboard entries, dictionary words, contacts, snippets,
 * custom instructions, API keys, LAN FTP/Web Clipboard credentials, or installed app names.
 */
public final class GboardAnonymousDiagnosticsCollector {
    static final String OFFICIAL_CERT_SHA256 = "679cfdec6cef6ab17a9778cde4d3bbf3b8ccfe6ae2380d3da11679aae01e2e78";
    static final int MAX_FULL_LOG_LINES = 150;
    private static final int MAX_RAW_LOGCAT_LINES = 2000;
    private static final int MAX_RAW_LOGCAT_BYTES = 512 * 1024;
    private static final long LOGCAT_TIMEOUT_MS = 1500L;
    private static final String CUSTOM_THEME_ENABLED_KEY = "pref_custom_theme_enabled";
    private static final String[] VOICE_FOCUS_TOKENS = {
            "RamblerScriptFix", "RamblerBtAudio", "RamblerDirectAsr", "RamblerDirectAsrCtrl",
            "RamblerAsrModels", "RamblerOfflineClient", "RamblerOfflineNative", "RamblerOfflineVoice",
            "RamblerOfflineVoiceSel", "RamblerTinyAsr", "RamblerVoiceCmd", "RamblerVoiceOrb",
            "RamblerVoiceToolbar", "RamblerVoiceTranslate", "RamblerBangla", "RamblerBanglaLlm",
            "RamblerByokCleanup", "AndroidRuntime", "art", "DEBUG", "libc"
    };
    private static final Set<String> ALLOWLISTED_FEATURE_MARKERS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            GboardPatchesFeatureAvailability.FEATURE_KEYPRESS_HAPTICS,
            GboardPatchesFeatureAvailability.FEATURE_EDITING_ACCESS_POINTS,
            GboardPatchesFeatureAvailability.FEATURE_CLIPBOARD_ENHANCEMENTS,
            GboardPatchesFeatureAvailability.FEATURE_CLIPBOARD_CONTENT_LIMIT,
            GboardPatchesFeatureAvailability.FEATURE_WEB_CLIPBOARD,
            GboardPatchesFeatureAvailability.FEATURE_LAN_FTP,
            GboardPatchesFeatureAvailability.FEATURE_DEVICE_INTELLIGENCE,
            GboardPatchesFeatureAvailability.FEATURE_GRAMMAR_CHECKER,
            GboardPatchesFeatureAvailability.FEATURE_INLINE_SUGGESTIONS,
            GboardPatchesFeatureAvailability.FEATURE_KEY_SHAPE_SELECTION,
            GboardPatchesFeatureAvailability.FEATURE_CUSTOM_SYMBOLS,
            GboardPatchesFeatureAvailability.FEATURE_SETTINGS_HOMEPAGE,
            GboardPatchesFeatureAvailability.FEATURE_SYMBOL_FOOTER_ORDER,
            GboardPatchesFeatureAvailability.FEATURE_LATIN_GLOBE_KEY_IGNORE_INTERVAL,
            GboardPatchesFeatureAvailability.FEATURE_ENGLISH_UPPERCASE_TOGGLE,
            GboardPatchesFeatureAvailability.FEATURE_ZHUYIN_BOTTOM_ROW_WEIGHT,
            GboardPatchesFeatureAvailability.FEATURE_AI_WRITING_TOOLS,
            GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE,
            GboardPatchesFeatureAvailability.FEATURE_DEVELOPER_OPTIONS,
            GboardPatchesFeatureAvailability.FEATURE_BACKUP_RESTORE,
            GboardPatchesFeatureAvailability.FEATURE_LONG_PRESS_QUICK_ACTIONS,
            GboardPatchesFeatureAvailability.FEATURE_ADVANCED_VOICE_TYPING,
            GboardPatchesFeatureAvailability.FEATURE_BLUETOOTH_MICROPHONE,
            GboardPatchesFeatureAvailability.FEATURE_OCR_SCAN_TEXT,
            GboardPatchesFeatureAvailability.FEATURE_MANUAL_INCOGNITO,
            GboardPatchesFeatureAvailability.FEATURE_EMOJI_SIZE,
            GboardPatchesFeatureAvailability.FEATURE_CURSOR_TRACKPAD,
            GboardPatchesFeatureAvailability.FEATURE_ACCESS_POINTS_MENU_STYLE,
            GboardPatchesFeatureAvailability.FEATURE_SPLIT_KEYBOARD,
            GboardPatchesFeatureAvailability.FEATURE_ACCESSIBILITY_LAYOUT,
            GboardPatchesFeatureAvailability.FEATURE_ROUNDED_KEYBOARD_PANEL,
            GboardPatchesFeatureAvailability.FEATURE_SPACEBAR_LOGO,
            GboardPatchesFeatureAvailability.FEATURE_CLOSE_PROACTIVE_SUGGESTIONS,
            GboardPatchesFeatureAvailability.FEATURE_QUICK_INSERT,
            GboardPatchesFeatureAvailability.FEATURE_ACCESS_POINT_COUNT,
            GboardPatchesFeatureAvailability.FEATURE_FLOATING_WEB_SEARCH,
            GboardPatchesFeatureAvailability.FEATURE_SIMPLE_CALCULATOR,
            GboardPatchesFeatureAvailability.FEATURE_CUSTOM_THEME,
            GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS,
            GboardPatchesFeatureAvailability.FEATURE_SWIPE_DISMISS,
            GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE,
            GboardPatchesFeatureAvailability.FEATURE_SECOND_TOOLBAR,
            GboardPatchesFeatureAvailability.FEATURE_HIDE_LONG_PRESS_ACCENTS,
            GboardPatchesFeatureAvailability.FEATURE_LANGUAGE_MODELS
    )));
    private static final Pattern SAFE_ENUM_CHARS = Pattern.compile("[^A-Za-z0-9._-]");
    private static final Pattern SAFE_LOCALE_TAG = Pattern.compile("^[A-Za-z]{2,3}(?:-[A-Za-z0-9]{2,8}){0,2}$");

    private static final ExecutorService DEFAULT_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "GboardAnonDiag");
        t.setDaemon(true);
        return t;
    });
    private static final ScheduledExecutorService TIMEOUT_EXECUTOR = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "GboardAnonDiagWatchdog");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    interface LogcatReader { List<String> readLines(String[] command); }
    interface ExitReasonReader { List<String> readRecentExits(Context ctx); }

    private static volatile LogcatReader logcatReaderOverride;
    private static volatile ExitReasonReader exitReasonReaderOverride;
    private static volatile Executor executorOverride;

    private GboardAnonymousDiagnosticsCollector() { }

    static void setTestOverridesForTesting(LogcatReader logcatReader, ExitReasonReader exitReasonReader, Executor executor) {
        logcatReaderOverride = logcatReader;
        exitReasonReaderOverride = exitReasonReader;
        executorOverride = executor;
    }

    static void resetTestOverridesForTesting() {
        logcatReaderOverride = null;
        exitReasonReaderOverride = null;
        executorOverride = null;
    }

    public static final class Report {
        public final String ramblerVersion;
        public final String gboardVersion;
        public final String packageChannel;
        public final boolean officialSignedBuild;
        public final String deviceAndroid;
        public final String primaryAbi;
        public final String uiSummary;
        public final String activeKeyboardModeLabel;
        public final String activeSubtypes;
        public final List<String> featureSummaryLines;
        public final List<String> recentCrashes;
        public final List<String> sanitizedLogLines;

        public Report(
                String ramblerVersion,
                String gboardVersion,
                String packageChannel,
                boolean officialSignedBuild,
                String deviceAndroid,
                String primaryAbi,
                String uiSummary,
                String activeKeyboardModeLabel,
                String activeSubtypes,
                List<String> featureSummaryLines,
                List<String> recentCrashes,
                List<String> sanitizedLogLines) {
            this.ramblerVersion = nonNull(ramblerVersion);
            this.gboardVersion = nonNull(gboardVersion);
            this.packageChannel = nonNull(packageChannel);
            this.officialSignedBuild = officialSignedBuild;
            this.deviceAndroid = nonNull(deviceAndroid);
            this.primaryAbi = nonNull(primaryAbi);
            this.uiSummary = nonNull(uiSummary);
            this.activeKeyboardModeLabel = activeKeyboardModeLabel;
            this.activeSubtypes = nonNull(activeSubtypes);
            this.featureSummaryLines = immutableCopy(featureSummaryLines);
            this.recentCrashes = immutableCopy(recentCrashes);
            this.sanitizedLogLines = immutableCopy(sanitizedLogLines);
        }

        public String formatFullReport() {
            StringBuilder sb = new StringBuilder();
            appendHeader(sb, true);
            if (!featureSummaryLines.isEmpty()) {
                sb.append("\nSettings (allowlisted toggles only):\n");
                for (String line : featureSummaryLines) sb.append("- ").append(line).append('\n');
            }
            if (!recentCrashes.isEmpty()) {
                sb.append("\nRecent process exits:\n");
                for (String line : recentCrashes) sb.append("- ").append(line).append('\n');
            }
            sb.append("\nRecent warnings/errors (redacted):\n");
            if (sanitizedLogLines.isEmpty()) {
                sb.append("- none captured\n");
            } else {
                for (String line : sanitizedLogLines) sb.append(line).append('\n');
            }
            return sb.toString().trim();
        }

        public String formatCompactForUrl(int maxChars, boolean voiceFocused) {
            if (maxChars <= 0) return "";
            StringBuilder base = new StringBuilder();
            appendHeader(base, false);
            if (!featureSummaryLines.isEmpty()) {
                base.append("\nSettings:\n");
                for (String line : featureSummaryLines) base.append(line).append('\n');
            }
            if (!recentCrashes.isEmpty()) {
                base.append("\nExits:\n");
                for (String line : recentCrashes) base.append(line).append('\n');
            }
            String prefix = base.toString().trim();
            if (prefix.length() > maxChars) {
                return prefix.substring(0, Math.max(0, maxChars - 3)).trim() + (maxChars >= 3 ? "..." : "");
            }

            List<String> candidates = voiceFocused ? prioritizeVoiceLines(sanitizedLogLines) : sanitizedLogLines;
            if (candidates.isEmpty()) {
                return prefix;
            }
            String logHeading = "\nLogs:\n";
            int remaining = maxChars - prefix.length() - logHeading.length();
            if (remaining <= 8) {
                return prefix;
            }

            String trimNotice = "... (earlier lines trimmed)\n";
            List<String> selected = new ArrayList<>();
            int used = 0;
            boolean trimmed = false;
            for (int i = candidates.size() - 1; i >= 0; i--) {
                String line = candidates.get(i);
                int need = line.length() + (selected.isEmpty() ? 0 : 1);
                int reserve = i > 0 ? trimNotice.length() : 0;
                if (used + need + (selected.isEmpty() ? 0 : reserve) > remaining && !selected.isEmpty()) {
                    trimmed = true;
                    break;
                }
                if (selected.isEmpty() && used + need > remaining) {
                    trimmed = true;
                    int take = Math.max(0, remaining - trimNotice.length() - 3);
                    if (take > 0 && remaining > trimNotice.length() + 4) {
                        selected.add(line.substring(0, take) + "...");
                    }
                    break;
                }
                selected.add(line);
                used += need;
            }
            if (selected.isEmpty()) {
                return prefix;
            }
            Collections.reverse(selected);
            StringBuilder out = new StringBuilder(prefix).append(logHeading);
            if (trimmed && prefix.length() + logHeading.length() + trimNotice.length() + used <= maxChars) {
                out.append(trimNotice);
            }
            for (int i = 0; i < selected.size(); i++) {
                if (i > 0) out.append('\n');
                out.append(selected.get(i));
            }
            String result = out.toString();
            return result.length() <= maxChars ? result : result.substring(0, maxChars).trim();
        }

        private void appendHeader(StringBuilder sb, boolean verbose) {
            if (verbose) {
                sb.append("# Anonymous diagnostic report (no typed text or personal data)\n");
            }
            sb.append("Rambler Bangla: ").append(ramblerVersion)
                    .append(" (").append(packageChannel)
                    .append(", signed=").append(officialSignedBuild ? "official" : "custom").append(")\n");
            sb.append("Gboard: ").append(gboardVersion).append('\n');
            sb.append("Android: ").append(deviceAndroid)
                    .append(" | ABI: ").append(primaryAbi).append('\n');
            sb.append("UI: ").append(uiSummary);
            if (!activeSubtypes.isEmpty()) {
                sb.append(" | Subtypes: ").append(activeSubtypes);
            }
            sb.append('\n');
        }
    }

    public static Report collect(Context context) {
        Context app = safeAppContext(context);
        String pkg = safePackageName(app);
        String ramblerVersion = formatRamblerVersion();
        String gboardVersion = readGboardVersion(app, pkg);
        String packageChannel = classifyPackageChannel(pkg);
        boolean officialSigned = isOfficialSignedBuild(app, pkg);
        String deviceModel = GboardAnonymousLogSanitizer.sanitizeDeviceModel(Build.MANUFACTURER, Build.MODEL);
        String release = safeEnum(Build.VERSION.RELEASE, "unknown");
        String deviceAndroid = deviceModel + " — Android " + release + " (API " + Build.VERSION.SDK_INT + ")";
        String primaryAbi = readPrimaryAbi();
        String uiSummary = readUiSummary(app);
        SubtypeInfo subtypeInfo = readSubtypeInfo(app);
        List<String> features = collectFeatureSummaryLines(app);
        List<String> crashes = readRecentProcessExits(app);
        List<String> rawLogs = readFilteredLogcatLines();
        List<String> sanitizedLogs = GboardAnonymousLogSanitizer.sanitizeAndDeduplicateLogLines(rawLogs, MAX_FULL_LOG_LINES);
        return new Report(
                ramblerVersion,
                gboardVersion,
                packageChannel,
                officialSigned,
                deviceAndroid,
                primaryAbi,
                uiSummary,
                subtypeInfo.modeLabel,
                subtypeInfo.subtypesSummary,
                features,
                crashes,
                sanitizedLogs);
    }

    public static void collectAsync(Context context, Consumer<Report> callback) {
        if (callback == null) return;
        Context app = safeAppContext(context);
        Executor exec = executorOverride;
        if (exec != null) {
            exec.execute(() -> callback.accept(collect(app)));
            return;
        }
        DEFAULT_EXECUTOR.execute(() -> {
            Report report = collect(app);
            MAIN_HANDLER.post(() -> callback.accept(report));
        });
    }

    static String[] buildLogcatCommand() {
        List<String> cmd = new ArrayList<>();
        cmd.add("/system/bin/logcat");
        cmd.add("-d");
        cmd.add("-b");
        cmd.add("main,crash");
        cmd.add("-v");
        cmd.add("brief");
        cmd.add("*:S");
        List<String> sortedTags = new ArrayList<>(GboardAnonymousLogSanitizer.ALLOWLISTED_LOGCAT_TAGS);
        Collections.sort(sortedTags);
        for (String tag : sortedTags) {
            cmd.add(tag + ":W");
        }
        cmd.add("AndroidRuntime:E");
        cmd.add("art:E");
        cmd.add("DEBUG:F");
        cmd.add("libc:F");
        return cmd.toArray(new String[0]);
    }

    private static List<String> readFilteredLogcatLines() {
        LogcatReader override = logcatReaderOverride;
        String[] command = buildLogcatCommand();
        if (override != null) {
            try {
                List<String> lines = override.readLines(command);
                return lines == null ? Collections.emptyList() : lines;
            } catch (Throwable ignored) {
                return Collections.emptyList();
            }
        }
        Process process = null;
        ScheduledFuture<?> watchdog = null;
        try {
            process = new ProcessBuilder(command).redirectErrorStream(true).start();
            final Process started = process;
            watchdog = TIMEOUT_EXECUTOR.schedule(() -> {
                try { started.destroyForcibly(); } catch (Throwable ignored) { }
            }, LOGCAT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            ArrayDeque<String> lines = new ArrayDeque<>();
            int totalBytes = 0;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    int lineBytes = line.length() + 1;
                    lines.addLast(line);
                    totalBytes += lineBytes;
                    while ((totalBytes > MAX_RAW_LOGCAT_BYTES || lines.size() > MAX_RAW_LOGCAT_LINES)
                            && lines.size() > 1) {
                        String dropped = lines.removeFirst();
                        totalBytes -= dropped.length() + 1;
                    }
                }
            }
            if (!process.waitFor(LOGCAT_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
            }
            return new ArrayList<>(lines);
        } catch (Throwable ignored) {
            if (process != null) {
                try { process.destroyForcibly(); } catch (Throwable ignored2) { }
            }
            return Collections.emptyList();
        } finally {
            if (watchdog != null) watchdog.cancel(false);
        }
    }

    private static List<String> readRecentProcessExits(Context ctx) {
        ExitReasonReader override = exitReasonReaderOverride;
        if (override != null) {
            try {
                List<String> raw = override.readRecentExits(ctx);
                if (raw == null || raw.isEmpty()) return Collections.emptyList();
                List<String> out = new ArrayList<>();
                for (String item : raw) {
                    String s = GboardAnonymousLogSanitizer.sanitizeLine(item);
                    if (!s.isEmpty()) out.add(capLen(s, 140));
                }
                return out;
            } catch (Throwable ignored) {
                return Collections.emptyList();
            }
        }
        if (ctx == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return Collections.emptyList();
        }
        return Api30ExitReasons.read(ctx);
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30ExitReasons {
        private Api30ExitReasons() { }

        static List<String> read(Context ctx) {
            try {
                ActivityManager am = ctx.getSystemService(ActivityManager.class);
                if (am == null) return Collections.emptyList();
                String pkg = ctx.getPackageName();
                if (pkg == null || pkg.isEmpty()) return Collections.emptyList();
                List<ApplicationExitInfo> infos = am.getHistoricalProcessExitReasons(pkg, 0, 5);
                if (infos == null || infos.isEmpty()) return Collections.emptyList();
                long nowMs = System.currentTimeMillis();
                List<String> out = new ArrayList<>();
                for (ApplicationExitInfo info : infos) {
                    if (info == null) continue;
                    String age = formatRelativeAge(nowMs, info.getTimestamp());
                    String proc = sanitizeProcessSuffix(pkg, info.getProcessName());
                    String reason = reasonName(info.getReason());
                    long pssMb = Math.max(0L, info.getPss() / 1024L);
                    StringBuilder sb = new StringBuilder();
                    sb.append(age).append(" proc=").append(proc)
                            .append(" reason=").append(reason)
                            .append(" status=").append(info.getStatus())
                            .append(" pss=").append(pssMb).append("MB");
                    String desc = GboardAnonymousLogSanitizer.sanitizeLine(info.getDescription());
                    if (!desc.isEmpty()) {
                        sb.append(" desc=").append(capLen(desc, 72));
                    }
                    out.add(capLen(sb.toString(), 140));
                }
                return out;
            } catch (Throwable ignored) {
                return Collections.emptyList();
            }
        }

        private static String reasonName(int reason) {
            switch (reason) {
                case ApplicationExitInfo.REASON_ANR: return "ANR";
                case ApplicationExitInfo.REASON_CRASH: return "CRASH";
                case ApplicationExitInfo.REASON_CRASH_NATIVE: return "CRASH_NATIVE";
                case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE: return "EXCESSIVE_RESOURCE";
                case ApplicationExitInfo.REASON_EXIT_SELF: return "EXIT_SELF";
                case ApplicationExitInfo.REASON_FREEZER: return "FREEZER";
                case ApplicationExitInfo.REASON_INITIALIZATION_FAILURE: return "INIT_FAILURE";
                case ApplicationExitInfo.REASON_LOW_MEMORY: return "LOW_MEMORY";
                case ApplicationExitInfo.REASON_OTHER: return "OTHER";
                case ApplicationExitInfo.REASON_PERMISSION_CHANGE: return "PERMISSION_CHANGE";
                case ApplicationExitInfo.REASON_SIGNALED: return "SIGNALED";
                case ApplicationExitInfo.REASON_USER_REQUESTED: return "USER_REQUESTED";
                case ApplicationExitInfo.REASON_USER_STOPPED: return "USER_STOPPED";
                default: return "CODE_" + reason;
            }
        }
    }

    private static List<String> collectFeatureSummaryLines(Context ctx) {
        if (ctx == null) return Collections.emptyList();
        List<String> lines = new ArrayList<>();

        int markerCount = countInstalledFeatureMarkers(ctx);
        lines.add("markers=" + markerCount + " detailedMenu=" + GboardPatchesSettings.readDetailedMenuEnabled(ctx));

        try {
            SharedPreferences wt = GboardAiWritingToolsSettings.preferences(ctx);
            boolean wtOn = GboardAiWritingToolsSettings.readEnabled(wt);
            boolean wtAll = wtOn && GboardAiWritingToolsSettings.readAllKeyboardsEnabled(wt);
            String wtBackend = safeEnum(GboardAiWritingToolsSettings.readBackendType(wt), GboardAiWritingToolsSettings.DEFAULT_BACKEND_TYPE);
            lines.add("writing_tools: on=" + wtOn + " allKbd=" + wtAll + " backend=" + wtBackend);
        } catch (Throwable ignored) { }

        try {
            lines.add("live_themes: on=" + GboardRamblerKeyboardPrefs.readLiveThemesEnabled(ctx)
                    + " preset=" + safeEnum(GboardRamblerKeyboardPrefs.readLiveThemePreset(ctx), "default")
                    + " scene=" + safeEnum(GboardRamblerKeyboardPrefs.readLiveThemeScene(ctx), "none")
                    + " surface=" + safeEnum(GboardRamblerKeyboardPrefs.readLiveThemeSurface(ctx), "default")
                    + " opacity=" + GboardRamblerKeyboardPrefs.readLiveThemeKeyOpacity(ctx)
                    + " tap=" + safeEnum(GboardRamblerKeyboardPrefs.readLiveThemeTapEffect(ctx), "none")
                    + " accent=" + safeEnum(GboardRamblerKeyboardPrefs.readLiveThemeAccent(ctx), "auto")
                    + " buddy=" + safeEnum(GboardRamblerKeyboardPrefs.readLiveThemeBuddy(ctx), "none")
                    + " sound=" + safeEnum(GboardRamblerKeyboardPrefs.readLiveThemeSoundPack(ctx), "none")
                    + " haptic=" + safeEnum(GboardRamblerKeyboardPrefs.readLiveThemeHapticProfile(ctx), "none"));
        } catch (Throwable ignored) { }

        try {
            SharedPreferences patchesPrefs = GboardPatchesSettings.preferencesOrNull(ctx);
            boolean frosted = patchesPrefs != null && GboardFrostedGlassSettings.readEnabled(patchesPrefs);
            GboardRoundedKeyboardConfig roundedCfg = patchesPrefs != null
                    ? GboardRoundedKeyboardSettings.readSnapshot(patchesPrefs)
                    : GboardRoundedKeyboardConfig.defaults();
            boolean customTheme = patchesPrefs != null && readBoolSafe(patchesPrefs, CUSTOM_THEME_ENABLED_KEY, false);
            boolean spacebarLogo = patchesPrefs != null && GboardSpacebarLogoSettings.readEnabled(patchesPrefs);
            lines.add("appearance: amoled=" + GboardRamblerKeyboardPrefs.readAmoledDarkKeyboardEnabled(ctx)
                    + " frosted=" + frosted
                    + " rounded=" + roundedCfg.isEnabled()
                    + " customTheme=" + customTheme
                    + " spacebarLogo=" + spacebarLogo);
        } catch (Throwable ignored) { }

        try {
            SharedPreferences rp = GboardRamblerKeyboardPrefs.preferencesOrNull(ctx);
            SharedPreferences patchesPrefs = GboardPatchesSettings.preferencesOrNull(ctx);
            boolean scriptFix = rp == null || readBoolSafe(rp, "pref_rambler_script_fix_enabled", true);
            boolean pureOnMixed = rp != null && readBoolSafe(rp, "pref_rambler_pure_bangla_on_mixed", false);
            boolean bnDigits = rp == null || readBoolSafe(rp, "pref_rambler_bangla_digits_enabled", true);
            boolean itn = rp == null || readBoolSafe(rp, "pref_rambler_bangla_itn_enabled", true);
            boolean autoPunct = rp == null || readBoolSafe(rp, "pref_rambler_auto_punctuation_enabled", true);
            String autoPunctMode = rp == null ? "smart" : safeEnum(readStringSafe(rp, "pref_rambler_auto_punctuation_mode", "smart"), "smart");
            String voiceMode = resolveVoiceModeDiagnostic(rp, patchesPrefs);
            String btMode = safeEnum(GboardRamblerKeyboardPrefs.readBluetoothAudioMode(ctx), "phone_mic");
            boolean orbOn = GboardRamblerKeyboardPrefs.readFloatingVoiceToolbarEnabled(ctx);
            boolean orbShrunk = GboardRamblerKeyboardPrefs.readFloatingToolbarShrunk(ctx);
            String orbOrient = safeEnum(GboardRamblerKeyboardPrefs.readFloatingToolbarOrientation(ctx), "vertical");
            String waveform = safeEnum(GboardRamblerKeyboardPrefs.readWaveformBadge(ctx), "default");
            boolean avroPreview = GboardRamblerKeyboardPrefs.readAvroLivePreviewEnabled(ctx);
            boolean akkhorZwnj = GboardRamblerKeyboardPrefs.readAkkhorZwnjKeyEnabled(ctx);
            lines.add("voice_bangla: scriptFix=" + scriptFix + " pureMixed=" + pureOnMixed
                    + " bnDigits=" + bnDigits + " itn=" + itn
                    + " autoPunct=" + autoPunct + "/" + autoPunctMode
                    + " voiceMode=" + voiceMode + " bt=" + btMode
                    + " orb=" + orbOn + (orbShrunk ? "/shrunk" : "/" + orbOrient)
                    + " wave=" + waveform + " avroPreview=" + avroPreview + " akkhorZwnj=" + akkhorZwnj);
        } catch (Throwable ignored) { }

        try {
            boolean rowSwipe = GboardRamblerKeyboardPrefs.readRowSwipeUndoEnabled(ctx);
            String rowSwipeMode = safeEnum(GboardRamblerKeyboardPrefs.readRowSwipeUndoMode(ctx), "undo_redo");
            boolean spaceSwipe = GboardRamblerKeyboardPrefs.readSpacebarSwipeLanguageEnabled(ctx);
            boolean perAppOn = GboardRamblerKeyboardPrefs.readPerAppAutocorrectEnabled(ctx);
            String perAppMode = safeEnum(GboardRamblerKeyboardPrefs.readPerAppAutocorrectMode(ctx), "disable_selected");
            int perAppPkgCount = GboardRamblerKeyboardPrefs.readPerAppAutocorrectPackages(ctx).size();
            SharedPreferences clipLimitPrefs = GboardPatchesSettings.isUserUnlocked(ctx)
                    ? GboardClipboardContentLimitSettings.preferences(ctx) : null;
            boolean clipUnlimited = clipLimitPrefs != null && GboardClipboardContentLimitSettings.readUnlimited(clipLimitPrefs);
            int clipMax = clipLimitPrefs != null
                    ? GboardClipboardContentLimitSettings.readMaxCharacters(clipLimitPrefs)
                    : GboardClipboardContentLimitSettings.DEFAULT_MAX_CHARACTERS;
            lines.add("typing_tools: rowSwipe=" + rowSwipe + "/" + rowSwipeMode
                    + " spaceSwipeLang=" + spaceSwipe
                    + " perAppAc=" + perAppOn + "/" + perAppMode
                    + " perAppPkgCount=" + perAppPkgCount
                    + " clipLimit=" + (clipUnlimited ? "unlimited" : Integer.toString(clipMax)));
        } catch (Throwable ignored) { }

        return lines;
    }

    private static int countInstalledFeatureMarkers(Context ctx) {
        int count = 0;
        for (String marker : ALLOWLISTED_FEATURE_MARKERS) {
            if (GboardPatchesFeatureAvailability.hasFeature(ctx, marker)) count++;
        }
        return count;
    }

    private static final class SubtypeInfo {
        final String modeLabel;
        final String subtypesSummary;
        SubtypeInfo(String modeLabel, String subtypesSummary) {
            this.modeLabel = modeLabel;
            this.subtypesSummary = subtypesSummary;
        }
    }

    private static SubtypeInfo readSubtypeInfo(Context ctx) {
        if (ctx == null) return new SubtypeInfo(null, "");
        try {
            InputMethodManager imm = ctx.getSystemService(InputMethodManager.class);
            if (imm == null) return new SubtypeInfo(null, "");
            InputMethodSubtype current = imm.getCurrentInputMethodSubtype();
            String modeLabel = mapKeyboardModeLabel(current);
            LinkedHashSet<String> tags = new LinkedHashSet<>();
            addSubtypeTag(tags, current);
            List<InputMethodSubtype> enabled = imm.getEnabledInputMethodSubtypeList(null, true);
            if (enabled != null) {
                for (InputMethodSubtype st : enabled) {
                    addSubtypeTag(tags, st);
                    if (tags.size() >= 8) break;
                }
            }
            return new SubtypeInfo(modeLabel, String.join(", ", tags));
        } catch (Throwable ignored) {
            return new SubtypeInfo(null, "");
        }
    }

    @SuppressWarnings("deprecation")
    private static void addSubtypeTag(Set<String> out, InputMethodSubtype subtype) {
        if (subtype == null) return;
        String tag = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N ? subtype.getLanguageTag() : "";
        if (tag == null || tag.isEmpty()) tag = subtype.getLocale();
        if (tag == null) return;
        String normalized = tag.trim().replace('_', '-');
        if (SAFE_LOCALE_TAG.matcher(normalized).matches()) out.add(normalized);
    }

    @SuppressWarnings("deprecation")
    private static String mapKeyboardModeLabel(InputMethodSubtype subtype) {
        if (subtype == null) return null;
        String tag = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N ? subtype.getLanguageTag() : "";
        if (tag == null || tag.isEmpty()) tag = subtype.getLocale();
        if (tag == null) return null;
        String lower = tag.trim().replace('_', '-').toLowerCase(Locale.ROOT);
        if (lower.startsWith("bn-xu")) {
            return "\u09ac\u09be\u0982\u09b2\u09be (\u09ac\u09be\u0982\u09b2\u09be\u09a6\u09c7\u09b6) \u00b7 abc \u2192 \u09ac\u09be\u0982\u09b2\u09be (Mixed Bangla + English mode)";
        }
        if (lower.startsWith("bn-bd") || lower.startsWith("bn-in") || "bn".equals(lower)) {
            return "\u09ac\u09be\u0982\u09b2\u09be (\u09ac\u09be\u0982\u09b2\u09be\u09a6\u09c7\u09b6) \u00b7 \u09ac\u09be\u0982\u09b2\u09be (Pure Bangla mode)";
        }
        if (lower.startsWith("en")) {
            return "English (US) \u00b7 QWERTY (Untouched bypass)";
        }
        return null;
    }

    private static List<String> prioritizeVoiceLines(List<String> lines) {
        if (lines.isEmpty()) return lines;
        List<String> focused = new ArrayList<>();
        for (String line : lines) {
            if (isVoiceFocusedLine(line)) focused.add(line);
        }
        return focused.isEmpty() ? lines : focused;
    }

    private static boolean isVoiceFocusedLine(String line) {
        for (String token : VOICE_FOCUS_TOKENS) {
            if (line.contains(token)) return true;
        }
        return false;
    }

    private static String formatRamblerVersion() {
        String v = BuildConfig.PATCH_VERSION;
        if (v == null || v.trim().isEmpty()) return "unknown";
        String trimmed = v.trim();
        return trimmed.startsWith("v") ? trimmed : "v" + trimmed;
    }

    @SuppressWarnings("deprecation")
    private static String readGboardVersion(Context ctx, String pkg) {
        if (ctx == null || pkg == null || pkg.isEmpty()) return "unknown";
        try {
            PackageManager pm = ctx.getPackageManager();
            if (pm == null) return "unknown";
            PackageInfo info = pm.getPackageInfo(pkg, 0);
            if (info == null) return "unknown";
            String name = safeEnum(info.versionName, "unknown");
            long code = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? info.getLongVersionCode() : info.versionCode;
            return name + " (" + code + ")";
        } catch (Throwable ignored) {
            return "unknown";
        }
    }

    static String classifyPackageChannel(String pkg) {
        if ("com.aidev2024.ramblerbangla".equals(pkg)) return "rambler-bangla";
        if ("com.aidev2024.ramblerbangla.dev".equals(pkg)) return "rambler-bangla-dev";
        if ("com.google.android.inputmethod.latin".equals(pkg)) return "stock-gboard";
        return "custom-renamed";
    }

    @SuppressWarnings("deprecation")
    private static boolean isOfficialSignedBuild(Context ctx, String pkg) {
        if (ctx == null || pkg == null || pkg.isEmpty()) return false;
        try {
            PackageManager pm = ctx.getPackageManager();
            if (pm == null) return false;
            Signature[] sigs = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageInfo info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES);
                SigningInfo si = info == null ? null : info.signingInfo;
                if (si != null) {
                    sigs = si.hasMultipleSigners() ? si.getApkContentsSigners() : si.getSigningCertificateHistory();
                }
            } else {
                PackageInfo info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
                sigs = info == null ? null : info.signatures;
            }
            if (sigs == null || sigs.length == 0) return false;
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (Signature sig : sigs) {
                if (sig == null) continue;
                String hex = toHex(md.digest(sig.toByteArray()));
                if (OFFICIAL_CERT_SHA256.equalsIgnoreCase(hex)) return true;
                md.reset();
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String readPrimaryAbi() {
        String[] abis = Build.SUPPORTED_ABIS;
        if (abis != null && abis.length > 0 && abis[0] != null && !abis[0].trim().isEmpty()) {
            return safeEnum(abis[0], "unknown");
        }
        return "unknown";
    }

    @SuppressWarnings("deprecation")
    private static String readUiSummary(Context ctx) {
        if (ctx == null || ctx.getResources() == null) return "unknown";
        Configuration cfg = ctx.getResources().getConfiguration();
        if (cfg == null) return "unknown";
        boolean night = (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int sw = cfg.smallestScreenWidthDp;
        Locale loc = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && cfg.getLocales() != null && !cfg.getLocales().isEmpty()) {
            loc = cfg.getLocales().get(0);
        } else {
            loc = cfg.locale;
        }
        String lang = loc == null ? "unknown" : safeEnum(loc.getLanguage(), "unknown");
        return "night=" + night + ", sw=" + sw + "dp, locale=" + lang;
    }

    private static String formatRelativeAge(long nowMs, long tsMs) {
        if (tsMs <= 0L || tsMs > nowMs) return "0m_ago";
        long sec = (nowMs - tsMs) / 1000L;
        if (sec < 60L) return sec + "s_ago";
        long min = sec / 60L;
        if (min < 60L) return min + "m_ago";
        long hr = min / 60L;
        if (hr < 48L) return hr + "h_ago";
        return (hr / 24L) + "d_ago";
    }

    private static String sanitizeProcessSuffix(String pkg, String procName) {
        if (procName == null || procName.trim().isEmpty()) return "main";
        String trimmed = procName.trim();
        if (trimmed.equals(pkg)) return "main";
        if (trimmed.startsWith(pkg + ":")) {
            return ":" + safeEnum(trimmed.substring(pkg.length() + 1), "sub");
        }
        int colon = trimmed.indexOf(':');
        if (colon >= 0 && colon + 1 < trimmed.length()) {
            return ":" + safeEnum(trimmed.substring(colon + 1), "sub");
        }
        return "main";
    }

    private static Context safeAppContext(Context ctx) {
        if (ctx == null) return null;
        try {
            Context app = ctx.getApplicationContext();
            return app != null ? app : ctx;
        } catch (Throwable ignored) {
            return ctx;
        }
    }

    private static String safePackageName(Context ctx) {
        if (ctx == null) return "";
        try {
            String pkg = ctx.getPackageName();
            return pkg == null ? "" : pkg;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String resolveVoiceModeDiagnostic(SharedPreferences ramblerPrefs, SharedPreferences patchesPrefs) {
        if (ramblerPrefs != null && ramblerPrefs.contains("pref_rambler_voice_typing_mode")) {
            return safeEnum(readStringSafe(ramblerPrefs, "pref_rambler_voice_typing_mode", "rambler_plus"), "rambler_plus");
        }
        if (patchesPrefs != null) {
            if (patchesPrefs.contains("pref_advanced_voice_typing_enabled")) {
                if (!readBoolSafe(patchesPrefs, "pref_advanced_voice_typing_enabled", true)) return "standard";
            } else if (patchesPrefs.contains("gbpatches_advanced_voice_enabled")
                    && !readBoolSafe(patchesPrefs, "gbpatches_advanced_voice_enabled", true)) {
                return "standard";
            }
        }
        return "rambler_plus";
    }

    private static boolean readBoolSafe(SharedPreferences p, String key, boolean def) {
        try { return p.getBoolean(key, def); } catch (Throwable ignored) { return def; }
    }

    private static String readStringSafe(SharedPreferences p, String key, String def) {
        try { String v = p.getString(key, def); return v == null ? def : v; } catch (Throwable ignored) { return def; }
    }

    private static String safeEnum(String raw, String fallback) {
        if (raw == null) return fallback;
        String cleaned = SAFE_ENUM_CHARS.matcher(raw.trim()).replaceAll("");
        if (cleaned.isEmpty()) return fallback;
        return cleaned.length() > 32 ? cleaned.substring(0, 32) : cleaned;
    }

    private static String capLen(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, Math.max(0, max - 3)) + "...";
    }

    private static String nonNull(String s) {
        return s == null ? "" : s;
    }

    private static List<String> immutableCopy(List<String> src) {
        return src == null || src.isEmpty()
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(src));
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format(Locale.ROOT, "%02x", b & 0xff));
        return sb.toString();
    }
}
