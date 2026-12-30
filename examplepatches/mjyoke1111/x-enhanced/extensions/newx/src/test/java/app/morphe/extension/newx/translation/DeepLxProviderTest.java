package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.Map;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;
import app.morphe.extension.newx.translation.TranslatorConfig.CustomType;

public final class DeepLxProviderTest {
    @Test
    public void resolveEndpointPreservesExistingTranslatePathsAndQueryStrings() {
        assertEquals("https://host/translate", DeepLxProvider.resolveEndpoint("https://host"));
        assertEquals("https://host/translate", DeepLxProvider.resolveEndpoint("https://host/"));
        assertEquals("https://host/translate", DeepLxProvider.resolveEndpoint("https://host/translate"));
        assertEquals("https://host/translate", DeepLxProvider.resolveEndpoint("https://host/translate/"));
        assertEquals("https://host/v1/translate", DeepLxProvider.resolveEndpoint("https://host/v1/translate"));
        assertEquals(
                "https://api.deeplx.org/secret-token/translate",
                DeepLxProvider.resolveEndpoint("https://api.deeplx.org/secret-token/translate")
        );
        assertEquals(
                "https://host/v1/translate?token=abc",
                DeepLxProvider.resolveEndpoint("https://host/v1/translate?token=abc")
        );
        assertEquals(
                "https://host/translate?token=abc",
                DeepLxProvider.resolveEndpoint("https://host?token=abc")
        );
    }

    @Test
    public void headersAndRequestBodyBuildCleanDeepLxPayload() throws Exception {
        DeepLxProvider withKey = new DeepLxProvider(new CustomProvider(
                "dx1", CustomType.DEEPLX, "DeepLX", "http://localhost:1188", "", "my-token"
        ));
        assertEquals("Bearer my-token", withKey.buildHeaders().get("Authorization"));

        DeepLxProvider keyless = new DeepLxProvider(new CustomProvider(
                "dx2", CustomType.DEEPLX, "DeepLX", "http://localhost:1188", "", ""
        ));
        Map<String, String> emptyHeaders = keyless.buildHeaders();
        assertTrue(emptyHeaders.isEmpty());
        assertTrue(keyless.supportsText());
        assertFalse(keyless.supportsNativeBatch());

        JSONObject body = DeepLxProvider.buildRequestBody("你好", null, "en");
        assertEquals("你好", body.getString("text"));
        assertEquals("auto", body.getString("source_lang"));
        assertEquals("EN-US", body.getString("target_lang"));

        JSONObject targeted = DeepLxProvider.buildRequestBody("Bonjour", "fr", "pt-PT");
        assertEquals("FR", targeted.getString("source_lang"));
        assertEquals("PT-PT", targeted.getString("target_lang"));

        JSONObject norwegian = DeepLxProvider.buildRequestBody("Hei", "no", "zh-TW");
        assertEquals("NB", norwegian.getString("source_lang"));
        assertEquals("ZH-HANT", norwegian.getString("target_lang"));
    }

    @Test
    public void parseResponseHandlesSuccessAlternativesAndNon200Codes() throws Exception {
        DeepLxProvider provider = new DeepLxProvider(new CustomProvider(
                "dx1", CustomType.DEEPLX, "DeepLX", "http://localhost:1188", "", ""
        ));

        TranslationResult ok = provider.parseResponse(
                "{\"code\":200,\"data\":\"Hello world\",\"source_lang\":\"ZH\"}"
        );
        assertEquals("Hello world", ok.text);
        assertEquals("zh", ok.sourceLanguage);

        TranslationResult fallbackAlt = provider.parseResponse(
                "{\"code\":200,\"data\":\"\",\"alternatives\":[\"Hi there\"],\"source_lang\":null}"
        );
        assertEquals("Hi there", fallbackAlt.text);
        assertNull(fallbackAlt.sourceLanguage);

        IOException rateLimited = assertThrows(IOException.class, () -> provider.parseResponse(
                "{\"code\":429,\"message\":\"Too many requests\"}"
        ));
        assertTrue(rateLimited.getMessage().contains("429"));
        assertTrue(rateLimited.getMessage().contains("Too many requests"));

        assertThrows(IOException.class, () -> provider.parseResponse("{\"code\":200,\"data\":\"\"}"));
        assertThrows(IOException.class, () -> provider.parseResponse("<html>502</html>"));
    }
}
