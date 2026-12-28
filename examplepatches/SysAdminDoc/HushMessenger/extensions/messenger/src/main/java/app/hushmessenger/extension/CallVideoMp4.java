package app.hushmessenger.extension;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.Intent;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.Surface;
import java.io.FileDescriptor;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;

/**
 * Android's half of Record the screen too (#411): the call's mixed sound into an AAC encoder from the moment the
 * recording starts, the screen through a virtual display into an H.264 encoder once Android says yes, and both into one
 * MP4. The sound is stamped by its frame in the recording, and the picture by when Android drew it, moved onto the
 * recording's own clock by {@link CallVideo.Owner#recordingMicros}, so the two stay in step and a hold leaves both out.
 * What comes out before the MP4 can start, which needs both tracks' formats and the file, waits in memory.
 */
@TargetApi(29)
final class CallVideoMp4 implements CallVideo.Pipeline {
    private static final String SOUND = MediaFormat.MIMETYPE_AUDIO_AAC;
    /** Ten milliseconds, for every wait on an encoder. */
    private static final long WAIT_US = 10_000;
    /** How long the sound encoder may take to give back a buffer before it counts as stuck. */
    private static final int MOST_TRIES = 100;
    /** How long each track gets to finish once the call is over. */
    private static final long FINISH_MS = 2000;
    /** The most kept in memory while the MP4 waits to start: about half an hour of sound. */
    private static final int MOST_WAITING = 8 << 20;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final int channels;
    private final MediaCodec sound;
    private final MediaCodec.BufferInfo soundInfo = new MediaCodec.BufferInfo();
    /** The frame after the last one handed to the sound encoder. Session thread. */
    private long queued;
    private long soundLast = -1;

    private final Object mux = new Object();
    // Guarded by mux.
    private MediaMuxer muxer;
    private MediaFormat soundFormat, pictureFormat;
    private int soundTrack = -1, pictureTrack = -1;
    private CallRecording.Target file;
    private final ArrayDeque<Object[]> waiting = new ArrayDeque<>();
    private int waitingBytes;
    private long pictureLast = -1;
    private int pictures;

    private volatile MediaCodec picture;
    private Surface surface;
    private MediaProjection projection;
    private VirtualDisplay display;
    private Thread drain;
    private volatile CallVideo.Owner owner;
    private volatile boolean held, ending, released;
    private volatile Throwable trouble;

    CallVideoMp4(int channels) throws IOException {
        this.channels = channels;
        sound = MediaCodec.createEncoderByType(SOUND);
        try {
            // The quality picked under Record calls, or 32 kbps a channel when that's Automatic (#432).
            int bits = CallRecordings.bitsPerSecond(32_000) * channels;
            MediaCodecInfo.AudioCapabilities can = sound.getCodecInfo().getCapabilitiesForType(SOUND).getAudioCapabilities();
            if (can != null) bits = can.getBitrateRange().clamp(bits);
            MediaFormat format = MediaFormat.createAudioFormat(SOUND, CallMix.RATE, channels);
            format.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
            format.setInteger(MediaFormat.KEY_BIT_RATE, bits);
            format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, CallMix.RATE / 5 * 2 * channels);
            sound.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            sound.start();
        } catch (RuntimeException unusable) {
            sound.release();
            throw unusable;
        }
    }

    @Override public void sound(long at, ByteBuffer samples) throws IOException {
        if (released || ending) return;
        int frameBytes = 2 * channels;
        long frame = at;
        int tries = 0;
        while (samples.remaining() >= frameBytes) {
            int index = sound.dequeueInputBuffer(WAIT_US);
            if (index < 0) {
                if (++tries > MOST_TRIES) throw new IOException("the sound encoder stopped taking sound");
                drainSound(0);
                continue;
            }
            ByteBuffer input = sound.getInputBuffer(index);
            if (input == null) throw new IOException("the sound encoder gave no buffer");
            input.clear();
            int bytes = Math.min(input.remaining() / frameBytes * frameBytes, samples.remaining() / frameBytes * frameBytes);
            if (bytes <= 0) throw new IOException("the sound encoder's buffers are too small");
            ByteBuffer piece = samples.duplicate();
            piece.limit(piece.position() + bytes);
            input.put(piece);
            samples.position(samples.position() + bytes);
            sound.queueInputBuffer(index, 0, bytes, CallVideo.soundMicros(frame), 0);
            frame += bytes / frameBytes;
            queued = frame;
            drainSound(0);
        }
    }

    /** Hands what the sound encoder has made to the MP4. With [untilMs], waits that long for the end of it. */
    private void drainSound(long untilMs) throws IOException {
        long deadline = System.currentTimeMillis() + untilMs;
        while (true) {
            int index = sound.dequeueOutputBuffer(soundInfo, untilMs > 0 ? WAIT_US : 0);
            if (index == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (untilMs <= 0) return;
                if (System.currentTimeMillis() > deadline) throw new IOException("the sound encoder didn't finish");
                continue;
            }
            if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                synchronized (mux) {
                    soundFormat = sound.getOutputFormat();
                    startMuxer();
                }
                continue;
            }
            if (index < 0) continue;
            ByteBuffer out = sound.getOutputBuffer(index);
            boolean end = (soundInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
            try {
                if (out != null && soundInfo.size > 0 && (soundInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                    soundLast = CallVideo.after(soundInfo.presentationTimeUs, soundLast);
                    write(false, out, soundInfo, soundLast);
                }
            } finally {
                sound.releaseOutputBuffer(index, false);
            }
            if (end) return;
        }
    }

    @Override public void picture(Context service, int result, Intent consent, CallRecording.Target file, CallVideo.Owner owner) throws IOException {
        this.owner = owner;
        synchronized (mux) {
            this.file = file;
        }
        MediaProjectionManager projections = service.getSystemService(MediaProjectionManager.class);
        DisplayManager displays = service.getSystemService(DisplayManager.class);
        if (projections == null || displays == null) throw new IOException("no screen capture on this phone");
        projection = projections.getMediaProjection(result, consent);
        if (projection == null) throw new IOException("Android gave no screen to record");
        DisplayMetrics metrics = new DisplayMetrics();
        Display screen = displays.getDisplay(Display.DEFAULT_DISPLAY);
        if (screen == null) throw new IOException("no screen to record");
        realMetrics(screen, metrics);
        String mime = CallVideo.codec();
        MediaCodec encoder = MediaCodec.createEncoderByType(mime);
        picture = encoder;
        MediaCodecInfo.VideoCapabilities can = encoder.getCodecInfo().getCapabilitiesForType(mime).getVideoCapabilities();
        // A picked quality (#432) is a short side and frames a second; Automatic is the long side at 1280 and 30.
        boolean picked = CallRecordings.videoShortSide() > 0;
        int frames = CallRecordings.videoFramesPerSecond();
        int[] size = CallVideo.size(metrics.widthPixels, metrics.heightPixels, CallRecordings.videoShortSide());
        for (int smaller = 0; smaller < 4 && can != null && !(can.isSizeSupported(size[0], size[1])
                && (!picked || can.areSizeAndRateSupported(size[0], size[1], frames))); smaller++)
            size = CallVideo.size(size[0] * 4 / 5, size[1] * 4 / 5, Integer.MAX_VALUE);
        if (picked && can != null && !can.areSizeAndRateSupported(size[0], size[1], frames)) frames = 30;
        int bitRate = CallVideo.bitRate(size[0], size[1], frames, MediaFormat.MIMETYPE_VIDEO_HEVC.equals(mime));
        if (can != null) bitRate = can.getBitrateRange().clamp(bitRate);
        MediaFormat format = MediaFormat.createVideoFormat(mime, size[0], size[1]);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
        format.setInteger(MediaFormat.KEY_BIT_RATE, bitRate);
        format.setInteger(MediaFormat.KEY_FRAME_RATE, frames);
        // The screen draws as often as it likes; a picked rate drops the frames past it rather than encoding them all.
        if (picked) format.setFloat(MediaFormat.KEY_MAX_FPS_TO_ENCODER, frames);
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2);
        // A still screen still gets a frame now and then, so the picture never stalls behind the sound.
        format.setLong(MediaFormat.KEY_REPEAT_PREVIOUS_FRAME_AFTER, 100_000);
        encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
        surface = encoder.createInputSurface();
        encoder.start();
        if (held) suspend(encoder, true);
        // Android 14 and newer refuse a virtual display from a projection nothing is listening to.
        projection.registerCallback(new MediaProjection.Callback() {
            @Override public void onStop() {
                if (!ending && !released) owner.broke("Android stopped recording the screen", new IllegalStateException("the projection stopped"));
            }
        }, MAIN);
        display = projection.createVirtualDisplay("HushCallVideo", size[0], size[1], metrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, surface, null, MAIN);
        if (display == null) throw new IOException("Android made no display to record");
        drain = new Thread(this::drainPicture, "HushCallVideo");
        drain.setDaemon(true);
        drain.start();
    }

    /** The whole screen's size, bars and all, which a service with no window of its own can still read. */
    @SuppressWarnings("deprecation")
    private static void realMetrics(Display screen, DisplayMetrics metrics) {
        screen.getRealMetrics(metrics);
    }

    /** The picture encoder's own thread, from its first frame to its last. */
    private void drainPicture() {
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        try {
            while (!released) {
                MediaCodec encoder = picture;
                if (encoder == null) return;
                int index = encoder.dequeueOutputBuffer(info, WAIT_US);
                if (index == MediaCodec.INFO_TRY_AGAIN_LATER) continue;
                if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    synchronized (mux) {
                        pictureFormat = encoder.getOutputFormat();
                        startMuxer();
                    }
                    continue;
                }
                if (index < 0) continue;
                ByteBuffer out = encoder.getOutputBuffer(index);
                boolean end = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                try {
                    if (out != null && info.size > 0 && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        long at;
                        synchronized (mux) {
                            pictureLast = CallVideo.after(Math.max(0, owner.recordingMicros(info.presentationTimeUs)), pictureLast);
                            at = pictureLast;
                        }
                        write(true, out, info, at);
                    }
                } finally {
                    encoder.releaseOutputBuffer(index, false);
                }
                if (end) return;
            }
        } catch (Throwable error) {
            if (released) return;
            trouble = error;
            if (!ending) owner.broke("Couldn't record the call's screen", error);
        }
    }

    /** One encoded sample into the MP4, or into memory until it can start. */
    private void write(boolean ofPicture, ByteBuffer data, MediaCodec.BufferInfo info, long at) throws IOException {
        synchronized (mux) {
            if (muxer == null) {
                if (waitingBytes + info.size > MOST_WAITING) throw new IOException("the screen's picture never started");
                ByteBuffer copy = ByteBuffer.allocate(info.size);
                ByteBuffer from = data.duplicate();
                from.position(info.offset).limit(info.offset + info.size);
                copy.put(from).flip();
                waiting.add(new Object[] {ofPicture, copy, info.flags, at});
                waitingBytes += info.size;
                return;
            }
            MediaCodec.BufferInfo stamped = new MediaCodec.BufferInfo();
            stamped.set(info.offset, info.size, at, info.flags);
            muxer.writeSampleData(ofPicture ? pictureTrack : soundTrack, data, stamped);
            if (ofPicture) pictures++;
        }
    }

    /** Starts the MP4 once both tracks are known and the file is there, with whatever waited for it. Holds mux. */
    private void startMuxer() throws IOException {
        if (muxer != null || soundFormat == null || pictureFormat == null || file == null) return;
        FileDescriptor descriptor = file.descriptor();
        if (descriptor == null) throw new IOException("the video's file can't be written by Android's muxer");
        MediaMuxer made = new MediaMuxer(descriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
        pictureTrack = made.addTrack(pictureFormat);
        soundTrack = made.addTrack(soundFormat);
        made.start();
        muxer = made;
        for (Object[] sample : waiting) {
            ByteBuffer data = (ByteBuffer) sample[1];
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            info.set(0, data.remaining(), (Long) sample[3], (Integer) sample[2]);
            boolean ofPicture = (Boolean) sample[0];
            made.writeSampleData(ofPicture ? pictureTrack : soundTrack, data, info);
            if (ofPicture) pictures++;
        }
        waiting.clear();
        waitingBytes = 0;
    }

    @Override public void hold(boolean held) {
        this.held = held;
        MediaCodec encoder = picture;
        if (encoder != null && !released) suspend(encoder, held);
    }

    /** Stops the picture encoder taking frames while the recording is held, and starts the next lot with a whole picture. */
    private static void suspend(MediaCodec encoder, boolean held) {
        Bundle parameters = new Bundle();
        parameters.putInt(MediaCodec.PARAMETER_KEY_SUSPEND, held ? 1 : 0);
        if (!held) parameters.putInt(MediaCodec.PARAMETER_KEY_REQUEST_SYNC_FRAME, 0);
        encoder.setParameters(parameters);
    }

    @Override public void finish() throws IOException {
        ending = true;
        int tries = 0;
        int index;
        while ((index = sound.dequeueInputBuffer(WAIT_US)) < 0) {
            if (++tries > MOST_TRIES) throw new IOException("the sound encoder didn't take its end");
            drainSound(0);
        }
        sound.queueInputBuffer(index, 0, 0, CallVideo.soundMicros(queued), MediaCodec.BUFFER_FLAG_END_OF_STREAM);
        drainSound(FINISH_MS);
        // Nothing more is drawn into the picture, so ending it can't take a frame from after the call.
        VirtualDisplay shown = display;
        display = null;
        if (shown != null) shown.release();
        MediaCodec encoder = picture;
        Thread drained = drain;
        if (encoder == null || drained == null) throw new IOException("the screen was never recorded");
        if (held) suspend(encoder, false);
        encoder.signalEndOfInputStream();
        try {
            drained.join(FINISH_MS);
        } catch (InterruptedException woken) {
            Thread.currentThread().interrupt();
        }
        if (drained.isAlive()) throw new IOException("the picture encoder didn't finish");
        if (trouble != null) throw new IOException("the picture broke", trouble);
        synchronized (mux) {
            if (muxer == null) throw new IOException("the screen's picture never started");
            if (pictures == 0) throw new IOException("the screen gave no picture");
            muxer.stop();
        }
    }

    @Override public void release() {
        if (released) return;
        released = true;
        ending = true;
        VirtualDisplay shown = display;
        display = null;
        if (shown != null) quietly(shown::release);
        MediaProjection screen = projection;
        projection = null;
        if (screen != null) quietly(screen::stop);
        Thread drained = drain;
        if (drained != null && drained != Thread.currentThread()) {
            try {
                drained.join(500);
            } catch (InterruptedException woken) {
                Thread.currentThread().interrupt();
            }
        }
        MediaCodec encoder = picture;
        picture = null;
        if (encoder != null) {
            quietly(encoder::stop);
            quietly(encoder::release);
        }
        Surface input = surface;
        surface = null;
        if (input != null) quietly(input::release);
        quietly(sound::stop);
        quietly(sound::release);
        synchronized (mux) {
            MediaMuxer made = muxer;
            muxer = null;
            if (made != null) {
                // Stopped first, since one that won't stop keeps its file open through release.
                quietly(made::stop);
                quietly(made::release);
            }
            waiting.clear();
            waitingBytes = 0;
        }
    }

    /** Lets go of one thing, which may already be gone, broken or never started. */
    private static void quietly(Runnable step) {
        try {
            step.run();
        } catch (RuntimeException alreadyGone) {
            // Nothing left to let go of.
        }
    }
}
