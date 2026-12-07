package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** Live chat messages: hidden from the list or tinted by the lists, matched without letter case. */
public class ChatFiltersTest {
    /** A message as Twitch keeps it: an ID, a sender and its tokens. */
    private static final class Message {
        final String id, user, name;
        final List<String> tokens;

        Message(String id, String user, String name, String... tokens) {
            this.id = id;
            this.user = user;
            this.name = name;
            this.tokens = Arrays.asList(tokens);
        }
    }

    /** A chat row, made from a message, holding its ID. */
    private static final class Row {
        final String id;

        Row(String id) {
            this.id = id;
        }
    }

    /** A row's view, whose background behaves like a View's. */
    private static final class Shown {
        final View view = mock(View.class);
        Drawable background;

        Shown() {
            when(view.getBackground()).thenAnswer(call -> background);
            doAnswer(call -> {
                background = call.getArgument(0);
                return null;
            }).when(view).setBackground(any());
            doAnswer(call -> {
                background = plainColor(call.getArgument(0));
                return null;
            }).when(view).setBackgroundColor(org.mockito.ArgumentMatchers.anyInt());
        }

        /** The color the background shows; ViolaTV's own ColorDrawables are read from RowPaint's record. */
        int color() throws ReflectiveOperationException {
            Field rows = RowPaint.class.getDeclaredField("ROWS");
            rows.setAccessible(true);
            Object state = ((java.util.Map<?, ?>) rows.get(null)).get(view);
            Field ours = state == null ? null : state.getClass().getDeclaredField("ours");
            if (ours != null) ours.setAccessible(true);
            if (ours != null && ours.get(state) == background) {
                Field color = state.getClass().getDeclaredField("oursColor");
                color.setAccessible(true);
                return color.getInt(state);
            }
            return ((ColorDrawable) background).getColor();
        }
    }

    /** A ColorDrawable of [color], as Android's would be. */
    private static ColorDrawable plainColor(int color) {
        ColorDrawable drawable = mock(ColorDrawable.class);
        when(drawable.getColor()).thenReturn(color);
        return drawable;
    }

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
        lists(new String[Features.LIST_COUNT][0]);
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private static void lists(String[][] values) throws ReflectiveOperationException {
        Field lists = Settings.class.getDeclaredField("lists");
        lists.setAccessible(true);
        lists.set(null, values);
    }

    private static void keep(int list, String... words) throws ReflectiveOperationException {
        Field field = Settings.class.getDeclaredField("lists");
        field.setAccessible(true);
        String[][] values = ((String[][]) field.get(null)).clone();
        values[list] = words;
        lists(values);
    }

    /** Runs [body] with the bridges reading [Message], [Row] and holders that are [Shown]. */
    private static void bridged(Runnable body) {
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.messageId(any())).thenAnswer(call -> ((Message) call.getArgument(0)).id);
            filters.when(() -> ChatFilters.sender(any())).thenAnswer(call -> call.getArgument(0));
            filters.when(() -> ChatFilters.username(any())).thenAnswer(call -> ((Message) call.getArgument(0)).user);
            filters.when(() -> ChatFilters.displayName(any())).thenAnswer(call -> ((Message) call.getArgument(0)).name);
            filters.when(() -> ChatFilters.tokens(any())).thenAnswer(call -> ((Message) call.getArgument(0)).tokens);
            filters.when(() -> ChatFilters.rowId(any())).thenAnswer(call -> ((Row) call.getArgument(0)).id);
            filters.when(() -> ChatFilters.itemView(any())).thenAnswer(call -> ((Shown) call.getArgument(0)).view);
            body.run();
        }
    }

    /** The rows of [messages] that reach the chat's list. */
    private static List<Object> added(Message... messages) {
        List<Object> rows = new ArrayList<>();
        bridged(() -> {
            ArrayList<Object> list = new ArrayList<>();
            for (Message message : messages) {
                assertFalse(ChatFilters.message(message));
                ChatFilters.add(list, new Row(message.id));
            }
            for (Object row : list) rows.add(((Row) row).id);
        });
        return rows;
    }

    @Test
    public void hiddenWordsAndPeopleAreLeftOutWithoutLetterCase() throws ReflectiveOperationException {
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "Ｓｐｏｉｌｅｒ", "ネタバレ");
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_USERS, "@Troll", "荒らし", "ｕｓｅｒ７７");
        assertEquals(Arrays.asList("1", "5"), added(
                new Message("1", "alice", "Alice", "TextToken(text=hello)"),
                new Message("2", "bob", "Bob", "TextToken(text=big SPOILER here)"),
                new Message("3", "troll", "TROLL", "TextToken(text=hi)"),
                new Message("4", "x1", "荒らし", "TextToken(text=hi)"),
                new Message("5", "carol", "Carol", "TextToken(text=ネタ)"),
                new Message("6", "dave", "Dave", "EmoteToken(id=1, text=ネタバレ)"),
                new Message("7", "user77", "User77", "TextToken(text=hi)")));
    }

    @Test
    public void highlightedMessagesAreTintedAndOthersLoseTheTint() throws ReflectiveOperationException {
        keep(Features.LIST_CHAT_FILTERS_HIGHLIGHT_WORDS, "gg");
        keep(Features.LIST_CHAT_FILTERS_HIGHLIGHT_USERS, "streamer");
        Shown shown = new Shown();
        bridged(() -> {
            ChatFilters.message(new Message("a", "x", "X", "TextToken(text=GG!)"));
            ChatFilters.message(new Message("b", "streamer", "Streamer", "TextToken(text=hi)"));
            ChatFilters.message(new Message("c", "y", "Y", "TextToken(text=hi)"));
            assertFalse(ChatFilters.bind(shown, new Row("a")));
            assertTrue(shown.background instanceof ColorDrawable);
            Drawable tint = shown.background;
            ChatFilters.bind(shown, new Row("b"));
            assertSame(tint, shown.background);
            ChatFilters.bind(shown, new Row("c"));
            assertNull(shown.background);
            // A drawable of Twitch's own is left alone.
            Drawable twitch = mock(Drawable.class);
            shown.background = twitch;
            ChatFilters.bind(shown, new Row("a"));
            assertSame(twitch, shown.background);
        });
    }

    @Test
    public void aMessageDecidedAgainLosesItsOldVerdict() throws ReflectiveOperationException {
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "bad");
        bridged(() -> ChatFilters.message(new Message("1", "a", "A", "TextToken(text=bad)")));
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS);
        assertEquals(Arrays.asList("1"), added(new Message("1", "a", "A", "TextToken(text=bad)")));
        // No ID: nothing is decided, and the row is added.
        assertEquals(1, added(new Message(null, "a", "A", "x")).size());
    }

    @Test
    public void aSingleHiddenRowIsHandedOverAsAnEmptyList() throws ReflectiveOperationException {
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "bad");
        bridged(() -> {
            ChatFilters.message(new Message("s1", "a", "A", "TextToken(text=bad)"));
            ChatFilters.message(new Message("s2", "a", "A", "TextToken(text=good)"));
        });
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.rowId(any())).thenAnswer(call -> ((Row) call.getArgument(0)).id);
            filters.when(() -> ChatFilters.listOf(any())).thenAnswer(call -> new ArrayList<>(Arrays.asList((Object) call.getArgument(0))));
            assertTrue(ChatFilters.single(new Row("s1")).isEmpty());
            assertEquals(1, ChatFilters.single(new Row("s2")).size());
            switches(Arrays.copyOf(Features.DEFAULT_ON, Features.CHAT_FILTERS));
            assertEquals(1, ChatFilters.single(new Row("s1")).size());
            assertTrue(Guard.failed(Features.CHAT_FILTERS));
        }
    }

    /** A comment of a video's chat replay, as Twitch keeps it: its commenter and its message's body. */
    private static final class Comment {
        final String user, name, body;

        Comment(String user, String name, String body) {
            this.user = user;
            this.name = name;
            this.body = body;
        }
    }

    /** The text Twitch makes for each comment. */
    private static final java.util.Map<Object, Object> TEXTS = new java.util.HashMap<>();

    /** Runs [body] with the replay bridges reading [Comment] (a cast failing for anything else). */
    private static void replay(Runnable body) {
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.commenter(any())).thenAnswer(call -> {
                Comment comment = (Comment) call.getArgument(0);
                return comment.user == null ? null : comment;
            });
            filters.when(() -> ChatFilters.commentMessage(any())).thenAnswer(call -> {
                Comment comment = (Comment) call.getArgument(0);
                return comment.body == null ? null : comment;
            });
            filters.when(() -> ChatFilters.commentBody(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).body);
            filters.when(() -> ChatFilters.commenterName(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).user);
            filters.when(() -> ChatFilters.commenterDisplayName(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).name);
            filters.when(() -> ChatFilters.spansOf(any(), any())).thenAnswer(call -> TEXTS.get(call.getArgument(1)));
            body.run();
        }
    }

    /** Binds a chat replay row showing [text] on [shown], as Twitch does: the text, then its own background [color]. */
    private static void bindReplay(Shown shown, CharSequence text, int color) {
        android.widget.TextView view = mock(android.widget.TextView.class);
        ChatFilters.commentText(view, text);
        verify(view).setText(text);
        ChatFilters.commentBackground(shown.view, color);
    }

    @Test
    public void aVideosChatReplayIsHiddenAndHighlightedToo() throws ReflectiveOperationException {
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "ｗ");
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_USERS, "troll");
        keep(Features.LIST_CHAT_FILTERS_HIGHLIGHT_WORDS, "あ");
        Shown shown = new Shown();
        android.text.SpannedString highlighted = mock(android.text.SpannedString.class), plain = mock(android.text.SpannedString.class);
        Comment hey = new Comment("d", "D", "なあ");
        replay(() -> {
            ArrayList<Object> page = new ArrayList<>();
            Comment kept = new Comment("a", "A", "hello"), funny = new Comment("b", "B", "www"), troll = new Comment("troll", "T", "hi");
            Comment anonymous = new Comment(null, null, "ok"), empty = new Comment("c", "C", null);
            Object emotes = new StringBuilder("not a comment");
            for (Object item : new Object[] {kept, funny, troll, anonymous, empty, emotes, null}) ChatFilters.addComment(page, item);
            assertEquals(Arrays.asList(kept, anonymous, empty, emotes, null), page);
            TEXTS.put(hey, highlighted);
            TEXTS.put(kept, plain);
            assertSame(highlighted, ChatFilters.commentSpans(new Object(), hey));
            assertSame(plain, ChatFilters.commentSpans(new Object(), kept));
            assertNull(ChatFilters.commentSpans(new Object(), funny));
        });
        try {
            bindReplay(shown, highlighted, 0xFF18181B);
            assertEquals(RowPaint.over(RowPaint.HIGHLIGHT, 0xFF18181B), shown.color());
            bindReplay(shown, plain, 0xFF18181B);
            assertEquals(0xFF18181B, shown.color());
        } catch (ReflectiveOperationException impossible) {
            throw new AssertionError(impossible);
        }
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.CHAT_FILTERS));
        replay(() -> {
            ArrayList<Object> page = new ArrayList<>();
            ChatFilters.addComment(page, new Comment("b", "B", "www"));
            assertEquals(1, page.size());
            assertSame(highlighted, ChatFilters.commentSpans(new Object(), hey));
        });
        bindReplay(shown, highlighted, 0xFF18181B);
        assertEquals(0xFF18181B, shown.color());
        assertTrue(Guard.failed(Features.CHAT_FILTERS));
        // Twitch's color is set even when painting fails.
        View broken = mock(View.class);
        when(broken.getBackground()).thenThrow(new IllegalStateException("gone"));
        ChatFilters.commentBackground(broken, 0xFF000000);
        verify(broken).setBackgroundColor(0xFF000000);
    }

    @Test
    public void aReplayCommentsTextIsMadeOnceAndTwitchsErrorGoesOnToTwitch() {
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            IllegalStateException twitchs = new IllegalStateException("twitch");
            filters.when(() -> ChatFilters.spansOf(any(), any())).thenThrow(twitchs).thenReturn(null);
            try {
                ChatFilters.commentSpans(new Object(), "comment");
                org.junit.Assert.fail("Twitch's own error is Twitch's");
            } catch (IllegalStateException thrown) {
                assertSame(twitchs, thrown);
            }
            filters.verify(() -> ChatFilters.spansOf(any(), any()), org.mockito.Mockito.times(1));
            assertFalse(Guard.failed(Features.CHAT_FILTERS));
            // No text is Twitch's answer too: it is not asked for again.
            assertNull(ChatFilters.commentSpans(new Object(), "comment"));
            filters.verify(() -> ChatFilters.spansOf(any(), any()), org.mockito.Mockito.times(2));
            // A verdict that fails stops the filters, and the comment keeps Twitch's text.
            android.text.SpannedString text = mock(android.text.SpannedString.class);
            filters.when(() -> ChatFilters.spansOf(any(), any())).thenReturn(text);
            filters.when(() -> ChatFilters.commenter(any())).thenThrow(new IllegalStateException("a newer Twitch"));
            assertSame(text, ChatFilters.commentSpans(new Object(), "comment"));
            filters.verify(() -> ChatFilters.spansOf(any(), any()), org.mockito.Mockito.times(3));
        }
        assertTrue(Guard.failed(Features.CHAT_FILTERS));
    }

    @Test
    public void itemsThatAreNotRowsAreAddedAndRememberedAsSuch() {
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.rowId(any())).thenThrow(new ClassCastException("not a row"));
            ArrayList<Object> list = new ArrayList<>();
            Object other = new StringBuilder("a header");
            assertTrue(ChatFilters.add(list, other));
            assertTrue(ChatFilters.add(list, other));
            assertNull(ChatFilters.decision(null));
            assertEquals(2, list.size());
            filters.verify(() -> ChatFilters.rowId(any()), org.mockito.Mockito.times(1));
        }
    }

    @Test
    public void aMessageWithoutASenderIsMatchedByItsText() throws ReflectiveOperationException {
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_USERS, "someone");
        keep(Features.LIST_CHAT_FILTERS_HIGHLIGHT_WORDS, "hey");
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.sender(any())).thenReturn(null);
            filters.when(() -> ChatFilters.tokens(any())).thenReturn(Arrays.asList("TextToken(text=Hey)"));
            assertEquals(ChatFilters.HIGHLIGHT, ChatFilters.verdict(new Object()));
            assertNull(ChatFilters.plain(null));
        }
    }

    @Test
    public void aWordIsMatchedWithWhatTheMessageSaysNotHowItsTokensPrint() throws ReflectiveOperationException {
        // The words of the token's print ("text", "flags", "userName") once matched every message (QA 1.1.0, R2-01).
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "text", "userName", "flags");
        keep(Features.LIST_CHAT_FILTERS_HIGHLIGHT_WORDS, "sora");
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.sender(any())).thenReturn(null);
            filters.when(() -> ChatFilters.tokens(any())).thenReturn(Arrays.asList("TextToken(text=hi )",
                    "MentionToken(text=@sora, userName=sora, isLocalUser=false)"));
            assertEquals(ChatFilters.HIGHLIGHT, ChatFilters.verdict(new Object()));
            keep(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "hi");
            assertEquals(ChatFilters.HIDE, ChatFilters.verdict(new Object()));
        }
    }

    @Test
    public void aWordTwitchStarredIsStillMatched() throws ReflectiveOperationException {
        // The message still says the word the viewer hides; Twitch only draws it as stars (QA 1.1.0, Q6-W1).
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "badword");
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.sender(any())).thenReturn(null);
            filters.when(() -> ChatFilters.tokens(any())).thenReturn(Arrays.asList("TextToken(text=you )", ChatTextTest.censored("badword")));
            assertEquals(ChatFilters.HIDE, ChatFilters.verdict(new Object()));
        }
    }

    @Test
    public void offOrAfterAFailureEveryMessageIsShownAsItIs() throws ReflectiveOperationException {
        keep(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "bad");
        keep(Features.LIST_CHAT_FILTERS_HIGHLIGHT_WORDS, "good");
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_FILTERS] = false;
        switches(values);
        assertEquals(Arrays.asList("off1"), added(new Message("off1", "a", "A", "TextToken(text=bad)")));
        Shown shown = new Shown();
        bridged(() -> {
            ChatFilters.bind(shown, new Row("off2"));
            assertNull(shown.background);
        });
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.CHAT_FILTERS));
        assertEquals(Arrays.asList("off3"), added(new Message("off3", "a", "A", "TextToken(text=bad)")));
        bridged(() -> ChatFilters.bind(shown, new Row("off3")));
        assertNull(shown.background);
        assertTrue(Guard.failed(Features.CHAT_FILTERS));
    }
}
