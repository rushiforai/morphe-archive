package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.os.Looper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/**
 * N5: a channel's last messages join Twitch's own answers of the channel's history while the visit lasts, older ones
 * above Twitch's, newer below; the blocked, deleted and unreadable left out, a channel passed through never asked about.
 */
public class RecentMessagesTest {
    private static final String ROOM = "545050196";
    private static final int FEATURE = Features.CHAT_RECENT_MESSAGES;
    private static final Executor IO = RecentMessages.io;
    private static final Executor TIDY = RecentMessages.tidy;
    private static final long SETTLE = RecentMessages.settle;

    /** Twitch's answer: an event of its channel and its messages. */
    private static final class Event {
        final Object channel;
        final List<?> messages;

        Event(Object channel, List<?> messages) {
            this.channel = channel;
            this.messages = messages;
        }
    }

    /**
     * A part of the screen's chat: the source of its history (what Twitch's history is asked on), and the source of its
     * live messages, which its test of each live message (the part itself here) holds.
     */
    private static final class Screen {
        final String history;
        final Object live = new Object();

        Screen(String history) {
            this.history = history;
        }
    }

    private final List<Runnable> later = new ArrayList<>();
    private final List<Runnable> tidied = new ArrayList<>();
    private final List<String> asked = new ArrayList<>();
    private final List<String> made = new ArrayList<>();
    private final Set<String> blockedIds = new HashSet<>();
    private String answer;
    private MockedStatic<RecentMessages> bridges;

    private static String line(String id, String login, String text) {
        return "@badge-info=;badges=subscriber/12;display-name=" + login.toUpperCase() + ";emotes=;id=" + id + ";room-id=" + ROOM
                + ";user-id=u" + login + ";tmi-sent-ts=1795846115862 :" + login + "!" + login + "@" + login + ".tmi.twitch.tv PRIVMSG #nightowl " + text;
    }

    @Before
    public void setUp() {
        Switches.reset();
        reset();
        RecentMessages.io = later::add;
        RecentMessages.tidy = tidied::add;
        RecentMessages.settle = 0;
        bridges = mockStatic(RecentMessages.class, CALLS_REAL_METHODS);
        bridges.when(() -> RecentMessages.tuidOf(any())).thenReturn(ROOM);
        bridges.when(() -> RecentMessages.nameOf(any())).thenAnswer(call -> call.getArgument(0));
        // A message is "id=sender:text"; Twitch's own are "id=" alone, and "null=" has no ID.
        bridges.when(() -> RecentMessages.idOf(any())).thenAnswer(call -> {
            String id = ((String) call.getArgument(0)).split("=")[0];
            return "null".equals(id) ? null : id;
        });
        bridges.when(() -> RecentMessages.infoOf(any())).thenAnswer(call -> ((String) call.getArgument(0)).split("=", 2)[1]);
        bridges.when(() -> RecentMessages.userOf(any())).thenAnswer(call -> ((String) call.getArgument(0)).split(":")[0]);
        bridges.when(() -> RecentMessages.userIdOf(any())).thenAnswer(call -> "u" + call.getArgument(0));
        bridges.when(() -> RecentMessages.blockerOf(any())).thenAnswer(call -> "blocker of " + call.getArgument(0));
        bridges.when(() -> RecentMessages.blocked(any(), any())).thenAnswer(call -> {
            assertEquals("blocker of history", call.getArgument(0));
            return blockedIds.contains((String) call.getArgument(1));
        });
        bridges.when(() -> RecentMessages.channelOf(any())).thenAnswer(call -> "info of " + call.getArgument(0));
        bridges.when(() -> RecentMessages.channelNameOf(any())).thenAnswer(call -> ((String) call.getArgument(0)).substring(8));
        bridges.when(() -> RecentMessages.makerOf(any())).thenAnswer(call -> "maker of " + call.getArgument(0));
        bridges.when(() -> RecentMessages.info(any(), anyString(), anyString(), any(), any(), any(), any(), any())).thenAnswer(call -> {
            Map<String, String> tags = call.getArgument(4);
            assertEquals("maker of reader", call.getArgument(0));
            assertNull(call.getArgument(3));
            assertEquals("Nightowl", call.getArgument(6));
            assertNull(call.getArgument(7));
            // Twitch's maker reads the emotes' ranges: a broken one throws, as Twitch's own does.
            if ("25:0".equals(tags.get("emotes"))) throw new IndexOutOfBoundsException("Index 1 out of bounds for length 1");
            String info = call.getArgument(2) + ":" + call.getArgument(1) + (call.getArgument(5) == Boolean.TRUE ? " (action)" : "");
            made.add(info);
            return info;
        });
        bridges.when(() -> RecentMessages.flags(anyBoolean(), anyBoolean())).thenAnswer(call -> call.getArgument(0));
        bridges.when(() -> RecentMessages.message(any(), any())).thenAnswer(call -> call.getArgument(1) + "=" + call.getArgument(0));
        bridges.when(() -> RecentMessages.event(any(), any(), anyBoolean())).thenAnswer(call -> {
            assertTrue(call.getArgument(2));
            return new Event(call.getArgument(0), call.getArgument(1));
        });
        bridges.when(() -> RecentMessages.eventChannelOf(any())).thenAnswer(call -> ((Event) call.getArgument(0)).channel);
        bridges.when(() -> RecentMessages.messagesOf(any())).thenAnswer(call -> ((Event) call.getArgument(0)).messages);
        bridges.when(() -> RecentMessages.historySourceOf(any())).thenAnswer(call -> ((Screen) call.getArgument(0)).history);
        bridges.when(() -> RecentMessages.liveSourceOf(any())).thenAnswer(call -> ((Screen) call.getArgument(0)).live);
        bridges.when(() -> RecentMessages.testSourceOf(any())).thenAnswer(call -> ((Screen) call.getArgument(0)).live);
        bridges.when(() -> RecentMessages.fetchText(anyString(), anyLong())).thenAnswer(call -> {
            asked.add(call.getArgument(0));
            if (answer == null) throw new IOException("no answer");
            return answer;
        });
    }

    @After
    public void tearDown() {
        bridges.close();
        RecentMessages.io = IO;
        RecentMessages.tidy = TIDY;
        RecentMessages.settle = SETTLE;
        reset();
        Switches.reset();
    }

    private static void reset() {
        RecentMessages.visit = null;
        RecentMessages.reader = null;
        RecentMessages.STATES.clear();
        RecentMessages.repeats = null;
        RecentMessages.PARTS.clear();
        RecentMessages.consecutiveFailures = 0;
        RecentMessages.cooldownUntil = 0;
        RecentMessages.clock = android.os.SystemClock::elapsedRealtime;
        io.github.sabopura.violatv.core.Retry.ready = () -> true;
    }

    private void runLater() {
        while (!later.isEmpty()) later.remove(0).run();
    }

    private static String answerOf(String... lines) {
        StringBuilder out = new StringBuilder("{\"messages\":[");
        for (int i = 0; i < lines.length; i++) out.append(i == 0 ? "" : ",").append(org.json.JSONObject.quote(lines[i]));
        return out.append("],\"error\":null}").toString();
    }

    /** A new visit of Nightowl, the service answers, the chat reads a line and the channel's state: all Twitch's history waits for. */
    private void joinedAndAnswered() {
        RecentMessages.visit = null;
        RecentMessages.join("Nightowl");
        runLater();
        RecentMessages.read("reader");
        RecentMessages.state("restrictions", "Nightowl");
    }

    private static Object twitchs(String... messages) {
        return new Event(ROOM, Arrays.asList(messages));
    }

    private static List<?> messagesIn(Object event) {
        return ((Event) event).messages;
    }

    @Test
    public void offTheChatGoesAsTwitchs() {
        assertFalse(RecentMessages.join("Nightowl"));
        assertFalse(RecentMessages.read("reader"));
        assertEquals("restrictions", RecentMessages.state("restrictions", "Nightowl"));
        Object theirs = twitchs();
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        assertNull(RecentMessages.visit);
        assertNull(RecentMessages.reader);
        assertTrue(RecentMessages.STATES.isEmpty());
        assertTrue(later.isEmpty());
        assertTrue(asked.isEmpty());
    }

    @Test
    public void theLastMessagesGoIntoEachOfTwitchsHistoriesWhileTheVisitLasts() {
        Switches.set(FEATURE, true);
        answer = answerOf(line("1", "eku", "どうしたｗ"), "@id=n;room-id=" + ROOM + " :tmi.twitch.tv USERNOTICE #nightowl :a sub",
                "@id=d;rm-deleted=1;room-id=" + ROOM + " :x!x@x PRIVMSG #nightowl :deleted", line("2", "momo", ":with a colon"),
                "@id=;room-id=" + ROOM + " :noid!noid@noid PRIVMSG #nightowl :no id", "@id=e;emotes=25:0 :broken!b@b PRIVMSG #nightowl :Kappa",
                line("3", "kaguya", ":\u0001ACTION waves\u0001"), line("4", "blocked", "rude"), "PRIVMSG #nightowl :no sender", "", "@x");
        blockedIds.add("ublocked");
        assertFalse(RecentMessages.join("Nightowl"));
        runLater();
        assertEquals(List.of(RecentMessages.SERVICE + "nightowl?limit=100&hide_moderated_messages=true"), asked);
        RecentMessages.read("reader");
        RecentMessages.read("reader");
        RecentMessages.state("restrictions", "Somebody else");
        RecentMessages.state("restrictions", "Nightowl");
        List<String> expected = List.of("1=eku:どうしたｗ", "2=momo:with a colon", "3=kaguya:waves (action)");
        Object answered = RecentMessages.history(twitchs(), "history");
        assertEquals(ROOM, ((Event) answered).channel);
        assertEquals(expected, messagesIn(answered));
        // Twitch asks once for each part of the screen that shows the chat: each gets them, made once.
        assertEquals(expected, messagesIn(RecentMessages.history(twitchs(), "history")));
        assertEquals(4, made.size());
        // Once the visit's time is up, it is let go with its lines and messages.
        RecentMessages.Visit visit = RecentMessages.visit;
        bridges.when(RecentMessages::now).thenReturn(Long.MAX_VALUE / 2);
        assertEquals(1, tidied.size());
        tidied.remove(0).run();
        assertNull(RecentMessages.visit);
        assertNull(visit.lines);
        assertNull(visit.ours);
        Object theirs = twitchs();
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void twitchsOwnHistoryKeepsItsPlaceAndNothingComesTwice() {
        Switches.set(FEATURE, true);
        answer = answerOf(line("0", "grumpy", "zero"), line("1", "a", "one"), line("2", "b", "two"), line("3", "c", "three"),
                line("4", "d", "four"), line("5", "grumpy", "five"));
        blockedIds.add("ugrumpy");
        joinedAndAnswered();
        Object answered = RecentMessages.history(twitchs("2=", "3="), "history");
        assertEquals(List.of("1=a:one", "2=", "3=", "4=d:four"), messagesIn(answered));
        // When Twitch's and the service's do not meet, which is older is unknown: Twitch's alone.
        joinedAndAnswered();
        Object theirs = twitchs("8=", "9=");
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        // All the service has, Twitch has.
        joinedAndAnswered();
        theirs = twitchs("0=", "1=", "2=", "3=", "4=", "5=");
        assertSame(theirs, RecentMessages.history(theirs, "history"));
    }

    /** A part of the screen that started its chat, asked for its history on [history]. */
    private static Screen started(String history) {
        Screen screen = new Screen(history);
        assertFalse(RecentMessages.part(screen));
        return screen;
    }

    @Test
    public void aLiveRepeatOfAnAddedMessageIsLeftOutForAMoment() {
        Switches.set(FEATURE, true);
        Screen chat = started("history");
        answer = answerOf(line("1", "a", "one"), line("2", "b", "two"), line("3", "c", "three"), line("4", "d", "four"));
        joinedAndAnswered();
        // Twitch's history ends at 2; the service's 3 and 4 are newer, and the connection reads them too.
        assertEquals(List.of("1=a:one", "2=", "3=c:three", "4=d:four"), messagesIn(RecentMessages.history(twitchs("2="), chat.history)));
        // Twitch's test of each live message: the repeats of what ViolaTV added are left out, the rest go as tested.
        assertEquals(Boolean.FALSE, RecentMessages.live(Boolean.TRUE, "4=d:four", chat));
        assertEquals(Boolean.FALSE, RecentMessages.live(Boolean.TRUE, "1=a:one", chat));
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "2=", chat));
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "5=e:five", chat));
        assertEquals(Boolean.FALSE, RecentMessages.live(Boolean.FALSE, "5=blocked:rude", chat));
        // The lambda's other answers (not a Boolean) go as they are, and what is not a message is not read as one.
        Object flowable = new Object();
        assertSame(flowable, RecentMessages.live(flowable, new Object(), chat));
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, 4, chat));
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, null, chat));
        // Turned off, nothing is left out.
        Switches.set(FEATURE, false);
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "4=d:four", chat));
        Switches.set(FEATURE, true);
        // Once the moment is over the IDs are let go and the live messages go as Twitch tests them.
        RecentMessages.Added added = RecentMessages.repeats.lists.get(0);
        assertEquals(Set.of("1", "3", "4"), added.ids);
        bridges.when(RecentMessages::now).thenReturn(added.until + 1);
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "4=d:four", chat));
        assertNull(RecentMessages.repeats);
        bridges.when(RecentMessages::now).thenCallRealMethod();
        // A history ViolaTV added nothing to leaves nothing out.
        joinedAndAnswered();
        Object theirs = twitchs("1=", "2=", "3=", "4=");
        assertSame(theirs, RecentMessages.history(theirs, chat.history));
        assertNull(RecentMessages.repeats);
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "4=", chat));
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void onlyThePartWhoseHistoryTookThemLeavesOutTheirRepeats() {
        Switches.set(FEATURE, true);
        // Two parts with histories (the chat and another), one with its live messages alone (the vertical theatre's
        // chat over the video, a mobile game's overlay, the replies), and one ViolaTV saw no start of.
        Screen chat = started("history");
        Screen other = started(new String("history"));
        Screen overlay = new Screen(null);
        Screen unseen = new Screen(new String("history"));
        answer = answerOf(line("1", "a", "one"), line("2", "b", "two"), line("3", "c", "three"));
        joinedAndAnswered();
        assertEquals(List.of("1=a:one", "2=", "3=c:three"), messagesIn(RecentMessages.history(twitchs("2="), chat.history)));
        assertEquals(Boolean.FALSE, RecentMessages.live(Boolean.TRUE, "3=c:three", chat));
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "3=c:three", other));
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "3=c:three", overlay));
        // The other part's history takes them too: its repeats go, the first part's stay.
        assertEquals(List.of("1=a:one", "2=", "3=c:three"), messagesIn(RecentMessages.history(twitchs("2="), other.history)));
        assertEquals(Boolean.FALSE, RecentMessages.live(Boolean.TRUE, "3=c:three", other));
        assertEquals(Boolean.FALSE, RecentMessages.live(Boolean.TRUE, "1=a:one", chat));
        assertEquals(2, RecentMessages.repeats.lists.size());
        // A part whose start ViolaTV did not see gets the messages, and nothing of its live messages is left out.
        RecentMessages.Repeats before = RecentMessages.repeats;
        assertEquals(List.of("1=a:one", "2=", "3=c:three"), messagesIn(RecentMessages.history(twitchs("2="), unseen.history)));
        assertSame(before, RecentMessages.repeats);
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "3=c:three", unseen));
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "3=c:three", overlay));
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void eachHistoryOfAPartAddsToItsRepeatsAndAnotherChannelLetsThemGo() {
        Switches.set(FEATURE, true);
        long repeats = RecentMessages.REPEATS;
        bridges.when(RecentMessages::now).thenReturn(1000L);
        Screen chat = started("history");
        Screen other = started(new String("history"));
        answer = answerOf(line("1", "a", "one"), line("2", "b", "two"), line("3", "c", "three"));
        joinedAndAnswered();
        RecentMessages.history(twitchs("2="), chat.history);
        // The same part asks again (its chat started again): what it got before stays with what it gets now. Twitch's
        // messages without an ID, or with an empty one, are not noted.
        answer = answerOf(line("1", "a", "one"), line("2", "b", "two"), line("3", "c", "three"), line("4", "d", "four"));
        joinedAndAnswered();
        assertEquals(List.of("1=a:one", "null=", "=x", "2=", "3=", "4=d:four"),
                messagesIn(RecentMessages.history(twitchs("null=", "=x", "2=", "3="), chat.history)));
        assertEquals(1, RecentMessages.repeats.lists.size());
        assertEquals(Set.of("1", "3", "4"), RecentMessages.repeats.lists.get(0).ids);
        assertEquals(Boolean.FALSE, RecentMessages.live(Boolean.TRUE, "1=a:one", chat));
        assertEquals(Boolean.FALSE, RecentMessages.live(Boolean.TRUE, "4=d:four", chat));
        // Another part's history a second later: each part has its own.
        bridges.when(RecentMessages::now).thenReturn(2000L);
        joinedAndAnswered();
        RecentMessages.history(twitchs("2="), other.history);
        assertEquals(2, RecentMessages.repeats.lists.size());
        // A part's whose time is up is let go when a history comes, and so is a part's that is let go of.
        bridges.when(RecentMessages::now).thenReturn(1000L + repeats + 1);
        joinedAndAnswered();
        RecentMessages.history(twitchs("2="), other.history);
        assertEquals(1, RecentMessages.repeats.lists.size());
        RecentMessages.history(twitchs("2="), chat.history);
        RecentMessages.repeats.lists.get(0).live.clear();
        RecentMessages.history(twitchs("2="), chat.history);
        assertEquals(1, RecentMessages.repeats.lists.size());
        assertEquals(Boolean.FALSE, RecentMessages.live(Boolean.TRUE, "4=d:four", chat));
        bridges.when(RecentMessages::now).thenCallRealMethod();
        // Joined again (it reconnected): they stay. Another channel: they go, and back on the first one its live
        // messages go as Twitch tests them.
        RecentMessages.join("Nightowl");
        assertTrue(RecentMessages.repeats != null);
        bridges.when(() -> RecentMessages.tuidOf(any())).thenReturn("other room");
        RecentMessages.join("Mori");
        assertNull(RecentMessages.repeats);
        bridges.when(() -> RecentMessages.tuidOf(any())).thenReturn(ROOM);
        RecentMessages.join("Nightowl");
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "4=d:four", chat));
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void repeatsWhoseTimeIsUpGoUnlessNewerOnesCameMeanwhile() {
        Switches.set(FEATURE, true);
        Screen chat = started("history");
        answer = answerOf(line("1", "a", "one"), line("2", "b", "two"));
        joinedAndAnswered();
        RecentMessages.history(twitchs("1="), chat.history);
        RecentMessages.Repeats old = RecentMessages.repeats;
        // While a live test finds them out of time, another thread's history notes newer ones: those stay.
        bridges.when(RecentMessages::now).thenReturn(old.lists.get(0).until + 1);
        bridges.when(() -> RecentMessages.testSourceOf(any())).thenAnswer(call -> {
            RecentMessages.repeats = new RecentMessages.Repeats(old.channel, old.type, List.of());
            return chat.live;
        });
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "2=b:two", chat));
        assertTrue(RecentMessages.repeats != null && RecentMessages.repeats != old);
        assertFalse(Guard.failed(FEATURE));
        // A test Twitch's newer lambda cannot read stops the feature, and the message goes as Twitch tested it.
        bridges.when(() -> RecentMessages.testSourceOf(any())).thenThrow(new ClassCastException("not a test"));
        RecentMessages.repeats = old;
        assertEquals(Boolean.TRUE, RecentMessages.live(Boolean.TRUE, "2=b:two", chat));
        assertTrue(Guard.failed(FEATURE));
    }

    @Test
    public void thePartsAreNotedWhileOffAndTheLastOnesKept() {
        // Off, a part's start is noted all the same (it changes nothing), and one that starts again is noted once.
        Screen chat = started("history");
        RecentMessages.part(chat);
        assertEquals(1, RecentMessages.PARTS.size());
        assertSame(chat.live, RecentMessages.liveOf(chat.history));
        // A part whose sources are not known, or whose sources are let go of, is not kept.
        RecentMessages.part(new Screen(null));
        assertEquals(1, RecentMessages.PARTS.size());
        RecentMessages.PARTS.get(0).live.clear();
        Screen next = started(new String("history"));
        assertEquals(1, RecentMessages.PARTS.size());
        assertSame(next.history, RecentMessages.PARTS.get(0).history.get());
        // The last PARTS_KEPT.
        List<Screen> kept = new ArrayList<>();
        for (int i = 0; i < RecentMessages.PARTS_KEPT; i++) kept.add(started(new String("history")));
        assertEquals(RecentMessages.PARTS_KEPT, RecentMessages.PARTS.size());
        assertNull(RecentMessages.liveOf(next.history));
        // A part Twitch's newer code cannot read stops the feature; once stopped, nothing is noted.
        bridges.when(() -> RecentMessages.historySourceOf(any())).thenThrow(new ClassCastException("not a part"));
        assertFalse(RecentMessages.part(next));
        assertTrue(Guard.failed(FEATURE));
        bridges.when(() -> RecentMessages.historySourceOf(any())).thenAnswer(call -> ((Screen) call.getArgument(0)).history);
        RecentMessages.PARTS.clear();
        RecentMessages.part(next);
        assertTrue(RecentMessages.PARTS.isEmpty());
    }

    @Test
    public void aJoinAgainAsksOnceAndAChannelPassedIsNotAskedAbout() {
        Switches.set(FEATURE, true);
        answer = answerOf(line("1", "a", "one"));
        RecentMessages.join("Nightowl");
        RecentMessages.Visit first = RecentMessages.visit;
        // The connection joins the channel again while the visit lasts (it reconnects): the same visit.
        RecentMessages.join("Nightowl");
        assertSame(first, RecentMessages.visit);
        assertEquals(1, later.size());
        // Scrolled on to another channel before the question went: Nightowl is never asked about.
        bridges.when(() -> RecentMessages.tuidOf(any())).thenReturn("other room");
        RecentMessages.join("Mori");
        assertTrue(first.left);
        runLater();
        assertEquals(List.of(RecentMessages.SERVICE + "mori?limit=100&hide_moderated_messages=true"), asked);
        assertTrue(first.read);
        assertNull(first.lines);
        // Nightowl's history goes as Twitch's; so does one of a channel that is not the visit's.
        Object theirs = twitchs();
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        Object elsewhere = new Event("a third room", List.of());
        assertSame(elsewhere, RecentMessages.history(elsewhere, "history"));
        // A join after the visit's time is up is a new visit.
        RecentMessages.Visit mori = RecentMessages.visit;
        bridges.when(RecentMessages::now).thenReturn(Long.MAX_VALUE / 2);
        RecentMessages.join("Mori");
        assertFalse(mori == RecentMessages.visit);
        bridges.when(RecentMessages::now).thenCallRealMethod();
        later.clear();
        // A channel the chat knows no ID or name of is not asked about.
        bridges.when(() -> RecentMessages.nameOf(any())).thenReturn("");
        RecentMessages.join("Nameless");
        bridges.when(() -> RecentMessages.nameOf(any())).thenReturn(null);
        RecentMessages.join("Nameless");
        bridges.when(() -> RecentMessages.tuidOf(any())).thenReturn(null);
        RecentMessages.join("Nameless");
        assertTrue(later.isEmpty());
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void unreadableOrMissingAnswersAddNothing() {
        Switches.set(FEATURE, true);
        Object theirs = twitchs("9=");
        for (String unreadable : new String[] {null, "not json", "{\"error\":\"channel_banned\"}", "{\"messages\":[null, 3]}"}) {
            answer = unreadable;
            joinedAndAnswered();
            assertSame(theirs, RecentMessages.history(theirs, "history"));
        }
        // More than asked for: the newest LIMIT.
        String[] many = new String[RecentMessages.LIMIT + 20];
        for (int i = 0; i < many.length; i++) many[i] = line(String.valueOf(i), "n" + i, "m");
        answer = answerOf(many);
        joinedAndAnswered();
        List<?> all = messagesIn(RecentMessages.history(twitchs(), "history"));
        assertEquals(RecentMessages.LIMIT, all.size());
        assertEquals("20=n20:m", all.get(0));
        // No reader yet, or no channel state, by the time the visit's time is up: Twitch's alone.
        answer = answerOf(line("1", "a", "one"));
        RecentMessages.visit = null;
        RecentMessages.reader = null;
        RecentMessages.STATES.clear();
        RecentMessages.join("Nightowl");
        runLater();
        bridges.when(RecentMessages::now).thenReturn(Long.MAX_VALUE / 2);
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        RecentMessages.state("restrictions", "Nightowl");
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        // Not the event (Twitch's mark of a suspension), or no event at all.
        bridges.when(RecentMessages::now).thenCallRealMethod();
        joinedAndAnswered();
        assertSame("suspended", RecentMessages.history("suspended", "history"));
        assertNull(RecentMessages.history(null, "history"));
        bridges.when(() -> RecentMessages.event(any(), any(), anyBoolean())).thenReturn(null);
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void theHistoryWaitsForTheServiceOffTheMainThreadAndNotOnIt() throws Exception {
        Switches.set(FEATURE, true);
        RecentMessages.read("reader");
        RecentMessages.state("restrictions", "Nightowl");
        RecentMessages.join("Nightowl");
        RecentMessages.Visit visit = RecentMessages.visit;
        // The service answers on its own thread while Twitch's history waits on this one.
        Thread waiting = Thread.currentThread();
        Thread service = new Thread(() -> {
            while (waiting.getState() != Thread.State.TIMED_WAITING) Thread.onSpinWait();
            synchronized (RecentMessages.LOCK) {
                visit.lines = List.of(line("1", "a", "one"));
                visit.read = true;
                RecentMessages.LOCK.notifyAll();
            }
        });
        service.start();
        assertEquals(List.of("1=a:one"), messagesIn(RecentMessages.history(twitchs(), "history")));
        service.join(5000);
        // On the main thread nothing waits: what is not in yet is not added.
        Looper main = mock(Looper.class);
        when(main.getThread()).thenReturn(Thread.currentThread());
        try (MockedStatic<Looper> looper = mockStatic(Looper.class)) {
            looper.when(Looper::getMainLooper).thenReturn(main);
            RecentMessages.visit = null;
            RecentMessages.join("Nightowl");
            Object theirs = twitchs();
            assertSame(theirs, RecentMessages.history(theirs, "history"));
        }
        // A wait stopped from outside gives Twitch's.
        later.clear();
        RecentMessages.visit = null;
        RecentMessages.join("Nightowl");
        Thread.currentThread().interrupt();
        Object theirs = twitchs();
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        assertTrue(Thread.interrupted());
        assertFalse(Guard.failed(FEATURE));
    }

    /** Twitch's history waits on this thread while [service] runs on another, once this one waits. */
    private static Thread whileItWaits(Runnable service) {
        Thread waiting = Thread.currentThread();
        Thread other = new Thread(() -> {
            while (waiting.getState() != Thread.State.TIMED_WAITING) Thread.onSpinWait();
            service.run();
        });
        other.start();
        return other;
    }

    @Test
    public void theChannelsStateMayComeLastAndTheMessagesAreStillAdded() throws Exception {
        Switches.set(FEATURE, true);
        RecentMessages.read("reader");
        RecentMessages.join("Nightowl");
        RecentMessages.Visit visit = RecentMessages.visit;
        Thread waiting = Thread.currentThread();
        // The service answers first; the server's channel state comes after it, while the history still waits.
        Thread service = whileItWaits(() -> {
            synchronized (RecentMessages.LOCK) {
                visit.lines = List.of(line("1", "a", "one"));
                visit.read = true;
                RecentMessages.LOCK.notifyAll();
            }
            while (waiting.getState() != Thread.State.TIMED_WAITING) Thread.onSpinWait();
            // What RecentMessages.state notes, on the chat's thread (the bridges are mocked on this test's thread only).
            synchronized (RecentMessages.LOCK) {
                RecentMessages.STATES.put("nightowl", "Nightowl");
                RecentMessages.LOCK.notifyAll();
            }
        });
        assertEquals(List.of("1=a:one"), messagesIn(RecentMessages.history(twitchs(), "history")));
        service.join(5000);
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void turnedOffWhileTheHistoryWaitsNothingIsAdded() throws Exception {
        Switches.set(FEATURE, true);
        RecentMessages.read("reader");
        RecentMessages.state("restrictions", "Nightowl");
        RecentMessages.join("Nightowl");
        RecentMessages.Visit visit = RecentMessages.visit;
        Thread service = whileItWaits(() -> {
            Switches.set(FEATURE, false);
            synchronized (RecentMessages.LOCK) {
                visit.lines = List.of(line("1", "a", "one"));
                visit.read = true;
                RecentMessages.LOCK.notifyAll();
            }
        });
        Object theirs = twitchs();
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        service.join(5000);
    }

    @Test
    public void aVisitIsLetGoWhenItsTimeIsUpEvenIfStopped() {
        RecentMessages.Visit visit = new RecentMessages.Visit(ROOM, "nightowl");
        RecentMessages.visit = visit;
        visit.lines = List.of("line");
        visit.ours = List.of("message");
        // Another visit came: this one only lets go of its own.
        RecentMessages.Visit next = new RecentMessages.Visit(ROOM, "nightowl");
        RecentMessages.visit = next;
        Thread.currentThread().interrupt();
        RecentMessages.forget(visit);
        assertTrue(Thread.interrupted());
        assertSame(next, RecentMessages.visit);
        assertNull(visit.lines);
        assertNull(visit.ours);
    }

    @Test
    public void theServiceIsAskedAMomentAfterTheJoinOnItsOwnThread() throws Exception {
        Switches.set(FEATURE, true);
        RecentMessages.settle = 1;
        answer = answerOf(line("1", "a", "one"));
        RecentMessages.join("Nightowl");
        runLater();
        assertEquals(1, asked.size());
        Thread[] ran = new Thread[1];
        CountDownLatch done = new CountDownLatch(1);
        IO.execute(() -> {
            ran[0] = Thread.currentThread();
            done.countDown();
        });
        assertTrue(done.await(5, TimeUnit.SECONDS));
        assertFalse(ran[0] == Thread.currentThread());
        assertSame(IO, TIDY);
    }

    @Test
    public void aFailureStopsTheFeatureAndTheChatCarriesOn() {
        Switches.set(FEATURE, true);
        bridges.when(() -> RecentMessages.nameOf(any())).thenThrow(new IllegalStateException("a newer Twitch"));
        assertFalse(RecentMessages.join("Nightowl"));
        assertTrue(Guard.failed(FEATURE));

        restart();
        bridges.when(() -> RecentMessages.nameOf(any())).thenAnswer(call -> call.getArgument(0));
        answer = answerOf(line("1", "a", "one"));
        joinedAndAnswered();
        bridges.when(() -> RecentMessages.makerOf(any())).thenThrow(new IllegalStateException("no maker"));
        Object theirs = twitchs();
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        assertTrue(Guard.failed(FEATURE));

        // A line Twitch's maker cannot make for a reason other than its text stops the feature too.
        restart();
        bridges.when(() -> RecentMessages.makerOf(any())).thenAnswer(call -> "maker of " + call.getArgument(0));
        bridges.when(() -> RecentMessages.info(any(), anyString(), anyString(), any(), any(), any(), any(), any())).thenThrow(new NoSuchMethodError("info"));
        joinedAndAnswered();
        assertSame(theirs, RecentMessages.history(theirs, "history"));
        assertTrue(Guard.failed(FEATURE));

        restart();
        bridges.when(() -> RecentMessages.channelNameOf(any())).thenThrow(new IllegalStateException("state of a newer Twitch"));
        assertEquals("restrictions", RecentMessages.state("restrictions", "Nightowl"));
        assertTrue(Guard.failed(FEATURE));

        // A channel's state without a channel or a name is not noted, and stops nothing.
        restart();
        bridges.when(() -> RecentMessages.channelNameOf(any())).thenReturn(null);
        assertEquals("restrictions", RecentMessages.state("restrictions", "Nightowl"));
        bridges.when(() -> RecentMessages.channelOf(any())).thenReturn(null);
        assertEquals("restrictions", RecentMessages.state("restrictions", "Nightowl"));
        assertTrue(RecentMessages.STATES.isEmpty());
        assertFalse(Guard.failed(FEATURE));

        restart();
        try (MockedStatic<Settings> settings = mockStatic(Settings.class, CALLS_REAL_METHODS)) {
            settings.when(() -> Settings.enabled(FEATURE)).thenThrow(new IllegalStateException("settings"));
            assertFalse(RecentMessages.read("reader"));
        }
        assertTrue(Guard.failed(FEATURE));
    }

    private static void restart() {
        Switches.reset();
        Switches.set(FEATURE, true);
        reset();
    }

    @Test
    public void theServiceIsReadOverHttpWithLimits() throws IOException {
        bridges.close();
        bridges = mockStatic(RecentMessages.class, CALLS_REAL_METHODS);
        StringBuilder big = new StringBuilder();
        while (big.length() <= RecentMessages.MOST) big.append("0123456789abcdef");
        try (ServerSocket server = serve("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nok",
                "HTTP/1.1 503 Unavailable\r\nContent-Length: 0\r\nConnection: close\r\n\r\n",
                "HTTP/1.1 200 OK\r\nContent-Length: 4\r\nConnection: close\r\n\r\nlate",
                "HTTP/1.1 200 OK\r\nContent-Length: " + big.length() + "\r\nConnection: close\r\n\r\n" + big)) {
            String base = "http://127.0.0.1:" + server.getLocalPort();
            long until = RecentMessages.now() + 5000;
            assertEquals("ok", RecentMessages.fetchText(base + "/a", until));
            assertTrue(failure(base + "/b", until).endsWith("answered 503"));
            // The time is up once the answer starts coming: what came is dropped.
            bridges.when(RecentMessages::now).thenReturn(1000L, 999_999L);
            assertTrue(failure(base + "/c", 6000).endsWith("too slowly"));
            bridges.when(RecentMessages::now).thenCallRealMethod();
            assertTrue(failure(base + "/d", RecentMessages.now() + 5000).endsWith("more than " + RecentMessages.MOST + " bytes"));
        }
    }

    private static String failure(String url, long until) {
        try {
            RecentMessages.fetchText(url, until);
            throw new AssertionError(url + " was taken");
        } catch (IOException expected) {
            return expected.getMessage();
        }
    }

    /** A server on this computer that answers [answers] in turn, one connection each. */
    private static ServerSocket serve(String... answers) throws IOException {
        ServerSocket server = new ServerSocket(0, 4, InetAddress.getLoopbackAddress());
        Thread thread = new Thread(() -> {
            for (String answer : answers) {
                try (Socket client = server.accept()) {
                    BufferedReader request = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    for (String line; (line = request.readLine()) != null && !line.isEmpty(); ) {
                        // The request's head is read and dropped.
                    }
                    OutputStream out = client.getOutputStream();
                    out.write(answer.getBytes(StandardCharsets.UTF_8));
                    out.flush();
                } catch (IOException closed) {
                    return;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
        return server;
    }

    @Test
    public void aServerLineIsTakenApartAsIrcv3Says() {
        RecentMessages.Line line = RecentMessages.Line.parse("@a=x\\sy\\:z\\\\w\\r\\n\\q\\;b;c= :nick!nick@nick.tmi.twitch.tv PRIVMSG #chan :hello there");
        assertEquals("x y;z\\w\r\nq", line.tags.get("a"));
        assertEquals("", line.tags.get("b"));
        assertEquals("", line.tags.get("c"));
        assertEquals("nick", line.login);
        assertEquals("PRIVMSG", line.command);
        assertEquals("hello there", line.text);
        assertFalse(line.isMessage());
        assertEquals("tmi.twitch.tv", RecentMessages.Line.parse(":tmi.twitch.tv PING").login);
        assertEquals("", RecentMessages.Line.parse("PING").text);
        assertEquals("", RecentMessages.Line.parse("JOIN #chan").text);
        assertEquals("plain", RecentMessages.Line.parse("@id=1 :n!n@n PRIVMSG #chan plain").text);
        assertTrue(RecentMessages.Line.parse("@id=1 :n!n@n PRIVMSG #chan plain").isMessage());
        assertFalse(RecentMessages.Line.parse("@id=1 PRIVMSG #chan plain").isMessage());
        assertEquals("\u0001ACTION open", RecentMessages.Line.parse("PRIVMSG #chan :\u0001ACTION open").text);
        assertNull(RecentMessages.Line.parse(null));
        assertNull(RecentMessages.Line.parse(""));
        assertNull(RecentMessages.Line.parse("@id=1"));
        assertNull(RecentMessages.Line.parse(":prefix"));
        assertEquals("a", RecentMessages.Line.unescape("a"));
        assertEquals("a", RecentMessages.Line.unescape("a\\"));
    }

    @Test
    public void theBridgesAnswerNothingUntilThePatchFillsThem() {
        bridges.close();
        bridges = mockStatic(RecentMessages.class, CALLS_REAL_METHODS);
        assertNull(RecentMessages.tuidOf("x"));
        assertNull(RecentMessages.nameOf("x"));
        assertNull(RecentMessages.idOf("x"));
        assertNull(RecentMessages.infoOf("x"));
        assertNull(RecentMessages.userOf("x"));
        assertNull(RecentMessages.userIdOf("x"));
        assertNull(RecentMessages.blockerOf("x"));
        assertFalse(RecentMessages.blocked("x", "u"));
        assertNull(RecentMessages.channelOf("x"));
        assertNull(RecentMessages.channelNameOf("x"));
        assertNull(RecentMessages.makerOf("x"));
        assertNull(RecentMessages.info("m", "t", "l", "u", null, "f", "p", "b"));
        assertNull(RecentMessages.flags(true, false));
        assertNull(RecentMessages.message("i", "id"));
        assertNull(RecentMessages.event("c", List.of(), true));
        assertNull(RecentMessages.eventChannelOf("e"));
        assertNull(RecentMessages.messagesOf("e"));
        assertFalse(RecentMessages.onMainThread());
    }

    @Test
    public void hostCircuitBreakerTripsAfterTwoConsecutiveOutagesAndResetsOn200Or404() {
        Switches.set(FEATURE, true);
        long[] mono = {10_000L};
        RecentMessages.clock = () -> mono[0];

        // 1st network failure does not open the circuit breaker yet.
        answer = null;
        RecentMessages.join("Nightowl");
        runLater();
        assertEquals(1, RecentMessages.consecutiveFailures);
        assertEquals(0L, RecentMessages.cooldownUntil);

        // HTTP 404 resets failure count back to 0 (host is reachable).
        bridges.when(() -> RecentMessages.fetchText(anyString(), anyLong())).thenAnswer(call -> {
            asked.add(call.getArgument(0));
            throw new RecentMessages.StatusException(404, "answered 404");
        });
        RecentMessages.visit = null;
        RecentMessages.join("Nightowl");
        runLater();
        assertEquals(0, RecentMessages.consecutiveFailures);

        // Non-outage 400 and oversized response do not trip the host outage circuit breaker.
        bridges.when(() -> RecentMessages.fetchText(anyString(), anyLong())).thenAnswer(call -> {
            throw new RecentMessages.StatusException(400, "answered 400");
        });
        RecentMessages.visit = null;
        RecentMessages.join("Nightowl");
        runLater();
        assertEquals(0, RecentMessages.consecutiveFailures);

        bridges.when(() -> RecentMessages.fetchText(anyString(), anyLong())).thenAnswer(call -> {
            throw new IOException("answered more than " + RecentMessages.MOST + " bytes");
        });
        RecentMessages.visit = null;
        RecentMessages.join("Nightowl");
        runLater();
        assertEquals(0, RecentMessages.consecutiveFailures);

        // Offline / airplane mode before fetchText skips network without counting as a host outage.
        asked.clear();
        io.github.sabopura.violatv.core.Retry.ready = () -> false;
        RecentMessages.visit = null;
        RecentMessages.join("Nightowl");
        runLater();
        assertTrue("offline device never contacts service", asked.isEmpty());
        assertEquals(0, RecentMessages.consecutiveFailures);

        // Wi-Fi-to-5G handoff dropping connectivity mid-flight (IOException while Retry.ready turns false) also never trips host cooldown.
        boolean[] onlineNow = {true};
        io.github.sabopura.violatv.core.Retry.ready = () -> onlineNow[0];
        bridges.when(() -> RecentMessages.fetchText(anyString(), anyLong())).thenAnswer(call -> {
            asked.add(call.getArgument(0));
            onlineNow[0] = false;
            throw new IOException("network unreachable during handoff");
        });
        RecentMessages.visit = null;
        RecentMessages.join("Nightowl");
        runLater();
        assertEquals(1, asked.size());
        assertEquals("client offline mid-request does not blame remote host", 0, RecentMessages.consecutiveFailures);
        io.github.sabopura.violatv.core.Retry.ready = () -> true;

        // Null-message IOException + 503 failure = 2 consecutive host failures -> opens 60s cooldown!
        asked.clear();
        bridges.when(() -> RecentMessages.fetchText(anyString(), anyLong())).thenAnswer(call -> {
            asked.add(call.getArgument(0));
            throw new IOException();
        });
        RecentMessages.visit = null;
        RecentMessages.join("Nightowl");
        // Also queue a second channel before the 2nd failure trips so fetch()'s inCooldown check runs too!
        bridges.when(() -> RecentMessages.tuidOf(any())).thenReturn("room2");
        bridges.when(() -> RecentMessages.fetchText(anyString(), anyLong())).thenAnswer(call -> {
            asked.add(call.getArgument(0));
            throw new RecentMessages.StatusException(503, "answered 503");
        });
        RecentMessages.join("Alpha");
        // First failure via direct noteHostFailure + second via fetch(Alpha) -> cooldownUntil = 70_000L.
        RecentMessages.noteHostFailure();
        runLater();
        assertEquals(2, RecentMessages.consecutiveFailures);
        assertEquals(10_000L + RecentMessages.COOLDOWN_MS, RecentMessages.cooldownUntil);

        // Also cover fetch() exiting immediately when cooldown trips while a fetch task is queued.
        RecentMessages.Visit queuedDuringTrip = new RecentMessages.Visit("room3", "alpha");
        asked.clear();
        RecentMessages.fetch(queuedDuringTrip);
        assertTrue(asked.isEmpty());
        assertTrue(queuedDuringTrip.read);

        // During the 60s cooldown, join() skips immediately: visit is null, no worker task queued, history() returns at once.
        later.clear();
        RecentMessages.visit = new RecentMessages.Visit("room2", "alpha");
        mono[0] = 35_000L;
        bridges.when(() -> RecentMessages.tuidOf(any())).thenReturn(ROOM);
        assertFalse(RecentMessages.join("Nightowl"));
        assertNull(RecentMessages.visit);
        assertTrue("no background task spawned during cooldown", later.isEmpty());
        Object theirs = twitchs("1=");
        assertSame(theirs, RecentMessages.history(theirs, "history"));

        // After 60s cooldown expires, next join probes the service; HTTP 200 restores history and resets failures to 0.
        mono[0] = 10_000L + RecentMessages.COOLDOWN_MS;
        answer = answerOf(line("1", "nightowl", "back online"));
        bridges.when(() -> RecentMessages.fetchText(anyString(), anyLong())).thenAnswer(call -> {
            asked.add(call.getArgument(0));
            return answer;
        });
        joinedAndAnswered();
        assertEquals(0, RecentMessages.consecutiveFailures);
        assertEquals(0L, RecentMessages.cooldownUntil);
        assertEquals(List.of("1=nightowl:back online"), messagesIn(RecentMessages.history(twitchs(), "history")));
    }
}
