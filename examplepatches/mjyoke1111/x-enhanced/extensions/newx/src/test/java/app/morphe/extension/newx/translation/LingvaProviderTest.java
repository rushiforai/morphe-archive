package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;
import app.morphe.extension.newx.translation.TranslatorConfig.CustomType;

public final class LingvaProviderTest {
    @Test
    public void builtInAndCustomConstructorsMapLanguagesAndEncodeUrls() throws Exception {
        LingvaProvider builtIn = new LingvaProvider();
        assertEquals(TranslatorConfig.LINGVA_ID, builtIn.id());
        assertEquals("Lingva", builtIn.displayName());
        assertTrue(builtIn.supportsText());
        assertFalse(builtIn.supportsNativeBatch());

        LingvaProvider custom = new LingvaProvider(new CustomProvider(
                "lv1", CustomType.LINGVA, "My Lingva", "https://lingva.example.com/api/v1/", "", "secret"
        ));
        assertEquals("lv1", custom.id());
        assertEquals("My Lingva", custom.displayName());
        assertEquals("Bearer secret", custom.buildHeaders().get("Authorization"));

        assertEquals("zh", LingvaProvider.lingvaLanguage("zh-CN"));
        assertEquals("zh", LingvaProvider.lingvaLanguage("zh-Hans"));
        assertEquals("zh_HANT", LingvaProvider.lingvaLanguage("zh-TW"));
        assertEquals("zh_HANT", LingvaProvider.lingvaLanguage("zh-HK"));
        assertEquals("zh_HANT", LingvaProvider.lingvaLanguage("zh-Hant"));
        assertEquals("en", LingvaProvider.lingvaLanguage("en-US"));
        assertEquals("id", LingvaProvider.lingvaLanguage("in-ID"));
        assertEquals("auto", LingvaProvider.lingvaLanguage(null));

        assertEquals("hello%20world", LingvaProvider.encodePathSegment("hello world"));
        assertEquals("a%2Fb%2Bc", LingvaProvider.encodePathSegment("a/b+c"));

        String url = LingvaProvider.buildEndpointUrl(
                "https://lingva.ml/api/v1/",
                null,
                "zh-TW",
                "hello world/test"
        );
        assertEquals("https://lingva.ml/api/v1/auto/zh_HANT/hello%20world%2Ftest", url);
    }

    @Test
    public void longTextSplitsIntoBoundedChunksAndParseResponseValidatesJson() throws Exception {
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 40; i++) {
            longText.append("This is sentence number ").append(i).append(" in a very long message. ");
        }
        List<String> chunks = LingvaProvider.splitChunkTextsForTest(longText.toString());
        assertTrue(chunks.size() >= 2);
        for (String chunk : chunks) {
            assertTrue(chunk.codePointCount(0, chunk.length()) <= 1500);
        }

        LingvaProvider provider = new LingvaProvider();
        TranslationResult parsed = provider.parseResponse(
                "{\"translation\":\"Hello world\",\"info\":{\"detectedSource\":\"ja\"}}"
        );
        assertEquals("Hello world", parsed.text);
        assertEquals("ja", parsed.sourceLanguage);

        TranslationResult nullSource = provider.parseResponse(
                "{\"translation\":\"Hello\",\"info\":{\"detectedSource\":null}}"
        );
        assertEquals("Hello", nullSource.text);
        assertNull(nullSource.sourceLanguage);

        IOException error = assertThrows(IOException.class, () -> provider.parseResponse(
                "{\"error\":\"Invalid target language\"}"
        ));
        assertTrue(error.getMessage().contains("Invalid target language"));
        assertThrows(IOException.class, () -> provider.parseResponse("<html>rate limited</html>"));
        assertThrows(IOException.class, () -> provider.parseResponse("{\"translation\":\"\"}"));
    }

    @Test
    public void buildHeadersAlwaysIncludesChromeUserAgentAndJsonAccept() {
        LingvaProvider builtIn = new LingvaProvider();
        Map<String, String> builtInHeaders = builtIn.buildHeaders();
        assertTrue(builtInHeaders.get("User-Agent").contains("Chrome/"));
        assertEquals("application/json", builtInHeaders.get("Accept"));
        assertFalse(builtInHeaders.containsKey("Authorization"));

        LingvaProvider customKeyless = new LingvaProvider(new CustomProvider(
                "lv-free", CustomType.LINGVA, "Mirror", "https://lingva.example.com", "", ""
        ));
        Map<String, String> keylessHeaders = customKeyless.buildHeaders();
        assertTrue(keylessHeaders.get("User-Agent").contains("Chrome/"));
        assertEquals("application/json", keylessHeaders.get("Accept"));
        assertFalse(keylessHeaders.containsKey("Authorization"));

        LingvaProvider customAuth = new LingvaProvider(new CustomProvider(
                "lv-auth", CustomType.LINGVA, "Mirror", "https://lingva.example.com", "", "secret"
        ));
        Map<String, String> authHeaders = customAuth.buildHeaders();
        assertTrue(authHeaders.get("User-Agent").contains("Chrome/"));
        assertEquals("application/json", authHeaders.get("Accept"));
        assertEquals("Bearer secret", authHeaders.get("Authorization"));
    }

    @Test
    public void builtInProviderFailsOverAcrossPublicMirrorsAndThrowsHelpfulErrorWhenAllFail() throws Exception {
        List<String> requestedUrls = new ArrayList<>();
        LingvaProvider failoverProvider = new LingvaProvider((url, headers) -> {
            requestedUrls.add(url);
            assertTrue(headers.get("User-Agent").contains("Chrome/"));
            assertEquals("application/json", headers.get("Accept"));
            if (url.startsWith(LingvaProvider.DEFAULT_URL)) {
                throw new TranslationHttp.HttpStatusException(403, -1L, "Cloudflare blocked");
            }
            if (url.startsWith("https://lingva.lunar.icu")) {
                throw new TranslationHttp.HttpStatusException(502, -1L, "Bad Gateway");
            }
            if (url.startsWith("https://lingva.thedaviddelta.com")) {
                return "<html><body>Just a moment...</body></html>";
            }
            return "{\"translation\":\"Hello world\",\"info\":{\"detectedSource\":\"ja\"}}";
        });

        TranslationResult result = failoverProvider.translateText("こんにちは", null, "en");
        assertEquals("Hello world", result.text);
        assertEquals("ja", result.sourceLanguage);
        assertEquals(4, requestedUrls.size());
        assertTrue(requestedUrls.get(0).startsWith("https://lingva.ml/api/v1/"));
        assertTrue(requestedUrls.get(1).startsWith("https://lingva.lunar.icu/api/v1/"));
        assertTrue(requestedUrls.get(2).startsWith("https://lingva.thedaviddelta.com/api/v1/"));
        assertTrue(requestedUrls.get(3).startsWith("https://translate.plausibility.cloud/api/v1/"));

        List<String> allDownUrls = new ArrayList<>();
        LingvaProvider allDown = new LingvaProvider((url, headers) -> {
            allDownUrls.add(url);
            throw new TranslationHttp.HttpStatusException(403, -1L, "Blocked");
        });
        IOException error = assertThrows(IOException.class, () -> allDown.translateText("こんにちは", null, "en"));
        assertEquals(LingvaProvider.MIRRORS_DOWN_MESSAGE, error.getMessage());
        assertEquals(
                Arrays.asList(
                        "https://lingva.ml/api/v1/auto/en/%E3%81%93%E3%82%93%E3%81%AB%E3%81%A1%E3%81%AF",
                        "https://lingva.lunar.icu/api/v1/auto/en/%E3%81%93%E3%82%93%E3%81%AB%E3%81%A1%E3%81%AF",
                        "https://lingva.thedaviddelta.com/api/v1/auto/en/%E3%81%93%E3%82%93%E3%81%AB%E3%81%A1%E3%81%AF",
                        "https://translate.plausibility.cloud/api/v1/auto/en/%E3%81%93%E3%82%93%E3%81%AB%E3%81%A1%E3%81%AF"
                ),
                allDownUrls
        );
    }

    @Test
    public void customProviderUsesOnlyConfiguredUrlWithoutMirrorFallback() {
        AtomicInteger calls = new AtomicInteger();
        List<String> urls = new ArrayList<>();
        LingvaProvider custom = new LingvaProvider(
                new CustomProvider("lv-self", CustomType.LINGVA, "Self", "https://my-lingva.internal", "", "tok"),
                (url, headers) -> {
                    calls.incrementAndGet();
                    urls.add(url);
                    assertEquals("Bearer tok", headers.get("Authorization"));
                    throw new TranslationHttp.HttpStatusException(503, -1L, "self-hosted down");
                }
        );

        TranslationHttp.HttpStatusException error = assertThrows(
                TranslationHttp.HttpStatusException.class,
                () -> custom.translateText("こんにちは", null, "en")
        );
        assertEquals(503, error.statusCode);
        assertEquals(1, calls.get());
        assertEquals(1, urls.size());
        assertTrue(urls.get(0).startsWith("https://my-lingva.internal/api/v1/"));
    }
}
