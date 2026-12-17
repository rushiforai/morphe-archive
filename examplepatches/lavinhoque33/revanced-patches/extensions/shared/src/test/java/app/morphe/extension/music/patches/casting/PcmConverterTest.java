/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */
package app.morphe.extension.music.patches.casting;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.media.AudioFormat;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class PcmConverterTest {
    @Test
    public void shortNonBlockingWritesPreserveNativeStereoFrames() {
        PcmConverter converter = new PcmConverter();
        byte[] pcm = {1, 2, 3, 4, 5, 6, 7, 8};

        byte[] first = converter.convert(ByteBuffer.wrap(pcm, 0, 1), AudioFormat.ENCODING_PCM_16BIT, 2, 48000);
        byte[] second = converter.convert(ByteBuffer.wrap(pcm, 1, 4), AudioFormat.ENCODING_PCM_16BIT, 2, 48000);
        byte[] third = converter.convert(ByteBuffer.wrap(pcm, 5, 3), AudioFormat.ENCODING_PCM_16BIT, 2, 48000);

        assertArrayEquals(new byte[0], first);
        assertArrayEquals(new byte[]{1, 2, 3, 4}, second);
        assertArrayEquals(new byte[]{5, 6, 7, 8}, third);
    }

    @Test
    public void monoResamplingIsContinuousAcrossPartialWrites() {
        assertMonoResamplingIsContinuous(44100);
        assertMonoResamplingIsContinuous(96000);
    }

    private static void assertMonoResamplingIsContinuous(int inputRate) {
        byte[] pcm = new byte[44];
        ByteBuffer samples = ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN);
        for (int index = 0; index < pcm.length / 2; index++) {
            samples.putShort((short) (2000 + index * 1000));
        }

        byte[] whole = new PcmConverter().convert(ByteBuffer.wrap(pcm), AudioFormat.ENCODING_PCM_16BIT, 1, inputRate);
        PcmConverter converter = new PcmConverter();
        ByteArrayOutputStream pieces = new ByteArrayOutputStream();
        for (int index = 0; index < pcm.length; index += 3) {
            ByteBuffer chunk = ByteBuffer.wrap(pcm, index, Math.min(3, pcm.length - index));
            byte[] encoded = converter.convert(chunk, AudioFormat.ENCODING_PCM_16BIT, 1, inputRate);
            pieces.write(encoded, 0, encoded.length);
        }

        assertArrayEquals(whole, pieces.toByteArray());
        assertEquals(((pcm.length / 2 - 1) * 48000 / inputRate + 1) * 4, whole.length);
        ByteBuffer stereo = ByteBuffer.wrap(whole).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(2000, stereo.getShort(0));
        while (stereo.hasRemaining()) {
            assertEquals(stereo.getShort(), stereo.getShort());
        }
    }

    @Test
    public void resetAndUnsupportedFormatCannotLeakPartialFramesIntoAnotherTrack() {
        PcmConverter converter = new PcmConverter();
        converter.convert(ByteBuffer.wrap(new byte[]{9, 8, 7}), AudioFormat.ENCODING_PCM_16BIT, 2, 48000);
        converter.reset();
        byte[] fresh = {1, 2, 3, 4};
        assertArrayEquals(fresh,
                converter.convert(ByteBuffer.wrap(fresh), AudioFormat.ENCODING_PCM_16BIT, 2, 48000));

        converter.convert(ByteBuffer.wrap(new byte[]{9, 8, 7}), AudioFormat.ENCODING_PCM_16BIT, 2, 48000);
        assertNull(converter.convert(ByteBuffer.wrap(fresh), AudioFormat.ENCODING_AC3, 2, 48000));
        assertArrayEquals(fresh,
                converter.convert(ByteBuffer.wrap(fresh), AudioFormat.ENCODING_PCM_16BIT, 2, 48000));
    }

    @Test
    public void floatOverloadClipsRatherThanWrapping() {
        PcmConverter converter = new PcmConverter();
        ByteBuffer input = ByteBuffer.allocate(2 * Float.BYTES).order(ByteOrder.LITTLE_ENDIAN);
        input.putFloat(3f).putFloat(-3f).flip();

        byte[] pcm = converter.convert(input, AudioFormat.ENCODING_PCM_FLOAT, 2, 48000);

        ByteBuffer decoded = ByteBuffer.wrap(pcm).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(Short.MAX_VALUE, decoded.getShort());
        assertEquals(Short.MIN_VALUE, decoded.getShort());
    }
}
