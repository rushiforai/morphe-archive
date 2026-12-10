/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// Derived from Nezumi-2711/morphe-patches@cf07fe6f (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches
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
 * Feeds the my-location layer of microG-served maps from Android's LocationManager so microG's
 * map never stalls the main thread waiting on microG's fused location service inside Zalo.
 */
public final class MapsLocationSource extends Binder {
    private static final String TAG = "MapsLocationSource";
    private static final String MAP_DELEGATE = "com.google.android.gms.maps.internal.IGoogleMapDelegate";
    private static final String SOURCE = "com.google.android.gms.maps.internal.ILocationSourceDelegate";
    private static final String LISTENER = "com.google.android.gms.maps.internal.IOnLocationChangeListener";
    private static final int SET_LOCATION_SOURCE = 24;
    private static final int ACTIVATE = 1;
    private static final int DEACTIVATE = 2;
    private static final int ON_LOCATION_CHANGED = 2;
    private static final long INTERVAL_MS = 2000;
    private static final float DISTANCE_M = 5f;
    private static final String[] LAST_KNOWN = {
        LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, "fused", LocationManager.PASSIVE_PROVIDER,
    };
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static void install(Object mapDelegate) {
        try {
            Context context = MapsMicroG.hostContext();
            if (context == null || !(mapDelegate instanceof IInterface)) return;
            IBinder map = ((IInterface) mapDelegate).asBinder();
            if (map == null) return;
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                data.writeInterfaceToken(MAP_DELEGATE);
                data.writeStrongBinder(new MapsLocationSource(context));
                map.transact(SET_LOCATION_SOURCE, data, reply, 0);
                reply.readException();
            } finally {
                reply.recycle();
                data.recycle();
            }
            ZaxorLog.i(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "Map location source installed");
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, TAG,
                "Map location source not installed, my-location may stall on microG", failure);
        }
    }

    private final Context context;
    private IBinder listener;
    private boolean requesting;

    private final LocationListener updates = new LocationListener() {
        @Override public void onLocationChanged(Location location) { push(location); }
        @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
        @Override public void onProviderEnabled(String provider) { }
        @Override public void onProviderDisabled(String provider) { }
    };

    private MapsLocationSource(Context context) {
        this.context = context;
    }

    @Override
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        if (code == INTERFACE_TRANSACTION) {
            if (reply != null) reply.writeString(SOURCE);
            return true;
        }
        if (code != ACTIVATE && code != DEACTIVATE) return super.onTransact(code, data, reply, flags);
        data.enforceInterface(SOURCE);
        IBinder activated = code == ACTIVATE ? data.readStrongBinder() : null;
        synchronized (this) {
            listener = activated;
        }
        MAIN.post(activated != null ? this::start : this::stop);
        if (reply != null) reply.writeNoException();
        return true;
    }

    private void start() {
        synchronized (this) {
            if (listener == null) return;
        }
        try {
            LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (manager == null) return;
            boolean fine = granted(Manifest.permission.ACCESS_FINE_LOCATION);
            if (!fine && !granted(Manifest.permission.ACCESS_COARSE_LOCATION)) return;
            Location last = lastKnown(manager);
            if (last != null) push(last);
            stop();
            List<String> providers = manager.getAllProviders();
            if (fine && providers.contains(LocationManager.GPS_PROVIDER)) {
                manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, INTERVAL_MS, DISTANCE_M, updates, Looper.getMainLooper());
                requesting = true;
            }
            if (providers.contains(LocationManager.NETWORK_PROVIDER)) {
                manager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, INTERVAL_MS, DISTANCE_M, updates, Looper.getMainLooper());
                requesting = true;
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "location updates unavailable", failure);
        }
    }

    private void stop() {
        if (!requesting) return;
        requesting = false;
        try {
            LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (manager != null) manager.removeUpdates(updates);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "location updates not removed", failure);
        }
    }

    private boolean granted(String permission) {
        return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }

    private static Location lastKnown(LocationManager manager) {
        Location best = null;
        for (String provider : LAST_KNOWN) {
            try {
                Location location = manager.getLastKnownLocation(provider);
                if (location != null && (best == null || location.getTime() > best.getTime())) best = location;
            } catch (SecurityException | IllegalArgumentException unavailable) {
                // Provider missing or unavailable.
            }
        }
        return best;
    }

    private void push(Location location) {
        IBinder target;
        synchronized (this) {
            target = listener;
        }
        if (target == null || location == null) return;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(LISTENER);
            data.writeInt(1);
            location.writeToParcel(data, 0);
            target.transact(ON_LOCATION_CHANGED, data, reply, 0);
            reply.readException();
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.GOOGLE_MAPS_VIA_MICROG, TAG, "location not delivered to map", failure);
        } finally {
            reply.recycle();
            data.recycle();
        }
    }
}
