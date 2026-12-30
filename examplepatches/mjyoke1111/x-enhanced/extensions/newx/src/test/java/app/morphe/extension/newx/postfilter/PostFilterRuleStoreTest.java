package app.morphe.extension.newx.postfilter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.junit.Test;

import java.util.List;

public class PostFilterRuleStoreTest {
    @Test
    public void serializationRoundTripsVersionedRules() throws JSONException {
        List<PostFilterRule> source = List.of(
                new PostFilterRule("one", " First phrase ", true, false, true),
                new PostFilterRule("two", "@User", false, true, false)
        );

        String serialized = PostFilterRuleStore.serialize(source);
        List<PostFilterRule> restored = PostFilterRuleStore.deserialize(serialized);

        assertTrue(serialized.contains("\"version\":1"));
        assertEquals(2, restored.size());
        assertEquals("First phrase", restored.get(0).getPhrase());
        assertTrue(restored.get(0).matchesContent());
        assertFalse(restored.get(0).matchesUsernames());
        assertFalse(restored.get(1).isEnabled());
    }

    @Test
    public void rejectsUnknownSchemaVersionAndInvalidScopes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PostFilterRuleStore.deserialize("{\"version\":2,\"rules\":[]}")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> PostFilterRuleStore.deserialize(
                        "{\"version\":1,\"rules\":[{" +
                                "\"id\":\"1\",\"phrase\":\"word\"," +
                                "\"content\":false,\"usernames\":false,\"enabled\":true}]}"
                )
        );
    }

    @Test
    public void newRulesDefaultToCallerSelectedScopesAndSnapshotsAreImmutable() {
        FakePersistence persistence = new FakePersistence();
        PostFilterRuleStore store = new PostFilterRuleStore(persistence);

        PostFilterRule rule = store.add("phrase", true, false);

        assertTrue(rule.matchesContent());
        assertFalse(rule.matchesUsernames());
        assertThrows(
                UnsupportedOperationException.class,
                () -> store.snapshot().getRules().clear()
        );
    }

    @Test
    public void validatesBlankMissingScopeAndNormalizedDuplicates() {
        PostFilterRuleStore store = new PostFilterRuleStore(new FakePersistence());
        assertValidation(
                PostFilterRuleStore.ValidationError.BLANK_PHRASE,
                () -> store.add("  ", true, false)
        );
        assertValidation(
                PostFilterRuleStore.ValidationError.NO_SCOPE,
                () -> store.add("phrase", false, false)
        );
        store.add("ＦＩＲＳＴ", true, false);
        assertValidation(
                PostFilterRuleStore.ValidationError.DUPLICATE_PHRASE,
                () -> store.add("first", false, true)
        );
    }

    @Test
    public void editsRemovalsAndEnableChangesPublishFreshSnapshots() {
        FakePersistence persistence = new FakePersistence();
        PostFilterRuleStore store = new PostFilterRuleStore(persistence);
        PostFilterRule added = store.add("first", true, false);
        PostFilterRuleStore.Snapshot beforeEdit = store.snapshot();

        store.update(added.getId(), "second", false, true);
        PostFilterRule edited = store.snapshot().getRules().get(0);
        assertEquals("first", beforeEdit.getRules().get(0).getPhrase());
        assertEquals("second", edited.getPhrase());
        assertTrue(edited.matchesUsernames());

        store.setRuleEnabled(edited.getId(), false);
        assertFalse(store.snapshot().hasEnabledRules());
        store.remove(edited.getId());
        assertTrue(store.snapshot().getRules().isEmpty());
    }

    @Test
    public void masterEnablePersistsWithoutRestart() {
        FakePersistence persistence = new FakePersistence();
        PostFilterRuleStore store = new PostFilterRuleStore(persistence);
        assertTrue(store.isEnabled());

        store.setEnabled(false);

        assertFalse(store.isEnabled());
        assertFalse(persistence.enabled);
    }

    @Test
    public void validatesRegexSyntaxAndLengthLimits() {
        PostFilterRuleStore store = new PostFilterRuleStore(new FakePersistence());
        assertValidation(
                PostFilterRuleStore.ValidationError.INVALID_REGEX,
                () -> store.add("[unclosed", true, false, false, false, PostFilterRule.MatchMode.REGEX, false)
        );
        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i <= PostFilterRule.MAX_REGEX_LENGTH; i++) tooLong.append('a');
        assertValidation(
                PostFilterRuleStore.ValidationError.REGEX_TOO_LONG,
                () -> store.add(tooLong.toString(), true, false, false, false, PostFilterRule.MatchMode.REGEX, false)
        );
    }

    @Test
    public void corruptJsonIsNotSilentlyOverwrittenUntilReset() {
        FakePersistence persistence = new FakePersistence();
        persistence.structured = "{not valid json";
        PostFilterRuleStore store = new PostFilterRuleStore(persistence);

        assertTrue(store.snapshot().getRules().isEmpty());
        assertTrue(store.isCorrupted());
        assertEquals("{not valid json", persistence.structured);
        assertThrows(IllegalStateException.class, () -> store.add("word", true, false));
        assertEquals("{not valid json", persistence.structured);

        store.resetCorrupted();
        assertFalse(store.isCorrupted());
        store.add("word", true, false);
        assertEquals(1, store.snapshot().getRules().size());
    }

    @Test
    public void bulkAddAndExportImportPreserveExtendedFields() throws JSONException {
        PostFilterRuleStore source = new PostFilterRuleStore(new FakePersistence());
        PostFilterRuleStore.BulkAddResult result = source.bulkAdd(
                "alpha\n\n  beta  \nalpha\n[bad",
                true,
                false,
                true,
                true,
                PostFilterRule.MatchMode.REGEX,
                true
        );
        assertEquals(2, result.getAdded());
        assertEquals(2, result.getSkipped());

        String exported = source.exportJson();
        PostFilterRuleStore target = new PostFilterRuleStore(new FakePersistence());
        target.add("existing", true, false);
        int imported = target.importJson(exported, false);
        assertEquals(2, imported);
        assertEquals(3, target.snapshot().getRules().size());

        PostFilterRule importedRule = target.snapshot().getRules().get(1);
        assertEquals(PostFilterRule.MatchMode.REGEX, importedRule.getMatchMode());
        assertTrue(importedRule.isCaseSensitive());
        assertTrue(importedRule.matchesDisplayNames());
        assertTrue(importedRule.matchesUrls());

        int replaced = target.importJson(exported, true);
        assertEquals(2, replaced);
        assertEquals(2, target.snapshot().getRules().size());
    }

    @Test
    public void deserializesLegacyV1AndV2JsonWithV3Defaults() throws JSONException {
        String legacyJson = "{\"version\":1,\"rules\":["
                + "{\"id\":\"v1\",\"phrase\":\"legacy\",\"content\":true,\"usernames\":false,\"enabled\":true},"
                + "{\"id\":\"v2\",\"phrase\":\"adv\",\"content\":true,\"usernames\":false,"
                + "\"displayNames\":true,\"urls\":true,\"matchMode\":\"WHOLE_WORD\","
                + "\"caseSensitive\":true,\"enabled\":true}"
                + "]}";

        List<PostFilterRule> restored = PostFilterRuleStore.deserialize(legacyJson);
        assertEquals(2, restored.size());

        PostFilterRule v1 = restored.get(0);
        assertEquals(PostFilterRule.MediaFilter.ANY, v1.getMediaFilter());
        assertEquals(PostFilterRule.TimelineScope.ALL, v1.getTimelineScope());
        assertEquals("", v1.getLanguageFilter());
        assertEquals(0L, v1.getExpiresAtMs());
        assertFalse(v1.matchesHashtags());
        assertTrue(v1.isFastPathSubstring());

        PostFilterRule v2 = restored.get(1);
        assertEquals(PostFilterRule.MediaFilter.ANY, v2.getMediaFilter());
        assertEquals(PostFilterRule.TimelineScope.ALL, v2.getTimelineScope());
        assertEquals("", v2.getLanguageFilter());
        assertEquals(0L, v2.getExpiresAtMs());
        assertFalse(v2.matchesHashtags());
        assertEquals(PostFilterRule.MatchMode.WHOLE_WORD, v2.getMatchMode());
        assertTrue(v2.isCaseSensitive());
    }

    @Test
    public void roundTripsAllV3FieldsThroughExportAndImport() throws JSONException {
        PostFilterRuleStore source = new PostFilterRuleStore(new FakePersistence());
        long futureExpiry = System.currentTimeMillis() + 7L * 86_400_000L;
        PostFilterRule combined = source.add(
                "#giveaway",
                true,
                false,
                true,
                false,
                true,
                PostFilterRule.MatchMode.WHOLE_WORD,
                true,
                PostFilterRule.MediaFilter.VIDEOS,
                PostFilterRule.TimelineScope.FOR_YOU,
                "ja, ko",
                futureExpiry
        );
        PostFilterRule standaloneMedia = source.add(
                "",
                false,
                false,
                false,
                false,
                false,
                PostFilterRule.MatchMode.SUBSTRING,
                false,
                PostFilterRule.MediaFilter.LINKS_OR_CARDS,
                PostFilterRule.TimelineScope.FOLLOWING,
                "",
                0L
        );
        PostFilterRule standaloneLang = source.add(
                "   ",
                false,
                false,
                false,
                false,
                false,
                PostFilterRule.MatchMode.SUBSTRING,
                false,
                PostFilterRule.MediaFilter.ANY,
                PostFilterRule.TimelineScope.REPLIES,
                "!en",
                futureExpiry
        );

        assertTrue(standaloneMedia.isStandaloneFilter());
        assertTrue(standaloneLang.isStandaloneFilter());
        assertFalse(combined.isStandaloneFilter());

        String exported = source.exportJson();
        PostFilterRuleStore target = new PostFilterRuleStore(new FakePersistence());
        int imported = target.importJson(exported, true);
        assertEquals(3, imported);

        List<PostFilterRule> rules = target.snapshot().getRules();
        PostFilterRule restoredCombined = rules.get(0);
        assertEquals("#giveaway", restoredCombined.getPhrase());
        assertTrue(restoredCombined.matchesHashtags());
        assertEquals(PostFilterRule.MediaFilter.VIDEOS, restoredCombined.getMediaFilter());
        assertEquals(PostFilterRule.TimelineScope.FOR_YOU, restoredCombined.getTimelineScope());
        assertEquals("ja, ko", restoredCombined.getLanguageFilter());
        assertEquals(futureExpiry, restoredCombined.getExpiresAtMs());
        assertEquals(PostFilterRule.MatchMode.WHOLE_WORD, restoredCombined.getMatchMode());
        assertTrue(restoredCombined.isCaseSensitive());

        PostFilterRule restoredStandaloneMedia = rules.get(1);
        assertEquals("", restoredStandaloneMedia.getPhrase());
        assertEquals(PostFilterRule.MediaFilter.LINKS_OR_CARDS, restoredStandaloneMedia.getMediaFilter());
        assertEquals(PostFilterRule.TimelineScope.FOLLOWING, restoredStandaloneMedia.getTimelineScope());
        assertTrue(restoredStandaloneMedia.isStandaloneFilter());

        PostFilterRule restoredStandaloneLang = rules.get(2);
        assertEquals("", restoredStandaloneLang.getPhrase());
        assertEquals("!en", restoredStandaloneLang.getLanguageFilter());
        assertEquals(PostFilterRule.TimelineScope.REPLIES, restoredStandaloneLang.getTimelineScope());
        assertEquals(futureExpiry, restoredStandaloneLang.getExpiresAtMs());

        // Toggling enabled preserves all v3 fields.
        target.setRuleEnabled(restoredCombined.getId(), false);
        PostFilterRule toggled = target.snapshot().getRules().get(0);
        assertFalse(toggled.isEnabled());
        assertTrue(toggled.matchesHashtags());
        assertEquals(PostFilterRule.MediaFilter.VIDEOS, toggled.getMediaFilter());
        assertEquals(PostFilterRule.TimelineScope.FOR_YOU, toggled.getTimelineScope());
        assertEquals("ja, ko", toggled.getLanguageFilter());
        assertEquals(futureExpiry, toggled.getExpiresAtMs());
    }

    @Test
    public void validatesV3StandaloneCriteriaLanguageCodesAndDeduplication() {
        PostFilterRuleStore store = new PostFilterRuleStore(new FakePersistence());

        // Empty phrase without media/language criteria is still rejected.
        assertValidation(
                PostFilterRuleStore.ValidationError.BLANK_PHRASE,
                () -> store.add(
                        "",
                        true, false, false, false, false,
                        PostFilterRule.MatchMode.SUBSTRING, false,
                        PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", 0L
                )
        );

        // Invalid language syntax is rejected.
        assertValidation(
                PostFilterRuleStore.ValidationError.INVALID_LANGUAGE,
                () -> store.add(
                        "",
                        false, false, false, false, false,
                        PostFilterRule.MatchMode.SUBSTRING, false,
                        PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "!!!", 0L
                )
        );
        assertValidation(
                PostFilterRuleStore.ValidationError.INVALID_LANGUAGE,
                () -> store.add(
                        "promo",
                        true, false, false, false, false,
                        PostFilterRule.MatchMode.SUBSTRING, false,
                        PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "not valid!", 0L
                )
        );

        // Distinct standalone media/scope rules coexist, while exact duplicates are rejected.
        store.add(
                "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.VIDEOS, PostFilterRule.TimelineScope.FOR_YOU, "", 0L
        );
        store.add(
                "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.IMAGES, PostFilterRule.TimelineScope.FOR_YOU, "", 0L
        );
        store.add(
                "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.VIDEOS, PostFilterRule.TimelineScope.FOLLOWING, "", 0L
        );
        assertValidation(
                PostFilterRuleStore.ValidationError.DUPLICATE_PHRASE,
                () -> store.add(
                        "", false, false, false, false, false,
                        PostFilterRule.MatchMode.SUBSTRING, false,
                        PostFilterRule.MediaFilter.VIDEOS, PostFilterRule.TimelineScope.FOR_YOU, "", 0L
                )
        );

        // Hashtag-only rules strip leading '#' and deduplicate.
        store.add(
                "#crypto", false, false, false, false, true,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", 0L
        );
        assertValidation(
                PostFilterRuleStore.ValidationError.DUPLICATE_PHRASE,
                () -> store.add(
                        "CRYPTO", false, false, false, false, true,
                        PostFilterRule.MatchMode.SUBSTRING, false,
                        PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", 0L
                )
        );
    }

    @Test
    public void pruneExpiredRemovesOnlyExpiredRulesAndAutoPrunesOnLoad() {
        FakePersistence persistence = new FakePersistence();
        PostFilterRuleStore store = new PostFilterRuleStore(persistence);
        long now = 10_000_000L;

        PostFilterRule permanent = store.add("keep-perm", true, false);
        PostFilterRule expired = store.add(
                "expired-rule", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", now - 1_000L
        );
        PostFilterRule active = store.add(
                "keep-active", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", now + 60_000L
        );

        assertFalse(permanent.isExpired(now));
        assertTrue(expired.isExpired(now));
        assertFalse(active.isExpired(now));

        int pruned = store.pruneExpired(now);
        assertEquals(1, pruned);
        List<PostFilterRule> remaining = store.snapshot().getRules();
        assertEquals(2, remaining.size());
        assertEquals("keep-perm", remaining.get(0).getPhrase());
        assertEquals("keep-active", remaining.get(1).getPhrase());
        assertEquals(0, store.pruneExpired(now));

        // Auto-prune on fresh store load against real clock.
        long realNow = System.currentTimeMillis();
        FakePersistence preloaded = new FakePersistence();
        preloaded.structured = PostFilterRuleStore.serialize(List.of(
                new PostFilterRule(
                        "p1", "perm", true, false, false, false, false,
                        PostFilterRule.MatchMode.SUBSTRING, false,
                        PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", 0L, true
                ),
                new PostFilterRule(
                        "e1", "stale", true, false, false, false, false,
                        PostFilterRule.MatchMode.SUBSTRING, false,
                        PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", realNow - 5_000L, true
                ),
                new PostFilterRule(
                        "f1", "future", true, false, false, false, false,
                        PostFilterRule.MatchMode.SUBSTRING, false,
                        PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", realNow + 86_400_000L, true
                )
        ));
        PostFilterRuleStore reloaded = new PostFilterRuleStore(preloaded);
        List<PostFilterRule> loadedRules = reloaded.snapshot().getRules();
        assertEquals(2, loadedRules.size());
        assertEquals("perm", loadedRules.get(0).getPhrase());
        assertEquals("future", loadedRules.get(1).getPhrase());
        assertFalse(preloaded.structured.contains("stale"));
    }

    private static void assertValidation(
            PostFilterRuleStore.ValidationError expected,
            Runnable operation
    ) {
        PostFilterRuleStore.ValidationException exception = assertThrows(
                PostFilterRuleStore.ValidationException.class,
                operation::run
        );
        assertEquals(expected, exception.getError());
    }

    private static final class FakePersistence implements PostFilterRuleStore.Persistence {
        String structured;
        boolean enabled = true;

        @Override public String readStructuredRules() { return structured; }
        @Override public boolean readEnabled() { return enabled; }

        @Override
        public void writeStructuredRules(String value) {
            structured = value;
        }

        @Override public void writeEnabled(boolean value) { enabled = value; }
    }
}
