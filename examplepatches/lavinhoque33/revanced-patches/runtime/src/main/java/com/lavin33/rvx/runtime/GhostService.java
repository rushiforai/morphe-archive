/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package com.lavin33.rvx.runtime;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.IBinder;

import app.morphe.extension.shared.runtime.GhostProtocol;
import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** Only the original, signed YouTube process can configure the optional Android share target. */
public final class GhostService extends Service {
    private final GhostProtocol.Endpoint endpoint = new GhostProtocol.Endpoint() {
        @Override
        protected boolean configure(boolean enabled) {
            if (!RuntimeProtocol.caller(GhostService.this, RuntimeProtocol.YOUTUBE)) return false;
            long identity = Binder.clearCallingIdentity();
            try {
                setEnabled(GhostService.this, enabled);
                return true;
            } finally {
                Binder.restoreCallingIdentity(identity);
            }
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return endpoint;
    }

    static void disable(Context context) {
        long identity = Binder.clearCallingIdentity();
        try {
            setEnabled(context, false);
        } finally {
            Binder.restoreCallingIdentity(identity);
        }
    }

    private static void setEnabled(Context context, boolean enabled) {
        ComponentName component = new ComponentName(context, GhostShareActivity.class);
        PackageManager pm = context.getPackageManager();
        boolean current = pm.getComponentEnabledSetting(component) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        if (current != enabled) {
            pm.setComponentEnabledSetting(component, enabled ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    : PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP);
        }
    }
}
