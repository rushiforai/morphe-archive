/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

/**
 * 100% clean-room KazeXor Car Host bridge service enabling open-source Android Auto
 * hosts and cloned packages to bind and exchange navigation/alert telemetry safely.
 */
public final class MapsX0RCarAppService extends Service {

    private final IBinder localBinder = new LocalCarBinder();

    public final class LocalCarBinder extends Binder {
        public MapsX0RCarAppService getService() {
            return MapsX0RCarAppService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        ZaxorMapsPrefs.refresh(this);
        if (!MapsCarHostAndEvBridge.isAnyCarHostAllowed()) {
            return null;
        }
        ZaxorMapsPrefs.recordHit("car.host_service_bound");
        return localBinder;
    }
}
