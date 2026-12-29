package dev.electroundead.gboardvoice;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TinyAsrTranscriptAccumulatorTest {

    @Test
    public void parseFileChunksJoinsWordsAndRespectsJoinFlag() {
        String json = "["
                + "[{\"text\":\"Привет,\",\"start\":0.1,\"end\":0.5},{\"text\":\"мир!\",\"start\":0.5,\"end\":0.9}],"
                + "[{\"text\":\"Как\",\"start\":1.0,\"end\":1.2},{\"text\":\"дела\",\"start\":1.2,\"end\":1.5},{\"text\":\"?\",\"start\":1.5,\"end\":1.6,\"join\":true}]"
                + "]";
        assertEquals("Привет, мир! Как дела?", TinyAsrTranscriptAccumulator.parseFileChunksJson(json));
    }

    @Test
    public void streamingCommitPartialAndReplaceEventsWorkCorrectly() {
        TinyAsrTranscriptAccumulator acc = new TinyAsrTranscriptAccumulator();

        String s1 = acc.applyEventsJson(
                "[{\"type\":\"partial\",\"open\":[{\"text\":\"Привет\"}],\"tail\":[{\"text\":\"мир\"}]}]");
        assertEquals("Привет мир", s1);

        String s2 = acc.applyEventsJson(
                "[{\"type\":\"commit\",\"words\":[{\"text\":\"Привет,\"},{\"text\":\"мир!\"}]},"
                        + "{\"type\":\"partial\",\"open\":[{\"text\":\"Как\"}],\"tail\":[]}]");
        assertEquals("Привет, мир! Как", s2);

        String s3 = acc.applyEventsJson(
                "[{\"type\":\"commit\",\"words\":[{\"text\":\"Как\"},{\"text\":\"дела?\"}]}]");
        assertEquals("Привет, мир! Как дела?", s3);

        String s4 = acc.applyEventsJson(
                "[{\"type\":\"replace\",\"words\":[{\"text\":\"Привет,\"},{\"text\":\"мир!\"},{\"text\":\"\\n\\n\",\"join\":true},{\"text\":\"Как\"},{\"text\":\"дела?\"}]}]");
        assertEquals("Привет, мир!\n\nКак дела?", s4);
    }

    @Test
    public void findPackDefaultsToEnRuUk() {
        assertEquals("en-ru-uk", TinyAsrModelManager.findPack("en-ru-uk").id);
        assertEquals("en-ru-uk", TinyAsrModelManager.findPack("unknown-pack").id);
        assertEquals("fr-de", TinyAsrModelManager.findPack("fr-de").id);
    }
}
