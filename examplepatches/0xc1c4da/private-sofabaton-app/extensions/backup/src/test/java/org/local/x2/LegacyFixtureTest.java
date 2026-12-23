package org.local.x2;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.Properties;
import java.util.StringJoiner;
import org.json.JSONObject;
import org.junit.Test;

/** Frozen v1 inputs; never generate the compatibility oracle with the current writer. */
public final class LegacyFixtureTest {
    private static InputStream resource(String name) {
        InputStream stream = LegacyFixtureTest.class.getResourceAsStream("/" + name);
        assertNotNull("Missing fixture: " + name, stream);
        return stream;
    }

    @Test(expected = GeneralSecurityException.class)
    public void rejectsWrongPassphrase() throws Exception {
        try (InputStream in = resource("legacy-v1.x2backup")) {
            Archive.read(in, "wrong".toCharArray());
        }
    }

    @Test
    public void readsLegacySnapshotAndPreservesPreviewDecisions() throws Exception {
        Properties expected = new Properties();
        try (InputStream in = resource("legacy-v1.properties")) {
            expected.load(in);
        }
        byte[] payload;
        try (InputStream in = resource("legacy-v1.x2backup")) {
            payload = Archive.read(in, expected.getProperty("passphrase").toCharArray());
        }
        Snapshot source = Snapshot.decode(payload);
        assertArrayEquals(payload, source.encode().getBytes(StandardCharsets.UTF_8));
        assertEquals("TV ®", source.items.get(7).name());
        assertTrue(source.items.get(8).excluded);

        Snapshot empty = Snapshot.connected("second|3|16");
        Merge first = new Merge(source, empty, Collections.emptyMap());
        assertPreview(expected, "empty", first);
        assertTrue(empty.items.isEmpty());
        assertEquals(2, first.expected.items.size());
        assertEquals("TV ®", first.expected.items.get(1).name());
        Snapshot.Item watch = first.expected.items.get(101);
        JSONObject mapping = watch.part("mappings").getJSONObject(0);
        for (String press : Snapshot.PRESSES) {
            assertEquals(1, mapping.getInt(press + "deviceid"));
            assertEquals(5, mapping.getInt(press + "buttonid"));
        }
        assertTrue(watch.part("macros").getJSONObject(0).getString("librarydata").startsWith("0105"));

        assertPreview(expected, "repeat", new Merge(source, first.expected, Collections.emptyMap()));
        assertPreview(expected, "skip", new Merge(source, empty, Collections.singletonMap(7, Merge.SKIP)));

        Snapshot renamed = Snapshot.decode(payload);
        renamed.items.get(7).header.put("devicename", "Old TV");
        Merge update = new Merge(source, renamed, Collections.emptyMap());
        assertPreview(expected, "renamed", update);
        assertEquals("Old TV", renamed.items.get(7).name());
        assertEquals("TV ®", update.expected.items.get(7).name());
    }

    private static void assertPreview(Properties expected, String scenario, Merge plan) {
        StringJoiner actions = new StringJoiner(",");
        for (Merge.Entry entry : plan.entries) actions.add(entry.item.id + ":" + entry.action);
        StringJoiner writes = new StringJoiner(",");
        for (Merge.Write write : plan.writes) writes.add(write.section);
        assertEquals(scenario, expected.getProperty(scenario + ".actions"), actions.toString());
        String sections = expected.getProperty(scenario + ".writes");
        assertEquals(scenario, sections, writes.toString());
        assertEquals(scenario, !sections.isEmpty(), plan.ready());
    }
}
