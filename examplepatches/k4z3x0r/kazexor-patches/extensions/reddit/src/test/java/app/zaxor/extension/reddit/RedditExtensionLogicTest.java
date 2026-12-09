// extensions/reddit/src/test/java/app/zaxor/extension/reddit/RedditExtensionLogicTest.java
// JUnit 4 / Unit tests for Reddit X0R GraphQL AdBlocker, AutoMod, Keyword/NSFW Filters, Profiles & JSON Backup

package app.zaxor.extension.reddit;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RedditExtensionLogicTest {

    private InMemoryPrefs prefs;

    @Before
    public void setUp() {
        RedditSettings.clearForTests();
        prefs = new InMemoryPrefs();
        RedditSettings.initForTests(prefs);
        for (RedditPatchFeature f : RedditPatchFeature.values()) {
            RedditSettings.markApplied(f.featureId);
        }
    }

    @After
    public void tearDown() {
        RedditSettings.clearForTests();
    }

    @Test
    public void graphQlAdBlockerStripsPromotedFeedAndSearchEdges() {
        String sampleFeed = "{\"data\":{\"homeV3\":{\"elements\":{\"edges\":["
                + "{\"node\":{\"id\":\"t3_good\",\"cells\":[{\"__typename\":\"TitleCell\"}]}},"
                + "{\"node\":{\"id\":\"t3_ad\",\"adPayload\":{\"id\":\"ad1\"}}},"
                + "{\"node\":{\"id\":\"t3_cellad\",\"cells\":[{\"__typename\":\"AdPromotedCommunityPostCell\"}]}},"
                + "{\"node\":{\"id\":\"t3_game\",\"groupRecommendationContext\":{\"typeIdentifier\":\"dev_platform\"}}}"
                + "]}}}}";
        String cleaned = RedditAdBlocker.removeAds(sampleFeed);
        assertTrue(cleaned.contains("t3_good"));
        assertFalse(cleaned.contains("t3_ad"));
        assertFalse(cleaned.contains("t3_cellad"));
        assertFalse(cleaned.contains("t3_game"));

        assertTrue(RedditAdBlocker.isHostOrOperationBlocked("alb.reddit.com", null));
        assertTrue(RedditAdBlocker.isHostOrOperationBlocked("gql-fed.reddit.com", "PdpCommentsAds"));
        assertFalse(RedditAdBlocker.isHostOrOperationBlocked("gql-fed.reddit.com", "HomeFeedV3"));
    }

    @Test
    public void autoModAndKeywordFiltersMatchAccurately() {
        assertTrue(RedditHooks.shouldFilterBotOrSticky("AutoModerator", false, false));
        assertTrue(RedditHooks.shouldFilterBotOrSticky("random_user", true, false));
        assertTrue(RedditHooks.shouldFilterBotOrSticky("mod_user", false, true));
        assertFalse(RedditHooks.shouldFilterBotOrSticky("normal_human", false, false));

        assertTrue(RedditHooks.matchesContentFilter(
                "Breaking crypto airdrop news", "r/technology", "u/spammer", false,
                false, Collections.singletonList("crypto"), Collections.emptyList(), Collections.emptyList()));
        assertTrue(RedditHooks.matchesContentFilter(
                "Clean post", "r/politics", "u/alice", false,
                false, Collections.emptyList(), Collections.singletonList("politics"), Collections.emptyList()));
        assertTrue(RedditHooks.matchesContentFilter(
                "Mature post", "r/art", "u/bob", true,
                true, Collections.emptyList(), Collections.emptyList(), Collections.emptyList()));
        assertFalse(RedditHooks.matchesContentFilter(
                "Android 15 kernel tips", "r/androiddev", "u/dev", false,
                true, Collections.singletonList("crypto"), Collections.singletonList("politics"), Collections.singletonList("spammer")));
    }

    @Test
    public void profilesUndoAndJsonBackupRoundTripSafely() {
        RedditSettings.setBlockedKeywordsCsv("crypto, nft");
        RedditSettings.setAutoModMode("hide");
        String backup = RedditSettings.exportJson();

        RedditSettings.applyProfile(RedditSettings.QuickProfile.STOCK);
        assertFalse(RedditSettings.isFeatureToggledOn(RedditPatchFeature.REMOVE_ADS_TELEMETRY));
        assertTrue(RedditSettings.canUndoProfile());
        assertTrue(RedditSettings.undoLastProfile());
        assertTrue(RedditSettings.isFeatureToggledOn(RedditPatchFeature.REMOVE_ADS_TELEMETRY));

        assertFalse(RedditSettings.importJson("{\"schema\":\"wrong\"}"));
        assertTrue(RedditSettings.importJson(backup));
        assertEquals("hide", RedditSettings.getAutoModMode());
        assertEquals(Arrays.asList("crypto", "nft"), RedditSettings.parseTokens(RedditSettings.getBlockedKeywordsCsv()));
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> map = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(map); }
        @Override public String getString(String key, String def) { Object v = map.get(key); return v instanceof String ? (String) v : def; }
        @Override @SuppressWarnings("unchecked") public Set<String> getStringSet(String key, Set<String> def) { Object v = map.get(key); return v instanceof Set ? (Set<String>) v : def; }
        @Override public int getInt(String key, int def) { Object v = map.get(key); return v instanceof Integer ? (Integer) v : def; }
        @Override public long getLong(String key, long def) { Object v = map.get(key); return v instanceof Long ? (Long) v : def; }
        @Override public float getFloat(String key, float def) { Object v = map.get(key); return v instanceof Float ? (Float) v : def; }
        @Override public boolean getBoolean(String key, boolean def) { Object v = map.get(key); return v instanceof Boolean ? (Boolean) v : def; }
        @Override public boolean contains(String key) { return map.containsKey(key); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

        @Override
        public Editor edit() {
            return new Editor() {
                private final Map<String, Object> pending = new HashMap<>();
                private final Set<String> removals = new HashSet<>();
                private boolean clear = false;

                @Override public Editor putString(String k, String v) { pending.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { pending.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { pending.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { pending.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { pending.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { pending.put(k, v); return this; }
                @Override public Editor remove(String k) { removals.add(k); return this; }
                @Override public Editor clear() { clear = true; return this; }
                @Override public boolean commit() {
                    if (clear) map.clear();
                    for (String k : removals) map.remove(k);
                    map.putAll(pending);
                    return true;
                }
                @Override public void apply() { commit(); }
            };
        }
    }
}
