/*
 * The widget set, per-widget options and row/countdown rules follow Calendula by Jean-Luc Makiola
 * (https://codeberg.org/jlmakiola/calendula, GPL-3.0-or-later), reimplemented in Java for TDTU.
 */
package me.toidicakhia.extension.tdtu.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import me.toidicakhia.extension.tdtu.widget.TdtuWidgets.Kind;

/** One receiver per widget kind; {@link Agenda} also takes the actions shared by all widgets. */
public abstract class TdtuWidgetProvider extends AppWidgetProvider {

    /** A foreground broadcast may run for 10 s before the system reports the app as frozen. */
    private static final long FINISH_AFTER_MS = 9_000L;

    public static class Agenda extends TdtuWidgetProvider {
    }

    public static class Month extends TdtuWidgetProvider {
    }

    public static class Today extends TdtuWidgetProvider {
    }

    public static class Week extends TdtuWidgetProvider {
    }

    public static class Countdown extends TdtuWidgetProvider {
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        String action = intent.getAction();
        if (TdtuWidgets.ACTION_TICK.equals(action) || Intent.ACTION_TIME_CHANGED.equals(action)) {
            refresh(ctx, EnumSet.allOf(Kind.class), false, false);
        } else if (TdtuWidgets.ACTION_REFRESH.equals(action)) {
            refresh(ctx, EnumSet.allOf(Kind.class), true, true);
        } else if (TdtuWidgets.ACTION_MONTH.equals(action)) {
            TdtuWidgets.stepMonth(ctx,
                    intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0),
                    intent.getIntExtra(TdtuWidgets.EXTRA_DELTA, 0));
            refresh(ctx, EnumSet.of(Kind.MONTH), false, false);
        } else {
            super.onReceive(ctx, intent);
        }
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager manager, int[] ids) {
        refresh(ctx, EnumSet.of(ownKind()), true, false);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context ctx, AppWidgetManager manager, int id, Bundle options) {
        refresh(ctx, EnumSet.of(ownKind()), false, false);
    }

    @Override
    public void onDeleted(Context ctx, int[] ids) {
        SharedPreferences.Editor editor = TdtuWidgets.prefs(ctx).edit();
        removeKeys(editor, ownKind(), ids);
        editor.apply();
    }

    private static void removeKeys(SharedPreferences.Editor editor, Kind kind, int[] ids) {
        for (int id : ids) {
            editor.remove(TdtuWidgetOptions.key(kind, id));
            if (kind == Kind.MONTH) {
                editor.remove(TdtuWidgets.monthKey(id));
            }
        }
    }

    @Override
    public void onRestored(Context ctx, int[] oldIds, int[] newIds) {
        Kind kind = ownKind();
        SharedPreferences prefs = TdtuWidgets.prefs(ctx);
        Map<String, ?> old = prefs.getAll();
        SharedPreferences.Editor editor = prefs.edit();
        removeKeys(editor, kind, oldIds);
        // Old and new ids may overlap; in one edit a later put wins over an earlier remove.
        for (int i = 0; i < oldIds.length; i++) {
            Object options = old.get(TdtuWidgetOptions.key(kind, oldIds[i]));
            if (options instanceof String) {
                editor.putString(TdtuWidgetOptions.key(kind, newIds[i]), (String) options);
            }
            Object month = kind == Kind.MONTH ? old.get(TdtuWidgets.monthKey(oldIds[i])) : null;
            if (month instanceof Integer) {
                editor.putInt(TdtuWidgets.monthKey(newIds[i]), (Integer) month);
            }
        }
        editor.apply();
    }

    @Override
    public void onDisabled(Context ctx) {
        // Nothing to draw, but this re-arms the tick, or cancels it with the last widget.
        refresh(ctx, EnumSet.noneOf(Kind.class), false, false);
    }

    private Kind ownKind() {
        for (Kind kind : Kind.values()) {
            if (kind.receiver == getClass()) {
                return kind;
            }
        }
        throw new IllegalStateException(getClass().getName());
    }

    private void refresh(Context ctx, Set<Kind> kinds, boolean network, boolean force) {
        final PendingResult result = goAsync();
        final AtomicBoolean finished = new AtomicBoolean();
        final Runnable finish = () -> {
            if (finished.compareAndSet(false, true)) {
                result.finish();
            }
        };
        new Handler(Looper.getMainLooper()).postDelayed(finish, FINISH_AFTER_MS);
        TdtuWidgets.refresh(ctx, kinds, network, force, finish);
    }
}
