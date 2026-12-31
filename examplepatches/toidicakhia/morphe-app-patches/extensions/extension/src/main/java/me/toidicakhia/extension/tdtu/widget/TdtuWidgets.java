/*
 * The widget set, per-widget options and row/countdown rules follow Calendula by Jean-Luc Makiola
 * (https://codeberg.org/jlmakiola/calendula, GPL-3.0-or-later), reimplemented in Java for TDTU.
 */
package me.toidicakhia.extension.tdtu.widget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuSettingsTile;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient.ScheduleSnapshot;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;

/** Finds, refreshes and schedules the placed widgets, and builds the intents they send. */
public final class TdtuWidgets {

    public static final String CONFIG_ACTIVITY_CLASS =
            "me.toidicakhia.extension.tdtu.widget.TdtuWidgetConfigActivity";

    static final String ACTION_TICK = "me.toidicakhia.tdtu.widget.TICK";
    static final String ACTION_REFRESH = "me.toidicakhia.tdtu.widget.REFRESH";
    static final String ACTION_MONTH = "me.toidicakhia.tdtu.widget.MONTH";
    static final String EXTRA_DELTA = "delta";

    private static final String TAG = "TdtuWidgets";
    private static final long MINUTE_MS = 60_000L;
    private static final long TICK_WINDOW_MS = 600_000L;

    // Activity request codes from 0 up belong to dates, see openSchedule().
    private static final int REQUEST_OPEN_APP = -1;
    private static final int REQUEST_LIST_TEMPLATE = -2;

    public enum Kind {
        AGENDA(TdtuWidgetProvider.Agenda.class, "widget_agenda", 180, 150),
        MONTH(TdtuWidgetProvider.Month.class, "widget_month", 250, 220),
        TODAY(TdtuWidgetProvider.Today.class, "widget_today", 250, 56),
        WEEK(TdtuWidgetProvider.Week.class, "widget_week", 250, 40),
        COUNTDOWN(TdtuWidgetProvider.Countdown.class, "widget_countdown", 180, 40);

        public final Class<? extends TdtuWidgetProvider> receiver;
        /** Key of the display name in TdtuM3eStrings. */
        public final String nameKey;
        /** Size in dp when the launcher reports none. */
        final int defaultWidth;
        final int defaultHeight;

        Kind(Class<? extends TdtuWidgetProvider> receiver, String nameKey, int width, int height) {
            this.receiver = receiver;
            this.nameKey = nameKey;
            this.defaultWidth = width;
            this.defaultHeight = height;
        }

        boolean hasList() {
            return this == AGENDA || this == TODAY;
        }
    }

    // A network load can take a minute, so it must not hold up month steps, ticks or a logout.
    private static final ScheduledExecutorService RENDER = Executors.newSingleThreadScheduledExecutor();
    private static final AtomicBoolean CACHE_REDRAW_PENDING = new AtomicBoolean();
    private static final ExecutorService NETWORK = Executors.newSingleThreadExecutor();

    private TdtuWidgets() {
    }

    // ---- placed widgets ----

    public static int[] ids(Context ctx, Kind kind) {
        AppWidgetManager manager = AppWidgetManager.getInstance(ctx);
        return manager == null // Device without widget support.
                ? new int[0]
                : manager.getAppWidgetIds(new ComponentName(ctx, kind.receiver));
    }

    /** Null if the id is unknown or not one of our widgets. */
    public static Kind kindOf(Context ctx, int widgetId) {
        AppWidgetManager manager = AppWidgetManager.getInstance(ctx);
        AppWidgetProviderInfo info = manager != null ? manager.getAppWidgetInfo(widgetId) : null;
        if (info != null && ctx.getPackageName().equals(info.provider.getPackageName())) {
            for (Kind kind : Kind.values()) {
                if (kind.receiver.getName().equals(info.provider.getClassName())) {
                    return kind;
                }
            }
        }
        return null;
    }

    /** {@code {width, height}} in dp. */
    public static int[] portraitSize(Context ctx, Kind kind, int widgetId) {
        Bundle sizes = AppWidgetManager.getInstance(ctx).getAppWidgetOptions(widgetId);
        return size(sizes, kind,
                AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
    }

    static int[] landscapeSize(Context ctx, Kind kind, int widgetId) {
        Bundle sizes = AppWidgetManager.getInstance(ctx).getAppWidgetOptions(widgetId);
        return size(sizes, kind,
                AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT);
    }

    private static int[] size(Bundle sizes, Kind kind, String widthKey, String heightKey) {
        int width = sizes.getInt(widthKey);
        int height = sizes.getInt(heightKey);
        return new int[]{width > 0 ? width : kind.defaultWidth, height > 0 ? height : kind.defaultHeight};
    }

    // ---- refresh ----

    /** Cache writes can arrive in bursts, including after the host has already paused. */
    public static void requestCacheRedraw(Context context) {
        if (context == null || (TdtuRuntimeConfig.appliedPatchesMask & TdtuRuntimeConfig.BIT_WIDGETS) == 0
                || !CACHE_REDRAW_PENDING.compareAndSet(false, true)) {
            return;
        }
        RENDER.schedule(() -> {
            CACHE_REDRAW_PENDING.set(false);
            renderFromCache(context, EnumSet.allOf(Kind.class));
        }, 150, TimeUnit.MILLISECONDS);
    }

    /** For a caller about to end the process: draws now and waits, for a bounded time. */
    public static void redrawBeforeExit(Context context) {
        if ((TdtuRuntimeConfig.appliedPatchesMask & TdtuRuntimeConfig.BIT_WIDGETS) == 0) {
            return;
        }
        try {
            RENDER.submit(() -> {
                renderFromCache(context, EnumSet.allOf(Kind.class));
            }).get(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException e) {
            Log.w(TAG, "Widgets not redrawn before exit", e);
        }
    }

    /**
     * Redraws the placed widgets of these kinds from the cache, then, if {@code network}, loads
     * and redraws all kinds. Returns at once; {@code done} (may be null) runs last, on another thread.
     */
    public static void refresh(
            Context context, final Set<Kind> kinds, final boolean network, final boolean force,
            final Runnable done
    ) {
        final Context ctx = context.getApplicationContext();
        RENDER.execute(() -> {
            // "Manual only" means no background traffic, not even for data never loaded before.
            ScheduleSnapshot shown = renderFromCache(ctx, kinds);
            if (shown == null || !network || (!force && TdtuRuntimeConfig.m3eRefreshIntervalMinutes <= 0)) {
                finish(done);
                return;
            }
            NETWORK.execute(() -> {
                try {
                    TdtuM3eApiClient.getInstance().loadScheduleSnapshot(true, force, shown.listIdentity);
                } catch (Throwable t) {
                    Log.w(TAG, "Schedule load failed", t);
                }
                RENDER.execute(() -> {
                    // Reads the cache again: the student may have signed out since the load. All
                    // kinds, because the load itself may have ended the session.
                    renderFromCache(ctx, EnumSet.allOf(Kind.class));
                    finish(done);
                });
            });
        });
    }

    private static void finish(Runnable done) {
        if (done != null) {
            done.run();
        }
    }

    /** Also re-arms the tick. Returns the signed-in snapshot eligible for a network refresh. */
    private static ScheduleSnapshot renderFromCache(Context ctx, Set<Kind> kinds) {
        try {
            AlarmManager alarms = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            PendingIntent tick = action(ctx, ACTION_TICK, 0, 0);
            boolean placed = false;
            for (Kind kind : Kind.values()) {
                placed |= ids(ctx, kind).length > 0;
            }
            if (!placed) {
                if (alarms != null) {
                    alarms.cancel(tick);
                }
                return null;
            }
            ScheduleSnapshot snapshot = loadCached(ctx);
            if (!snapshot.isCurrent()) {
                requestCacheRedraw(ctx);
                return null;
            }
            // Read the clock before drawing, so a minute passing meanwhile is not missed.
            long minute = System.currentTimeMillis() / MINUTE_MS;
            String today = TdtuTodayScheduleEngine.todayIsoDateVietnam();
            int now = TdtuM3eModels.currentMinutesOfDayVietnam();
            for (Kind kind : kinds) {
                for (int id : ids(ctx, kind)) {
                    try {
                        update(ctx, kind, id, snapshot);
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not draw a " + kind + " widget", t);
                    }
                }
            }
            List<TdtuWidgetLogic.Event> countdowns = new ArrayList<>();
            boolean everyMinute = false;
            for (int id : ids(ctx, Kind.COUNTDOWN)) {
                TdtuWidgetLogic.Event event = TdtuWidgetLogic.countdownEvent(
                        snapshot, today, now, TdtuWidgetOptions.load(ctx, Kind.COUNTDOWN, id));
                countdowns.add(event);
                // Without a countdown Chronometer the last hour is plain text.
                everyMinute |= Build.VERSION.SDK_INT < 24 && event != null
                        && TdtuWidgetLogic.countdown(event, today, now).unit == TdtuWidgetLogic.Unit.CLOCK;
            }
            int change = everyMinute
                    ? 1 : TdtuWidgetLogic.nextChange(snapshot, today, now, countdowns);
            long at = (minute + change) * MINUTE_MS;
            if (exact(alarms)) {
                alarms.setExact(AlarmManager.RTC, at, tick);
            } else {
                alarms.setWindow(AlarmManager.RTC, at, TICK_WINDOW_MS, tick);
            }
            return snapshot.signedIn && snapshot.isCurrent() ? snapshot : null;
        } catch (Throwable t) {
            Log.w(TAG, "Widget refresh failed", t);
            return null;
        }
    }

    static boolean exact(AlarmManager alarms) {
        return Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms();
    }

    /** Loads settings, session and language too. Call off the main thread. */
    static ScheduleSnapshot loadCached(Context ctx) {
        return loadCached(ctx, null);
    }

    static ScheduleSnapshot loadCached(Context ctx, String listIdentity) {
        TdtuPreferences.init(ctx);
        return TdtuM3eApiClient.getInstance(ctx).loadScheduleSnapshot(false, false, listIdentity);
    }

    private static void update(Context ctx, Kind kind, int id, ScheduleSnapshot snapshot) {
        if (!snapshot.isCurrent()) {
            return;
        }
        TdtuWidgetOptions options = TdtuWidgetOptions.load(ctx, kind, id);
        int[] size = portraitSize(ctx, kind, id);
        RemoteViews portrait = TdtuWidgetRenderer.render(
                ctx, kind, id, options, snapshot, size[0], size[1], false);
        size = landscapeSize(ctx, kind, id);
        RemoteViews publication = new RemoteViews(TdtuWidgetRenderer.render(
                ctx, kind, id, options, snapshot, size[0], size[1], false), portrait);
        AppWidgetManager manager = AppWidgetManager.getInstance(ctx);
        snapshot.runIfCurrent(() -> {
            manager.updateAppWidget(id, publication);
            if (kind.hasList()) {
                manager.notifyAppWidgetViewDataChanged(id, TdtuWidgetRenderer.listId(ctx));
            }
        });
    }

    // ---- month shown by a Month widget ----

    static String monthKey(int id) {
        return "m_" + id;
    }

    /** As {@link TdtuWidgetLogic#monthIndex}. */
    static int shownMonth(Context ctx, int id, int current) {
        return prefs(ctx).getInt(monthKey(id), current);
    }

    /** Delta 0 goes back to following today. */
    static void stepMonth(Context ctx, int id, int delta) {
        int current = TdtuWidgetLogic.monthIndex(TdtuTodayScheduleEngine.todayIsoDateVietnam());
        int next = delta == 0 ? current : shownMonth(ctx, id, current) + delta;
        SharedPreferences.Editor editor = prefs(ctx).edit();
        if (next == current) {
            editor.remove(monthKey(id));
        } else {
            editor.putInt(monthKey(id), next);
        }
        editor.apply();
    }

    static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(TdtuWidgetOptions.PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ---- intents ----

    // Never put data on these activity intents: Flutter treats it as a deep-link route.

    private static Intent appIntent(Context ctx) {
        return new Intent(Intent.ACTION_MAIN)
                .setClassName(ctx.getPackageName(), TdtuSettingsTile.MAIN_ACTIVITY_CLASS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    }

    /** Extras that make the app open its schedule on a date; also the fill-in for list rows. */
    static Intent scheduleExtras(Intent intent, String iso, boolean exams) {
        return intent
                .putExtra(TdtuM3eHost.EXTRA_OPEN_TAB, TdtuM3eHost.TAB_SCHEDULE)
                .putExtra(TdtuM3eHost.EXTRA_OPEN_DATE, iso)
                .putExtra(TdtuM3eHost.EXTRA_OPEN_EXAMS, exams);
    }

    static PendingIntent openApp(Context ctx) {
        return PendingIntent.getActivity(ctx, REQUEST_OPEN_APP, appIntent(ctx),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static PendingIntent openSchedule(Context ctx, String iso, boolean exams) {
        int epochDay = TdtuM3eModels.diffDaysIso("1970-01-01", iso);
        return PendingIntent.getActivity(ctx, epochDay * 2 + (exams ? 1 : 0),
                scheduleExtras(appIntent(ctx), iso, exams),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Rows add {@link #scheduleExtras}, which needs a mutable intent. */
    static PendingIntent listTemplate(Context ctx) {
        return PendingIntent.getActivity(ctx, REQUEST_LIST_TEMPLATE, appIntent(ctx),
                PendingIntent.FLAG_UPDATE_CURRENT
                        | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0));
    }

    /** Broadcast to our own receiver; {@code delta} is -1, 0 or 1. */
    static PendingIntent action(Context ctx, String action, int id, int delta) {
        Intent intent = new Intent(action)
                .setClass(ctx, Kind.AGENDA.receiver)
                .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .putExtra(EXTRA_DELTA, delta);
        // Extras do not tell PendingIntents apart, so the request code has to.
        return PendingIntent.getBroadcast(ctx, id * 3 + delta + 1, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
