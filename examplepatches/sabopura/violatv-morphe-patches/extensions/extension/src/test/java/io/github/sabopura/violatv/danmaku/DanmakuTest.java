package io.github.sabopura.violatv.danmaku;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOverlay;

import java.lang.reflect.Field;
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

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.emotes.Emotes;

/**
 * Live messages fly over the player once the chat takes them, and a video's replayed comments as the replay shows
 * them; emotes fly as images once those are here; hidden ones don't fly; the layer leaves with the player.
 */
public class DanmakuTest {
    /** A live message as Twitch keeps it: its sender and tokens. */
    private static final class Message {
        final String user;
        final List<String> tokens;

        Message(String user, String... tokens) {
            this.user = user;
            this.tokens = Arrays.asList(tokens);
        }
    }

    /** A Twitch emote of a replayed comment: its id and where it starts. */
    private static final class Emote {
        final String id;
        final int start;

        Emote(String id, int start) {
            this.id = id;
            this.start = start;
        }
    }

    /** A replayed comment as Twitch keeps it: its commenter, body, second and Twitch emotes. */
    private static final class Comment {
        final String user;
        final String body;
        final int second;
        final ArrayList<Emote> emotes;

        Comment(String user, String body, int second, Emote... emotes) {
            this.user = user;
            this.body = body;
            this.second = second;
            this.emotes = new ArrayList<>(Arrays.asList(emotes));
        }
    }

    private final View player = mock(View.class);
    private final ViewGroup container = mock(ViewGroup.class);
    /** The view that holds the video, and its overlay the layer draws in. */
    private final View video = mock(View.class);
    private final ViewOverlay overlay = mock(ViewOverlay.class);
    private final List<String> taken = new ArrayList<>();
    private boolean attached = true;
    private long now = 100_000;

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.DANMAKU_CHAT] = true;
        switches(values);
        Field chosen = Settings.class.getDeclaredField("chosen");
        chosen.setAccessible(true);
        chosen.set(null, Features.CHOICE_DEFAULT.clone());
        Field lists = Settings.class.getDeclaredField("lists");
        lists.setAccessible(true);
        lists.set(null, new String[Features.LIST_COUNT][0]);
        Fields.write(Layer.class, "hostIds", null);
        Fields.write(Danmaku.class, "current", null);
        Fields.write(Danmaku.class, "lastReplayed", Long.MIN_VALUE / 2);
        Fields.write(Emotes.class, "global", Collections.emptyMap());
        Fields.write(Emotes.class, "channel", Collections.emptyMap());
        ((Map<?, ?>) Fields.read(Images.class, "KEPT")).clear();
        ((java.util.Set<?>) Fields.read(Images.class, "ASKED")).clear();
        Fields.write(Images.class, "bytes", 0L);
        Fields.write(Images.class, "io", (java.util.concurrent.Executor) work -> { });
    }

    @Before
    public void views() {
        when(player.getParent()).thenReturn(container);
        when(player.isAttachedToWindow()).thenAnswer(call -> attached);
        when(video.getWidth()).thenReturn(1000);
        when(video.getHeight()).thenReturn(500);
        Resources resources = mock(Resources.class);
        when(resources.getIdentifier(eq("playback_view_container"), eq("id"), any())).thenReturn(7);
        when(resources.getIdentifier(eq("player_pane"), eq("id"), any())).thenReturn(8);
        Context context = mock(Context.class);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(player.getContext()).thenReturn(context);
        when(container.findViewById(7)).thenReturn(video);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.scaledDensity = 2f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(player.getResources()).thenReturn(resources);
        when(video.getOverlay()).thenReturn(overlay);
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private static void turn(int feature, boolean on) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        ((boolean[]) enabled.get(null))[feature] = on;
    }

    @SuppressWarnings("unchecked")
    private static List<Layer.Flight> flights(Layer layer) throws ReflectiveOperationException {
        Field flights = Layer.class.getDeclaredField("flights");
        flights.setAccessible(true);
        return (List<Layer.Flight>) flights.get(layer);
    }

    private Layer current() {
        return (Layer) Fields.read(Danmaku.class, "current");
    }

    /** Hands the chat [messages] with the bridges reading [Message]; anything else is not a live message. */
    private void deliver(Object... messages) {
        try (MockedStatic<Danmaku> danmaku = mockStatic(Danmaku.class, CALLS_REAL_METHODS);
             MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenAnswer(call -> now);
            danmaku.when(() -> Danmaku.give(any(), any())).thenAnswer(call -> taken.add(String.valueOf((Object) call.getArgument(1))));
            danmaku.when(() -> Danmaku.tokens(any())).thenAnswer(call -> {
                Object message = call.getArgument(0);
                if (!(message instanceof Message)) throw new ClassCastException("a batch");
                return ((Message) message).tokens;
            });
            danmaku.when(() -> Danmaku.sender(any())).thenAnswer(call -> ((Message) call.getArgument(0)).user == null ? null : call.getArgument(0));
            danmaku.when(() -> Danmaku.username(any())).thenAnswer(call -> ((Message) call.getArgument(0)).user);
            danmaku.when(() -> Danmaku.displayName(any())).thenAnswer(call -> ((Message) call.getArgument(0)).user);
            for (Object message : messages) Danmaku.deliver("chat", message);
        }
    }

    /** The replay shows [comments] at the clock's time, with the bridges reading [Comment]; returns the rows Twitch makes. */
    private ArrayList<Object> replay(Object... comments) {
        try (MockedStatic<Danmaku> danmaku = mockStatic(Danmaku.class, CALLS_REAL_METHODS);
             MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenAnswer(call -> now);
            danmaku.when(() -> Danmaku.shown(any(), any())).thenAnswer(call -> new ArrayList<>((List<?>) call.getArgument(1)));
            danmaku.when(() -> Danmaku.offsetOf(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).second);
            danmaku.when(() -> Danmaku.commentMessage(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).body == null ? null : call.getArgument(0));
            danmaku.when(() -> Danmaku.commentBody(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).body);
            danmaku.when(() -> Danmaku.commentEmotes(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).emotes);
            danmaku.when(() -> Danmaku.commenter(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).user == null ? null : call.getArgument(0));
            danmaku.when(() -> Danmaku.commenterName(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).user);
            danmaku.when(() -> Danmaku.commenterDisplayName(any())).thenAnswer(call -> ((Comment) call.getArgument(0)).user);
            danmaku.when(() -> Danmaku.emoteId(any())).thenAnswer(call -> ((Emote) call.getArgument(0)).id);
            danmaku.when(() -> Danmaku.emoteStart(any())).thenAnswer(call -> ((Emote) call.getArgument(0)).start);
            return Danmaku.replay("rows", Arrays.asList(comments));
        }
    }

    @Test
    public void liveMessagesFlyOverThePlayerAfterTheChatTakesThem() throws ReflectiveOperationException {
        // Before a player is on screen, the chat still takes messages and nothing flies.
        deliver(new Message("a", "TextToken(text=early)"));
        assertEquals(1, taken.size());
        Danmaku.player(player, container);
        deliver(new Message("a", "TextToken(text=hello )", "EmoteToken(id=25, text=Kappa)"), "a batch", new Message(null, "BitsToken(amount=5)"));
        assertEquals(4, taken.size());
        verify(overlay).add(any(Layer.class));
        verify(player).postOnAnimation(any(Layer.class));
        Layer.Flight flight = flights(current()).get(0);
        assertEquals(Arrays.asList("hello ", "Kappa"), Arrays.asList(flight.texts));
        Line line = Danmaku.lineOf(Arrays.asList("TextToken(text=hello )", "EmoteToken(id=25, text=Kappa)"));
        assertEquals(Arrays.asList(null, "https://static-cdn.jtvnw.net/emoticons/v2/25/default/dark/2.0"), line.urls);
        assertEquals("hello Kappa", line.plain());
        assertEquals("", Danmaku.lineOf(null).plain());
        assertEquals("", Danmaku.lineOf(Collections.singletonList("Odd)(text=")).plain());
    }

    @Test
    public void aNewPlayerTakesTheLayerAndTheOldOneLeaves() {
        Danmaku.player(player, container);
        Layer first = current();
        deliver(new Message("a", "TextToken(text=hi)"));
        Danmaku.player(player, container);
        assertTrue(current() != first);
        verify(overlay).remove(first);
        // A player that leaves takes its layer along; a layer that fails to leave turns danmaku off.
        Danmaku.left(current());
        assertNull(current());
        doThrow(new IllegalStateException("gone")).when(overlay).remove(any());
        Danmaku.player(player, container);
        deliver(new Message("a", "TextToken(text=hi)"));
        Danmaku.player(player, container);
        assertTrue(Guard.failed(Features.DANMAKU_CHAT));
    }

    @Test
    public void hiddenMessagesDontFlyAndHighlightedOnesFlyPurple() throws ReflectiveOperationException {
        Field lists = Settings.class.getDeclaredField("lists");
        lists.setAccessible(true);
        String[][] values = new String[Features.LIST_COUNT][0];
        values[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS] = new String[] {"spoiler"};
        values[Features.LIST_CHAT_FILTERS_HIGHLIGHT_WORDS] = new String[] {"gg"};
        lists.set(null, values);
        Danmaku.player(player, container);
        deliver(new Message("a", "TextToken(text=a spoiler)"));
        verify(overlay, never()).add(any(android.graphics.drawable.Drawable.class));
        deliver(new Message("a", "TextToken(text=gg)"));
        verify(overlay).add(any(Layer.class));
        assertEquals(Layer.PURPLE, flights(current()).get(0).color);
    }

    @Test
    public void replayedCommentsFlyAsTheReplayShowsThemButNotWhileItCatchesUp() throws ReflectiveOperationException {
        // Nothing flies before a player is on screen, and Twitch still gets its rows.
        Comment early = new Comment("a", "early", 5);
        assertEquals(Collections.singletonList(early), replay(early));
        Danmaku.player(player, container);
        now += 1000;
        replay(new Comment("a", "hi Kappa", 10, new Emote("25", 3)), new Comment("b", "late", 7), new Comment("c", null, 10),
                new Comment(null, "anonymous", 9));
        List<Layer.Flight> flying = flights(current());
        assertEquals(2, flying.size());
        assertEquals(Arrays.asList("hi ", "Kappa"), Arrays.asList(flying.get(0).texts));
        assertEquals(Collections.singletonList("anonymous"), Arrays.asList(flying.get(1).texts));
        // The replay catching up after a seek hands seconds over at once: they don't fly.
        now += 100;
        replay(new Comment("a", "catching up", 11));
        assertEquals(2, flying.size());
        now += 1000;
        replay(new Comment("a", "playing", 12));
        assertEquals(3, flying.size());
        Danmaku.replayed(null, now + 1000);
        assertEquals(3, flying.size());
    }

    @Test
    public void aReplayThatFailsGetsItsRowsAndTurnsDanmakuOff() throws ReflectiveOperationException {
        Danmaku.player(player, container);
        List<String> tries = new ArrayList<>();
        try (MockedStatic<Danmaku> danmaku = mockStatic(Danmaku.class, CALLS_REAL_METHODS)) {
            danmaku.when(() -> Danmaku.shown(any(), any())).thenAnswer(call -> {
                tries.add("shown");
                if (tries.size() == 1) throw new IllegalStateException("busy");
                return new ArrayList<>();
            });
            assertTrue(Danmaku.replay("rows", Collections.emptyList()).isEmpty());
        }
        assertEquals(2, tries.size());
        assertTrue(Guard.failed(Features.DANMAKU_CHAT));
        // Off, comments still become rows and nothing flies.
        replay(new Comment("a", "hi", 1));
        assertTrue(flights(current()).isEmpty());
    }

    @Test
    public void aCommentsTwitchEmotesAreTheWordsWhereTheyStart() {
        Emote kappa = new Emote("25", 5), lul = new Emote("425618", 11), past = new Emote("1", 99), none = new Emote(null, 0),
                before = new Emote("2", -1);
        try (MockedStatic<Danmaku> danmaku = mockStatic(Danmaku.class, CALLS_REAL_METHODS)) {
            danmaku.when(() -> Danmaku.emoteId(any())).thenAnswer(call -> ((Emote) call.getArgument(0)).id);
            danmaku.when(() -> Danmaku.emoteStart(any())).thenAnswer(call -> ((Emote) call.getArgument(0)).start);
            // Twitch counts characters by code point (the emoji before LUL is one); a start inside a word still names the word.
            Map<String, String> found = Danmaku.twitchEmotes("hi Kappa 😀 LUL", Arrays.asList(kappa, lul, past, none, before));
            Map<String, String> wanted = new HashMap<>();
            wanted.put("Kappa", "https://static-cdn.jtvnw.net/emoticons/v2/25/default/dark/2.0");
            wanted.put("LUL", "https://static-cdn.jtvnw.net/emoticons/v2/425618/default/dark/2.0");
            assertEquals(wanted, found);
            assertTrue(Danmaku.twitchEmotes(" ", Collections.singletonList(new Emote("3", 0))).isEmpty());
        }
        assertTrue(Danmaku.twitchEmotes("hi", null).isEmpty());
    }

    @Test
    public void emotesFlyAsImagesOnceTheyAreHereAndAsTheirNamesBefore() throws ReflectiveOperationException {
        String kappa = String.format(Line.TWITCH, "25");
        Bitmap wide = mock(Bitmap.class);
        when(wide.getWidth()).thenReturn(56);
        when(wide.getHeight()).thenReturn(28);
        Images.keep(kappa, wide);
        Bitmap empty = mock(Bitmap.class);
        Images.keep("https://cdn.7tv.app/emote/8/2x.webp", empty);
        Fields.write(Emotes.class, "global", Collections.singletonMap("Wave", "https://cdn.7tv.app/emote/8/2x.webp"));
        Danmaku.player(player, container);
        deliver(new Message("a", "TextToken(text=hi Wave )", "EmoteToken(id=25, text=Kappa)", "EmoteToken(id=26, text=LUL)"));
        Layer.Flight flight = flights(current()).get(0);
        assertEquals(Arrays.asList("hi ", "Wave", " ", "Kappa", "LUL"), Arrays.asList(flight.texts));
        assertSame(wide, flight.images[3]);
        assertNull("an image without a size flies as its name", flight.images[1]);
        assertNull("an image not here yet flies as its name", flight.images[4]);
        // As tall as the text (18sp at 2x is 36px): 1.2 times that, twice as wide as it is tall.
        assertEquals(36 * 1.2f * 2, flight.widths[3], 0.01f);
        assertEquals(flight.lefts[3] + flight.widths[3], flight.lefts[4], 0.01f);
        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenReturn(now);
            Canvas canvas = mock(Canvas.class);
            current().draw(canvas);
            verify(canvas).drawBitmap(eq(wide), isNull(), any(RectF.class), any(Paint.class));
            verify(canvas, times(2)).drawText(eq("LUL"), anyFloat(), anyFloat(), any());
        }
        // Shown as text, Twitch's emotes fly as their names too.
        turn(Features.CHAT_EMOTES_AS_TEXT, true);
        Line text = Danmaku.lineOf(Collections.singletonList("EmoteToken(id=25, text=Kappa)"));
        assertEquals(Collections.singletonList(null), text.urls);
        assertEquals("Kappa", text.plain());
    }

    @Test
    public void theLayerMovesMessagesOnAndLeavesWithThePlayer() throws ReflectiveOperationException {
        Layer layer = new Layer(player, container);
        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenReturn(1000L);
            layer.add(words("first"), false);
            layer.add(words("second"), true);
            Canvas canvas = mock(Canvas.class);
            layer.draw(canvas);
            verify(canvas, times(2)).drawText(eq("first"), anyFloat(), anyFloat(), any());
            layer.run();
            verify(player, atLeastOnce()).postOnAnimation(layer);
            clock.when(SystemClock::uptimeMillis).thenReturn(1000L + 6000L);
            layer.run();
            Canvas later = mock(Canvas.class);
            layer.draw(later);
            verify(later, never()).drawText(anyString(), anyFloat(), anyFloat(), any());
            layer.add(words("third"), false);
            attached = false;
            layer.run();
            verify(overlay).remove(layer);
            layer.add(words("gone"), false);
        }
        assertEquals(1, Layer.laneCount(10, 20f, 1f));
        assertEquals(0, Layer.laneCount(500, 0f, 1f));
        assertEquals(-1, Layer.freeLane(new long[] {5}, 1));
        assertEquals(1000f, Layer.x(1000, 100f, 0, 6000), 0.01f);
        assertEquals(-100f, Layer.x(1000, 100f, 9000, 6000), 0.01f);
        assertEquals(8000, Layer.duration("slow"));
        assertEquals(4000, Layer.duration("fast"));
        assertEquals(14f, Layer.size("small"), 0f);
        assertEquals(22f, Layer.size("large"), 0f);
        assertEquals(128, Layer.opacity("50"));
        assertEquals(191, Layer.opacity("75"));
        assertEquals(1 / 3f, Layer.area("top"), 0.001f);
        assertEquals(0.5f, Layer.area("half"), 0.001f);
        layer.setAlpha(0);
        layer.setColorFilter(null);
        assertEquals(android.graphics.PixelFormat.TRANSLUCENT, layer.getOpacity());
    }

    private static Line words(String text) {
        Line line = new Line(true);
        line.text(text);
        return line.done();
    }

    @Test
    public void everyLaneBusyDropsTheMessage() throws ReflectiveOperationException {
        Layer layer = new Layer(player, container);
        when(video.getHeight()).thenReturn(10);
        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenReturn(1000L);
            layer.add(words("first"), false);
            layer.add(words("second"), false);
        }
        assertEquals(1, flights(layer).size());
    }

    @Test
    public void theLayerDrawsOnTheVideosViewSoTwitchsMenusStayAbove() {
        Layer layer = new Layer(player, container);
        // No video's view yet: the message is dropped and nothing is added anywhere.
        when(container.findViewById(7)).thenReturn(null);
        layer.add(words("early"), false);
        verify(container, never()).getOverlay();
        verify(overlay, never()).add(any(android.graphics.drawable.Drawable.class));
        // Twitch made the video's view again for a new stream: the layer moves to the new one.
        when(container.findViewById(7)).thenReturn(video);
        layer.add(words("first"), false);
        verify(overlay).add(layer);
        View again = mock(View.class);
        ViewOverlay second = mock(ViewOverlay.class);
        when(again.getOverlay()).thenReturn(second);
        when(container.findViewById(7)).thenReturn(again);
        layer.add(words("second"), false);
        verify(overlay).remove(layer);
        verify(second).add(layer);
        // Without the closest view, the player's pane takes the layer; with neither, the run stops.
        View pane = mock(View.class);
        when(pane.getOverlay()).thenReturn(mock(ViewOverlay.class));
        when(container.findViewById(7)).thenReturn(null);
        when(container.findViewById(8)).thenReturn(pane);
        layer.add(words("third"), false);
        verify(second).remove(layer);
        when(container.findViewById(8)).thenReturn(null);
        layer.run();
        verify(container, never()).getOverlay();
    }

    @Test
    public void thePlayersButtonTurnsDanmakuOnAndOffAtOnce() throws ReflectiveOperationException {
        android.content.SharedPreferences stored = mock(android.content.SharedPreferences.class);
        android.content.SharedPreferences.Editor editor = mock(android.content.SharedPreferences.Editor.class);
        when(stored.edit()).thenReturn(editor);
        when(editor.putBoolean(anyString(), org.mockito.ArgumentMatchers.anyBoolean())).thenReturn(editor);
        Object before = Fields.read(Settings.class, "preferences");
        Fields.write(Settings.class, "preferences", stored);
        try {
            Context context = mock(Context.class);
            // Before any player: only the switch.
            Danmaku.turn(context, false);
            assertTrue(!Danmaku.on());
            Danmaku.player(player, container);
            Danmaku.turn(context, true);
            assertTrue(Danmaku.on());
            deliver(new Message("a", "TextToken(text=hi)"));
            assertEquals(1, flights(current()).size());
            // Off: what is in flight leaves the player at once, and the layer stays for later.
            Danmaku.turn(context, false);
            assertTrue(flights(current()).isEmpty());
            deliver(new Message("a", "TextToken(text=hi again)"));
            assertTrue(flights(current()).isEmpty());
            verify(editor).putBoolean(Features.KEYS[Features.DANMAKU_CHAT], true);
            verify(editor, times(2)).putBoolean(Features.KEYS[Features.DANMAKU_CHAT], false);
        } finally {
            Fields.write(Settings.class, "preferences", before);
        }
    }

    @Test
    public void offOrAfterAFailureNothingFliesAndTheChatStillTakesEveryMessage() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.DANMAKU_CHAT] = false;
        switches(values);
        // Off, the layer is laid all the same (so turning danmaku on works at once), and nothing flies.
        Danmaku.player(player, container);
        assertTrue(current() != null);
        deliver(new Message("a", "TextToken(text=hi)"));
        assertEquals(1, taken.size());
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.DANMAKU_CHAT));
        Danmaku.player(player, container);
        deliver(new Message("a", "TextToken(text=hi)"));
        assertEquals(2, taken.size());
        verify(overlay, never()).add(any(android.graphics.drawable.Drawable.class));
        assertTrue(Guard.failed(Features.DANMAKU_CHAT));
        // A chat that fails to take a message is handed it again.
        List<String> tries = new ArrayList<>();
        try (MockedStatic<Danmaku> danmaku = mockStatic(Danmaku.class, CALLS_REAL_METHODS)) {
            danmaku.when(() -> Danmaku.give(any(), any())).thenAnswer(call -> {
                tries.add("give");
                if (tries.size() == 1) throw new IllegalStateException("busy");
                return null;
            });
            Danmaku.deliver("chat", "x");
        }
        assertEquals(2, tries.size());
    }

    @Test
    public void theBridgesReadNothingUntilThePatchFillsThem() {
        Danmaku.give("chat", "message");
        assertNull(Danmaku.tokens("message"));
        assertNull(Danmaku.sender("message"));
        assertNull(Danmaku.username("sender"));
        assertNull(Danmaku.displayName("sender"));
        assertNull(Danmaku.shown("rows", Collections.emptyList()));
        assertEquals(0, Danmaku.offsetOf("comment"));
        assertNull(Danmaku.commenter("comment"));
        assertNull(Danmaku.commentMessage("comment"));
        assertNull(Danmaku.commentBody("message"));
        assertNull(Danmaku.commentEmotes("message"));
        assertNull(Danmaku.commenterName("commenter"));
        assertNull(Danmaku.commenterDisplayName("commenter"));
        assertNull(Danmaku.emoteId("emote"));
        assertEquals(-1, Danmaku.emoteStart("emote"));
    }
}
