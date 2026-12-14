/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.runtime;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/** The companion discovers and binds Discord. RPC itself never crosses this protocol. */
public final class DiscordProtocol {
    public static final ComponentName BRIDGE = new ComponentName(
            RuntimeProtocol.PACKAGE, RuntimeProtocol.PACKAGE + ".DiscordService");
    public static final String DISCORD_PACKAGE = "com.discord";
    public static final String RPC = "com.discord.socialsdk.rpc.IDiscordRpcService";

    private static final String ENDPOINT = RuntimeProtocol.PACKAGE + ".IDiscordBridge";
    private static final String CALLBACK = RuntimeProtocol.PACKAGE + ".IDiscordBridgeCallback";
    private static final int WATCH = IBinder.FIRST_CALL_TRANSACTION;
    private static final int BIND = WATCH + 1;
    private static final int RELEASE = WATCH + 2;
    private static final int AVAILABLE = IBinder.FIRST_CALL_TRANSACTION;
    private static final int RESULT = AVAILABLE + 1;

    private DiscordProtocol() {}

    public static ServiceInfo resolve(Context context) {
        ResolveInfo result = context.getPackageManager().resolveService(new Intent(RPC).setPackage(DISCORD_PACKAGE), 0);
        ServiceInfo service = result == null ? null : result.serviceInfo;
        return service != null && DISCORD_PACKAGE.equals(service.packageName) && service.exported ? service : null;
    }

    public static Intent bindIntent(ServiceInfo service) {
        // Use just the resolved component, never an implicit intent or a caller-provided target.
        return new Intent(RPC).setClassName(service.packageName, service.name);
    }

    public abstract static class Endpoint extends Binder {
        protected abstract boolean authenticMusic();
        protected abstract void request(IBinder callback, int lease);

        @Override
        protected final boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != WATCH && code != BIND && code != RELEASE) return super.onTransact(code, data, reply, flags);
            if (!authenticMusic()) return false;

            data.enforceInterface(ENDPOINT);
            IBinder callback = data.readStrongBinder();
            int id = code == WATCH ? 0 : data.readInt();
            if (callback == null || (code != WATCH && id <= 0) || data.dataAvail() != 0) return false;

            request(callback, code == RELEASE ? -id : id);
            return true;
        }
    }

    public abstract static class Listener extends Binder {
        private final int runtimeUid;

        protected Listener(int runtimeUid) {
            this.runtimeUid = runtimeUid;
        }

        protected abstract void availability(boolean available);
        protected abstract void result(int lease, int uid, IBinder service);

        @Override
        protected final boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != AVAILABLE && code != RESULT) return super.onTransact(code, data, reply, flags);
            if (getCallingUid() != runtimeUid) return false;

            data.enforceInterface(CALLBACK);
            if (code == AVAILABLE) {
                int value = data.readInt();
                if (data.dataAvail() != 0 || (value != 0 && value != 1)) return false;
                availability(value == 1);
            } else {
                int lease = data.readInt();
                int uid = data.readInt();
                IBinder service = data.readStrongBinder();
                if (data.dataAvail() != 0 || lease <= 0 || (service == null ? uid != -1 : uid < 0)) return false;
                result(lease, uid, service);
            }
            return true;
        }
    }

    public static void watch(IBinder endpoint, Listener peer) throws RemoteException {
        transact(endpoint, ENDPOINT, WATCH, data -> data.writeStrongBinder(peer));
    }

    public static void bind(IBinder endpoint, Listener peer, int lease) throws RemoteException {
        sendLease(endpoint, BIND, peer, lease);
    }

    public static void release(IBinder endpoint, Listener peer, int lease) throws RemoteException {
        sendLease(endpoint, RELEASE, peer, lease);
    }

    private static void sendLease(IBinder endpoint, int code, Listener peer, int lease) throws RemoteException {
        transact(endpoint, ENDPOINT, code, data -> {
            data.writeStrongBinder(peer);
            data.writeInt(lease);
        });
    }

    public static void availability(IBinder peer, boolean available) throws RemoteException {
        transact(peer, CALLBACK, AVAILABLE, data -> data.writeInt(available ? 1 : 0));
    }

    public static void result(IBinder peer, int lease, int uid, IBinder service) throws RemoteException {
        transact(peer, CALLBACK, RESULT, data -> {
            data.writeInt(lease);
            data.writeInt(uid);
            data.writeStrongBinder(service);
        });
    }

    private interface Arguments {
        void write(Parcel data);
    }

    private static void transact(IBinder target, String descriptor, int code, Arguments arguments)
            throws RemoteException {
        Parcel data = Parcel.obtain();
        try {
            data.writeInterfaceToken(descriptor);
            arguments.write(data);
            if (!target.transact(code, data, null, IBinder.FLAG_ONEWAY)) {
                throw new RemoteException("Discord bridge transaction rejected");
            }
        } finally {
            data.recycle();
        }
    }
}
