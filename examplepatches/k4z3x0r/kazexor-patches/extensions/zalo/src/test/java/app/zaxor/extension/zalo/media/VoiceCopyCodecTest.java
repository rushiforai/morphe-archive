/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.junit.Test;
import static org.junit.Assert.*;

public class VoiceCopyCodecTest {
    private static ByteBuffer samples(byte[] data) { return ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN); }

    @Test public void cutsExactFramesAndNeverMutatesInput() {
        byte[] pcm = new byte[9600];
        samples(pcm).putShort(3198, (short) 123).putShort(3200, (short) -500).putShort(6398, (short) 800);
        byte[] original = pcm.clone();
        byte[] copy = VoiceCopyCodec.trim(pcm, 100, 200, 100, 0);
        assertEquals(3200, copy.length);
        assertEquals(-500, samples(copy).getShort(0));
        assertEquals(800, samples(copy).getShort(3198));
        assertArrayEquals(original, pcm);
    }
    @Test public void signedPeaksAndQuietSamples() {
        byte[] pcm = new byte[3200];
        samples(pcm).putShort(Short.MIN_VALUE).putShort(Short.MAX_VALUE).putShort((short) -30);
        ByteBuffer result = samples(VoiceCopyCodec.trim(pcm, 0, 100, 0, -45));
        assertEquals(-29204, result.getShort());
        assertEquals(29203, result.getShort());
        assertEquals(0, result.getShort());
        result = samples(VoiceCopyCodec.trim(pcm, 0, 100, 300, 0));
        assertEquals(Short.MIN_VALUE, result.getShort());
        assertEquals(Short.MAX_VALUE, result.getShort());
        assertEquals(-90, result.getShort());
    }
    @Test public void silenceAndLimitedAutomaticBoost() {
        byte[] pcm = new byte[3200];
        assertArrayEquals(pcm, VoiceCopyCodec.trim(pcm, 0, 100, 0, 0));
        samples(pcm).putShort((short) 31);
        assertEquals(93, samples(VoiceCopyCodec.trim(pcm, 0, 100, 0, 0)).getShort());
    }
    @Test public void malformedRangesFailClosed() {
        byte[] pcm = new byte[6400];
        for (int[] range : new int[][]{{-1,100},{100,99},{0,99},{1,201},{0,Integer.MAX_VALUE},{Integer.MAX_VALUE,-1}})
            assertThrows(IllegalArgumentException.class, () -> VoiceCopyCodec.trim(pcm, range[0], range[1], 0, 0));
        assertThrows(IllegalArgumentException.class, () -> VoiceCopyCodec.trim(pcm, 0, 100, 301, 0));
        assertThrows(IllegalArgumentException.class, () -> VoiceCopyCodec.trim(pcm, 0, 100, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> VoiceCopyCodec.trim(new byte[3201], 0, 100, 0, 0));
    }
    @Test public void boundedDecodeAtFractionalRate() throws IOException {
        assertEquals(15876000, VoiceTranscriptTool.rawLimit(44100, 2));
        assertEquals(1440000, VoiceTranscriptTool.rawLimit(8000, 1));
        assertThrows(IOException.class, () -> VoiceTranscriptTool.rawLimit(Integer.MAX_VALUE, 1));
        assertThrows(IOException.class, () -> VoiceTranscriptTool.rawLimit(16000, 0));
    }
}
