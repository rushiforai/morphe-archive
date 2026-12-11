package dev.zioyre.ramblercustomendpoint.audio;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Audio capture and processing for Rambler Custom Endpoint.
 */
public final class AudioCapture {
    private static final String TAG = "AudioCapture";
    private static final int SAMPLE_RATE = 16000;
    private static final int CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO;
    private static final int AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT;
    private static final int BUFFER_SIZE_MS = 100;

    private AudioCapture() {}

    public static int getMinBufferSize() {
        return AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT);
    }

    public static @Nullable AudioRecord createAudioRecord() {
        int minSize = getMinBufferSize();
        if (minSize == AudioRecord.ERROR || minSize == AudioRecord.ERROR_BAD_VALUE) {
            Log.e(TAG, "Invalid buffer size");
            return null;
        }
        int bufferSize = Math.max(minSize, SAMPLE_RATE * BUFFER_SIZE_MS / 1000 * 2);
        AudioRecord record = new AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT,
            bufferSize
        );
        if (record.getState() != AudioRecord.STATE_INITIALIZED) {
            Log.e(TAG, "AudioRecord init failed");
            record.release();
            return null;
        }
        return record;
    }

    public static @NonNull byte[] readChunk(@NonNull AudioRecord record, int maxSize) {
        byte[] buffer = new byte[maxSize];
        int read = record.read(buffer, 0, maxSize);
        if (read <= 0) {
            return new byte[0];
        }
        if (read < buffer.length) {
            byte[] result = new byte[read];
            System.arraycopy(buffer, 0, result, 0, read);
            return result;
        }
        return buffer;
    }

    public static @NonNull ByteBuffer toByteBuffer(@NonNull byte[] data) {
        ByteBuffer buf = ByteBuffer.allocate(data.length);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put(data);
        buf.flip();
        return buf;
    }

    public static float calculateRms(@NonNull byte[] data) {
        long sum = 0;
        for (int i = 0; i < data.length; i += 2) {
            if (i + 1 < data.length) {
                short sample = (short) ((data[i + 1] << 8) | (data[i] & 0xFF));
                sum += sample * sample;
            }
        }
        return (float) Math.sqrt(sum / (data.length / 2.0));
    }

    public static boolean isSilence(@NonNull byte[] data, float threshold) {
        return calculateRms(data) < threshold;
    }
}