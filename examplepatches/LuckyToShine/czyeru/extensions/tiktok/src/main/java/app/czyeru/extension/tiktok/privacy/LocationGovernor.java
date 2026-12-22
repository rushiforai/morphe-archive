/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.extension.tiktok.privacy;

import android.annotation.SuppressLint;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Looper;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.shared.settings.EarlySwitch;
import app.czyeru.extension.tiktok.settings.Settings;

/**
 * Location reads answered with nothing while the switch is on.
 *
 * <p>The last known location comes back null and an update request is dropped on the floor, so
 * its listener never hears anything. A read before the settings context exists takes the switch
 * straight from the saved file.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class LocationGovernor {
    /** {@link Settings#BLOCK_LOCATION}'s key, for the read before the settings context. */
    static final String SWITCH_KEY = "block_location";

    private static boolean blocks(String what) {
        boolean on = Utils.getContext() != null ? Settings.BLOCK_LOCATION.get() : EarlySwitch.isOn(SWITCH_KEY);
        if (!on) return false;
        Logger.printInfo(() -> "Location governor: blocked " + what);
        return true;
    }

    // TikTok declares both location permissions; this stands in for its own call and throws as that would.
    @SuppressLint("MissingPermission")
    public static Location interceptGetLastKnownLocation(LocationManager manager, String provider) {
        if (blocks("getLastKnownLocation for " + provider)) return null;
        return manager.getLastKnownLocation(provider);
    }

    // TikTok declares both location permissions; this stands in for its own call and throws as that would.
    @SuppressLint("MissingPermission")
    public static void interceptRequestSingleUpdate(LocationManager manager, String provider,
            LocationListener listener, Looper looper) {
        if (blocks("requestSingleUpdate for " + provider)) return;
        manager.requestSingleUpdate(provider, listener, looper);
    }

    // TikTok declares both location permissions; this stands in for its own call and throws as that would.
    @SuppressLint("MissingPermission")
    public static void interceptRequestLocationUpdates(LocationManager manager, long minTime,
            float minDistance, Criteria criteria, LocationListener listener, Looper looper) {
        if (blocks("requestLocationUpdates by criteria")) return;
        manager.requestLocationUpdates(minTime, minDistance, criteria, listener, looper);
    }

    // TikTok declares both location permissions; this stands in for its own call and throws as that would.
    @SuppressLint("MissingPermission")
    public static void interceptRequestLocationUpdates(LocationManager manager, String provider,
            long minTime, float minDistance, LocationListener listener) {
        if (blocks("requestLocationUpdates for " + provider)) return;
        manager.requestLocationUpdates(provider, minTime, minDistance, listener);
    }

    // TikTok declares both location permissions; this stands in for its own call and throws as that would.
    @SuppressLint("MissingPermission")
    public static void interceptRequestLocationUpdates(LocationManager manager, String provider,
            long minTime, float minDistance, LocationListener listener, Looper looper) {
        if (blocks("requestLocationUpdates for " + provider)) return;
        manager.requestLocationUpdates(provider, minTime, minDistance, listener, looper);
    }

    /** Where TikTok's location API goes with the switch on: the phone itself, which refuses it. */
    static final String LOCAL_BASE_URL = "https://localhost/";

    /**
     * A URL TikTok's own location API is built on (#379). Apart from the phone's location
     * services, TikTok calls location.tiktokv.com, which it routes to location-v6.tiktokv.us, and
     * that server places the phone by its address. With the switch on the request goes to the
     * phone itself, so the name is never looked up and nothing leaves it.
     */
    public static String locationApiUrl(String url) {
        if (url == null || !blocks("location API request to " + url)) return url;
        return LOCAL_BASE_URL;
    }

    private LocationGovernor() {}
}
