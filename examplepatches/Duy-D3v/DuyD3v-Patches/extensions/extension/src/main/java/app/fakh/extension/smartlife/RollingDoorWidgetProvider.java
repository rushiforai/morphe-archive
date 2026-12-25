/*
 * Copyright 2026 Duy-D3v
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.smartlife;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.widget.RemoteViews;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 3-button Home & Lock Screen widget (Close / Pause / Open) for rolling shutter doors.
 * All three control buttons dispatch authenticated PendingIntent broadcasts that run in the
 * background via goAsync() without ever opening Smart Life's UI.
 */
@SuppressWarnings("unused")
public final class RollingDoorWidgetProvider extends AppWidgetProvider {
    static final String ACTION_CMD = "app.fakh.extension.smartlife.ACTION_DOOR_CMD";
    private static final String EXTRA_SLOT = "slot";
    private static final String EXTRA_TOKEN = "token";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId, null);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent == null || !ACTION_CMD.equals(intent.getAction())) return;

        // Reject external/forged broadcasts that lack our private per-install secret token.
        String token = intent.getStringExtra(EXTRA_TOKEN);
        if (!RollingDoorStore.verifyToken(context, token)) return;

        String slot = intent.getStringExtra(EXTRA_SLOT);
        if (!RollingDoorStore.isValidSlot(slot)) return;

        String label = RollingDoorStore.slotLabelVi(slot);
        if (RollingDoorStore.getCommand(context, slot) == null) {
            String msg = "Chưa ghi nút " + label + " — bấm ⚙ để cài";
            RollingDoorStore.setLastStatus(context, msg);
            refreshAll(context, msg);
            showToast(context, msg);
            return;
        }

        final PendingResult pendingResult = goAsync();
        final Context app = context.getApplicationContext();
        refreshAll(app, "Đang gửi: " + label + "…");

        RollingDoorExecutor.executeAsync(app, slot, (success, message) -> {
            try {
                String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
                String status = success
                        ? ("Đã " + label.toLowerCase(Locale.ROOT) + " · " + time)
                        : message;
                RollingDoorStore.setLastStatus(app, status);
                refreshAll(app, status);
                if (!success) {
                    showToast(app, "Cửa cuốn: " + message);
                }
            } finally {
                pendingResult.finish();
            }
        });
    }

    public static void refreshAll(Context context) {
        refreshAll(context, null);
    }

    public static void refreshAll(Context context, String statusOverride) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        AppWidgetManager mgr = AppWidgetManager.getInstance(app);
        if (mgr == null) return;
        int[] ids = mgr.getAppWidgetIds(new ComponentName(app, RollingDoorWidgetProvider.class));
        if (ids == null || ids.length == 0) return;
        for (int id : ids) {
            updateWidget(app, mgr, id, statusOverride);
        }
    }

    private static void updateWidget(Context context, AppWidgetManager mgr, int widgetId, String statusOverride) {
        String pkg = context.getPackageName();
        Resources res = context.getResources();
        int layoutId = res.getIdentifier("fakh_door_widget", "layout", pkg);
        if (layoutId == 0) return;

        RemoteViews views = new RemoteViews(pkg, layoutId);

        int titleId = res.getIdentifier("fakh_door_title", "id", pkg);
        int statusId = res.getIdentifier("fakh_door_status", "id", pkg);
        int settingsId = res.getIdentifier("fakh_door_settings", "id", pkg);
        int btnCloseId = res.getIdentifier("fakh_btn_close", "id", pkg);
        int btnPauseId = res.getIdentifier("fakh_btn_pause", "id", pkg);
        int btnOpenId = res.getIdentifier("fakh_btn_open", "id", pkg);

        if (titleId != 0) {
            views.setTextViewText(titleId, RollingDoorStore.getTitle(context));
        }

        if (statusId != 0) {
            String status = statusOverride;
            if (status == null || status.isEmpty()) {
                int count = RollingDoorStore.configuredCount(context);
                if (count == 0) {
                    status = "Bấm ⚙ để ghi lệnh";
                } else {
                    String saved = RollingDoorStore.getLastStatus(context);
                    status = saved.isEmpty() ? ("Sẵn sàng (" + count + "/3)") : saved;
                }
            }
            views.setTextViewText(statusId, status);
        }

        String token = RollingDoorStore.secretToken(context);
        if (btnCloseId != 0) {
            views.setOnClickPendingIntent(btnCloseId, cmdIntent(context, RollingDoorStore.SLOT_CLOSE, token, 101));
        }
        if (btnPauseId != 0) {
            views.setOnClickPendingIntent(btnPauseId, cmdIntent(context, RollingDoorStore.SLOT_PAUSE, token, 102));
        }
        if (btnOpenId != 0) {
            views.setOnClickPendingIntent(btnOpenId, cmdIntent(context, RollingDoorStore.SLOT_OPEN, token, 103));
        }
        if (settingsId != 0) {
            Intent cfg = new Intent(context, RollingDoorConfigActivity.class);
            cfg.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
            cfg.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            PendingIntent cfgPi = PendingIntent.getActivity(
                    context,
                    200 + widgetId,
                    cfg,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            views.setOnClickPendingIntent(settingsId, cfgPi);
        }

        mgr.updateAppWidget(widgetId, views);
    }

    private static PendingIntent cmdIntent(Context context, String slot, String token, int requestCode) {
        Intent intent = new Intent(context, RollingDoorWidgetProvider.class);
        intent.setAction(ACTION_CMD);
        intent.putExtra(EXTRA_SLOT, slot);
        intent.putExtra(EXTRA_TOKEN, token);
        return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static void showToast(Context context, String msg) {
        Context app = context.getApplicationContext();
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(app, msg, Toast.LENGTH_SHORT).show());
    }
}
