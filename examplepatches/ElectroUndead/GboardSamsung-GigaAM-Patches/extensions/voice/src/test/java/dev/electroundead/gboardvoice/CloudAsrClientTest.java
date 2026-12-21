package dev.electroundead.gboardvoice;

import org.junit.Test;
import static org.junit.Assert.*;

public class CloudAsrClientTest {
    @Test
    public void wavHeaderIsValid16kMono() {
        float[] pcm = new float[]{0f, 0.5f, -0.5f, 1.0f};
        byte[] wav = CloudAsrClient.encodeWav16kMono(pcm);
        assertEquals(44 + pcm.length * 2, wav.length);
        assertEquals('R', (char) wav[0]);
        assertEquals('I', (char) wav[1]);
        assertEquals('F', (char) wav[2]);
        assertEquals('F', (char) wav[3]);
        assertEquals('W', (char) wav[8]);
        assertEquals('A', (char) wav[9]);
        assertEquals('V', (char) wav[10]);
        assertEquals('E', (char) wav[11]);
    }
}