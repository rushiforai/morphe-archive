package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Journal;
import io.github.sabopura.violatv.core.Switches;

/**
 * A phone whose clock was set by hand off Twitch's still tells live messages from history (QA 1.1.0, Q6-R2-07), learned
 * from each message as chat.filters' hook makes its row, while a feature that tells live from history is on. History
 * never counts as live on a phone set right, nor, once the clock is learned, on a phone set off (Q13c, Q13d).
 */
public class SentClockTest {
    static final long TWITCH = 1_800_000_000_000L;
    static final long LIVE = 30_000;
    private static final long AHEAD = 300_000;
    /** The time since boot and the phone's clock the clock reads: the tests move them as a phone does. */
    private static final long[] boot = {0};
    private static final long[] wall = {0};
    private static final LongSupplier BOOT = SentClock.boot;
    private static final LongSupplier WALL = SentClock.wall;

    /** Nothing learned, the clocks as a phone's (the clock is static; each test starts with none). */
    public static void forget() {
        SentClock.forget();
        Fields.write(SentClock.class, "failed", false);
        SentClock.boot = BOOT;
        SentClock.wall = WALL;
    }

    @Before
    public void reset() {
        forget();
        Journal.clear();
        Switches.reset();
        Switches.set(Features.DANMAKU_CHAT, true);
        SentClock.boot = () -> boot[0];
        SentClock.wall = () -> wall[0];
    }

    @After
    public void restore() {
        forget();
        Switches.reset();
        Journal.clear();
    }

    /**
     * A message sent at [sent] (Twitch's clock) comes at [came] (Twitch's clock) to a phone [ahead] ms ahead, made into
     * a chat row by chat.filters' hook; true when it then reads as live. The phone's clock and the time since boot move
     * together, as on a phone.
     */
    public static boolean came(long sent, long came, long ahead) {
        at(came, ahead);
        Map<String, Object> tags = new HashMap<>();
        tags.put("tmi-sent-ts", String.valueOf(sent));
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.tagsOf(any())).thenAnswer(call -> call.getArgument(0));
            ChatFilters.message(tags);
        }
        return SentClock.live(sent, wall[0], LIVE);
    }

    /** The phone's clocks read [came] (Twitch's clock) on a phone [ahead] ms ahead. */
    public static void at(long came, long ahead) {
        boot[0] = 1_000_000 + came - TWITCH;
        wall[0] = came + ahead;
        SentClock.boot = () -> boot[0];
        SentClock.wall = () -> wall[0];
    }

    /** A chat opens at [at] (ms after TWITCH): [count] messages of its history, sent from [oldest] to [newest] ms ago, come within a second. */
    private static int history(long at, int count, long oldest, long newest, long ahead) {
        int live = 0;
        for (int i = 0; i < count; i++) {
            long ago = oldest - (oldest - newest) * i / Math.max(1, count - 1);
            if (came(TWITCH + at - ago, TWITCH + at + i * 20L, ahead)) live++;
        }
        return live;
    }

    /** Live messages every [every] ms from [from] to [to] (ms after TWITCH), each [delay] ms on the way; how many read as live. */
    private static int live(long from, long to, long every, long delay, long ahead) {
        int live = 0;
        for (long t = from; t <= to; t += every) if (came(TWITCH + t, TWITCH + t + delay, ahead)) live++;
        return live;
    }

    @Test
    public void a_theHistoryAChatOpensWithIsNeverLiveOnAPhoneSetRight() {
        // A busy chat's history, 50 messages sent ten minutes to a minute ago in a second: each came in line with the
        // one before, and all of them flew as danmaku (QA 1.1.0, Q13c).
        assertEquals(0, history(0, 50, 600_000, 60_000, 0));
        assertFalse(SentClock.known());
        assertEquals(11, live(5_000, 25_000, 2_000, 300, 0));
    }

    @Test
    public void b_historyAfterElevenQuietMinutesIsNotLive() {
        assertEquals(11, live(0, 20_000, 2_000, 400, 0));
        assertTrue(SentClock.known());
        // Nothing for eleven minutes (home, a video, a quiet stream), then a chat opens with its history (QA 1.1.0, Q13c, 1-1).
        assertEquals(0, history(20_000 + 660_000, 50, 600_000, 60_000, 0));
        assertTrue(SentClock.known());
        assertEquals(6, live(681_000, 691_000, 2_000, 400, 0));
    }

    @Test
    public void c_aSecondChatsHistoryAfterAQuietOneIsNotLive() {
        // A quiet stream's history, one message ten minutes ago; four seconds later another stream's history, whose
        // first message happens to come two seconds within the least of the first (QA 1.1.0, Q13c, 1-2).
        assertFalse(came(TWITCH - 600_000, TWITCH, 0));
        assertFalse(came(TWITCH + 4_000 - 601_000, TWITCH + 4_000, 0));
        assertEquals(0, history(4_020, 49, 600_000, 60_000, 0));
        assertFalse(SentClock.known());
    }

    /** A piece of a busy chat's history at [at]: [count] messages sent 0.3 s apart, the oldest [oldest] ms ago, come 10 ms apart. */
    private static int dense(long at, int count, long oldest) {
        int live = 0;
        for (int i = 0; i < count; i++) if (came(TWITCH + at - oldest + i * 300L, TWITCH + at + i * 10L, 0)) live++;
        return live;
    }

    @Test
    public void j_aDenseHistoryThatFallsALittleAMessageIsNotLive() {
        // The fourth review: messages 0.3 s apart fell by less than EPS each, so the least slid down fifteen seconds
        // without the evidence starting over, and a second and a third piece, three and four seconds on, bore it out.
        assertEquals(0, dense(0, 50, 100_000));
        assertEquals(0, dense(3_000, 50, 85_500));
        assertEquals(0, dense(4_100, 50, 71_000));
        assertEquals(0, dense(5_200, 50, 56_500));
        assertFalse(SentClock.known());
    }

    @Test
    public void d_onAPhoneSetRightEveryLiveMessageIsLive() {
        // Ten messages a second, each 200 to 900 ms on the way.
        int fast = 0;
        for (long t = 0; t <= 30_000; t += 100) if (came(TWITCH + t, TWITCH + t + 200 + (t * 37) % 700, 0)) fast++;
        assertEquals(301, fast);
        assertTrue(SentClock.known());
        // One message every two minutes.
        forget();
        assertEquals(6, live(0, 600_000, 120_000, 600, 0));
    }

    @Test
    public void e_aPhoneFiveMinutesAheadLearnsFromLiveMessages() {
        assertEquals(0, history(0, 50, 600_000, 60_000, AHEAD));
        // The first live messages go by the phone's clock, until two came three seconds after the least, a second apart.
        assertEquals(0, live(1_000, 4_500, 500, 400, AHEAD));
        assertFalse(SentClock.known());
        assertEquals(1, live(5_000, 5_000, 500, 400, AHEAD));
        assertTrue(SentClock.known());
        assertEquals(31, live(5_500, 20_500, 500, 400, AHEAD));
        assertEquals(0, history(21_000, 50, 600_000, 60_000, AHEAD));
    }

    @Test
    public void f_aPhoneFiveMinutesBehindLearnsFromLiveMessages() {
        // Before it is learned, a behind phone's own clock may take history five minutes old for live: it is not trusted.
        history(0, 50, 600_000, 60_000, -AHEAD);
        assertEquals(0, live(1_000, 4_500, 500, 400, -AHEAD));
        assertEquals(32, live(5_000, 20_500, 500, 400, -AHEAD));
        assertTrue(SentClock.known());
        assertEquals(0, history(21_000, 50, 600_000, 60_000, -AHEAD));
        assertEquals(0, history(30_000, 50, 330_000, 270_000, -AHEAD));
    }

    @Test
    public void g_aClockSetAgainIsLearnedAgain() {
        live(0, 10_000, 1_000, 500, -AHEAD);
        assertTrue(SentClock.known());
        // The phone's clock is set two minutes ahead meanwhile (each lag seven minutes longer, never below the least
        // learned): what was learned goes, and is learned again.
        assertFalse(came(TWITCH + 12_000, TWITCH + 12_500, 120_000));
        assertFalse(SentClock.known());
        assertEquals(0, live(13_000, 15_500, 500, 500, 120_000));
        assertEquals(10, live(16_000, 20_500, 500, 500, 120_000));
        assertTrue(SentClock.known());
        assertEquals(0, history(21_000, 50, 600_000, 60_000, 120_000));
    }

    @Test
    public void h_aLeastThatFallsIsBorneOutAgain() {
        // Learned while each message took 1.5 s on the way.
        live(0, 9_000, 1_000, 1_500, AHEAD);
        assertTrue(SentClock.known());
        // One comes a second quicker: the phone's clock again, history still not live, until it is borne out twice.
        assertFalse(came(TWITCH + 10_000, TWITCH + 10_500, AHEAD));
        assertFalse(SentClock.known());
        assertEquals(0, history(11_000, 50, 600_000, 60_000, AHEAD));
        assertEquals(0, live(12_000, 12_500, 500, 500, AHEAD));
        assertEquals(0, live(13_000, 13_000, 500, 500, AHEAD));
        assertEquals(1, live(14_000, 14_000, 500, 500, AHEAD));
        assertTrue(SentClock.known());
        assertEquals(0, history(15_000, 50, 600_000, 60_000, AHEAD));
    }

    @Test
    public void i_aFailureOfTheClockStopsTheLearningAloneAndOnce() {
        Switches.set(Features.CHAT_FILTERS, true);
        live(0, 10_000, 1_000, 500, AHEAD);
        assertTrue(SentClock.known());
        SentClock.boot = () -> {
            throw new IllegalStateException("broken clock");
        };
        @SuppressWarnings("unchecked")
        Map<String, String> decided = (Map<String, String>) Fields.read(ChatFilters.class, "DECIDED");
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.tagsOf(any())).thenAnswer(call -> call.getArgument(0));
            filters.when(() -> ChatFilters.messageId(any())).thenAnswer(call -> "m" + call.getArgument(0).hashCode());
            filters.when(() -> ChatFilters.verdict(any())).thenReturn(ChatFilters.HIDE);
            for (int i = 0; i < 5; i++) {
                Map<String, Object> tags = new HashMap<>();
                tags.put("tmi-sent-ts", String.valueOf(TWITCH + 11_000 + i));
                ChatFilters.message(tags);
                assertEquals("chat.filters goes on", ChatFilters.HIDE, decided.get("m" + tags.hashCode()));
            }
        } finally {
            decided.clear();
        }
        assertFalse(Guard.failed(Features.CHAT_FILTERS));
        // By the phone's clock from now on: five minutes ahead, a live message is not live.
        assertFalse(SentClock.known());
        assertFalse(SentClock.live(TWITCH + 11_000, TWITCH + 11_500 + AHEAD, LIVE));
        assertTrue(SentClock.live(TWITCH + 11_000, TWITCH + 11_500, LIVE));
        long noted = Journal.lines().stream().filter(line -> line.contains("Twitch's clock")).count();
        assertEquals("noted once", 1, noted);
    }

    @Test
    public void onlyAFeatureThatTellsLiveFromHistoryLearns() {
        // chat.mentions alone learned nothing: a phone minutes off never vibrated (QA 1.1.0, Q13c).
        int[] features = {Features.CHAT_MENTIONS, Features.CHAT_LAYERS, Features.DANMAKU_CHAT};
        for (int feature : features) Switches.set(feature, false);
        live(0, 10_000, 1_000, 500, AHEAD);
        assertFalse(SentClock.known());
        for (int feature : features) {
            forget();
            for (int other : features) Switches.set(other, other == feature);
            live(0, 10_000, 1_000, 500, AHEAD);
            assertTrue(SentClock.known());
        }
    }

    @Test
    public void aMessageWithoutATimeHasNone() {
        assertEquals(-1, SentClock.sent(null));
        assertEquals(-1, SentClock.sent(Collections.emptyMap()));
        Map<String, Object> tags = new HashMap<>();
        tags.put("tmi-sent-ts", "soon");
        assertEquals(-1, SentClock.sent(tags));
        tags.put("tmi-sent-ts", "1800000000000");
        assertEquals(TWITCH, SentClock.sent(tags));
        try (MockedStatic<ChatFilters> filters = mockStatic(ChatFilters.class, CALLS_REAL_METHODS)) {
            filters.when(() -> ChatFilters.tagsOf(any())).thenReturn(null);
            ChatFilters.message("a message without tags");
        }
        assertEquals(Long.MAX_VALUE, (long) (Long) Fields.read(SentClock.class, "least"));
        assertEquals(null, ChatFilters.tagsOf("bridge"));
    }
}
