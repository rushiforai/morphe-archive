/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.comments;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

/**
 * The replies kept for a saved video's text file: only what Threads already loaded, only while
 * Save replies with a video is on, in Threads' order, nested only under a reply that was opened,
 * and held to 32 posts, 500 replies each and 2,048 characters a reply.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class LoadedRepliesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** A post a reply thread holds, as the fake reader reads it. */
    static final class Post {
        final String id;
        final String author;
        final String text;
        String caption;
        String link;

        Post(String id, String author, String text) {
            this.id = id;
            this.author = author;
            this.text = text;
        }
    }

    /** A reply thread: its id and the posts it holds, the reply first. */
    static final class Thread {
        final String id;
        final List<Post> posts;

        Thread(String id, Post... posts) {
            this.id = id;
            this.posts = Arrays.asList(posts);
        }
    }

    static final LoadedReplies.Reader FAKE = new LoadedReplies.Reader() {
        @Override public String threadId(Object thread) { return ((Thread) thread).id; }
        @Override public List<?> items(Object thread) { return ((Thread) thread).posts; }
        @Override public Object media(Object item) { return item; }
        @Override public String text(Object media) { return ((Post) media).text; }
        @Override public String caption(Object media) { return ((Post) media).caption; }
        @Override public String link(Object media) { return ((Post) media).link; }
        @Override public String author(Object media) { return ((Post) media).author; }
        @Override public String mediaId(Object media) { return ((Post) media).id; }
    };

    private static Thread reply(String id, String author, String text) {
        return new Thread(id, new Post(id + "_9", author, text));
    }

    @Before public void start() {
        reset();
        LoadedReplies.reader = FAKE;
    }

    @After public void finish() {
        reset();
        LoadedReplies.reader = LoadedReplies.THREADS;
    }

    private static void reset() {
        PauseForTests.resume();
        Settings.SAVE_POST_REPLIES.resetToDefault();
        Settings.FILTER_COMMENTS.resetToDefault();
        CommentSettings.FILTER_COMMENT_PATTERNS.resetToDefault();
        LoadedReplies.clear();
        CommentFilter.captureResponse(null, null);
        HookStatus.clear();
    }

    @Test public void repliesAreKeptOnlyWhileTheSwitchIsOn() {
        List<Thread> replies = Collections.singletonList(reply("201", "alice", "first"));
        LoadedReplies.keep("100", replies);
        assertEquals("kept with the switch off", 0, LoadedReplies.posts());
        assertNull(LoadedReplies.forPost("100_77", 100, 1));

        Settings.SAVE_POST_REPLIES.save(true);
        LoadedReplies.keep("100", replies);
        assertEquals("- @alice: first", LoadedReplies.forPost("100_77", 100, 1));

        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertNull("paused, nothing is handed out", LoadedReplies.forPost("100_77", 100, 1));
        assertEquals("paused, what was kept is let go", 0, LoadedReplies.posts());
        PauseForTests.resume();

        LoadedReplies.keep("100", replies);
        Settings.SAVE_POST_REPLIES.save(false);
        assertNull(LoadedReplies.forPost("100_77", 100, 1));
        assertEquals("turned off, what was kept is let go", 0, LoadedReplies.posts());
    }

    /**
     * Threads' order, a reply's own answer in its thread one level in, and the replies of a reply
     * that was opened under it. Levels and the limit cut from the end, and a reply's second line
     * keeps its place.
     */
    @Test public void repliesKeepThreadsOrderAndNestOnlyUnderWhatWasLoaded() {
        Settings.SAVE_POST_REPLIES.save(true);
        Post answer = new Post("203_9", "carol", "an answer");
        LoadedReplies.keep("100", Arrays.asList(
                reply("201", "alice", "first"),
                new Thread("202", new Post("202_9", "bob", "second\nand more"), answer)));
        // Opening Alice's reply loads its own replies.
        LoadedReplies.keep("201_9", Collections.singletonList(reply("301", "dave", "under first")));

        assertEquals("- @alice: first\n  - @dave: under first\n- @bob: second\n  and more\n  - @carol: an answer",
                LoadedReplies.forPost("100", 100, 1));
        assertEquals("level 0 is the post's own replies", "- @alice: first\n- @bob: second\n  and more",
                LoadedReplies.forPost("100", 100, 0));
        assertEquals("- @alice: first\n  - @dave: under first", LoadedReplies.forPost("100", 2, 5));
        assertNull("nothing was loaded for this post", LoadedReplies.forPost("999", 100, 1));
    }

    private static void page(Object coordinator, String root, List<Thread> threads) {
        CommentFilter.capture(threads, coordinator, ignored -> root);
        CommentFilter.filter(threads);
    }

    @Test public void laterPagesWithoutARootReachBothExportLimitsInOrder() {
        Settings.SAVE_POST_REPLIES.save(true);
        Object screen = new Object();
        List<Thread> rows = new ArrayList<>();
        List<String> lines = new ArrayList<>();
        for (int i = 1; i <= 110; i++) {
            rows.add(reply(String.valueOf(1000 + i), "writer", "reply " + i));
            lines.add("- @writer: reply " + i);
        }

        page(screen, "100_77", rows.subList(0, 8));
        page(screen, null, rows.subList(7, 50));
        page(screen, null, rows.subList(49, 110));

        for (int limit : new int[] { 25, 100 }) {
            assertEquals(String.join("\n", lines.subList(0, limit)), LoadedReplies.forPost("100", limit, 0));
        }
    }

    @Test public void interleavedScreensKeepTheirOwnPagesEvenWhenTheyCompareEqual() throws Exception {
        Settings.SAVE_POST_REPLIES.save(true);
        Object first = new String("screen");
        Object second = new String("screen");
        List<Thread> firstPage = Collections.singletonList(reply("201", "alice", "first"));
        ExecutorService otherParser = Executors.newSingleThreadExecutor();
        try {
            CommentFilter.capture(firstPage, first, ignored -> "100");
            otherParser.submit(() -> page(second, "200", Collections.singletonList(reply("301", "bob", "second")))).get();
            CommentFilter.filter(firstPage);

            page(new String("screen"), null, Collections.singletonList(reply("401", "outsider", "unassociated")));
            page(second, null, Collections.singletonList(reply("302", "dan", "second continued")));
            otherParser.submit(() -> page(first, null, Collections.singletonList(reply("202", "eve", "first continued")))).get();
        } finally {
            otherParser.shutdownNow();
        }
        assertEquals("- @alice: first\n- @eve: first continued", LoadedReplies.forPost("100", 100, 0));
        assertEquals("- @bob: second\n- @dan: second continued", LoadedReplies.forPost("200", 100, 0));
    }

    @Test public void aNewRootReplacesTheOldOneAndTurningExportsOffForgetsIt() {
        Settings.SAVE_POST_REPLIES.save(true);
        Object screen = new Object();
        page(screen, "100", Collections.singletonList(reply("201", "alice", "first")));
        page(screen, "200", Collections.singletonList(reply("301", "bob", "second")));
        page(screen, null, Collections.singletonList(reply("302", "dan", "continued")));
        assertEquals("- @alice: first", LoadedReplies.forPost("100", 100, 0));
        assertEquals("- @bob: second\n- @dan: continued", LoadedReplies.forPost("200", 100, 0));

        Settings.SAVE_POST_REPLIES.save(false);
        page(screen, "300", Collections.singletonList(reply("401", "eve", "disabled")));
        Settings.SAVE_POST_REPLIES.save(true);
        page(screen, null, Collections.singletonList(reply("402", "fred", "no known root")));
        assertNull(LoadedReplies.forPost("200", 100, 0));
        assertNull(LoadedReplies.forPost("300", 100, 0));
    }

    @Test public void overlappingPageAddsAnInlineAnswerUnderItsOriginalReply() {
        Settings.SAVE_POST_REPLIES.save(true);
        Object screen = new Object();
        page(screen, "100", Arrays.asList(reply("201", "alice", "first"), reply("202", "bob", "second")));
        page(screen, null, Arrays.asList(
                new Thread("201", new Post("201_9", "alice", "first edited"), new Post("203_9", "carol", "answer")),
                reply("204", "dan", "third")));
        assertEquals("- @alice: first edited\n  - @carol: answer\n- @bob: second\n- @dan: third",
                LoadedReplies.forPost("100", 100, 1));
    }

    /** A reply's text, its caption when that says something else, and its link, a line each; a reply with no words is left out. */
    @Test public void aReplyIsItsWordsAndOnlyThoseOnce() {
        Settings.SAVE_POST_REPLIES.save(true);
        Post same = new Post("201_9", "alice", "look");
        same.caption = "look";
        same.link = "https://example.com/x";
        Post nameless = new Post("202_9", null, "no name");
        Post empty = new Post("203_9", "erin", "  ");
        LoadedReplies.keep("100", Arrays.asList(new Thread("201", same), new Thread("202", nameless), new Thread("203", empty)));
        assertEquals("- @alice: look\n  https://example.com/x\n- no name", LoadedReplies.forPost("100", 100, 1));
    }

    /** 32 posts, the one used longest ago going first; 500 replies a post; 2,048 characters a reply; no reply twice. */
    @Test public void whatIsKeptStaysBounded() {
        Settings.SAVE_POST_REPLIES.save(true);
        for (int post = 1; post <= LoadedReplies.MAX_POSTS + 1; post++) {
            LoadedReplies.keep(String.valueOf(post), Collections.singletonList(reply(post + "000", "a", "hi")));
        }
        assertEquals(LoadedReplies.MAX_POSTS, LoadedReplies.posts());
        assertEquals("the post kept longest ago went", 0, LoadedReplies.replies("1"));
        assertEquals(1, LoadedReplies.replies(String.valueOf(LoadedReplies.MAX_POSTS + 1)));

        List<Thread> many = new ArrayList<>();
        for (int i = 0; i < LoadedReplies.MAX_REPLIES + 100; i++) many.add(reply(String.valueOf(5000 + i), "a", "reply " + i));
        LoadedReplies.keep("900", many);
        LoadedReplies.keep("900", many);
        assertEquals(LoadedReplies.MAX_REPLIES, LoadedReplies.replies("900"));
        String all = LoadedReplies.forPost("900", 10_000, 0);
        assertEquals("asked for more than it keeps, it hands out what it keeps", LoadedReplies.MAX_REPLIES, all.split("\n").length);
        assertTrue(all.startsWith("- @a: reply 0\n- @a: reply 1\n"));

        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 3000; i++) longText.append('x');
        LoadedReplies.keep("901", Collections.singletonList(reply("6000", null, longText.toString())));
        assertEquals("- ".length() + LoadedReplies.MAX_CHARACTERS, LoadedReplies.forPost("901", 1, 0).length());
    }

    /** A read that throws is reported by its kind, never by the words it was reading, and keeps nothing. */
    @Test public void aReadThatThrowsReportsItsKindAndNoWords() {
        Settings.SAVE_POST_REPLIES.save(true);
        LoadedReplies.reader = new LoadedReplies.Reader() {
            @Override public String threadId(Object thread) { return "201"; }
            @Override public List<?> items(Object thread) { throw new IllegalStateException("a private reply"); }
            @Override public Object media(Object item) { return item; }
            @Override public String text(Object media) { return null; }
            @Override public String caption(Object media) { return null; }
            @Override public String link(Object media) { return null; }
            @Override public String author(Object media) { return null; }
            @Override public String mediaId(Object media) { return null; }
        };
        LoadedReplies.keep("100", Collections.singletonList("a reply"));
        assertEquals(0, LoadedReplies.posts());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("replies kept for a text file"));
        assertFalse(report, report.contains("a private reply"));
    }

    /**
     * The opened post's reply list is kept under the post the answer is for, once, as Filter
     * comments hands it back: the replies it takes out aren't kept. A list with no answer read
     * before it keeps nothing, and neither does any list with the switch off.
     */
    @Test public void filterCommentsKeepsTheListItHandsBack() {
        Settings.SAVE_POST_REPLIES.save(true);
        Thread kept = reply("201", "alice", "nice");
        Thread spam = reply("202", "bob", "cheap shoes at shopee.vn");
        List<Thread> replies = Arrays.asList(kept, spam);
        CommentFilter.ReplyText text = reply -> ((Thread) reply).posts.get(0).text;

        assertSame(replies, CommentFilter.filterAndKeep(replies, text));
        assertEquals("no answer was read before the list", 0, LoadedReplies.posts());

        CommentFilter.capture("an answer", null, answer -> "100_77");
        assertSame(replies, CommentFilter.filterAndKeep(replies, text));
        assertEquals("with the filter off, every loaded reply is kept",
                "- @alice: nice\n- @bob: cheap shoes at shopee.vn", LoadedReplies.forPost("100", 100, 1));
        LoadedReplies.clear();

        Settings.FILTER_COMMENTS.save(true);
        CommentSettings.FILTER_COMMENT_PATTERNS.save("shopee.vn");
        CommentFilter.capture("an answer", null, answer -> "100_77");
        assertEquals(Collections.singletonList(kept), CommentFilter.filterAndKeep(replies, text));
        assertEquals("- @alice: nice", LoadedReplies.forPost("100", 100, 1));

        LoadedReplies.clear();
        CommentFilter.filterAndKeep(replies, text);
        assertEquals("the answer's post is used once", 0, LoadedReplies.posts());

        Settings.SAVE_POST_REPLIES.save(false);
        CommentFilter.capture("an answer", null, answer -> "100_77");
        CommentFilter.filterAndKeep(replies, text);
        assertEquals(0, LoadedReplies.posts());
    }
}
