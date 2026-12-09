package app.morphe.extension.shared.patches.storage;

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
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeFlagManager.Theme;

/**
 * Material 3 dialog for Storage Rescue v1 — Safe Dry-Run Quota & Space Planner.
 *
 * <p>Strictly read-only: scans real local MediaStore items and read-only Google Photos SQLite
 * tables on a background thread and displays honest estimated savings and verification breakdowns.
 * Zero files are modified or deleted.
 */
public final class StorageRescueScreen {

    private static final int[] KEEP_DAY_OPTIONS = new int[]{7, 30, 90, StorageRescuePlanner.KEEP_FOREVER};
    private static final String[] KEEP_DAY_LABELS = new String[]{"7d", "30d", "90d", "Forever"};

    private StorageRescueScreen() {
    }

    public static void showRescueDialog(Activity activity, Theme theme, Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Theme activeTheme = theme != null ? theme : Theme.get(activity);
        float density = activity.getResources().getDisplayMetrics().density;

        final boolean[] enabled = { StorageRescueManager.isEnabled(activity) };
        final int[] keepDays = { StorageRescueManager.getKeepRecentDays(activity) };
        final boolean[] skipRawHeic = { StorageRescueManager.isSkipRawHeicMotion(activity) };
        final boolean[] skipVideos = { StorageRescueManager.isSkipVideos(activity) };

        final StorageRescuePlanner.Plan[] latestPlan = new StorageRescuePlanner.Plan[1];
        final StorageRescuePlanner.Policy[] latestPolicy = new StorageRescuePlanner.Policy[1];
        final AtomicBoolean scanning = new AtomicBoolean(false);
        final ExecutorService executor = Executors.newSingleThreadExecutor();
        final Handler mainHandler = new Handler(Looper.getMainLooper());
        final Dialog[] dialogRef = new Dialog[1];

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength((int) (18 * density));
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (420 * density)));

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (18 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (24 * density));
        scroll.addView(layout);

        // 1. Safety banner
        LinearLayout banner = new LinearLayout(activity);
        banner.setOrientation(LinearLayout.VERTICAL);
        int bPad = (int) (13 * density);
        banner.setPadding(bPad, bPad, bPad, bPad);
        GradientDrawable bannerBg = new GradientDrawable();
        bannerBg.setCornerRadius(14 * density);
        bannerBg.setColor(activeTheme.isDark ? 0x224CDAC6 : 0x16006A60);
        bannerBg.setStroke((int) (1 * density), activeTheme.primary);
        banner.setBackground(bannerBg);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.setMargins(0, 0, 0, (int) (12 * density));
        banner.setLayoutParams(bLp);

        TextView tvBannerTitle = new TextView(activity);
        tvBannerTitle.setText("Always Dry-Run First • Zero files are modified or deleted");
        tvBannerTitle.setTextSize(13.5f);
        tvBannerTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvBannerTitle.setTextColor(activeTheme.primary);
        banner.addView(tvBannerTitle);

        TextView tvBannerSub = new TextView(activity);
        tvBannerSub.setText("Scans real on-device media and read-only Photos SQLite. All quota savings are explicitly labelled estimated.");
        tvBannerSub.setTextSize(11.8f);
        tvBannerSub.setTextColor(activeTheme.textSecondary);
        tvBannerSub.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams bsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bsLp.setMargins(0, (int) (4 * density), 0, 0);
        tvBannerSub.setLayoutParams(bsLp);
        banner.addView(tvBannerSub);
        layout.addView(banner);

        // 1b. Stock-first master switch
        Switch swEnable = addSwitchRow(activity, layout, density, activeTheme,
                "Enable Storage Rescue",
                "Opt-in dry-run quota & verified space planner (default OFF)",
                enabled[0]);
        swEnable.setOnCheckedChangeListener((b, checked) -> enabled[0] = checked);

        // 2. Keep-recent-originals chip selector
        TextView tvKeepTitle = new TextView(activity);
        tvKeepTitle.setText("Keep recent originals");
        tvKeepTitle.setTextSize(14f);
        tvKeepTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvKeepTitle.setTextColor(activeTheme.textPrimary);
        layout.addView(tvKeepTitle);

        TextView tvKeepSub = new TextView(activity);
        tvKeepSub.setText("Hard capture-time floor — newer originals stay local even if cloud-verified");
        tvKeepSub.setTextSize(11.8f);
        tvKeepSub.setTextColor(activeTheme.textSecondary);
        tvKeepSub.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams ksLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ksLp.setMargins(0, (int) (2 * density), 0, (int) (8 * density));
        tvKeepSub.setLayoutParams(ksLp);
        layout.addView(tvKeepSub);

        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.setHorizontalFadingEdgeEnabled(true);
        chipScroll.setFadingEdgeLength((int) (16 * density));
        chipScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout.LayoutParams csLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        csLp.setMargins(0, 0, 0, (int) (10 * density));
        chipScroll.setLayoutParams(csLp);

        LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setGravity(Gravity.CENTER_VERTICAL);
        chipScroll.addView(chipRow);
        layout.addView(chipScroll);

        final TextView[] chipViews = new TextView[KEEP_DAY_OPTIONS.length];
        Runnable updateChipStyles = () -> {
            for (int i = 0; i < KEEP_DAY_OPTIONS.length; i++) {
                boolean selected = keepDays[0] == KEEP_DAY_OPTIONS[i];
                styleChip(chipViews[i], density, activeTheme, selected);
            }
        };

        for (int i = 0; i < KEEP_DAY_OPTIONS.length; i++) {
            final int optionDays = KEEP_DAY_OPTIONS[i];
            TextView chip = new TextView(activity);
            chip.setText(KEEP_DAY_LABELS[i]);
            chip.setTextSize(12.5f);
            chip.setSingleLine(true);
            chip.setGravity(Gravity.CENTER);
            chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            int cPadH = (int) (14 * density);
            int cPadV = (int) (7 * density);
            chip.setPadding(cPadH, cPadV, cPadH, cPadV);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.setMargins(0, 0, (int) (8 * density), 0);
            chip.setLayoutParams(cLp);
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(v -> {
                keepDays[0] = optionDays;
                updateChipStyles.run();
            });
            chipViews[i] = chip;
            chipRow.addView(chip);
        }
        updateChipStyles.run();

        // 3. Skip-list switches
        Switch swSkipRaw = addSwitchRow(activity, layout, density, activeTheme,
                "Skip RAW / HEIC / Motion Photos",
                "Protect DNG/RAW, HEIC/HEIF, and Motion Photos (.MP.jpg / MVIMG_) from re-encoding",
                skipRawHeic[0]);
        swSkipRaw.setOnCheckedChangeListener((b, checked) -> skipRawHeic[0] = checked);

        Switch swSkipVideos = addSwitchRow(activity, layout, density, activeTheme,
                "Skip Videos",
                "Exclude MP4/MOV/MKV/WebM/3GP videos from Storage Saver re-encode estimates",
                skipVideos[0]);
        swSkipVideos.setOnCheckedChangeListener((b, checked) -> skipVideos[0] = checked);

        // 4. Action pill buttons ("Run Dry-Run Plan" + "Copy Report") — placed above result card so always visible
        LinearLayout pillRow = new LinearLayout(activity);
        pillRow.setOrientation(LinearLayout.HORIZONTAL);
        pillRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.setMargins(0, (int) (8 * density), 0, (int) (10 * density));
        pillRow.setLayoutParams(prLp);

        TextView btnRun = createPillButton(activity, density, activeTheme, "Run Dry-Run Plan", true);
        LinearLayout.LayoutParams runLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        runLp.setMargins(0, 0, (int) (8 * density), 0);
        btnRun.setLayoutParams(runLp);

        TextView btnCopy = createPillButton(activity, density, activeTheme, "Copy Report", false);
        btnCopy.setAlpha(0.45f);
        btnCopy.setEnabled(false);
        btnCopy.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        pillRow.addView(btnRun);
        pillRow.addView(btnCopy);
        layout.addView(pillRow);

        // 5. Live result card
        LinearLayout resultCard = new LinearLayout(activity);
        resultCard.setOrientation(LinearLayout.VERTICAL);
        int rcPad = (int) (13 * density);
        resultCard.setPadding(rcPad, rcPad, rcPad, rcPad);
        GradientDrawable rcBg = new GradientDrawable();
        rcBg.setCornerRadius(12 * density);
        rcBg.setColor(activeTheme.surfaceContainer);
        rcBg.setStroke((int) (1 * density), activeTheme.isDark ? 0x22FFFFFF : 0x16000000);
        resultCard.setBackground(rcBg);
        LinearLayout.LayoutParams rcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rcLp.setMargins(0, 0, 0, (int) (4 * density));
        resultCard.setLayoutParams(rcLp);

        TextView tvResultTitle = new TextView(activity);
        tvResultTitle.setText("Dry-Run Estimate");
        tvResultTitle.setTextSize(14f);
        tvResultTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvResultTitle.setTextColor(activeTheme.primary);
        resultCard.addView(tvResultTitle);

        TextView tvResultBody = new TextView(activity);
        tvResultBody.setText("Tap 'Run Dry-Run Plan' above to scan real local media & read-only Photos SQLite");
        tvResultBody.setTextSize(12.2f);
        tvResultBody.setTextColor(activeTheme.textPrimary);
        tvResultBody.setLineSpacing(0, 1.25f);
        LinearLayout.LayoutParams rbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rbLp.setMargins(0, (int) (6 * density), 0, 0);
        tvResultBody.setLayoutParams(rbLp);
        resultCard.addView(tvResultBody);

        layout.addView(resultCard);

        Runnable startDryRun = () -> {
            if (!scanning.compareAndSet(false, true)) {
                return;
            }
            StorageRescuePlanner.Policy snapshotPolicy = new StorageRescuePlanner.Policy(
                    keepDays[0], skipRawHeic[0], skipVideos[0], StorageRescuePlanner.DEFAULT_MIN_SIZE_BYTES);

            btnRun.setEnabled(false);
            btnRun.setAlpha(0.6f);
            btnRun.setText("Scanning...");
            tvResultTitle.setText("Dry-Run Estimate (Scanning...)");
            tvResultBody.setText("Scanning local MediaStore (up to " + StorageRescueManager.MAX_SCAN_ITEMS
                    + " largest items) and read-only Photos SQLite...\nZero files are modified or deleted.");

            final Context appContext = activity.getApplicationContext();
            try {
                executor.execute(() -> {
                    StorageRescueManager.DeviceScanResult scanResult = null;
                    String errorMsg = null;
                    try {
                        scanResult = StorageRescueManager.analyzeDeviceDryRunDetailed(appContext, snapshotPolicy);
                    } catch (Throwable t) {
                        errorMsg = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
                    } finally {
                        final StorageRescueManager.DeviceScanResult finalRes = scanResult;
                        final String finalErr = errorMsg;
                        mainHandler.post(() -> {
                            scanning.set(false);
                            if (activity.isFinishing() || activity.isDestroyed()) {
                                return;
                            }
                            if (dialogRef[0] == null || !dialogRef[0].isShowing()) {
                                return;
                            }
                            btnRun.setEnabled(true);
                            btnRun.setAlpha(1.0f);
                            btnRun.setText("Run Dry-Run Plan");
                            if (finalRes != null && finalRes.plan != null) {
                                latestPlan[0] = finalRes.plan;
                                latestPolicy[0] = snapshotPolicy;
                                tvResultTitle.setText("Dry-Run Estimate (zero files modified)");
                                tvResultBody.setText(formatLiveCardText(finalRes.plan, finalRes.dbSource));
                                btnCopy.setEnabled(true);
                                btnCopy.setAlpha(1.0f);
                            } else {
                                tvResultTitle.setText("Dry-Run Estimate (Unavailable)");
                                tvResultBody.setText("Scan interrupted or unavailable: " + (finalErr != null ? finalErr : "no result"));
                            }
                        });
                    }
                });
            } catch (Throwable rejected) {
                scanning.set(false);
                btnRun.setEnabled(true);
                btnRun.setAlpha(1.0f);
                btnRun.setText("Run Dry-Run Plan");
            }
        };

        btnRun.setOnClickListener(v -> startDryRun.run());
        resultCard.setOnClickListener(v -> {
            if (latestPlan[0] == null && !scanning.get()) {
                startDryRun.run();
            }
        });

        btnCopy.setOnClickListener(v -> {
            if (latestPlan[0] == null) {
                Toast.makeText(activity, "Run a dry-run plan first", Toast.LENGTH_SHORT).show();
                return;
            }
            String report = StorageRescuePlanner.formatPlanReport(latestPlan[0], latestPolicy[0]);
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Storage Rescue Dry-Run Report", report));
                Toast.makeText(activity, "Dry-run report copied to clipboard", Toast.LENGTH_SHORT).show();
            }
        });

        Dialog dialog = PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Storage Rescue",
                scroll,
                "Save Policy",
                () -> {
                    StorageRescueManager.applyConfig(activity, enabled[0], keepDays[0], skipRawHeic[0], skipVideos[0]);
                    Toast.makeText(activity,
                            enabled[0]
                                    ? "Storage Rescue enabled • Keep " + StorageRescuePlanner.formatKeepDays(keepDays[0])
                                    : "Storage Rescue: OFF (stock storage behavior)",
                            Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) {
                        onUpdated.run();
                    }
                }
        );
        dialogRef[0] = dialog;
        dialog.setOnDismissListener(d -> executor.shutdownNow());
        dialog.show();
    }

    private static String formatLiveCardText(StorageRescuePlanner.Plan plan, String dbSource) {
        if (plan == null || plan.totalScannedCount == 0) {
            return "Scanned media: 0 items (0 B)\n"
                    + "No readable local photos or videos were returned by MediaStore.\n"
                    + "Photos SQLite: " + dbSource;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Scanned media: ")
                .append(plan.totalScannedCount).append(" items (")
                .append(StorageRescuePlanner.formatBytes(plan.totalScannedBytes)).append(")\n\n");

        sb.append("Storage Saver Ladder (estimated):\n");
        sb.append("• Re-encode candidates: ")
                .append(plan.reencodeCandidateCount).append(" items (")
                .append(StorageRescuePlanner.formatBytes(plan.reencodeSourceBytes)).append(" source)\n");
        sb.append("• Estimated quota savings: ~")
                .append(StorageRescuePlanner.formatBytes(plan.estimatedQuotaSavedBytes))
                .append(" (estimated)\n");
        sb.append("• Skipped: RAW/HEIC/Motion ").append(plan.skippedRawHeicMotionCount)
                .append(" • Videos ").append(plan.skippedVideoCount)
                .append(" • Small/Other ").append(plan.skippedSmallOrOtherCount).append("\n\n");

        sb.append("Device Space Freeing (read-only check):\n");
        sb.append("• Verified freeable: ")
                .append(plan.verifiedFreeableCount).append(" items (")
                .append(StorageRescuePlanner.formatBytes(plan.verifiedFreeableBytes)).append(")\n");
        sb.append("• Protected recent: ").append(plan.protectedRecentCount).append(" items\n");
        sb.append("• Unverified (kept local): ").append(plan.unverifiedKeptLocalCount).append(" items\n");

        if (!plan.largestCandidates.isEmpty()) {
            sb.append("\nTop Candidates:\n");
            for (int i = 0; i < plan.largestCandidates.size(); i++) {
                StorageRescuePlanner.MediaItem item = plan.largestCandidates.get(i);
                String name = item.filename.isEmpty() ? "(unnamed)" : item.filename;
                sb.append(i + 1).append(". ").append(name)
                        .append(" — ").append(StorageRescuePlanner.formatBytes(item.sizeBytes))
                        .append(" (").append(item.cloudVerified ? "verified" : "unverified").append(")\n");
            }
        }

        sb.append("\nPhotos SQLite (read-only): ").append(dbSource);
        return sb.toString();
    }

    private static void styleChip(TextView chip, float density, Theme theme, boolean selected) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(16 * density);
        if (selected) {
            bg.setColor(theme.primaryContainer);
            bg.setStroke((int) (1.2f * density), theme.primary);
            chip.setTextColor(theme.onPrimaryContainer);
        } else {
            bg.setColor(theme.card);
            bg.setStroke((int) (1 * density), theme.cardBorder);
            chip.setTextColor(theme.textPrimary);
        }
        chip.setBackground(bg);
    }

    private static TextView createPillButton(Activity activity, float density, Theme theme,
                                             String label, boolean primary) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(13f);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        int pH = (int) (14 * density);
        int pV = (int) (10 * density);
        btn.setPadding(pH, pV, pH, pV);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(18 * density);
        if (primary) {
            bg.setColor(theme.primary);
            btn.setTextColor(theme.onPrimary);
        } else {
            bg.setColor(theme.surfaceContainer);
            bg.setStroke((int) (1 * density), theme.primary);
            btn.setTextColor(theme.primary);
        }
        btn.setBackground(bg);
        btn.setClickable(true);
        btn.setFocusable(true);
        return btn;
    }

    private static Switch addSwitchRow(Activity activity, LinearLayout parent, float density, Theme theme,
                                       String title, String subtitle, boolean checked) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (8 * density), 0, (int) (8 * density));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(14.5f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(theme.textPrimary);
        textCol.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText(subtitle);
        tvSub.setTextSize(12f);
        tvSub.setTextColor(theme.textSecondary);
        tvSub.setLineSpacing(0, 1.15f);
        textCol.addView(tvSub);

        Switch sw = new Switch(activity);
        sw.setChecked(checked);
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
}
