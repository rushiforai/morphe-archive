package dev.jason.gboardpatches.extension.advisor;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;

import java.util.List;

import dev.jason.gboardpatches.extension.BuildConfig;

/**
 * Formats a PII-free report for bug reports.
 *
 * <p>Only package version metadata, device capability flags, installed feature marker keys, and
 * rule identifiers are emitted. Preference values, typed text, clipboard items, learned words,
 * and file paths never enter the report.</p>
 */
public final class GboardPatchAdvisorReportExporter {
    private GboardPatchAdvisorReportExporter() {
    }

    public static String export(Context context,
            GboardPatchAdvisorSnapshot snapshot,
            List<PatchAdvisorFinding> findings) {
        String versionName = "unknown";
        long versionCode = 0L;
        String packageName = context == null ? "unknown" : context.getPackageName();
        if (context != null) {
            try {
                PackageInfo info = context.getPackageManager().getPackageInfo(packageName, 0);
                versionName = info.versionName == null ? "unknown" : info.versionName;
                versionCode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                        ? info.getLongVersionCode() : info.versionCode;
            } catch (Throwable ignored) {
                // Version metadata is optional; the report still remains useful.
            }
        }
        return render(packageName, versionName, versionCode,
                BuildConfig.PATCH_VERSION, snapshot, findings);
    }

    static String render(String packageName,
            String versionName,
            long versionCode,
            String extensionVersion,
            GboardPatchAdvisorSnapshot snapshot,
            List<PatchAdvisorFinding> findings) {
        StringBuilder report = new StringBuilder();
        report.append("# Gboard Patches advisor report\n\n");
        report.append("Gboard package: ").append(safe(packageName)).append('\n');
        report.append("Gboard version: ").append(safe(versionName))
                .append(" (").append(versionCode).append(")\n");
        report.append("Extension version: ").append(safe(extensionVersion)).append('\n');
        if (snapshot != null) {
            report.append("Android API: ").append(snapshot.getSdkInt()).append('\n');
            report.append("Cross-window blur: ")
                    .append(snapshot.isCrossWindowBlurEnabled() ? "yes" : "no").append('\n');
            report.append("RTL layout: ")
                    .append(snapshot.isRtlLayout() ? "yes" : "no").append('\n');
            report.append("Power save mode: ")
                    .append(snapshot.isPowerSaveMode() ? "yes" : "no").append('\n');
            report.append("\n## Installed feature markers\n\n");
            if (snapshot.sortedInstalledMarkers().isEmpty()) {
                report.append("- none\n");
            } else {
                for (String marker : snapshot.sortedInstalledMarkers()) {
                    report.append("- ").append(marker).append('\n');
                }
            }
        }

        report.append("\n## Findings\n\n");
        if (findings == null || findings.isEmpty()) {
            report.append("- none\n");
        } else {
            for (PatchAdvisorFinding finding : findings) {
                PatchAdvisorRule rule = finding.getRule();
                report.append("- [").append(rule.getSeverity()).append("] ")
                        .append(rule.getId())
                        .append(" (").append(rule.getKind()).append(")");
                if (rule.getTargetFeatureId() != null) {
                    report.append(" target=").append(rule.getTargetFeatureId());
                }
                if (finding.isDismissed()) {
                    report.append(" dismissed");
                }
                if (finding.isRepatchRequired()) {
                    report.append(" repatch");
                }
                report.append('\n');
            }
        }
        return report.toString();
    }

    private static String safe(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "unknown";
        }
        return value.replace('\n', ' ').replace('\r', ' ');
    }
}
