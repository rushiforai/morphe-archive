package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class BingProviderTest {
    @Test
    public void mapsBcp47CodesBuildsNativeBatchPayloadAndParsesBatchResponse() throws Exception {
        assertEquals("zh-Hans", BingProvider.bingLanguage("zh-CN"));
        assertEquals("zh-Hans", BingProvider.bingLanguage("zh-Hans"));
        assertEquals("zh-Hant", BingProvider.bingLanguage("zh-TW"));
        assertEquals("zh-Hant", BingProvider.bingLanguage("zh-HK"));
        assertEquals("zh-Hant", BingProvider.bingLanguage("zh-Hant"));
        assertEquals("nb", BingProvider.bingLanguage("no"));
        assertEquals("nb", BingProvider.bingLanguage("nb"));
        assertEquals("nb", BingProvider.bingLanguage("nn"));
        assertEquals("pt", BingProvider.bingLanguage("pt-BR"));
        assertEquals("pt-pt", BingProvider.bingLanguage("pt-PT"));
        assertEquals("fil", BingProvider.bingLanguage("tl"));
        assertEquals("fr-ca", BingProvider.bingLanguage("fr-CA"));
        assertEquals("sr-Latn", BingProvider.bingLanguage("sr-Latn"));
        assertEquals("sr-Cyrl", BingProvider.bingLanguage("sr"));
        assertEquals("kmr", BingProvider.bingLanguage("ku"));
        assertEquals("ku", BingProvider.bingLanguage("ckb"));
        assertEquals("mn-Cyrl", BingProvider.bingLanguage("mn"));
        assertEquals("yue", BingProvider.bingLanguage("yue"));
        assertEquals("bn", BingProvider.bingLanguage("bn"));
        assertEquals("ur", BingProvider.bingLanguage("ur"));
        assertEquals("fa", BingProvider.bingLanguage("fa"));
        assertEquals("id", BingProvider.bingLanguage("in-ID"));
        assertEquals("he", BingProvider.bingLanguage("iw"));
        assertNull(BingProvider.bingSource(null));

        assertEquals(
                "https://edge.microsoft.com/translate/translatetext?to=zh-Hans",
                BingProvider.buildEndpointUrl(null, "zh-Hans")
        );
        assertEquals(
                "https://edge.microsoft.com/translate/translatetext?to=en&from=ja",
                BingProvider.buildEndpointUrl("ja", "en")
        );

        JSONArray payload = BingProvider.buildRequestBody(Arrays.asList("こんにちは", "世界"));
        assertEquals(2, payload.length());
        assertEquals("こんにちは", payload.getString(0));
        assertEquals("世界", payload.getString(1));

        List<TranslationResult> results = BingProvider.parseBatchResponse(
                "[{\"detectedLanguage\":{\"language\":\"ja\",\"score\":1.0},\"translations\":[{\"text\":\"Hello\",\"to\":\"en\"}]},"
                        + "{\"detectedLanguage\":{\"language\":null},\"translations\":[{\"text\":\"World\",\"to\":\"en\"}]}]",
                2
        );
        assertEquals(2, results.size());
        assertEquals("Hello", results.get(0).text);
        assertEquals("ja", results.get(0).sourceLanguage);
        assertEquals("World", results.get(1).text);
        assertNull(results.get(1).sourceLanguage);

        assertThrows(IOException.class, () -> BingProvider.parseBatchResponse("<html>err</html>", 1));
        assertThrows(IOException.class, () -> BingProvider.parseBatchResponse("[]", 1));
        assertThrows(IOException.class, () -> BingProvider.parseBatchResponse("[{\"translations\":[{\"text\":null}]}]", 1));
    }

    @Test
    public void postsKeylessEdgeBatchAndRetriesWithoutFromOnHttp400() throws Exception {
        List<String> urls = new ArrayList<>();
        BingProvider provider = new BingProvider((url, headers, body) -> {
            urls.add(url);
            assertFalse(headers.containsKey("Authorization"));
            assertTrue(headers.containsKey("User-Agent"));
            if (urls.size() == 1) {
                throw new TranslationHttp.HttpStatusException(400, -1L, "bad from");
            }
            assertEquals("テスト", body.optString(0));
            return "[{\"detectedLanguage\":{\"language\":\"ja\"},\"translations\":[{\"text\":\"Test\"}]}]";
        });

        assertEquals(TranslatorConfig.BING_ID, provider.id());
        assertEquals("Bing", provider.displayName());
        assertTrue(provider.supportsText());
        assertTrue(provider.supportsNativeBatch());

        TranslationResult result = provider.translateText("テスト", "ja", "en");
        assertEquals("Test", result.text);
        assertEquals("ja", result.sourceLanguage);
        assertEquals(2, urls.size());
        assertEquals("https://edge.microsoft.com/translate/translatetext?to=en&from=ja", urls.get(0));
        assertEquals("https://edge.microsoft.com/translate/translatetext?to=en", urls.get(1));
    }

    @Test
    public void translateBatchChunksAtMaxItemsAndMaxCharsPreservingOrder() throws Exception {
        assertEquals(15, BingProvider.MAX_BATCH_ITEMS);
        assertEquals(4_000, BingProvider.MAX_BATCH_CHARS);

        List<Integer> batchSizes = new ArrayList<>();
        BingProvider provider = new BingProvider((url, headers, body) -> {
            batchSizes.add(body.length());
            try {
                JSONArray response = new JSONArray();
                for (int i = 0; i < body.length(); i++) {
                    String text = body.optString(i);
                    response.put(new org.json.JSONObject()
                            .put("detectedLanguage", new org.json.JSONObject().put("language", "ja"))
                            .put("translations", new JSONArray()
                                    .put(new org.json.JSONObject().put("text", "TR:" + text))));
                }
                return response.toString();
            } catch (org.json.JSONException e) {
                throw new RuntimeException(e);
            }
        });

        assertTrue(provider.translateBatch(Collections.emptyList(), null, "en").isEmpty());
        assertThrows(IOException.class, () -> provider.translateBatch(Collections.singletonList("hi"), null, ""));

        // 32 short items should split into 15 + 15 + 2.
        List<String> thirtyTwo = new ArrayList<>(32);
        for (int i = 0; i < 32; i++) {
            thirtyTwo.add("msg-" + i);
        }
        List<TranslationResult> countResults = provider.translateBatch(thirtyTwo, null, "en");
        assertEquals(Arrays.asList(15, 15, 2), batchSizes);
        assertEquals(32, countResults.size());
        for (int i = 0; i < 32; i++) {
            assertEquals("TR:msg-" + i, countResults.get(i).text);
            assertEquals("ja", countResults.get(i).sourceLanguage);
        }

        // Test char cap (4,000) and single oversized (> 4,000) item isolation.
        batchSizes.clear();
        String item2500 = repeatChar('a', 2_500);
        String item2000 = repeatChar('b', 2_000);
        String item1500 = repeatChar('c', 1_500);
        String item4500 = repeatChar('d', 4_500);
        String item10 = "tail-item";
        List<String> charInputs = Arrays.asList(item2500, item2000, item1500, item4500, item10);
        List<TranslationResult> charResults = provider.translateBatch(charInputs, null, "en");
        assertEquals(Arrays.asList(1, 2, 1, 1), batchSizes);
        assertEquals(5, charResults.size());
        assertEquals("TR:" + item2500, charResults.get(0).text);
        assertEquals("TR:" + item2000, charResults.get(1).text);
        assertEquals("TR:" + item1500, charResults.get(2).text);
        assertEquals("TR:" + item4500, charResults.get(3).text);
        assertEquals("TR:" + item10, charResults.get(4).text);
    }

    private static String repeatChar(char c, int count) {
        char[] chars = new char[count];
        Arrays.fill(chars, c);
        return new String(chars);
    }
}
