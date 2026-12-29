package dev.materialtidal.extension.tidal.smartdj;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Locale;

/**
 * Immutable pure-Java acoustic profile extracted from a track's intro/outro PCM windows.
 * Used by {@link SmartDjTransitionPlanner} for dynamic cues, tempo-sync, and harmonic mixing.
 */
@SuppressWarnings("unused")
public final class SmartDjTrackProfile {

    private static final byte[] MAGIC = new byte[]{'M', 'T', 'D', 'J', 1};

    public final String trackId;
    public final float bpm;
    public final float bpmConfidence;
    public final long firstDownbeatMs;
    public final long lastDownbeatMs;
    public final int camelotNumber;
    public final boolean camelotMajor;
    public final float keyConfidence;
    public final long introCueMs;
    public final long outroTrimMs;
    public final float outroBassEnergy;
    public final float introBassEnergy;
    public final float outroVocalPresence;
    public final float introVocalPresence;
    public final float loudnessRms;
    public final long durationMs;
    public final boolean hasAiStems;

    public SmartDjTrackProfile(
            String trackId,
            float bpm,
            float bpmConfidence,
            long firstDownbeatMs,
            long lastDownbeatMs,
            int camelotNumber,
            boolean camelotMajor,
            float keyConfidence,
            long introCueMs,
            long outroTrimMs,
            float outroBassEnergy,
            float introBassEnergy,
            float outroVocalPresence,
            float introVocalPresence,
            float loudnessRms,
            long durationMs,
            boolean hasAiStems
    ) {
        this.trackId = trackId != null ? trackId : "";
        this.bpm = sanitizeFloat(bpm, 0f, 0f, 300f);
        this.bpmConfidence = sanitizeFloat(bpmConfidence, 0f, 0f, 1f);
        this.firstDownbeatMs = Math.max(0L, firstDownbeatMs);
        this.lastDownbeatMs = Math.max(0L, lastDownbeatMs);
        this.camelotNumber = (camelotNumber >= 1 && camelotNumber <= 12) ? camelotNumber : 0;
        this.camelotMajor = camelotMajor;
        this.keyConfidence = sanitizeFloat(keyConfidence, 0f, 0f, 1f);
        this.introCueMs = Math.max(0L, introCueMs);
        this.outroTrimMs = Math.max(0L, outroTrimMs);
        this.outroBassEnergy = sanitizeFloat(outroBassEnergy, 0f, 0f, 1f);
        this.introBassEnergy = sanitizeFloat(introBassEnergy, 0f, 0f, 1f);
        this.outroVocalPresence = sanitizeFloat(outroVocalPresence, 0f, 0f, 1f);
        this.introVocalPresence = sanitizeFloat(introVocalPresence, 0f, 0f, 1f);
        this.loudnessRms = sanitizeFloat(loudnessRms, 0f, 0f, 1f);
        this.durationMs = Math.max(0L, durationMs);
        this.hasAiStems = hasAiStems;
    }

    public SmartDjTrackProfile withAiStems(float outVocal, float inVocal) {
        return new SmartDjTrackProfile(
                trackId,
                bpm,
                bpmConfidence,
                firstDownbeatMs,
                lastDownbeatMs,
                camelotNumber,
                camelotMajor,
                keyConfidence,
                introCueMs,
                outroTrimMs,
                outroBassEnergy,
                introBassEnergy,
                outVocal,
                inVocal,
                loudnessRms,
                durationMs,
                true
        );
    }

    public static String formatCamelot(int num, boolean major) {
        if (num < 1 || num > 12) {
            return "—";
        }
        return num + (major ? "B" : "A");
    }

    public String getCamelotLabel() {
        return formatCamelot(camelotNumber, camelotMajor);
    }

    public String formatCompactSummary() {
        StringBuilder sb = new StringBuilder();
        if (bpm >= 50f && bpmConfidence >= 0.25f) {
            sb.append(String.format(Locale.US, "%.0f BPM", bpm));
        }
        if (camelotNumber >= 1 && keyConfidence >= 0.25f) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(getCamelotLabel());
        }
        if (hasAiStems) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("AI");
        }
        return sb.toString();
    }

    /**
     * Harmonic compatibility score in [0..1] using Camelot Wheel distance.
     * Returns 0.5f (neutral) when either track lacks a confident key estimate.
     */
    public static float computeHarmonicCompatibility(SmartDjTrackProfile a, SmartDjTrackProfile b) {
        if (a == null || b == null) {
            return 0.5f;
        }
        if (a.camelotNumber < 1 || a.camelotNumber > 12
                || b.camelotNumber < 1 || b.camelotNumber > 12) {
            return 0.5f;
        }
        if (a.keyConfidence < 0.25f || b.keyConfidence < 0.25f) {
            return 0.5f;
        }
        int diff = Math.abs(a.camelotNumber - b.camelotNumber);
        int ringDist = Math.min(diff, 12 - diff);
        boolean sameScale = (a.camelotMajor == b.camelotMajor);

        if (ringDist == 0 && sameScale) {
            return 1.0f;
        }
        if ((ringDist == 1 && sameScale) || (ringDist == 0 && !sameScale)) {
            return 0.88f;
        }
        int forwardStep = (b.camelotNumber - a.camelotNumber + 12) % 12;
        if (forwardStep == 7 && sameScale) {
            return 0.65f; // classic +7 energy boost
        }
        if (ringDist == 2 && sameScale) {
            return 0.58f;
        }
        if (ringDist == 1) {
            return 0.48f;
        }
        return 0.18f;
    }

    public byte[] toBytes() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream(96);
            DataOutputStream dos = new DataOutputStream(baos);
            dos.write(MAGIC);
            dos.writeUTF(trackId);
            dos.writeFloat(bpm);
            dos.writeFloat(bpmConfidence);
            dos.writeLong(firstDownbeatMs);
            dos.writeLong(lastDownbeatMs);
            dos.writeInt(camelotNumber);
            dos.writeBoolean(camelotMajor);
            dos.writeFloat(keyConfidence);
            dos.writeLong(introCueMs);
            dos.writeLong(outroTrimMs);
            dos.writeFloat(outroBassEnergy);
            dos.writeFloat(introBassEnergy);
            dos.writeFloat(outroVocalPresence);
            dos.writeFloat(introVocalPresence);
            dos.writeFloat(loudnessRms);
            dos.writeLong(durationMs);
            dos.writeBoolean(hasAiStems);
            dos.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        }
    }

    public static SmartDjTrackProfile fromBytes(byte[] data) {
        if (data == null || data.length < MAGIC.length + 4) {
            return null;
        }
        for (int i = 0; i < MAGIC.length; i++) {
            if (data[i] != MAGIC[i]) {
                return null;
            }
        }
        try {
            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data, MAGIC.length, data.length - MAGIC.length));
            String id = dis.readUTF();
            float bpm = dis.readFloat();
            float bpmConf = dis.readFloat();
            long firstDb = dis.readLong();
            long lastDb = dis.readLong();
            int camNum = dis.readInt();
            boolean camMaj = dis.readBoolean();
            float keyConf = dis.readFloat();
            long introCue = dis.readLong();
            long outroTrim = dis.readLong();
            float outBass = dis.readFloat();
            float inBass = dis.readFloat();
            float outVoc = dis.readFloat();
            float inVoc = dis.readFloat();
            float rms = dis.readFloat();
            long dur = dis.readLong();
            boolean ai = dis.readBoolean();
            return new SmartDjTrackProfile(
                    id, bpm, bpmConf, firstDb, lastDb,
                    camNum, camMaj, keyConf, introCue, outroTrim,
                    outBass, inBass, outVoc, inVoc, rms, dur, ai
            );
        } catch (Throwable t) {
            return null;
        }
    }

    private static float sanitizeFloat(float v, float fallback, float min, float max) {
        if (Float.isNaN(v) || Float.isInfinite(v)) {
            return fallback;
        }
        if (v < min) {
            return min;
        }
        if (v > max) {
            return max;
        }
        return v;
    }
}
