package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import org.junit.Test;

import java.util.*;

public final class RamblerShobdoEarFrontendTest {

    @Test
    public void extractLogMelProducesExpectedShapeAndAppliesStats() {
        float[] pcm = new float[16_000];
        for (int i = 0; i < pcm.length; i++) pcm[i] = (float) (0.4 * Math.sin(2.0 * Math.PI * 440.0 * i / 16_000.0));
        float[][] raw = RamblerShobdoEarEngine.extractLogMel(pcm, null, null);
        assertEquals(98, raw.length);
        for (float[] row : raw) { assertEquals(80, row.length); for (float v : row) assertTrue(Float.isFinite(v)); }
        float[] mean = new float[80], invStd = new float[80];
        Arrays.fill(mean, 2.0f); Arrays.fill(invStd, 0.5f);
        float[][] normed = RamblerShobdoEarEngine.extractLogMel(pcm, mean, invStd);
        assertEquals(98, normed.length);
        for (int m = 0; m < 80; m++) assertEquals((raw[10][m] - 2.0f) * 0.5f, normed[10][m], 1e-4f);
        assertEquals(0, RamblerShobdoEarEngine.extractLogMel(new float[120], null, null).length);
    }

    @Test
    public void piecesToTextNormalizesNfcRepairsNuktaAndCleansMarkers() {
        List<String> pieces = Arrays.asList("<blank>", "<unk>", "\u2581\u09ac\u09be", "\u09a1\u09bc", "\u09bf", "   ", "\u2581\u09a2\u09bc\u09be", "\u0995\u09be", "\u2581\u09af\u09bc");
        assertEquals("\u09ac\u09be\u09dc\u09bf \u09dd\u09be\u0995\u09be \u09df", RamblerShobdoEarEngine.piecesToText(new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8}, pieces));
    }

    @Test
    public void ctcPrefixBeamDecodeCollapsesRepeatsAcrossFramesAndRespectsBlanks() {
        List<String> pieces = Arrays.asList("<blank>", "\u2581\u0995", "\u09b0", "\u09be");
        float hi = -0.05f, lo = -12.0f;
        float[][] logProbs = {{lo, hi, lo, lo}, {lo, hi, lo, lo}, {hi, lo, lo, lo}, {lo, lo, hi, lo}, {lo, lo, lo, hi}};
        assertEquals("\u0995\u09b0\u09be", RamblerShobdoEarEngine.ctcPrefixBeamDecode(logProbs, pieces, 8, 0));
        float[][] dbl = {{lo, hi, lo, lo}, {hi, lo, lo, lo}, {lo, hi, lo, lo}};
        assertEquals("\u0995 \u0995", RamblerShobdoEarEngine.ctcPrefixBeamDecode(dbl, pieces, 8, 0));
        assertEquals("\u09b0\u09b0", RamblerShobdoEarEngine.ctcPrefixBeamDecode(new float[][]{{lo, lo, hi, lo}, {hi, lo, lo, lo}, {lo, lo, hi, lo}}, pieces, 8, 0));
        assertEquals("", RamblerShobdoEarEngine.ctcPrefixBeamDecode(dbl, pieces, 0, 0));
        assertEquals("", RamblerShobdoEarEngine.ctcPrefixBeamDecode(new float[0][], pieces, 8, 0));
    }
}
