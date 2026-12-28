package app.hushmessenger.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * The picture half of a call recording, Record the screen too under Record calls (#411). With it on, a recording that
 * starts, by a tap or on its own, asks Android to capture the screen. Say yes and the call's picture and the same mix
 * of both sides the sound file gets go into one MP4, written against the clock the sound is: the recording's own time,
 * holds left out. The sound file is written alongside all the while, so a no, a phone that can't encode, or anything
 * breaking on the way leaves the call as sound, the way it always was. Once the MP4 is finished, the sound file goes.
 *
 * Android 14 and newer ask every time, and nothing an app does can skip that. Android's own encoders, muxer and screen
 * capture are behind {@link Pipeline}, which tests swap, since none of them run off a phone.
 */
final class CallVideo {
    static final String EXTENSION = "mp4";
    static final String MIME = "video/mp4";
    private static final String TAG = "HushMessenger";
    /** The long side of the picture, at most. A call's faces need no more, and every phone's encoder takes it. */
    static final int LONG_SIDE = 1280;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** What makes the MP4. Android's encoders and muxer on a phone. */
    interface Pipeline {
        /** The mixed sound for the frames from [at], fed from the moment the recording starts. Session thread. */
        void sound(long at, ByteBuffer samples) throws IOException;

        /** Android said yes: the picture starts into [file]. Main thread, in the capture service. */
        void picture(Context service, int result, Intent consent, CallRecording.Target file, Owner owner) throws IOException;

        /** Holds the picture, or carries it on. */
        void hold(boolean held);

        /** Ends both tracks and closes the MP4 off. Returns only when it holds the call; throws otherwise. Session thread. */
        void finish() throws IOException;

        /** Lets go of everything, finished or not. Safe to call twice. */
        void release();
    }

    /** Makes a pipeline for a recording with [channels] of sound. Tests swap this. */
    interface Pipelines {
        Pipeline open(int channels) throws IOException;
    }

    /** What the pipeline needs back: the recording's clock, and somewhere to say it broke. */
    interface Owner {
        /** Where a picture timestamp, in microseconds on the phone's monotonic clock, falls in the recording. */
        long recordingMicros(long monotonicMicros);

        /** The pipeline broke on a thread of its own. Any thread. */
        void broke(String what, Throwable error);
    }

    static volatile Pipelines pipelines = CallVideoMp4::new;

    /** The one waiting on Android's question. Asked and answered on the main thread; let go of from either. */
    private static volatile CallVideo asking;
    /** The one in progress, for the capture service to find. */
    private static volatile CallVideo current;

    private enum State { ASKING, CAPTURING, SOUND_ONLY, DONE }

    private final CallRecording.Session session;
    private final Context context;
    private final String name;
    private final Pipeline pipeline;
    // Guarded by this.
    private State state = State.ASKING;
    private CallRecording.Target file;
    private Uri uri;

    private CallVideo(CallRecording.Session session, Context context, String name, Pipeline pipeline) {
        this.session = session;
        this.context = context;
        this.name = name;
        this.pipeline = pipeline;
    }

    static void resetForTests() {
        asking = null;
        current = null;
        pipelines = CallVideoMp4::new;
    }

    /** Whether a recording started now asks for the screen too: the choice on, and Record calls itself in effect. */
    static boolean wanted() {
        return Build.VERSION.SDK_INT >= 29 && Settings.wouldUse(CallRecording.KEY) && Settings.available(CallRecording.KEY)
            && Settings.preferences != null && Settings.preferences.getBoolean(CallRecordings.VIDEO, false);
    }

    /**
     * Asks for the screen for [session], from the Messenger screen in front, and answers the picture half, or null when
     * it's sound only: the choice off, no screen to ask from, or nothing to encode with. Main thread, before the session
     * starts.
     */
    static CallVideo ask(Activity screen, CallRecording.Session session, Context context, String name) {
        if (!wanted()) return null;
        // Android starts no screen for an app that has none in front, so a call that records itself from the background is sound.
        if (screen == null || screen.isFinishing()) {
            Log.i(TAG, "call_recording: no Messenger screen in front to ask for the screen from, so this call is sound only");
            return null;
        }
        Pipeline pipeline;
        try {
            pipeline = pipelines.open(CallRecordings.channels());
        } catch (IOException | RuntimeException unusable) {
            Settings.hookFailedPrivately(CallRecording.KEY, "Couldn't get the call's video ready", unusable);
            return null;
        }
        CallVideo video = new CallVideo(session, context, name, pipeline);
        asking = video;
        current = video;
        try {
            screen.startActivity(new Intent(screen, CallVideoConsent.class));
        } catch (RuntimeException refused) {
            video.broke("Couldn't ask to record the screen", refused);
            return null;
        }
        return video;
    }

    /** Whether a question screen has a recording to ask for. Main thread. */
    static boolean waiting() {
        return asking != null;
    }

    /** Android's answer, from the question screen. Main thread. */
    static void answered(Context screen, int result, Intent consent, Throwable error) {
        CallVideo video = asking;
        asking = null;
        if (video == null) return;
        if (error != null) {
            video.broke("Couldn't ask to record the screen", error);
        } else if (result != Activity.RESULT_OK || consent == null) {
            video.refused();
        } else if (!CallVideoService.start(screen, result, consent)) {
            video.broke("Android didn't let the screen be recorded", new IllegalStateException("the capture service didn't start"));
        }
    }

    /** The capture service couldn't get going, which leaves the call as sound. Main thread. */
    static void unstarted(String what, Throwable error) {
        CallVideo video = current;
        if (video != null) video.broke(what, error);
    }

    /** The capture service is up with Android's yes. False when there's nothing to start any more. Main thread. */
    static boolean consented(Context service, int result, Intent consent) {
        CallVideo video = current;
        return video != null && video.start(service, result, consent);
    }

    private synchronized boolean start(Context service, int result, Intent consent) {
        if (state != State.ASKING) return false;
        CallRecording.Target opened = null;
        try {
            opened = CallRecording.store.open(context, name);
            file = opened;
            pipeline.picture(service, result, consent, opened, owner);
            state = State.CAPTURING;
            Log.i(TAG, "call_recording: the screen is recorded too");
            return true;
        } catch (IOException | RuntimeException error) {
            broke("Couldn't start recording the screen", error);
            return false;
        }
    }

    /** Wraps the sound file's own sink, so the same mix reaches the video too. A failure here leaves the sound file alone. */
    CallMix.Sink alongside(CallMix.Sink sound) {
        return new CallMix.Sink() {
            @Override public void write(long at, ByteBuffer samples) throws IOException {
                ByteBuffer copy = samples.duplicate().order(samples.order());
                sound.write(at, samples);
                sound(at, copy);
            }

            @Override public void pumped() throws IOException {
                sound.pumped();
            }

            @Override public void finish() throws IOException {
                sound.finish();
            }

            @Override public long most() {
                return sound.most();
            }

            @Override public void release() {
                sound.release();
            }
        };
    }

    private synchronized void sound(long at, ByteBuffer samples) {
        if (state != State.ASKING && state != State.CAPTURING) return;
        try {
            pipeline.sound(at, samples);
        } catch (IOException | RuntimeException error) {
            broke("Couldn't put the call's sound in its video", error);
        }
    }

    /** The recording was held or carried on. */
    synchronized void hold(boolean held) {
        if (state != State.ASKING && state != State.CAPTURING) return;
        try {
            pipeline.hold(held);
        } catch (RuntimeException error) {
            broke("Couldn't hold the call's video", error);
        }
    }

    /** The person said no, which leaves the call as sound and is no failure. */
    private synchronized void refused() {
        if (state != State.ASKING) return;
        Log.i(TAG, "call_recording: the screen wasn't recorded, the answer was no, so this call is sound only");
        end(State.SOUND_ONLY);
    }

    /** Something broke: the call goes on as sound, and the switch's row says what went wrong. */
    synchronized void broken(String what, Throwable error) {
        if (state != State.ASKING && state != State.CAPTURING) return;
        Settings.hookFailedPrivately(CallRecording.KEY, what, error);
        end(State.SOUND_ONLY);
    }

    /** Something broke, on whichever thread it was found. */
    private void broke(String what, Throwable error) {
        if (Looper.myLooper() == Looper.getMainLooper()) broken(what, error);
        else MAIN.post(() -> broken(what, error));
    }

    /** What the pipeline is handed back: the recording's clock, and this to say it broke. */
    private final Owner owner = new Owner() {
        @Override public long recordingMicros(long monotonicMicros) {
            // The picture comes stamped on the monotonic clock and the sound is placed on elapsedRealtime, so it moves across.
            long offset = (SystemClock.elapsedRealtimeNanos() - System.nanoTime()) / 1000;
            return session.micros(monotonicMicros + offset);
        }

        @Override public void broke(String what, Throwable error) {
            CallVideo.this.broke(what, error);
        }
    };

    /** Lets go of the pipeline, the capture service, the question and the unfinished MP4. */
    private void end(State to) {
        state = to;
        pipeline.release();
        if (file != null) {
            try {
                file.close(false);
            } catch (IOException | RuntimeException error) {
                Settings.hookFailedPrivately(CallRecording.KEY, "Couldn't take away the unfinished video", error);
            }
            file = null;
        }
        if (asking == this) asking = null;
        if (current == this) current = null;
        CallVideoService.stop();
        MAIN.post(CallVideoConsent::withdraw);
    }

    /**
     * The recording is over: ends the picture and the MP4, and answers whether it holds the call, in which case it's
     * kept. A call with no sound to keep [keep]s no video either, since the sound is what failed. Session thread, once all
     * the sound is in.
     */
    synchronized boolean finish(boolean keep) {
        if (state != State.CAPTURING || !keep) {
            if (state == State.ASKING || state == State.CAPTURING) end(State.DONE);
            state = State.DONE;
            return false;
        }
        boolean pictured = false;
        try {
            pipeline.finish();
            pictured = true;
        } catch (IOException | RuntimeException error) {
            Settings.hookFailedPrivately(CallRecording.KEY, "Couldn't finish the call's video", error);
        }
        pipeline.release();
        CallRecording.Target done = file;
        file = null;
        try {
            if (done != null) done.close(pictured);
        } catch (IOException | RuntimeException error) {
            Settings.hookFailedPrivately(CallRecording.KEY, "Couldn't save the call's video", error);
            pictured = false;
        }
        uri = pictured && done != null ? done.uri() : null;
        end(State.DONE);
        return pictured;
    }

    /** Where the kept video went, for the notification that says so. */
    synchronized Uri uri() {
        return uri;
    }

    String name() {
        return name;
    }

    // Timing, kept apart from Android so the tests can hold it to account.

    /**
     * Where [moment] falls in a recording that began at [began], with the holds in [holds] (start and end, in order,
     * the last ending at Long.MAX_VALUE while it's still held) left out. Before the start is 0, and a moment inside a
     * hold sits where the hold began. Any unit, as long as all three share it.
     */
    static long into(long moment, long began, long[] holds) {
        if (moment <= began) return 0;
        long held = 0;
        for (int i = 0; i + 1 < holds.length; i += 2) {
            long from = holds[i], to = holds[i + 1];
            if (moment <= from) break;
            if (moment < to) return from - began - held;
            held += to - from;
        }
        return moment - began - held;
    }

    /** The microsecond the sound frame [frames] in starts at. */
    static long soundMicros(long frames) {
        return frames * 1_000_000L / CallMix.RATE;
    }

    /** A track's next timestamp: [wanted], or just after [last] when that would go backwards, which a muxer refuses. */
    static long after(long wanted, long last) {
        return wanted > last ? wanted : last + 1;
    }

    /** The picture's width and height: the screen's, made small enough to {@link #LONG_SIDE}, each a multiple of 16. */
    static int[] size(int width, int height) {
        double scale = Math.min(1.0, LONG_SIDE / (double) Math.max(1, Math.max(width, height)));
        return new int[] {block(width * scale), block(height * scale)};
    }

    private static int block(double side) {
        return Math.max(16, (int) Math.round(side) / 16 * 16);
    }

    /**
     * The picture's size for a picked quality (#432): the screen's short side made [shortSide], never bigger than the
     * screen itself, each side a multiple of 16. A short side of 0 is Automatic, {@link #size(int, int)}.
     */
    static int[] size(int width, int height, int shortSide) {
        if (shortSide <= 0) return size(width, height);
        double scale = Math.min(1.0, shortSide / (double) Math.max(1, Math.min(width, height)));
        return new int[] {block(width * scale), block(height * scale)};
    }

    /** About 2 Mbit/s for a phone's screen at 1280, which keeps faces and text sharp for a little under 1 GB an hour. */
    static int bitRate(int width, int height) {
        return Math.max(500_000, width * height * 3);
    }

    /**
     * {@link #bitRate(int, int)} at [framesPerSecond] in place of 30, and three fifths of it for H.265, which keeps the
     * same picture on that much less (#432).
     */
    static int bitRate(int width, int height, int framesPerSecond, boolean hevc) {
        long bits = Math.max(500_000L, (long) width * height * framesPerSecond / 10);
        return (int) Math.min(Integer.MAX_VALUE, hevc ? bits * 3 / 5 : bits);
    }

    /** The picture's codec: H.265 when it's picked and the phone has an encoder for it, H.264 otherwise (#432). */
    static String codec() {
        if (Settings.preferences != null && Settings.preferences.getBoolean(CallRecordings.HEVC, false)) {
            try {
                MediaFormat wanted = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_HEVC, LONG_SIDE, 720);
                if (new MediaCodecList(MediaCodecList.REGULAR_CODECS).findEncoderForFormat(wanted) != null)
                    return MediaFormat.MIMETYPE_VIDEO_HEVC;
            } catch (RuntimeException unknown) {
                // No list of encoders to ask, so H.264, which every phone has.
            }
        }
        return MediaFormat.MIMETYPE_VIDEO_AVC;
    }
}
