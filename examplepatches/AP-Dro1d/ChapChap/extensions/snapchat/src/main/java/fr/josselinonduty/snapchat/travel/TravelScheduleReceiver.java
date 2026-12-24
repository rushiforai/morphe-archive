package fr.josselinonduty.snapchat.travel;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import fr.josselinonduty.snapchat.Prefs;

/** Alarm receiver: starts a saved Teleport or Routes movement at its scheduled local time. */
public final class TravelScheduleReceiver extends BroadcastReceiver {
    private static final String TAG = "SnapTweaksSpoofer";
    public static final String ACTION_RUN = "fr.josselinonduty.snapchat.action.TRAVEL_SCHEDULE";

    @Override
    public void onReceive(Context context, Intent intent) {
        final Context app = context.getApplicationContext();
        final PendingResult pending = goAsync();
        Prefs.init(app);
        String id = intent == null ? null : intent.getStringExtra("id");
        if (id == null && intent != null && intent.getData() != null) {
            id = intent.getData().getLastPathSegment();
        }
        final String scheduleId = id;
        final PowerManager.WakeLock[] lock = new PowerManager.WakeLock[1];
        try {
            PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                lock[0] = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SnapTweaks:TravelSchedule");
                lock[0].setReferenceCounted(false);
                lock[0].acquire(60_000L);
            }
        } catch (Throwable ignored) {
        }
        new Thread(() -> {
            TravelSchedules.Schedule s = TravelSchedules.find(scheduleId);
            try {
                if (s != null && s.enabled) {
                    Log.i(TAG, "schedule fire: " + s.name + " (" + TravelSchedules.summary(s) + ")");
                    LocationSpoofer.init(app);
                    if (LocationSpoofer.start()) {
                        if (TravelSchedules.TYPE_ROUTE.equals(s.type)) {
                            List<LocationSpoofer.LatLng> stops = new ArrayList<>();
                            stops.add(new LocationSpoofer.LatLng(s.startLat, s.startLon));
                            stops.add(new LocationSpoofer.LatLng(s.lat, s.lon));
                            List<LocationSpoofer.LatLng> route = TravelGeo.fetchRoute(stops);
                            if (route == null || route.size() < 2) route = stops;
                            LocationSpoofer.setRoute(route);
                            LocationSpoofer.startRouteDrive(s.speedKmh, s.loop);
                            Log.i(TAG, "schedule route started: " + (route.size()) + " pts @ " + s.speedKmh + " km/h");
                        } else {
                            LocationSpoofer.setTarget(s.lat, s.lon);
                            Log.i(TAG, "schedule teleport applied: " + s.lat + ", " + s.lon);
                        }
                        if (s.repeatDaily) {
                            TravelSchedules.armNext(app, s);
                        } else {
                            TravelSchedules.setEnabled(app, s.id, false);
                        }
                    } else {
                        Log.w(TAG, "schedule could not start spoofer: " + LocationSpoofer.getLastError());
                        if (s.enabled) TravelSchedules.armNext(app, s);
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "schedule failed", t);
            } finally {
                try {
                    if (lock[0] != null && lock[0].isHeld()) lock[0].release();
                } catch (Throwable ignored) {
                }
                try {
                    pending.finish();
                } catch (Throwable ignored) {
                }
            }
        }, "SnapTweaksTravelSchedule").start();
    }
}
