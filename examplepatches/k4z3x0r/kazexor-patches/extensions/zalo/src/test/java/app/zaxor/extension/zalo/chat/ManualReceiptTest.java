/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.BooleanSupplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class ManualReceiptTest {
    public static final class Row {
        final String owner;
        final boolean outgoing;
        Row(String owner, boolean outgoing) { this.owner = owner; this.outgoing = outgoing; }
        public boolean outgoing() { return outgoing; }
    }
    public static final class Ack {
        public int a = 2;
        public long b = 1, c = 2;
        public String g;
        public Ack(Row row) {
            if (row.owner == null) throw new NumberFormatException();
            g = row.owner;
        }
    }
    public static final class Manager {
        boolean failStage, failRequest, changed, group;
        int calls;
        public void stage(ArrayList<Ack> list) {
            assertTrue(Thread.holdsLock(this));
            assertFalse(MarkAsRead.isSeenBypass());
            if (failStage) throw new IllegalStateException();
            if (changed) list.clear();
            else list.get(0).a = 1;
        }
        public void request(ArrayList<Ack> list, boolean group) {
            assertTrue(Thread.holdsLock(this));
            assertTrue(MarkAsRead.isSeenBypass());
            calls++;
            this.group = group;
            if (failRequest) throw new IllegalStateException();
        }
    }
    private final Manager manager = new Manager();
    private final Ack ack = new Ack(new Row("group_7", false));
    private void submit(BooleanSupplier current) throws Exception {
        MarkAsRead.submit(manager, Manager.class.getMethod("stage", ArrayList.class),
            Manager.class.getMethod("request", ArrayList.class, boolean.class), Ack.class.getField("a"),
            ack, "group_7", true, current);
    }
    @Test public void malformedAndForeignRowsDoNotHideTheLatestMatchingIncomingMessage() throws Exception {
        var rows = Arrays.asList(new Row("group_7", false), null, new Row("other", false),
            new Row(null, false), new Row("group_7", true));
        Object result = MarkAsRead.incoming("group_7", rows, Row.class, Ack.class.getConstructor(Row.class),
            Row.class.getMethod("outgoing"));
        assertEquals("group_7", ((Ack) result).g);
        assertNull(MarkAsRead.incoming("missing", rows, Row.class, Ack.class.getConstructor(Row.class),
            Row.class.getMethod("outgoing")));
    }
    @Test public void onlyTheExplicitRequestHasTheTemporaryException() throws Exception {
        submit(() -> true);
        assertTrue(manager.group);
        assertEquals(1, manager.calls);
        assertFalse(MarkAsRead.isSeenBypass());
        manager.failRequest = true;
        assertThrows(InvocationTargetException.class, () -> submit(() -> true));
        assertFalse(MarkAsRead.isSeenBypass());
    }
    @Test public void rejectMismatchedOwnerAndRestoreStateOnStageFailure() {
        ack.g = "other";
        assertThrows(IllegalStateException.class, () -> submit(() -> true));
        assertEquals(2, ack.a);
        ack.g = "group_7";
        manager.failStage = true;
        assertThrows(InvocationTargetException.class, () -> submit(() -> true));
        assertEquals(2, ack.a);
        assertEquals(0, manager.calls);
    }
    @Test public void recheckPolicyAndListAfterStaging() {
        assertThrows(IllegalStateException.class, () -> submit(() -> ack.a == 2));
        manager.changed = true;
        assertThrows(IllegalStateException.class, () -> submit(() -> true));
        assertEquals(0, manager.calls);
        assertFalse(MarkAsRead.isSeenBypass());
    }
}
