package app.morphe.extension.shared.patches.backup.health;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Keeps the Backup Health history in an app-private preference file and shows it.
 *
 * <p>Contract: nothing is read or written while Backup Health is off. The file is touched when
 * Google Photos' home screen opens (one read-only count on a worker thread, at most once every
 * {@link #AUTO_MIN_GAP_MS}), when the user opens the "Not backed up" list, starts a retry, or
 * opens or clears the history. No timer, service or receiver records anything, so nothing runs
 * while Photos is closed.
 */
public final class BackupHistoryStore {

    private static final String PREFS_NAME = "morphe_backup_health";
    private static final String KEY_HISTORY = "history_v1";
    private static final Object LOCK = new Object();
    /** Wait this long after the home screen opens, so the count never competes with app start. */
    static final long AUTO_DELAY_MS = 6000L;
    /** Re-opening Photos sooner than this does not count again. */
    static final long AUTO_MIN_GAP_MS = 30L * 60L * 1000L;
    private static volatile long lastAutoRecordMs;

    private BackupHistoryStore() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static BackupHistory.State load(Context context) {
        try { return BackupHistory.decode(prefs(context).getString(KEY_HISTORY, null)); } catch (Throwable t) { return new BackupHistory.State(); }
    }

    private static void save(Context context, BackupHistory.State state) {
        BackupHistory.prune(state, System.currentTimeMillis(), TimeZone.getDefault());
        if (state.isEmpty()) prefs(context).edit().remove(KEY_HISTORY).apply();
        else prefs(context).edit().putString(KEY_HISTORY, BackupHistory.encode(state)).apply();
    }

    /**
     * Called off the UI thread after a successful scan: restores saved attempt counts, records
     * today's count and re-checks the items of earlier retries (read-only).
     */
    public static void onScan(Context context, BackupPendingScanner.Result result) {
        if (context == null || result == null || !result.error.isEmpty() || !BackupHealth.isEnabled(context)) return;
        try {
            synchronized (LOCK) {
                BackupHistory.State state = load(context);
                long now = System.currentTimeMillis();
                BackupHistory.prune(state, now, TimeZone.getDefault());
                BackupPendingPlanner.restoreAttempts(BackupHistory.attemptCounts(state));
                BackupHistory.recordDay(state, BackupHistory.dayOf(now, TimeZone.getDefault()), result.totalNotBackedUp, result.localTotal);
                for (BackupHistory.Retry retry : state.retries) {
                    if (!retry.accepted || retry.keys.isEmpty()) continue;
                    int[] found = BackupPendingScanner.checkKeys(context, retry.keys);
                    if (found != null) BackupHistory.resolveRetry(retry, found[0], found[1]);
                }
                save(context, state);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Patch hook, first instruction of {@code HomeActivity.onCreate}: records today's count while
     * Google Photos is open. With Backup Health off this reads one preference and returns. The
     * count is skipped when the home screen was closed again before the delay ran out.
     */
    public static void onAppOpened(Activity activity) {
        try {
            if (activity == null) return;
            final Context app = activity.getApplicationContext();
            if (app == null || !BackupHealth.isEnabled(app)) return;
            long now = SystemClock.elapsedRealtime();
            if (lastAutoRecordMs != 0 && now - lastAutoRecordMs < AUTO_MIN_GAP_MS) return;
            lastAutoRecordMs = now;
            final WeakReference<Activity> home = new WeakReference<>(activity);
            Utils.runOnMainThreadDelayed(() -> {
                Activity a = home.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) { lastAutoRecordMs = 0; return; }
                Utils.runOnBackgroundThread(() -> {
                    try {
                        if (BackupHealth.isEnabled(app)) onScan(app, BackupPendingScanner.scan(app));
                    } catch (Throwable ignored) {}
                });
            }, AUTO_DELAY_MS);
        } catch (Throwable ignored) {}
    }

    /** Called off the UI thread after the user started a retry. */
    public static void onRetry(Context context, List<String> keys, boolean accepted) {
        if (context == null || !BackupHealth.isEnabled(context)) return;
        try {
            synchronized (LOCK) {
                BackupHistory.State state = load(context);
                BackupHistory.recordRetry(state, System.currentTimeMillis(), keys, accepted);
                save(context, state);
            }
        } catch (Throwable ignored) {}
    }

    public static void clear(Context context) {
        synchronized (LOCK) {
            prefs(context).edit().remove(KEY_HISTORY).apply();
            BackupPendingPlanner.resetAttempts();
        }
    }

    public static void show(Activity activity, Theme theme) {
        if (!BackupHealth.isEnabled(activity)) {
            Toast.makeText(activity, "Turn on Backup Health first", Toast.LENGTH_SHORT).show();
            return;
        }
        float d = activity.getResources().getDisplayMetrics().density;
        final Context app = activity.getApplicationContext();
        android.util.DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, Math.max(220, (int) (dm.heightPixels / d * 0.55f)));
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 12));
        scroll.addView(layout);
        final float[][] bars = new float[1][];
        final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setColor(theme.primary);
        final RectF barRect = new RectF();
        final View chart = new View(activity) {
            @Override protected void onDraw(Canvas canvas) {
                float[] h = bars[0];
                if (h == null || h.length == 0) return;
                float slot = getWidth() / (float) BackupHistory.MAX_CHART_BARS, gap = Math.max(1f, slot * 0.2f), radius = Math.min(3 * d, (slot - gap) / 2f);
                float left = getWidth() - slot * h.length;
                for (int i = 0; i < h.length; i++) {
                    float top = getHeight() * (1f - h[i]);
                    if (h[i] <= 0f) top = getHeight() - Math.max(1f, d);
                    barRect.set(left + i * slot + gap / 2f, top, left + (i + 1) * slot - gap / 2f, getHeight());
                    canvas.drawRoundRect(barRect, radius, radius, barPaint);
                }
            }
        };
        chart.setVisibility(View.GONE);
        layout.addView(chart, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, MorpheUiPrimitives.dp(d, 72)),
                0, MorpheUiPrimitives.dp(d, 4), 0, MorpheUiPrimitives.dp(d, 4)));
        final TextView caption = MorpheUiPrimitives.tv(activity, "", 11.5f, theme.textSecondary);
        caption.setVisibility(View.GONE);
        layout.addView(caption, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, MorpheUiPrimitives.dp(d, 10)));
        TextView body = MorpheUiPrimitives.bodyTv(activity, "Reading history…", 12.5f, theme.textPrimary);
        layout.addView(body);
        final String[] text = new String[1];
        TextView copy = MorpheUiPrimitives.pillButton(activity, d, theme, "Copy", false, () -> {
            if (text[0] != null) MorpheUiPrimitives.copyToClipboard(app, "Backup Health history", text[0], "History copied");
        });
        layout.addView(copy, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 12), 0, 0));

        MorpheUiPrimitives.createM3ActionDialog(activity, "Backup history", scroll, "Clear history", () -> {
            clear(app);
            Toast.makeText(app, "Backup history cleared", Toast.LENGTH_SHORT).show();
        }, true).show();

        Utils.runOnBackgroundThread(() -> {
            // Opening the history counts as a visit too: today is recorded and earlier retries are re-checked.
            BackupPendingScanner.Result scan = null;
            try { scan = BackupPendingScanner.scan(app); onScan(app, scan); } catch (Throwable ignored) {}
            String report, captionText;
            float[] heights;
            Set<String> waiting;
            synchronized (LOCK) {
                BackupHistory.State state = load(app);
                report = BackupHistory.formatReport(state, TimeZone.getDefault());
                heights = BackupHistory.chartHeights(BackupHistory.chartValues(state, BackupHistory.MAX_CHART_BARS));
                captionText = BackupHistory.chartCaption(state, BackupHistory.MAX_CHART_BARS);
                waiting = BackupHistory.waitingKeys(state);
            }
            // Names of the items still waiting come from the live list and are never stored.
            List<String> names = new ArrayList<>();
            if (scan != null && scan.error.isEmpty() && !waiting.isEmpty()) {
                for (BackupPendingPlanner.Item item : scan.items) {
                    if (!waiting.contains(item.dedupKey)) continue;
                    names.add(item.filename + " | " + BackupPendingPlanner.formatSize(item.sizeBytes) + " | " + item.folder);
                }
            }
            final String shown = report + BackupHistory.formatStillWaiting(names, waiting.size());
            final float[] shownBars = heights;
            final String shownCaption = captionText;
            Utils.runOnMainThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                text[0] = shown;
                body.setText(shown);
                if (!shownCaption.isEmpty()) {
                    bars[0] = shownBars;
                    caption.setText(shownCaption);
                    chart.setVisibility(View.VISIBLE);
                    caption.setVisibility(View.VISIBLE);
                    chart.invalidate();
                }
            });
        });
    }
}
