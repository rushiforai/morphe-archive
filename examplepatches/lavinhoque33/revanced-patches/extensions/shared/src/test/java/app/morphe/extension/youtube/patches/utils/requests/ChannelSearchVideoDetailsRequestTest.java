/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7249
 * Copyright (C) 2026 lavin33
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.utils.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class ChannelSearchVideoDetailsRequestTest {
    @Test
    public void partialPlayerResponseCanSupplyDurationButNotPublishDateForSorting() throws Exception {
        String id = "Vpg9yizPP_g";
        JSONObject response = new JSONObject().put("videoDetails", new JSONObject().put("lengthSeconds", "56"));
        assertNull(ChannelSearchVideoDetailsRequest.parseDetails(id, response));
        assertNull(ChannelSearchVideoDetailsRequest.get(id));
        assertEquals(56L, ChannelSearchVideoDetailsRequest.getLengthSeconds(id));
    }

    @Test
    public void dateOnlyMetadataStillSuppliesDurationWithoutInventingAnUploadTime() throws Exception {
        String id = "ShortDate01";
        JSONObject renderer = new JSONObject().put("publishDate", "2026-12-30");
        JSONObject response = new JSONObject()
                .put("videoDetails", new JSONObject().put("lengthSeconds", "56"))
                .put("microformat", new JSONObject().put("playerMicroformatRenderer", renderer));

        assertNull(ChannelSearchVideoDetailsRequest.parseDetails(id, response));
        assertNull(ChannelSearchVideoDetailsRequest.get(id));
        assertEquals(56L, ChannelSearchVideoDetailsRequest.getLengthSeconds(id));

        renderer.put("publishDate", "1970-01-01T01:02:00+01:00");
        var details = ChannelSearchVideoDetailsRequest.parseDetails(id, response);
        assertEquals(120L, details.publishTimeSeconds);
        assertEquals(56L, details.lengthSeconds);
    }

    @Test
    public void aQueuedSearchAndRecycledShortBothWaitForTheSameCancellation() {
        var queue = new ArrayDeque<Runnable>();
        var events = new ArrayList<String>();
        var ids = List.of("NWItxGY5NNk");
        ChannelSearchVideoDetailsRequest.fetch(ids, () -> {
            events.add("search cancelled");
            return true;
        }, done -> events.add("search " + done), queue::add);
        ChannelSearchVideoDetailsRequest.fetch(ids, () -> {
            events.add("badge cancelled");
            return true;
        }, done -> events.add("badge " + done), queue::add);

        assertTrue(events.isEmpty());
        queue.remove().run();
        assertTrue(queue.isEmpty());
        assertEquals(List.of("search cancelled", "badge cancelled", "search true", "badge true"), events);

        // Showing the same Short again must not join the discarded request.
        ChannelSearchVideoDetailsRequest.fetch(ids, () -> true, done -> events.add("new " + done), queue::add);
        queue.remove().run();
        assertEquals("new true", events.get(events.size() - 1));
    }
}
