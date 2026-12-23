/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.moovit;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Locale;

/** Opens a stop's Street View in Google Maps, because Moovit's own screens draw a Google map and panorama that stay blank. */
@SuppressWarnings("unused")
public final class StreetView {
    /** The Street View screen that waits for the position of its stop. */
    private static volatile WeakReference<Activity> waiting = new WeakReference<>(null);

    private StreetView() {
    }

    /** Marks {@code activity} as the screen to replace once the app has looked up its stop. */
    public static void await(Activity activity) {
        if (!MapSettings.google()) waiting = new WeakReference<>(activity);
    }

    /** Replaces the waiting screen with Google Maps at the stop, given as the app's Google LatLng. */
    public static void open(Object latLng) {
        Activity activity = waiting.get();
        if (activity == null) {
            return;
        }
        waiting.clear();
        try {
            // A LatLng holds two doubles, latitude then longitude, and R8 names them in that order.
            Field[] fields = Arrays.stream(latLng.getClass().getFields())
                .filter(field -> field.getType() == double.class)
                .sorted((a, b) -> a.getName().compareTo(b.getName()))
                .toArray(Field[]::new);
            String point = String.format(Locale.ROOT, "%f,%f", fields[0].getDouble(latLng), fields[1].getDouble(latLng));
            activity.runOnUiThread(() -> show(activity, point));
        } catch (Exception e) {
            Log.w("FakhStreetView", "No position for the stop", e);
        }
    }

    /** Opens the panorama at {@code point} in Google Maps, or in the browser without it, and closes {@code activity}. */
    private static void show(Activity activity, String point) {
        if (activity.isFinishing()) {
            return;
        }
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("google.streetview:cbll=" + point))
                .setPackage("com.google.android.apps.maps"));
        } catch (ActivityNotFoundException noMaps) {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/@?api=1&map_action=pano&viewpoint=" + point)));
            } catch (ActivityNotFoundException noBrowser) {
                Log.w("FakhStreetView", "No app to open Street View", noBrowser);
            }
        }
        activity.finish();
    }
}
