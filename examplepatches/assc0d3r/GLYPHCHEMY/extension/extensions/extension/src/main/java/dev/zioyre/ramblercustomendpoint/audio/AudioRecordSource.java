package dev.zioyre.ramblercustomendpoint.audio;

import android.annotation.SuppressLint;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;

import java.io.IOException;

/** Microphone capture via {@link AudioRecord}: 16 kHz, mono, {@code ENCODING_PCM_16BIT}. */
public final class AudioRecordSource implements PcmSource {
    private AudioRecord record;

    @SuppressLint("MissingPermission") // Gboard already holds RECORD_AUDIO; checked by the caller.
    @Override
    public synchronized void start() throws IOException {
        int min = AudioRecord.getMinBufferSize(
                AudioStreamer.SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        if (min <= 0) {
            throw new IOException("AudioRecord does not support 16 kHz mono PCM16 (" + min + ")");
        }
        int size = Math.max(min, AudioStreamer.FRAME_BYTES * 8);
        AudioRecord r = new AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                AudioStreamer.SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                size);
        if (r.getState() != AudioRecord.STATE_INITIALIZED) {
            r.release();
            throw new IOException("Microphone unavailable (AudioRecord not initialized)");
        }
        r.startRecording();
        if (r.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) {
            r.release();
            throw new IOException("Microphone is busy (another app is recording)");
        }
        record = r;
    }

    @Override
    public int read(byte[] buffer) throws IOException {
        AudioRecord r;
        synchronized (this) {
            r = record;
        }
        if (r == null) {
            return -1;
        }
        int off = 0;
        while (off < buffer.length) {
            int n = r.read(buffer, off, buffer.length - off);
            if (n < 0) {
                if (off > 0) {
                    return off;
                }
                // Stopped/released concurrently or a hardware error.
                return -1;
            }
            if (n == 0) {
                return off == 0 ? -1 : off;
            }
            off += n;
        }
        return off;
    }

    @Override
    public synchronized void stop() {
        AudioRecord r = record;
        record = null;
        if (r == null) {
            return;
        }
        try {
            r.stop();
        } catch (Throwable ignored) {
            // Already stopped.
        }
        r.release();
    }
}
