/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class CallMuteTest {
    static final class Model { boolean requested; }
    static final class Peer { long pointer = 123; }
    static final class Holder {
        static Holder instance;
        static Holder get() { return instance; }
        Peer peer = new Peer();
        boolean active = true;
        boolean connected() { return active; }
    }
    static final class Audio {
        static Audio instance;
        static boolean group;
        boolean muted;
        static Audio get() { return instance; }
    }
    static final class Command implements Runnable {
        static int requests;
        static boolean ignored;
        final Audio controller;
        Command(Object controller, boolean mute, int mode) {
            assertTrue(mute);
            assertEquals(0, mode);
            this.controller = (Audio) controller;
        }
        public void run() { requests++; if (!ignored) controller.muted = true; }
    }
    private final String[] route = {Audio.class.getName(), "get", "muted", Command.class.getName(), "", "",
        Holder.class.getName(), "get", "connected", "peer", "pointer", Audio.class.getName(), "group", "requested"};
    private final Model model = new Model();
    private Peer peer;
    @Before public void reset() {
        Holder.instance = new Holder();
        peer = Holder.instance.peer;
        Audio.instance = new Audio();
        Audio.group = false;
        Command.requests = 0;
        Command.ignored = false;
    }
    @Test public void ruleRequiresExactContactAndKnownType() {
        assertEquals("12,123", CallMute.contacts(" 12,123,12 "));
        for (String malformed : new String[]{null, "", "1,", "0", "-7", "5.7", "01", "9999999999999999999"})
            assertNull(CallMute.contacts(malformed));
        assertFalse(CallMute.matches(1, "123", 12, false));
        assertFalse(CallMute.matches(2, "123", 123, false));
        assertTrue(CallMute.matches(1, "123", 123, false));
        assertTrue(CallMute.matches(2, "123", 123, true));
        assertFalse(CallMute.matches(3, "123", 123, null));
        assertFalse(CallMute.matches(0, "123", 123, true));
        assertFalse(CallMute.matches(7, "123", 123, true));
        assertNull(CallMute.key("0"));
        assertNotEquals(CallMute.key("9"), CallMute.key("10"));
        assertFalse(app.zaxor.extension.zalo.settings.SettingsBackup.isBackupableKey(CallMute.key("9") + ":ids"));
    }
    @Test public void duplicateStateAndReconnectionCannotRemute() {
        CallMute.Ticket ticket = new CallMute.Ticket();
        assertEquals(-1, ticket.claim());
        ticket.reset(true);
        long token = ticket.claim();
        assertTrue(ticket.current(token, 0));
        assertFalse(ticket.current(token, -1));
        assertFalse(ticket.current(token, 1501));
        assertEquals(-1, ticket.claim());
        ticket.reset(false);
        assertFalse(ticket.current(token, 1));
        ticket.reset(true);
        assertNotEquals(token, ticket.claim());
    }
    enum Lane { MIC }
    static Object submitted;
    static void send(Runnable command) { submitted = "plain"; }
    static void send(Lane lane, Runnable command, int flag) { submitted = lane + ":" + flag; }
    @Test public void submitFollowsTheRouteShape() throws Exception {
        String[] path = route.clone();
        path[4] = CallMuteTest.class.getName();
        path[5] = "send";
        CallMute.submit(path, () -> {});
        assertEquals("plain", submitted);
        String[] queued = java.util.Arrays.copyOf(path, 16);
        queued[14] = Lane.class.getName();
        queued[15] = "MIC";
        CallMute.submit(queued, () -> {});
        assertEquals("MIC:0", submitted);
    }
    private boolean attempt() throws Exception { return CallMute.execute(route, model, peer, 123, () -> true); }
    @Test public void activeDirectCallGetsOneMuteAndNeverAnUnmute() throws Exception {
        assertTrue(attempt());
        assertTrue(Audio.instance.muted);
        assertTrue(model.requested);
        assertFalse(attempt());
        assertEquals(1, Command.requests);
    }
    @Test public void hostIgnoringRequestIsNotSuccess() throws Exception {
        Command.ignored = true;
        assertFalse(attempt());
        assertFalse(model.requested);
        assertEquals(1, Command.requests);
    }
    @Test public void refuseGroupsInactiveStaleAndAlreadyMutedCalls() throws Exception {
        Audio.group = true;
        assertFalse(attempt());
        Audio.group = false;
        Holder.instance.active = false;
        assertFalse(attempt());
        Holder.instance.active = true;
        assertFalse(CallMute.execute(route, model, peer, 123, () -> false));
        Audio.instance.muted = true;
        assertFalse(attempt());
        Audio.instance.muted = false;
        model.requested = true;
        assertFalse(attempt());
        model.requested = false;
        peer.pointer++;
        assertFalse(attempt());
        peer.pointer--;
        Holder.instance.peer = new Peer();
        assertFalse(attempt());
        assertEquals(0, Command.requests);
    }
}
