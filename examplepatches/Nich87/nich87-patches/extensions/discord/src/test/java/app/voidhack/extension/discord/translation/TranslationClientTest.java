package app.voidhack.extension.discord.translation;

import org.json.JSONObject;
import org.junit.Test;

import static app.voidhack.extension.discord.translation.TranslationClient.AUTO;
import static app.voidhack.extension.discord.translation.TranslationClient.Provider;
import static app.voidhack.extension.discord.translation.TranslationClient.Request;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;

public class TranslationClientTest {
    private static final String MESSAGE = "Hello\n你好 & <friends>";

    @Test
    public void formatsLanguageCodesAndAutoDetectionForEachProvider() throws Exception {
        JSONObject deepL = TranslationClient.payload(new Request(Provider.DEEPL, AUTO, "zh-Hant", "key", "", false), MESSAGE);
        assertEquals(MESSAGE, deepL.getJSONArray("text").getString(0));
        assertEquals("ZH-HANT", deepL.getString("target_lang"));
        assertFalse(deepL.has("source_lang"));
        assertFalse(deepL.has("api_key"));

        JSONObject google = TranslationClient.payload(new Request(Provider.GOOGLE, "zh-Hans", "ja", "key", "", false), MESSAGE);
        assertEquals(MESSAGE, google.getString("q"));
        assertEquals("zh-CN", google.getString("source"));
        assertEquals("ja", google.getString("target"));
        assertEquals("text", google.getString("format"));

        JSONObject libre = TranslationClient.payload(new Request(Provider.LIBRE, AUTO, "zh-Hans", "", "", false), MESSAGE);
        assertEquals(MESSAGE, libre.getString("q"));
        assertEquals("auto", libre.getString("source"));
        assertEquals("zh", libre.getString("target"));
        assertFalse(libre.has("api_key"));
    }

    @Test
    public void readsEachProvidersResponseShape() throws Exception {
        assertEquals("こんにちは", TranslationClient.parse(Provider.DEEPL,
                "{\"translations\":[{\"text\":\"こんにちは\"}]}"));
        assertEquals("こんにちは", TranslationClient.parse(Provider.GOOGLE,
                "{\"data\":{\"translations\":[{\"translatedText\":\"こんにちは\"}]}}"));
        assertEquals("こんにちは", TranslationClient.parse(Provider.LIBRE,
                "{\"translatedText\":\"こんにちは\"}"));
        assertEquals(TranslationClient.Problem.INVALID_RESPONSE,
                assertThrows(TranslationClient.Failure.class, () -> TranslationClient.parse(Provider.LIBRE,
                        "{\"translatedText\":\" \"}")).problem);
    }

    @Test
    public void acceptsOnlyHttpsServerUrlsWithoutCredentialsOrQueryParameters() throws Exception {
        assertEquals("https://translations.example/api/translate",
                TranslationClient.libreEndpoint("https://translations.example/api/").toString());
        assertEquals("https://translations.example/translate",
                TranslationClient.libreEndpoint("https://translations.example/translate/").toString());
        for (String invalid : new String[]{"http://translations.example", "https://name:secret@translations.example",
                "https://translations.example/?key=secret", "https://translations.example/#fragment", "https:/missing-host"}) {
            assertEquals(TranslationClient.Problem.BAD_SERVER,
                    assertThrows(TranslationClient.Failure.class, () -> TranslationClient.libreEndpoint(invalid)).problem);
        }
    }
}
