/*
 * Copyright 2026 Melo contributors
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.morphe.extension.instagram.patches.dm;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class ChatSwipeExtensionTest {
    private enum TestSource {
        DIRECT,
        BLEND,
        CLIPS_TAB
    }

    private static final class FakeMsg {
        final String kind;
        final long time;
        final boolean expiring;
        final String pageId;
        final int mediaType;

        FakeMsg(String kind, long time, boolean expiring, String pageId, int mediaType) {
            this.kind = kind;
            this.time = time;
            this.expiring = expiring;
            this.pageId = pageId;
            this.mediaType = mediaType;
        }
    }

    @After
    public void tearDown() {
        ChatReels.forgetSent();
        ChatReels.forgetViewers();
        ChatReels.forgetReplies();
        ChatReels.forgetComment();
        ChatReelsNotice.forget();
    }

    @Test
    public void viewerChatIdentifiesDirectAndBlendWithThreadId() {
        assertTrue(ViewerChat.isChat(TestSource.DIRECT, "thread-123"));
        assertTrue(ViewerChat.isChat(TestSource.BLEND, "thread-123"));
        assertFalse(ViewerChat.isChat(TestSource.DIRECT, ""));
        assertFalse(ViewerChat.isChat(TestSource.DIRECT, null));
        assertFalse(ViewerChat.isChat(TestSource.CLIPS_TAB, "thread-123"));
    }

    @Test
    public void chatMediaWalkCollectsInChronologicalOrder() {
        FakeMsg first = new FakeMsg("MEDIA", 100L, false, "p1", 1);
        FakeMsg expiring = new FakeMsg("MEDIA", 150L, true, "p_exp", 1);
        FakeMsg text = new FakeMsg("TEXT", 175L, false, "p_txt", 0);
        FakeMsg second = new FakeMsg("MEDIA_SHARE", 200L, false, "p2", 1);
        FakeMsg third = new FakeMsg("XMA_MEDIA_SHARE", 300L, false, "p3", 2);

        List<FakeMsg> thread = Arrays.asList(third, text, expiring, second, first);
        ChatMediaWalk.Messages chat = new ChatMediaWalk.Messages() {
            @Override public List<?> thread(Object key) { return thread; }
            @Override public String kind(Object message) { return ((FakeMsg) message).kind; }
            @Override public long time(Object message) { return ((FakeMsg) message).time; }
            @Override public boolean expiring(Object message) { return ((FakeMsg) message).expiring; }
            @Override public Object plainPage(Object message) { return message; }
            @Override public Object sharedPage(Object message) { return message; }
            @Override public String id(Object page) { return ((FakeMsg) page).pageId; }
            @Override public int type(Object page) { return ((FakeMsg) page).mediaType; }
        };

        FakeMsg tappedCopy = new FakeMsg("MEDIA_SHARE", 200L, false, "p2", 1);
        List<Object> pages = ChatMediaWalk.pages(chat, new Object(), tappedCopy);
        assertNotNull(pages);
        assertEquals(3, pages.size());
        assertSame(first, pages.get(0));
        assertSame(tappedCopy, pages.get(1));
        assertSame(third, pages.get(2));
        assertEquals(1, ChatMediaWalk.startIndex());
    }

    @Test
    public void chatReelsFiltersSentAndCutsSuggestedAfterChats() {
        ViewerChat.readConfigsWith(cfg -> TestSource.DIRECT, cfg -> "thread-1");
        try {
            Object config = new Object();
            ChatReels.rememberSent("222_ownerB", "msg-2");

            // item "chat:<mediaId>" carries a message, "feed:<mediaId>" does not.
            List<String> page1 = Arrays.asList("chat:111_ownerA", "chat:222_ownerC", "feed:333_ownerD");
            List<?> filtered1 = ChatReels.pageOf(
                    page1,
                    config,
                    item -> ((String) item).substring(((String) item).indexOf(':') + 1),
                    item -> ((String) item).startsWith("chat:") ? 1 : 0,
                    true,
                    true
            );
            assertEquals(Collections.singletonList("chat:111_ownerA"), filtered1);

            // Tapped sent item alone on initial open must not be dropped (avoid black empty viewer).
            Object config2 = new Object();
            List<?> keptWhole = ChatReels.pageOf(
                    Collections.singletonList("chat:222_ownerC"),
                    config2,
                    item -> ((String) item).substring(((String) item).indexOf(':') + 1),
                    item -> 1,
                    true,
                    false
            );
            assertEquals(Collections.singletonList("chat:222_ownerC"), keptWhole);
        } finally {
            ViewerChat.readConfigsWith(null, null);
        }
    }

    @Test
    public void chatReelsNoticeFindsMessageAfterCurrentReel() {
        Object chat = new Object();
        ChatReels.rememberReply(chat, "reel-1", "m1", new Object());

        ChatReelsNotice.remember(chat, "m1", 1000L, false, true, "reel-1");
        ChatReelsNotice.remember(chat, "m2", 1500L, true, false, null);   // viewer's own reply — ignored
        ChatReelsNotice.remember(chat, "m3", 2000L, false, false, null);  // other person's message
        ChatReelsNotice.remember(chat, "m4", 3000L, false, true, "reel-2");

        ChatReelsNotice.Note found = ChatReelsNotice.after("reel-1", false);
        assertNotNull(found);
        assertEquals("m3", found.id);

        assertNull(ChatReelsNotice.after("reel-2", false));
        assertEquals(1_600_000_000_000L, ChatListScrollHelper.millis("1600000000"));
        assertEquals(2, ChatReelsNotice.positionOf(
                Arrays.asList(
                        new ChatListScrollHelper.Entry(0, "m1", 1000L, false),
                        new ChatListScrollHelper.Entry(2, "m3", 2000L, false)
                ),
                "m3"
        ));

        assertTrue(ChatReels.isReel("clips", null));
        assertTrue(ChatReels.isReel(null, "https://www.instagram.com/reel/ABC123/"));
        assertFalse(ChatReels.isReel(null, "https://www.instagram.com/p/ABC123/"));
        assertFalse(ChatReels.mayOpen("reel-wrapper", w -> "clips", w -> null, true));
        assertTrue(ChatReels.mayOpen("post-wrapper", w -> "feed", w -> "https://www.instagram.com/p/ABC/", true));
    }
}
