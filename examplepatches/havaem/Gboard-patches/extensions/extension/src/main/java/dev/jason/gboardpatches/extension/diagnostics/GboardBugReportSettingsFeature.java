package dev.jason.gboardpatches.extension.diagnostics;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import dev.jason.gboardpatches.extension.BuildConfig;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.GboardExportFileNames;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Saves versions, device, enabled patches, settings and recent logs as one text file. */
public final class GboardBugReportSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private static final String FEATURE_PREFIX = "dev.jason.gboardpatches.feature.";
    private static final int LOG_LINES = 3000;
    private static final int MAX_LOG_CHARS = 1_500_000;
    private final Context context;

    public GboardBugReportSettingsFeature(Context context) {
        this.context = context;
    }

    @Override public String getEntryTitle() {
        return text(R.string.gboard_patches_bug_report_title);
    }

    @Override public String getEntrySummary() {
        return text(R.string.gboard_patches_bug_report_summary);
    }

    @Override public boolean isAvailable(Context host) {
        return true;
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
        rows.add(new GboardPatchesSettingsContract.InfoRow(
                text(R.string.gboard_patches_bug_report_contents_title),
                text(R.string.gboard_patches_bug_report_contents_summary), true));
        rows.add(new GboardPatchesSettingsContract.ActionRow(
                text(R.string.gboard_patches_bug_report_save), "", true, () -> save(host)));
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                getEntrySummary(), List.of(),
                List.of(new GboardPatchesSettingsContract.Section(null, rows)),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    /** Reading the log can take a moment, so the report is built off the UI thread. */
    private void save(GboardPatchesSettingsContract.FeatureHost host) {
        Context appContext = host.getContext().getApplicationContext();
        new Thread(() -> {
            String report;
            try {
                report = build(appContext);
            } catch (Throwable failure) {
                Log.w(TAG, "Failed to build bug report", failure);
                GboardPatchesSettingsContract.showMessage(host,
                        text(R.string.gboard_patches_bug_report_failed));
                return;
            }
            GboardPatchesSettingsContract.createTextDocument(host,
                    GboardExportFileNames.timestamped("gboard-patches-bug-report.txt"),
                    "text/plain", report,
                    () -> GboardPatchesSettingsContract.showMessage(host,
                            text(R.string.gboard_patches_bug_report_saved)));
        }, "GboardBugReport").start();
    }

    static String build(Context context) {
        StringBuilder out = new StringBuilder();
        out.append("# Gboard Patches bug report\n\n");
        line(out, "Patches", BuildConfig.PATCH_VERSION);
        PackageManager packageManager = context.getPackageManager();
        try {
            PackageInfo info = packageManager.getPackageInfo(context.getPackageName(), 0);
            @SuppressWarnings("deprecation")
            long code = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? info.getLongVersionCode() : info.versionCode;
            line(out, "Gboard", info.versionName + " (" + code + ")");
        } catch (PackageManager.NameNotFoundException failure) {
            line(out, "Gboard", "unknown");
        }
        line(out, "Package", context.getPackageName());
        line(out, "Android", Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")");
        line(out, "Device", Build.MANUFACTURER + " " + Build.MODEL);
        line(out, "ABI", String.join(", ", Build.SUPPORTED_ABIS));
        line(out, "Locale", Locale.getDefault().toLanguageTag());

        out.append("\n## Patched features\n");
        try {
            ApplicationInfo application = packageManager.getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA);
            Bundle metaData = application.metaData;
            List<String> features = new ArrayList<>();
            if (metaData != null) {
                for (String key : metaData.keySet()) {
                    if (key.startsWith(FEATURE_PREFIX) && metaData.getBoolean(key, false)) {
                        features.add(key.substring(FEATURE_PREFIX.length()));
                    }
                }
            }
            features.sort(null);
            for (String feature : features) out.append("- ").append(feature).append('\n');
        } catch (PackageManager.NameNotFoundException failure) {
            out.append("unavailable\n");
        }

        out.append("\n## Settings\n");
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) {
            out.append("unavailable (device locked?)\n");
        } else {
            for (Map.Entry<String, ?> entry : new TreeMap<>(preferences.getAll()).entrySet()) {
                out.append(entry.getKey()).append(" = ")
                        .append(redacted(entry.getValue())).append('\n');
            }
        }

        out.append("\n## Log\n");
        out.append(readLog());
        return out.toString();
    }

    /** Text settings can hold shortcuts, scripts or addresses, so only their size is kept. */
    static String redacted(Object value) {
        if (value instanceof Boolean || value instanceof Number) return String.valueOf(value);
        if (value instanceof String text) return "<text, " + text.length() + " chars>";
        if (value instanceof java.util.Set<?> set) return "<set, " + set.size() + " items>";
        return value == null ? "null" : "<" + value.getClass().getSimpleName() + ">";
    }

    /** An app can read only its own log lines, so this is Gboard's log and nothing else. */
    private static String readLog() {
        Process process = null;
        try {
            process = new ProcessBuilder("logcat", "-d", "-v", "threadtime",
                    "-t", String.valueOf(LOG_LINES)).redirectErrorStream(true).start();
            StringBuilder log = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (log.length() + line.length() > MAX_LOG_CHARS) {
                        log.append("[log truncated]\n");
                        break;
                    }
                    log.append(line).append('\n');
                }
            }
            return log.toString();
        } catch (Throwable failure) {
            return "unavailable: " + failure + "\n";
        } finally {
            if (process != null) process.destroy();
        }
    }

    private static void line(StringBuilder out, String name, String value) {
        out.append(name).append(": ").append(value).append('\n');
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
