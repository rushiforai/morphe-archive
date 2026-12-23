/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;

/**
 * The picture of one call being recorded (#131), kept in step with its sound. {@link CallVideo}
 * says whose video it is; this takes that video's frames as Telegram's own screen gets them, and
 * has {@link CallVideoEncoder} write them to a file that {@link CallVideoFile} puts together with
 * the sound once the call is over.
 *
 * <p>Frames arrive on the thread that decodes the call, which must never wait. {@link #take} only
 * looks at the clock and hands the frame to this film's own thread. While that thread is still busy
 * with the last one, or when the last one is less than {@link #SHORTEST_US} old, the frame is left
 * out. So a slow phone gets a film with fewer pictures, never a call that stutters.
 *
 * <p>A frame's place in the film comes from the sound: {@link #heard} says how much sound was in the
 * file at a moment, so a pause, a gap in the audio or a late start moves the picture just as much.
 *
 * <p>The film keeps one size from its first picture to its last, the biggest one the video had in
 * its first moments (a call's video starts small and grows). Pictures of any other shape, after a
 * phone is turned or another person is put on stage, are fitted inside it with black around them.
 */
final class CallFilm implements CallRecorder.Film {
    /** WebRTC's frame and its use count, reached through {@link CallVideoHost} on a phone. */
    interface Frames {
        void retain(Object frame) throws ReflectiveOperationException;

        void release(Object frame) throws ReflectiveOperationException;

        /** The frame's width the way it's shown, after its rotation. */
        int width(Object frame) throws ReflectiveOperationException;

        int height(Object frame) throws ReflectiveOperationException;
    }

    /** What the pictures are written to: {@link CallVideoEncoder} on a phone. Only the film's thread calls it. */
    interface Encoder {
        int width();

        int height();

        /** Draws [frame] inside [box] (left, top, width and height) on black, then runs [drawn], then sends it off as the picture at [us]. */
        void frame(Object frame, int[] box, long us, Runnable drawn) throws Exception;

        /** A black picture at [us]. */
        void black(long us) throws Exception;

        /** Ends the file. False when it holds nothing to watch. The encoder is released either way. */
        boolean finish() throws Exception;

        void abandon();
    }

    interface Encoders {
        /** An encoder for a picture of [width] by [height], or as near as the phone can encode, writing to [file]. */
        Encoder open(File file, int width, int height) throws Exception;
    }

    interface Room {
        /** Whether the phone has room for [picture] to grow and be put together with the sound. */
        boolean enough(File picture);
    }

    interface Joiner {
        /** The [picture] and the [sound] in one new file at [out]. */
        void join(File picture, File sound, File out) throws IOException;
    }

    /** Pictures come at most this often: room for thirty a second at an uneven pace. */
    static final long SHORTEST_US = 25_000;
    /** How long a video may grow before the film settles on a size. */
    static final long SETTLE_US = 2_000_000;
    /** A video this long on one side already is as big as calls get. */
    static final int FULL = 1280;
    /** Without sound for this long there's nothing to keep the picture in step with. */
    static final long SILENT_MS = 500;
    /** The clock only follows the sound's jitter slowly, and jumps when it's further off than this. */
    static final long JUMP_US = 80_000;
    /** Every this many pictures the film looks at how much room the phone has left. */
    static final int CHECK_ROOM = 150;
    private static final long SPARE = 256L << 20;
    private static final long NONE = Long.MIN_VALUE;
    private static final long FINISH_SECONDS = 15;

    // Swapped by tests.
    static Room room = CallFilm::enough;

    private final File picture;
    private final Frames frames;
    private final Encoders encoders;
    private final Joiner joiner;
    private final LongSupplier clock;
    private final Consumer<CallFilm> over;
    private final HandlerThread thread;
    private final Handler handler;
    private final AtomicBoolean busy = new AtomicBoolean();

    /** What to add to the phone's clock, in microseconds, for the place in the sound. {@link #NONE} while nothing is recorded. */
    private volatile long offset = NONE;
    private volatile long heardAt;
    private volatile long taken = NONE;
    private volatile boolean closed;

    // Only the film's thread touches these.
    @Nullable private Encoder encoder;
    private boolean failed;
    private boolean ended;
    private int pictures;
    private long first = NONE;
    private long last = NONE;
    private int width;
    private int height;

    CallFilm(File picture, Frames frames, Encoders encoders, Joiner joiner, LongSupplier clock, Consumer<CallFilm> over) {
        this.picture = picture;
        this.frames = frames;
        this.encoders = encoders;
        this.joiner = joiner;
        this.clock = clock;
        this.over = over;
        thread = new HandlerThread("HushTelegram call video", Process.THREAD_PRIORITY_DEFAULT);
        thread.start();
        handler = new Handler(thread.getLooper());
    }

    /** The recorder's thread: at [at] the sound's file held [written] samples. */
    @Override public void heard(long at, long written) {
        long now = written * 1_000_000L / CallMixer.RATE - at * 1000;
        long was = offset;
        offset = was == NONE || Math.abs(now - was) > JUMP_US ? now : was + (now - was) / 8;
        heardAt = at;
    }

    /** The recording is paused, so what's seen now isn't in it. */
    @Override public void paused() {
        offset = NONE;
    }

    /** Where in the sound [now] is, in microseconds, or {@link #NONE} when nothing is being recorded. */
    private long at(long now) {
        long add = offset;
        if (add == NONE || closed || now - heardAt > SILENT_MS) return NONE;
        return Math.max(0, now * 1000 + add);
    }

    /**
     * One frame of the video on stage, on the thread that decoded it. Never waits and never throws:
     * whatever goes wrong here stays out of the call.
     */
    void take(@Nullable Object frame) {
        boolean ours = false;
        try {
            if (frame == null) return;
            long us = at(clock.getAsLong());
            if (us == NONE || taken != NONE && us - taken < SHORTEST_US || !busy.compareAndSet(false, true)) return;
            ours = true;
            taken = us;
            frames.retain(frame);
            if (handler.post(() -> draw(frame, us))) {
                ours = false;
            } else {
                frames.release(frame);
            }
        } catch (Throwable failure) {
            HookStatus.threw(CallRecorder.FAMILY, "call video frame", failure);
        } finally {
            if (ours) busy.set(false);
        }
    }

    /** The video ended and there's no other: the film goes black until one starts. */
    void black() {
        handler.post(() -> {
            try {
                if (encoder == null) {
                    // It was over before the film had a size, so the next video starts that afresh.
                    first = NONE;
                    width = 0;
                    height = 0;
                    return;
                }
                long us = at(clock.getAsLong());
                if (failed || ended || us == NONE || us <= last) return;
                encoder.black(us);
                last = us;
            } catch (Throwable failure) {
                fail(failure);
            }
        });
    }

    private void draw(Object frame, long us) {
        boolean[] released = {false};
        Runnable release = () -> {
            if (released[0]) return;
            released[0] = true;
            try {
                frames.release(frame);
            } catch (Throwable failure) {
                HookStatus.threw(CallRecorder.FAMILY, "call video frame release", failure);
            }
        };
        try {
            if (failed || closed || ended) return;
            int wide = frames.width(frame), high = frames.height(frame);
            if (wide <= 0 || high <= 0) return;
            if (encoder == null) {
                if (first == NONE) first = us;
                if ((long) wide * high > (long) width * height) {
                    width = wide;
                    height = high;
                }
                if (us - first < SETTLE_US && Math.max(wide, high) < FULL) return;
                encoder = encoders.open(picture, width, height);
                // Until the video began there was nothing to see. The picture that opens it stands in for the moments spent on its size.
                if (first > 0) encoder.black(0);
                us = first;
            }
            if (last != NONE && us <= last) return;
            encoder.frame(frame, box(encoder.width(), encoder.height(), wide, high), us, release);
            last = us;
            if (++pictures % CHECK_ROOM == 0 && !room.enough(picture)) full(us);
        } catch (Throwable failure) {
            fail(failure);
        } finally {
            release.run();
            busy.set(false);
        }
    }

    /** Left, top, width and height of the biggest [wide] by [high] picture that fits in [width] by [height], centered, on even pixels. */
    static int[] box(int width, int height, int wide, int high) {
        int fitWide = width, fitHigh = height;
        if ((long) wide * height > (long) high * width) {
            fitHigh = even(Math.round((float) width * high / wide));
        } else {
            fitWide = even(Math.round((float) height * wide / high));
        }
        return new int[]{(width - fitWide) / 2, (height - fitHigh) / 2, fitWide, fitHigh};
    }

    /** The phone is nearly full, so the picture ends here and the sound goes on. */
    private void full(long us) throws Exception {
        encoder.black(us + SHORTEST_US);
        ended = true;
        Utils.showToastShort(L10n.t("The phone is almost full. Only the sound is still recorded."));
    }

    /** Joining the picture and the sound takes as much again as the picture, and the phone needs some left over. */
    static boolean enough(File picture) {
        return picture.getUsableSpace() > picture.length() + SPARE;
    }

    static int even(int side) {
        return Math.max(2, side & ~1);
    }

    private void fail(Throwable failure) {
        HookStatus.threw(CallRecorder.FAMILY, "call video", failure);
        if (failed) return;
        failed = true;
        drop();
        Utils.showToastShort(L10n.t("Couldn't record the video. The sound is still saved."));
    }

    private void drop() {
        Encoder open = encoder;
        encoder = null;
        if (open != null) open.abandon();
        if (!picture.delete() && picture.exists()) picture.deleteOnExit();
    }

    /** Ends the film and puts it together with [sound]. Null when there was no video, or it couldn't be recorded. */
    @Override @Nullable public File finish(File sound) throws IOException {
        closed = true;
        over.accept(this);
        boolean[] whole = {false};
        CountDownLatch done = new CountDownLatch(1);
        handler.post(() -> {
            try {
                Encoder open = encoder;
                encoder = null;
                whole[0] = open != null && !failed && open.finish();
            } catch (Throwable failure) {
                fail(failure);
            } finally {
                done.countDown();
            }
        });
        thread.quitSafely();
        try {
            if (!done.await(FINISH_SECONDS, TimeUnit.SECONDS)) throw new IOException("The call's video never finished");
        } catch (InterruptedException stop) {
            Thread.currentThread().interrupt();
            throw new IOException("Stopped while the call's video was finishing");
        }
        if (!whole[0]) return null;
        File out = new File(picture.getParentFile(), picture.getName().replace(".mp4", "-whole.mp4"));
        try {
            joiner.join(picture, sound, out);
            return out;
        } catch (IOException | RuntimeException failure) {
            if (!out.delete() && out.exists()) out.deleteOnExit();
            throw failure;
        } finally {
            if (!picture.delete() && picture.exists()) picture.deleteOnExit();
        }
    }

    /** Lets go of the film without keeping it. */
    @Override public void abandon() {
        closed = true;
        over.accept(this);
        handler.post(this::drop);
        thread.quitSafely();
    }

    /** Runs what was handed to the film's thread, for tests. */
    boolean settledForTests() throws InterruptedException {
        CountDownLatch done = new CountDownLatch(1);
        return handler.post(done::countDown) && done.await(5, TimeUnit.SECONDS);
    }
}
