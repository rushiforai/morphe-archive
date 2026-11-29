/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-09.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WatchQueueLogicTest {

    private static final String WRAPPED = """
            {"contents":{"singleColumnMusicWatchNextResultsRenderer":{"tabbedRenderer":{"watchNextTabbedResultsRenderer":
            {"tabs":[{"tabRenderer":{"content":{"musicQueueRenderer":{"content":{"playlistPanelRenderer":{
            "contents":[
              {"playlistPanelVideoWrapperRenderer":{
                "primaryRenderer":{"playlistPanelVideoRenderer":{"videoId":"omvOne00000","lengthText":{"runs":[{"text":"3:34"}]},
                  "title":{"runs":[{"text":"First (Official Video)"}]},
                  "shortBylineText":{"runs":[{"text":"Artist One"},{"text":" & "},{"text":"Other"}]},
                  "navigationEndpoint":{"watchEndpoint":{"watchEndpointMusicSupportedConfigs":{"watchEndpointMusicConfig":
                  {"musicVideoType":"MUSIC_VIDEO_TYPE_OMV"}}}}}},
                "counterpart":[{"counterpartRenderer":{"playlistPanelVideoRenderer":{"videoId":"atvOne00000",
                  "lengthText":{"runs":[{"text":"3:33"}]},
                  "navigationEndpoint":{"watchEndpoint":{"watchEndpointMusicSupportedConfigs":{"watchEndpointMusicConfig":
                  {"musicVideoType":"MUSIC_VIDEO_TYPE_ATV"}}}}}}}]}},
              {"playlistPanelVideoRenderer":{"videoId":"atvTwo00000","lengthText":{"runs":[{"text":"4:01"}]},
                "title":{"runs":[{"text":"Second"}]},"longBylineText":{"runs":[{"text":"Artist Two"}]}}},
              {"automixPreviewVideoRenderer":{}},
              {"somethingElse":{}}
            ],
            "continuations":[{"nextRadioContinuationData":{"continuation":"TOKEN"}}]}}}}}}]}}}}}
            """;

    @Test public void aWrappedItemNamesItsCounterpart() throws Exception {
        WatchQueueLogic.NextPage page = WatchQueueLogic.readNext(new JSONObject(WRAPPED), 0);

        WatchQueueLogic.NextItem first = page.items().get(0);
        assertEquals("wrapper", first.kind());
        assertEquals("omvOne00000", first.videoId());
        assertEquals("OMV", first.type());
        assertEquals("atvOne00000", first.counterpartId());
        assertEquals("ATV", first.counterpartType());
        assertEquals("3:33", first.counterpartLength());
        assertEquals("First (Official Video)", first.title());
        assertEquals("Artist One", first.artist());
        assertEquals("item 0 wrapper id=omvOne00000 type=OMV counterpart=atvOne00000 counterpartType=ATV len=3:34"
                        + " counterpartLen=3:33 title=\"First (Official Video)\" artist=\"Artist One\"",
                WatchQueueLogic.describe(first));
    }

    @Test public void anUntypedPrimaryKeepsItsAtvEvenWhenThereIsAnOmvCounterpart() throws Exception {
        String response = WRAPPED.replace("MUSIC_VIDEO_TYPE_OMV", "")
                .replace("\"MUSIC_VIDEO_TYPE_ATV\"}}}}}}}]", """
                        "MUSIC_VIDEO_TYPE_ATV"}}}}}}},
                        {"counterpartRenderer":{"playlistPanelVideoRenderer":{"videoId":"omvTwo00000",
                          "navigationEndpoint":{"watchEndpoint":{"watchEndpointMusicSupportedConfigs":{
                            "watchEndpointMusicConfig":{"musicVideoType":"MUSIC_VIDEO_TYPE_OMV"}}}}}}}]
                        """);
        var items = WatchQueueLogic.readNext(new JSONObject(response), 0).items();

        assertEquals("omvTwo00000", items.get(0).counterpartId());
        assertEquals("atvOne00000", SongIdResolver.fromQueue("omvOne00000", items));
    }

    @Test public void aPlainItemHasNoCounterpart() throws Exception {
        WatchQueueLogic.NextPage page = WatchQueueLogic.readNext(new JSONObject(WRAPPED), 0);

        assertEquals("Artist Two", page.items().get(1).artist());
        assertEquals("item 1 plain id=atvTwo00000 type=- counterpart=none len=4:01 title=\"Second\""
                        + " artist=\"Artist Two\"",
                WatchQueueLogic.describe(page.items().get(1)));
    }

    @Test public void theTotalsCountTheKindsAndTheContinuation() throws Exception {
        WatchQueueLogic.NextPage page = WatchQueueLogic.readNext(new JSONObject(WRAPPED), 0);

        assertEquals("TOKEN", page.continuation());
        assertEquals(1, page.automix());
        assertEquals(List.of("somethingElse"), page.otherKinds());
        assertEquals("items=2 wrappers=1 withCounterpart=1 automix=1 otherKinds=[somethingElse] continuation=yes",
                WatchQueueLogic.describe(page));
    }

    @Test public void aContinuationResponseIsReadAndNumberedFromWhereTheFirstEnded() throws Exception {
        JSONObject response = new JSONObject("{\"continuationContents\":{\"playlistPanelContinuation\":{\"contents\":["
                + "{\"playlistPanelVideoRenderer\":{\"videoId\":\"atvThree0000\"}}]}}}");

        WatchQueueLogic.NextPage page = WatchQueueLogic.readNext(response, 25);

        assertEquals(25, page.items().get(0).index());
        assertEquals("", page.continuation());
    }

    @Test public void aResponseWithNoQueueHasNoItems() throws Exception {
        assertTrue(WatchQueueLogic.readNext(new JSONObject("{}"), 0).items().isEmpty());
    }

    private static WatchQueueLogic.NextItem item(int index) {
        return new WatchQueueLogic.NextItem(index, "plain", "video" + index, "ATV", "", "", "", "", "", "", "");
    }

    private static WatchQueueLogic.NextPage page(int firstIndex, int count, String continuation) {
        List<WatchQueueLogic.NextItem> items = new ArrayList<>();
        for (int offset = 0; offset < count; offset++) items.add(item(firstIndex + offset));
        return new WatchQueueLogic.NextPage(items, continuation, 0, List.of());
    }

    @Test public void collectPagesUntilTheExpectedItemsAreRead() throws Exception {
        List<String> asked = new ArrayList<>();
        List<WatchQueueLogic.NextItem> items = WatchQueueLogic.collect(5, 12, () -> false, (continuation, first) -> {
            asked.add(continuation + "@" + first);
            return page(first, 2, "T" + first);
        });

        assertEquals(6, items.size());
        assertEquals(List.of("null@0", "T0@2", "T2@4"), asked);
    }

    @Test public void collectEndsWhenTheQueueHasNoContinuation() throws Exception {
        int[] fetches = {0};
        List<WatchQueueLogic.NextItem> items = WatchQueueLogic.collect(50, 12, () -> false, (continuation, first) -> {
            fetches[0]++;
            return page(first, 3, "");
        });

        assertEquals(3, items.size());
        assertEquals(1, fetches[0]);
    }

    @Test public void collectEndsWhenAContinuationTokenRepeats() throws Exception {
        int[] fetches = {0};
        WatchQueueLogic.collect(50, 12, () -> false, (continuation, first) -> {
            fetches[0]++;
            return page(first, 1, "SAME");
        });

        assertEquals(2, fetches[0]);
    }

    @Test public void collectNeverReadsMoreThanTheMaximumPages() throws Exception {
        int[] fetches = {0};
        WatchQueueLogic.collect(1000, 3, () -> false, (continuation, first) -> {
            fetches[0]++;
            return page(first, 1, "T" + first);
        });

        assertEquals(3, fetches[0]);
    }

    @Test public void collectAsksNoPageOnceStopped() {
        int[] fetches = {0};

        assertThrows(IOException.class, () -> WatchQueueLogic.collect(5, 12, () -> true, (continuation, first) -> {
            fetches[0]++;
            return page(first, 1, "T");
        }));

        assertEquals(0, fetches[0]);
    }

    @Test public void collectAsksNoFurtherPageAfterAStopBetweenPages() {
        int[] fetches = {0};

        assertThrows(IOException.class, () -> WatchQueueLogic.collect(
                50, 12, () -> fetches[0] >= 1, (continuation, first) -> {
                    fetches[0]++;
                    return page(first, 2, "T" + first);
                }));

        assertEquals(1, fetches[0]);
    }
}
