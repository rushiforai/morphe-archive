package app.morphe.extension.shared.patches.toolkit;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.settings.MorpheSettingsScreen;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Full-screen (phone) / adaptive (tablet) OLED/Light Material 3 Queue & Status Viewer.
 */
public final class ExportQueueDialog {

    private static final ExecutorService QUEUE_IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MorpheQueueIO");
        t.setDaemon(true);
        return t;
    });
    private static final String[] FILTER_LABELS = {"All", "Active", "Pending", "Done", "Failed"};
    private static final ExportSessionLedger.ItemStatus[] FILTER_TARGETS = {
            null, ExportSessionLedger.ItemStatus.ACTIVE, ExportSessionLedger.ItemStatus.PENDING,
            ExportSessionLedger.ItemStatus.PUBLISHED, ExportSessionLedger.ItemStatus.FAILED
    };

    private ExportQueueDialog() {}

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        show(activity, activity.getResources().getDisplayMetrics().density, Theme.get(activity));
    }

    public static void show(Activity activity, float d, Theme theme) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        AtomicReference<MediaExportEngine> engineRef = new AtomicReference<>();
        AtomicBoolean refreshInFlight = new AtomicBoolean(false);
        Handler handler = new Handler(Looper.getMainLooper());
        boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);

        Dialog dialog = isLarge ? new Dialog(activity) : new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window win = dialog.getWindow();
        if (win != null && !isLarge) {
            MorpheUiPrimitives.applyWindowChrome(win, theme);
            win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        int sidePad = MorpheUiPrimitives.dp(d, 16), topBasePad = MorpheUiPrimitives.dp(d, 8), bottomBasePad = MorpheUiPrimitives.dp(d, 16);
        int fallbackStatusPx = MorpheUiPrimitives.resolveFallbackStatusBarHeight(activity, d);
        LinearLayout root = MorpheUiPrimitives.col(activity);
        root.setLayoutParams(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (isLarge) {
            root.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.surface, theme.cardBorder, (int) Math.max(1, d), 28 * d));
            MorpheUiPrimitives.clipToRoundedRect(root, 28 * d);
        } else {
            root.setBackgroundColor(theme.surface);
        }

        // Top Bar
        LinearLayout topBar = MorpheUiPrimitives.pad(MorpheUiPrimitives.row(activity), sidePad,
                isLarge ? MorpheUiPrimitives.dp(d, 12) : (fallbackStatusPx + topBasePad), sidePad, MorpheUiPrimitives.dp(d, 6));
        if (!isLarge) {
            Drawable back = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
            if (back == null) back = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
            View btnBack = MorpheUiPrimitives.createHeaderIconButton(activity, back, d, theme, "Navigate back", dialog::dismiss);
            ((LinearLayout.LayoutParams) btnBack.getLayoutParams()).setMargins(MorpheUiPrimitives.dp(d, -8), 0, MorpheUiPrimitives.dp(d, 4), 0);
            topBar.addView(btnBack);
        }
        LinearLayout titleCol = MorpheUiPrimitives.col(activity);
        TextView tvTitle = MorpheUiPrimitives.tv(activity, "Export Queue", 19f, theme.textPrimary, true);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        TextView tvSub = MorpheUiPrimitives.tv(activity, "Loading the queue…", 12f, theme.textSecondary, false);
        titleCol.addView(tvTitle); titleCol.addView(tvSub);
        topBar.addView(titleCol, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (isLarge) {
            topBar.addView(MorpheUiPrimitives.createHeaderIconButton(activity,
                    new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary), d, theme, "Close queue", dialog::dismiss));
        }
        root.addView(topBar);

        FrameLayout hubSlot = new FrameLayout(activity);
        root.addView(hubSlot, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                sidePad, MorpheUiPrimitives.dp(d, 2), sidePad, MorpheUiPrimitives.dp(d, 10)));
        View div = new View(activity); div.setBackgroundColor(theme.outline);
        root.addView(div, MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1, d)));

        LinearLayout body = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity), sidePad, MorpheUiPrimitives.dp(d, 12), sidePad, bottomBasePad);
        body.setLayoutParams(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Summary Card
        LinearLayout summaryCard = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity), MorpheUiPrimitives.dp(d, 14), MorpheUiPrimitives.dp(d, 14));
        summaryCard.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.headerCardBg, theme.cardBorder, (int) Math.max(1, d), 16 * d));
        TextView tvSummary = MorpheUiPrimitives.tv(activity, "", 13f, theme.textPrimary, false);
        tvSummary.setLineSpacing(2 * d, 1.2f);
        summaryCard.addView(tvSummary);
        ProgressBar overallBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        overallBar.setMax(1000);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            overallBar.setProgressTintList(ColorStateList.valueOf(theme.primary));
            overallBar.setProgressBackgroundTintList(ColorStateList.valueOf(theme.card));
        }
        summaryCard.addView(overallBar, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, MorpheUiPrimitives.dp(d, 7)),
                0, MorpheUiPrimitives.dp(d, 10), 0, 0));
        body.addView(summaryCard, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, MorpheUiPrimitives.dp(d, 10)));

        // Filter Chips
        ExportSessionLedger.ItemStatus[] selectedFilter = {null};
        List<TextView> filterPills = new ArrayList<>();
        HorizontalScrollView hScroll = new HorizontalScrollView(activity);
        hScroll.setHorizontalScrollBarEnabled(false); hScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout filterRow = MorpheUiPrimitives.row(activity);
        hScroll.addView(filterRow);
        body.addView(hScroll, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, MorpheUiPrimitives.dp(d, 10)));

        // Recycled ListView
        List<ExportSessionLedger.EntrySnapshot> displayed = new ArrayList<>();
        BaseAdapter adapter = new BaseAdapter() {
            @Override public int getCount() { return displayed.size(); }
            @Override public Object getItem(int pos) { return displayed.get(pos); }
            @Override public long getItemId(int pos) { return pos; }
            @Override public View getView(int pos, View cv, ViewGroup parent) {
                RowHolder h;
                if (cv == null) {
                    LinearLayout row = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity), MorpheUiPrimitives.dp(d, 14), MorpheUiPrimitives.dp(d, 10));
                    row.setMinimumHeight(MorpheUiPrimitives.dp(d, 56));
                    LinearLayout top = MorpheUiPrimitives.row(activity);
                    TextView tvName = MorpheUiPrimitives.tv(activity, "", 13.5f, theme.textPrimary, true);
                    tvName.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    tvName.setSingleLine(true); tvName.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                    top.addView(tvName, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    TextView tvSize = MorpheUiPrimitives.pad(MorpheUiPrimitives.tv(activity, "", 12f, theme.textSecondary, false), MorpheUiPrimitives.dp(d, 8), 0, 0, 0);
                    top.addView(tvSize);
                    TextView tvDetail = MorpheUiPrimitives.pad(MorpheUiPrimitives.tv(activity, "", 12f, theme.textSecondary, false), 0, MorpheUiPrimitives.dp(d, 3), 0, 0);
                    row.addView(top); row.addView(tvDetail);
                    h = new RowHolder(tvName, tvSize, tvDetail);
                    row.setTag(h); cv = row;
                } else {
                    h = (RowHolder) cv.getTag();
                }
                ExportSessionLedger.EntrySnapshot it = displayed.get(pos);
                h.tvName.setText(it.filename);
                h.tvSize.setText(it.totalBytes > 0L ? MediaExportEngine.formatBytes(it.totalBytes) : "");
                int color = theme.textSecondary;
                String line;
                if (it.status == ExportSessionLedger.ItemStatus.ACTIVE) {
                    int pct = it.totalBytes > 0L ? (int) Math.min(100L, (it.bytesDownloaded * 100L) / it.totalBytes) : 0;
                    line = "Downloading • " + MediaExportEngine.formatBytes(it.bytesDownloaded) + (it.totalBytes > 0L ? " (" + pct + "%)" : "");
                    color = theme.primary;
                } else if (it.status == ExportSessionLedger.ItemStatus.PUBLISHED) {
                    line = "Saved to device"; color = MorpheUiPrimitives.successFg(theme);
                } else if (it.status == ExportSessionLedger.ItemStatus.FAILED) {
                    line = "Failed" + (it.error.isEmpty() ? "" : ": " + it.error); color = MorpheUiPrimitives.dangerFg(theme);
                } else if (it.bytesDownloaded > 0L) {
                    line = "Paused (" + MediaExportEngine.formatBytes(it.bytesDownloaded) + " saved)" + (it.error.isEmpty() ? "" : " • " + it.error);
                } else {
                    line = it.error.isEmpty() ? "Queued" : it.error;
                }
                h.tvDetail.setText(line); h.tvDetail.setTextColor(color);
                return cv;
            }
        };

        ListView lv = new ListView(activity);
        lv.setAdapter(adapter); lv.setDivider(new ColorDrawable(theme.outline));
        lv.setDividerHeight((int) Math.max(1, 0.75f * d));
        lv.setBackground(MorpheUiPrimitives.outlinedDrawable(theme.surfaceContainer, theme.cardBorder, (int) Math.max(1, d), 16 * d));
        MorpheUiPrimitives.clipToRoundedRect(lv, 16 * d);
        body.addView(lv, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f), 0, 0, 0, MorpheUiPrimitives.dp(d, 10)));

        // Footer Controls
        LinearLayout footer = MorpheUiPrimitives.row(activity, Gravity.CENTER_VERTICAL);
        TextView btnRetry = makeFooterButton(activity, "Retry Failed", theme.onPrimaryContainer, theme.primaryContainer, d);
        btnRetry.setVisibility(View.GONE);
        TextView btnPauseResume = makeFooterButton(activity, "Pause", theme.onPrimary, theme.primary, d);
        TextView btnCancel = makeFooterButton(activity, "Cancel Export", MorpheUiPrimitives.dangerFg(theme), MorpheUiPrimitives.dangerBg(theme), d);
        footer.addView(btnRetry); footer.addView(btnPauseResume); footer.addView(btnCancel);
        body.addView(footer);
        root.addView(body);

        Runnable openSettings = () -> { dialog.dismiss(); MorpheSettingsScreen.show(activity); };
        Runnable openToolkit = () -> { dialog.dismiss(); NativeToolkitDialog.show(activity); };

        Runnable refreshView = () -> {
            if (!dialog.isShowing() || !refreshInFlight.compareAndSet(false, true)) return;
            ExportSessionLedger.ItemStatus filter = selectedFilter[0];
            QUEUE_IO.execute(() -> {
                try {
                    MediaExportEngine eng = engineRef.get();
                    if (eng == null) { eng = MediaExportEngine.getInstance(activity); engineRef.set(eng); }
                    ExportSessionLedger.SessionSnapshot snap = eng.getSnapshot();
                    List<ExportSessionLedger.EntrySnapshot> rows = eng.getLedger().getSnapshots(filter);
                    handler.post(() -> {
                        if (!dialog.isShowing()) return;
                        int rem = snap.pendingCount + snap.activeCount;
                        boolean paused = snap.state == ExportSessionLedger.SessionState.PAUSED && rem > 0;
                        boolean running = snap.state == ExportSessionLedger.SessionState.RUNNING && rem > 0;
                        hubSlot.removeAllViews();
                        hubSlot.addView(MorpheUiPrimitives.buildHubSwitcher(activity, d, theme, MorpheUiPrimitives.HUB_QUEUE,
                                (running || paused) ? rem : 0, paused, openSettings, openToolkit, null));

                        String spd = snap.speedMBs >= 0.1 ? String.format(Locale.US, " • %.1f MB/s", snap.speedMBs) : "";
                        String eta = MediaExportEngine.formatEta(snap.etaSeconds);
                        String st = running ? "Downloading" : (snap.state == ExportSessionLedger.SessionState.PAUSED ? "Paused"
                                : (snap.state == ExportSessionLedger.SessionState.COMPLETED ? "Completed" : (snap.totalCount == 0 ? "Idle" : "Cancelled")));
                        tvSub.setText(st + " • " + snap.totalCount + " total items");
                        tvSummary.setText(String.format(Locale.US, "%d active • %d pending • %d done • %d failed\n%s / %s%s%s",
                                snap.activeCount, snap.pendingCount, snap.doneCount, snap.failedCount,
                                MediaExportEngine.formatBytes(snap.downloadedBytes), MediaExportEngine.formatBytes(snap.totalEstimatedBytes),
                                spd, eta.isEmpty() ? "" : " • " + eta));
                        overallBar.setProgress((int) Math.min(1000L, (snap.downloadedBytes * 1000L) / Math.max(1L, snap.totalEstimatedBytes)));

                        int[] counts = {snap.totalCount, snap.activeCount, snap.pendingCount, snap.doneCount, snap.failedCount};
                        for (int i = 0; i < filterPills.size(); i++) {
                            boolean act = FILTER_TARGETS[i] == selectedFilter[0];
                            TextView p = filterPills.get(i);
                            p.setText(FILTER_LABELS[i] + " (" + counts[i] + ")");
                            p.setTextColor(act ? theme.onPrimary : theme.textPrimary);
                            p.setBackground(MorpheUiPrimitives.ripplePillDrawable(act ? theme.primary : theme.surfaceContainer,
                                    0x225AE3CF, act ? theme.primary : theme.cardBorder, (int) Math.max(1, d), 12 * d));
                        }
                        displayed.clear(); displayed.addAll(rows); adapter.notifyDataSetChanged();

                        if (snap.state == ExportSessionLedger.SessionState.RUNNING) {
                            btnPauseResume.setVisibility(View.VISIBLE); btnPauseResume.setText("Pause");
                            btnCancel.setVisibility(View.VISIBLE); btnRetry.setVisibility(View.GONE);
                        } else if (paused) {
                            btnPauseResume.setVisibility(View.VISIBLE); btnPauseResume.setText("Resume");
                            btnCancel.setVisibility(View.VISIBLE); btnRetry.setVisibility(snap.failedCount > 0 ? View.VISIBLE : View.GONE);
                        } else {
                            btnPauseResume.setVisibility(View.GONE); btnCancel.setVisibility(View.GONE);
                            btnRetry.setVisibility(snap.failedCount > 0 ? View.VISIBLE : View.GONE);
                        }
                        footer.setVisibility(btnPauseResume.getVisibility() == View.VISIBLE
                                || btnCancel.getVisibility() == View.VISIBLE || btnRetry.getVisibility() == View.VISIBLE
                                ? View.VISIBLE : View.GONE);
                    });
                } finally { refreshInFlight.set(false); }
            });
        };

        for (int i = 0; i < FILTER_LABELS.length; i++) {
            final ExportSessionLedger.ItemStatus tgt = FILTER_TARGETS[i];
            TextView pill = MorpheUiPrimitives.createChipPill(activity, d, theme, FILTER_LABELS[i], false,
                    () -> { selectedFilter[0] = tgt; refreshView.run(); });
            filterPills.add(pill);
            filterRow.addView(pill, MorpheUiPrimitives.margins(
                    MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                    0, 0, MorpheUiPrimitives.dp(d, 8), 0));
        }

        btnPauseResume.setOnClickListener(v -> {
            MediaExportEngine eng = engineRef.get();
            if (eng == null) return;
            if (eng.getSnapshot().state == ExportSessionLedger.SessionState.RUNNING) ExportForegroundService.pauseExport(activity);
            else ExportForegroundService.resumeExport(activity);
            refreshView.run();
        });
        btnRetry.setOnClickListener(v -> {
            MediaExportEngine eng = engineRef.get();
            if (eng == null) return;
            QUEUE_IO.execute(() -> {
                if (eng.prepareRetryFailed()) handler.post(() -> {
                    ExportForegroundService.startExport(activity);
                    Toast.makeText(activity, "Retrying failed items...", Toast.LENGTH_SHORT).show();
                    refreshView.run();
                });
            });
        });
        btnCancel.setOnClickListener(v -> { ExportForegroundService.cancelExport(activity); refreshView.run(); });

        Runnable ticker = new Runnable() {
            @Override public void run() {
                if (!dialog.isShowing()) return;
                refreshView.run();
                handler.postDelayed(this, 750L);
            }
        };

        if (!isLarge) MorpheUiPrimitives.applyEdgeToEdgeInsets(root, topBar, body, sidePad, topBasePad, bottomBasePad, fallbackStatusPx);
        dialog.setOnDismissListener(dlg -> handler.removeCallbacksAndMessages(null));
        dialog.setContentView(root);
        dialog.show();
        if (isLarge) {
            PhenotypeFlagManager.applyAdaptiveDialogBounds(dialog, activity);
        } else if (win != null) {
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            win.setGravity(Gravity.CENTER);
        }
        handler.post(ticker);
    }

    private static TextView makeFooterButton(Activity a, String text, int fg, int bg, float d) {
        TextView tv = MorpheUiPrimitives.pad(MorpheUiPrimitives.tv(a, text, 13.5f, fg, true),
                MorpheUiPrimitives.dp(d, 14), MorpheUiPrimitives.dp(d, 10));
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setGravity(Gravity.CENTER); tv.setMinimumHeight(MorpheUiPrimitives.dp(d, 46));
        tv.setBackground(MorpheUiPrimitives.ripplePillDrawable(bg, 0x22FFFFFF, Color.TRANSPARENT, 0, 14 * d));
        tv.setLayoutParams(MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
                MorpheUiPrimitives.dp(d, 4), 0, MorpheUiPrimitives.dp(d, 4), 0));
        tv.setClickable(true); tv.setFocusable(true);
        return tv;
    }

    private static final class RowHolder {
        final TextView tvName, tvSize, tvDetail;
        RowHolder(TextView n, TextView s, TextView dt) { tvName = n; tvSize = s; tvDetail = dt; }
    }
}
