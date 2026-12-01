package dev.zioyre.ramblercustomendpoint.audio;

/** RMS energy of 16-bit little-endian PCM mapped to a 0–100 UI level (−60 dBFS … 0 dBFS). */
public final class LevelMeter {
    public static final double FLOOR_DB = -60.0;

    private LevelMeter() {
    }

    public static double rms(byte[] pcm, int offset, int length) {
        int samples = length / 2;
        if (samples <= 0) {
            return 0.0;
        }
        double sum = 0.0;
        for (int i = 0; i < samples; i++) {
            int lo = pcm[offset + 2 * i] & 0xFF;
            int hi = pcm[offset + 2 * i + 1];
            int s = (hi << 8) | lo;
            sum += (double) s * s;
        }
        return Math.sqrt(sum / samples);
    }

    public static double dbfs(double rms) {
        if (rms <= 0.0) {
            return FLOOR_DB;
        }
        return Math.max(FLOOR_DB, 20.0 * Math.log10(rms / 32768.0));
    }

    public static int level(byte[] pcm, int offset, int length) {
        double db = dbfs(rms(pcm, offset, length));
        int level = (int) Math.round((db - FLOOR_DB) / -FLOOR_DB * 100.0);
        return Math.max(0, Math.min(100, level));
    }
}
