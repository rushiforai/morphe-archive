/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package com.lavin33.rvx.runtime;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** Only the connection handshake goes through Runtime. The app retains both ends of its local service. */
public final class LocalBrokerService extends Service {
    private final Binder relay = new Binder() {
        {
            attachInterface(null, "com.google.android.gms.common.internal.IGmsServiceBroker");
        }

        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != 45 && code != 46) return super.onTransact(code, data, reply, flags);
            if (reply == null || (flags & FLAG_ONEWAY) != 0 || data.dataSize() > 65536) return false;
            String pkg;
            if (RuntimeProtocol.caller(LocalBrokerService.this, RuntimeProtocol.YOUTUBE)) pkg = RuntimeProtocol.YOUTUBE;
            else if (RuntimeProtocol.caller(LocalBrokerService.this, RuntimeProtocol.MUSIC)) pkg = RuntimeProtocol.MUSIC;
            else throw new SecurityException("Unknown provider client");

            int start = data.dataPosition();
            data.enforceInterface(getInterfaceDescriptor());
            data.setDataPosition(start);
            long identity = Binder.clearCallingIdentity();
            try {
                IBinder broker = RuntimeService.localBroker(pkg);
                return broker != null && broker.transact(code, data, reply, flags);
            } finally {
                Binder.restoreCallingIdentity(identity);
            }
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return RuntimeProtocol.PROVIDER_ACTION.equals(intent.getAction()) ? relay : null;
    }
}
