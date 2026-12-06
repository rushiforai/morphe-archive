/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/** The size a pin's picture is kept at as a board tab cover, so it isn't blurry (#48). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CoverImagesTest {
    private static final String PATH = "0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e";
    private static final String GRID = "https://i.pinimg.com/236x/" + PATH + ".jpg";
    private static final String STANDARD = "https://i.pinimg.com/736x/" + PATH + ".jpg";
    private static final String SHARP = "https://i.pinimg.com/1200x/" + PATH + ".jpg";

    private MediaHostForTests host;

    @Before public void install() { host = MediaHostForTests.install(); }

    @After public void restore() {
        host.close();
        HookStatus.clear();
    }

    private List<String> addresses() {
        List<String> urls = new ArrayList<>();
        for (MediaHostForTests.Head head : host.asked) urls.add(head.getURL().toString());
        return urls;
    }

    @Test public void aGridCopyIsKeptAtTwelveHundredWhenTheMediaHostHasIt() {
        host.answer(SHARP, 200, "image/jpeg");
        assertEquals(SHARP, CoverImages.sharpest(GRID));
        assertEquals(List.of(SHARP), addresses());
        assertEquals("HEAD", host.asked.get(0).method());
        assertTrue(host.asked.get(0).disconnected);
    }

    @Test public void withoutATwelveHundredCopyAGridCopyMovesUpToTheOneEveryPictureHas() {
        assertEquals(STANDARD, CoverImages.sharpest(GRID));
        assertEquals(List.of(SHARP), addresses());
        host.asked.clear();
        host.answer(SHARP, 200, "text/html");
        assertEquals("an answer that isn't a picture doesn't count", STANDARD, CoverImages.sharpest(GRID));
    }

    @Test public void aBusyOrUnreachableHostStillGivesThe736Copy() {
        host.fail(SHARP, new SocketTimeoutException("slow"));
        assertEquals(STANDARD, CoverImages.sharpest(GRID));
        for (int status : new int[]{429, 503}) {
            host.answer(SHARP, status, "image/jpeg");
            assertEquals(String.valueOf(status), STANDARD, CoverImages.sharpest(GRID));
        }
    }

    @Test public void aStandardCopyAsksForTwelveHundredAndOtherwiseStays() {
        assertEquals(STANDARD, CoverImages.sharpest(STANDARD));
        assertEquals(List.of(SHARP), addresses());
        assertTrue(CoverImages.sharpens(STANDARD));
    }

    @Test public void aWideCopyAnOriginalOrAnotherAddressIsKeptWithoutAsking() {
        String[] kept = {
                SHARP,
                "https://i.pinimg.com/originals/" + PATH + ".png",
                "https://i.pinimg.com/236x/" + PATH + ".jpg?x=1",
                "https://example.com/236x/" + PATH + ".jpg",
                "https://i.pinimg.com/picked.jpg",
                "http://i.pinimg.com/236x/" + PATH + ".jpg",
                "",
        };
        for (String url : kept) {
            assertEquals(url, url, CoverImages.sharpest(url));
            assertFalse(url, CoverImages.sharpens(url));
        }
        assertEquals(List.of(), addresses());
    }

    @Test public void theStandardCopyNeedsNoQuestionAndIsAlwaysAJpeg() {
        assertEquals(STANDARD, CoverImages.standard(GRID));
        assertEquals(STANDARD, CoverImages.standard("https://i.pinimg.com/474x/" + PATH + ".png"));
        assertEquals("https://s.pinimg.com/736x/" + PATH + ".jpg",
                CoverImages.standard("https://s.pinimg.com/170x/" + PATH + ".webp"));
        assertEquals(STANDARD, CoverImages.standard(STANDARD));
        assertEquals(SHARP, CoverImages.standard(SHARP));
        String original = "https://i.pinimg.com/originals/" + PATH + ".gif";
        assertEquals(original, CoverImages.standard(original));
        assertEquals("https://i.pinimg.com/picked.jpg", CoverImages.standard("https://i.pinimg.com/picked.jpg"));
        assertEquals(List.of(), addresses());
    }
}
