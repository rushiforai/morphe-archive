package app.morphe.extension.shared.patches.library;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Material 3 dialog for Library Power v1 (Smart Local Filters, Date-Drift Dry-Run, Manifest v1 Export).
 */
public final class LibraryPowerScreen {

    private static final int MAX_PREVIEW_DRIFT_EXAMPLES = 5;
    private static final String OFF_VIEWS_MSG = "Off — stock Google Photos library. Enable Library Power above to run a read-only local scan.";
    private static final String OFF_DRIFT_MSG = "Enable Library Power above to preview >24h filename & Takeout capture-date drift (read-only).";
    private static final String SCANNING_MSG = "Scanning local MediaStore & read-only Photos ledger...";

    private LibraryPowerScreen() {}

    public static void showLibraryPowerDialog(Activity activity, Theme theme, Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Theme t = theme != null ? theme : Theme.get(activity);
        float d = activity.getResources().getDisplayMetrics().density;

        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, 440);
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 20));
        scroll.addView(layout);

        AtomicBoolean dismissed = new AtomicBoolean(false);
        AtomicBoolean scanning = new AtomicBoolean(false);
        AtomicBoolean exporting = new AtomicBoolean(false);
        AtomicReference<LibraryPowerManager.ScanResult> scanRef = new AtomicReference<>(null);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler mainHandler = new Handler(Looper.getMainLooper());

        boolean initiallyEnabled = LibraryPowerManager.isEnabled(activity);
        Switch swMaster = MorpheUiPrimitives.addSwitchRow(activity, layout, d, t,
                "Enable Library Power", LibraryPowerManager.getSummary(activity), initiallyEnabled, 6, null);

        TextView tvViewsBody = MorpheUiPrimitives.addInfoCard(activity, layout, d, t,
                "Smart Library Views", initiallyEnabled ? SCANNING_MSG : OFF_VIEWS_MSG);
        TextView tvDriftBody = MorpheUiPrimitives.addInfoCard(activity, layout, d, t,
                "Date-Restore Preview (Dry-Run)", initiallyEnabled ? SCANNING_MSG : OFF_DRIFT_MSG);

        LinearLayout manifestCard = MorpheUiPrimitives.addSurfaceCard(activity, layout, d, t, 12f, 13, 10);
        manifestCard.addView(MorpheUiPrimitives.mediumTv(activity, "Migration Manifest (v1)", 14f, t.primary));
        TextView tvManifestSub = MorpheUiPrimitives.bodyTv(activity,
                "Exports a read-only Immich/PhotoPrism-ready JSON manifest to app-private storage (files/morphe_exports/) and copies a summary to your clipboard.",
                12.2f, t.textPrimary);
        manifestCard.addView(tvManifestSub, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, MorpheUiPrimitives.dp(d, 4), 0, 0));

        TextView btnExportPill = MorpheUiPrimitives.pillButton(activity, d, t, "Export Manifest", true, null);
        btnExportPill.setEnabled(false);
        btnExportPill.setAlpha(0.45f);
        manifestCard.addView(btnExportPill, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, MorpheUiPrimitives.dp(d, 10), 0, 0));

        layout.addView(MorpheUiPrimitives.bodyTv(activity,
                "Read-only local analysis of Android MediaStore & Photos SQLite (Locked Folder excluded). Zero media files or cloud timestamps are modified.",
                11f, t.textSecondary));

        Runnable triggerScan = () -> {
            if (dismissed.get() || !LibraryPowerManager.isEnabled(activity) || !scanning.compareAndSet(false, true)) return;
            scanRef.set(null);
            btnExportPill.setEnabled(false);
            btnExportPill.setAlpha(0.55f);
            tvViewsBody.setText(SCANNING_MSG);
            tvDriftBody.setText(SCANNING_MSG);
            Context appCtx = activity.getApplicationContext();
            try {
                executor.execute(() -> {
                    LibraryPowerManager.ScanResult res = null;
                    try {
                        res = LibraryPowerManager.scanLocalLibrary(appCtx);
                    } finally {
                        final LibraryPowerManager.ScanResult finalRes = res;
                        mainHandler.post(() -> {
                            scanning.set(false);
                            if (dismissed.get() || activity.isFinishing() || activity.isDestroyed() || !LibraryPowerManager.isEnabled(activity)) return;
                            if (finalRes != null) {
                                scanRef.set(finalRes);
                                btnExportPill.setEnabled(true);
                                btnExportPill.setAlpha(1.0f);
                                tvViewsBody.setText(formatSmartViewsText(finalRes));
                                tvDriftBody.setText(formatDateDriftPreviewText(finalRes));
                            } else {
                                tvViewsBody.setText("Scan interrupted — tap Rescan to retry.");
                                tvDriftBody.setText("Scan interrupted — tap Rescan to retry.");
                            }
                        });
                    }
                });
            } catch (Throwable rejected) { scanning.set(false); }
        };

        TextView tvMasterSub = (TextView) swMaster.getTag();
        swMaster.setOnCheckedChangeListener((btn, checked) -> {
            LibraryPowerManager.setEnabled(activity, checked);
            if (tvMasterSub != null) tvMasterSub.setText(LibraryPowerManager.getSummary(activity));
            if (onUpdated != null) onUpdated.run();
            if (checked) {
                triggerScan.run();
            } else {
                scanRef.set(null);
                btnExportPill.setEnabled(false);
                btnExportPill.setAlpha(0.45f);
                tvViewsBody.setText(OFF_VIEWS_MSG);
                tvDriftBody.setText(OFF_DRIFT_MSG);
            }
        });

        btnExportPill.setOnClickListener(v -> {
            if (!LibraryPowerManager.isEnabled(activity)) { Toast.makeText(activity, "Enable Library Power first", Toast.LENGTH_SHORT).show(); return; }
            LibraryPowerManager.ScanResult cur = scanRef.get();
            if (cur == null) { Toast.makeText(activity, "Scan still in progress — please wait", Toast.LENGTH_SHORT).show(); return; }
            if (!exporting.compareAndSet(false, true)) return;
            btnExportPill.setText("Exporting...");
            btnExportPill.setAlpha(0.65f);
            Context appCtx = activity.getApplicationContext();
            try {
                executor.execute(() -> {
                    File exported = null;
                    try {
                        exported = LibraryPowerManager.saveManifestToPrivateDir(appCtx, cur.records);
                    } finally {
                        final File finalFile = exported;
                        mainHandler.post(() -> {
                            exporting.set(false);
                            if (dismissed.get() || activity.isFinishing() || activity.isDestroyed()) return;
                            btnExportPill.setText("Export Manifest");
                            btnExportPill.setAlpha(LibraryPowerManager.isEnabled(activity) ? 1.0f : 0.45f);
                            if (finalFile != null) {
                                String clipSummary = "GPhotos Ultimate Manifest v" + LibraryDateParser.MANIFEST_VERSION
                                        + " | items=" + cur.summary.totalItems
                                        + " | driftedDates=" + cur.summary.driftedDateCount
                                        + " | path=" + finalFile.getAbsolutePath();
                                MorpheUiPrimitives.copyToClipboard(activity, "GPhotos Ultimate Library Manifest", clipSummary, null);
                                tvManifestSub.setText("Saved: " + finalFile.getName() + "\nPath: " + finalFile.getAbsolutePath() + "\nSummary & path copied to clipboard.");
                                Toast.makeText(activity, "Manifest exported (" + cur.summary.totalItems + " items) & copied to clipboard", Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(activity, "Failed to save library manifest", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
            } catch (Throwable rejected) { exporting.set(false); btnExportPill.setText("Export Manifest"); }
        });

        Dialog dialog = MorpheUiPrimitives.createM3ActionDialog(activity, "Library Power", scroll, "Rescan", () -> {
            if (!LibraryPowerManager.isEnabled(activity)) Toast.makeText(activity, "Enable Library Power to scan", Toast.LENGTH_SHORT).show();
            showLibraryPowerDialog(activity, t, onUpdated);
        }, false);
        dialog.setOnDismissListener(dlg -> {
            dismissed.set(true);
            executor.shutdownNow();
        });
        dialog.show();
        if (initiallyEnabled) triggerScan.run();
    }

    private static String formatSmartViewsText(LibraryPowerManager.ScanResult r) {
        LibraryDateParser.LibrarySummary s = r.summary;
        StringBuilder sb = new StringBuilder()
                .append("Screenshots: ").append(s.screenshotCount).append(" (").append(LibraryDateParser.formatBytes(s.screenshotBytes)).append(")\n")
                .append("Messaging Media (WhatsApp/Telegram): ").append(s.messagingCount).append(" (").append(LibraryDateParser.formatBytes(s.messagingBytes)).append(")\n")
                .append("Large Videos (>50 MB): ").append(s.largeVideoCount).append(" (").append(LibraryDateParser.formatBytes(s.largeVideoBytes)).append(")\n")
                .append("Local-Only Unbacked-Up: ").append(s.localOnlyCount).append(" (").append(LibraryDateParser.formatBytes(s.localOnlyBytes)).append(")\n")
                .append("Total Local Library: ").append(s.totalItems).append(" items (").append(LibraryDateParser.formatBytes(s.totalBytes)).append(')');
        if (r.truncated) sb.append(" [newest ").append(LibraryPowerManager.MAX_SCAN_ITEMS).append("]");
        sb.append("\nCloud Ledger: ").append(r.cloudLedgerDb);
        if (r.warning != null && !r.warning.isEmpty()) sb.append("\nNote: ").append(r.warning);
        return sb.toString();
    }

    private static String formatDateDriftPreviewText(LibraryPowerManager.ScanResult r) {
        LibraryDateParser.LibrarySummary s = r.summary;
        if (s.driftedDateCount == 0) {
            return "0 items with >24h capture-date drift detected across " + s.totalItems + " scanned local items (filename & Takeout sidecar vs MediaStore DATE_TAKEN).";
        }
        StringBuilder sb = new StringBuilder().append(s.driftedDateCount)
                .append(s.driftedDateCount == 1 ? " item" : " items")
                .append(" with >24h capture-date drift (dry-run preview):");
        List<LibraryDateParser.MediaRecord> samples = s.driftedSamples;
        int limit = Math.min(MAX_PREVIEW_DRIFT_EXAMPLES, samples.size());
        for (int i = 0; i < limit; i++) {
            LibraryDateParser.MediaRecord rec = samples.get(i);
            String curStr = rec.dateTakenMs > 0L ? LibraryDateParser.formatUtc(rec.dateTakenMs) : "Missing DATE_TAKEN";
            String parsedStr = rec.parsedDate != null ? rec.parsedDate.formattedUtc : "Unknown";
            String srcLabel = rec.parsedDate != null ? rec.parsedDate.source : "Unknown";
            sb.append("\n• ").append(rec.filename).append("\n  ").append(curStr).append(" → ").append(parsedStr).append("\n  Source: ").append(srcLabel);
        }
        if (s.driftedDateCount > limit) {
            sb.append("\n\n+ ").append(s.driftedDateCount - limit).append(" more drifted items included in v1 manifest export.");
        }
        return sb.toString();
    }
}
