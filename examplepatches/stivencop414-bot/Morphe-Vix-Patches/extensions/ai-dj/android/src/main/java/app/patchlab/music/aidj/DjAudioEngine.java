package app.patchlab.music.aidj;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.PlaybackParams;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/**
 * Studio-grade low-latency DJ voice playback & DSP engine using Android AudioTrack.
 * - Dynamically parses normal AND streaming WAV/RIFF headers (Deepgram dataSize=0/0x7FFFFFFF/0xFFFFFFFF)
 * - Supports real-time playback speed & pitch tuning via PlaybackParams (eliminates sleepy TTS!)
 * - Applies broadcast studio mic presence EQ / vintage radio filter + procedural DJ stingers
 *   (Radio FM intro/outro sweep, Club riser/drop, Vintage vinyl mic, or Clean Duck) in pure Java DSP.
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

    public interface VoiceEnvelopeListener {
        /** Called per ~85ms audio chunk with normalized vocal RMS energy (0.0 .. 1.0). */
        void onVocalEnergy(float normalizedRms);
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
                long endPos = (long) pos + (long) chunkSize;
                if ("data".equals(chunkId)) {
                    int avail = raw.length - pos;
                    if (avail <= 0) return null;
                    int copyLen = (chunkSize <= 0 || chunkSize == 0x7FFFFFFF || endPos > raw.length)
                            ? avail
                            : chunkSize;
                    copyLen = copyLen & ~1;
                    if (copyLen <= 0) return null;
                    byte[] pcm = new byte[copyLen];
                    System.arraycopy(raw, pos, pcm, 0, copyLen);
                    return new DecodedPcm(pcm, sampleRate, channels, bitsPerSample);
                }
                if (chunkSize < 0 || endPos > raw.length) {
                    break;
                }
                if ("fmt ".equals(chunkId) && chunkSize >= 16) {
                    channels = Math.max(1, Math.min(2, readLeShort(raw, pos + 2)));
                    int parsedRate = readLeInt(raw, pos + 4);
                    if (parsedRate >= 8000 && parsedRate <= 96000) sampleRate = parsedRate;
                    bitsPerSample = readLeShort(raw, pos + 14);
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
        return processPcm16(pcm, sampleRate, channels, DjSettings.InterventionStyle.CLEAN_DUCK);
    }

    /**
     * Broadcast DSP pipeline:
     * 1) Style-aware vocal EQ (studio mic presence & warmth, or vintage radio band-pass + vinyl crackle)
     * 2) Broadcast RMS normalization + soft-knee limiter + 10ms micro-fades
     * 3) Seamless procedural DJ intro stinger & outro sweep/drop according to InterventionStyle
     */
    public static byte[] processPcm16(byte[] pcm, int sampleRate, int channels, DjSettings.InterventionStyle style) {
        if (pcm == null || pcm.length < 4) return pcm;
        DjSettings.InterventionStyle effStyle = style != null ? style : DjSettings.InterventionStyle.RADIO_FM;

        int ch = Math.max(1, channels);
        int sampleCount = pcm.length / 2;
        short[] samples = new short[sampleCount];
        ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(samples);

        double[] buf = new double[sampleCount];
        for (int i = 0; i < sampleCount; i++) {
            buf[i] = samples[i];
        }

        // Step 1: Vocal EQ shaping
        if (effStyle == DjSettings.InterventionStyle.RADIO_FM || effStyle == DjSettings.InterventionStyle.CLUB_DROP) {
            // Broadcast studio mic sheen: gentle high-frequency air/presence emphasis + warm body
            double prev = 0.0;
            double lp = 0.0;
            double lpAlpha = Math.min(0.45, 2.0 * Math.PI * 220.0 / Math.max(8000, sampleRate));
            for (int i = 0; i < sampleCount; i += ch) {
                double x = buf[i];
                double hi = x - prev;
                prev = x;
                lp += lpAlpha * (x - lp);
                // +22% presence crispness + 12% warm chest resonance
                double shaped = x + 0.22 * hi + 0.12 * lp;
                for (int c = 0; c < ch && (i + c) < sampleCount; c++) {
                    buf[i + c] = shaped;
                }
            }
        } else if (effStyle == DjSettings.InterventionStyle.VINTAGE_RADIO) {
            // Classic radio mic band-pass (~320Hz - 4200Hz) + subtle warm vinyl texture
            double hpPrevIn = 0.0, hpPrevOut = 0.0;
            double lpOut = 0.0;
            double hpCoeff = 0.92;
            double lpAlpha = Math.min(0.65, 2.0 * Math.PI * 3600.0 / Math.max(8000, sampleRate));
            int rng = 0x1234567;
            for (int i = 0; i < sampleCount; i += ch) {
                double x = buf[i];
                double hp = hpCoeff * (hpPrevOut + x - hpPrevIn);
                hpPrevIn = x;
                hpPrevOut = hp;
                lpOut += lpAlpha * (hp - lpOut);
                // Subtle warm vinyl dust
                rng = rng * 1664525 + 1013904223;
                double noise = ((rng >> 16) & 0xFF) - 128.0;
                double crackle = (Math.abs(rng % 1400) < 2) ? (noise * 14.0) : (noise * 0.45);
                double shaped = lpOut * 1.15 + crackle;
                for (int c = 0; c < ch && (i + c) < sampleCount; c++) {
                    buf[i + c] = shaped;
                }
            }
        }

        // Step 2: RMS normalization + soft-knee broadcast limiter
        double sumSq = 0.0;
        double peak = 0.0;
        for (double v : buf) {
            double a = Math.abs(v);
            if (a > peak) peak = a;
            sumSq += v * v;
        }
        if (peak < 1.0) return pcm;

        double rms = Math.sqrt(sumSq / sampleCount);
        double targetRms = 32767.0 * 0.22;
        double gain = rms > 180.0 ? (targetRms / rms) : 1.0;
        gain = Math.max(0.6, Math.min(2.8, gain));
        double maxAllowedGain = (32767.0 * 0.95) / peak;
        if (gain > maxAllowedGain * 1.2) gain = maxAllowedGain * 1.2;

        int totalFrames = sampleCount / ch;
        int fadeFrames = Math.min(totalFrames / 4, Math.max(16, (sampleRate * 10) / 1000));
        short[] voiceShorts = new short[sampleCount];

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
                double v = buf[idx] * totalGain;
                double norm = v / 30500.0;
                if (Math.abs(norm) > 0.84) {
                    double sign = norm >= 0.0 ? 1.0 : -1.0;
                    double excess = Math.abs(norm) - 0.84;
                    norm = sign * (0.84 + 0.16 * Math.tanh(excess / 0.16));
                    v = norm * 30500.0;
                }
                if (v > 30900.0) v = 30900.0;
                else if (v < -30900.0) v = -30900.0;
                voiceShorts[idx] = (short) Math.round(v);
            }
        }

        // Step 2b: Optional short Studio Room Reverb (3 warm early reflections: 19ms, 33ms, 51ms)
        if (DjSettings.isStudioEffectsEnabled() && effStyle != DjSettings.InterventionStyle.CLEAN_DUCK) {
            int d1 = Math.max(1, (sampleRate * 19) / 1000) * ch;
            int d2 = Math.max(1, (sampleRate * 33) / 1000) * ch;
            int d3 = Math.max(1, (sampleRate * 51) / 1000) * ch;
            short[] wet = new short[voiceShorts.length];
            for (int i = 0; i < voiceShorts.length; i++) {
                double dry = voiceShorts[i];
                double r1 = (i >= d1) ? voiceShorts[i - d1] * 0.11 : 0.0;
                double r2 = (i >= d2) ? voiceShorts[i - d2] * 0.07 : 0.0;
                double r3 = (i >= d3) ? voiceShorts[i - d3] * 0.04 : 0.0;
                wet[i] = clampShort((int) Math.round(dry * 0.94 + r1 + r2 + r3));
            }
            voiceShorts = wet;
        }

        // Step 3: Procedural Studio Stinger + Outro Sweep (for non-clean styles!)
        if (effStyle == DjSettings.InterventionStyle.CLEAN_DUCK) {
            return shortsToBytes(voiceShorts);
        }

        short[] intro = synthesizeStinger(sampleRate, ch, effStyle, true);
        short[] outro = synthesizeStinger(sampleRate, ch, effStyle, false);
        int overlapIn = Math.min(intro.length / 3, Math.min(voiceShorts.length / 4, (sampleRate * ch * 70) / 1000));
        int overlapOut = Math.min(outro.length / 3, Math.min(voiceShorts.length / 4, (sampleRate * ch * 60) / 1000));

        int totalLen = intro.length + voiceShorts.length + outro.length - overlapIn - overlapOut;
        short[] mixed = new short[Math.max(voiceShorts.length, totalLen)];

        // Mix intro stinger
        for (int i = 0; i < intro.length && i < mixed.length; i++) {
            mixed[i] = intro[i];
        }
        // Mix voice with smooth overlap
        int voiceOffset = Math.max(0, intro.length - overlapIn);
        for (int i = 0; i < voiceShorts.length && (voiceOffset + i) < mixed.length; i++) {
            int sum = mixed[voiceOffset + i] + voiceShorts[i];
            mixed[voiceOffset + i] = clampShort(sum);
        }
        // Mix outro sweep / club drop
        int outroOffset = Math.max(0, voiceOffset + voiceShorts.length - overlapOut);
        for (int i = 0; i < outro.length && (outroOffset + i) < mixed.length; i++) {
            int sum = mixed[outroOffset + i] + outro[i];
            mixed[outroOffset + i] = clampShort(sum);
        }
        return shortsToBytes(mixed);
    }

    /**
     * Pure-Java procedural studio stingers (zero external assets, <5ms synthesis):
     * - RADIO_FM: sleek mint-inspired rising warm 2-note chime + airy whoosh (intro) & soft tail sweep (outro)
     * - CLUB_DROP: energetic pitch riser (intro) & clean sub-bass punch back into music (outro)
     * - VINTAGE_RADIO: subtle radio squelch/beep + warm vinyl cue
     */
    private static short[] synthesizeStinger(int sampleRate, int ch, DjSettings.InterventionStyle style, boolean isIntro) {
        int durMs;
        if (style == DjSettings.InterventionStyle.CLUB_DROP) {
            durMs = isIntro ? 360 : 280;
        } else if (style == DjSettings.InterventionStyle.VINTAGE_RADIO) {
            durMs = isIntro ? 240 : 180;
        } else {
            durMs = isIntro ? 320 : 230;
        }
        int frames = (sampleRate * durMs) / 1000;
        short[] out = new short[frames * ch];
        int rng = isIntro ? 0x51A7F3 : 0x93C1E7;

        for (int f = 0; f < frames; f++) {
            double progress = (double) f / Math.max(1, frames - 1);
            double t = (double) f / sampleRate;
            double env = Math.sin(Math.PI * Math.pow(progress, 0.72));
            rng = rng * 1664525 + 1013904223;
            double white = (((rng >> 16) & 0x7FFF) / 16384.0) - 1.0;

            double val = 0.0;
            if (style == DjSettings.InterventionStyle.RADIO_FM) {
                if (isIntro) {
                    // Warm modern FM two-tone chime (D5 -> A5) + airy filtered sweep
                    double freq = progress < 0.48 ? 587.33 : 880.0;
                    double chime = Math.sin(2.0 * Math.PI * freq * t) * 0.65
                            + Math.sin(2.0 * Math.PI * (freq * 1.5) * t) * 0.25;
                    double sweep = white * (0.14 * Math.sin(Math.PI * progress));
                    val = (chime * 0.24 + sweep) * env * 18500.0;
                } else {
                    // Subtle descending airy sweep handing back to the song
                    double freq = 660.0 - 280.0 * progress;
                    double tone = Math.sin(2.0 * Math.PI * freq * t) * 0.16;
                    double sweep = white * 0.10 * (1.0 - progress);
                    val = (tone + sweep) * env * 16000.0;
                }
            } else if (style == DjSettings.InterventionStyle.CLUB_DROP) {
                if (isIntro) {
                    // Crisp DJ pitch riser + airy whoosh
                    double freq = 220.0 + 780.0 * progress * progress;
                    double riser = Math.sin(2.0 * Math.PI * freq * t) * 0.26
                            + Math.sin(4.0 * Math.PI * freq * t) * 0.10;
                    double air = white * 0.18 * progress;
                    val = (riser + air) * env * 19500.0;
                } else {
                    // Punchy sub-bass drop returning to full music volume
                    double freq = 145.0 * Math.exp(-3.4 * progress) + 48.0;
                    double sub = Math.sin(2.0 * Math.PI * freq * t) * Math.exp(-3.2 * progress);
                    val = sub * 0.55 * 22000.0;
                }
            } else {
                // VINTAGE_RADIO: subtle broadcast cue tone + gentle radio static
                double freq = isIntro ? 1046.5 : 784.0;
                double blip = (progress < 0.35) ? Math.sin(2.0 * Math.PI * freq * t) * 0.18 : 0.0;
                double staticBed = white * 0.10;
                val = (blip + staticBed) * env * 15000.0;
            }

            short s = clampShort((int) Math.round(val));
            for (int c = 0; c < ch; c++) {
                out[f * ch + c] = s;
            }
        }
        return out;
    }

    private static short clampShort(int v) {
        if (v > 31200) return 31200;
        if (v < -31200) return -31200;
        return (short) v;
    }

    private static byte[] shortsToBytes(short[] samples) {
        byte[] out = new byte[samples.length * 2];
        ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(samples);
        return out;
    }

    public boolean play(byte[] rawAudio, String mimeType, float voiceVolume, BooleanSupplier isCancelled) {
        return play(rawAudio, mimeType, voiceVolume,
                DjSettings.getVoiceSpeed(), DjSettings.getVoicePitch(),
                DjSettings.getInterventionStyle(), isCancelled, null);
    }

    public boolean play(
            byte[] rawAudio,
            String mimeType,
            float voiceVolume,
            float speed,
            float pitch,
            DjSettings.InterventionStyle style,
            BooleanSupplier isCancelled
    ) {
        return play(rawAudio, mimeType, voiceVolume, speed, pitch, style, isCancelled, null);
    }

    public boolean play(
            byte[] rawAudio,
            String mimeType,
            float voiceVolume,
            float speed,
            float pitch,
            DjSettings.InterventionStyle style,
            BooleanSupplier isCancelled,
            VoiceEnvelopeListener envelopeListener
    ) {
        DecodedPcm decoded = decodeAudio(rawAudio, mimeType);
        if (decoded == null || decoded.pcmBytes.length == 0 || decoded.bitsPerSample != 16) {
            return false;
        }
        byte[] processed = processPcm16(decoded.pcmBytes, decoded.sampleRate, decoded.channels, style);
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

            // Apply real-time DJ pacing & pitch via PlaybackParams (makes Deepgram crisp & energetic!)
            float safeSpeed = Math.max(0.85f, Math.min(1.35f, speed));
            float safePitch = Math.max(0.90f, Math.min(1.15f, pitch));
            if (Math.abs(safeSpeed - 1.0f) > 0.01f || Math.abs(safePitch - 1.0f) > 0.01f) {
                try {
                    PlaybackParams pp = new PlaybackParams();
                    pp.setSpeed(safeSpeed);
                    pp.setPitch(safePitch);
                    track.setPlaybackParams(pp);
                } catch (Throwable ignored) {}
            }

            track.play();

            int chunkSize = 4096;
            int offset = 0;
            while (offset < processed.length) {
                if (isCancelled != null && isCancelled.getAsBoolean()) {
                    try { track.pause(); track.flush(); } catch (Throwable ignored) {}
                    return false;
                }
                int toWrite = Math.min(chunkSize, processed.length - offset);
                if (envelopeListener != null) {
                    float energy = computeChunkRmsNormalized(processed, offset, toWrite);
                    try { envelopeListener.onVocalEnergy(energy); } catch (Throwable ignored) {}
                }
                int written = track.write(processed, offset, toWrite);
                if (written <= 0) {
                    return false;
                }
                offset += written;
            }
            long drainMs = Math.min(380L, (bufSize * 1000L) / Math.max(1, decoded.sampleRate * decoded.channels * 2));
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

    private static float computeChunkRmsNormalized(byte[] pcm, int offset, int len) {
        int samples = len / 2;
        if (samples <= 0) return 0f;
        double sumSq = 0.0;
        for (int i = 0; i < samples; i++) {
            int p = offset + i * 2;
            short s = (short) ((pcm[p] & 0xFF) | ((pcm[p + 1] & 0xFF) << 8));
            sumSq += (double) s * (double) s;
        }
        double rms = Math.sqrt(sumSq / samples) / 10000.0;
        return (float) Math.max(0.0, Math.min(1.0, rms));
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
