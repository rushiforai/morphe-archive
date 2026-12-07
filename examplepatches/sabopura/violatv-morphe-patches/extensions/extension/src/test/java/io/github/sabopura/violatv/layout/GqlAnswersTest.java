package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;

/** The answers a feature asks for are found by the name of their query, in a body's bytes. */
public class GqlAnswersTest {
    private static final Set<String> SHELF = Collections.singleton("ShelfClips");

    private static boolean answers(String body) {
        return GqlAnswers.answers(body.getBytes(StandardCharsets.UTF_8), SHELF);
    }

    @Test
    public void anAnswerIsFoundByTheNameOfItsQuery() {
        assertTrue(answers("{\"data\":{},\"extensions\":{\"operationName\":\"ShelfClips\"}}"));
        assertTrue(answers("{\"extensions\":{\"operationName\": \"ShelfClips\"}}"));
        // One of answers sent together is enough.
        assertTrue(answers("[{\"extensions\":{\"operationName\":\"Other\"}},{\"extensions\":{\"operationName\":\"ShelfClips\"}}]"));
    }

    @Test
    public void otherNamesAndBrokenNamesAreNot() {
        assertFalse(answers("{\"extensions\":{\"operationName\":\"ShelfClipsMore\"}}"));
        assertFalse(answers("{\"extensions\":{\"operationName\":\"Shelf\"}}"));
        assertFalse(answers("{\"extensions\":{\"operationName\":null}}"));
        assertFalse(answers("{\"extensions\":{\"operationName\":\"ShelfClips"));
        assertFalse(answers("{\"extensions\":{\"operationName\""));
        assertFalse(answers("{\"title\":\"ShelfClips\"}"));
        assertFalse(answers("{}"));
    }

    @Test
    public void onlyAJsonObjectOrListCanBeAnAnswer() throws org.json.JSONException {
        assertTrue(GqlAnswers.json("{}".getBytes(StandardCharsets.UTF_8)));
        assertTrue(GqlAnswers.json("[]".getBytes(StandardCharsets.UTF_8)));
        assertFalse(GqlAnswers.json("\"x\"".getBytes(StandardCharsets.UTF_8)));
        assertFalse(GqlAnswers.json("{".getBytes(StandardCharsets.UTF_8)));
        assertFalse(GqlAnswers.json((byte[]) null));
        // The text the app hands over is looked at as it is.
        assertTrue(GqlAnswers.json("{}"));
        assertTrue(GqlAnswers.json("[1]"));
        assertFalse(GqlAnswers.json("{"));
        assertFalse(GqlAnswers.json("x}"));
        assertNull(GqlAnswers.each("[1,2]", answer -> true));
        assertNull(GqlAnswers.operation(new org.json.JSONObject()));
    }
}
