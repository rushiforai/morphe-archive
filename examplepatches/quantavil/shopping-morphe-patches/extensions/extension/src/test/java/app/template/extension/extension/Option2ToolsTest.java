package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/** Unit tests for Option 2 features: SavedStore, AiSettings, AiClient, and category-median ranking. */
public class Option2ToolsTest {

    @Before
    public void reset() {
        SavedStore.forTest();
        RankedStore.clear();
        AiSettings.forTest(null);
    }

    @Test
    public void savedStoreToggleAndCleanUrlWork() {
        Product p1 = new Product("B0TEST0001", "Widget A", 999, 4.5, 420,
            "https://www.amazon.in/Widget-A/dp/B0TEST0001/ref=sr_1_1?qid=123#top", null);
        assertTrue(SavedStore.toggle(null, p1));
        assertTrue(SavedStore.contains(null, "B0TEST0001"));
        assertEquals(1, SavedStore.size(null));

        assertEquals("https://www.amazon.in/dp/B0TEST0001", SavedStore.cleanUrl(p1.url));
        assertEquals("https://www.flipkart.com/shoe/p/itm123?pid=SHOE99",
            SavedStore.cleanUrl("https://www.flipkart.com/shoe/p/itm123?pid=SHOE99&lid=LST&otracker=search"));

        assertFalse(SavedStore.toggle(null, p1));
        assertFalse(SavedStore.contains(null, "B0TEST0001"));
        assertEquals(0, SavedStore.size(null));
    }

    @Test
    public void savedStoreResolvesProductFromRankedSession() {
        Product p = new Product("PID123", "Running Shoes", 1499, 4.4, 850,
            "https://www.flipkart.com/running-shoes/p/itmabc?pid=PID123", null);
        RankedStore.add(p, 1000L);
        Product found = SavedStore.resolveForUrl(null,
            "https://www.flipkart.com/running-shoes/p/itmabc?pid=PID123&lid=XYZ");
        assertNotNull(found);
        assertEquals("PID123", found.id);
        assertEquals("Running Shoes", found.title);
    }

    @Test
    public void rankerMedianAndSearchSummaryAreCategoryRelative() {
        Product a = new Product("1", "A", 500, 4.6, 120, null, null);
        Product b = new Product("2", "B", 600, 4.2, 40, null, null);
        Product c = new Product("3", "C", 700, 4.4, 80, null, null);
        List<Product> list = Arrays.asList(a, b, c);
        assertEquals(80, Ranker.medianCount(list));

        String summary = Ranker.searchRankSummary(a, list);
        assertNotNull(summary);
        assertTrue(summary.contains("#1 of 3 in search"));
        assertTrue(summary.contains("120 vs median 80"));
    }

    @Test
    public void aiSettingsKeepsSeparateProviderKeys() {
        AiSettings.Config cfg = new AiSettings.Config(
            AiSettings.Provider.OPENROUTER,
            "AIzaGemKey",
            "sk-or-test",
            "gemini-2.5-flash",
            "openai/gpt-4o-mini",
            AiSettings.ResponseMode.DETAILED);
        AiSettings.forTest(cfg);
        AiSettings.Config loaded = AiSettings.load(null);
        assertEquals("sk-or-test", loaded.activeKey());
        assertEquals("openai/gpt-4o-mini", loaded.activeModel());
        assertTrue(loaded.hasKey());
        assertEquals("AIzaGemKey", loaded.geminiKey);
    }

    @Test
    public void aiClientBuildsAndParsesGeminiAndOpenRouterPayloads() throws Exception {
        String gemBody = AiClient.buildGeminiBody("Hello", 320);
        assertTrue(gemBody.contains("\"maxOutputTokens\":320"));
        assertEquals("Best pick is A.", AiClient.parseGeminiResponse(
            "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Best pick is A.\"}]}}]}"));

        String orBody = AiClient.buildOpenRouterBody("openai/gpt-4o-mini", "sys", "usr", 320);
        assertTrue(orBody.contains("\"model\":\"openai/gpt-4o-mini\""));
        assertEquals("Pick B.", AiClient.parseOpenRouterResponse(
            "{\"choices\":[{\"message\":{\"content\":\"Pick B.\"}}]}"));

        assertTrue(AiClient.parseError(401, "{}").contains("Auth failed (401)"));
        assertNull(AiClient.parseGeminiResponse("{\"candidates\":[]}"));

        List<String> gemModels = AiClient.parseGeminiModels(
            "{\"models\":[{\"name\":\"models/gemini-2.5-flash\",\"supportedGenerationMethods\":[\"generateContent\"]},"
            + "{\"name\":\"models/text-embedding-004\",\"supportedGenerationMethods\":[\"embedContent\"]}]}");
        assertEquals(1, gemModels.size());
        assertEquals("gemini-2.5-flash", gemModels.get(0));

        List<String> orModels = AiClient.parseOpenRouterModels(
            "{\"data\":[{\"id\":\"google/gemini-2.5-pro\"},{\"id\":\"openai/gpt-4.1\"}]}");
        assertEquals(2, orModels.size());
        assertEquals("google/gemini-2.5-pro", orModels.get(0));
    }

    @Test
    public void aiPromptsIncludeMedianBaselineNotStaticThreshold() {
        Product p = new Product("1", "Niche Cable", 299, 4.5, 45, "https://www.amazon.in/dp/B000000001", null);
        String prompt = AiClient.buildPdpPrompt(p, "Braided nylon · 60W PD fast charge",
            Arrays.asList(p), "Pros & cons", AiSettings.ResponseMode.CONCISE, 38);
        assertTrue(prompt.contains("median reviews: 38"));
        assertTrue(prompt.contains("Braided nylon · 60W PD fast charge"));
        assertTrue(prompt.contains("Niche Cable"));
        assertTrue(AiClient.systemPrompt(AiSettings.ResponseMode.CONCISE)
            .contains("median review count"));

        String raw = "Go with #1 for best bang for buck.\nPICKS: 1, 3";
        assertEquals("Go with #1 for best bang for buck.", AiClient.stripPicksLine(raw));
        assertEquals(Arrays.asList(0, 2), AiClient.parsePickIndices(raw, 5));
    }

    @Test
    public void missingConfigMessageDistinguishesMissingKeyFromMissingModel() {
        AiSettings.Config noKey = new AiSettings.Config(
            AiSettings.Provider.GEMINI, "", "", "gemini-2.5-flash", "", AiSettings.ResponseMode.CONCISE, true);
        assertEquals("Set your API key in Settings first", AiSettings.missingConfigMessage(noKey));

        AiSettings.Config keyOnly = new AiSettings.Config(
            AiSettings.Provider.GEMINI, "AIzaOnlyKey", "", "", "", AiSettings.ResponseMode.CONCISE, true);
        assertTrue(keyOnly.hasApiKeyOnly());
        assertFalse(keyOnly.hasKey());
        assertEquals("Select an AI model in Settings first", AiSettings.missingConfigMessage(keyOnly));

        AiSettings.Config ready = new AiSettings.Config(
            AiSettings.Provider.GEMINI, "AIzaOnlyKey", "", "gemini-2.5-flash", "", AiSettings.ResponseMode.CONCISE, true);
        assertNull(AiSettings.missingConfigMessage(ready));
    }

    @Test
    public void rankedStoreAddedCountTracksAdditionsPastCap() {
        int start = RankedStore.addedCount();
        for (int i = 0; i < 3005; i++) {
            RankedStore.add(new Product("P" + i, "Item " + i, 100, 4.5, 10, null, null), 1000L + i);
        }
        assertEquals(3000, RankedStore.size());
        assertEquals(3005, RankedStore.addedCount() - start);
    }
}
