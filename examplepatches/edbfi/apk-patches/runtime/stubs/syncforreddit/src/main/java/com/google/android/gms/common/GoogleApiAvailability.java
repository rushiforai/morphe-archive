// SPDX-License-Identifier: AGPL-3.0-or-later
package com.google.android.gms.common;

import android.content.Context;

/**
 * Compile-only stand-in for Google Play services' availability checker bundled in the app, under the names R8 gave it
 * in Sync 23033: {@code q()} is {@code getInstance()}, {@code i(Context)} is {@code isGooglePlayServicesAvailable}.
 * The patches check both before they change anything.
 */
public class GoogleApiAvailability {
    public static GoogleApiAvailability q() {
        throw new UnsupportedOperationException("stub");
    }

    public int i(Context context) {
        throw new UnsupportedOperationException("stub");
    }
}
