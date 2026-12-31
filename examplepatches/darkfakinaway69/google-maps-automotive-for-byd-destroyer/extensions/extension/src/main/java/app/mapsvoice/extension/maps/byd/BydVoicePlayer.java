package app.mapsvoice.extension.maps.byd;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;

import java.io.FileDescriptor;
import java.io.IOException;

/**
 * The player Maps gets for its spoken directions and alert sounds (patch "BYD navigation voice volume").
 * <p>
 * DiLink gives the sounds of a MediaPlayer other attributes depending on the app (its log: reassignAudioAttributes), and in
 * the owner's Destroyer 05 one with the navigation stream was still not heard on the navigation volume (2026-12-30). Voice apps
 * that write their sound to an AudioTrack on that stream are. So with the navigation volume chosen this player reads the whole
 * sound beforehand and writes it to such a track itself; Android's own player then stays silent.
 * <p>
 * A sound that can't be read, or a head unit that refuses the track: Android's player after all, on the navigation stream
 * or as Maps wants it ({@link BydNavigationVoice#chooseSpeakers}). Only what Maps calls is taken over.
 */
public final class BydVoicePlayer extends MediaPlayer {
    private final Handler events = new Handler(Looper.myLooper() != null ? Looper.myLooper() : Looper.getMainLooper());
    private final Object lock = new Object();
    private AudioAttributes maps;
    private OnCompletionListener whenOver;
    private VoiceSound sound;
    private String whyNot;
    /** Set once {@link #prepare} chose the track; null = Android's player plays. */
    private AudioTrack track;
    private int bufferFrames;
    private float left = 1f, right = 1f;
    private boolean started, stopped;
    private volatile boolean over;

    /** Also reached by the other setDataSource methods for a file. */
    @Override
    public void setDataSource(FileDescriptor file, long offset, long length) throws IOException {
        if (sound == null && whyNot == null && BydNavigationVoice.useNavigationStream()) {
            try {
                sound = VoiceSound.read(file, offset, length);
            } catch (Exception e) {
                whyNot = "sound not read: " + e;
                Log.w(BydNavigationVoice.TAG, whyNot);
            }
        }
        super.setDataSource(file, offset, length);
    }

    /** Kept back until {@link #prepare}: a player with attributes tells the system those and not its stream. */
    @Override
    public void setAudioAttributes(AudioAttributes attributes) {
        maps = attributes;
    }

    /** The attributes for Android's player after all. */
    void useAttributes(AudioAttributes attributes) {
        super.setAudioAttributes(attributes);
    }

    @Override
    public void setOnCompletionListener(OnCompletionListener listener) {
        whenOver = listener;
        super.setOnCompletionListener(listener);
    }

    @Override
    public void prepare() throws IOException {
        if (openTrack()) return;
        BydNavigationVoice.chooseSpeakers(this, maps, whyNot);
        super.prepare();
    }

    @SuppressWarnings("deprecation")
    private boolean openTrack() {
        synchronized (lock) {
            if (sound == null || stopped || !BydNavigationVoice.useNavigationStream()) return false;
            AudioTrack made = null;
            try {
                int channels = sound.channels == 1 ? AudioFormat.CHANNEL_OUT_MONO : AudioFormat.CHANNEL_OUT_STEREO;
                int bytes = Math.max(AudioTrack.getMinBufferSize(sound.rate, channels, AudioFormat.ENCODING_PCM_16BIT),
                        sound.rate / 4 * 2 * sound.channels);
                made = new AudioTrack(BydNavigationVoice.STREAM_NAVIGATION, sound.rate, channels,
                        AudioFormat.ENCODING_PCM_16BIT, bytes, AudioTrack.MODE_STREAM);
                if (made.getState() != AudioTrack.STATE_INITIALIZED) throw new IllegalStateException("not ready");
                bufferFrames = bytes / (2 * sound.channels);
                track = made;
                return true;
            } catch (RuntimeException e) {
                if (made != null) made.release();
                whyNot = "track refused: " + e;
                Log.w(BydNavigationVoice.TAG, whyNot);
                return false;
            }
        }
    }

    @Override
    public void start() {
        synchronized (lock) {
            if (track != null) {
                if (started || stopped) return;
                started = true;
                track.setStereoVolume(left, right);
                track.play();
                AudioTrack mine = track;
                new Thread(() -> speak(mine), "BydVoice").start();
                BydNavigationVoice.report("navigation volume, own track", () -> {
                    synchronized (lock) {
                        return over || stopped ? null : mine.getRoutedDevice();
                    }
                });
                return;
            }
        }
        super.start();
    }

    /** Writes the sound and waits until it was heard. This thread alone lets a started track go: nobody else is writing then. */
    private void speak(AudioTrack mine) {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
        try {
            int frame = 2 * sound.channels, frames = sound.pcm.length / frame;
            // Silence after it: a short sound only starts once the buffer is full, and the end of a long one isn't cut off.
            if (write(mine, sound.pcm) && write(mine, new byte[bufferFrames * frame])) {
                long patience = SystemClock.elapsedRealtime() + 1000L * bufferFrames / sound.rate + 2000;
                while (!isStopped() && mine.getPlaybackHeadPosition() < frames && SystemClock.elapsedRealtime() < patience) {
                    SystemClock.sleep(20);
                }
                if (!isStopped()) SystemClock.sleep(100);
            }
        } catch (RuntimeException e) {
            Log.w(BydNavigationVoice.TAG, "track failed", e);
        }
        boolean tell;
        synchronized (lock) {
            tell = !stopped;
            over = true;
            mine.release();
        }
        if (tell) events.post(() -> {
            OnCompletionListener listener = whenOver;
            if (listener != null && !isStopped()) listener.onCompletion(this);
        });
    }

    private boolean write(AudioTrack mine, byte[] pcm) {
        int piece = sound.rate / 20 * 2 * sound.channels;
        for (int at = 0; at < pcm.length; ) {
            if (isStopped()) return false;
            int written = mine.write(pcm, at, Math.min(piece, pcm.length - at));
            if (written < 0) throw new IllegalStateException("write " + written);
            if (written == 0) SystemClock.sleep(10);
            at += written;
        }
        return true;
    }

    private boolean isStopped() {
        synchronized (lock) {
            return stopped;
        }
    }

    /** Silent at once. */
    private void end() {
        synchronized (lock) {
            if (stopped) return;
            stopped = true;
            if (track == null || over) return;
            if (!started) {
                track.release();
                return;
            }
            try {
                track.pause();
                track.flush();
            } catch (IllegalStateException e) {
                Log.w(BydNavigationVoice.TAG, "track not stopped", e);
            }
        }
    }

    @Override
    public void stop() {
        if (track != null) end();
        else super.stop();
    }

    @Override
    public void release() {
        end();
        super.release();
    }

    @Override
    public boolean isPlaying() {
        if (track == null) return super.isPlaying();
        synchronized (lock) {
            return started && !stopped && !over;
        }
    }

    @Override
    public int getDuration() {
        return track == null ? super.getDuration() : sound.milliseconds();
    }

    /** Maps' louder and softer voice is an effect on this session. */
    @Override
    public int getAudioSessionId() {
        return track == null ? super.getAudioSessionId() : track.getAudioSessionId();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setVolume(float left, float right) {
        synchronized (lock) {
            this.left = left;
            this.right = right;
            if (track != null) {
                if (!over && !stopped) track.setStereoVolume(left, right);
                return;
            }
        }
        super.setVolume(left, right);
    }
}
