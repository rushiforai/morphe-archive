package app.morphe.extension.shared.patches.library;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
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

import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeFlagManager.Theme;

/**
 * Material 3 dialog for Library Power v1:
 * Smart Local Filters, Filename/Takeout Date-Drift Dry-Run Preview, and Versioned Manifest Exporter.
 *
 * <p>100% read-only local analysis + app-private/clipboard export. Zero destructive mutations.
 */
public final class LibraryPowerScreen {

    private static final int MAX_PREVIEW_DRIFT_EXAMPLES = 5;

    private LibraryPowerScreen() {
    }

    public static void showLibraryPowerDialog(Activity activity, Theme theme, Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Theme effectiveTheme = theme != null ? theme : Theme.get(activity);
        float density = activity.getResources().getDisplayMetrics().density;

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength((int) (18 * density));
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (440 * density)));

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (18 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (20 * density));
        scroll.addView(layout);

        final AtomicBoolean dismissed = new AtomicBoolean(false);
        final AtomicBoolean scanning = new AtomicBoolean(false);
        final AtomicBoolean exporting = new AtomicBoolean(false);
        final AtomicReference<LibraryPowerManager.ScanResult> scanRef = new AtomicReference<>(null);
        final ExecutorService executor = Executors.newSingleThreadExecutor();
        final Handler mainHandler = new Handler(Looper.getMainLooper());
        final Runnable[] triggerScanRef = new Runnable[1];

        // Master stock-first switch row (gated: zero scanning while OFF)
        boolean initiallyEnabled = LibraryPowerManager.isEnabled(activity);
        Switch swMaster = addMasterSwitchRow(activity, layout, density, effectiveTheme, initiallyEnabled);

        // 1. Smart Library Views Card
        TextView tvViewsBody = addInfoCard(activity, layout, density, effectiveTheme,
                "Smart Library Views",
                initiallyEnabled
                        ? "Scanning local MediaStore & read-only Photos ledger..."
                        : "Off — stock Google Photos library. Enable Library Power above to run a read-only local scan.");

        // 2. Date-Restore Preview Card (Dry-Run)
        TextView tvDriftBody = addInfoCard(activity, layout, density, effectiveTheme,
                "Date-Restore Preview (Dry-Run)",
                initiallyEnabled
                        ? "Scanning local MediaStore & read-only Photos ledger..."
                        : "Enable Library Power above to preview >24h filename & Takeout capture-date drift (read-only).");

        // 3. Migration Manifest (v1) Card + Pill button
        LinearLayout manifestCard = createCardContainer(activity, density, effectiveTheme);
        TextView tvManifestTitle = createCardTitle(activity, effectiveTheme, "Migration Manifest (v1)");
        manifestCard.addView(tvManifestTitle);

        TextView tvManifestSub = createCardBody(activity, density, effectiveTheme,
                "Exports a read-only Immich/PhotoPrism-ready JSON manifest to app-private storage (files/morphe_exports/) and copies a summary to your clipboard.");
        manifestCard.addView(tvManifestSub);

        TextView btnExportPill = new TextView(activity);
        btnExportPill.setText("Export Manifest");
        btnExportPill.setTextSize(13f);
        btnExportPill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btnExportPill.setGravity(Gravity.CENTER);
        btnExportPill.setTextColor(effectiveTheme.onPrimary);
        int pillPadH = (int) (16 * density);
        int pillPadV = (int) (10 * density);
        btnExportPill.setPadding(pillPadH, pillPadV, pillPadH, pillPadV);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setCornerRadius(18 * density);
        pillBg.setColor(effectiveTheme.primary);
        btnExportPill.setBackground(pillBg);
        btnExportPill.setClickable(true);
        btnExportPill.setFocusable(true);
        btnExportPill.setEnabled(false);
        btnExportPill.setAlpha(0.45f);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.setMargins(0, (int) (10 * density), 0, 0);
        btnExportPill.setLayoutParams(pillLp);
        manifestCard.addView(btnExportPill);
        layout.addView(manifestCard);

        // Provenance footer
        TextView provenance = new TextView(activity);
        provenance.setText("Read-only local analysis of Android MediaStore & Photos SQLite (Locked Folder excluded). Zero media files or cloud timestamps are modified.");
        provenance.setTextSize(11f);
        provenance.setTextColor(effectiveTheme.textSecondary);
        provenance.setLineSpacing(0, 1.2f);
        layout.addView(provenance);

        Runnable triggerScan = () -> {
            if (dismissed.get() || !LibraryPowerManager.isEnabled(activity)) {
                return;
            }
            if (!scanning.compareAndSet(false, true)) {
                return;
            }
            scanRef.set(null);
            btnExportPill.setEnabled(false);
            btnExportPill.setAlpha(0.55f);
            tvViewsBody.setText("Scanning local MediaStore & read-only Photos ledger...");
            tvDriftBody.setText("Scanning local MediaStore & read-only Photos ledger...");
            Context appCtx = activity.getApplicationContext();
            try {
                executor.execute(() -> {
                    LibraryPowerManager.ScanResult result = null;
                    try {
                        result = LibraryPowerManager.scanLocalLibrary(appCtx);
                    } finally {
                        final LibraryPowerManager.ScanResult finalResult = result;
                        mainHandler.post(() -> {
                            scanning.set(false);
                            if (dismissed.get() || activity.isFinishing() || activity.isDestroyed()) {
                                return;
                            }
                            if (!LibraryPowerManager.isEnabled(activity)) {
                                return;
                            }
                            if (finalResult != null) {
                                scanRef.set(finalResult);
                                btnExportPill.setEnabled(true);
                                btnExportPill.setAlpha(1.0f);
                                tvViewsBody.setText(formatSmartViewsText(finalResult));
                                tvDriftBody.setText(formatDateDriftPreviewText(finalResult));
                            } else {
                                tvViewsBody.setText("Scan interrupted — tap Rescan to retry.");
                                tvDriftBody.setText("Scan interrupted — tap Rescan to retry.");
                            }
                        });
                    }
                });
            } catch (Throwable rejected) {
                scanning.set(false);
            }
        };
        triggerScanRef[0] = triggerScan;

        TextView tvMasterSub = (TextView) swMaster.getTag();
        swMaster.setOnCheckedChangeListener((btn, checked) -> {
            LibraryPowerManager.setEnabled(activity, checked);
            if (tvMasterSub != null) {
                tvMasterSub.setText(LibraryPowerManager.getSummary(activity));
            }
            if (onUpdated != null) {
                onUpdated.run();
            }
            if (checked) {
                triggerScan.run();
            } else {
                scanRef.set(null);
                btnExportPill.setEnabled(false);
                btnExportPill.setAlpha(0.45f);
                tvViewsBody.setText("Off — stock Google Photos library. Enable Library Power above to run a read-only local scan.");
                tvDriftBody.setText("Enable Library Power above to preview >24h filename & Takeout capture-date drift (read-only).");
            }
        });

        btnExportPill.setOnClickListener(v -> {
            if (!LibraryPowerManager.isEnabled(activity)) {
                Toast.makeText(activity, "Enable Library Power first", Toast.LENGTH_SHORT).show();
                return;
            }
            LibraryPowerManager.ScanResult current = scanRef.get();
            if (current == null) {
                Toast.makeText(activity, "Scan still in progress — please wait", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!exporting.compareAndSet(false, true)) {
                return;
            }
            btnExportPill.setText("Exporting...");
            btnExportPill.setAlpha(0.65f);
            Context appCtx = activity.getApplicationContext();

            try {
                executor.execute(() -> {
                    File exported = null;
                    try {
                        exported = LibraryPowerManager.saveManifestToPrivateDir(appCtx, current.records);
                    } finally {
                        final File finalExported = exported;
                        mainHandler.post(() -> {
                            exporting.set(false);
                            if (dismissed.get() || activity.isFinishing() || activity.isDestroyed()) {
                                return;
                            }
                            btnExportPill.setText("Export Manifest");
                            btnExportPill.setAlpha(LibraryPowerManager.isEnabled(activity) ? 1.0f : 0.45f);
                            if (finalExported != null) {
                                String clipSummary = "GPhotos Ultimate Manifest v" + LibraryDateParser.MANIFEST_VERSION
                                        + " | items=" + current.summary.totalItems
                                        + " | driftedDates=" + current.summary.driftedDateCount
                                        + " | path=" + finalExported.getAbsolutePath();
                                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                                if (cm != null) {
                                    cm.setPrimaryClip(ClipData.newPlainText("GPhotos Ultimate Library Manifest", clipSummary));
                                }
                                tvManifestSub.setText("Saved: " + finalExported.getName()
                                        + "\nPath: " + finalExported.getAbsolutePath()
                                        + "\nSummary & path copied to clipboard.");
                                Toast.makeText(activity,
                                        "Manifest exported (" + current.summary.totalItems + " items) & copied to clipboard",
                                        Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(activity, "Failed to save library manifest", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
            } catch (Throwable rejected) {
                exporting.set(false);
                btnExportPill.setText("Export Manifest");
            }
        });

        Dialog dialog = PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Library Power",
                scroll,
                "Rescan",
                () -> {
                    if (!LibraryPowerManager.isEnabled(activity)) {
                        Toast.makeText(activity, "Enable Library Power to scan", Toast.LENGTH_SHORT).show();
                    }
                    showLibraryPowerDialog(activity, effectiveTheme, onUpdated);
                }
        );
        dialog.setOnDismissListener(d -> {
            dismissed.set(true);
            executor.shutdownNow();
        });
        dialog.show();

        if (initiallyEnabled) {
            triggerScan.run();
        }
    }

    private static String formatSmartViewsText(LibraryPowerManager.ScanResult result) {
        LibraryDateParser.LibrarySummary s = result.summary;
        StringBuilder sb = new StringBuilder();
        sb.append("Screenshots: ").append(s.screenshotCount)
                .append(" (").append(LibraryDateParser.formatBytes(s.screenshotBytes)).append(")\n");
        sb.append("Messaging Media (WhatsApp/Telegram): ").append(s.messagingCount)
                .append(" (").append(LibraryDateParser.formatBytes(s.messagingBytes)).append(")\n");
        sb.append("Large Videos (>50 MB): ").append(s.largeVideoCount)
                .append(" (").append(LibraryDateParser.formatBytes(s.largeVideoBytes)).append(")\n");
        sb.append("Local-Only Unbacked-Up: ").append(s.localOnlyCount)
                .append(" (").append(LibraryDateParser.formatBytes(s.localOnlyBytes)).append(")\n");
        sb.append("Total Local Library: ").append(s.totalItems)
                .append(" items (").append(LibraryDateParser.formatBytes(s.totalBytes)).append(')');
        if (result.truncated) {
            sb.append(" [newest ").append(LibraryPowerManager.MAX_SCAN_ITEMS).append("]");
        }
        sb.append("\nCloud Ledger: ").append(result.cloudLedgerDb);
        if (result.warning != null && !result.warning.isEmpty()) {
            sb.append("\nNote: ").append(result.warning);
        }
        return sb.toString();
    }

    private static String formatDateDriftPreviewText(LibraryPowerManager.ScanResult result) {
        LibraryDateParser.LibrarySummary s = result.summary;
        if (s.driftedDateCount == 0) {
            return "0 items with >24h capture-date drift detected across " + s.totalItems
                    + " scanned local items (filename & Takeout sidecar vs MediaStore DATE_TAKEN).";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(s.driftedDateCount).append(" item").append(s.driftedDateCount == 1 ? "" : "s")
                .append(" with >24h capture-date drift (dry-run preview):");

        List<LibraryDateParser.MediaRecord> samples = s.driftedSamples;
        int limit = Math.min(MAX_PREVIEW_DRIFT_EXAMPLES, samples.size());
        for (int i = 0; i < limit; i++) {
            LibraryDateParser.MediaRecord rec = samples.get(i);
            String currentStr = rec.dateTakenMs > 0L
                    ? LibraryDateParser.formatUtc(rec.dateTakenMs)
                    : "Missing DATE_TAKEN";
            String parsedStr = rec.parsedDate != null
                    ? rec.parsedDate.formattedUtc
                    : "Unknown";
            String srcLabel = rec.parsedDate != null ? rec.parsedDate.source : "Unknown";
            sb.append("\n• ").append(rec.filename)
                    .append("\n  ").append(currentStr).append(" → ").append(parsedStr)
                    .append("\n  Source: ").append(srcLabel);
        }
        if (s.driftedDateCount > limit) {
            sb.append("\n\n+ ").append(s.driftedDateCount - limit)
                    .append(" more drifted items included in v1 manifest export.");
        }
        return sb.toString();
    }

    private static Switch addMasterSwitchRow(Activity activity, LinearLayout parent, float density,
                                             Theme theme, boolean checked) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (4 * density), 0, (int) (10 * density));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Enable Library Power");
        tvTitle.setTextSize(14.5f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(theme.textPrimary);
        textCol.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText(LibraryPowerManager.getSummary(activity));
        tvSub.setTextSize(12f);
        tvSub.setTextColor(theme.textSecondary);
        tvSub.setLineSpacing(0, 1.15f);
        textCol.addView(tvSub);

        Switch sw = new Switch(activity);
        sw.setChecked(checked);
        sw.setTag(tvSub);
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMargins((int) (10 * density), 0, 0, 0);
        sw.setLayoutParams(swLp);

        row.addView(textCol);
        row.addView(sw);
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        parent.addView(row);
        return sw;
    }

    private static LinearLayout createCardContainer(Activity activity, float density, Theme theme) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (13 * density);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(12 * density);
        bg.setColor(theme.surfaceContainer);
        bg.setStroke((int) (1 * density), theme.isDark ? 0x22FFFFFF : 0x14000000);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, (int) (10 * density));
        card.setLayoutParams(lp);
        return card;
    }

    private static TextView createCardTitle(Activity activity, Theme theme, String title) {
        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(14f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(theme.primary);
        return tvTitle;
    }

    private static TextView createCardBody(Activity activity, float density, Theme theme, String body) {
        TextView tvBody = new TextView(activity);
        tvBody.setText(body);
        tvBody.setTextSize(12.2f);
        tvBody.setTextColor(theme.textPrimary);
        tvBody.setLineSpacing(0, 1.25f);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.setMargins(0, (int) (4 * density), 0, 0);
        tvBody.setLayoutParams(bLp);
        return tvBody;
    }

    private static TextView addInfoCard(Activity activity, LinearLayout parent, float density,
                                        Theme theme, String title, String body) {
        LinearLayout card = createCardContainer(activity, density, theme);
        card.addView(createCardTitle(activity, theme, title));
        TextView tvBody = createCardBody(activity, density, theme, body);
        card.addView(tvBody);
        parent.addView(card);
        return tvBody;
    }
}
