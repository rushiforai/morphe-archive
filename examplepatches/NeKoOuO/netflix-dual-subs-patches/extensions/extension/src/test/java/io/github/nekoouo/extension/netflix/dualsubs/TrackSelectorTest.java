/*
 * [INPUT]: TrackSelector 與 JUnit
 * [OUTPUT]: 選軌、顯示名稱與下載順序測試
 * [POS]: 字幕軌規則回歸測試
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class TrackSelectorTest {

    private static TrackSelector.TrackInfo track(
            String id,
            String lang,
            String desc,
            String type,
            boolean forced,
            boolean none,
            boolean hydrated,
            Map<String, List<String>> urls,
            List<String> profiles) {
        return new TrackSelector.TrackInfo(id, lang, desc, type, forced, none, hydrated, urls, profiles);
    }

    @Test
    public void filtersNoneTrackAndImageOnlyAndDummyUrls() {
        Map<String, List<String>> imageOnly = new HashMap<String, List<String>>();
        imageOnly.put("nflx-cmisc", Collections.singletonList("https://cdn.example.com/ja.cmisc"));

        Map<String, List<String>> dummyOnly = new HashMap<String, List<String>>();
        dummyOnly.put("webvtt-lssdh-ios8", Collections.singletonList("nflx://dummy"));

        Map<String, List<String>> liveTemplate = new HashMap<String, List<String>>();
        liveTemplate.put("imsc1.1", Collections.singletonList("https://cdn.example.com/SegmentTemplate/$Number$.ttml"));

        Map<String, List<String>> validText = new HashMap<String, List<String>>();
        validText.put("dfxp-ls-sdh", Collections.singletonList("https://cdn.example.com/en.dfxp"));

        List<TrackSelector.TrackInfo> filtered = TrackSelector.filterDisplayableTracks(Arrays.asList(
                track("none", "", "Off", "NONE", false, true, true, validText, Arrays.asList("dfxp-ls-sdh")),
                track("img", "ja", "Japanese", "PRIMARY", false, false, true, imageOnly, Arrays.asList("nflx-cmisc")),
                track("dum", "en", "English", "PRIMARY", false, false, true, dummyOnly, Arrays.asList("webvtt-lssdh-ios8")),
                track("live", "en", "English", "PRIMARY", false, false, true, liveTemplate, Arrays.asList("imsc1.1")),
                track("ok", "en", "English", "PRIMARY", false, false, true, validText, Arrays.asList("dfxp-ls-sdh")),
                track("unhyd", "ja", "Japanese", "PRIMARY", false, false, false, Collections.<String, List<String>>emptyMap(), Arrays.asList("webvtt-lssdh-ios8"))
        ));

        assertEquals(2, filtered.size());
        assertEquals("ok", filtered.get(0).newTrackId);
        assertEquals("unhyd", filtered.get(1).newTrackId);
    }

    @Test
    public void returnsOrderedMultiCdnCandidatesAcrossProfiles() {
        Map<String, List<String>> all = new HashMap<String, List<String>>();
        all.put("nflx-cmisc", Collections.singletonList("https://cdn.example.com/cmisc"));
        all.put("dfxp-ls-sdh", Collections.singletonList("https://cdn1.example.com/sub.dfxp"));
        all.put("imsc1.1", Arrays.asList("nflx://dummy", "https://cdn1.example.com/sub.imsc", "https://cdn2.example.com/sub.imsc"));
        all.put("webvtt-lssdh-ios8", Arrays.asList("https://cdn1.example.com/sub.vtt", "https://cdn1.example.com/sub.vtt", "https://cdn2.example.com/sub.vtt"));

        List<TrackSelector.DownloadCandidate> list = TrackSelector.pickDownloadCandidates(
                track("t1", "en", "English", "PRIMARY", false, false, true, all,
                        Arrays.asList("webvtt-lssdh-ios8", "imsc1.1", "dfxp-ls-sdh")));

        assertEquals(5, list.size());
        assertEquals("webvtt-lssdh-ios8", list.get(0).profile);
        assertEquals("https://cdn1.example.com/sub.vtt", list.get(0).url);
        assertEquals("webvtt-lssdh-ios8", list.get(1).profile);
        assertEquals("https://cdn2.example.com/sub.vtt", list.get(1).url);
        assertEquals("imsc1.1", list.get(2).profile);
        assertEquals("https://cdn1.example.com/sub.imsc", list.get(2).url);
        assertEquals("imsc1.1", list.get(3).profile);
        assertEquals("https://cdn2.example.com/sub.imsc", list.get(3).url);
        assertEquals("dfxp-ls-sdh", list.get(4).profile);
        assertEquals("https://cdn1.example.com/sub.dfxp", list.get(4).url);
    }

    @Test
    public void respectsStrictProfilePriority() {
        Map<String, List<String>> all = new HashMap<String, List<String>>();
        all.put("nflx-cmisc", Collections.singletonList("https://cdn.example.com/cmisc"));
        all.put("dfxp-ls-sdh", Collections.singletonList("https://cdn.example.com/dfxp"));
        all.put("imsc1.1", Collections.singletonList("https://cdn.example.com/imsc"));
        all.put("webvtt-lssdh-ios8", Collections.singletonList("https://cdn.example.com/vtt"));

        TrackSelector.DownloadCandidate c1 = TrackSelector.pickDownloadCandidate(
                track("t1", "en", "English", "PRIMARY", false, false, true, all, Arrays.asList("webvtt-lssdh-ios8", "imsc1.1", "dfxp-ls-sdh")));
        assertNotNull(c1);
        assertEquals("webvtt-lssdh-ios8", c1.profile);
        assertEquals("https://cdn.example.com/vtt", c1.url);

        all.remove("webvtt-lssdh-ios8");
        TrackSelector.DownloadCandidate c2 = TrackSelector.pickDownloadCandidate(
                track("t1", "en", "English", "PRIMARY", false, false, true, all, Arrays.asList("imsc1.1", "dfxp-ls-sdh")));
        assertNotNull(c2);
        assertEquals("imsc1.1", c2.profile);

        all.remove("imsc1.1");
        TrackSelector.DownloadCandidate c3 = TrackSelector.pickDownloadCandidate(
                track("t1", "en", "English", "PRIMARY", false, false, true, all, Arrays.asList("dfxp-ls-sdh")));
        assertNotNull(c3);
        assertEquals("dfxp-ls-sdh", c3.profile);

        all.remove("dfxp-ls-sdh");
        assertNull(TrackSelector.pickDownloadCandidate(
                track("t1", "en", "English", "PRIMARY", false, false, true, all, Arrays.asList("nflx-cmisc"))));
    }

    @Test
    public void autoSelectsPreferredLanguageAndSdhPreference() {
        Map<String, List<String>> ok = new HashMap<String, List<String>>();
        ok.put("webvtt-lssdh-ios8", Collections.singletonList("https://cdn.example.com/s.vtt"));

        TrackSelector.TrackInfo forced = track("f", "ja", "Japanese", "PRIMARY", true, false, true, ok, Arrays.asList("webvtt-lssdh-ios8"));
        TrackSelector.TrackInfo clean = track("c", "ja", "Japanese", "PRIMARY", false, false, true, ok, Arrays.asList("webvtt-lssdh-ios8"));
        TrackSelector.TrackInfo sdh = track("s", "ja", "Japanese", "ASSISTIVE", false, false, true, ok, Arrays.asList("webvtt-lssdh-ios8"));
        TrackSelector.TrackInfo zh = track("z", "zh-Hant", "Traditional Chinese", "PRIMARY", false, false, true, ok, Arrays.asList("webvtt-lssdh-ios8"));

        List<TrackSelector.TrackInfo> list = Arrays.asList(forced, clean, sdh, zh);
        assertEquals("c", TrackSelector.selectPreferredTrack(list, "ja", false).newTrackId);
        assertEquals("s", TrackSelector.selectPreferredTrack(list, "ja", true).newTrackId);
        assertEquals("z", TrackSelector.selectPreferredTrack(list, "zh", false).newTrackId);
        assertNull(TrackSelector.selectPreferredTrack(list, "ko", false));
        assertFalse(TrackSelector.isValidSubtitleUrl("nflx://dummy"));
        assertTrue(TrackSelector.isValidSubtitleUrl("https://ipv4-c001-tpe001-ix.1.oca.nflxvideo.net/sub.vtt"));
    }

    @Test
    public void excludesForcedAndOffTracksEvenWhenDownloadable() {
        Map<String, List<String>> urls = Collections.singletonMap(TrackSelector.PROFILE_WEBVTT,
                Collections.singletonList("https://cdn.example.com/forced.vtt"));
        List<TrackSelector.TrackInfo> hidden = Arrays.asList(
                track("a", "ja", "關閉", "PRIMARY", true, false, true, urls, null),
                track("b", "ja", "日語", "PRIMARY", true, false, true, urls, null),
                track("c", "ja", "日語", "FORCED_NARRATIVE_SUBTITLE", false, false, true, urls, null),
                track("ja-forcednarrative-2", "ja", "日語", "PRIMARY", false, false, true, urls, null),
                track("ja:none", "ja", "日語", "PRIMARY", false, false, false, null, null),
                track("d", "ja", "日語", "PRIMARY", false, true, true, urls, null),
                track("e", "ja", "關閉", "PRIMARY", false, false, false, null, null),
                track("f", "ja", "Off", "PRIMARY", false, false, false, null, null),
                track("g", "", "", "PRIMARY", false, false, false, null, null),
                track(" ", "ja", "日語", "PRIMARY", false, false, false, null, null));
        assertTrue(TrackSelector.filterDisplayableTracks(hidden).isEmpty());
        assertNull(TrackSelector.selectPreferredTrack(hidden, "ja", false));
        for (TrackSelector.TrackInfo item : hidden) assertNull(TrackSelector.pickDownloadCandidate(item));
    }

    @Test
    public void retainsDistinctAccessibleAndRegionalTracks() {
        List<TrackSelector.TrackInfo> tracks = TrackSelector.filterDisplayableTracks(Arrays.asList(
                track("1", "es", "西班牙語", "PRIMARY", false, false, false, null, null),
                track("2", "es", "西班牙語", "PRIMARY", false, false, false, null, null),
                track("3", "es", "西班牙語", "CC", false, false, false, null, null),
                track("4", "es", "西班牙語", "ASSISTIVE", false, false, false, null, null),
                track("5", "ja", "日語", "ASSISTIVE", false, false, false, null, null),
                track("6", "zh-Hant", "中文", "PRIMARY", false, false, false, null, null),
                track("7", "zh-Hans", "中文", "PRIMARY", false, false, false, null, null)));
        assertEquals(Arrays.asList("西班牙語", "西班牙語 [CC]", "西班牙語 [SDH]", "日語",
                "中文 [zh-Hant]", "中文 [zh-Hans]"), TrackSelector.labels(tracks));
    }
}
