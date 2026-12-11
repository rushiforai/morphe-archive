/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.backup;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

import java.util.List;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

/**
 * Clean-room KazeXor Android {@link LocationManager} bridge implementing the Maps
 * {@code ILocationSourceDelegate} Binder contract with a recency+accuracy fix arbiter and
 * {@link IBinder.DeathRecipient} leak-prevention cleanup.
 */
public final class MapsLocationSource extends Binder implements IBinder.DeathRecipient {

    private static final String TAG = "MapsLocationSource";
    private static final String IFACE_MAP_DELEGATE = "com.google.android.gms.maps.internal.IGoogleMapDelegate";
    private static final String IFACE_LOCATION_SOURCE = "com.google.android.gms.maps.internal.ILocationSourceDelegate";
    private static final String IFACE_LOCATION_LISTENER = "com.google.android.gms.maps.internal.IOnLocationChangeListener";

    private static final int TX_SET_LOCATION_SOURCE = 24;
    private static final int TX_ACTIVATE = 1;
    private static final int TX_DEACTIVATE = 2;
    private static final int TX_ON_LOCATION_CHANGED = 2;

    private static final long UPDATE_PERIOD_MS = 2_000L;
    private static final float UPDATE_DISTANCE_M = 5f;
    private static final long RECENCY_WINDOW_MS = 20_000L;
    private static final float SIGNIFICANT_ACCURACY_GAIN_M = 10f;
    private static final float SIGNIFICANT_ACCURACY_LOSS_M = 50f;

    private static final String[] PROBE_PROVIDERS = {
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        "fused",
        LocationManager.PASSIVE_PROVIDER,
    };
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static void install(Object mapDelegate) {
        try {
            Context appCtx = MapsMicroG.hostContext();
            if (appCtx == null || !(mapDelegate instanceof IInterface)) return;
            IBinder remoteMap = ((IInterface) mapDelegate).asBinder();
            if (remoteMap == null) return;

            Parcel in = Parcel.obtain();
            Parcel out = Parcel.obtain();
            try {
                in.writeInterfaceToken(IFACE_MAP_DELEGATE);
                in.writeStrongBinder(new MapsLocationSource(appCtx));
                remoteMap.transact(TX_SET_LOCATION_SOURCE, in, out, 0);
                out.readException();
            } finally {
                out.recycle();
                in.recycle();
            }
            ZaxorLog.i(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Installed KazeXor LocationManager bridge on map");
        } catch (Throwable err) {
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "Failed to attach LocationManager bridge; my-location may stall on MicroG", err);
        }
    }

    /**
     * Weighted recency + accuracy arbiter preventing stale or coarse network fixes from overwriting
     * fresh high-precision GPS locks (pure logic for JUnit verification).
     */
    static boolean isBetterFix(
            long candidateTimeMs,
            float candidateAccuracyM,
            boolean candidateHasAccuracy,
            long currentTimeMs,
            float currentAccuracyM,
            boolean currentHasAccuracy
    ) {
        long timeDelta = candidateTimeMs - currentTimeMs;
        if (timeDelta > RECENCY_WINDOW_MS) return true;
        if (timeDelta < -RECENCY_WINDOW_MS) return false;

        if (candidateHasAccuracy && currentHasAccuracy) {
            float accDelta = candidateAccuracyM - currentAccuracyM;
            if (accDelta < -SIGNIFICANT_ACCURACY_GAIN_M) return true;
            if (accDelta > SIGNIFICANT_ACCURACY_LOSS_M) return false;
        }
        return timeDelta >= 0L;
    }

    private final Context appContext;
    private IBinder activeListener;
    private Location lastDeliveredFix;
    private boolean updatesRegistered;

    private final LocationListener providerCallback = new LocationListener() {
        @Override public void onLocationChanged(Location loc) { acceptFix(loc); }
        @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
        @Override public void onProviderEnabled(String provider) { }
        @Override public void onProviderDisabled(String provider) { }
    };

    private MapsLocationSource(Context appContext) {
        this.appContext = appContext;
    }

    @Override
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        if (code == INTERFACE_TRANSACTION) {
            if (reply != null) reply.writeString(IFACE_LOCATION_SOURCE);
            return true;
        }
        if (code != TX_ACTIVATE && code != TX_DEACTIVATE) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(IFACE_LOCATION_SOURCE);
        IBinder nextListener = (code == TX_ACTIVATE) ? data.readStrongBinder() : null;
        swapListener(nextListener);
        MAIN.post(nextListener != null ? this::beginTracking : this::endTracking);
        if (reply != null) reply.writeNoException();
        return true;
    }

    @Override
    public void binderDied() {
        swapListener(null);
        MAIN.post(this::endTracking);
    }

    private synchronized void swapListener(IBinder next) {
        if (activeListener != null) {
            try {
                activeListener.unlinkToDeath(this, 0);
            } catch (Throwable ignored) { }
        }
        activeListener = next;
        lastDeliveredFix = null;
        if (next != null) {
            try {
                next.linkToDeath(this, 0);
            } catch (RemoteException dead) {
                activeListener = null;
            }
        }
    }

    private void beginTracking() {
        synchronized (this) {
            if (activeListener == null) return;
        }
        try {
            LocationManager lm = (LocationManager) appContext.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return;
            boolean hasFine = hasPermission(Manifest.permission.ACCESS_FINE_LOCATION);
            if (!hasFine && !hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)) return;

            Location seed = selectBestCachedFix(lm);
            if (seed != null) acceptFix(seed);

            endTracking();
            List<String> available = lm.getAllProviders();
            if (hasFine && available.contains(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, UPDATE_PERIOD_MS, UPDATE_DISTANCE_M,
                    providerCallback, Looper.getMainLooper());
                updatesRegistered = true;
            }
            if (available.contains(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, UPDATE_PERIOD_MS, UPDATE_DISTANCE_M,
                    providerCallback, Looper.getMainLooper());
                updatesRegistered = true;
            }
        } catch (Throwable err) {
            ZaxorLog.swallowedOnce(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Unable to subscribe to LocationManager", err);
        }
    }

    private void endTracking() {
        if (!updatesRegistered) return;
        updatesRegistered = false;
        try {
            LocationManager lm = (LocationManager) appContext.getSystemService(Context.LOCATION_SERVICE);
            if (lm != null) lm.removeUpdates(providerCallback);
        } catch (Throwable err) {
            ZaxorLog.swallowedOnce(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Failed removing LocationManager listener", err);
        }
    }

    private boolean hasPermission(String permission) {
        return appContext.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }

    private static Location selectBestCachedFix(LocationManager lm) {
        Location best = null;
        for (String provider : PROBE_PROVIDERS) {
            try {
                Location candidate = lm.getLastKnownLocation(provider);
                if (candidate == null) continue;
                if (best == null || isBetterFix(
                        candidate.getTime(), candidate.getAccuracy(), candidate.hasAccuracy(),
                        best.getTime(), best.getAccuracy(), best.hasAccuracy())) {
                    best = candidate;
                }
            } catch (SecurityException | IllegalArgumentException ignored) { }
        }
        return best;
    }

    private void acceptFix(Location fix) {
        if (fix == null) return;
        IBinder listener;
        synchronized (this) {
            listener = activeListener;
            if (listener == null) return;
            if (lastDeliveredFix != null && !isBetterFix(
                    fix.getTime(), fix.getAccuracy(), fix.hasAccuracy(),
                    lastDeliveredFix.getTime(), lastDeliveredFix.getAccuracy(), lastDeliveredFix.hasAccuracy())) {
                return;
            }
            lastDeliveredFix = fix;
        }
        Parcel in = Parcel.obtain();
        Parcel out = Parcel.obtain();
        try {
            in.writeInterfaceToken(IFACE_LOCATION_LISTENER);
            in.writeInt(1);
            fix.writeToParcel(in, 0);
            listener.transact(TX_ON_LOCATION_CHANGED, in, out, 0);
            out.readException();
        } catch (Throwable err) {
            ZaxorLog.swallowedOnce(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Failed dispatching fix to Maps", err);
        } finally {
            out.recycle();
            in.recycle();
        }
    }
}
