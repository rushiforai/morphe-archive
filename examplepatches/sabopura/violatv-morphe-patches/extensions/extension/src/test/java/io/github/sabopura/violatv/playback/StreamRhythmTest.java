package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.view.View;
import android.widget.Chronometer;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.Executor;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.ads.StitchedAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** The usual length after Twitch's time live, and Twitch's own format back when it goes. */
public class StreamRhythmTest {
    private PlayerFixture fixture;
    private MockedStatic<StreamRhythm> bridges;
    private MockedStatic<StitchedAds> gql;
    private final Object presenter = new Object();
    private final Object stream = new Object();
    private String channel = "Nightowl";
    private View view;
    private View root;
    private Chronometer uptime;
    private String format;
    private int widest = 210;
    private final android.view.ViewGroup.LayoutParams place = new android.view.ViewGroup.LayoutParams(90, 40);
    private int asked;
    private android.content.res.Configuration screen;
    private final Executor io = Gql.io;
    private final Executor main = Gql.main;

    private static String iso(long millis) {
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));
        return iso.format(new Date(millis));
    }

    /** An answer whose stream went live [minutes] ago, with three past streams of three hours. */
    private static String answer(int minutes) {
        long now = System.currentTimeMillis();
        StringBuilder videos = new StringBuilder();
        for (int day = 1; day <= 3; day++) {
            videos.append(day == 1 ? "" : ",").append("{\"node\":{\"createdAt\":\"").append(iso(now - day * 24 * 3_600_000L)).append("\",\"lengthSeconds\":10800}}");
        }
        return "{\"data\":{\"user\":{\"stream\":{\"createdAt\":\"" + iso(now - minutes * 60_000L) + "\"},\"videos\":{\"edges\":[" + videos + "]}}}}";
    }

    @Before
    public void start() {
        fixture = new PlayerFixture();
        Switches.set(Features.PLAYBACK_STREAM_RHYTHM, true);
        view = fixture.theatreView();
        root = mock(View.class);
        when(view.getRootView()).thenReturn(root);
        uptime = mock(Chronometer.class);
        screen = new android.content.res.Configuration();
        screen.screenWidthDp = 411;
        screen.fontScale = 1f;
        android.content.res.Resources resources = mock(android.content.res.Resources.class);
        when(resources.getConfiguration()).thenReturn(screen);
        when(uptime.getResources()).thenReturn(resources);
        when(root.findViewById(anyInt())).thenReturn(uptime);
        when(uptime.getFormat()).thenAnswer(call -> format);
        place.width = 90;
        when(uptime.getLayoutParams()).thenReturn(place);
        when(uptime.getMaxWidth()).thenAnswer(call -> widest);
        doAnswer(call -> widest = call.getArgument(0)).when(uptime).setMaxWidth(anyInt());
        doAnswer(call -> format = call.getArgument(0)).when(uptime).setFormat(any());
        fixture.onScreen(presenter, view, new Object(), 0L);
        bridges = mockStatic(StreamRhythm.class, CALLS_REAL_METHODS);
        bridges.when(() -> StreamRhythm.streamOf(presenter)).thenReturn(stream);
        bridges.when(() -> StreamRhythm.streamChannel(stream)).thenAnswer(call -> channel);
        Gql.io = Runnable::run;
        Gql.main = Runnable::run;
        gql = mockStatic(StitchedAds.class);
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenAnswer(call -> {
            asked++;
            return answer(130);
        });
        PlayerFixture.write(StreamRhythm.class, "askedFor", new WeakReference<>(null));
        PlayerFixture.write(StreamRhythm.class, "askedChannel", null);
        PlayerFixture.write(StreamRhythm.class, "askedAt", 0L);
        PlayerFixture.write(StreamRhythm.class, "knownChannel", null);
        PlayerFixture.write(StreamRhythm.class, "knownAt", 0L);
        PlayerFixture.write(StreamRhythm.class, "asking", null);
        StreamRhythm.clock = () -> 1_000_000L;
        ((Map<?, ?>) PlayerFixture.read(StreamRhythm.class, "CHANGED")).clear();
    }

    @After
    public void stop() {
        StreamRhythm.clock = android.os.SystemClock::uptimeMillis;
        gql.close();
        bridges.close();
        Gql.io = io;
        Gql.main = main;
        fixture.close();
    }

    @Test
    public void aLiveStreamsTimeGetsItsUsualLengthOnceAskedAndTwitchsFormatComesBackOff() {
        format = "Twitch's";
        OnScreen.attached(presenter, view);
        // The first look asks; the answer goes on at the next.
        assertEquals("Twitch's", format);
        StreamRhythm.tick(presenter, view);
        assertEquals("%s · usually 3h", format);
        assertEquals(android.view.ViewGroup.LayoutParams.WRAP_CONTENT, place.width);
        assertEquals(Integer.MAX_VALUE, widest);
        StreamRhythm.tick(presenter, view);
        assertEquals(1, asked);
        verify(uptime, times(1)).setFormat("%s · usually 3h");
        Switches.set(Features.PLAYBACK_STREAM_RHYTHM, false);
        StreamRhythm.tick(presenter, view);
        assertEquals("Twitch's", format);
        assertEquals(90, place.width);
        assertEquals(210, widest);
    }

    @Test
    public void aStreamPastItsUsualLengthSaysSoAndOneWithoutAUsualLengthAddsNothing() {
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn(answer(300));
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        assertEquals("%s · longer than usual", format);
        // Another channel with no past streams: Twitch's own format again.
        channel = "new";
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn(
                "{\"data\":{\"user\":{\"stream\":{\"createdAt\":\"" + iso(System.currentTimeMillis()) + "\"}}}}");
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        assertNull(format);
        // An ended stream adds nothing either.
        channel = "ended";
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn("{\"data\":{\"user\":{\"stream\":null}}}");
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        assertNull(format);
    }

    @Test
    public void anotherChannelGivesTwitchsTimeBackAtOnceEvenWhenItsAskFails() {
        format = "Twitch's";
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        assertEquals("%s · usually 3h", format);
        // The viewer goes to another channel in the same player; its ask fails.
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenThrow(new IOException("offline"));
        channel = "other";
        StreamRhythm.tick(presenter, view);
        assertEquals("Twitch's", format);
        StreamRhythm.tick(presenter, view);
        assertEquals("Twitch's", format);
        assertEquals(90, place.width);
    }

    @Test
    public void aNarrowScreenOrLargeFontGetsTheShortText() {
        screen.screenWidthDp = 360;
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        assertEquals("%s · ~3h", format);
        // 411dp with the font at 1.3 is as narrow as 316dp.
        screen.screenWidthDp = 411;
        screen.fontScale = 1.3f;
        assertTrue(StreamRhythm.narrow(uptime));
        screen.fontScale = 1f;
        StreamRhythm.tick(presenter, view);
        assertEquals("%s · usually 3h", format);
    }

    @Test
    public void eachTickShowsWhatTheRowLeavesRoomFor() {
        // A wide screen, whose row leaves room for the short text only, then for none.
        try (MockedStatic<RowRoom> row = mockStatic(RowRoom.class, CALLS_REAL_METHODS)) {
            row.when(() -> RowRoom.rhythm(uptime)).thenReturn(RowRoom.BRIEF);
            StreamRhythm.tick(presenter, view);
            StreamRhythm.tick(presenter, view);
            assertEquals("%s · ~3h", format);
            format = "Twitch's";
            StreamRhythm.giveBack();
            row.when(() -> RowRoom.rhythm(uptime)).thenReturn(RowRoom.NONE);
            StreamRhythm.tick(presenter, view);
            assertEquals("Twitch's", format);
        }
    }

    @Test
    public void aWidthTwitchGaveInLettersComesBackInLetters() {
        // Twitch's layout sets android:ems: no widest in pixels (-1), four letters.
        widest = -1;
        when(uptime.getMaxEms()).thenReturn(4);
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        assertEquals(Integer.MAX_VALUE, widest);
        Switches.set(Features.PLAYBACK_STREAM_RHYTHM, false);
        StreamRhythm.tick(presenter, view);
        verify(uptime).setMaxEms(4);
        // Neither in pixels nor in letters: nothing to give back.
        Switches.set(Features.PLAYBACK_STREAM_RHYTHM, true);
        widest = -1;
        when(uptime.getMaxEms()).thenReturn(-1);
        StreamRhythm.put(uptime, "%s · z");
        StreamRhythm.giveBack();
        verify(uptime, times(1)).setMaxEms(anyInt());
    }

    @Test
    public void aFailureWhileGivingBackStillLeavesTwitchsScreenGoing() {
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        when(uptime.getFormat()).thenThrow(new IllegalStateException("gone"));
        bridges.when(() -> StreamRhythm.streamOf(presenter)).thenThrow(new IllegalStateException("broken"));
        StreamRhythm.tick(presenter, view);
        assertTrue(Guard.failed(Features.PLAYBACK_STREAM_RHYTHM));
    }

    @Test
    public void aFormatTwitchSetMeanwhileStays() {
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        format = "Twitch's new";
        place.width = 120;
        widest = -1;
        StreamRhythm.giveBack();
        assertEquals("Twitch's new", format);
        assertEquals(120, place.width);
        assertEquals(-1, widest);
        // A Chronometer whose place went keeps none to give back; one with no widest of Twitch's keeps none.
        when(uptime.getLayoutParams()).thenReturn(null);
        StreamRhythm.put(uptime, "%s · x");
        StreamRhythm.giveBack();
        when(uptime.getLayoutParams()).thenReturn(place);
        StreamRhythm.put(uptime, "%s · y");
        when(uptime.getLayoutParams()).thenReturn(null);
        StreamRhythm.giveBack();
        assertEquals(Integer.MAX_VALUE, widest);
    }

    @Test
    public void videosClipsAndScreensWithoutTheControlsAddNothing() {
        bridges.when(() -> StreamRhythm.streamOf(presenter)).thenThrow(new ClassCastException("a video's presenter"));
        StreamRhythm.tick(presenter, view);
        assertNull(StreamRhythm.channelOf(presenter));
        bridges.when(() -> StreamRhythm.streamOf(presenter)).thenReturn(null);
        assertNull(StreamRhythm.channelOf(presenter));
        bridges.when(() -> StreamRhythm.streamOf(presenter)).thenReturn(stream);
        channel = "";
        assertNull(StreamRhythm.channelOf(presenter));
        channel = "nightowl";
        when(root.findViewById(anyInt())).thenReturn(mock(View.class));
        StreamRhythm.tick(presenter, view);
        when(view.getRootView()).thenReturn(null);
        StreamRhythm.tick(presenter, view);
        assertEquals(0, asked);
        verify(uptime, never()).setFormat(anyString());
    }

    @Test
    public void aDeadNetworkAsksNoMoreForThatStreamAndAFailureGivesTheFormatBack() {
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenThrow(new IOException("offline"));
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        assertNull(format);
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenAnswer(call -> {
            asked++;
            return answer(60);
        });
        asked = 0;
        Object next = new Object();
        bridges.when(() -> StreamRhythm.streamOf(next)).thenReturn(stream);
        StreamRhythm.tick(next, view);
        StreamRhythm.tick(next, view);
        assertEquals(1, asked);
        assertEquals("%s · usually 3h", format);
        bridges.when(() -> StreamRhythm.streamOf(next)).thenThrow(new IllegalStateException("broken"));
        StreamRhythm.tick(next, view);
        assertTrue(Guard.failed(Features.PLAYBACK_STREAM_RHYTHM));
        assertNull(format);
    }

    @Test
    public void aFailedAskRetriesAfterTheCooldownAndAKnownAnswerRefreshesAfterKeepMillis() {
        long[] clock = {1_000_000L};
        StreamRhythm.clock = () -> clock[0];
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenThrow(new IOException("offline"));
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        assertNull(format);
        // After RETRY_MILLIS on the same player and channel, it asks again and recovers.
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenAnswer(call -> {
            asked++;
            return answer(130);
        });
        asked = 0;
        clock[0] += StreamRhythm.RETRY_MILLIS;
        StreamRhythm.tick(presenter, view);
        StreamRhythm.tick(presenter, view);
        assertEquals(1, asked);
        assertEquals("%s · usually 3h", format);
        // After KEEP_MILLIS, the same stream refreshes instead of freezing forever.
        gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenAnswer(call -> {
            asked++;
            return answer(240);
        });
        asked = 0;
        clock[0] += StreamRhythm.KEEP_MILLIS;
        StreamRhythm.tick(presenter, view);
        assertEquals(1, asked);
        StreamRhythm.tick(presenter, view);
        assertEquals("%s · longer than usual", format);
    }
}
