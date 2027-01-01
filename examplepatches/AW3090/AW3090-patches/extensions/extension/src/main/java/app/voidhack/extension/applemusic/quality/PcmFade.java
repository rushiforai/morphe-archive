package app.voidhack.extension.applemusic.quality;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Ramps the gain of little-endian linear PCM in place. */
final class PcmFade {
    private PcmFade() {}

    static int frameBytes(int encoding, int channels) {
        int size;
        if (encoding == AudioQualityModels.ENCODING_PCM_16BIT) size = 2;
        else if (encoding == AudioQualityModels.ENCODING_PCM_24BIT_PACKED
                || encoding == AudioQualityModels.EXO_ENCODING_PCM_24BIT) size = 3;
        else size = 4;
        return size * Math.max(1, channels);
    }

    /** Moves gain toward target by step per frame and returns the gain reached. */
    static float apply(byte[] data, int encoding, int channels, float gain, float target, float step) {
        int size;
        if (encoding == AudioQualityModels.ENCODING_PCM_16BIT) size = 2;
        else if (encoding == AudioQualityModels.ENCODING_PCM_24BIT_PACKED
                || encoding == AudioQualityModels.EXO_ENCODING_PCM_24BIT) size = 3;
        else size = 4;
        boolean floating = encoding == AudioQualityModels.ENCODING_PCM_FLOAT;
        ByteBuffer pcm = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        int frame = size * Math.max(1, channels);
        for (int start = 0; start + frame <= data.length; start += frame) {
            gain = gain < target ? Math.min(target, gain + step) : Math.max(target, gain - step);
            if (gain >= 1f) continue;
            for (int at = start; at < start + frame; at += size) {
                if (size == 2) {
                    pcm.putShort(at, (short) (pcm.getShort(at) * gain));
                } else if (size == 3) {
                    int value = (data[at] & 0xff) | ((data[at + 1] & 0xff) << 8) | (data[at + 2] << 16);
                    value = (int) (value * gain);
                    data[at] = (byte) value;
                    data[at + 1] = (byte) (value >> 8);
                    data[at + 2] = (byte) (value >> 16);
                } else if (floating) {
                    pcm.putFloat(at, pcm.getFloat(at) * gain);
                } else {
                    pcm.putInt(at, (int) (pcm.getInt(at) * (double) gain));
                }
            }
        }
        return gain;
    }
}
