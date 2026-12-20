/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.utils.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ShortsViewCountRequestTest {
    @Test
    public void readsThePlainNumberOfTheWatchPageText() {
        assertEquals(Long.valueOf(1746), ShortsViewCountRequest.parseViewCountText("1,746 views"));
        assertEquals(Long.valueOf(961416), ShortsViewCountRequest.parseViewCountText("961,416 views"));
        assertEquals(Long.valueOf(1), ShortsViewCountRequest.parseViewCountText("1 view"));
        assertEquals(Long.valueOf(2648610), ShortsViewCountRequest.parseViewCountText("2\u00a0648\u00a0610 views"));
    }

    @Test
    public void textWithoutAPlainNumberIsNotACount() {
        assertNull(ShortsViewCountRequest.parseViewCountText("No views"));
        assertNull(ShortsViewCountRequest.parseViewCountText(""));
    }
}
