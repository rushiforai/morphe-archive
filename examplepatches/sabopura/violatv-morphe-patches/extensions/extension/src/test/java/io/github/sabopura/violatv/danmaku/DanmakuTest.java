package io.github.sabopura.violatv.danmaku;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
import static org.mockito.Mockito.mockConstruction;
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
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;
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
        /** Its IRC tags, or null (a Twitch whose message the bridge can't read them of). */
        Map<String, String> tags;

        Message(String user, String... tokens) {
            this.user = user;
            this.tokens = Arrays.asList(tokens);
        }

        /** The same message with an ID and when it was sent. */
        Message tagged(String id, long sent) {
            tags = new java.util.HashMap<>();
            tags.put("id", id);
            tags.put("tmi-sent-ts", String.valueOf(sent));
            return this;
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
        final List<Emote> emotes;

        Comment(String user, String body, int second, Emote... emotes) {
            this.user = user;
            this.body = body;
            this.second = second;
            // A List, and not always an ArrayList: 32.1.0 keeps it as a List beside the badges'.
            this.emotes = Collections.unmodifiableList(Arrays.asList(emotes));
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
        Switches.replace(values);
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
        Fields.write(Images.class, "bytes", 0L);
        io.github.sabopura.violatv.core.RetryTest.forget(Images.NETWORK);
        Images.NETWORK.io = work -> { };
        Danmaku.FLOWN.clear();
        io.github.sabopura.violatv.chat.SentClockTest.forget();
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

    private static Object waiting(Layer layer) throws ReflectiveOperationException {
        Field waiting = Layer.class.getDeclaredField("waiting");
        waiting.setAccessible(true);
        return waiting.get(layer);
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
            danmaku.when(() -> Danmaku.tagsOf(any())).thenAnswer(call -> ((Message) call.getArgument(0)).tags);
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
    public void aReplyThreadsOldRepliesDontFlyAndANewReplyFliesOnce() throws ReflectiveOperationException {
        Danmaku.player(player, container);
        long wall = System.currentTimeMillis();
        // The reply thread's screen opens: its replies of ten minutes ago come one by one, as history.
        deliver(new Message("a", "TextToken(text=old reply)").tagged("r1", wall - 600_000), new Message("b", "TextToken(text=older)").tagged("r2", wall - 900_000));
        assertEquals(2, taken.size());
        assertTrue(current() == null || flights(current()).isEmpty());
        // A new reply comes to the chat and to its thread: it flies once.
        deliver(new Message("c", "TextToken(text=new reply)").tagged("r3", wall));
        deliver(new Message("c", "TextToken(text=new reply)").tagged("r3", wall));
        assertEquals(1, flights(current()).size());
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
        // A mention flies as what it says, not with the fields printed after it (QA 1.1.0, R2-50); a link doesn't fly.
        assertEquals("hi @sora", Danmaku.lineOf(Arrays.asList("TextToken(text=hi )",
                "MentionToken(text=@sora, userName=sora, isLocalUser=false)", "UrlToken(url=https://x.y, hidden=false)")).plain());
    }

    @Test
    public void aLookAgainThatFailsStopsDanmakuNotTwitch() {
        View broken = mock(View.class);
        Layer layer = new Layer(broken, container);
        when(broken.isAttachedToWindow()).thenThrow(new IllegalStateException("gone"));
        layer.gone();
        assertTrue(Guard.failed(Features.DANMAKU_CHAT));
    }

    @Test
    public void aClosingScreenLetsTheLayerGoAndAPlayerOffScreenFliesNothing() {
        android.app.Activity screen = mock(android.app.Activity.class);
        when(player.getContext()).thenReturn(screen);
        org.mockito.ArgumentCaptor<View.OnAttachStateChangeListener> watch = org.mockito.ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
        Danmaku.player(player, container);
        verify(player).addOnAttachStateChangeListener(watch.capture());
        assertTrue(Danmaku.flying());
        List<Runnable> later = new ArrayList<>();
        try (MockedStatic<Layer> layers = mockStatic(Layer.class, CALLS_REAL_METHODS)) {
            layers.when(() -> Layer.later(any(), org.mockito.ArgumentMatchers.anyLong())).thenAnswer(call -> later.add(call.getArgument(0)));
            // The player moves to the mini player: off screen it flies nothing (chat.layers keeps the cheers in the rows), and the layer stays.
            attached = false;
            watch.getValue().onViewDetachedFromWindow(player);
            assertFalse(Danmaku.flying());
            assertTrue(current() != null);
            attached = true;
            watch.getValue().onViewAttachedToWindow(player);
            assertTrue(Danmaku.flying());
            later.remove(0).run();
            assertTrue("back on screen by the time it is looked at again: kept", current() != null);
            // Back to Home, Twitch's one main screen staying: not back after a while, the player was closed, and the
            // layer lets it go with its listener (QA 1.1.0, Q13b: it held the player until another stream opened).
            attached = false;
            watch.getValue().onViewDetachedFromWindow(player);
            later.remove(0).run();
            assertTrue(current() == null);
            verify(player).removeOnAttachStateChangeListener(watch.getValue());
        }
        // The look again is the main thread's, later (android.jar's stub of it here runs nothing).
        Layer.later(() -> { }, Layer.GONE_MILLIS);
        // Back pressed: the screen closes, and the layer goes with it at once (not at a next message that never comes).
        Danmaku.player(player, container);
        verify(player, org.mockito.Mockito.times(2)).addOnAttachStateChangeListener(watch.capture());
        when(screen.isFinishing()).thenReturn(true);
        watch.getValue().onViewDetachedFromWindow(player);
        assertTrue(current() == null);
        // A screen that can't be read turns danmaku off.
        Danmaku.player(player, container);
        verify(player, org.mockito.Mockito.times(3)).addOnAttachStateChangeListener(watch.capture());
        when(player.getContext()).thenThrow(new IllegalStateException("gone"));
        watch.getValue().onViewDetachedFromWindow(player);
        assertTrue(Guard.failed(Features.DANMAKU_CHAT));
    }

    @Test
    public void whileChatLayersSplitsTheChatItsTalkDoesNotFly() throws ReflectiveOperationException {
        assertFalse("no player on screen", Danmaku.flying());
        Danmaku.player(player, container);
        assertTrue(Danmaku.flying());
        try (MockedStatic<io.github.sabopura.violatv.chat.Layers> layers = mockStatic(io.github.sabopura.violatv.chat.Layers.class)) {
            layers.when(() -> io.github.sabopura.violatv.chat.Layers.flies(any())).thenReturn(false);
            deliver(new Message("a", "TextToken(text=what build is that)"));
        }
        assertEquals(1, taken.size());
        assertTrue(flights(current()).isEmpty());
        deliver(new Message("a", "TextToken(text=LUL)"));
        assertEquals(1, flights(current()).size());
        // chat.layers' class failing to load stops it alone: the message flies, and danmaku goes on.
        try (MockedStatic<io.github.sabopura.violatv.chat.Layers> layers = mockStatic(io.github.sabopura.violatv.chat.Layers.class)) {
            layers.when(() -> io.github.sabopura.violatv.chat.Layers.flies(any())).thenThrow(new NoClassDefFoundError("refused"));
            deliver(new Message("a", "TextToken(text=again)"));
        }
        assertEquals(2, flights(current()).size());
        assertTrue(Guard.failed(Features.CHAT_LAYERS));
        assertFalse(Guard.failed(Features.DANMAKU_CHAT));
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
        // A word Twitch starred flies as its stars, and a hidden word Twitch starred still keeps its message off
        // (QA 1.1.0, Q6-W1, S23-16).
        deliver(new Message("a", "TextToken(text=oh )", io.github.sabopura.violatv.chat.ChatTextTest.censored("spoiler")));
        assertEquals(1, flights(current()).size());
        deliver(new Message("a", "TextToken(text=oh )", io.github.sabopura.violatv.chat.ChatTextTest.censored("badword")));
        assertEquals(2, flights(current()).size());
        assertEquals("oh *******", String.join("", flights(current()).get(1).texts));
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
        ArrayList<Object> rows = new ArrayList<>(Collections.singletonList(new Comment("a", "hi", 1)));
        IllegalStateException busy = new IllegalStateException("busy");
        try (MockedStatic<Danmaku> danmaku = mockStatic(Danmaku.class, CALLS_REAL_METHODS)) {
            danmaku.when(() -> Danmaku.shown(any(), any())).thenAnswer(call -> {
                tries.add("shown");
                if (tries.size() == 1) throw busy;
                return rows;
            });
            // Twitch's own error goes on to Twitch, its rows made once, and danmaku stays on.
            try {
                Danmaku.replay("rows", Collections.emptyList());
                org.junit.Assert.fail("Twitch's own error is Twitch's");
            } catch (IllegalStateException thrown) {
                assertSame(busy, thrown);
            }
            assertEquals(1, tries.size());
            assertTrue(!Guard.failed(Features.DANMAKU_CHAT));
            // A failure of the flight turns danmaku off, and Twitch gets its rows.
            danmaku.when(() -> Danmaku.offsetOf(any())).thenThrow(new IllegalStateException("a newer Twitch"));
            assertSame(rows, Danmaku.replay("rows", Collections.emptyList()));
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
    public void mixedUnicodeCommentsReuseTheShapedLineOnEveryFrame() {
        Layer layer = new Layer(player, container);
        CustomFonts.EmojiLine mixed = mock(CustomFonts.EmojiLine.class);
        try (MockedStatic<CustomFonts> fonts = mockStatic(CustomFonts.class);
             MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenReturn(1000L);
            fonts.when(() -> CustomFonts.emojiLine(eq("Hello 🔥"), any())).thenReturn(mixed);
            layer.add(words("Hello 🔥"), false);
            Canvas canvas = mock(Canvas.class);
            layer.draw(canvas);
            clock.when(SystemClock::uptimeMillis).thenReturn(1050L);
            layer.draw(canvas);
            fonts.verify(() -> CustomFonts.emojiLine(eq("Hello 🔥"), any()), times(1));
            verify(mixed, times(2)).draw(eq(canvas), anyFloat(), anyFloat(), any(), any());
            verify(canvas, never()).drawText(eq("Hello 🔥"), anyFloat(), anyFloat(), any());
        }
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
        assertEquals(1, Layer.laneCount(10f, 20f, true));
        assertEquals(0, Layer.laneCount(500f, 0f, true));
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

    @Test
    public void theLanesLeaveTheStripsKeptClearOfThePicture() {
        // Nothing kept clear: from the top down to the area of the view, as before.
        assertArrayEquals(new float[] {0f, 500f}, band(1000, 500, "full", "none"), 0.01f);
        assertArrayEquals(new float[] {0f, 250f}, band(1000, 500, "half", "unknown"), 0.01f);
        assertArrayEquals(new float[] {0f, 650f}, band(1600, 1300, "half", "none"), 0.01f);
        // A 16:9 picture that fills the view's height: the top 15% and the bottom 25% of it.
        assertArrayEquals(new float[] {135f, 675f}, band(1600, 900, "full", "both"), 0.01f);
        assertArrayEquals(new float[] {135f, 450f}, band(1600, 900, "half", "top"), 0.01f);
        assertArrayEquals(new float[] {0f, 450f}, band(1600, 900, "half", "bottom"), 0.01f);
        // A picture letterboxed in a taller view (a large screen, the chat beside it): the picture's strips and the
        // area of the picture, not of the view, so a small area still leaves lanes below the top strip.
        assertArrayEquals(new float[] {200f + 135f, 200f + 675f}, band(1600, 1300, "full", "both"), 0.01f);
        assertArrayEquals(new float[] {200f, 200f + 450f}, band(1600, 1300, "half", "bottom"), 0.01f);
        float[] small = band(1600, 1300, "top", "top");
        assertArrayEquals(new float[] {200f + 135f, 200f + 300f}, small, 0.01f);
        assertEquals(6, Layer.laneCount(small[1] - small[0], 20f, false));
        // Never upside down; where not even one lane fits between the strips, none, so they stay clear.
        float[] narrow = band(1600, 900, "top", "both");
        assertEquals(165f, narrow[1] - narrow[0], 0.01f);
        assertEquals(6, Layer.laneCount(narrow[1] - narrow[0], 20f, false));
        assertEquals(0, Layer.laneCount(10f, 20f, false));
        assertTrue(Layer.clears("both"));
        assertFalse(Layer.clears("none"));
        // The layer flies its messages below the top strip.
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_KEEP_CLEAR, "top");
        Layer layer = new Layer(player, container);
        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenReturn(1000L);
            layer.add(words("below"), false);
            Canvas canvas = mock(Canvas.class);
            layer.draw(canvas);
            // 1000 x 500: the 16:9 picture as high as the view (500), its top strip ends at 75, where lane 0 starts (a
            // lane below it, by a text size the JVM's paint reads as 0).
            verify(canvas, times(2)).drawText(eq("below"), anyFloat(), eq(75f), any());
            // The view turns or shrinks while it flies: the band is read again, and a lane no longer in it isn't drawn.
            when(video.getHeight()).thenReturn(1000);
            layer.run();
            Canvas taller = mock(Canvas.class);
            layer.draw(taller);
            // 1000 x 1000: the 562.5 high picture starts at 218.75, its top strip ends 84.4 below.
            verify(taller, times(2)).drawText(eq("below"), anyFloat(), eq(303.125f), any());
            when(video.getHeight()).thenReturn(40);
            layer.run();
            Canvas smaller = mock(Canvas.class);
            layer.draw(smaller);
            verify(smaller, never()).drawText(anyString(), anyFloat(), anyFloat(), any());
        }
    }

    private static float[] band(int width, int height, String area, String clear) {
        float[] out = new float[2];
        Layer.band(width, height, area, clear, out);
        return out;
    }

    private static Line words(String text) {
        Line line = new Line(true);
        line.text(text);
        return line.done();
    }

    @Test
    public void whileThePlayersControlsShowTheMessagesFadeOverThatPlayerOnly() {
        ViewGroup controls = mock(ViewGroup.class);
        when(controls.getParent()).thenReturn(container);
        View button = mock(View.class);
        when(button.getParent()).thenReturn(controls);
        View hidden = mock(View.class);
        when(hidden.getParent()).thenReturn(container);
        View elsewhere = mock(View.class);
        when(elsewhere.getParent()).thenReturn(mock(ViewGroup.class));
        try (MockedConstruction<Paint> paints = mockConstruction(Paint.class);
             MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenAnswer(call -> now);
            // Before any player, the controls change nothing.
            Danmaku.controls(button, true);
            Danmaku.player(player, container);
            Layer layer = current();
            // The layer's paints, made in order: the fill, the outline, the images.
            Paint outline = paints.constructed().get(1);
            layer.add(words("hi"), false);
            layer.draw(mock(Canvas.class));
            verify(outline).setAlpha(255);
            // Another player's controls leave this player's danmaku alone.
            Danmaku.controls(elsewhere, true);
            now += Layer.DIM_MILLIS;
            layer.draw(mock(Canvas.class));
            verify(outline, times(2)).setAlpha(255);
            // This player's controls show: the messages fade to DIMMED over DIM_MILLIS; each frame tells it again,
            // and a hidden second set of controls in the same player, whose button says they don't show, changes nothing.
            Danmaku.controls(button, true);
            now += Layer.DIM_MILLIS / 2;
            Danmaku.controls(button, true);
            Danmaku.controls(hidden, false);
            layer.draw(mock(Canvas.class));
            verify(outline).setAlpha(Math.round(255 * (1 + (Layer.DIMMED - 1) / 2)));
            now += Layer.DIM_MILLIS;
            layer.draw(mock(Canvas.class));
            verify(outline).setAlpha(Math.round(255 * Layer.DIMMED));
            // They go, taken out of the player with their button (which has no parent any more): the messages come
            // back, from where they are.
            when(button.getParent()).thenReturn(null);
            Danmaku.controls(button, false);
            now += Layer.DIM_MILLIS / 2;
            layer.draw(mock(Canvas.class));
            verify(outline, times(2)).setAlpha(Math.round(255 * (1 + (Layer.DIMMED - 1) / 2)));
            now += Layer.DIM_MILLIS;
            layer.draw(mock(Canvas.class));
            verify(outline, times(3)).setAlpha(255);
        }
        assertEquals(1f, Layer.fade(1f, Layer.DIMMED, -5), 0.0001f);
        assertEquals(Layer.DIMMED, Layer.fade(1f, Layer.DIMMED, Layer.DIM_MILLIS * 2), 0.0001f);
        // A failure turns danmaku off; the player and its controls go on.
        when(button.getParent()).thenThrow(new IllegalStateException("gone"));
        Danmaku.controls(button, true);
        assertTrue(Guard.failed(Features.DANMAKU_CHAT));
        // Once off, the buttons' word each frame is no longer looked at.
        View late = mock(View.class);
        Danmaku.controls(late, true);
        verify(late, never()).getParent();
    }

    @Test
    public void aLongMessageWaitsUntilItCannotCatchUpTheShortOneAhead() {
        // Q8-15: a message flies across the view and its own width in the same time, so a longer one is faster; one
        // right behind a short one ran into it. Behind a 100px message started at 0, in a 1000px view, 6 s across:
        assertFalse("its tail has left no gap yet", Layer.clear(700, 0, 100, 100, 1000, 6000, 36));
        assertTrue("as long, it keeps the gap", Layer.clear(800, 0, 100, 100, 1000, 6000, 36));
        assertFalse("900px long, it would run into it", Layer.clear(800, 0, 100, 900, 1000, 6000, 36));
        assertTrue("once the short one is close enough to the edge", Layer.clear(3000, 0, 100, 900, 1000, 6000, 36));
        assertTrue("after the last one left", Layer.clear(7000, 0, 100, 900, 1000, 6000, 36));
        assertEquals(0, Layer.freeLane(new Layer.Flight[] {null, null}, 0, 100, 1000, 6000, 36, -1));
        assertEquals("a lane kept for a waiting message is passed by", 1, Layer.freeLane(new Layer.Flight[] {null, null}, 0, 100, 1000, 6000, 36, 0));
        assertEquals(-1, Layer.freeLane(new Layer.Flight[0], 0, 100, 1000, 6000, 36, -1));
        // When a lane frees for a message is when clear first says so.
        long[][] cases = {{0, 100, 100}, {0, 100, 900}, {500, 900, 100}, {0, 1500, 1500}};
        for (long[] c : cases) {
            long at = Layer.freeAt(c[0], c[1], c[2], 1000, 6000, 36);
            assertTrue(Layer.clear(at, c[0], c[1], c[2], 1000, 6000, 36));
            assertFalse(Layer.clear(at - 2, c[0], c[1], c[2], 1000, 6000, 36));
        }
    }

    @Test
    public void nothingFliesInASmallPlayer() throws ReflectiveOperationException {
        // S23-14: Home's small player and picture in picture were covered with text of the stream screen's size. The
        // text is 36 px here (18 sp at 2): 300 px is 8 of them (a small player), 500 px 14 (Q12-R7: a third of a Fold's
        // screen, under the 300 dp once asked for, takes them).
        player.getResources().getDisplayMetrics().density = 2f;
        when(video.getWidth()).thenReturn(300);
        when(video.getHeight()).thenReturn(10);
        Layer layer = new Layer(player, container);
        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenReturn(1000L);
            layer.add(words("small"), false);
            assertTrue(flights(layer).isEmpty());
            when(video.getWidth()).thenReturn(500);
            layer.add(words("a third"), false);
            assertEquals(1, flights(layer).size());
            // Made small while they fly, they go, and their lanes with them: large again, a message flies at once
            // (Q12-R7: the lanes kept what flew, and the next messages found them busy).
            when(video.getWidth()).thenReturn(300);
            layer.run();
            assertTrue(flights(layer).isEmpty());
            when(video.getWidth()).thenReturn(500);
            layer.add(words("again"), false);
            assertEquals("its lane took it at once", 1, flights(layer).size());
            layer.clear();
            layer.add(words("after a clear"), false);
            assertEquals(1, flights(layer).size());
        }
    }

    @Test
    public void nothingFliesInPictureInPicture() throws ReflectiveOperationException {
        // Q12-R7: an enlarged picture in picture window was wide enough for the fixed width, and took the messages.
        android.app.Activity screen = mock(android.app.Activity.class);
        when(screen.getPackageName()).thenReturn("tv.twitch.android.app");
        when(screen.isInPictureInPictureMode()).thenReturn(true);
        android.content.ContextWrapper wrapped = mock(android.content.ContextWrapper.class);
        when(wrapped.getBaseContext()).thenReturn(screen);
        when(player.getContext()).thenReturn(wrapped);
        Layer layer = new Layer(player, container);
        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenReturn(1000L);
            layer.add(words("in a window"), false);
            assertTrue(flights(layer).isEmpty());
            when(screen.isInPictureInPictureMode()).thenReturn(false);
            layer.add(words("back on the screen"), false);
            assertEquals(1, flights(layer).size());
        }
    }

    @Test
    public void aLongMessageWaitsForItsLaneAndShortOnesKeepOff() throws ReflectiveOperationException {
        // Q12-R7: a long message needs most of a flight behind the last one, a short one far less: in a busy chat the
        // short ones took every lane first, and the long ones never flew. Each letter is 10 px here, one lane of 1000 px.
        when(video.getHeight()).thenReturn(10);
        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class);
             org.mockito.MockedConstruction<android.graphics.Paint> paints = org.mockito.Mockito.mockConstruction(android.graphics.Paint.class,
                     (paint, made) -> when(paint.measureText(anyString())).thenAnswer(call -> 10f * ((String) call.getArgument(0)).length()))) {
            Layer layer = new Layer(player, container);
            long[] now = {1000};
            clock.when(SystemClock::uptimeMillis).thenAnswer(call -> now[0]);
            layer.add(words("a"), false);
            String long90 = new String(new char[90]).replace('\0', 'x');
            layer.add(words(long90), false);
            assertEquals("no lane yet: it waits", 1, flights(layer).size());
            now[0] = 1100;
            layer.add(words("b"), false);
            assertEquals("a short one keeps off its lane", 1, flights(layer).size());
            now[0] = 3000;
            layer.run();
            assertEquals(1, flights(layer).size());
            now[0] = 4000;
            layer.run();
            assertEquals("its lane took it", 2, flights(layer).size());
            assertEquals(4000, flights(layer).get(1).start);
            // One that waits too long (no frame came meanwhile) is dropped.
            now[0] = 4100;
            layer.add(words(long90), false);
            now[0] = 20_000;
            layer.run();
            assertNull(waiting(layer));
            // A wait longer than allowed isn't taken at all.
            now[0] = 20_000;
            layer.add(words(long90), false);
            layer.add(words(long90 + long90 + long90), false);
            assertNull("behind a long one, a much longer one would wait too long", waiting(layer));
            // The lanes change while it waits: it is dropped.
            layer.add(words(long90), false);
            when(video.getHeight()).thenReturn(500);
            layer.add(words("c"), false);
            assertNull(waiting(layer));
        }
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
        when(again.getWidth()).thenReturn(1000);
        when(container.findViewById(7)).thenReturn(again);
        layer.add(words("second"), false);
        verify(overlay).remove(layer);
        verify(second).add(layer);
        // Without the closest view, the player's pane takes the layer; with neither, the run stops.
        View pane = mock(View.class);
        when(pane.getOverlay()).thenReturn(mock(ViewOverlay.class));
        when(pane.getWidth()).thenReturn(1000);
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
        Switches.defaultsWithOff(Features.DANMAKU_CHAT);
        // Off, the layer is laid all the same (so turning danmaku on works at once), and nothing flies.
        Danmaku.player(player, container);
        assertTrue(current() != null);
        deliver(new Message("a", "TextToken(text=hi)"));
        assertEquals(1, taken.size());
        Switches.truncateAt(Features.DANMAKU_CHAT);
        Danmaku.player(player, container);
        deliver(new Message("a", "TextToken(text=hi)"));
        assertEquals(2, taken.size());
        verify(overlay, never()).add(any(android.graphics.drawable.Drawable.class));
        assertTrue(Guard.failed(Features.DANMAKU_CHAT));
        // A chat that fails to take a message is handed it once, and its error goes on to Twitch.
        List<String> tries = new ArrayList<>();
        IllegalStateException busy = new IllegalStateException("busy");
        try (MockedStatic<Danmaku> danmaku = mockStatic(Danmaku.class, CALLS_REAL_METHODS)) {
            danmaku.when(() -> Danmaku.give(any(), any())).thenAnswer(call -> {
                tries.add("give");
                throw busy;
            });
            Danmaku.deliver("chat", "x");
            org.junit.Assert.fail("Twitch's own error is Twitch's");
        } catch (IllegalStateException thrown) {
            assertSame(busy, thrown);
        }
        assertEquals(1, tries.size());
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

    @Test
    public void customColorOutlineContrastAndFilterWorkInDanmaku() throws ReflectiveOperationException {
        // Presets and custom hex parsing.
        assertEquals(Layer.WHITE, Layer.textColor());
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_COLOR, "yellow");
        assertEquals(0xFFFFE066, Layer.textColor());
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_COLOR, "cyan");
        assertEquals(0xFF66E8FF, Layer.textColor());
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_COLOR, "green");
        assertEquals(0xFF7CFF8A, Layer.textColor());
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_COLOR, "pink");
        assertEquals(0xFFFF8AD8, Layer.textColor());
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_COLOR, "orange");
        assertEquals(0xFFFFA84C, Layer.textColor());
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_COLOR, "black");
        assertEquals(Layer.BLACK, Layer.textColor());
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_COLOR, "custom");
        assertEquals(Layer.WHITE, Layer.textColor());
        Switches.list(Features.LIST_DANMAKU_CHAT_COLOR_HEX, "#123456");
        assertEquals(0xFF123456, Layer.textColor());
        assertEquals(0xFF112233, Layer.parseHex("123"));
        assertEquals(0xFF334455, Layer.parseHex("#80334455"));
        assertEquals(Layer.WHITE, Layer.parseHex(null));
        assertEquals(Layer.WHITE, Layer.parseHex("#12"));
        assertEquals(Layer.WHITE, Layer.parseHex("#ZZZZZZ"));

        // Perceived luminance switches dark colors to white outline, bright colors to black outline.
        assertEquals(Layer.BLACK, Layer.outlineColor(Layer.WHITE));
        assertEquals(Layer.BLACK, Layer.outlineColor(Layer.PURPLE));
        assertEquals(Layer.BLACK, Layer.outlineColor(0xFFFFE066));
        assertEquals(Layer.WHITE, Layer.outlineColor(Layer.BLACK));
        assertEquals(Layer.WHITE, Layer.outlineColor(0xFF000040));

        // Comment filter drops emoji-only messages in text_only mode and translates when danmaku.translate is on.
        Danmaku.player(player, container);
        assertNull(current().appContext());
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_FILTER, CommentFilter.TEXT_ONLY);
        deliver(new Message("a", "TextToken(text=😂🔥)"));
        assertTrue(flights(current()).isEmpty());

        Switches.choose(Features.CHOICE_DANMAKU_CHAT_FILTER, CommentFilter.ALL);
        Switches.set(Features.DANMAKU_TRANSLATE, true);
        DanmakuTranslate.detectWorker = Runnable::run;
        DanmakuTranslate.translateWorker = Runnable::run;
        DanmakuTranslate.main = Runnable::run;
        DanmakuTranslate.online = ctx -> true;
        DanmakuTranslate.detector = (ctx, text) -> new String[] {"en", "classifier"};
        DanmakuTranslate.phoneLang = () -> "ja";
        DanmakuTranslate.backend = (ctx, text, from, target, service, key) ->
                new io.github.sabopura.violatv.chat.Translators.Answer(io.github.sabopura.violatv.chat.Translators.DONE, "ナイス", "en");
        DanmakuTranslate.reset();
        io.github.sabopura.violatv.chat.Translators.clearSharedCache();
        synchronized (DanmakuTranslate.PACE_LOCK) {
            DanmakuTranslate.nextRequestAt = 0;
            DanmakuTranslate.retryAfter = 0;
        }
        deliver(new Message("a", "TextToken(text=nice play)"));
        assertEquals(1, flights(current()).size());
        assertEquals("ナイス", flights(current()).get(0).texts[0]);
        DanmakuTranslate.detectWorker = DanmakuTranslate.OWN_DETECT;
        DanmakuTranslate.translateWorker = DanmakuTranslate.OWN_TRANSLATE;
        DanmakuTranslate.detector = io.github.sabopura.violatv.chat.Translators::detect;
        DanmakuTranslate.phoneLang = io.github.sabopura.violatv.chat.Translators::phoneLanguage;
        DanmakuTranslate.backend = DanmakuTranslate::callProvider;
        DanmakuTranslate.main = work -> new android.os.Handler(android.os.Looper.getMainLooper()).post(work);
        DanmakuTranslate.reset();
        io.github.sabopura.violatv.chat.Translators.clearSharedCache();
    }
}
