package hooman.morphe.extension.swiftkey.gigaam;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TinyAsrNativeTest {

    @Test
    public void extractBatchTextJoinsChunksAndRespectsJoinFlag() {
        String json = "[["
                + "{\"text\":\"Привет,\",\"start\":0.1,\"end\":0.4},"
                + "{\"text\":\"мир!\",\"start\":0.4,\"end\":0.8}"
                + "],["
                + "{\"text\":\"Как\",\"start\":1.0,\"end\":1.2},"
                + "{\"text\":\"дела?\",\"start\":1.2,\"end\":1.5}"
                + "]]";
        assertEquals("Привет, мир! Как дела?", TinyAsrNative.extractBatchText(json));
        assertEquals("", TinyAsrNative.extractBatchText("[]"));
        assertEquals("", TinyAsrNative.extractBatchText(""));
    }

    @Test
    public void parseSessionEventsHandlesPartialCommitAndEou() {
        String partialJson = "[{\"type\":\"partial\","
                + "\"open\":[{\"text\":\"Привет,\"}],"
                + "\"tail\":[{\"text\":\"как\"},{\"text\":\"дела\"}]}]";
        TinyAsrNative.SessionUpdate u1 = TinyAsrNative.parseSessionEvents(partialJson);
        assertEquals("", u1.committedText);
        assertTrue(u1.hasPartial);
        assertEquals("Привет, как дела", u1.partialText);
        assertFalse(u1.hasEou);

        String commitAndPartial = "["
                + "{\"type\":\"commit\",\"words\":[{\"text\":\"Привет,\"},{\"text\":\"мир!\"}]},"
                + "{\"type\":\"eou\",\"at\":2.1,\"p\":0.92},"
                + "{\"type\":\"partial\",\"open\":[],\"tail\":[{\"text\":\"Как\"}]}"
                + "]";
        TinyAsrNative.SessionUpdate u2 = TinyAsrNative.parseSessionEvents(commitAndPartial);
        assertEquals("Привет, мир!", u2.committedText);
        assertTrue(u2.hasPartial);
        assertEquals("Как", u2.partialText);
        assertTrue(u2.hasEou);

        String commitOnly = "[{\"type\":\"commit\",\"words\":[{\"text\":\"Готово.\"}]}]";
        TinyAsrNative.SessionUpdate u3 = TinyAsrNative.parseSessionEvents(commitOnly);
        assertEquals("Готово.", u3.committedText);
        assertTrue(u3.hasPartial);
        assertEquals("", u3.partialText);

        TinyAsrNative.SessionUpdate empty = TinyAsrNative.parseSessionEvents("invalid");
        assertEquals("", empty.committedText);
        assertFalse(empty.hasPartial);
    }

    @Test
    public void pickSupportedLangMatchesExactBaseAndFallback() {
        assertEquals("ru", TinyAsrNative.pickSupportedLang("en,ru,uk", "ru"));
        assertEquals("uk", TinyAsrNative.pickSupportedLang("en,ru,uk", "uk-UA"));
        assertEquals("en", TinyAsrNative.pickSupportedLang("en,ru,uk", "fr"));
        assertEquals("uz-Latn", TinyAsrNative.pickSupportedLang("uz-Latn,uz-Cyrl", "uz"));
    }
}
