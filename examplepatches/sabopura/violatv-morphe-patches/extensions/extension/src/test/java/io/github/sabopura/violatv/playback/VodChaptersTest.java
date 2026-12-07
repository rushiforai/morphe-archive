package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.View;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.ads.StitchedAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Switches;

/** A video's chapters: read from GQL, listed from the player's settings, a tap seeks, and no row for a video without any. */
public class VodChaptersTest {
    /** As gql.twitch.tv answered for a public video (its first two chapters), plus one with only its game and one with neither. */
    static final String ANSWER = "{\"data\":{\"video\":{\"moments\":{\"edges\":["
            + "{\"node\":{\"positionMilliseconds\":12000,\"description\":\"Just Chatting\",\"details\":{\"game\":{\"displayName\":\"Just Chatting\"}}}},"
            + "{\"node\":{\"positionMilliseconds\":0,\"description\":\"Grand Theft Auto VI\",\"details\":{\"game\":{\"displayName\":\"Grand Theft Auto VI\"}}}},"
            + "{\"node\":{\"positionMilliseconds\":3723000,\"description\":\"\",\"details\":{\"game\":{\"displayName\":\"World of Warcraft\"}}}},"
            + "{\"node\":{\"positionMilliseconds\":4000000,\"details\":{}}},"
            + "{}, null]}}}}";
    private final Object player = new Object();
    private final List<String> notes = new ArrayList<>();
    private final List<String> asked = new ArrayList<>();
    private View view;
    private Context context;
    private Locale locale;
    private MockedStatic<VodChapters> chapters;
    private MockedStatic<Notice> notice;
    private MockedStatic<StitchedAds> gql;
    private String answer = ANSWER;
    private final java.util.concurrent.Executor io = Gql.io;
    private final java.util.concurrent.Executor main = Gql.main;

    @Before
    public void setUp() {
        locale = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        Switches.reset();
        Switches.set(Features.PLAYBACK_VOD_CHAPTERS, true);
        VodChapters.KNOWN.clear();
        Gql.io = Runnable::run;
        Gql.main = Runnable::run;
        context = mock(android.app.Activity.class);
        view = mock(View.class);
        when(view.isAttachedToWindow()).thenReturn(true);
        when(view.getContext()).thenReturn(context);
        Fields.playerOnScreen(player, view);
        chapters = mockStatic(VodChapters.class, CALLS_REAL_METHODS);
        chapters.when(() -> VodChapters.videoOf(player)).thenReturn("video model");
        // Twitch's video model holds the id with a "v" before the number, as on the phone.
        chapters.when(() -> VodChapters.idOf("video model")).thenReturn("v2940471411");
        notice = mockStatic(Notice.class, CALLS_REAL_METHODS);
        notice.when(() -> Notice.show(any(), anyString(), anyString())).thenAnswer(call -> notes.add(call.getArgument(1)));
        gql = mockStatic(StitchedAds.class);
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), eq(Gql.MOST_BYTES))).thenAnswer(call -> {
            asked.add(call.getArgument(1));
            if (answer == null) throw new IOException("offline");
            return answer;
        });
    }

    @After
    public void tearDown() {
        chapters.close();
        notice.close();
        gql.close();
        Fields.noPlayer();
        Gql.io = io;
        Gql.main = main;
        Switches.reset();
        Locale.setDefault(locale);
    }

    @Test
    public void gqlGetsTheVideosNumberWithoutTwitchsV() {
        assertEquals("2940471411", VodChapters.plainId("v2940471411"));
        assertEquals("2940471411", VodChapters.plainId("2940471411"));
        assertEquals("vod", VodChapters.plainId("vod"));
        assertNull(VodChapters.plainId(null));
    }

    @Test
    public void theAnswerBecomesChaptersInOrderNamedByTheirGame() throws Exception {
        List<VodChapters.Chapter> read = VodChapters.read(new JSONObject(ANSWER).getJSONObject("data"));
        assertEquals(4, read.size());
        assertEquals(Arrays.asList("Grand Theft Auto VI", "Just Chatting", "World of Warcraft", "Chapters"), names(read));
        assertEquals(3723000, read.get(2).startMillis);
        assertNull(VodChapters.read(new JSONObject("{\"video\":null}")));
        assertTrue(VodChapters.read(new JSONObject("{\"video\":{\"moments\":{\"edges\":[]}}}")).isEmpty());
        assertTrue(VodChapters.read(new JSONObject("{\"video\":{}}")).isEmpty());
    }

    @Test
    public void timesAndThePlayingChapter() {
        assertEquals("0:00", VodChapters.time(-5));
        assertEquals("2:03", VodChapters.time(123_456));
        assertEquals("1:02:03", VodChapters.time(3_723_000));
        List<VodChapters.Chapter> list = Arrays.asList(new VodChapters.Chapter(0, "a"), new VodChapters.Chapter(12_000, "b"));
        assertEquals(-1, VodChapters.playing(list, -1));
        assertEquals(0, VodChapters.playing(list, 11_999));
        assertEquals(1, VodChapters.playing(list, 12_000));
    }

    @Test
    public void theRowShowsForAVideoOnlyWhileOnAndNotOnceItHasNoChapters() {
        assertTrue(VodChapters.shown());
        VodChapters.KNOWN.put("2940471411", Collections.emptyList());
        assertFalse(VodChapters.shown());
        VodChapters.KNOWN.put("2940471411", Collections.singletonList(new VodChapters.Chapter(0, "a")));
        assertTrue(VodChapters.shown());
        chapters.when(() -> VodChapters.videoOf(player)).thenThrow(new ClassCastException("a live stream's presenter"));
        assertFalse(VodChapters.shown());
        chapters.when(() -> VodChapters.videoOf(player)).thenReturn(null);
        assertFalse(VodChapters.shown());
        Fields.noPlayer();
        assertFalse(VodChapters.shown());
        Switches.set(Features.PLAYBACK_VOD_CHAPTERS, false);
        assertFalse(VodChapters.shown());
        assertEquals("Chapters", VodChapters.label());
        assertFalse(Guard.failed(Features.PLAYBACK_VOD_CHAPTERS));
    }

    @Test
    public void aFailureWhileLookingTurnsTheFeatureOff() {
        chapters.when(() -> VodChapters.videoOf(player)).thenThrow(new IllegalStateException("broken"));
        assertFalse(VodChapters.shown());
        assertTrue(Guard.failed(Features.PLAYBACK_VOD_CHAPTERS));
        VodChapters.choose();
        assertTrue(asked.isEmpty());
    }

    @Test
    public void aTapAsksOnceListsTheChaptersAndSeeks() throws Exception {
        Object media = new Object();
        try (MockedStatic<PlayerEvents> events = mockStatic(PlayerEvents.class, CALLS_REAL_METHODS);
             MockedConstruction<AlertDialog.Builder> dialogs = mockConstruction(AlertDialog.Builder.class, withSettings().defaultAnswer(RETURNS_SELF))) {
            events.when(() -> PlayerEvents.wrapperOf(player)).thenReturn("wrapper");
            events.when(() -> PlayerEvents.mediaOf("wrapper")).thenReturn(media);
            chapters.when(() -> VodChapters.positionOf(media)).thenReturn(20_000L);
            VodChapters.choose();
            VodChapters.choose();
            assertEquals(1, asked.size());
            JSONObject sent = new JSONObject(asked.get(0));
            assertEquals(VodChapters.QUERY, sent.getString("query"));
            assertEquals("2940471411", sent.getJSONObject("variables").getString("id"));
            assertEquals(2, dialogs.constructed().size());
            AlertDialog.Builder dialog = dialogs.constructed().get(0);
            verify(dialog).setTitle("Chapters");
            ArgumentCaptor<CharSequence[]> labels = ArgumentCaptor.forClass(CharSequence[].class);
            ArgumentCaptor<DialogInterface.OnClickListener> tap = ArgumentCaptor.forClass(DialogInterface.OnClickListener.class);
            verify(dialog).setSingleChoiceItems(labels.capture(), eq(1), tap.capture());
            assertEquals("0:12   Just Chatting", labels.getValue()[1].toString());
            DialogInterface shown = mock(DialogInterface.class);
            tap.getValue().onClick(shown, 2);
            verify(shown).dismiss();
            chapters.verify(() -> VodChapters.seekTo(player, 3_723_000));
        }
    }

    @Test
    public void aVideoWithoutChaptersOrAFailedAskSaysSo() {
        answer = "{\"data\":{\"video\":{\"moments\":{\"edges\":[]}}}}";
        VodChapters.choose();
        assertEquals(Collections.singletonList("This video has no chapters"), notes);
        assertFalse(VodChapters.shown());
        VodChapters.KNOWN.clear();
        answer = null;
        VodChapters.choose();
        assertEquals(Arrays.asList("This video has no chapters", "Couldn't load the chapters"), notes);
        assertTrue(VodChapters.KNOWN.isEmpty());
        assertFalse(Guard.failed(Features.PLAYBACK_VOD_CHAPTERS));
    }

    @Test
    public void anAnswerAfterTheVideoWasClosedIsKeptButNotShown() {
        // The viewer closes the video while the slow answer is on its way (QA 1.1.0, R1-7).
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), eq(Gql.MOST_BYTES))).thenAnswer(call -> {
            Fields.noPlayer();
            return answer;
        });
        try (MockedConstruction<AlertDialog.Builder> dialogs = mockConstruction(AlertDialog.Builder.class, withSettings().defaultAnswer(RETURNS_SELF))) {
            VodChapters.choose();
            assertTrue(dialogs.constructed().isEmpty());
        }
        assertTrue("kept for the next tap", VodChapters.KNOWN.containsKey("2940471411"));
        assertFalse(Guard.failed(Features.PLAYBACK_VOD_CHAPTERS));
    }

    @Test
    public void aLateAnswerOrFailureShowsNothingOnceTheViewerMovedOn() {
        // The failure's note came over another screen, and the list over a finishing screen, in picture in picture or
        // with the switch off; a dialog on a finished screen throws, which turned the chapters off (QA 1.1.0, Q6-V9).
        android.app.Activity screen = (android.app.Activity) context;
        Runnable[] moveOn = {
            Fields::noPlayer,
            () -> when(screen.isFinishing()).thenReturn(true),
            () -> when(screen.isDestroyed()).thenReturn(true),
            () -> when(screen.isInPictureInPictureMode()).thenReturn(true),
            () -> Switches.set(Features.PLAYBACK_VOD_CHAPTERS, false),
        };
        for (Runnable move : moveOn) {
            for (String reply : new String[] {ANSWER, null}) {
                VodChapters.KNOWN.clear();
                gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), eq(Gql.MOST_BYTES))).thenAnswer(call -> {
                    move.run();
                    if (reply == null) throw new IOException("offline");
                    return reply;
                });
                try (MockedConstruction<AlertDialog.Builder> dialogs = mockConstruction(AlertDialog.Builder.class, withSettings().defaultAnswer(RETURNS_SELF))) {
                    VodChapters.choose();
                    assertTrue(dialogs.constructed().isEmpty());
                }
                assertTrue(notes.isEmpty());
                Fields.playerOnScreen(player, view);
                org.mockito.Mockito.reset(screen);
                when(view.getContext()).thenReturn(context);
                Switches.set(Features.PLAYBACK_VOD_CHAPTERS, true);
            }
        }
        assertFalse(Guard.failed(Features.PLAYBACK_VOD_CHAPTERS));
        when(view.getContext()).thenReturn(mock(Context.class));
        assertFalse("no screen to show over", VodChapters.waiting(player, "2940471411", mock(Context.class)));
    }

    @Test
    public void nothingHappensWithoutAVideoOnScreen() {
        Fields.noPlayer();
        VodChapters.choose();
        assertTrue(asked.isEmpty());
        assertTrue(notes.isEmpty());
    }

    @Test
    public void aFailedSeekTurnsTheFeatureOff() {
        chapters.when(() -> VodChapters.seekTo(any(), anyInt())).thenThrow(new ClassCastException("not a video"));
        VodChapters.seek(player, 1000);
        assertTrue(Guard.failed(Features.PLAYBACK_VOD_CHAPTERS));
        assertFalse(VodChapters.on());
    }

    @Test
    public void onlyTheLatestVideosAreKept() {
        for (int i = 0; i < 20; i++) VodChapters.KNOWN.put("v" + i, Collections.emptyList());
        assertEquals(16, VodChapters.KNOWN.size());
        assertFalse(VodChapters.KNOWN.containsKey("v3"));
    }

    @Test
    public void theBridgesAreEmptyStubs() {
        chapters.close();
        assertNull(VodChapters.videoOf(player));
        assertNull(VodChapters.idOf(player));
        VodChapters.seekTo(player, 1);
        assertEquals(0, VodChapters.positionOf(player));
        chapters = mockStatic(VodChapters.class, CALLS_REAL_METHODS);
    }

    @Test
    public void theSettingsSheetListsTheRowForAVideo() throws ReflectiveOperationException {
        Field patched = PlayerEvents.class.getDeclaredField("patched");
        patched.setAccessible(true);
        patched.set(null, Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"core.player_hooks\":[\"x\"],\"playback.vod_chapters\":[\"x\"]},\"skipped\":{}}"));
        try {
            List<PlayerMenu.Row> rows = PlayerMenu.rows();
            assertEquals(1, rows.size());
            assertEquals("Chapters", rows.get(0).text.get());
            assertTrue(rows.get(0).closes);
        } finally {
            Fields.forgetLedger();
        }
    }

    private static List<String> names(List<VodChapters.Chapter> list) {
        List<String> names = new ArrayList<>();
        for (VodChapters.Chapter chapter : list) names.add(chapter.name);
        return names;
    }
}
