/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.jam;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import app.morphe.extension.music.patches.jam.ipc.IJamBridge;

import com.lavin33.rvx.runtime.JamRelayService;

/** Uses the service name expected by the official Jam Layer when paired with the runtime. */
public final class JamBridgeService extends Service {
    private final IJamBridge.Stub bridge = new IJamBridge.Stub() {
        @Override
        public String call(String cap, String request) throws RemoteException {
            return JamRelayService.callMusic(JamBridgeService.this, cap, request);
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return bridge;
    }
}
