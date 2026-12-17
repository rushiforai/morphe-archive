/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.instagram;

import org.junit.Test;
import static org.junit.Assert.*;

public class InstagramHooksTest {

    @Test
    public void stripTrackingParams_removesIgshAndUtmPreservesPostPath() {
        String raw = "https://www.instagram.com/reel/C9xyz123/?igsh=MzRlODBiNWFlZA==&utm_source=ig_web_copy_link&theme=dark";
        String cleaned = InstagramHooks.stripTrackingParams(raw);
        assertEquals("https://www.instagram.com/reel/C9xyz123/?theme=dark", cleaned);

        String onlyTracking = "https://instagram.com/p/ABC123/?igsh=foo&fbclid=bar";
        assertEquals("https://instagram.com/p/ABC123/", InstagramHooks.stripTrackingParams(onlyTracking));
    }

    @Test
    public void stripTrackingParams_ignoresNonInstagramUrls() {
        String ext = "https://example.com/watch?utm_source=test&igsh=keep";
        assertEquals(ext, InstagramHooks.stripTrackingParams(ext));
    }

    @Test
    public void filterTigonUrl_neverBlocksLiveOrBroadcastOrNormalFeed() {
        String live = "https://i.instagram.com/api/v1/live/12345/heartbeat/";
        assertEquals(live, InstagramHooks.filterTigonUrl(live));

        String broadcast = "https://i.instagram.com/api/v1/broadcast/999/comments/";
        assertEquals(broadcast, InstagramHooks.filterTigonUrl(broadcast));

        String feed = "https://i.instagram.com/api/v1/feed/timeline/";
        assertEquals(feed, InstagramHooks.filterTigonUrl(feed));

        assertFalse(InstagramHooks.shouldBlockRequestPath("/api/v1/live/12345/heartbeat/"));
        assertFalse(InstagramHooks.shouldBlockRequestPath("/api/v1/broadcast/999/analytics_ping/"));
        assertFalse(InstagramHooks.shouldBlockRequestPath("/api/v1/ig_live/join/"));
    }
}
