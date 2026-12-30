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

public final class AnthropicProviderTest {
    @Test
    public void endpointHeadersAndRequestBodyMatchAnthropicMessagesApi() throws Exception {
        assertEquals(
                "https://api.anthropic.com/v1/messages",
                AnthropicProvider.resolveEndpoint("https://api.anthropic.com")
        );
        assertEquals(
                "https://api.anthropic.com/v1/messages",
                AnthropicProvider.resolveEndpoint("https://api.anthropic.com/v1/")
        );
        assertEquals(
                "https://api.anthropic.com/v1/messages",
                AnthropicProvider.resolveEndpoint("https://api.anthropic.com/v1/messages")
        );
        assertEquals(
                "https://proxy.example.com/anthropic/v1/messages",
                AnthropicProvider.resolveEndpoint("https://proxy.example.com/anthropic/v1/messages")
        );

        AnthropicProvider provider = new AnthropicProvider(new CustomProvider(
                "a1",
                CustomType.ANTHROPIC,
                "Claude",
                "https://api.anthropic.com",
                "claude-haiku-4-5",
                "sk-ant-key",
                "Translate from {source} to {target} only."
        ));
        assertEquals("a1", provider.id());
        assertEquals("Claude", provider.displayName());
        assertTrue(provider.supportsText());
        assertFalse(provider.supportsNativeBatch());

        Map<String, String> headers = provider.buildHeaders();
        assertEquals("sk-ant-key", headers.get("x-api-key"));
        assertEquals("2023-06-01", headers.get("anthropic-version"));

        JSONObject body = provider.buildRequestBody("こんにちは", "ja", "en");
        assertEquals("claude-haiku-4-5", body.getString("model"));
        assertEquals(2048, body.getInt("max_tokens"));
        assertEquals("Translate from Japanese to English only.", body.getString("system"));
        JSONArray messages = body.getJSONArray("messages");
        assertEquals(1, messages.length());
        assertEquals("user", messages.getJSONObject(0).getString("role"));
        assertEquals("こんにちは", messages.getJSONObject(0).getString("content"));
    }

    @Test
    public void parseResponseConcatenatesTextBlocksStripsThinkAndRejectsErrors() throws Exception {
        AnthropicProvider provider = new AnthropicProvider(new CustomProvider(
                "a1",
                CustomType.ANTHROPIC,
                "Claude",
                "https://api.anthropic.com",
                "claude-haiku-4-5",
                "sk-ant-key"
        ));

        TranslationResult result = provider.parseResponse(
                "{\"content\":["
                        + "{\"type\":\"thinking\",\"thinking\":\"internal\"},"
                        + "{\"type\":\"text\",\"text\":\"<think>plan</think>Hello \"},"
                        + "{\"type\":\"text\",\"text\":\"world!\"}"
                        + "]}"
        );
        assertEquals("Hello world!", result.text);
        assertNull(result.sourceLanguage);

        IOException apiError = assertThrows(IOException.class, () -> provider.parseResponse(
                "{\"type\":\"error\",\"error\":{\"type\":\"authentication_error\",\"message\":\"invalid x-api-key\"}}"
        ));
        assertTrue(apiError.getMessage().contains("invalid x-api-key"));

        assertThrows(IOException.class, () -> provider.parseResponse("{\"content\":[]}"));
        assertThrows(IOException.class, () -> provider.parseResponse("<html>bad gateway</html>"));
    }
}
