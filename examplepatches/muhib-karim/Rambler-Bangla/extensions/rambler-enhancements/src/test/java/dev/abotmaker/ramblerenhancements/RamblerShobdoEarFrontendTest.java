package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/**
 * Tests 1:1 Java DSP &amp; CTC prefix-beam decoding parity in {@link RamblerShobdoEarEngine}.
 */
public final class RamblerShobdoEarFrontendTest {

    @Test
    public void extractLogMelProducesExpectedShapeAndAppliesStats() {
        int n = 16_000;
        float[] pcm = new float[n];
        for (int i = 0; i < n; i++) {
            pcm[i] = (float) (0.4 * Math.sin(2.0 * Math.PI * 440.0 * i / 16_000.0));
        }

        float[][] raw = RamblerShobdoEarEngine.extractLogMel(pcm, null, null);
        assertEquals(98, raw.length);
        for (float[] row : raw) {
            assertEquals(80, row.length);
            for (float v : row) {
                assertTrue("Expected finite log-mel value", Float.isFinite(v));
            }
        }

        float[] mean = new float[80];
        float[] invStd = new float[80];
        Arrays.fill(mean, 2.0f);
        Arrays.fill(invStd, 0.5f);
        float[][] normed = RamblerShobdoEarEngine.extractLogMel(pcm, mean, invStd);
        assertEquals(98, normed.length);
        for (int m = 0; m < 80; m++) {
            assertEquals((raw[10][m] - 2.0f) * 0.5f, normed[10][m], 1e-4f);
        }

        assertEquals(0, RamblerShobdoEarEngine.extractLogMel(new float[120], null, null).length);
    }

    @Test
    public void piecesToTextNormalizesNfcRepairsNuktaAndCleansMarkers() {
        List<String> pieces = Arrays.asList(
                "<blank>",
                "<unk>",
                "\u2581\u09ac\u09be",
                "\u09a1\u09bc",
                "\u09bf",
                "   ",
                "\u2581\u09a2\u09bc\u09be",
                "\u0995\u09be",
                "\u2581\u09af\u09bc"
        );
        int[] ids = {0, 1, 2, 3, 4, 5, 6, 7, 8};
        String decoded = RamblerShobdoEarEngine.piecesToText(ids, pieces);
        assertEquals("\u09ac\u09be\u09dc\u09bf \u09dd\u09be\u0995\u09be \u09df", decoded);
    }

    @Test
    public void ctcPrefixBeamDecodeCollapsesRepeatsAcrossFramesAndRespectsBlanks() {
        List<String> pieces = Arrays.asList("<blank>", "\u2581\u0995", "\u09b0", "\u09be");
        float hi = -0.05f;
        float lo = -12.0f;
        // Frames: [ক, ক, <blank>, র, া] -> "কর" + "া" = "করা"
        float[][] logProbs = new float[][] {
                {lo, hi, lo, lo},
                {lo, hi, lo, lo},
                {hi, lo, lo, lo},
                {lo, lo, hi, lo},
                {lo, lo, lo, hi},
        };
        assertEquals("\u0995\u09b0\u09be", RamblerShobdoEarEngine.ctcPrefixBeamDecode(logProbs, pieces, 8, 0));

        // Blank between repeated same tokens preserves both emissions: [\u2581ক, <blank>, \u2581ক] -> "ক ক"
        float[][] doubleEmit = new float[][] {
                {lo, hi, lo, lo},
                {hi, lo, lo, lo},
                {lo, hi, lo, lo},
        };
        assertEquals("\u0995 \u0995", RamblerShobdoEarEngine.ctcPrefixBeamDecode(doubleEmit, pieces, 8, 0));

        // Un-prefixed token across blank joins directly without inserting a space: [র, <blank>, র] -> "রর"
        float[][] unprefixedDoubleEmit = new float[][] {
                {lo, lo, hi, lo},
                {hi, lo, lo, lo},
                {lo, lo, hi, lo},
        };
        assertEquals("\u09b0\u09b0", RamblerShobdoEarEngine.ctcPrefixBeamDecode(unprefixedDoubleEmit, pieces, 8, 0));
        assertEquals("", RamblerShobdoEarEngine.ctcPrefixBeamDecode(doubleEmit, pieces, 0, 0));
        assertEquals("", RamblerShobdoEarEngine.ctcPrefixBeamDecode(new float[0][], pieces, 8, 0));
    }
}
