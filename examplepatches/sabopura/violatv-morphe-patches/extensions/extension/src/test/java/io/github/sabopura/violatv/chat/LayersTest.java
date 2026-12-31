package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.danmaku.Danmaku;

/** chat.layers: when a live chat splits, which rows it leaves out, and what danmaku flies meanwhile. */
public class LayersTest {
    /** A live message as Twitch keeps it: an ID, tags, a sender and tokens. */
    static final class Message {
        final String id;
        final Map<String, String> tags = new HashMap<>();
        final String from;
        final List<String> tokens;

        Message(String id, String from, long sent, String text) {
            this.id = id;
            this.from = from;
            this.tokens = Arrays.asList("TextToken(text=" + text + ChatTextTest.FLAGS + ")");
            tags.put("room-id", "77");
            tags.put("tmi-sent-ts", String.valueOf(sent));
        }
    }

    /** A chat row: the message it shows. */
    static final class Row {
        final Message message;

        Row(Message message) {
            this.message = message;
        }
    }

    private MockedStatic<ChatFilters> filters;
    private MockedStatic<Layers> layers;
    private MockedStatic<ChatSearch> search;
    private MockedStatic<Danmaku> danmaku;
    private MockedStatic<Strip> strip;
    private boolean flying;
    private boolean canShow = true;
    private final List<String> counted = new ArrayList<>();

    @Before
    public void chat() {
        Switches.reset();
        Layers.forget();
        SentClockTest.forget();
        Switches.set(Features.CHAT_LAYERS, true);
        filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS);
        filters.when(() -> ChatFilters.messageId(any())).thenAnswer(call -> message(call.getArgument(0)).id);
        filters.when(() -> ChatFilters.sender(any())).thenAnswer(call -> message(call.getArgument(0)).from);
        filters.when(() -> ChatFilters.username(any())).thenAnswer(call -> call.getArgument(0));
        filters.when(() -> ChatFilters.displayName(any())).thenAnswer(call -> call.getArgument(0));
        filters.when(() -> ChatFilters.tokens(any())).thenAnswer(call -> message(call.getArgument(0)).tokens);
        filters.when(() -> ChatFilters.rowId(any())).thenAnswer(call -> ((Row) call.getArgument(0)).message.id);
        filters.when(() -> ChatFilters.listOf(any())).thenAnswer(call -> Collections.singletonList(call.getArgument(0)));
        filters.when(() -> ChatFilters.tagsOf(any())).thenAnswer(call -> {
            Message message = message(call.getArgument(0));
            if ("throws".equals(message.id)) throw new IllegalStateException("bad tags");
            return "no tags".equals(message.id) ? null : message.tags;
        });
        layers = mockStatic(Layers.class, CALLS_REAL_METHODS);
        search = mockStatic(ChatSearch.class);
        danmaku = mockStatic(Danmaku.class, CALLS_REAL_METHODS);
        danmaku.when(Danmaku::flying).thenAnswer(call -> flying);
        strip = mockStatic(Strip.class);
        strip.when(Strip::canShow).thenAnswer(call -> canShow);
        strip.when(() -> Strip.count(any(), org.mockito.ArgumentMatchers.anyLong())).thenAnswer(call -> {
            counted.add(((LayerRule.Cheer) call.getArgument(0)).key);
            return null;
        });
    }

    @After
    public void reset() {
        strip.close();
        danmaku.close();
        search.close();
        layers.close();
        filters.close();
        Layers.forget();
        Switches.reset();
    }

    private static Message message(Object item) {
        if (!(item instanceof Message)) throw new ClassCastException("not a live message");
        return (Message) item;
    }

    /** Twitch makes the row of the live [message] at [now] and hands it over alone; whether it was left out. */
    private static boolean live(Message message, long now) {
        Layers.note(message, now);
        return ChatFilters.single(new Row(message)).isEmpty();
    }

    /** [count] live messages from different people at [from], one each [every] ms, saying [text]; the last one's time. */
    private static long flow(long from, int count, long every, String text) {
        long now = from;
        for (int i = 0; i < count; i++) {
            now = from + i * every;
            live(new Message("m" + now, "user" + i, now, text + " " + i), now);
        }
        return now;
    }

    @Test
    public void aSlowChatIsLeftAlone() {
        long now = flow(0, 30, 600, "talking about the game");
        assertFalse("a message every 0.6 s is under two a second", Layers.splitting);
        assertFalse(live(new Message("c", "aoi", now + 100, "LUL"), now + 100));
        assertTrue(counted.isEmpty());
    }

    @Test
    public void aFastChatSplitsAfterTenSecondsAndStopsAfterTenCalmOnes() {
        long now = flow(0, 25, 300, "talk");
        assertFalse("the first ten seconds of a channel only count", Layers.splitting);
        now = flow(now + 300, 40, 300, "more talk");
        assertTrue(Layers.splitting);
        assertTrue("a cheer's row is left out", live(new Message("c1", "aoi", now + 10, "LUL"), now + 10));
        assertFalse("a talk's row is added", live(new Message("t1", "sora", now + 20, "what was that build"), now + 20));
        assertFalse("a short answer to the streamer is talk", live(new Message("y1", "mochi", now + 30, "yes"), now + 30));
        assertEquals(Collections.singletonList("text:lul"), counted);
        search.verify(() -> ChatSearch.rows(any()));
        // Calm: messages every 2 s; it stays split until 10 s after the window was last over twenty, then stops.
        now = flow(now + 2_000, 5, 2_000, "calm");
        assertTrue(Layers.splitting);
        flow(now + 6_000, 1, 0, "calm");
        assertFalse(Layers.splitting);
    }

    @Test
    public void aMessageHandedOverTwiceIsCountedOnceAndLeftOutBothTimes() {
        long now = flow(0, 80, 200, "talk");
        int arrivals = Layers.ARRIVED.size();
        Message cheer = new Message("c1", "aoi", now, "LUL");
        assertTrue(live(cheer, now));
        assertTrue("a second chat's row of it", live(cheer, now));
        assertEquals(Collections.singletonList("text:lul"), counted);
        assertEquals("one arrival", arrivals + 1, Layers.ARRIVED.size());
        Message talk = new Message("t1", "sora", now, "what was that build");
        assertFalse(live(talk, now));
        assertFalse(live(talk, now));
    }

    @Test
    public void theHistoryIsNeitherCountedNorLeftOut() {
        long now = flow(0, 80, 200, "talk");
        assertTrue(Layers.splitting);
        // The batch of recent messages Twitch adds as the chat (re)joins: sent seconds ago, added as a batch.
        ArrayList<Object> rows = new ArrayList<>();
        int arrivals = Layers.ARRIVED.size();
        for (int i = 0; i < 60; i++) {
            Message recent = new Message("h" + i, "user" + i, now - 5_000, "LUL");
            Layers.note(recent, now);
            assertTrue(ChatFilters.add(rows, new Row(recent)));
        }
        assertEquals(60, rows.size());
        assertEquals(arrivals, Layers.ARRIVED.size());
        assertTrue(Layers.NOTED.isEmpty());
        assertTrue(counted.isEmpty());
        assertFalse("sent a minute ago", live(new Message("old", "aoi", now - 60_000, "LUL"), now));
    }

    @Test
    public void aPhoneClockSetMinutesOffStillCountsLiveMessages() {
        long now = SentClockTest.TWITCH;
        long ahead = 180_000;
        // Live messages seen by a phone three minutes ahead of Twitch, as chat.filters' hook makes their rows:
        // Twitch's clock is learned from them.
        for (int i = 0; i < 12; i++) {
            SentClockTest.at(now + i * 3_000L, ahead);
            ChatFilters.message(new Message("w" + i, "user" + i, now + i * 3_000L, "LUL"));
        }
        Layers.NOTED.clear();
        long later = now + 60_000;
        Layers.note(new Message("live", "aoi", later, "LUL"), later + ahead + 800);
        assertTrue(Layers.NOTED.containsKey("live"));
        Layers.note(new Message("old", "aoi", later - 60_000, "LUL"), later + ahead + 3_800);
        assertFalse(Layers.NOTED.containsKey("old"));
    }

    @Test
    public void anotherChannelStartsAgainAndAMessageWithoutTimeOrTagsIsLeftBe() {
        long now = flow(0, 80, 200, "talk");
        Message other = new Message("x", "aoi", now, "LUL");
        other.tags.put("room-id", "88");
        assertFalse(live(other, now));
        assertFalse(Layers.splitting);
        assertEquals("88", Layers.room);
        assertEquals(1, Layers.ARRIVED.size());
        Message noTime = new Message("nt", "aoi", now, "LUL");
        noTime.tags.put("tmi-sent-ts", "soon");
        noTime.tags.put("room-id", "88");
        live(noTime, now);
        live(new Message("no tags", "aoi", now, "x"), now);
        live(new Message(null, "aoi", now, "x"), now);
        assertEquals(1, Layers.ARRIVED.size());
    }

    @Test
    public void aMessageTheChatFiltersHideIsNotCounted() {
        long now = flow(0, 80, 200, "talk");
        int arrivals = Layers.ARRIVED.size();
        Switches.set(Features.CHAT_FILTERS, true);
        Switches.list(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "lul");
        // A cheer the strip would count, were it not hidden.
        Message hidden = new Message("s1", "aoi", now, "LUL");
        // chat.filters decides as Twitch makes the row; chat.layers notes it then too (at the test's clock here, as
        // the real clock is far from the made-up times).
        ChatFilters.message(hidden);
        Layers.note(hidden, now);
        assertTrue("hidden", ChatFilters.single(new Row(hidden)).isEmpty());
        assertEquals("not an arrival", arrivals, Layers.ARRIVED.size());
        assertTrue("not counted", counted.isEmpty());
        assertFalse(Guard.failed(Features.CHAT_LAYERS));
    }

    @Test
    public void withNoStripToShowNothingIsLeftOutUnlessItFlies() {
        long now = flow(0, 80, 200, "talk");
        canShow = false;
        assertFalse("no chat list of a strip on screen", live(new Message("c1", "aoi", now, "LUL"), now));
        assertTrue(counted.isEmpty());
        flying = true;
        assertTrue("it flies instead", live(new Message("c2", "aoi", now, "LUL"), now));
    }

    @Test
    public void aCheerRejectedByTheDanmakuFilterStaysInChat() {
        flying = true;
        long now = flow(0, 80, 200, "talk");
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_FILTER, "emoji_only");
        Message laugh = new Message("words", "aoi", now, "www");
        assertFalse(live(laugh, now));
        assertFalse(Layers.flies(laugh));
        assertFalse(Layers.folds(new Row(laugh), true));
        assertTrue(live(new Message("emoji", "aoi", now, "😂"), now));
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_FILTER, "text_only");
        assertFalse(live(new Message("emoji2", "aoi", now, "😂"), now));
        assertTrue(live(new Message("words2", "aoi", now, "www"), now));
        Message emote = new Message("kappa", "aoi", now, "");
        emote.tokens.set(0, "EmoteToken(id=25, text=Kappa)");
        assertFalse(live(emote, now));
        Switches.set(Features.CHAT_EMOTES_AS_TEXT, true);
        Message plain = new Message("kappa-alt", "aoi", now, "");
        plain.tokens.set(0, emote.tokens.get(0));
        assertTrue(live(plain, now));
        canShow = false;
        assertFalse(live(new Message("emoji3", "aoi", now, "😂"), now));
        assertTrue(counted.isEmpty());
    }

    @Test
    public void withDanmakuFlyingTheCheersFlyAndTheTalkStaysInTheRows() {
        flying = true;
        long now = flow(0, 80, 200, "talk");
        Message cheer = new Message("c1", "aoi", now, "LUL");
        Message talk = new Message("t1", "sora", now, "what was that build");
        assertTrue(live(cheer, now));
        assertFalse(live(talk, now));
        assertTrue("not counted: it flies", counted.isEmpty());
        assertTrue(Layers.flies(cheer));
        assertFalse(Layers.flies(talk));
        assertFalse("a second time too", Layers.flies(talk));
        assertTrue(Layers.flies(new Message(null, "x", now, "x")));
        Switches.set(Features.CHAT_LAYERS, false);
        assertTrue("off, everything flies", Layers.flies(talk));
    }

    @Test
    public void offItForgetsAndLeavesEveryRow() {
        long now = flow(0, 80, 200, "talk");
        Message cheer = new Message("c1", "aoi", now, "LUL");
        Layers.note(cheer, now);
        Switches.set(Features.CHAT_LAYERS, false);
        assertFalse("noted while on, the row comes while off", Layers.folds(new Row(cheer), true));
        Layers.message(new Message("m", "aoi", System.currentTimeMillis(), "LUL"));
        assertNull(Layers.room);
        assertTrue(Layers.NOTED.isEmpty());
        assertTrue(Layers.DECIDED.isEmpty());
        Layers.message(new Message("m", "aoi", System.currentTimeMillis(), "LUL"));
        strip.verify(Strip::forget, org.mockito.Mockito.atLeast(2));
    }

    @Test
    public void theHooksDecideThroughChatFiltersAndOtherItemsPass() {
        Layers.message(new Message("m", "aoi", System.currentTimeMillis(), "hello"));
        assertEquals("77", Layers.room);
        assertTrue(Layers.NOTED.containsKey("m"));
        assertFalse(Layers.folds("a notice", true));
        ArrayList<Object> rows = new ArrayList<>();
        Layers.DECIDED.put("z", Boolean.TRUE);
        assertTrue(ChatFilters.add(rows, "a notice"));
        assertEquals(Arrays.asList("a notice"), rows);
        assertFalse("never noted", Layers.folds(new Row(new Message("y", "aoi", 0, "x")), true));
        Message decided = new Message("z", "aoi", 0, "x");
        assertTrue("decided before: left out again", ChatFilters.single(new Row(decided)).isEmpty());
        assertTrue("in the history it is let be", ChatFilters.add(rows, new Row(decided)));
    }

    @Test
    public void whenItsClassFailsToLoadOnlyItStopsAndTheRowsStillCome() {
        // Android refused a regular expression's flag the JVM takes: the class failed to load, before any of its try.
        layers.when(() -> Layers.message(any())).thenThrow(new ExceptionInInitializerError("refused"));
        layers.when(() -> Layers.folds(any(), anyBoolean())).thenThrow(new NoClassDefFoundError("refused"));
        Message message = new Message("m", "aoi", 0, "LUL");
        assertFalse(ChatFilters.message(message));
        assertEquals(1, ChatFilters.single(new Row(message)).size());
        ArrayList<Object> rows = new ArrayList<>();
        assertTrue(ChatFilters.add(rows, new Row(message)));
        assertEquals(1, rows.size());
        assertTrue(Guard.failed(Features.CHAT_LAYERS));
        assertFalse(Guard.failed(Features.CHAT_FILTERS));
    }

    @Test
    public void aFailureStopsTheFeatureAndTwitchGoesOn() {
        Layers.message(new Message("throws", "aoi", 0, "x"));
        assertTrue(Guard.failed(Features.CHAT_LAYERS));
        Switches.reset();
        Switches.set(Features.CHAT_LAYERS, true);
        Layers.DECIDED.put("q", Boolean.TRUE);
        filters.when(() -> ChatFilters.rowId(any())).thenThrow(new IllegalStateException("broken"));
        filters.when(() -> ChatFilters.idOfRow(any())).thenThrow(new IllegalStateException("broken"));
        assertFalse(Layers.folds("row", true));
        assertTrue(Guard.failed(Features.CHAT_LAYERS));
        Switches.reset();
        Layers.ROWS_ONLY.put("q", Boolean.TRUE);
        filters.when(() -> ChatFilters.messageId(any())).thenThrow(new IllegalStateException("broken"));
        assertTrue(Layers.flies("message"));
        assertTrue(Guard.failed(Features.CHAT_LAYERS));
        assertSame(null, Layers.room);
        search.verify(() -> ChatSearch.rows(any()), never());
    }
}
