package app.voidhack.extension.applemusic.unavailable;

import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class UnavailableRepairTest {
    private static UnavailableModels.UnavailableTrack track(
            String catalogId, String title, String artist, String album, long durationSeconds) {
        return new UnavailableModels.UnavailableTrack(
                1001L, 2001L, catalogId, title, artist, album, durationSeconds,
                1, 1, 2, false, true, 5001L, "tok123",
                "https://is1-ssl.mzstatic.com/image/thumb/orig/600x600bb.jpg",
                Collections.emptyList(), Collections.emptyList());
    }

    private static UnavailableModels.ReplacementOption option(
            String catalogId, String title, String artist, String album, String isrc,
            long durationMs, String releaseDate, UnavailableModels.MatchSource source) {
        return new UnavailableModels.ReplacementOption(
                catalogId, title, artist, album, isrc, durationMs, releaseDate,
                1, 1, "https://is1-ssl.mzstatic.com/image/thumb/test/{w}x{h}bb.jpg",
                "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview/test.m4a",
                false, source, false, 0);
    }

    @Test public void parsesStorefrontAndMatchesDeviceLocale() throws Exception {
        JSONObject payload = new JSONObject("{\"data\":[{\"id\":\"jp\",\"attributes\":{"
                + "\"defaultLanguageTag\":\"ja\",\"supportedLanguageTags\":[\"ja\",\"en-US\"]}}]}");

        UnavailableCatalog.StorefrontInfo ja = UnavailableCatalog.parseStorefrontResponse(payload, Locale.JAPAN);
        assertEquals("jp", ja.storefront);
        assertEquals("ja", ja.language);

        UnavailableCatalog.StorefrontInfo en = UnavailableCatalog.parseStorefrontResponse(payload, Locale.US);
        assertEquals("jp", en.storefront);
        assertEquals("en-US", en.language);
    }

    @Test public void parsesEquivalentsResponseIncludingPreviewUrlAndFiltersUnplayableItems() throws Exception {
        JSONObject payload = new JSONObject("{"
                + "\"data\":["
                + "  {\"id\":\"6834300419\",\"type\":\"songs\",\"attributes\":{"
                + "    \"name\":\"Angel Snow\",\"artistName\":\"れみ & STAR☆ANIS\","
                + "    \"albumName\":\"First Live! - EP\",\"isrc\":\"JPI101203068\","
                + "    \"durationInMillis\":269000,\"releaseDate\":\"2013-02-27\","
                + "    \"trackNumber\":3,\"discNumber\":1,"
                + "    \"artwork\":{\"url\":\"https://is1-ssl.mzstatic.com/image/thumb/x/{w}x{h}bb.jpg\"},"
                + "    \"previews\":[{\"url\":\"https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview125/v4/test.m4a\"}],"
                + "    \"playParams\":{\"id\":\"6834300419\",\"kind\":\"song\"}}},"
                + "  {\"id\":\"9999999999\",\"type\":\"songs\",\"attributes\":{"
                + "    \"name\":\"Dead Copy\",\"artistName\":\"れみ\",\"albumName\":\"Gone\"}}"
                + "],"
                + "\"meta\":{\"filters\":{\"equivalents\":{"
                + "  \"1401782025\":[{\"id\":\"6834300419\",\"type\":\"songs\"},{\"id\":\"9999999999\",\"type\":\"songs\"}]"
                + "}}}}");

        Map<String, List<UnavailableModels.ReplacementOption>> parsed =
                UnavailableCatalog.parseEquivalentsResponse(payload, false);

        assertEquals(Set.of("1401782025"), parsed.keySet());
        List<UnavailableModels.ReplacementOption> options = parsed.get("1401782025");
        assertNotNull(options);
        assertEquals(1, options.size());
        assertEquals("6834300419", options.get(0).catalogId);
        assertEquals("First Live! - EP", options.get(0).album);
        assertEquals("JPI101203068", options.get(0).isrc);
        assertEquals(UnavailableModels.MatchSource.EQUIVALENT, options.get(0).source);
        assertEquals("2013", options.get(0).releaseYear());
        assertEquals("https://is1-ssl.mzstatic.com/image/thumb/x/160x160bb.jpg", options.get(0).thumbnailUrl(160));
        assertTrue(options.get(0).hasPreview());
        assertEquals("https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview125/v4/test.m4a",
                options.get(0).previewUrl);
    }

    @Test public void parsesIsrcResponseAndMapsMultipleAlbumEditions() throws Exception {
        JSONObject payload = new JSONObject("{"
                + "\"data\":["
                + "  {\"id\":\"6834300419\",\"type\":\"songs\",\"attributes\":{"
                + "    \"name\":\"Angel Snow\",\"artistName\":\"れみ & STAR☆ANIS\","
                + "    \"albumName\":\"First Live! - EP\",\"isrc\":\"JPI101203068\","
                + "    \"durationInMillis\":269000,\"releaseDate\":\"2013-02-27\","
                + "    \"playParams\":{\"id\":\"6834300419\",\"kind\":\"song\"}}},"
                + "  {\"id\":\"1551672588\",\"type\":\"songs\",\"attributes\":{"
                + "    \"name\":\"Angel Snow\",\"artistName\":\"れみ from STAR☆ANIS\","
                + "    \"albumName\":\"Calendar Girls\",\"isrc\":\"JPI101203068\","
                + "    \"durationInMillis\":269000,\"releaseDate\":\"2014-04-09\","
                + "    \"playParams\":{\"id\":\"1551672588\",\"kind\":\"song\"}}}"
                + "],"
                + "\"meta\":{\"filters\":{\"isrc\":{"
                + "  \"JPI101203068\":[{\"id\":\"6834300419\"},{\"id\":\"1551672588\"}]"
                + "}}}}");

        Map<String, List<UnavailableModels.ReplacementOption>> byIsrc =
                UnavailableCatalog.parseIsrcResponse(payload, false);

        List<UnavailableModels.ReplacementOption> editions = byIsrc.get("JPI101203068");
        assertNotNull(editions);
        assertEquals(2, editions.size());
        assertEquals("6834300419", editions.get(0).catalogId);
        assertEquals("1551672588", editions.get(1).catalogId);
    }

    @Test public void normalizesArtworkAndValidatesPreviewUrls() throws Exception {
        JSONObject payload = new JSONObject("{\"results\":{\"songs\":{\"data\":["
                + "{\"id\":\"6834300944\",\"attributes\":{\"name\":\"Growing for a dream\","
                + "\"artistName\":\"わか & STAR☆ANIS\",\"albumName\":\"Second Show! - EP\","
                + "\"durationInMillis\":255000,\"playParams\":{\"id\":\"6834300944\"}}}"
                + "]}}}");

        List<UnavailableModels.ReplacementOption> hits = UnavailableCatalog.parseSearchResponse(payload, false);
        assertEquals(1, hits.size());
        assertEquals("6834300944", hits.get(0).catalogId);

        assertEquals("https://is1-ssl.mzstatic.com/image/thumb/a/200x200bb.jpg",
                UnavailableCatalog.normalizeArtworkUrl("http://is1-ssl.mzstatic.com/image/thumb/a/600x600bb.jpg", 200));
        assertEquals("https://is1-ssl.mzstatic.com/image/thumb/a/160x160bb.jpg",
                UnavailableCatalog.normalizeArtworkUrl("https://is1-ssl.mzstatic.com/image/thumb/a/{w}x{h}{c}.{f}", 160));
        assertEquals("", UnavailableCatalog.normalizeArtworkUrl("https://evil.example.com/a.jpg", 160));

        assertTrue(UnavailableCatalog.isAllowedPreviewUrl("https://audio-ssl.itunes.apple.com/itunes-assets/a.m4a"));
        assertTrue(UnavailableCatalog.isAllowedPreviewUrl("https://mvod.itunes.apple.com/a.m3u8"));
        assertFalse(UnavailableCatalog.isAllowedPreviewUrl("http://audio-ssl.itunes.apple.com/a.m4a"));
        assertFalse(UnavailableCatalog.isAllowedPreviewUrl("https://evil.example.com/a.m4a"));
        assertNull(UnavailableCatalog.parseTrackItem(new JSONObject("{\"id\":\"123\",\"attributes\":{\"name\":\"X\"}}"),
                false, UnavailableModels.MatchSource.SEARCH));
    }

    @Test public void mergesEquivalentsWithIsrcEditionsAndDeduplicatesOriginalId() {
        UnavailableModels.UnavailableTrack dead = track(
                "1401782025", "Angel Snow", "れみ from STAR☆ANIS", "アイカツ! 1年目①", 269L);
        UnavailableModels.ReplacementOption equiv = option(
                "6834300419", "Angel Snow", "れみ & STAR☆ANIS", "First Live! - EP",
                "JPI101203068", 269000L, "2013-02-27", UnavailableModels.MatchSource.EQUIVALENT);
        UnavailableModels.ReplacementOption isrcSameAsEquiv = option(
                "6834300419", "Angel Snow", "れみ & STAR☆ANIS", "First Live! - EP",
                "JPI101203068", 269000L, "2013-02-27", UnavailableModels.MatchSource.ISRC);
        UnavailableModels.ReplacementOption isrcBestAlbum = option(
                "1551672588", "Angel Snow", "れみ from STAR☆ANIS", "Calendar Girls",
                "JPI101203068", 269000L, "2014-04-09", UnavailableModels.MatchSource.ISRC);
        UnavailableModels.ReplacementOption sameAsDead = option(
                "1401782025", "Angel Snow", "れみ from STAR☆ANIS", "アイカツ! 1年目①",
                "JPI101203068", 269000L, "2018-01-01", UnavailableModels.MatchSource.ISRC);

        List<UnavailableModels.ReplacementOption> options = UnavailableMatcher.buildReplacementOptions(
                dead,
                Collections.singletonList(equiv),
                Arrays.asList(isrcSameAsEquiv, isrcBestAlbum, sameAsDead),
                Collections.emptyList(),
                Set.of("1551672588"));

        assertEquals(2, options.size());
        assertEquals("6834300419", options.get(0).catalogId);
        assertEquals(UnavailableModels.MatchSource.EQUIVALENT, options.get(0).source);
        assertFalse(options.get(0).alreadyInLibrary);
        assertEquals("1551672588", options.get(1).catalogId);
        assertEquals(UnavailableModels.MatchSource.ISRC, options.get(1).source);
        assertTrue(options.get(1).alreadyInLibrary);
    }

    @Test public void searchScoringPrefersVocalOriginalAndRejectsOffVocalAndTvSize() {
        UnavailableModels.UnavailableTrack dead = track(
                "1401782034", "Growing for a dream", "わか from STAR☆ANIS", "アイカツ! 1年目①", 255L);
        UnavailableModels.ReplacementOption vocalMatch = option(
                "6834300944", "Growing for a dream", "わか & STAR☆ANIS", "Second Show! - EP",
                "JPI101203232", 256000L, "2013-03-01", UnavailableModels.MatchSource.SEARCH);
        UnavailableModels.ReplacementOption offVocal = option(
                "6834300999", "Growing for a dream (OFF VOCAL)", "わか & STAR☆ANIS", "Second Show! - EP",
                "", 256000L, "2013-03-01", UnavailableModels.MatchSource.SEARCH);
        UnavailableModels.ReplacementOption tvSize = option(
                "6834300998", "Growing for a dream (TV Size)", "わか & STAR☆ANIS", "OST",
                "", 90000L, "2013-03-01", UnavailableModels.MatchSource.SEARCH);

        assertTrue(UnavailableMatcher.hasMismatchedVariant(dead.title, offVocal.title));
        assertTrue(UnavailableMatcher.hasMismatchedVariant(dead.title, tvSize.title));
        assertFalse(UnavailableMatcher.hasMismatchedVariant(dead.title, vocalMatch.title));

        List<UnavailableModels.ReplacementOption> ranked = UnavailableMatcher.rankSearchCandidates(
                dead, Arrays.asList(offVocal, tvSize, vocalMatch), Collections.emptySet());

        assertEquals(1, ranked.size());
        assertEquals("6834300944", ranked.get(0).catalogId);
    }

    @Test public void plansInPlacePlaylistReplacementAndAvoidsDuplicates() {
        List<Long> current = Arrays.asList(10L, 20L, 30L, 40L, 50L);
        Map<Long, Long> map = Map.of(
                20L, 200L,
                40L, 50L
        );

        UnavailableMatcher.PlaylistReplacementPlan plan = UnavailableMatcher.planPlaylistReplacement(current, map);

        assertTrue(plan.changed);
        assertEquals(2, plan.replacedSlots);
        assertEquals(Arrays.asList(10L, 200L, 30L, 50L), plan.newOrderedPids);
    }

    @Test public void formatsDurationComparisonsClearly() {
        assertEquals("4:29", UnavailableModels.formatDuration(269L));
        assertEquals("—", UnavailableModels.formatDuration(0L));
        assertEquals("4:29 → 4:29", UnavailableModels.formatDurationComparison(269L, 269000L));
        assertEquals("4:15 → 4:17 (+2s)", UnavailableModels.formatDurationComparison(255L, 257000L));
        assertEquals("4:15 → 4:13 (-2s)", UnavailableModels.formatDurationComparison(255L, 253000L));
    }

    @Test public void acceptsOnlyCurrentAndOriginalArtworkProvidersForLibraryMetadata() {
        String clone = "app.voidhack.applemusic.glass";
        assertTrue(UnavailableCatalog.isArtworkAuthority(clone, "app.voidhack.applemusic.glass.provider.ArtworkProvider"));
        assertTrue(UnavailableCatalog.isArtworkAuthority(clone, "com.apple.android.music.provider.ArtworkProvider"));
        assertFalse(UnavailableCatalog.isArtworkAuthority(clone, "another.app.provider.ArtworkProvider"));
        assertFalse(UnavailableCatalog.isArtworkAuthority(clone, "app.voidhack.applemusic.glass.provider.WidgetImageProvider"));
        assertFalse(UnavailableCatalog.isArtworkAuthority(clone, null));
    }

    @Test public void buildsContentArtworkUriUsingAlbumPersistentIdAndTrackFallback() {
        UnavailableModels.UnavailableTrack song = track("1401782025", "Angel Snow", "れみ", "アイカツ!", 269L);
        assertEquals(
                "content://com.apple.android.music.provider.ArtworkProvider/library/3/5001?token=tok123&trackPid=1001",
                song.contentArtworkUri("com.apple.android.music"));
        assertEquals(
                "content://app.voidhack.applemusic.glass.provider.ArtworkProvider/library/3/5001?token=tok123&trackPid=1001",
                song.contentArtworkUri("app.voidhack.applemusic.glass"));
    }
}
