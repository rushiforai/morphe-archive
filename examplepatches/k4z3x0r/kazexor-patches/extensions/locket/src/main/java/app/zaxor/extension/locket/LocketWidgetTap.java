/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.ViewConfiguration;
import android.widget.RemoteViews;
import app.zaxor.aurora.AuroraReflectCache;
import java.util.*;
import static app.zaxor.extension.locket.LocketPatchFeature.*;

/** An immutable intent identifies exactly one widget revision. The stock tap is delayed by one tap window. */
public final class LocketWidgetTap extends BroadcastReceiver {
    private static final ThreadLocal<String> rendering = new ThreadLocal<>();
    private static final Map<String, String> owners = Collections.synchronizedMap(new LinkedHashMap<String, String>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) { return size() > 1024; }
    });
    private static final Map<Integer, Runnable> taps = new HashMap<>();
    private static volatile String waiting;
    private static int waitingWidget;
    private static long deadline;

    public static void owner(String id, String uid) {
        if (id != null && uid != null && LocketSettings.isActive(WIDGET_FRIENDS)) owners.put(id, uid);
    }

    public static void content(Object model, String field) {
        rendering.remove();
        if (model == null || (!LocketSettings.isActive(WIDGET_FRIENDS) && !LocketSettings.isActive(WIDGET_LIKE))) return;
        Object id = AuroraReflectCache.readField(model, field);
        if (id instanceof String) rendering.set((String) id);
    }

    static boolean selected(String uid) {
        return uid != null && !uid.isEmpty() && "1".equals(LocketSettings.getString("lk_widget_friend_" + uid, ""));
    }

    static boolean allowed(String id) {
        if (LocketSettings.isActive(WIDGET_PRIVACY)) return false;
        if (!LocketSettings.isActive(WIDGET_FRIENDS)) return true;
        String uid = owners.get(id);
        return selected(uid == null ? LocketMoments.ownerOf(id) : uid);
    }

    public static RemoteViews bind(RemoteViews views, int viewId, PendingIntent stock) {
        String id = rendering.get();
        rendering.remove();
        Integer widget = LocketHooks.currentWidgetId();
        Context context = LocketSettings.getAppContext();
        boolean visible = allowed(id);
        if (widget != null) LocketSettings.setString("lk_widget_moment_" + widget,
                visible && LocketSettings.isActive(WIDGET_LIKE) ? id : null);
        if (!visible) {
            RemoteViews blank = new RemoteViews("android", android.R.layout.simple_list_item_1);
            blank.setTextViewText(android.R.id.text1, "Locket");
            blank.setInt(android.R.id.text1, "setBackgroundColor", android.graphics.Color.BLACK);
            return blank;
        }
        if (context != null && widget != null && id != null && !id.isEmpty() && stock != null
                && LocketSettings.isActive(WIDGET_LIKE)) {
            Intent tap = new Intent(context, LocketWidgetTap.class)
                    .setData(new Uri.Builder().scheme("locket-widget").authority("tap")
                            .appendPath(widget.toString()).appendPath(id).build())
                    .putExtra("widget", widget.intValue()).putExtra("moment", id).putExtra("stock", stock);
            stock = PendingIntent.getBroadcast(context, widget, tap, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        }
        views.setOnClickPendingIntent(viewId, stock);
        return views;
    }

    private static boolean valid(int widget, String id) {
        return id != null && !id.isEmpty() && id.equals(LocketSettings.getString("lk_widget_moment_" + widget, ""))
                && allowed(id) && LocketSettings.isActive(WIDGET_LIKE) && !LocketSettings.isActive(APP_LOCK);
    }

    private static void open(PendingIntent stock) {
        try { stock.send(); } catch (PendingIntent.CanceledException ignored) { /* stale host intent */ }
    }

    @SuppressWarnings("deprecation")
    @Override public void onReceive(Context context, Intent intent) {
        int widget = intent.getIntExtra("widget", -1);
        String id = intent.getStringExtra("moment");
        PendingIntent stock = intent.getParcelableExtra("stock");
        if (stock == null || widget <= 0) return;
        Handler main = new Handler(Looper.getMainLooper());
        Runnable previous = taps.remove(widget);
        if (previous != null) { main.removeCallbacks(previous); previous.run(); }
        if (!valid(widget, id)) { open(stock); return; }
        if (previous instanceof Single && id.equals(((Single) previous).id)) {
            if (!LocketMoments.heart(id, true)) {
                waitingWidget = widget; deadline = SystemClock.elapsedRealtime() + 8000; waiting = id;
                open(stock);
            }
            return;
        }
        PendingResult result = goAsync();
        Single single = new Single(id, widget, stock, result);
        taps.put(widget, single);
        main.postDelayed(single, ViewConfiguration.getDoubleTapTimeout());
    }

    private static final class Single implements Runnable {
        final String id;
        final int widget;
        final PendingIntent stock;
        final PendingResult result;
        Single(String id, int widget, PendingIntent stock, PendingResult result) {
            this.id = id; this.widget = widget; this.stock = stock; this.result = result;
        }
        @Override public void run() {
            try { if (taps.remove(widget, this)) open(stock); }
            finally { if (result != null) result.finish(); }
        }
    }

    static void retry() {
        if (waiting == null) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            String id = waiting;
            if (id == null) return;
            if (SystemClock.elapsedRealtime() > deadline || !valid(waitingWidget, id)
                    || LocketMoments.heart(id, true)) waiting = null;
        });
    }
}
