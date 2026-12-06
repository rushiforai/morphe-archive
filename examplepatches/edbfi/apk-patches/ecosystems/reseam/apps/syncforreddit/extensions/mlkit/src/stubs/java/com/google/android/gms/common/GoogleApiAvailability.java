// SPDX-License-Identifier: AGPL-3.0-or-later

package com.google.android.gms.common;

import android.content.Context;

/** Sync 23033's R8 names: {@code q()} is {@code getInstance()}, {@code i(Context)} {@code isGooglePlayServicesAvailable}. */
public class GoogleApiAvailability {
    public static GoogleApiAvailability q() { throw new UnsupportedOperationException(); }
    public int i(Context context) { throw new UnsupportedOperationException(); }
}
