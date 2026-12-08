package app.patchlab.music.aidj;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/**
 * Dedicated low-latency voice playback engine using Android AudioTrack.
 * Dynamically parses WAV/RIFF or L16 PCM headers (never assumes sample rate/channels),
 * applies gentle broadcast RMS normalization + peak limiting + 8ms edge micro-fades
 * to eliminate clicks/pops/clipping, and supports instant cooperative cancellation.
 */
public final class DjAudioEngine {

    public static final class DecodedPcm {
        public final byte[] pcmBytes;
        public final int sampleRate;
        public final int channels;
        public final int bitsPerSample;

        public DecodedPcm(byte[] pcmBytes, int sampleRate, int channels, int bitsPerSample) {
            this.pcmBytes = pcmBytes;
            this.sampleRate = sampleRate;
            this.channels = channels;
            this.bitsPerSample = bitsPerSample;
        }

        public long durationMs() {
            int bytesPerSec = sampleRate * channels * Math.max(1, bitsPerSample / 8);
            if (bytesPerSec <= 0) return 0L;
            return (pcmBytes.length * 1000L) / bytesPerSec;
        }
    }

    private static final Set<AudioTrack> ownTracks =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private volatile AudioTrack activeTrack = null;

    public static boolean isOwnAudioTrack(AudioTrack track) {
        return track != null && ownTracks.contains(track);
    }

    static boolean isWav(byte[] raw) {
        return raw != null && raw.length >= 44 && raw[0] == 'R' && raw[1] == 'I' && raw[2] == 'F' && raw[3] == 'F'
                && raw[8] == 'W' && raw[9] == 'A' && raw[10] == 'V' && raw[11] == 'E';
    }

    public static DecodedPcm decodeAudio(byte[] raw, String mimeType) {
        if (raw == null || raw.length < 64) return null;

        if (isWav(raw)) {
            int sampleRate = 24000;
            int channels = 1;
            int bitsPerSample = 16;
            int pos = 12;
            while (pos + 8 <= raw.length) {
                String chunkId = new String(raw, pos, 4, java.nio.charset.StandardCharsets.US_ASCII);
                int chunkSize = readLeInt(raw, pos + 4);
                pos += 8;
                if (chunkSize < 0 || pos + chunkSize > raw.length) {
                    if ("data".equals(chunkId) && pos < raw.length) {
                        int avail = raw.length - pos;
                        byte[] pcm = new byte[avail];
                        System.arraycopy(raw, pos, pcm, 0, avail);
                        return new DecodedPcm(pcm, sampleRate, channels, bitsPerSample);
                    }
                    break;
                }
                if ("fmt ".equals(chunkId) && chunkSize >= 16) {
                    channels = readLeShort(raw, pos + 2);
                    sampleRate = readLeInt(raw, pos + 4);
                    bitsPerSample = readLeShort(raw, pos + 14);
                } else if ("data".equals(chunkId)) {
                    byte[] pcm = new byte[chunkSize];
                    System.arraycopy(raw, pos, pcm, 0, chunkSize);
                    return new DecodedPcm(pcm, sampleRate, channels, bitsPerSample);
                }
                pos += chunkSize + (chunkSize & 1);
            }
            return null;
        }

        int rate = 24000;
        if (mimeType != null) {
            int idx = mimeType.toLowerCase(java.util.Locale.ROOT).indexOf("rate=");
            if (idx >= 0) {
                StringBuilder digits = new StringBuilder();
                for (int i = idx + 5; i < mimeType.length(); i++) {
                    char c = mimeType.charAt(i);
                    if (Character.isDigit(c)) digits.append(c);
                    else break;
                }
                if (digits.length() > 0) {
                    try {
                        int parsed = Integer.parseInt(digits.toString());
                        if (parsed >= 8000 && parsed <= 96000) rate = parsed;
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        int alignedLen = raw.length & ~1;
        byte[] copy = new byte[alignedLen];
        System.arraycopy(raw, 0, copy, 0, alignedLen);
        return new DecodedPcm(copy, rate, 1, 16);
    }

    public static byte[] processPcm16(byte[] pcm, int sampleRate, int channels) {
        if (pcm == null || pcm.length < 4) return pcm;
        int sampleCount = pcm.length / 2;
        short[] samples = new short[sampleCount];
        ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(samples);

        double sumSq = 0.0;
        int peak = 0;
        for (short s : samples) {
            int a = Math.abs((int) s);
            if (a > peak) peak = a;
            sumSq += (double) s * (double) s;
        }
        if (peak == 0) return pcm;

        double rms = Math.sqrt(sumSq / sampleCount);
        double targetRms = 32767.0 * 0.16;
        double gain = rms > 200.0 ? (targetRms / rms) : 1.0;
        gain = Math.max(0.5, Math.min(2.2, gain));
        double maxAllowedGain = (32767.0 * 0.92) / peak;
        if (gain > maxAllowedGain) gain = maxAllowedGain;

        int fadeFrames = Math.min(sampleCount / (Math.max(1, channels) * 4), Math.max(16, (sampleRate * 8) / 1000));
        int ch = Math.max(1, channels);
        int totalFrames = sampleCount / ch;

        for (int f = 0; f < totalFrames; f++) {
            double env = 1.0;
            if (f < fadeFrames) {
                env = 0.5 * (1.0 - Math.cos(Math.PI * f / fadeFrames));
            } else if (f >= totalFrames - fadeFrames) {
                int rem = totalFrames - 1 - f;
                env = 0.5 * (1.0 - Math.cos(Math.PI * rem / fadeFrames));
            }
            double totalGain = gain * env;
            for (int c = 0; c < ch; c++) {
                int idx = f * ch + c;
                double v = samples[idx] * totalGain;
                if (v > 30145.0) v = 30145.0;
                else if (v < -30145.0) v = -30145.0;
                samples[idx] = (short) Math.round(v);
            }
        }

        byte[] out = new byte[sampleCount * 2];
        ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(samples);
        return out;
    }

    public boolean play(byte[] rawAudio, String mimeType, float voiceVolume, BooleanSupplier isCancelled) {
        DecodedPcm decoded = decodeAudio(rawAudio, mimeType);
        if (decoded == null || decoded.pcmBytes.length == 0 || decoded.bitsPerSample != 16) {
            return false;
        }
        byte[] processed = processPcm16(decoded.pcmBytes, decoded.sampleRate, decoded.channels);
        int channelMask = decoded.channels >= 2 ? AudioFormat.CHANNEL_OUT_STEREO : AudioFormat.CHANNEL_OUT_MONO;
        int minBuf = AudioTrack.getMinBufferSize(decoded.sampleRate, channelMask, AudioFormat.ENCODING_PCM_16BIT);
        int bufSize = Math.max(minBuf * 2, 8192);

        AudioTrack track = null;
        try {
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();
            AudioFormat fmt = new AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(decoded.sampleRate)
                    .setChannelMask(channelMask)
                    .build();
            track = new AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(fmt)
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build();
            if (track.getState() != AudioTrack.STATE_INITIALIZED) {
                return false;
            }
            ownTracks.add(track);
            activeTrack = track;
            track.setVolume(Math.max(0.05f, Math.min(1.0f, voiceVolume)));
            track.play();

            int chunkSize = 4096;
            int offset = 0;
            while (offset < processed.length) {
                if (isCancelled != null && isCancelled.getAsBoolean()) {
                    try { track.pause(); track.flush(); } catch (Throwable ignored) {}
                    return false;
                }
                int toWrite = Math.min(chunkSize, processed.length - offset);
                int written = track.write(processed, offset, toWrite);
                if (written <= 0) {
                    return false;
                }
                offset += written;
            }
            long drainMs = Math.min(350L, (bufSize * 1000L) / Math.max(1, decoded.sampleRate * decoded.channels * 2));
            long waited = 0L;
            while (waited < drainMs) {
                if (isCancelled != null && isCancelled.getAsBoolean()) return false;
                Thread.sleep(25L);
                waited += 25L;
            }
            return true;
        } catch (Throwable t) {
            return false;
        } finally {
            activeTrack = null;
            if (track != null) {
                ownTracks.remove(track);
                try {
                    if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                        track.stop();
                    }
                } catch (Throwable ignored) {}
                try { track.release(); } catch (Throwable ignored) {}
            }
        }
    }

    public void stopImmediately() {
        AudioTrack t = activeTrack;
        if (t != null) {
            try { t.pause(); } catch (Throwable ignored) {}
            try { t.flush(); } catch (Throwable ignored) {}
            try { t.stop(); } catch (Throwable ignored) {}
        }
    }

    public static byte[] generateDiagnosticChimeWav(int sampleRate, int durationMs) {
        int totalSamples = (sampleRate * durationMs) / 1000;
        byte[] pcm = new byte[totalSamples * 2];
        ByteBuffer bb = ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            double freq = (i < totalSamples / 2) ? 440.0 : 554.37;
            double env = Math.sin(Math.PI * i / totalSamples);
            short sample = (short) Math.round(Math.sin(2.0 * Math.PI * freq * t) * 14000.0 * env);
            bb.putShort(sample);
        }
        return wrapPcmAsWav(pcm, sampleRate, 1, 16);
    }

    public static byte[] wrapPcmAsWav(byte[] pcm, int sampleRate, int channels, int bitsPerSample) {
        int byteRate = sampleRate * channels * (bitsPerSample / 8);
        int blockAlign = channels * (bitsPerSample / 8);
        byte[] wav = new byte[44 + pcm.length];
        ByteBuffer bb = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN);
        bb.put(new byte[]{'R', 'I', 'F', 'F'});
        bb.putInt(36 + pcm.length);
        bb.put(new byte[]{'W', 'A', 'V', 'E'});
        bb.put(new byte[]{'f', 'm', 't', ' '});
        bb.putInt(16);
        bb.putShort((short) 1);
        bb.putShort((short) channels);
        bb.putInt(sampleRate);
        bb.putInt(byteRate);
        bb.putShort((short) blockAlign);
        bb.putShort((short) bitsPerSample);
        bb.put(new byte[]{'d', 'a', 't', 'a'});
        bb.putInt(pcm.length);
        bb.put(pcm);
        return wav;
    }

    private static int readLeShort(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static int readLeInt(byte[] b, int off) {
        return (b[off] & 0xFF)
                | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16)
                | ((b[off + 3] & 0xFF) << 24);
    }
}
