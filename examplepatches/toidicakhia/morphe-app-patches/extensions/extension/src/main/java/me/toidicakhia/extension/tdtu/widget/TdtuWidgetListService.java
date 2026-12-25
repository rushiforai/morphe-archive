/*
 * The widget set, per-widget options and row/countdown rules follow Calendula by Jean-Luc Makiola
 * (https://codeberg.org/jlmakiola/calendula, GPL-3.0-or-later), reimplemented in Java for TDTU.
 */
package me.toidicakhia.extension.tdtu.widget;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import java.util.Collections;
import java.util.List;

import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient.ScheduleSnapshot;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgetLogic.Row;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgets.Kind;

/** Rows of the Agenda and Today lists. */
public class TdtuWidgetListService extends RemoteViewsService {

    static final String EXTRA_HEIGHT = "height";

    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext(),
                intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0),
                intent.getIntExtra(EXTRA_HEIGHT, 0));
    }

    private static final class Rows {
        static final Rows NONE = new Rows(null, Collections.<Row>emptyList());

        final TdtuWidgetRenderer renderer;
        final List<Row> list;

        Rows(TdtuWidgetRenderer renderer, List<Row> list) {
            this.renderer = renderer;
            this.list = list;
        }
    }

    private static final class Factory implements RemoteViewsFactory {
        private final Context ctx;
        private final int id;
        private final int height;
        /** Rows and their renderer, replaced together: callbacks come on several threads. */
        private volatile Rows current = Rows.NONE;

        Factory(Context ctx, int id, int height) {
            this.ctx = ctx;
            this.id = id;
            this.height = height;
        }

        @Override
        public void onCreate() {
        }

        @Override
        public void onDataSetChanged() {
            // Old rows must not outlive a failure: they may belong to a signed-out student.
            current = Rows.NONE;
            try {
                Kind kind = TdtuWidgets.kindOf(ctx, id);
                if (kind == null) {
                    return; // The widget was just removed.
                }
                // First, because it also loads the app settings that the options default to.
                ScheduleSnapshot snapshot = TdtuWidgets.loadCached(ctx);
                TdtuWidgetRenderer renderer = new TdtuWidgetRenderer(ctx, kind, id,
                        TdtuWidgetOptions.load(ctx, kind, id),
                        snapshot, 0, height, false); // Rows do not depend on the width.
                current = new Rows(renderer, renderer.rows());
            } catch (Throwable t) {
                Log.w("TdtuWidgets", "Could not load widget rows", t);
            }
        }

        @Override
        public void onDestroy() {
            current = Rows.NONE;
        }

        @Override
        public int getCount() {
            return current.list.size();
        }

        @Override
        public RemoteViews getViewAt(int position) {
            Rows rows = current;
            // The launcher may still ask for a row of the previous, longer list.
            return position < rows.list.size() ? rows.renderer.row(rows.list.get(position)) : null;
        }

        @Override
        public RemoteViews getLoadingView() {
            return null;
        }

        @Override
        public int getViewTypeCount() {
            return 2; // tdtu_w_row and tdtu_w_label
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public boolean hasStableIds() {
            return false;
        }
    }
}
