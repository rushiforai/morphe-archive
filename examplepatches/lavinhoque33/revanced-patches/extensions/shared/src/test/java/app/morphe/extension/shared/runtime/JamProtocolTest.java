/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.runtime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.morphe.extension.music.patches.jam.ipc.BridgeProtocol;
import app.morphe.extension.music.patches.jam.ipc.IJamBridge;
import app.morphe.extension.music.patches.jam.ipc.IJamCompanion;
import app.morphe.extension.music.patches.jam.ipc.Trust;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class JamProtocolTest {
    private static final String CAP = "0123456789abcdef".repeat(4);
    private IJamBridge queue;
    private int registrations;

    // Force both proxy implementations through Parcel, not the local-interface shortcut.
    private final JamProtocol.Relay relay = new JamProtocol.Relay() {
        @Override public IInterface queryLocalInterface(String name) { return null; }

        @Override protected boolean register(String cap, IBinder bridge) {
            registrations++;
            if (!Trust.equal(CAP, cap)) return false;
            queue = IJamBridge.Stub.asInterface(bridge);
            return true;
        }

        @Override public String call(String cap, String request) throws RemoteException {
            Trust.capability(CAP, cap);
            return queue.call(cap, request);
        }
    };

    @Test
    public void rejectedRegistrationCannotReplaceChannelOrSwallowLayerTransactions() throws Exception {
        IJamBridge.Stub music = new IJamBridge.Stub() {
            @Override public IInterface queryLocalInterface(String name) { return null; }

            @Override public String call(String cap, String request) {
                Trust.capability(CAP, cap);
                if (!request.equals("{\"op\":\"SNAPSHOT\"}")) throw new IllegalArgumentException();
                return "{\"ok\":true,\"revision\":14,\"items\":[{\"id\":\"54\"}]}";
            }
        };
        assertTrue(JamProtocol.register(relay, CAP, music));
        assertFalse(JamProtocol.register(relay, CAP, null));
        assertFalse(JamProtocol.register(relay, "short", relay));
        assertFalse(JamProtocol.register(relay, null, relay));
        assertEquals(1, registrations);
        assertFalse(JamProtocol.register(relay, "b".repeat(64), relay));
        String result = IJamCompanion.Stub.asInterface(relay).call(CAP, "{\"op\":\"SNAPSHOT\"}");
        JSONObject snapshot = BridgeProtocol.validate(new JSONObject(result));
        assertEquals(14, snapshot.getInt("revision"));
        assertEquals("54", snapshot.getJSONArray("items").getJSONObject(0).getString("id"));
    }
}
