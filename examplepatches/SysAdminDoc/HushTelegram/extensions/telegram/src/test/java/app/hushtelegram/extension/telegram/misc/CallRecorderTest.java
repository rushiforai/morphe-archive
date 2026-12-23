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

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.net.Uri;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CallRecorderTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Ten milliseconds of one side at 48 kHz, WebRTC's block. */
    private static final int BLOCK = CallMixer.RATE / 100;
    private static final long CALL_STARTED = new GregorianCalendar(2026, Calendar.OCTOBER, 30, 21, 15, 30).getTimeInMillis();
    private static final String FOLDER = "Recordings/Telegram calls";

    /** An encoder that keeps the samples, writes them out on finish and can be told to fail. */
    private final class FakeOutput implements CallRecorder.Output {
        final File file;
        final List<Short> samples = new ArrayList<>();
        boolean abandoned;
        boolean finished;

        FakeOutput(File file) {
            this.file = file;
        }

        @Override public void write(short[] block, int count) throws IOException {
            if (failWrites) throw new IOException("encoder stopped");
            for (int i = 0; i < count; i++) samples.add(block[i]);
        }

        @Override public File finish() throws IOException {
            finished = true;
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(new byte[]{1, 2, 3});
            }
            return file;
        }

        @Override public void abandon() {
            abandoned = true;
            file.delete();
        }
    }

    /** A film that lists what it's told and answers with [filmed]. */
    private final class FakeFilm implements CallRecorder.Film {
        final File sound;
        final List<String> told = new ArrayList<>();

        FakeFilm(File sound) {
            this.sound = sound;
        }

        @Override public void heard(long at, long written) {
            told.add(at + " " + written);
        }

        @Override public void paused() {
            told.add("paused");
        }

        @Override public File finish(File finished) throws IOException {
            assertEquals(sound, finished);
            assertTrue("the sound is whole by then", finished.isFile());
            told.add("finish");
            if (failFilms) throw new IOException("muxer stopped");
            if (!filmed) return null;
            File whole = new File(finished.getParentFile(), finished.getName().replace(".m4a", "-whole.mp4"));
            try (FileOutputStream out = new FileOutputStream(whole)) {
                out.write(new byte[]{4, 5});
            }
            return whole;
        }

        @Override public void abandon() {
            told.add("abandon");
        }
    }

    private CallRecorder.Outputs realOutputs;
    private CallRecorder.Films realFilms;
    private Executor realFinisher;
    private boolean filmsCalls;
    private boolean filmed = true;
    private boolean failFilms;
    private boolean failFilmSaves;
    private final List<FakeFilm> films = new ArrayList<>();
    private CallRecorder.Saver realSaver;
    private CallRecorder.Cleaner realCleaner;
    private Supplier<CallPeer> realReader;
    private LongSupplier realClock;
    private LongSupplier realWall;
    private boolean realManual;

    private static final CallPeer ALEX = new CallPeer(CallPeer.PRIVATE, 7, "Alex Kim");
    private static final CallPeer BAND = new CallPeer(CallPeer.GROUP, -9, "Band practice");
    private static final long DAY_MS = 24L * 60 * 60 * 1000;
    private static final Uri SAVED_AT = Uri.parse("content://media/external/audio/media/7");

    private CallPeer peer = CallPeer.NONE;
    private final List<Long> cleanedBefore = new ArrayList<>();
    private int cleans;
    private boolean failCleans;
    private long now;
    private long wallNow;
    private boolean failWrites;
    private boolean failSaves;
    private final List<FakeOutput> opened = new ArrayList<>();
    private final List<CallRecordings.Format> formats = new ArrayList<>();
    private boolean opusEncoder = true;
    private BooleanSupplier realOpusEncoder;
    private final List<String> savedNames = new ArrayList<>();
    private final List<Boolean> savedFileThere = new ArrayList<>();
    private final List<AudioTrack> tracks = new ArrayList<>();
    private final List<AudioRecord> records = new ArrayList<>();

    @Before public void setUp() {
        realOutputs = CallRecorder.outputs;
        realFilms = CallRecorder.films;
        realFinisher = CallRecorder.finisher;
        CallRecorder.finisher = Runnable::run;
        CallRecorder.films = sound -> {
            if (!filmsCalls) return null;
            FakeFilm film = new FakeFilm(sound);
            films.add(film);
            return film;
        };
        realSaver = CallRecorder.saver;
        realCleaner = CallRecorder.cleaner;
        realOpusEncoder = CallRecorder.opusEncoder;
        CallRecorder.opusEncoder = () -> opusEncoder;
        realReader = CallPeer.reader;
        realClock = CallRecorder.clock;
        realWall = CallRecorder.wall;
        realManual = CallRecorder.manual;
        now = 10_000;
        wallNow = CALL_STARTED;
        CallRecorder.manual = true;
        CallRecorder.clock = () -> now;
        CallRecorder.wall = () -> wallNow;
        CallRecorder.outputs = (file, format) -> {
            formats.add(format);
            FakeOutput output = new FakeOutput(file);
            opened.add(output);
            return output;
        };
        CallRecorder.saver = (Context context, File file, String name) -> {
            if (failSaves) throw new IOException("storage full");
            if (failFilmSaves && name.endsWith(".mp4")) throw new IOException("no room for a video");
            savedNames.add(name);
            savedFileThere.add(file.isFile());
            return new CallRecordings.Saved(FOLDER, SAVED_AT, CallRecordings.MIME);
        };
        CallRecorder.cleaner = (Context context, long before) -> {
            if (failCleans) throw new IllegalStateException("MediaStore went away");
            cleanedBefore.add(before);
            return cleans;
        };
        CallPeer.reader = () -> peer;
        CallRecorder.resetForTests();
        resetSettings();
        HookStatus.clear();
        ShadowToast.reset();
    }

    private static void resetSettings() {
        Settings.RECORD_CALLS.resetToDefault();
        Settings.RECORD_CALL_BUTTON.resetToDefault();
        Settings.RECORD_CALLS_WHICH.resetToDefault();
        Settings.RECORD_CALLS_KEEP_DAYS.resetToDefault();
        Settings.RECORD_CALLS_NOTIFY.resetToDefault();
        Settings.RECORD_CALLS_OPUS.resetToDefault();
        Settings.RECORD_CALLS_VIDEO.resetToDefault();
        RecordChats.save(Collections.emptySet());
        RecordChats.forget();
    }

    @After public void tearDown() {
        CallRecorder.resetForTests();
        CallRecorder.outputs = realOutputs;
        CallRecorder.films = realFilms;
        CallRecorder.finisher = realFinisher;
        CallRecorder.saver = realSaver;
        CallRecorder.cleaner = realCleaner;
        CallRecorder.opusEncoder = realOpusEncoder;
        CallPeer.reader = realReader;
        CallRecorder.clock = realClock;
        CallRecorder.wall = realWall;
        CallRecorder.manual = realManual;
        for (AudioTrack track : tracks) track.release();
        for (AudioRecord record : records) record.release();
        resetSettings();
        PauseForTests.resume();
        HookStatus.clear();
    }

    private AudioTrack track(int rate) {
        AudioTrack track = CallRecorderForTests.track(rate);
        tracks.add(track);
        return track;
    }

    private AudioRecord record(int rate, int channels) {
        AudioRecord record = CallRecorderForTests.record(rate, channels);
        records.add(record);
        return record;
    }

    /** [count] samples of [value], 16-bit little-endian, the way WebRTC fills its buffers. */
    private static ByteBuffer pcm(int count, int value) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(count * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < count; i++) buffer.putShort((short) value);
        buffer.clear();
        return buffer;
    }

    private static ByteBuffer bytes(int... values) {
        ByteBuffer buffer = ByteBuffer.allocate(values.length);
        for (int value : values) buffer.put((byte) value);
        buffer.clear();
        return buffer;
    }

    /** [blocks] ten-millisecond blocks of the other side through the newer engine, ten milliseconds apart. */
    private void play(AudioTrack track, int blocks, int value) {
        for (int i = 0; i < blocks; i++) {
            CallRecorder.modernPlayed(track, pcm(BLOCK, value), BLOCK * 2);
            now += 10;
        }
    }

    /** Lets the call go quiet long enough to end, and shows what it toasted. */
    private String hangUp() {
        CallRecorder.drainForTests(now + CallRecorder.IDLE_MS);
        ShadowLooper.idleMainLooper();
        return ShadowToast.getTextOfLatestToast();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    private static void assertCounted(String what, int count) {
        String report = report();
        assertTrue(report, report.contains(what + " " + count));
    }

    @Test public void offByDefaultSoACallIsNeitherCopiedNorCounted() {
        assertFalse(Settings.RECORD_CALLS.get());
        AudioTrack track = track(CallMixer.RATE);
        CallRecorder.modernPlayed(track, pcm(BLOCK, 5), BLOCK * 2);
        CallRecorder.legacyRecorded(record(CallMixer.RATE, 1), pcm(BLOCK, 5), BLOCK * 2);
        assertTrue(CallRecorder.QUEUE.isEmpty());
        for (String taken : CallRecorder.TAKEN) assertFalse(report(), report().contains(taken));
        assertNull(hangUp());
        assertTrue(opened.isEmpty());
    }

    @Test public void eachEngineAndSideCountsItsOwnBlocksWithTheFormatItRanAt() {
        Settings.RECORD_CALLS.save(true);
        CallRecorder.modernRecorded(record(16000, 2), pcm(BLOCK, 1), 640);
        CallRecorder.modernPlayed(track(CallMixer.RATE), pcm(BLOCK, 2), BLOCK * 2);
        CallRecorder.legacyRecorded(record(CallMixer.RATE, 1), pcm(BLOCK, 3), BLOCK * 2);
        CallRecorder.legacyPlayed(track(CallMixer.RATE), pcm(BLOCK, 4), BLOCK * 2);
        for (String taken : CallRecorder.TAKEN) assertCounted(taken, 1);

        CallRecorder.Block[] blocks = CallRecorder.QUEUE.toArray(new CallRecorder.Block[0]);
        assertEquals(4, blocks.length);
        assertEquals(CallRecorder.NEWER_MIC, blocks[0].source);
        assertEquals(16000, blocks[0].rate);
        assertEquals(2, blocks[0].channels);
        assertEquals(640, blocks[0].pcm.length);
        assertTrue(blocks[0].mic());
        assertEquals(CallRecorder.NEWER_SPEAKER, blocks[1].source);
        assertFalse(blocks[1].mic());
        assertEquals(CallRecorder.OLDER_MIC, blocks[2].source);
        assertEquals(1, blocks[2].channels);
        assertEquals(CallRecorder.OLDER_SPEAKER, blocks[3].source);
        assertEquals(now, blocks[3].at);
    }

    @Test public void theMicrophoneIsReadFromTheStartOfItsBufferAndTheBufferIsLeftWhereItWas() {
        Settings.RECORD_CALLS.save(true);
        ByteBuffer buffer = bytes(1, 2, 3, 4, 5, 6, 7, 8);
        buffer.position(6);
        CallRecorder.modernRecorded(record(CallMixer.RATE, 1), buffer, 4);
        assertArrayEquals(new byte[]{1, 2, 3, 4}, CallRecorder.QUEUE.peek().pcm);
        assertEquals(6, buffer.position());
        assertEquals(8, buffer.limit());
    }

    @Test public void theOtherSideIsReadFromWhereTheSpeakerWillPlayIt() {
        Settings.RECORD_CALLS.save(true);
        ByteBuffer buffer = bytes(1, 2, 3, 4, 5, 6, 7, 8);
        buffer.position(2);
        CallRecorder.legacyPlayed(track(CallMixer.RATE), buffer, 4);
        assertArrayEquals(new byte[]{3, 4, 5, 6}, CallRecorder.QUEUE.poll().pcm);
        assertEquals(2, buffer.position());

        // A length past the buffer's end takes what's there, and nothing to read queues nothing.
        CallRecorder.legacyPlayed(track(CallMixer.RATE), buffer, 100);
        assertEquals(6, CallRecorder.QUEUE.poll().pcm.length);
        CallRecorder.legacyPlayed(track(CallMixer.RATE), buffer, 0);
        CallRecorder.legacyPlayed(null, buffer, 4);
        CallRecorder.legacyRecorded(record(CallMixer.RATE, 1), null, 4);
        assertTrue(CallRecorder.QUEUE.isEmpty());
        assertFalse(report(), report().contains("threw"));
    }

    @Test public void aFullQueueDropsTheBlockAndCountsItInsteadOfHoldingUpTheCall() {
        Settings.RECORD_CALLS.save(true);
        AudioTrack track = track(CallMixer.RATE);
        for (int i = 0; i <= CallRecorder.QUEUE_SIZE; i++) {
            CallRecorder.modernPlayed(track, pcm(BLOCK, 1), BLOCK * 2);
        }
        assertEquals(CallRecorder.QUEUE_SIZE, CallRecorder.QUEUE.size());
        assertCounted(CallRecorder.TAKEN[CallRecorder.NEWER_SPEAKER], CallRecorder.QUEUE_SIZE);
        assertCounted(CallRecorder.DROPPED, 1);
    }

    @Test public void audioThatIsNotSixteenBitIsCountedAndLeftOut() {
        ByteBuffer block = pcm(BLOCK, 1);
        CallRecorder.take(CallRecorder.NEWER_MIC, CallMixer.RATE, 1, AudioFormat.ENCODING_PCM_FLOAT, block, BLOCK * 2);
        CallRecorder.take(CallRecorder.NEWER_MIC, CallMixer.RATE, 1, AudioFormat.ENCODING_PCM_8BIT, block, BLOCK * 2);
        CallRecorder.take(CallRecorder.NEWER_MIC, 0, 1, AudioFormat.ENCODING_PCM_16BIT, block, BLOCK * 2);
        CallRecorder.take(CallRecorder.NEWER_MIC, CallMixer.RATE, 0, AudioFormat.ENCODING_PCM_16BIT, block, BLOCK * 2);
        assertTrue(CallRecorder.QUEUE.isEmpty());
        assertCounted(CallRecorder.UNREADABLE, 4);
        CallRecorder.take(CallRecorder.NEWER_MIC, CallMixer.RATE, 1, AudioFormat.ENCODING_DEFAULT, block, BLOCK * 2);
        assertEquals("the default encoding is 16-bit", 1, CallRecorder.QUEUE.size());
    }

    @Test public void aCallIsSavedUnderTheTimeItBeganOnceItHasBeenQuietForThreeSeconds() {
        Settings.RECORD_CALLS.save(true);
        AudioTrack track = track(CallMixer.RATE);
        AudioRecord mic = record(CallMixer.RATE, 1);
        for (int i = 0; i < 101; i++) {
            CallRecorder.modernRecorded(mic, pcm(BLOCK, 10), BLOCK * 2);
            CallRecorder.modernPlayed(track, pcm(BLOCK, 1000), BLOCK * 2);
            now += 10;
        }
        long lastBlock = now - 10;
        CallRecorder.drainForTests(lastBlock + CallRecorder.IDLE_MS - 1);
        assertTrue("still within the quiet time", CallRecorder.WRITER.active());
        assertTrue(savedNames.isEmpty());

        assertEquals("Call saved to " + L10n.isolate(FOLDER), hangUp());
        assertFalse(CallRecorder.WRITER.active());
        assertEquals(Arrays.asList("Telegram call 2026-10-30 21-15.m4a"), savedNames);
        assertEquals(Arrays.asList(true), savedFileThere);
        assertCounted(CallRecorder.SAVED, 1);
        FakeOutput output = opened.get(0);
        assertTrue(output.finished);
        assertFalse(output.abandoned);
        assertFalse("the copy in Telegram's cache is gone", output.file.exists());
        assertEquals(new File(RuntimeEnvironment.getApplication().getCacheDir(), CallRecordings.SCRATCH),
                output.file.getParentFile());
        // The microphone joins once primed, and what's left of it goes out at the end.
        assertEquals(104 * BLOCK, output.samples.size());
        assertEquals("the other side alone", 1000, (int) output.samples.get(0));
        assertEquals("both sides", 1010, (int) output.samples.get(101 * BLOCK - 1));
        assertEquals("what was left of the microphone", 10, (int) output.samples.get(output.samples.size() - 1));
    }

    @Test public void aCallUnderASecondIsntKeptOrAnnounced() {
        Settings.RECORD_CALLS.save(true);
        play(track(CallMixer.RATE), 99, 1000);
        assertNull(hangUp());
        assertTrue(savedNames.isEmpty());
        assertCounted(CallRecorder.TOO_SHORT, 1);
        assertTrue(opened.get(0).abandoned);
        assertFalse(opened.get(0).file.exists());
        assertFalse(report(), report().contains(CallRecorder.FAILED));
    }

    @Test public void aRecordingThatCantBeSavedSaysSoAndLeavesNothingBehind() {
        Settings.RECORD_CALLS.save(true);
        failSaves = true;
        play(track(CallMixer.RATE), 101, 1000);
        assertEquals("Couldn't save the call recording.", hangUp());
        assertCounted(CallRecorder.FAILED, 1);
        assertTrue(report(), report().contains("call recording save"));
        assertFalse(opened.get(0).file.exists());
        assertFalse(report(), report().contains(CallRecorder.SAVED));
    }

    @Test public void anEncoderThatFailsMidCallDropsTheRestOfThatCallAndSaysSoAtTheEnd() {
        Settings.RECORD_CALLS.save(true);
        AudioTrack track = track(CallMixer.RATE);
        play(track, 3, 1000);
        CallRecorder.drainForTests(now);
        failWrites = true;
        play(track, 200, 1000);
        CallRecorder.drainForTests(now);
        FakeOutput output = opened.get(0);
        assertTrue(output.abandoned);
        assertEquals(3 * BLOCK, output.samples.size());
        assertTrue("the call is still on, so its end is still awaited", CallRecorder.WRITER.active());

        assertEquals("Couldn't save the call recording.", hangUp());
        assertCounted(CallRecorder.FAILED, 1);
        assertTrue(report(), report().contains("call recording encode"));
        assertEquals("one output for the whole call", 1, opened.size());
    }

    @Test public void eachSideFollowsOneEngineSoNothingIsMixedInTwice() {
        Settings.RECORD_CALLS.save(true);
        AudioTrack newer = track(CallMixer.RATE);
        AudioTrack older = track(CallMixer.RATE);
        for (int i = 0; i < 10; i++) {
            CallRecorder.modernPlayed(newer, pcm(BLOCK, 100), BLOCK * 2);
            CallRecorder.legacyPlayed(older, pcm(BLOCK, 200), BLOCK * 2);
            now += 10;
        }
        CallRecorder.drainForTests(now);
        List<Short> samples = opened.get(0).samples;
        assertEquals(10 * BLOCK, samples.size());
        for (short sample : samples) assertEquals(100, sample);

        // The older engine is followed once the newer one has been quiet for half a second.
        now += CallRecorder.SWITCH_MS - 100;
        CallRecorder.legacyPlayed(older, pcm(BLOCK, 200), BLOCK * 2);
        CallRecorder.drainForTests(now);
        assertEquals("not quiet long enough yet", 10 * BLOCK, samples.size());
        now += 100;
        CallRecorder.legacyPlayed(older, pcm(BLOCK, 200), BLOCK * 2);
        CallRecorder.drainForTests(now);
        assertEquals(11 * BLOCK, samples.size());
        assertEquals(200, (int) samples.get(samples.size() - 1));
    }

    @Test public void turningTheSwitchOffMidCallStopsCopyingAndKeepsWhatWasRecorded() {
        Settings.RECORD_CALLS.save(true);
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        Settings.RECORD_CALLS.save(false);
        play(track, 50, 1000);
        assertEquals(101, CallRecorder.QUEUE.size());
        assertEquals("Call saved to " + L10n.isolate(FOLDER), hangUp());
        assertEquals(101 * BLOCK, opened.get(0).samples.size());
    }

    @Test public void theNextCallGetsAFileOfItsOwn() {
        Settings.RECORD_CALLS.save(true);
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        hangUp();
        now += 60_000;
        wallNow = CALL_STARTED + 2 * 60_000;
        play(track, 120, 1000);
        hangUp();
        assertEquals(Arrays.asList("Telegram call 2026-10-30 21-15.m4a", "Telegram call 2026-10-30 21-17.m4a"), savedNames);
        assertEquals(2, opened.size());
        assertEquals(120 * BLOCK, opened.get(1).samples.size());
        assertCounted(CallRecorder.SAVED, 2);
    }

    @Test public void aTapBeforeTheCallRecordsThatCallOnlyWithTheSwitchOff() {
        Settings.RECORD_CALL_BUTTON.save(true);
        CallRecorder.choose(true);
        assertTrue(CallRecorder.recordingThisCall());
        now += 20_000;
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        assertEquals(101, CallRecorder.QUEUE.size());
        assertEquals("Call saved to " + L10n.isolate(FOLDER), hangUp());
        assertEquals(101 * BLOCK, opened.get(0).samples.size());

        now += 60_000;
        assertFalse("the choice ended with its call", CallRecorder.recordingThisCall());
        play(track, 120, 1000);
        assertTrue(CallRecorder.QUEUE.isEmpty());
        assertEquals(1, opened.size());
    }

    @Test public void aTapMidCallStopsThatCallOnlyWithTheSwitchOn() {
        Settings.RECORD_CALLS.save(true);
        Settings.RECORD_CALL_BUTTON.save(true);
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        CallRecorder.choose(false);
        assertFalse(CallRecorder.recordingThisCall());
        play(track, 50, 1000);
        assertEquals(101, CallRecorder.QUEUE.size());
        assertEquals("Call saved to " + L10n.isolate(FOLDER), hangUp());

        now += 60_000;
        play(track, 120, 1000);
        assertEquals("the next call follows the switch again", 120, CallRecorder.QUEUE.size());
    }

    @Test public void aTapMidCallThatEndsRightAwayDoesNotReachTheNextCall() {
        Settings.RECORD_CALL_BUTTON.save(true);
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        // Tapped as the call hung up: no audio follows the tap, yet the choice still ends with that call.
        CallRecorder.choose(true);
        now += CallRecorder.IDLE_MS + 1_000;
        play(track, 120, 1000);
        assertTrue(CallRecorder.QUEUE.isEmpty());
    }

    @Test public void aTapNoCallAudioFollowsLapses() {
        Settings.RECORD_CALL_BUTTON.save(true);
        CallRecorder.choose(true);
        now += CallRecorder.UNANSWERED_MS - 1;
        assertTrue(CallRecorder.recordingThisCall());
        now += 1;
        assertFalse(CallRecorder.recordingThisCall());
        play(track(CallMixer.RATE), 10, 1000);
        assertTrue(CallRecorder.QUEUE.isEmpty());
    }

    @Test public void aTapTurnsWithItsSwitchAndWithPause() {
        Settings.RECORD_CALL_BUTTON.save(false);
        CallRecorder.choose(true);
        AudioTrack track = track(CallMixer.RATE);
        play(track, 10, 1000);
        assertTrue("the button's switch is off", CallRecorder.QUEUE.isEmpty());

        Settings.RECORD_CALL_BUTTON.save(true);
        play(track, 10, 1000);
        assertEquals(10, CallRecorder.QUEUE.size());
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        play(track, 10, 1000);
        assertEquals(10, CallRecorder.QUEUE.size());
        assertFalse(CallRecorder.recordingThisCall());
    }

    @Test public void aCallThatCouldBeRecordedStaysOnAudioTheRecorderCanHear() {
        // Nothing asks for the call's audio: Telegram's choice stands, whichever it is.
        assertEquals(CallRecorder.NATIVE_DEVICE, CallRecorder.audioDevice(CallRecorder.NATIVE_DEVICE));
        assertEquals(CallRecorder.JAVA_DEVICE, CallRecorder.audioDevice(CallRecorder.JAVA_DEVICE));
        for (BooleanSetting wants : Arrays.asList(Settings.RECORD_CALLS, Settings.RECORD_CALL_BUTTON)) {
            wants.save(true);
            assertEquals(wants.key, CallRecorder.JAVA_DEVICE, CallRecorder.audioDevice(CallRecorder.NATIVE_DEVICE));
            assertEquals(wants.key, CallRecorder.JAVA_DEVICE, CallRecorder.audioDevice(CallRecorder.JAVA_DEVICE));
            // An answer this build doesn't know isn't touched.
            for (int other : new int[] {0, 3, -1}) assertEquals(wants.key, other, CallRecorder.audioDevice(other));
            PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
            assertEquals(wants.key, CallRecorder.NATIVE_DEVICE, CallRecorder.audioDevice(CallRecorder.NATIVE_DEVICE));
            PauseForTests.resume();
            wants.resetToDefault();
        }
    }

    @Test public void theFileIsNamedAfterWhoTheCallIsWith() {
        Settings.RECORD_CALLS.save(true);
        peer = ALEX;
        play(track(CallMixer.RATE), 101, 1000);
        hangUp();
        now += 60_000;
        peer = new CallPeer(CallPeer.GROUP, -9, "Band: \"live\" / practice");
        play(track(CallMixer.RATE), 101, 1000);
        hangUp();
        assertEquals(Arrays.asList("Telegram call with Alex Kim 2026-10-30 21-15.m4a",
                "Telegram call with Band live practice 2026-10-30 21-15.m4a"), savedNames);
    }

    @Test public void privateCallsOnlyLeavesVoiceChatsOutAndTheOtherWayAround() {
        Settings.RECORD_CALLS.save(true);
        Settings.RECORD_CALLS_WHICH.save(RecordChats.PRIVATE);
        AudioTrack track = track(CallMixer.RATE);
        peer = BAND;
        play(track, 10, 1000);
        assertTrue(CallRecorder.QUEUE.isEmpty());
        assertFalse(CallRecorder.recordingThisCall());
        peer = ALEX;
        now += CallPeer.FRESH_MS;
        play(track, 10, 1000);
        assertEquals(10, CallRecorder.QUEUE.size());

        Settings.RECORD_CALLS_WHICH.save(RecordChats.GROUPS);
        now += CallPeer.FRESH_MS;
        play(track, 10, 1000);
        assertEquals(10, CallRecorder.QUEUE.size());
        peer = BAND;
        now += CallPeer.FRESH_MS;
        play(track, 10, 1000);
        assertEquals(20, CallRecorder.QUEUE.size());
    }

    @Test public void pickedChatsOnlyRecordsCallsInThoseChatsAndNotOnesNobodyCouldRead() {
        Settings.RECORD_CALLS.save(true);
        Settings.RECORD_CALLS_WHICH.save(RecordChats.CHOSEN);
        assertTrue(RecordChats.save(new LinkedHashSet<>(Arrays.asList(-9L))));
        AudioTrack track = track(CallMixer.RATE);
        peer = ALEX;
        play(track, 10, 1000);
        peer = CallPeer.NONE;
        now += CallPeer.FRESH_MS;
        play(track, 10, 1000);
        assertTrue(CallRecorder.QUEUE.isEmpty());
        peer = BAND;
        now += CallPeer.FRESH_MS;
        play(track, 10, 1000);
        assertEquals(10, CallRecorder.QUEUE.size());
    }

    @Test public void theRecordButtonStillRecordsACallOutsideTheChosenOnes() {
        Settings.RECORD_CALLS.save(true);
        Settings.RECORD_CALL_BUTTON.save(true);
        Settings.RECORD_CALLS_WHICH.save(RecordChats.PRIVATE);
        peer = BAND;
        CallRecorder.choose(true);
        play(track(CallMixer.RATE), 10, 1000);
        assertEquals(10, CallRecorder.QUEUE.size());
    }

    @Test public void pauseLeavesWhatsSaidOutButKeepsOneFileAndTheTimerStill() {
        Settings.RECORD_CALLS.save(true);
        AudioTrack track = track(CallMixer.RATE);
        play(track, 50, 1000);
        CallRecorder.drainForTests(now);
        assertEquals(500, CallRecorder.recordedMs());

        CallRecorder.pause(true);
        assertTrue(CallRecorder.paused());
        play(track, 60, 2000);
        CallRecorder.drainForTests(now);
        assertEquals("the timer stands still while paused", 500, CallRecorder.recordedMs());
        assertTrue("paused audio still keeps the call open", CallRecorder.WRITER.active());

        CallRecorder.pause(false);
        play(track, 51, 3000);
        CallRecorder.drainForTests(now);
        assertEquals(1010, CallRecorder.recordedMs());

        assertEquals("Call saved to " + L10n.isolate(FOLDER), hangUp());
        assertEquals(1, opened.size());
        List<Short> samples = opened.get(0).samples;
        assertEquals(101 * BLOCK, samples.size());
        assertFalse("nothing said while paused is in the file", samples.contains((short) 2000));
        assertEquals(3000, (int) samples.get(50 * BLOCK));
        assertEquals(0, CallRecorder.recordedMs());
    }

    @Test public void aPauseLeftOnEndsWithTheCall() {
        Settings.RECORD_CALLS.save(true);
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        CallRecorder.pause(true);
        play(track, 10, 1000);
        hangUp();
        assertFalse(CallRecorder.paused());
        now += 60_000;
        play(track, 101, 1000);
        hangUp();
        assertEquals(101 * BLOCK, opened.get(1).samples.size());
    }

    @Test public void oldRecordingsGoOnlyWhenKeepRecordingsSaysSo() {
        Settings.RECORD_CALLS.save(true);
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        hangUp();
        assertTrue("kept for good by default", cleanedBefore.isEmpty());

        Settings.RECORD_CALLS_KEEP_DAYS.save(30);
        cleans = 2;
        now += 60_000;
        wallNow += 60_000;
        play(track, 101, 1000);
        hangUp();
        assertEquals(Arrays.asList(wallNow - 30 * DAY_MS), cleanedBefore);
        assertCounted(CallRecorder.CLEANED, 2);
    }

    @Test public void aCleanupThatFailsKeepsTheNewRecordingAndSaysSo() {
        Settings.RECORD_CALLS.save(true);
        Settings.RECORD_CALLS_KEEP_DAYS.save(7);
        failCleans = true;
        play(track(CallMixer.RATE), 101, 1000);
        assertEquals("Call saved to " + L10n.isolate(FOLDER), hangUp());
        assertCounted(CallRecorder.SAVED, 1);
        assertTrue(report(), report().contains("old call recordings cleanup"));
    }

    @Test public void aSavedCallIsAnnouncedOnlyWhenTheSwitchAsks() {
        Settings.RECORD_CALLS.save(true);
        peer = ALEX;
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        hangUp();
        NotificationManager manager = RuntimeEnvironment.getApplication().getSystemService(NotificationManager.class);
        assertEquals("off by default", 0, Shadows.shadowOf(manager).size());

        Settings.RECORD_CALLS_NOTIFY.save(true);
        now += 60_000;
        wallNow += 60_000;
        play(track, 101, 1000);
        hangUp();
        Notification shown = Shadows.shadowOf(manager).getNotification(CallSavedNotice.NOTIFICATION_ID);
        assertEquals(savedNames.get(1), String.valueOf(shown.extras.getCharSequence(Notification.EXTRA_TEXT)));
        assertEquals(SAVED_AT, Shadows.shadowOf(shown.contentIntent).getSavedIntent().getData());
        assertCounted(CallRecorder.SAVED, 2);
    }

    @Test public void opusIsUsedWhenAskedForAndThePhoneCanWriteIt() {
        Settings.RECORD_CALLS.save(true);
        peer = ALEX;
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        hangUp();
        Settings.RECORD_CALLS_OPUS.save(true);
        now += 60_000;
        wallNow += 60_000;
        play(track, 101, 1000);
        hangUp();
        // A phone without an Opus encoder still records, in AAC.
        opusEncoder = false;
        now += 60_000;
        wallNow += 60_000;
        play(track, 101, 1000);
        hangUp();
        assertEquals(Arrays.asList(CallRecordings.Format.AAC, CallRecordings.Format.OPUS, CallRecordings.Format.AAC), formats);
        assertTrue(savedNames.get(0), savedNames.get(0).endsWith(".m4a"));
        assertTrue(savedNames.get(1), savedNames.get(1).endsWith(".ogg"));
        assertTrue(savedNames.get(1), savedNames.get(1).startsWith("Telegram call with Alex Kim "));
        assertTrue(savedNames.get(2), savedNames.get(2).endsWith(".m4a"));
        assertCounted(CallRecorder.SAVED, 3);
    }

    @Config(sdk = 28)
    @Test public void android9StaysOnAacWhateverTheSwitchSays() {
        Settings.RECORD_CALLS_OPUS.save(true);
        assertEquals(CallRecordings.Format.AAC, CallRecorder.format());
    }

    private static File[] scratchLeft() {
        File[] left = new File(Utils.getContext().getCacheDir(), CallRecordings.SCRATCH).listFiles();
        return left == null ? new File[0] : left;
    }

    @Test public void aFilmedCallIsSavedAsOneVideoWithAacSound() {
        Settings.RECORD_CALLS.save(true);
        Settings.RECORD_CALLS_OPUS.save(true);
        filmsCalls = true;
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        String toast = hangUp();
        assertEquals("Opus can't go in an .mp4", Collections.singletonList(CallRecordings.Format.AAC), formats);
        assertEquals(Collections.singletonList("Telegram call 2026-10-30 21-15.mp4"), savedNames);
        assertEquals(Collections.singletonList(true), savedFileThere);
        assertTrue(toast, toast.startsWith("Call saved to "));
        assertCounted(CallRecorder.SAVED, 1);
        assertCounted(CallVideo.FILMED, 1);
        assertEquals("the scratch files are gone", 0, scratchLeft().length);

        List<String> told = films.get(0).told;
        assertEquals("told of every block, then ended once", 102, told.size());
        assertEquals("finish", told.get(101));
        long before = -1;
        for (int i = 0; i < 101; i++) {
            String[] heard = told.get(i).split(" ");
            assertEquals(10_000 + 10 * i, Long.parseLong(heard[0]));
            long written = Long.parseLong(heard[1]);
            assertTrue(told.toString(), written >= before);
            before = written;
        }
        assertTrue("the film runs on the sound's clock", before > CallMixer.RATE * 8 / 10);
    }

    @Test public void theFilmIsToldOfAPauseAndCountsNoSoundWhileItLasts() {
        Settings.RECORD_CALLS.save(true);
        filmsCalls = true;
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        CallRecorder.drainForTests(now);
        CallRecorder.pause(true);
        play(track, 50, 1000);
        CallRecorder.drainForTests(now);
        List<String> told = films.get(0).told;
        assertEquals(151, told.size());
        assertEquals(50, Collections.frequency(told, "paused"));
        assertEquals("paused", told.get(150));
        hangUp();
        assertEquals(1, savedNames.size());
    }

    @Test public void aFilmThatGoesWrongStillSavesTheSound() {
        Settings.RECORD_CALLS.save(true);
        filmsCalls = true;
        AudioTrack track = track(CallMixer.RATE);
        // No video came all call: that's not a fault.
        filmed = false;
        play(track, 101, 1000);
        hangUp();
        assertFalse(report(), report().contains("threw"));
        now += 60_000;
        wallNow += 60_000;
        failFilms = true;
        play(track, 101, 1000);
        hangUp();
        now += 60_000;
        wallNow += 60_000;
        filmed = true;
        failFilms = false;
        failFilmSaves = true;
        play(track, 101, 1000);
        hangUp();
        assertEquals(Arrays.asList("Telegram call 2026-10-30 21-15.m4a", "Telegram call 2026-10-30 21-16.m4a",
                "Telegram call 2026-10-30 21-17.m4a"), savedNames);
        assertEquals(Arrays.asList(true, true, true), savedFileThere);
        assertCounted(CallRecorder.SAVED, 3);
        assertFalse(report(), report().contains(CallVideo.FILMED));
        assertTrue(report(), report().contains("call video finish"));
        assertTrue("the save too: " + report(), report().contains("2 missing"));
        assertEquals(0, scratchLeft().length);
    }

    @Test public void aCallTooShortToKeepAndOneWhoseSoundFailsLetTheFilmGo() {
        Settings.RECORD_CALLS.save(true);
        filmsCalls = true;
        AudioTrack track = track(CallMixer.RATE);
        play(track, 20, 1000);
        hangUp();
        assertEquals("abandon", films.get(0).told.get(films.get(0).told.size() - 1));
        now += 60_000;
        failWrites = true;
        play(track, 101, 1000);
        hangUp();
        assertEquals("abandon", films.get(1).told.get(films.get(1).told.size() - 1));
        for (FakeFilm film : films) assertEquals(1, Collections.frequency(film.told, "abandon"));
        assertTrue(savedNames.isEmpty());
    }

    @Test public void theNextCallLeavesAFilmThatsStillBeingPutTogetherAlone() {
        Settings.RECORD_CALLS.save(true);
        filmsCalls = true;
        List<Runnable> waiting = new ArrayList<>();
        CallRecorder.finisher = waiting::add;
        AudioTrack track = track(CallMixer.RATE);
        play(track, 101, 1000);
        hangUp();
        assertTrue(savedNames.isEmpty());
        now += 60_000;
        wallNow += 60_000;
        play(track, 101, 1000);
        CallRecorder.drainForTests(now);
        assertEquals("the second call records meanwhile", 2, opened.size());
        assertTrue("the first call's sound is still there", opened.get(0).file.isFile());
        waiting.remove(0).run();
        assertEquals(Collections.singletonList("Telegram call 2026-10-30 21-15.mp4"), savedNames);
        hangUp();
        waiting.remove(0).run();
        assertEquals(2, savedNames.size());
        assertEquals(0, scratchLeft().length);
    }

    @Test public void theVideoSwitchAloneRecordsNothingUntilTheButtonIsTapped() {
        PatchFamilyForTests.installed(PatchFamily.Capability.CALL_VIDEO_RECORDING);
        try {
            Settings.RECORD_CALLS_VIDEO.save(true);
            filmsCalls = true;
            AudioTrack track = track(CallMixer.RATE);
            play(track, 101, 1000);
            hangUp();
            assertTrue(opened.isEmpty());
            now += 60_000;
            CallRecorder.choose(true);
            play(track, 101, 1000);
            hangUp();
            assertEquals(1, savedNames.size());
            assertTrue(savedNames.get(0), savedNames.get(0).endsWith(".mp4"));
        } finally {
            PatchFamilyForTests.resetCapabilities();
        }
    }
}
