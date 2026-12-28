/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.json.JSONArray;
import org.json.JSONException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

import app.morphe.extension.shared.translation.TextTranslator.Translation;

// Robolectric provides the real android.text.Html that decodes the results.
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class BatchTranslationParsingTest {

    @Test
    public void websiteResultsKeepLineBreaksAndEscapedCharacters() throws Exception {
        JSONArray response = new JSONArray("[[\"one<br>two\",\"1 &lt; 2 &amp; it&#39;s\"],[\"ja\",null]]");

        assertEquals(List.of(new Translation("one\ntwo", "ja"), new Translation("1 < 2 & it's", null)),
                TextTranslator.parseHtmlTranslations(response, 2));
    }

    @Test
    public void websiteResultsWithoutLanguagesHaveNoDetectedLanguage() throws Exception {
        assertEquals(List.of(new Translation("one", null)),
                TextTranslator.parseHtmlTranslations(new JSONArray("[[\"one\"]]"), 1));
        assertEquals(List.of(new Translation("one", null)),
                TextTranslator.parseHtmlTranslations(new JSONArray("[[\"one\"],[\"\"]]"), 1));
    }

    @Test
    public void gtxKeepsTheLinesOfOneTextAndSplitsManyTexts() throws Exception {
        JSONArray response = new JSONArray("[[[\"one\\n\",\"a\"],[\"two\",\"b\"]],null,\"ja\"]");

        assertEquals(List.of(new Translation("one\ntwo", "ja")),
                TextTranslator.parseGtxTranslations(response, 1));
        // The language of a batch is only the language of one of its texts.
        assertEquals(List.of(new Translation("one", null), new Translation("two", null)),
                TextTranslator.parseGtxTranslations(response, 2));
    }

    @Test
    public void missingResultsAreNotGivenToOtherTexts() throws Exception {
        JSONArray website = new JSONArray("[[\"one\"],[\"ja\"]]");
        JSONArray gtx = new JSONArray("[[[\"one\\ntwo\",\"a\"]],null,\"ja\"]");
        JSONArray deepL = new JSONArray("[{\"detected_source_language\":\"JA\",\"text\":\"one\"}]");

        assertThrows(JSONException.class, () -> TextTranslator.parseHtmlTranslations(website, 2));
        assertThrows(JSONException.class, () -> TextTranslator.parseGtxTranslations(gtx, 3));
        assertThrows(JSONException.class, () -> DeepLClient.parseTranslations(deepL, 2));
        assertEquals(List.of(new Translation("one", "JA")), DeepLClient.parseTranslations(deepL, 1));
    }
}
