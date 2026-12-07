package io.github.sabopura.violatv.emotes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.App;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** ViolaTV's emotes in Twitch's emote picker and in the chat input's suggestions, through stand-ins for Twitch's models. */
public class PickerTest {
    /** Twitch's models as the bridges make them here. */
    static final class Emote {
        final String id;
        final String token;

        Emote(String id, String token) {
            this.id = id;
            this.token = token;
        }
    }

    static final class Cell {
        final String id;
        final Object tapped;
        final int width;
        final Integer padding;

        Cell(String id, Object tapped, int width, Integer padding) {
            this.id = id;
            this.tapped = tapped;
            this.width = width;
            this.padding = padding;
        }
    }

    /** A header with a channel's name, as Twitch's channel sets and ViolaTV's sets have. */
    static final class Named {
        final String title;
        /** The login Twitch writes after the name, as "name (login)", when the name has letters beyond ASCII. */
        final String login;

        Named(String title) {
            this(title, "");
        }

        Named(String title, String login) {
            this.title = title;
            this.login = login;
        }
    }

    /** Twitch's other headers (Frequently Used, Twitch's emotes). */
    static final class Titled {
    }

    static final class Set {
        final Object header;
        final List<Object> cells;

        Set(Object header, List<Object> cells) {
            this.header = header;
            this.cells = cells;
        }
    }

    static final class Tap {
        final Object emote;

        Tap(Object emote) {
            this.emote = emote;
        }
    }

    private final List<List<Object>> shown = new ArrayList<>();
    private final List<Object> published = new ArrayList<>();
    private final Map<String, String> stored = new HashMap<>();
    private final Context context = mock(Context.class);
    private Locale locale;

    @Before
    public void reset() {
        Switches.reset();
        locale = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        Fields.write(Emotes.class, "global", Collections.emptyMap());
        Fields.write(Emotes.class, "channel", Collections.emptyMap());
        Fields.write(Emotes.class, "globalSets", EmotesTest.none());
        Fields.write(Emotes.class, "channelSets", EmotesTest.none());
        Fields.write(Picker.class, "adapter", new WeakReference<>(null));
        Fields.write(Picker.class, "twitchSets", null);
        Fields.write(Picker.class, "built", null);
        Fields.write(Picker.class, "bound", null);
        Fields.write(Picker.class, "tapType", null);
        Fields.write(Favorites.class, "names", null);
        SharedPreferences preferences = mock(SharedPreferences.class);
        SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);
        when(context.getSharedPreferences("violatv_emote_favorites", Context.MODE_PRIVATE)).thenReturn(preferences);
        when(preferences.getString("names", "")).thenAnswer(call -> stored.getOrDefault("names", ""));
        when(preferences.edit()).thenReturn(editor);
        when(editor.putString(anyString(), anyString())).thenAnswer(call -> {
            stored.put(call.getArgument(0), call.getArgument(1));
            return editor;
        });
        Fields.write(App.class, "context", context);
    }

    @After
    public void restore() {
        Locale.setDefault(locale);
        Fields.write(App.class, "context", null);
        Switches.reset();
    }

    /** The emotes the services have: the channel's own and the ones for everyone, each service apart. */
    private static void services() {
        List<Map<String, String>> channel = Arrays.asList(Collections.singletonMap("Wave", "u-wave"), Collections.emptyMap(),
                Collections.singletonMap("cohhO", "u-cohh"));
        Map<String, String> bttv = new LinkedHashMap<>();
        bttv.put("KEKW", "u-kekw");
        bttv.put("OMEGALUL", "u-omega");
        List<Map<String, String>> global = Arrays.asList(Collections.emptyMap(), bttv, Collections.emptyMap());
        Fields.write(Emotes.class, "channelSets", channel);
        Fields.write(Emotes.class, "globalSets", global);
        Fields.write(Emotes.class, "channel", Emotes.merged(channel));
        Fields.write(Emotes.class, "global", Emotes.merged(global));
    }

    /** Twitch's sets: Frequently Used, the channel's, Twitch's emotes for everyone. */
    private static List<Object> twitchSets() {
        return Arrays.asList(new Set(new Titled(), Collections.singletonList(new Cell("1", null, 7, 3))),
                new Set(new Named("cohhcarnage"), Collections.singletonList(new Cell("2", null, 7, 3))),
                new Set(new Titled(), Collections.singletonList(new Cell("3", null, 7, 3))));
    }

    /** Runs [test] with the bridges making the stand-ins and recording what is shown and sent. */
    private void bridged(Consumer<MockedStatic<Picker>> test) {
        try (MockedStatic<Picker> picker = mockStatic(Picker.class, CALLS_REAL_METHODS);
             MockedStatic<Toast> toast = mockStatic(Toast.class)) {
            toast.when(() -> Toast.makeText(any(Context.class), any(CharSequence.class), anyInt())).thenReturn(mock(Toast.class));
            picker.when(() -> Picker.show(any(), any())).thenAnswer(call -> shown.add(call.getArgument(1)));
            picker.when(() -> Picker.publish(any(), any())).thenAnswer(call -> published.add(call.getArgument(1)));
            picker.when(() -> Picker.twitchImage(any(), any(), anyString(), any())).thenAnswer(call -> "twitch:" + call.getArgument(2));
            picker.when(() -> Picker.newEmote(anyString(), anyString(), any(), any())).thenAnswer(call -> new Emote(call.getArgument(0), call.getArgument(1)));
            picker.when(() -> Picker.newInput(anyString(), anyString(), anyBoolean()))
                    .thenAnswer(call -> Arrays.asList(call.getArgument(0), call.getArgument(1), call.getArgument(2)));
            picker.when(() -> Picker.newUnlocked(any(), any(), any(), any()))
                    .thenAnswer(call -> Arrays.asList(call.getArgument(0), call.getArgument(1), call.getArgument(2), call.getArgument(3)));
            picker.when(() -> Picker.newCell(anyString(), any(), any(), any(), anyInt(), any()))
                    .thenAnswer(call -> new Cell(call.getArgument(0), call.getArgument(1), call.getArgument(4), call.getArgument(5)));
            picker.when(() -> Picker.newHeader(anyString(), anyString(), any(), anyBoolean())).thenAnswer(call -> new Named(call.getArgument(1), call.getArgument(0)));
            picker.when(() -> Picker.newSet(any(), any())).thenAnswer(call -> new Set(call.getArgument(0), call.getArgument(1)));
            picker.when(() -> Picker.headerOf(any())).thenAnswer(call -> ((Set) call.getArgument(0)).header);
            picker.when(() -> Picker.cellsOf(any())).thenAnswer(call -> ((Set) call.getArgument(0)).cells);
            picker.when(() -> Picker.widthOf(any())).thenAnswer(call -> ((Cell) call.getArgument(0)).width);
            picker.when(() -> Picker.paddingOf(any())).thenAnswer(call -> ((Cell) call.getArgument(0)).padding);
            picker.when(Picker::staticAsset).thenReturn("STATIC");
            picker.when(Picker::noDescriptor).thenReturn("NONE");
            picker.when(() -> Picker.tapOf(any())).thenAnswer(call -> new Tap(call.getArgument(0)));
            picker.when(() -> Picker.tappedEmote(any())).thenAnswer(call -> ((Tap) call.getArgument(0)).emote);
            picker.when(() -> Picker.idOfEmote(any())).thenAnswer(call -> ((Emote) call.getArgument(0)).id);
            picker.when(() -> Picker.tokenOf(any())).thenAnswer(call -> ((Emote) call.getArgument(0)).token);
            test.accept(picker);
        }
    }

    private static String title(Object set) {
        Object header = ((Set) set).header;
        return header instanceof Named ? ((Named) header).title : "Twitch's";
    }

    private static List<String> titles(List<Object> sets) {
        List<String> out = new ArrayList<>();
        for (Object set : sets) out.add(title(set));
        return out;
    }

    private static List<String> ids(Object set) {
        List<String> out = new ArrayList<>();
        for (Object cell : ((Set) set).cells) out.add(((Cell) cell).id);
        return out;
    }

    @Test
    public void violatvsSetsComeAfterTwitchsNamedOnesFavoritesFirstThenTheChannelsThenEveryones() {
        services();
        stored.put("names", "KEKW\nGone");
        List<Object> sets = twitchSets();
        Object adapter = new Object();
        bridged(picker -> {
            Picker.sections(adapter, sets);
            List<Object> all = shown.get(0);
            assertEquals(Arrays.asList("Twitch's", "cohhcarnage", "Favorites", "7TV · this channel", "FrankerFaceZ · this channel",
                    "BetterTTV · every channel", "Twitch's"), titles(all));
            assertSame(sets.get(2), all.get(6));
            // ViolaTV's headers give no login, so Twitch never writes one as "Favorites (Favorites)".
            for (int i = 2; i <= 5; i++) assertEquals("", ((Named) ((Set) all.get(i)).header).login);
            assertEquals(Collections.singletonList("violatv:KEKW u-kekw"), ids(all.get(2)));
            assertEquals(Arrays.asList("violatv:KEKW u-kekw", "violatv:OMEGALUL u-omega"), ids(all.get(5)));
            Cell wave = (Cell) ((Set) all.get(3)).cells.get(0);
            assertEquals(7, wave.width);
            assertEquals(Integer.valueOf(3), wave.padding);
            List<?> tapped = (List<?>) wave.tapped;
            assertEquals("Wave", ((Emote) tapped.get(0)).token);
            assertEquals(Arrays.asList("Wave", "violatv:Wave u-wave", false), tapped.get(1));
            assertNull(tapped.get(2));
            assertEquals(Collections.emptyList(), tapped.get(3));
            assertSame(adapter, ((WeakReference<?>) Fields.read(Picker.class, "adapter")).get());

            // Made once while nothing changes; made again for another cell size or language.
            assertSame(all.get(3), Picker.withOurs(sets).get(3));
            List<Object> ours = Picker.ourSets(7, 3);
            assertSame(ours, Picker.ourSets(7, 3));
            assertNotSame(ours, Picker.ourSets(9, 3));
            assertNotSame(Picker.ourSets(9, 3), Picker.ourSets(9, 4));
            Locale.setDefault(Locale.JAPANESE);
            Favorites.toggle(context, "Wave");
            assertEquals(Arrays.asList("お気に入り", "7TV（このチャンネル）", "FrankerFaceZ（このチャンネル）", "BetterTTV（全チャンネル共通）"),
                    titles(Picker.ourSets(7, 3)));
        });
        assertFalse(Guard.failed(Features.EMOTES_THIRD_PARTY));
    }

    @Test
    public void withoutATwitchCellOrAnyViolatvEmoteTheSetsStayTwitchs() {
        bridged(picker -> {
            List<Object> empty = Collections.singletonList(new Set(new Titled(), Collections.emptyList()));
            assertSame(empty, Picker.withOurs(empty));
            List<Object> sets = twitchSets();
            assertSame(sets, Picker.withOurs(sets));
            services();
            List<Object> unnamed = Arrays.asList(sets.get(0), sets.get(2));
            List<Object> withOurs = Picker.withOurs(unnamed);
            assertEquals(5, withOurs.size());
            assertSame(sets.get(0), withOurs.get(0));
            assertSame(sets.get(2), withOurs.get(4));
        });
    }

    @Test
    public void offOrFailingThePickerShowsTwitchsSetsAsTheyAre() {
        services();
        List<Object> sets = twitchSets();
        bridged(picker -> {
            Switches.set(Features.EMOTES_THIRD_PARTY, false);
            Picker.sections("adapter", sets);
            assertSame(sets, shown.get(0));
            assertNull(((WeakReference<?>) Fields.read(Picker.class, "adapter")).get());
            Switches.set(Features.EMOTES_THIRD_PARTY, true);
            picker.when(() -> Picker.newCell(anyString(), any(), any(), any(), anyInt(), any())).thenThrow(new IllegalStateException("a newer Twitch"));
            Picker.sections("adapter", sets);
            assertEquals(2, shown.size());
            assertSame(sets, shown.get(1));
            assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
        });
    }

    @Test
    public void aViolatvEmotesIdHoldsItsNameAndImage() {
        String id = Picker.idOf("KEKW", "https://cdn.betterttv.net/emote/1/2x");
        assertEquals("violatv:KEKW https://cdn.betterttv.net/emote/1/2x", id);
        assertEquals("KEKW", Picker.nameIn(id));
        assertEquals("https://cdn.betterttv.net/emote/1/2x", Picker.addressIn(id));
        assertNull(Picker.nameIn("25"));
        assertNull(Picker.nameIn(null));
        assertNull(Picker.nameIn("violatv:nospace"));
        assertNull(Picker.addressIn("25"));
    }

    @Test
    public void cellsAndSuggestionRowsShowAViolatvEmotesOwnImageAndTwitchsTheirs() {
        bridged(picker -> {
            assertEquals("u-kekw", Picker.image("images", context, "violatv:KEKW u-kekw", 1f));
            assertEquals("KEKW", Fields.read(Picker.class, "bound"));
            assertEquals("twitch:25", Picker.image("images", context, "25", null));
            assertNull(Fields.read(Picker.class, "bound"));
            picker.when(() -> Picker.addressIn(anyString())).thenThrow(new IllegalStateException("broken"));
            assertEquals("twitch:violatv:KEKW u-kekw", Picker.image("images", context, "violatv:KEKW u-kekw", 1f));
            assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
        });
    }

    @Test
    public void aLongPressOnAViolatvEmoteChangesTheFavoritesAndShowsThePickerAgain() {
        services();
        View.OnLongClickListener twitch = pressed -> false;
        View cellView = mock(View.class);
        when(cellView.getContext()).thenReturn(context);
        bridged(picker -> {
            Picker.sections("adapter", twitchSets());
            Picker.image("images", context, "violatv:Wave u-wave", 1f);
            View bound = mock(View.class);
            Picker.longPress(bound, twitch);
            ArgumentCaptor<View.OnLongClickListener> set = ArgumentCaptor.forClass(View.OnLongClickListener.class);
            verify(bound).setOnLongClickListener(set.capture());
            assertNotSame(twitch, set.getValue());

            assertTrue(set.getValue().onLongClick(cellView));
            assertEquals("Wave", stored.get("names"));
            assertEquals(Arrays.asList("Twitch's", "cohhcarnage", "Favorites"), titles(shown.get(1)).subList(0, 3));
            verify(cellView).performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            assertTrue(set.getValue().onLongClick(cellView));
            assertEquals("", stored.get("names"));
            assertEquals("7TV · this channel", title(shown.get(2).get(2)));

            // Twitch's cells keep Twitch's long press; so does a cell bound without an image first.
            View other = mock(View.class);
            Picker.image("images", context, "25", null);
            Picker.longPress(other, twitch);
            Picker.longPress(other, twitch);
            verify(other, org.mockito.Mockito.times(2)).setOnLongClickListener(twitch);

            // With the picker gone, the favorites still change.
            Fields.write(Picker.class, "adapter", new WeakReference<>(null));
            assertTrue(Picker.favorite(cellView, "KEKW"));
            assertEquals("KEKW", stored.get("names"));
            assertEquals(3, shown.size());
            assertFalse(Guard.failed(Features.EMOTES_THIRD_PARTY));

            assertTrue(Picker.favorite(mock(View.class), "KEKW"));
            assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
            picker.when(() -> Picker.forCell(any())).thenThrow(new IllegalStateException("broken"));
            View last = mock(View.class);
            Picker.longPress(last, twitch);
            verify(last).setOnLongClickListener(twitch);
        });
        try (MockedStatic<Toast> toast = mockStatic(Toast.class)) {
            Toast shownToast = mock(Toast.class);
            toast.when(() -> Toast.makeText(context, "Added Wave to favorites", Toast.LENGTH_SHORT)).thenReturn(shownToast);
            Fields.write(Favorites.class, "names", null);
            stored.clear();
            Picker.favorite(cellView, "Wave");
            verify(shownToast).show();
        }
    }

    @Test
    public void favoritesAreSaidInJapaneseToo() {
        Locale.setDefault(Locale.JAPANESE);
        View cellView = mock(View.class);
        when(cellView.getContext()).thenReturn(context);
        try (MockedStatic<Toast> toast = mockStatic(Toast.class)) {
            Toast added = mock(Toast.class), removed = mock(Toast.class);
            toast.when(() -> Toast.makeText(context, "「Wave」をお気に入りに入れました", Toast.LENGTH_SHORT)).thenReturn(added);
            toast.when(() -> Toast.makeText(context, "「Wave」をお気に入りから外しました", Toast.LENGTH_SHORT)).thenReturn(removed);
            Picker.favorite(cellView, "Wave");
            Picker.favorite(cellView, "Wave");
            verify(added).show();
            verify(removed).show();
        }
    }

    @Test
    public void violatvTapsDontReachTwitchsFrequentlyUsedAndOtherEventsDo() {
        bridged(picker -> {
            Object subject = new Object();
            Picker.send(subject, new Tap(new Emote("violatv:KEKW u-kekw", "KEKW")));
            assertTrue(published.isEmpty());
            Tap twitchTap = new Tap(new Emote("25", "Kappa"));
            Picker.send(subject, twitchTap);
            Picker.send(subject, "the emote's name for the message");
            Picker.send(subject, null);
            Tap noId = new Tap(new Emote(null, "?"));
            Picker.send(subject, noId);
            assertEquals(Arrays.asList(twitchTap, "the emote's name for the message", null, noId), published);
            picker.when(() -> Picker.ourTap(any())).thenThrow(new IllegalStateException("broken"));
            Picker.send(subject, "after");
            assertEquals("after", published.get(4));
            assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
        });
    }

    @Test
    public void suggestionsMixViolatvEmotesInAsTwitchMatchesItsOwn() {
        Map<String, String> channel = new HashMap<>();
        channel.put("KEKW", "c-kekw");
        channel.put("KEKWait", "c-wait");
        Map<String, String> global = new HashMap<>();
        global.put("kekLUL", "g-keklul");
        global.put("BigKEK", "g-big");
        global.put("LUL", "g-lul");
        global.put("OMEGALUL", "g-omega");
        Fields.write(Emotes.class, "channel", channel);
        Fields.write(Emotes.class, "global", global);
        bridged(picker -> {
            ArrayList<Object> found = new ArrayList<>(Arrays.asList(new Emote("1", "KEKHeim"), new Emote("2", "xKEKx")));
            List<Object> out = Picker.suggestions(":kek", found);
            List<String> tokens = new ArrayList<>();
            for (Object emote : out) tokens.add(((Emote) emote).token);
            assertEquals(Arrays.asList("KEKHeim", "KEKW", "kekLUL", "KEKWait", "xKEKx", "BigKEK"), tokens);
            assertEquals("violatv:KEKW c-kekw", ((Emote) out.get(1)).id);

            ArrayList<Object> lul = new ArrayList<>(Collections.singletonList(new Emote("3", "LUL")));
            List<String> lulTokens = new ArrayList<>();
            for (Object emote : Picker.suggestions("lu", lul)) lulTokens.add(((Emote) emote).token);
            assertEquals(Arrays.asList("LUL", "kekLUL", "OMEGALUL"), lulTokens);

            ArrayList<Object> none = new ArrayList<>();
            assertSame(none, Picker.suggestions(":", none));
            assertSame(none, Picker.suggestions(null, none));
            Switches.set(Features.EMOTES_THIRD_PARTY, false);
            assertSame(found, Picker.suggestions("kek", found));
            Switches.set(Features.EMOTES_THIRD_PARTY, true);
            picker.when(() -> Picker.suggest(anyString(), any())).thenThrow(new IllegalStateException("broken"));
            assertSame(found, Picker.suggestions("kek", found));
            assertTrue(Guard.failed(Features.EMOTES_THIRD_PARTY));
        });
    }

    @Test
    public void atMostTenSuggestionsAreMade() {
        Map<String, String> many = new HashMap<>();
        for (int i = 0; i < 15; i++) many.put("pog" + (char) ('a' + i), "u" + i);
        Fields.write(Emotes.class, "global", many);
        bridged(picker -> assertEquals(10, Picker.suggestions("pog", new ArrayList<>()).size()));
    }

    @Test
    public void theBridgesReachNothingUntilThePatchFillsThem() {
        Picker.show(null, null);
        Picker.publish(null, null);
        assertNull(Picker.twitchImage(null, null, null, null));
        assertNull(Picker.newEmote(null, null, null, null));
        assertNull(Picker.newInput(null, null, false));
        assertNull(Picker.newUnlocked(null, null, null, null));
        assertNull(Picker.newCell(null, null, null, null, 0, null));
        assertNull(Picker.newHeader(null, null, null, false));
        assertNull(Picker.newSet(null, null));
        assertNull(Picker.headerOf(null));
        assertNull(Picker.cellsOf(null));
        assertEquals(0, Picker.widthOf(null));
        assertNull(Picker.paddingOf(null));
        assertNull(Picker.staticAsset());
        assertNull(Picker.noDescriptor());
        assertNull(Picker.tapOf(null));
        assertNull(Picker.tappedEmote(null));
        assertNull(Picker.idOfEmote(null));
        assertNull(Picker.tokenOf(null));
    }
}
