package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.media.AudioTrack;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Zero-allocation pass-through wrapper around standard android.media.AudioTrack calls.
 * Immune to Media3 / ExoPlayer R8 obfuscation across app updates.
 */
@SuppressWarnings("unused")
public final class AudioTrackTap {

    private AudioTrackTap() {
    }

    public static int writeByteBuffer(AudioTrack track, ByteBuffer audioData, int sizeInBytes, int writeMode) {
        if (track == null || audioData == null) {
            return track != null ? track.write(audioData, sizeInBytes, writeMode) : 0;
        }
        int startPos = audioData.position();
        ByteOrder origOrder = audioData.order();
        int written = track.write(audioData, sizeInBytes, writeMode);
        if (written > 0) {
            RealtimeAudioAnalyzer.enable();
            ByteBuffer slice = audioData.duplicate();
            slice.order(origOrder != null ? origOrder : ByteOrder.nativeOrder());
            slice.position(startPos);
            slice.limit(Math.min(audioData.capacity(), startPos + written));
            RealtimeAudioAnalyzer.feedBuffer(track, slice);
        }
        return written;
    }

    public static int writeByteBufferTs(
            AudioTrack track, ByteBuffer audioData, int sizeInBytes, int writeMode, long timestamp) {
        if (track == null || audioData == null) {
            return track != null ? track.write(audioData, sizeInBytes, writeMode, timestamp) : 0;
        }
        int startPos = audioData.position();
        ByteOrder origOrder = audioData.order();
        int written = track.write(audioData, sizeInBytes, writeMode, timestamp);
        if (written > 0) {
            RealtimeAudioAnalyzer.enable();
            ByteBuffer slice = audioData.duplicate();
            slice.order(origOrder != null ? origOrder : ByteOrder.nativeOrder());
            slice.position(startPos);
            slice.limit(Math.min(audioData.capacity(), startPos + written));
            RealtimeAudioAnalyzer.feedBuffer(track, slice);
        }
        return written;
    }

    public static int writeByteArray(AudioTrack track, byte[] audioData, int offsetInBytes, int sizeInBytes) {
        if (track == null) return 0;
        int written = track.write(audioData, offsetInBytes, sizeInBytes);
        if (written > 0 && audioData != null) {
            RealtimeAudioAnalyzer.enable();
            RealtimeAudioAnalyzer.feedBytes(track, audioData, offsetInBytes, written);
        }
        return written;
    }

    public static int writeByteArrayMode(
            AudioTrack track, byte[] audioData, int offsetInBytes, int sizeInBytes, int writeMode) {
        if (track == null) return 0;
        int written = track.write(audioData, offsetInBytes, sizeInBytes, writeMode);
        if (written > 0 && audioData != null) {
            RealtimeAudioAnalyzer.enable();
            RealtimeAudioAnalyzer.feedBytes(track, audioData, offsetInBytes, written);
        }
        return written;
    }

    public static int writeFloatArray(
            AudioTrack track, float[] audioData, int offsetInFloats, int sizeInFloats, int writeMode) {
        if (track == null) return 0;
        int written = track.write(audioData, offsetInFloats, sizeInFloats, writeMode);
        if (written > 0 && audioData != null) {
            RealtimeAudioAnalyzer.enable();
            RealtimeAudioAnalyzer.feedFloats(track, audioData, offsetInFloats, written);
        }
        return written;
    }

    public static void flush(AudioTrack track) {
        if (track == null) return;
        track.flush();
        RealtimeAudioAnalyzer.onFlush(track);
    }

    public static void play(AudioTrack track) {
        if (track == null) return;
        track.play();
        RealtimeAudioAnalyzer.enable();
        RealtimeAudioAnalyzer.onPlayState(track, true);
    }

    public static void pause(AudioTrack track) {
        if (track == null) return;
        track.pause();
        RealtimeAudioAnalyzer.onPlayState(track, false);
    }

    public static void stop(AudioTrack track) {
        if (track == null) return;
        track.stop();
        RealtimeAudioAnalyzer.onPlayState(track, false);
    }

    public static void release(AudioTrack track) {
        if (track == null) return;
        RealtimeAudioAnalyzer.onRelease(track);
        track.release();
    }
}