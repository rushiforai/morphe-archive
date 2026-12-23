/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.media.AudioRecord;
import android.media.AudioTrack;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.function.LongSupplier;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CallVoiceTest {
    private static final int RATE = 48000;
    /** Ten milliseconds, what the engine reads at a time. */
    private static final int BLOCK = RATE / 100;
    private static final int TONE = 200;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private LongSupplier realClock;
    private boolean realManual;
    private long now = 50_000;
    private AudioRecord mic;
    private AudioTrack speaker;

    @Before public void setUp() {
        realClock = CallRecorder.clock;
        realManual = CallRecorder.manual;
        CallRecorder.manual = true;
        CallRecorder.clock = () -> now;
        reset();
        PatchFamilyForTests.inBuild(PatchFamily.DISABLE_CALL_DEBUG);
        PatchFamilyForTests.installed(PatchFamily.Capability.CALL_VOICE_CHANGER);
        mic = CallRecorderForTests.record(RATE, 1);
        speaker = CallRecorderForTests.track(RATE);
    }

    @After public void tearDown() {
        mic.release();
        speaker.release();
        reset();
        CallRecorder.clock = realClock;
        CallRecorder.manual = realManual;
    }

    private static void reset() {
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        PatchFamilyForTests.resetCapabilities();
        Settings.CALL_VOICE_CHANGER.resetToDefault();
        Settings.CALL_VOICE.resetToDefault();
        Settings.CALL_VOICE_PITCH.resetToDefault();
        Settings.RECORD_CALLS.resetToDefault();
        CallRecorder.resetForTests();
        CallVoice.resetForTests();
        HookStatus.clear();
    }

    private static ByteBuffer buffer() {
        return ByteBuffer.allocateDirect(BLOCK * 2).order(ByteOrder.LITTLE_ENDIAN);
    }

    private static short[] tone(int samples) {
        short[] tone = new short[samples];
        for (int i = 0; i < samples; i++) tone[i] = (short) Math.round(8000 * Math.sin(2 * Math.PI * TONE * i / RATE));
        return tone;
    }

    /** [sound] said into the microphone ten milliseconds at a time, through the engine's one buffer, as the call gets it. */
    private short[] said(short[] sound) {
        ByteBuffer block = buffer();
        short[] heard = new short[sound.length];
        for (int at = 0; at + BLOCK <= sound.length; at += BLOCK) {
            for (int i = 0; i < BLOCK; i++) block.putShort(i * 2, sound[at + i]);
            CallRecorder.modernRecorded(mic, block, BLOCK * 2);
            for (int i = 0; i < BLOCK; i++) heard[at + i] = block.getShort(i * 2);
            now += 10;
        }
        return heard;
    }

    /** How strong [hz] is in the second half of [samples], past the voice's start. */
    private static double power(short[] samples, double hz) {
        double coefficient = 2 * Math.cos(2 * Math.PI * hz / RATE), before = 0, last = 0;
        for (int i = samples.length / 2; i < samples.length; i++) {
            double next = samples[i] + coefficient * before - last;
            last = before;
            before = next;
        }
        return before * before + last * last - coefficient * before * last;
    }

    private static int loudest(short[] samples) {
        int best = 0;
        double most = -1;
        for (int hz = 60; hz <= 600; hz += 5) {
            double power = power(samples, hz);
            if (power > most) {
                most = power;
                best = hz;
            }
        }
        return best;
    }

    private void on(String voice, int pitch) {
        Settings.CALL_VOICE_CHANGER.save(true);
        Settings.CALL_VOICE.save(voice);
        Settings.CALL_VOICE_PITCH.save(pitch);
    }

    @Test public void offByDefaultTheCallGetsTheMicrophonesOwnBytes() {
        assertFalse(Settings.CALL_VOICE_CHANGER.get());
        assertArrayEquals(tone(RATE / 10), said(tone(RATE / 10)));
        assertFalse(CallVoice.onThisCall());

        on(VoiceChanger.MAN, 0);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertArrayEquals("paused", tone(RATE / 10), said(tone(RATE / 10)));
        PauseForTests.resume();

        PatchFamilyForTests.installed();
        assertArrayEquals("a build without the hook", tone(RATE / 10), said(tone(RATE / 10)));
    }

    @Test public void eachVoiceReachesTheCallAtItsOwnPitchAndTheSameLength() {
        for (Object[] voice : new Object[][] {{VoiceChanger.BABY, 1.7}, {VoiceChanger.WOMAN, 1.35}, {VoiceChanger.MAN, 0.75}, {VoiceChanger.HORROR, 0.6}}) {
            on((String) voice[0], 0);
            assertEquals((String) voice[0], TONE * (double) voice[1], loudest(said(tone(RATE))), 10);
        }
        on(VoiceChanger.ROBOT, 0);
        short[] robot = said(tone(RATE));
        assertTrue(power(robot, TONE - 55) > 20 * power(robot, TONE));
        assertTrue(power(robot, TONE + 55) > 20 * power(robot, TONE));
    }

    @Test public void thePitchMovesTheVoiceUpAndDownInSemitones() {
        for (int steps : new int[] {CallVoice.LOWEST, -3, 4, CallVoice.HIGHEST}) {
            on(VoiceChanger.WOMAN, steps);
            assertEquals(steps + " steps", TONE * 1.35 * Math.pow(2, steps / 12.0), loudest(said(tone(RATE))), 12);
        }
    }

    @Test public void onlyTheBlockItselfChangesAndTheEnginesBufferStaysWhereItWas() {
        on(VoiceChanger.ROBOT, 0);
        ByteBuffer block = buffer();
        for (int i = 0; i < BLOCK; i++) block.putShort(i * 2, (short) 1000);
        block.position(6).limit(BLOCK);
        CallRecorder.modernRecorded(mic, block, BLOCK);
        assertEquals(6, block.position());
        assertEquals(BLOCK, block.limit());
        assertEquals(ByteOrder.LITTLE_ENDIAN, block.order());
        block.clear();
        int changed = 0;
        for (int i = 0; i < BLOCK / 2; i++) if (block.getShort(i * 2) != 1000) changed++;
        assertTrue("changed " + changed, changed > BLOCK / 4);
        for (int i = BLOCK / 2; i < BLOCK; i++) assertEquals("past what was read, at " + i, 1000, block.getShort(i * 2));
        // The lengths WebRTC could never send leave it alone too.
        for (int bytes : new int[] {0, -1}) CallVoice.change(mic, block, bytes);
        CallVoice.change(null, block, BLOCK);
        CallVoice.change(mic, null, BLOCK);
        assertEquals(1000, block.getShort(BLOCK * 2 - 2));
    }

    @Test public void bothSidesOfAStereoMicrophoneGetTheVoice() {
        CallVoice.Effect effect = new CallVoice.Effect(this, VoiceChanger.WOMAN, 0, android.media.AudioFormat.ENCODING_PCM_16BIT, 2, RATE);
        short[] tone = tone(RATE), left = new short[RATE];
        ByteBuffer block = ByteBuffer.allocateDirect(BLOCK * 4).order(ByteOrder.nativeOrder());
        for (int at = 0; at < RATE; at += BLOCK) {
            for (int i = 0; i < BLOCK; i++) {
                block.putShort(i * 4, tone[at + i]);
                block.putShort(i * 4 + 2, tone[at + i]);
            }
            effect.apply(block, BLOCK * 4);
            for (int i = 0; i < BLOCK; i++) {
                left[at + i] = block.getShort(i * 4);
                assertEquals(left[at + i], block.getShort(i * 4 + 2));
            }
        }
        assertEquals(TONE * 1.35, loudest(left), 10);
        // Neither of these is a format WebRTC asks for, and neither is one this can read.
        assertFalse(new CallVoice.Effect(this, VoiceChanger.MAN, 0, android.media.AudioFormat.ENCODING_PCM_FLOAT, 1, RATE).works);
        assertFalse(new CallVoice.Effect(this, VoiceChanger.MAN, 0, android.media.AudioFormat.ENCODING_PCM_16BIT, 6, RATE).works);
    }

    /** A ten millisecond burst starts and ends within 40 ms of being said in every voice, at the pitches that hold it back longest too. */
    @Test public void aWordIsHeldBackLessThanFortyMilliseconds() {
        int most = RATE * 40 / 1000;
        for (int rate : new int[] {16000, RATE}) {
            for (String voice : CallVoice.voices()) {
                for (int pitch : new int[] {CallVoice.LOWEST, 0, CallVoice.HIGHEST}) {
                    // Wherever the read heads are when the click comes.
                    for (int wait = 0; wait < rate / 20; wait += rate / 400) {
                        CallVoice.Effect effect = new CallVoice.Effect(this, voice, pitch, android.media.AudioFormat.ENCODING_PCM_16BIT, 1, rate);
                        ByteBuffer sound = ByteBuffer.allocateDirect(rate / 5 * 2).order(ByteOrder.nativeOrder());
                        int said = wait + rate / 100;
                        int over = said + rate / 100;
                        for (int i = said; i < over; i++) sound.putShort(i * 2, (short) 20000);
                        effect.apply(sound, sound.capacity());
                        int first = -1, last = -1;
                        for (int i = 0; i < rate / 5; i++) {
                            if (Math.abs(sound.getShort(i * 2)) < 40) continue;
                            if (first < 0) first = i;
                            last = i;
                        }
                        String which = voice + " " + pitch + " at " + rate + " after " + wait;
                        assertTrue(which + " never came out", first >= said);
                        assertTrue(which + " began " + (first - said) + " late", first - said < most * rate / RATE);
                        // Horror movie's echo repeats it later, which is the effect and not the wait.
                        if (!VoiceChanger.HORROR.equals(voice)) {
                            assertTrue(which + " ended " + (last - over) + " late", last - over < most * rate / RATE);
                        }
                    }
                }
            }
        }
    }

    /** Muting gives the call zeros. What was said right before, and its echo, must not slip out into them. */
    @Test public void whatWasSaidBeforeMutingStaysOutOfTheMutedBlocks() {
        for (String voice : CallVoice.voices()) {
            on(voice, 0);
            said(tone(RATE / 2));
            short[] muted = said(new short[RATE / 2]);
            for (int i = 0; i < muted.length; i++) assertEquals(voice + " at " + i, 0, muted[i]);
            short[] after = new short[RATE / 2];
            after[RATE / 2 - 1] = 1;
            short[] quiet = said(after);
            for (int i = 0; i < quiet.length - BLOCK; i++) assertEquals(voice + " unmuted at " + i, 0, quiet[i]);
        }
    }

    @Test public void aBlockTheVoiceFailsOnGoesOutSilentAndTheNextOneIsChangedAgain() {
        on(VoiceChanger.MAN, 0);
        said(tone(RATE / 10));
        CallVoice.effect(mic, VoiceChanger.MAN, 0).sound = null;
        assertArrayEquals("silence, not the person's own voice", new short[BLOCK], said(tone(BLOCK)));
        assertEquals(TONE * 0.75, loudest(said(tone(RATE / 2))), 10);
    }

    @Test public void aRecordingHoldsTheVoiceTheOthersHeard() {
        Settings.RECORD_CALLS.save(true);
        on(VoiceChanger.ROBOT, 0);
        short[] heard = said(tone(BLOCK));
        assertNotEquals(tone(BLOCK)[BLOCK / 3], heard[BLOCK / 3]);
        byte[] kept = CallRecorder.QUEUE.poll().pcm;
        ByteBuffer pcm = ByteBuffer.wrap(kept).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < BLOCK; i++) assertEquals(heard[i], pcm.getShort(i * 2));
    }

    @Test public void aPickMidCallTakesHoldOnTheNextBlock() {
        on(VoiceChanger.MAN, 0);
        said(tone(RATE / 10));
        Settings.CALL_VOICE.save(VoiceChanger.BABY);
        assertEquals(TONE * 1.7, loudest(said(tone(RATE))), 10);
        Settings.CALL_VOICE_CHANGER.save(false);
        assertArrayEquals(tone(RATE / 10), said(tone(RATE / 10)));
    }

    @Test public void turnedOffForOneCallItStaysOffUntilThatCallIsOver() {
        on(VoiceChanger.ROBOT, 0);
        said(tone(RATE / 10));
        assertTrue(CallVoice.onThisCall());
        CallVoice.changeThisCall(false);
        assertFalse(CallVoice.onThisCall());
        assertArrayEquals(tone(RATE / 10), said(tone(RATE / 10)));

        // Muted, the microphone can go quiet for longer than a call's end takes. The other side still plays.
        for (int i = 0; i < 1000; i++) {
            CallRecorder.modernPlayed(speaker, buffer(), BLOCK * 2);
            now += 10;
        }
        assertArrayEquals("still this call", tone(RATE / 10), said(tone(RATE / 10)));

        // The next call starts with the other side's audio, a minute on.
        now += 60_000;
        CallRecorder.modernPlayed(speaker, buffer(), BLOCK * 2);
        now += 10;
        assertTrue(CallVoice.onThisCall());
        assertNotEquals(tone(BLOCK)[BLOCK / 3], said(tone(BLOCK))[BLOCK / 3]);

        CallVoice.changeThisCall(false);
        CallVoice.changeThisCall(true);
        assertTrue(CallVoice.onThisCall());
    }

    @Test public void turnedOffBeforeAnyAudioItCoversTheCallThatFollows() {
        on(VoiceChanger.ROBOT, 0);
        CallVoice.changeThisCall(false);
        now += 5_000;
        assertArrayEquals(tone(RATE / 10), said(tone(RATE / 10)));
        now += CallRecorder.IDLE_MS;
        assertTrue(CallVoice.onThisCall());

        CallVoice.changeThisCall(false);
        now += CallRecorder.UNANSWERED_MS;
        assertTrue("no call came", CallVoice.onThisCall());
    }

    @Test public void aCallThatChangesTheVoiceStaysOnAudioTheHookCanReach() {
        assertEquals(CallRecorder.NATIVE_DEVICE, CallRecorder.audioDevice(CallRecorder.NATIVE_DEVICE));
        on(VoiceChanger.MAN, 0);
        assertEquals(CallRecorder.JAVA_DEVICE, CallRecorder.audioDevice(CallRecorder.NATIVE_DEVICE));
    }

    @Test public void aSavedVoiceThisBuildDoesntKnowIsTheDefaultOne() {
        assertEquals(VoiceChanger.MAN, Settings.CALL_VOICE.defaultValue);
        for (String odd : new String[] {null, "", "chipmunk"}) assertEquals(VoiceChanger.MAN, CallVoice.normalized(odd));
        for (String voice : CallVoice.voices()) assertEquals(voice, CallVoice.normalized(voice));
        assertFalse(CallVoice.voices().contains(VoiceChanger.OFF));
        assertEquals(VoiceChanger.PRESETS.size() - 1, CallVoice.voices().size());
    }

    /** What the JVM says this thread has allocated so far. Android's own class library has no such count, so it's reached by name. */
    private static long allocated() throws Exception {
        Object threads = Class.forName("java.lang.management.ManagementFactory").getMethod("getThreadMXBean").invoke(null);
        Method bytes = Class.forName("com.sun.management.ThreadMXBean").getMethod("getThreadAllocatedBytes", long.class);
        return (long) bytes.invoke(threads, Thread.currentThread().getId());
    }

    private static long cpu() throws Exception {
        Object threads = Class.forName("java.lang.management.ManagementFactory").getMethod("getThreadMXBean").invoke(null);
        return (long) Class.forName("java.lang.management.ThreadMXBean").getMethod("getCurrentThreadCpuTime").invoke(threads);
    }

    /** The engine's audio thread runs this every ten milliseconds, so a block may not make garbage. */
    @Test public void aBlockAllocatesNothing() throws Exception {
        ByteBuffer block = buffer();
        short[] tone = tone(BLOCK);
        for (String voice : CallVoice.voices()) {
            on(voice, 2);
            for (int round = 0; round < 200; round++) said(block, tone);
            // The best of several goes: the virtual machine makes some garbage of its own while it's still compiling this.
            long grew = Long.MAX_VALUE;
            for (int go = 0; go < 8; go++) {
                long before = allocated();
                for (int round = 0; round < 1000; round++) said(block, tone);
                grew = Math.min(grew, allocated() - before);
            }
            // Asking takes about a kilobyte itself. The smallest object there is, once a block, would be sixteen.
            assertTrue(voice + " allocated " + grew + " bytes over 1000 blocks", grew < 8000);
        }
    }

    private void said(ByteBuffer block, short[] tone) {
        for (int i = 0; i < BLOCK; i++) block.putShort(i * 2, tone[i]);
        CallVoice.change(mic, block, BLOCK * 2);
    }

    /** Thirty seconds of a call in well under three seconds of processor time, so a block never holds up the one after it. */
    @Test public void aBlockTakesAFractionOfItsTenMilliseconds() throws Exception {
        ByteBuffer block = buffer();
        short[] tone = tone(BLOCK);
        on(VoiceChanger.HORROR, -2);
        for (int round = 0; round < 200; round++) said(block, tone);
        long before = cpu();
        for (int round = 0; round < 3000; round++) said(block, tone);
        long took = (cpu() - before) / 1_000_000;
        assertTrue("took " + took + " ms", took < 3000);
    }
}
