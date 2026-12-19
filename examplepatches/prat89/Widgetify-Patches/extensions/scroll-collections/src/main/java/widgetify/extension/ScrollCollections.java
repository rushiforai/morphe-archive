package widgetify.extension;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.widget.RemoteViews;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/** Keep the existing ListView and native single-row factory; avoid legacy adapter conversion on API 36+. */
public final class ScrollCollections {
    private static final int SCROLL = 0x7f0a01bb;
    private static final ThreadLocal<Integer> directSlot = new ThreadLocal<>();
    private ScrollCollections() {}
    public static boolean collectionOnly(boolean original, boolean scroll) {
        return Build.VERSION.SDK_INT >= 36 && scroll ? false : original;
    }
    public static void setAdapter(RemoteViews parent, int view, Intent intent, Context context, int slot) {
        directSlot.remove();
        if (Build.VERSION.SDK_INT >= 36 && view == SCROLL && context != null && intent != null) {
            try {
                // Same source ID and same native item builder as WidgetRemoteViewsService.
                int source = intent.getIntExtra("EXTRA_WIDGET_ID", 0);
                if (source <= 0) throw new IllegalArgumentException("missing source");
                Class<?> factoryClass = Class.forName("g2.z4");
                Constructor<?> ctor = factoryClass.getDeclaredConstructor(Context.class, int.class);
                ctor.setAccessible(true);
                Object factory = ctor.newInstance(context, source);
                Method build = factoryClass.getDeclaredMethod("a", boolean.class);
                build.setAccessible(true);
                RemoteViews row = (RemoteViews) build.invoke(factory, false);
                if (row == null) throw new IllegalStateException("missing row");
                Api31.install(parent, view, row);
                directSlot.set(slot);
                event("direct_items slot=" + slot + " source=" + source);
                return;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError | OutOfMemoryError error) {
                event("legacy_fallback slot=" + slot + " error=" + error.getClass().getSimpleName());
            }
        }
        parent.setRemoteAdapter(view, intent);
    }
    // Called only at the two stock scroll notification sites, not at unrelated views.
    public static void notifyScroll(AppWidgetManager manager, int slot, int view) {
        Integer direct = directSlot.get();
        if (Build.VERSION.SDK_INT >= 36 && view == SCROLL && direct != null && direct == slot) {
            directSlot.remove();
            event("legacy_notify_skipped slot=" + slot);
            return;
        }
        manager.notifyAppWidgetViewDataChanged(slot, view);
        event("legacy_notify_sent slot=" + slot);
    }
    private static class Api31 {
        static void install(RemoteViews parent, int view, RemoteViews row) {
            RemoteViews.RemoteCollectionItems items = new RemoteViews.RemoteCollectionItems.Builder()
                    .setHasStableIds(true).setViewTypeCount(1).addItem(0L, row).build();
            parent.setRemoteAdapter(view, items);
        }
    }
    private static void event(String text) {
        try { Log.i("WidgetifyScroll", text); } catch (RuntimeException ignored) {}
        try { Class.forName("widgetify.extension.Diagnostics").getMethod("scrollCollectionEvent", String.class).invoke(null, text); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError | OutOfMemoryError ignored) {}
    }
}
