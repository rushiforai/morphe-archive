/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.moovit;

import android.content.Context;
import android.util.Log;
import android.view.View;

import app.fakh.extension.shared.AppMetaData;
import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.HostedScreens;

/**
 * The map Moovit draws with, picked in Fakh Patches: its own OpenStreetMap map, or Google Maps with the user's API key.
 * Google rejects Moovit's own key in a resigned app.
 */
@SuppressWarnings("unused")
public final class MapSettings {
    private static final String TAG = "FakhMaps";
    static final String GOOGLE = "map_google";
    static final String KEY = "google_maps_api_key";
    /** Whether Google accepted the key for Places API (New) when it was saved. */
    static final String PLACES_WORK = "google_places_work";
    /** What the Maps SDK did with the key when it was saved: WORKS, REFUSED, or empty when it could not be checked. */
    static final String MAPS_CHECK = "google_maps_check";
    static final String WORKS = "works";
    static final String REFUSED = "refused";
    /** Where search takes place suggestions from: FROM_OSM, FROM_GOOGLE, or empty for nowhere. */
    static final String SUGGESTIONS = "place_suggestions";
    static final String FROM_OSM = "osm";
    static final String FROM_GOOGLE = "google";

    /** Whether this process runs on Google Maps. Read once, since a change applies after a restart. */
    private static Boolean google;

    private MapSettings() {
    }

    /** Whether the app keeps Google Maps and its own screens. */
    static synchronized boolean google() {
        if (google == null) google = chosen();
        return google;
    }

    private static boolean chosen() {
        return Features.value(GOOGLE, false) && !Features.text(KEY, "").isEmpty() && !refused();
    }

    static boolean refused() {
        return Features.text(MAPS_CHECK, "").equals(REFUSED);
    }

    /**
     * Hands the user's key to Google Maps, which reads it from the manifest. Called first in Application.onCreate. False
     * when the app must not start in this process.
     */
    public static boolean start(Context application) {
        if (KeyCheckActivity.running()) return false;
        try {
            if (!google()) return true;
            AppMetaData.set(application, "com.google.android.geo.API_KEY", Features.text(KEY, ""));
        } catch (Exception e) {
            Log.w(TAG, "Could not set the Google Maps API key", e);
        }
        return true;
    }

    /** Whether search takes place suggestions from Google with the user's key. Google allows them only next to its own map. */
    public static boolean places() {
        return google() && Features.value(PLACES_WORK, false) && Features.text(SUGGESTIONS, "").equals(FROM_GOOGLE);
    }

    /** Whether search takes place suggestions from OpenStreetMap, in place of Google's. */
    static boolean photon() {
        return Features.text(SUGGESTIONS, "").equals(FROM_OSM);
    }

    /**
     * The API key for a request to {@code target}, its Uri or connection. Only place searches get the user's key, not
     * the requests that locate the phone from nearby Wi-Fi and cell towers.
     */
    public static String placesKey(Object target, String key) {
        String address = String.valueOf(target);
        return places() && (address.contains("places.googleapis.com") || address.contains("/maps/api/geocode/"))
                ? Features.text(KEY, key) : key;
    }

    /** The map implementation to use in place of {@code type}, a MapImplType. */
    public static Object mapType(Object type) {
        if (google() || type == null) return type;
        for (Object each : ((Enum<?>) type).getDeclaringClass().getEnumConstants()) {
            if (((Enum<?>) each).name().equals("NUTITEQ")) return each;
        }
        return type;
    }

    /** Makes the Fakh Patches row of Moovit's side menu open its page. */
    public static void attach(View menu) {
        View row = menu.findViewWithTag("fakh_patches");
        if (row == null) return;
        row.setOnClickListener(view -> view.getContext().startActivity(HostedScreens.intent(view.getContext(), FakhPatchesActivity.class)));
    }
}
