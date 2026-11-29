package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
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

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Switches.reset();
        Badges.io = Runnable::run;
        Badges.PRONOUNS_OF.clear();
        for (String name : new String[] {"badgesAsked", "pronounSets"}) {
            Field field = Badges.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, name.equals("badgesAsked") ? Boolean.FALSE : null);
        }
        Field badges = Badges.class.getDeclaredField("badges");
        badges.setAccessible(true);
        badges.set(null, Collections.emptyMap());
    }

    /** Builds a line for [sender] (its login is the sender, its ID the login's length) and loops over [twitchs]. */
    private List<Object> line(String sender, List<String> twitchs) {
        List<Object> looped = new ArrayList<>();
        try (MockedStatic<Badges> badges = mockStatic(Badges.class, CALLS_REAL_METHODS);
             MockedConstruction<SpannedString> made = mockConstruction(SpannedString.class);
             MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class, (builder, context) ->
                     org.mockito.Mockito.when(builder.append(any(CharSequence.class))).thenReturn(builder))) {
            badges.when(() -> Badges.fetchText(anyString())).thenAnswer(call -> {
                String answer = answers.get(call.<String>getArgument(0));
                if (answer == null) throw new java.io.IOException("404");
                return answer;
            });
            badges.when(() -> Badges.build(any(), any(), any(), any(), any(), any(), anyBoolean(), any(), any(), any(), any(), anyBoolean()))
                    .thenAnswer(call -> new SpannedString("message"));
            badges.when(() -> Badges.loginOf(any())).thenAnswer(call -> call.getArgument(0));
            badges.when(() -> Badges.userOf(any())).thenAnswer(call -> call.getArgument(0));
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
    public void theirBadgesJoinTwitchsWhileOn() {
        answers.put(Badges.FFZ, FFZ);
        answers.put(Badges.CHATTERINO, CHATTERINO);
        // "xx" is 2 long, so user 42.
        assertEquals(List.of("sub"), line("xx", List.of("sub")));
        Switches.set(Features.CHAT_THIRD_PARTY_BADGES, true);
        assertEquals(Arrays.asList("sub", "Bot@https://cdn.frankerfacez.com/badge/2/2", "dev@https://cdn.frankerfacez.com/badge/3/1",
                "Chatterino Top Donator@https://fourtf.com/2.png"), line("xx", List.of("sub")));
        assertEquals(List.of("sub"), line("x", List.of("sub")));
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
    public void aFailureBuildsTwitchsLine() {
        Switches.set(Features.CHAT_PRONOUNS, true);
        Badges.PRONOUNS_OF.put("x", "They/Them");
        try (MockedStatic<Badges> badges = mockStatic(Badges.class, CALLS_REAL_METHODS)) {
            int[] calls = {0};
            badges.when(() -> Badges.build(any(), any(), any(), any(), any(), any(), anyBoolean(), any(), any(), any(), any(), anyBoolean()))
                    .thenAnswer(call -> {
                        if (calls[0]++ == 0) throw new IllegalStateException("once");
                        return null;
                    });
            assertNull(Badges.message("builder", null, "id", null, Collections.emptyList(), null, false, null, null, null, "x", false));
        }
        assertTrue(Guard.failed(Features.CHAT_PRONOUNS));
        assertNull(Badges.build(null, null, null, null, null, null, false, null, null, null, null, false));
        assertNull(Badges.userOf(1));
        assertNull(Badges.loginOf(1));
        assertEquals(-1, Badges.spadeId(1));
        assertNull(Badges.badge("a", "b"));
        Badges.io = null;
        Badges.run(() -> {
            throw new IllegalStateException("off the main thread");
        });
        Iterator<String> plain = List.of("a").iterator();
        assertSame(plain.getClass(), Badges.iterator(List.of("a")).getClass());
    }

    @Test
    public void aListIsReadWholeAndAnErrorAnswerIsAFailure() throws Exception {
        try (java.net.ServerSocket server = new java.net.ServerSocket(0, 2, java.net.InetAddress.getByName("127.0.0.1"))) {
            Thread answers = new Thread(() -> {
                for (String answer : new String[] {"200 OK", "404 Not Found"}) {
                    try (java.net.Socket client = server.accept()) {
                        java.io.BufferedReader request = new java.io.BufferedReader(new java.io.InputStreamReader(client.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                        for (String line = request.readLine(); line != null && !line.isEmpty(); line = request.readLine()) {
                            // The request's headers are read and dropped.
                        }
                        String body = answer.startsWith("200") ? "{\"badges\":[]}" : "";
                        client.getOutputStream().write(("HTTP/1.1 " + answer + "\r\nContent-Length: " + body.length() + "\r\nConnection: close\r\n\r\n" + body)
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
            }
            answers.join(5000);
        }
    }
}
