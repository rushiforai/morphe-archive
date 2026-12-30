package app.morphe.extension.newx.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.crimera.settings.SettingsNode;
import app.morphe.extension.newx.settings.NewXSettingsSearchEnhancer.ScreenAnchor;

public final class NewXSettingsSearchEnhancerTest {
    private static final String SEARCH_RESULT_CLASS =
            "app.morphe.extension.crimera.settings.SettingsSearchIndex$Result";
    private static final String SEARCH_MATCHER_CLASS =
            "app.morphe.extension.crimera.settings.SettingsSearchMatcher";
    private static final String SEARCH_MATCH_CLASS =
            "app.morphe.extension.crimera.settings.SettingsSearchMatcher$Match";

    @Before
    public void setUp() {
        NewXSettingsSearchEnhancer.resetForTests();
    }

    @After
    public void tearDown() {
        NewXSettingsSearchEnhancer.resetForTests();
    }

    @Test
    public void allCustomSubScreensAreIndexedAndMatchedBySettingsSearchMatcher() throws Exception {
        Map<String, ScreenAnchor> anchors = allCustomScreenAnchors();
        Map<String, ScreenAnchor> groupFallbacks = new LinkedHashMap<>();
        groupFallbacks.put(
                NewXSettingsSearchEnhancer.GROUP_WITHHELD_BYPASS,
                new ScreenAnchor(
                        "newx.content.withheld_bypass.relay_url",
                        "Relay URL",
                        "Content \u2192 Withheld bypass",
                        null
                )
        );

        List<Object> enhanced = NewXSettingsSearchEnhancer.enhanceResultList(
                Collections.emptyList(),
                anchors,
                groupFallbacks
        );
        assertEquals(NewXSettingsSearchEnhancer.allEntries().size(), enhanced.size());

        // Translator controls & providers
        for (String query : new String[]{
                "Google", "DeepL", "OpenAI", "Anthropic", "Claude", "Gemini",
                "Bing", "Lingva", "DeepLX", "Ollama", "On-device",
                "Bilingual", "Excluded languages", "Article auto-translate",
                "Quoted post", "DM translation", "System prompt"
        }) {
            assertMatchesPath(
                    enhanced,
                    query,
                    "Content \u2192 Translation \u2192 Translator"
            );
        }

        // Post Filter controls & modes
        for (String query : new String[]{
                "regex", "whole word", "@handle", "display name",
                "domain", "media type", "bulk add", "import", "export"
        }) {
            assertMatchesPath(enhanced, query, "Content \u2192 Post filtering");
        }

        // Download Options controls & formats
        for (String query : new String[]{
                "custom folder", "filename format", "author subfolder",
                "GIF export quality", "mp4", "m4a", "lossless", "PNG", "WebP",
                "Seal", "YTDLnis", "1DM"
        }) {
            assertMatchesPath(
                    enhanced,
                    query,
                    "Posts and media \u2192 Inline download \u2192 Download options"
            );
        }

        // Navigation, Drawer, Profile Tabs, Feature Switches, Bookmarks, Whitelist, Topics, Cache, Withheld
        assertMatchesPath(enhanced, "reorder tabs", "Navigation \u2192 Navigation bar editor");
        assertMatchesPath(enhanced, "replace destinations", "Navigation \u2192 Navigation bar editor");
        assertMatchesPath(enhanced, "hide drawer items", "Navigation \u2192 Navigation drawer editor");
        assertMatchesPath(enhanced, "reorder profile tabs", "Posts and media \u2192 Profile tabs editor");
        assertMatchesPath(
                enhanced,
                "override flags",
                "Advanced \u2192 Feature switches \u2192 Manage overrides"
        );
        assertMatchesPath(
                enhanced,
                "export markdown",
                "Posts and media \u2192 Bookmark folders \u2192 Open bookmark folders"
        );
        assertMatchesPath(
                enhanced,
                "blue check",
                "Content \u2192 Verified account filtering \u2192 Verified account whitelist"
        );
        assertMatchesPath(
                enhanced,
                "snooze bypass",
                "Timeline \u2192 For You filtering \u2192 For You topic filter"
        );
        assertMatchesPath(
                enhanced,
                "disk cache",
                "Advanced \u2192 Developer tools \u2192 Media cache stats"
        );
        assertMatchesPath(
                enhanced,
                "relay url",
                "Content \u2192 Withheld bypass \u2192 Relay URL"
        );
        assertMatchesPath(
                enhanced,
                "proxy",
                "Content \u2192 Withheld bypass \u2192 Relay URL"
        );
    }

    @Test
    public void enhanceResultListIsIdempotentAndPreservesBaseEntries() throws Exception {
        Map<String, ScreenAnchor> anchors = allCustomScreenAnchors();
        Object baseResult = createSearchResult(
                null,
                "Translator",
                "Choose a translation provider",
                "Content \u2192 Translation",
                "Translator Choose a translation provider Content Translation newx.translation.translator"
        );

        List<Object> firstPass = NewXSettingsSearchEnhancer.enhanceResultList(
                Collections.singletonList(baseResult),
                anchors,
                Collections.emptyMap()
        );
        assertTrue("Expected synthetic results to be appended", firstPass.size() > 1);
        assertEquals(baseResult, firstPass.get(0));

        List<Object> secondPass = NewXSettingsSearchEnhancer.enhanceResultList(
                firstPass,
                anchors,
                Collections.emptyMap()
        );
        assertEquals("Second pass must not duplicate synthetic results", firstPass.size(), secondPass.size());

        Class<?> resultClass = Class.forName(SEARCH_RESULT_CLASS);
        Field titleField = resultClass.getDeclaredField("title");
        Field pathField = resultClass.getDeclaredField("path");
        titleField.setAccessible(true);
        pathField.setAccessible(true);

        Set<String> keys = new HashSet<>();
        for (Object result : secondPass) {
            String key = titleField.get(result) + "|" + pathField.get(result);
            assertTrue("Duplicate search entry detected: " + key, keys.add(key));
        }
    }

    @Test
    public void uninstalledCustomScreensAreNotIndexed() throws Exception {
        Map<String, ScreenAnchor> onlyTranslator = new LinkedHashMap<>();
        onlyTranslator.put(
                NewXSettingsSearchEnhancer.ID_TRANSLATOR,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_TRANSLATOR,
                        "Translator",
                        "Content \u2192 Translation",
                        null
                )
        );

        List<Object> enhanced = NewXSettingsSearchEnhancer.enhanceResultList(
                Collections.emptyList(),
                onlyTranslator,
                Collections.emptyMap()
        );

        assertFalse(matchQuery(enhanced, "DeepL").isEmpty());
        assertTrue(matchQuery(enhanced, "Seal").isEmpty());
        assertTrue(matchQuery(enhanced, "whole word").isEmpty());
        assertTrue(matchQuery(enhanced, "reorder tabs").isEmpty());
        assertTrue(matchQuery(enhanced, "relay url").isEmpty());
    }

    @Test
    public void installIsSafeNoOpBeforeRegistryLoads() {
        NewXSettingsSearchEnhancer.installIfLoaded();
        NewXSettingsSearchEnhancer.install();
    }

    @Test
    public void pathAndDedupHelpersNormalizeInputCleanly() {
        assertEquals("", NewXSettingsSearchEnhancer.appendPath(null, null));
        assertEquals("Content", NewXSettingsSearchEnhancer.appendPath("", "Content"));
        assertEquals("Content", NewXSettingsSearchEnhancer.appendPath("Content", ""));
        assertEquals(
                "Content \u2192 Translation",
                NewXSettingsSearchEnhancer.appendPath("Content", "Translation")
        );

        assertEquals(
                NewXSettingsSearchEnhancer.dedupKey("newx.a", "Title", "Path"),
                NewXSettingsSearchEnhancer.dedupKey(" NEWX.A ", "  title ", " path ")
        );
    }

    private static Map<String, ScreenAnchor> allCustomScreenAnchors() {
        Map<String, ScreenAnchor> anchors = new LinkedHashMap<>();
        anchors.put(
                NewXSettingsSearchEnhancer.ID_TRANSLATOR,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_TRANSLATOR,
                        "Translator",
                        "Content \u2192 Translation",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_POST_FILTER,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_POST_FILTER,
                        "Post filtering",
                        "Content",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_DOWNLOAD_OPTIONS,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_DOWNLOAD_OPTIONS,
                        "Download options",
                        "Posts and media \u2192 Inline download",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_NAVBAR_EDITOR,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_NAVBAR_EDITOR,
                        "Navigation bar editor",
                        "Navigation",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_DRAWER_EDITOR,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_DRAWER_EDITOR,
                        "Navigation drawer editor",
                        "Navigation",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_PROFILE_TABS_EDITOR,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_PROFILE_TABS_EDITOR,
                        "Profile tabs editor",
                        "Posts and media",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_FEATURE_SWITCHES,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_FEATURE_SWITCHES,
                        "Manage overrides",
                        "Advanced \u2192 Feature switches",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_BOOKMARK_FOLDERS,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_BOOKMARK_FOLDERS,
                        "Open bookmark folders",
                        "Posts and media \u2192 Bookmark folders",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_VERIFIED_WHITELIST,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_VERIFIED_WHITELIST,
                        "Verified account whitelist",
                        "Content \u2192 Verified account filtering",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_TOPIC_FILTER,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_TOPIC_FILTER,
                        "For You topic filter",
                        "Timeline \u2192 For You filtering",
                        null
                )
        );
        anchors.put(
                NewXSettingsSearchEnhancer.ID_GALLERY_CACHE_STATS,
                new ScreenAnchor(
                        NewXSettingsSearchEnhancer.ID_GALLERY_CACHE_STATS,
                        "Media cache stats",
                        "Advanced \u2192 Developer tools",
                        null
                )
        );
        return anchors;
    }

    private static Object createSearchResult(
            SettingsNode.Item item,
            String title,
            String summary,
            String path,
            String keywords
    ) throws ReflectiveOperationException {
        Class<?> resultClass = Class.forName(SEARCH_RESULT_CLASS);
        Constructor<?> ctor = resultClass.getDeclaredConstructor(
                SettingsNode.Item.class,
                String.class,
                String.class,
                String.class,
                String.class
        );
        ctor.setAccessible(true);
        return ctor.newInstance(item, title, summary, path, keywords);
    }

    @SuppressWarnings("unchecked")
    private static List<Object> matchQuery(List<Object> results, String query)
            throws ReflectiveOperationException {
        Class<?> matcherClass = Class.forName(SEARCH_MATCHER_CLASS);
        Method matchMethod = matcherClass.getDeclaredMethod("match", List.class, String.class);
        matchMethod.setAccessible(true);
        return (List<Object>) matchMethod.invoke(null, results, query);
    }

    private static void assertMatchesPath(
            List<Object> results,
            String query,
            String expectedPath
    ) throws ReflectiveOperationException {
        List<Object> matches = matchQuery(results, query);
        assertFalse("Expected search match for query: " + query, matches.isEmpty());

        Class<?> matchClass = Class.forName(SEARCH_MATCH_CLASS);
        Field resultField = matchClass.getDeclaredField("result");
        resultField.setAccessible(true);

        Class<?> resultClass = Class.forName(SEARCH_RESULT_CLASS);
        Field pathField = resultClass.getDeclaredField("path");
        pathField.setAccessible(true);

        boolean found = false;
        for (Object match : matches) {
            Object result = resultField.get(match);
            if (expectedPath.equals(pathField.get(result))) {
                found = true;
                break;
            }
        }
        assertTrue(
                "Query \"" + query + "\" did not match expected path \"" + expectedPath + "\"",
                found
        );
    }
}
