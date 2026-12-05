package org.ungoogled.vietmap;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemClock;

import com.wazemod.api.IWazeModData;
import com.wazemod.api.IWazeModListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ShareAlertsService extends Service {
    private static final long UPDATE_MS = 500;
    private static final long EXPIRE_MS = 15_000;
    private static final int MAX_ALERTS = 6;
    private static final int MAX_ICON_CHARS = 16_384;
    private static final List<Bundle> EMPTY = java.util.Collections.emptyList();
    private static final Object LOCK = new Object();
    private static List<Bundle> upcoming = EMPTY;
    private static List<Bundle> sticky = EMPTY;
    private static int speed = -1;
    private static int limit;
    private static boolean overspeed;
    private static long upcomingAt;
    private static long stickyAt;
    private static long drivingAt;
    private static long revision;

    private static volatile ShareAlertsService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final RemoteCallbackList<IWazeModListener> listeners = new RemoteCallbackList<>();
    private long sentRevision = -1;

    /** The arguments already used by the phone's own floating window. No network or account data is read. */
    public static void onPhoneUpdate(Context context, String event, Object payload) {
        if (event == null) return;
        switch (event) {
            case "updateUpcommingAlerts":
            case "updateStickyAlerts":
            case "updateCurrentSpeed":
            case "updateSpeedLimit":
            case "overSpeedLimit":
                break;
            default:
                return;
        }
        if (!ShareAlertsActivity.accepted(context)) return;
        long now = SystemClock.elapsedRealtime();
        synchronized (LOCK) {
            expireStaleData(now);
            switch (event) {
                case "updateUpcommingAlerts":
                    upcoming = readAlerts(payload, true);
                    upcomingAt = now;
                    break;
                case "updateStickyAlerts":
                    sticky = readAlerts(payload, false);
                    stickyAt = now;
                    break;
                case "updateCurrentSpeed":
                    drivingAt = now;
                    int newSpeed = payload instanceof Integer ? (int) payload : -1;
                    if (speed == newSpeed) return;
                    speed = newSpeed;
                    break;
                case "updateSpeedLimit":
                    drivingAt = now;
                    int newLimit = payload instanceof Integer ? Math.max(0, (int) payload) : 0;
                    if (limit == newLimit) return;
                    limit = newLimit;
                    break;
                case "overSpeedLimit":
                    boolean over = Boolean.TRUE.equals(payload);
                    if (over == overspeed) return;
                    overspeed = over;
                    break;
            }
            revision++;
        }
    }

    private static List<Bundle> readAlerts(Object payload, boolean includesLimit) {
        if (!(payload instanceof List<?>)) return EMPTY;
        List<Bundle> result = new ArrayList<>();
        for (Object entry : (List<?>) payload) {
            if (!(entry instanceof String)) continue;
            try {
                JSONObject json = new JSONObject((String) entry);
                int distance = json.optInt("distance", -1);
                if (distance < 0) continue;
                int newLimit = includesLimit ? json.optInt("speedLimit", 0) : 0;
                String icon = json.isNull("image") ? "" : json.optString("image", "");
                if (icon.isEmpty()) icon = json.optString("imageBase64", "");
                Bundle alert = new Bundle();
                alert.putInt("type", newLimit > 0 ? 8 : 4);
                alert.putInt("distance_m", distance);
                alert.putInt("value", newLimit);
                if (newLimit <= 0 && !icon.isEmpty() && icon.length() <= MAX_ICON_CHARS) {
                    alert.putString("icon_base64", icon);
                }
                result.add(alert);
                if (result.size() == MAX_ALERTS) break;
            } catch (JSONException ignored) {
                // A malformed item does not prevent other valid alerts from being shared.
            }
        }
        return result;
    }

    private static void expireStaleData(long now) {
        if (!upcoming.isEmpty() && now - upcomingAt >= EXPIRE_MS) {
            upcoming = EMPTY;
            revision++;
        }
        if (!sticky.isEmpty() && now - stickyAt >= EXPIRE_MS) {
            sticky = EMPTY;
            revision++;
        }
        if ((speed != -1 || limit != 0 || overspeed) && now - drivingAt >= EXPIRE_MS) {
            speed = -1;
            limit = 0;
            overspeed = false;
            revision++;
        }
    }

    // The same Bundle fields used by the Maps Mod overlay.
    private Bundle snapshot(boolean changedOnly) {
        synchronized (LOCK) {
            expireStaleData(SystemClock.elapsedRealtime());
            if (changedOnly && sentRevision == revision) return null;
            if (changedOnly) sentRevision = revision;

            ArrayList<Bundle> alerts = new ArrayList<>(upcoming.size() + sticky.size());
            alerts.addAll(upcoming);
            alerts.addAll(sticky);
            alerts.sort(Comparator.comparingInt(alert -> alert.getInt("distance_m")));
            int count = Math.min(alerts.size(), MAX_ALERTS);
            Bundle result = new Bundle();
            if (speed >= 0) result.putInt("speed", speed);
            result.putInt("speed_limit", limit);
            result.putBoolean("overspeed", overspeed);
            result.putParcelableArray("alerts", alerts.subList(0, count).toArray(new Bundle[0]));
            return result;
        }
    }

    private final Runnable broadcast = new Runnable() {
        @Override public void run() {
            if (listeners.getRegisteredCallbackCount() == 0) return;
            String grant = ShareAlertsActivity.grant(ShareAlertsService.this);
            Bundle update = snapshot(true);
            ArrayList<IWazeModListener> revoked = new ArrayList<>();
            int count = listeners.beginBroadcast();
            try {
                for (int i = 0; i < count; i++) {
                    IWazeModListener listener = listeners.getBroadcastItem(i);
                    try {
                        if (!listeners.getBroadcastCookie(i).equals(grant)) {
                            revoked.add(listener);
                            listener.onRevoked();
                        } else if (update != null) {
                            listener.onUpdate(update);
                        }
                    } catch (RemoteException ignored) {
                        // RemoteCallbackList removes dead listeners automatically.
                    }
                }
            } finally {
                listeners.finishBroadcast();
            }
            for (IWazeModListener listener : revoked) listeners.unregister(listener);
            if (listeners.getRegisteredCallbackCount() > 0) handler.postDelayed(this, UPDATE_MS);
        }
    };

    private final IWazeModData.Stub binder = new IWazeModData.Stub() {
        @Override public int getApiVersion() {
            requireAccess();
            return 1;
        }

        @Override public Bundle getSnapshot() {
            requireAccess();
            return snapshot(false);
        }

        @Override public void registerListener(IWazeModListener listener) {
            String grant = requireAccess();
            if (listener != null && listeners.register(listener, grant)) refresh();
        }

        @Override public void unregisterListener(IWazeModListener listener) {
            requireAccess();
            if (listener != null) listeners.unregister(listener);
        }
    };

    private String requireAccess() {
        String grant = ShareAlertsActivity.grant(this);
        String[] packages = getPackageManager().getPackagesForUid(Binder.getCallingUid());
        if (grant != null && packages != null) {
            for (String pkg : packages) {
                if (grant.equals(ShareAlertsActivity.identity(this, pkg))) return grant;
            }
        }
        throw new SecurityException("VIETMAP LIVE alert sharing requires permission");
    }

    static void accessChanged() {
        ShareAlertsService service = instance;
        if (service != null) service.refresh();
    }

    private void refresh() {
        handler.post(() -> {
            handler.removeCallbacks(broadcast);
            sentRevision = -1;
            broadcast.run();
        });
    }

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
    }

    @Override public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override public void onDestroy() {
        instance = null;
        listeners.kill();
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
