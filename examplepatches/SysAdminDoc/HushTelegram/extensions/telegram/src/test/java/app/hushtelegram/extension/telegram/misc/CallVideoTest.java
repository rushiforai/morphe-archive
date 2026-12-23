/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CallVideoTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Somebody in a voice chat, with the names Telegram gives their camera and shared screen. */
    public static final class Participant {
        public String videoEndpoint;
        public String presentationEndpoint;

        Participant(String camera, String screen) {
            videoEndpoint = camera;
            presentationEndpoint = screen;
        }
    }

    /** The call, with whatever videos a test puts in it, that lists what's asked of it. */
    private final class Call implements CallVideo.Host {
        Object service = new Object();
        final List<CallVideo.Source> live = new ArrayList<>();
        final List<String> asked = new ArrayList<>();
        final List<Consumer<Object>> takers = new ArrayList<>();
        boolean refuses;

        @Override public Object service() {
            assertSame(Looper.getMainLooper(), Looper.myLooper());
            return service;
        }

        @Override public List<CallVideo.Source> live(Object of) {
            assertSame(service, of);
            return new ArrayList<>(live);
        }

        @Override public Object sink(Consumer<Object> taker) {
            takers.add(taker);
            return "sink " + takers.size();
        }

        @Override public boolean add(Object of, CallVideo.Source source, Object sink) {
            asked.add((refuses ? "refused " : "add ") + source.key);
            return !refuses;
        }

        @Override public void remove(Object of, CallVideo.Source source, Object sink) {
            assertSame(service, of);
            asked.add("remove " + source.key);
        }

        @Override public Object graphics() {
            return "graphics";
        }

        String asked() {
            String all = String.join(", ", asked);
            asked.clear();
            return all;
        }
    }

    private static final CallVideo.Source ALEX = new CallVideo.Source("alex", "Alex Kim", false, new Participant("alex", null));
    private static final CallVideo.Source SLIDES = new CallVideo.Source("slides", "Alex Kim", true, new Participant(null, "slides"));
    private static final CallVideo.Source SAM = new CallVideo.Source("sam", "", false, new Participant("sam", null));

    private final Call call = new Call();
    private CallVideo.Host realHost;
    private CallVideo.Films realFilms;
    private LongSupplier realClock;
    private final List<CallFilm> films = new ArrayList<>();
    private final List<File> pictures = new ArrayList<>();
    private final List<Object> frames = Collections.synchronizedList(new ArrayList<>());
    private long now = 10_000;

    @Before public void setUp() {
        realHost = CallVideo.host;
        realFilms = CallVideo.films;
        realClock = CallRecorder.clock;
        CallVideo.host = call;
        CallRecorder.clock = () -> now;
        CallVideo.films = (picture, over) -> {
            pictures.add(picture);
            CallFilm film = new CallFilm(picture, new CallFilm.Frames() {
                @Override public void retain(Object frame) {
                    frames.add(frame);
                }

                @Override public void release(Object frame) { }

                @Override public int width(Object frame) {
                    return 640;
                }

                @Override public int height(Object frame) {
                    return 360;
                }
            }, (file, width, height) -> { throw new AssertionError("no picture is drawn here"); }, (a, b, c) -> { }, () -> now, over);
            films.add(film);
            return film;
        };
        CallVideo.resetForTests();
        PatchFamilyForTests.installed(PatchFamily.Capability.CALL_VIDEO_RECORDING);
        Settings.RECORD_CALLS_VIDEO.save(true);
        HookStatus.clear();
    }

    @After public void tearDown() {
        for (CallFilm film : films) film.abandon();
        ShadowLooper.idleMainLooper();
        CallVideo.resetForTests();
        CallVideo.host = realHost;
        CallVideo.films = realFilms;
        CallRecorder.clock = realClock;
        Settings.RECORD_CALLS_VIDEO.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        PauseForTests.resume();
        HookStatus.clear();
    }

    private CallRecorder.Film record() {
        CallRecorder.Film film = CallVideo.open(new File("call-7.m4a"));
        ShadowLooper.idleMainLooper();
        return film;
    }

    /** A second passes, the time between two looks at the call. */
    private void later() {
        now += CallVideo.LOOK_MS;
        ShadowLooper.idleMainLooper(CallVideo.LOOK_MS, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    @Test public void offByDefaultAndOffLeavesTheCallAlone() {
        Settings.RECORD_CALLS_VIDEO.resetToDefault();
        assertFalse(Settings.RECORD_CALLS_VIDEO.get());
        call.live.add(ALEX);
        assertFalse(CallVideo.on());
        assertNull(record());
        CallVideo.ask(Robolectric.buildActivity(Activity.class).setup().get());
        later();
        assertEquals("", call.asked());
        assertTrue(films.isEmpty());
        assertNull(ShadowDialog.getLatestDialog());
        Settings.RECORD_CALLS_VIDEO.save(true);
        PatchFamilyForTests.installed();
        assertFalse("a build without the hooks", CallVideo.on());
        PatchFamilyForTests.installed(PatchFamily.Capability.CALL_VIDEO_RECORDING);
        assertTrue(CallVideo.on());
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertFalse("paused", CallVideo.on());
        assertNull(record());
    }

    @Test public void aRecordingTakesTheFirstVideoAndPutsItBackAtItsEnd() {
        call.live.add(ALEX);
        call.live.add(SAM);
        CallRecorder.Film film = record();
        assertNotNull(film);
        assertEquals("call-7.mp4", pictures.get(0).getName());
        assertEquals("add alex", call.asked());
        later();
        assertEquals("the same one stays", "", call.asked());
        film.heard(now, 480);
        call.takers.get(0).accept("frame");
        assertEquals(Collections.singletonList("frame"), frames);
        film.abandon();
        ShadowLooper.idleMainLooper();
        assertEquals("remove alex", call.asked());
        call.takers.get(0).accept("late");
        assertEquals("nothing more gets through", 1, frames.size());
        later();
        assertEquals("", call.asked());
    }

    @Test public void theFilmFollowsWhoeverIsOnStage() {
        call.live.addAll(Arrays.asList(ALEX, SLIDES, SAM));
        // On stage before the recording began.
        CallVideo.stage(SAM.participant, 1, 0);
        record();
        assertEquals("add sam", call.asked());
        // Telegram takes one off and puts the next on in one go.
        CallVideo.stage(SAM.participant, 0, 0);
        CallVideo.stage(SLIDES.participant, 1, 1);
        ShadowLooper.idleMainLooper();
        assertEquals("remove sam, add slides", call.asked());
        // Nobody on stage: the film stays where it was.
        CallVideo.stage(SLIDES.participant, 0, 1);
        ShadowLooper.idleMainLooper();
        assertEquals("", call.asked());
        // Taking off one that isn't there changes nothing, and neither does one with no video.
        CallVideo.stage(ALEX.participant, 1, 0);
        CallVideo.stage(SAM.participant, 0, 0);
        CallVideo.stage(new Participant(null, null), 1, 0);
        CallVideo.stage(null, 1, 0);
        ShadowLooper.idleMainLooper();
        assertEquals("remove slides, add alex", call.asked());
        assertFalse(report(), report().contains("threw"));
    }

    @Test public void aVideoThatEndsMovesTheFilmToTheNextOneAndANewOneIsPickedUp() {
        call.live.addAll(Arrays.asList(ALEX, SAM));
        record();
        call.asked();
        call.live.remove(ALEX);
        later();
        assertEquals("remove alex, add sam", call.asked());
        call.live.clear();
        later();
        assertEquals("remove sam", call.asked());
        later();
        assertEquals("", call.asked());
        call.live.add(ALEX);
        later();
        assertEquals("add alex", call.asked());
    }

    @Test public void aVideoTheCallCantGiveYetIsAskedForAgain() {
        call.live.add(ALEX);
        call.refuses = true;
        record();
        later();
        assertEquals("refused alex, refused alex", call.asked());
        call.refuses = false;
        later();
        assertEquals("add alex", call.asked());
    }

    @Test public void aCallThatEndedTakesItsReceiverAlong() {
        call.live.add(ALEX);
        record();
        call.asked();
        call.service = null;
        later();
        assertEquals("there's no call to take it back from", "", call.asked());
        call.service = new Object();
        later();
        assertEquals("the next call's video", "add alex", call.asked());
        // Straight from one call to the next.
        call.service = new Object();
        later();
        assertEquals("add alex", call.asked());
    }

    @Test public void turningTheSwitchOffMidCallStopsTheVideoAndLeavesTheFilmToEndWithTheSound() {
        call.live.add(ALEX);
        record();
        call.asked();
        Settings.RECORD_CALLS_VIDEO.save(false);
        later();
        assertEquals("remove alex", call.asked());
        Settings.RECORD_CALLS_VIDEO.save(true);
        later();
        assertEquals("add alex", call.asked());
    }

    private static List<Button> rows() {
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull(dialog);
        assertTrue(dialog.isShowing());
        List<Button> rows = new ArrayList<>();
        buttons(dialog.getWindow().getDecorView(), rows);
        return rows;
    }

    private static void buttons(View view, List<Button> into) {
        if (view instanceof Button) into.add((Button) view);
        if (!(view instanceof ViewGroup)) return;
        for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) buttons(((ViewGroup) view).getChildAt(i), into);
    }

    private static Button row(String label) {
        for (Button row : rows()) if (label.contentEquals(row.getText())) return row;
        throw new AssertionError("no row " + label);
    }

    @Test public void severalVideosAndNoneOnStageAskWhichOne() {
        call.live.addAll(Arrays.asList(ALEX, SLIDES, SAM));
        CallVideo.ask(Robolectric.buildActivity(Activity.class).setup().get());
        record();
        List<String> labels = new ArrayList<>();
        for (Button row : rows()) labels.add(String.valueOf(row.getText()));
        String alex = L10n.isolate("Alex Kim");
        assertTrue(labels.toString(), labels.containsAll(Arrays.asList(alex + ", camera", alex + ", shared screen", "Unknown, camera", "Sound only")));
        later();
        assertEquals("nothing is filmed while it asks", "", call.asked());
        row(alex + ", shared screen").performClick();
        ShadowLooper.idleMainLooper();
        assertEquals("add slides", call.asked());
        // Somebody put on stage later is what's being watched, so the film goes there and back.
        CallVideo.stage(SAM.participant, 1, 0);
        ShadowLooper.idleMainLooper();
        assertEquals("remove slides, add sam", call.asked());
        CallVideo.stage(SAM.participant, 0, 0);
        ShadowLooper.idleMainLooper();
        assertEquals("remove sam, add slides", call.asked());
    }

    @Test public void soundOnlyIsKeptToEvenWithSomeoneOnStageUntilTheNextRecording() {
        call.live.addAll(Arrays.asList(ALEX, SAM));
        CallVideo.ask(Robolectric.buildActivity(Activity.class).setup().get());
        CallRecorder.Film film = record();
        row("Sound only").performClick();
        ShadowLooper.idleMainLooper();
        CallVideo.stage(SAM.participant, 1, 0);
        later();
        assertEquals("", call.asked());
        film.abandon();
        ShadowLooper.idleMainLooper();
        record();
        assertEquals("add sam", call.asked());
    }

    @Test public void aChooserLeftAloneOrDismissedTakesTheFirst() {
        call.live.addAll(Arrays.asList(ALEX, SAM));
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        CallVideo.ask(activity);
        CallRecorder.Film film = record();
        ShadowDialog.getLatestDialog().dismiss();
        ShadowLooper.idleMainLooper();
        assertEquals("add alex", call.asked());
        film.abandon();
        ShadowLooper.idleMainLooper();
        call.asked();
        CallVideo.ask(activity);
        record();
        for (long waited = 0; waited < CallVideo.ANSWER_MS; waited += CallVideo.LOOK_MS) {
            assertEquals("", call.asked());
            later();
        }
        assertEquals("add alex", call.asked());
        row("Unknown, camera").performClick();
        ShadowLooper.idleMainLooper();
        assertEquals("a late answer still counts", "remove alex, add sam", call.asked());
    }

    @Test public void oneVideoOrOneOnStageNeedsNoQuestion() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        CallVideo.ask(activity);
        call.live.add(ALEX);
        CallVideo.ask(activity);
        call.live.add(SAM);
        CallVideo.stage(SAM.participant, 1, 0);
        CallVideo.ask(activity);
        assertNull(ShadowDialog.getLatestDialog());
    }
}
