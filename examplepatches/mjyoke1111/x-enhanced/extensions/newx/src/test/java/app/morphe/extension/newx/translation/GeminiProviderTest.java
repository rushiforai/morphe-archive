package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.Map;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;
import app.morphe.extension.newx.translation.TranslatorConfig.CustomType;

public final class GeminiProviderTest {
    @Test
    public void endpointHeadersAndRequestBodyUseHeaderKeyAndSystemInstruction() throws Exception {
        String endpoint = GeminiProvider.resolveEndpoint(
                "https://generativelanguage.googleapis.com/v1beta/",
                "gemini-2.5-flash"
        );
        assertEquals(
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent",
                endpoint
        );
        assertFalse(endpoint.contains("key="));

        assertEquals(
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent",
                GeminiProvider.resolveEndpoint(
                        "https://generativelanguage.googleapis.com/v1beta/models/old:generateContent",
                        "models/gemini-2.5-flash-lite"
                )
        );

        GeminiProvider provider = new GeminiProvider(new CustomProvider(
                "g1",
                CustomType.GEMINI,
                "Gemini",
                "https://generativelanguage.googleapis.com",
                "gemini-2.5-flash",
                "AIza-test-key",
                "Convert {source} into {target}."
        ));
        assertEquals("g1", provider.id());
        assertEquals("Gemini", provider.displayName());
        assertTrue(provider.supportsText());
        assertFalse(provider.supportsNativeBatch());

        Map<String, String> headers = provider.buildHeaders();
        assertEquals("AIza-test-key", headers.get("x-goog-api-key"));
        assertFalse(headers.containsKey("Authorization"));

        JSONObject body = provider.buildRequestBody("你好世界", "zh-CN", "en");
        String systemText = body.getJSONObject("systemInstruction")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text");
        assertTrue(systemText.startsWith("Convert "));
        assertTrue(systemText.endsWith(" into English."));

        JSONArray contents = body.getJSONArray("contents");
        assertEquals(1, contents.length());
        assertEquals("user", contents.getJSONObject(0).getString("role"));
        assertEquals("你好世界", contents.getJSONObject(0).getJSONArray("parts").getJSONObject(0).getString("text"));
    }

    @Test
    public void parseResponseSkipsThoughtPartsAndHandlesErrors() throws Exception {
        GeminiProvider provider = new GeminiProvider(new CustomProvider(
                "g1",
                CustomType.GEMINI,
                "Gemini",
                "https://generativelanguage.googleapis.com",
                "gemini-2.5-flash",
                "AIza-test-key"
        ));

        TranslationResult result = provider.parseResponse(
                "{\"candidates\":[{\"content\":{\"parts\":["
                        + "{\"text\":\"let me think...\",\"thought\":true},"
                        + "{\"text\":\"Hello \"},"
                        + "{\"text\":\"world\"}"
                        + "]}}]}"
        );
        assertEquals("Hello world", result.text);
        assertNull(result.sourceLanguage);

        assertThrows(IOException.class, () -> provider.parseResponse(
                "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"only thought\",\"thought\":true}]}}]}"
        ));
        IOException apiError = assertThrows(IOException.class, () -> provider.parseResponse(
                "{\"error\":{\"code\":403,\"message\":\"API key not valid\"}}"
        ));
        assertTrue(apiError.getMessage().contains("API key not valid"));
        assertThrows(IOException.class, () -> provider.parseResponse("not-json"));
    }
}
