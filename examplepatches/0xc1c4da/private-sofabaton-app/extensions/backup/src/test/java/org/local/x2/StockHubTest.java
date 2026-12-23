package org.local.x2;

import static org.junit.Assert.*;

import java.util.ArrayList;
import org.junit.After;
import org.junit.Test;
import sofabaton.backup.Host.*;

public final class StockHubTest {
    private static final class Reply implements HubPort.Reply {
        int failures;
        @Override public void done(String json) { fail("Unexpected acknowledgement"); }
        @Override public void failed(String reason) { failures++; }
    }

    @After public void disconnect() {
        p90.OooO00o = null;
        d5.OooO00o = null;
    }

    @Test public void identityIsReadOnlyAndRequiresConnectedX2() {
        StockHub port = new StockHub();
        assertNull(port.identity());
        q90 socket = p90.OooO00o = new q90();
        o90 original = socket.OooO00o = new o90() {};
        d5.OooO00o = new s10() {
            @Override public boolean OooOOOO() { return true; }
        };
        HubBean hub = new HubBean();
        d5.OooO00o.OooO0OO = hub;
        hub.hardware_version = 3;
        hub.firmware_version = 16;
        hub.mac = "fixture";
        assertNull(port.identity());
        socket.OooO0Oo = true;
        assertEquals("fixture|3|16", port.identity());
        hub.hardware_version = 2;
        assertNull(port.identity());
        hub.hardware_version = 3;
        hub.mac = "";
        assertNull(port.identity());
        hub.mac = "fixture";
        d5.OooO00o = new s10() {
            @Override public boolean OooOOOO() { return false; }
        };
        d5.OooO00o.OooO0OO = hub;
        assertNull(port.identity());
        assertSame(original, socket.OooO00o);
    }

    @Test public void interruptionDoesNotDetachReplacementOrDeliverTwice() {
        StockHub hub = new StockHub();
        q90 socket = p90.OooO00o = new q90();
        socket.OooO0O0 = new ArrayList<>();
        socket.OooO0O0.add(new byte[1]);
        socket.OooO0OO = 1;
        Reply first = new Reply(), second = new Reply();
        StockHub.Call call = hub.active = new StockHub.Call(hub, first, "fixture|3|16");
        call.listener = call;
        hub.sync(second);
        assertEquals(1, second.failures);
        o90 replacement = socket.OooO00o = new o90() {};
        call.success();
        call.fail();
        assertEquals(1, first.failures);
        assertSame(replacement, socket.OooO00o);
        assertEquals(1, socket.OooO0O0.size());
        assertEquals(1, socket.OooO0OO);
        assertNull(hub.active);
    }

    @Test public void cancellationDiscardsOnlyOwnedFramesAndIgnoresLateCallbacks() {
        StockHub hub = new StockHub();
        q90 socket = p90.OooO00o = new q90();
        socket.OooO0O0 = new ArrayList<>();
        socket.OooO0O0.add(new byte[1]);
        socket.OooO0OO = 1;
        Reply reply = new Reply();
        StockHub.Call call = hub.active = new StockHub.Call(hub, reply, "fixture|3|16");
        socket.OooO00o = call.listener = call;
        hub.cancel();
        call.success();
        call.fail();
        assertEquals(0, reply.failures);
        assertNull(hub.active);
        assertNull(socket.OooO00o);
        assertTrue(socket.OooO0O0.isEmpty());
        assertEquals(0, socket.OooO0OO);
    }
}
