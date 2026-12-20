/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Gboard: stops Rambler after the user has said nothing for a chosen number of seconds.
 *
 * Rambler runs on three engines (Google's server, on-device SODA, Rambler Lite) and none of them tells the keyboard
 * when the user stops talking. What they all share is the microphone: every {@link AudioRecord#read} in Gboard is
 * routed through {@link #read} here, so Jigar hears the same sound the recogniser gets and decides "talking" itself.
 * That works the same on every engine and every phone. Talking restarts a countdown; when it runs out, Gboard's own
 * voice time-out ends the session, the same one that ends standard voice typing after a pause.
 *
 * The recogniser's own "speech started" (every engine reports it) also restarts the countdown. Gboard's 0-100 voice
 * level decides talking only when no microphone sound reaches Jigar.
 */
public final class GboardRambler {
    /** Seconds of silence before Rambler stops; 0 = never (Gboard's own behaviour). */
    public static final String SECONDS = "gboard_rambler_stop";
    public static final int[] CHOICES = {0, 3, 5, 10, 20};

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static Runnable pending;

    /** Gboard's voice time-out and whether this session is Rambler, as last seen by the voice listener. */
    private static volatile Object sessionTimer;
    private static volatile boolean sessionRambler;
    /** Set once the user has actually been heard talking in this session: nothing is stopped before that. */
    private static volatile boolean spoken;
    private static boolean waitingLogged;
    private static boolean waitingLoud;

    private GboardRambler() {}

    public static int seconds(Context context) {
        return context == null ? 0 : JigarPrefs.store(context).getInt(SECONDS, 0);
    }

    public static void setSeconds(Context context, int seconds) {
        JigarPrefs.store(context).edit().putInt(SECONDS, seconds).apply();
    }

    public static String label(int seconds) {
        return seconds <= 0 ? "Off" : seconds + " seconds of silence";
    }

    /** A voice session started: forget any countdown from the one before. */
    public static synchronized void started() {
        if (pending != null) MAIN.removeCallbacks(pending);
        pending = null;
        logged = 0;
        floor = -1f;
        recent.clear();
        lastLevelAt = 0L;
        blindSession = false;
        sessionTimer = null;
        sessionRambler = false;
        spoken = false;
        waitingLogged = false;
        waitingLoud = false;
        Sound.resetRequested = true;
        JigarAudio.start();
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Microphone: the patch sends every AudioRecord.read in Gboard through these (same arguments, same result).
    // ---------------------------------------------------------------------------------------------------------------
    // ---------------------------------------------------------------------------------------------------------------
    // Microphone accounting: proof of what actually arrives, so a phone test reads as numbers instead of a guess.
    // ---------------------------------------------------------------------------------------------------------------

    private static volatile long micReads;
    private static volatile long micBytes;
    private static volatile long micLoggedAt;
    private static volatile boolean micRambler;

    private static void mic(int got) {
        if (got <= 0) return;
        micReads++;
        micBytes += got;
        micRambler = sessionRambler;
        long now = SystemClock.uptimeMillis();
        if (micLoggedAt == 0L) micLoggedAt = now;
        if (now - micLoggedAt < 5000L) return;
        JigarLog.debug("gboard rambler mic: " + micReads + " reads, " + (micBytes / 1024L) + " KB in "
                + ((now - micLoggedAt) / 1000L) + " s, rambler=" + micRambler);
        micReads = 0;
        micBytes = 0;
        micLoggedAt = now;
    }


    public static int read(AudioRecord record, byte[] data, int offset, int size) {
        int got = record.read(data, offset, size);
        mic(got);
        if (got > 0 && sessionRambler) {
            try { Sound.bytes(record, data, offset, got); } catch (Throwable error) { Sound.fail(error); }
        }
        return got;
    }

    public static int read(AudioRecord record, byte[] data, int offset, int size, int mode) {
        int got = record.read(data, offset, size, mode);
        mic(got);
        if (got > 0 && sessionRambler) {
            try { Sound.bytes(record, data, offset, got); } catch (Throwable error) { Sound.fail(error); }
        }
        return got;
    }

    public static int read(AudioRecord record, short[] data, int offset, int size) {
        int got = record.read(data, offset, size);
        mic(got);
        if (got > 0 && sessionRambler) {
            try { Sound.shorts(record, data, offset, got); } catch (Throwable error) { Sound.fail(error); }
        }
        return got;
    }

    public static int read(AudioRecord record, short[] data, int offset, int size, int mode) {
        int got = record.read(data, offset, size, mode);
        mic(got);
        if (got > 0 && sessionRambler) {
            try { Sound.shorts(record, data, offset, got); } catch (Throwable error) { Sound.fail(error); }
        }
        return got;
    }

    public static int read(AudioRecord record, float[] data, int offset, int size, int mode) {
        int got = record.read(data, offset, size, mode);
        mic(got);
        if (got > 0 && sessionRambler) {
            try { Sound.floats(record, data, offset, got); } catch (Throwable error) { Sound.fail(error); }
        }
        return got;
    }

    /** A direct buffer read always lands at the start of the buffer, whatever its position. */
    public static int read(AudioRecord record, ByteBuffer data, int size) {
        int got = record.read(data, size);
        mic(got);
        if (got > 0 && sessionRambler) {
            try { Sound.buffer(record, data, got); } catch (Throwable error) { Sound.fail(error); }
        }
        return got;
    }

    public static int read(AudioRecord record, ByteBuffer data, int size, int mode) {
        int got = record.read(data, size, mode);
        mic(got);
        if (got > 0 && sessionRambler) {
            try { Sound.buffer(record, data, got); } catch (Throwable error) { Sound.fail(error); }
        }
        return got;
    }

    /** True while microphone sound is reaching Jigar, so the voice level is not needed to tell talking. */
    private static boolean soundFlowing() {
        return SystemClock.uptimeMillis() - Sound.heardAt < 1000L;
    }

    /** Jigar's sound check found talking in the microphone (called off the lock of {@link Sound}). */
    static void talkingFromSound() {
        Object timer = sessionTimer;
        if (!sessionRambler || timer == null) return;
        spoken = true;
        heard(timer, true);
    }

    /**
     * Tells talking from silence by the microphone sound alone, 20 ms at a time. A voice is loud against the room's
     * own noise <b>and</b> starts and stops fast (syllables); a fan, wind or a road may be loud, but it swells slowly
     * and stays. So a moment counts as talking only when several of the last 300 ms rise well above the quiet end of
     * the last 3 seconds and something jumped up within 60 ms in the last half second. Rumble under 150 Hz (wind,
     * engine, handling) is filtered out first.
     */
    static final class Sound {
        /** How far above the room's quiet end a frame must be (dB) in a quiet room. */
        static final float ABOVE_NOISE_DB = 8f;
        /** How far above the room's loud end a frame must be (dB); this is what works when a loud room squeezes the range. */
        static final float NEAR_NOISE_DB = 4f;
        /** Rooms quieter than this (dB) are where the quiet-end rule works. */
        static final float QUIET_ROOM_DB = -45f;
        /** A syllable onset: this many dB up within 60 ms. */
        static final float ONSET_DB = 4f;
        /** Frames below this (dB of full scale) are digital silence, never talking. */
        static final float SILENT_DB = -75f;
        private static final int FLOOR_FRAMES = 750; // 15 s of 20 ms frames
        private static final int TALK_FRAMES = 15;   // 300 ms
        private static final int TALK_NEEDED = 3;
        private static final int ONSET_FRAMES = 25;  // 500 ms
        private static final long REPORT_EVERY_MS = 250L;

        static volatile boolean resetRequested = true;
        static volatile long heardAt;

        private static final float[] floorRing = new float[FLOOR_FRAMES];
        private static final float[] sorted = new float[FLOOR_FRAMES];
        private static final boolean[] loud = new boolean[ONSET_FRAMES];
        private static final boolean[] onset = new boolean[ONSET_FRAMES];
        private static final float[] lastDb = new float[3];
        private static final float[] secDb = new float[64];
        private static int secCount;
        private static int secLoud;
        private static float lastNoise = Float.NaN;
        private static int floorCount;
        private static int floorAt;
        private static int frames;
        private static int rate;
        private static int channels;
        private static int frameSize;
        private static int inFrame;
        private static int channelAt;
        private static double energy;
        private static float hpIn;
        private static float hpOut;
        private static float hpAlpha;
        private static long reportedAt;
        private static long loggedAt;
        private static int failures;
        private static boolean talkingNow;

        private Sound() {}

        /** True when the room is quiet enough (or not measured yet) for the quiet-end rule to work. */
        static boolean quietRoom() {
            return Float.isNaN(lastNoise) || lastNoise < QUIET_ROOM_DB;
        }

        static void fail(Throwable error) {
            if (failures++ < 3) JigarLog.error(null, "Rambler sound check failed", error);
        }

        private static void prepare(AudioRecord record) {
            if (resetRequested) {
                resetRequested = false;
                floorCount = 0;
                floorAt = 0;
                frames = 0;
                rate = 0;
                Arrays.fill(loud, false);
                Arrays.fill(onset, false);
                Arrays.fill(lastDb, SILENT_DB);
                secCount = 0;
                secLoud = 0;
                lastNoise = Float.NaN;
            }
            int r = record.getSampleRate();
            int c = Math.max(1, record.getChannelCount());
            if (r == rate && c == channels) return;
            rate = r > 0 ? r : 16000;
            channels = c;
            frameSize = Math.max(1, rate / 50);
            double rc = 1.0 / (2 * Math.PI * 150.0);
            hpAlpha = (float) (rc / (rc + 1.0 / rate));
            inFrame = 0;
            channelAt = 0;
            energy = 0;
            hpIn = 0;
            hpOut = 0;
        }

        static void bytes(AudioRecord record, byte[] data, int offset, int count) {
            boolean talking;
            synchronized (Sound.class) {
                prepare(record);
                talkingNow = false;
                int encoding = record.getAudioFormat();
                int end = offset + count;
                if (encoding == AudioFormat.ENCODING_PCM_8BIT) {
                    for (int i = offset; i < end; i++) sample(((data[i] & 0xff) - 128) / 128f);
                } else if (encoding == AudioFormat.ENCODING_PCM_FLOAT) {
                    for (int i = offset; i + 3 < end; i += 4) {
                        sample(Float.intBitsToFloat((data[i] & 0xff) | (data[i + 1] & 0xff) << 8
                                | (data[i + 2] & 0xff) << 16 | (data[i + 3] & 0xff) << 24));
                    }
                } else {
                    for (int i = offset; i + 1 < end; i += 2) sample((short) ((data[i] & 0xff) | data[i + 1] << 8) / 32768f);
                }
                talking = talkingNow;
            }
            if (talking) talkingFromSound();
        }

        static void buffer(AudioRecord record, ByteBuffer data, int count) {
            boolean talking;
            synchronized (Sound.class) {
                prepare(record);
                talkingNow = false;
                int encoding = record.getAudioFormat();
                int end = Math.min(count, data.capacity());
                if (encoding == AudioFormat.ENCODING_PCM_8BIT) {
                    for (int i = 0; i < end; i++) sample(((data.get(i) & 0xff) - 128) / 128f);
                } else if (encoding == AudioFormat.ENCODING_PCM_FLOAT) {
                    for (int i = 0; i + 3 < end; i += 4) {
                        sample(Float.intBitsToFloat((data.get(i) & 0xff) | (data.get(i + 1) & 0xff) << 8
                                | (data.get(i + 2) & 0xff) << 16 | (data.get(i + 3) & 0xff) << 24));
                    }
                } else {
                    // Gboard orders SODA's buffer to the device's native order, which is little-endian on Android.
                    for (int i = 0; i + 1 < end; i += 2) {
                        sample((short) ((data.get(i) & 0xff) | data.get(i + 1) << 8) / 32768f);
                    }
                }
                talking = talkingNow;
            }
            if (talking) talkingFromSound();
        }

        static void shorts(AudioRecord record, short[] data, int offset, int count) {
            boolean talking;
            synchronized (Sound.class) {
                prepare(record);
                talkingNow = false;
                for (int i = offset; i < offset + count; i++) sample(data[i] / 32768f);
                talking = talkingNow;
            }
            if (talking) talkingFromSound();
        }

        static void floats(AudioRecord record, float[] data, int offset, int count) {
            boolean talking;
            synchronized (Sound.class) {
                prepare(record);
                talkingNow = false;
                for (int i = offset; i < offset + count; i++) sample(data[i]);
                talking = talkingNow;
            }
            if (talking) talkingFromSound();
        }

        /** One interleaved sample; only the first channel is measured. */
        private static void sample(float x) {
            int channel = channelAt;
            channelAt = (channelAt + 1) % channels;
            if (channel != 0) return;
            float y = hpAlpha * (hpOut + x - hpIn);
            hpIn = x;
            hpOut = y;
            energy += (double) y * y;
            if (++inFrame >= frameSize) {
                frame((float) (10 * Math.log10(energy / inFrame + 1e-12)));
                inFrame = 0;
                energy = 0;
            }
        }

        private static void frame(float db) {
            long now = SystemClock.uptimeMillis();
            heardAt = now;
            floorRing[floorAt] = db;
            floorAt = (floorAt + 1) % FLOOR_FRAMES;
            if (floorCount < FLOOR_FRAMES) floorCount++;
            System.arraycopy(floorRing, 0, sorted, 0, floorCount);
            Arrays.sort(sorted, 0, floorCount);
            float noise = sorted[floorCount / 10];
            float middle = sorted[floorCount / 2];
            float loudEnd = sorted[Math.min(floorCount - 1, (int) (floorCount * 0.9f))];

            float before = Math.min(lastDb[0], Math.min(lastDb[1], lastDb[2]));
            lastDb[2] = lastDb[1];
            lastDb[1] = lastDb[0];
            lastDb[0] = db;

            int slot = frames % ONSET_FRAMES;
            // A loud room compresses the range (the phone mic turns itself down), so a fixed margin over the quiet
            // end stops working there: a frame also counts when it beats the room's loud end.
            boolean isLoud = db > SILENT_DB && floorCount >= 25
                    && (db >= noise + ABOVE_NOISE_DB || db >= loudEnd + NEAR_NOISE_DB);
            loud[slot] = isLoud;
            onset[slot] = isLoud && db - before >= ONSET_DB;
            frames++;

            int loudCount = 0;
            for (int i = 0; i < Math.min(TALK_FRAMES, frames); i++) {
                if (loud[(frames - 1 - i) % ONSET_FRAMES]) loudCount++;
            }
            boolean anyOnset = false;
            for (int i = 0; i < Math.min(ONSET_FRAMES, frames); i++) anyOnset |= onset[i];
            boolean talking = loudCount >= TALK_NEEDED && anyOnset;

            if (secCount < secDb.length) secDb[secCount++] = db;
            if (isLoud) secLoud++;

            if (now - loggedAt >= 1000L) {
                loggedAt = now;
                JigarLog.debug("gboard rambler sound p10 " + Math.round(noise) + " p50 " + Math.round(middle) + " p90 "
                        + Math.round(loudEnd) + " dB, " + (secCount == 0 ? 0 : secLoud * 100 / secCount) + "% loud"
                        + (talking ? " talking" : "") + " (" + rate + " Hz)");
                secCount = 0;
                secLoud = 0;
            }
            if (talking && now - reportedAt >= REPORT_EVERY_MS) {
                reportedAt = now;
                talkingNow = true;
            }
        }
    }

    private static void remember(Object timer, boolean rambler) {
        if (timer != null) sessionTimer = timer;
        sessionRambler = rambler;
    }

    /** The recogniser heard speech start; every engine reports this. */
    public static void recognizing(Object timer, boolean rambler) {
        remember(timer, rambler);
        if (!rambler) return;
        // The engine's own speech detection counts as talking: it restarts the countdown, never starts it. That is
        // what a microphone that compresses speech into a few dB needs - on the Fold the level never rises far
        // enough above the room for the sound rule alone, while the recogniser still reports each sentence.
        JigarLog.debug("gboard rambler speech started (recogniser" + (Sound.quietRoom() ? "" : ", loud room") + ")");
        spoken = true;
        heard(timer, true);
    }

    /** The recogniser finished: the session that was dictating is gone. Logged so a rotation can be read afterwards. */
    public static void ended(String why) {
        JigarLog.debug("gboard rambler session ended (" + why + ")");
    }

    /** The recogniser paused (the server engine's end of speech). Logged so a phone test shows when it comes. */
    public static void paused() {
        if (sessionRambler) JigarLog.debug("gboard rambler recogniser paused (end of speech)");
    }

    /** How far above the room's own noise a level must be to count as talking. */
    static final int ABOVE_NOISE = 8;
    /** Levels below this are gaps between Rambler's audio chunks, not the room: they never set the noise floor. */
    static final int GAP = 5;
    /** Rambler's level never goes above this. */
    static final int MAX_LEVEL = 100;
    /** Below this noise floor the surroundings are quiet enough for loudness to work again. */
    static final int QUIET_FLOOR = 40;
    /** The noise floor is the quiet end of the last 3 seconds (about 48 levels). */
    private static final int WINDOW = 48;
    /** "Quiet end" = this share of the recent levels is at or below the floor (the 20th percentile). */
    private static final float QUIET_SHARE = 0.2f;
    /** With no level for this long, Rambler is not listening any more: a countdown still waiting does nothing. */
    private static final long LISTENING_GAP_MS = 1500L;
    private static int logged;
    private static float floor = -1f;
    private static long lastLevelAt;
    /** Once the level is seen stuck high, the whole session stays without auto-stop. */
    private static boolean blindSession;
    private static final java.util.ArrayDeque<Integer> recent = new java.util.ArrayDeque<>();

    /**
     * Rambler's voice level (0-100), sent about 16 times a second while it listens. With microphone sound reaching
     * Jigar the level only keeps the session alive; the rule below is the fallback when it does not. Rooms are never silent: a quiet
     * room on a phone reads 20-35, a fan or air conditioner more. The noise floor is the quiet end of the last 3
     * seconds, so a steady fan stays "noise" and a split-second dip (a gap between audio chunks) cannot drag the
     * floor to zero and turn the fan into "talking". Only a level clearly above the floor counts as talking.
     * Talking restarts the countdown; anything else lets it run. The first level of a session starts it.
     */
    public static synchronized void level(Object timer, boolean rambler, int level) {
        try {
            remember(timer, rambler);
            if (!rambler) return;
            lastLevelAt = SystemClock.uptimeMillis();
            // Microphone sound is arriving: it decides talking; the level only proves Rambler still listens.
            if (soundFlowing()) {
                if (!spoken && !waitingLoud && !Sound.quietRoom()) {
                    waitingLoud = true;
                    JigarLog.debug("gboard rambler loud room: auto-stop waits for the microphone to confirm talking");
                }
                return;
            }
            if (level >= GAP) {
                recent.addLast(level);
                if (recent.size() > WINDOW) recent.removeFirst();
                int[] sorted = new int[recent.size()];
                int i = 0;
                for (int value : recent) sorted[i++] = value;
                Arrays.sort(sorted);
                floor = sorted[Math.min(sorted.length - 1, (int) (sorted.length * QUIET_SHARE))];
            }
            boolean talking = floor >= 0 && level >= floor + ABOVE_NOISE;
            // Some phones (Galaxy Z Fold 8) report the level pinned at or near 100 the whole session. Then talking
            // can never rise 18 above the room, so silence and speech look the same: do not count down at all
            // (Rambler behaves as without the patch) rather than stop it while the user is still speaking.
            // Once seen, it holds for the session: on those phones the level later sinks to 65-85 while the user is
            // still talking, which would otherwise read as silence and cut them off. A real quiet room (floor under
            // 40) means loudness can tell speech from silence again, so auto-stop comes back.
            if (floor + ABOVE_NOISE > MAX_LEVEL) {
                blindSession = true;
            } else if (blindSession && floor >= 0 && floor < QUIET_FLOOR) {
                blindSession = false;
                JigarLog.debug("gboard rambler noise dropped (floor " + (int) floor + "): auto-stop back on");
            }
            if (logged < 400 && (logged < 30 || logged % 16 == 0)) {
                JigarLog.debug("gboard rambler level " + level + " floor " + (int) floor
                        + (talking ? " talking" : "") + (blindSession ? " (level stuck high: auto-stop paused)" : "")
                        + " (no microphone sound: using level)");
            }
            logged++;
            if (blindSession) {
                if (pending != null) MAIN.removeCallbacks(pending);
                pending = null;
                return;
            }
            if (talking) {
                spoken = true;
                heard(timer, true);
            }
        } catch (Throwable error) {
            JigarLog.error(null, "Rambler auto-stop failed", error);
        }
    }

    /** Rambler heard something; {@code timer} is Gboard's voice time-out, {@code rambler} whether Rambler is on. */
    public static synchronized void heard(final Object timer, boolean rambler) {
        try {
            remember(timer, rambler);
            if (!rambler || !(timer instanceof Runnable)) return;
            if (!spoken) {
                if (!waitingLogged) {
                    waitingLogged = true;
                    JigarLog.debug("gboard rambler waiting for the microphone to confirm talking");
                }
                return;
            }
            final int seconds = seconds(JigarLog.application());
            if (seconds <= 0) return;
            if (pending != null) MAIN.removeCallbacks(pending);
            final Runnable[] self = new Runnable[1];
            self[0] = () -> {
                synchronized (GboardRambler.class) {
                    if (pending != self[0]) return;
                    pending = null;
                    // Only Gboard's own time-out decides whether a session is still listening. The microphone
                    // going quiet is not proof: a Bluetooth headset hands its audio over in bursts and stops
                    // reporting levels for seconds at a time, which used to look like the session had ended and
                    // left Rambler running for ever.
                    if (!running(timer)) {
                        JigarLog.debug("gboard rambler countdown ended after the session; nothing to stop");
                        return;
                    }
                }
                // Rambler does not always arm Gboard's own time-out, so fire it either way; if the microphone is
                // already closed, Gboard just notes that there is nothing to stop.
                JigarLog.debug("gboard rambler stopped after " + seconds + " s of silence (time-out "
                        + (running(timer) ? "armed" : "idle") + ")");
                // Gboard runs its time-out on a background thread; do the same.
                JigarAudio.end();
                new Thread((Runnable) timer, "jigar-rambler-stop").start();
            };
            pending = self[0];
            MAIN.postDelayed(pending, seconds * 1000L);
        } catch (Throwable error) {
            JigarLog.error(null, "Rambler auto-stop failed", error);
        }
    }

    /** The time-out keeps one AtomicBoolean: true while a session is listening. */
    private static boolean running(Object timer) {
        try {
            for (Field field : timer.getClass().getDeclaredFields()) {
                if (field.getType() != AtomicBoolean.class) continue;
                field.setAccessible(true);
                return ((AtomicBoolean) field.get(timer)).get();
            }
        } catch (Throwable ignored) {
        }
        return true;
    }
}
