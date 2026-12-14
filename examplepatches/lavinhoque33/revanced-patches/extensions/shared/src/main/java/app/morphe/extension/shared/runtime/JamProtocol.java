/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.runtime;

import android.content.Context;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import app.morphe.extension.music.patches.jam.ipc.IJamCompanion;

/** Only Music and RVX Runtime speak the registration extension. Layer sees its normal v1 interfaces. */
public final class JamProtocol {
    public static final String LAYER = "app.morphe.jam.companion";
    public static final String RELAY = RuntimeProtocol.PACKAGE + ".JamRelayService";
    public static final String ACTIVITY = RuntimeProtocol.PACKAGE + ".JamActivity";
    public static final String PAIR = "app.morphe.jam.PAIR";
    public static final String SCAN = "app.morphe.jam.SCAN";
    public static final String SETUP = RuntimeProtocol.PACKAGE + ".JAM_SETUP";

    private static final String DESCRIPTOR = RuntimeProtocol.PACKAGE + ".IJamRegistration.v1";
    private static final int REGISTER = IBinder.FIRST_CALL_TRANSACTION + 1;

    private JamProtocol() {}

    public static boolean trustedLayer(Context context) {
        return RuntimeProtocol.trusted(context, LAYER);
    }

    public static boolean layerCaller(Context context) {
        return RuntimeProtocol.caller(context, LAYER);
    }

    public static boolean register(IBinder relay, String cap, IBinder bridge) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            data.writeString(cap);
            data.writeStrongBinder(bridge);
            if (!relay.transact(REGISTER, data, reply, 0)) return false;
            reply.readException();
            return reply.readInt() == 1;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public abstract static class Relay extends IJamCompanion.Stub {
        protected abstract boolean register(String cap, IBinder bridge) throws RemoteException;

        @Override
        public final boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != REGISTER) return super.onTransact(code, data, reply, flags);
            if (reply == null || (flags & FLAG_ONEWAY) != 0 || data.dataSize() > 1024) return false;
            data.enforceInterface(JamProtocol.DESCRIPTOR);
            String cap = data.readString();
            IBinder bridge = data.readStrongBinder();
            boolean ok = cap != null && cap.length() == 64 && bridge != null && data.dataAvail() == 0
                    && register(cap, bridge);
            reply.writeNoException();
            reply.writeInt(ok ? 1 : 0);
            return true;
        }
    }
}
