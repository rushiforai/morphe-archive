package org.local.x2;

import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Collections;
import org.junit.Test;

/** Frozen, synthetic legacy archives from docs/migration.md. */
public final class EmptyPreviewTest {
    private Snapshot preview(String record, int unsupported) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(Base64.getDecoder().decode(record));
        Snapshot source = Snapshot.decode(Archive.read(in, "fixture only".toCharArray()));
        Merge preview = new Merge(source, Snapshot.connected("second|3|16"), Collections.emptyMap());
        assertEquals("Unchanged: 0 · Add: 0 · Update: 0 · Conflict: 0 · Unsupported: " + unsupported
                + " · Skip: 0 · Keep: 0\nNo writes scheduled.", preview.summary());
        assertFalse(preview.ready());
        assertTrue(preview.writes.isEmpty());
        assertTrue(preview.expected.items.isEmpty());
        return source;
    }

    @Test public void emptyBackupCannotApply() throws Exception {
        Snapshot source = preview(
                "WDJBUgEAAACJU33U2jp3CLuL4ook4pMG0HeR56zyzT7LoRo8GUTbhH3X8EhRgIkUxpokccRJ6OOb"
                + "L3Wi0hT58nawtlmywMJIEOIunsKhkM8KuKcN17AxUOyOsfAMrhOUupWMzcHVXarHYcwSWM5rkTZs"
                + "/lkPUmCxn9fJyFSsOPnsGWwNSegG1JxPI7UPI77atN54yyBVFIyEQbwLvRfSh007K+j8faToMOa7"
                + "O0RQnlcNifYTmq6LKtBSw1noXQ==", 0);
        assertTrue(source.items.isEmpty());
    }

    @Test public void excludedDeviceRemainsRedactedAndCannotApply() throws Exception {
        Snapshot source = preview(
                "WDJBUgEAAADUn/1lD65mqIqdJ/Wbv9mluQBAo2zscTo1alELuOWy0EKkYGj2TgwjUcdHHRrLkObn"
                + "d9G1qwsNu0HCN9FkiSKm8VvcSCLbEzIBmmySt9rcgstGGBDQyjHBNk2jpE9JRm1isfuku7CukZD+"
                + "w8qG/SY3vaLSZgxv6aAZTQoIDYRKN3T0TeLSVX97ftPfICeQ1NoWCJxtATPkyxj/up0wv+fM/hmm"
                + "3T0ZyBmbz4hcwgchwjnU6q9kZiDoql3BHB6nVOusSaAH4HYxIwjezf/FECUbk4oZTPrJyJyTntEV"
                + "/Uw+rP1UulTyv1QcGjQ9/gqDYqpL1JfQVRLjDg2m8m3GjC7zbw==", 1);
        assertEquals(1, source.items.size());
        Snapshot.Item device = source.items.get(1);
        assertTrue(device.excluded);
        assertEquals(28, device.type);
        assertEquals(2, device.header.length());
        assertTrue(device.parts.isEmpty());
    }
}
