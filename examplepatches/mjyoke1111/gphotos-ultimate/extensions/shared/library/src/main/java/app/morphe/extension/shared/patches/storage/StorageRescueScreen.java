package app.morphe.extension.shared.patches.storage;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Material 3 dialog for Storage Rescue v1 — Safe Dry-Run Quota & Space Planner.
 */
public final class StorageRescueScreen {

    private static final int[] KEEP_DAY_OPTIONS = {7, 30, 90, StorageRescuePlanner.KEEP_FOREVER};
    private static final String[] KEEP_DAY_LABELS = {"7d", "30d", "90d", "Forever"};

    private StorageRescueScreen() {}

    public static void showRescueDialog(Activity activity, Theme theme, Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Theme t = theme != null ? theme : Theme.get(activity);
        float d = activity.getResources().getDisplayMetrics().density;

        boolean[] enabled = {StorageRescueManager.isEnabled(activity)};
        int[] keepDays = {StorageRescueManager.getKeepRecentDays(activity)};
        boolean[] skipRaw = {StorageRescueManager.isSkipRawHeicMotion(activity)};
        boolean[] skipVideos = {StorageRescueManager.isSkipVideos(activity)};
        StorageRescuePlanner.Plan[] latestPlan = new StorageRescuePlanner.Plan[1];
        StorageRescuePlanner.Policy[] latestPolicy = new StorageRescuePlanner.Policy[1];
        AtomicBoolean scanning = new AtomicBoolean(false);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler mainHandler = new Handler(Looper.getMainLooper());
        Dialog[] dialogRef = new Dialog[1];

        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, 420);
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 24));
        scroll.addView(layout);

        MorpheUiPrimitives.addAccentCard(activity, layout, d, t,
                "Always Dry-Run First • Zero files are modified or deleted",
                "Scans real on-device media and read-only Photos SQLite. All quota savings are explicitly labelled estimated.");

        MorpheUiPrimitives.addSwitchRow(activity, layout, d, t,
                "Enable Storage Rescue", "Opt-in dry-run quota & verified space planner (default OFF)",
                enabled[0], 8, c -> enabled[0] = c);

        layout.addView(MorpheUiPrimitives.mediumTv(activity, "Keep recent originals", 14f, t.textPrimary));
        TextView tvKeepSub = MorpheUiPrimitives.tv(activity,
                "Hard capture-time floor — newer originals stay local even if cloud-verified", 11.8f, t.textSecondary, false);
        tvKeepSub.setLineSpacing(0f, 1.15f);
        layout.addView(tvKeepSub, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 2), 0, MorpheUiPrimitives.dp(d, 8)));

        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.setHorizontalFadingEdgeEnabled(true);
        chipScroll.setFadingEdgeLength(MorpheUiPrimitives.dp(d, 16));
        chipScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout chipRow = MorpheUiPrimitives.row(activity);
        chipScroll.addView(chipRow);
        layout.addView(chipScroll, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, MorpheUiPrimitives.dp(d, 10)));

        TextView[] chipViews = new TextView[KEEP_DAY_OPTIONS.length];
        Runnable refreshChips = () -> {
            for (int i = 0; i < KEEP_DAY_OPTIONS.length; i++) {
                boolean sel = keepDays[0] == KEEP_DAY_OPTIONS[i];
                chipViews[i].setTextColor(sel ? t.onPrimaryContainer : t.textPrimary);
                chipViews[i].setBackground(MorpheUiPrimitives.outlinedDrawable(
                        sel ? t.primaryContainer : t.card, sel ? t.primary : t.cardBorder,
                        MorpheUiPrimitives.dp(d, sel ? 1.2f : 1f), 16 * d));
            }
        };
        for (int i = 0; i < KEEP_DAY_OPTIONS.length; i++) {
            final int opt = KEEP_DAY_OPTIONS[i];
            TextView chip = MorpheUiPrimitives.mediumTv(activity, KEEP_DAY_LABELS[i], 12.5f, t.textPrimary);
            chip.setSingleLine(true);
            chip.setGravity(Gravity.CENTER);
            MorpheUiPrimitives.pad(chip, MorpheUiPrimitives.dp(d, 14), MorpheUiPrimitives.dp(d, 7));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(v -> { keepDays[0] = opt; refreshChips.run(); });
            chipViews[i] = chip;
            chipRow.addView(chip, MorpheUiPrimitives.margins(
                    MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                    0, 0, MorpheUiPrimitives.dp(d, 8), 0));
        }
        refreshChips.run();

        MorpheUiPrimitives.addSwitchRow(activity, layout, d, t, "Skip RAW / HEIC / Motion Photos",
                "Protect DNG/RAW, HEIC/HEIF, and Motion Photos (.MP.jpg / MVIMG_) from re-encoding",
                skipRaw[0], 8, c -> skipRaw[0] = c);
        MorpheUiPrimitives.addSwitchRow(activity, layout, d, t, "Skip Videos",
                "Exclude MP4/MOV/MKV/WebM/3GP videos from Storage Saver re-encode estimates",
                skipVideos[0], 8, c -> skipVideos[0] = c);

        LinearLayout pillRow = MorpheUiPrimitives.row(activity);
        TextView btnRun = MorpheUiPrimitives.pillButton(activity, d, t, "Run Dry-Run Plan", true, null);
        TextView btnCopy = MorpheUiPrimitives.pillButton(activity, d, t, "Copy Report", false, null);
        btnCopy.setAlpha(0.45f);
        btnCopy.setEnabled(false);
        pillRow.addView(btnRun, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), 0, 0, MorpheUiPrimitives.dp(d, 8), 0));
        pillRow.addView(btnCopy, MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        layout.addView(pillRow, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 8), 0, MorpheUiPrimitives.dp(d, 10)));

        LinearLayout resultCard = MorpheUiPrimitives.addSurfaceCard(activity, layout, d, t, 12f, 13, 4);
        TextView tvResultTitle = MorpheUiPrimitives.mediumTv(activity, "Dry-Run Estimate", 14f, t.primary);
        TextView tvResultBody = MorpheUiPrimitives.bodyTv(activity,
                "Tap 'Run Dry-Run Plan' above to scan real local media & read-only Photos SQLite", 12.2f, t.textPrimary);
        resultCard.addView(tvResultTitle);
        resultCard.addView(tvResultBody, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 6), 0, 0));

        Runnable startDryRun = () -> {
            if (!scanning.compareAndSet(false, true)) return;
            StorageRescuePlanner.Policy policy = new StorageRescuePlanner.Policy(
                    keepDays[0], skipRaw[0], skipVideos[0], StorageRescuePlanner.DEFAULT_MIN_SIZE_BYTES);
            btnRun.setEnabled(false); btnRun.setAlpha(0.6f); btnRun.setText("Scanning...");
            tvResultTitle.setText("Dry-Run Estimate (Scanning...)");
            tvResultBody.setText("Scanning local MediaStore (up to " + StorageRescueManager.MAX_SCAN_ITEMS
                    + " largest items) and read-only Photos SQLite...\nZero files are modified or deleted.");
            Context appCtx = activity.getApplicationContext();
            try {
                executor.execute(() -> {
                    StorageRescueManager.DeviceScanResult res = null;
                    String err = null;
                    try {
                        res = StorageRescueManager.analyzeDeviceDryRunDetailed(appCtx, policy);
                    } catch (Throwable ex) {
                        err = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
                    } finally {
                        final StorageRescueManager.DeviceScanResult finalRes = res;
                        final String finalErr = err;
                        mainHandler.post(() -> {
                            scanning.set(false);
                            if (activity.isFinishing() || activity.isDestroyed() || dialogRef[0] == null || !dialogRef[0].isShowing()) return;
                            btnRun.setEnabled(true); btnRun.setAlpha(1.0f); btnRun.setText("Run Dry-Run Plan");
                            if (finalRes != null && finalRes.plan != null) {
                                latestPlan[0] = finalRes.plan; latestPolicy[0] = policy;
                                tvResultTitle.setText("Dry-Run Estimate (zero files modified)");
                                tvResultBody.setText(formatLiveCardText(finalRes.plan, finalRes.dbSource));
                                btnCopy.setEnabled(true); btnCopy.setAlpha(1.0f);
                            } else {
                                tvResultTitle.setText("Dry-Run Estimate (Unavailable)");
                                tvResultBody.setText("Scan interrupted or unavailable: " + (finalErr != null ? finalErr : "no result"));
                            }
                        });
                    }
                });
            } catch (Throwable rejected) {
                scanning.set(false); btnRun.setEnabled(true); btnRun.setAlpha(1.0f); btnRun.setText("Run Dry-Run Plan");
            }
        };

        btnRun.setOnClickListener(v -> startDryRun.run());
        resultCard.setOnClickListener(v -> { if (latestPlan[0] == null && !scanning.get()) startDryRun.run(); });
        btnCopy.setOnClickListener(v -> {
            if (latestPlan[0] == null) { Toast.makeText(activity, "Run a dry-run plan first", Toast.LENGTH_SHORT).show(); return; }
            MorpheUiPrimitives.copyToClipboard(activity, "Storage Rescue Dry-Run Report",
                    StorageRescuePlanner.formatPlanReport(latestPlan[0], latestPolicy[0]), "Dry-run report copied to clipboard");
        });

        dialogRef[0] = MorpheUiPrimitives.createM3ActionDialog(activity, "Storage Rescue", scroll, "Save Policy", () -> {
            StorageRescueManager.applyConfig(activity, enabled[0], keepDays[0], skipRaw[0], skipVideos[0]);
            Toast.makeText(activity, enabled[0]
                    ? "Storage Rescue enabled • Keep " + StorageRescuePlanner.formatKeepDays(keepDays[0])
                    : "Storage Rescue: OFF (stock storage behavior)", Toast.LENGTH_SHORT).show();
            if (onUpdated != null) onUpdated.run();
        }, false);
        dialogRef[0].setOnDismissListener(dlg -> executor.shutdownNow());
        dialogRef[0].show();
    }

    private static String formatLiveCardText(StorageRescuePlanner.Plan p, String dbSource) {
        if (p == null || p.totalScannedCount == 0) {
            return "Scanned media: 0 items (0 B)\nNo readable local photos or videos were returned by MediaStore.\nPhotos SQLite: " + dbSource;
        }
        StringBuilder sb = new StringBuilder()
                .append("Scanned media: ").append(p.totalScannedCount).append(" items (")
                .append(StorageRescuePlanner.formatBytes(p.totalScannedBytes)).append(")\n\n")
                .append("Storage Saver Ladder (estimated):\n")
                .append("• Re-encode candidates: ").append(p.reencodeCandidateCount).append(" items (")
                .append(StorageRescuePlanner.formatBytes(p.reencodeSourceBytes)).append(" source)\n")
                .append("• Estimated quota savings: ~").append(StorageRescuePlanner.formatBytes(p.estimatedQuotaSavedBytes)).append(" (estimated)\n")
                .append("• Skipped: RAW/HEIC/Motion ").append(p.skippedRawHeicMotionCount)
                .append(" • Videos ").append(p.skippedVideoCount).append(" • Small/Other ").append(p.skippedSmallOrOtherCount).append("\n\n")
                .append("Device Space Freeing (read-only check):\n")
                .append("• Verified freeable: ").append(p.verifiedFreeableCount).append(" items (")
                .append(StorageRescuePlanner.formatBytes(p.verifiedFreeableBytes)).append(")\n")
                .append("• Protected recent: ").append(p.protectedRecentCount).append(" items\n")
                .append("• Unverified (kept local): ").append(p.unverifiedKeptLocalCount).append(" items\n");
        if (!p.largestCandidates.isEmpty()) {
            sb.append("\nTop Candidates:\n");
            for (int i = 0; i < p.largestCandidates.size(); i++) {
                StorageRescuePlanner.MediaItem it = p.largestCandidates.get(i);
                sb.append(i + 1).append(". ").append(it.filename.isEmpty() ? "(unnamed)" : it.filename)
                        .append(" — ").append(StorageRescuePlanner.formatBytes(it.sizeBytes))
                        .append(" (").append(it.cloudVerified ? "verified" : "unverified").append(")\n");
            }
        }
        return sb.append("\nPhotos SQLite (read-only): ").append(dbSource).toString();
    }
}
