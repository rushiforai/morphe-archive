package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.net.ConnectivityManager;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.App;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** The quality an unsaved read starts at, and the name the player is asked for. */
public class DefaultQualityTest {
    private static final int WIFI = Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_WIFI;
    private static final int MOBILE = Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_MOBILE;

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
        choices(Features.CHOICE_DEFAULT.clone());
        for (String name : new String[] {"given", "resolved"}) {
            Field field = DefaultQuality.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, null);
        }
        DefaultQuality.DEFAULTED.clear();
        DefaultQuality.SAVED.clear();
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private static void choices(String[] values) throws ReflectiveOperationException {
        Field chosen = Settings.class.getDeclaredField("chosen");
        chosen.setAccessible(true);
        chosen.set(null, values);
    }

    private static void choose(String wifi, String mobile) throws ReflectiveOperationException {
        String[] values = Features.CHOICE_DEFAULT.clone();
        values[WIFI] = wifi;
        values[MOBILE] = mobile;
        choices(values);
    }

    /** What the player reads under [key] when nothing is saved, on a network that is [metered] or not. */
    private static String read(String key, String fallback, boolean metered) {
        try (MockedStatic<DefaultQuality> quality = mockStatic(DefaultQuality.class, CALLS_REAL_METHODS)) {
            quality.when(DefaultQuality::metered).thenReturn(metered);
            quality.when(() -> DefaultQuality.stored(any(), any(), any())).thenAnswer(call -> call.getArgument(2));
            return DefaultQuality.read(new Object(), key, fallback);
        }
    }

    /** An IVS quality as the bridges read it: name, height, frame rate, bitrate. */
    private static final class Quality {
        final String name;
        final int height, bitrate;
        final float rate;

        Quality(String name, int height, float rate, int bitrate) {
            this.name = name;
            this.height = height;
            this.rate = rate;
            this.bitrate = bitrate;
        }
    }

    private static final List<Quality> STREAM = Arrays.asList(new Quality("audio_only", 0, 0, 160), new Quality("1080p60", 1080, 60, 8000),
            new Quality("720p60", 720, 59.94f, 3500), new Quality("480p", 480, 30, 1400), new Quality("160p", 160, 30, 230));

    /** What the player's choice by name ends up asking for, when it is asked for [wanted] on [STREAM]. */
    private static List<String> pick(String wanted, List<Quality> qualities) {
        List<String> asked = new ArrayList<>();
        try (MockedStatic<DefaultQuality> quality = mockStatic(DefaultQuality.class, CALLS_REAL_METHODS)) {
            quality.when(() -> DefaultQuality.player(any())).thenReturn(new Object());
            quality.when(() -> DefaultQuality.qualities(any())).thenReturn(new LinkedHashSet<>(qualities));
            quality.when(() -> DefaultQuality.name(any())).thenAnswer(call -> ((Quality) call.getArgument(0)).name);
            quality.when(() -> DefaultQuality.height(any())).thenAnswer(call -> ((Quality) call.getArgument(0)).height);
            quality.when(() -> DefaultQuality.framerate(any())).thenAnswer(call -> ((Quality) call.getArgument(0)).rate);
            quality.when(() -> DefaultQuality.bitrate(any())).thenAnswer(call -> ((Quality) call.getArgument(0)).bitrate);
            quality.when(() -> DefaultQuality.select(any(), any(), anyBoolean())).thenAnswer(call -> asked.add(call.getArgument(1)));
            if (!DefaultQuality.pick(new Object(), wanted, true)) asked.add(wanted);
        }
        return asked;
    }

    @Test
    public void onAnUnsavedQualityStartsAtTheChosenOne() throws ReflectiveOperationException {
        assertEquals("source", read("video_quality_live", "auto", false));
        choose("720p60", "same");
        assertEquals("720p60", read("video_quality_vod", "auto", true));
        choose("1080p60", "360p");
        assertEquals("1080p60", read("video_quality_live", "auto", false));
        assertEquals("360p", read("video_quality_live", "auto", true));
    }

    @Test
    public void otherReadsAreLeftAlone() {
        assertEquals("480p30", read("video_quality_clip", "480p30", false));
        assertEquals("auto", read("chat_height", "auto", false));
        assertEquals("auto", read(null, "auto", false));
    }

    @Test
    public void offAndOnFailureTwitchStartsAtAuto() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PLAYBACK_DEFAULT_QUALITY] = false;
        switches(values);
        assertEquals("auto", read("video_quality_live", "auto", false));
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PLAYBACK_DEFAULT_QUALITY));
        assertEquals("auto", read("video_quality_live", "auto", false));
        assertTrue(Guard.failed(Features.PLAYBACK_DEFAULT_QUALITY));
    }

    @Test
    public void theDefaultGivenIsTheBestQualityAtOrBelowIt() throws ReflectiveOperationException {
        for (String[] want : new String[][] {{"source", "1080p60"}, {"1080p60", "1080p60"}, {"1080p", "720p60"}, {"720p60", "720p60"},
                {"720p", "480p"}, {"360p", "160p"}, {"160p", "160p"}}) {
            choose(want[0], "same");
            read("video_quality_live", "auto", false);
            assertEquals(want[0], Arrays.asList(want[1]), pick(want[0], STREAM));
        }
        choose("160p", "same");
        read("video_quality_live", "auto", false);
        assertEquals(Arrays.asList("480p"), pick("160p", STREAM.subList(1, 4)));
    }

    @Test
    public void laterReadsGiveTheNameItWasResolvedTo() throws ReflectiveOperationException {
        assertEquals("source", read("video_quality_live", "auto", false));
        assertEquals(Arrays.asList("1080p60"), pick("source", STREAM));
        assertEquals("1080p60", read("video_quality_live", "auto", false));
        assertEquals(Arrays.asList("1080p60"), pick("1080p60", STREAM));
        // Another video without that name: the choice is resolved again.
        assertEquals(Arrays.asList("720p60"), pick("1080p60", STREAM.subList(2, 5)));
        assertEquals("720p60", read("video_quality_live", "auto", false));
        choose("480p", "same");
        assertEquals("480p", read("video_quality_live", "auto", false));
    }

    /** What the player reads under [key] when the viewer saved [saved] (a string of the store's own). */
    private static String readSaved(String key, String saved) {
        try (MockedStatic<DefaultQuality> quality = mockStatic(DefaultQuality.class, CALLS_REAL_METHODS)) {
            quality.when(DefaultQuality::metered).thenReturn(false);
            quality.when(() -> DefaultQuality.stored(any(), any(), any())).thenReturn(new String(saved));
            return DefaultQuality.read(new Object(), key, "auto");
        }
    }

    @Test
    public void aSavedQualityOfTheResolvedNameStaysTheViewers() {
        // ViolaTV's default "source" resolves to 1080p60 on this stream.
        assertEquals("source", read("video_quality_live", "auto", false));
        assertEquals(Arrays.asList("1080p60"), pick("source", STREAM));
        // The viewer saves 1080p60 in Twitch's list; the next stream has 1440p60: 1080p60 is what plays.
        List<Quality> better = new ArrayList<>(STREAM);
        better.add(new Quality("1440p60", 1440, 60, 12000));
        assertEquals("1080p60", readSaved("video_quality_live", "1080p60"));
        assertEquals(Arrays.asList("1080p60"), pick("1080p60", better));
        // Nothing saved again: ViolaTV's default resolves on the better stream.
        assertEquals("1080p60", read("video_quality_live", "auto", false));
        assertEquals(Arrays.asList("1440p60"), pick("1080p60", better));
    }

    @Test
    public void anotherKeysDefaultLeavesTheViewersSavedQualityTheirs() {
        // One flag for all keys: the video key's default, read in between, made the live key's saved 1080p60
        // ViolaTV's, and it turned into a better quality (QA 1.1.0, Q13b).
        assertEquals("source", read("video_quality_live", "auto", false));
        assertEquals(Arrays.asList("1080p60"), pick("source", STREAM));
        List<Quality> better = new ArrayList<>(STREAM);
        better.add(new Quality("1440p60", 1440, 60, 12000));
        assertEquals("1080p60", readSaved("video_quality_live", "1080p60"));
        // The video key is given the default itself, not the name the viewer saved for live (QA 1.1.0, Q13c).
        assertEquals("source", read("video_quality_vod", "auto", false));
        assertEquals(Arrays.asList("1080p60"), pick("1080p60", better));
    }

    @Test
    public void theDefaultsOwnNameResolvesDownThoughAnotherKeySavedItAndASavedOneAloneIsLeftToTwitch() throws ReflectiveOperationException {
        // The default 1080p60, saved for videos too: on a stream up to 720p60 the live default stayed unresolved (QA 1.1.0, Q13c).
        choose("1080p60", "same");
        List<Quality> lower = Arrays.asList(new Quality("720p60", 720, 60, 3500), new Quality("480p", 480, 30, 1400));
        assertEquals("1080p60", readSaved("video_quality_vod", "1080p60"));
        assertEquals(Arrays.asList("1080p60"), pick("1080p60", lower));
        assertEquals("1080p60", read("video_quality_live", "auto", false));
        assertEquals(Arrays.asList("720p60"), pick("1080p60", lower));
        // Saved for live too, no key on the default: the saved name is Twitch's to play.
        assertEquals("1080p60", readSaved("video_quality_live", "1080p60"));
        assertEquals(Arrays.asList("1080p60"), pick("1080p60", lower));
    }

    @Test
    public void anotherKeysSavedQualityLeavesTheDefaultFreeToResolve() {
        // The video key saved 1080p60; the live default "source" resolved to 1080p60 once, and stayed at it on every
        // stream after, a better quality or not (QA 1.1.0, Q13c).
        assertEquals("1080p60", readSaved("video_quality_vod", "1080p60"));
        assertEquals("source", read("video_quality_live", "auto", false));
        assertEquals(Arrays.asList("1080p60"), pick("source", STREAM));
        List<Quality> better = new ArrayList<>(STREAM);
        better.add(new Quality("1440p60", 1440, 60, 12000));
        assertEquals("source", read("video_quality_live", "auto", false));
        assertEquals(Arrays.asList("1440p60"), pick("source", better));
    }

    @Test
    public void aSavedQualityOrAnUnknownStreamIsLeftToTwitch() throws ReflectiveOperationException {
        choose("720p", "same");
        read("video_quality_live", "auto", false);
        assertEquals(Arrays.asList("720p60"), pick("720p60", STREAM));
        assertEquals(Arrays.asList("720p"), pick("720p", Arrays.asList()));
        assertEquals(Arrays.asList("auto"), pick("auto", STREAM));
        choose("source", "same");
        read("video_quality_live", "auto", false);
        try (MockedStatic<DefaultQuality> quality = mockStatic(DefaultQuality.class, CALLS_REAL_METHODS)) {
            quality.when(() -> DefaultQuality.player(any())).thenReturn(null);
            quality.when(() -> DefaultQuality.qualities(any())).thenReturn(null);
            assertFalse(DefaultQuality.pick(new Object(), "source", true));
        }
        assertFalse(DefaultQuality.pick(new Object(), null, true));
    }

    @Test
    public void aFailedPickLeavesTheNameToTwitch() throws ReflectiveOperationException {
        read("video_quality_live", "auto", false);
        try (MockedStatic<DefaultQuality> quality = mockStatic(DefaultQuality.class, CALLS_REAL_METHODS)) {
            quality.when(() -> DefaultQuality.player(any())).thenThrow(new IllegalStateException("no player"));
            assertFalse(DefaultQuality.pick(new Object(), "source", true));
        }
        assertTrue(Guard.failed(Features.PLAYBACK_DEFAULT_QUALITY));
        assertEquals(null, DefaultQuality.best(STREAM, "best"));
    }

    @Test
    public void meteredComesFromTheActiveNetwork() {
        try (MockedStatic<App> app = mockStatic(App.class)) {
            app.when(App::context).thenReturn(null);
            assertFalse(DefaultQuality.metered());
            Context context = mock(Context.class);
            ConnectivityManager connectivity = mock(ConnectivityManager.class);
            when(context.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(connectivity);
            when(connectivity.isActiveNetworkMetered()).thenReturn(true);
            app.when(App::context).thenReturn(context);
            assertTrue(DefaultQuality.metered());
            when(context.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(null);
            assertFalse(DefaultQuality.metered());
        }
    }
}
