package me.toidicakhia.extension.locket.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.view.Window;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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

    @Test
    void matchConversationPreventsShortSubstringAndNonInboxHits() {
        LocketChatPreview.ConvoSnapshot shortMsg =
                new LocketChatPreview.ConvoSnapshot("c1", "u1", "Alice", "ok", 1000L, false);
        LocketChatPreview.ConvoSnapshot normalMsg =
                new LocketChatPreview.ConvoSnapshot("c2", "u2", "Bob", "coffee later", 2000L, true);
        List<LocketChatPreview.ConvoSnapshot> convos = Arrays.asList(shortMsg, normalMsg);

        // Short message "ok" must NOT substring-match "Locket" even on inbox screen.
        assertNull(LocketChatPreview.matchConversation(Collections.singletonList("Locket"), convos, true));

        // Exact match for short message works on inbox screen.
        LocketChatPreview.ConvoSnapshot exactHit =
                LocketChatPreview.matchConversation(Collections.singletonList("ok"), convos, true);
        assertNotNull(exactHit);
        assertEquals("c1", exactHit.id);

        // Substring match >= 3 chars works on inbox screen.
        LocketChatPreview.ConvoSnapshot subHit =
                LocketChatPreview.matchConversation(Collections.singletonList("Bob: coffee later?"), convos, true);
        assertNotNull(subHit);
        assertEquals("c2", subHit.id);

        // Without inbox marker, peer name alone must NOT trigger (prevents camera/shutter hijacks).
        assertNull(LocketChatPreview.matchConversation(Collections.singletonList("Alice"), convos, false));

        // Without inbox marker, matching BOTH peer name and body succeeds.
        LocketChatPreview.ConvoSnapshot bothHit =
                LocketChatPreview.matchConversation(Arrays.asList("Bob", "coffee later"), convos, false);
        assertNotNull(bothHit);
        assertEquals("c2", bothHit.id);
    }

    @Test
    void isAlreadyWrappedReturnsFalseForUnwrappedCallbacks() {
        assertFalse(LocketChatPreview.isAlreadyWrapped(null));
        Window.Callback plain = (Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(),
                new Class<?>[] {Window.Callback.class},
                (proxy, method, args) -> null);
        assertFalse(LocketChatPreview.isAlreadyWrapped(plain));
    }
}
