package me.toidicakhia.extension.locket.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class LocketChatPreviewTest {

    public static final class FakeTimestamp {
        public long a;

        FakeTimestamp(long a) {
            this.a = a;
        }
    }

    public static final class FakeMessage {
        public String b;
        public String c;
        public FakeTimestamp d;
        public String e;
        public String f;
        public String g;
    }

    public static final class FakeConvoWithBool {
        public boolean e;

        FakeConvoWithBool(boolean e) {
            this.e = e;
        }
    }

    public static final class FakeConvoMissingE {
        public String a = "convo-1";
    }

    @AfterEach
    void tearDown() {
        LocketChatPreview.clearForTest();
    }

    @Test
    void extractMessageTextIgnoresFallbackBAndIdsAndUrls() {
        FakeMessage msg = new FakeMessage();
        msg.b = "msg_id_12345";
        assertEquals("", LocketChatPreview.extractMessageText(msg, "convo1", "peer1"));

        msg.c = "https://firebasestorage.googleapis.com/photo.jpg";
        msg.e = "convo1";
        msg.f = "peer1";
        assertEquals("", LocketChatPreview.extractMessageText(msg, "convo1", "peer1"));

        msg.g = "  Hello world  ";
        assertEquals("Hello world", LocketChatPreview.extractMessageText(msg, "convo1", "peer1"));

        msg.c = "a".repeat(500);
        assertEquals("Hello world", LocketChatPreview.extractMessageText(msg, "convo1", "peer1"));
        assertEquals("", LocketChatPreview.extractMessageText(null));
    }

    @Test
    void readDirectTimestampMsConvertsSecondsAndPreservesMillis() {
        FakeMessage msg = new FakeMessage();
        assertEquals(0L, LocketChatPreview.readDirectTimestampMs(msg));

        msg.d = new FakeTimestamp(1_700_000_000L);
        assertEquals(1_700_000_000_000L, LocketChatPreview.readDirectTimestampMs(msg));

        msg.d = new FakeTimestamp(1_700_000_000_123L);
        assertEquals(1_700_000_000_123L, LocketChatPreview.readDirectTimestampMs(msg));

        msg.d = new FakeTimestamp(0L);
        assertEquals(0L, LocketChatPreview.readDirectTimestampMs(msg));
        assertEquals(0L, LocketChatPreview.readDirectTimestampMs(null));
    }

    @Test
    void readUnreadFlagChecksFieldExistenceBeforeDefaulting() {
        assertTrue(LocketChatPreview.readUnreadFlag(new FakeConvoWithBool(false)));
        assertFalse(LocketChatPreview.readUnreadFlag(new FakeConvoWithBool(true)));
        assertFalse(LocketChatPreview.readUnreadFlag(new FakeConvoMissingE()));
        assertFalse(LocketChatPreview.readUnreadFlag(null));
    }

    public static final class FakeDirectRow {
        public String a = "convo-1";
        public String b = "peer-1";
        public String c = "Alice";
        public String e = "coffee la…";

        public String getKey() {
            return "direct:" + a;
        }

        public long b() {
            return 1000L;
        }

        public long c() {
            return 2L;
        }
    }

    public static final class FakeNames {
        public String a = "Alice";
        public String b = "Bob";
    }

    public static final class FakeGroupRow {
        public String a = "group-1";
        public Object b = new FakeNames();
        public String d = "Bob: hi";
        public String l;

        public String getKey() {
            return "group:" + a;
        }
    }

    public static final class FakeClick {
        private final Object other = "text";
        private final Object row;

        FakeClick(Object row) {
            this.row = row;
        }
    }

    @Test
    void rowIsFoundInTheClickLambda() throws Exception {
        FakeDirectRow row = new FakeDirectRow();
        assertSame(row, LocketChatPreview.findRow(new FakeClick(row)));
        assertNull(LocketChatPreview.findRow(new FakeClick("friend without a chat")));
        assertNull(LocketChatPreview.findRow(null));
    }

    @Test
    void directRowShowsNameTextAndUnreadState() {
        LocketChatPreview.ConvoSnapshot convo = LocketChatPreview.readRow(new FakeDirectRow());
        assertEquals("peer-1", convo.peerUid);
        assertEquals("Alice", convo.peerName);
        assertEquals("coffee la…", convo.latestBody);
        assertEquals(1000L, convo.timestampMs);
        assertTrue(convo.unread);
    }

    @Test
    void groupRowUsesItsNameOrItsMembers() {
        FakeGroupRow row = new FakeGroupRow();
        LocketChatPreview.ConvoSnapshot convo = LocketChatPreview.readRow(row);
        assertEquals("Alice, Bob", convo.peerName);
        assertEquals("Bob: hi", convo.latestBody);
        assertEquals("", convo.peerUid);
        assertFalse(convo.unread);
        row.l = "Family";
        assertEquals("Family", LocketChatPreview.readRow(row).peerName);
        assertNull(LocketChatPreview.readRow(null));
    }
}
