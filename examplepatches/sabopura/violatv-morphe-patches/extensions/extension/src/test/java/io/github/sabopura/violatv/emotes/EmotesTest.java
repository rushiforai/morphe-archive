package io.github.sabopura.violatv.emotes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.SpannableStringBuilder;
import android.text.style.ImageSpan;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.chat.ChatLook;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.RetryTest;
import io.github.sabopura.violatv.core.Served;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** A chat header's channel brings in its emotes; a message's words that are their codes become images. */
public class EmotesTest {
    private static final long COHH = 26610234L;
    private final List<String> asked = new ArrayList<>();
    /** Addresses the network fails for. */
    private final java.util.Set<String> offline = new HashSet<>();
    private static final long[] now = {1_000};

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
        Field globalRead = Emotes.class.getDeclaredField("globalRead");
        globalRead.setAccessible(true);
        Arrays.fill((Object[]) globalRead.get(null), null);
        set("channelRead", new Object[3][]);
        set("asked", false);
        RetryTest.forget(Emotes.LISTS);
        set("globalOverlays", Collections.emptySet());
        set("channelOverlays", Collections.emptySet());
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
        if (offline.contains(url)) throw new java.net.SocketTimeoutException("no network");
        if (url.equals(EmoteSets.BTTV_GLOBAL)) return "[{\"id\":\"1\",\"code\":\"KEKW\"}]";
        if (url.equals(EmoteSets.SEVENTV_GLOBAL)) return "not json";
        if (url.equals(EmoteSets.BTTV_CHANNEL + COHH)) return "{\"channelEmotes\":[{\"id\":\"2\",\"code\":\"cohhO\"}],\"sharedEmotes\":[]}";
        if (url.equals(EmoteSets.FFZ_CHANNEL + COHH)) return "{\"sets\":{\"3\":{\"emoticons\":[{\"name\":\"KEKW\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com/k\"}}]}}}";
        if (url.equals(EmoteSets.SEVENTV_CHANNEL + COHH)) return "{\"emote_set\":{\"emotes\":[{\"name\":\"Wave\",\"data\":{\"host\":{\"url\":\"//cdn.7tv.app/emote/8\"}}}]}}";
        throw new Retry.Refused(url + " answered 404");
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
    public void listsTheNetworkFailedForAreReadAgainAfterAWaitFromTheNextMessage() throws ReflectiveOperationException {
        Retry.clock = () -> now[0];
        offline.add(EmoteSets.BTTV_GLOBAL);
        header("shown");
        // The network failed for one list: the others are read all the same, each failure its own.
        assertEquals(6, asked.size());
        offline.clear();
        decorate();
        assertEquals(6, asked.size());
        Field channel = Emotes.class.getDeclaredField("channel");
        channel.setAccessible(true);
        assertEquals(3, ((Map<?, ?>) channel.get(null)).size());
        // A message before the wait went by asks nothing more; one after asks the list again.
        header("shown");
        assertEquals(6, asked.size());
        now[0] += Retry.FIRST_MILLIS;
        decorate();
        Field global = Emotes.class.getDeclaredField("global");
        global.setAccessible(true);
        assertEquals(1, ((Map<?, ?>) global.get(null)).size());
        // Read: nothing is asked again (7TV's list for everyone here isn't JSON: it may be a Wi-Fi's page, asked again).
        now[0] += 100 * Retry.FIRST_MILLIS;
        decorate();
        header("shown");
        assertEquals(1, asked.stream().filter(EmoteSets.FFZ_GLOBAL::equals).count());
        assertEquals(2, asked.stream().filter(EmoteSets.BTTV_GLOBAL::equals).count());
        assertEquals(1, asked.stream().filter((EmoteSets.BTTV_CHANNEL + COHH)::equals).count());
    }

    @Test
    public void aListThatFailsAgainLeavesTheOthersReadAndAskedOnce() throws ReflectiveOperationException {
        // 7TV's and BetterTTV's channel emotes came, FrankerFaceZ's didn't: asking again during a dropout emptied
        // all three, and asked all three again (QA 1.1.0, Q13b).
        Retry.clock = () -> now[0];
        offline.add(EmoteSets.FFZ_CHANNEL + COHH);
        header("shown");
        Field channel = Emotes.class.getDeclaredField("channel");
        channel.setAccessible(true);
        assertEquals(2, ((Map<?, ?>) channel.get(null)).size());
        now[0] += 2 * Retry.FIRST_MILLIS;
        decorate();
        assertEquals(2, ((Map<?, ?>) channel.get(null)).size());
        assertEquals(1, asked.stream().filter((EmoteSets.SEVENTV_CHANNEL + COHH)::equals).count());
        assertEquals(2, asked.stream().filter((EmoteSets.FFZ_CHANNEL + COHH)::equals).count());
        offline.clear();
        now[0] += 4 * Retry.FIRST_MILLIS;
        decorate();
        assertEquals(3, ((Map<?, ?>) channel.get(null)).size());
    }

    @Test
    public void onceEveryListIsReadAMessageAsksNothing() throws ReflectiveOperationException {
        // Every message went through each list's check, all of them read long ago (QA 1.1.0, Q13d).
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetchText(anyString())).thenThrow(new Retry.Refused("answered 404"));
            Emotes.watching(COHH);
            Emotes.again();
            emotes.verify(() -> Emotes.watching(anyLong()), times(1));
            // A list not read yet: the next message asks again.
            set("channelRead", new Object[3][]);
            Emotes.again();
            emotes.verify(() -> Emotes.watching(anyLong()), times(2));
        }
    }

    @Test
    public void aReadWaitingWhenTheChannelChangesOrTheSwitchGoesOffIsDropped() throws ReflectiveOperationException {
        java.util.List<Runnable> work = new ArrayList<>();
        Emotes.LISTS.io = work::add;
        header("shown");
        assertEquals(6, work.size());
        // Another channel opens before their turn: the first channel's are not read.
        Emotes.watching(42);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetchText(anyString())).thenAnswer(call -> answer(call.getArgument(0)));
            for (int i = 0; i < 6; i++) work.remove(0).run();
            assertTrue(asked.stream().noneMatch(url -> url.endsWith(String.valueOf(COHH))));
            // Switched off: nothing waiting is read.
            switches(false);
            while (!work.isEmpty()) work.remove(0).run();
            assertTrue(asked.stream().noneMatch(url -> url.endsWith("42")));
        }
    }

    /** A message's text goes through the chat's emotes, with the services answering as [answer]. */
    private void decorate() {
        TextView view = mock(TextView.class);
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetchText(anyString())).thenAnswer(call -> answer(call.getArgument(0)));
            Emotes.decorate(view, null);
        }
    }

    @Test
    public void eachServiceKeepsItsEmotesByNameAndTheMergedLookupPrefers7tvThenFfz() throws Exception {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetchText("b")).thenReturn("[{\"id\":\"1\",\"code\":\"same\"},{\"id\":\"2\",\"code\":\"b\"},"
                    + "{\"id\":\"3\",\"code\":\"B\"},{\"id\":\"4\",\"code\":\"a\"}]");
            emotes.when(() -> Emotes.fetchText("f")).thenReturn("{\"sets\":{\"1\":{\"emoticons\":[{\"name\":\"same\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com/emote/9/1\"}}]}}}");
            Map<String, String> bttv = Emotes.list(1, "b", new HashSet<>());
            Map<String, String> ffz = Emotes.list(2, "f", new HashSet<>());
            assertEquals(Arrays.asList("a", "B", "b", "same"), new ArrayList<>(bttv.keySet()));
            assertEquals("https://cdn.frankerfacez.com/emote/9/1", Emotes.merged(Arrays.asList(Collections.emptyMap(), bttv, ffz)).get("same"));
            Map<String, String> seventv = Collections.singletonMap("same", "7tv");
            assertEquals("7tv", Emotes.merged(Arrays.asList(seventv, bttv, ffz)).get("same"));
        }
    }

    @Test
    public void aServiceThatFailsAddsNothingAndTheOthersStillCount() throws ReflectiveOperationException {
        // A channel BetterTTV doesn't know (404): its list is empty for good, the others count.
        header("shown");
        Field channel = Emotes.class.getDeclaredField("channel");
        channel.setAccessible(true);
        assertEquals(3, ((Map<?, ?>) channel.get(null)).size());
        assertTrue(Emotes.globalSets.get(2).isEmpty());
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
    public void workOffTheMainThreadThatFailsTurnsTheFeatureOff() {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetchText(anyString())).thenThrow(new IllegalStateException("a bad answer"));
            Emotes.watching(-1);
        }
        assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
    }

    @Test
    public void emotesFollowTheChatsEmoteSize() throws ReflectiveOperationException {
        set("global", Collections.singletonMap("KEKW", "global-kekw"));
        TextView view = mock(TextView.class);
        when(view.getTextSize()).thenReturn(20f);
        List<Object> heights = new ArrayList<>();
        Field patched = ChatLook.class.getDeclaredField("patched");
        patched.setAccessible(true);
        try (MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class);
             MockedConstruction<EmoteDrawable> emotes = mockConstruction(EmoteDrawable.class,
                     (emote, context) -> heights.add(context.arguments().get(1)))) {
            patched.set(null, Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.image_size\":[]},\"skipped\":{}}"));
            Emotes.decorate(view, "KEKW");
            Switches.set(Features.CHAT_IMAGE_SIZE, true);
            Emotes.decorate(view, "KEKW");
            Switches.choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "larger");
            Emotes.decorate(view, "KEKW");
            // A Twitch the sizes could not be patched into draws them as Twitch's, whatever the switch says.
            patched.set(null, Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{},\"skipped\":{\"chat.image_size\":\"changed\"}}"));
            Emotes.decorate(view, "KEKW");
        } finally {
            Switches.reset();
            patched.set(null, null);
        }
        assertEquals(Arrays.asList(32, 32, 51, 32), heights);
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

    /** A chat message's view whose app has Twitch's Animated Emotes [on], or never set when null. */
    private static TextView chatView(Boolean on) {
        TextView view = mock(TextView.class);
        when(view.getTextSize()).thenReturn(20f);
        Context context = mock(Context.class);
        SharedPreferences settings = mock(SharedPreferences.class);
        when(view.getContext()).thenReturn(context);
        when(context.getSharedPreferences(Emotes.TWITCH_CHAT_SETTINGS, Context.MODE_PRIVATE)).thenReturn(settings);
        when(settings.getBoolean(Emotes.TWITCH_ANIMATED_EMOTES, true)).thenReturn(on == null || on);
        return view;
    }

    @Test
    public void emotesMoveInTheChatAsTwitchsAnimatedEmotesSaysAnd7tvGivesItsMovingImageThen() throws ReflectiveOperationException {
        set("global", Collections.singletonMap("PETPET", "https://cdn.7tv.app/emote/7/2x_static.webp"));
        List<List<Object>> made = new ArrayList<>();
        try (MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class);
             MockedConstruction<EmoteDrawable> emotes = mockConstruction(EmoteDrawable.class,
                     (emote, context) -> made.add(new ArrayList<>(context.arguments())))) {
            Emotes.decorate(chatView(null), "PETPET");
            Emotes.decorate(chatView(false), "PETPET");
        }
        assertEquals("https://cdn.7tv.app/emote/7/2x.webp", made.get(0).get(0));
        assertEquals(true, made.get(0).get(3));
        assertEquals("https://cdn.7tv.app/emote/7/2x_static.webp", made.get(1).get(0));
        assertEquals(false, made.get(1).get(3));
        // A view whose settings can't be read (no app yet) moves them, as Twitch does by default.
        assertTrue(Emotes.moving(mock(TextView.class)));
    }

    @Test
    public void aZeroWidthEmoteGoesOverTheEmoteRightBeforeItAndStandsAloneElsewhere() throws ReflectiveOperationException {
        Map<String, String> everyone = new HashMap<>();
        everyone.put("Wave", "global-wave");
        everyone.put("Hat", "global-hat");
        set("global", everyone);
        set("globalOverlays", Collections.singleton("Hat"));
        try (MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class);
             MockedConstruction<EmoteDrawable> emotes = mockConstruction(EmoteDrawable.class);
             MockedConstruction<Overlay> overlays = mockConstruction(Overlay.class)) {
            // Two hats over one wave, a word, then a hat with no emote before it.
            Emotes.decorate(chatView(true), "Wave Hat  Hat x Hat");
            SpannableStringBuilder out = built.constructed().get(0);
            verify(out).setSpan(any(ImageSpan.class), eq(0), eq(4), eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE));
            verify(out).setSpan(any(Overlay.class), eq(4), eq(8), eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE));
            verify(out).setSpan(any(Overlay.class), eq(4), eq(13), eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE));
            verify(out).setSpan(any(ImageSpan.class), eq(16), eq(19), eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE));
            assertEquals(2, overlays.constructed().size());
        }
    }

    @Test
    public void aZeroWidthEmoteGoesOverTwitchsOwnEmoteToo() throws ReflectiveOperationException {
        set("global", Collections.singletonMap("Hat", "global-hat"));
        set("globalOverlays", Collections.singleton("Hat"));
        String words = "Kappa Hat";
        ReplacementSpan kappa = mock(ReplacementSpan.class);
        Spanned text = mock(Spanned.class);
        when(text.length()).thenReturn(words.length());
        when(text.charAt(anyInt())).thenAnswer(call -> words.charAt(call.getArgument(0)));
        when(text.subSequence(anyInt(), anyInt())).thenAnswer(call -> words.substring(call.getArgument(0), call.getArgument(1)));
        when(text.getSpans(0, 5, ReplacementSpan.class)).thenReturn(new ReplacementSpan[] {kappa});
        when(text.getSpans(6, 9, ReplacementSpan.class)).thenReturn(new ReplacementSpan[0]);
        when(text.getSpanStart(kappa)).thenReturn(0);
        when(text.getSpanEnd(kappa)).thenReturn(5);
        List<List<Object>> made = new ArrayList<>();
        try (MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class);
             MockedConstruction<EmoteDrawable> emotes = mockConstruction(EmoteDrawable.class);
             MockedConstruction<Overlay> overlays = mockConstruction(Overlay.class,
                     (overlay, context) -> made.add(new ArrayList<>(context.arguments())))) {
            Emotes.decorate(chatView(true), text);
            verify(built.constructed().get(0)).setSpan(any(Overlay.class), eq(5), eq(9), eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE));
        }
        assertSame(kappa, made.get(0).get(1));
        assertEquals(Arrays.asList(0, 5), made.get(0).subList(2, 4));
    }

    @Test
    public void aCodeIsZeroWidthAsTheChannelsOwnOrTheGlobalEmoteItIs() throws ReflectiveOperationException {
        set("globalOverlays", Collections.singleton("Hat"));
        assertTrue(Emotes.overlay("Hat"));
        // The channel's own "Hat" is an ordinary emote, and it is the one shown.
        set("channel", Collections.singletonMap("Hat", "own-hat"));
        assertFalse(Emotes.overlay("Hat"));
        set("channelOverlays", Collections.singleton("Hat"));
        assertTrue(Emotes.overlay("Hat"));
        assertFalse(Emotes.overlay("Wave"));
    }

    @Test
    public void loadingNotes7tvsZeroWidthEmotes() throws Exception {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS)) {
            emotes.when(() -> Emotes.fetchText("s")).thenReturn("{\"emotes\":[{\"name\":\"RainTime\",\"flags\":1,"
                    + "\"data\":{\"host\":{\"url\":\"//cdn.7tv.app/emote/1\"}}}]}");
            java.util.Set<String> overlays = new HashSet<>();
            assertEquals(1, Emotes.list(0, "s", overlays).size());
            assertEquals(Collections.singleton("RainTime"), overlays);
        }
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
        assertNull(Emotes.drawnOver("Kappa", 0, 5));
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
                "HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n",
                "HTTP/1.1 503 Service Unavailable\r\nContent-Length: 0\r\nConnection: close\r\n\r\n")) {
            String base = "http://127.0.0.1:" + server.getLocalPort();
            assertEquals(body, Emotes.fetchText(base + "/ok"));
            try {
                Emotes.fetch(base + "/gone");
                throw new AssertionError("a 404 was taken");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().endsWith("answered 404"));
                assertTrue("a 404 is answered for good", expected instanceof Retry.Refused);
            }
            // A busy server may answer later (QA 1.1.0, Q13c).
            try {
                Emotes.fetch(base + "/busy");
                throw new AssertionError("a 503 was taken");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().endsWith("answered 503"));
                assertTrue("a 503 is asked again", Retry.again(expected));
            }
        }
    }

    @Test
    public void anAnswerTricklingInPastItsTimeIsAFailure() throws Exception {
        // Each piece came within the read timeout, holding one of the two threads for ever (QA 1.1.0, Q7a-3, Q13c).
        long before = Emotes.totalMillis;
        Emotes.totalMillis = 300;
        try (Served trickle = Served.trickling(40, 50)) {
            try {
                Emotes.fetch(trickle.at("/slow"));
                throw new AssertionError("an answer trickling past its time was taken");
            } catch (IOException expected) {
                assertTrue(expected.getMessage(), expected.getMessage().endsWith("answered slower than 300 ms"));
            }
        } finally {
            Emotes.totalMillis = before;
        }
    }

    @Test
    public void anAnswerLargerThanTheMostIsRefused() throws IOException {
        StringBuilder body = new StringBuilder(Emotes.MOST + 1);
        for (int i = 0; i <= Emotes.MOST; i++) body.append('a');
        try (ServerSocket server = serve("HTTP/1.1 200 OK\r\nContent-Length: " + body.length() + "\r\nConnection: close\r\n\r\n" + body)) {
            Emotes.fetch("http://127.0.0.1:" + server.getLocalPort() + "/huge");
            throw new AssertionError("a huge answer was taken");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().endsWith("answered more than " + Emotes.MOST + " bytes"));
            assertTrue("too big is answered for good", expected instanceof Retry.Refused);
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
