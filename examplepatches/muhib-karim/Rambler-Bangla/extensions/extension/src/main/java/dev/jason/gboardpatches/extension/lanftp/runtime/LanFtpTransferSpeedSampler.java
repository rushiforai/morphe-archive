package dev.jason.gboardpatches.extension.lanftp.runtime;

final class LanFtpTransferSpeedSampler {
    static final long NO_SAMPLE = -1L;
    private static final long MIN_SAMPLE_NANOS = 1_000_000_000L;
    private long sampleBytes, sampleNanos;

    LanFtpTransferSpeedSampler(long startedNanos) { sampleNanos = startedNanos; }

    long sample(long totalBytes, long nowNanos) {
        long safeBytes = Math.max(sampleBytes, totalBytes);
        long elapsed = nowNanos - sampleNanos;
        if (elapsed < MIN_SAMPLE_NANOS) return NO_SAMPLE;
        if (elapsed <= 0L) { sampleBytes = safeBytes; sampleNanos = nowNanos; return NO_SAMPLE; }
        double rate = ((safeBytes - sampleBytes) / (double) elapsed) * 1_000_000_000.0d;
        sampleBytes = safeBytes;
        sampleNanos = nowNanos;
        return rate >= Long.MAX_VALUE ? Long.MAX_VALUE : Math.max(0L, (long) rate);
    }
}
