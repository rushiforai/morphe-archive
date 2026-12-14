/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.runtime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class RuntimeProtocolTest {
    private static final int REGISTER = IBinder.FIRST_CALL_TRANSACTION;
    private static final int REGISTER_CAPABILITIES = REGISTER + 3;
    private static final int YOUTUBE_FEATURES = RuntimeProtocol.VIDEO_DELAY | RuntimeProtocol.GHOST
            | RuntimeProtocol.DISCOVERY | RuntimeProtocol.LOCAL_PROVIDER;
    private static final int MUSIC_FEATURES = RuntimeProtocol.JAM | RuntimeProtocol.DISCORD
            | RuntimeProtocol.LOCAL_PROVIDER;
    private static final int ALL_CAPABILITIES = YOUTUBE_FEATURES | MUSIC_FEATURES;

    private int applied;
    private IBinder connected;
    private int registeredCapabilities;
    private int availableCapabilities = ALL_CAPABILITIES;
    private final RuntimeProtocol.Callback callback = new RuntimeProtocol.Callback() {
        @Override protected boolean ping() { return true; }

        @Override protected boolean delay(int millis) {
            applied = millis;
            return false;
        }
    };
    private final RuntimeProtocol.Endpoint endpoint = new RuntimeProtocol.Endpoint() {
        @Override protected int capabilities() { return availableCapabilities; }

        @Override protected boolean register(String pkg, IBinder peer, int capabilities) {
            connected = peer;
            registeredCapabilities = capabilities;
            return true;
        }
    };

    @Test
    public void invalidRegistrationCannotDisplaceExistingCallback() throws RemoteException {
        assertTrue(RuntimeProtocol.register(endpoint, RuntimeProtocol.YOUTUBE, callback));
        assertFalse(RuntimeProtocol.register(endpoint, "other.app", endpoint));
        assertFalse(RuntimeProtocol.register(endpoint, RuntimeProtocol.MUSIC, null));
        assertTrue(RuntimeProtocol.ping(connected));
        assertFalse(RuntimeProtocol.delay(connected, -125));
        assertEquals(-125, applied);
    }

    @Test
    public void registrationGrantsOnlyFeaturesForTheCallingApp() throws RemoteException {
        assertEquals(MUSIC_FEATURES, rawRegistration(RuntimeProtocol.MUSIC, ALL_CAPABILITIES));
        assertEquals(MUSIC_FEATURES, registeredCapabilities);
        assertEquals(YOUTUBE_FEATURES, rawRegistration(RuntimeProtocol.YOUTUBE, ALL_CAPABILITIES));
        assertEquals(YOUTUBE_FEATURES, registeredCapabilities);
    }

    @Test
    public void installedRuntimeOneDoesNotAdvertiseNewComponents() throws RemoteException {
        availableCapabilities = RuntimeProtocol.LEGACY;
        assertEquals(RuntimeProtocol.JAM, RuntimeProtocol.negotiate(
                endpoint, RuntimeProtocol.MUSIC, callback, MUSIC_FEATURES));
        assertEquals(RuntimeProtocol.VIDEO_DELAY, RuntimeProtocol.negotiate(
                endpoint, RuntimeProtocol.YOUTUBE, callback, YOUTUBE_FEATURES));
        assertTrue(RuntimeProtocol.register(endpoint, RuntimeProtocol.YOUTUBE, callback));
        assertEquals(RuntimeProtocol.VIDEO_DELAY, registeredCapabilities);
        assertNull(RuntimeProtocol.localBroker(callback));
    }

    @Test
    public void localProviderUsesOnlyTheRegisteredAppsBroker() throws RemoteException {
        Binder local = new Binder();
        RuntimeProtocol.Callback app = new RuntimeProtocol.Callback() {
            @Override protected boolean ping() { return true; }
            @Override protected boolean delay(int millis) { return false; }
            @Override protected IBinder localBroker() { return local; }
        };
        assertEquals(RuntimeProtocol.LOCAL_PROVIDER, RuntimeProtocol.negotiate(
                endpoint, RuntimeProtocol.MUSIC, app, RuntimeProtocol.LOCAL_PROVIDER));
        assertSame(local, RuntimeProtocol.localBroker(connected));
        assertTrue(RuntimeProtocol.register(endpoint, RuntimeProtocol.MUSIC, callback));
        assertNull(RuntimeProtocol.localBroker(connected));
    }

    @Test
    public void connectionWithoutCommonFeaturesDoesNotClaimAvailability() throws RemoteException {
        assertEquals(0, RuntimeProtocol.negotiate(endpoint, RuntimeProtocol.MUSIC, callback, 0));
        assertEquals(0, registeredCapabilities);

        availableCapabilities = RuntimeProtocol.JAM;
        assertEquals(0, RuntimeProtocol.negotiate(endpoint, RuntimeProtocol.YOUTUBE, callback, ALL_CAPABILITIES));
        assertEquals(0, registeredCapabilities);
    }

    @Test
    public void explicitlyRejectedOrMalformedNegotiationNeverFallsBack() throws RemoteException {
        for (int invalidReply : new int[]{
                RuntimeProtocol.REGISTRATION_REJECTED, RuntimeProtocol.VIDEO_DELAY, -2
        }) {
            Binder endpointWithInvalidMask = new Binder() {
                @Override
                protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
                    if (code == REGISTER) throw new AssertionError("Invalid negotiation must not use v1 fallback");

                    reply.writeNoException();
                    reply.writeInt(invalidReply);
                    return true;
                }
            };
            int accepted = RuntimeProtocol.negotiate(
                    endpointWithInvalidMask, RuntimeProtocol.MUSIC, callback, ALL_CAPABILITIES);
            assertEquals(RuntimeProtocol.REGISTRATION_REJECTED, accepted);
        }
    }

    @Test
    public void negotiationCanRegisterWithLegacyEndpointWithoutExpandingLocalCapabilities() throws RemoteException {
        Binder legacy = new Binder() {
            @Override
            protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
                if (code != REGISTER) return false;

                data.enforceInterface(RuntimeProtocol.PACKAGE + ".IEndpoint");
                assertEquals(1, data.readInt());
                assertEquals(RuntimeProtocol.YOUTUBE, data.readString());
                assertEquals(callback, data.readStrongBinder());
                assertEquals(0, data.dataAvail());
                reply.writeNoException();
                reply.writeInt(1);
                return true;
            }
        };
        assertEquals(RuntimeProtocol.VIDEO_DELAY,
                RuntimeProtocol.negotiate(legacy, RuntimeProtocol.YOUTUBE, callback, ALL_CAPABILITIES));
        assertEquals(0, RuntimeProtocol.negotiate(legacy, RuntimeProtocol.YOUTUBE, callback, 0));
    }

    private int rawRegistration(String pkg, int offered) throws RemoteException {
        Parcel request = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            request.writeInterfaceToken(RuntimeProtocol.PACKAGE + ".IEndpoint");
            request.writeInt(RuntimeProtocol.VERSION);
            request.writeString(pkg);
            request.writeStrongBinder(callback);
            request.writeInt(offered);
            assertTrue(endpoint.transact(REGISTER_CAPABILITIES, request, reply, 0));
            reply.readException();
            return reply.readInt();
        } finally {
            reply.recycle();
            request.recycle();
        }
    }

    @Test
    public void wrongVersionOrExtraDataCannotChangeDelay() throws RemoteException {
        for (int version : new int[]{RuntimeProtocol.VERSION, RuntimeProtocol.VERSION + 1}) {
            Parcel request = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                request.writeInterfaceToken(RuntimeProtocol.PACKAGE + ".ICallback");
                request.writeInt(version);
                request.writeInt(-250);
                if (version == RuntimeProtocol.VERSION) request.writeInt(0);
                assertFalse(callback.transact(IBinder.FIRST_CALL_TRANSACTION + 2, request, reply, 0));
                assertEquals(0, applied);
            } finally {
                reply.recycle();
                request.recycle();
            }
        }
    }

    @Test
    public void ordinaryApplicationCannotClaimPlayOrRuntimeIdentity() {
        for (String pkg : new String[]{RuntimeProtocol.PACKAGE, RuntimeProtocol.YOUTUBE, RuntimeProtocol.MUSIC}) {
            assertFalse(RuntimeProtocol.caller(RuntimeEnvironment.getApplication(), pkg));
        }
    }
}
