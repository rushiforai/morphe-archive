package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;

import android.text.SpannableStringBuilder;
import android.text.SpannedString;

import org.json.JSONObject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.RetryTest;
import io.github.sabopura.violatv.core.Switches;

/** E5: FrankerFaceZ and Chatterino badges join Twitch's, and pronouns go in front of the message, each while on. */
public class BadgesTest {
    private static final String FFZ = "{\"badges\":[{\"id\":2,\"name\":\"bot\",\"title\":\"Bot\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com/badge/2/1\",\"2\":\"https://cdn.frankerfacez.com/badge/2/2\"}},"
            + "{\"id\":3,\"name\":\"dev\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com/badge/3/1\"}}],\"users\":{\"2\":[42],\"3\":[42],\"9\":[1]}}";
    private static final String CHATTERINO = "{\"badges\":[{\"tooltip\":\"Chatterino Top Donator\",\"image1\":\"https://fourtf.com/1.png\",\"image2\":\"https://fourtf.com/2.png\",\"users\":[\"42\",\"7\"]},"
            + "{\"tooltip\":\"Small\",\"image1\":\"https://fourtf.com/s.png\",\"users\":[\"7\"]}]}";
    private static final String SETS = "{\"hehim\":{\"name\":\"hehim\",\"subject\":\"He\",\"object\":\"Him\",\"singular\":false},"
            + "\"theythem\":{\"name\":\"theythem\",\"subject\":\"They\",\"object\":\"Them\",\"singular\":false},\"any\":{\"name\":\"any\",\"subject\":\"Any\",\"object\":\"Any\",\"singular\":true}}";
    private final Map<String, String> answers = new HashMap<>();
    /** Addresses the network fails for, those answering with an HTTP status but 200, and every address asked. */
    private final java.util.Set<String> offline = new java.util.HashSet<>();
    private final Map<String, Integer> status = new HashMap<>();
    private final List<String> asked = new ArrayList<>();
    private static final long[] now = {1_000};

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        reset(true);
    }

    private void reset(boolean all) {
        try {
            resetFields(all);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    private void resetFields(boolean all) throws ReflectiveOperationException {
        if (all) Switches.reset();
        Badges.SENDER.remove();
        Badges.PRONOUNS_OF.clear();
        Field sets = Badges.class.getDeclaredField("pronounSets");
        sets.setAccessible(true);
        sets.set(null, null);
        Field read = Badges.class.getDeclaredField("READ");
        read.setAccessible(true);
        ((Map<?, ?>) read.get(null)).clear();
        Field badges = Badges.class.getDeclaredField("badges");
        badges.setAccessible(true);
        badges.set(null, Collections.emptyMap());
        RetryTest.forget(Badges.LISTS);
        Retry.clock = () -> now[0];
        Retry.ready = () -> true;
        Badges.staleMillis = 60_000;
    }

    @Test
    public void listsTheNetworkFailedForAreAskedAgainAfterAWait() {
        Switches.set(Features.CHAT_THIRD_PARTY_BADGES, true);
        answers.put(Badges.FFZ, FFZ);
        answers.put(Badges.CHATTERINO, CHATTERINO);
        offline.add(Badges.FFZ);
        // A train's tunnel: FrankerFaceZ doesn't answer; Chatterino's came, and its failure holds back no other list.
        assertEquals(Arrays.asList("sub", "Chatterino Top Donator@https://fourtf.com/2.png"), line("xx", List.of("sub")));
        offline.clear();
        assertEquals(2, line("xx", List.of("sub")).size());
        now[0] += Retry.FIRST_MILLIS;
        assertEquals(4, line("xx", List.of("sub")).size());
        // A list the server refused (a 404) is not asked again.
        answers.remove(Badges.FFZ);
        reset(false);
        Switches.set(Features.CHAT_THIRD_PARTY_BADGES, true);
        line("xx", List.of("sub"));
        answers.put(Badges.FFZ, FFZ);
        now[0] += 100 * Retry.FIRST_MILLIS;
        assertEquals(2, line("xx", List.of("sub")).size());
    }

    @Test
    public void aBusyServerOrAWifisLoginPageIsAskedAgainAndTheOtherListStays() {
        // A 503, a 429 or a Wi-Fi's login page (HTML with a 200) kept the badges away until a restart (QA 1.1.0, Q13b).
        Switches.set(Features.CHAT_THIRD_PARTY_BADGES, true);
        answers.put(Badges.FFZ, FFZ);
        answers.put(Badges.CHATTERINO, "<html>Sign in to the Wi-Fi</html>");
        status.put(Badges.FFZ, 503);
        assertEquals(List.of("sub"), line("xx", List.of("sub")));
        status.put(Badges.FFZ, 429);
        now[0] += Retry.FIRST_MILLIS;
        assertEquals(List.of("sub"), line("xx", List.of("sub")));
        status.clear();
        now[0] += 2 * Retry.FIRST_MILLIS;
        assertEquals(3, line("xx", List.of("sub")).size());
        // FrankerFaceZ's came: a later failure of Chatterino's alone keeps them, and theirs is not asked again.
        offline.add(Badges.CHATTERINO);
        now[0] += 8 * Retry.FIRST_MILLIS;
        assertEquals(3, line("xx", List.of("sub")).size());
        assertEquals(3, asked.stream().filter(Badges.FFZ::equals).count());
        offline.clear();
        answers.put(Badges.CHATTERINO, CHATTERINO);
        now[0] += 16 * Retry.FIRST_MILLIS;
        assertEquals(4, line("xx", List.of("sub")).size());
    }

    @Test
    public void pronounsTheNetworkFailedForAreAskedAgainLaterAndFewWaitAtOnce() {
        Switches.set(Features.CHAT_PRONOUNS, true);
        answers.put(Badges.PRONOUNS, SETS);
        answers.put(Badges.PRONOUN_USER + "alejo", "{\"pronoun_id\":\"hehim\",\"alt_pronoun_id\":null}");
        offline.add(Badges.PRONOUNS);
        line("alejo", List.of());
        assertNull(Badges.PRONOUNS_OF.get("alejo"));
        offline.clear();
        // While the wait goes by, no sender is asked.
        line("alejo", List.of());
        assertNull(Badges.PRONOUNS_OF.get("alejo"));
        assertEquals(1, asked.size());
        now[0] += Retry.FIRST_MILLIS;
        // The sets come first; the sender is asked when seen next.
        line("alejo", List.of());
        assertNull(Badges.PRONOUNS_OF.get("alejo"));
        line("alejo", List.of());
        assertEquals("He/Him", Badges.PRONOUNS_OF.get("alejo"));
        // A sender read too late (scrolled away long ago) is let go, to be asked when seen again.
        Badges.staleMillis = -1;
        line("late", List.of());
        assertNull(Badges.PRONOUNS_OF.get("late"));
        Badges.staleMillis = 60_000;
        line("late", List.of());
        assertEquals("", Badges.PRONOUNS_OF.get("late"));
    }

    @Test
    public void noSenderIsAskedWhenThereAreNoPronounsToShow() {
        // The sets answered for good (a 404): every sender of the chat was asked all the same, for nothing (QA 1.1.0, Q13c).
        Switches.set(Features.CHAT_PRONOUNS, true);
        line("alejo", List.of());
        line("alejo", List.of());
        line("other", List.of());
        assertEquals(List.of(Badges.PRONOUNS), asked);
        assertEquals("", Badges.pronounsOf("alejo"));
    }

    @Test
    public void sendersWaitingAreLetGoLongAfterOrOnceTheStreamIsLeft() {
        // The stream closed, the home screen shown: the senders waiting were asked for a minute more (QA 1.1.0, Q13d).
        Switches.set(Features.CHAT_PRONOUNS, true);
        answers.put(Badges.PRONOUNS, SETS);
        for (String viewer : new String[] {"late", "left", "seen"}) answers.put(Badges.PRONOUN_USER + viewer, "{\"pronoun_id\":\"hehim\",\"alt_pronoun_id\":null}");
        List<Runnable> work = new ArrayList<>();
        Badges.LISTS.io = work::add;
        Badges.pronounsOf("late");
        runAll(work);
        asked.clear();
        // Long scrolled away by the time since boot, as Retry tells (the phone's clock set back meanwhile changes nothing).
        Badges.pronounsOf("late");
        now[0] += Badges.staleMillis + 1;
        runAll(work);
        assertEquals(List.of(), asked);
        Badges.pronounsOf("seen");
        runAll(work);
        assertEquals(List.of(Badges.PRONOUN_USER + "seen"), asked);
    }

    @Test
    public void sendersWaitingThroughATunnelCostNoTriesAndStopWhenSwitchedOff() {
        // In a busy chat, 49 waiting senders failed one after another and used up every try: pronouns never came
        // back (QA 1.1.0, Q13b). The first failure holds the rest; each is asked again when seen again.
        Switches.set(Features.CHAT_PRONOUNS, true);
        answers.put(Badges.PRONOUNS, SETS);
        for (int i = 0; i < 20; i++) answers.put(Badges.PRONOUN_USER + "viewer" + i, "{\"pronoun_id\":\"hehim\",\"alt_pronoun_id\":null}");
        java.util.List<Runnable> work = new java.util.ArrayList<>();
        Badges.LISTS.io = work::add;
        for (int i = 0; i < 20; i++) Badges.pronounsOf("viewer" + i);
        offline.add(Badges.PRONOUNS);
        runAll(work);
        assertEquals(1, asked.size());
        assertNull(Badges.PRONOUNS_OF.get("viewer5"));
        offline.clear();
        now[0] += Retry.FIRST_MILLIS;
        for (int i = 0; i < 20; i++) Badges.pronounsOf("viewer" + i);
        runAll(work);
        for (int i = 0; i < 20; i++) Badges.pronounsOf("viewer" + i);
        runAll(work);
        assertEquals("He/Him", Badges.PRONOUNS_OF.get("viewer19"));
        // Turned off while some wait: nothing more is asked.
        Badges.PRONOUNS_OF.clear();
        Badges.pronounsOf("viewer1");
        Switches.set(Features.CHAT_PRONOUNS, false);
        int before = asked.size();
        runAll(work);
        assertEquals(before, asked.size());
        assertNull(Badges.PRONOUNS_OF.get("viewer1"));
        // A busy server for the sets: asked again after a wait, not with every sender.
        reset(false);
        Badges.LISTS.io = work::add;
        Switches.set(Features.CHAT_PRONOUNS, true);
        status.put(Badges.PRONOUNS, 503);
        asked.clear();
        for (int i = 0; i < 5; i++) Badges.pronounsOf("viewer" + i);
        runAll(work);
        for (int i = 0; i < 5; i++) Badges.pronounsOf("viewer" + i);
        runAll(work);
        assertEquals(1, asked.size());
    }

    private void runAll(java.util.List<Runnable> work) {
        try (MockedStatic<Badges> badges = fetching()) {
            while (!work.isEmpty()) work.remove(0).run();
        }
    }

    @Test
    public void oneBrokenBadgeLeavesOutThatBadgeOnly() throws Exception {
        // A broken badge once dropped every holder of every badge of the service (QA 1.1.0, R2-34).
        Map<String, List<String[]>> into = new HashMap<>();
        Badges.ffz("{\"badges\":[{\"id\":1,\"title\":\"Broken\"},{\"id\":2,\"title\":\"Bot\",\"urls\":{\"1\":\"https://f/2\"}}],"
                + "\"users\":{\"1\":[\"a\"],\"2\":[\"b\"]}}", into);
        Badges.chatterino("{\"badges\":[{\"tooltip\":\"No image\",\"users\":[\"c\"]},"
                + "{\"tooltip\":\"Top donator\",\"image1\":\"https://c/1\",\"users\":[\"d\"]}]}", into);
        assertEquals(Arrays.asList("b", "d"), new ArrayList<>(new java.util.TreeSet<>(into.keySet())));
        assertEquals("Bot", into.get("b").get(0)[0]);
        assertEquals("https://c/1", into.get("d").get(0)[1]);
    }

    @Test
    public void aJsonNullOrABrokenListOfHoldersLeavesOutThatPartOnly() throws Exception {
        // Android reads a JSON null as the text "null"; a null list of holders stopped the whole list (QA 1.1.0, Q6-V5).
        Map<String, List<String[]>> into = new HashMap<>();
        Badges.ffz("{\"badges\":[{\"id\":1,\"title\":\"Bot\",\"urls\":{\"1\":\"https://f/1\",\"2\":null}},"
                + "{\"id\":2,\"title\":null,\"urls\":{\"1\":\"https://f/2\"}},{\"id\":3,\"name\":\"Mod\",\"urls\":{\"1\":\"https://f/3\"}}],"
                + "\"users\":{\"2\":[\"x\"],\"1\":null,\"3\":[null,\"e\",7]}}", into);
        Badges.chatterino("{\"badges\":[{\"tooltip\":\"Donator\",\"image1\":\"https://c/1\",\"image2\":null,\"users\":[\"f\",null]},"
                + "{\"tooltip\":null,\"image1\":\"https://c/2\",\"users\":[\"g\"]},"
                + "{\"tooltip\":\"No holders\",\"image1\":\"https://c/3\"}]}", into);
        assertEquals(Arrays.asList("7", "e", "f"), new ArrayList<>(new java.util.TreeSet<>(into.keySet())));
        assertEquals("Mod", into.get("e").get(0)[0]);
        assertEquals("https://c/1", into.get("f").get(0)[1]);
    }

    /** The services answering as [answers], [status] and [offline] say, each address asked noted in [asked]. */
    private MockedStatic<Badges> fetching() {
        MockedStatic<Badges> badges = mockStatic(Badges.class, CALLS_REAL_METHODS);
        badges.when(() -> Badges.fetchText(anyString())).thenAnswer(call -> {
            String url = call.getArgument(0);
            asked.add(url);
            String answer = answers.get(url);
            if (offline.contains(url)) throw new java.net.SocketTimeoutException("no network");
            if (status.containsKey(url)) Retry.answered(url, status.get(url));
            if (answer == null) Retry.answered(url, 404);
            return answer;
        });
        return badges;
    }

    /** Builds a line for [sender] (its login is the sender, its ID the login's length) and loops over [twitchs]. */
    private List<Object> line(String sender, List<String> twitchs) {
        List<Object> looped = new ArrayList<>();
        try (MockedStatic<Badges> badges = fetching();
             MockedConstruction<SpannedString> made = mockConstruction(SpannedString.class);
             MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class, (builder, context) ->
                     org.mockito.Mockito.when(builder.append(any(CharSequence.class))).thenReturn(builder))) {
            badges.when(() -> Badges.build(any(), any(), any(), any(), any(), any(), anyBoolean(), any(), any(), any(), any(), anyBoolean()))
                    .thenAnswer(call -> new SpannedString("message"));
            badges.when(() -> Badges.loginOf(any())).thenAnswer(call -> call.getArgument(0));
            badges.when(() -> Badges.userOf(any())).thenAnswer(call -> "no-id".equals(call.getArgument(0)) ? null : call.getArgument(0));
            badges.when(() -> Badges.spadeId(any())).thenAnswer(call -> "broken".equals(call.getArgument(0)) ? fail() : (long) ((String) call.getArgument(0)).length() * 21);
            badges.when(() -> Badges.badge(anyString(), anyString())).thenAnswer(call -> call.getArgument(0) + "@" + call.getArgument(1));
            Badges.message("builder", null, "id", null, Collections.emptyList(), null, false, null, null, null, sender, false);
            for (Iterator<?> it = Badges.iterator(twitchs); it.hasNext(); ) looped.add(it.next());
        }
        return looped;
    }

    private static long fail() {
        throw new IllegalStateException("a newer Twitch");
    }

    @Test
    public void missingUserIdLeavesTwitchBadgesAndDoesNotDisableTheNextSender() {
        Switches.set(Features.CHAT_THIRD_PARTY_BADGES, true);
        answers.put(Badges.CHATTERINO, CHATTERINO);
        assertEquals(List.of("sub"), line("no-id", List.of("sub")));
        assertNull(Badges.SENDER.get());
        assertFalse(Guard.failed(Features.CHAT_THIRD_PARTY_BADGES));
        assertEquals(List.of("Chatterino Top Donator@https://fourtf.com/2.png"), line("xx", List.of()));
    }

    @Test
    public void theirBadgesJoinTwitchsWhileOn() {
        answers.put(Badges.FFZ, FFZ);
        answers.put(Badges.CHATTERINO, CHATTERINO);
        // "xx" is 2 long, so user 42. While off, ThreadLocal SENDER is not retained.
        assertEquals(List.of("sub"), line("xx", List.of("sub")));
        assertNull(Badges.SENDER.get());
        Switches.set(Features.CHAT_THIRD_PARTY_BADGES, true);
        assertEquals(Arrays.asList("sub", "Bot@https://cdn.frankerfacez.com/badge/2/2", "dev@https://cdn.frankerfacez.com/badge/3/1",
                "Chatterino Top Donator@https://fourtf.com/2.png"), line("xx", List.of("sub")));
        assertNull("ThreadLocal SENDER removed in finally once consumed", Badges.SENDER.get());
        // Calling iterator again without message() does not leak the previous sender's badges.
        List<Object> second = new ArrayList<>();
        for (Iterator<?> it = Badges.iterator(List.of("sub")); it.hasNext(); ) second.add(it.next());
        assertEquals(List.of("sub"), second);
        assertEquals(List.of("sub"), line("x", List.of("sub")));
        assertNull(Badges.SENDER.get());
        assertEquals(List.of("sub"), line(null, List.of("sub")));
        assertNull(Badges.SENDER.get());
    }

    @Test
    public void aServiceThatFailsAddsNothing() {
        Switches.set(Features.CHAT_THIRD_PARTY_BADGES, true);
        answers.put(Badges.FFZ, "not json");
        assertEquals(List.of("sub"), line("xx", List.of("sub")));
        line("broken", List.of("sub"));
        assertTrue(Guard.failed(Features.CHAT_THIRD_PARTY_BADGES));
    }

    @Test
    public void pronounsGoInFrontOnceRead() throws Exception {
        answers.put(Badges.PRONOUNS, SETS);
        answers.put(Badges.PRONOUN_USER + "alejo", "{\"pronoun_id\":\"hehim\",\"alt_pronoun_id\":null}");
        Switches.set(Features.CHAT_PRONOUNS, true);
        line("alejo", List.of());
        line("alejo", List.of());
        assertEquals("He/Him", Badges.PRONOUNS_OF.get("alejo"));
        line("alejo", List.of());
        line("nobody", List.of());
        assertEquals("", Badges.PRONOUNS_OF.get("nobody"));
        Map<String, String[]> sets = Badges.sets(SETS);
        assertEquals("He/They", Badges.pronounText(new JSONObject("{\"pronoun_id\":\"hehim\",\"alt_pronoun_id\":\"theythem\"}"), sets));
        assertEquals("Any", Badges.pronounText(new JSONObject("{\"pronoun_id\":\"any\",\"alt_pronoun_id\":null}"), sets));
        assertEquals("", Badges.pronounText(new JSONObject("{\"pronoun_id\":\"unknown\"}"), sets));
        assertNull(Badges.pronounsOf(null));
    }

    @Test
    public void twitchsFailureGoesOnToTwitchOnceAndAFailureOfThePronounsBuildsTwitchsLine() {
        Switches.set(Features.CHAT_PRONOUNS, true);
        Badges.PRONOUNS_OF.put("x", "They/Them");
        try (MockedStatic<Badges> badges = mockStatic(Badges.class, CALLS_REAL_METHODS)) {
            int[] calls = {0};
            SpannedString twitchs = new SpannedString("line");
            badges.when(() -> Badges.build(any(), any(), any(), any(), any(), any(), anyBoolean(), any(), any(), any(), any(), anyBoolean()))
                    .thenAnswer(call -> {
                        if (calls[0]++ == 0) throw new IllegalStateException("once");
                        return twitchs;
                    });
            try {
                Switches.set(Features.CHAT_THIRD_PARTY_BADGES, true);
                Badges.message("builder", null, "id", null, Collections.emptyList(), null, false, null, null, null, "x", false);
                org.junit.Assert.fail("Twitch's own error is Twitch's");
            } catch (IllegalStateException thrown) {
                assertEquals("once", thrown.getMessage());
                assertNull("ThreadLocal SENDER cleared when build() throws", Badges.SENDER.get());
            } finally {
                Switches.set(Features.CHAT_THIRD_PARTY_BADGES, false);
            }
            assertEquals("built once, as without ViolaTV", 1, calls[0]);
            assertFalse(Guard.failed(Features.CHAT_PRONOUNS));
            badges.when(() -> Badges.loginOf(any())).thenThrow(new IllegalStateException("a newer Twitch"));
            assertSame(twitchs, Badges.message("builder", null, "id", null, Collections.emptyList(), null, false, null, null, null, "x", false));
            assertEquals(2, calls[0]);
        }
        assertTrue(Guard.failed(Features.CHAT_PRONOUNS));
        assertNull(Badges.build(null, null, null, null, null, null, false, null, null, null, null, false));
        assertNull(Badges.userOf(1));
        assertNull(Badges.loginOf(1));
        assertEquals(-1, Badges.spadeId(1));
        assertNull(Badges.badge("a", "b"));
        Iterator<String> plain = List.of("a").iterator();
        assertSame(plain.getClass(), Badges.iterator(List.of("a")).getClass());
    }

    @Test
    public void aListIsReadWholeAndAnErrorAnswerIsAFailure() throws Exception {
        try (java.net.ServerSocket server = new java.net.ServerSocket(0, 2, java.net.InetAddress.getByName("127.0.0.1"))) {
            Thread answers = new Thread(() -> {
                for (String answer : new String[] {"200 OK", "404 Not Found", "200 OK, too long", "503 Service Unavailable"}) {
                    try (java.net.Socket client = server.accept()) {
                        java.io.BufferedReader request = new java.io.BufferedReader(new java.io.InputStreamReader(client.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                        for (String line = request.readLine(); line != null && !line.isEmpty(); line = request.readLine()) {
                            // The request's headers are read and dropped.
                        }
                        String body = answer.endsWith("too long") ? new String(new char[Badges.MOST + 1]).replace('\0', 'x')
                                : answer.startsWith("200") ? "{\"badges\":[]}" : "";
                        client.getOutputStream().write(("HTTP/1.1 " + answer.substring(0, answer.indexOf(',') < 0 ? answer.length() : answer.indexOf(','))
                                + "\r\nContent-Length: " + body.length() + "\r\nConnection: close\r\n\r\n" + body)
                                .getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    } catch (java.io.IOException closed) {
                        return;
                    }
                }
            });
            answers.start();
            String base = "http://127.0.0.1:" + server.getLocalPort();
            assertEquals("{\"badges\":[]}", Badges.fetchText(base + "/list"));
            try {
                Badges.fetchText(base + "/gone");
                throw new AssertionError("a 404 must fail");
            } catch (java.io.IOException expected) {
                assertTrue(expected.getMessage().endsWith("answered 404"));
                assertTrue("a 404 is answered for good", expected instanceof Retry.Refused);
            }
            // A service that answers without end is read up to MOST, not until the memory runs out (QA 1.1.0, R2-32).
            try {
                Badges.fetchText(base + "/huge");
                throw new AssertionError("an answer past MOST was read");
            } catch (java.io.IOException expected) {
                assertTrue(expected.getMessage().endsWith("answered more than " + Badges.MOST + " bytes"));
                assertTrue("too big is answered for good", expected instanceof Retry.Refused);
            }
            // A busy server may answer later (QA 1.1.0, Q13b).
            try {
                Badges.fetchText(base + "/busy");
                throw new AssertionError("a 503 must fail");
            } catch (java.io.IOException expected) {
                assertTrue(expected.getMessage().endsWith("answered 503"));
                assertTrue(Retry.again(expected));
            }
            answers.join(5000);
        }
    }
}
