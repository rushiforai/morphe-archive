/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.runtime;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Compiled into both processes. No app classes or arbitrary parcelables cross the boundary. */
public final class RuntimeProtocol {
    public static final String PACKAGE = "com.lavin33.rvx.runtime";
    public static final String SERVICE = PACKAGE + ".RuntimeService";
    public static final String YOUTUBE = "com.google.android.youtube";
    public static final String MUSIC = "com.google.android.apps.youtube.music";
    public static final int VERSION = 1;
    public static final int JAM = 1;
    public static final int VIDEO_DELAY = 1 << 1;
    public static final int GHOST = 1 << 2;
    public static final int DISCORD = 1 << 3;
    public static final int DISCOVERY = 1 << 4;
    public static final int LOCAL_PROVIDER = 1 << 5;
    public static final int LEGACY = JAM | VIDEO_DELAY;
    public static final String PROVIDER_AUTHORITY = PACKAGE + ".localprovider";
    public static final String PROVIDER_ACTION = "app.morphe.extension.potokens.service.START";
    public static final int REGISTRATION_REJECTED = -1;

    private static final String ENDPOINT = PACKAGE + ".IEndpoint";
    private static final String CALLBACK = PACKAGE + ".ICallback";
    private static final int REGISTER = IBinder.FIRST_CALL_TRANSACTION;
    private static final int PING = REGISTER + 1;
    private static final int DELAY = REGISTER + 2;
    private static final int REGISTER_CAPABILITIES = REGISTER + 3;
    private static final int LOCAL_BROKER = REGISTER + 4;
    private static final int NOT_IMPLEMENTED = -2;

    private RuntimeProtocol() {}

    @SuppressWarnings("deprecation")
    static PackageInfo signedPackageInfo(Context context, String packageName)
            throws PackageManager.NameNotFoundException {
        return context.getPackageManager().getPackageInfo(packageName, Build.VERSION.SDK_INT >= 28
                ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES);
    }

    public static boolean trusted(Context context, String packageName) {
        try {
            return trusted(signedPackageInfo(context, packageName), packageName);
        } catch (PackageManager.NameNotFoundException | SecurityException e) {
            return false;
        }
    }

    // Pin the current signer, including Google's distinct APK v3.1 signers on Android 13+.
    @SuppressWarnings("deprecation")
    static boolean trusted(PackageInfo info, String packageName) {
        try {
            if (info.sharedUserId != null || !packageName.equals(info.packageName)) return false;
            Signature[] signatures = Build.VERSION.SDK_INT >= 28
                    ? (info.signingInfo == null ? null : info.signingInfo.getApkContentsSigners()) : info.signatures;
            if (signatures == null || signatures.length != 1) return false;
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(signatures[0].toByteArray());
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) {
                hex.append(Character.forDigit((b & 255) >>> 4, 16));
                hex.append(Character.forDigit(b & 15, 16));
            }
            String signer = hex.toString();
            switch (packageName) {
                case JamProtocol.LAYER:
                    return signer.equals("46f5e42763b17777fb527b1477ae88b3649ec6c14674d232477e70d6e7e91940");
                case PACKAGE:
                    return signer.equals("e3f986bce143df860c272abf137a0dbcf70e11064efbb8189f35537d8543eb68");
                case YOUTUBE:
                    return signer.equals("5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6")
                            || signer.equals("3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a");
                case MUSIC:
                    return signer.equals("6a2f65ec694a6a632acdcb5080912a565f903d4b8d83f0eb8e44fbdf2660d8e1")
                            || signer.equals("a2a1ad7ba7f41dfca4514e2afeb90691719af6d0fdbed4b09bbf0ed897701ceb");
                default:
                    return false;
            }
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        }
    }

    /** Call on the incoming Binder thread, before dispatching work to any executor. */
    public static boolean caller(Context context, String packageName) {
        int uid = Binder.getCallingUid();
        PackageManager pm = context.getPackageManager();
        try {
            String[] packages = pm.getPackagesForUid(uid);
            return packages != null && packages.length == 1 && packages[0].equals(packageName)
                    && pm.getPackageUid(packageName, 0) == uid && trusted(context, packageName);
        } catch (PackageManager.NameNotFoundException | SecurityException e) {
            return false;
        }
    }

    public static int appCapabilities(String pkg) {
        if (MUSIC.equals(pkg)) return JAM | DISCORD | LOCAL_PROVIDER;
        if (YOUTUBE.equals(pkg)) return VIDEO_DELAY | GHOST | DISCOVERY | LOCAL_PROVIDER;
        return 0;
    }

    public abstract static class Endpoint extends Binder {
        /** Reports the capabilities this endpoint actually implements. */
        protected abstract int capabilities();

        protected abstract boolean register(String pkg, IBinder callback, int capabilities);

        @Override
        protected final boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != REGISTER && code != REGISTER_CAPABILITIES) return super.onTransact(code, data, reply, flags);
            if (reply == null || (flags & FLAG_ONEWAY) != 0 || data.dataSize() > 1024) return false;

            data.enforceInterface(ENDPOINT);
            if (data.readInt() != VERSION) return false;

            String pkg = data.readString();
            IBinder callback = data.readStrongBinder();
            int expectedBytes = code == REGISTER_CAPABILITIES ? Integer.BYTES : 0;
            int accepted = REGISTRATION_REJECTED;
            int validForApp = appCapabilities(pkg);
            if (data.dataAvail() == expectedBytes && callback != null && validForApp != 0) {
                int offered = code == REGISTER_CAPABILITIES ? data.readInt() : LEGACY;
                int agreed = offered & validForApp & capabilities();
                if (register(pkg, callback, agreed)) accepted = agreed;
            }

            reply.writeNoException();
            reply.writeInt(code == REGISTER ? (accepted == REGISTRATION_REJECTED ? 0 : 1) : accepted);
            return true;
        }
    }

    public abstract static class Callback extends Binder {
        protected abstract boolean ping();
        protected abstract boolean delay(int millis);

        protected IBinder localBroker() {
            return null;
        }

        @Override
        protected final boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != PING && code != DELAY && code != LOCAL_BROKER) {
                return super.onTransact(code, data, reply, flags);
            }
            if (reply == null || (flags & FLAG_ONEWAY) != 0 || data.dataSize() > 1024) return false;
            data.enforceInterface(CALLBACK);
            if (data.readInt() != VERSION) return false;
            if (data.dataAvail() != (code == DELAY ? Integer.BYTES : 0)) return false;
            if (code == LOCAL_BROKER) {
                IBinder broker = localBroker();
                reply.writeNoException();
                reply.writeStrongBinder(broker);
                return true;
            }
            boolean ok = code == PING ? ping() : delay(data.readInt());
            reply.writeNoException();
            reply.writeInt(ok ? 1 : 0);
            return true;
        }
    }

    public static boolean register(IBinder endpoint, String pkg, IBinder callback) throws RemoteException {
        return sendRegistration(endpoint, REGISTER, pkg, callback, 0) == 1;
    }

    /** Returns the agreed mask, or {@link #REGISTRATION_REJECTED}. A zero mask is a valid connection. */
    public static int negotiate(IBinder endpoint, String pkg, IBinder callback, int offered) throws RemoteException {
        int allowed = offered & appCapabilities(pkg);
        int accepted = sendRegistration(endpoint, REGISTER_CAPABILITIES, pkg, callback, allowed);
        if (accepted != NOT_IMPLEMENTED) {
            // Never silently downgrade when a peer explicitly refuses or sends a malformed mask.
            return (accepted & ~allowed) == 0 ? accepted : REGISTRATION_REJECTED;
        }

        // A v1 endpoint predating this transaction implements its app's original capability.
        return register(endpoint, pkg, callback) ? allowed & LEGACY : REGISTRATION_REJECTED;
    }

    private static int sendRegistration(IBinder endpoint, int code, String pkg, IBinder callback, int offered)
            throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(ENDPOINT);
            data.writeInt(VERSION);
            data.writeString(pkg);
            data.writeStrongBinder(callback);
            if (code == REGISTER_CAPABILITIES) data.writeInt(offered);

            if (!endpoint.transact(code, data, reply, 0)) return NOT_IMPLEMENTED;

            reply.readException();
            if (reply.dataAvail() != Integer.BYTES) return REGISTRATION_REJECTED;
            return Math.max(REGISTRATION_REJECTED, reply.readInt());
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static IBinder localBroker(IBinder callback) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(CALLBACK);
            data.writeInt(VERSION);
            if (!callback.transact(LOCAL_BROKER, data, reply, 0)) return null;
            reply.readException();
            return reply.readStrongBinder();
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    public static boolean ping(IBinder callback) throws RemoteException {
        return sendCallback(callback, PING, 0);
    }

    public static boolean delay(IBinder callback, int millis) throws RemoteException {
        return sendCallback(callback, DELAY, millis);
    }

    private static boolean sendCallback(IBinder peer, int code, int millis) throws RemoteException {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(CALLBACK);
            data.writeInt(VERSION);
            if (code == DELAY) data.writeInt(millis);

            if (!peer.transact(code, data, reply, 0)) return false;

            reply.readException();
            return reply.dataAvail() == Integer.BYTES && reply.readInt() == 1;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }
}
