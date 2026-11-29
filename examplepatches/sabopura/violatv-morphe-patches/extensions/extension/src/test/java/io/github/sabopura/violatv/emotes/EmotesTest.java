package io.github.sabopura.violatv.emotes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ReplacementSpan;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** A chat header's channel brings in its emotes; a message's words that are their codes become images. */
public class EmotesTest {
    private static final long COHH = 26610234L;
    private final List<String> asked = new ArrayList<>();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(true);
        set("global", Collections.emptyMap());
        set("channel", Collections.emptyMap());
        set("globalSets", none());
        set("channelSets", none());
        set("channelId", -1L);
        set("globalAsked", false);
        Emotes.io = Runnable::run;
    }

    static List<Map<String, String>> none() {
        return Arrays.asList(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }

    private static void set(String name, Object value) throws ReflectiveOperationException {
        Field field = Emotes.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    private static void switches(boolean on) throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.EMOTES_THIRD_PARTY] = on;
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** The services' answers by address; a missing one fails as a 404 does. */
    private String answer(String url) throws IOException {
        asked.add(url);
        if (url.equals(EmoteSets.BTTV_GLOBAL)) return "[{\"id\":\"1\",\"code\":\"KEKW\"}]";
        if (url.equals(EmoteSets.SEVENTV_GLOBAL)) return "not json";
        if (url.equals(EmoteSets.BTTV_CHANNEL + COHH)) return "{\"channelEmotes\":[{\"id\":\"2\",\"code\":\"cohhO\"}],\"sharedEmotes\":[]}";
        if (url.equals(EmoteSets.FFZ_CHANNEL + COHH)) return "{\"sets\":{\"3\":{\"emoticons\":[{\"name\":\"KEKW\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com/k\"}}]}}}";
        if (url.equals(EmoteSets.SEVENTV_CHANNEL + COHH)) return "{\"emote_set\":{\"emotes\":[{\"name\":\"Wave\",\"data\":{\"host\":{\"url\":\"//cdn.7tv.app/emote/8\"}}}]}}";
        throw new IOException(url + " answered 404");
    }

    /** The chat header shows [states] while the bridges read the channel Cohh's chat belongs to. */
    private void header(Object... states) {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.channelInfo(any())).thenAnswer(call -> {
                Object state = call.getArgument(0);
                if ("loading".equals(state)) throw new ClassCastException("not the state with a channel");
                if ("broken".equals(state)) throw new IllegalStateException("a newer Twitch");
                return "none".equals(state) ? null : "info";
            });
            emotes.when(() -> Emotes.tuidOf("info")).thenReturn("tuid");
            emotes.when(() -> Emotes.spadeId("tuid")).thenReturn(COHH);
            emotes.when(() -> Emotes.fetchText(anyString())).thenAnswer(call -> answer(call.getArgument(0)));
            for (Object state : states) assertFalse(Emotes.header(state));
        }
    }

    @Test
    public void aChannelsChatReadsTheEmotesForEveryoneOnceAndTheChannelsOwnWhenItChanges() throws ReflectiveOperationException {
        header("loading", "none", "shown", "shown");
        assertEquals(6, asked.size());
        Field global = Emotes.class.getDeclaredField("global");
        global.setAccessible(true);
        assertEquals(Collections.singletonMap("KEKW", "https://cdn.betterttv.net/emote/1/2x"), global.get(null));
        Field channel = Emotes.class.getDeclaredField("channel");
        channel.setAccessible(true);
        Map<?, ?> own = (Map<?, ?>) channel.get(null);
        assertEquals(3, own.size());
        assertEquals("https://cdn.frankerfacez.com/k", own.get("KEKW"));
        assertEquals(Arrays.asList(Collections.singletonMap("Wave", "https://cdn.7tv.app/emote/8/2x.webp"),
                Collections.singletonMap("cohhO", "https://cdn.betterttv.net/emote/2/2x"),
                Collections.singletonMap("KEKW", "https://cdn.frankerfacez.com/k")), Emotes.channelSets);
        assertEquals(Collections.singletonMap("KEKW", "https://cdn.betterttv.net/emote/1/2x"), Emotes.globalSets.get(1));
        assertFalse(Guard.failed(Features.EMOTES_THIRD_PARTY));
    }

    @Test
    public void eachServiceKeepsItsEmotesByNameAndTheMergedLookupPrefers7tvThenFfz() {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetchText("b")).thenReturn("[{\"id\":\"1\",\"code\":\"same\"},{\"id\":\"2\",\"code\":\"b\"},"
                    + "{\"id\":\"3\",\"code\":\"B\"},{\"id\":\"4\",\"code\":\"a\"}]");
            emotes.when(() -> Emotes.fetchText("f")).thenReturn("{\"sets\":{\"1\":{\"emoticons\":[{\"name\":\"same\",\"urls\":{\"1\":\"ffz\"}}]}}}");
            emotes.when(() -> Emotes.fetchText("s")).thenThrow(new IOException("7TV answered 404"));
            List<Map<String, String>> loaded = Emotes.load("b", "f", "s");
            assertEquals(Arrays.asList("a", "B", "b", "same"), new ArrayList<>(loaded.get(1).keySet()));
            assertTrue(loaded.get(0).isEmpty());
            assertEquals("ffz", Emotes.merged(loaded).get("same"));
            Map<String, String> seventv = Collections.singletonMap("same", "7tv");
            assertEquals("7tv", Emotes.merged(Arrays.asList(seventv, loaded.get(1), loaded.get(2))).get("same"));
        }
    }

    @Test
    public void aServiceThatFailsAddsNothingAndTheOthersStillCount() {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetchText(anyString())).thenAnswer(call -> answer(call.getArgument(0)));
            List<Map<String, String>> loaded = Emotes.load("https://api.betterttv.net/3/cached/users/twitch/1", EmoteSets.FFZ_CHANNEL + COHH,
                    EmoteSets.SEVENTV_CHANNEL + COHH);
            assertEquals(2, Emotes.merged(loaded).size());
            assertTrue(Emotes.merged(Emotes.load("a", "b", "c")).isEmpty());
        }
    }

    @Test
    public void nothingIsReadWhileTheSwitchIsOffAndAFailureTurnsTheFeatureOff() throws ReflectiveOperationException {
        switches(false);
        header("shown");
        assertTrue(asked.isEmpty());
        switches(true);
        header("broken");
        assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
        header("shown");
        assertTrue(asked.isEmpty());
    }

    @Test
    public void workOffTheMainThreadThatFailsTurnsTheFeatureOff() throws InterruptedException {
        Emotes.io = null;
        CountDownLatch done = new CountDownLatch(1);
        Emotes.run(done::countDown);
        assertTrue(done.await(5, TimeUnit.SECONDS));
        Emotes.io = Runnable::run;
        Emotes.run(() -> {
            throw new IllegalStateException("a bad answer");
        });
        assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
    }

    @Test
    public void wordsThatAreCodesBecomeEmotesTheChannelsOwnFirst() throws ReflectiveOperationException {
        Map<String, String> everyone = new HashMap<>();
        everyone.put("KEKW", "global-kekw");
        everyone.put("Clap", "global-clap");
        set("global", everyone);
        set("channel", Collections.singletonMap("KEKW", "own-kekw"));
        TextView view = mock(TextView.class);
        when(view.getTextSize()).thenReturn(20f);
        List<String> urls = new ArrayList<>();
        try (MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class);
             MockedConstruction<EmoteDrawable> emotes = mockConstruction(EmoteDrawable.class,
                     (emote, context) -> urls.add((String) context.arguments().get(0)))) {
            CharSequence shown = Emotes.decorate(view, " hi KEKW  Clap\tx ");
            assertEquals(1, built.constructed().size());
            assertSame(built.constructed().get(0), shown);
            verify(built.constructed().get(0)).setSpan(any(), eq(4), eq(8), eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE));
            verify(built.constructed().get(0)).setSpan(any(), eq(10), eq(14), eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE));
            assertEquals(Arrays.asList("own-kekw", "global-clap"), urls);
            assertEquals("no codes here", Emotes.decorate(view, "no codes here"));
            assertEquals(1, built.constructed().size());
        }
        assertNull(Emotes.decorate(view, null));
    }

    @Test
    public void wordsTwitchAlreadyDrawsAreLeftAlone() throws ReflectiveOperationException {
        set("global", Collections.singletonMap("Kappa", "global-kappa"));
        Spanned text = mock(Spanned.class);
        when(text.length()).thenReturn(5);
        when(text.charAt(anyInt())).thenAnswer(call -> "Kappa".charAt(call.getArgument(0)));
        when(text.subSequence(0, 5)).thenReturn("Kappa");
        when(text.getSpans(0, 5, ReplacementSpan.class)).thenReturn(new ReplacementSpan[] {mock(ReplacementSpan.class)});
        assertSame(text, Emotes.decorate(mock(TextView.class), text));
        assertFalse(Emotes.drawn("Kappa", 0, 5));
    }

    @Test
    public void theRowGetsItsTextWithOrWithoutEmotes() throws ReflectiveOperationException {
        TextView view = mock(TextView.class);
        Emotes.text(view, "plain", TextView.BufferType.SPANNABLE);
        verify(view).setText("plain", TextView.BufferType.SPANNABLE);
        set("global", Collections.singletonMap("KEKW", "global-kekw"));
        when(view.getTextSize()).thenThrow(new IllegalStateException("a newer Twitch"));
        Emotes.text(view, "KEKW", TextView.BufferType.NORMAL);
        verify(view).setText("KEKW", TextView.BufferType.NORMAL);
        assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
        Emotes.text(view, "KEKW", TextView.BufferType.NORMAL);
        verify(view, times(2)).setText("KEKW", TextView.BufferType.NORMAL);
        verify(view, times(1)).getTextSize();
    }

    /** A server on this computer that answers [answers] in turn, one connection each, each a whole HTTP answer. */
    private static ServerSocket serve(String... answers) throws IOException {
        ServerSocket server = new ServerSocket(0, 2, InetAddress.getLoopbackAddress());
        Thread thread = new Thread(() -> {
            for (String answer : answers) {
                try (Socket client = server.accept()) {
                    BufferedReader request = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    for (String line; (line = request.readLine()) != null && !line.isEmpty(); ) {
                        // Reads the request's head, which says nothing the answer depends on.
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
    public void listsAndImagesAreReadOverHttpAndOnlyA200Counts() throws IOException {
        String body = "[{\"id\":\"1\",\"code\":\"KEKW\"}]";
        try (ServerSocket server = serve(
                "HTTP/1.1 200 OK\r\nContent-Length: " + body.length() + "\r\nConnection: close\r\n\r\n" + body,
                "HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")) {
            String base = "http://127.0.0.1:" + server.getLocalPort();
            assertEquals(body, Emotes.fetchText(base + "/ok"));
            try {
                Emotes.fetch(base + "/gone");
                throw new AssertionError("a 404 was taken");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().endsWith("answered 404"));
            }
        }
    }

    @Test
    public void aVideosChatReplayReadsItsChannelsEmotes() throws ReflectiveOperationException {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.channelTuid("cohh")).thenReturn("tuid");
            emotes.when(() -> Emotes.channelTuid("broken")).thenThrow(new IllegalStateException("a newer Twitch"));
            emotes.when(() -> Emotes.spadeId("tuid")).thenReturn(COHH);
            emotes.when(() -> Emotes.fetchText(anyString())).thenAnswer(call -> answer(call.getArgument(0)));
            assertFalse(Emotes.video(null));
            assertTrue(asked.isEmpty());
            assertFalse(Emotes.video("cohh"));
            assertEquals(6, asked.size());
            assertEquals("https://cdn.betterttv.net/emote/2/2x", Emotes.urlOf("cohhO"));
            switches(false);
            assertFalse(Emotes.video("cohh"));
            switches(true);
            assertFalse(Emotes.video("broken"));
            assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
        }
    }

    @Test
    public void danmakuFindsAnEmotesImageByItsCodeTheChannelsFirst() throws ReflectiveOperationException {
        Map<String, String> everyone = new HashMap<>();
        everyone.put("KEKW", "global-kekw");
        everyone.put("Clap", "global-clap");
        set("global", everyone);
        set("channel", Collections.singletonMap("KEKW", "own-kekw"));
        assertEquals("own-kekw", Emotes.urlOf("KEKW"));
        assertEquals("global-clap", Emotes.urlOf("Clap"));
        assertNull(Emotes.urlOf("hi"));
        switches(false);
        assertNull(Emotes.urlOf("KEKW"));
    }

    /** A replay row's text as Twitch makes it: "KEKW", a Spanned without spans of its own. */
    private static Spanned replayText() {
        Spanned text = mock(Spanned.class);
        when(text.length()).thenReturn(4);
        when(text.charAt(anyInt())).thenAnswer(call -> "KEKW".charAt(call.getArgument(0)));
        when(text.subSequence(0, 4)).thenReturn("KEKW");
        when(text.getSpans(0, 4, ReplacementSpan.class)).thenReturn(new ReplacementSpan[0]);
        return text;
    }

    @Test
    public void aReplayRowShowsCodesAsImagesThenTwitchLoadsItsOwn() throws ReflectiveOperationException {
        set("global", Collections.singletonMap("KEKW", "global-kekw"));
        TextView view = mock(TextView.class);
        when(view.getTextSize()).thenReturn(20f);
        Spanned text = replayText();
        List<Object> loaded = new ArrayList<>();
        List<?> twitch = Collections.singletonList("Twitch's images");
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
             MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class);
             MockedConstruction<EmoteDrawable> drawables = mockConstruction(EmoteDrawable.class)) {
            emotes.when(() -> Emotes.twitchImages(any(), any(), any())).thenAnswer(call -> {
                loaded.add(call.getArgument(1));
                return twitch;
            });
            assertSame(twitch, Emotes.replayText(null, text, view));
            SpannableStringBuilder decorated = built.constructed().get(0);
            verify(view).setText(decorated);
            assertSame(decorated, loaded.get(0));
            // Twitch's emotes shown as text: the row is left as Twitch made it.
            boolean[] values = Features.DEFAULT_ON.clone();
            values[Features.CHAT_EMOTES_AS_TEXT] = true;
            Field enabled = Settings.class.getDeclaredField("enabled");
            enabled.setAccessible(true);
            enabled.set(null, values);
            Emotes.replayText(null, text, view);
            assertSame(text, loaded.get(1));
            // A row that fails still gets Twitch's images, and the feature turns off.
            switches(true);
            when(view.getTextSize()).thenThrow(new IllegalStateException("a newer Twitch"));
            Emotes.replayText(null, text, view);
            assertSame(text, loaded.get(2));
            assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
            verify(view, times(1)).setText(any(CharSequence.class));
        }
        set("global", Collections.emptyMap());
    }

    @Test
    public void aReplayRowWithoutCodesIsLeftAsItIs() {
        TextView view = mock(TextView.class);
        Spanned text = replayText();
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.twitchImages(any(), any(), any())).thenReturn(null);
            assertNull(Emotes.replayText(null, text, view));
            emotes.verify(() -> Emotes.twitchImages(null, text, view));
        }
        verify(view, times(0)).setText(any(CharSequence.class));
    }

    @Test
    public void theBridgesReadNothingUntilThePatchFillsThem() {
        assertNull(Emotes.channelInfo("state"));
        assertNull(Emotes.tuidOf("info"));
        assertEquals(-1, Emotes.spadeId("tuid"));
        assertNull(Emotes.channelTuid("channel"));
        assertNull(Emotes.twitchImages(null, null, null));
    }
}
