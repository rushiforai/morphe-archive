package app.flip.emergency;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

/**
 * Listens for stock Google Voice notifications (com.google.android.apps.googlevoice) and delegates
 * call wake/fallback + 0ms message mirroring to StockVoiceRelay, while watching Patched Voice's own
 * notifications to cancel fallbacks and deduplicate mirrors.
 */
public class StockVoiceRelayService extends NotificationListenerService {
    private static final String TAG = "MorpheStockRelay";
    private static volatile boolean connected;

    public static boolean isConnected() {
        return connected;
    }

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        connected = true;
        StockVoiceRelay.init(this);
        Log.w(TAG, "NotificationListenerService connected (relay active="
                + PatchSettings.isRelayEffectivelyEnabled(this) + ")");
    }

    @Override
    public void onListenerDisconnected() {
        super.onListenerDisconnected();
        connected = false;
        Log.w(TAG, "NotificationListenerService disconnected");
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null) return;
        try {
            String pkg = sbn.getPackageName();
            if (pkg == null) return;
            if (!PatchSettings.isRelayEffectivelyEnabled(this)) return;

            if (getPackageName().equals(pkg)) {
                StockVoiceRelay.onPatchedNotificationPosted(this, sbn);
            } else if (StockVoiceRelay.STOCK_VOICE_PKG.equals(pkg)) {
                StockVoiceRelay.onStockNotificationPosted(this, sbn);
            }
        } catch (Throwable t) {
            Log.e(TAG, "onNotificationPosted error", t);
        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn, RankingMap rankingMap, int reason) {
        if (sbn == null) return;
        try {
            if (StockVoiceRelay.STOCK_VOICE_PKG.equals(sbn.getPackageName())) {
                StockVoiceRelay.onStockNotificationRemoved(this, sbn, reason);
            }
        } catch (Throwable t) {
            Log.e(TAG, "onNotificationRemoved error", t);
        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        onNotificationRemoved(sbn, null, 0);
    }
}
