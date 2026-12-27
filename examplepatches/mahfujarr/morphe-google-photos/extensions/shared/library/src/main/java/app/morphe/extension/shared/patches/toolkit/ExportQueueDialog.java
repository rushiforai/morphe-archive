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
 * Full-screen (phone) / adaptive (tablet) OLED/Light Material 3 Queue & Status Viewer
 * matching Morphe Settings and Google Photos Toolkit window sizing, hub bar, and selection clarity.
 */
public final class ExportQueueDialog {

    private static final ExecutorService QUEUE_IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MorpheQueueIO");
        t.setDaemon(true);
        return t;
    });

    private ExportQueueDialog() {}

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        float density = activity.getResources().getDisplayMetrics().density;
        show(activity, density, Theme.get(activity));
    }

    public static void show(Activity activity, float density, Theme theme) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        final AtomicReference<MediaExportEngine> engineRef = new AtomicReference<>();
        final AtomicBoolean refreshInFlight = new AtomicBoolean(false);
        final Handler handler = new Handler(Looper.getMainLooper());
        final boolean isLarge = PhenotypeFlagManager.isLargeScreen(activity);

        Dialog dialog = isLarge
                ? new Dialog(activity)
                : new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        Window win = dialog.getWindow();
        if (win != null && !isLarge) {
            MorpheUiPrimitives.applyWindowChrome(win, theme);
            win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        int sidePad = (int) (16 * density);
        int topBasePad = (int) (8 * density);
        int bottomBasePad = (int) (16 * density);
        int fallbackStatusPx = MorpheUiPrimitives.resolveFallbackStatusBarHeight(activity, density);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (isLarge) {
            root.setBackground(MorpheUiPrimitives.outlinedDrawable(
                    theme.surface, theme.cardBorder, (int) Math.max(1, density), 28 * density));
            MorpheUiPrimitives.clipToRoundedRect(root, 28 * density);
        } else {
            root.setBackgroundColor(theme.surface);
        }

        // Top Bar (matching MorpheSettingsScreen & NativeToolkitDialog)
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(sidePad, isLarge ? (int) (12 * density) : (fallbackStatusPx + topBasePad), sidePad, (int) (6 * density));

        if (!isLarge) {
            Drawable backDrawable = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
            if (backDrawable == null) {
                backDrawable = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
            }
            View btnBack = MorpheUiPrimitives.createHeaderIconButton(
                    activity, backDrawable, density, theme, "Navigate back", dialog::dismiss);
            ((LinearLayout.LayoutParams) btnBack.getLayoutParams()).setMargins((int) (-8 * density), 0, (int) (4 * density), 0);
            topBar.addView(btnBack);
        }

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Export Queue");
        tvTitle.setTextSize(19f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextColor(theme.textPrimary);
        titleCol.addView(tvTitle);

        TextView tvStateSubtitle = new TextView(activity);
        tvStateSubtitle.setText("Loading the queue…");
        tvStateSubtitle.setTextSize(12f);
        tvStateSubtitle.setTextColor(theme.textSecondary);
        titleCol.addView(tvStateSubtitle);
        topBar.addView(titleCol);

        if (isLarge) {
            View btnClose = MorpheUiPrimitives.createHeaderIconButton(
                    activity,
                    new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary),
                    density, theme, "Close queue", dialog::dismiss);
            topBar.addView(btnClose);
        }
        root.addView(topBar);

        // Hub Switcher (Settings | Toolkit | Queue)
        final FrameLayout hubSlot = new FrameLayout(activity);
        LinearLayout.LayoutParams hubLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hubLp.setMargins(sidePad, (int) (2 * density), sidePad, (int) (10 * density));
        hubSlot.setLayoutParams(hubLp);
        root.addView(hubSlot);

        View topDivider = new View(activity);
        topDivider.setBackgroundColor(theme.outline);
        topDivider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1, density)));
        root.addView(topDivider);

        // Body container (receives side + bottom inset padding)
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(sidePad, (int) (12 * density), sidePad, bottomBasePad);
        body.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Summary Card
        LinearLayout summaryCard = new LinearLayout(activity);
        summaryCard.setOrientation(LinearLayout.VERTICAL);
        int scPad = (int) (14 * density);
        summaryCard.setPadding(scPad, scPad, scPad, scPad);
        summaryCard.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.headerCardBg, theme.cardBorder, (int) Math.max(1, density), 16 * density));
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scLp.bottomMargin = (int) (10 * density);
        summaryCard.setLayoutParams(scLp);

        TextView tvSummary = new TextView(activity);
        tvSummary.setTextSize(13f);
        tvSummary.setTextColor(theme.textPrimary);
        tvSummary.setLineSpacing(2 * density, 1.2f);
        summaryCard.addView(tvSummary);

        ProgressBar overallBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        overallBar.setMax(1000);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            overallBar.setProgressTintList(ColorStateList.valueOf(theme.primary));
            overallBar.setProgressBackgroundTintList(ColorStateList.valueOf(theme.card));
        }
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (7 * density));
        barLp.topMargin = (int) (10 * density);
        overallBar.setLayoutParams(barLp);
        summaryCard.addView(overallBar);
        body.addView(summaryCard);

        // Filter Chips: All | Active | Pending | Done | Failed
        final ExportSessionLedger.ItemStatus[] selectedFilter = new ExportSessionLedger.ItemStatus[]{null};
        final List<TextView> filterPills = new ArrayList<>();
        final String[] filterLabels = {"All", "Active", "Pending", "Done", "Failed"};
        final ExportSessionLedger.ItemStatus[] filterTargets = {
                null,
                ExportSessionLedger.ItemStatus.ACTIVE,
                ExportSessionLedger.ItemStatus.PENDING,
                ExportSessionLedger.ItemStatus.PUBLISHED,
                ExportSessionLedger.ItemStatus.FAILED
        };

        HorizontalScrollView hFilterScroll = new HorizontalScrollView(activity);
        hFilterScroll.setHorizontalScrollBarEnabled(false);
        hFilterScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout filterRow = new LinearLayout(activity);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        hFilterScroll.addView(filterRow);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.bottomMargin = (int) (10 * density);
        hFilterScroll.setLayoutParams(hLp);
        body.addView(hFilterScroll);

        // Recycled ListView
        final List<ExportSessionLedger.EntrySnapshot> displayed = new ArrayList<>();
        BaseAdapter adapter = new BaseAdapter() {
            @Override public int getCount() { return displayed.size(); }
            @Override public Object getItem(int pos) { return displayed.get(pos); }
            @Override public long getItemId(int pos) { return pos; }

            @Override
            public View getView(int pos, View convertView, ViewGroup parent) {
                RowHolder holder;
                if (convertView == null) {
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.VERTICAL);
                    row.setMinimumHeight((int) (56 * density));
                    row.setPadding((int) (14 * density), (int) (10 * density), (int) (14 * density), (int) (10 * density));

                    LinearLayout top = new LinearLayout(activity);
                    top.setOrientation(LinearLayout.HORIZONTAL);
                    top.setGravity(Gravity.CENTER_VERTICAL);

                    TextView tvName = new TextView(activity);
                    tvName.setTextSize(13.5f);
                    tvName.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    tvName.setTextColor(theme.textPrimary);
                    tvName.setSingleLine(true);
                    tvName.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                    tvName.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    top.addView(tvName);

                    TextView tvSize = new TextView(activity);
                    tvSize.setTextSize(12f);
                    tvSize.setTextColor(theme.textSecondary);
                    tvSize.setPadding((int) (8 * density), 0, 0, 0);
                    top.addView(tvSize);

                    TextView tvDetail = new TextView(activity);
                    tvDetail.setTextSize(12f);
                    tvDetail.setPadding(0, (int) (3 * density), 0, 0);

                    row.addView(top);
                    row.addView(tvDetail);

                    holder = new RowHolder(tvName, tvSize, tvDetail);
                    row.setTag(holder);
                    convertView = row;
                } else {
                    holder = (RowHolder) convertView.getTag();
                }

                ExportSessionLedger.EntrySnapshot item = displayed.get(pos);
                holder.tvName.setText(item.filename);
                holder.tvSize.setText(item.totalBytes > 0L ? MediaExportEngine.formatBytes(item.totalBytes) : "");

                String statusLine;
                int statusColor = theme.textSecondary;
                if (item.status == ExportSessionLedger.ItemStatus.ACTIVE) {
                    int pct = item.totalBytes > 0L ? (int) Math.min(100L, (item.bytesDownloaded * 100L) / item.totalBytes) : 0;
                    statusLine = "Downloading • " + MediaExportEngine.formatBytes(item.bytesDownloaded)
                            + (item.totalBytes > 0L ? " (" + pct + "%)" : "");
                    statusColor = theme.primary;
                } else if (item.status == ExportSessionLedger.ItemStatus.PUBLISHED) {
                    statusLine = "Saved to device";
                    statusColor = MorpheUiPrimitives.successFg(theme);
                } else if (item.status == ExportSessionLedger.ItemStatus.FAILED) {
                    statusLine = "Failed" + (item.error.isEmpty() ? "" : ": " + item.error);
                    statusColor = MorpheUiPrimitives.dangerFg(theme);
                } else if (item.bytesDownloaded > 0L) {
                    statusLine = "Paused (" + MediaExportEngine.formatBytes(item.bytesDownloaded) + " saved)"
                            + (item.error.isEmpty() ? "" : " • " + item.error);
                } else {
                    statusLine = item.error.isEmpty() ? "Queued" : item.error;
                }
                holder.tvDetail.setText(statusLine);
                holder.tvDetail.setTextColor(statusColor);
                return convertView;
            }
        };

        ListView listView = new ListView(activity);
        listView.setAdapter(adapter);
        listView.setDivider(new ColorDrawable(theme.outline));
        listView.setDividerHeight((int) Math.max(1, 0.75f * density));
        listView.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.surfaceContainer, theme.cardBorder, (int) Math.max(1, density), 16 * density));
        MorpheUiPrimitives.clipToRoundedRect(listView, 16 * density);
        LinearLayout.LayoutParams lvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lvLp.bottomMargin = (int) (10 * density);
        listView.setLayoutParams(lvLp);
        body.addView(listView);

        // Footer Controls (46dp height, balanced weights)
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);

        TextView btnRetryFailed = makeFooterButton(activity, "Retry Failed", theme.onPrimaryContainer, theme.primaryContainer, density);
        btnRetryFailed.setVisibility(View.GONE);
        footer.addView(btnRetryFailed);

        TextView btnPauseResume = makeFooterButton(activity, "Pause", theme.onPrimary, theme.primary, density);
        footer.addView(btnPauseResume);

        TextView btnCancel = makeFooterButton(activity, "Cancel Export",
                MorpheUiPrimitives.dangerFg(theme), MorpheUiPrimitives.dangerBg(theme), density);
        footer.addView(btnCancel);

        body.addView(footer);
        root.addView(body);

        Runnable openSettings = () -> {
            dialog.dismiss();
            MorpheSettingsScreen.show(activity);
        };
        Runnable openToolkit = () -> {
            dialog.dismiss();
            NativeToolkitDialog.show(activity);
        };

        Runnable refreshView = () -> {
            if (!dialog.isShowing() || !refreshInFlight.compareAndSet(false, true)) return;
            final ExportSessionLedger.ItemStatus filter = selectedFilter[0];
            QUEUE_IO.execute(() -> {
                try {
                    MediaExportEngine engine = engineRef.get();
                    if (engine == null) {
                        engine = MediaExportEngine.getInstance(activity);
                        engineRef.set(engine);
                    }
                    final ExportSessionLedger.SessionSnapshot snap = engine.getSnapshot();
                    final List<ExportSessionLedger.EntrySnapshot> rows = engine.getLedger().getSnapshots(filter);
                    handler.post(() -> {
                        if (!dialog.isShowing()) return;
                        int remaining = snap.pendingCount + snap.activeCount;
                        boolean isPaused = snap.state == ExportSessionLedger.SessionState.PAUSED && remaining > 0;
                        boolean isRunning = snap.state == ExportSessionLedger.SessionState.RUNNING && remaining > 0;

                        hubSlot.removeAllViews();
                        hubSlot.addView(MorpheUiPrimitives.buildHubSwitcher(
                                activity, density, theme, MorpheUiPrimitives.HUB_QUEUE,
                                (isRunning || isPaused) ? remaining : 0, isPaused,
                                openSettings, openToolkit, null));

                        String speedStr = snap.speedMBs >= 0.1 ? String.format(Locale.US, " • %.1f MB/s", snap.speedMBs) : "";
                        String etaStr = MediaExportEngine.formatEta(snap.etaSeconds);
                        String stateStr = snap.state == ExportSessionLedger.SessionState.RUNNING
                                ? "Downloading"
                                : (snap.state == ExportSessionLedger.SessionState.PAUSED ? "Paused"
                                : (snap.state == ExportSessionLedger.SessionState.COMPLETED ? "Completed"
                                : (snap.totalCount == 0 ? "Idle" : "Cancelled")));

                        tvStateSubtitle.setText(stateStr + " • " + snap.totalCount + " total items");
                        tvSummary.setText(String.format(Locale.US,
                                "%d active • %d pending • %d done • %d failed\n%s / %s%s%s",
                                snap.activeCount, snap.pendingCount, snap.doneCount, snap.failedCount,
                                MediaExportEngine.formatBytes(snap.downloadedBytes),
                                MediaExportEngine.formatBytes(snap.totalEstimatedBytes),
                                speedStr,
                                etaStr.isEmpty() ? "" : " • " + etaStr));

                        overallBar.setProgress((int) Math.min(1000L,
                                (snap.downloadedBytes * 1000L) / Math.max(1L, snap.totalEstimatedBytes)));

                        int[] counts = {snap.totalCount, snap.activeCount, snap.pendingCount, snap.doneCount, snap.failedCount};
                        for (int i = 0; i < filterPills.size(); i++) {
                            boolean active = filterTargets[i] == selectedFilter[0];
                            TextView pill = filterPills.get(i);
                            pill.setText(filterLabels[i] + " (" + counts[i] + ")");
                            int fg = active ? theme.onPrimary : theme.textPrimary;
                            int fill = active ? theme.primary : theme.surfaceContainer;
                            int stroke = active ? theme.primary : theme.cardBorder;
                            pill.setTextColor(fg);
                            pill.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                                    fill, 0x225AE3CF, stroke, (int) Math.max(1, density), 12 * density));
                        }

                        displayed.clear();
                        displayed.addAll(rows);
                        adapter.notifyDataSetChanged();

                        if (snap.state == ExportSessionLedger.SessionState.RUNNING) {
                            btnPauseResume.setVisibility(View.VISIBLE);
                            btnPauseResume.setText("Pause");
                            btnCancel.setVisibility(View.VISIBLE);
                            btnRetryFailed.setVisibility(View.GONE);
                        } else if (snap.state == ExportSessionLedger.SessionState.PAUSED && remaining > 0) {
                            btnPauseResume.setVisibility(View.VISIBLE);
                            btnPauseResume.setText("Resume");
                            btnCancel.setVisibility(View.VISIBLE);
                            btnRetryFailed.setVisibility(snap.failedCount > 0 ? View.VISIBLE : View.GONE);
                        } else {
                            btnPauseResume.setVisibility(View.GONE);
                            btnCancel.setVisibility(View.GONE);
                            btnRetryFailed.setVisibility(snap.failedCount > 0 ? View.VISIBLE : View.GONE);
                        }
                        footer.setVisibility(
                                btnPauseResume.getVisibility() == View.VISIBLE
                                        || btnCancel.getVisibility() == View.VISIBLE
                                        || btnRetryFailed.getVisibility() == View.VISIBLE
                                        ? View.VISIBLE : View.GONE);
                    });
                } finally {
                    refreshInFlight.set(false);
                }
            });
        };

        for (int i = 0; i < filterLabels.length; i++) {
            final ExportSessionLedger.ItemStatus target = filterTargets[i];
            TextView pill = new TextView(activity);
            pill.setText(filterLabels[i]);
            pill.setTextSize(12.5f);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            pill.setGravity(Gravity.CENTER);
            pill.setMinimumHeight((int) (40 * density));
            pill.setPadding((int) (14 * density), (int) (8 * density), (int) (14 * density), (int) (8 * density));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = (int) (8 * density);
            pill.setLayoutParams(lp);
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setOnClickListener(v -> {
                selectedFilter[0] = target;
                refreshView.run();
            });
            filterPills.add(pill);
            filterRow.addView(pill);
        }

        btnPauseResume.setOnClickListener(v -> {
            MediaExportEngine engine = engineRef.get();
            if (engine == null) return;
            ExportSessionLedger.SessionState st = engine.getSnapshot().state;
            if (st == ExportSessionLedger.SessionState.RUNNING) {
                ExportForegroundService.pauseExport(activity);
            } else {
                ExportForegroundService.resumeExport(activity);
            }
            refreshView.run();
        });

        btnRetryFailed.setOnClickListener(v -> {
            MediaExportEngine engine = engineRef.get();
            if (engine == null) return;
            QUEUE_IO.execute(() -> {
                if (engine.prepareRetryFailed()) {
                    handler.post(() -> {
                        ExportForegroundService.startExport(activity);
                        Toast.makeText(activity, "Retrying failed items...", Toast.LENGTH_SHORT).show();
                        refreshView.run();
                    });
                }
            });
        });

        btnCancel.setOnClickListener(v -> {
            ExportForegroundService.cancelExport(activity);
            refreshView.run();
        });

        final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                if (!dialog.isShowing()) return;
                refreshView.run();
                handler.postDelayed(this, 750L);
            }
        };

        if (!isLarge) {
            MorpheUiPrimitives.applyEdgeToEdgeInsets(
                    root, topBar, body, sidePad, topBasePad, bottomBasePad, fallbackStatusPx);
        }

        dialog.setOnDismissListener(d -> handler.removeCallbacksAndMessages(null));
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

    private static TextView makeFooterButton(Activity activity, String text, int fg, int bg, float density) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(13.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setTextColor(fg);
        tv.setGravity(Gravity.CENTER);
        tv.setMinimumHeight((int) (46 * density));
        tv.setPadding((int) (14 * density), (int) (10 * density), (int) (14 * density), (int) (10 * density));
        tv.setBackground(MorpheUiPrimitives.ripplePillDrawable(bg, 0x22FFFFFF, Color.TRANSPARENT, 0, 14 * density));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins((int) (4 * density), 0, (int) (4 * density), 0);
        tv.setLayoutParams(lp);
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private static final class RowHolder {
        final TextView tvName;
        final TextView tvSize;
        final TextView tvDetail;

        RowHolder(TextView tvName, TextView tvSize, TextView tvDetail) {
            this.tvName = tvName;
            this.tvSize = tvSize;
            this.tvDetail = tvDetail;
        }
    }
}
