/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.runtime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.RemoteException;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowApplicationPackageManager;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = DiscordProtocolTest.DiscordPackageManager.class)
public class DiscordProtocolTest {
    @Test
    public void discoveryDoesNotCacheAbsenceOrAcceptLookalikeServices() {
        Context context = RuntimeEnvironment.getApplication();
        DiscordPackageManager packages = Shadow.extract(context.getPackageManager());
        assertNull(DiscordProtocol.resolve(context));

        packages.service = service("lookalike.app", true);
        assertNull(DiscordProtocol.resolve(context));
        packages.service = service("com.discord", false);
        assertNull(DiscordProtocol.resolve(context));

        packages.service = service("com.discord", true);
        Intent binding = DiscordProtocol.bindIntent(DiscordProtocol.resolve(context));
        assertEquals(new ComponentName("com.discord", "com.discord.ExampleRpcService"), binding.getComponent());
        assertEquals("com.discord.socialsdk.rpc.IDiscordRpcService", binding.getAction());
        packages.service = null;
        assertNull(DiscordProtocol.resolve(context));
    }

    @Test
    public void unsignedCallerCannotWatchOrObtainDiscordBinder() {
        DiscordProtocol.Endpoint bridge = new DiscordProtocol.Endpoint() {
            @Override
            protected boolean authenticMusic() {
                return RuntimeProtocol.caller(RuntimeEnvironment.getApplication(), RuntimeProtocol.MUSIC);
            }

            @Override
            protected void request(IBinder callback, int lease) {
                throw new AssertionError("Ordinary apps cannot make bridge requests");
            }
        };
        DiscordProtocol.Listener callback = unexpectedCallback(Process.myUid());
        assertThrows(RemoteException.class, () -> DiscordProtocol.watch(bridge, callback));
        assertThrows(RemoteException.class, () -> DiscordProtocol.bind(bridge, callback, 1));
    }

    @Test
    public void callerCannotInjectTargetOrForgeCallback() throws RemoteException {
        DiscordProtocol.Endpoint bridge = new DiscordProtocol.Endpoint() {
            @Override protected boolean authenticMusic() { return true; }
            @Override protected void request(IBinder callback, int lease) {
                throw new AssertionError("A bind request with extra routing data must be rejected");
            }
        };
        Parcel request = Parcel.obtain();
        try {
            request.writeInterfaceToken(RuntimeProtocol.PACKAGE + ".IDiscordBridge");
            request.writeStrongBinder(new Binder());
            request.writeInt(1);
            request.writeString("other.app/Service");
            assertFalse(bridge.transact(IBinder.FIRST_CALL_TRANSACTION + 1, request, null, IBinder.FLAG_ONEWAY));
        } finally {
            request.recycle();
        }

        DiscordProtocol.Listener wrongUid = unexpectedCallback(Process.myUid() + 1);
        assertThrows(RemoteException.class, () -> DiscordProtocol.availability(wrongUid, true));
        assertThrows(RemoteException.class, () -> DiscordProtocol.result(wrongUid, 1, 12345, new Binder()));
    }

    private static DiscordProtocol.Listener unexpectedCallback(int expectedUid) {
        return new DiscordProtocol.Listener(expectedUid) {
            @Override protected void availability(boolean available) {
                throw new AssertionError("Unexpected discovery event");
            }

            @Override protected void result(int lease, int uid, IBinder service) {
                throw new AssertionError("Unexpected Discord binder");
            }
        };
    }

    private static ServiceInfo service(String pkg, boolean exported) {
        ServiceInfo service = new ServiceInfo();
        service.packageName = pkg;
        service.name = pkg + ".ExampleRpcService";
        service.exported = exported;
        service.enabled = true;
        service.applicationInfo = new ApplicationInfo();
        service.applicationInfo.enabled = true;
        return service;
    }

    @Implements(className = "android.app.ApplicationPackageManager", isInAndroidSdk = false)
    public static class DiscordPackageManager extends ShadowApplicationPackageManager {
        ServiceInfo service;

        @Implementation
        protected ResolveInfo resolveService(Intent intent, int flags) {
            if (service == null || !"com.discord".equals(intent.getPackage())
                    || !"com.discord.socialsdk.rpc.IDiscordRpcService".equals(intent.getAction())) return null;
            ResolveInfo result = new ResolveInfo();
            result.serviceInfo = service;
            return result;
        }
    }
}
