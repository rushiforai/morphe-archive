package dev.electroundead.gboardvoice;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class StreamingTranscriptBufferTest {
    @Test
    public void mergeWithOverlapDeduplicatesRepeatedBoundaryPhrase() {
        assertEquals(
                "Привет, это проверка голосового ввода в длинном сообщении.",
                StreamingTranscriptBuffer.mergeWithOverlap(
                        "Привет, это проверка голосового",
                        "проверка голосового ввода в длинном сообщении."));
    }

    @Test
    public void mergeWithOverlapIgnoresCaseAndBoundaryPunctuation() {
        assertEquals(
                "Сегодня хорошая погода, я иду гулять.",
                StreamingTranscriptBuffer.mergeWithOverlap(
                        "Сегодня хорошая погода,",
                        "погода я иду гулять."));
    }

    @Test
    public void mergeWithOverlapJoinsDisjointChunks() {
        assertEquals(
                "Первая часть текста. Вторая часть текста.",
                StreamingTranscriptBuffer.mergeWithOverlap(
                        "Первая часть текста.",
                        "Вторая часть текста."));
    }

    @Test
    public void mergeWithOverlapKeepsExistingWhenIncomingIsFullyCovered() {
        assertEquals(
                "Один два три четыре",
                StreamingTranscriptBuffer.mergeWithOverlap(
                        "Один два три четыре",
                        "три четыре"));
    }

    @Test
    public void advanceSegmentsUsesQuietestPointAndLeftOverlap() throws Exception {
        int sr = StreamingTranscriptBuffer.SAMPLE_RATE;
        float[] pcm = new float[22 * sr];
        // Fill with speech-like amplitude except a quiet pause around 15.0s..15.4s.
        for (int i = 0; i < pcm.length; i++) {
            boolean quietPause = i >= 15 * sr && i < (int) (15.4 * sr);
            pcm[i] = quietPause ? 0.0f : 0.25f;
        }
        StreamingTranscriptBuffer buf = new StreamingTranscriptBuffer();
        List<Integer> sliceLengths = new ArrayList<>();
        String result = buf.decodeFull(pcm, pcm.length, slice -> {
            sliceLengths.add(slice.length);
            if (sliceLengths.size() == 1) return "Первая половина фразы";
            return "фразы и вторая половина";
        }, null);

        assertEquals(1, buf.getChunkCount());
        assertTrue("Expected split inside 15.0..15.4s pause, got " + buf.getDoneSamples(),
                buf.getDoneSamples() >= 15 * sr && buf.getDoneSamples() <= (int) (15.4 * sr));
        assertEquals("Первая половина фразы и вторая половина", result);
        assertEquals(2, sliceLengths.size());
        assertEquals(buf.getDoneSamples(), sliceLengths.get(0).intValue());
        // Tail slice includes 2.0 s left overlap.
        assertEquals(pcm.length - (buf.getDoneSamples() - StreamingTranscriptBuffer.OVERLAP_SAMPLES),
                sliceLengths.get(1).intValue());
    }

    @Test
    public void mergeWithOverlapDeduplicatesClippedLeftEdgeWord() {
        assertEquals(
                "непрерывного голосового ввода. предложение номер 18.",
                StreamingTranscriptBuffer.mergeWithOverlap(
                        "непрерывного голосового ввода.",
                        "Сового ввода предложение номер 18."));
    }

    @Test
    public void mergeWithOverlapHandlesClippedEdgeWordUsingAnchor() {
        assertEquals(
                "устройство сложной распределённой системы где важна каждая цифра",
                StreamingTranscriptBuffer.mergeWithOverlap(
                        "устройство сложной рас",
                        "устройство сложной распределённой системы где важна каждая цифра"));
    }

    @Test
    public void mergeWithOverlapReplacesAlteredRightEdgeWithLeftContextChunk() {
        assertEquals(
                "не потерять ни одного короткого слова вроде не или без",
                StreamingTranscriptBuffer.mergeWithOverlap(
                        "не потерять ни одного короткого глава",
                        "одного короткого слова вроде не или без"));
    }

    @Test
    public void mergeWithOverlapDeduplicatesTenWordTwoSecondOverlap() {
        assertEquals(
                "один два три четыре пять шесть семь восемь девять десять одиннадцать двенадцать тринадцать",
                StreamingTranscriptBuffer.mergeWithOverlap(
                        "один два три четыре пять шесть семь восемь девять десять одиннадцать",
                        "два три четыре пять шесть семь восемь девять десять одиннадцать двенадцать тринадцать"));
    }

    @Test
    public void advanceSegmentsUsesTwoSecondLeftOverlap() throws Exception {
        int sr = StreamingTranscriptBuffer.SAMPLE_RATE;
        float[] pcm = new float[20 * sr];
        for (int i = 0; i < pcm.length; i++) {
            boolean quietPause = i >= 16 * sr && i < (int) (16.3 * sr);
            pcm[i] = quietPause ? 0.0f : 0.25f;
        }
        StreamingTranscriptBuffer buf = new StreamingTranscriptBuffer();
        List<Integer> sliceLengths = new ArrayList<>();
        String result = buf.decodeFull(pcm, pcm.length, slice -> {
            sliceLengths.add(slice.length);
            return "Длинная непрерывная речь без паузы";
        }, null);

        assertEquals(1, buf.getChunkCount());
        assertEquals(buf.getDoneSamples(), sliceLengths.get(0).intValue());
        assertEquals(pcm.length - (buf.getDoneSamples() - StreamingTranscriptBuffer.OVERLAP_SAMPLES),
                sliceLengths.get(1).intValue());
        assertEquals("Длинная непрерывная речь без паузы", result);
    }

    @Test
    public void decodeFullPreservesDoneTextWhenRemainingTailIsTooShort() throws Exception {
        int sr = StreamingTranscriptBuffer.SAMPLE_RATE;
        float[] pcm = new float[18 * sr + sr / 4];
        StreamingTranscriptBuffer buf = new StreamingTranscriptBuffer();
        int[] calls = {0};
        String first = buf.decodeFull(pcm, pcm.length, slice -> {
            calls[0]++;
            return "Готовый длинный сегмент";
        }, null);
        assertEquals("Готовый длинный сегмент", first);
        assertEquals(1, buf.getChunkCount());

        // Add less than 200 ms after doneSamples: tail should not wipe doneText.
        float[] slightlyLonger = new float[buf.getDoneSamples() + sr / 10];
        String second = buf.decodeFull(slightlyLonger, slightlyLonger.length, slice -> {
            calls[0]++;
            return "";
        }, null);
        assertEquals("Готовый длинный сегмент", second);
    }

    @Test
    public void exceptionInSegmentDoesNotAdvanceDoneSamplesOrSwallowError() {
        int sr = StreamingTranscriptBuffer.SAMPLE_RATE;
        float[] pcm = new float[20 * sr];
        StreamingTranscriptBuffer buf = new StreamingTranscriptBuffer();
        try {
            buf.decodeFull(pcm, pcm.length, slice -> {
                throw new IllegalStateException("boom");
            }, null);
            fail("Expected exception to propagate");
        } catch (Exception e) {
            assertEquals("boom", e.getMessage());
        }
        assertEquals(0, buf.getDoneSamples());
        assertEquals(0, buf.getChunkCount());
        assertEquals("", buf.getDoneText());
    }
}
