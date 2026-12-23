/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CallFilmTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    /** A frame of the call's video that knows how often it's held. */
    private static final class Frame {
        final int width;
        final int height;
        final AtomicInteger holds = new AtomicInteger();
        final AtomicInteger retained = new AtomicInteger();

        Frame(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    private static final CallFilm.Frames FRAMES = new CallFilm.Frames() {
        @Override public void retain(Object frame) {
            ((Frame) frame).holds.incrementAndGet();
            ((Frame) frame).retained.incrementAndGet();
        }

        @Override public void release(Object frame) {
            ((Frame) frame).holds.decrementAndGet();
        }

        @Override public int width(Object frame) {
            return ((Frame) frame).width;
        }

        @Override public int height(Object frame) {
            return ((Frame) frame).height;
        }
    };

    /** An encoder that lists its pictures as "at us" and can be told to stop or to be slow. */
    private final class Pictures implements CallFilm.Encoder {
        final int width;
        final int height;
        final List<Long> at = Collections.synchronizedList(new ArrayList<>());
        final List<String> what = Collections.synchronizedList(new ArrayList<>());
        boolean finished;
        boolean abandoned;

        Pictures(int width, int height) {
            this.width = width;
            this.height = height;
        }

        @Override public int width() {
            return width;
        }

        @Override public int height() {
            return height;
        }

        @Override public void frame(Object frame, int[] box, long us, Runnable drawn) throws Exception {
            if (failFrames) throw new IllegalStateException("the encoder died");
            assertEquals("held while it's drawn", 1, ((Frame) frame).holds.get());
            drawn.run();
            assertEquals("let go before the encoder is waited for", 0, ((Frame) frame).holds.get());
            CountDownLatch wait = slow;
            if (wait != null) {
                reached.countDown();
                assertTrue(wait.await(10, TimeUnit.SECONDS));
            }
            at.add(us);
            what.add(((Frame) frame).width + "x" + ((Frame) frame).height + " in " + Arrays.toString(box));
        }

        @Override public void black(long us) {
            at.add(us);
            what.add("black");
        }

        @Override public boolean finish() throws IOException {
            finished = true;
            if (failFinish) throw new IOException("the encoder never finished");
            return !at.isEmpty();
        }

        @Override public void abandon() {
            abandoned = true;
        }
    }

    private volatile long now = 10_000;
    private volatile boolean failFrames;
    private volatile boolean failFinish;
    private volatile CountDownLatch slow;
    private final CountDownLatch reached = new CountDownLatch(1);
    private final List<Pictures> opened = Collections.synchronizedList(new ArrayList<>());
    private final List<String> joined = new ArrayList<>();
    private final List<CallFilm> over = new ArrayList<>();
    private final List<CallFilm> films = new ArrayList<>();
    private CallFilm.Room realRoom;
    private File picture;

    @Before public void setUp() throws IOException {
        realRoom = CallFilm.room;
        picture = folder.newFile("call-7.mp4");
        HookStatus.clear();
        ShadowToast.reset();
    }

    @After public void tearDown() {
        CallFilm.room = realRoom;
        for (CallFilm film : films) film.abandon();
        HookStatus.clear();
    }

    private CallFilm film() {
        CallFilm film = new CallFilm(picture, FRAMES, (file, width, height) -> {
            assertEquals(picture, file);
            Pictures pictures = new Pictures(width, height);
            opened.add(pictures);
            return pictures;
        }, (pictures, sound, out) -> {
            joined.add(pictures.getName() + " + " + sound.getName() + " > " + out.getName());
            Files.write(out.toPath(), new byte[]{1});
        }, () -> now, over::add);
        films.add(film);
        return film;
    }

    /** The sound's file holds [ms] of sound at [at]. */
    private static void heard(CallFilm film, long at, long ms) {
        film.heard(at, ms * CallMixer.RATE / 1000);
    }

    /** A frame at [at], drawn before this returns. */
    private Frame show(CallFilm film, long at, int width, int height) throws InterruptedException {
        now = at;
        Frame frame = new Frame(width, height);
        film.take(frame);
        assertTrue(film.settledForTests());
        assertEquals("nothing keeps a frame", 0, frame.holds.get());
        return frame;
    }

    private Pictures pictures() {
        assertEquals(1, opened.size());
        return opened.get(0);
    }

    private String toast() {
        ShadowLooper.idleMainLooper();
        return ShadowToast.getTextOfLatestToast();
    }

    @Test public void aPictureGoesWhereTheSoundWasWhenItWasShown() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 4_000);
        show(film, 10_200, 1280, 720);
        show(film, 10_240, 1280, 720);
        // The film starts with the sound, so what came before the first picture is black.
        assertEquals(Arrays.asList(0L, 4_200_000L, 4_240_000L), pictures().at);
        assertEquals("black", pictures().what.get(0));
        assertEquals("1280x720 in [0, 0, 1280, 720]", pictures().what.get(1));
    }

    @Test public void nothingIsTakenWithoutSoundToKeepInStepWith() throws Exception {
        CallFilm film = film();
        assertEquals("before the first block", 0, show(film, 10_000, 1280, 720).retained.get());
        heard(film, 10_000, 1_000);
        assertEquals(1, show(film, 10_000 + CallFilm.SILENT_MS, 1280, 720).retained.get());
        assertEquals("the sound stopped", 0, show(film, 10_001 + CallFilm.SILENT_MS, 1280, 720).retained.get());
    }

    @Test public void aPauseIsLeftOutOfThePictureToo() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 1_000);
        show(film, 10_100, 1280, 720);
        film.paused();
        assertEquals("paused", 0, show(film, 10_200, 1280, 720).retained.get());
        // A minute later it goes on from where the sound left off.
        heard(film, 70_000, 1_200);
        show(film, 70_000, 1280, 720);
        assertEquals(Arrays.asList(0L, 1_100_000L, 1_200_000L), pictures().at);
    }

    @Test public void theClockSmoothsTheSoundsJitterAndFollowsARealGapAtOnce() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 1_000);
        // Eight milliseconds late: an eighth of it is believed.
        heard(film, 10_108, 1_100);
        show(film, 10_108, 1280, 720);
        assertEquals(1_107_000L, (long) pictures().at.get(1));
        // The sound lost a second: from here the picture is a second earlier in the film than it would have been.
        heard(film, 11_200, 1_200);
        show(film, 11_200, 1280, 720);
        assertEquals(1_200_000L, (long) pictures().at.get(2));
        // And it never goes back.
        heard(film, 12_200, 1_100);
        show(film, 12_200, 1280, 720);
        assertEquals(3, pictures().at.size());
    }

    @Test public void framesThatComeTooSoonAreLeftOut() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 0);
        for (int ms = 0; ms <= 100; ms += 10) show(film, 10_000 + ms, 1280, 720);
        assertEquals(Arrays.asList(0L, 30_000L, 60_000L, 90_000L), pictures().at);
        assertEquals("no black before a picture at the very start", "1280x720 in [0, 0, 1280, 720]", pictures().what.get(0));
    }

    @Test public void aFrameThatComesWhileTheEncoderIsBusyIsLeftOutAndTheCallNeverWaits() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 0);
        slow = new CountDownLatch(1);
        film.take(new Frame(1280, 720));
        assertTrue(reached.await(10, TimeUnit.SECONDS));
        // The encoder is stuck. Every one of these comes back at once, and isn't held.
        for (int i = 1; i <= 10; i++) {
            now = 10_000 + i * 40;
            Frame late = new Frame(1280, 720);
            film.take(late);
            assertEquals(0, late.retained.get());
        }
        CountDownLatch stuck = slow;
        slow = null;
        stuck.countDown();
        assertTrue(film.settledForTests());
        show(film, 10_440, 1280, 720);
        assertEquals(Arrays.asList(0L, 440_000L), pictures().at);
    }

    @Test public void theFilmTakesTheBiggestSizeOfTheFirstTwoSecondsAndStartsWithTheVideo() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 5_000);
        show(film, 10_100, 320, 180);
        heard(film, 11_000, 6_000);
        show(film, 11_000, 640, 360);
        heard(film, 12_000, 7_000);
        show(film, 12_000, 480, 270);
        assertTrue("still waiting for the size", opened.isEmpty());
        heard(film, 12_100, 7_100);
        show(film, 12_100, 480, 270);
        assertEquals(640, pictures().width);
        assertEquals(360, pictures().height);
        show(film, 12_140, 480, 270);
        // The picture it settled on stands in from when the video began.
        assertEquals(Arrays.asList(0L, 5_100_000L, 7_140_000L), pictures().at);
        assertEquals("480x270 in [0, 0, 640, 360]", pictures().what.get(1));
    }

    @Test public void aVideoThatEndsBeforeItHasASizeLeavesTheNextOneToStartAfresh() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 0);
        show(film, 10_000, 960, 540);
        film.black();
        assertTrue(film.settledForTests());
        heard(film, 30_000, 20_000);
        show(film, 30_000, 640, 360);
        assertTrue(opened.isEmpty());
        heard(film, 32_000, 22_000);
        show(film, 32_000, 640, 360);
        assertEquals(640, pictures().width);
        assertEquals(Arrays.asList(0L, 20_000_000L), pictures().at);
    }

    @Test public void aVideoThatEndsGoesBlackUntilTheNextOne() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 0);
        show(film, 10_000, 1280, 720);
        now = 10_300;
        film.black();
        assertTrue(film.settledForTests());
        show(film, 10_400, 720, 1280);
        assertEquals(Arrays.asList(0L, 300_000L, 400_000L), pictures().at);
        assertEquals("black", pictures().what.get(1));
        assertEquals("upright in a wide film", "720x1280 in [438, 0, 404, 720]", pictures().what.get(2));
    }

    @Test public void aPictureOfAnotherShapeIsFittedWholeAndCentered() {
        assertArrayEquals(new int[]{0, 0, 1280, 720}, CallFilm.box(1280, 720, 640, 360));
        assertArrayEquals(new int[]{0, 420, 720, 440}, CallFilm.box(720, 1280, 1280, 782));
        assertArrayEquals(new int[]{160, 0, 960, 720}, CallFilm.box(1280, 720, 640, 480));
        assertArrayEquals("a sliver still shows", new int[]{0, 359, 1280, 2}, CallFilm.box(1280, 720, 5000, 1));
    }

    @Test public void anEncoderThatDiesEndsTheFilmAndSaysTheSoundIsStillSaved() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 0);
        show(film, 10_000, 1280, 720);
        failFrames = true;
        show(film, 10_040, 1280, 720);
        assertTrue(pictures().abandoned);
        assertFalse(picture.exists());
        assertEquals(L10n.t("Couldn't record the video. The sound is still saved."), toast());
        failFrames = false;
        show(film, 10_080, 1280, 720);
        assertEquals("it stays ended", 1, opened.size());
        assertEquals(1, pictures().at.size());
        assertNull(film.finish(new File(folder.getRoot(), "call-7.m4a")));
        assertTrue(joined.isEmpty());
    }

    @Test public void aFinishedFilmIsJoinedWithTheSoundAndItsOwnFileGoes() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 0);
        show(film, 10_000, 1280, 720);
        File whole = film.finish(new File(folder.getRoot(), "call-7.m4a"));
        assertEquals("call-7-whole.mp4", whole.getName());
        assertTrue(whole.isFile());
        assertFalse(picture.exists());
        assertEquals(Collections.singletonList("call-7.mp4 + call-7.m4a > call-7-whole.mp4"), joined);
        assertTrue(pictures().finished);
        assertEquals(Collections.singletonList(film), over);
        Frame late = new Frame(1280, 720);
        now = 10_100;
        film.take(late);
        assertEquals(0, late.holds.get());
        assertEquals(0, late.retained.get());
    }

    @Test public void aCallWithNoVideoHasNoFilm() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 0);
        assertNull(film.finish(new File(folder.getRoot(), "call-7.m4a")));
        assertTrue(opened.isEmpty());
        assertTrue(joined.isEmpty());
        assertNull(toast());
    }

    @Test public void anEncoderThatNeverFinishesCostsOnlyThePicture() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 0);
        show(film, 10_000, 1280, 720);
        failFinish = true;
        assertNull(film.finish(new File(folder.getRoot(), "call-7.m4a")));
        assertEquals(L10n.t("Couldn't record the video. The sound is still saved."), toast());
        assertFalse(picture.exists());
    }

    @Test public void aJoinThatFailsLeavesNothingBehindAndSaysSo() throws Exception {
        CallFilm film = new CallFilm(picture, FRAMES, (file, width, height) -> new Pictures(width, height), (pictures, sound, out) -> {
            Files.write(out.toPath(), new byte[]{1});
            throw new IOException("no space left");
        }, () -> now, over::add);
        films.add(film);
        heard(film, 10_000, 0);
        show(film, 10_000, 1280, 720);
        try {
            film.finish(new File(folder.getRoot(), "call-7.m4a"));
            fail("the join failed");
        } catch (IOException expected) {
            assertEquals("no space left", expected.getMessage());
        }
        assertEquals(Collections.emptyList(), Arrays.asList(folder.getRoot().list()));
    }

    @Test public void aFilmLetGoLeavesNoFile() throws Exception {
        CallFilm film = film();
        heard(film, 10_000, 0);
        show(film, 10_000, 1280, 720);
        film.abandon();
        for (int i = 0; i < 100 && picture.exists(); i++) Thread.sleep(20);
        assertFalse(picture.exists());
        assertTrue(pictures().abandoned);
        assertEquals(Collections.singletonList(film), over);
    }

    @Test public void aPhoneThatsNearlyFullKeepsWhatItFilmedAndGoesOnWithTheSound() throws Exception {
        CallFilm.room = file -> false;
        CallFilm film = film();
        for (int i = 0; i < CallFilm.CHECK_ROOM + 5; i++) {
            heard(film, 10_000 + i * 40L, i * 40L);
            show(film, 10_000 + i * 40L, 1280, 720);
        }
        assertEquals(CallFilm.CHECK_ROOM + 1, pictures().at.size());
        assertEquals("black", pictures().what.get(CallFilm.CHECK_ROOM));
        assertEquals(L10n.t("The phone is almost full. Only the sound is still recorded."), toast());
        assertFalse(pictures().abandoned);
        assertTrue(film.finish(new File(folder.getRoot(), "call-7.m4a")).isFile());
    }
}
