package app.template.extension.zalo.vault;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

import org.junit.Test;

public class TextPackTest {
    @Test
    public void keepsEveryKindInOrder() throws Exception {
        byte[] row = new byte[70_000];
        for (int index = 0; index < row.length; index++) row[index] = (byte) (index * 31);
        List<TextPack.Record> out = TextPack.decode(TextPack.encode(Arrays.asList(
            TextPack.Record.messageDeleted(5, "group_7", "11", "22", "33"),
            TextPack.Record.chatDeleted(6, "99"),
            TextPack.Record.message(7, "99", "1", "2", null, true, row),
            TextPack.Record.message(8, "99", null, "3", "4", false, new byte[0]))));

        assertEquals(4, out.size());
        TextPack.Record deleted = out.get(0);
        assertEquals(TextPack.MESSAGE_DELETED, deleted.kind);
        assertEquals("group_7/11/22/33", deleted.owner + "/" + deleted.cid + "/" + deleted.gid + "/" + deleted.sender);
        assertNull(deleted.row);
        assertEquals(TextPack.CHAT_DELETED, out.get(1).kind);
        assertEquals("99", out.get(1).owner);
        TextPack.Record message = out.get(2);
        assertEquals(TextPack.MESSAGE, message.kind);
        assertEquals(7, message.at);
        assertEquals("", message.sender);
        assertTrue(message.recalled);
        assertArrayEquals(row, message.row);
        assertEquals("", out.get(3).cid);
        assertEquals(0, out.get(3).row.length);
    }

    @Test
    public void indexKeepsTheLatestState() {
        byte[] row = { 1 };
        TextPack.Index index = new TextPack.Index("me");
        index.add(1, Arrays.asList(
            TextPack.Record.message(10, "a", "", "1", "", true, row),
            TextPack.Record.messageDeleted(2, "a", "", "2", ""),
            TextPack.Record.messageDeleted(2, "a", "", "3", ""),
            TextPack.Record.chatDeleted(5, "b"),
            TextPack.Record.chatDeleted(5, "c"),
            TextPack.Record.message(6, "b", "", "5", "", false, row)));
        index.add(0, Arrays.asList(
            TextPack.Record.message(1, "a", "", "1", "", false, row),
            TextPack.Record.message(1, "a", "", "2", "", false, row),
            TextPack.Record.message(3, "a", "", "3", "", false, row),
            TextPack.Record.message(1, "b", "", "4", "", false, row),
            TextPack.Record.message(5, "c", "", "6", "", false, row)));
        Map<String, Map<String, TextPack.Index.Entry>> alive = index.alive();
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), alive.keySet());
        assertEquals(new HashSet<>(Arrays.asList("1", "3")), alive.get("a").keySet());
        assertEquals(new HashSet<>(Arrays.asList("5")), alive.get("b").keySet());
        assertEquals(3, TextPack.count(alive));
        TextPack.Index.Entry edited = alive.get("a").get("1");
        assertEquals("1/10/true", edited.pack + "/" + edited.at + "/" + edited.recalled);
        assertEquals(0, alive.get("a").get("3").pack);
    }

    /** Another phone backs up Zalo's "message recalled" row later, marked or not; the kept content must stay. */
    @Test
    public void keptRecallWinsOverLaterRows() {
        byte[] row = { 1 };
        List<TextPack.Record> records = Arrays.asList(
            TextPack.Record.message(1, "a", "", "1", "", false, row),
            TextPack.Record.message(2, "a", "", "1", "", true, row),
            TextPack.Record.message(3, "a", "", "1", "", false, row),
            TextPack.Record.message(4, "a", "", "1", "", true, row));
        assertEquals("1/2/true", chosen(records, false));
        assertEquals("1/2/true", chosen(records, true));

        // Deleted after that: only what came back later counts.
        List<TextPack.Record> deleted = Arrays.asList(
            TextPack.Record.message(2, "a", "", "1", "", true, row),
            TextPack.Record.messageDeleted(5, "a", "", "1", ""),
            TextPack.Record.message(6, "a", "", "1", "", false, row));
        assertEquals("2/6/false", chosen(deleted, false));
        assertEquals("2/6/false", chosen(deleted, true));
        assertNull(chosen(deleted.subList(0, 2), false));
        assertNull(chosen(deleted.subList(0, 2), true));
    }

    /** Pack/time/recalled of message 1 of chat a, with one record per pack; packs added backwards if asked. */
    private static String chosen(List<TextPack.Record> records, boolean backwards) {
        TextPack.Index index = new TextPack.Index("me");
        for (int step = 0; step < records.size(); step++) {
            int pack = backwards ? records.size() - 1 - step : step;
            index.add(pack, records.subList(pack, pack + 1));
        }
        Map<String, TextPack.Index.Entry> chat = index.alive().get("a");
        if (chat == null) return null;
        TextPack.Index.Entry entry = chat.get("1");
        return entry.pack + "/" + entry.at + "/" + entry.recalled;
    }

    /** Zalo has no server id for messages sent from this phone, and may learn it later. */
    @Test
    public void ownMessagesGoByClientId() {
        byte[] row = { 1 };
        assertEquals("c7", TextPack.key("me", "7", "", "me"));
        assertEquals("c7", TextPack.key("me", "7", "70", "me"));
        assertEquals("70", TextPack.key("me", "7", "70", "you"));
        assertEquals("c7", TextPack.key("me", "7", "0", "you"));
        assertEquals("70", TextPack.key("me", "0", "70", "me"));
        assertNull(TextPack.key("me", "0", "", "me"));
        TextPack.Index index = new TextPack.Index("me");
        index.add(0, Arrays.asList(
            TextPack.Record.message(1, "a", "7", "", "me", false, row),
            TextPack.Record.messageDeleted(2, "a", "7", "70", "me")));
        assertTrue(index.alive().isEmpty());
    }

    /** A valid gzip stream whose records stop without the end mark. */
    @Test
    public void refusesMissingEnd() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream out = new GZIPOutputStream(bytes)) {
            out.write(1);
        }
        refused(bytes.toByteArray());
    }

    @Test
    public void refusesNewerVersion() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream out = new GZIPOutputStream(bytes)) {
            out.write(new byte[] { 2, 0 });
        }
        refused(bytes.toByteArray());
    }

    private static void refused(byte[] pack) {
        try {
            TextPack.decode(pack);
            fail("decoded a broken pack");
        } catch (IOException expected) {
            // Expected.
        }
    }
}
