package app.voidhack.extension.applemusic.sing;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class MdxSpectrumTest {
    @Test
    public void stereoImpulsesPreservePhaseAcrossBothHalvesOfTheFftWindow() {
        int time = 32;
        int center = time * 1024;
        float[] pcm = new float[2 * MdxSpectrum.FRAMES];
        // The periodic Hann window has half gain at one and three quarters.
        pcm[2 * (center - 1536)] = 1f;
        pcm[2 * (center + 1536)] = -0.5f;
        pcm[2 * (center + 1536) + 1] = 0.5f;
        float[] tensor = new float[MdxSpectrum.TENSOR_SIZE];

        new MdxSpectrum().forward(pcm, tensor);

        int plane = MdxSpectrum.BINS * MdxSpectrum.TIME_STEPS;
        for (int bin = 3; bin < MdxSpectrum.BINS; bin++) {
            int index = bin * MdxSpectrum.TIME_STEPS + time;
            double phase = bin * Math.PI / 2;
            assertEquals(0.25 * Math.cos(phase), tensor[index], 1e-6);
            assertEquals(-0.75 * Math.sin(phase), tensor[plane + index], 1e-6);
            assertEquals(0.25 * Math.cos(phase), tensor[2 * plane + index], 1e-6);
            assertEquals(0.25 * Math.sin(phase), tensor[3 * plane + index], 1e-6);
        }
    }
}
