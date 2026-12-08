package com.every_bits.pr_13.bridge;

import android.app.Service;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.RemoteException;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SuppressWarnings("unused")
public final class Pr13BridgeService extends Service {
    public static final String PERMISSION_BRIDGE = "com.every_bits.pr_13.permission.PR13_BRIDGE";
    private static final Set<String> WHITELISTED_PACKAGES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("dev.maxxy.telemetry"))
    );

    private final IPr13Bridge.Stub binder = new IPr13Bridge.Stub() {
        @Override
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != INTERFACE_TRANSACTION) {
                enforceBridgePermission();
            }
            return super.onTransact(code, data, reply, flags);
        }

        @Override
        public int getProtocolVersion() {
            enforceBridgePermission();
            return IPr13Bridge.PROTOCOL_VERSION;
        }

        @Override
        public List<PrEntry> listPrEntries() {
            enforceBridgePermission();
            return Pr13BridgeRuntime.listPrEntries(Pr13BridgeService.this);
        }

        @Override
        public PrEntry getPrEntry(long id) {
            enforceBridgePermission();
            return Pr13BridgeRuntime.getPrEntry(Pr13BridgeService.this, id);
        }

        @Override
        public PrEntry incrementPrEntry(long id) {
            enforceBridgePermission();
            return Pr13BridgeRuntime.incrementPrEntry(Pr13BridgeService.this, id);
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    private void enforceBridgePermission() {
        int callingUid = Binder.getCallingUid();
        if (callingUid == Process.myUid()) {
            return;
        }
        int callingPid = Binder.getCallingPid();
        if (checkPermission(PERMISSION_BRIDGE, callingPid, callingUid) == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        PackageManager pm = getPackageManager();
        if (pm != null) {
            if (pm.checkSignatures(Process.myUid(), callingUid) == PackageManager.SIGNATURE_MATCH) {
                return;
            }
            if (isWhitelistedUid(pm, callingUid)) {
                return;
            }
        }
        throw new SecurityException(
                "Caller UID " + callingUid + " lacks " + PERMISSION_BRIDGE + " and is not whitelisted"
        );
    }

    private static boolean isWhitelistedUid(PackageManager pm, int callingUid) {
        String[] callerPackages = pm.getPackagesForUid(callingUid);
        if (callerPackages == null || callerPackages.length == 0) {
            return false;
        }
        for (String pkg : callerPackages) {
            if (WHITELISTED_PACKAGES.contains(pkg)) {
                try {
                    ApplicationInfo info = pm.getApplicationInfo(pkg, 0);
                    if (info != null && info.uid == callingUid) {
                        return true;
                    }
                } catch (PackageManager.NameNotFoundException ignored) {
                }
            }
        }
        return false;
    }
}
