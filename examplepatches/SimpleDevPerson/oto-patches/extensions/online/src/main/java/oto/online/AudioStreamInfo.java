package oto.online;

import java.math.BigDecimal;

final class AudioStreamInfo {
    static final String FORMAT = "M4A";
    final String url;
    private final int kbps;
    private final int sampleRate;

    AudioStreamInfo(String url, int bitrate, int averageKbps, int sampleRate) {
        this.url = url;
        this.kbps = bitrate > 0 ? Math.round(bitrate / 1000f) : averageKbps;
        this.sampleRate = sampleRate;
    }

    String label() {
        StringBuilder text = new StringBuilder(FORMAT);
        if (kbps > 0) text.append("  ·  ").append(kbps).append(" kb/s");
        if (sampleRate > 0) {
            text.append("  ·  ").append(BigDecimal.valueOf(sampleRate, 3).stripTrailingZeros().toPlainString()).append(" kHz");
        }
        return text.toString();
    }
}
