/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package com.lavin33.rvx.runtime;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import app.morphe.extension.shared.runtime.JamProtocol;
import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** The stock manifests cannot declare queries for us. Grant access only to protocol metadata. */
public final class VisibilityReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!(RuntimeProtocol.PACKAGE + ".CONNECT").equals(intent.getAction())) return;
        if (Build.VERSION.SDK_INT < 30) return;
        grant(context, RuntimeProtocol.YOUTUBE);
        grant(context, RuntimeProtocol.MUSIC);
        // Jam Layer binds back to its paired client, including after a reboot.
        grant(context, JamProtocol.LAYER);
    }

    private static void grant(Context context, String pkg) {
        if (!RuntimeProtocol.trusted(context, pkg)) return;
        try {
            context.grantUriPermission(pkg, ProtocolProvider.VERSION_URI, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Log.i("RVXRuntime", "Granted protocol metadata to " + pkg);
        } catch (SecurityException | IllegalArgumentException e) {
            Log.w("RVXRuntime", "Cannot grant protocol metadata to " + pkg, e);
        }
    }
}
