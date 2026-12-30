package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.content.Context;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.crimera.logging.LogExporter;
import app.morphe.extension.crimera.settings.SettingsActionHandler;
import app.morphe.extension.crimera.settings.SettingsNode;
import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

/**
 * Exports a sanitized bug report bundling device/APK/patch metadata, non-sensitive active settings,
 * captured server error logs, and recent sanitized crash logs.
 */
public final class BugReportExporter implements SettingsActionHandler {
    private static final int MAX_CRASH_FILES_INCLUDED = 3;
    private static final int MAX_CHARS_PER_CRASH = 32 * 1024;
    private static final String[] SENSITIVE_ID_FRAGMENTS = {
            "key",
            "secret",
            "token",
            "password",
            "uri",
            "path",
            "whitelist",
            "filter_rules",
            "custom_providers",
    };

    private static final LogExporter EXPORTER = new LogExporter(
            "X Enhanced sanitized bug report",
            "piko-bug-report.txt",
            "(No diagnostics were captured.)"
    );

    @Override
    public void run(Activity activity) {
        if (activity == null) return;
        Context appContext = activity.getApplicationContext();
        if (appContext == null) appContext = activity;
        final Context exportContext = appContext;

        List<String> serverLogs = NewXLogger.snapshotCapturedLogs();
        List<String> activeSettings = collectSafeSettingsSummary();
        Thread worker = new Thread(
                () -> export(activity, exportContext, activeSettings, serverLogs),
                "piko-newx-bug-report-export"
        );
        worker.setDaemon(true);
        worker.start();
    }

    private static void export(
            Activity activity,
            Context context,
            List<String> activeSettings,
            List<String> serverLogs
    ) {
        try {
            List<String> crashLogs = collectRecentCrashLogs(context);
            String report = formatBugReport(
                    NewXCrashHandler.collectDeviceInfo(),
                    NewXCrashHandler.collectAppInfo(context),
                    activeSettings,
                    serverLogs,
                    crashLogs
            );
            EXPORTER.write(context, Collections.singletonList(report));
            showToast(activity, "piko_newx_export_bug_report_saved",
                    "Sanitized bug report saved to Download/piko-bug-report.txt");
        } catch (Exception exception) {
            NewXLogger.printException(() -> "Failed to export sanitized NewX bug report", exception);
            showToast(activity, "piko_newx_export_bug_report_failed",
                    "Could not save sanitized bug report");
        }
    }

    static String formatBugReport(
            String deviceInfo,
            String appInfo,
            List<String> activeSettings,
            List<String> serverLogs,
            List<String> crashLogs
    ) {
        StringBuilder builder = new StringBuilder();
        builder.append("=== Device Info ===\n");
        builder.append(deviceInfo != null ? deviceInfo : "Unavailable").append("\n\n");

        builder.append("=== App & Patch Info ===\n");
        builder.append(appInfo != null ? appInfo : "Unavailable").append("\n\n");

        builder.append("=== Active Settings (Non-Sensitive) ===\n");
        if (activeSettings == null || activeSettings.isEmpty()) {
            builder.append("(None)\n");
        } else {
            for (String line : activeSettings) {
                builder.append(line).append('\n');
            }
        }
        builder.append('\n');

        builder.append("=== Server Error Logs ===\n");
        if (serverLogs == null || serverLogs.isEmpty()) {
            builder.append("(No server errors captured.)\n");
        } else {
            for (String entry : serverLogs) {
                builder.append(entry).append('\n');
            }
        }
        builder.append('\n');

        builder.append("=== Recent Crash Logs ===\n");
        if (crashLogs == null || crashLogs.isEmpty()) {
            builder.append("(No crash logs saved.)\n");
        } else {
            for (int index = 0; index < crashLogs.size(); index++) {
                if (index > 0) builder.append("\n---\n");
                builder.append(crashLogs.get(index)).append('\n');
            }
        }
        return NewXCrashHandler.sanitize(builder.toString());
    }

    static boolean isSensitiveSettingId(String id) {
        if (id == null || id.isEmpty()) return true;
        String lower = id.toLowerCase(Locale.ROOT);
        for (String fragment : SENSITIVE_ID_FRAGMENTS) {
            if (lower.contains(fragment)) return true;
        }
        return false;
    }

    private static List<String> collectSafeSettingsSummary() {
        List<String> summary = new ArrayList<>();
        try {
            for (SettingsNode.Category category : SettingsRegistry.catalog()) {
                collectSafeGroupSettings(category, summary);
            }
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read settings summary for bug report", exception);
        }
        Collections.sort(summary);
        return summary;
    }

    private static void collectSafeGroupSettings(SettingsNode.Group group, List<String> out) {
        if (group == null || group.children == null) return;
        for (SettingsNode child : group.children) {
            if (child instanceof SettingsNode.Group nested) {
                collectSafeGroupSettings(nested, out);
                continue;
            }
            if (isSensitiveSettingId(child.id)) continue;

            if (child instanceof SettingsNode.TextInput textInput) {
                Object value = textInput.setting != null ? textInput.setting.get() : null;
                boolean configured = value != null && !String.valueOf(value).trim().isEmpty();
                out.add(child.id + " = " + (configured ? "[configured]" : "[empty]"));
            } else if (child instanceof SettingsNode.Toggle toggle) {
                Object value = toggle.setting != null ? toggle.setting.get() : null;
                out.add(child.id + " = " + value);
            } else if (child instanceof SettingsNode.SingleChoice choice) {
                Object value = choice.setting != null ? choice.setting.get() : null;
                out.add(child.id + " = " + value);
            } else if (child instanceof SettingsNode.MultiChoice multi) {
                Object value = multi.setting != null ? multi.setting.get() : null;
                out.add(child.id + " = " + value);
            }
        }
    }

    private static List<String> collectRecentCrashLogs(Context context) {
        List<File> files = NewXCrashHandler.listCrashFiles(context);
        if (files.isEmpty()) return Collections.emptyList();
        int count = Math.min(files.size(), MAX_CRASH_FILES_INCLUDED);
        List<String> logs = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            File file = files.get(index);
            String body = NewXCrashHandler.readSanitizedBounded(file, MAX_CHARS_PER_CRASH);
            if (body != null && !body.isEmpty()) {
                logs.add("[" + file.getName() + "]\n" + body);
            }
        }
        return logs;
    }

    private static void showToast(Activity activity, String resourceName, String fallback) {
        String message = strOrFallback(resourceName, fallback);
        activity.runOnUiThread(() -> Utils.showToastShort(message));
    }

    private static String strOrFallback(String key, String fallback) {
        try {
            String value = StringRef.str(key);
            if (value != null && !value.isEmpty() && !value.equals(key)) return value;
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }
}
